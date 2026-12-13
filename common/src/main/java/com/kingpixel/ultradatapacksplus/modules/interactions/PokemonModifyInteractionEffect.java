package com.kingpixel.ultradatapacksplus.modules.interactions;

import com.cobblemon.mod.common.api.interaction.InteractionEffect;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Custom Cobblemon {@link InteractionEffect} ({@code ultradatapacksplus:pokemon_modify}) that modifies
 * a Pokemon's shiny state, scale, friendship, level delta, or forced aspects on interaction.
 */
@Getter
@Setter
public class PokemonModifyInteractionEffect implements InteractionEffect {

  public static final String ID = UltraDatapacksPlus.MOD_ID + ":pokemon_modify";

  private Boolean setShiny;
  private Float scaleModifier;
  private Integer addFriendship;
  private Integer addLevels;
  private List<String> addAspects = Collections.emptyList();

  @Override
  public void applyEffect(@NotNull PokemonEntity pokemonEntity, @NotNull ServerPlayerEntity player) {
    if (!UltraDatapacksPlus.config.getModules().isInteractions() || pokemonEntity.getPokemon() == null) {
      return;
    }
    try {
      Pokemon pokemon = pokemonEntity.getPokemon();
      if (setShiny != null) {
        pokemon.setShiny(setShiny);
      }
      if (scaleModifier != null && Float.isFinite(scaleModifier) && scaleModifier > 0.0f) {
        pokemon.setScaleModifier(Math.max(0.1f, Math.min(10.0f, scaleModifier)));
      }
      if (addFriendship != null && addFriendship != 0) {
        pokemon.incrementFriendship(addFriendship, true);
      }
      if (addLevels != null && addLevels != 0) {
        int nextLevel = Math.max(1, Math.min(100, pokemon.getLevel() + addLevels));
        pokemon.setLevel(nextLevel);
      }
      if (addAspects != null && !addAspects.isEmpty()) {
        Set<String> merged = new HashSet<>(pokemon.getForcedAspects());
        merged.addAll(addAspects);
        pokemon.setForcedAspects(merged);
      }
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error applying interaction effect '{}'", ID, e);
    }
  }
}
