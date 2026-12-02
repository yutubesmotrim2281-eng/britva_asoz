package net.minecraft.world.inventory;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.CrafterBlock;

public class CrafterMenu extends AbstractContainerMenu implements ContainerListener {
   protected static final int SLOT_COUNT = 9;
   private static final int INV_SLOT_START = 9;
   private static final int INV_SLOT_END = 36;
   private static final int USE_ROW_SLOT_START = 36;
   private static final int USE_ROW_SLOT_END = 45;
   private final ResultContainer resultContainer = new ResultContainer();
   private final ContainerData containerData;
   private final Player player;
   private final CraftingContainer container;

   private void refreshRecipeResult() {
      if (this.player instanceof ServerPlayer local1_1_m37ee7156987bfde9) {
         ServerLevel local2_2_m37ee7156987bfde9 = local1_1_m37ee7156987bfde9.serverLevel();
         CraftingInput local3_3_m37ee7156987bfde9 = this.container.asCraftInput();
         ItemStack local4_4_m37ee7156987bfde9 = CrafterBlock.getPotentialResults(local2_2_m37ee7156987bfde9, local3_3_m37ee7156987bfde9)
            .map(arg2_m334a02f5f12e54ce -> arg2_m334a02f5f12e54ce.value().assemble(local3_3_m37ee7156987bfde9, local2_2_m37ee7156987bfde9.registryAccess()))
            .orElse(ItemStack.EMPTY);
         this.resultContainer.setItem(0, local4_4_m37ee7156987bfde9);
      }
   }

   public Container getContainer() {
      return this.container;
   }

   @Override
   public void slotChanged(AbstractContainerMenu arg0_ma98b627caa23d435, int arg1_ma98b627caa23d435, ItemStack arg2_ma98b627caa23d435) {
      this.refreshRecipeResult();
   }

   @Override
   public void dataChanged(AbstractContainerMenu arg0_mf66bb24950bd7361, int arg1_mf66bb24950bd7361, int arg2_mf66bb24950bd7361) {
   }

   private void addSlots(Inventory arg0_ma5389832eb81b360) {
      for (int local2_1_ma5389832eb81b360 = 0; local2_1_ma5389832eb81b360 < 3; local2_1_ma5389832eb81b360++) {
         for (int local3_2_ma5389832eb81b360 = 0; local3_2_ma5389832eb81b360 < 3; local3_2_ma5389832eb81b360++) {
            int local4_3_ma5389832eb81b360 = local3_2_ma5389832eb81b360 + local2_1_ma5389832eb81b360 * 3;
            this.addSlot(
               new CrafterSlot(this.container, local4_3_ma5389832eb81b360, 26 + local3_2_ma5389832eb81b360 * 18, 17 + local2_1_ma5389832eb81b360 * 18, this)
            );
         }
      }

      this.addStandardInventorySlots(arg0_ma5389832eb81b360, 8, 84);
      this.addSlot(new NonInteractiveResultSlot(this.resultContainer, 0, 134, 35));
      this.addDataSlots(this.containerData);
      this.refreshRecipeResult();
   }

   public CrafterMenu(int arg0_m5a803a3fd284f8a0, Inventory arg1_m5a803a3fd284f8a0) {
      super(MenuType.CRAFTER_3x3, arg0_m5a803a3fd284f8a0);
      this.player = arg1_m5a803a3fd284f8a0.player;
      this.containerData = new SimpleContainerData(10);
      this.container = new TransientCraftingContainer(this, 3, 3);
      this.addSlots(arg1_m5a803a3fd284f8a0);
   }

   @Override
   public boolean stillValid(Player arg0_m5327c9c10678029d) {
      return this.container.stillValid(arg0_m5327c9c10678029d);
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m10cec65cf4566da0, int arg1_m10cec65cf4566da0) {
      ItemStack local3_1_m10cec65cf4566da0 = ItemStack.EMPTY;
      Slot local4_2_m10cec65cf4566da0 = this.slots.get(arg1_m10cec65cf4566da0);
      if (local4_2_m10cec65cf4566da0 != null && local4_2_m10cec65cf4566da0.hasItem()) {
         ItemStack local5_3_m10cec65cf4566da0 = local4_2_m10cec65cf4566da0.getItem();
         local3_1_m10cec65cf4566da0 = local5_3_m10cec65cf4566da0.copy();
         if (arg1_m10cec65cf4566da0 < 9) {
            if (!this.moveItemStackTo(local5_3_m10cec65cf4566da0, 9, 45, true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_m10cec65cf4566da0, 0, 9, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_m10cec65cf4566da0.isEmpty()) {
            local4_2_m10cec65cf4566da0.set(ItemStack.EMPTY);
         } else {
            local4_2_m10cec65cf4566da0.setChanged();
         }

         if (local5_3_m10cec65cf4566da0.getCount() == local3_1_m10cec65cf4566da0.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_m10cec65cf4566da0.onTake(arg0_m10cec65cf4566da0, local5_3_m10cec65cf4566da0);
      }

      return local3_1_m10cec65cf4566da0;
   }

   public void setSlotState(int arg0_m271ff1055b9be7e2, boolean arg1_m271ff1055b9be7e2) {
      CrafterSlot local3_1_m271ff1055b9be7e2 = (CrafterSlot)this.getSlot(arg0_m271ff1055b9be7e2);
      this.containerData.set(local3_1_m271ff1055b9be7e2.index, arg1_m271ff1055b9be7e2 ? 0 : 1);
      this.broadcastChanges();
   }

   public boolean isPowered() {
      return this.containerData.get(9) == 1;
   }

   public CrafterMenu(
      int arg0_mc7b278466be62d33, Inventory arg1_mc7b278466be62d33, CraftingContainer arg2_mc7b278466be62d33, ContainerData arg3_mc7b278466be62d33
   ) {
      super(MenuType.CRAFTER_3x3, arg0_mc7b278466be62d33);
      this.player = arg1_mc7b278466be62d33.player;
      this.containerData = arg3_mc7b278466be62d33;
      this.container = arg2_mc7b278466be62d33;
      checkContainerSize(arg2_mc7b278466be62d33, 9);
      arg2_mc7b278466be62d33.startOpen(arg1_mc7b278466be62d33.player);
      this.addSlots(arg1_mc7b278466be62d33);
      this.addSlotListener(this);
   }

   public boolean isSlotDisabled(int arg0_m0a6b5413a529c434) {
      return arg0_m0a6b5413a529c434 > -1 && arg0_m0a6b5413a529c434 < 9 ? this.containerData.get(arg0_m0a6b5413a529c434) == 1 : false;
   }
}
