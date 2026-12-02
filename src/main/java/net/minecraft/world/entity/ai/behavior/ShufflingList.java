package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.RandomSource;

public class ShufflingList<U> implements Iterable<U> {
   protected final List<ShufflingList.WeightedEntry<U>> entries;
   private final RandomSource random = RandomSource.create();

   public ShufflingList() {
      this.entries = Lists.newArrayList();
   }

   @Override
   public Iterator<U> iterator() {
      return Iterators.transform(this.entries.iterator(), ShufflingList.WeightedEntry::getData);
   }

   public ShufflingList<U> add(U arg0_m38072ed14d873e26, int arg1_m38072ed14d873e26) {
      this.entries.add(new ShufflingList.WeightedEntry<>(arg0_m38072ed14d873e26, arg1_m38072ed14d873e26));
      return this;
   }

   public ShufflingList<U> shuffle() {
      this.entries.forEach(arg0_mde4ee35ab0771c6b -> arg0_mde4ee35ab0771c6b.setRandom(this.random.nextFloat()));
      this.entries.sort(Comparator.comparingDouble(ShufflingList.WeightedEntry::getRandWeight));
      return this;
   }

   public static <U> Codec<ShufflingList<U>> codec(Codec<U> arg0_mc75e822b7c88d93c) {
      return ShufflingList.WeightedEntry.codec(arg0_mc75e822b7c88d93c)
         .listOf()
         .xmap(ShufflingList::new, arg0_md4cd907cfa685913 -> arg0_md4cd907cfa685913.entries);
   }

   private ShufflingList(List<ShufflingList.WeightedEntry<U>> arg0_m6457fb0d4e403d5b) {
      this.entries = Lists.newArrayList(arg0_m6457fb0d4e403d5b);
   }

   public Stream<U> stream() {
      return this.entries.stream().map(ShufflingList.WeightedEntry::getData);
   }

   @Override
   public String toString() {
      return "ShufflingList[" + this.entries + "]";
   }

   public static class WeightedEntry<T> {
      final T data;
      final int weight;
      private double randWeight;

      public static <E> Codec<ShufflingList.WeightedEntry<E>> codec(final Codec<E> arg0_m3970e1601a64499e) {
         return new Codec<ShufflingList.WeightedEntry<E>>() {
            @Override
            public <T> DataResult<Pair<ShufflingList.WeightedEntry<E>, T>> decode(DynamicOps<T> var1, T var2) {
               com.mojang.serialization.Dynamic<T> var3 = new Dynamic<>(var1, var2);
               return var3.get("data")
                  .flatMap(arg0_m3970e1601a64499e::parse)
                  .map(var1x -> new ShufflingList.WeightedEntry<>(var1x, var3.get("weight").asInt(1)))
                  .map(var1x -> Pair.of((ShufflingList.WeightedEntry<E>)var1x, (T)var1.empty()));
            }

            public <T> DataResult<T> encode(ShufflingList.WeightedEntry<E> var1, DynamicOps<T> var2, T var3) {
               return (DataResult<T>)var2.mapBuilder()
                  .add("weight", var2.createInt(var1.weight))
                  .add("data", arg0_m3970e1601a64499e.encodeStart(var2, (E)var1.data))
                  .build(var3);
            }
         };
      }

      public int getWeight() {
         return this.weight;
      }

      WeightedEntry(T arg0_m54eca86203c2e90a, int arg1_m54eca86203c2e90a) {
         this.weight = arg1_m54eca86203c2e90a;
         this.data = arg0_m54eca86203c2e90a;
      }

      void setRandom(float arg0_m107df93b914e5bc1) {
         this.randWeight = -Math.pow(arg0_m107df93b914e5bc1, 1.0F / this.weight);
      }

      @Override
      public String toString() {
         return this.weight + ":" + this.data;
      }

      public T getData() {
         return this.data;
      }

      private double getRandWeight() {
         return this.randWeight;
      }
   }
}
