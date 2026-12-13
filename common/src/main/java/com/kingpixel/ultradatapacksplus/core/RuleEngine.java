package com.kingpixel.ultradatapacksplus.core;

import com.kingpixel.cobbleutils.Model.EconomyUse;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Shared rule evaluation pipeline for any datapack module using {@code List<DatapackRule>}.
 * Handles validation warnings and transactional evaluation:
 * conditions -> cooldown checks -> economy balance checks -> fail_chance rolls -> selective or full
 * economy charges & cooldown timers -> success hooks, with automatic fallbacks to {@code defaults.json}.
 */
public final class RuleEngine {

  public enum EvaluationResult {
    PASSED,
    DENIED,
    FAILED
  }

  private RuleEngine() {
  }

  /**
   * Validates a rule list and logs clear console warnings whenever a rule omits an expected
   * reaction hook so server admins know defaults from {@code defaults.json} will be used.
   */
  public static void validate(@Nullable List<DatapackRule> rules, @NotNull String context) {
    if (rules == null || rules.isEmpty()) {
      return;
    }
    for (int i = 0; i < rules.size(); i++) {
      DatapackRule rule = rules.get(i);
      if (rule == null) {
        continue;
      }
      String type = rule.getNormalizedType();
      switch (type) {
        case DatapackRule.TYPE_CONDITION -> warnIfMissingHook(rule.getOnDeny(), context, type, "onDeny");
        case DatapackRule.TYPE_ECONOMY -> warnIfMissingHook(rule.getOnInsufficientFunds(), context, type, "onInsufficientFunds");
        case DatapackRule.TYPE_COOLDOWN -> warnIfMissingHook(rule.getOnCooldown(), context, type, "onCooldown");
        case DatapackRule.TYPE_FAIL_CHANCE -> warnIfMissingHook(rule.getOnFail(), context, type, "onFail");
        case DatapackRule.TYPE_ON_SUCCESS -> warnIfMissingHook(rule.getOnSuccess(), context, type, "onSuccess");
        default -> UltraDatapacksPlus.LOGGER.warn(
          "Datapack '{}' has rule #{} with unknown or missing 'type': '{}'.",
          context,
          i,
          rule.getType()
        );
      }
    }
  }

