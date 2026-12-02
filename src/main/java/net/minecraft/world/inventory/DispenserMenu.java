package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class DispenserMenu extends AbstractContainerMenu {
   private static final int SLOT_COUNT = 9;
   private static final int INV_SLOT_START = 9;
   private static final int INV_SLOT_END = 36;
   private static final int USE_ROW_SLOT_START = 36;
   private static final int USE_ROW_SLOT_END = 45;
   private final Container dispenser;

   @Override
   public void removed(Player arg0_md42bf74b79397f33) {
      super.removed(arg0_md42bf74b79397f33);
      this.dispenser.stopOpen(arg0_md42bf74b79397f33);
   }

   public DispenserMenu(int arg0_m86716f9a618e34d4, Inventory arg1_m86716f9a618e34d4, Container arg2_m86716f9a618e34d4) {
      super(MenuType.GENERIC_3x3, arg0_m86716f9a618e34d4);
      checkContainerSize(arg2_m86716f9a618e34d4, 9);
      this.dispenser = arg2_m86716f9a618e34d4;
      arg2_m86716f9a618e34d4.startOpen(arg1_m86716f9a618e34d4.player);
      this.add3x3GridSlots(arg2_m86716f9a618e34d4, 62, 17);
      this.addStandardInventorySlots(arg1_m86716f9a618e34d4, 8, 84);
   }

   protected void add3x3GridSlots(Container arg0_mfc55905253f8c96f, int arg1_mfc55905253f8c96f, int arg2_mfc55905253f8c96f) {
      for (int local4_1_mfc55905253f8c96f = 0; local4_1_mfc55905253f8c96f < 3; local4_1_mfc55905253f8c96f++) {
         for (int local5_2_mfc55905253f8c96f = 0; local5_2_mfc55905253f8c96f < 3; local5_2_mfc55905253f8c96f++) {
            int local6_3_mfc55905253f8c96f = local5_2_mfc55905253f8c96f + local4_1_mfc55905253f8c96f * 3;
            this.addSlot(
               new Slot(
                  arg0_mfc55905253f8c96f,
                  local6_3_mfc55905253f8c96f,
                  arg1_mfc55905253f8c96f + local5_2_mfc55905253f8c96f * 18,
                  arg2_mfc55905253f8c96f + local4_1_mfc55905253f8c96f * 18
               )
            );
         }
      }
   }

   public DispenserMenu(int arg0_m8e8734cfee1e6938, Inventory arg1_m8e8734cfee1e6938) {
      this(arg0_m8e8734cfee1e6938, arg1_m8e8734cfee1e6938, new SimpleContainer(9));
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m11c03fff78132008, int arg1_m11c03fff78132008) {
      ItemStack local3_1_m11c03fff78132008 = ItemStack.EMPTY;
      Slot local4_2_m11c03fff78132008 = this.slots.get(arg1_m11c03fff78132008);
      if (local4_2_m11c03fff78132008 != null && local4_2_m11c03fff78132008.hasItem()) {
         ItemStack local5_3_m11c03fff78132008 = local4_2_m11c03fff78132008.getItem();
         local3_1_m11c03fff78132008 = local5_3_m11c03fff78132008.copy();
         if (arg1_m11c03fff78132008 < 9) {
            if (!this.moveItemStackTo(local5_3_m11c03fff78132008, 9, 45, true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_m11c03fff78132008, 0, 9, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_m11c03fff78132008.isEmpty()) {
            local4_2_m11c03fff78132008.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_m11c03fff78132008.setChanged();
         }

         if (local5_3_m11c03fff78132008.getCount() == local3_1_m11c03fff78132008.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_m11c03fff78132008.onTake(arg0_m11c03fff78132008, local5_3_m11c03fff78132008);
      }

      return local3_1_m11c03fff78132008;
   }

   @Override
   public boolean stillValid(Player arg0_m82ea216722248dc4) {
      return this.dispenser.stillValid(arg0_m82ea216722248dc4);
   }
}
