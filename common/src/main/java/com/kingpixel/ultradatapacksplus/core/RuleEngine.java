package com.kingpixel.ultradatapacksplus.core;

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
 * Handles validation warnings, transactional precondition checks (conditions -> cooldowns -> economy),
 * failure rolls, and success hooks with automatic fallbacks to {@code defaults.json}.
 */
public final class RuleEngine {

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
   * Evaluates all gating rules in transactional order:
   * conditions -> cooldown checks -> economy balance verification -> economy charges -> cooldown application.
   *
   * @return {@code true} if all preconditions passed and charges/cooldowns were applied
   */
  public static boolean checkPreconditions(
    @Nullable List<DatapackRule> rules,
    @NotNull ServerPlayerEntity player,
    @NotNull String context,
    @NotNull Map<String, String> placeholders
  ) {
    if (rules == null || rules.isEmpty()) {
      return true;
    }

    // 1. Check all conditions first (zero side effects)
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_CONDITION.equals(rule.getNormalizedType())) {
        continue;
      }
      if (!ConditionJsonHelper.check(rule.getParsedConditions(context), player, context)) {
        executeOrDefault(rule.getOnDeny(), UltraDatapacksPlus.defaults.getOnDeny(), player, placeholders);
        return false;
      }
    }

    // 2. Check all cooldowns (read-only)
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_COOLDOWN.equals(rule.getNormalizedType())) {
        continue;
      }
      if (rule.getSeconds() == null || rule.getSeconds() <= 0L) {
        continue;
      }
      String cdKey = buildCooldownKey(player, context, rule.getKey());
      long remaining = ActionExecutor.getRemainingCooldownSeconds(cdKey);
      if (remaining > 0L) {
        Map<String, String> merged = withEntries(placeholders, Map.of("%seconds%", String.valueOf(remaining)));
        executeOrDefault(rule.getOnCooldown(), UltraDatapacksPlus.defaults.getOnCooldown(), player, merged);
        return false;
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
      if (!ActionExecutor.hasEconomy(player, rule.getCost(), rule.getResolvedEconomyId(), rule.getResolvedCurrency())) {
        Map<String, String> merged = withEntries(
          placeholders,
          Map.of(
            "%cost%", String.valueOf(rule.getCost()),
            "%currency%", rule.getResolvedCurrency()
          )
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

    // 4. Charge all economy rules
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_ECONOMY.equals(rule.getNormalizedType())) {
        continue;
      }
      if (rule.getCost() == null || rule.getCost() <= 0.0) {
        continue;
      }
      if (!ActionExecutor.chargeEconomy(player, rule.getCost(), rule.getResolvedEconomyId(), rule.getResolvedCurrency())) {
        Map<String, String> merged = withEntries(
          placeholders,
          Map.of(
            "%cost%", String.valueOf(rule.getCost()),
            "%currency%", rule.getResolvedCurrency()
          )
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

    // 5. Apply all cooldowns
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_COOLDOWN.equals(rule.getNormalizedType())) {
        continue;
      }
      if (rule.getSeconds() != null && rule.getSeconds() > 0L) {
        ActionExecutor.setCooldownSeconds(buildCooldownKey(player, context, rule.getKey()), rule.getSeconds());
      }
    }

    return true;
  }

  /**
   * Evaluates all {@code fail_chance} rules. If any rule rolls a failure, executes its
   * {@code onFail} hook (or {@code defaults.json} fallback) and returns {@code true}.
   */
  public static boolean rollFailures(
    @Nullable List<DatapackRule> rules,
    @NotNull ServerPlayerEntity player,
    @NotNull Map<String, String> placeholders
  ) {
    if (rules == null || rules.isEmpty()) {
      return false;
    }
    for (DatapackRule rule : rules) {
      if (rule == null || !DatapackRule.TYPE_FAIL_CHANCE.equals(rule.getNormalizedType())) {
        continue;
      }
      Double chance = rule.getChance();
      if (chance == null || chance <= 0.0) {
        continue;
      }
      if (ThreadLocalRandom.current().nextDouble() < chance) {
        executeOrDefault(rule.getOnFail(), UltraDatapacksPlus.defaults.getOnFail(), player, placeholders);
        return true;
      }
    }
    return false;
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
