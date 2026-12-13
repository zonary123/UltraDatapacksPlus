package com.kingpixel.ultradatapacksplus.modules.spawnrules;

import com.cobblemon.mod.common.api.spawning.rules.component.SpawnRuleComponent;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;

/**
 * Module registering {@link ConditionSpawnRuleComponent} into Cobblemon's native
 * {@link SpawnRuleComponent} registry for use inside {@code spawn_rules/*.json}.
 */
public final class SpawnRulesModule implements DatapackModule {

  @Override
  public String getId() {
    return "spawn_rules";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isSpawnRules();
  }

  @Override
  public void register() {
    SpawnRuleComponent.Companion.getTypes().put(ConditionSpawnRuleComponent.ID, ConditionSpawnRuleComponent.class);
  }
}
