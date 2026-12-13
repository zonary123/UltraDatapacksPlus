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

  private static final float MIN_SCALE = 0.1f;
  private static final float MAX_SCALE = 10.0f;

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
    if (!canExecute(entity, effect) || !rollChance(effect.getChance())) {
      return Unit.INSTANCE;
    }
    try {
      Pokemon pokemon = entity.getPokemon();
      for (PotentialAbility potential : pokemon.getForm().getAbilities()) {
        if (potential instanceof HiddenAbility) {
          pokemon.updateAbility(potential.getTemplate().create(true, potential.getPriority()));
          break;
        }
      }
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed applying bait effect '{}'", FORCE_HIDDEN_ABILITY, e);
    }
    return Unit.INSTANCE;
  }

  private Unit applyScaleModifier(PokemonEntity entity, SpawnBait.Effect effect) {
    if (!canExecute(entity, effect) || !rollChance(effect.getChance())) {
      return Unit.INSTANCE;
    }
    try {
      double multiplier = effect.getValue();
      if (Double.isFinite(multiplier) && multiplier > 0.0) {
        Pokemon pokemon = entity.getPokemon();
        float nextScale = (float) (pokemon.getScaleModifier() * multiplier);
        pokemon.setScaleModifier(Math.max(MIN_SCALE, Math.min(MAX_SCALE, nextScale)));
      }
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed applying bait effect '{}'", SCALE_MODIFIER, e);
    }
    return Unit.INSTANCE;
  }

  private Unit applyBonusLevels(PokemonEntity entity, SpawnBait.Effect effect) {
    if (!canExecute(entity, effect) || !rollChance(effect.getChance())) {
      return Unit.INSTANCE;
    }
    try {
      double rawValue = effect.getValue();
      if (Double.isFinite(rawValue)) {
        int bonus = (int) Math.round(rawValue);
        if (bonus != 0) {
          Pokemon pokemon = entity.getPokemon();
          int targetLevel = Math.max(1, Math.min(100, pokemon.getLevel() + bonus));
          pokemon.setLevel(targetLevel);
        }
      }
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed applying bait effect '{}'", BONUS_LEVELS, e);
    }
    return Unit.INSTANCE;
  }

  private Unit applyShinyChance(PokemonEntity entity, SpawnBait.Effect effect) {
    if (!canExecute(entity, effect) || !rollChance(effect.getChance())) {
      return Unit.INSTANCE;
    }
    try {
      entity.getPokemon().setShiny(true);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed applying bait effect '{}'", SHINY_CHANCE, e);
    }
    return Unit.INSTANCE;
  }

  private Unit applyAddAspect(PokemonEntity entity, SpawnBait.Effect effect) {
    if (!canExecute(entity, effect) || !rollChance(effect.getChance()) || effect.getSubcategory() == null) {
      return Unit.INSTANCE;
    }
    try {
      String aspect = effect.getSubcategory().getPath();
      if (aspect == null || aspect.isBlank()) {
        return Unit.INSTANCE;
      }
      Pokemon pokemon = entity.getPokemon();
      Set<String> forced = new HashSet<>(pokemon.getForcedAspects());
      forced.add(aspect);
      pokemon.setForcedAspects(forced);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed applying bait effect '{}'", ADD_ASPECT, e);
    }
    return Unit.INSTANCE;
  }

  private static boolean canExecute(PokemonEntity entity, SpawnBait.Effect effect) {
    return UltraDatapacksPlus.config.getModules().isBaits()
      && entity != null
      && entity.getPokemon() != null
      && effect != null;
  }

  private static boolean rollChance(double chance) {
    if (!Double.isFinite(chance) || chance <= 0.0) {
      return true;
    }
    if (chance >= 1.0) {
      return true;
    }
    return ThreadLocalRandom.current().nextDouble() < chance;
  }
}
