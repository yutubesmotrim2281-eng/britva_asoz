package net.minecraft.world.item.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface CraftingRecipe extends Recipe<CraftingInput> {
   default NonNullList<ItemStack> getRemainingItems(CraftingInput arg0_ma9052e7062fa3d12) {
      return defaultCraftingReminder(arg0_ma9052e7062fa3d12);
   }

   CraftingBookCategory category();

   @Override
   RecipeSerializer<? extends CraftingRecipe> getSerializer();

   @Override
   default RecipeBookCategory recipeBookCategory() {
      return switch (this.category()) {
         case BUILDING -> RecipeBookCategories.CRAFTING_BUILDING_BLOCKS;
         case EQUIPMENT -> RecipeBookCategories.CRAFTING_EQUIPMENT;
         case REDSTONE -> RecipeBookCategories.CRAFTING_REDSTONE;
         case MISC -> RecipeBookCategories.CRAFTING_MISC;
      };
   }

   static NonNullList<ItemStack> defaultCraftingReminder(CraftingInput arg0_mdbeee71771c7d8e8) {
      NonNullList<ItemStack> local1_1_mdbeee71771c7d8e8 = NonNullList.withSize(arg0_mdbeee71771c7d8e8.size(), ItemStack.EMPTY);

      for (int local2_2_mdbeee71771c7d8e8 = 0; local2_2_mdbeee71771c7d8e8 < local1_1_mdbeee71771c7d8e8.size(); local2_2_mdbeee71771c7d8e8++) {
         Item local3_3_mdbeee71771c7d8e8 = arg0_mdbeee71771c7d8e8.getItem(local2_2_mdbeee71771c7d8e8).getItem();
         local1_1_mdbeee71771c7d8e8.set(local2_2_mdbeee71771c7d8e8, local3_3_mdbeee71771c7d8e8.getCraftingRemainder());
      }

      return local1_1_mdbeee71771c7d8e8;
   }

   @Override
   default RecipeType<CraftingRecipe> getType() {
      return RecipeType.CRAFTING;
   }
}
