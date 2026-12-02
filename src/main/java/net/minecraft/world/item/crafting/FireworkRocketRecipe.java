package net.minecraft.world.item.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.Level;

public class FireworkRocketRecipe extends CustomRecipe {
   private static final Ingredient PAPER_INGREDIENT = Ingredient.of(Items.PAPER);
   private static final Ingredient GUNPOWDER_INGREDIENT = Ingredient.of(Items.GUNPOWDER);
   private static final Ingredient STAR_INGREDIENT = Ingredient.of(Items.FIREWORK_STAR);

   public FireworkRocketRecipe(CraftingBookCategory arg0_mf22204854ebbcd87) {
      super(arg0_mf22204854ebbcd87);
   }

   @Override
   public RecipeSerializer<FireworkRocketRecipe> getSerializer() {
      return RecipeSerializer.FIREWORK_ROCKET;
   }

   public ItemStack assemble(CraftingInput arg0_m6c55476b56cff0eb, HolderLookup.Provider arg1_m6c55476b56cff0eb) {
      List<FireworkExplosion> local3_1_m6c55476b56cff0eb = new ArrayList<>();
      int local4_2_m6c55476b56cff0eb = 0;

      for (int local5_3_m6c55476b56cff0eb = 0; local5_3_m6c55476b56cff0eb < arg0_m6c55476b56cff0eb.size(); local5_3_m6c55476b56cff0eb++) {
         ItemStack local6_4_m6c55476b56cff0eb = arg0_m6c55476b56cff0eb.getItem(local5_3_m6c55476b56cff0eb);
         if (!local6_4_m6c55476b56cff0eb.isEmpty()) {
            if (GUNPOWDER_INGREDIENT.test(local6_4_m6c55476b56cff0eb)) {
               local4_2_m6c55476b56cff0eb++;
            } else if (STAR_INGREDIENT.test(local6_4_m6c55476b56cff0eb)) {
               FireworkExplosion local7_6_m6c55476b56cff0eb = local6_4_m6c55476b56cff0eb.get(DataComponents.FIREWORK_EXPLOSION);
               if (local7_6_m6c55476b56cff0eb != null) {
                  local3_1_m6c55476b56cff0eb.add(local7_6_m6c55476b56cff0eb);
               }
            }
         }
      }

      ItemStack local5_9_m6c55476b56cff0eb = new ItemStack(Items.FIREWORK_ROCKET, 3);
      local5_9_m6c55476b56cff0eb.set(DataComponents.FIREWORKS, new Fireworks(local4_2_m6c55476b56cff0eb, local3_1_m6c55476b56cff0eb));
      return local5_9_m6c55476b56cff0eb;
   }

   public boolean matches(CraftingInput arg0_m00280888eac0dcd9, Level arg1_m00280888eac0dcd9) {
      if (arg0_m00280888eac0dcd9.ingredientCount() < 2) {
         return false;
      }

      boolean local3_2_m00280888eac0dcd9 = false;
      int local4_3_m00280888eac0dcd9 = 0;

      for (int local5_4_m00280888eac0dcd9 = 0; local5_4_m00280888eac0dcd9 < arg0_m00280888eac0dcd9.size(); local5_4_m00280888eac0dcd9++) {
         ItemStack local6_5_m00280888eac0dcd9 = arg0_m00280888eac0dcd9.getItem(local5_4_m00280888eac0dcd9);
         if (!local6_5_m00280888eac0dcd9.isEmpty()) {
            if (PAPER_INGREDIENT.test(local6_5_m00280888eac0dcd9)) {
               if (local3_2_m00280888eac0dcd9) {
                  return false;
               }

               local3_2_m00280888eac0dcd9 = true;
            } else if (GUNPOWDER_INGREDIENT.test(local6_5_m00280888eac0dcd9)) {
               if (++local4_3_m00280888eac0dcd9 > 3) {
                  return false;
               }
            } else if (!STAR_INGREDIENT.test(local6_5_m00280888eac0dcd9)) {
               return false;
            }
         }
      }

      return local3_2_m00280888eac0dcd9 && local4_3_m00280888eac0dcd9 >= 1;
   }
}
