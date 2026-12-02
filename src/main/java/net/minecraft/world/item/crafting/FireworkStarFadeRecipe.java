package net.minecraft.world.item.crafting;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.Level;

public class FireworkStarFadeRecipe extends CustomRecipe {
   private static final Ingredient STAR_INGREDIENT = Ingredient.of(Items.FIREWORK_STAR);

   public boolean matches(CraftingInput arg0_m9914c3db928c5036, Level arg1_m9914c3db928c5036) {
      if (arg0_m9914c3db928c5036.ingredientCount() < 2) {
         return false;
      }

      boolean local3_2_m9914c3db928c5036 = false;
      boolean local4_3_m9914c3db928c5036 = false;

      for (int local5_4_m9914c3db928c5036 = 0; local5_4_m9914c3db928c5036 < arg0_m9914c3db928c5036.size(); local5_4_m9914c3db928c5036++) {
         ItemStack local6_5_m9914c3db928c5036 = arg0_m9914c3db928c5036.getItem(local5_4_m9914c3db928c5036);
         if (!local6_5_m9914c3db928c5036.isEmpty()) {
            if (local6_5_m9914c3db928c5036.getItem() instanceof DyeItem) {
               local3_2_m9914c3db928c5036 = true;
            } else {
               if (!STAR_INGREDIENT.test(local6_5_m9914c3db928c5036)) {
                  return false;
               }

               if (local4_3_m9914c3db928c5036) {
                  return false;
               }

               local4_3_m9914c3db928c5036 = true;
            }
         }
      }

      return local4_3_m9914c3db928c5036 && local3_2_m9914c3db928c5036;
   }

   public FireworkStarFadeRecipe(CraftingBookCategory arg0_me1b48b1ca0c4eb45) {
      super(arg0_me1b48b1ca0c4eb45);
   }

   public ItemStack assemble(CraftingInput arg0_m8287b8fad72e43b7, HolderLookup.Provider arg1_m8287b8fad72e43b7) {
      IntList local3_1_m8287b8fad72e43b7 = new IntArrayList();
      ItemStack local4_2_m8287b8fad72e43b7 = null;

      for (int local5_3_m8287b8fad72e43b7 = 0; local5_3_m8287b8fad72e43b7 < arg0_m8287b8fad72e43b7.size(); local5_3_m8287b8fad72e43b7++) {
         ItemStack local6_4_m8287b8fad72e43b7 = arg0_m8287b8fad72e43b7.getItem(local5_3_m8287b8fad72e43b7);
         if (local6_4_m8287b8fad72e43b7.getItem() instanceof DyeItem local7_5_m8287b8fad72e43b7) {
            local3_1_m8287b8fad72e43b7.add(local7_5_m8287b8fad72e43b7.getDyeColor().getFireworkColor());
         } else if (STAR_INGREDIENT.test(local6_4_m8287b8fad72e43b7)) {
            local4_2_m8287b8fad72e43b7 = local6_4_m8287b8fad72e43b7.copyWithCount(1);
         }
      }

      if (local4_2_m8287b8fad72e43b7 != null && !local3_1_m8287b8fad72e43b7.isEmpty()) {
         local4_2_m8287b8fad72e43b7.update(
            DataComponents.FIREWORK_EXPLOSION, FireworkExplosion.DEFAULT, local3_1_m8287b8fad72e43b7, FireworkExplosion::withFadeColors
         );
         return local4_2_m8287b8fad72e43b7;
      } else {
         return ItemStack.EMPTY;
      }
   }

   @Override
   public RecipeSerializer<FireworkStarFadeRecipe> getSerializer() {
      return RecipeSerializer.FIREWORK_STAR_FADE;
   }
}
