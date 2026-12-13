package com.kingpixel.ultradatapacksplus.modules.interactions;

import com.cobblemon.mod.common.api.interaction.InteractionEffect;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import com.kingpixel.ultradatapacksplus.core.DatapackRule;
import com.kingpixel.ultradatapacksplus.core.RuleEngine;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Custom Cobblemon {@link InteractionEffect} ({@code ultradatapacksplus:command}) that runs
 * commands backed by composable {@link DatapackRule} entries (condition, economy, cooldown,
 * fail_chance, and on_success).
 */
@Getter
@Setter
public class CommandInteractionEffect implements InteractionEffect {

  public static final String ID = UltraDatapacksPlus.MOD_ID + ":command";

  @Nullable
  private List<String> commands = Collections.emptyList();

  @Nullable
  private List<DatapackRule> rules = Collections.emptyList();

  private transient boolean validated;

  @Override
  public void applyEffect(@NotNull PokemonEntity pokemon, @NotNull ServerPlayerEntity player) {
    if (!UltraDatapacksPlus.config.getModules().isInteractions() || pokemon.getPokemon() == null) {
      return;
    }
    try {
      String species = pokemon.getPokemon().getSpecies().getName();
      String context = ID + ":" + species.toLowerCase();
      if (!validated) {
        validated = true;
        RuleEngine.validate(rules, context);
      }

      Map<String, String> placeholders = Map.of(
        "%pokemon%", species,
        "%species%", species.toLowerCase(),
        "%uuid%", pokemon.getPokemon().getUuid().toString()
      );

      if (RuleEngine.evaluate(rules, player, context, placeholders) != RuleEngine.EvaluationResult.PASSED) {
        return;
      }

      ActionExecutor.runCommands(commands, player, placeholders);
      RuleEngine.runSuccessHooks(rules, player, placeholders);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error applying interaction effect '{}'", ID, e);
    }
  }
}
