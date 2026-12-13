package com.kingpixel.ultradatapacksplus.modules.requirements;

import com.cobblemon.mod.common.pokemon.adapters.CobblemonRequirementAdapter;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;
import kotlin.jvm.internal.Reflection;

/**
 * Module registering custom Cobblemon {@code Requirement} variants for evolutions and interactions.
 */
public final class RequirementsModule implements DatapackModule {

  @Override
  public String getId() {
    return "requirements";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isRequirements();
  }

  @Override
  public void register() {
    CobblemonRequirementAdapter.INSTANCE.registerType(
      ConditionRequirement.ADAPTER_VARIANT,
      Reflection.getOrCreateKotlinClass(ConditionRequirement.class)
    );
    CobblemonRequirementAdapter.INSTANCE.registerType(
      PermissionRequirement.ADAPTER_VARIANT,
      Reflection.getOrCreateKotlinClass(PermissionRequirement.class)
    );
    CobblemonRequirementAdapter.INSTANCE.registerType(
      MinecraftMonthRequirement.ADAPTER_VARIANT,
      Reflection.getOrCreateKotlinClass(MinecraftMonthRequirement.class)
    );
    CobblemonRequirementAdapter.INSTANCE.registerType(
      RealDateRequirement.ADAPTER_VARIANT,
      Reflection.getOrCreateKotlinClass(RealDateRequirement.class)
    );
  }
}
