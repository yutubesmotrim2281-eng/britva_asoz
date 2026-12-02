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

public class SmeltingRecipe extends AbstractCookingRecipe {
   @Override
   public RecipeBookCategory recipeBookCategory() {
      return switch (this.category()) {
         case BLOCKS -> RecipeBookCategories.FURNACE_BLOCKS;
         case FOOD -> RecipeBookCategories.FURNACE_FOOD;
         case MISC -> RecipeBookCategories.FURNACE_MISC;
      };
   }

   @Override
   protected Item furnaceIcon() {
      return Items.FURNACE;
   }

   @Override
   public RecipeType<net.minecraft.world.item.crafting.SmeltingRecipe> getType() {
      return RecipeType.SMELTING;
   }

   @Override
   public RecipeSerializer<net.minecraft.world.item.crafting.SmeltingRecipe> getSerializer() {
      return RecipeSerializer.SMELTING_RECIPE;
   }

   public SmeltingRecipe(
      String arg0_mcf397dcc30d6c45a,
      CookingBookCategory arg1_mcf397dcc30d6c45a,
      Ingredient arg2_mcf397dcc30d6c45a,
      ItemStack arg3_mcf397dcc30d6c45a,
      float arg4_mcf397dcc30d6c45a,
      int arg5_mcf397dcc30d6c45a
   ) {
      super(arg0_mcf397dcc30d6c45a, arg1_mcf397dcc30d6c45a, arg2_mcf397dcc30d6c45a, arg3_mcf397dcc30d6c45a, arg4_mcf397dcc30d6c45a, arg5_mcf397dcc30d6c45a);
   }
}
