package com.kingpixel.ultradatapacksplus.modules.fossils;

import com.cobblemon.mod.common.api.fossil.Fossil;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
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
   * Validates player conditions and economy cost before extracting a revived fossil.
   *
   * @return {@code true} if extraction may proceed, {@code false} if denied
   */
  public static boolean checkAndChargePlayer(
    @NotNull FossilExtension ext,
    @NotNull ServerPlayerEntity player
  ) {
    if (!ConditionJsonHelper.check(ext.getParsedConditions(), player, "Fossil:" + ext.getFossil())) {
      String msg = ext.getDenyMessage() != null && !ext.getDenyMessage().isBlank()
        ? ext.getDenyMessage()
        : UltraDatapacksPlus.lang.getFossilConditionDenied();
      ActionExecutor.sendMessage(player, msg);
      return false;
    }

    if (ext.getEconomyCost() > 0.0) {
      boolean charged = ActionExecutor.chargeEconomy(player, ext.getEconomyCost(), ext.getEconomyId(), ext.getCurrency());
      if (!charged) {
        String msg = UltraDatapacksPlus.lang.getFossilInsufficientFunds()
          .replace("%cost%", String.valueOf(ext.getEconomyCost()))
          .replace("%currency%", ext.getCurrency() != null ? ext.getCurrency() : "");
        ActionExecutor.sendMessage(player, msg);
        return false;
      }
    }

    return true;
  }

  /**
   * Rolls the configured failure chance and triggers failure feedback/commands if failed.
   *
   * @return {@code true} if revival failed
   */
  public static boolean rollFailure(
    @NotNull FossilExtension ext,
    @NotNull ServerPlayerEntity player
  ) {
    if (ext.getFailChance() <= 0.0) {
      return false;
    }
    if (ThreadLocalRandom.current().nextDouble() >= ext.getFailChance()) {
      return false;
    }
    String msg = ext.getFailMessage() != null && !ext.getFailMessage().isBlank()
      ? ext.getFailMessage()
      : UltraDatapacksPlus.lang.getFossilRevivalFailed();
    ActionExecutor.sendMessage(player, msg);
    ActionExecutor.runCommands(ext.getFailCommands(), player, Map.of("%fossil%", ext.getFossil()));
    return true;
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
   * Runs post-revival commands on successful fossil extraction.
   */
  public static void runSuccessActions(
    @NotNull FossilExtension ext,
    @NotNull ServerPlayerEntity player,
    @NotNull String pokemonName
  ) {
    ActionExecutor.runCommands(
      ext.getCommands(),
      player,
      Map.of("%fossil%", ext.getFossil(), "%pokemon%", pokemonName)
    );
  }
}
