package com.kingpixel.ultradatapacksplus.modules.fossils;

import com.cobblemon.mod.common.api.fossil.Fossil;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.RuleEngine;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Evaluates {@link FossilExtension} rules during fossil machine startup and specimen extraction.
 */
public final class FossilExtensionService {

  private FossilExtensionService() {
  }

  @Nullable
  public static FossilExtension getExtension(@Nullable Fossil fossil) {
    if (fossil == null || !UltraDatapacksPlus.config.getModules().isFossils()) {
      return null;
    }
    return FossilExtensionRegistry.getByFossilId(fossil.getIdentifier());
  }

  /**
   * Validates all gating rules (conditions, cooldowns, economy) before extracting a revived fossil.
   *
   * @return {@code true} if extraction may proceed, {@code false} if denied
   */
  public static boolean checkAndChargePlayer(
    @NotNull FossilExtension ext,
    @NotNull ServerPlayerEntity player
  ) {
    String fossilId = ext.getFossil() != null ? ext.getFossil() : "";
    return RuleEngine.checkPreconditions(
      ext.getRules(),
      player,
      "Fossil:" + fossilId,
      Map.of("%fossil%", fossilId)
    );
  }

  /**
   * Evaluates all {@code fail_chance} rules and executes {@code onFail} (or defaults) if triggered.
   *
   * @return {@code true} if revival failed
   */
  public static boolean rollFailure(
    @NotNull FossilExtension ext,
    @NotNull ServerPlayerEntity player
  ) {
    String fossilId = ext.getFossil() != null ? ext.getFossil() : "";
    return RuleEngine.rollFailures(
      ext.getRules(),
      player,
      Map.of("%fossil%", fossilId)
    );
  }

  /**
   * Selects a weighted {@link PokemonProperties} from the extension's pool, or returns the fallback.
   */
  @NotNull
  public static PokemonProperties resolveResultProperties(
    @NotNull FossilExtension ext,
    @NotNull PokemonProperties fallback
  ) {
    List<FossilExtension.WeightedResult> pool = ext.getResults();
    if (pool == null || pool.isEmpty()) {
      return fallback;
    }

    double totalWeight = 0.0;
    for (FossilExtension.WeightedResult entry : pool) {
      if (entry != null && entry.getWeight() > 0.0 && entry.getProperties() != null && !entry.getProperties().isBlank()) {
        totalWeight += entry.getWeight();
      }
    }
    if (totalWeight <= 0.0) {
      return fallback;
    }

    double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
    double cumulative = 0.0;
    for (FossilExtension.WeightedResult entry : pool) {
      if (entry == null || entry.getWeight() <= 0.0 || entry.getProperties() == null || entry.getProperties().isBlank()) {
        continue;
      }
      cumulative += entry.getWeight();
      if (roll < cumulative) {
        return PokemonProperties.Companion.parse(entry.getProperties());
      }
    }
    return fallback;
  }

  /**
   * Executes all {@code on_success} rules on successful fossil extraction.
   */
  public static void runSuccessActions(
    @NotNull FossilExtension ext,
    @NotNull ServerPlayerEntity player,
    @NotNull String pokemonName
  ) {
    String fossilId = ext.getFossil() != null ? ext.getFossil() : "";
    RuleEngine.runSuccessHooks(
      ext.getRules(),
      player,
      Map.of("%fossil%", fossilId, "%pokemon%", pokemonName)
    );
  }
}
