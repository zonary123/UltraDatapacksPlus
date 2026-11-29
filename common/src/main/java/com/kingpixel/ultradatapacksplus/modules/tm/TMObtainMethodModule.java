package com.kingpixel.ultradatapacksplus.modules.tm;

import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;

/**
 * Module registering custom Technical Machine (TM) obtain methods into Cobblemon.
 */
public final class TMObtainMethodModule implements DatapackModule {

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
