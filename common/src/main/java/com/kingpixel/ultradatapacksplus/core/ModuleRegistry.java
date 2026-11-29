package com.kingpixel.ultradatapacksplus.core;

import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.config.Config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central lifecycle manager for all {@link DatapackModule} implementations.
 */
public final class ModuleRegistry {
  private final Map<String, DatapackModule> modules = new LinkedHashMap<>();
  private final Map<String, Boolean> activeState = new LinkedHashMap<>();

  public void registerAll(List<DatapackModule> candidates, Config.ModulesConfig config) {
    for (DatapackModule module : candidates) {
      modules.put(module.getId(), module);
      boolean enabled = module.isEnabled(config);
      activeState.put(module.getId(), enabled);
      if (!enabled) {
        UltraDatapacksPlus.LOGGER.info("Module '{}' is disabled in config.", module.getId());
        continue;
      }
      try {
        module.register();
        UltraDatapacksPlus.LOGGER.info("Registered module '{}'.", module.getId());
      } catch (Throwable t) {
        activeState.put(module.getId(), false);
        UltraDatapacksPlus.LOGGER.error("Failed to register module '{}'.", module.getId(), t);
      }
    }
  }

  public void reloadActive() {
    for (Map.Entry<String, DatapackModule> entry : modules.entrySet()) {
      if (Boolean.TRUE.equals(activeState.get(entry.getKey()))) {
        try {
          entry.getValue().onReload();
        } catch (Throwable t) {
          UltraDatapacksPlus.LOGGER.error("Failed to reload module '{}'.", entry.getKey(), t);
        }
      }
    }
  }

  public Map<String, Boolean> getStatuses() {
    return Collections.unmodifiableMap(activeState);
  }

  public long getActiveCount() {
    return activeState.values().stream().filter(Boolean::booleanValue).count();
  }
}
