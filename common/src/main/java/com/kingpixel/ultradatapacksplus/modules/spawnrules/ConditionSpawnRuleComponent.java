package com.kingpixel.ultradatapacksplus.modules.spawnrules;

import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition;
import com.cobblemon.mod.common.api.spawning.rules.component.SpawnRuleComponent;
import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import com.kingpixel.ultradatapacksplus.core.DateCache;
import com.kingpixel.ultradatapacksplus.core.MinecraftCalendar;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/**
 * Native Cobblemon {@link SpawnRuleComponent} ({@code ultradatapacksplus:condition}) usable directly
 * inside {@code data/<namespace>/spawn_rules/*.json} {@code components[]}.
 * Can either gate spawns ({@code weightMultiplier == null}) or dynamically multiply spawn weight
 * when CobbleUtils conditions and real/Minecraft calendar checks pass.
 */
@Getter
@Setter
public class ConditionSpawnRuleComponent implements SpawnRuleComponent {

  public static final String ID = UltraDatapacksPlus.MOD_ID + ":condition";

  @Nullable
  private JsonElement conditions;

  @Nullable
  private Double playerRadius;

  @Nullable
  private String realDateStart;

  @Nullable
  private String realDateEnd;

  @Nullable
  private List<String> daysOfWeek;

  @Nullable
  private List<Integer> minecraftMonths;

  /**
   * Optional weight multiplier applied when conditions pass (e.g. 2.5 for boosted spawns).
   * If null, this component acts as a strict allow/deny gate in {@link #affectSpawnable}.
   */
  @Nullable
  private Float weightMultiplier;

  private transient List<Condition> parsedConditions;
  private transient LocalDate parsedStartDate;
  private transient LocalDate parsedEndDate;
  private transient EnumSet<DayOfWeek> parsedDays;
  private transient long mcMonthMask;
  private transient boolean initialized;

  @Override
  public boolean affectSpawnable(@NotNull SpawnDetail detail, @NotNull SpawnablePosition spawnablePosition) {
    if (!UltraDatapacksPlus.config.getModules().isSpawnRules() || weightMultiplier != null) {
      return true;
    }
    try {
      return evaluatesTrue(spawnablePosition);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error evaluating SpawnRuleComponent '{}' in affectSpawnable.", ID, e);
      return true;
    }
  }

  @Override
  public float affectWeight(@NotNull SpawnDetail detail, @NotNull SpawnablePosition spawnablePosition, float weight) {
    if (!UltraDatapacksPlus.config.getModules().isSpawnRules()
      || weightMultiplier == null
      || !Float.isFinite(weightMultiplier)
      || weightMultiplier < 0.0f) {
      return weight;
    }
    try {
      return evaluatesTrue(spawnablePosition) ? weight * weightMultiplier : weight;
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error evaluating SpawnRuleComponent '{}' in affectWeight.", ID, e);
      return weight;
    }
  }

  private boolean evaluatesTrue(SpawnablePosition position) {
    if (!initialized) {
      init();
    }
    if (!matchesCalendar(position.getWorld())) {
      return false;
    }
    if (conditions == null || conditions.isJsonNull()) {
      return true;
    }
    if (parsedConditions == null) {
      parsedConditions = ConditionJsonHelper.parse(conditions, ID);
    }
    if (parsedConditions.isEmpty()) {
      return true;
    }
    ServerPlayerEntity player = resolvePlayer(position);
    return player != null && ConditionJsonHelper.check(parsedConditions, player, ID);
  }

  private void init() {
    initialized = true;
    parsedStartDate = tryParseDate(realDateStart);
    parsedEndDate = tryParseDate(realDateEnd);
    if (daysOfWeek != null && !daysOfWeek.isEmpty()) {
      EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
      for (String raw : daysOfWeek) {
        if (raw != null && !raw.isBlank()) {
          try {
            days.add(DayOfWeek.valueOf(raw.trim().toUpperCase(Locale.ROOT)));
          } catch (IllegalArgumentException e) {
            UltraDatapacksPlus.LOGGER.warn("Invalid day '{}' in ConditionSpawnRuleComponent.", raw);
          }
        }
      }
      if (!days.isEmpty()) {
        parsedDays = days;
      }
    }
    if (minecraftMonths != null && !minecraftMonths.isEmpty()) {
      long mask = 0L;
      for (Integer m : minecraftMonths) {
        if (m != null && m >= 1 && m <= 62) {
          mask |= (1L << m);
        }
      }
      mcMonthMask = mask;
    }
  }

  private boolean matchesCalendar(ServerWorld world) {
    if (mcMonthMask != 0L) {
      int month = MinecraftCalendar.getMonth(world);
      if (month < 1 || month > 62 || (mcMonthMask & (1L << month)) == 0L) {
        return false;
      }
    }
    if (parsedStartDate == null && parsedEndDate == null && parsedDays == null) {
      return true;
    }
    LocalDate today = DateCache.today();
    if (parsedStartDate != null && today.isBefore(parsedStartDate)) {
      return false;
    }
    if (parsedEndDate != null && today.isAfter(parsedEndDate)) {
      return false;
    }
    return parsedDays == null || parsedDays.contains(today.getDayOfWeek());
  }

  private ServerPlayerEntity resolvePlayer(SpawnablePosition position) {
    Entity causeEntity = position.getCause().getEntity();
    if (causeEntity instanceof ServerPlayerEntity causePlayer) {
      return causePlayer;
    }
    ServerWorld world = position.getWorld();
    BlockPos pos = position.getPosition();
    double radius = (playerRadius != null && Double.isFinite(playerRadius) && playerRadius > 0.0)
      ? playerRadius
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

  private static @Nullable LocalDate tryParseDate(@Nullable String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return LocalDate.parse(raw.trim());
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.warn("Invalid date '{}' in ConditionSpawnRuleComponent (expected YYYY-MM-DD).", raw);
      return null;
    }
  }
}
