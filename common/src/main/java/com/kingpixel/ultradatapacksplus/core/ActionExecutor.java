package com.kingpixel.ultradatapacksplus.core;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.kingpixel.cobbleutils.Model.AdvancedItemChance;
import com.kingpixel.cobbleutils.Model.EconomyUse;
import com.kingpixel.cobbleutils.Model.Particle;
import com.kingpixel.cobbleutils.Model.Sound;
import com.kingpixel.cobbleutils.api.EconomyApi;
import com.kingpixel.cobbleutils.util.PlayerUtils;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Shared execution service for server-side datapack actions backed by CobbleUtils:
 * messages, commands, {@link Sound}, {@link Particle}, {@link AdvancedItemChance} rewards,
 * {@link EconomyUse} operations, and per-key cooldown tracking.
 */
public final class ActionExecutor {

  private static final Cache<String, Long> COOLDOWNS = Caffeine.newBuilder()
    .expireAfterWrite(24, TimeUnit.HOURS)
    .maximumSize(50_000)
    .build();

  private ActionExecutor() {
  }

  public static void sendMessage(@Nullable ServerPlayerEntity player, @Nullable String message) {
    sendMessage(player, message, Collections.emptyMap());
  }

  public static void sendMessage(
    @Nullable ServerPlayerEntity player,
    @Nullable String message,
    @NotNull Map<String, String> placeholders
  ) {
    if (player == null || message == null || message.isBlank()) {
      return;
    }
    try {
      String resolved = applyPlaceholders(message, player, placeholders);
      PlayerUtils.sendMessage(player, resolved, UltraDatapacksPlus.lang.getPrefix());
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed sending message to player '{}'", player.getName().getString(), e);
    }
  }

  public static void playSound(@Nullable ServerPlayerEntity player, @Nullable Sound sound) {
    if (player == null || sound == null || sound.getSound() == null || sound.getSound().isBlank()) {
      return;
    }
    try {
      sound.start(player);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed playing CobbleUtils Sound '{}' for player '{}'", sound.getSound(), player.getName().getString(), e);
    }
  }

  public static void spawnParticle(@Nullable ServerPlayerEntity player, @Nullable Particle particle) {
    if (player == null || particle == null || particle.getParticle() == null || particle.getParticle().isBlank()) {
      return;
    }
    try {
      particle.sendParticles(player, player);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed spawning CobbleUtils Particle '{}' for player '{}'", particle.getParticle(), player.getName().getString(), e);
    }
  }

  public static void giveRewards(@Nullable ServerPlayerEntity player, @Nullable AdvancedItemChance rewards) {
    if (player == null || rewards == null) {
      return;
    }
    try {
      rewards.giveRewards(player);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Failed giving CobbleUtils AdvancedItemChance rewards to player '{}'", player.getName().getString(), e);
    }
  }

  public static void executeHook(
    @Nullable ActionHook hook,
    @Nullable ServerPlayerEntity player,
    @NotNull Map<String, String> placeholders
  ) {
    if (hook == null || hook.isEmpty()) {
      return;
    }
    if (hook.getChance() <= 0.0 || (hook.getChance() < 1.0 && ThreadLocalRandom.current().nextDouble() >= hook.getChance())) {
      return;
    }
    if (hook.getMessages() != null) {
      for (String message : hook.getMessages()) {
        sendMessage(player, message, placeholders);
      }
    }
    playSound(player, hook.getParsedSound());
    spawnParticle(player, hook.getParsedParticle());
    giveRewards(player, hook.getParsedRewards());
    if (hook.getEconomyReward() > 0.0 && player != null) {
      depositEconomy(player, hook.getEconomyReward(), hook.getResolvedEconomy());
    }
    runCommands(hook.getCommands(), player, placeholders);
  }

  public static void runCommands(
    @Nullable List<String> commands,
    @Nullable ServerPlayerEntity player,
    @NotNull Map<String, String> placeholders
  ) {
    if (commands == null || commands.isEmpty()) {
      return;
    }
    MinecraftServer server = player != null ? player.getServer() : UltraDatapacksPlus.server;
    if (server == null) {
      return;
    }
    ServerCommandSource console = server.getCommandSource().withSilent();
    for (String raw : commands) {
      if (raw == null || raw.isBlank()) {
        continue;
      }
      String resolved = applyPlaceholders(raw, player, placeholders);
      try {
        if (resolved.startsWith("player:") && player != null) {
          String playerCmd = resolved.substring("player:".length()).trim();
          server.getCommandManager().executeWithPrefix(player.getCommandSource(), playerCmd);
        } else {
          String consoleCmd = resolved.startsWith("console:")
            ? resolved.substring("console:".length()).trim()
            : resolved;
          server.getCommandManager().executeWithPrefix(console, consoleCmd);
        }
      } catch (Exception e) {
        UltraDatapacksPlus.LOGGER.error("Failed executing datapack command '{}'", resolved, e);
      }
    }
  }

