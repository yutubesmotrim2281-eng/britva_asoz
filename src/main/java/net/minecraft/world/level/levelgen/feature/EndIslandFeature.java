package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndIslandFeature extends Feature<NoneFeatureConfiguration> {
   public EndIslandFeature(Codec<NoneFeatureConfiguration> arg0_m4b7d709aca9864c4) {
      super(arg0_m4b7d709aca9864c4);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_mb10be3926129f2fb) {
      WorldGenLevel local2_1_mb10be3926129f2fb = arg0_mb10be3926129f2fb.level();
      RandomSource local3_2_mb10be3926129f2fb = arg0_mb10be3926129f2fb.random();
      BlockPos local4_3_mb10be3926129f2fb = arg0_mb10be3926129f2fb.origin();
      float local5_4_mb10be3926129f2fb = local3_2_mb10be3926129f2fb.nextInt(3) + 4.0F;

      for (int local6_5_mb10be3926129f2fb = 0; local5_4_mb10be3926129f2fb > 0.5F; local6_5_mb10be3926129f2fb--) {
         for (int local7_6_mb10be3926129f2fb = Mth.floor(-local5_4_mb10be3926129f2fb);
            local7_6_mb10be3926129f2fb <= Mth.ceil(local5_4_mb10be3926129f2fb);
            local7_6_mb10be3926129f2fb++
         ) {
            for (int local8_7_mb10be3926129f2fb = Mth.floor(-local5_4_mb10be3926129f2fb);
               local8_7_mb10be3926129f2fb <= Mth.ceil(local5_4_mb10be3926129f2fb);
               local8_7_mb10be3926129f2fb++
            ) {
               if (local7_6_mb10be3926129f2fb * local7_6_mb10be3926129f2fb + local8_7_mb10be3926129f2fb * local8_7_mb10be3926129f2fb
                  <= (local5_4_mb10be3926129f2fb + 1.0F) * (local5_4_mb10be3926129f2fb + 1.0F)) {
                  this.setBlock(
                     local2_1_mb10be3926129f2fb,
                     local4_3_mb10be3926129f2fb.offset(local7_6_mb10be3926129f2fb, local6_5_mb10be3926129f2fb, local8_7_mb10be3926129f2fb),
                     Blocks.END_STONE.defaultBlockState()
                  );
               }
            }
         }

         local5_4_mb10be3926129f2fb -= local3_2_mb10be3926129f2fb.nextInt(2) + 0.5F;
      }

      return true;
   }
}
