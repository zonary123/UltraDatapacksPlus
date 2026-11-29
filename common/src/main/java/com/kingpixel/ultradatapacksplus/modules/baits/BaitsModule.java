package com.kingpixel.ultradatapacksplus.modules.baits;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.fishing.SpawnBait;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;
import kotlin.Unit;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Module registering custom server-side {@link SpawnBait.Effects} handlers.
 * Unmodified clients safely sync custom {@code ResourceLocation} bait effect types.
 */
public final class BaitsModule implements DatapackModule {

  public static final Identifier FORCE_HIDDEN_ABILITY = Identifier.of(UltraDatapacksPlus.MOD_ID, "force_hidden_ability");
  public static final Identifier SCALE_MODIFIER = Identifier.of(UltraDatapacksPlus.MOD_ID, "scale_modifier");
  public static final Identifier BONUS_LEVELS = Identifier.of(UltraDatapacksPlus.MOD_ID, "bonus_levels");
  public static final Identifier SHINY_CHANCE = Identifier.of(UltraDatapacksPlus.MOD_ID, "shiny_chance");
  public static final Identifier ADD_ASPECT = Identifier.of(UltraDatapacksPlus.MOD_ID, "add_aspect");

  @Override
  public String getId() {
    return "baits";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isBaits();
  }

  @Override
  public void register() {
    CobblemonEvents.BAIT_EFFECT_REGISTRATION.subscribe(Priority.NORMAL, event -> {
      event.getFunctions().put(FORCE_HIDDEN_ABILITY, this::applyForceHiddenAbility);
      event.getFunctions().put(SCALE_MODIFIER, this::applyScaleModifier);
      event.getFunctions().put(BONUS_LEVELS, this::applyBonusLevels);
      event.getFunctions().put(SHINY_CHANCE, this::applyShinyChance);
      event.getFunctions().put(ADD_ASPECT, this::applyAddAspect);
      return Unit.INSTANCE;
    });

    // Also register directly in case Cobblemon already ran setupEffects() before this mod initialized.
    SpawnBait.Effects.INSTANCE.registerEffect(FORCE_HIDDEN_ABILITY, this::applyForceHiddenAbility);
    SpawnBait.Effects.INSTANCE.registerEffect(SCALE_MODIFIER, this::applyScaleModifier);
    SpawnBait.Effects.INSTANCE.registerEffect(BONUS_LEVELS, this::applyBonusLevels);
    SpawnBait.Effects.INSTANCE.registerEffect(SHINY_CHANCE, this::applyShinyChance);
    SpawnBait.Effects.INSTANCE.registerEffect(ADD_ASPECT, this::applyAddAspect);
  }

  private Unit applyForceHiddenAbility(PokemonEntity entity, SpawnBait.Effect effect) {
    if (!rollChance(effect.getChance())) {
      return Unit.INSTANCE;
    }
    Pokemon pokemon = entity.getPokemon();
    for (PotentialAbility potential : pokemon.getForm().getAbilities()) {
      if (potential instanceof HiddenAbility) {
        pokemon.updateAbility(potential.getTemplate().create(true, potential.getPriority()));
        break;
      }
    }
    return Unit.INSTANCE;
  }

  private Unit applyScaleModifier(PokemonEntity entity, SpawnBait.Effect effect) {
    if (!rollChance(effect.getChance())) {
      return Unit.INSTANCE;
    }
    double multiplier = effect.getValue();
    if (multiplier > 0.0) {
      Pokemon pokemon = entity.getPokemon();
      pokemon.setScaleModifier((float) (pokemon.getScaleModifier() * multiplier));
    }
    return Unit.INSTANCE;
  }

  private Unit applyBonusLevels(PokemonEntity entity, SpawnBait.Effect effect) {
    if (!rollChance(effect.getChance())) {
      return Unit.INSTANCE;
    }
    int bonus = (int) Math.round(effect.getValue());
    if (bonus != 0) {
      Pokemon pokemon = entity.getPokemon();
      int targetLevel = Math.max(1, Math.min(100, pokemon.getLevel() + bonus));
      pokemon.setLevel(targetLevel);
    }
    return Unit.INSTANCE;
  }

  private Unit applyShinyChance(PokemonEntity entity, SpawnBait.Effect effect) {
    if (rollChance(effect.getChance())) {
      entity.getPokemon().setShiny(true);
    }
    return Unit.INSTANCE;
  }

  private Unit applyAddAspect(PokemonEntity entity, SpawnBait.Effect effect) {
    if (!rollChance(effect.getChance()) || effect.getSubcategory() == null) {
      return Unit.INSTANCE;
    }
    String aspect = effect.getSubcategory().getPath();
    if (aspect == null || aspect.isBlank()) {
      return Unit.INSTANCE;
    }
    Pokemon pokemon = entity.getPokemon();
    Set<String> forced = new HashSet<>(pokemon.getForcedAspects());
    forced.add(aspect);
    pokemon.setForcedAspects(forced);
    return Unit.INSTANCE;
  }

  private static boolean rollChance(double chance) {
    if (chance <= 0.0) {
      return true;
    }
    return ThreadLocalRandom.current().nextDouble() < chance;
  }
}
