package net.minecraft.recipebook;

import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;

public interface PlaceRecipeHelper {
   static <T> void placeRecipe(
      int arg0_m989b236b2b6112e9,
      int arg1_m989b236b2b6112e9,
      int arg2_m989b236b2b6112e9,
      int arg3_m989b236b2b6112e9,
      Iterable<T> arg4_m989b236b2b6112e9,
      PlaceRecipeHelper.Output<T> arg5_m989b236b2b6112e9
   ) {
      Iterator<T> local6_1_m989b236b2b6112e9 = arg4_m989b236b2b6112e9.iterator();
      int local7_2_m989b236b2b6112e9 = 0;

      for (int local8_3_m989b236b2b6112e9 = 0; local8_3_m989b236b2b6112e9 < arg1_m989b236b2b6112e9; local8_3_m989b236b2b6112e9++) {
         boolean local9_6_m989b236b2b6112e9 = arg3_m989b236b2b6112e9 < arg1_m989b236b2b6112e9 / 2.0F;
         int local10_7_m989b236b2b6112e9 = Mth.floor(arg1_m989b236b2b6112e9 / 2.0F - arg3_m989b236b2b6112e9 / 2.0F);
         if (local9_6_m989b236b2b6112e9 && local10_7_m989b236b2b6112e9 > local8_3_m989b236b2b6112e9) {
            local7_2_m989b236b2b6112e9 += arg0_m989b236b2b6112e9;
            local8_3_m989b236b2b6112e9++;
         }

         for (int local11_9_m989b236b2b6112e9 = 0; local11_9_m989b236b2b6112e9 < arg0_m989b236b2b6112e9; local11_9_m989b236b2b6112e9++) {
            if (!local6_1_m989b236b2b6112e9.hasNext()) {
               return;
            }

            local9_6_m989b236b2b6112e9 = arg2_m989b236b2b6112e9 < arg0_m989b236b2b6112e9 / 2.0F;
            local10_7_m989b236b2b6112e9 = Mth.floor(arg0_m989b236b2b6112e9 / 2.0F - arg2_m989b236b2b6112e9 / 2.0F);
            int local12_13_m989b236b2b6112e9 = arg2_m989b236b2b6112e9;
            boolean local13_16_m989b236b2b6112e9 = local11_9_m989b236b2b6112e9 < arg2_m989b236b2b6112e9;
            if (local9_6_m989b236b2b6112e9) {
               local12_13_m989b236b2b6112e9 = local10_7_m989b236b2b6112e9 + arg2_m989b236b2b6112e9;
               local13_16_m989b236b2b6112e9 = local10_7_m989b236b2b6112e9 <= local11_9_m989b236b2b6112e9
                  && local11_9_m989b236b2b6112e9 < local10_7_m989b236b2b6112e9 + arg2_m989b236b2b6112e9;
            }

            if (local13_16_m989b236b2b6112e9) {
               arg5_m989b236b2b6112e9.addItemToSlot(
                  local6_1_m989b236b2b6112e9.next(), local7_2_m989b236b2b6112e9, local11_9_m989b236b2b6112e9, local8_3_m989b236b2b6112e9
               );
            } else if (local12_13_m989b236b2b6112e9 == local11_9_m989b236b2b6112e9) {
               local7_2_m989b236b2b6112e9 += arg0_m989b236b2b6112e9 - local11_9_m989b236b2b6112e9;
               break;
            }

            local7_2_m989b236b2b6112e9++;
         }
      }
   }

   static <T> void placeRecipe(
      int arg0_m638356bfac66178f,
      int arg1_m638356bfac66178f,
      Recipe<?> arg2_m638356bfac66178f,
      Iterable<T> arg3_m638356bfac66178f,
      PlaceRecipeHelper.Output<T> arg4_m638356bfac66178f
   ) {
      if (arg2_m638356bfac66178f instanceof ShapedRecipe local5_1_m638356bfac66178f) {
         placeRecipe(
            arg0_m638356bfac66178f,
            arg1_m638356bfac66178f,
            local5_1_m638356bfac66178f.getWidth(),
            local5_1_m638356bfac66178f.getHeight(),
            arg3_m638356bfac66178f,
            arg4_m638356bfac66178f
         );
      } else {
         placeRecipe(
            arg0_m638356bfac66178f, arg1_m638356bfac66178f, arg0_m638356bfac66178f, arg1_m638356bfac66178f, arg3_m638356bfac66178f, arg4_m638356bfac66178f
         );
      }
   }

   @FunctionalInterface
   interface Output<T> {
      void addItemToSlot(T var1, int var2, int var3, int var4);
   }
}
