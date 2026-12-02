package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class BlueIceFeature extends Feature<NoneFeatureConfiguration> {
   public BlueIceFeature(Codec<NoneFeatureConfiguration> arg0_mb4c9696cd7075965) {
      super(arg0_mb4c9696cd7075965);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_mbf95bd6e3c2dd48b) {
      BlockPos local2_1_mbf95bd6e3c2dd48b = arg0_mbf95bd6e3c2dd48b.origin();
      WorldGenLevel local3_2_mbf95bd6e3c2dd48b = arg0_mbf95bd6e3c2dd48b.level();
      RandomSource local4_3_mbf95bd6e3c2dd48b = arg0_mbf95bd6e3c2dd48b.random();
      if (local2_1_mbf95bd6e3c2dd48b.getY() > local3_2_mbf95bd6e3c2dd48b.getSeaLevel() - 1) {
         return false;
      }

      if (!local3_2_mbf95bd6e3c2dd48b.getBlockState(local2_1_mbf95bd6e3c2dd48b).is(Blocks.WATER)
         && !local3_2_mbf95bd6e3c2dd48b.getBlockState(local2_1_mbf95bd6e3c2dd48b.below()).is(Blocks.WATER)) {
         return false;
      }

      boolean local5_6_mbf95bd6e3c2dd48b = false;

      for (Direction local9_8_mbf95bd6e3c2dd48b : Direction.values()) {
         if (local9_8_mbf95bd6e3c2dd48b != Direction.DOWN
            && local3_2_mbf95bd6e3c2dd48b.getBlockState(local2_1_mbf95bd6e3c2dd48b.relative(local9_8_mbf95bd6e3c2dd48b)).is(Blocks.PACKED_ICE)) {
            local5_6_mbf95bd6e3c2dd48b = true;
            break;
         }
      }

      if (!local5_6_mbf95bd6e3c2dd48b) {
         return false;
      }

      local3_2_mbf95bd6e3c2dd48b.setBlock(local2_1_mbf95bd6e3c2dd48b, Blocks.BLUE_ICE.defaultBlockState(), 2);

      for (int local6_12_mbf95bd6e3c2dd48b = 0; local6_12_mbf95bd6e3c2dd48b < 200; local6_12_mbf95bd6e3c2dd48b++) {
         int local7_13_mbf95bd6e3c2dd48b = local4_3_mbf95bd6e3c2dd48b.nextInt(5) - local4_3_mbf95bd6e3c2dd48b.nextInt(6);
         int local8_14_mbf95bd6e3c2dd48b = 3;
         if (local7_13_mbf95bd6e3c2dd48b < 2) {
            local8_14_mbf95bd6e3c2dd48b += local7_13_mbf95bd6e3c2dd48b / 2;
         }

         if (local8_14_mbf95bd6e3c2dd48b >= 1) {
            BlockPos local9_16_mbf95bd6e3c2dd48b = local2_1_mbf95bd6e3c2dd48b.offset(
               local4_3_mbf95bd6e3c2dd48b.nextInt(local8_14_mbf95bd6e3c2dd48b) - local4_3_mbf95bd6e3c2dd48b.nextInt(local8_14_mbf95bd6e3c2dd48b),
               local7_13_mbf95bd6e3c2dd48b,
               local4_3_mbf95bd6e3c2dd48b.nextInt(local8_14_mbf95bd6e3c2dd48b) - local4_3_mbf95bd6e3c2dd48b.nextInt(local8_14_mbf95bd6e3c2dd48b)
            );
            BlockState local10_17_mbf95bd6e3c2dd48b = local3_2_mbf95bd6e3c2dd48b.getBlockState(local9_16_mbf95bd6e3c2dd48b);
            if (local10_17_mbf95bd6e3c2dd48b.isAir()
               || local10_17_mbf95bd6e3c2dd48b.is(Blocks.WATER)
               || local10_17_mbf95bd6e3c2dd48b.is(Blocks.PACKED_ICE)
               || local10_17_mbf95bd6e3c2dd48b.is(Blocks.ICE)) {
               for (Direction local14_20_mbf95bd6e3c2dd48b : Direction.values()) {
                  BlockState local15_21_mbf95bd6e3c2dd48b = local3_2_mbf95bd6e3c2dd48b.getBlockState(
                     local9_16_mbf95bd6e3c2dd48b.relative(local14_20_mbf95bd6e3c2dd48b)
                  );
                  if (local15_21_mbf95bd6e3c2dd48b.is(Blocks.BLUE_ICE)) {
                     local3_2_mbf95bd6e3c2dd48b.setBlock(local9_16_mbf95bd6e3c2dd48b, Blocks.BLUE_ICE.defaultBlockState(), 2);
                     break;
                  }
               }
            }
         }
      }

      return true;
   }
}
