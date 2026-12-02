package net.minecraft.world.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;

public class ItemCombinerMenuSlotDefinition {
   private final List<ItemCombinerMenuSlotDefinition.SlotDefinition> slots;
   private final ItemCombinerMenuSlotDefinition.SlotDefinition resultSlot;

   public List<ItemCombinerMenuSlotDefinition.SlotDefinition> getSlots() {
      return this.slots;
   }

   public ItemCombinerMenuSlotDefinition.SlotDefinition getResultSlot() {
      return this.resultSlot;
   }

   public int getResultSlotIndex() {
      return this.getNumOfInputSlots();
   }

   public static ItemCombinerMenuSlotDefinition.Builder create() {
      return new ItemCombinerMenuSlotDefinition.Builder();
   }

   public ItemCombinerMenuSlotDefinition.SlotDefinition getSlot(int arg0_m1243192f99489dae) {
      return this.slots.get(arg0_m1243192f99489dae);
   }

   ItemCombinerMenuSlotDefinition(
      List<ItemCombinerMenuSlotDefinition.SlotDefinition> arg0_mdc9cbd1e59bb824c, ItemCombinerMenuSlotDefinition.SlotDefinition arg1_mdc9cbd1e59bb824c
   ) {
      if (!arg0_mdc9cbd1e59bb824c.isEmpty() && !arg1_mdc9cbd1e59bb824c.equals(ItemCombinerMenuSlotDefinition.SlotDefinition.EMPTY)) {
         this.slots = arg0_mdc9cbd1e59bb824c;
         this.resultSlot = arg1_mdc9cbd1e59bb824c;
      } else {
         throw new IllegalArgumentException("Need to define both inputSlots and resultSlot");
      }
   }

   public int getNumOfInputSlots() {
      return this.slots.size();
   }

   public static class Builder {
      private final List<ItemCombinerMenuSlotDefinition.SlotDefinition> inputSlots = new ArrayList<>();
      private ItemCombinerMenuSlotDefinition.SlotDefinition resultSlot = ItemCombinerMenuSlotDefinition.SlotDefinition.EMPTY;

      public ItemCombinerMenuSlotDefinition build() {
         int local1_1_m07a3938ec0abcc23 = this.inputSlots.size();

         for (int local2_2_m07a3938ec0abcc23 = 0; local2_2_m07a3938ec0abcc23 < local1_1_m07a3938ec0abcc23; local2_2_m07a3938ec0abcc23++) {
            ItemCombinerMenuSlotDefinition.SlotDefinition local3_3_m07a3938ec0abcc23 = this.inputSlots.get(local2_2_m07a3938ec0abcc23);
            if (local3_3_m07a3938ec0abcc23.slotIndex != local2_2_m07a3938ec0abcc23) {
               throw new IllegalArgumentException("Expected input slots to have continous indexes");
            }
         }

         if (this.resultSlot.slotIndex != local1_1_m07a3938ec0abcc23) {
            throw new IllegalArgumentException("Expected result slot index to follow last input slot");
         } else {
            return new ItemCombinerMenuSlotDefinition(this.inputSlots, this.resultSlot);
         }
      }

      public ItemCombinerMenuSlotDefinition.Builder withSlot(
         int arg0_m0ca809d2ec353a5f, int arg1_m0ca809d2ec353a5f, int arg2_m0ca809d2ec353a5f, Predicate<ItemStack> arg3_m0ca809d2ec353a5f
      ) {
         this.inputSlots
            .add(
               new ItemCombinerMenuSlotDefinition.SlotDefinition(arg0_m0ca809d2ec353a5f, arg1_m0ca809d2ec353a5f, arg2_m0ca809d2ec353a5f, arg3_m0ca809d2ec353a5f)
            );
         return this;
      }

      public ItemCombinerMenuSlotDefinition.Builder withResultSlot(int arg0_m8415f99dea7a9185, int arg1_m8415f99dea7a9185, int arg2_m8415f99dea7a9185) {
         this.resultSlot = new ItemCombinerMenuSlotDefinition.SlotDefinition(
            arg0_m8415f99dea7a9185, arg1_m8415f99dea7a9185, arg2_m8415f99dea7a9185, arg0_m25bbc64299be1c5a -> false
         );
         return this;
      }
   }

   public record SlotDefinition(int slotIndex, int x, int y, Predicate<ItemStack> mayPlace) {
      static final ItemCombinerMenuSlotDefinition.SlotDefinition EMPTY = new ItemCombinerMenuSlotDefinition.SlotDefinition(
         0, 0, 0, arg0_m74ca69468b794033 -> true
      );
   }
}
