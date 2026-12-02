package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.apache.commons.lang3.mutable.MutableObject;
import net.minecraft.util.VisibleForDebug;

public interface CubicSpline<C, I extends ToFloatFunction<C>> extends ToFloatFunction<C> {
   CubicSpline<C, I> mapAll(CubicSpline.CoordinateVisitor<I> var1);

   static <C, I extends ToFloatFunction<C>> Codec<CubicSpline<C, I>> codec(Codec<I> arg0_mf165d893da40fe5c) {
      MutableObject<Codec<CubicSpline<C, I>>> local1_1_mf165d893da40fe5c = new MutableObject<>();

      record Point<C, I extends ToFloatFunction<C>>(float location, CubicSpline<C, I> value, float derivative) {
      }

      Codec<Point<C, I>> local2_2_mf165d893da40fe5c = RecordCodecBuilder.create(
         arg1_mbbc3dbb5c0dcec7a -> arg1_mbbc3dbb5c0dcec7a.group(
               Codec.FLOAT.fieldOf("location").forGetter(Point::location),
               Codec.lazyInitialized(local1_1_mf165d893da40fe5c::getValue).fieldOf("value").forGetter(Point::value),
               Codec.FLOAT.fieldOf("derivative").forGetter(Point::derivative)
            )
            .apply(
               arg1_mbbc3dbb5c0dcec7a,
               (arg0_m7268b2a271dbcc34, arg1_m7268b2a271dbcc34, arg2_m7268b2a271dbcc34) -> new Point<>(
                  arg0_m7268b2a271dbcc34, arg1_m7268b2a271dbcc34, arg2_m7268b2a271dbcc34
               )
            )
      );
      Codec<CubicSpline.Multipoint<C, I>> local3_3_mf165d893da40fe5c = RecordCodecBuilder.create(
         arg2_m4381455e5322fbff -> arg2_m4381455e5322fbff.group(
               arg0_mf165d893da40fe5c.fieldOf("coordinate").forGetter(CubicSpline.Multipoint::coordinate),
               ExtraCodecs.nonEmptyList(local2_2_mf165d893da40fe5c.listOf())
                  .fieldOf("points")
                  .forGetter(
                     arg0_m0e438173f8cd3e99 -> IntStream.range(0, arg0_m0e438173f8cd3e99.locations.length)
                        .mapToObj(
                           arg1_m07db68d7e59021fa -> new Point<>(
                              arg0_m0e438173f8cd3e99.locations()[arg1_m07db68d7e59021fa],
                              arg0_m0e438173f8cd3e99.values().get(arg1_m07db68d7e59021fa),
                              arg0_m0e438173f8cd3e99.derivatives()[arg1_m07db68d7e59021fa]
                           )
                        )
                        .toList()
                  )
            )
            .apply(
               arg2_m4381455e5322fbff,
               (arg0_mae3b73756e765a79, arg1_mae3b73756e765a79) -> {
                  float[] local2_1_mae3b73756e765a79 = new float[arg1_mae3b73756e765a79.size()];
                  ImmutableList.Builder<CubicSpline<C, I>> local3_2_mae3b73756e765a79 = ImmutableList.builder();
                  float[] local4_3_mae3b73756e765a79 = new float[arg1_mae3b73756e765a79.size()];

                  for (int local5_4_mae3b73756e765a79 = 0; local5_4_mae3b73756e765a79 < arg1_mae3b73756e765a79.size(); local5_4_mae3b73756e765a79++) {
                     Point<C, I> local6_5_mae3b73756e765a79 = arg1_mae3b73756e765a79.get(local5_4_mae3b73756e765a79);
                     local2_1_mae3b73756e765a79[local5_4_mae3b73756e765a79] = local6_5_mae3b73756e765a79.location();
                     local3_2_mae3b73756e765a79.add(local6_5_mae3b73756e765a79.value());
                     local4_3_mae3b73756e765a79[local5_4_mae3b73756e765a79] = local6_5_mae3b73756e765a79.derivative();
                  }

                  return CubicSpline.Multipoint.create(
                     arg0_mae3b73756e765a79, local2_1_mae3b73756e765a79, local3_2_mae3b73756e765a79.build(), local4_3_mae3b73756e765a79
                  );
               }
            )
      );
      local1_1_mf165d893da40fe5c.setValue(
         Codec.either(Codec.FLOAT, local3_3_mf165d893da40fe5c)
            .xmap(
               arg0_m1d91fa735017a356 -> arg0_m1d91fa735017a356.map(CubicSpline.Constant::new, arg0_md315a77ee3638ca6 -> arg0_md315a77ee3638ca6),
               arg0_m7ba49068b88cf4e1 -> arg0_m7ba49068b88cf4e1 instanceof CubicSpline.Constant<C, I> local1_1_m7ba49068b88cf4e1
                  ? Either.left(local1_1_m7ba49068b88cf4e1.value())
                  : Either.right((CubicSpline.Multipoint<C, I>)arg0_m7ba49068b88cf4e1)
            )
      );
      return local1_1_mf165d893da40fe5c.getValue();
   }

