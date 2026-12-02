package net.minecraft.world.item.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class TippedArrowRecipe extends CustomRecipe {
   public TippedArrowRecipe(CraftingBookCategory arg0_m9f25e1a537285b71) {
      super(arg0_m9f25e1a537285b71);
   }

   public ItemStack assemble(CraftingInput arg0_m0d8057f6ecf95124, HolderLookup.Provider arg1_m0d8057f6ecf95124) {
      ItemStack local3_1_m0d8057f6ecf95124 = arg0_m0d8057f6ecf95124.getItem(1, 1);
      if (!local3_1_m0d8057f6ecf95124.is(Items.LINGERING_POTION)) {
         return ItemStack.EMPTY;
      }

      ItemStack local4_3_m0d8057f6ecf95124 = new ItemStack(Items.TIPPED_ARROW, 8);
      local4_3_m0d8057f6ecf95124.set(DataComponents.POTION_CONTENTS, local3_1_m0d8057f6ecf95124.get(DataComponents.POTION_CONTENTS));
      return local4_3_m0d8057f6ecf95124;
   }

   public boolean matches(CraftingInput arg0_m39a2e1d296351cf6, Level arg1_m39a2e1d296351cf6) {
      if (arg0_m39a2e1d296351cf6.width() == 3 && arg0_m39a2e1d296351cf6.height() == 3 && arg0_m39a2e1d296351cf6.ingredientCount() == 9) {
         for (int local3_1_m39a2e1d296351cf6 = 0; local3_1_m39a2e1d296351cf6 < arg0_m39a2e1d296351cf6.height(); local3_1_m39a2e1d296351cf6++) {
            for (int local4_2_m39a2e1d296351cf6 = 0; local4_2_m39a2e1d296351cf6 < arg0_m39a2e1d296351cf6.width(); local4_2_m39a2e1d296351cf6++) {
               ItemStack local5_3_m39a2e1d296351cf6 = arg0_m39a2e1d296351cf6.getItem(local4_2_m39a2e1d296351cf6, local3_1_m39a2e1d296351cf6);
               if (local5_3_m39a2e1d296351cf6.isEmpty()) {
                  return false;
               }

               if (local4_2_m39a2e1d296351cf6 == 1 && local3_1_m39a2e1d296351cf6 == 1) {
                  if (!local5_3_m39a2e1d296351cf6.is(Items.LINGERING_POTION)) {
                     return false;
                  }
               } else if (!local5_3_m39a2e1d296351cf6.is(Items.ARROW)) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public RecipeSerializer<net.minecraft.world.item.crafting.TippedArrowRecipe> getSerializer() {
      return RecipeSerializer.TIPPED_ARROW;
   }
}
