package net.minecraft.world.item.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;

public class BookCloningRecipe extends CustomRecipe {
   @Override
   public RecipeSerializer<BookCloningRecipe> getSerializer() {
      return RecipeSerializer.BOOK_CLONING;
   }

   public BookCloningRecipe(CraftingBookCategory arg0_ma80340bbd6d7887a) {
      super(arg0_ma80340bbd6d7887a);
   }

   @Override
   public NonNullList<ItemStack> getRemainingItems(CraftingInput arg0_m9dedb55fed05586a) {
      NonNullList<ItemStack> local2_1_m9dedb55fed05586a = NonNullList.withSize(arg0_m9dedb55fed05586a.size(), ItemStack.EMPTY);

      for (int local3_2_m9dedb55fed05586a = 0; local3_2_m9dedb55fed05586a < local2_1_m9dedb55fed05586a.size(); local3_2_m9dedb55fed05586a++) {
         ItemStack local4_3_m9dedb55fed05586a = arg0_m9dedb55fed05586a.getItem(local3_2_m9dedb55fed05586a);
         ItemStack local5_4_m9dedb55fed05586a = local4_3_m9dedb55fed05586a.getItem().getCraftingRemainder();
         if (!local5_4_m9dedb55fed05586a.isEmpty()) {
            local2_1_m9dedb55fed05586a.set(local3_2_m9dedb55fed05586a, local5_4_m9dedb55fed05586a);
         } else if (local4_3_m9dedb55fed05586a.getItem() instanceof WrittenBookItem) {
            local2_1_m9dedb55fed05586a.set(local3_2_m9dedb55fed05586a, local4_3_m9dedb55fed05586a.copyWithCount(1));
            break;
         }
      }

      return local2_1_m9dedb55fed05586a;
   }

   public ItemStack assemble(CraftingInput arg0_m31025a2ce08ee20c, HolderLookup.Provider arg1_m31025a2ce08ee20c) {
      int local3_1_m31025a2ce08ee20c = 0;
      ItemStack local4_2_m31025a2ce08ee20c = ItemStack.EMPTY;

      for (int local5_3_m31025a2ce08ee20c = 0; local5_3_m31025a2ce08ee20c < arg0_m31025a2ce08ee20c.size(); local5_3_m31025a2ce08ee20c++) {
         ItemStack local6_4_m31025a2ce08ee20c = arg0_m31025a2ce08ee20c.getItem(local5_3_m31025a2ce08ee20c);
         if (!local6_4_m31025a2ce08ee20c.isEmpty()) {
            if (local6_4_m31025a2ce08ee20c.is(Items.WRITTEN_BOOK)) {
               if (!local4_2_m31025a2ce08ee20c.isEmpty()) {
                  return ItemStack.EMPTY;
               }

               local4_2_m31025a2ce08ee20c = local6_4_m31025a2ce08ee20c;
            } else {
               if (!local6_4_m31025a2ce08ee20c.is(Items.WRITABLE_BOOK)) {
                  return ItemStack.EMPTY;
               }

               local3_1_m31025a2ce08ee20c++;
            }
         }
      }

      WrittenBookContent local5_10_m31025a2ce08ee20c = local4_2_m31025a2ce08ee20c.get(DataComponents.WRITTEN_BOOK_CONTENT);
      if (!local4_2_m31025a2ce08ee20c.isEmpty() && local3_1_m31025a2ce08ee20c >= 1 && local5_10_m31025a2ce08ee20c != null) {
         WrittenBookContent local6_11_m31025a2ce08ee20c = local5_10_m31025a2ce08ee20c.tryCraftCopy();
         if (local6_11_m31025a2ce08ee20c == null) {
            return ItemStack.EMPTY;
         }

         ItemStack local7_13_m31025a2ce08ee20c = local4_2_m31025a2ce08ee20c.copyWithCount(local3_1_m31025a2ce08ee20c);
         local7_13_m31025a2ce08ee20c.set(DataComponents.WRITTEN_BOOK_CONTENT, local6_11_m31025a2ce08ee20c);
         return local7_13_m31025a2ce08ee20c;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public boolean matches(CraftingInput arg0_m045dd4463bc8309b, Level arg1_m045dd4463bc8309b) {
      if (arg0_m045dd4463bc8309b.ingredientCount() < 2) {
         return false;
      }

      boolean local3_2_m045dd4463bc8309b = false;
      boolean local4_3_m045dd4463bc8309b = false;

      for (int local5_4_m045dd4463bc8309b = 0; local5_4_m045dd4463bc8309b < arg0_m045dd4463bc8309b.size(); local5_4_m045dd4463bc8309b++) {
         ItemStack local6_5_m045dd4463bc8309b = arg0_m045dd4463bc8309b.getItem(local5_4_m045dd4463bc8309b);
         if (!local6_5_m045dd4463bc8309b.isEmpty()) {
            if (local6_5_m045dd4463bc8309b.is(Items.WRITTEN_BOOK)) {
               if (local4_3_m045dd4463bc8309b) {
                  return false;
               }

               local4_3_m045dd4463bc8309b = true;
            } else {
               if (!local6_5_m045dd4463bc8309b.is(Items.WRITABLE_BOOK)) {
                  return false;
               }

               local3_2_m045dd4463bc8309b = true;
            }
         }
      }

      return local4_3_m045dd4463bc8309b && local3_2_m045dd4463bc8309b;
   }
}
