package net.minecraft.world.item.crafting;

import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapExtendingRecipe extends ShapedRecipe {
   @Override
   public ItemStack assemble(CraftingInput arg0_m64964f66ee59028c, HolderLookup.Provider arg1_m64964f66ee59028c) {
      ItemStack local3_1_m64964f66ee59028c = findFilledMap(arg0_m64964f66ee59028c).copyWithCount(1);
      local3_1_m64964f66ee59028c.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.SCALE);
      return local3_1_m64964f66ee59028c;
   }

   @Override
   public RecipeSerializer<MapExtendingRecipe> getSerializer() {
      return RecipeSerializer.MAP_EXTENDING;
   }

   private static ItemStack findFilledMap(CraftingInput arg0_ma25efe34afe91217) {
      for (int local1_1_ma25efe34afe91217 = 0; local1_1_ma25efe34afe91217 < arg0_ma25efe34afe91217.size(); local1_1_ma25efe34afe91217++) {
         ItemStack local2_2_ma25efe34afe91217 = arg0_ma25efe34afe91217.getItem(local1_1_ma25efe34afe91217);
         if (local2_2_ma25efe34afe91217.has(DataComponents.MAP_ID)) {
            return local2_2_ma25efe34afe91217;
         }
      }

      return ItemStack.EMPTY;
   }

   public MapExtendingRecipe(CraftingBookCategory arg0_m0b37d73d23a0a74d) {
      super(
         "",
         arg0_m0b37d73d23a0a74d,
         ShapedRecipePattern.of(Map.of('#', Ingredient.of(Items.PAPER), 'x', Ingredient.of(Items.FILLED_MAP)), "###", "#x#", "###"),
         new ItemStack(Items.MAP)
      );
   }

   @Override
   public boolean isSpecial() {
      return true;
   }

   @Override
   public boolean matches(CraftingInput arg0_m856628365bae7267, Level arg1_m856628365bae7267) {
      if (!super.matches(arg0_m856628365bae7267, arg1_m856628365bae7267)) {
         return false;
      } else {
         ItemStack local3_2_m856628365bae7267 = findFilledMap(arg0_m856628365bae7267);
         if (local3_2_m856628365bae7267.isEmpty()) {
            return false;
         } else {
            MapItemSavedData local4_4_m856628365bae7267 = MapItem.getSavedData(local3_2_m856628365bae7267, arg1_m856628365bae7267);
            if (local4_4_m856628365bae7267 == null) {
               return false;
            } else {
               return local4_4_m856628365bae7267.isExplorationMap() ? false : local4_4_m856628365bae7267.scale < 4;
            }
         }
      }
   }
}
