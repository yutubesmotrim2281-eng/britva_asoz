package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class ProbabilityFeatureConfiguration implements FeatureConfiguration {
   public static final Codec<ProbabilityFeatureConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m7c2ba6f8f8c6cd15 -> arg0_m7c2ba6f8f8c6cd15.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(arg0_m42ebe5531da87c79 -> arg0_m42ebe5531da87c79.probability)
         )
         .apply(arg0_m7c2ba6f8f8c6cd15, ProbabilityFeatureConfiguration::new)
   );
   public final float probability;

   public ProbabilityFeatureConfiguration(float arg0_m1b92d2e0072e3c87) {
      this.probability = arg0_m1b92d2e0072e3c87;
   }
}
