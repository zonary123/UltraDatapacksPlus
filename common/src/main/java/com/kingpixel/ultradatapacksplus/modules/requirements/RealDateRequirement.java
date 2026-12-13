package com.kingpixel.ultradatapacksplus.modules.requirements;

import com.cobblemon.mod.common.api.pokemon.requirement.Requirement;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.DateCache;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/**
 * Native Cobblemon evolution and interaction {@link Requirement}
 * ({@code ultradatapacksplus:real_date}) gated by real-world date windows and days of week.
 */
@Getter
@Setter
public class RealDateRequirement implements Requirement, UltraRequirementMarker {

  public static final String ADAPTER_VARIANT = "ultradatapacksplus:real_date";

  @Nullable
  private String startDate;

  @Nullable
  private String endDate;

  @Nullable
  private List<String> daysOfWeek;

  private transient LocalDate parsedStart;
  private transient LocalDate parsedEnd;
  private transient EnumSet<DayOfWeek> parsedDays;
  private transient boolean initialized;

  @Override
  public boolean check(@NotNull Pokemon pokemon) {
    if (!UltraDatapacksPlus.config.getModules().isRequirements()) {
      return true;
    }
    try {
      if (!initialized) {
        init();
      }
      LocalDate today = DateCache.today();
      if (parsedStart != null && today.isBefore(parsedStart)) {
        return false;
      }
      if (parsedEnd != null && today.isAfter(parsedEnd)) {
        return false;
      }
      return parsedDays == null || parsedDays.contains(today.getDayOfWeek());
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error evaluating RealDateRequirement.", e);
      return false;
    }
  }

  private void init() {
    initialized = true;
    parsedStart = tryParse(startDate);
    parsedEnd = tryParse(endDate);
    if (daysOfWeek != null && !daysOfWeek.isEmpty()) {
      EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
      for (String raw : daysOfWeek) {
        if (raw != null && !raw.isBlank()) {
          try {
            days.add(DayOfWeek.valueOf(raw.trim().toUpperCase(Locale.ROOT)));
          } catch (IllegalArgumentException e) {
            UltraDatapacksPlus.LOGGER.warn("Invalid day '{}' in RealDateRequirement.", raw);
          }
        }
      }
      if (!days.isEmpty()) {
        parsedDays = days;
      }
    }
  }

  private static @Nullable LocalDate tryParse(@Nullable String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return LocalDate.parse(raw.trim());
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.warn("Invalid date '{}' in RealDateRequirement (expected YYYY-MM-DD).", raw);
      return null;
    }
  }
}
