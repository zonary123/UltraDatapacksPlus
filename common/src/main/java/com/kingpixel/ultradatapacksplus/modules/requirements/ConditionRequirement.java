package com.kingpixel.ultradatapacksplus.modules.requirements;

import com.cobblemon.mod.common.api.pokemon.requirement.Requirement;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Cobblemon evolution and interaction {@link Requirement} backed by CobbleUtils {@link Condition}s.
 */
@Getter
@Setter
public class ConditionRequirement implements Requirement, UltraRequirementMarker {

  public static final String ADAPTER_VARIANT = "ultradatapacksplus:condition";

  private JsonElement conditions;
  private transient List<Condition> parsedConditions;

  public ConditionRequirement() {
  }

  @Override
  public boolean check(@NotNull Pokemon pokemon) {
    if (!UltraDatapacksPlus.config.getModules().isRequirements()) {
      return true;
    }
    try {
      ServerPlayerEntity owner = pokemon.getOwnerPlayer();
      if (owner == null) {
        return false;
      }
      if (parsedConditions == null) {
        parsedConditions = ConditionJsonHelper.parse(conditions, "ConditionRequirement");
      }
      return ConditionJsonHelper.check(parsedConditions, owner, "ConditionRequirement");
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error evaluating ConditionRequirement.", e);
      return false;
    }
  }
}
