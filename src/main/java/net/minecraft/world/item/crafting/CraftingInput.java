package net.minecraft.world.item.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;

public class CraftingInput implements RecipeInput {
   public static final CraftingInput EMPTY = new CraftingInput(0, 0, List.of());
   private final int width;
   private final int height;
   private final List<ItemStack> items;
   private final StackedItemContents stackedContents = new StackedItemContents();
   private final int ingredientCount;

   private CraftingInput(int arg0_m0b3858ca52810e08, int arg1_m0b3858ca52810e08, List<ItemStack> arg2_m0b3858ca52810e08) {
      this.width = arg0_m0b3858ca52810e08;
      this.height = arg1_m0b3858ca52810e08;
      this.items = arg2_m0b3858ca52810e08;
      int local4_1_m0b3858ca52810e08 = 0;

      for (ItemStack local6_3_m0b3858ca52810e08 : arg2_m0b3858ca52810e08) {
         if (!local6_3_m0b3858ca52810e08.isEmpty()) {
            local4_1_m0b3858ca52810e08++;
            this.stackedContents.accountStack(local6_3_m0b3858ca52810e08, 1);
         }
      }

      this.ingredientCount = local4_1_m0b3858ca52810e08;
   }

   public int height() {
      return this.height;
   }

   public StackedItemContents stackedContents() {
      return this.stackedContents;
   }

   public int width() {
      return this.width;
   }

   @Override
   public ItemStack getItem(int arg0_mcf9065048af69c14) {
      return this.items.get(arg0_mcf9065048af69c14);
   }

   @Override
   public int size() {
      return this.items.size();
   }

   public ItemStack getItem(int arg0_ma3295ea6417d009a, int arg1_ma3295ea6417d009a) {
      return this.items.get(arg0_ma3295ea6417d009a + arg1_ma3295ea6417d009a * this.width);
   }

   @Override
   public int hashCode() {
      int local1_1_m562e2d88536a1a9b = ItemStack.hashStackList(this.items);
      local1_1_m562e2d88536a1a9b = 31 * local1_1_m562e2d88536a1a9b + this.width;
      return 31 * local1_1_m562e2d88536a1a9b + this.height;
   }

   public List<ItemStack> items() {
      return this.items;
   }

   @Override
   public boolean isEmpty() {
      return this.ingredientCount == 0;
   }

   @Override
   public boolean equals(Object arg0_mb7f61080d2012ae1) {
      if (arg0_mb7f61080d2012ae1 == this) {
         return true;
      } else {
         return arg0_mb7f61080d2012ae1 instanceof CraftingInput local2_2_mb7f61080d2012ae1
            ? this.width == local2_2_mb7f61080d2012ae1.width
               && this.height == local2_2_mb7f61080d2012ae1.height
               && this.ingredientCount == local2_2_mb7f61080d2012ae1.ingredientCount
               && ItemStack.listMatches(this.items, local2_2_mb7f61080d2012ae1.items)
            : false;
      }
   }

   public int ingredientCount() {
      return this.ingredientCount;
   }

