package com.kingpixel.ultradatapacksplus.modules.drops;

import com.cobblemon.mod.common.api.drop.DropEntry;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.DatapackRule;
import com.kingpixel.ultradatapacksplus.core.RuleEngine;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Native Cobblemon {@link DropEntry} ({@code ultradatapacksplus:action}) usable directly inside
 * {@code species/*.json} and {@code species_additions/*.json} {@code drops.entries[]}.
 * Evaluates composable {@link DatapackRule}s (CobbleUtils conditions, economy, cooldowns,
 * fail_chance, on_success) and optionally spawns an item drop when preconditions pass.
 */
@Getter
@Setter
public class ActionDropEntry implements DropEntry {

  public static final String ID = UltraDatapacksPlus.MOD_ID + ":action";

  private float percentage = 100.0f;
  private int quantity = 1;
  private int maxSelectableTimes = 1;

  /** Optional item identifier dropped in the world if all rules pass (e.g. "minecraft:diamond"). */
  @Nullable
  private String item;

  /** Composable rules evaluated against the player who triggered the drop. */
  @Nullable
  private List<DatapackRule> rules = Collections.emptyList();

  private transient boolean validated;

  @Override
  public float getPercentage() {
    return percentage;
  }

  @Override
  public int getQuantity() {
    return Math.max(1, quantity);
  }

  @Override
  public int getMaxSelectableTimes() {
    return Math.max(1, maxSelectableTimes);
  }

  @Override
  public void drop(
    @Nullable LivingEntity entity,
    @NotNull ServerWorld world,
    @NotNull Vec3d pos,
    @Nullable ServerPlayerEntity player
  ) {
    if (!UltraDatapacksPlus.config.getModules().isDrops() || player == null) {
      return;
    }
    try {
      String species = (entity instanceof PokemonEntity pe && pe.getPokemon() != null)
        ? pe.getPokemon().getSpecies().getName()
        : "pokemon";
      String context = ID + ":" + species.toLowerCase();
      if (!validated) {
        validated = true;
        RuleEngine.validate(rules, context);
      }

      Map<String, String> placeholders = Map.of(
        "%pokemon%", species,
        "%species%", species.toLowerCase()
      );

      if (RuleEngine.evaluate(rules, player, context, placeholders) != RuleEngine.EvaluationResult.PASSED) {
        return;
      }

      spawnOptionalItem(world, pos);
      RuleEngine.runSuccessHooks(rules, player, placeholders);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error executing ActionDropEntry '{}'", ID, e);
    }
  }

  private void spawnOptionalItem(ServerWorld world, Vec3d pos) {
    if (item == null || item.isBlank()) {
      return;
    }
    Identifier id = Identifier.tryParse(item.trim());
    if (id == null) {
      UltraDatapacksPlus.LOGGER.warn("Invalid item ID '{}' in ActionDropEntry.", item);
      return;
    }
    Item resolved = Registries.ITEM.get(id);
    if (resolved == null) {
      return;
    }
    ItemStack stack = new ItemStack(resolved, getQuantity());
    if (!stack.isEmpty()) {
      world.spawnEntity(new ItemEntity(world, pos.x, pos.y, pos.z, stack));
    }
  }
}
