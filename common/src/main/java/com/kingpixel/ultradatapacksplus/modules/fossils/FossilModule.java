package com.kingpixel.ultradatapacksplus.modules.fossils;

import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resource.ResourceType;

/**
 * Registers the server-side fossil extension reload listener ({@code data/<ns>/fossil_extensions/*.json}).
 */
public final class FossilModule implements DatapackModule {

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
    ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new FossilExtensionRegistry());
  }
}
