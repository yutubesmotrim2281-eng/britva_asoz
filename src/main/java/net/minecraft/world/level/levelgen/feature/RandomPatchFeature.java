package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;

public class RandomPatchFeature extends Feature<RandomPatchConfiguration> {
   public RandomPatchFeature(Codec<RandomPatchConfiguration> arg0_mce8f2fb720ba2c58) {
      super(arg0_mce8f2fb720ba2c58);
   }

   @Override
   public boolean place(FeaturePlaceContext<RandomPatchConfiguration> arg0_m8f24abd6c8a25483) {
      RandomPatchConfiguration local2_1_m8f24abd6c8a25483 = arg0_m8f24abd6c8a25483.config();
      RandomSource local3_2_m8f24abd6c8a25483 = arg0_m8f24abd6c8a25483.random();
      BlockPos local4_3_m8f24abd6c8a25483 = arg0_m8f24abd6c8a25483.origin();
      WorldGenLevel local5_4_m8f24abd6c8a25483 = arg0_m8f24abd6c8a25483.level();
      int local6_5_m8f24abd6c8a25483 = 0;
      BlockPos.MutableBlockPos local7_6_m8f24abd6c8a25483 = new BlockPos.MutableBlockPos();
      int local8_7_m8f24abd6c8a25483 = local2_1_m8f24abd6c8a25483.xzSpread() + 1;
      int local9_8_m8f24abd6c8a25483 = local2_1_m8f24abd6c8a25483.ySpread() + 1;

      for (int local10_9_m8f24abd6c8a25483 = 0; local10_9_m8f24abd6c8a25483 < local2_1_m8f24abd6c8a25483.tries(); local10_9_m8f24abd6c8a25483++) {
         local7_6_m8f24abd6c8a25483.setWithOffset(
            local4_3_m8f24abd6c8a25483,
            local3_2_m8f24abd6c8a25483.nextInt(local8_7_m8f24abd6c8a25483) - local3_2_m8f24abd6c8a25483.nextInt(local8_7_m8f24abd6c8a25483),
            local3_2_m8f24abd6c8a25483.nextInt(local9_8_m8f24abd6c8a25483) - local3_2_m8f24abd6c8a25483.nextInt(local9_8_m8f24abd6c8a25483),
            local3_2_m8f24abd6c8a25483.nextInt(local8_7_m8f24abd6c8a25483) - local3_2_m8f24abd6c8a25483.nextInt(local8_7_m8f24abd6c8a25483)
         );
         if (local2_1_m8f24abd6c8a25483.feature()
            .value()
            .place(local5_4_m8f24abd6c8a25483, arg0_m8f24abd6c8a25483.chunkGenerator(), local3_2_m8f24abd6c8a25483, local7_6_m8f24abd6c8a25483)) {
            local6_5_m8f24abd6c8a25483++;
         }
      }

      return local6_5_m8f24abd6c8a25483 > 0;
   }
}