  public static boolean chargeEconomy(@NotNull ServerPlayerEntity player, double amount, @NotNull EconomyUse economy) {
    if (!Double.isFinite(amount) || amount <= 0.0) {
      return true;
    }
    try {
      return EconomyApi.hasEnoughMoney(player.getUuid(), BigDecimal.valueOf(amount), economy, true);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error(
        "Failed charging economy ({} {} via '{}') for player '{}'",
        amount,
        economy.getCurrency(),
        economy.getEconomyId(),
        player.getName().getString(),
        e
      );
      return false;
    }
  }

  public static boolean chargeEconomy(
    @NotNull ServerPlayerEntity player,
    double amount,
    @Nullable String economyId,
    @Nullable String currency
  ) {
    return chargeEconomy(player, amount, buildEconomyUse(economyId, currency));
  }

  public static boolean hasEconomy(@NotNull ServerPlayerEntity player, double amount, @NotNull EconomyUse economy) {
    if (!Double.isFinite(amount) || amount <= 0.0) {
      return true;
    }
    try {
      return EconomyApi.hasEnoughMoney(player.getUuid(), BigDecimal.valueOf(amount), economy, false);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error(
        "Failed checking economy balance ({} {} via '{}') for player '{}'",
        amount,
        economy.getCurrency(),
        economy.getEconomyId(),
        player.getName().getString(),
        e
      );
      return false;
    }
  }

  public static boolean hasEconomy(
    @NotNull ServerPlayerEntity player,
    double amount,
    @Nullable String economyId,
    @Nullable String currency
  ) {
    return hasEconomy(player, amount, buildEconomyUse(economyId, currency));
  }

  public static boolean depositEconomy(@NotNull ServerPlayerEntity player, double amount, @NotNull EconomyUse economy) {
    if (!Double.isFinite(amount) || amount <= 0.0) {
      return true;
    }
    try {
      return EconomyApi.addMoney(player.getUuid(), BigDecimal.valueOf(amount), economy);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error(
        "Failed depositing economy ({} {} via '{}') for player '{}'",
        amount,
        economy.getCurrency(),
        economy.getEconomyId(),
        player.getName().getString(),
        e
      );
      return false;
    }
  }

  public static boolean depositEconomy(
    @NotNull ServerPlayerEntity player,
    double amount,
    @Nullable String economyId,
    @Nullable String currency
  ) {
    return depositEconomy(player, amount, buildEconomyUse(economyId, currency));
  }

  public static long getRemainingCooldownSeconds(@NotNull String key) {
    Long expiresAt = COOLDOWNS.getIfPresent(key);
    if (expiresAt == null) {
      return 0L;
    }
    long remainingMs = expiresAt - System.currentTimeMillis();
    return remainingMs > 0 ? (remainingMs + 999L) / 1000L : 0L;
  }

  public static void setCooldownSeconds(@NotNull String key, long seconds) {
    if (seconds <= 0L) {
      return;
    }
    COOLDOWNS.put(key, System.currentTimeMillis() + (seconds * 1000L));
  }

  public static void clearCooldowns() {
    COOLDOWNS.invalidateAll();
  }

  private static EconomyUse buildEconomyUse(@Nullable String economyId, @Nullable String currency) {
    String resolvedEconomy = (economyId != null && !economyId.isBlank()) ? economyId : "impactor";
    String resolvedCurrency = (currency != null && !currency.isBlank()) ? currency : "dollars";
    return new EconomyUse(resolvedEconomy, resolvedCurrency);
  }

  private static String applyPlaceholders(
    String template,
    @Nullable ServerPlayerEntity player,
    Map<String, String> placeholders
  ) {
    String result = template;
    if (player != null) {
      result = result.replace("%player%", player.getName().getString());
    }
    for (Map.Entry<String, String> entry : placeholders.entrySet()) {
      result = result.replace(entry.getKey(), entry.getValue());
    }
    return result;
  }
}
