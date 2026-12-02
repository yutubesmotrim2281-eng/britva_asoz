package net.minecraft.util.random;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

public class SimpleWeightedRandomList<E> extends WeightedRandomList<WeightedEntry.Wrapper<E>> {
   public static <E> Codec<SimpleWeightedRandomList<E>> wrappedCodec(Codec<E> var0) {
      return ExtraCodecs.nonEmptyList(WeightedEntry.Wrapper.<E>codec(var0).listOf()).xmap(SimpleWeightedRandomList::new, WeightedRandomList::unwrap);
   }

   SimpleWeightedRandomList(List<? extends WeightedEntry.Wrapper<E>> var1) {
      super((List<? extends WeightedEntry.Wrapper<E>>)var1);
   }

   public static <E> SimpleWeightedRandomList<E> single(E var0) {
      return new SimpleWeightedRandomList<>(List.of(WeightedEntry.wrap((E)var0, 1)));
   }

   public static <E> SimpleWeightedRandomList<E> empty() {
      return new SimpleWeightedRandomList<>(List.of());
   }

   public Optional<E> getRandomValue(RandomSource var1) {
      return this.getRandom(var1).map(WeightedEntry.Wrapper::data);
   }

   public static <E> SimpleWeightedRandomList.Builder<E> builder() {
      return new SimpleWeightedRandomList.Builder<>();
   }

   public static <E> Codec<SimpleWeightedRandomList<E>> wrappedCodecAllowingEmpty(Codec<E> var0) {
      return WeightedEntry.Wrapper.<E>codec(var0).listOf().xmap(SimpleWeightedRandomList::new, WeightedRandomList::unwrap);
   }

   public static class Builder<E> {
      private final ImmutableList.Builder<WeightedEntry.Wrapper<E>> result = ImmutableList.builder();

      public SimpleWeightedRandomList.Builder<E> add(E arg0_mdacc39fb0d23a2fc) {
         return this.add(arg0_mdacc39fb0d23a2fc, 1);
      }

      public SimpleWeightedRandomList.Builder<E> add(E arg0_m9e33e7c22859eb8a, int arg1_m9e33e7c22859eb8a) {
         this.result.add(WeightedEntry.wrap(arg0_m9e33e7c22859eb8a, arg1_m9e33e7c22859eb8a));
         return this;
      }

      public SimpleWeightedRandomList<E> build() {
         return new SimpleWeightedRandomList<>(this.result.build());
      }
   }
}
