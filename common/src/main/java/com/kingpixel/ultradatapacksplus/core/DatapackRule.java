package com.kingpixel.ultradatapacksplus.core;

import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import lombok.Data;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Composable datapack rule entry usable in a {@code List<DatapackRule>} across any module.
 * All fields are optional/nullable; omitted reaction hooks fall back to {@code defaults.json}
 * with a console warning.
 *
 * <p>Supported {@link #type} values:
 * <ul>
 *   <li>{@code condition} — CobbleUtils {@link #conditions} + optional {@link #onDeny}</li>
 *   <li>{@code economy} — {@link #cost}, {@link #economyId}, {@link #currency} + optional {@link #onInsufficientFunds}</li>
 *   <li>{@code cooldown} — {@link #seconds}, optional {@link #key} + optional {@link #onCooldown}</li>
 *   <li>{@code fail_chance} — {@link #chance} (0.0–1.0) + optional {@link #onFail}</li>
 *   <li>{@code on_success} — {@link #onSuccess} executed when the action succeeds</li>
 * </ul>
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

  // --- economy ---
  @Nullable
  private Double cost;
  @Nullable
  private String economyId;
  @Nullable
  private String currency;
  @Nullable
  private ActionHook onInsufficientFunds;

  // --- cooldown ---
  @Nullable
  private Long seconds;
  @Nullable
  private String key;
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

  public List<Condition> getParsedConditions(String context) {
    if (parsedConditions == null) {
      parsedConditions = ConditionJsonHelper.parse(conditions, context);
    }
    return parsedConditions;
  }

  public String getNormalizedType() {
    return type == null ? "" : type.trim().toLowerCase();
  }

  public String getResolvedEconomyId() {
    return (economyId != null && !economyId.isBlank()) ? economyId : "impactor";
  }

  public String getResolvedCurrency() {
    return (currency != null && !currency.isBlank()) ? currency : "dollars";
  }
}
