package com.kingpixel.ultradatapacksplus.modules.dialogues;

import com.cobblemon.mod.common.api.dialogue.ActiveDialogue;
import com.cobblemon.mod.common.api.dialogue.DialoguePredicate;
import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import com.kingpixel.ultradatapacksplus.core.DateCache;
import com.kingpixel.ultradatapacksplus.core.MinecraftCalendar;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/**
 * Native Cobblemon {@link DialoguePredicate} ({@code ultradatapacksplus:condition}) usable directly
 * inside {@code data/<namespace>/dialogues/*.json}. Evaluates CobbleUtils conditions, real-world
 * dates/days, and in-game Minecraft months without writing MoLang by hand.
 */
@Getter
@Setter
public class ConditionDialoguePredicate implements DialoguePredicate {

  public static final String ID = UltraDatapacksPlus.MOD_ID + ":condition";

  @Nullable
  private JsonElement conditions;

  @Nullable
  private String realDateStart;

  @Nullable
  private String realDateEnd;

  @Nullable
  private List<String> daysOfWeek;

  @Nullable
  private List<Integer> minecraftMonths;

  private transient List<Condition> parsedConditions;
  private transient LocalDate parsedStartDate;
  private transient LocalDate parsedEndDate;
  private transient EnumSet<DayOfWeek> parsedDays;
  private transient long mcMonthMask;
  private transient boolean initialized;

  @Override
  public boolean invoke(@NotNull ActiveDialogue dialogue) {
    if (!UltraDatapacksPlus.config.getModules().isDialogues()) {
      return true;
    }
    try {
      ServerPlayerEntity player = dialogue.getPlayerEntity();
      if (player == null) {
        return false;
      }
      if (!initialized) {
        init();
      }
      if (!matchesCalendar(player)) {
        return false;
      }
      if (parsedConditions == null) {
        parsedConditions = ConditionJsonHelper.parse(conditions, ID);
      }
      return ConditionJsonHelper.check(parsedConditions, player, ID);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error evaluating DialoguePredicate '{}'", ID, e);
      return false;
    }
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
            UltraDatapacksPlus.LOGGER.warn("Invalid day '{}' in ConditionDialoguePredicate.", raw);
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

  private boolean matchesCalendar(ServerPlayerEntity player) {
    if (mcMonthMask != 0L) {
      int month = MinecraftCalendar.getMonth(player.getServerWorld());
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

  private static @Nullable LocalDate tryParseDate(@Nullable String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return LocalDate.parse(raw.trim());
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.warn("Invalid date '{}' in ConditionDialoguePredicate (expected YYYY-MM-DD).", raw);
      return null;
    }
  }
}
