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

public class SmokingRecipe extends AbstractCookingRecipe {
   @Override
   public RecipeSerializer<net.minecraft.world.item.crafting.SmokingRecipe> getSerializer() {
      return RecipeSerializer.SMOKING_RECIPE;
   }

   @Override
   public RecipeBookCategory recipeBookCategory() {
      return RecipeBookCategories.SMOKER_FOOD;
   }

   @Override
   protected Item furnaceIcon() {
      return Items.SMOKER;
   }

   @Override
   public RecipeType<net.minecraft.world.item.crafting.SmokingRecipe> getType() {
      return RecipeType.SMOKING;
   }

   public SmokingRecipe(
      String arg0_m7038d7450fff9f57,
      CookingBookCategory arg1_m7038d7450fff9f57,
      Ingredient arg2_m7038d7450fff9f57,
      ItemStack arg3_m7038d7450fff9f57,
      float arg4_m7038d7450fff9f57,
      int arg5_m7038d7450fff9f57
   ) {
      super(arg0_m7038d7450fff9f57, arg1_m7038d7450fff9f57, arg2_m7038d7450fff9f57, arg3_m7038d7450fff9f57, arg4_m7038d7450fff9f57, arg5_m7038d7450fff9f57);
   }
}
