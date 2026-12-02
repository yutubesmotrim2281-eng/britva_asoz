package net.minecraft.util.random;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;

public interface WeightedEntry {
   static <T> WeightedEntry.Wrapper<T> wrap(T arg0_m5535c52d0a78172d, int arg1_m5535c52d0a78172d) {
      return new WeightedEntry.Wrapper<>(arg0_m5535c52d0a78172d, Weight.of(arg1_m5535c52d0a78172d));
   }

   Weight getWeight();

   class IntrusiveBase implements WeightedEntry {
      private final Weight weight;

      public IntrusiveBase(int arg0_m18cf773a273bb63d) {
         this.weight = Weight.of(arg0_m18cf773a273bb63d);
      }

      public IntrusiveBase(Weight arg0_m71b98c6ffd237205) {
         this.weight = arg0_m71b98c6ffd237205;
      }

      @Override
      public Weight getWeight() {
         return this.weight;
      }
   }

   record Wrapper<T>(T data, Weight weight) implements WeightedEntry {
      public static <E> Codec<WeightedEntry.Wrapper<E>> codec(Codec<E> var0) {
         return RecordCodecBuilder.create(
            var1 -> var1.group(
                  var0.fieldOf("data").forGetter(WeightedEntry.Wrapper::data), Weight.CODEC.fieldOf("weight").forGetter(WeightedEntry.Wrapper::weight)
               )
               .apply(var1, (BiFunction<E, Weight, WeightedEntry.Wrapper<E>>)(WeightedEntry.Wrapper::new))
         );
      }

      @Override
      public Weight getWeight() {
         return this.weight;
      }
   }
}
