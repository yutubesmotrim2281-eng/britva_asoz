package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

public class NoiseBasedCountPlacement extends RepeatingPlacement {
   public static final MapCodec<NoiseBasedCountPlacement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mfa780ae48bfdce3e -> arg0_mfa780ae48bfdce3e.group(
            Codec.INT.fieldOf("noise_to_count_ratio").forGetter(arg0_m5b50780d8b63d61c -> arg0_m5b50780d8b63d61c.noiseToCountRatio),
            Codec.DOUBLE.fieldOf("noise_factor").forGetter(arg0_md3509d15f200eb4e -> arg0_md3509d15f200eb4e.noiseFactor),
            Codec.DOUBLE.fieldOf("noise_offset").orElse(0.0).forGetter(arg0_m5b4cf91355293fe4 -> arg0_m5b4cf91355293fe4.noiseOffset)
         )
         .apply(arg0_mfa780ae48bfdce3e, NoiseBasedCountPlacement::new)
   );
   private final int noiseToCountRatio;
   private final double noiseFactor;
   private final double noiseOffset;

   private NoiseBasedCountPlacement(int arg0_m9d943fd88035ba4a, double arg1_m9d943fd88035ba4a, double arg2_m9d943fd88035ba4a) {
      this.noiseToCountRatio = arg0_m9d943fd88035ba4a;
      this.noiseFactor = arg1_m9d943fd88035ba4a;
      this.noiseOffset = arg2_m9d943fd88035ba4a;
   }

   public static NoiseBasedCountPlacement of(int arg0_m4a68f99a9dab7a70, double arg1_m4a68f99a9dab7a70, double arg2_m4a68f99a9dab7a70) {
      return new NoiseBasedCountPlacement(arg0_m4a68f99a9dab7a70, arg1_m4a68f99a9dab7a70, arg2_m4a68f99a9dab7a70);
   }

   @Override
   protected int count(RandomSource arg0_md2d9717d55d9ba32, BlockPos arg1_md2d9717d55d9ba32) {
      double local3_1_md2d9717d55d9ba32 = Biome.BIOME_INFO_NOISE
         .getValue(arg1_md2d9717d55d9ba32.getX() / this.noiseFactor, arg1_md2d9717d55d9ba32.getZ() / this.noiseFactor, false);
      return (int)Math.ceil((local3_1_md2d9717d55d9ba32 + this.noiseOffset) * this.noiseToCountRatio);
   }

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.NOISE_BASED_COUNT;
   }
}
