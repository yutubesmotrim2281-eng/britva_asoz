package net.minecraft.world.item.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

public class ShieldDecorationRecipe extends CustomRecipe {
   @Override
   public RecipeSerializer<net.minecraft.world.item.crafting.ShieldDecorationRecipe> getSerializer() {
      return RecipeSerializer.SHIELD_DECORATION;
   }

   public ShieldDecorationRecipe(CraftingBookCategory arg0_m8948d4d7219d8809) {
      super(arg0_m8948d4d7219d8809);
   }

   public boolean matches(CraftingInput arg0_ma36d027fb3cb7faf, Level arg1_ma36d027fb3cb7faf) {
      if (arg0_ma36d027fb3cb7faf.ingredientCount() != 2) {
         return false;
      }

      boolean local3_2_ma36d027fb3cb7faf = false;
      boolean local4_3_ma36d027fb3cb7faf = false;

      for (int local5_4_ma36d027fb3cb7faf = 0; local5_4_ma36d027fb3cb7faf < arg0_ma36d027fb3cb7faf.size(); local5_4_ma36d027fb3cb7faf++) {
         ItemStack local6_5_ma36d027fb3cb7faf = arg0_ma36d027fb3cb7faf.getItem(local5_4_ma36d027fb3cb7faf);
         if (!local6_5_ma36d027fb3cb7faf.isEmpty()) {
            if (local6_5_ma36d027fb3cb7faf.getItem() instanceof BannerItem) {
               if (local4_3_ma36d027fb3cb7faf) {
                  return false;
               }

               local4_3_ma36d027fb3cb7faf = true;
            } else {
               if (!local6_5_ma36d027fb3cb7faf.is(Items.SHIELD)) {
                  return false;
               }

               if (local3_2_ma36d027fb3cb7faf) {
                  return false;
               }

               BannerPatternLayers local7_10_ma36d027fb3cb7faf = local6_5_ma36d027fb3cb7faf.getOrDefault(
                  DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY
               );
               if (!local7_10_ma36d027fb3cb7faf.layers().isEmpty()) {
                  return false;
               }

               local3_2_ma36d027fb3cb7faf = true;
            }
         }
      }

      return local3_2_ma36d027fb3cb7faf && local4_3_ma36d027fb3cb7faf;
   }

   public ItemStack assemble(CraftingInput arg0_m1ba7db51d52de04c, HolderLookup.Provider arg1_m1ba7db51d52de04c) {
      ItemStack local3_1_m1ba7db51d52de04c = ItemStack.EMPTY;
      ItemStack local4_2_m1ba7db51d52de04c = ItemStack.EMPTY;

      for (int local5_3_m1ba7db51d52de04c = 0; local5_3_m1ba7db51d52de04c < arg0_m1ba7db51d52de04c.size(); local5_3_m1ba7db51d52de04c++) {
         ItemStack local6_4_m1ba7db51d52de04c = arg0_m1ba7db51d52de04c.getItem(local5_3_m1ba7db51d52de04c);
         if (!local6_4_m1ba7db51d52de04c.isEmpty()) {
            if (local6_4_m1ba7db51d52de04c.getItem() instanceof BannerItem) {
               local3_1_m1ba7db51d52de04c = local6_4_m1ba7db51d52de04c;
            } else if (local6_4_m1ba7db51d52de04c.is(Items.SHIELD)) {
               local4_2_m1ba7db51d52de04c = local6_4_m1ba7db51d52de04c.copy();
            }
         }
      }

      if (local4_2_m1ba7db51d52de04c.isEmpty()) {
         return local4_2_m1ba7db51d52de04c;
      }

      local4_2_m1ba7db51d52de04c.set(DataComponents.BANNER_PATTERNS, local3_1_m1ba7db51d52de04c.get(DataComponents.BANNER_PATTERNS));
      local4_2_m1ba7db51d52de04c.set(DataComponents.BASE_COLOR, ((BannerItem)local3_1_m1ba7db51d52de04c.getItem()).getColor());
      return local4_2_m1ba7db51d52de04c;
   }
}
