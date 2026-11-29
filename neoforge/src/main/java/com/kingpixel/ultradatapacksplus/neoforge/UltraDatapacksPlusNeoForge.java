package com.kingpixel.ultradatapacksplus.neoforge;

import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import net.neoforged.fml.common.Mod;

/**
 * NeoForge entry point for UltraDatapacksPlus.
 */
@Mod(UltraDatapacksPlus.MOD_ID)
public final class UltraDatapacksPlusNeoForge {

  public UltraDatapacksPlusNeoForge() {
    UltraDatapacksPlus.init();
  }
}
