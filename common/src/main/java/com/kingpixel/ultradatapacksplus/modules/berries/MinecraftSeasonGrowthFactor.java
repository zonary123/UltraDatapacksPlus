package com.kingpixel.ultradatapacksplus.modules.berries;

import com.cobblemon.mod.common.api.berry.GrowthFactor;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.MinecraftCalendar;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Berry {@link GrowthFactor} ({@code ultradatapacksplus:minecraft_season}) granting bonus yield
 * during configured in-game Minecraft calendar months.
 * Uses {@link MinecraftCalendar} (configurable {@code daysPerMonth} and {@code monthsPerYear}
 * globally in {@code config.json}, with optional per-berry overrides).
 */
@Getter
@Setter
public class MinecraftSeasonGrowthFactor implements GrowthFactor {

  public static final Identifier ID = Identifier.of(UltraDatapacksPlus.MOD_ID, "minecraft_season");

  /** Allowed 1-indexed in-game months (e.g. [1, 2, 3]). Empty matches all months. */
  private List<Integer> months = Collections.emptyList();

  /** Optional per-berry override for Minecraft days per month (falls back to config.calendar.daysPerMonth). */
  @Nullable
  private Integer daysPerMonth;

  /** Optional per-berry override for months per year (falls back to config.calendar.monthsPerYear). */
  @Nullable
  private Integer monthsPerYear;

  private int minBonus = 1;
  private int maxBonus = 2;

  private transient long monthMask;
  private transient Set<Integer> overflowMonths;
  private transient boolean cacheInitialized;

  public MinecraftSeasonGrowthFactor() {
  }

  @Override
  public void validateArguments() {
    if (minBonus < 0 || maxBonus < minBonus) {
      throw new IllegalArgumentException("Invalid bonus yield range in MinecraftSeasonGrowthFactor");
    }
  }

  @Override
  public boolean isValid(@NotNull WorldView world, @NotNull BlockState state, @NotNull BlockPos pos) {
    if (!UltraDatapacksPlus.config.getModules().isBerries() || !(world instanceof World level)) {
      return false;
    }
    if (!cacheInitialized) {
      initMonthCache();
    }
    if (monthMask == 0L && (overflowMonths == null || overflowMonths.isEmpty())) {
      return months == null || months.isEmpty();
    }
    int currentMonth = MinecraftCalendar.getMonth(level, daysPerMonth, monthsPerYear);
    if (currentMonth >= 1 && currentMonth <= 62) {
      return (monthMask & (1L << currentMonth)) != 0L;
    }
    return overflowMonths != null && overflowMonths.contains(currentMonth);
  }

  private void initMonthCache() {
    cacheInitialized = true;
    long mask = 0L;
    Set<Integer> extra = null;
    if (months != null) {
      for (Integer m : months) {
        if (m == null || m < 1) {
          continue;
        }
        if (m <= 62) {
          mask |= (1L << m);
        } else {
          if (extra == null) {
            extra = new HashSet<>();
          }
          extra.add(m);
        }
      }
    }
    monthMask = mask;
    overflowMonths = extra;
  }

  @Override
  public int yield() {
    if (minBonus >= maxBonus) {
      return minBonus;
    }
    return ThreadLocalRandom.current().nextInt(minBonus, maxBonus + 1);
  }

  @Override
  public int minYield() {
    return minBonus;
  }

  @Override
  public int maxYield() {
    return maxBonus;
  }
}
