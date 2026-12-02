package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.CoralFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CoralMushroomFeature extends CoralFeature {
   @Override
   protected boolean placeFeature(
      LevelAccessor arg0_m0bbfa9b2cee2a8a5, RandomSource arg1_m0bbfa9b2cee2a8a5, BlockPos arg2_m0bbfa9b2cee2a8a5, BlockState arg3_m0bbfa9b2cee2a8a5
   ) {
      int local5_1_m0bbfa9b2cee2a8a5 = arg1_m0bbfa9b2cee2a8a5.nextInt(3) + 3;
      int local6_2_m0bbfa9b2cee2a8a5 = arg1_m0bbfa9b2cee2a8a5.nextInt(3) + 3;
      int local7_3_m0bbfa9b2cee2a8a5 = arg1_m0bbfa9b2cee2a8a5.nextInt(3) + 3;
      int local8_4_m0bbfa9b2cee2a8a5 = arg1_m0bbfa9b2cee2a8a5.nextInt(3) + 1;
      BlockPos.MutableBlockPos local9_5_m0bbfa9b2cee2a8a5 = arg2_m0bbfa9b2cee2a8a5.mutable();

      for (int local10_6_m0bbfa9b2cee2a8a5 = 0; local10_6_m0bbfa9b2cee2a8a5 <= local6_2_m0bbfa9b2cee2a8a5; local10_6_m0bbfa9b2cee2a8a5++) {
         for (int local11_7_m0bbfa9b2cee2a8a5 = 0; local11_7_m0bbfa9b2cee2a8a5 <= local5_1_m0bbfa9b2cee2a8a5; local11_7_m0bbfa9b2cee2a8a5++) {
            for (int local12_8_m0bbfa9b2cee2a8a5 = 0; local12_8_m0bbfa9b2cee2a8a5 <= local7_3_m0bbfa9b2cee2a8a5; local12_8_m0bbfa9b2cee2a8a5++) {
               local9_5_m0bbfa9b2cee2a8a5.set(
                  local10_6_m0bbfa9b2cee2a8a5 + arg2_m0bbfa9b2cee2a8a5.getX(),
                  local11_7_m0bbfa9b2cee2a8a5 + arg2_m0bbfa9b2cee2a8a5.getY(),
                  local12_8_m0bbfa9b2cee2a8a5 + arg2_m0bbfa9b2cee2a8a5.getZ()
               );
               local9_5_m0bbfa9b2cee2a8a5.move(Direction.DOWN, local8_4_m0bbfa9b2cee2a8a5);
               if ((
                     local10_6_m0bbfa9b2cee2a8a5 != 0 && local10_6_m0bbfa9b2cee2a8a5 != local6_2_m0bbfa9b2cee2a8a5
                        || local11_7_m0bbfa9b2cee2a8a5 != 0 && local11_7_m0bbfa9b2cee2a8a5 != local5_1_m0bbfa9b2cee2a8a5
                  )
                  && (
                     local12_8_m0bbfa9b2cee2a8a5 != 0 && local12_8_m0bbfa9b2cee2a8a5 != local7_3_m0bbfa9b2cee2a8a5
                        || local11_7_m0bbfa9b2cee2a8a5 != 0 && local11_7_m0bbfa9b2cee2a8a5 != local5_1_m0bbfa9b2cee2a8a5
                  )
                  && (
                     local10_6_m0bbfa9b2cee2a8a5 != 0 && local10_6_m0bbfa9b2cee2a8a5 != local6_2_m0bbfa9b2cee2a8a5
                        || local12_8_m0bbfa9b2cee2a8a5 != 0 && local12_8_m0bbfa9b2cee2a8a5 != local7_3_m0bbfa9b2cee2a8a5
                  )
                  && (
                     local10_6_m0bbfa9b2cee2a8a5 == 0
                        || local10_6_m0bbfa9b2cee2a8a5 == local6_2_m0bbfa9b2cee2a8a5
                        || local11_7_m0bbfa9b2cee2a8a5 == 0
                        || local11_7_m0bbfa9b2cee2a8a5 == local5_1_m0bbfa9b2cee2a8a5
                        || local12_8_m0bbfa9b2cee2a8a5 == 0
                        || local12_8_m0bbfa9b2cee2a8a5 == local7_3_m0bbfa9b2cee2a8a5
                  )
                  && !(arg1_m0bbfa9b2cee2a8a5.nextFloat() < 0.1F)
                  && !this.placeCoralBlock(arg0_m0bbfa9b2cee2a8a5, arg1_m0bbfa9b2cee2a8a5, local9_5_m0bbfa9b2cee2a8a5, arg3_m0bbfa9b2cee2a8a5)) {
               }
            }
         }
      }

      return true;
   }

   public CoralMushroomFeature(Codec<NoneFeatureConfiguration> arg0_m0bac5052ffe6ea86) {
      super(arg0_m0bac5052ffe6ea86);
   }
}
