package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndPlatformFeature extends Feature<NoneFeatureConfiguration> {
   public static void createEndPlatform(ServerLevelAccessor arg0_me42165c0af01b6f6, BlockPos arg1_me42165c0af01b6f6, boolean arg2_me42165c0af01b6f6) {
      BlockPos.MutableBlockPos local3_1_me42165c0af01b6f6 = arg1_me42165c0af01b6f6.mutable();

      for (int local4_2_me42165c0af01b6f6 = -2; local4_2_me42165c0af01b6f6 <= 2; local4_2_me42165c0af01b6f6++) {
         for (int local5_3_me42165c0af01b6f6 = -2; local5_3_me42165c0af01b6f6 <= 2; local5_3_me42165c0af01b6f6++) {
            for (int local6_4_me42165c0af01b6f6 = -1; local6_4_me42165c0af01b6f6 < 3; local6_4_me42165c0af01b6f6++) {
               BlockPos local7_5_me42165c0af01b6f6 = local3_1_me42165c0af01b6f6.set(arg1_me42165c0af01b6f6)
                  .move(local5_3_me42165c0af01b6f6, local6_4_me42165c0af01b6f6, local4_2_me42165c0af01b6f6);
               Block local8_8_me42165c0af01b6f6 = local6_4_me42165c0af01b6f6 == -1 ? Blocks.OBSIDIAN : Blocks.AIR;
               if (!arg0_me42165c0af01b6f6.getBlockState(local7_5_me42165c0af01b6f6).is(local8_8_me42165c0af01b6f6)) {
                  if (arg2_me42165c0af01b6f6) {
                     arg0_me42165c0af01b6f6.destroyBlock(local7_5_me42165c0af01b6f6, true, null);
                  }

                  arg0_me42165c0af01b6f6.setBlock(local7_5_me42165c0af01b6f6, local8_8_me42165c0af01b6f6.defaultBlockState(), 3);
               }
            }
         }
      }
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_mb2de9153f15d4e7a) {
      createEndPlatform(arg0_mb2de9153f15d4e7a.level(), arg0_mb2de9153f15d4e7a.origin(), false);
      return true;
   }

   public EndPlatformFeature(Codec<NoneFeatureConfiguration> arg0_me1d9eead2051e7fe) {
      super(arg0_me1d9eead2051e7fe);
   }
}
