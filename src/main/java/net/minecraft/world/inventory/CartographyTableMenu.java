package net.minecraft.world.inventory;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class CartographyTableMenu extends AbstractContainerMenu {
   public static final int MAP_SLOT = 0;
   public static final int ADDITIONAL_SLOT = 1;
   public static final int RESULT_SLOT = 2;
   private static final int INV_SLOT_START = 3;
   private static final int INV_SLOT_END = 30;
   private static final int USE_ROW_SLOT_START = 30;
   private static final int USE_ROW_SLOT_END = 39;
   private final ContainerLevelAccess access;
   long lastSoundTime;
   public final Container container = new SimpleContainer(2) {
      @Override
      public void setChanged() {
         CartographyTableMenu.this.slotsChanged(this);
         super.setChanged();
      }
   };
   private final ResultContainer resultContainer = new ResultContainer() {
      @Override
      public void setChanged() {
         CartographyTableMenu.this.slotsChanged(this);
         super.setChanged();
      }
   };

   @Override
   public boolean canTakeItemForPickAll(ItemStack arg0_mc9bb1c741f012e18, Slot arg1_mc9bb1c741f012e18) {
      return arg1_mc9bb1c741f012e18.container != this.resultContainer && super.canTakeItemForPickAll(arg0_mc9bb1c741f012e18, arg1_mc9bb1c741f012e18);
   }

   @Override
   public void slotsChanged(Container arg0_m7eea077a63e04b37) {
      ItemStack local2_1_m7eea077a63e04b37 = this.container.getItem(0);
      ItemStack local3_2_m7eea077a63e04b37 = this.container.getItem(1);
      ItemStack local4_3_m7eea077a63e04b37 = this.resultContainer.getItem(2);
      if (local4_3_m7eea077a63e04b37.isEmpty() || !local2_1_m7eea077a63e04b37.isEmpty() && !local3_2_m7eea077a63e04b37.isEmpty()) {
         if (!local2_1_m7eea077a63e04b37.isEmpty() && !local3_2_m7eea077a63e04b37.isEmpty()) {
            this.setupResultSlot(local2_1_m7eea077a63e04b37, local3_2_m7eea077a63e04b37, local4_3_m7eea077a63e04b37);
         }
      } else {
         this.resultContainer.removeItemNoUpdate(2);
      }
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m092152bcd9e8c1a0, int arg1_m092152bcd9e8c1a0) {
      ItemStack local3_1_m092152bcd9e8c1a0 = ItemStack.EMPTY;
      Slot local4_2_m092152bcd9e8c1a0 = this.slots.get(arg1_m092152bcd9e8c1a0);
      if (local4_2_m092152bcd9e8c1a0 != null && local4_2_m092152bcd9e8c1a0.hasItem()) {
         ItemStack local5_3_m092152bcd9e8c1a0 = local4_2_m092152bcd9e8c1a0.getItem();
         local3_1_m092152bcd9e8c1a0 = local5_3_m092152bcd9e8c1a0.copy();
         if (arg1_m092152bcd9e8c1a0 == 2) {
            local5_3_m092152bcd9e8c1a0.getItem().onCraftedBy(local5_3_m092152bcd9e8c1a0, arg0_m092152bcd9e8c1a0.level(), arg0_m092152bcd9e8c1a0);
            if (!this.moveItemStackTo(local5_3_m092152bcd9e8c1a0, 3, 39, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_m092152bcd9e8c1a0.onQuickCraft(local5_3_m092152bcd9e8c1a0, local3_1_m092152bcd9e8c1a0);
         } else if (arg1_m092152bcd9e8c1a0 != 1 && arg1_m092152bcd9e8c1a0 != 0) {
            if (local5_3_m092152bcd9e8c1a0.has(DataComponents.MAP_ID)) {
               if (!this.moveItemStackTo(local5_3_m092152bcd9e8c1a0, 0, 1, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (!local5_3_m092152bcd9e8c1a0.is(Items.PAPER)
               && !local5_3_m092152bcd9e8c1a0.is(Items.MAP)
               && !local5_3_m092152bcd9e8c1a0.is(Items.GLASS_PANE)) {
               if (arg1_m092152bcd9e8c1a0 >= 3 && arg1_m092152bcd9e8c1a0 < 30) {
                  if (!this.moveItemStackTo(local5_3_m092152bcd9e8c1a0, 30, 39, false)) {
                     return ItemStack.EMPTY;
                  }
               } else if (arg1_m092152bcd9e8c1a0 >= 30 && arg1_m092152bcd9e8c1a0 < 39 && !this.moveItemStackTo(local5_3_m092152bcd9e8c1a0, 3, 30, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (!this.moveItemStackTo(local5_3_m092152bcd9e8c1a0, 1, 2, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_m092152bcd9e8c1a0, 3, 39, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_m092152bcd9e8c1a0.isEmpty()) {
            local4_2_m092152bcd9e8c1a0.setByPlayer(ItemStack.EMPTY);
         }

         local4_2_m092152bcd9e8c1a0.setChanged();
         if (local5_3_m092152bcd9e8c1a0.getCount() == local3_1_m092152bcd9e8c1a0.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_m092152bcd9e8c1a0.onTake(arg0_m092152bcd9e8c1a0, local5_3_m092152bcd9e8c1a0);
         this.broadcastChanges();
      }

      return local3_1_m092152bcd9e8c1a0;
   }

   public CartographyTableMenu(int arg0_m87e8ca98d24c8d8d, Inventory arg1_m87e8ca98d24c8d8d) {
      this(arg0_m87e8ca98d24c8d8d, arg1_m87e8ca98d24c8d8d, ContainerLevelAccess.NULL);
   }

   @Override
   public void removed(Player arg0_m098caffc8ec713c0) {
      super.removed(arg0_m098caffc8ec713c0);
      this.resultContainer.removeItemNoUpdate(2);
      this.access.execute((arg1_m3fa1b2d90380a4ac, arg2_m3fa1b2d90380a4ac) -> this.clearContainer(arg0_m098caffc8ec713c0, this.container));
   }

   private void setupResultSlot(ItemStack arg0_m9d0548452f55f9dd, ItemStack arg1_m9d0548452f55f9dd, ItemStack arg2_m9d0548452f55f9dd) {
      this.access.execute((arg3_m13556b3754977fce, arg4_m13556b3754977fce) -> {
         MapItemSavedData local6_1_m13556b3754977fce = MapItem.getSavedData(arg0_m9d0548452f55f9dd, arg3_m13556b3754977fce);
         if (local6_1_m13556b3754977fce != null) {
            ItemStack local7_2_m13556b3754977fce;
            if (arg1_m9d0548452f55f9dd.is(Items.PAPER) && !local6_1_m13556b3754977fce.locked && local6_1_m13556b3754977fce.scale < 4) {
               local7_2_m13556b3754977fce = arg0_m9d0548452f55f9dd.copyWithCount(1);
               local7_2_m13556b3754977fce.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.SCALE);
               this.broadcastChanges();
            } else if (arg1_m9d0548452f55f9dd.is(Items.GLASS_PANE) && !local6_1_m13556b3754977fce.locked) {
               local7_2_m13556b3754977fce = arg0_m9d0548452f55f9dd.copyWithCount(1);
               local7_2_m13556b3754977fce.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.LOCK);
               this.broadcastChanges();
            } else {
               if (!arg1_m9d0548452f55f9dd.is(Items.MAP)) {
                  this.resultContainer.removeItemNoUpdate(2);
                  this.broadcastChanges();
                  return;
               }

               local7_2_m13556b3754977fce = arg0_m9d0548452f55f9dd.copyWithCount(2);
               this.broadcastChanges();
            }

            if (!ItemStack.matches(local7_2_m13556b3754977fce, arg2_m9d0548452f55f9dd)) {
               this.resultContainer.setItem(2, local7_2_m13556b3754977fce);
               this.broadcastChanges();
            }
         }
      });
   }

   public CartographyTableMenu(int arg0_mf0b6d931993ef3d1, Inventory arg1_mf0b6d931993ef3d1, final ContainerLevelAccess arg2_mf0b6d931993ef3d1) {
      super(MenuType.CARTOGRAPHY_TABLE, arg0_mf0b6d931993ef3d1);
      this.access = arg2_mf0b6d931993ef3d1;
      this.addSlot(new Slot(this.container, 0, 15, 15) {
         @Override
         public boolean mayPlace(ItemStack arg0_m68978d39e400cbc6) {
            return arg0_m68978d39e400cbc6.has(DataComponents.MAP_ID);
         }
      });
      this.addSlot(new Slot(this.container, 1, 15, 52) {
         @Override
         public boolean mayPlace(ItemStack arg0_m0e9cedcdc139582f) {
            return arg0_m0e9cedcdc139582f.is(Items.PAPER) || arg0_m0e9cedcdc139582f.is(Items.MAP) || arg0_m0e9cedcdc139582f.is(Items.GLASS_PANE);
         }
      });
      this.addSlot(
         new Slot(this.resultContainer, 2, 145, 39) {
            @Override
            public boolean mayPlace(ItemStack arg0_mbb74704ae295a456) {
               return false;
            }

            @Override
            public void onTake(Player arg0_mc9791b50cfabd99d, ItemStack arg1_mc9791b50cfabd99d) {
               CartographyTableMenu.this.slots.get(0).remove(1);
               CartographyTableMenu.this.slots.get(1).remove(1);
               arg1_mc9791b50cfabd99d.getItem().onCraftedBy(arg1_mc9791b50cfabd99d, arg0_mc9791b50cfabd99d.level(), arg0_mc9791b50cfabd99d);
               arg2_mf0b6d931993ef3d1.execute(
                  (arg0_m678f8b50fb40cf3f, arg1_m678f8b50fb40cf3f) -> {
                     long local3_1_m678f8b50fb40cf3f = arg0_m678f8b50fb40cf3f.getGameTime();
                     if (CartographyTableMenu.this.lastSoundTime != local3_1_m678f8b50fb40cf3f) {
                        arg0_m678f8b50fb40cf3f.playSound(
                           (Player)null, arg1_m678f8b50fb40cf3f, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F
                        );
                        CartographyTableMenu.this.lastSoundTime = local3_1_m678f8b50fb40cf3f;
                     }
                  }
               );
               super.onTake(arg0_mc9791b50cfabd99d, arg1_mc9791b50cfabd99d);
            }
         }
      );
      this.addStandardInventorySlots(arg1_mf0b6d931993ef3d1, 8, 84);
   }

   @Override
   public boolean stillValid(Player arg0_m3c008136aaf01d76) {
      return stillValid(this.access, arg0_m3c008136aaf01d76, Blocks.CARTOGRAPHY_TABLE);
   }
}
