package com.kingpixel.ultradatapacksplus.modules.interactions;

import com.cobblemon.mod.common.api.interaction.InteractionEffect;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Custom Cobblemon {@link InteractionEffect} ({@code ultradatapacksplus:command}) that runs
 * server/player commands with optional CobbleUtils conditions, economy cost, and cooldown.
 */
@Getter
@Setter
public class CommandInteractionEffect implements InteractionEffect {

  public static final String ID = UltraDatapacksPlus.MOD_ID + ":command";

  private List<String> commands = Collections.emptyList();
  private JsonElement conditions;
  private String denyMessage;
  private long cooldownSeconds = 0L;
  private String cooldownKey = "default";
  private double economyCost = 0.0;
  private String economyId = "impactor";
  private String currency = "dollars";

  private transient List<Condition> parsedConditions;

  @Override
  public void applyEffect(@NotNull PokemonEntity pokemon, @NotNull ServerPlayerEntity player) {
    if (!UltraDatapacksPlus.config.getModules().isInteractions()) {
      return;
    }
    if (parsedConditions == null) {
      parsedConditions = ConditionJsonHelper.parse(conditions, ID);
    }
    if (!ConditionJsonHelper.check(parsedConditions, player, ID)) {
      String msg = denyMessage != null && !denyMessage.isBlank()
        ? denyMessage
        : UltraDatapacksPlus.lang.getInteractionConditionDenied();
      ActionExecutor.sendMessage(player, msg);
      return;
    }

    String cdKey = "interaction:" + player.getUuid() + ":" + cooldownKey;
    long remaining = ActionExecutor.getRemainingCooldownSeconds(cdKey);
    if (remaining > 0L) {
      ActionExecutor.sendMessage(
        player,
        UltraDatapacksPlus.lang.getInteractionOnCooldown().replace("%seconds%", String.valueOf(remaining))
      );
      return;
    }

    if (economyCost > 0.0 && !ActionExecutor.chargeEconomy(player, economyCost, economyId, currency)) {
      return;
    }

    if (cooldownSeconds > 0L) {
      ActionExecutor.setCooldownSeconds(cdKey, cooldownSeconds);
    }

    String species = pokemon.getPokemon().getSpecies().getName();
    ActionExecutor.runCommands(
      commands,
      player,
      Map.of(
        "%pokemon%", species,
        "%species%", species.toLowerCase(),
        "%uuid%", pokemon.getPokemon().getUuid().toString()
      )
    );
  }
}
