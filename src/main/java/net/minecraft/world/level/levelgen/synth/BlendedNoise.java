package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.stream.IntStream;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

public class BlendedNoise implements DensityFunction.SimpleFunction {
   private static final Codec<Double> SCALE_RANGE = Codec.doubleRange(0.001, 1000.0);
   private static final MapCodec<BlendedNoise> DATA_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1e3faef580bef417 -> arg0_m1e3faef580bef417.group(
            SCALE_RANGE.fieldOf("xz_scale").forGetter(arg0_mafd178142e593dc5 -> arg0_mafd178142e593dc5.xzScale),
            SCALE_RANGE.fieldOf("y_scale").forGetter(arg0_mf9d2be04a2c31734 -> arg0_mf9d2be04a2c31734.yScale),
            SCALE_RANGE.fieldOf("xz_factor").forGetter(arg0_mbf231cea57b9eeb3 -> arg0_mbf231cea57b9eeb3.xzFactor),
            SCALE_RANGE.fieldOf("y_factor").forGetter(arg0_mf25809acb1b57b96 -> arg0_mf25809acb1b57b96.yFactor),
            Codec.doubleRange(1.0, 8.0).fieldOf("smear_scale_multiplier").forGetter(arg0_m3a23855bee01e957 -> arg0_m3a23855bee01e957.smearScaleMultiplier)
         )
         .apply(arg0_m1e3faef580bef417, BlendedNoise::createUnseeded)
   );
   public static final KeyDispatchDataCodec<BlendedNoise> CODEC = KeyDispatchDataCodec.of(DATA_CODEC);
   private final PerlinNoise minLimitNoise;
   private final PerlinNoise maxLimitNoise;
   private final PerlinNoise mainNoise;
   private final double xzMultiplier;
   private final double yMultiplier;
   private final double xzFactor;
   private final double yFactor;
   private final double smearScaleMultiplier;
   private final double maxValue;
   private final double xzScale;
   private final double yScale;

   @Override
   public double minValue() {
      return -this.maxValue();
   }

   public static BlendedNoise createUnseeded(
      double arg0_ma0cf75453e0ee945, double arg1_ma0cf75453e0ee945, double arg2_ma0cf75453e0ee945, double arg3_ma0cf75453e0ee945, double arg4_ma0cf75453e0ee945
   ) {
      return new BlendedNoise(
         new XoroshiroRandomSource(0L), arg0_ma0cf75453e0ee945, arg1_ma0cf75453e0ee945, arg2_ma0cf75453e0ee945, arg3_ma0cf75453e0ee945, arg4_ma0cf75453e0ee945
      );
   }

   public BlendedNoise withNewRandom(RandomSource arg0_mca92931d7499f321) {
      return new BlendedNoise(arg0_mca92931d7499f321, this.xzScale, this.yScale, this.xzFactor, this.yFactor, this.smearScaleMultiplier);
   }

   @Override
   public KeyDispatchDataCodec<? extends DensityFunction> codec() {
      return CODEC;
   }

   @VisibleForTesting
   public BlendedNoise(
      RandomSource arg0_mfb88cbb1516c934b,
      double arg1_mfb88cbb1516c934b,
      double arg2_mfb88cbb1516c934b,
      double arg3_mfb88cbb1516c934b,
      double arg4_mfb88cbb1516c934b,
      double arg5_mfb88cbb1516c934b
   ) {
      this(
         PerlinNoise.createLegacyForBlendedNoise(arg0_mfb88cbb1516c934b, IntStream.rangeClosed(-15, 0)),
         PerlinNoise.createLegacyForBlendedNoise(arg0_mfb88cbb1516c934b, IntStream.rangeClosed(-15, 0)),
         PerlinNoise.createLegacyForBlendedNoise(arg0_mfb88cbb1516c934b, IntStream.rangeClosed(-7, 0)),
         arg1_mfb88cbb1516c934b,
         arg2_mfb88cbb1516c934b,
         arg3_mfb88cbb1516c934b,
         arg4_mfb88cbb1516c934b,
         arg5_mfb88cbb1516c934b
      );
   }

   @VisibleForTesting
   public void parityConfigString(StringBuilder arg0_m9e37b6b7feb34933) {
      arg0_m9e37b6b7feb34933.append("BlendedNoise{minLimitNoise=");
      this.minLimitNoise.parityConfigString(arg0_m9e37b6b7feb34933);
      arg0_m9e37b6b7feb34933.append(", maxLimitNoise=");
      this.maxLimitNoise.parityConfigString(arg0_m9e37b6b7feb34933);
      arg0_m9e37b6b7feb34933.append(", mainNoise=");
      this.mainNoise.parityConfigString(arg0_m9e37b6b7feb34933);
      arg0_m9e37b6b7feb34933.append(
            String.format(
               Locale.ROOT,
               ", xzScale=%.3f, yScale=%.3f, xzMainScale=%.3f, yMainScale=%.3f, cellWidth=4, cellHeight=8",
               684.412,
               684.412,
               8.555150000000001,
               4.277575000000001
            )
         )
         .append('}');
   }

   private BlendedNoise(
      PerlinNoise arg0_m71752baa82216c15,
      PerlinNoise arg1_m71752baa82216c15,
      PerlinNoise arg2_m71752baa82216c15,
      double arg3_m71752baa82216c15,
      double arg4_m71752baa82216c15,
      double arg5_m71752baa82216c15,
      double arg6_m71752baa82216c15,
      double arg7_m71752baa82216c15
   ) {
      this.minLimitNoise = arg0_m71752baa82216c15;
      this.maxLimitNoise = arg1_m71752baa82216c15;
      this.mainNoise = arg2_m71752baa82216c15;
      this.xzScale = arg3_m71752baa82216c15;
      this.yScale = arg4_m71752baa82216c15;
      this.xzFactor = arg5_m71752baa82216c15;
      this.yFactor = arg6_m71752baa82216c15;
      this.smearScaleMultiplier = arg7_m71752baa82216c15;
      this.xzMultiplier = 684.412 * this.xzScale;
      this.yMultiplier = 684.412 * this.yScale;
      this.maxValue = arg0_m71752baa82216c15.maxBrokenValue(this.yMultiplier);
   }

   @Override
   public double maxValue() {
      return this.maxValue;
   }

   @Override
   public double compute(DensityFunction.FunctionContext arg0_ma5bebe9ca5db9c3b) {
      double local2_1_ma5bebe9ca5db9c3b = arg0_ma5bebe9ca5db9c3b.blockX() * this.xzMultiplier;
      double local4_2_ma5bebe9ca5db9c3b = arg0_ma5bebe9ca5db9c3b.blockY() * this.yMultiplier;
      double local6_3_ma5bebe9ca5db9c3b = arg0_ma5bebe9ca5db9c3b.blockZ() * this.xzMultiplier;
      double local8_4_ma5bebe9ca5db9c3b = local2_1_ma5bebe9ca5db9c3b / this.xzFactor;
      double local10_5_ma5bebe9ca5db9c3b = local4_2_ma5bebe9ca5db9c3b / this.yFactor;
      double local12_6_ma5bebe9ca5db9c3b = local6_3_ma5bebe9ca5db9c3b / this.xzFactor;
      double local14_7_ma5bebe9ca5db9c3b = this.yMultiplier * this.smearScaleMultiplier;
      double local16_8_ma5bebe9ca5db9c3b = local14_7_ma5bebe9ca5db9c3b / this.yFactor;
      double local18_9_ma5bebe9ca5db9c3b = 0.0;
      double local20_10_ma5bebe9ca5db9c3b = 0.0;
      double local22_11_ma5bebe9ca5db9c3b = 0.0;
      boolean local24_12_ma5bebe9ca5db9c3b = true;
      double local25_13_ma5bebe9ca5db9c3b = 1.0;

      for (int local27_14_ma5bebe9ca5db9c3b = 0; local27_14_ma5bebe9ca5db9c3b < 8; local27_14_ma5bebe9ca5db9c3b++) {
         ImprovedNoise local28_15_ma5bebe9ca5db9c3b = this.mainNoise.getOctaveNoise(local27_14_ma5bebe9ca5db9c3b);
         if (local28_15_ma5bebe9ca5db9c3b != null) {
            local22_11_ma5bebe9ca5db9c3b += local28_15_ma5bebe9ca5db9c3b.noise(
                  PerlinNoise.wrap(local8_4_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b),
                  PerlinNoise.wrap(local10_5_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b),
                  PerlinNoise.wrap(local12_6_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b),
                  local16_8_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b,
                  local10_5_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b
               )
               / local25_13_ma5bebe9ca5db9c3b;
         }

         local25_13_ma5bebe9ca5db9c3b /= 2.0;
      }

      double local27_19_ma5bebe9ca5db9c3b = (local22_11_ma5bebe9ca5db9c3b / 10.0 + 1.0) / 2.0;
      boolean local29_22_ma5bebe9ca5db9c3b = local27_19_ma5bebe9ca5db9c3b >= 1.0;
      boolean local30_25_ma5bebe9ca5db9c3b = local27_19_ma5bebe9ca5db9c3b <= 0.0;
      local25_13_ma5bebe9ca5db9c3b = 1.0;

      for (int local31_26_ma5bebe9ca5db9c3b = 0; local31_26_ma5bebe9ca5db9c3b < 16; local31_26_ma5bebe9ca5db9c3b++) {
         double local32_27_ma5bebe9ca5db9c3b = PerlinNoise.wrap(local2_1_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b);
         double local34_28_ma5bebe9ca5db9c3b = PerlinNoise.wrap(local4_2_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b);
         double local36_29_ma5bebe9ca5db9c3b = PerlinNoise.wrap(local6_3_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b);
         double local38_30_ma5bebe9ca5db9c3b = local14_7_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b;
         if (!local29_22_ma5bebe9ca5db9c3b) {
            ImprovedNoise local40_31_ma5bebe9ca5db9c3b = this.minLimitNoise.getOctaveNoise(local31_26_ma5bebe9ca5db9c3b);
            if (local40_31_ma5bebe9ca5db9c3b != null) {
               local18_9_ma5bebe9ca5db9c3b += local40_31_ma5bebe9ca5db9c3b.noise(
                     local32_27_ma5bebe9ca5db9c3b,
                     local34_28_ma5bebe9ca5db9c3b,
                     local36_29_ma5bebe9ca5db9c3b,
                     local38_30_ma5bebe9ca5db9c3b,
                     local4_2_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b
                  )
                  / local25_13_ma5bebe9ca5db9c3b;
            }
         }

         if (!local30_25_ma5bebe9ca5db9c3b) {
            ImprovedNoise local40_33_ma5bebe9ca5db9c3b = this.maxLimitNoise.getOctaveNoise(local31_26_ma5bebe9ca5db9c3b);
            if (local40_33_ma5bebe9ca5db9c3b != null) {
               local20_10_ma5bebe9ca5db9c3b += local40_33_ma5bebe9ca5db9c3b.noise(
                     local32_27_ma5bebe9ca5db9c3b,
                     local34_28_ma5bebe9ca5db9c3b,
                     local36_29_ma5bebe9ca5db9c3b,
                     local38_30_ma5bebe9ca5db9c3b,
                     local4_2_ma5bebe9ca5db9c3b * local25_13_ma5bebe9ca5db9c3b
                  )
                  / local25_13_ma5bebe9ca5db9c3b;
            }
         }

         local25_13_ma5bebe9ca5db9c3b /= 2.0;
      }

      return Mth.clampedLerp(local18_9_ma5bebe9ca5db9c3b / 512.0, local20_10_ma5bebe9ca5db9c3b / 512.0, local27_19_ma5bebe9ca5db9c3b) / 128.0;
   }
}
