package com.kingpixel.ultradatapacksplus.core;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * Reusable reactive action block executed when a module event occurs
 * (e.g. {@code onSuccess}, {@code onFail}, {@code onDeny}, {@code onCooldown}).
 * Encapsulates player messages, commands, sounds, and optional economy rewards
 * so any datapack module can compose rich outcomes without duplicating fields.
 */
@Data
public class ActionHook {

  /** Optional formatted chat messages sent to the player. Supports module placeholders. */
  private List<String> messages = Collections.emptyList();

  /** Optional console or {@code player:} commands executed when this hook triggers. */
  private List<String> commands = Collections.emptyList();

  /** Optional Minecraft sound event identifier (e.g. {@code "minecraft:entity.player.levelup"}). */
  private String sound;

  /** Volume for {@link #sound} (defaults to {@code 1.0}). */
  private float soundVolume = 1.0f;

  /** Pitch for {@link #sound} (defaults to {@code 1.0}). */
  private float soundPitch = 1.0f;

  /** Optional economy reward deposited to the player when this hook triggers. */
  private double economyReward = 0.0;

  /** Optional CobbleUtils economy provider ID for {@link #economyReward}. */
  private String economyId = "impactor";

  /** Optional currency name for {@link #economyReward}. */
  private String currency = "dollars";

  /** Execution probability in {@code [0.0, 1.0]}. Defaults to {@code 1.0} (always runs). */
  private double chance = 1.0;

  public boolean isEmpty() {
    boolean hasMessages = messages != null && !messages.isEmpty();
    boolean hasCommands = commands != null && !commands.isEmpty();
    boolean hasSound = sound != null && !sound.isBlank();
    boolean hasReward = economyReward > 0.0;
    return !hasMessages && !hasCommands && !hasSound && !hasReward;
  }
}
