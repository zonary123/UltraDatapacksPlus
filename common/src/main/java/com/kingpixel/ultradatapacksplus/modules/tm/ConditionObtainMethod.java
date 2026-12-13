package com.kingpixel.ultradatapacksplus.modules.tm;

import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Custom Cobblemon TM {@code ObtainMethod} powered by CobbleUtils {@link Condition} rules.
 * Registered under {@code ultradatapacksplus:condition}, {@code ultradatapacksplus:conditions},
 * and backwards-compatible {@code cobbleutils:condition} / {@code cobbleutils:conditions}.
 */
@Getter
@Setter
public class ConditionObtainMethod extends BaseObtainMethod {

  public static final Identifier ID = Identifier.of(UltraDatapacksPlus.MOD_ID, "condition");
  public static final Identifier ID_PLURAL = Identifier.of(UltraDatapacksPlus.MOD_ID, "conditions");
  public static final Identifier LEGACY_ID = Identifier.of("cobbleutils", "condition");
  public static final Identifier LEGACY_ID_PLURAL = Identifier.of("cobbleutils", "conditions");

  private JsonElement conditions;
  private transient List<Condition> parsedConditions;

  public ConditionObtainMethod() {
    super();
  }

  public ConditionObtainMethod(JsonElement conditions, boolean passive) {
    super(passive);
    this.conditions = conditions;
  }

  public static void register() {
    register(ConditionObtainMethod.class, ID, ID_PLURAL, LEGACY_ID, LEGACY_ID_PLURAL);
  }

  public List<Condition> getConditions() {
    if (parsedConditions == null) {
      parsedConditions = ConditionJsonHelper.parse(conditions, "ConditionObtainMethod");
    }
    return parsedConditions;
  }

  @Override
  public boolean matches(@NotNull ServerPlayerEntity player) {
    if (!UltraDatapacksPlus.config.getModules().isTmObtainMethods()) {
      return false;
    }
    try {
      return ConditionJsonHelper.check(getConditions(), player, "ConditionObtainMethod");
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error(
        "Error evaluating TM condition obtain method for player '{}'",
        player.getName().getString(),
        e
      );
      return false;
    }
  }
}
