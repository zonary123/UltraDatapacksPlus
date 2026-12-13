package com.kingpixel.ultradatapacksplus.modules.berries;

import com.cobblemon.mod.common.api.berry.GrowthFactor;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.DateCache;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Berry {@link GrowthFactor} granting bonus yield during configured real-world calendar months (1..12).
 * Uses a cached month bitmask and {@link DateCache} for O(1) allocation-free checks.
 */
@Getter
@Setter
public class RealSeasonGrowthFactor implements GrowthFactor {

  public static final Identifier ID = Identifier.of(UltraDatapacksPlus.MOD_ID, "real_season");

  private List<Integer> months = Collections.emptyList();
  private int minBonus = 1;
  private int maxBonus = 2;

  private transient int monthMask;
  private transient boolean maskInitialized;

  public RealSeasonGrowthFactor() {
  }

  @Override
  public void validateArguments() {
    if (minBonus < 0 || maxBonus < minBonus) {
      throw new IllegalArgumentException("Invalid bonus yield range in RealSeasonGrowthFactor");
    }
  }

  @Override
  public boolean isValid(@NotNull WorldView world, @NotNull BlockState state, @NotNull BlockPos pos) {
    if (!UltraDatapacksPlus.config.getModules().isBerries()) {
      return false;
    }
    if (!maskInitialized) {
      initMonthMask();
    }
    if (monthMask == 0) {
      return months == null || months.isEmpty();
    }
    int currentMonth = DateCache.today().getMonthValue();
    return (monthMask & (1 << currentMonth)) != 0;
  }

  private void initMonthMask() {
    maskInitialized = true;
    int mask = 0;
    if (months != null) {
      for (Integer m : months) {
        if (m != null && m >= 1 && m <= 12) {
          mask |= (1 << m);
        }
      }
    }
    monthMask = mask;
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
