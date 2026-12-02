package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;

public class FillLayerFeature extends Feature<LayerConfiguration> {
   public FillLayerFeature(Codec<LayerConfiguration> arg0_mad7d149af5d6a250) {
      super(arg0_mad7d149af5d6a250);
   }

   @Override
   public boolean place(FeaturePlaceContext<LayerConfiguration> arg0_mbee49562c2fd2f1a) {
      BlockPos local2_1_mbee49562c2fd2f1a = arg0_mbee49562c2fd2f1a.origin();
      LayerConfiguration local3_2_mbee49562c2fd2f1a = arg0_mbee49562c2fd2f1a.config();
      WorldGenLevel local4_3_mbee49562c2fd2f1a = arg0_mbee49562c2fd2f1a.level();
      BlockPos.MutableBlockPos local5_4_mbee49562c2fd2f1a = new BlockPos.MutableBlockPos();

      for (int local6_5_mbee49562c2fd2f1a = 0; local6_5_mbee49562c2fd2f1a < 16; local6_5_mbee49562c2fd2f1a++) {
         for (int local7_6_mbee49562c2fd2f1a = 0; local7_6_mbee49562c2fd2f1a < 16; local7_6_mbee49562c2fd2f1a++) {
            int local8_7_mbee49562c2fd2f1a = local2_1_mbee49562c2fd2f1a.getX() + local6_5_mbee49562c2fd2f1a;
            int local9_8_mbee49562c2fd2f1a = local2_1_mbee49562c2fd2f1a.getZ() + local7_6_mbee49562c2fd2f1a;
            int local10_9_mbee49562c2fd2f1a = local4_3_mbee49562c2fd2f1a.getMinY() + local3_2_mbee49562c2fd2f1a.height;
            local5_4_mbee49562c2fd2f1a.set(local8_7_mbee49562c2fd2f1a, local10_9_mbee49562c2fd2f1a, local9_8_mbee49562c2fd2f1a);
            if (local4_3_mbee49562c2fd2f1a.getBlockState(local5_4_mbee49562c2fd2f1a).isAir()) {
               local4_3_mbee49562c2fd2f1a.setBlock(local5_4_mbee49562c2fd2f1a, local3_2_mbee49562c2fd2f1a.state, 2);
            }
         }
      }

      return true;
   }
}
