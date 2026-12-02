package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public record ItemPredicate(
   Optional<HolderSet<Item>> items, MinMaxBounds.Ints count, DataComponentPredicate components, Map<ItemSubPredicate.Type<?>, ItemSubPredicate> subPredicates
) implements Predicate<ItemStack> {
   public static final Codec<ItemPredicate> CODEC = RecordCodecBuilder.create(
      var0 -> var0.group(
            RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("items").forGetter(ItemPredicate::items),
            MinMaxBounds.Ints.CODEC.optionalFieldOf("count", MinMaxBounds.Ints.ANY).forGetter(ItemPredicate::count),
            DataComponentPredicate.CODEC.optionalFieldOf("components", DataComponentPredicate.EMPTY).forGetter(ItemPredicate::components),
            ItemSubPredicate.CODEC.optionalFieldOf("predicates", Map.of()).forGetter(ItemPredicate::subPredicates)
         )
         .apply(var0, ItemPredicate::new)
   );

   public boolean test(ItemStack var1) {
      if (this.items.isPresent() && !var1.is(this.items.get())) {
         return false;
      }

      if (!this.count.matches(var1.getCount())) {
         return false;
      }

      if (!this.components.test(var1)) {
         return false;
      }

      for (ItemSubPredicate var3 : this.subPredicates.values()) {
         if (!var3.matches(var1)) {
            return false;
         }
      }

      return true;
   }

   public static class Builder {
      private Optional<HolderSet<Item>> items = Optional.empty();
      private MinMaxBounds.Ints count = MinMaxBounds.Ints.ANY;
      private DataComponentPredicate components = DataComponentPredicate.EMPTY;
      private final ImmutableMap.Builder<ItemSubPredicate.Type<?>, ItemSubPredicate> subPredicates = ImmutableMap.builder();

      public static ItemPredicate.Builder item() {
         return new ItemPredicate.Builder();
      }

      private Builder() {
      }

      public ItemPredicate.Builder of(HolderGetter<Item> var1, TagKey<Item> var2) {
         this.items = Optional.of(var1.getOrThrow(var2));
         return this;
      }

      public ItemPredicate build() {
         return new ItemPredicate(this.items, this.count, this.components, this.subPredicates.build());
      }

      public ItemPredicate.Builder hasComponents(DataComponentPredicate var1) {
         this.components = var1;
         return this;
      }

      public ItemPredicate.Builder of(HolderGetter<Item> var1, ItemLike... var2) {
         this.items = Optional.of(HolderSet.direct(var0 -> var0.asItem().builtInRegistryHolder(), var2));
         return this;
      }

      public <T extends ItemSubPredicate> ItemPredicate.Builder withSubPredicate(ItemSubPredicate.Type<T> var1, T var2) {
         this.subPredicates.put(var1, var2);
         return this;
      }

      public ItemPredicate.Builder withCount(MinMaxBounds.Ints var1) {
         this.count = var1;
         return this;
      }
   }
}
