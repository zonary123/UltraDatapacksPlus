package com.kingpixel.ultradatapacksplus.modules.berries;

import com.cobblemon.mod.common.api.berry.GrowthFactor;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Berry {@link GrowthFactor} granting bonus yield during configured real-world calendar months (1..12).
 */
@Getter
@Setter
public class RealSeasonGrowthFactor implements GrowthFactor {

  public static final Identifier ID = Identifier.of(UltraDatapacksPlus.MOD_ID, "real_season");

  private List<Integer> months = Collections.emptyList();
  private int minBonus = 1;
  private int maxBonus = 2;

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
    if (months == null || months.isEmpty()) {
      return true;
    }
    int currentMonth = LocalDate.now().getMonthValue();
    return months.contains(currentMonth);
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
