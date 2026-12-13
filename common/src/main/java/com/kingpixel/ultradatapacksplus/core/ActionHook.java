package com.kingpixel.ultradatapacksplus.core;

import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.AdvancedItemChance;
import com.kingpixel.cobbleutils.Model.EconomyUse;
import com.kingpixel.cobbleutils.Model.Particle;
import com.kingpixel.cobbleutils.Model.Sound;
import com.kingpixel.cobbleutils.util.UtilsFile;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import lombok.Data;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Reusable reactive action block executed when a module event occurs
 * ({@code onSuccess}, {@code onFail}, {@code onDeny}, {@code onCooldown}, {@code onInsufficientFunds}).
 * Integrates CobbleUtils native models directly: {@link Sound}, {@link Particle},
 * {@link EconomyUse}, and {@link AdvancedItemChance} (loot tables, animations, items, Pokemon, commands).
 */
@Data
public class ActionHook {

  /** Optional formatted chat messages sent to the player. Supports module placeholders. */
  @Nullable
  private List<String> messages = Collections.emptyList();

  /** Optional console or {@code player:} commands executed when this hook triggers. */
  @Nullable
  private List<String> commands = Collections.emptyList();

  /**
   * Optional CobbleUtils {@link Sound} object (or plain sound ID string, e.g.
   * {@code "minecraft:entity.player.levelup"}).
   */
  @Nullable
  private JsonElement sound;

  /** Optional CobbleUtils {@link Particle} payload spawned around the player. */
  @Nullable
  private JsonElement particle;

  /**
   * Optional CobbleUtils {@link AdvancedItemChance} payload (full loot tables, items,
   * Pokemon rewards, commands, animations, and permission-scaled reward counts).
   */
  @Nullable
  private JsonElement rewards;

  /** Optional currency amount deposited to the player when this hook triggers. */
  private double economyReward = 0.0;

  /** Optional CobbleUtils {@link EconomyUse} (defaults to impactor / dollars). */
  @Nullable
  private EconomyUse economy;

  /** Execution probability in {@code [0.0, 1.0]}. Defaults to {@code 1.0} (always runs). */
  private double chance = 1.0;

  private transient Sound parsedSound;
  private transient boolean soundParsed;
  private transient Particle parsedParticle;
  private transient boolean particleParsed;
  private transient AdvancedItemChance parsedRewards;
  private transient boolean rewardsParsed;

  public boolean isEmpty() {
    boolean hasMessages = messages != null && !messages.isEmpty();
    boolean hasCommands = commands != null && !commands.isEmpty();
    boolean hasSound = sound != null && !sound.isJsonNull();
    boolean hasParticle = particle != null && !particle.isJsonNull();
    boolean hasRewards = rewards != null && !rewards.isJsonNull();
    boolean hasRewardMoney = economyReward > 0.0;
    return !hasMessages && !hasCommands && !hasSound && !hasParticle && !hasRewards && !hasRewardMoney;
  }

  public @Nullable Sound getParsedSound() {
    if (!soundParsed) {
      soundParsed = true;
      if (sound != null && !sound.isJsonNull()) {
        try {
          if (sound.isJsonPrimitive()) {
            String raw = sound.getAsString();
            if (raw != null && !raw.isBlank()) {
              parsedSound = new Sound(raw.trim());
            }
          } else if (sound.isJsonObject()) {
            parsedSound = UtilsFile.getGson().fromJson(sound, Sound.class);
          }
        } catch (Exception e) {
          UltraDatapacksPlus.LOGGER.warn("Failed to parse CobbleUtils Sound in ActionHook: {}", sound, e);
        }
      }
    }
    return parsedSound;
  }

  public @Nullable Particle getParsedParticle() {
    if (!particleParsed) {
      particleParsed = true;
      if (particle != null && !particle.isJsonNull()) {
        try {
          if (particle.isJsonPrimitive()) {
            String raw = particle.getAsString();
            if (raw != null && !raw.isBlank()) {
              parsedParticle = new Particle(raw.trim());
            }
          } else if (particle.isJsonObject()) {
            parsedParticle = UtilsFile.getGson().fromJson(particle, Particle.class);
          }
        } catch (Exception e) {
          UltraDatapacksPlus.LOGGER.warn("Failed to parse CobbleUtils Particle in ActionHook: {}", particle, e);
        }
      }
    }
    return parsedParticle;
  }

  public @Nullable AdvancedItemChance getParsedRewards() {
    if (!rewardsParsed) {
      rewardsParsed = true;
      if (rewards != null && rewards.isJsonObject()) {
        try {
          parsedRewards = UtilsFile.getGson().fromJson(rewards, AdvancedItemChance.class);
        } catch (Exception e) {
          UltraDatapacksPlus.LOGGER.error("Failed to parse CobbleUtils AdvancedItemChance in ActionHook.", e);
        }
      }
    }
    return parsedRewards;
  }

  public EconomyUse getResolvedEconomy() {
    if (economy != null && economy.getEconomyId() != null && !economy.getEconomyId().isBlank()) {
      return economy;
    }
    return new EconomyUse("impactor", "dollars");
  }
}
