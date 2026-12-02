package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;

public interface RecipeInput {
   ItemStack getItem(int var1);

   int size();

   default boolean isEmpty() {
      for (int local1_1_mdbfdbe1ed67814b9 = 0; local1_1_mdbfdbe1ed67814b9 < this.size(); local1_1_mdbfdbe1ed67814b9++) {
         if (!this.getItem(local1_1_mdbfdbe1ed67814b9).isEmpty()) {
            return false;
         }
      }

      return true;
   }
}
