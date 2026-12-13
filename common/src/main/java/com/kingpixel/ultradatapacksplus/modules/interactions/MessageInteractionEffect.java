package com.kingpixel.ultradatapacksplus.modules.interactions;

import com.cobblemon.mod.common.api.interaction.InteractionEffect;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;

/**
 * Custom Cobblemon {@link InteractionEffect} ({@code ultradatapacksplus:message}) that sends
 * a formatted chat message to the interacting player.
 */
@Getter
@Setter
public class MessageInteractionEffect implements InteractionEffect {

  public static final String ID = UltraDatapacksPlus.MOD_ID + ":message";

  private String message = "";

  @Override
  public void applyEffect(@NotNull PokemonEntity pokemon, @NotNull ServerPlayerEntity player) {
    if (!UltraDatapacksPlus.config.getModules().isInteractions()
      || pokemon.getPokemon() == null
      || message == null
      || message.isBlank()) {
      return;
    }
    try {
      String species = pokemon.getPokemon().getSpecies().getName();
      String resolved = message
        .replace("%player%", player.getName().getString())
        .replace("%pokemon%", species);
      ActionExecutor.sendMessage(player, resolved);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error applying interaction effect '{}'", ID, e);
    }
  }
}
