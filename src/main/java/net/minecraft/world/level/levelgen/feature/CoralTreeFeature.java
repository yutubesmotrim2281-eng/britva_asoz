package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.CoralFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CoralTreeFeature extends CoralFeature {
   public CoralTreeFeature(Codec<NoneFeatureConfiguration> arg0_m5275f83fc91b48c1) {
      super(arg0_m5275f83fc91b48c1);
   }

   @Override
   protected boolean placeFeature(
      LevelAccessor arg0_m8d987484e79efa9a, RandomSource arg1_m8d987484e79efa9a, BlockPos arg2_m8d987484e79efa9a, BlockState arg3_m8d987484e79efa9a
   ) {
      BlockPos.MutableBlockPos local5_1_m8d987484e79efa9a = arg2_m8d987484e79efa9a.mutable();
      int local6_2_m8d987484e79efa9a = arg1_m8d987484e79efa9a.nextInt(3) + 1;

      for (int local7_3_m8d987484e79efa9a = 0; local7_3_m8d987484e79efa9a < local6_2_m8d987484e79efa9a; local7_3_m8d987484e79efa9a++) {
         if (!this.placeCoralBlock(arg0_m8d987484e79efa9a, arg1_m8d987484e79efa9a, local5_1_m8d987484e79efa9a, arg3_m8d987484e79efa9a)) {
            return true;
         }

         local5_1_m8d987484e79efa9a.move(Direction.UP);
      }

      BlockPos local7_6_m8d987484e79efa9a = local5_1_m8d987484e79efa9a.immutable();
      int local8_7_m8d987484e79efa9a = arg1_m8d987484e79efa9a.nextInt(3) + 2;
      List<Direction> local9_8_m8d987484e79efa9a = Direction.Plane.HORIZONTAL.shuffledCopy(arg1_m8d987484e79efa9a);

      for (Direction local11_10_m8d987484e79efa9a : local9_8_m8d987484e79efa9a.subList(0, local8_7_m8d987484e79efa9a)) {
         local5_1_m8d987484e79efa9a.set(local7_6_m8d987484e79efa9a);
         local5_1_m8d987484e79efa9a.move(local11_10_m8d987484e79efa9a);
         int local12_11_m8d987484e79efa9a = arg1_m8d987484e79efa9a.nextInt(5) + 2;
         int local13_12_m8d987484e79efa9a = 0;

         for (int local14_13_m8d987484e79efa9a = 0;
            local14_13_m8d987484e79efa9a < local12_11_m8d987484e79efa9a
               && this.placeCoralBlock(arg0_m8d987484e79efa9a, arg1_m8d987484e79efa9a, local5_1_m8d987484e79efa9a, arg3_m8d987484e79efa9a);
            local14_13_m8d987484e79efa9a++
         ) {
            local13_12_m8d987484e79efa9a++;
            local5_1_m8d987484e79efa9a.move(Direction.UP);
            if (local14_13_m8d987484e79efa9a == 0 || local13_12_m8d987484e79efa9a >= 2 && arg1_m8d987484e79efa9a.nextFloat() < 0.25F) {
               local5_1_m8d987484e79efa9a.move(local11_10_m8d987484e79efa9a);
               local13_12_m8d987484e79efa9a = 0;
            }
         }
      }

      return true;
   }
}
