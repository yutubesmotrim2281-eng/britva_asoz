package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;

public class DiskFeature extends Feature<DiskConfiguration> {
   public DiskFeature(Codec<DiskConfiguration> arg0_mdab0e4626f2d4a4b) {
      super(arg0_mdab0e4626f2d4a4b);
   }

   protected boolean placeColumn(
      DiskConfiguration arg0_m24f6361190859217,
      WorldGenLevel arg1_m24f6361190859217,
      RandomSource arg2_m24f6361190859217,
      int arg3_m24f6361190859217,
      int arg4_m24f6361190859217,
      BlockPos.MutableBlockPos arg5_m24f6361190859217
   ) {
      boolean local7_1_m24f6361190859217 = false;
      boolean local8_2_m24f6361190859217 = false;

      for (int local9_3_m24f6361190859217 = arg3_m24f6361190859217; local9_3_m24f6361190859217 > arg4_m24f6361190859217; local9_3_m24f6361190859217--) {
         arg5_m24f6361190859217.setY(local9_3_m24f6361190859217);
         if (arg0_m24f6361190859217.target().test(arg1_m24f6361190859217, arg5_m24f6361190859217)) {
            BlockState local10_4_m24f6361190859217 = arg0_m24f6361190859217.stateProvider()
               .getState(arg1_m24f6361190859217, arg2_m24f6361190859217, arg5_m24f6361190859217);
            arg1_m24f6361190859217.setBlock(arg5_m24f6361190859217, local10_4_m24f6361190859217, 2);
            if (!local8_2_m24f6361190859217) {
               this.markAboveForPostProcessing(arg1_m24f6361190859217, arg5_m24f6361190859217);
            }

            local7_1_m24f6361190859217 = true;
            local8_2_m24f6361190859217 = true;
         } else {
            local8_2_m24f6361190859217 = false;
         }
      }

      return local7_1_m24f6361190859217;
   }

   @Override
   public boolean place(FeaturePlaceContext<DiskConfiguration> arg0_ma2c10f539b61179e) {
      DiskConfiguration local2_1_ma2c10f539b61179e = arg0_ma2c10f539b61179e.config();
      BlockPos local3_2_ma2c10f539b61179e = arg0_ma2c10f539b61179e.origin();
      WorldGenLevel local4_3_ma2c10f539b61179e = arg0_ma2c10f539b61179e.level();
      RandomSource local5_4_ma2c10f539b61179e = arg0_ma2c10f539b61179e.random();
      boolean local6_5_ma2c10f539b61179e = false;
      int local7_6_ma2c10f539b61179e = local3_2_ma2c10f539b61179e.getY();
      int local8_7_ma2c10f539b61179e = local7_6_ma2c10f539b61179e + local2_1_ma2c10f539b61179e.halfHeight();
      int local9_8_ma2c10f539b61179e = local7_6_ma2c10f539b61179e - local2_1_ma2c10f539b61179e.halfHeight() - 1;
      int local10_9_ma2c10f539b61179e = local2_1_ma2c10f539b61179e.radius().sample(local5_4_ma2c10f539b61179e);
      BlockPos.MutableBlockPos local11_10_ma2c10f539b61179e = new BlockPos.MutableBlockPos();

      for (BlockPos local13_12_ma2c10f539b61179e : BlockPos.betweenClosed(
         local3_2_ma2c10f539b61179e.offset(-local10_9_ma2c10f539b61179e, 0, -local10_9_ma2c10f539b61179e),
         local3_2_ma2c10f539b61179e.offset(local10_9_ma2c10f539b61179e, 0, local10_9_ma2c10f539b61179e)
      )) {
         int local14_13_ma2c10f539b61179e = local13_12_ma2c10f539b61179e.getX() - local3_2_ma2c10f539b61179e.getX();
         int local15_14_ma2c10f539b61179e = local13_12_ma2c10f539b61179e.getZ() - local3_2_ma2c10f539b61179e.getZ();
         if (local14_13_ma2c10f539b61179e * local14_13_ma2c10f539b61179e + local15_14_ma2c10f539b61179e * local15_14_ma2c10f539b61179e
            <= local10_9_ma2c10f539b61179e * local10_9_ma2c10f539b61179e) {
            local6_5_ma2c10f539b61179e |= this.placeColumn(
               local2_1_ma2c10f539b61179e,
               local4_3_ma2c10f539b61179e,
               local5_4_ma2c10f539b61179e,
               local8_7_ma2c10f539b61179e,
               local9_8_ma2c10f539b61179e,
               local11_10_ma2c10f539b61179e.set(local13_12_ma2c10f539b61179e)
            );
         }
      }

      return local6_5_ma2c10f539b61179e;
   }
}
