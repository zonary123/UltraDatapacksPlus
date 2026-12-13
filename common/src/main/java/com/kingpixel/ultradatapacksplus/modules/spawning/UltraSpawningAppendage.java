package com.kingpixel.ultradatapacksplus.modules.spawning;

import com.cobblemon.mod.common.api.spawning.condition.AppendageCondition;
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition;
import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import com.kingpixel.ultradatapacksplus.core.DateCache;
import com.kingpixel.ultradatapacksplus.core.MinecraftCalendar;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/**
 * Cobblemon {@link AppendageCondition} injecting CobbleUtils conditions and real-world calendar
 * gates directly into any Cobblemon spawn JSON without creating custom condition subtypes.
 * Optimized for hot-path spawning with cached date/day bitmasks and defensive fault handling.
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

  /** Optional allowed 1-indexed in-game Minecraft months (uses config.calendar.daysPerMonth/monthsPerYear). */
  public List<Integer> ultraMinecraftMonths;

  private transient List<Condition> parsedConditions;
  private transient LocalDate parsedStartDate;
  private transient LocalDate parsedEndDate;
  private transient EnumSet<DayOfWeek> parsedDaysOfWeek;
  private transient long parsedMinecraftMonthMask;
  private transient boolean calendarInitialized;
  private transient boolean hasCalendarGate;

  public UltraSpawningAppendage() {
  }

  @Override
  public boolean fits(@NotNull SpawnablePosition spawnablePosition) {
    if (!UltraDatapacksPlus.config.getModules().isSpawning()) {
      return true;
    }

    try {
      if (!calendarInitialized) {
        initCalendar();
      }
      if (hasCalendarGate && !matchesCalendar(spawnablePosition)) {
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
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error evaluating UltraSpawningAppendage; allowing spawn by default.", e);
      return true;
    }
  }

  private void initCalendar() {
    calendarInitialized = true;
    parsedStartDate = tryParseDate(ultraRealDateStart);
    parsedEndDate = tryParseDate(ultraRealDateEnd);
    if (ultraDaysOfWeek != null && !ultraDaysOfWeek.isEmpty()) {
      EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
      for (String raw : ultraDaysOfWeek) {
        if (raw == null || raw.isBlank()) {
          continue;
        }
        try {
          days.add(DayOfWeek.valueOf(raw.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
          UltraDatapacksPlus.LOGGER.warn("Invalid day '{}' in UltraSpawningAppendage.ultraDaysOfWeek.", raw);
        }
      }
      if (!days.isEmpty()) {
        parsedDaysOfWeek = days;
      }
    }
    if (ultraMinecraftMonths != null && !ultraMinecraftMonths.isEmpty()) {
      long mask = 0L;
      for (Integer m : ultraMinecraftMonths) {
        if (m != null && m >= 1 && m <= 62) {
          mask |= (1L << m);
        }
      }
      parsedMinecraftMonthMask = mask;
    }
    hasCalendarGate = parsedStartDate != null
      || parsedEndDate != null
      || parsedDaysOfWeek != null
      || parsedMinecraftMonthMask != 0L;
  }

  private boolean matchesCalendar(SpawnablePosition position) {
    if (parsedMinecraftMonthMask != 0L) {
      int mcMonth = MinecraftCalendar.getMonth(position.getWorld());
      if (mcMonth < 1 || mcMonth > 62 || (parsedMinecraftMonthMask & (1L << mcMonth)) == 0L) {
        return false;
      }
    }
    if (parsedStartDate == null && parsedEndDate == null && parsedDaysOfWeek == null) {
      return true;
    }
    LocalDate today = DateCache.today();
    if (parsedStartDate != null && today.isBefore(parsedStartDate)) {
      return false;
    }
    if (parsedEndDate != null && today.isAfter(parsedEndDate)) {
      return false;
    }
    return parsedDaysOfWeek == null || parsedDaysOfWeek.contains(today.getDayOfWeek());
  }

  private ServerPlayerEntity resolvePlayer(SpawnablePosition position) {
    Entity causeEntity = position.getCause().getEntity();
    if (causeEntity instanceof ServerPlayerEntity causePlayer) {
      return causePlayer;
    }
    ServerWorld world = position.getWorld();
    BlockPos pos = position.getPosition();
    double radius = (ultraPlayerRadius != null && Double.isFinite(ultraPlayerRadius) && ultraPlayerRadius > 0.0)
      ? ultraPlayerRadius
      : 64.0;
    double bestDistSq = radius * radius;
    double cx = pos.getX() + 0.5;
    double cy = pos.getY() + 0.5;
    double cz = pos.getZ() + 0.5;
    ServerPlayerEntity closest = null;
    for (ServerPlayerEntity candidate : world.getPlayers()) {
      double distSq = candidate.squaredDistanceTo(cx, cy, cz);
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
