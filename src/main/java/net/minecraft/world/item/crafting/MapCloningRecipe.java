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

public class MapCloningRecipe extends CustomRecipe {
   @Override
   public RecipeSerializer<net.minecraft.world.item.crafting.MapCloningRecipe> getSerializer() {
      return RecipeSerializer.MAP_CLONING;
   }

   public MapCloningRecipe(CraftingBookCategory arg0_m5ab60a39719c3136) {
      super(arg0_m5ab60a39719c3136);
   }

   public boolean matches(CraftingInput arg0_m2e195f09e2561cca, Level arg1_m2e195f09e2561cca) {
      if (arg0_m2e195f09e2561cca.ingredientCount() < 2) {
         return false;
      }

      boolean local3_2_m2e195f09e2561cca = false;
      boolean local4_3_m2e195f09e2561cca = false;

      for (int local5_4_m2e195f09e2561cca = 0; local5_4_m2e195f09e2561cca < arg0_m2e195f09e2561cca.size(); local5_4_m2e195f09e2561cca++) {
         ItemStack local6_5_m2e195f09e2561cca = arg0_m2e195f09e2561cca.getItem(local5_4_m2e195f09e2561cca);
         if (!local6_5_m2e195f09e2561cca.isEmpty()) {
            if (local6_5_m2e195f09e2561cca.has(DataComponents.MAP_ID)) {
               if (local4_3_m2e195f09e2561cca) {
                  return false;
               }

               local4_3_m2e195f09e2561cca = true;
            } else {
               if (!local6_5_m2e195f09e2561cca.is(Items.MAP)) {
                  return false;
               }

               local3_2_m2e195f09e2561cca = true;
            }
         }
      }

      return local4_3_m2e195f09e2561cca && local3_2_m2e195f09e2561cca;
   }

   public ItemStack assemble(CraftingInput arg0_m15c0e8c9073f6b98, HolderLookup.Provider arg1_m15c0e8c9073f6b98) {
      int local3_1_m15c0e8c9073f6b98 = 0;
      ItemStack local4_2_m15c0e8c9073f6b98 = ItemStack.EMPTY;

      for (int local5_3_m15c0e8c9073f6b98 = 0; local5_3_m15c0e8c9073f6b98 < arg0_m15c0e8c9073f6b98.size(); local5_3_m15c0e8c9073f6b98++) {
         ItemStack local6_4_m15c0e8c9073f6b98 = arg0_m15c0e8c9073f6b98.getItem(local5_3_m15c0e8c9073f6b98);
         if (!local6_4_m15c0e8c9073f6b98.isEmpty()) {
            if (local6_4_m15c0e8c9073f6b98.has(DataComponents.MAP_ID)) {
               if (!local4_2_m15c0e8c9073f6b98.isEmpty()) {
                  return ItemStack.EMPTY;
               }

               local4_2_m15c0e8c9073f6b98 = local6_4_m15c0e8c9073f6b98;
            } else {
               if (!local6_4_m15c0e8c9073f6b98.is(Items.MAP)) {
                  return ItemStack.EMPTY;
               }

               local3_1_m15c0e8c9073f6b98++;
            }
         }
      }

      return !local4_2_m15c0e8c9073f6b98.isEmpty() && local3_1_m15c0e8c9073f6b98 >= 1
         ? local4_2_m15c0e8c9073f6b98.copyWithCount(local3_1_m15c0e8c9073f6b98 + 1)
         : ItemStack.EMPTY;
   }
}
