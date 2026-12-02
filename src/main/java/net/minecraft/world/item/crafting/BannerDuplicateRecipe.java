package net.minecraft.world.item.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

public class BannerDuplicateRecipe extends CustomRecipe {
   @Override
   public NonNullList<ItemStack> getRemainingItems(CraftingInput arg0_m480e3f9ab676423c) {
      NonNullList<ItemStack> local2_1_m480e3f9ab676423c = NonNullList.withSize(arg0_m480e3f9ab676423c.size(), ItemStack.EMPTY);

      for (int local3_2_m480e3f9ab676423c = 0; local3_2_m480e3f9ab676423c < local2_1_m480e3f9ab676423c.size(); local3_2_m480e3f9ab676423c++) {
         ItemStack local4_3_m480e3f9ab676423c = arg0_m480e3f9ab676423c.getItem(local3_2_m480e3f9ab676423c);
         if (!local4_3_m480e3f9ab676423c.isEmpty()) {
            ItemStack local5_4_m480e3f9ab676423c = local4_3_m480e3f9ab676423c.getItem().getCraftingRemainder();
            if (!local5_4_m480e3f9ab676423c.isEmpty()) {
               local2_1_m480e3f9ab676423c.set(local3_2_m480e3f9ab676423c, local5_4_m480e3f9ab676423c);
            } else if (!local4_3_m480e3f9ab676423c.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().isEmpty()) {
               local2_1_m480e3f9ab676423c.set(local3_2_m480e3f9ab676423c, local4_3_m480e3f9ab676423c.copyWithCount(1));
            }
         }
      }

      return local2_1_m480e3f9ab676423c;
   }

   public boolean matches(CraftingInput arg0_m83ece76f82856d9d, Level arg1_m83ece76f82856d9d) {
      if (arg0_m83ece76f82856d9d.ingredientCount() != 2) {
         return false;
      }

      DyeColor local3_2_m83ece76f82856d9d = null;
      boolean local4_3_m83ece76f82856d9d = false;
      boolean local5_4_m83ece76f82856d9d = false;

      for (int local6_5_m83ece76f82856d9d = 0; local6_5_m83ece76f82856d9d < arg0_m83ece76f82856d9d.size(); local6_5_m83ece76f82856d9d++) {
         ItemStack local7_6_m83ece76f82856d9d = arg0_m83ece76f82856d9d.getItem(local6_5_m83ece76f82856d9d);
         if (!local7_6_m83ece76f82856d9d.isEmpty()) {
            if (!(local7_6_m83ece76f82856d9d.getItem() instanceof BannerItem local9_9_m83ece76f82856d9d)) {
               return false;
            }

            if (local3_2_m83ece76f82856d9d == null) {
               local3_2_m83ece76f82856d9d = local9_9_m83ece76f82856d9d.getColor();
            } else if (local3_2_m83ece76f82856d9d != local9_9_m83ece76f82856d9d.getColor()) {
               return false;
            }

            int local10_12_m83ece76f82856d9d = local7_6_m83ece76f82856d9d.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
               .layers()
               .size();
            if (local10_12_m83ece76f82856d9d > 6) {
               return false;
            }

            if (local10_12_m83ece76f82856d9d > 0) {
               if (local5_4_m83ece76f82856d9d) {
                  return false;
               }

               local5_4_m83ece76f82856d9d = true;
            } else {
               if (local4_3_m83ece76f82856d9d) {
                  return false;
               }

               local4_3_m83ece76f82856d9d = true;
            }
         }
      }

      return local5_4_m83ece76f82856d9d && local4_3_m83ece76f82856d9d;
   }

   public BannerDuplicateRecipe(CraftingBookCategory arg0_m76f1e32c6094631b) {
      super(arg0_m76f1e32c6094631b);
   }

   public ItemStack assemble(CraftingInput arg0_m0af9f3a46852f664, HolderLookup.Provider arg1_m0af9f3a46852f664) {
      for (int local3_1_m0af9f3a46852f664 = 0; local3_1_m0af9f3a46852f664 < arg0_m0af9f3a46852f664.size(); local3_1_m0af9f3a46852f664++) {
         ItemStack local4_2_m0af9f3a46852f664 = arg0_m0af9f3a46852f664.getItem(local3_1_m0af9f3a46852f664);
         if (!local4_2_m0af9f3a46852f664.isEmpty()) {
            int local5_3_m0af9f3a46852f664 = local4_2_m0af9f3a46852f664.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().size();
            if (local5_3_m0af9f3a46852f664 > 0 && local5_3_m0af9f3a46852f664 <= 6) {
               return local4_2_m0af9f3a46852f664.copyWithCount(1);
            }
         }
      }

      return ItemStack.EMPTY;
   }

   @Override
   public RecipeSerializer<BannerDuplicateRecipe> getSerializer() {
      return RecipeSerializer.BANNER_DUPLICATE;
   }
}
