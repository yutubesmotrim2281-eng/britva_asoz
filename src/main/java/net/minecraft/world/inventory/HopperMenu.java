package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class HopperMenu extends AbstractContainerMenu {
   public static final int CONTAINER_SIZE = 5;
   private final Container hopper;

   @Override
   public ItemStack quickMoveStack(Player arg0_m809b21b62044870d, int arg1_m809b21b62044870d) {
      ItemStack local3_1_m809b21b62044870d = ItemStack.EMPTY;
      Slot local4_2_m809b21b62044870d = this.slots.get(arg1_m809b21b62044870d);
      if (local4_2_m809b21b62044870d != null && local4_2_m809b21b62044870d.hasItem()) {
         ItemStack local5_3_m809b21b62044870d = local4_2_m809b21b62044870d.getItem();
         local3_1_m809b21b62044870d = local5_3_m809b21b62044870d.copy();
         if (arg1_m809b21b62044870d < this.hopper.getContainerSize()) {
            if (!this.moveItemStackTo(local5_3_m809b21b62044870d, this.hopper.getContainerSize(), this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_m809b21b62044870d, 0, this.hopper.getContainerSize(), false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_m809b21b62044870d.isEmpty()) {
            local4_2_m809b21b62044870d.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_m809b21b62044870d.setChanged();
         }
      }

      return local3_1_m809b21b62044870d;
   }

   public HopperMenu(int arg0_mc182214dd2536ab1, Inventory arg1_mc182214dd2536ab1) {
      this(arg0_mc182214dd2536ab1, arg1_mc182214dd2536ab1, new SimpleContainer(5));
   }

   @Override
   public boolean stillValid(Player arg0_m23f49bfaa9f6f338) {
      return this.hopper.stillValid(arg0_m23f49bfaa9f6f338);
   }

   public HopperMenu(int arg0_m1fc469217366b668, Inventory arg1_m1fc469217366b668, Container arg2_m1fc469217366b668) {
      super(MenuType.HOPPER, arg0_m1fc469217366b668);
      this.hopper = arg2_m1fc469217366b668;
      checkContainerSize(arg2_m1fc469217366b668, 5);
      arg2_m1fc469217366b668.startOpen(arg1_m1fc469217366b668.player);

      for (int local4_1_m1fc469217366b668 = 0; local4_1_m1fc469217366b668 < 5; local4_1_m1fc469217366b668++) {
         this.addSlot(new Slot(arg2_m1fc469217366b668, local4_1_m1fc469217366b668, 44 + local4_1_m1fc469217366b668 * 18, 20));
      }

      this.addStandardInventorySlots(arg1_m1fc469217366b668, 8, 51);
   }

   @Override
   public void removed(Player arg0_m13b02ed06ca479a6) {
      super.removed(arg0_m13b02ed06ca479a6);
      this.hopper.stopOpen(arg0_m13b02ed06ca479a6);
   }
}