   public static CraftingInput.Positioned ofPositioned(int arg0_md0ebffdb064c6ea0, int arg1_md0ebffdb064c6ea0, List<ItemStack> arg2_md0ebffdb064c6ea0) {
      if (arg0_md0ebffdb064c6ea0 != 0 && arg1_md0ebffdb064c6ea0 != 0) {
         int local3_1_md0ebffdb064c6ea0 = arg0_md0ebffdb064c6ea0 - 1;
         int local4_2_md0ebffdb064c6ea0 = 0;
         int local5_3_md0ebffdb064c6ea0 = arg1_md0ebffdb064c6ea0 - 1;
         int local6_4_md0ebffdb064c6ea0 = 0;

         for (int local7_5_md0ebffdb064c6ea0 = 0; local7_5_md0ebffdb064c6ea0 < arg1_md0ebffdb064c6ea0; local7_5_md0ebffdb064c6ea0++) {
            boolean local8_6_md0ebffdb064c6ea0 = true;

            for (int local9_7_md0ebffdb064c6ea0 = 0; local9_7_md0ebffdb064c6ea0 < arg0_md0ebffdb064c6ea0; local9_7_md0ebffdb064c6ea0++) {
               ItemStack local10_8_md0ebffdb064c6ea0 = arg2_md0ebffdb064c6ea0.get(
                  local9_7_md0ebffdb064c6ea0 + local7_5_md0ebffdb064c6ea0 * arg0_md0ebffdb064c6ea0
               );
               if (!local10_8_md0ebffdb064c6ea0.isEmpty()) {
                  local3_1_md0ebffdb064c6ea0 = Math.min(local3_1_md0ebffdb064c6ea0, local9_7_md0ebffdb064c6ea0);
                  local4_2_md0ebffdb064c6ea0 = Math.max(local4_2_md0ebffdb064c6ea0, local9_7_md0ebffdb064c6ea0);
                  local8_6_md0ebffdb064c6ea0 = false;
               }
            }

            if (!local8_6_md0ebffdb064c6ea0) {
               local5_3_md0ebffdb064c6ea0 = Math.min(local5_3_md0ebffdb064c6ea0, local7_5_md0ebffdb064c6ea0);
               local6_4_md0ebffdb064c6ea0 = Math.max(local6_4_md0ebffdb064c6ea0, local7_5_md0ebffdb064c6ea0);
            }
         }

         int local7_13_md0ebffdb064c6ea0 = local4_2_md0ebffdb064c6ea0 - local3_1_md0ebffdb064c6ea0 + 1;
         int local8_14_md0ebffdb064c6ea0 = local6_4_md0ebffdb064c6ea0 - local5_3_md0ebffdb064c6ea0 + 1;
         if (local7_13_md0ebffdb064c6ea0 <= 0 || local8_14_md0ebffdb064c6ea0 <= 0) {
            return CraftingInput.Positioned.EMPTY;
         }

         if (local7_13_md0ebffdb064c6ea0 == arg0_md0ebffdb064c6ea0 && local8_14_md0ebffdb064c6ea0 == arg1_md0ebffdb064c6ea0) {
            return new CraftingInput.Positioned(
               new CraftingInput(arg0_md0ebffdb064c6ea0, arg1_md0ebffdb064c6ea0, arg2_md0ebffdb064c6ea0),
               local3_1_md0ebffdb064c6ea0,
               local5_3_md0ebffdb064c6ea0
            );
         }

         List<ItemStack> local9_18_md0ebffdb064c6ea0 = new ArrayList<>(local7_13_md0ebffdb064c6ea0 * local8_14_md0ebffdb064c6ea0);

         for (int local10_19_md0ebffdb064c6ea0 = 0; local10_19_md0ebffdb064c6ea0 < local8_14_md0ebffdb064c6ea0; local10_19_md0ebffdb064c6ea0++) {
            for (int local11_20_md0ebffdb064c6ea0 = 0; local11_20_md0ebffdb064c6ea0 < local7_13_md0ebffdb064c6ea0; local11_20_md0ebffdb064c6ea0++) {
               int local12_21_md0ebffdb064c6ea0 = local11_20_md0ebffdb064c6ea0
                  + local3_1_md0ebffdb064c6ea0
                  + (local10_19_md0ebffdb064c6ea0 + local5_3_md0ebffdb064c6ea0) * arg0_md0ebffdb064c6ea0;
               local9_18_md0ebffdb064c6ea0.add(arg2_md0ebffdb064c6ea0.get(local12_21_md0ebffdb064c6ea0));
            }
         }

         return new CraftingInput.Positioned(
            new CraftingInput(local7_13_md0ebffdb064c6ea0, local8_14_md0ebffdb064c6ea0, local9_18_md0ebffdb064c6ea0),
            local3_1_md0ebffdb064c6ea0,
            local5_3_md0ebffdb064c6ea0
         );
      } else {
         return CraftingInput.Positioned.EMPTY;
      }
   }

   public static CraftingInput of(int arg0_m7b1f3087892e8954, int arg1_m7b1f3087892e8954, List<ItemStack> arg2_m7b1f3087892e8954) {
      return ofPositioned(arg0_m7b1f3087892e8954, arg1_m7b1f3087892e8954, arg2_m7b1f3087892e8954).input();
   }

   public record Positioned(CraftingInput input, int left, int top) {
      public static final CraftingInput.Positioned EMPTY = new CraftingInput.Positioned(CraftingInput.EMPTY, 0, 0);
   }
}
