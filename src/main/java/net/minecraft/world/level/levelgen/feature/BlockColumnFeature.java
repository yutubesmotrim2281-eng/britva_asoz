package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;

public class BlockColumnFeature extends Feature<BlockColumnConfiguration> {
   public BlockColumnFeature(Codec<BlockColumnConfiguration> arg0_m7352c39574d5b1d2) {
      super(arg0_m7352c39574d5b1d2);
   }

   private static void truncate(int[] arg0_m486346b0e84e95ef, int arg1_m486346b0e84e95ef, int arg2_m486346b0e84e95ef, boolean arg3_m486346b0e84e95ef) {
      int local4_1_m486346b0e84e95ef = arg1_m486346b0e84e95ef - arg2_m486346b0e84e95ef;
      int local5_4_m486346b0e84e95ef = arg3_m486346b0e84e95ef ? 1 : -1;
      int local6_7_m486346b0e84e95ef = arg3_m486346b0e84e95ef ? 0 : arg0_m486346b0e84e95ef.length - 1;
      int local7_10_m486346b0e84e95ef = arg3_m486346b0e84e95ef ? arg0_m486346b0e84e95ef.length : -1;

      for (int local8_11_m486346b0e84e95ef = local6_7_m486346b0e84e95ef;
         local8_11_m486346b0e84e95ef != local7_10_m486346b0e84e95ef && local4_1_m486346b0e84e95ef > 0;
         local8_11_m486346b0e84e95ef += local5_4_m486346b0e84e95ef
      ) {
         int local9_12_m486346b0e84e95ef = arg0_m486346b0e84e95ef[local8_11_m486346b0e84e95ef];
         int local10_13_m486346b0e84e95ef = Math.min(local9_12_m486346b0e84e95ef, local4_1_m486346b0e84e95ef);
         local4_1_m486346b0e84e95ef -= local10_13_m486346b0e84e95ef;
         arg0_m486346b0e84e95ef[local8_11_m486346b0e84e95ef] -= local10_13_m486346b0e84e95ef;
      }
   }

   @Override
   public boolean place(FeaturePlaceContext<BlockColumnConfiguration> arg0_mbbb3ec37627d7f72) {
      WorldGenLevel local2_1_mbbb3ec37627d7f72 = arg0_mbbb3ec37627d7f72.level();
      BlockColumnConfiguration local3_2_mbbb3ec37627d7f72 = arg0_mbbb3ec37627d7f72.config();
      RandomSource local4_3_mbbb3ec37627d7f72 = arg0_mbbb3ec37627d7f72.random();
      int local5_4_mbbb3ec37627d7f72 = local3_2_mbbb3ec37627d7f72.layers().size();
      int[] local6_5_mbbb3ec37627d7f72 = new int[local5_4_mbbb3ec37627d7f72];
      int local7_6_mbbb3ec37627d7f72 = 0;

      for (int local8_7_mbbb3ec37627d7f72 = 0; local8_7_mbbb3ec37627d7f72 < local5_4_mbbb3ec37627d7f72; local8_7_mbbb3ec37627d7f72++) {
         local6_5_mbbb3ec37627d7f72[local8_7_mbbb3ec37627d7f72] = local3_2_mbbb3ec37627d7f72.layers()
            .get(local8_7_mbbb3ec37627d7f72)
            .height()
            .sample(local4_3_mbbb3ec37627d7f72);
         local7_6_mbbb3ec37627d7f72 += local6_5_mbbb3ec37627d7f72[local8_7_mbbb3ec37627d7f72];
      }

      if (local7_6_mbbb3ec37627d7f72 == 0) {
         return false;
      }

      BlockPos.MutableBlockPos local8_10_mbbb3ec37627d7f72 = arg0_mbbb3ec37627d7f72.origin().mutable();
      BlockPos.MutableBlockPos local9_11_mbbb3ec37627d7f72 = local8_10_mbbb3ec37627d7f72.mutable().move(local3_2_mbbb3ec37627d7f72.direction());

      for (int local10_12_mbbb3ec37627d7f72 = 0; local10_12_mbbb3ec37627d7f72 < local7_6_mbbb3ec37627d7f72; local10_12_mbbb3ec37627d7f72++) {
         if (!local3_2_mbbb3ec37627d7f72.allowedPlacement().test(local2_1_mbbb3ec37627d7f72, local9_11_mbbb3ec37627d7f72)) {
            truncate(local6_5_mbbb3ec37627d7f72, local7_6_mbbb3ec37627d7f72, local10_12_mbbb3ec37627d7f72, local3_2_mbbb3ec37627d7f72.prioritizeTip());
            break;
         }

         local9_11_mbbb3ec37627d7f72.move(local3_2_mbbb3ec37627d7f72.direction());
      }

      for (int local10_15_mbbb3ec37627d7f72 = 0; local10_15_mbbb3ec37627d7f72 < local5_4_mbbb3ec37627d7f72; local10_15_mbbb3ec37627d7f72++) {
         int local11_16_mbbb3ec37627d7f72 = local6_5_mbbb3ec37627d7f72[local10_15_mbbb3ec37627d7f72];
         if (local11_16_mbbb3ec37627d7f72 != 0) {
            BlockColumnConfiguration.Layer local12_17_mbbb3ec37627d7f72 = local3_2_mbbb3ec37627d7f72.layers().get(local10_15_mbbb3ec37627d7f72);

            for (int local13_18_mbbb3ec37627d7f72 = 0; local13_18_mbbb3ec37627d7f72 < local11_16_mbbb3ec37627d7f72; local13_18_mbbb3ec37627d7f72++) {
               local2_1_mbbb3ec37627d7f72.setBlock(
                  local8_10_mbbb3ec37627d7f72, local12_17_mbbb3ec37627d7f72.state().getState(local4_3_mbbb3ec37627d7f72, local8_10_mbbb3ec37627d7f72), 2
               );
               local8_10_mbbb3ec37627d7f72.move(local3_2_mbbb3ec37627d7f72.direction());
            }
         }
      }

      return true;
   }
}
