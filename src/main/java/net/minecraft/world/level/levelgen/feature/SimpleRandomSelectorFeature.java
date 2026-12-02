package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class SimpleRandomSelectorFeature extends Feature<SimpleRandomFeatureConfiguration> {
   public SimpleRandomSelectorFeature(Codec<SimpleRandomFeatureConfiguration> arg0_m7d4dfd60a9086e70) {
      super(arg0_m7d4dfd60a9086e70);
   }

   @Override
   public boolean place(FeaturePlaceContext<SimpleRandomFeatureConfiguration> arg0_m6af718443f91a609) {
      RandomSource local2_1_m6af718443f91a609 = arg0_m6af718443f91a609.random();
      SimpleRandomFeatureConfiguration local3_2_m6af718443f91a609 = arg0_m6af718443f91a609.config();
      WorldGenLevel local4_3_m6af718443f91a609 = arg0_m6af718443f91a609.level();
      BlockPos local5_4_m6af718443f91a609 = arg0_m6af718443f91a609.origin();
      ChunkGenerator local6_5_m6af718443f91a609 = arg0_m6af718443f91a609.chunkGenerator();
      int local7_6_m6af718443f91a609 = local2_1_m6af718443f91a609.nextInt(local3_2_m6af718443f91a609.features.size());
      PlacedFeature local8_7_m6af718443f91a609 = local3_2_m6af718443f91a609.features.get(local7_6_m6af718443f91a609).value();
      return local8_7_m6af718443f91a609.place(local4_3_m6af718443f91a609, local6_5_m6af718443f91a609, local2_1_m6af718443f91a609, local5_4_m6af718443f91a609);
   }
}
