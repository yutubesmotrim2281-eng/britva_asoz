package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;

public class PerlinNoise {
   private static final int ROUND_OFF = 33554432;
   private final ImprovedNoise[] noiseLevels;
   private final int firstOctave;
   private final DoubleList amplitudes;
   private final double lowestFreqValueFactor;
   private final double lowestFreqInputFactor;
   private final double maxValue;

   private static void skipOctave(RandomSource arg0_m18c75f2638a2dd92) {
      arg0_m18c75f2638a2dd92.consumeCount(262);
   }

   public double getValue(double arg0_mc8166f05d23569ba, double arg1_mc8166f05d23569ba, double arg2_mc8166f05d23569ba) {
      return this.getValue(arg0_mc8166f05d23569ba, arg1_mc8166f05d23569ba, arg2_mc8166f05d23569ba, 0.0, 0.0, false);
   }

   protected DoubleList amplitudes() {
      return this.amplitudes;
   }

   public static PerlinNoise create(RandomSource arg0_m20431c223055f5c1, List<Integer> arg1_m20431c223055f5c1) {
      return new PerlinNoise(arg0_m20431c223055f5c1, makeAmplitudes(new IntRBTreeSet(arg1_m20431c223055f5c1)), true);
   }

   protected double maxValue() {
      return this.maxValue;
   }

   protected PerlinNoise(RandomSource arg0_m55fc2f6644a75e77, Pair<Integer, DoubleList> arg1_m55fc2f6644a75e77, boolean arg2_m55fc2f6644a75e77) {
      this.firstOctave = arg1_m55fc2f6644a75e77.getFirst();
      this.amplitudes = arg1_m55fc2f6644a75e77.getSecond();
      int local4_1_m55fc2f6644a75e77 = this.amplitudes.size();
      int local5_2_m55fc2f6644a75e77 = -this.firstOctave;
      this.noiseLevels = new ImprovedNoise[local4_1_m55fc2f6644a75e77];
      if (arg2_m55fc2f6644a75e77) {
         PositionalRandomFactory local6_3_m55fc2f6644a75e77 = arg0_m55fc2f6644a75e77.forkPositional();

         for (int local7_4_m55fc2f6644a75e77 = 0; local7_4_m55fc2f6644a75e77 < local4_1_m55fc2f6644a75e77; local7_4_m55fc2f6644a75e77++) {
            if (this.amplitudes.getDouble(local7_4_m55fc2f6644a75e77) != 0.0) {
               int local8_5_m55fc2f6644a75e77 = this.firstOctave + local7_4_m55fc2f6644a75e77;
               this.noiseLevels[local7_4_m55fc2f6644a75e77] = new ImprovedNoise(local6_3_m55fc2f6644a75e77.fromHashOf("octave_" + local8_5_m55fc2f6644a75e77));
            }
         }
      } else {
         ImprovedNoise local6_9_m55fc2f6644a75e77 = new ImprovedNoise(arg0_m55fc2f6644a75e77);
         if (local5_2_m55fc2f6644a75e77 >= 0 && local5_2_m55fc2f6644a75e77 < local4_1_m55fc2f6644a75e77) {
            double local7_10_m55fc2f6644a75e77 = this.amplitudes.getDouble(local5_2_m55fc2f6644a75e77);
            if (local7_10_m55fc2f6644a75e77 != 0.0) {
               this.noiseLevels[local5_2_m55fc2f6644a75e77] = local6_9_m55fc2f6644a75e77;
            }
         }

         for (int local7_12_m55fc2f6644a75e77 = local5_2_m55fc2f6644a75e77 - 1; local7_12_m55fc2f6644a75e77 >= 0; local7_12_m55fc2f6644a75e77--) {
            if (local7_12_m55fc2f6644a75e77 < local4_1_m55fc2f6644a75e77) {
               double local8_13_m55fc2f6644a75e77 = this.amplitudes.getDouble(local7_12_m55fc2f6644a75e77);
               if (local8_13_m55fc2f6644a75e77 != 0.0) {
                  this.noiseLevels[local7_12_m55fc2f6644a75e77] = new ImprovedNoise(arg0_m55fc2f6644a75e77);
               } else {
                  skipOctave(arg0_m55fc2f6644a75e77);
               }
            } else {
               skipOctave(arg0_m55fc2f6644a75e77);
            }
         }

         if (Arrays.stream(this.noiseLevels).filter(Objects::nonNull).count()
            != this.amplitudes.stream().filter(arg0_m8a2854567f464765 -> arg0_m8a2854567f464765 != 0.0).count()) {
            throw new IllegalStateException("Failed to create correct number of noise levels for given non-zero amplitudes");
         }

         if (local5_2_m55fc2f6644a75e77 < local4_1_m55fc2f6644a75e77 - 1) {
            throw new IllegalArgumentException("Positive octaves are temporarily disabled");
         }
      }

      this.lowestFreqInputFactor = Math.pow(2.0, -local5_2_m55fc2f6644a75e77);
      this.lowestFreqValueFactor = Math.pow(2.0, local4_1_m55fc2f6644a75e77 - 1) / (Math.pow(2.0, local4_1_m55fc2f6644a75e77) - 1.0);
      this.maxValue = this.edgeValue(2.0);
   }

