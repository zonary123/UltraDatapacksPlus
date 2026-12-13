package com.kingpixel.ultradatapacksplus.core;

import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.config.Config;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Virtual in-game Minecraft calendar derived from {@link World#getTimeOfDay()}.
 * Every configured {@code daysPerMonth} Minecraft days (24,000 ticks each) advances one in-game month,
 * cycling across {@code monthsPerYear} months (1-indexed, defaults to 30 days/month and 12 months/year).
 */
public final class MinecraftCalendar {

  private static final long TICKS_PER_DAY = 24_000L;

  private MinecraftCalendar() {
  }

  public static long getMinecraftDay(@Nullable World world) {
    if (world == null) {
      return 0L;
    }
    return Math.max(0L, world.getTimeOfDay() / TICKS_PER_DAY);
  }

  public static int getMonth(@Nullable World world) {
    return getMonth(world, null, null);
  }

  public static int getMonth(
    @Nullable World world,
    @Nullable Integer daysPerMonthOverride,
    @Nullable Integer monthsPerYearOverride
  ) {
    int daysPerMonth = resolveDaysPerMonth(daysPerMonthOverride);
    int monthsPerYear = resolveMonthsPerYear(monthsPerYearOverride);
    long day = getMinecraftDay(world);
    return (int) ((day / daysPerMonth) % monthsPerYear) + 1;
  }

  public static int getDayOfMonth(@Nullable World world, @Nullable Integer daysPerMonthOverride) {
    int daysPerMonth = resolveDaysPerMonth(daysPerMonthOverride);
    long day = getMinecraftDay(world);
    return (int) (day % daysPerMonth) + 1;
  }

  public static long getYear(
    @Nullable World world,
    @Nullable Integer daysPerMonthOverride,
    @Nullable Integer monthsPerYearOverride
  ) {
    int daysPerMonth = resolveDaysPerMonth(daysPerMonthOverride);
    int monthsPerYear = resolveMonthsPerYear(monthsPerYearOverride);
    long day = getMinecraftDay(world);
    return (day / ((long) daysPerMonth * monthsPerYear)) + 1L;
  }

  private static int resolveDaysPerMonth(@Nullable Integer override) {
    if (override != null && override > 0) {
      return override;
    }
    Config.CalendarConfig cfg = UltraDatapacksPlus.config != null ? UltraDatapacksPlus.config.getCalendar() : null;
    int configured = cfg != null ? cfg.getDaysPerMonth() : 30;
    return Math.max(1, configured);
  }

  private static int resolveMonthsPerYear(@Nullable Integer override) {
    if (override != null && override > 0) {
      return override;
    }
    Config.CalendarConfig cfg = UltraDatapacksPlus.config != null ? UltraDatapacksPlus.config.getCalendar() : null;
    int configured = cfg != null ? cfg.getMonthsPerYear() : 12;
    return Math.max(1, configured);
  }
}
