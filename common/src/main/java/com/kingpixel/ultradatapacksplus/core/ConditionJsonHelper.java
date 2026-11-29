package com.kingpixel.ultradatapacksplus.core;

import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.cobbleutils.api.ConditionApi;
import com.kingpixel.cobbleutils.util.UtilsFile;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

/**
 * Shared utility for lazily deserializing and evaluating CobbleUtils {@link Condition}
 * payloads embedded inside Cobblemon datapack JSON files.
 */
public final class ConditionJsonHelper {

  private static final Type CONDITION_LIST_TYPE = new TypeToken<List<Condition>>() {}.getType();

  private ConditionJsonHelper() {
  }

  /**
   * Parses a raw JSON element (either an array of conditions or a single condition object)
   * using CobbleUtils' polymorphic Gson instance.
   *
   * @param raw     the raw JSON element
   * @param context descriptive label for error logs
   * @return parsed list of conditions (never null)
   */
  public static @NotNull List<Condition> parse(@Nullable JsonElement raw, @NotNull String context) {
    if (raw == null || raw.isJsonNull()) {
      return Collections.emptyList();
    }
    try {
      if (raw.isJsonArray()) {
        List<Condition> list = UtilsFile.getGson().fromJson(raw, CONDITION_LIST_TYPE);
        return list != null ? list : Collections.emptyList();
      }
      if (raw.isJsonObject()) {
        Condition single = UtilsFile.getGson().fromJson(raw, Condition.class);
        return single != null ? Collections.singletonList(single) : Collections.emptyList();
      }
      UltraDatapacksPlus.LOGGER.error(
        "[{}] Invalid 'conditions' JSON structure: expected array or object, found {}",
        context,
        raw
      );
      return Collections.emptyList();
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error(
        "[{}] Failed to parse CobbleUtils conditions JSON: {}",
        context,
        raw,
        e
      );
      return Collections.emptyList();
    }
  }

  /**
   * Evaluates a parsed condition list against a player safely.
   *
   * @param conditions parsed conditions
   * @param player     target player
   * @param context    descriptive label for error logs
   * @return {@code true} if empty or all conditions pass, {@code false} otherwise
   */
  public static boolean check(
    @NotNull List<Condition> conditions,
    @Nullable ServerPlayerEntity player,
    @NotNull String context
  ) {
    if (conditions.isEmpty()) {
      return true;
    }
    if (player == null) {
      return false;
    }
    try {
      return ConditionApi.check(conditions, player);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error(
        "[{}] Error evaluating conditions for player '{}'",
        context,
        player.getName().getString(),
        e
      );
      return false;
    }
  }
}
