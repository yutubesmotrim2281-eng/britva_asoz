package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.SpringConfiguration;

public class SpringFeature extends Feature<SpringConfiguration> {
   @Override
   public boolean place(FeaturePlaceContext<SpringConfiguration> arg0_m612eba90320a7e4f) {
      SpringConfiguration local2_1_m612eba90320a7e4f = arg0_m612eba90320a7e4f.config();
      WorldGenLevel local3_2_m612eba90320a7e4f = arg0_m612eba90320a7e4f.level();
      BlockPos local4_3_m612eba90320a7e4f = arg0_m612eba90320a7e4f.origin();
      if (!local3_2_m612eba90320a7e4f.getBlockState(local4_3_m612eba90320a7e4f.above()).is(local2_1_m612eba90320a7e4f.validBlocks)) {
         return false;
      }

      if (local2_1_m612eba90320a7e4f.requiresBlockBelow
         && !local3_2_m612eba90320a7e4f.getBlockState(local4_3_m612eba90320a7e4f.below()).is(local2_1_m612eba90320a7e4f.validBlocks)) {
         return false;
      }

      BlockState local5_6_m612eba90320a7e4f = local3_2_m612eba90320a7e4f.getBlockState(local4_3_m612eba90320a7e4f);
      if (!local5_6_m612eba90320a7e4f.isAir() && !local5_6_m612eba90320a7e4f.is(local2_1_m612eba90320a7e4f.validBlocks)) {
         return false;
      }

      int local6_8_m612eba90320a7e4f = 0;
      int local7_9_m612eba90320a7e4f = 0;
      if (local3_2_m612eba90320a7e4f.getBlockState(local4_3_m612eba90320a7e4f.west()).is(local2_1_m612eba90320a7e4f.validBlocks)) {
         local7_9_m612eba90320a7e4f++;
      }

      if (local3_2_m612eba90320a7e4f.getBlockState(local4_3_m612eba90320a7e4f.east()).is(local2_1_m612eba90320a7e4f.validBlocks)) {
         local7_9_m612eba90320a7e4f++;
      }

      if (local3_2_m612eba90320a7e4f.getBlockState(local4_3_m612eba90320a7e4f.north()).is(local2_1_m612eba90320a7e4f.validBlocks)) {
         local7_9_m612eba90320a7e4f++;
      }

      if (local3_2_m612eba90320a7e4f.getBlockState(local4_3_m612eba90320a7e4f.south()).is(local2_1_m612eba90320a7e4f.validBlocks)) {
         local7_9_m612eba90320a7e4f++;
      }

      if (local3_2_m612eba90320a7e4f.getBlockState(local4_3_m612eba90320a7e4f.below()).is(local2_1_m612eba90320a7e4f.validBlocks)) {
         local7_9_m612eba90320a7e4f++;
      }

      int local8_15_m612eba90320a7e4f = 0;
      if (local3_2_m612eba90320a7e4f.isEmptyBlock(local4_3_m612eba90320a7e4f.west())) {
         local8_15_m612eba90320a7e4f++;
      }

      if (local3_2_m612eba90320a7e4f.isEmptyBlock(local4_3_m612eba90320a7e4f.east())) {
         local8_15_m612eba90320a7e4f++;
      }

      if (local3_2_m612eba90320a7e4f.isEmptyBlock(local4_3_m612eba90320a7e4f.north())) {
         local8_15_m612eba90320a7e4f++;
      }

      if (local3_2_m612eba90320a7e4f.isEmptyBlock(local4_3_m612eba90320a7e4f.south())) {
         local8_15_m612eba90320a7e4f++;
      }

      if (local3_2_m612eba90320a7e4f.isEmptyBlock(local4_3_m612eba90320a7e4f.below())) {
         local8_15_m612eba90320a7e4f++;
      }

      if (local7_9_m612eba90320a7e4f == local2_1_m612eba90320a7e4f.rockCount && local8_15_m612eba90320a7e4f == local2_1_m612eba90320a7e4f.holeCount) {
         local3_2_m612eba90320a7e4f.setBlock(local4_3_m612eba90320a7e4f, local2_1_m612eba90320a7e4f.state.createLegacyBlock(), 2);
         local3_2_m612eba90320a7e4f.scheduleTick(local4_3_m612eba90320a7e4f, local2_1_m612eba90320a7e4f.state.getType(), 0);
         local6_8_m612eba90320a7e4f++;
      }

      return local6_8_m612eba90320a7e4f > 0;
   }

   public SpringFeature(Codec<SpringConfiguration> arg0_m8512e2c3fb99dfab) {
      super(arg0_m8512e2c3fb99dfab);
   }
}
