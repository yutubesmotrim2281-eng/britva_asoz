package net.minecraft.world.inventory;

import javax.annotation.Nullable;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ItemCombinerMenu extends AbstractContainerMenu {
   private static final int INVENTORY_SLOTS_PER_ROW = 9;
   private static final int INVENTORY_ROWS = 3;
   private static final int INPUT_SLOT_START = 0;
   protected final ContainerLevelAccess access;
   protected final Player player;
   protected final Container inputSlots;
   protected final ResultContainer resultSlots = new ResultContainer() {
      @Override
      public void setChanged() {
         ItemCombinerMenu.this.slotsChanged(this);
      }
   };
   private final int resultSlotIndex;

   private int getUseRowStart() {
      return this.getInventorySlotEnd();
   }

   protected boolean mayPickup(Player arg0_m0c362c6e30b06ec3, boolean arg1_m0c362c6e30b06ec3) {
      return true;
   }

   @Override
   public void removed(Player arg0_m5e457630d71c0e8b) {
      super.removed(arg0_m5e457630d71c0e8b);
      this.access.execute((arg1_mefc12852a5923288, arg2_mefc12852a5923288) -> this.clearContainer(arg0_m5e457630d71c0e8b, this.inputSlots));
   }

   public int getResultSlot() {
      return this.resultSlotIndex;
   }

   private int getInventorySlotEnd() {
      return this.getInventorySlotStart() + 27;
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m7d91d9dc3a071528, int arg1_m7d91d9dc3a071528) {
      ItemStack local3_1_m7d91d9dc3a071528 = ItemStack.EMPTY;
      Slot local4_2_m7d91d9dc3a071528 = this.slots.get(arg1_m7d91d9dc3a071528);
      if (local4_2_m7d91d9dc3a071528 != null && local4_2_m7d91d9dc3a071528.hasItem()) {
         ItemStack local5_3_m7d91d9dc3a071528 = local4_2_m7d91d9dc3a071528.getItem();
         local3_1_m7d91d9dc3a071528 = local5_3_m7d91d9dc3a071528.copy();
         int local6_4_m7d91d9dc3a071528 = this.getInventorySlotStart();
         int local7_5_m7d91d9dc3a071528 = this.getUseRowEnd();
         if (arg1_m7d91d9dc3a071528 == this.getResultSlot()) {
            if (!this.moveItemStackTo(local5_3_m7d91d9dc3a071528, local6_4_m7d91d9dc3a071528, local7_5_m7d91d9dc3a071528, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_m7d91d9dc3a071528.onQuickCraft(local5_3_m7d91d9dc3a071528, local3_1_m7d91d9dc3a071528);
         } else if (arg1_m7d91d9dc3a071528 >= 0 && arg1_m7d91d9dc3a071528 < this.getResultSlot()) {
            if (!this.moveItemStackTo(local5_3_m7d91d9dc3a071528, local6_4_m7d91d9dc3a071528, local7_5_m7d91d9dc3a071528, false)) {
               return ItemStack.EMPTY;
            }
         } else if (this.canMoveIntoInputSlots(local5_3_m7d91d9dc3a071528)
            && arg1_m7d91d9dc3a071528 >= this.getInventorySlotStart()
            && arg1_m7d91d9dc3a071528 < this.getUseRowEnd()) {
            if (!this.moveItemStackTo(local5_3_m7d91d9dc3a071528, 0, this.getResultSlot(), false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_m7d91d9dc3a071528 >= this.getInventorySlotStart() && arg1_m7d91d9dc3a071528 < this.getInventorySlotEnd()) {
            if (!this.moveItemStackTo(local5_3_m7d91d9dc3a071528, this.getUseRowStart(), this.getUseRowEnd(), false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_m7d91d9dc3a071528 >= this.getUseRowStart()
            && arg1_m7d91d9dc3a071528 < this.getUseRowEnd()
            && !this.moveItemStackTo(local5_3_m7d91d9dc3a071528, this.getInventorySlotStart(), this.getInventorySlotEnd(), false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_m7d91d9dc3a071528.isEmpty()) {
            local4_2_m7d91d9dc3a071528.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_m7d91d9dc3a071528.setChanged();
         }

         if (local5_3_m7d91d9dc3a071528.getCount() == local3_1_m7d91d9dc3a071528.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_m7d91d9dc3a071528.onTake(arg0_m7d91d9dc3a071528, local5_3_m7d91d9dc3a071528);
      }

      return local3_1_m7d91d9dc3a071528;
   }

   private SimpleContainer createContainer(int arg0_m338bb0442762a200) {
      return new SimpleContainer(arg0_m338bb0442762a200) {
         @Override
         public void setChanged() {
            super.setChanged();
            ItemCombinerMenu.this.slotsChanged(this);
         }
      };
   }

   public abstract void createResult();

   private int getInventorySlotStart() {
      return this.getResultSlot() + 1;
   }

   protected abstract void onTake(Player var1, ItemStack var2);

   private void createResultSlot(ItemCombinerMenuSlotDefinition arg0_meb9e6e1598d2ffe7) {
      this.addSlot(
         new Slot(
            this.resultSlots,
            arg0_meb9e6e1598d2ffe7.getResultSlot().slotIndex(),
            arg0_meb9e6e1598d2ffe7.getResultSlot().x(),
            arg0_meb9e6e1598d2ffe7.getResultSlot().y()
         ) {
            @Override
            public boolean mayPlace(ItemStack arg0_m8983a90921e303b2) {
               return false;
            }

            @Override
            public void onTake(Player arg0_m8b00507f52327aef, ItemStack arg1_m8b00507f52327aef) {
               ItemCombinerMenu.this.onTake(arg0_m8b00507f52327aef, arg1_m8b00507f52327aef);
            }

            @Override
            public boolean mayPickup(Player arg0_mfacc55f65ad9880c) {
               return ItemCombinerMenu.this.mayPickup(arg0_mfacc55f65ad9880c, this.hasItem());
            }
         }
      );
   }

   protected abstract boolean isValidBlock(BlockState var1);

   protected boolean canMoveIntoInputSlots(ItemStack arg0_mf7a394a88c2b3fdd) {
      return true;
   }

   @Override
   public void slotsChanged(Container arg0_m5f97b407957895d3) {
      super.slotsChanged(arg0_m5f97b407957895d3);
      if (arg0_m5f97b407957895d3 == this.inputSlots) {
         this.createResult();
      }
   }

   private void createInputSlots(ItemCombinerMenuSlotDefinition arg0_m65505caaa63d3dc6) {
      for (final ItemCombinerMenuSlotDefinition.SlotDefinition local3_2_m65505caaa63d3dc6 : arg0_m65505caaa63d3dc6.getSlots()) {
         this.addSlot(new Slot(this.inputSlots, local3_2_m65505caaa63d3dc6.slotIndex(), local3_2_m65505caaa63d3dc6.x(), local3_2_m65505caaa63d3dc6.y()) {
            @Override
            public boolean mayPlace(ItemStack arg0_m4623c578b6b9d88f) {
               return local3_2_m65505caaa63d3dc6.mayPlace().test(arg0_m4623c578b6b9d88f);
            }
         });
      }
   }

   @Override
   public boolean stillValid(Player arg0_m136cf5994c52ecc6) {
      return this.access
         .evaluate(
            (arg1_me56950a2757fdc87, arg2_me56950a2757fdc87) -> !this.isValidBlock(arg1_me56950a2757fdc87.getBlockState(arg2_me56950a2757fdc87))
               ? false
               : arg0_m136cf5994c52ecc6.canInteractWithBlock(arg2_me56950a2757fdc87, 4.0),
            true
         );
   }

   private int getUseRowEnd() {
      return this.getUseRowStart() + 9;
   }

   public ItemCombinerMenu(
      @Nullable MenuType<?> arg0_m48bec015bc4069d1,
      int arg1_m48bec015bc4069d1,
      Inventory arg2_m48bec015bc4069d1,
      ContainerLevelAccess arg3_m48bec015bc4069d1,
      ItemCombinerMenuSlotDefinition arg4_m48bec015bc4069d1
   ) {
      super(arg0_m48bec015bc4069d1, arg1_m48bec015bc4069d1);
      this.access = arg3_m48bec015bc4069d1;
      this.player = arg2_m48bec015bc4069d1.player;
      this.inputSlots = this.createContainer(arg4_m48bec015bc4069d1.getNumOfInputSlots());
      this.resultSlotIndex = arg4_m48bec015bc4069d1.getResultSlotIndex();
      this.createInputSlots(arg4_m48bec015bc4069d1);
      this.createResultSlot(arg4_m48bec015bc4069d1);
      this.addStandardInventorySlots(arg2_m48bec015bc4069d1, 8, 84);
   }
}
