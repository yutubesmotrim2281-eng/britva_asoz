package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceSphereConfiguration;

public class ReplaceBlobsFeature extends Feature<ReplaceSphereConfiguration> {
   @Nullable
   private static BlockPos findTarget(LevelAccessor arg0_ma972300c23bf51eb, BlockPos.MutableBlockPos arg1_ma972300c23bf51eb, Block arg2_ma972300c23bf51eb) {
      while (arg1_ma972300c23bf51eb.getY() > arg0_ma972300c23bf51eb.getMinY() + 1) {
         BlockState local3_1_ma972300c23bf51eb = arg0_ma972300c23bf51eb.getBlockState(arg1_ma972300c23bf51eb);
         if (local3_1_ma972300c23bf51eb.is(arg2_ma972300c23bf51eb)) {
            return arg1_ma972300c23bf51eb;
         }

         arg1_ma972300c23bf51eb.move(Direction.DOWN);
      }

      return null;
   }

   @Override
   public boolean place(FeaturePlaceContext<ReplaceSphereConfiguration> arg0_md5116643202e1f96) {
      ReplaceSphereConfiguration local2_1_md5116643202e1f96 = arg0_md5116643202e1f96.config();
      WorldGenLevel local3_2_md5116643202e1f96 = arg0_md5116643202e1f96.level();
      RandomSource local4_3_md5116643202e1f96 = arg0_md5116643202e1f96.random();
      Block local5_4_md5116643202e1f96 = local2_1_md5116643202e1f96.targetState.getBlock();
      BlockPos local6_5_md5116643202e1f96 = findTarget(
         local3_2_md5116643202e1f96,
         arg0_md5116643202e1f96.origin().mutable().clamp(Direction.Axis.Y, local3_2_md5116643202e1f96.getMinY() + 1, local3_2_md5116643202e1f96.getMaxY()),
         local5_4_md5116643202e1f96
      );
      if (local6_5_md5116643202e1f96 == null) {
         return false;
      }

      int local7_7_md5116643202e1f96 = local2_1_md5116643202e1f96.radius().sample(local4_3_md5116643202e1f96);
      int local8_8_md5116643202e1f96 = local2_1_md5116643202e1f96.radius().sample(local4_3_md5116643202e1f96);
      int local9_9_md5116643202e1f96 = local2_1_md5116643202e1f96.radius().sample(local4_3_md5116643202e1f96);
      int local10_10_md5116643202e1f96 = Math.max(local7_7_md5116643202e1f96, Math.max(local8_8_md5116643202e1f96, local9_9_md5116643202e1f96));
      boolean local11_11_md5116643202e1f96 = false;

      for (BlockPos local13_13_md5116643202e1f96 : BlockPos.withinManhattan(
         local6_5_md5116643202e1f96, local7_7_md5116643202e1f96, local8_8_md5116643202e1f96, local9_9_md5116643202e1f96
      )) {
         if (local13_13_md5116643202e1f96.distManhattan(local6_5_md5116643202e1f96) > local10_10_md5116643202e1f96) {
            break;
         }

         BlockState local14_15_md5116643202e1f96 = local3_2_md5116643202e1f96.getBlockState(local13_13_md5116643202e1f96);
         if (local14_15_md5116643202e1f96.is(local5_4_md5116643202e1f96)) {
            this.setBlock(local3_2_md5116643202e1f96, local13_13_md5116643202e1f96, local2_1_md5116643202e1f96.replaceState);
            local11_11_md5116643202e1f96 = true;
         }
      }

      return local11_11_md5116643202e1f96;
   }

   public ReplaceBlobsFeature(Codec<ReplaceSphereConfiguration> arg0_mad708ccbed839f67) {
      super(arg0_mad708ccbed839f67);
   }
}