  /**
   * Evaluates all gating and failure rules in strict transactional order:
   * <ol>
   *   <li>Check all {@code condition} rules (read-only).</li>
   *   <li>Check all {@code cooldown} rules (read-only).</li>
   *   <li>Verify all {@code economy} balances (read-only).</li>
   *   <li>Roll all {@code fail_chance} rules. If a failure triggers, only rules with
   *       {@code chargeOnFail=true} / {@code applyOnFail=true} are applied before executing {@code onFail}.</li>
   *   <li>If no failure triggers, charge all {@code economy} rules and apply all {@code cooldown} rules.</li>
   * </ol>
   */
  public static EvaluationResult evaluate(
    @Nullable List<DatapackRule> rules,
    @NotNull ServerPlayerEntity player,
    @NotNull String context,
    @NotNull Map<String, String> placeholders
  ) {
    if (rules == null || rules.isEmpty()) {
      return EvaluationResult.PASSED;
    }

    // 1. Check all conditions (zero side effects)
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_CONDITION.equals(rule.getNormalizedType())) {
        continue;
      }
      if (!ConditionJsonHelper.check(rule.getParsedConditions(context), player, context)) {
        executeOrDefault(rule.getOnDeny(), UltraDatapacksPlus.defaults.getOnDeny(), player, placeholders);
        return EvaluationResult.DENIED;
      }
    }

    // 2. Check all cooldowns (read-only)
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_COOLDOWN.equals(rule.getNormalizedType())) {
        continue;
      }
      if (rule.getResolvedCooldownSeconds() <= 0L) {
        continue;
      }
      String cdKey = buildCooldownKey(player, context, rule.getKey());
      long remaining = ActionExecutor.getRemainingCooldownSeconds(cdKey);
      if (remaining > 0L) {
        Map<String, String> merged = withEntries(placeholders, Map.of("%seconds%", String.valueOf(remaining)));
        executeOrDefault(rule.getOnCooldown(), UltraDatapacksPlus.defaults.getOnCooldown(), player, merged);
        return EvaluationResult.DENIED;
      }
    }

    // 3. Verify all economy balances before charging any of them
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_ECONOMY.equals(rule.getNormalizedType())) {
        continue;
      }
      if (rule.getCost() == null || rule.getCost() <= 0.0) {
        continue;
      }
      EconomyUse economy = rule.getResolvedEconomy();
      if (!ActionExecutor.hasEconomy(player, rule.getCost(), economy)) {
        Map<String, String> merged = withEntries(
          placeholders,
          Map.of("%cost%", String.valueOf(rule.getCost()), "%currency%", economy.getCurrency())
        );
        executeOrDefault(
          rule.getOnInsufficientFunds(),
          UltraDatapacksPlus.defaults.getOnInsufficientFunds(),
          player,
          merged
        );
        return EvaluationResult.DENIED;
      }
    }

    // 4. Roll fail_chance BEFORE charging so non-punitive rules never deduct currency on failure
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_FAIL_CHANCE.equals(rule.getNormalizedType())) {
        continue;
      }
      Double chance = rule.getChance();
      if (chance == null || !Double.isFinite(chance) || chance <= 0.0) {
        continue;
      }
      if (chance >= 1.0 || ThreadLocalRandom.current().nextDouble() < chance) {
        chargeEconomies(rules, player, placeholders, true);
        applyCooldowns(rules, player, context, true);
        executeOrDefault(rule.getOnFail(), UltraDatapacksPlus.defaults.getOnFail(), player, placeholders);
        return EvaluationResult.FAILED;
      }
    }

    // 5. Charge all economy rules and apply all cooldowns on success path
    if (!chargeEconomies(rules, player, placeholders, false)) {
      return EvaluationResult.DENIED;
    }
    applyCooldowns(rules, player, context, false);
    return EvaluationResult.PASSED;
  }

  /**
   * Executes all {@code on_success} rules in order (falling back to {@code defaults.json}
   * if an {@code on_success} rule was declared with an empty or null {@code onSuccess} hook).
   */
  public static void runSuccessHooks(
    @Nullable List<DatapackRule> rules,
    @NotNull ServerPlayerEntity player,
    @NotNull Map<String, String> placeholders
  ) {
    if (rules == null || rules.isEmpty()) {
      return;
    }
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_ON_SUCCESS.equals(rule.getNormalizedType())) {
        continue;
      }
      executeOrDefault(rule.getOnSuccess(), UltraDatapacksPlus.defaults.getOnSuccess(), player, placeholders);
    }
  }

  private static boolean chargeEconomies(
    List<DatapackRule> rules,
    ServerPlayerEntity player,
    Map<String, String> placeholders,
    boolean onlyChargeOnFail
  ) {
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_ECONOMY.equals(rule.getNormalizedType())) {
        continue;
      }
      if (onlyChargeOnFail && !rule.isChargeOnFail()) {
        continue;
      }
      if (rule.getCost() == null || rule.getCost() <= 0.0) {
        continue;
      }
      EconomyUse economy = rule.getResolvedEconomy();
      if (!ActionExecutor.chargeEconomy(player, rule.getCost(), economy)) {
        Map<String, String> merged = withEntries(
          placeholders,
          Map.of("%cost%", String.valueOf(rule.getCost()), "%currency%", economy.getCurrency())
        );
        executeOrDefault(
          rule.getOnInsufficientFunds(),
          UltraDatapacksPlus.defaults.getOnInsufficientFunds(),
          player,
          merged
        );
        return false;
      }
    }
    return true;
  }

  private static void applyCooldowns(
    List<DatapackRule> rules,
    ServerPlayerEntity player,
    String context,
    boolean onlyApplyOnFail
  ) {
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_COOLDOWN.equals(rule.getNormalizedType())) {
        continue;
      }
      if (onlyApplyOnFail && !rule.isApplyOnFail()) {
        continue;
      }
      long cooldownSec = rule.getResolvedCooldownSeconds();
      if (cooldownSec > 0L) {
        ActionExecutor.setCooldownSeconds(buildCooldownKey(player, context, rule.getKey()), cooldownSec);
      }
    }
  }

  private static void executeOrDefault(
    @Nullable ActionHook configured,
    @Nullable ActionHook fallback,
    @NotNull ServerPlayerEntity player,
    @NotNull Map<String, String> placeholders
  ) {
    ActionHook target = (configured != null && !configured.isEmpty()) ? configured : fallback;
    ActionExecutor.executeHook(target, player, placeholders);
  }

  private static void warnIfMissingHook(
    @Nullable ActionHook hook,
    @NotNull String context,
    @NotNull String ruleType,
    @NotNull String hookField
  ) {
    if (hook == null || hook.isEmpty()) {
      UltraDatapacksPlus.LOGGER.warn(
        "Datapack '{}' uses rule '{}' without '{}'. Falling back to default hook in config/cobbleutils/ultradatapacksplus/defaults.json.",
        context,
        ruleType,
        hookField
      );
    }
  }

  private static String buildCooldownKey(ServerPlayerEntity player, String context, @Nullable String customKey) {
    String key = (customKey != null && !customKey.isBlank()) ? customKey : context;
    return "rule:" + player.getUuid() + ":" + key;
  }

  private static Map<String, String> withEntries(Map<String, String> base, Map<String, String> extra) {
    Map<String, String> merged = new HashMap<>(base);
    merged.putAll(extra);
    return merged;
  }
}
