package com.kingpixel.ultradatapacksplus.core;

import com.kingpixel.ultradatapacksplus.config.Config;

/**
 * Contract for autonomous server-side Cobblemon datapack extension modules.
 */
public interface DatapackModule {

  /**
   * Unique identifier of this module (e.g. "fossils", "tm", "spawning").
   *
   * @return module ID
   */
  String getId();

  /**
   * Checks whether this module is enabled in the mod configuration.
   *
   * @param modules the modules configuration block
   * @return {@code true} if enabled
   */
  boolean isEnabled(Config.ModulesConfig modules);

  /**
   * Registers this module's adapters, callbacks, or data registries into Cobblemon.
   * Called once during mod initialization when enabled.
   */
  void register();

  /**
   * Reloads any runtime state or caches held by this module.
   */
  default void onReload() {
  }
}
