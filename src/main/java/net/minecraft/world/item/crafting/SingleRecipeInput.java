package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;

public record SingleRecipeInput(ItemStack item) implements RecipeInput {
   @Override
   public ItemStack getItem(int arg0_m03ee1074daa9bcef) {
      if (arg0_m03ee1074daa9bcef != 0) {
         throw new IllegalArgumentException("No item for index " + arg0_m03ee1074daa9bcef);
      } else {
         return this.item;
      }
   }

   @Override
   public int size() {
      return 1;
   }
}