   static <C, I extends ToFloatFunction<C>> CubicSpline.Builder<C, I> builder(I arg0_mb03dfff4f77cf2c0) {
      return new CubicSpline.Builder<>(arg0_mb03dfff4f77cf2c0);
   }

   static <C, I extends ToFloatFunction<C>> CubicSpline.Builder<C, I> builder(I arg0_m2c5c621145d09627, ToFloatFunction<Float> arg1_m2c5c621145d09627) {
      return new CubicSpline.Builder<>(arg0_m2c5c621145d09627, arg1_m2c5c621145d09627);
   }

   @net.minecraft.util.VisibleForDebug
   String parityString();

   static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> constant(float arg0_m290d177dd98063b9) {
      return new CubicSpline.Constant<>(arg0_m290d177dd98063b9);
   }

   final class Builder<C, I extends ToFloatFunction<C>> {
      private final I coordinate;
      private final ToFloatFunction<Float> valueTransformer;
      private final FloatList locations = new FloatArrayList();
      private final List<CubicSpline<C, I>> values = Lists.newArrayList();
      private final FloatList derivatives = new FloatArrayList();

      private CubicSpline.Builder<C, I> addPoint(float arg0_m418d6496455066c6, CubicSpline<C, I> arg1_m418d6496455066c6, float arg2_m418d6496455066c6) {
         if (!this.locations.isEmpty() && arg0_m418d6496455066c6 <= this.locations.getFloat(this.locations.size() - 1)) {
            throw new IllegalArgumentException("Please register points in ascending order");
         }

         this.locations.add(arg0_m418d6496455066c6);
         this.values.add(arg1_m418d6496455066c6);
         this.derivatives.add(arg2_m418d6496455066c6);
         return this;
      }

      public CubicSpline.Builder<C, I> addPoint(float arg0_mb31c745b39611010, float arg1_mb31c745b39611010, float arg2_mb31c745b39611010) {
         return this.addPoint(arg0_mb31c745b39611010, new CubicSpline.Constant<>(this.valueTransformer.apply(arg1_mb31c745b39611010)), arg2_mb31c745b39611010);
      }

      protected Builder(I arg0_mabf3f8ccee2b2bd2, ToFloatFunction<Float> arg1_mabf3f8ccee2b2bd2) {
         this.coordinate = arg0_mabf3f8ccee2b2bd2;
         this.valueTransformer = arg1_mabf3f8ccee2b2bd2;
      }

      public CubicSpline.Builder<C, I> addPoint(float arg0_m5128987a02a563e4, CubicSpline<C, I> arg1_m5128987a02a563e4) {
         return this.addPoint(arg0_m5128987a02a563e4, arg1_m5128987a02a563e4, 0.0F);
      }

      public CubicSpline<C, I> build() {
         if (this.locations.isEmpty()) {
            throw new IllegalStateException("No elements added");
         } else {
            return CubicSpline.Multipoint.create(
               this.coordinate, this.locations.toFloatArray(), ImmutableList.copyOf(this.values), this.derivatives.toFloatArray()
            );
         }
      }

