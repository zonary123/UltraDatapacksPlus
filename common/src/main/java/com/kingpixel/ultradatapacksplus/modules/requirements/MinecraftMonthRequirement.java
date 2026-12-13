package com.kingpixel.ultradatapacksplus.modules.requirements;

import com.cobblemon.mod.common.api.pokemon.requirement.Requirement;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.MinecraftCalendar;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Native Cobblemon evolution and interaction {@link Requirement}
 * ({@code ultradatapacksplus:minecraft_month}) gated by in-game Minecraft calendar months.
 */
@Getter
@Setter
public class MinecraftMonthRequirement implements Requirement, UltraRequirementMarker {

  public static final String ADAPTER_VARIANT = "ultradatapacksplus:minecraft_month";

  private List<Integer> months = Collections.emptyList();

  @Nullable
  private Integer daysPerMonth;

  @Nullable
  private Integer monthsPerYear;

  private transient long monthMask;
  private transient boolean initialized;

  @Override
  public boolean check(@NotNull Pokemon pokemon) {
    if (!UltraDatapacksPlus.config.getModules().isRequirements()) {
      return true;
    }
    try {
      ServerPlayerEntity owner = pokemon.getOwnerPlayer();
      if (owner == null) {
        return false;
      }
      if (!initialized) {
        initMask();
      }
      if (monthMask == 0L) {
        return months == null || months.isEmpty();
      }
      int currentMonth = MinecraftCalendar.getMonth(owner.getServerWorld(), daysPerMonth, monthsPerYear);
      return currentMonth >= 1 && currentMonth <= 62 && (monthMask & (1L << currentMonth)) != 0L;
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error evaluating MinecraftMonthRequirement.", e);
      return false;
    }
  }

  private void initMask() {
    initialized = true;
    long mask = 0L;
    if (months != null) {
      for (Integer m : months) {
        if (m != null && m >= 1 && m <= 62) {
          mask |= (1L << m);
        }
      }
    }
    monthMask = mask;
  }
}
