package com.kingpixel.ultradatapacksplus.modules.interactions;

import com.cobblemon.mod.common.util.adapters.InteractionEffectAdapter;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;
import kotlin.jvm.internal.Reflection;

/**
 * Module registering custom Pokemon interaction effects into Cobblemon's {@link InteractionEffectAdapter}.
 */
public final class InteractionsModule implements DatapackModule {

  @Override
  public String getId() {
    return "interactions";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isInteractions();
  }

  @Override
  public void register() {
    InteractionEffectAdapter.INSTANCE.registerType(
      CommandInteractionEffect.ID,
      Reflection.getOrCreateKotlinClass(CommandInteractionEffect.class)
    );
    InteractionEffectAdapter.INSTANCE.registerType(
      MessageInteractionEffect.ID,
      Reflection.getOrCreateKotlinClass(MessageInteractionEffect.class)
    );
    InteractionEffectAdapter.INSTANCE.registerType(
      PokemonModifyInteractionEffect.ID,
      Reflection.getOrCreateKotlinClass(PokemonModifyInteractionEffect.class)
    );
  }
}
