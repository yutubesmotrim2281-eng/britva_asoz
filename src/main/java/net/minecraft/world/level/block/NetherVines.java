package net.minecraft.world.level.block;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class NetherVines {
   private static final double BONEMEAL_GROW_PROBABILITY_DECREASE_RATE = 0.826;
   public static final double GROW_PER_TICK_PROBABILITY = 0.1;

   public static boolean isValidGrowthState(BlockState arg0_m08318db8685c0ad8) {
      return arg0_m08318db8685c0ad8.isAir();
   }

   public static int getBlocksToGrowWhenBonemealed(RandomSource arg0_mec81c2c5d614b85e) {
      double local1_1_mec81c2c5d614b85e = 1.0;

      int local3_2_mec81c2c5d614b85e;
      for (local3_2_mec81c2c5d614b85e = 0; arg0_mec81c2c5d614b85e.nextDouble() < local1_1_mec81c2c5d614b85e; local3_2_mec81c2c5d614b85e++) {
         local1_1_mec81c2c5d614b85e *= 0.826;
      }

      return local3_2_mec81c2c5d614b85e;
   }
}
