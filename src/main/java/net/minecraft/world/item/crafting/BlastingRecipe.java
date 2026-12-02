package net.minecraft.world.item.crafting;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class BlastingRecipe extends AbstractCookingRecipe {
   @Override
   protected Item furnaceIcon() {
      return Items.BLAST_FURNACE;
   }

   @Override
   public RecipeBookCategory recipeBookCategory() {
      return switch (this.category()) {
         case BLOCKS -> RecipeBookCategories.BLAST_FURNACE_BLOCKS;
         case FOOD, MISC -> RecipeBookCategories.BLAST_FURNACE_MISC;
      };
   }

   @Override
   public RecipeType<net.minecraft.world.item.crafting.BlastingRecipe> getType() {
      return RecipeType.BLASTING;
   }

   @Override
   public RecipeSerializer<net.minecraft.world.item.crafting.BlastingRecipe> getSerializer() {
      return RecipeSerializer.BLASTING_RECIPE;
   }

   public BlastingRecipe(
      String arg0_m32b8b6e11ed8843b,
      CookingBookCategory arg1_m32b8b6e11ed8843b,
      Ingredient arg2_m32b8b6e11ed8843b,
      ItemStack arg3_m32b8b6e11ed8843b,
      float arg4_m32b8b6e11ed8843b,
      int arg5_m32b8b6e11ed8843b
   ) {
      super(arg0_m32b8b6e11ed8843b, arg1_m32b8b6e11ed8843b, arg2_m32b8b6e11ed8843b, arg3_m32b8b6e11ed8843b, arg4_m32b8b6e11ed8843b, arg5_m32b8b6e11ed8843b);
   }
}
