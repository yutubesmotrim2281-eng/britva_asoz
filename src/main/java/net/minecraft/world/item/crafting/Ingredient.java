package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;

public final class Ingredient implements StackedContents.IngredientInfo<Holder<Item>>, Predicate<ItemStack> {
   public static final StreamCodec<RegistryFriendlyByteBuf, Ingredient> CONTENTS_STREAM_CODEC = ByteBufCodecs.holderSet(Registries.ITEM)
      .map(Ingredient::new, var0 -> var0.values);
   public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> OPTIONAL_CONTENTS_STREAM_CODEC = ByteBufCodecs.holderSet(Registries.ITEM)
      .map(
         var0 -> var0.size() == 0 ? Optional.empty() : Optional.of(new Ingredient((HolderSet<Item>)var0)),
         var0 -> var0.<HolderSet<Item>>map(var0x -> var0x.values).orElse(HolderSet.direct())
      );
   public static final Codec<HolderSet<Item>> NON_AIR_HOLDER_SET_CODEC = HolderSetCodec.create(Registries.ITEM, Item.CODEC, false);
   public static final Codec<Ingredient> CODEC = ExtraCodecs.nonEmptyHolderSet(NON_AIR_HOLDER_SET_CODEC).xmap(Ingredient::new, var0 -> var0.values);
   private final HolderSet<Item> values;

   public static Ingredient of(ItemLike... var0) {
      return of(Arrays.stream(var0));
   }

   public static Ingredient of(HolderSet<Item> var0) {
      return new Ingredient(var0);
   }

   public SlotDisplay display() {
      return (SlotDisplay)this.values
         .unwrap()
         .map(SlotDisplay.TagSlotDisplay::new, var0 -> new SlotDisplay.Composite(var0.stream().map(Ingredient::displayForSingleItem).toList()));
   }

   public boolean acceptsItem(Holder<Item> var1) {
      return this.values.contains(var1);
   }

   @Deprecated
   public Stream<Holder<Item>> items() {
      return this.values.stream();
   }

   public boolean test(ItemStack var1) {
      return var1.is(this.values);
   }

   public static Ingredient of(ItemLike var0) {
      return new Ingredient(HolderSet.direct(var0.asItem().builtInRegistryHolder()));
   }

   public static SlotDisplay optionalIngredientToDisplay(Optional<Ingredient> var0) {
      return var0.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE);
   }

   private static SlotDisplay displayForSingleItem(Holder<Item> var0) {
      SlotDisplay.ItemSlotDisplay var1 = new SlotDisplay.ItemSlotDisplay((Holder<Item>)var0);
      ItemStack var2 = var0.value().getCraftingRemainder();
      if (!var2.isEmpty()) {
         SlotDisplay.ItemStackSlotDisplay var3 = new SlotDisplay.ItemStackSlotDisplay(var2);
         return new SlotDisplay.WithRemainder(var1, var3);
      } else {
         return var1;
      }
   }

   public static boolean testOptionalIngredient(Optional<Ingredient> var0, ItemStack var1) {
      return var0.<Boolean>map(var1x -> var1x.test(var1)).orElseGet(var1::isEmpty);
   }

   public static Ingredient of(Stream<? extends ItemLike> var0) {
      return new Ingredient(HolderSet.direct(var0.map(var0x -> var0x.asItem().builtInRegistryHolder()).toList()));
   }

   private Ingredient(HolderSet<Item> var1) {
      var1.unwrap().ifRight(var0 -> {
         if (var0.isEmpty()) {
            throw new UnsupportedOperationException("Ingredients can't be empty");
         }

         if (var0.contains(Items.AIR.builtInRegistryHolder())) {
            throw new UnsupportedOperationException("Ingredient can't contain air");
         }
      });
      this.values = (HolderSet<Item>)var1;
   }

   @Override
   public boolean equals(Object var1) {
      return var1 instanceof Ingredient var2 ? Objects.equals(this.values, var2.values) : false;
   }

   public boolean isEmpty() {
      return this.values.size() == 0;
   }
}