      protected Builder(I arg0_m2bd25e2513b5270c) {
         this(arg0_m2bd25e2513b5270c, ToFloatFunction.IDENTITY);
      }

      public CubicSpline.Builder<C, I> addPoint(float arg0_m9d0554c2b6885aa0, float arg1_m9d0554c2b6885aa0) {
         return this.addPoint(arg0_m9d0554c2b6885aa0, new CubicSpline.Constant<>(this.valueTransformer.apply(arg1_m9d0554c2b6885aa0)), 0.0F);
      }
   }

   @net.minecraft.util.VisibleForDebug
   record Constant<C, I extends ToFloatFunction<C>>(float value) implements CubicSpline<C, I> {
      @Override
      public float minValue() {
         return this.value;
      }

      @Override
      public String parityString() {
         return String.format(Locale.ROOT, "k=%.3f", this.value);
      }

      @Override
      public float apply(C arg0_mb10fbafb68942718) {
         return this.value;
      }

      @Override
      public CubicSpline<C, I> mapAll(CubicSpline.CoordinateVisitor<I> arg0_mdd78637b229033f4) {
         return this;
      }

      @Override
      public float maxValue() {
         return this.value;
      }
   }

   interface CoordinateVisitor<I> {
      I visit(I var1);
   }

   @net.minecraft.util.VisibleForDebug
   record Multipoint<C, I extends ToFloatFunction<C>>(
      I coordinate, float[] locations, List<CubicSpline<C, I>> values, float[] derivatives, float minValue, float maxValue
   ) implements CubicSpline<C, I> {
      public Multipoint {
         validateSizes(locations, values, derivatives);
      }

      private String toString(float[] arg0_m95818ba71cb66453) {
         return "["
            + IntStream.range(0, arg0_m95818ba71cb66453.length)
               .mapToDouble(arg1_m38f4f855192e1ae6 -> arg0_m95818ba71cb66453[arg1_m38f4f855192e1ae6])
               .mapToObj(arg0_m55d39e27ee091457 -> String.format(Locale.ROOT, "%.3f", arg0_m55d39e27ee091457))
               .collect(Collectors.joining(", "))
            + "]";
      }

      @VisibleForTesting
      @Override
      public String parityString() {
         return "Spline{coordinate="
            + this.coordinate
            + ", locations="
            + this.toString(this.locations)
            + ", derivatives="
            + this.toString(this.derivatives)
            + ", values="
            + this.values.stream().map(CubicSpline::parityString).collect(Collectors.joining(", ", "[", "]"))
            + "}";
      }

      static <C, I extends ToFloatFunction<C>> CubicSpline.Multipoint<C, I> create(
         I arg0_m47497ef8baac5fed, float[] arg1_m47497ef8baac5fed, List<CubicSpline<C, I>> arg2_m47497ef8baac5fed, float[] arg3_m47497ef8baac5fed
      ) {
         validateSizes(arg1_m47497ef8baac5fed, arg2_m47497ef8baac5fed, arg3_m47497ef8baac5fed);
         int local4_1_m47497ef8baac5fed = arg1_m47497ef8baac5fed.length - 1;
         float local5_2_m47497ef8baac5fed = Float.POSITIVE_INFINITY;
         float local6_3_m47497ef8baac5fed = Float.NEGATIVE_INFINITY;
         float local7_4_m47497ef8baac5fed = arg0_m47497ef8baac5fed.minValue();
         float local8_5_m47497ef8baac5fed = arg0_m47497ef8baac5fed.maxValue();
         if (local7_4_m47497ef8baac5fed < arg1_m47497ef8baac5fed[0]) {
            float local9_6_m47497ef8baac5fed = linearExtend(
               local7_4_m47497ef8baac5fed, arg1_m47497ef8baac5fed, arg2_m47497ef8baac5fed.get(0).minValue(), arg3_m47497ef8baac5fed, 0
            );
            float local10_7_m47497ef8baac5fed = linearExtend(
               local7_4_m47497ef8baac5fed, arg1_m47497ef8baac5fed, arg2_m47497ef8baac5fed.get(0).maxValue(), arg3_m47497ef8baac5fed, 0
            );
            local5_2_m47497ef8baac5fed = Math.min(local5_2_m47497ef8baac5fed, Math.min(local9_6_m47497ef8baac5fed, local10_7_m47497ef8baac5fed));
            local6_3_m47497ef8baac5fed = Math.max(local6_3_m47497ef8baac5fed, Math.max(local9_6_m47497ef8baac5fed, local10_7_m47497ef8baac5fed));
         }

         if (local8_5_m47497ef8baac5fed > arg1_m47497ef8baac5fed[local4_1_m47497ef8baac5fed]) {
            float local9_9_m47497ef8baac5fed = linearExtend(
               local8_5_m47497ef8baac5fed,
               arg1_m47497ef8baac5fed,
               arg2_m47497ef8baac5fed.get(local4_1_m47497ef8baac5fed).minValue(),
               arg3_m47497ef8baac5fed,
               local4_1_m47497ef8baac5fed
            );
            float local10_10_m47497ef8baac5fed = linearExtend(
               local8_5_m47497ef8baac5fed,
               arg1_m47497ef8baac5fed,
               arg2_m47497ef8baac5fed.get(local4_1_m47497ef8baac5fed).maxValue(),
               arg3_m47497ef8baac5fed,
               local4_1_m47497ef8baac5fed
            );
            local5_2_m47497ef8baac5fed = Math.min(local5_2_m47497ef8baac5fed, Math.min(local9_9_m47497ef8baac5fed, local10_10_m47497ef8baac5fed));
            local6_3_m47497ef8baac5fed = Math.max(local6_3_m47497ef8baac5fed, Math.max(local9_9_m47497ef8baac5fed, local10_10_m47497ef8baac5fed));
         }

         for (CubicSpline<C, I> local10_13_m47497ef8baac5fed : arg2_m47497ef8baac5fed) {
            local5_2_m47497ef8baac5fed = Math.min(local5_2_m47497ef8baac5fed, local10_13_m47497ef8baac5fed.minValue());
            local6_3_m47497ef8baac5fed = Math.max(local6_3_m47497ef8baac5fed, local10_13_m47497ef8baac5fed.maxValue());
         }

         for (int local9_16_m47497ef8baac5fed = 0; local9_16_m47497ef8baac5fed < local4_1_m47497ef8baac5fed; local9_16_m47497ef8baac5fed++) {
            float local10_17_m47497ef8baac5fed = arg1_m47497ef8baac5fed[local9_16_m47497ef8baac5fed];
            float local11_18_m47497ef8baac5fed = arg1_m47497ef8baac5fed[local9_16_m47497ef8baac5fed + 1];
            float local12_19_m47497ef8baac5fed = local11_18_m47497ef8baac5fed - local10_17_m47497ef8baac5fed;
            CubicSpline<C, I> local13_20_m47497ef8baac5fed = arg2_m47497ef8baac5fed.get(local9_16_m47497ef8baac5fed);
            CubicSpline<C, I> local14_21_m47497ef8baac5fed = arg2_m47497ef8baac5fed.get(local9_16_m47497ef8baac5fed + 1);
            float local15_22_m47497ef8baac5fed = local13_20_m47497ef8baac5fed.minValue();
            float local16_23_m47497ef8baac5fed = local13_20_m47497ef8baac5fed.maxValue();
            float local17_24_m47497ef8baac5fed = local14_21_m47497ef8baac5fed.minValue();
            float local18_25_m47497ef8baac5fed = local14_21_m47497ef8baac5fed.maxValue();
            float local19_26_m47497ef8baac5fed = arg3_m47497ef8baac5fed[local9_16_m47497ef8baac5fed];
            float local20_27_m47497ef8baac5fed = arg3_m47497ef8baac5fed[local9_16_m47497ef8baac5fed + 1];
            if (local19_26_m47497ef8baac5fed != 0.0F || local20_27_m47497ef8baac5fed != 0.0F) {
               float local21_29_m47497ef8baac5fed = local19_26_m47497ef8baac5fed * local12_19_m47497ef8baac5fed;
               float local22_30_m47497ef8baac5fed = local20_27_m47497ef8baac5fed * local12_19_m47497ef8baac5fed;
               float local23_31_m47497ef8baac5fed = Math.min(local15_22_m47497ef8baac5fed, local17_24_m47497ef8baac5fed);
               float local24_32_m47497ef8baac5fed = Math.max(local16_23_m47497ef8baac5fed, local18_25_m47497ef8baac5fed);
               float local25_33_m47497ef8baac5fed = local21_29_m47497ef8baac5fed - local18_25_m47497ef8baac5fed + local15_22_m47497ef8baac5fed;
               float local26_34_m47497ef8baac5fed = local21_29_m47497ef8baac5fed - local17_24_m47497ef8baac5fed + local16_23_m47497ef8baac5fed;
               float local27_35_m47497ef8baac5fed = -local22_30_m47497ef8baac5fed + local17_24_m47497ef8baac5fed - local16_23_m47497ef8baac5fed;
               float local28_36_m47497ef8baac5fed = -local22_30_m47497ef8baac5fed + local18_25_m47497ef8baac5fed - local15_22_m47497ef8baac5fed;
               float local29_37_m47497ef8baac5fed = Math.min(local25_33_m47497ef8baac5fed, local27_35_m47497ef8baac5fed);
               float local30_38_m47497ef8baac5fed = Math.max(local26_34_m47497ef8baac5fed, local28_36_m47497ef8baac5fed);
               local5_2_m47497ef8baac5fed = Math.min(local5_2_m47497ef8baac5fed, local23_31_m47497ef8baac5fed + 0.25F * local29_37_m47497ef8baac5fed);
               local6_3_m47497ef8baac5fed = Math.max(local6_3_m47497ef8baac5fed, local24_32_m47497ef8baac5fed + 0.25F * local30_38_m47497ef8baac5fed);
            }
         }

         return new CubicSpline.Multipoint<>(
            arg0_m47497ef8baac5fed,
            arg1_m47497ef8baac5fed,
            arg2_m47497ef8baac5fed,
            arg3_m47497ef8baac5fed,
            local5_2_m47497ef8baac5fed,
            local6_3_m47497ef8baac5fed
         );
      }

      private static int findIntervalStart(float[] arg0_m924c65f9f7fc0307, float arg1_m924c65f9f7fc0307) {
         return Mth.binarySearch(
               0, arg0_m924c65f9f7fc0307.length, arg2_mdb261239d2d44b20 -> arg1_m924c65f9f7fc0307 < arg0_m924c65f9f7fc0307[arg2_mdb261239d2d44b20]
            )
            - 1;
      }

      private static <C, I extends ToFloatFunction<C>> void validateSizes(
         float[] arg0_mfb914ccf97f03579, List<CubicSpline<C, I>> arg1_mfb914ccf97f03579, float[] arg2_mfb914ccf97f03579
      ) {
         if (arg0_mfb914ccf97f03579.length != arg1_mfb914ccf97f03579.size() || arg0_mfb914ccf97f03579.length != arg2_mfb914ccf97f03579.length) {
            throw new IllegalArgumentException(
               "All lengths must be equal, got: " + arg0_mfb914ccf97f03579.length + " " + arg1_mfb914ccf97f03579.size() + " " + arg2_mfb914ccf97f03579.length
            );
         }

         if (arg0_mfb914ccf97f03579.length == 0) {
            throw new IllegalArgumentException("Cannot create a multipoint spline with no points");
         }
      }

      private static float linearExtend(
         float arg0_m3fec5f0c183242e5, float[] arg1_m3fec5f0c183242e5, float arg2_m3fec5f0c183242e5, float[] arg3_m3fec5f0c183242e5, int arg4_m3fec5f0c183242e5
      ) {
         float local5_1_m3fec5f0c183242e5 = arg3_m3fec5f0c183242e5[arg4_m3fec5f0c183242e5];
         return local5_1_m3fec5f0c183242e5 == 0.0F
            ? arg2_m3fec5f0c183242e5
            : arg2_m3fec5f0c183242e5 + local5_1_m3fec5f0c183242e5 * (arg0_m3fec5f0c183242e5 - arg1_m3fec5f0c183242e5[arg4_m3fec5f0c183242e5]);
      }

      @Override
      public float apply(C arg0_ma5927de99cd6eb11) {
         float local2_1_ma5927de99cd6eb11 = this.coordinate.apply(arg0_ma5927de99cd6eb11);
         int local3_2_ma5927de99cd6eb11 = findIntervalStart(this.locations, local2_1_ma5927de99cd6eb11);
         int local4_3_ma5927de99cd6eb11 = this.locations.length - 1;
         if (local3_2_ma5927de99cd6eb11 < 0) {
            return linearExtend(local2_1_ma5927de99cd6eb11, this.locations, this.values.get(0).apply(arg0_ma5927de99cd6eb11), this.derivatives, 0);
         }

         if (local3_2_ma5927de99cd6eb11 == local4_3_ma5927de99cd6eb11) {
            return linearExtend(
               local2_1_ma5927de99cd6eb11,
               this.locations,
               this.values.get(local4_3_ma5927de99cd6eb11).apply(arg0_ma5927de99cd6eb11),
               this.derivatives,
               local4_3_ma5927de99cd6eb11
            );
         }

         float local5_6_ma5927de99cd6eb11 = this.locations[local3_2_ma5927de99cd6eb11];
         float local6_7_ma5927de99cd6eb11 = this.locations[local3_2_ma5927de99cd6eb11 + 1];
         float local7_8_ma5927de99cd6eb11 = (local2_1_ma5927de99cd6eb11 - local5_6_ma5927de99cd6eb11)
            / (local6_7_ma5927de99cd6eb11 - local5_6_ma5927de99cd6eb11);
         ToFloatFunction<C> local8_9_ma5927de99cd6eb11 = (ToFloatFunction<C>)this.values.get(local3_2_ma5927de99cd6eb11);
         ToFloatFunction<C> local9_10_ma5927de99cd6eb11 = (ToFloatFunction<C>)this.values.get(local3_2_ma5927de99cd6eb11 + 1);
         float local10_11_ma5927de99cd6eb11 = this.derivatives[local3_2_ma5927de99cd6eb11];
         float local11_12_ma5927de99cd6eb11 = this.derivatives[local3_2_ma5927de99cd6eb11 + 1];
         float local12_13_ma5927de99cd6eb11 = local8_9_ma5927de99cd6eb11.apply(arg0_ma5927de99cd6eb11);
         float local13_14_ma5927de99cd6eb11 = local9_10_ma5927de99cd6eb11.apply(arg0_ma5927de99cd6eb11);
         float local14_15_ma5927de99cd6eb11 = local10_11_ma5927de99cd6eb11 * (local6_7_ma5927de99cd6eb11 - local5_6_ma5927de99cd6eb11)
            - (local13_14_ma5927de99cd6eb11 - local12_13_ma5927de99cd6eb11);
         float local15_16_ma5927de99cd6eb11 = -local11_12_ma5927de99cd6eb11 * (local6_7_ma5927de99cd6eb11 - local5_6_ma5927de99cd6eb11)
            + (local13_14_ma5927de99cd6eb11 - local12_13_ma5927de99cd6eb11);
         return Mth.lerp(local7_8_ma5927de99cd6eb11, local12_13_ma5927de99cd6eb11, local13_14_ma5927de99cd6eb11)
            + local7_8_ma5927de99cd6eb11
               * (1.0F - local7_8_ma5927de99cd6eb11)
               * Mth.lerp(local7_8_ma5927de99cd6eb11, local14_15_ma5927de99cd6eb11, local15_16_ma5927de99cd6eb11);
      }

      @Override
      public CubicSpline<C, I> mapAll(CubicSpline.CoordinateVisitor<I> arg0_ma4eefb13b11aba6a) {
         return create(
            arg0_ma4eefb13b11aba6a.visit(this.coordinate),
            this.locations,
            this.values().stream().map(arg1_m7dfb9f5958c0832c -> arg1_m7dfb9f5958c0832c.mapAll(arg0_ma4eefb13b11aba6a)).toList(),
            this.derivatives
         );
      }
   }
}
