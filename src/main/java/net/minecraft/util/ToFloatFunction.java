package net.minecraft.util;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import java.util.function.Function;

public interface ToFloatFunction<C> {
   ToFloatFunction<Float> IDENTITY = createUnlimited(arg0_m260333744e08cb0a -> arg0_m260333744e08cb0a);

   float apply(C var1);

   float minValue();

   float maxValue();

   static ToFloatFunction<Float> createUnlimited(final Float2FloatFunction arg0_m6bc440f5dfc51fa8) {
      return new ToFloatFunction<Float>() {
         public float apply(Float var1) {
            return arg0_m6bc440f5dfc51fa8.apply(var1);
         }

         @Override
         public float maxValue() {
            return Float.POSITIVE_INFINITY;
         }

         @Override
         public float minValue() {
            return Float.NEGATIVE_INFINITY;
         }
      };
   }

   default <C2> ToFloatFunction<C2> comap(final Function<C2, C> arg0_m968ba3874a7ef651) {
      final ToFloatFunction<C> local2_1_m968ba3874a7ef651 = this;
      return new ToFloatFunction<C2>() {
         @Override
         public float minValue() {
            return local2_1_m968ba3874a7ef651.minValue();
         }

         @Override
         public float maxValue() {
            return local2_1_m968ba3874a7ef651.maxValue();
         }

         @Override
         public float apply(C2 var1) {
            return local2_1_m968ba3874a7ef651.apply(arg0_m968ba3874a7ef651.apply((C2)var1));
         }
      };
   }
}
