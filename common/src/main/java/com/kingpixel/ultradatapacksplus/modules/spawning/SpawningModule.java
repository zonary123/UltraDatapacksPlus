package com.kingpixel.ultradatapacksplus.modules.spawning;

import com.cobblemon.mod.common.api.spawning.condition.AppendageCondition;
import com.cobblemon.mod.common.api.spawning.condition.SpawningCondition;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;

/**
 * Module registering {@link UltraSpawningAppendage} onto all Cobblemon {@link SpawningCondition}s.
 */
public final class SpawningModule implements DatapackModule {

  @Override
  public String getId() {
    return "spawning";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isSpawning();
  }

  @Override
  public void register() {
    AppendageCondition.Companion.registerAppendage(UltraSpawningAppendage.class, condition -> true);
  }
}
