package com.kingpixel.ultradatapacksplus.modules.spawning;

import com.cobblemon.mod.common.api.spawning.condition.AppendageCondition;
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition;
import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * Cobblemon {@link AppendageCondition} injecting CobbleUtils conditions and real-world calendar
 * gates directly into any Cobblemon spawn JSON without creating custom condition subtypes.
 */
public class UltraSpawningAppendage implements AppendageCondition {

  /** CobbleUtils conditions evaluated against the spawning player (or nearest player within radius). */
  public JsonElement ultraConditions;

  /** Search radius for finding the nearest player when spawn cause is not a player. */
  public Double ultraPlayerRadius;

  /** Optional inclusive start date (YYYY-MM-DD) for seasonal event spawns. */
  public String ultraRealDateStart;

  /** Optional inclusive end date (YYYY-MM-DD) for seasonal event spawns. */
  public String ultraRealDateEnd;

  /** Optional allowed real-world days of week (e.g. ["SATURDAY", "SUNDAY"]). */
  public List<String> ultraDaysOfWeek;

  private transient List<Condition> parsedConditions;
  private transient LocalDate parsedStartDate;
  private transient LocalDate parsedEndDate;
  private transient boolean datesParsed;

  public UltraSpawningAppendage() {
  }

  @Override
  public boolean fits(@NotNull SpawnablePosition spawnablePosition) {
    if (!UltraDatapacksPlus.config.getModules().isSpawning()) {
      return true;
    }

    if (!matchesCalendar()) {
      return false;
    }

    if (ultraConditions == null || ultraConditions.isJsonNull()) {
      return true;
    }

    if (parsedConditions == null) {
      parsedConditions = ConditionJsonHelper.parse(ultraConditions, "UltraSpawningAppendage");
    }
    if (parsedConditions.isEmpty()) {
      return true;
    }

    ServerPlayerEntity player = resolvePlayer(spawnablePosition);
    if (player == null) {
      return false;
    }
    return ConditionJsonHelper.check(parsedConditions, player, "UltraSpawningAppendage");
  }

  private boolean matchesCalendar() {
    if (ultraRealDateStart == null && ultraRealDateEnd == null && (ultraDaysOfWeek == null || ultraDaysOfWeek.isEmpty())) {
      return true;
    }
    LocalDate today = LocalDate.now();
    if (!datesParsed) {
      datesParsed = true;
      parsedStartDate = tryParseDate(ultraRealDateStart);
      parsedEndDate = tryParseDate(ultraRealDateEnd);
    }
    if (parsedStartDate != null && today.isBefore(parsedStartDate)) {
      return false;
    }
    if (parsedEndDate != null && today.isAfter(parsedEndDate)) {
      return false;
    }
    if (ultraDaysOfWeek != null && !ultraDaysOfWeek.isEmpty()) {
      DayOfWeek currentDay = today.getDayOfWeek();
      boolean dayMatches = false;
      for (String allowed : ultraDaysOfWeek) {
        if (allowed != null && allowed.trim().equalsIgnoreCase(currentDay.name())) {
          dayMatches = true;
          break;
        }
      }
      if (!dayMatches) {
        return false;
      }
    }
    return true;
  }

  private ServerPlayerEntity resolvePlayer(SpawnablePosition position) {
    Entity causeEntity = position.getCause().getEntity();
    if (causeEntity instanceof ServerPlayerEntity causePlayer) {
      return causePlayer;
    }
    ServerWorld world = position.getWorld();
    BlockPos pos = position.getPosition();
    double radius = ultraPlayerRadius != null && ultraPlayerRadius > 0.0 ? ultraPlayerRadius : 64.0;
    double maxDistSq = radius * radius;
    ServerPlayerEntity closest = null;
    double bestDistSq = maxDistSq;
    for (ServerPlayerEntity candidate : world.getPlayers()) {
      double distSq = candidate.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
      if (distSq <= bestDistSq) {
        bestDistSq = distSq;
        closest = candidate;
      }
    }
    return closest;
  }

  private static LocalDate tryParseDate(String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return LocalDate.parse(raw.trim());
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.warn("Invalid date '{}' in UltraSpawningAppendage (expected YYYY-MM-DD).", raw);
      return null;
    }
  }
}
