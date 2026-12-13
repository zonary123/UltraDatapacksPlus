package com.kingpixel.ultradatapacksplus.core;

import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.config.Config;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Central lifecycle manager for all {@link DatapackModule} implementations.
 * Supports safe registration, live enable/disable toggling on reload, and console status reporting.
 */
public final class ModuleRegistry {

  private final Map<String, DatapackModule> modules = new LinkedHashMap<>();
  private final Map<String, Boolean> activeState = new LinkedHashMap<>();
  private final Set<String> registeredIds = new HashSet<>();

  public void registerAll(List<DatapackModule> candidates, Config.ModulesConfig config) {
    for (DatapackModule module : candidates) {
      String id = module.getId();
      modules.put(id, module);
      boolean enabled = module.isEnabled(config);
      if (!enabled) {
        activeState.put(id, false);
        continue;
      }
      registerOnce(module);
    }
    logStatusSummary("Initialization");
  }

  /**
   * Synchronizes module active states with the reloaded configuration.
   * Newly enabled modules are registered safely; already-active modules receive {@link DatapackModule#onReload()}.
   */
  public void reload(Config.ModulesConfig config) {
    for (DatapackModule module : modules.values()) {
      String id = module.getId();
      boolean enabled = module.isEnabled(config);
      if (!enabled) {
        activeState.put(id, false);
        continue;
      }
      if (!registeredIds.contains(id)) {
        registerOnce(module);
      } else {
        activeState.put(id, true);
      }
      if (Boolean.TRUE.equals(activeState.get(id))) {
        try {
          module.onReload();
        } catch (Throwable t) {
          UltraDatapacksPlus.LOGGER.error("Failed to reload module '{}'.", id, t);
        }
      }
    }
    logStatusSummary("Reload");
  }

  public void logStatusSummary(String phase) {
    long active = getActiveCount();
    int total = modules.size();
    StringBuilder activeList = new StringBuilder();
    StringBuilder disabledList = new StringBuilder();

    for (Map.Entry<String, Boolean> entry : activeState.entrySet()) {
      StringBuilder target = Boolean.TRUE.equals(entry.getValue()) ? activeList : disabledList;
      if (target.length() > 0) {
        target.append(", ");
      }
      target.append(entry.getKey());
    }

    UltraDatapacksPlus.LOGGER.info(
      "[{}] Module Status ({}/{} active) | ACTIVE: [{}] | DISABLED: [{}]",
      phase,
      active,
      total,
      activeList.length() > 0 ? activeList : "none",
      disabledList.length() > 0 ? disabledList : "none"
    );
  }

  public Map<String, Boolean> getStatuses() {
    return Collections.unmodifiableMap(activeState);
  }

  public long getActiveCount() {
    return activeState.values().stream().filter(Boolean::booleanValue).count();
  }

  private void registerOnce(DatapackModule module) {
    String id = module.getId();
    try {
      module.register();
      registeredIds.add(id);
      activeState.put(id, true);
    } catch (Throwable t) {
      activeState.put(id, false);
      UltraDatapacksPlus.LOGGER.error("Failed to register module '{}'. Module has been disabled.", id, t);
    }
  }
}
