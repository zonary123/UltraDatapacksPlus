package com.kingpixel.ultradatapacksplus.modules.drops;

import com.cobblemon.mod.common.api.drop.DropEntry;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;

/**
 * Module registering {@link ActionDropEntry} into Cobblemon's native {@link DropEntry} registry
 * for use inside {@code species/*.json} and {@code species_additions/*.json} drop tables.
 */
public final class DropsModule implements DatapackModule {

  @Override
  public String getId() {
    return "drops";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isDrops();
  }

  @Override
  public void register() {
    DropEntry.Companion.register(ActionDropEntry.ID, ActionDropEntry.class, false);
  }
}
