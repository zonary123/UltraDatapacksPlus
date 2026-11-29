package com.kingpixel.ultradatapacksplus.modules.tm;

import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;

/**
 * Registers UltraDatapacksPlus TM ObtainMethods into Cobblemon's TM datapack pipeline.
 */
public final class TMModule implements DatapackModule {

  @Override
  public String getId() {
    return "tm";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isTmObtainMethods();
  }

  @Override
  public void register() {
    PermissionObtainMethod.register();
    ConditionObtainMethod.register();
  }
}
