package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ChestMenu extends AbstractContainerMenu {
   private final Container container;
   private final int containerRows;

   private ChestMenu(MenuType<?> arg0_m2a148d0f7c2cea94, int arg1_m2a148d0f7c2cea94, Inventory arg2_m2a148d0f7c2cea94, int arg3_m2a148d0f7c2cea94) {
      this(arg0_m2a148d0f7c2cea94, arg1_m2a148d0f7c2cea94, arg2_m2a148d0f7c2cea94, new SimpleContainer(9 * arg3_m2a148d0f7c2cea94), arg3_m2a148d0f7c2cea94);
   }

   public ChestMenu(
      MenuType<?> arg0_m94b7ef2ff4a08554,
      int arg1_m94b7ef2ff4a08554,
      Inventory arg2_m94b7ef2ff4a08554,
      Container arg3_m94b7ef2ff4a08554,
      int arg4_m94b7ef2ff4a08554
   ) {
      super(arg0_m94b7ef2ff4a08554, arg1_m94b7ef2ff4a08554);
      checkContainerSize(arg3_m94b7ef2ff4a08554, arg4_m94b7ef2ff4a08554 * 9);
      this.container = arg3_m94b7ef2ff4a08554;
      this.containerRows = arg4_m94b7ef2ff4a08554;
      arg3_m94b7ef2ff4a08554.startOpen(arg2_m94b7ef2ff4a08554.player);
      int local6_1_m94b7ef2ff4a08554 = 18;
      this.addChestGrid(arg3_m94b7ef2ff4a08554, 8, 18);
      int local7_2_m94b7ef2ff4a08554 = 18 + this.containerRows * 18 + 13;
      this.addStandardInventorySlots(arg2_m94b7ef2ff4a08554, 8, local7_2_m94b7ef2ff4a08554);
   }

   public static ChestMenu sixRows(int arg0_mb67020cdc5c68faa, Inventory arg1_mb67020cdc5c68faa) {
      return new ChestMenu(MenuType.GENERIC_9x6, arg0_mb67020cdc5c68faa, arg1_mb67020cdc5c68faa, 6);
   }

   public static ChestMenu threeRows(int arg0_mcf806cdf793b0ee1, Inventory arg1_mcf806cdf793b0ee1) {
      return new ChestMenu(MenuType.GENERIC_9x3, arg0_mcf806cdf793b0ee1, arg1_mcf806cdf793b0ee1, 3);
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m51d1772ec912a863, int arg1_m51d1772ec912a863) {
      ItemStack local3_1_m51d1772ec912a863 = ItemStack.EMPTY;
      Slot local4_2_m51d1772ec912a863 = this.slots.get(arg1_m51d1772ec912a863);
      if (local4_2_m51d1772ec912a863 != null && local4_2_m51d1772ec912a863.hasItem()) {
         ItemStack local5_3_m51d1772ec912a863 = local4_2_m51d1772ec912a863.getItem();
         local3_1_m51d1772ec912a863 = local5_3_m51d1772ec912a863.copy();
         if (arg1_m51d1772ec912a863 < this.containerRows * 9) {
            if (!this.moveItemStackTo(local5_3_m51d1772ec912a863, this.containerRows * 9, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_m51d1772ec912a863, 0, this.containerRows * 9, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_m51d1772ec912a863.isEmpty()) {
            local4_2_m51d1772ec912a863.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_m51d1772ec912a863.setChanged();
         }
      }

      return local3_1_m51d1772ec912a863;
   }

   public static ChestMenu threeRows(int arg0_mc12cca35d72be8d9, Inventory arg1_mc12cca35d72be8d9, Container arg2_mc12cca35d72be8d9) {
      return new ChestMenu(MenuType.GENERIC_9x3, arg0_mc12cca35d72be8d9, arg1_mc12cca35d72be8d9, arg2_mc12cca35d72be8d9, 3);
   }

   public static ChestMenu sixRows(int arg0_mcadc8475afba6467, Inventory arg1_mcadc8475afba6467, Container arg2_mcadc8475afba6467) {
      return new ChestMenu(MenuType.GENERIC_9x6, arg0_mcadc8475afba6467, arg1_mcadc8475afba6467, arg2_mcadc8475afba6467, 6);
   }

   public static ChestMenu oneRow(int arg0_m7c6363ca1de5d6ce, Inventory arg1_m7c6363ca1de5d6ce) {
      return new ChestMenu(MenuType.GENERIC_9x1, arg0_m7c6363ca1de5d6ce, arg1_m7c6363ca1de5d6ce, 1);
   }

   public static ChestMenu fiveRows(int arg0_mbabc5fce8ffc275f, Inventory arg1_mbabc5fce8ffc275f) {
      return new ChestMenu(MenuType.GENERIC_9x5, arg0_mbabc5fce8ffc275f, arg1_mbabc5fce8ffc275f, 5);
   }

   public int getRowCount() {
      return this.containerRows;
   }

   public static ChestMenu twoRows(int arg0_m20a0720846615995, Inventory arg1_m20a0720846615995) {
      return new ChestMenu(MenuType.GENERIC_9x2, arg0_m20a0720846615995, arg1_m20a0720846615995, 2);
   }

   public Container getContainer() {
      return this.container;
   }

   private void addChestGrid(Container arg0_m93b6ea38050a066b, int arg1_m93b6ea38050a066b, int arg2_m93b6ea38050a066b) {
      for (int local4_1_m93b6ea38050a066b = 0; local4_1_m93b6ea38050a066b < this.containerRows; local4_1_m93b6ea38050a066b++) {
         for (int local5_2_m93b6ea38050a066b = 0; local5_2_m93b6ea38050a066b < 9; local5_2_m93b6ea38050a066b++) {
            this.addSlot(
               new Slot(
                  arg0_m93b6ea38050a066b,
                  local5_2_m93b6ea38050a066b + local4_1_m93b6ea38050a066b * 9,
                  arg1_m93b6ea38050a066b + local5_2_m93b6ea38050a066b * 18,
                  arg2_m93b6ea38050a066b + local4_1_m93b6ea38050a066b * 18
               )
            );
         }
      }
   }

   @Override
   public boolean stillValid(Player arg0_mfc850b206a109ae7) {
      return this.container.stillValid(arg0_mfc850b206a109ae7);
   }

   @Override
   public void removed(Player arg0_m1f8b4f127bb62ec3) {
      super.removed(arg0_m1f8b4f127bb62ec3);
      this.container.stopOpen(arg0_m1f8b4f127bb62ec3);
   }

   public static ChestMenu fourRows(int arg0_m912c97909571fd02, Inventory arg1_m912c97909571fd02) {
      return new ChestMenu(MenuType.GENERIC_9x4, arg0_m912c97909571fd02, arg1_m912c97909571fd02, 4);
   }
}
