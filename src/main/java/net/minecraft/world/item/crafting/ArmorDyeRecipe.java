package net.minecraft.world.item.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ArmorDyeRecipe extends CustomRecipe {
   public boolean matches(CraftingInput arg0_m6ee24a250de73bfb, Level arg1_m6ee24a250de73bfb) {
      if (arg0_m6ee24a250de73bfb.ingredientCount() < 2) {
         return false;
      }

      boolean local3_2_m6ee24a250de73bfb = false;
      boolean local4_3_m6ee24a250de73bfb = false;

      for (int local5_4_m6ee24a250de73bfb = 0; local5_4_m6ee24a250de73bfb < arg0_m6ee24a250de73bfb.size(); local5_4_m6ee24a250de73bfb++) {
         ItemStack local6_5_m6ee24a250de73bfb = arg0_m6ee24a250de73bfb.getItem(local5_4_m6ee24a250de73bfb);
         if (!local6_5_m6ee24a250de73bfb.isEmpty()) {
            if (local6_5_m6ee24a250de73bfb.is(ItemTags.DYEABLE)) {
               if (local3_2_m6ee24a250de73bfb) {
                  return false;
               }

               local3_2_m6ee24a250de73bfb = true;
            } else {
               if (!(local6_5_m6ee24a250de73bfb.getItem() instanceof DyeItem)) {
                  return false;
               }

               local4_3_m6ee24a250de73bfb = true;
            }
         }
      }

      return local4_3_m6ee24a250de73bfb && local3_2_m6ee24a250de73bfb;
   }

   @Override
   public RecipeSerializer<net.minecraft.world.item.crafting.ArmorDyeRecipe> getSerializer() {
      return RecipeSerializer.ARMOR_DYE;
   }

   public ItemStack assemble(CraftingInput arg0_mdfadffb9c370165a, HolderLookup.Provider arg1_mdfadffb9c370165a) {
      List<DyeItem> local3_1_mdfadffb9c370165a = new ArrayList<>();
      ItemStack local4_2_mdfadffb9c370165a = ItemStack.EMPTY;

      for (int local5_3_mdfadffb9c370165a = 0; local5_3_mdfadffb9c370165a < arg0_mdfadffb9c370165a.size(); local5_3_mdfadffb9c370165a++) {
         ItemStack local6_4_mdfadffb9c370165a = arg0_mdfadffb9c370165a.getItem(local5_3_mdfadffb9c370165a);
         if (!local6_4_mdfadffb9c370165a.isEmpty()) {
            if (local6_4_mdfadffb9c370165a.is(ItemTags.DYEABLE)) {
               if (!local4_2_mdfadffb9c370165a.isEmpty()) {
                  return ItemStack.EMPTY;
               }

               local4_2_mdfadffb9c370165a = local6_4_mdfadffb9c370165a.copy();
            } else {
               if (!(local6_4_mdfadffb9c370165a.getItem() instanceof DyeItem local7_7_mdfadffb9c370165a)) {
                  return ItemStack.EMPTY;
               }

               local3_1_mdfadffb9c370165a.add(local7_7_mdfadffb9c370165a);
            }
         }
      }

      return !local4_2_mdfadffb9c370165a.isEmpty() && !local3_1_mdfadffb9c370165a.isEmpty()
         ? DyedItemColor.applyDyes(local4_2_mdfadffb9c370165a, local3_1_mdfadffb9c370165a)
         : ItemStack.EMPTY;
   }

   public ArmorDyeRecipe(CraftingBookCategory arg0_maef5ee775217d21f) {
      super(arg0_maef5ee775217d21f);
   }
}
