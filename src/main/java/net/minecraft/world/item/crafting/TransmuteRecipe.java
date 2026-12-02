package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

public class TransmuteRecipe implements CraftingRecipe {
   final String group;
   final CraftingBookCategory category;
   final Ingredient input;
   final Ingredient material;
   final Holder<Item> result;
   @Nullable
   private PlacementInfo placementInfo;

   public ItemStack assemble(CraftingInput arg0_m1b48bcfa719b03be, HolderLookup.Provider arg1_m1b48bcfa719b03be) {
      ItemStack local3_1_m1b48bcfa719b03be = ItemStack.EMPTY;

      for (int local4_2_m1b48bcfa719b03be = 0; local4_2_m1b48bcfa719b03be < arg0_m1b48bcfa719b03be.size(); local4_2_m1b48bcfa719b03be++) {
         ItemStack local5_3_m1b48bcfa719b03be = arg0_m1b48bcfa719b03be.getItem(local4_2_m1b48bcfa719b03be);
         if (!local5_3_m1b48bcfa719b03be.isEmpty()
            && this.input.test(local5_3_m1b48bcfa719b03be)
            && local5_3_m1b48bcfa719b03be.getItem() != this.result.value()) {
            local3_1_m1b48bcfa719b03be = local5_3_m1b48bcfa719b03be;
         }
      }

      return local3_1_m1b48bcfa719b03be.transmuteCopy(this.result.value(), 1);
   }

   @Override
   public CraftingBookCategory category() {
      return this.category;
   }

   public TransmuteRecipe(
      String arg0_m3f7db024c638e73b,
      CraftingBookCategory arg1_m3f7db024c638e73b,
      Ingredient arg2_m3f7db024c638e73b,
      Ingredient arg3_m3f7db024c638e73b,
      Holder<Item> arg4_m3f7db024c638e73b
   ) {
      this.group = arg0_m3f7db024c638e73b;
      this.category = arg1_m3f7db024c638e73b;
      this.input = arg2_m3f7db024c638e73b;
      this.material = arg3_m3f7db024c638e73b;
      this.result = arg4_m3f7db024c638e73b;
   }

   @Override
   public RecipeSerializer<TransmuteRecipe> getSerializer() {
      return RecipeSerializer.TRANSMUTE;
   }

   @Override
   public List<RecipeDisplay> display() {
      return List.of(
         new ShapelessCraftingRecipeDisplay(
            List.of(this.input.display(), this.material.display()),
            new SlotDisplay.ItemSlotDisplay(this.result),
            new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
         )
      );
   }

   @Override
   public PlacementInfo placementInfo() {
      if (this.placementInfo == null) {
         this.placementInfo = PlacementInfo.create(List.of(this.input, this.material));
      }

      return this.placementInfo;
   }

   public boolean matches(CraftingInput arg0_m69731ee648a82bb9, Level arg1_m69731ee648a82bb9) {
      if (arg0_m69731ee648a82bb9.ingredientCount() != 2) {
         return false;
      }

      boolean local3_2_m69731ee648a82bb9 = false;
      boolean local4_3_m69731ee648a82bb9 = false;

      for (int local5_4_m69731ee648a82bb9 = 0; local5_4_m69731ee648a82bb9 < arg0_m69731ee648a82bb9.size(); local5_4_m69731ee648a82bb9++) {
         ItemStack local6_5_m69731ee648a82bb9 = arg0_m69731ee648a82bb9.getItem(local5_4_m69731ee648a82bb9);
         if (!local6_5_m69731ee648a82bb9.isEmpty()) {
            if (!local3_2_m69731ee648a82bb9 && this.input.test(local6_5_m69731ee648a82bb9) && local6_5_m69731ee648a82bb9.getItem() != this.result.value()) {
               local3_2_m69731ee648a82bb9 = true;
            } else {
               if (local4_3_m69731ee648a82bb9 || !this.material.test(local6_5_m69731ee648a82bb9)) {
                  return false;
               }

               local4_3_m69731ee648a82bb9 = true;
            }
         }
      }

      return local3_2_m69731ee648a82bb9 && local4_3_m69731ee648a82bb9;
   }

   @Override
   public String group() {
      return this.group;
   }

   public static class Serializer implements RecipeSerializer<TransmuteRecipe> {
      private static final MapCodec<TransmuteRecipe> CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               Codec.STRING.optionalFieldOf("group", "").forGetter(var0x -> var0x.group),
               CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(var0x -> var0x.category),
               Ingredient.CODEC.fieldOf("input").forGetter(var0x -> var0x.input),
               Ingredient.CODEC.fieldOf("material").forGetter(var0x -> var0x.material),
               Item.CODEC.fieldOf("result").forGetter(var0x -> var0x.result)
            )
            .apply(var0, TransmuteRecipe::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, TransmuteRecipe> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8,
         var0 -> var0.group,
         CraftingBookCategory.STREAM_CODEC,
         var0 -> var0.category,
         Ingredient.CONTENTS_STREAM_CODEC,
         var0 -> var0.input,
         Ingredient.CONTENTS_STREAM_CODEC,
         var0 -> var0.material,
         ByteBufCodecs.holderRegistry(Registries.ITEM),
         var0 -> var0.result,
         TransmuteRecipe::new
      );

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, TransmuteRecipe> streamCodec() {
         return STREAM_CODEC;
      }

      @Override
      public MapCodec<TransmuteRecipe> codec() {
         return CODEC;
      }
   }
}
