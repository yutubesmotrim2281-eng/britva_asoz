package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;

public record SmithingRecipeInput(ItemStack template, ItemStack base, ItemStack addition) implements RecipeInput {
   @Override
   public boolean isEmpty() {
      return this.template.isEmpty() && this.base.isEmpty() && this.addition.isEmpty();
   }

   @Override
   public ItemStack getItem(int arg0_ma00bdb7aa72a6cc3) {
      return switch (arg0_ma00bdb7aa72a6cc3) {
         case 0 -> this.template;
         case 1 -> this.base;
         case 2 -> this.addition;
         default -> throw new IllegalArgumentException("Recipe does not contain slot " + arg0_ma00bdb7aa72a6cc3);
      };
   }

   @Override
   public int size() {
      return 3;
   }
}
