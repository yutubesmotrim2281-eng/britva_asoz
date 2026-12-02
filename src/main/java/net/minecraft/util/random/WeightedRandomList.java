package net.minecraft.util.random;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;

public class WeightedRandomList<E extends WeightedEntry> {
   private final int totalWeight;
   private final ImmutableList<E> items;

   @SafeVarargs
   public static <E extends WeightedEntry> WeightedRandomList<E> create(E... arg0_m5f25d7b59bb840f5) {
      return new WeightedRandomList<>(ImmutableList.copyOf(arg0_m5f25d7b59bb840f5));
   }

   @Override
   public boolean equals(@Nullable Object arg0_m62c2d937f4bac110) {
      if (this == arg0_m62c2d937f4bac110) {
         return true;
      } else if (arg0_m62c2d937f4bac110 != null && this.getClass() == arg0_m62c2d937f4bac110.getClass()) {
         WeightedRandomList<?> local2_2_m62c2d937f4bac110 = (WeightedRandomList<?>)arg0_m62c2d937f4bac110;
         return this.totalWeight == local2_2_m62c2d937f4bac110.totalWeight && Objects.equals(this.items, local2_2_m62c2d937f4bac110.items);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.totalWeight, this.items);
   }

   public boolean isEmpty() {
      return this.items.isEmpty();
   }

   public static <E extends WeightedEntry> Codec<WeightedRandomList<E>> codec(Codec<E> arg0_m0c13df129f429d31) {
      return arg0_m0c13df129f429d31.listOf().xmap(WeightedRandomList::create, WeightedRandomList::unwrap);
   }

   public Optional<E> getRandom(RandomSource arg0_mb31d67f91c4b8e0c) {
      if (this.totalWeight == 0) {
         return Optional.empty();
      }

      int local2_2_mb31d67f91c4b8e0c = arg0_mb31d67f91c4b8e0c.nextInt(this.totalWeight);
      return WeightedRandom.getWeightedItem(this.items, local2_2_mb31d67f91c4b8e0c);
   }

   public static <E extends WeightedEntry> WeightedRandomList<E> create(List<E> arg0_m1c79e53681b9ceec) {
      return new WeightedRandomList<>(arg0_m1c79e53681b9ceec);
   }

   WeightedRandomList(List<? extends E> arg0_m3106c7e24278c7a4) {
      this.items = ImmutableList.copyOf(arg0_m3106c7e24278c7a4);
      this.totalWeight = WeightedRandom.getTotalWeight(arg0_m3106c7e24278c7a4);
   }

   public static <E extends WeightedEntry> WeightedRandomList<E> create() {
      return new WeightedRandomList<>(ImmutableList.of());
   }

   public List<E> unwrap() {
      return this.items;
   }
}
