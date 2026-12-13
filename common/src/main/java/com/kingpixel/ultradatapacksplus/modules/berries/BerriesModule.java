package com.kingpixel.ultradatapacksplus.modules.berries;

import com.cobblemon.mod.common.util.adapters.CobblemonGrowthFactorAdapter;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;
import kotlin.jvm.internal.Reflection;

/**
 * Module registering custom Cobblemon berry {@code GrowthFactor} implementations.
 */
public final class BerriesModule implements DatapackModule {

  @Override
  public String getId() {
    return "berries";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isBerries();
  }

  @Override
  public void register() {
    CobblemonGrowthFactorAdapter.INSTANCE.register(
      Reflection.getOrCreateKotlinClass(TimeOfDayGrowthFactor.class),
      TimeOfDayGrowthFactor.ID
    );
    CobblemonGrowthFactorAdapter.INSTANCE.register(
      Reflection.getOrCreateKotlinClass(RealSeasonGrowthFactor.class),
      RealSeasonGrowthFactor.ID
    );
    CobblemonGrowthFactorAdapter.INSTANCE.register(
      Reflection.getOrCreateKotlinClass(MinecraftSeasonGrowthFactor.class),
      MinecraftSeasonGrowthFactor.ID
    );
  }
}
