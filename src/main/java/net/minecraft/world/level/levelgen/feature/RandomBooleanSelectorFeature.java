package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.RandomBooleanFeatureConfiguration;

public class RandomBooleanSelectorFeature extends Feature<RandomBooleanFeatureConfiguration> {
   public RandomBooleanSelectorFeature(Codec<RandomBooleanFeatureConfiguration> arg0_m4a67076a11750170) {
      super(arg0_m4a67076a11750170);
   }

   @Override
   public boolean place(FeaturePlaceContext<RandomBooleanFeatureConfiguration> arg0_m5c2d2e0a922c3b24) {
      RandomSource local2_1_m5c2d2e0a922c3b24 = arg0_m5c2d2e0a922c3b24.random();
      RandomBooleanFeatureConfiguration local3_2_m5c2d2e0a922c3b24 = arg0_m5c2d2e0a922c3b24.config();
      WorldGenLevel local4_3_m5c2d2e0a922c3b24 = arg0_m5c2d2e0a922c3b24.level();
      ChunkGenerator local5_4_m5c2d2e0a922c3b24 = arg0_m5c2d2e0a922c3b24.chunkGenerator();
      BlockPos local6_5_m5c2d2e0a922c3b24 = arg0_m5c2d2e0a922c3b24.origin();
      boolean local7_6_m5c2d2e0a922c3b24 = local2_1_m5c2d2e0a922c3b24.nextBoolean();
      return (local7_6_m5c2d2e0a922c3b24 ? local3_2_m5c2d2e0a922c3b24.featureTrue : local3_2_m5c2d2e0a922c3b24.featureFalse)
         .value()
         .place(local4_3_m5c2d2e0a922c3b24, local5_4_m5c2d2e0a922c3b24, local2_1_m5c2d2e0a922c3b24, local6_5_m5c2d2e0a922c3b24);
   }
}
