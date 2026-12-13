package com.kingpixel.ultradatapacksplus.core;

import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.DurationValue;
import com.kingpixel.cobbleutils.Model.EconomyUse;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import lombok.Data;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Composable datapack rule entry usable in a {@code List<DatapackRule>} across any module.
 * Built directly on CobbleUtils models ({@link Condition}, {@link EconomyUse}, {@link DurationValue},
 * and {@link ActionHook} with {@code AdvancedItemChance}, {@code Sound}, {@code Particle}).
 * All fields are optional/nullable; omitted reaction hooks fall back to {@code defaults.json}
 * with a console warning.
 */
@Data
public class DatapackRule {

  public static final String TYPE_CONDITION = "condition";
  public static final String TYPE_ECONOMY = "economy";
  public static final String TYPE_COOLDOWN = "cooldown";
  public static final String TYPE_FAIL_CHANCE = "fail_chance";
  public static final String TYPE_ON_SUCCESS = "on_success";

  /** Rule type discriminator: condition, economy, cooldown, fail_chance, or on_success. */
  @Nullable
  private String type;

  // --- condition ---
  @Nullable
  private JsonElement conditions;
  @Nullable
  private ActionHook onDeny;

  // --- economy (CobbleUtils EconomyUse + optional flat fallback) ---
  @Nullable
  private Double cost;
  @Nullable
  private EconomyUse economy;
  @Nullable
  private String economyId;
  @Nullable
  private String currency;
  /** Whether to still charge this economy cost if a {@code fail_chance} rule triggers (defaults to false). */
  private boolean chargeOnFail = false;
  @Nullable
  private ActionHook onInsufficientFunds;

  // --- cooldown (CobbleUtils DurationValue string like "5m" or numeric seconds) ---
  @Nullable
  private String duration;
  @Nullable
  private Long seconds;
  @Nullable
  private String key;
  /** Whether to still apply this cooldown if a {@code fail_chance} rule triggers (defaults to false). */
  private boolean applyOnFail = false;
  @Nullable
  private ActionHook onCooldown;

  // --- fail_chance ---
  @Nullable
  private Double chance;
  @Nullable
  private ActionHook onFail;

  // --- on_success ---
  @Nullable
  private ActionHook onSuccess;

  private transient List<Condition> parsedConditions;
  private transient Long cachedCooldownSeconds;
  private transient boolean cooldownParsed;

  public List<Condition> getParsedConditions(String context) {
    if (parsedConditions == null) {
      parsedConditions = ConditionJsonHelper.parse(conditions, context);
    }
    return parsedConditions;
  }

  public String getNormalizedType() {
    return type == null ? "" : type.trim().toLowerCase();
  }

  public EconomyUse getResolvedEconomy() {
    if (economy != null) {
      String id = (economy.getEconomyId() != null && !economy.getEconomyId().isBlank()) ? economy.getEconomyId() : "impactor";
      String curr = (economy.getCurrency() != null && !economy.getCurrency().isBlank()) ? economy.getCurrency() : "dollars";
      return new EconomyUse(id, curr);
    }
    String id = (economyId != null && !economyId.isBlank()) ? economyId : "impactor";
    String curr = (currency != null && !currency.isBlank()) ? currency : "dollars";
    return new EconomyUse(id, curr);
  }

  public long getResolvedCooldownSeconds() {
    if (!cooldownParsed) {
      cooldownParsed = true;
      if (duration != null && !duration.isBlank()) {
        try {
          cachedCooldownSeconds = DurationValue.parse(duration.trim()).toSeconds();
        } catch (Exception e) {
          UltraDatapacksPlus.LOGGER.warn("Invalid DurationValue '{}' in cooldown rule (e.g. '30s', '5m', '1h').", duration, e);
          cachedCooldownSeconds = seconds != null ? seconds : 0L;
        }
      } else {
        cachedCooldownSeconds = seconds != null ? seconds : 0L;
      }
    }
    return cachedCooldownSeconds != null ? cachedCooldownSeconds : 0L;
  }
}