   private double edgeValue(double arg0_m56d4bd1b0d755f5c) {
      double local3_1_m56d4bd1b0d755f5c = 0.0;
      double local5_2_m56d4bd1b0d755f5c = this.lowestFreqValueFactor;

      for (int local7_3_m56d4bd1b0d755f5c = 0; local7_3_m56d4bd1b0d755f5c < this.noiseLevels.length; local7_3_m56d4bd1b0d755f5c++) {
         ImprovedNoise local8_4_m56d4bd1b0d755f5c = this.noiseLevels[local7_3_m56d4bd1b0d755f5c];
         if (local8_4_m56d4bd1b0d755f5c != null) {
            local3_1_m56d4bd1b0d755f5c += this.amplitudes.getDouble(local7_3_m56d4bd1b0d755f5c) * arg0_m56d4bd1b0d755f5c * local5_2_m56d4bd1b0d755f5c;
         }

         local5_2_m56d4bd1b0d755f5c /= 2.0;
      }

      return local3_1_m56d4bd1b0d755f5c;
   }

   public static PerlinNoise create(RandomSource arg0_m74a10b317e803488, IntStream arg1_m74a10b317e803488) {
      return create(arg0_m74a10b317e803488, arg1_m74a10b317e803488.boxed().collect(ImmutableList.toImmutableList()));
   }

   @VisibleForTesting
   public void parityConfigString(StringBuilder arg0_m347696a9324fc1f5) {
      arg0_m347696a9324fc1f5.append("PerlinNoise{");
      List<String> local2_1_m347696a9324fc1f5 = this.amplitudes
         .stream()
         .map(arg0_ma47f426acaf8898c -> String.format(Locale.ROOT, "%.2f", arg0_ma47f426acaf8898c))
         .toList();
      arg0_m347696a9324fc1f5.append("first octave: ")
         .append(this.firstOctave)
         .append(", amplitudes: ")
         .append(local2_1_m347696a9324fc1f5)
         .append(", noise levels: [");

      for (int local3_2_m347696a9324fc1f5 = 0; local3_2_m347696a9324fc1f5 < this.noiseLevels.length; local3_2_m347696a9324fc1f5++) {
         arg0_m347696a9324fc1f5.append(local3_2_m347696a9324fc1f5).append(": ");
         ImprovedNoise local4_3_m347696a9324fc1f5 = this.noiseLevels[local3_2_m347696a9324fc1f5];
         if (local4_3_m347696a9324fc1f5 == null) {
            arg0_m347696a9324fc1f5.append("null");
         } else {
            local4_3_m347696a9324fc1f5.parityConfigString(arg0_m347696a9324fc1f5);
         }

         arg0_m347696a9324fc1f5.append(", ");
      }

      arg0_m347696a9324fc1f5.append("]");
      arg0_m347696a9324fc1f5.append("}");
   }

   @Deprecated
   public static PerlinNoise createLegacyForLegacyNetherBiome(
      RandomSource arg0_md7bd1470799dd403, int arg1_md7bd1470799dd403, DoubleList arg2_md7bd1470799dd403
   ) {
      return new PerlinNoise(arg0_md7bd1470799dd403, Pair.of(arg1_md7bd1470799dd403, arg2_md7bd1470799dd403), false);
   }

   protected int firstOctave() {
      return this.firstOctave;
   }

   private static Pair<Integer, DoubleList> makeAmplitudes(IntSortedSet arg0_mf76fb5752d74d58f) {
      if (arg0_mf76fb5752d74d58f.isEmpty()) {
         throw new IllegalArgumentException("Need some octaves!");
      }

      int local1_2_mf76fb5752d74d58f = -arg0_mf76fb5752d74d58f.firstInt();
      int local2_3_mf76fb5752d74d58f = arg0_mf76fb5752d74d58f.lastInt();
      int local3_4_mf76fb5752d74d58f = local1_2_mf76fb5752d74d58f + local2_3_mf76fb5752d74d58f + 1;
      if (local3_4_mf76fb5752d74d58f < 1) {
         throw new IllegalArgumentException("Total number of octaves needs to be >= 1");
      }

      DoubleList local4_6_mf76fb5752d74d58f = new DoubleArrayList(new double[local3_4_mf76fb5752d74d58f]);
      IntBidirectionalIterator local5_7_mf76fb5752d74d58f = arg0_mf76fb5752d74d58f.iterator();

      while (local5_7_mf76fb5752d74d58f.hasNext()) {
         int local6_8_mf76fb5752d74d58f = local5_7_mf76fb5752d74d58f.nextInt();
         local4_6_mf76fb5752d74d58f.set(local6_8_mf76fb5752d74d58f + local1_2_mf76fb5752d74d58f, 1.0);
      }

      return Pair.of(-local1_2_mf76fb5752d74d58f, local4_6_mf76fb5752d74d58f);
   }

