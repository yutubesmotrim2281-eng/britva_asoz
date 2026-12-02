package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.RandomSource;

public class NormalNoise {
   private static final double INPUT_FACTOR = 1.0181268882175227;
   private static final double TARGET_DEVIATION = 0.3333333333333333;
   private final double valueFactor;
   private final PerlinNoise first;
   private final PerlinNoise second;
   private final double maxValue;
   private final NormalNoise.NoiseParameters parameters;

   @Deprecated
   public static NormalNoise createLegacyNetherBiome(RandomSource arg0_m09a868a3f661008b, NormalNoise.NoiseParameters arg1_m09a868a3f661008b) {
      return new NormalNoise(arg0_m09a868a3f661008b, arg1_m09a868a3f661008b, false);
   }

   public double getValue(double arg0_m31bbe0eff18e2750, double arg1_m31bbe0eff18e2750, double arg2_m31bbe0eff18e2750) {
      double local7_1_m31bbe0eff18e2750 = arg0_m31bbe0eff18e2750 * 1.0181268882175227;
      double local9_2_m31bbe0eff18e2750 = arg1_m31bbe0eff18e2750 * 1.0181268882175227;
      double local11_3_m31bbe0eff18e2750 = arg2_m31bbe0eff18e2750 * 1.0181268882175227;
      return (
            this.first.getValue(arg0_m31bbe0eff18e2750, arg1_m31bbe0eff18e2750, arg2_m31bbe0eff18e2750)
               + this.second.getValue(local7_1_m31bbe0eff18e2750, local9_2_m31bbe0eff18e2750, local11_3_m31bbe0eff18e2750)
         )
         * this.valueFactor;
   }

   private NormalNoise(RandomSource arg0_mda6250df2aeb13ed, NormalNoise.NoiseParameters arg1_mda6250df2aeb13ed, boolean arg2_mda6250df2aeb13ed) {
      int local4_1_mda6250df2aeb13ed = arg1_mda6250df2aeb13ed.firstOctave;
      DoubleList local5_2_mda6250df2aeb13ed = arg1_mda6250df2aeb13ed.amplitudes;
      this.parameters = arg1_mda6250df2aeb13ed;
      if (arg2_mda6250df2aeb13ed) {
         this.first = PerlinNoise.create(arg0_mda6250df2aeb13ed, local4_1_mda6250df2aeb13ed, local5_2_mda6250df2aeb13ed);
         this.second = PerlinNoise.create(arg0_mda6250df2aeb13ed, local4_1_mda6250df2aeb13ed, local5_2_mda6250df2aeb13ed);
      } else {
         this.first = PerlinNoise.createLegacyForLegacyNetherBiome(arg0_mda6250df2aeb13ed, local4_1_mda6250df2aeb13ed, local5_2_mda6250df2aeb13ed);
         this.second = PerlinNoise.createLegacyForLegacyNetherBiome(arg0_mda6250df2aeb13ed, local4_1_mda6250df2aeb13ed, local5_2_mda6250df2aeb13ed);
      }

      int local6_5_mda6250df2aeb13ed = Integer.MAX_VALUE;
      int local7_6_mda6250df2aeb13ed = Integer.MIN_VALUE;
      DoubleListIterator local8_7_mda6250df2aeb13ed = local5_2_mda6250df2aeb13ed.iterator();

      while (local8_7_mda6250df2aeb13ed.hasNext()) {
         int local9_8_mda6250df2aeb13ed = local8_7_mda6250df2aeb13ed.nextIndex();
         double local10_9_mda6250df2aeb13ed = local8_7_mda6250df2aeb13ed.nextDouble();
         if (local10_9_mda6250df2aeb13ed != 0.0) {
            local6_5_mda6250df2aeb13ed = Math.min(local6_5_mda6250df2aeb13ed, local9_8_mda6250df2aeb13ed);
            local7_6_mda6250df2aeb13ed = Math.max(local7_6_mda6250df2aeb13ed, local9_8_mda6250df2aeb13ed);
         }
      }

      this.valueFactor = 0.16666666666666666 / expectedDeviation(local7_6_mda6250df2aeb13ed - local6_5_mda6250df2aeb13ed);
      this.maxValue = (this.first.maxValue() + this.second.maxValue()) * this.valueFactor;
   }

   @VisibleForTesting
   public void parityConfigString(StringBuilder arg0_mcb1bd3a60389589b) {
      arg0_mcb1bd3a60389589b.append("NormalNoise {");
      arg0_mcb1bd3a60389589b.append("first: ");
      this.first.parityConfigString(arg0_mcb1bd3a60389589b);
      arg0_mcb1bd3a60389589b.append(", second: ");
      this.second.parityConfigString(arg0_mcb1bd3a60389589b);
      arg0_mcb1bd3a60389589b.append("}");
   }

   public NormalNoise.NoiseParameters parameters() {
      return this.parameters;
   }

   public static NormalNoise create(RandomSource arg0_m08683cbe8d6814e1, int arg1_m08683cbe8d6814e1, double... arg2_m08683cbe8d6814e1) {
      return create(arg0_m08683cbe8d6814e1, new NormalNoise.NoiseParameters(arg1_m08683cbe8d6814e1, new DoubleArrayList(arg2_m08683cbe8d6814e1)));
   }

   private static double expectedDeviation(int arg0_m1e11943292ba5ff0) {
      return 0.1 * (1.0 + 1.0 / (arg0_m1e11943292ba5ff0 + 1));
   }

   public static NormalNoise create(RandomSource arg0_m74516fc11aa7a463, NormalNoise.NoiseParameters arg1_m74516fc11aa7a463) {
      return new NormalNoise(arg0_m74516fc11aa7a463, arg1_m74516fc11aa7a463, true);
   }

   public double maxValue() {
      return this.maxValue;
   }

   public record NoiseParameters(int firstOctave, DoubleList amplitudes) {
      public static final Codec<NormalNoise.NoiseParameters> DIRECT_CODEC = RecordCodecBuilder.create(
         arg0_m280e801bebe4ad01 -> arg0_m280e801bebe4ad01.group(
               Codec.INT.fieldOf("firstOctave").forGetter(NormalNoise.NoiseParameters::firstOctave),
               Codec.DOUBLE.listOf().fieldOf("amplitudes").forGetter(NormalNoise.NoiseParameters::amplitudes)
            )
            .apply(arg0_m280e801bebe4ad01, NormalNoise.NoiseParameters::new)
      );
      public static final Codec<Holder<NormalNoise.NoiseParameters>> CODEC = RegistryFileCodec.create(Registries.NOISE, DIRECT_CODEC);

      public NoiseParameters(int arg0_mbb7d0318906d365f, List<Double> arg1_mbb7d0318906d365f) {
         this(arg0_mbb7d0318906d365f, new DoubleArrayList(arg1_mbb7d0318906d365f));
      }

      public NoiseParameters(int arg0_m77ef3f4921401da4, double arg1_m77ef3f4921401da4, double... arg2_m77ef3f4921401da4) {
         this(
            arg0_m77ef3f4921401da4,
            Util.make(new DoubleArrayList(arg2_m77ef3f4921401da4), arg1_md13c4f6762371e60 -> arg1_md13c4f6762371e60.add(0, arg1_m77ef3f4921401da4))
         );
      }
   }
}
