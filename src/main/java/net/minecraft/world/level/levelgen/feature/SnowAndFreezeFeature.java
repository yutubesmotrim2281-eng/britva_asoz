package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SnowAndFreezeFeature extends Feature<NoneFeatureConfiguration> {
   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_mf88eef536af0add0) {
      WorldGenLevel local2_1_mf88eef536af0add0 = arg0_mf88eef536af0add0.level();
      BlockPos local3_2_mf88eef536af0add0 = arg0_mf88eef536af0add0.origin();
      BlockPos.MutableBlockPos local4_3_mf88eef536af0add0 = new BlockPos.MutableBlockPos();
      BlockPos.MutableBlockPos local5_4_mf88eef536af0add0 = new BlockPos.MutableBlockPos();

      for (int local6_5_mf88eef536af0add0 = 0; local6_5_mf88eef536af0add0 < 16; local6_5_mf88eef536af0add0++) {
         for (int local7_6_mf88eef536af0add0 = 0; local7_6_mf88eef536af0add0 < 16; local7_6_mf88eef536af0add0++) {
            int local8_7_mf88eef536af0add0 = local3_2_mf88eef536af0add0.getX() + local6_5_mf88eef536af0add0;
            int local9_8_mf88eef536af0add0 = local3_2_mf88eef536af0add0.getZ() + local7_6_mf88eef536af0add0;
            int local10_9_mf88eef536af0add0 = local2_1_mf88eef536af0add0.getHeight(
               Heightmap.Types.MOTION_BLOCKING, local8_7_mf88eef536af0add0, local9_8_mf88eef536af0add0
            );
            local4_3_mf88eef536af0add0.set(local8_7_mf88eef536af0add0, local10_9_mf88eef536af0add0, local9_8_mf88eef536af0add0);
            local5_4_mf88eef536af0add0.set(local4_3_mf88eef536af0add0).move(Direction.DOWN, 1);
            Biome local11_10_mf88eef536af0add0 = local2_1_mf88eef536af0add0.getBiome(local4_3_mf88eef536af0add0).value();
            if (local11_10_mf88eef536af0add0.shouldFreeze(local2_1_mf88eef536af0add0, local5_4_mf88eef536af0add0, false)) {
               local2_1_mf88eef536af0add0.setBlock(local5_4_mf88eef536af0add0, Blocks.ICE.defaultBlockState(), 2);
            }

            if (local11_10_mf88eef536af0add0.shouldSnow(local2_1_mf88eef536af0add0, local4_3_mf88eef536af0add0)) {
               local2_1_mf88eef536af0add0.setBlock(local4_3_mf88eef536af0add0, Blocks.SNOW.defaultBlockState(), 2);
               BlockState local12_12_mf88eef536af0add0 = local2_1_mf88eef536af0add0.getBlockState(local5_4_mf88eef536af0add0);
               if (local12_12_mf88eef536af0add0.hasProperty(SnowyDirtBlock.SNOWY)) {
                  local2_1_mf88eef536af0add0.setBlock(local5_4_mf88eef536af0add0, local12_12_mf88eef536af0add0.setValue(SnowyDirtBlock.SNOWY, true), 2);
               }
            }
         }
      }

      return true;
   }

   public SnowAndFreezeFeature(Codec<NoneFeatureConfiguration> arg0_mc61493fbbfe67ca1) {
      super(arg0_mc61493fbbfe67ca1);
   }
}
