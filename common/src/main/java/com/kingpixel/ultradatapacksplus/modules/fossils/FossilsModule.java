package com.kingpixel.ultradatapacksplus.modules.fossils;

import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;

/**
 * Module enabling server-side fossil revival extensions (weighted pools, conditions,
 * custom revival duration, failure chance, economy costs, and post-revival commands).
 */
public final class FossilsModule implements DatapackModule {

  @Override
  public String getId() {
    return "fossils";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isFossils();
  }

  @Override
  public void register() {
    FossilExtensionRegistry.register();
  }
}
