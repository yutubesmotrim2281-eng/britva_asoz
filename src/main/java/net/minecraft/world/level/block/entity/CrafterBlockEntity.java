package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CrafterBlockEntity extends RandomizableContainerBlockEntity implements CraftingContainer {
   public static final int CONTAINER_WIDTH = 3;
   public static final int CONTAINER_HEIGHT = 3;
   public static final int CONTAINER_SIZE = 9;
   public static final int SLOT_DISABLED = 1;
   public static final int SLOT_ENABLED = 0;
   public static final int DATA_TRIGGERED = 9;
   public static final int NUM_DATA = 10;
   private NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
   private int craftingTicksRemaining = 0;
   protected final ContainerData containerData = new ContainerData() {
      private final int[] slotStates = new int[9];
      private int triggered = 0;

      @Override
      public void set(int arg0_mce12021415b1e336, int arg1_mce12021415b1e336) {
         if (arg0_mce12021415b1e336 == 9) {
            this.triggered = arg1_mce12021415b1e336;
         } else {
            this.slotStates[arg0_mce12021415b1e336] = arg1_mce12021415b1e336;
         }
      }

      @Override
      public int get(int arg0_m5ef98cdddb8dd3d5) {
         return arg0_m5ef98cdddb8dd3d5 == 9 ? this.triggered : this.slotStates[arg0_m5ef98cdddb8dd3d5];
      }

      @Override
      public int getCount() {
         return 10;
      }
   };

   @Override
   public int getContainerSize() {
      return 9;
   }

   @Override
   public int getWidth() {
      return 3;
   }

   @Override
   public boolean stillValid(Player arg0_m61e0e5a8ba3008c7) {
      return Container.stillValidBlockEntity(this, arg0_m61e0e5a8ba3008c7);
   }

   @VisibleForTesting
   public boolean isTriggered() {
      return this.containerData.get(9) == 1;
   }

   @Override
   public void setItem(int arg0_madb13acb6cd502d2, ItemStack arg1_madb13acb6cd502d2) {
      if (this.isSlotDisabled(arg0_madb13acb6cd502d2)) {
         this.setSlotState(arg0_madb13acb6cd502d2, true);
      }

      super.setItem(arg0_madb13acb6cd502d2, arg1_madb13acb6cd502d2);
   }

   public void setTriggered(boolean arg0_m1dfa0548705a078c) {
      this.containerData.set(9, arg0_m1dfa0548705a078c ? 1 : 0);
   }

   public CrafterBlockEntity(BlockPos arg0_m22cf526b13793c18, BlockState arg1_m22cf526b13793c18) {
      super(BlockEntityType.CRAFTER, arg0_m22cf526b13793c18, arg1_m22cf526b13793c18);
   }

   @Override
   protected void setItems(NonNullList<ItemStack> arg0_md2a873241ec2b32a) {
      this.items = arg0_md2a873241ec2b32a;
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.crafter");
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack local2_2_madc164c97888ebcc : this.items) {
         if (!local2_2_madc164c97888ebcc.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public void setCraftingTicksRemaining(int arg0_m8bc5a315c34419d4) {
      this.craftingTicksRemaining = arg0_m8bc5a315c34419d4;
   }

   public static void serverTick(
      Level arg0_m7137bfae7749dee7, BlockPos arg1_m7137bfae7749dee7, BlockState arg2_m7137bfae7749dee7, CrafterBlockEntity arg3_m7137bfae7749dee7
   ) {
      int local4_1_m7137bfae7749dee7 = arg3_m7137bfae7749dee7.craftingTicksRemaining - 1;
      if (local4_1_m7137bfae7749dee7 >= 0) {
         arg3_m7137bfae7749dee7.craftingTicksRemaining = local4_1_m7137bfae7749dee7;
         if (local4_1_m7137bfae7749dee7 == 0) {
            arg0_m7137bfae7749dee7.setBlock(arg1_m7137bfae7749dee7, arg2_m7137bfae7749dee7.setValue(CrafterBlock.CRAFTING, false), 3);
         }
      }
   }

   public int getRedstoneSignal() {
      int local1_1_m71a08b23e491d70a = 0;

      for (int local2_2_m71a08b23e491d70a = 0; local2_2_m71a08b23e491d70a < this.getContainerSize(); local2_2_m71a08b23e491d70a++) {
         ItemStack local3_3_m71a08b23e491d70a = this.getItem(local2_2_m71a08b23e491d70a);
         if (!local3_3_m71a08b23e491d70a.isEmpty() || this.isSlotDisabled(local2_2_m71a08b23e491d70a)) {
            local1_1_m71a08b23e491d70a++;
         }
      }

      return local1_1_m71a08b23e491d70a;
   }

   private void addDisabledSlots(CompoundTag arg0_m765d9383461d45dd) {
      IntList local2_1_m765d9383461d45dd = new IntArrayList();

      for (int local3_2_m765d9383461d45dd = 0; local3_2_m765d9383461d45dd < 9; local3_2_m765d9383461d45dd++) {
         if (this.isSlotDisabled(local3_2_m765d9383461d45dd)) {
            local2_1_m765d9383461d45dd.add(local3_2_m765d9383461d45dd);
         }
      }

      arg0_m765d9383461d45dd.putIntArray("disabled_slots", local2_1_m765d9383461d45dd);
   }

   @Override
   public ItemStack getItem(int arg0_m4825dc412e1566e2) {
      return this.items.get(arg0_m4825dc412e1566e2);
   }

   public void setSlotState(int arg0_m1e63019324e43e11, boolean arg1_m1e63019324e43e11) {
      if (this.slotCanBeDisabled(arg0_m1e63019324e43e11)) {
         this.containerData.set(arg0_m1e63019324e43e11, arg1_m1e63019324e43e11 ? 0 : 1);
         this.setChanged();
      }
   }

   private void addTriggered(CompoundTag arg0_mbdd8e2a3f9ad46da) {
      arg0_mbdd8e2a3f9ad46da.putInt("triggered", this.containerData.get(9));
   }

   @Override
   public boolean canPlaceItem(int arg0_m977e6e1c1b08ea3c, ItemStack arg1_m977e6e1c1b08ea3c) {
      if (this.containerData.get(arg0_m977e6e1c1b08ea3c) == 1) {
         return false;
      } else {
         ItemStack local3_2_m977e6e1c1b08ea3c = this.items.get(arg0_m977e6e1c1b08ea3c);
         int local4_3_m977e6e1c1b08ea3c = local3_2_m977e6e1c1b08ea3c.getCount();
         if (local4_3_m977e6e1c1b08ea3c >= local3_2_m977e6e1c1b08ea3c.getMaxStackSize()) {
            return false;
         } else {
            return local3_2_m977e6e1c1b08ea3c.isEmpty()
               ? true
               : !this.smallerStackExist(local4_3_m977e6e1c1b08ea3c, local3_2_m977e6e1c1b08ea3c, arg0_m977e6e1c1b08ea3c);
         }
      }
   }

   @Override
   public int getHeight() {
      return 3;
   }

   @Override
   public void fillStackedContents(StackedItemContents arg0_mcb0613837afb72c4) {
      for (ItemStack local3_2_mcb0613837afb72c4 : this.items) {
         arg0_mcb0613837afb72c4.accountSimpleStack(local3_2_mcb0613837afb72c4);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m3c88c8018ce8eeb0, HolderLookup.Provider arg1_m3c88c8018ce8eeb0) {
      super.saveAdditional(arg0_m3c88c8018ce8eeb0, arg1_m3c88c8018ce8eeb0);
      arg0_m3c88c8018ce8eeb0.putInt("crafting_ticks_remaining", this.craftingTicksRemaining);
      if (!this.trySaveLootTable(arg0_m3c88c8018ce8eeb0)) {
         ContainerHelper.saveAllItems(arg0_m3c88c8018ce8eeb0, this.items, arg1_m3c88c8018ce8eeb0);
      }

      this.addDisabledSlots(arg0_m3c88c8018ce8eeb0);
      this.addTriggered(arg0_m3c88c8018ce8eeb0);
   }

   private boolean slotCanBeDisabled(int arg0_m99ecf18bd9c42fcc) {
      return arg0_m99ecf18bd9c42fcc > -1 && arg0_m99ecf18bd9c42fcc < 9 && this.items.get(arg0_m99ecf18bd9c42fcc).isEmpty();
   }

   public boolean isSlotDisabled(int arg0_m8fd5d5a7ec93ea6e) {
      return arg0_m8fd5d5a7ec93ea6e >= 0 && arg0_m8fd5d5a7ec93ea6e < 9 ? this.containerData.get(arg0_m8fd5d5a7ec93ea6e) == 1 : false;
   }

   private boolean smallerStackExist(int arg0_m6238e6a45c002b1d, ItemStack arg1_m6238e6a45c002b1d, int arg2_m6238e6a45c002b1d) {
      for (int local4_1_m6238e6a45c002b1d = arg2_m6238e6a45c002b1d + 1; local4_1_m6238e6a45c002b1d < 9; local4_1_m6238e6a45c002b1d++) {
         if (!this.isSlotDisabled(local4_1_m6238e6a45c002b1d)) {
            ItemStack local5_2_m6238e6a45c002b1d = this.getItem(local4_1_m6238e6a45c002b1d);
            if (local5_2_m6238e6a45c002b1d.isEmpty()
               || local5_2_m6238e6a45c002b1d.getCount() < arg0_m6238e6a45c002b1d
                  && ItemStack.isSameItemSameComponents(local5_2_m6238e6a45c002b1d, arg1_m6238e6a45c002b1d)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m2f7807d0aa092ac5, HolderLookup.Provider arg1_m2f7807d0aa092ac5) {
      super.loadAdditional(arg0_m2f7807d0aa092ac5, arg1_m2f7807d0aa092ac5);
      this.craftingTicksRemaining = arg0_m2f7807d0aa092ac5.getInt("crafting_ticks_remaining");
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(arg0_m2f7807d0aa092ac5)) {
         ContainerHelper.loadAllItems(arg0_m2f7807d0aa092ac5, this.items, arg1_m2f7807d0aa092ac5);
      }

      int[] local3_2_m2f7807d0aa092ac5 = arg0_m2f7807d0aa092ac5.getIntArray("disabled_slots");

      for (int local4_3_m2f7807d0aa092ac5 = 0; local4_3_m2f7807d0aa092ac5 < 9; local4_3_m2f7807d0aa092ac5++) {
         this.containerData.set(local4_3_m2f7807d0aa092ac5, 0);
      }

      for (int local7_6_m2f7807d0aa092ac5 : local3_2_m2f7807d0aa092ac5) {
         if (this.slotCanBeDisabled(local7_6_m2f7807d0aa092ac5)) {
            this.containerData.set(local7_6_m2f7807d0aa092ac5, 1);
         }
      }

      this.containerData.set(9, arg0_m2f7807d0aa092ac5.getInt("triggered"));
   }

   @Override
   public NonNullList<ItemStack> getItems() {
      return this.items;
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_m8b9a554868d85c75, Inventory arg1_m8b9a554868d85c75) {
      return new CrafterMenu(arg0_m8b9a554868d85c75, arg1_m8b9a554868d85c75, this, this.containerData);
   }
}
