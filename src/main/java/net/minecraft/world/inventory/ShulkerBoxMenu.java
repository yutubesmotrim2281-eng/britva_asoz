package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ShulkerBoxMenu extends AbstractContainerMenu {
   private static final int CONTAINER_SIZE = 27;
   private final Container container;

   @Override
   public void removed(Player arg0_m8116d34d75e0b8f0) {
      super.removed(arg0_m8116d34d75e0b8f0);
      this.container.stopOpen(arg0_m8116d34d75e0b8f0);
   }

   public ShulkerBoxMenu(int arg0_mee8449e94e57d605, Inventory arg1_mee8449e94e57d605, Container arg2_mee8449e94e57d605) {
      super(MenuType.SHULKER_BOX, arg0_mee8449e94e57d605);
      checkContainerSize(arg2_mee8449e94e57d605, 27);
      this.container = arg2_mee8449e94e57d605;
      arg2_mee8449e94e57d605.startOpen(arg1_mee8449e94e57d605.player);
      int local4_1_mee8449e94e57d605 = 3;
      int local5_2_mee8449e94e57d605 = 9;

      for (int local6_3_mee8449e94e57d605 = 0; local6_3_mee8449e94e57d605 < 3; local6_3_mee8449e94e57d605++) {
         for (int local7_4_mee8449e94e57d605 = 0; local7_4_mee8449e94e57d605 < 9; local7_4_mee8449e94e57d605++) {
            this.addSlot(
               new ShulkerBoxSlot(
                  arg2_mee8449e94e57d605,
                  local7_4_mee8449e94e57d605 + local6_3_mee8449e94e57d605 * 9,
                  8 + local7_4_mee8449e94e57d605 * 18,
                  18 + local6_3_mee8449e94e57d605 * 18
               )
            );
         }
      }

      this.addStandardInventorySlots(arg1_mee8449e94e57d605, 8, 84);
   }

   public ShulkerBoxMenu(int arg0_m92569788ab338cbb, Inventory arg1_m92569788ab338cbb) {
      this(arg0_m92569788ab338cbb, arg1_m92569788ab338cbb, new SimpleContainer(27));
   }

   @Override
   public boolean stillValid(Player arg0_m01205507d7d9e394) {
      return this.container.stillValid(arg0_m01205507d7d9e394);
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_mc1758a9e54c75c17, int arg1_mc1758a9e54c75c17) {
      ItemStack local3_1_mc1758a9e54c75c17 = ItemStack.EMPTY;
      Slot local4_2_mc1758a9e54c75c17 = this.slots.get(arg1_mc1758a9e54c75c17);
      if (local4_2_mc1758a9e54c75c17 != null && local4_2_mc1758a9e54c75c17.hasItem()) {
         ItemStack local5_3_mc1758a9e54c75c17 = local4_2_mc1758a9e54c75c17.getItem();
         local3_1_mc1758a9e54c75c17 = local5_3_mc1758a9e54c75c17.copy();
         if (arg1_mc1758a9e54c75c17 < this.container.getContainerSize()) {
            if (!this.moveItemStackTo(local5_3_mc1758a9e54c75c17, this.container.getContainerSize(), this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_mc1758a9e54c75c17, 0, this.container.getContainerSize(), false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_mc1758a9e54c75c17.isEmpty()) {
            local4_2_mc1758a9e54c75c17.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_mc1758a9e54c75c17.setChanged();
         }
      }

      return local3_1_mc1758a9e54c75c17;
   }
}