   public static PerlinNoise create(
      RandomSource arg0_md4f706901fdc87ba, int arg1_md4f706901fdc87ba, double arg2_md4f706901fdc87ba, double... arg3_md4f706901fdc87ba
   ) {
      DoubleArrayList local5_1_md4f706901fdc87ba = new DoubleArrayList(arg3_md4f706901fdc87ba);
      local5_1_md4f706901fdc87ba.add(0, arg2_md4f706901fdc87ba);
      return new PerlinNoise(arg0_md4f706901fdc87ba, Pair.of(arg1_md4f706901fdc87ba, local5_1_md4f706901fdc87ba), true);
   }

   @Nullable
   public ImprovedNoise getOctaveNoise(int arg0_md51479c5091ce915) {
      return this.noiseLevels[this.noiseLevels.length - 1 - arg0_md51479c5091ce915];
   }

   public static PerlinNoise create(RandomSource arg0_m6f3ea9aff679b89a, int arg1_m6f3ea9aff679b89a, DoubleList arg2_m6f3ea9aff679b89a) {
      return new PerlinNoise(arg0_m6f3ea9aff679b89a, Pair.of(arg1_m6f3ea9aff679b89a, arg2_m6f3ea9aff679b89a), true);
   }

   @Deprecated
   public double getValue(
      double arg0_me01352efc22e2a7d,
      double arg1_me01352efc22e2a7d,
      double arg2_me01352efc22e2a7d,
      double arg3_me01352efc22e2a7d,
      double arg4_me01352efc22e2a7d,
      boolean arg5_me01352efc22e2a7d
   ) {
      double local12_1_me01352efc22e2a7d = 0.0;
      double local14_2_me01352efc22e2a7d = this.lowestFreqInputFactor;
      double local16_3_me01352efc22e2a7d = this.lowestFreqValueFactor;

      for (int local18_4_me01352efc22e2a7d = 0; local18_4_me01352efc22e2a7d < this.noiseLevels.length; local18_4_me01352efc22e2a7d++) {
         ImprovedNoise local19_5_me01352efc22e2a7d = this.noiseLevels[local18_4_me01352efc22e2a7d];
         if (local19_5_me01352efc22e2a7d != null) {
            double local20_8_me01352efc22e2a7d = local19_5_me01352efc22e2a7d.noise(
               wrap(arg0_me01352efc22e2a7d * local14_2_me01352efc22e2a7d),
               arg5_me01352efc22e2a7d ? -local19_5_me01352efc22e2a7d.yo : wrap(arg1_me01352efc22e2a7d * local14_2_me01352efc22e2a7d),
               wrap(arg2_me01352efc22e2a7d * local14_2_me01352efc22e2a7d),
               arg3_me01352efc22e2a7d * local14_2_me01352efc22e2a7d,
               arg4_me01352efc22e2a7d * local14_2_me01352efc22e2a7d
            );
            local12_1_me01352efc22e2a7d += this.amplitudes.getDouble(local18_4_me01352efc22e2a7d) * local20_8_me01352efc22e2a7d * local16_3_me01352efc22e2a7d;
         }

         local14_2_me01352efc22e2a7d *= 2.0;
         local16_3_me01352efc22e2a7d /= 2.0;
      }

      return local12_1_me01352efc22e2a7d;
   }

   public static double wrap(double arg0_mfb195209dd6a10a6) {
      return arg0_mfb195209dd6a10a6 - Mth.lfloor(arg0_mfb195209dd6a10a6 / 3.3554432E7 + 0.5) * 3.3554432E7;
   }

   public double maxBrokenValue(double arg0_m5d273efa7571ed8f) {
      return this.edgeValue(arg0_m5d273efa7571ed8f + 2.0);
   }

   @Deprecated
   public static PerlinNoise createLegacyForBlendedNoise(RandomSource arg0_m67240a6793d8ed7f, IntStream arg1_m67240a6793d8ed7f) {
      return new PerlinNoise(
         arg0_m67240a6793d8ed7f, makeAmplitudes(new IntRBTreeSet(arg1_m67240a6793d8ed7f.boxed().collect(ImmutableList.toImmutableList()))), false
      );
   }
}
