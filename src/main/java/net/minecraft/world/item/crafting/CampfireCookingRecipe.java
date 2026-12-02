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

public class CampfireCookingRecipe extends AbstractCookingRecipe {
   @Override
   protected Item furnaceIcon() {
      return Items.CAMPFIRE;
   }

   public CampfireCookingRecipe(
      String arg0_m1932465d12f9ea28,
      CookingBookCategory arg1_m1932465d12f9ea28,
      Ingredient arg2_m1932465d12f9ea28,
      ItemStack arg3_m1932465d12f9ea28,
      float arg4_m1932465d12f9ea28,
      int arg5_m1932465d12f9ea28
   ) {
      super(arg0_m1932465d12f9ea28, arg1_m1932465d12f9ea28, arg2_m1932465d12f9ea28, arg3_m1932465d12f9ea28, arg4_m1932465d12f9ea28, arg5_m1932465d12f9ea28);
   }

   @Override
   public RecipeBookCategory recipeBookCategory() {
      return RecipeBookCategories.CAMPFIRE;
   }

   @Override
   public RecipeType<net.minecraft.world.item.crafting.CampfireCookingRecipe> getType() {
      return RecipeType.CAMPFIRE_COOKING;
   }

   @Override
   public RecipeSerializer<net.minecraft.world.item.crafting.CampfireCookingRecipe> getSerializer() {
      return RecipeSerializer.CAMPFIRE_COOKING_RECIPE;
   }
}
