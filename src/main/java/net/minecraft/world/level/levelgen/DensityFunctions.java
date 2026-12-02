package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public final class DensityFunctions {
   private static final Codec<DensityFunction> CODEC = BuiltInRegistries.DENSITY_FUNCTION_TYPE
      .byNameCodec()
      .dispatch(arg0_m0d74dc6cc998f067 -> arg0_m0d74dc6cc998f067.codec().codec(), Function.identity());
   protected static final double MAX_REASONABLE_NOISE_VALUE = 1000000.0;
   static final Codec<Double> NOISE_VALUE_CODEC = Codec.doubleRange(-1000000.0, 1000000.0);
   public static final Codec<DensityFunction> DIRECT_CODEC = Codec.either(NOISE_VALUE_CODEC, CODEC)
      .xmap(
         arg0_m418d3ac9097dc0e5 -> arg0_m418d3ac9097dc0e5.map(DensityFunctions::constant, Function.identity()),
         arg0_m0c093ae48eab1461 -> arg0_m0c093ae48eab1461 instanceof DensityFunctions.Constant local1_1_m0c093ae48eab1461
            ? Either.left(local1_1_m0c093ae48eab1461.value())
            : Either.right(arg0_m0c093ae48eab1461)
      );

   public static DensityFunction mappedNoise(
      Holder<NormalNoise.NoiseParameters> arg0_m81fbf4206a9ae4bb, double arg1_m81fbf4206a9ae4bb, double arg2_m81fbf4206a9ae4bb, double arg3_m81fbf4206a9ae4bb
   ) {
      return mappedNoise(arg0_m81fbf4206a9ae4bb, 1.0, arg1_m81fbf4206a9ae4bb, arg2_m81fbf4206a9ae4bb, arg3_m81fbf4206a9ae4bb);
   }

   public static DensityFunction map(DensityFunction arg0_maec96af3733fd48e, DensityFunctions.Mapped.Type arg1_maec96af3733fd48e) {
      return DensityFunctions.Mapped.create(arg1_maec96af3733fd48e, arg0_maec96af3733fd48e);
   }

   public static MapCodec<? extends DensityFunction> bootstrap(Registry<MapCodec<? extends DensityFunction>> arg0_m9edfd3ce13ded0f2) {
      register(arg0_m9edfd3ce13ded0f2, "blend_alpha", DensityFunctions.BlendAlpha.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "blend_offset", DensityFunctions.BlendOffset.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "beardifier", DensityFunctions.BeardifierMarker.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "old_blended_noise", BlendedNoise.CODEC);

      for (DensityFunctions.Marker.Type local4_2_m9edfd3ce13ded0f2 : DensityFunctions.Marker.Type.values()) {
         register(arg0_m9edfd3ce13ded0f2, local4_2_m9edfd3ce13ded0f2.getSerializedName(), local4_2_m9edfd3ce13ded0f2.codec);
      }

      register(arg0_m9edfd3ce13ded0f2, "noise", DensityFunctions.Noise.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "end_islands", DensityFunctions.EndIslandDensityFunction.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "weird_scaled_sampler", DensityFunctions.WeirdScaledSampler.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "shifted_noise", DensityFunctions.ShiftedNoise.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "range_choice", DensityFunctions.RangeChoice.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "shift_a", DensityFunctions.ShiftA.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "shift_b", DensityFunctions.ShiftB.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "shift", DensityFunctions.Shift.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "blend_density", DensityFunctions.BlendDensity.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "clamp", DensityFunctions.Clamp.CODEC);

      for (DensityFunctions.Mapped.Type local4_6_m9edfd3ce13ded0f2 : DensityFunctions.Mapped.Type.values()) {
         register(arg0_m9edfd3ce13ded0f2, local4_6_m9edfd3ce13ded0f2.getSerializedName(), local4_6_m9edfd3ce13ded0f2.codec);
      }

      for (DensityFunctions.TwoArgumentSimpleFunction.Type local4_10_m9edfd3ce13ded0f2 : DensityFunctions.TwoArgumentSimpleFunction.Type.values()) {
         register(arg0_m9edfd3ce13ded0f2, local4_10_m9edfd3ce13ded0f2.getSerializedName(), local4_10_m9edfd3ce13ded0f2.codec);
      }

      register(arg0_m9edfd3ce13ded0f2, "spline", DensityFunctions.Spline.CODEC);
      register(arg0_m9edfd3ce13ded0f2, "constant", DensityFunctions.Constant.CODEC);
      return register(arg0_m9edfd3ce13ded0f2, "y_clamped_gradient", DensityFunctions.YClampedGradient.CODEC);
   }

   public static DensityFunction mul(DensityFunction arg0_mc70cf8e93f772085, DensityFunction arg1_mc70cf8e93f772085) {
      return DensityFunctions.TwoArgumentSimpleFunction.create(
         DensityFunctions.TwoArgumentSimpleFunction.Type.MUL, arg0_mc70cf8e93f772085, arg1_mc70cf8e93f772085
      );
   }

   public static DensityFunction shiftB(Holder<NormalNoise.NoiseParameters> arg0_m20b7bc8f31bacacc) {
      return new DensityFunctions.ShiftB(new DensityFunction.NoiseHolder(arg0_m20b7bc8f31bacacc));
   }

   public static DensityFunction yClampedGradient(
      int arg0_m13bf4d96782ef300, int arg1_m13bf4d96782ef300, double arg2_m13bf4d96782ef300, double arg3_m13bf4d96782ef300
   ) {
      return new DensityFunctions.YClampedGradient(arg0_m13bf4d96782ef300, arg1_m13bf4d96782ef300, arg2_m13bf4d96782ef300, arg3_m13bf4d96782ef300);
   }

   static <A, O> KeyDispatchDataCodec<O> singleArgumentCodec(
      Codec<A> arg0_m063fe34c5eae9e7b, Function<A, O> arg1_m063fe34c5eae9e7b, Function<O, A> arg2_m063fe34c5eae9e7b
   ) {
      return KeyDispatchDataCodec.of(arg0_m063fe34c5eae9e7b.fieldOf("argument").xmap(arg1_m063fe34c5eae9e7b, arg2_m063fe34c5eae9e7b));
   }

   public static DensityFunction min(DensityFunction arg0_ma5a3591058c228a4, DensityFunction arg1_ma5a3591058c228a4) {
      return DensityFunctions.TwoArgumentSimpleFunction.create(
         DensityFunctions.TwoArgumentSimpleFunction.Type.MIN, arg0_ma5a3591058c228a4, arg1_ma5a3591058c228a4
      );
   }

   public static DensityFunction mappedNoise(
      Holder<NormalNoise.NoiseParameters> arg0_mb52af35da6bd1bbe,
      @Deprecated double arg1_mb52af35da6bd1bbe,
      double arg2_mb52af35da6bd1bbe,
      double arg3_mb52af35da6bd1bbe,
      double arg4_mb52af35da6bd1bbe
   ) {
      return mapFromUnitTo(
         new DensityFunctions.Noise(new DensityFunction.NoiseHolder(arg0_mb52af35da6bd1bbe), arg1_mb52af35da6bd1bbe, arg2_mb52af35da6bd1bbe),
         arg3_mb52af35da6bd1bbe,
         arg4_mb52af35da6bd1bbe
      );
   }

   public static DensityFunction cacheAllInCell(DensityFunction arg0_mbd01fbf04a5c29c5) {
      return new DensityFunctions.Marker(DensityFunctions.Marker.Type.CacheAllInCell, arg0_mbd01fbf04a5c29c5);
   }

   public static DensityFunction add(DensityFunction arg0_m091ea6cfca8e9ae7, DensityFunction arg1_m091ea6cfca8e9ae7) {
      return DensityFunctions.TwoArgumentSimpleFunction.create(
         DensityFunctions.TwoArgumentSimpleFunction.Type.ADD, arg0_m091ea6cfca8e9ae7, arg1_m091ea6cfca8e9ae7
      );
   }

   public static DensityFunction blendAlpha() {
      return DensityFunctions.BlendAlpha.INSTANCE;
   }

   private DensityFunctions() {
   }

   public static DensityFunction spline(CubicSpline<DensityFunctions.Spline.Point, DensityFunctions.Spline.Coordinate> arg0_m7b34a68305e1d7bc) {
      return new DensityFunctions.Spline(arg0_m7b34a68305e1d7bc);
   }

   private static MapCodec<? extends DensityFunction> register(
      Registry<MapCodec<? extends DensityFunction>> arg0_m735bb57544628996,
      String arg1_m735bb57544628996,
      KeyDispatchDataCodec<? extends DensityFunction> arg2_m735bb57544628996
   ) {
      return Registry.register(arg0_m735bb57544628996, arg1_m735bb57544628996, arg2_m735bb57544628996.codec());
   }

   static <O> KeyDispatchDataCodec<O> makeCodec(MapCodec<O> arg0_mdebd9736e26aed3d) {
      return KeyDispatchDataCodec.of(arg0_mdebd9736e26aed3d);
   }

   public static DensityFunction blendOffset() {
      return DensityFunctions.BlendOffset.INSTANCE;
   }

   public static DensityFunction interpolated(DensityFunction arg0_me41e11e18a6f8184) {
      return new DensityFunctions.Marker(DensityFunctions.Marker.Type.Interpolated, arg0_me41e11e18a6f8184);
   }

   public static DensityFunction constant(double arg0_m252fdd5091a14768) {
      return new DensityFunctions.Constant(arg0_m252fdd5091a14768);
   }

   public static DensityFunction flatCache(DensityFunction arg0_mcaff176e004e33b9) {
      return new DensityFunctions.Marker(DensityFunctions.Marker.Type.FlatCache, arg0_mcaff176e004e33b9);
   }

   private static DensityFunction mapFromUnitTo(DensityFunction arg0_me7f671196c022ba6, double arg1_me7f671196c022ba6, double arg2_me7f671196c022ba6) {
      double local5_1_me7f671196c022ba6 = (arg1_me7f671196c022ba6 + arg2_me7f671196c022ba6) * 0.5;
      double local7_2_me7f671196c022ba6 = (arg2_me7f671196c022ba6 - arg1_me7f671196c022ba6) * 0.5;
      return add(constant(local5_1_me7f671196c022ba6), mul(constant(local7_2_me7f671196c022ba6), arg0_me7f671196c022ba6));
   }

   public static DensityFunction zero() {
      return DensityFunctions.Constant.ZERO;
   }

   public static DensityFunction cacheOnce(DensityFunction arg0_m0d4e698a6ffba618) {
      return new DensityFunctions.Marker(DensityFunctions.Marker.Type.CacheOnce, arg0_m0d4e698a6ffba618);
   }

   public static DensityFunction mappedNoise(
      Holder<NormalNoise.NoiseParameters> arg0_mca4b3e83db7aa5b1, double arg1_mca4b3e83db7aa5b1, double arg2_mca4b3e83db7aa5b1
   ) {
      return mappedNoise(arg0_mca4b3e83db7aa5b1, 1.0, 1.0, arg1_mca4b3e83db7aa5b1, arg2_mca4b3e83db7aa5b1);
   }

   public static DensityFunction weirdScaledSampler(
      DensityFunction arg0_m7ab56585a0936a09,
      Holder<NormalNoise.NoiseParameters> arg1_m7ab56585a0936a09,
      DensityFunctions.WeirdScaledSampler.RarityValueMapper arg2_m7ab56585a0936a09
   ) {
      return new DensityFunctions.WeirdScaledSampler(arg0_m7ab56585a0936a09, new DensityFunction.NoiseHolder(arg1_m7ab56585a0936a09), arg2_m7ab56585a0936a09);
   }

   static <O> KeyDispatchDataCodec<O> singleFunctionArgumentCodec(
      Function<DensityFunction, O> arg0_m9b8532c476f4f6ad, Function<O, DensityFunction> arg1_m9b8532c476f4f6ad
   ) {
      return singleArgumentCodec(DensityFunction.HOLDER_HELPER_CODEC, arg0_m9b8532c476f4f6ad, arg1_m9b8532c476f4f6ad);
   }

   public static DensityFunction shiftedNoise2d(
      DensityFunction arg0_m3a25acb32e37ae8a,
      DensityFunction arg1_m3a25acb32e37ae8a,
      double arg2_m3a25acb32e37ae8a,
      Holder<NormalNoise.NoiseParameters> arg3_m3a25acb32e37ae8a
   ) {
      return new DensityFunctions.ShiftedNoise(
         arg0_m3a25acb32e37ae8a, zero(), arg1_m3a25acb32e37ae8a, arg2_m3a25acb32e37ae8a, 0.0, new DensityFunction.NoiseHolder(arg3_m3a25acb32e37ae8a)
      );
   }

   public static DensityFunction shift(Holder<NormalNoise.NoiseParameters> arg0_m637f07f6594e9be2) {
      return new DensityFunctions.Shift(new DensityFunction.NoiseHolder(arg0_m637f07f6594e9be2));
   }

   public static DensityFunction endIslands(long arg0_md3c39223dfb1d7de) {
      return new DensityFunctions.EndIslandDensityFunction(arg0_md3c39223dfb1d7de);
   }

   public static DensityFunction shiftA(Holder<NormalNoise.NoiseParameters> arg0_mbbeb87bea9024378) {
      return new DensityFunctions.ShiftA(new DensityFunction.NoiseHolder(arg0_mbbeb87bea9024378));
   }

   public static DensityFunction noise(Holder<NormalNoise.NoiseParameters> arg0_mc632bd32cf204ed3, double arg1_mc632bd32cf204ed3) {
      return noise(arg0_mc632bd32cf204ed3, 1.0, arg1_mc632bd32cf204ed3);
   }

   public static DensityFunction cache2d(DensityFunction arg0_macf33eef134ea423) {
      return new DensityFunctions.Marker(DensityFunctions.Marker.Type.Cache2D, arg0_macf33eef134ea423);
   }

   static <O> KeyDispatchDataCodec<O> doubleFunctionArgumentCodec(
      BiFunction<DensityFunction, DensityFunction, O> arg0_m9501e6076a57dd2a,
      Function<O, DensityFunction> arg1_m9501e6076a57dd2a,
      Function<O, DensityFunction> arg2_m9501e6076a57dd2a
   ) {
      return KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            arg3_mb58433a4bd6bf337 -> arg3_mb58433a4bd6bf337.group(
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument1").forGetter(arg1_m9501e6076a57dd2a),
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument2").forGetter(arg2_m9501e6076a57dd2a)
               )
               .apply(arg3_mb58433a4bd6bf337, arg0_m9501e6076a57dd2a)
         )
      );
   }

   public static DensityFunction noise(Holder<NormalNoise.NoiseParameters> arg0_m9fd2700cd9745519) {
      return noise(arg0_m9fd2700cd9745519, 1.0, 1.0);
   }

   public static DensityFunction noise(Holder<NormalNoise.NoiseParameters> arg0_mc79f5931fa98543f, double arg1_mc79f5931fa98543f, double arg2_mc79f5931fa98543f) {
      return new DensityFunctions.Noise(new DensityFunction.NoiseHolder(arg0_mc79f5931fa98543f), arg1_mc79f5931fa98543f, arg2_mc79f5931fa98543f);
   }

   public static DensityFunction blendDensity(DensityFunction arg0_mcfb3465108f3c293) {
      return new DensityFunctions.BlendDensity(arg0_mcfb3465108f3c293);
   }

   public static DensityFunction lerp(DensityFunction arg0_m9d7b3b6a771f4058, DensityFunction arg1_m9d7b3b6a771f4058, DensityFunction arg2_m9d7b3b6a771f4058) {
      if (arg1_m9d7b3b6a771f4058 instanceof DensityFunctions.Constant local3_1_m9d7b3b6a771f4058) {
         return lerp(arg0_m9d7b3b6a771f4058, local3_1_m9d7b3b6a771f4058.value, arg2_m9d7b3b6a771f4058);
      } else {
         DensityFunction local4_3_m9d7b3b6a771f4058 = cacheOnce(arg0_m9d7b3b6a771f4058);
         DensityFunction local5_4_m9d7b3b6a771f4058 = add(mul(local4_3_m9d7b3b6a771f4058, constant(-1.0)), constant(1.0));
         return add(mul(arg1_m9d7b3b6a771f4058, local5_4_m9d7b3b6a771f4058), mul(arg2_m9d7b3b6a771f4058, local4_3_m9d7b3b6a771f4058));
      }
   }

   public static DensityFunction rangeChoice(
      DensityFunction arg0_m386b0ffe6e4eef6e,
      double arg1_m386b0ffe6e4eef6e,
      double arg2_m386b0ffe6e4eef6e,
      DensityFunction arg3_m386b0ffe6e4eef6e,
      DensityFunction arg4_m386b0ffe6e4eef6e
   ) {
      return new DensityFunctions.RangeChoice(
         arg0_m386b0ffe6e4eef6e, arg1_m386b0ffe6e4eef6e, arg2_m386b0ffe6e4eef6e, arg3_m386b0ffe6e4eef6e, arg4_m386b0ffe6e4eef6e
      );
   }

   public static DensityFunction lerp(DensityFunction arg0_m6e0d24bee707a565, double arg1_m6e0d24bee707a565, DensityFunction arg2_m6e0d24bee707a565) {
      return add(mul(arg0_m6e0d24bee707a565, add(arg2_m6e0d24bee707a565, constant(-arg1_m6e0d24bee707a565))), constant(arg1_m6e0d24bee707a565));
   }

   public static DensityFunction max(DensityFunction arg0_m7bee5f02fe55d4a1, DensityFunction arg1_m7bee5f02fe55d4a1) {
      return DensityFunctions.TwoArgumentSimpleFunction.create(
         DensityFunctions.TwoArgumentSimpleFunction.Type.MAX, arg0_m7bee5f02fe55d4a1, arg1_m7bee5f02fe55d4a1
      );
   }

   record Ap2(DensityFunctions.TwoArgumentSimpleFunction.Type type, DensityFunction argument1, DensityFunction argument2, double minValue, double maxValue)
      implements DensityFunctions.TwoArgumentSimpleFunction {
      @Override
      public void fillArray(double[] arg0_m2254ab6a27a7da6b, DensityFunction.ContextProvider arg1_m2254ab6a27a7da6b) {
         this.argument1.fillArray(arg0_m2254ab6a27a7da6b, arg1_m2254ab6a27a7da6b);
         switch (this.type) {
            case ADD:
               double[] local3_2_m2254ab6a27a7da6b = new double[arg0_m2254ab6a27a7da6b.length];
               this.argument2.fillArray(local3_2_m2254ab6a27a7da6b, arg1_m2254ab6a27a7da6b);

               for (int local4_3_m2254ab6a27a7da6b = 0; local4_3_m2254ab6a27a7da6b < arg0_m2254ab6a27a7da6b.length; local4_3_m2254ab6a27a7da6b++) {
                  arg0_m2254ab6a27a7da6b[local4_3_m2254ab6a27a7da6b] += local3_2_m2254ab6a27a7da6b[local4_3_m2254ab6a27a7da6b];
               }
               break;
            case MUL:
               for (int local4_6_m2254ab6a27a7da6b = 0; local4_6_m2254ab6a27a7da6b < arg0_m2254ab6a27a7da6b.length; local4_6_m2254ab6a27a7da6b++) {
                  double local5_7_m2254ab6a27a7da6b = arg0_m2254ab6a27a7da6b[local4_6_m2254ab6a27a7da6b];
                  arg0_m2254ab6a27a7da6b[local4_6_m2254ab6a27a7da6b] = local5_7_m2254ab6a27a7da6b == 0.0
                     ? 0.0
                     : local5_7_m2254ab6a27a7da6b * this.argument2.compute(arg1_m2254ab6a27a7da6b.forIndex(local4_6_m2254ab6a27a7da6b));
               }
               break;
            case MIN:
               double local4_13_m2254ab6a27a7da6b = this.argument2.minValue();

               for (int local6_14_m2254ab6a27a7da6b = 0; local6_14_m2254ab6a27a7da6b < arg0_m2254ab6a27a7da6b.length; local6_14_m2254ab6a27a7da6b++) {
                  double local7_15_m2254ab6a27a7da6b = arg0_m2254ab6a27a7da6b[local6_14_m2254ab6a27a7da6b];
                  arg0_m2254ab6a27a7da6b[local6_14_m2254ab6a27a7da6b] = local7_15_m2254ab6a27a7da6b < local4_13_m2254ab6a27a7da6b
                     ? local7_15_m2254ab6a27a7da6b
                     : Math.min(local7_15_m2254ab6a27a7da6b, this.argument2.compute(arg1_m2254ab6a27a7da6b.forIndex(local6_14_m2254ab6a27a7da6b)));
               }
               break;
            case MAX:
               double local6_21_m2254ab6a27a7da6b = this.argument2.maxValue();

               for (int local8_22_m2254ab6a27a7da6b = 0; local8_22_m2254ab6a27a7da6b < arg0_m2254ab6a27a7da6b.length; local8_22_m2254ab6a27a7da6b++) {
                  double local9_23_m2254ab6a27a7da6b = arg0_m2254ab6a27a7da6b[local8_22_m2254ab6a27a7da6b];
                  arg0_m2254ab6a27a7da6b[local8_22_m2254ab6a27a7da6b] = local9_23_m2254ab6a27a7da6b > local6_21_m2254ab6a27a7da6b
                     ? local9_23_m2254ab6a27a7da6b
                     : Math.max(local9_23_m2254ab6a27a7da6b, this.argument2.compute(arg1_m2254ab6a27a7da6b.forIndex(local8_22_m2254ab6a27a7da6b)));
               }
         }
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor arg0_m6abb72c63b37a719) {
         return arg0_m6abb72c63b37a719.apply(
            DensityFunctions.TwoArgumentSimpleFunction.create(
               this.type, this.argument1.mapAll(arg0_m6abb72c63b37a719), this.argument2.mapAll(arg0_m6abb72c63b37a719)
            )
         );
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_m019fdbd0eb98517d) {
         double local2_1_m019fdbd0eb98517d = this.argument1.compute(arg0_m019fdbd0eb98517d);

         return switch (this.type) {
            case ADD -> local2_1_m019fdbd0eb98517d + this.argument2.compute(arg0_m019fdbd0eb98517d);
            case MUL -> local2_1_m019fdbd0eb98517d == 0.0 ? 0.0 : local2_1_m019fdbd0eb98517d * this.argument2.compute(arg0_m019fdbd0eb98517d);
            case MIN -> local2_1_m019fdbd0eb98517d < this.argument2.minValue()
               ? local2_1_m019fdbd0eb98517d
               : Math.min(local2_1_m019fdbd0eb98517d, this.argument2.compute(arg0_m019fdbd0eb98517d));
            case MAX -> local2_1_m019fdbd0eb98517d > this.argument2.maxValue()
               ? local2_1_m019fdbd0eb98517d
               : Math.max(local2_1_m019fdbd0eb98517d, this.argument2.compute(arg0_m019fdbd0eb98517d));
         };
      }
   }

   protected enum BeardifierMarker implements DensityFunctions.BeardifierOrMarker {
      INSTANCE;

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return 0.0;
      }

      @Override
      public void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         Arrays.fill(var1, 0.0);
      }

      @Override
      public double minValue() {
         return 0.0;
      }

      @Override
      public double maxValue() {
         return 0.0;
      }
   }

   public interface BeardifierOrMarker extends DensityFunction.SimpleFunction {
      KeyDispatchDataCodec<DensityFunction> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(DensityFunctions.BeardifierMarker.INSTANCE));

      @Override
      default KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }
   }

   protected enum BlendAlpha implements DensityFunction.SimpleFunction {
      INSTANCE;

      public static final KeyDispatchDataCodec<DensityFunction> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return 1.0;
      }

      @Override
      public void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         Arrays.fill(var1, 1.0);
      }

      @Override
      public double minValue() {
         return 1.0;
      }

      @Override
      public double maxValue() {
         return 1.0;
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }
   }

   record BlendDensity(DensityFunction input) implements DensityFunctions.TransformerWithContext {
      static final KeyDispatchDataCodec<DensityFunctions.BlendDensity> CODEC = DensityFunctions.singleFunctionArgumentCodec(
         DensityFunctions.BlendDensity::new, DensityFunctions.BlendDensity::input
      );

      @Override
      public double transform(DensityFunction.FunctionContext arg0_m6ea4eaa5a7a20cd7, double arg1_m6ea4eaa5a7a20cd7) {
         return arg0_m6ea4eaa5a7a20cd7.getBlender().blendDensity(arg0_m6ea4eaa5a7a20cd7, arg1_m6ea4eaa5a7a20cd7);
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor arg0_m8c14919503337d69) {
         return arg0_m8c14919503337d69.apply(new DensityFunctions.BlendDensity(this.input.mapAll(arg0_m8c14919503337d69)));
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public double maxValue() {
         return Double.POSITIVE_INFINITY;
      }

      @Override
      public double minValue() {
         return Double.NEGATIVE_INFINITY;
      }
   }

   protected enum BlendOffset implements DensityFunction.SimpleFunction {
      INSTANCE;

      public static final KeyDispatchDataCodec<DensityFunction> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return 0.0;
      }

      @Override
      public void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         Arrays.fill(var1, 0.0);
      }

      @Override
      public double minValue() {
         return 0.0;
      }

      @Override
      public double maxValue() {
         return 0.0;
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }
   }

   protected record Clamp(DensityFunction input, double minValue, double maxValue) implements DensityFunctions.PureTransformer {
      private static final MapCodec<DensityFunctions.Clamp> DATA_CODEC = RecordCodecBuilder.mapCodec(
         arg0_md619f4f9daec3909 -> arg0_md619f4f9daec3909.group(
               DensityFunction.DIRECT_CODEC.fieldOf("input").forGetter(DensityFunctions.Clamp::input),
               DensityFunctions.NOISE_VALUE_CODEC.fieldOf("min").forGetter(DensityFunctions.Clamp::minValue),
               DensityFunctions.NOISE_VALUE_CODEC.fieldOf("max").forGetter(DensityFunctions.Clamp::maxValue)
            )
            .apply(arg0_md619f4f9daec3909, DensityFunctions.Clamp::new)
      );
      public static final KeyDispatchDataCodec<DensityFunctions.Clamp> CODEC = DensityFunctions.makeCodec(DATA_CODEC);

      @Override
      public double transform(double arg0_m9fc4ad524e849bd1) {
         return Mth.clamp(arg0_m9fc4ad524e849bd1, this.minValue, this.maxValue);
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor arg0_m04c59bdebf6a7ce9) {
         return new DensityFunctions.Clamp(this.input.mapAll(arg0_m04c59bdebf6a7ce9), this.minValue, this.maxValue);
      }
   }

   record Constant(double value) implements DensityFunction.SimpleFunction {
      static final KeyDispatchDataCodec<DensityFunctions.Constant> CODEC = DensityFunctions.singleArgumentCodec(
         DensityFunctions.NOISE_VALUE_CODEC, DensityFunctions.Constant::new, DensityFunctions.Constant::value
      );
      static final DensityFunctions.Constant ZERO = new DensityFunctions.Constant(0.0);

      @Override
      public double maxValue() {
         return this.value;
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_mda9da6cbff95b5ec) {
         return this.value;
      }

      @Override
      public double minValue() {
         return this.value;
      }

      @Override
      public void fillArray(double[] arg0_m2597776ec1a9b1f7, DensityFunction.ContextProvider arg1_m2597776ec1a9b1f7) {
         Arrays.fill(arg0_m2597776ec1a9b1f7, this.value);
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }
   }

   protected static final class EndIslandDensityFunction implements DensityFunction.SimpleFunction {
      public static final KeyDispatchDataCodec<DensityFunctions.EndIslandDensityFunction> CODEC = KeyDispatchDataCodec.of(
         MapCodec.unit(new DensityFunctions.EndIslandDensityFunction(0L))
      );
      private static final float ISLAND_THRESHOLD = -0.9F;
      private final SimplexNoise islandNoise;

      @Override
      public double minValue() {
         return -0.84375;
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_m7c40486a41ec8364) {
         return (getHeightValue(this.islandNoise, arg0_m7c40486a41ec8364.blockX() / 8, arg0_m7c40486a41ec8364.blockZ() / 8) - 8.0) / 128.0;
      }

      private static float getHeightValue(SimplexNoise arg0_mbb994006f30e8e31, int arg1_mbb994006f30e8e31, int arg2_mbb994006f30e8e31) {
         int local3_1_mbb994006f30e8e31 = arg1_mbb994006f30e8e31 / 2;
         int local4_2_mbb994006f30e8e31 = arg2_mbb994006f30e8e31 / 2;
         int local5_3_mbb994006f30e8e31 = arg1_mbb994006f30e8e31 % 2;
         int local6_4_mbb994006f30e8e31 = arg2_mbb994006f30e8e31 % 2;
         float local7_5_mbb994006f30e8e31 = 100.0F
            - Mth.sqrt(arg1_mbb994006f30e8e31 * arg1_mbb994006f30e8e31 + arg2_mbb994006f30e8e31 * arg2_mbb994006f30e8e31) * 8.0F;
         local7_5_mbb994006f30e8e31 = Mth.clamp(local7_5_mbb994006f30e8e31, -100.0F, 80.0F);

         for (int local8_6_mbb994006f30e8e31 = -12; local8_6_mbb994006f30e8e31 <= 12; local8_6_mbb994006f30e8e31++) {
            for (int local9_7_mbb994006f30e8e31 = -12; local9_7_mbb994006f30e8e31 <= 12; local9_7_mbb994006f30e8e31++) {
               long local10_8_mbb994006f30e8e31 = local3_1_mbb994006f30e8e31 + local8_6_mbb994006f30e8e31;
               long local12_9_mbb994006f30e8e31 = local4_2_mbb994006f30e8e31 + local9_7_mbb994006f30e8e31;
               if (local10_8_mbb994006f30e8e31 * local10_8_mbb994006f30e8e31 + local12_9_mbb994006f30e8e31 * local12_9_mbb994006f30e8e31 > 4096L
                  && arg0_mbb994006f30e8e31.getValue(local10_8_mbb994006f30e8e31, local12_9_mbb994006f30e8e31) < -0.9F) {
                  float local14_10_mbb994006f30e8e31 = (
                           Mth.abs((float)local10_8_mbb994006f30e8e31) * 3439.0F + Mth.abs((float)local12_9_mbb994006f30e8e31) * 147.0F
                        )
                        % 13.0F
                     + 9.0F;
                  float local15_11_mbb994006f30e8e31 = local5_3_mbb994006f30e8e31 - local8_6_mbb994006f30e8e31 * 2;
                  float local16_12_mbb994006f30e8e31 = local6_4_mbb994006f30e8e31 - local9_7_mbb994006f30e8e31 * 2;
                  float local17_13_mbb994006f30e8e31 = 100.0F
                     - Mth.sqrt(local15_11_mbb994006f30e8e31 * local15_11_mbb994006f30e8e31 + local16_12_mbb994006f30e8e31 * local16_12_mbb994006f30e8e31)
                        * local14_10_mbb994006f30e8e31;
                  local17_13_mbb994006f30e8e31 = Mth.clamp(local17_13_mbb994006f30e8e31, -100.0F, 80.0F);
                  local7_5_mbb994006f30e8e31 = Math.max(local7_5_mbb994006f30e8e31, local17_13_mbb994006f30e8e31);
               }
            }
         }

         return local7_5_mbb994006f30e8e31;
      }

      public EndIslandDensityFunction(long arg0_m30c176be19969942) {
         RandomSource local3_1_m30c176be19969942 = new LegacyRandomSource(arg0_m30c176be19969942);
         local3_1_m30c176be19969942.consumeCount(17292);
         this.islandNoise = new SimplexNoise(local3_1_m30c176be19969942);
      }

      @Override
      public double maxValue() {
         return 0.5625;
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }
   }

   @net.minecraft.util.VisibleForDebug
   public record HolderHolder(Holder<DensityFunction> function) implements DensityFunction {
      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         throw new UnsupportedOperationException("Calling .codec() on HolderHolder");
      }

      @Override
      public void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         this.function.value().fillArray(var1, var2);
      }

      @Override
      public double maxValue() {
         return this.function.isBound() ? this.function.value().maxValue() : Double.POSITIVE_INFINITY;
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor var1) {
         return var1.apply(new DensityFunctions.HolderHolder(new Holder.Direct<>(this.function.value().mapAll(var1))));
      }

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return this.function.value().compute(var1);
      }

      @Override
      public double minValue() {
         return this.function.isBound() ? this.function.value().minValue() : Double.NEGATIVE_INFINITY;
      }
   }

   protected record Mapped(DensityFunctions.Mapped.Type type, DensityFunction input, double minValue, double maxValue)
      implements DensityFunctions.PureTransformer {
      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return this.type.codec;
      }

      @Override
      public double transform(double arg0_m39c33b2edb653907) {
         return transform(this.type, arg0_m39c33b2edb653907);
      }

      private static double transform(DensityFunctions.Mapped.Type arg0_ma3aa61bf247a0db3, double arg1_ma3aa61bf247a0db3) {
         return switch (arg0_ma3aa61bf247a0db3) {
            case ABS -> Math.abs(arg1_ma3aa61bf247a0db3);
            case SQUARE -> arg1_ma3aa61bf247a0db3 * arg1_ma3aa61bf247a0db3;
            case CUBE -> arg1_ma3aa61bf247a0db3 * arg1_ma3aa61bf247a0db3 * arg1_ma3aa61bf247a0db3;
            case HALF_NEGATIVE -> arg1_ma3aa61bf247a0db3 > 0.0 ? arg1_ma3aa61bf247a0db3 : arg1_ma3aa61bf247a0db3 * 0.5;
            case QUARTER_NEGATIVE -> arg1_ma3aa61bf247a0db3 > 0.0 ? arg1_ma3aa61bf247a0db3 : arg1_ma3aa61bf247a0db3 * 0.25;
            case SQUEEZE -> {
               double local3_10_ma3aa61bf247a0db3 = Mth.clamp(arg1_ma3aa61bf247a0db3, -1.0, 1.0);
               yield local3_10_ma3aa61bf247a0db3 / 2.0 - local3_10_ma3aa61bf247a0db3 * local3_10_ma3aa61bf247a0db3 * local3_10_ma3aa61bf247a0db3 / 24.0;
            }
         };
      }

      public DensityFunctions.Mapped mapAll(DensityFunction.Visitor arg0_mbf67c618eb2cd518) {
         return create(this.type, this.input.mapAll(arg0_mbf67c618eb2cd518));
      }

      public static DensityFunctions.Mapped create(DensityFunctions.Mapped.Type arg0_m1d47fc1f744c1974, DensityFunction arg1_m1d47fc1f744c1974) {
         double local2_1_m1d47fc1f744c1974 = arg1_m1d47fc1f744c1974.minValue();
         double local4_2_m1d47fc1f744c1974 = transform(arg0_m1d47fc1f744c1974, local2_1_m1d47fc1f744c1974);
         double local6_3_m1d47fc1f744c1974 = transform(arg0_m1d47fc1f744c1974, arg1_m1d47fc1f744c1974.maxValue());
         return arg0_m1d47fc1f744c1974 != DensityFunctions.Mapped.Type.ABS && arg0_m1d47fc1f744c1974 != DensityFunctions.Mapped.Type.SQUARE
            ? new DensityFunctions.Mapped(arg0_m1d47fc1f744c1974, arg1_m1d47fc1f744c1974, local4_2_m1d47fc1f744c1974, local6_3_m1d47fc1f744c1974)
            : new DensityFunctions.Mapped(
               arg0_m1d47fc1f744c1974,
               arg1_m1d47fc1f744c1974,
               Math.max(0.0, local2_1_m1d47fc1f744c1974),
               Math.max(local4_2_m1d47fc1f744c1974, local6_3_m1d47fc1f744c1974)
            );
      }

      enum Type implements StringRepresentable {
         ABS("abs"),
         SQUARE("square"),
         CUBE("cube"),
         HALF_NEGATIVE("half_negative"),
         QUARTER_NEGATIVE("quarter_negative"),
         SQUEEZE("squeeze");

         private final String name;
         final KeyDispatchDataCodec<DensityFunctions.Mapped> codec = DensityFunctions.singleFunctionArgumentCodec(
            var1x -> DensityFunctions.Mapped.create(this, var1x), DensityFunctions.Mapped::input
         );

         Type(String var3) {
            this.name = var3;
         }

         @Override
         public String getSerializedName() {
            return this.name;
         }
      }
   }

   protected record Marker(DensityFunctions.Marker.Type type, DensityFunction wrapped) implements DensityFunctions.MarkerOrMarked {
      @Override
      public void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         this.wrapped.fillArray(var1, var2);
      }

      @Override
      public double minValue() {
         return this.wrapped.minValue();
      }

      @Override
      public double maxValue() {
         return this.wrapped.maxValue();
      }

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return this.wrapped.compute(var1);
      }

      enum Type implements StringRepresentable {
         Interpolated("interpolated"),
         FlatCache("flat_cache"),
         Cache2D("cache_2d"),
         CacheOnce("cache_once"),
         CacheAllInCell("cache_all_in_cell");

         private final String name;
         final KeyDispatchDataCodec<DensityFunctions.MarkerOrMarked> codec = DensityFunctions.singleFunctionArgumentCodec(
            var1x -> new DensityFunctions.Marker(this, var1x), DensityFunctions.MarkerOrMarked::wrapped
         );

         Type(String var3) {
            this.name = var3;
         }

         @Override
         public String getSerializedName() {
            return this.name;
         }
      }
   }

   public interface MarkerOrMarked extends DensityFunction {
      @Override
      default KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return this.type().codec;
      }

      DensityFunction wrapped();

      @Override
      default DensityFunction mapAll(DensityFunction.Visitor var1) {
         return var1.apply(new DensityFunctions.Marker(this.type(), this.wrapped().mapAll(var1)));
      }

      DensityFunctions.Marker.Type type();
   }

   record MulOrAdd(DensityFunctions.MulOrAdd.Type specificType, DensityFunction input, double minValue, double maxValue, double argument)
      implements DensityFunctions.TwoArgumentSimpleFunction,
      DensityFunctions.PureTransformer {
      @Override
      public DensityFunction mapAll(DensityFunction.Visitor arg0_m0700b38857b1e996) {
         DensityFunction local2_1_m0700b38857b1e996 = this.input.mapAll(arg0_m0700b38857b1e996);
         double local3_2_m0700b38857b1e996 = local2_1_m0700b38857b1e996.minValue();
         double local5_3_m0700b38857b1e996 = local2_1_m0700b38857b1e996.maxValue();
         double local7_4_m0700b38857b1e996;
         double local9_5_m0700b38857b1e996;
         if (this.specificType == DensityFunctions.MulOrAdd.Type.ADD) {
            local7_4_m0700b38857b1e996 = local3_2_m0700b38857b1e996 + this.argument;
            local9_5_m0700b38857b1e996 = local5_3_m0700b38857b1e996 + this.argument;
         } else if (this.argument >= 0.0) {
            local7_4_m0700b38857b1e996 = local3_2_m0700b38857b1e996 * this.argument;
            local9_5_m0700b38857b1e996 = local5_3_m0700b38857b1e996 * this.argument;
         } else {
            local7_4_m0700b38857b1e996 = local5_3_m0700b38857b1e996 * this.argument;
            local9_5_m0700b38857b1e996 = local3_2_m0700b38857b1e996 * this.argument;
         }

         return new DensityFunctions.MulOrAdd(
            this.specificType, local2_1_m0700b38857b1e996, local7_4_m0700b38857b1e996, local9_5_m0700b38857b1e996, this.argument
         );
      }

      @Override
      public DensityFunction argument2() {
         return this.input;
      }

      @Override
      public DensityFunctions.TwoArgumentSimpleFunction.Type type() {
         return this.specificType == DensityFunctions.MulOrAdd.Type.MUL
            ? DensityFunctions.TwoArgumentSimpleFunction.Type.MUL
            : DensityFunctions.TwoArgumentSimpleFunction.Type.ADD;
      }

      @Override
      public DensityFunction argument1() {
         return DensityFunctions.constant(this.argument);
      }

      @Override
      public double transform(double arg0_m3743ec91a331f117) {
         return switch (this.specificType) {
            case MUL -> arg0_m3743ec91a331f117 * this.argument;
            case ADD -> arg0_m3743ec91a331f117 + this.argument;
         };
      }

      enum Type {
         MUL,
         ADD;
      }
   }

   protected record Noise(DensityFunction.NoiseHolder noise, @Deprecated double xzScale, double yScale) implements DensityFunction {
      public static final MapCodec<DensityFunctions.Noise> DATA_CODEC = RecordCodecBuilder.mapCodec(
         arg0_m7609610171553dda -> arg0_m7609610171553dda.group(
               DensityFunction.NoiseHolder.CODEC.fieldOf("noise").forGetter(DensityFunctions.Noise::noise),
               Codec.DOUBLE.fieldOf("xz_scale").forGetter(DensityFunctions.Noise::xzScale),
               Codec.DOUBLE.fieldOf("y_scale").forGetter(DensityFunctions.Noise::yScale)
            )
            .apply(arg0_m7609610171553dda, DensityFunctions.Noise::new)
      );
      public static final KeyDispatchDataCodec<DensityFunctions.Noise> CODEC = DensityFunctions.makeCodec(DATA_CODEC);

      @Override
      public double minValue() {
         return -this.maxValue();
      }

      @Override
      public void fillArray(double[] arg0_m92be56dddc5a5ca1, DensityFunction.ContextProvider arg1_m92be56dddc5a5ca1) {
         arg1_m92be56dddc5a5ca1.fillAllDirectly(arg0_m92be56dddc5a5ca1, this);
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor arg0_medb0125ac2c12d13) {
         return arg0_medb0125ac2c12d13.apply(new DensityFunctions.Noise(arg0_medb0125ac2c12d13.visitNoise(this.noise), this.xzScale, this.yScale));
      }

      @Override
      public double maxValue() {
         return this.noise.maxValue();
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_ma2cb16dd24d2f6e8) {
         return this.noise
            .getValue(
               arg0_ma2cb16dd24d2f6e8.blockX() * this.xzScale, arg0_ma2cb16dd24d2f6e8.blockY() * this.yScale, arg0_ma2cb16dd24d2f6e8.blockZ() * this.xzScale
            );
      }
   }

   interface PureTransformer extends DensityFunction {
      @Override
      default void fillArray(double[] arg0_m1aec15d3b7a31e37, DensityFunction.ContextProvider arg1_m1aec15d3b7a31e37) {
         this.input().fillArray(arg0_m1aec15d3b7a31e37, arg1_m1aec15d3b7a31e37);

         for (int local3_1_m1aec15d3b7a31e37 = 0; local3_1_m1aec15d3b7a31e37 < arg0_m1aec15d3b7a31e37.length; local3_1_m1aec15d3b7a31e37++) {
            arg0_m1aec15d3b7a31e37[local3_1_m1aec15d3b7a31e37] = this.transform(arg0_m1aec15d3b7a31e37[local3_1_m1aec15d3b7a31e37]);
         }
      }

      DensityFunction input();

      @Override
      default double compute(DensityFunction.FunctionContext arg0_mcd8906810bed36a9) {
         return this.transform(this.input().compute(arg0_mcd8906810bed36a9));
      }

      double transform(double var1);
   }

   record RangeChoice(DensityFunction input, double minInclusive, double maxExclusive, DensityFunction whenInRange, DensityFunction whenOutOfRange)
      implements DensityFunction {
      public static final MapCodec<DensityFunctions.RangeChoice> DATA_CODEC = RecordCodecBuilder.mapCodec(
         arg0_mea21bc354f17b353 -> arg0_mea21bc354f17b353.group(
               DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(DensityFunctions.RangeChoice::input),
               DensityFunctions.NOISE_VALUE_CODEC.fieldOf("min_inclusive").forGetter(DensityFunctions.RangeChoice::minInclusive),
               DensityFunctions.NOISE_VALUE_CODEC.fieldOf("max_exclusive").forGetter(DensityFunctions.RangeChoice::maxExclusive),
               DensityFunction.HOLDER_HELPER_CODEC.fieldOf("when_in_range").forGetter(DensityFunctions.RangeChoice::whenInRange),
               DensityFunction.HOLDER_HELPER_CODEC.fieldOf("when_out_of_range").forGetter(DensityFunctions.RangeChoice::whenOutOfRange)
            )
            .apply(arg0_mea21bc354f17b353, DensityFunctions.RangeChoice::new)
      );
      public static final KeyDispatchDataCodec<DensityFunctions.RangeChoice> CODEC = DensityFunctions.makeCodec(DATA_CODEC);

      @Override
      public void fillArray(double[] arg0_m9989b55d498acbd1, DensityFunction.ContextProvider arg1_m9989b55d498acbd1) {
         this.input.fillArray(arg0_m9989b55d498acbd1, arg1_m9989b55d498acbd1);

         for (int local3_1_m9989b55d498acbd1 = 0; local3_1_m9989b55d498acbd1 < arg0_m9989b55d498acbd1.length; local3_1_m9989b55d498acbd1++) {
            double local4_2_m9989b55d498acbd1 = arg0_m9989b55d498acbd1[local3_1_m9989b55d498acbd1];
            if (local4_2_m9989b55d498acbd1 >= this.minInclusive && local4_2_m9989b55d498acbd1 < this.maxExclusive) {
               arg0_m9989b55d498acbd1[local3_1_m9989b55d498acbd1] = this.whenInRange.compute(arg1_m9989b55d498acbd1.forIndex(local3_1_m9989b55d498acbd1));
            } else {
               arg0_m9989b55d498acbd1[local3_1_m9989b55d498acbd1] = this.whenOutOfRange.compute(arg1_m9989b55d498acbd1.forIndex(local3_1_m9989b55d498acbd1));
            }
         }
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor arg0_md345ba8f59987783) {
         return arg0_md345ba8f59987783.apply(
            new DensityFunctions.RangeChoice(
               this.input.mapAll(arg0_md345ba8f59987783),
               this.minInclusive,
               this.maxExclusive,
               this.whenInRange.mapAll(arg0_md345ba8f59987783),
               this.whenOutOfRange.mapAll(arg0_md345ba8f59987783)
            )
         );
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public double minValue() {
         return Math.min(this.whenInRange.minValue(), this.whenOutOfRange.minValue());
      }

      @Override
      public double maxValue() {
         return Math.max(this.whenInRange.maxValue(), this.whenOutOfRange.maxValue());
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_ma5bfc8cbe4e1393e) {
         double local2_1_ma5bfc8cbe4e1393e = this.input.compute(arg0_ma5bfc8cbe4e1393e);
         return local2_1_ma5bfc8cbe4e1393e >= this.minInclusive && local2_1_ma5bfc8cbe4e1393e < this.maxExclusive
            ? this.whenInRange.compute(arg0_ma5bfc8cbe4e1393e)
            : this.whenOutOfRange.compute(arg0_ma5bfc8cbe4e1393e);
      }
   }

   protected record Shift(DensityFunction.NoiseHolder offsetNoise) implements DensityFunctions.ShiftNoise {
      static final KeyDispatchDataCodec<DensityFunctions.Shift> CODEC = DensityFunctions.singleArgumentCodec(
         DensityFunction.NoiseHolder.CODEC, DensityFunctions.Shift::new, DensityFunctions.Shift::offsetNoise
      );

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return this.compute(var1.blockX(), var1.blockY(), var1.blockZ());
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor var1) {
         return var1.apply(new DensityFunctions.Shift(var1.visitNoise(this.offsetNoise)));
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }
   }

   protected record ShiftA(DensityFunction.NoiseHolder offsetNoise) implements DensityFunctions.ShiftNoise {
      static final KeyDispatchDataCodec<DensityFunctions.ShiftA> CODEC = DensityFunctions.singleArgumentCodec(
         DensityFunction.NoiseHolder.CODEC, DensityFunctions.ShiftA::new, DensityFunctions.ShiftA::offsetNoise
      );

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor var1) {
         return var1.apply(new DensityFunctions.ShiftA(var1.visitNoise(this.offsetNoise)));
      }

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return this.compute(var1.blockX(), 0.0, var1.blockZ());
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }
   }

   protected record ShiftB(DensityFunction.NoiseHolder offsetNoise) implements DensityFunctions.ShiftNoise {
      static final KeyDispatchDataCodec<DensityFunctions.ShiftB> CODEC = DensityFunctions.singleArgumentCodec(
         DensityFunction.NoiseHolder.CODEC, DensityFunctions.ShiftB::new, DensityFunctions.ShiftB::offsetNoise
      );

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return this.compute(var1.blockZ(), var1.blockX(), 0.0);
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor var1) {
         return var1.apply(new DensityFunctions.ShiftB(var1.visitNoise(this.offsetNoise)));
      }
   }

   interface ShiftNoise extends DensityFunction {
      @Override
      default void fillArray(double[] arg0_m5c617dd8b0aac98a, DensityFunction.ContextProvider arg1_m5c617dd8b0aac98a) {
         arg1_m5c617dd8b0aac98a.fillAllDirectly(arg0_m5c617dd8b0aac98a, this);
      }

      @Override
      default double minValue() {
         return -this.maxValue();
      }

      @Override
      default double maxValue() {
         return this.offsetNoise().maxValue() * 4.0;
      }

      DensityFunction.NoiseHolder offsetNoise();

      default double compute(double arg0_m0eb6f67025cddddf, double arg1_m0eb6f67025cddddf, double arg2_m0eb6f67025cddddf) {
         return this.offsetNoise().getValue(arg0_m0eb6f67025cddddf * 0.25, arg1_m0eb6f67025cddddf * 0.25, arg2_m0eb6f67025cddddf * 0.25) * 4.0;
      }
   }

   protected record ShiftedNoise(
      DensityFunction shiftX, DensityFunction shiftY, DensityFunction shiftZ, double xzScale, double yScale, DensityFunction.NoiseHolder noise
   ) implements DensityFunction {
      private static final MapCodec<DensityFunctions.ShiftedNoise> DATA_CODEC = RecordCodecBuilder.mapCodec(
         arg0_mfbcd810de1729cb6 -> arg0_mfbcd810de1729cb6.group(
               DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_x").forGetter(DensityFunctions.ShiftedNoise::shiftX),
               DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_y").forGetter(DensityFunctions.ShiftedNoise::shiftY),
               DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_z").forGetter(DensityFunctions.ShiftedNoise::shiftZ),
               Codec.DOUBLE.fieldOf("xz_scale").forGetter(DensityFunctions.ShiftedNoise::xzScale),
               Codec.DOUBLE.fieldOf("y_scale").forGetter(DensityFunctions.ShiftedNoise::yScale),
               DensityFunction.NoiseHolder.CODEC.fieldOf("noise").forGetter(DensityFunctions.ShiftedNoise::noise)
            )
            .apply(arg0_mfbcd810de1729cb6, DensityFunctions.ShiftedNoise::new)
      );
      public static final KeyDispatchDataCodec<DensityFunctions.ShiftedNoise> CODEC = DensityFunctions.makeCodec(DATA_CODEC);

      @Override
      public void fillArray(double[] arg0_m5ddfe03757e34772, DensityFunction.ContextProvider arg1_m5ddfe03757e34772) {
         arg1_m5ddfe03757e34772.fillAllDirectly(arg0_m5ddfe03757e34772, this);
      }

      @Override
      public double maxValue() {
         return this.noise.maxValue();
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor arg0_mfa0a46a61adf00e6) {
         return arg0_mfa0a46a61adf00e6.apply(
            new DensityFunctions.ShiftedNoise(
               this.shiftX.mapAll(arg0_mfa0a46a61adf00e6),
               this.shiftY.mapAll(arg0_mfa0a46a61adf00e6),
               this.shiftZ.mapAll(arg0_mfa0a46a61adf00e6),
               this.xzScale,
               this.yScale,
               arg0_mfa0a46a61adf00e6.visitNoise(this.noise)
            )
         );
      }

      @Override
      public double minValue() {
         return -this.maxValue();
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_m5c4592b3e835eacc) {
         double local2_1_m5c4592b3e835eacc = arg0_m5c4592b3e835eacc.blockX() * this.xzScale + this.shiftX.compute(arg0_m5c4592b3e835eacc);
         double local4_2_m5c4592b3e835eacc = arg0_m5c4592b3e835eacc.blockY() * this.yScale + this.shiftY.compute(arg0_m5c4592b3e835eacc);
         double local6_3_m5c4592b3e835eacc = arg0_m5c4592b3e835eacc.blockZ() * this.xzScale + this.shiftZ.compute(arg0_m5c4592b3e835eacc);
         return this.noise.getValue(local2_1_m5c4592b3e835eacc, local4_2_m5c4592b3e835eacc, local6_3_m5c4592b3e835eacc);
      }
   }

   public record Spline(CubicSpline<DensityFunctions.Spline.Point, DensityFunctions.Spline.Coordinate> spline) implements DensityFunction {
      private static final Codec<CubicSpline<DensityFunctions.Spline.Point, DensityFunctions.Spline.Coordinate>> SPLINE_CODEC = CubicSpline.codec(
         DensityFunctions.Spline.Coordinate.CODEC
      );
      private static final MapCodec<DensityFunctions.Spline> DATA_CODEC = SPLINE_CODEC.fieldOf("spline")
         .xmap(DensityFunctions.Spline::new, DensityFunctions.Spline::spline);
      public static final KeyDispatchDataCodec<DensityFunctions.Spline> CODEC = DensityFunctions.makeCodec(DATA_CODEC);

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public double maxValue() {
         return this.spline.maxValue();
      }

      @Override
      public double minValue() {
         return this.spline.minValue();
      }

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return this.spline.apply(new DensityFunctions.Spline.Point(var1));
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor var1) {
         return var1.apply(new DensityFunctions.Spline(this.spline.mapAll(var1x -> var1x.mapAll(var1))));
      }

      @Override
      public void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         var2.fillAllDirectly(var1, this);
      }

      public record Coordinate(Holder<DensityFunction> function) implements ToFloatFunction<DensityFunctions.Spline.Point> {
         public static final Codec<DensityFunctions.Spline.Coordinate> CODEC = DensityFunction.CODEC
            .xmap(DensityFunctions.Spline.Coordinate::new, DensityFunctions.Spline.Coordinate::function);

         @Override
         public float minValue() {
            return this.function.isBound() ? (float)this.function.value().minValue() : Float.NEGATIVE_INFINITY;
         }

         @Override
         public float maxValue() {
            return this.function.isBound() ? (float)this.function.value().maxValue() : Float.POSITIVE_INFINITY;
         }

         public DensityFunctions.Spline.Coordinate mapAll(DensityFunction.Visitor var1) {
            return new DensityFunctions.Spline.Coordinate(new Holder.Direct<>(this.function.value().mapAll(var1)));
         }

         @Override
         public String toString() {
            java.util.Optional<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.DensityFunction>> var1 = this.function.unwrapKey();
            if (var1.isPresent()) {
               ResourceKey var2 = (ResourceKey)var1.get();
               if (var2 == NoiseRouterData.CONTINENTS) {
                  return "continents";
               }

               if (var2 == NoiseRouterData.EROSION) {
                  return "erosion";
               }

               if (var2 == NoiseRouterData.RIDGES) {
                  return "weirdness";
               }

               if (var2 == NoiseRouterData.RIDGES_FOLDED) {
                  return "ridges";
               }
            }

            return "Coordinate[" + this.function + "]";
         }

         public float apply(DensityFunctions.Spline.Point var1) {
            return (float)this.function.value().compute(var1.context());
         }
      }

      public record Point(DensityFunction.FunctionContext context) {
      }
   }

   interface TransformerWithContext extends DensityFunction {
      @Override
      default void fillArray(double[] arg0_md6586e625be282ad, DensityFunction.ContextProvider arg1_md6586e625be282ad) {
         this.input().fillArray(arg0_md6586e625be282ad, arg1_md6586e625be282ad);

         for (int local3_1_md6586e625be282ad = 0; local3_1_md6586e625be282ad < arg0_md6586e625be282ad.length; local3_1_md6586e625be282ad++) {
            arg0_md6586e625be282ad[local3_1_md6586e625be282ad] = this.transform(
               arg1_md6586e625be282ad.forIndex(local3_1_md6586e625be282ad), arg0_md6586e625be282ad[local3_1_md6586e625be282ad]
            );
         }
      }

      DensityFunction input();

      @Override
      default double compute(DensityFunction.FunctionContext arg0_m92746caff4724fc3) {
         return this.transform(arg0_m92746caff4724fc3, this.input().compute(arg0_m92746caff4724fc3));
      }

      double transform(DensityFunction.FunctionContext var1, double var2);
   }

   interface TwoArgumentSimpleFunction extends DensityFunction {
      Logger LOGGER = LogUtils.getLogger();

      @Override
      default KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return this.type().codec;
      }

      static DensityFunctions.TwoArgumentSimpleFunction create(
         DensityFunctions.TwoArgumentSimpleFunction.Type arg0_ma995c27872152273, DensityFunction arg1_ma995c27872152273, DensityFunction arg2_ma995c27872152273
      ) {
         double local3_1_ma995c27872152273 = arg1_ma995c27872152273.minValue();
         double local5_2_ma995c27872152273 = arg2_ma995c27872152273.minValue();
         double local7_3_ma995c27872152273 = arg1_ma995c27872152273.maxValue();
         double local9_4_ma995c27872152273 = arg2_ma995c27872152273.maxValue();
         if (arg0_ma995c27872152273 == DensityFunctions.TwoArgumentSimpleFunction.Type.MIN
            || arg0_ma995c27872152273 == DensityFunctions.TwoArgumentSimpleFunction.Type.MAX) {
            boolean local11_8_ma995c27872152273 = local3_1_ma995c27872152273 >= local9_4_ma995c27872152273;
            boolean local12_11_ma995c27872152273 = local5_2_ma995c27872152273 >= local7_3_ma995c27872152273;
            if (local11_8_ma995c27872152273 || local12_11_ma995c27872152273) {
               LOGGER.warn(
                  "Creating a "
                     + arg0_ma995c27872152273
                     + " function between two non-overlapping inputs: "
                     + arg1_ma995c27872152273
                     + " and "
                     + arg2_ma995c27872152273
               );
            }
         }
         double local11_22_ma995c27872152273 = switch (arg0_ma995c27872152273) {
            case ADD -> local3_1_ma995c27872152273 + local5_2_ma995c27872152273;
            case MUL -> local3_1_ma995c27872152273 > 0.0 && local5_2_ma995c27872152273 > 0.0
               ? local3_1_ma995c27872152273 * local5_2_ma995c27872152273
               : (
                  local7_3_ma995c27872152273 < 0.0 && local9_4_ma995c27872152273 < 0.0
                     ? local7_3_ma995c27872152273 * local9_4_ma995c27872152273
                     : Math.min(local3_1_ma995c27872152273 * local9_4_ma995c27872152273, local7_3_ma995c27872152273 * local5_2_ma995c27872152273)
               );
            case MIN -> Math.min(local3_1_ma995c27872152273, local5_2_ma995c27872152273);
            case MAX -> Math.max(local3_1_ma995c27872152273, local5_2_ma995c27872152273);
         };

         double local13_31_ma995c27872152273 = switch (arg0_ma995c27872152273) {
            case ADD -> local7_3_ma995c27872152273 + local9_4_ma995c27872152273;
            case MUL -> local3_1_ma995c27872152273 > 0.0 && local5_2_ma995c27872152273 > 0.0
               ? local7_3_ma995c27872152273 * local9_4_ma995c27872152273
               : (
                  local7_3_ma995c27872152273 < 0.0 && local9_4_ma995c27872152273 < 0.0
                     ? local3_1_ma995c27872152273 * local5_2_ma995c27872152273
                     : Math.max(local3_1_ma995c27872152273 * local5_2_ma995c27872152273, local7_3_ma995c27872152273 * local9_4_ma995c27872152273)
               );
            case MIN -> Math.min(local7_3_ma995c27872152273, local9_4_ma995c27872152273);
            case MAX -> Math.max(local7_3_ma995c27872152273, local9_4_ma995c27872152273);
         };
         if (arg0_ma995c27872152273 == DensityFunctions.TwoArgumentSimpleFunction.Type.MUL
            || arg0_ma995c27872152273 == DensityFunctions.TwoArgumentSimpleFunction.Type.ADD) {
            if (arg1_ma995c27872152273 instanceof DensityFunctions.Constant local15_33_ma995c27872152273) {
               return new DensityFunctions.MulOrAdd(
                  arg0_ma995c27872152273 == DensityFunctions.TwoArgumentSimpleFunction.Type.ADD
                     ? DensityFunctions.MulOrAdd.Type.ADD
                     : DensityFunctions.MulOrAdd.Type.MUL,
                  arg2_ma995c27872152273,
                  local11_22_ma995c27872152273,
                  local13_31_ma995c27872152273,
                  local15_33_ma995c27872152273.value
               );
            }

            if (arg2_ma995c27872152273 instanceof DensityFunctions.Constant local15_37_ma995c27872152273) {
               return new DensityFunctions.MulOrAdd(
                  arg0_ma995c27872152273 == DensityFunctions.TwoArgumentSimpleFunction.Type.ADD
                     ? DensityFunctions.MulOrAdd.Type.ADD
                     : DensityFunctions.MulOrAdd.Type.MUL,
                  arg1_ma995c27872152273,
                  local11_22_ma995c27872152273,
                  local13_31_ma995c27872152273,
                  local15_37_ma995c27872152273.value
               );
            }
         }

         return new DensityFunctions.Ap2(
            arg0_ma995c27872152273, arg1_ma995c27872152273, arg2_ma995c27872152273, local11_22_ma995c27872152273, local13_31_ma995c27872152273
         );
      }

      DensityFunction argument2();

      DensityFunctions.TwoArgumentSimpleFunction.Type type();

      DensityFunction argument1();

      enum Type implements StringRepresentable {
         ADD("add"),
         MUL("mul"),
         MIN("min"),
         MAX("max");

         final KeyDispatchDataCodec<DensityFunctions.TwoArgumentSimpleFunction> codec = DensityFunctions.doubleFunctionArgumentCodec(
            (var1x, var2x) -> DensityFunctions.TwoArgumentSimpleFunction.create(this, var1x, var2x),
            DensityFunctions.TwoArgumentSimpleFunction::argument1,
            DensityFunctions.TwoArgumentSimpleFunction::argument2
         );
         private final String name;

         Type(String var3) {
            this.name = var3;
         }

         @Override
         public String getSerializedName() {
            return this.name;
         }
      }
   }

   protected record WeirdScaledSampler(
      DensityFunction input, DensityFunction.NoiseHolder noise, DensityFunctions.WeirdScaledSampler.RarityValueMapper rarityValueMapper
   ) implements DensityFunctions.TransformerWithContext {
      private static final MapCodec<DensityFunctions.WeirdScaledSampler> DATA_CODEC = RecordCodecBuilder.mapCodec(
         arg0_m78f1c4be1604ad96 -> arg0_m78f1c4be1604ad96.group(
               DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(DensityFunctions.WeirdScaledSampler::input),
               DensityFunction.NoiseHolder.CODEC.fieldOf("noise").forGetter(DensityFunctions.WeirdScaledSampler::noise),
               DensityFunctions.WeirdScaledSampler.RarityValueMapper.CODEC
                  .fieldOf("rarity_value_mapper")
                  .forGetter(DensityFunctions.WeirdScaledSampler::rarityValueMapper)
            )
            .apply(arg0_m78f1c4be1604ad96, DensityFunctions.WeirdScaledSampler::new)
      );
      public static final KeyDispatchDataCodec<DensityFunctions.WeirdScaledSampler> CODEC = DensityFunctions.makeCodec(DATA_CODEC);

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor arg0_mf6328f36286042a2) {
         return arg0_mf6328f36286042a2.apply(
            new DensityFunctions.WeirdScaledSampler(
               this.input.mapAll(arg0_mf6328f36286042a2), arg0_mf6328f36286042a2.visitNoise(this.noise), this.rarityValueMapper
            )
         );
      }

      @Override
      public double maxValue() {
         return this.rarityValueMapper.maxRarity * this.noise.maxValue();
      }

      @Override
      public double minValue() {
         return 0.0;
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public double transform(DensityFunction.FunctionContext arg0_m5d34e17c45a2f401, double arg1_m5d34e17c45a2f401) {
         double local4_1_m5d34e17c45a2f401 = this.rarityValueMapper.mapper.get(arg1_m5d34e17c45a2f401);
         return local4_1_m5d34e17c45a2f401
            * Math.abs(
               this.noise
                  .getValue(
                     arg0_m5d34e17c45a2f401.blockX() / local4_1_m5d34e17c45a2f401,
                     arg0_m5d34e17c45a2f401.blockY() / local4_1_m5d34e17c45a2f401,
                     arg0_m5d34e17c45a2f401.blockZ() / local4_1_m5d34e17c45a2f401
                  )
            );
      }

      public enum RarityValueMapper implements StringRepresentable {
         TYPE1("type_1", NoiseRouterData.QuantizedSpaghettiRarity::getSpaghettiRarity3D, 2.0),
         TYPE2("type_2", NoiseRouterData.QuantizedSpaghettiRarity::getSphaghettiRarity2D, 3.0);

         public static final Codec<DensityFunctions.WeirdScaledSampler.RarityValueMapper> CODEC = StringRepresentable.fromEnum(
            DensityFunctions.WeirdScaledSampler.RarityValueMapper::values
         );
         private final String name;
         final Double2DoubleFunction mapper;
         final double maxRarity;

         RarityValueMapper(String arg2_m124e33b2bcfd448c, Double2DoubleFunction arg3_m124e33b2bcfd448c, double arg4_m124e33b2bcfd448c) {
            this.name = arg2_m124e33b2bcfd448c;
            this.mapper = arg3_m124e33b2bcfd448c;
            this.maxRarity = arg4_m124e33b2bcfd448c;
         }

         @Override
         public String getSerializedName() {
            return this.name;
         }
      }
   }

   record YClampedGradient(int fromY, int toY, double fromValue, double toValue) implements DensityFunction.SimpleFunction {
      private static final MapCodec<DensityFunctions.YClampedGradient> DATA_CODEC = RecordCodecBuilder.mapCodec(
         arg0_ma0d955ea65729b67 -> arg0_ma0d955ea65729b67.group(
               Codec.intRange(DimensionType.MIN_Y * 2, DimensionType.MAX_Y * 2).fieldOf("from_y").forGetter(DensityFunctions.YClampedGradient::fromY),
               Codec.intRange(DimensionType.MIN_Y * 2, DimensionType.MAX_Y * 2).fieldOf("to_y").forGetter(DensityFunctions.YClampedGradient::toY),
               DensityFunctions.NOISE_VALUE_CODEC.fieldOf("from_value").forGetter(DensityFunctions.YClampedGradient::fromValue),
               DensityFunctions.NOISE_VALUE_CODEC.fieldOf("to_value").forGetter(DensityFunctions.YClampedGradient::toValue)
            )
            .apply(arg0_ma0d955ea65729b67, DensityFunctions.YClampedGradient::new)
      );
      public static final KeyDispatchDataCodec<DensityFunctions.YClampedGradient> CODEC = DensityFunctions.makeCodec(DATA_CODEC);

      @Override
      public double maxValue() {
         return Math.max(this.fromValue, this.toValue);
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_mfbc7b2545c43c188) {
         return Mth.clampedMap(arg0_mfbc7b2545c43c188.blockY(), this.fromY, this.toY, this.fromValue, this.toValue);
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return CODEC;
      }

      @Override
      public double minValue() {
         return Math.min(this.fromValue, this.toValue);
      }
   }
}
