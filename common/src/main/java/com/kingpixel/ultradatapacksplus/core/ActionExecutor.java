package com.kingpixel.ultradatapacksplus.core;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.kingpixel.cobbleutils.Model.EconomyUse;
import com.kingpixel.cobbleutils.api.EconomyApi;
import com.kingpixel.cobbleutils.util.PlayerUtils;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Shared execution service for server-side datapack actions: commands, messages,
 * CobbleUtils economy operations, and per-key cooldown tracking.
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
    String resolved = applyPlaceholders(message, player, placeholders);
    PlayerUtils.sendMessage(player, resolved, UltraDatapacksPlus.lang.getPrefix());
  }

  public static void playSound(
    @Nullable ServerPlayerEntity player,
    @Nullable String soundId,
    float volume,
    float pitch
  ) {
    if (player == null || soundId == null || soundId.isBlank()) {
      return;
    }
    Identifier id = Identifier.tryParse(soundId.trim());
    if (id == null) {
      UltraDatapacksPlus.LOGGER.warn("Invalid sound identifier '{}' in ActionHook.", soundId);
      return;
    }
    player.playSoundToPlayer(SoundEvent.of(id), SoundCategory.PLAYERS, volume, pitch);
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
    if (hook.getSound() != null && !hook.getSound().isBlank()) {
      playSound(player, hook.getSound(), hook.getSoundVolume(), hook.getSoundPitch());
    }
    if (hook.getEconomyReward() > 0.0 && player != null) {
      depositEconomy(player, hook.getEconomyReward(), hook.getEconomyId(), hook.getCurrency());
    }
    runCommands(hook.getCommands(), player, placeholders);
  }

  public static void executeHooks(
    @Nullable List<ActionHook> hooks,
    @Nullable ServerPlayerEntity player,
    @NotNull Map<String, String> placeholders
  ) {
    if (hooks == null || hooks.isEmpty()) {
      return;
    }
    for (ActionHook hook : hooks) {
      executeHook(hook, player, placeholders);
    }
  }

  public static void executeHookWithFallback(
    @Nullable ActionHook hook,
    @Nullable String fallbackMessage,
    @Nullable ServerPlayerEntity player,
    @NotNull Map<String, String> placeholders
  ) {
    if (hook != null && !hook.isEmpty()) {
      executeHook(hook, player, placeholders);
      return;
    }
    sendMessage(player, fallbackMessage, placeholders);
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

  public static boolean chargeEconomy(
    @NotNull ServerPlayerEntity player,
    double amount,
    @Nullable String economyId,
    @Nullable String currency
  ) {
    if (amount <= 0.0) {
      return true;
    }
    EconomyUse economy = buildEconomyUse(economyId, currency);
    return EconomyApi.hasEnoughMoney(player.getUuid(), BigDecimal.valueOf(amount), economy, true);
  }

  public static boolean hasEconomy(
    @NotNull ServerPlayerEntity player,
    double amount,
    @Nullable String economyId,
    @Nullable String currency
  ) {
    if (amount <= 0.0) {
      return true;
    }
    EconomyUse economy = buildEconomyUse(economyId, currency);
    return EconomyApi.hasEnoughMoney(player.getUuid(), BigDecimal.valueOf(amount), economy, false);
  }

  public static boolean depositEconomy(
    @NotNull ServerPlayerEntity player,
    double amount,
    @Nullable String economyId,
    @Nullable String currency
  ) {
    if (amount <= 0.0) {
      return true;
    }
    EconomyUse economy = buildEconomyUse(economyId, currency);
    return EconomyApi.addMoney(player.getUuid(), BigDecimal.valueOf(amount), economy);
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
