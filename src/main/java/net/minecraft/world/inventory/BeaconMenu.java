package net.minecraft.world.inventory;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class BeaconMenu extends AbstractContainerMenu {
   private static final int PAYMENT_SLOT = 0;
   private static final int SLOT_COUNT = 1;
   private static final int DATA_COUNT = 3;
   private static final int INV_SLOT_START = 1;
   private static final int INV_SLOT_END = 28;
   private static final int USE_ROW_SLOT_START = 28;
   private static final int USE_ROW_SLOT_END = 37;
   private static final int NO_EFFECT = 0;
   private final Container beacon = new SimpleContainer(1) {
      @Override
      public int getMaxStackSize() {
         return 1;
      }

      @Override
      public boolean canPlaceItem(int arg0_m36c0945f2410c8cd, ItemStack arg1_m36c0945f2410c8cd) {
         return arg1_m36c0945f2410c8cd.is(ItemTags.BEACON_PAYMENT_ITEMS);
      }
   };
   private final BeaconMenu.PaymentSlot paymentSlot;
   private final ContainerLevelAccess access;
   private final ContainerData beaconData;

   @Override
   public void setData(int arg0_m1ba67de496b94cc0, int arg1_m1ba67de496b94cc0) {
      super.setData(arg0_m1ba67de496b94cc0, arg1_m1ba67de496b94cc0);
      this.broadcastChanges();
   }

   @Nullable
   public Holder<MobEffect> getPrimaryEffect() {
      return decodeEffect(this.beaconData.get(1));
   }

   @Override
   public boolean stillValid(Player arg0_m3b7d180bc575b783) {
      return stillValid(this.access, arg0_m3b7d180bc575b783, Blocks.BEACON);
   }

   public void updateEffects(Optional<Holder<MobEffect>> arg0_m35a9f834ac3e5b54, Optional<Holder<MobEffect>> arg1_m35a9f834ac3e5b54) {
      if (this.paymentSlot.hasItem()) {
         this.beaconData.set(1, encodeEffect(arg0_m35a9f834ac3e5b54.orElse(null)));
         this.beaconData.set(2, encodeEffect(arg1_m35a9f834ac3e5b54.orElse(null)));
         this.paymentSlot.remove(1);
         this.access.execute(Level::blockEntityChanged);
      }
   }

   @Override
   public void removed(Player arg0_m493d5c1b61b9d074) {
      super.removed(arg0_m493d5c1b61b9d074);
      if (!arg0_m493d5c1b61b9d074.level().isClientSide) {
         ItemStack local2_1_m493d5c1b61b9d074 = this.paymentSlot.remove(this.paymentSlot.getMaxStackSize());
         if (!local2_1_m493d5c1b61b9d074.isEmpty()) {
            arg0_m493d5c1b61b9d074.drop(local2_1_m493d5c1b61b9d074, false);
         }
      }
   }

   public static int encodeEffect(@Nullable Holder<MobEffect> arg0_ma46bb294b190c29c) {
      return arg0_ma46bb294b190c29c == null ? 0 : BuiltInRegistries.MOB_EFFECT.asHolderIdMap().getId(arg0_ma46bb294b190c29c) + 1;
   }

   public int getLevels() {
      return this.beaconData.get(0);
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_mfb3dbf56177118ee, int arg1_mfb3dbf56177118ee) {
      ItemStack local3_1_mfb3dbf56177118ee = ItemStack.EMPTY;
      Slot local4_2_mfb3dbf56177118ee = this.slots.get(arg1_mfb3dbf56177118ee);
      if (local4_2_mfb3dbf56177118ee != null && local4_2_mfb3dbf56177118ee.hasItem()) {
         ItemStack local5_3_mfb3dbf56177118ee = local4_2_mfb3dbf56177118ee.getItem();
         local3_1_mfb3dbf56177118ee = local5_3_mfb3dbf56177118ee.copy();
         if (arg1_mfb3dbf56177118ee == 0) {
            if (!this.moveItemStackTo(local5_3_mfb3dbf56177118ee, 1, 37, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_mfb3dbf56177118ee.onQuickCraft(local5_3_mfb3dbf56177118ee, local3_1_mfb3dbf56177118ee);
         } else if (!this.paymentSlot.hasItem() && this.paymentSlot.mayPlace(local5_3_mfb3dbf56177118ee) && local5_3_mfb3dbf56177118ee.getCount() == 1) {
            if (!this.moveItemStackTo(local5_3_mfb3dbf56177118ee, 0, 1, false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_mfb3dbf56177118ee >= 1 && arg1_mfb3dbf56177118ee < 28) {
            if (!this.moveItemStackTo(local5_3_mfb3dbf56177118ee, 28, 37, false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_mfb3dbf56177118ee >= 28 && arg1_mfb3dbf56177118ee < 37) {
            if (!this.moveItemStackTo(local5_3_mfb3dbf56177118ee, 1, 28, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_mfb3dbf56177118ee, 1, 37, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_mfb3dbf56177118ee.isEmpty()) {
            local4_2_mfb3dbf56177118ee.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_mfb3dbf56177118ee.setChanged();
         }

         if (local5_3_mfb3dbf56177118ee.getCount() == local3_1_mfb3dbf56177118ee.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_mfb3dbf56177118ee.onTake(arg0_mfb3dbf56177118ee, local5_3_mfb3dbf56177118ee);
      }

      return local3_1_mfb3dbf56177118ee;
   }

   public boolean hasPayment() {
      return !this.beacon.getItem(0).isEmpty();
   }

   public BeaconMenu(
      int arg0_m9547515eb6c1ed5b, Container arg1_m9547515eb6c1ed5b, ContainerData arg2_m9547515eb6c1ed5b, ContainerLevelAccess arg3_m9547515eb6c1ed5b
   ) {
      super(MenuType.BEACON, arg0_m9547515eb6c1ed5b);
      checkContainerDataCount(arg2_m9547515eb6c1ed5b, 3);
      this.beaconData = arg2_m9547515eb6c1ed5b;
      this.access = arg3_m9547515eb6c1ed5b;
      this.paymentSlot = new BeaconMenu.PaymentSlot(this.beacon, 0, 136, 110);
      this.addSlot(this.paymentSlot);
      this.addDataSlots(arg2_m9547515eb6c1ed5b);
      this.addStandardInventorySlots(arg1_m9547515eb6c1ed5b, 36, 137);
   }

   public BeaconMenu(int arg0_m7a030ad998d08bd6, Container arg1_m7a030ad998d08bd6) {
      this(arg0_m7a030ad998d08bd6, arg1_m7a030ad998d08bd6, new SimpleContainerData(3), ContainerLevelAccess.NULL);
   }

   @Nullable
   public static Holder<MobEffect> decodeEffect(int arg0_mad8db35c9206ff61) {
      return arg0_mad8db35c9206ff61 == 0 ? null : BuiltInRegistries.MOB_EFFECT.asHolderIdMap().byId(arg0_mad8db35c9206ff61 - 1);
   }

   @Nullable
   public Holder<MobEffect> getSecondaryEffect() {
      return decodeEffect(this.beaconData.get(2));
   }

   static class PaymentSlot extends Slot {
      @Override
      public int getMaxStackSize() {
         return 1;
      }

      public PaymentSlot(Container arg0_md466c8476ab65e53, int arg1_md466c8476ab65e53, int arg2_md466c8476ab65e53, int arg3_md466c8476ab65e53) {
         super(arg0_md466c8476ab65e53, arg1_md466c8476ab65e53, arg2_md466c8476ab65e53, arg3_md466c8476ab65e53);
      }

      @Override
      public boolean mayPlace(ItemStack arg0_m439d17daf82be2b5) {
         return arg0_m439d17daf82be2b5.is(ItemTags.BEACON_PAYMENT_ITEMS);
      }
   }
}
