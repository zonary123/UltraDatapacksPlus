package com.kingpixel.ultradatapacksplus.modules.berries;

import com.cobblemon.mod.common.api.berry.GrowthFactor;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Berry {@link GrowthFactor} granting bonus yield when the tree grows during a configured
 * Minecraft time-of-day tick window (0..24000).
 */
@Getter
@Setter
public class TimeOfDayGrowthFactor implements GrowthFactor {

  public static final Identifier ID = Identifier.of(UltraDatapacksPlus.MOD_ID, "time_of_day");

  private long minTime = 0L;
  private long maxTime = 12000L;
  private int minBonus = 1;
  private int maxBonus = 2;

  public TimeOfDayGrowthFactor() {
  }

  @Override
  public void validateArguments() {
    if (minBonus < 0 || maxBonus < minBonus) {
      throw new IllegalArgumentException("Invalid bonus yield range in TimeOfDayGrowthFactor");
    }
  }

  @Override
  public boolean isValid(@NotNull WorldView world, @NotNull BlockState state, @NotNull BlockPos pos) {
    if (!UltraDatapacksPlus.config.getModules().isBerries()) {
      return false;
    }
    if (!(world instanceof World level)) {
      return false;
    }
    long time = level.getTimeOfDay() % 24000L;
    if (minTime <= maxTime) {
      return time >= minTime && time <= maxTime;
    }
    return time >= minTime || time <= maxTime;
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
