package com.kingpixel.ultradatapacksplus.fabric;

import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import net.fabricmc.api.ModInitializer;

/**
 * Fabric entry point for UltraDatapacksPlus.
 */
public final class UltraDatapacksPlusFabric implements ModInitializer {

  @Override
  public void onInitialize() {
    UltraDatapacksPlus.init();
  }
}
