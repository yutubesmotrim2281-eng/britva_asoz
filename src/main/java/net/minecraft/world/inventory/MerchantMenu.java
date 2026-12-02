package net.minecraft.world.inventory;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.ClientSideMerchant;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public class MerchantMenu extends AbstractContainerMenu {
   protected static final int PAYMENT1_SLOT = 0;
   protected static final int PAYMENT2_SLOT = 1;
   protected static final int RESULT_SLOT = 2;
   private static final int INV_SLOT_START = 3;
   private static final int INV_SLOT_END = 30;
   private static final int USE_ROW_SLOT_START = 30;
   private static final int USE_ROW_SLOT_END = 39;
   private static final int SELLSLOT1_X = 136;
   private static final int SELLSLOT2_X = 162;
   private static final int BUYSLOT_X = 220;
   private static final int ROW_Y = 37;
   private final Merchant trader;
   private final MerchantContainer tradeContainer;
   private int merchantLevel;
   private boolean showProgressBar;
   private boolean canRestock;

   public int getTraderXp() {
      return this.trader.getVillagerXp();
   }

   @Override
   public void slotsChanged(Container arg0_m562fd9be36ad0bd4) {
      this.tradeContainer.updateSellItem();
      super.slotsChanged(arg0_m562fd9be36ad0bd4);
   }

   @Override
   public boolean canTakeItemForPickAll(ItemStack arg0_mf9b2cf558edb287c, Slot arg1_mf9b2cf558edb287c) {
      return false;
   }

   public boolean canRestock() {
      return this.canRestock;
   }

   public MerchantMenu(int arg0_mc32d4c303def7353, Inventory arg1_mc32d4c303def7353, Merchant arg2_mc32d4c303def7353) {
      super(MenuType.MERCHANT, arg0_mc32d4c303def7353);
      this.trader = arg2_mc32d4c303def7353;
      this.tradeContainer = new MerchantContainer(arg2_mc32d4c303def7353);
      this.addSlot(new Slot(this.tradeContainer, 0, 136, 37));
      this.addSlot(new Slot(this.tradeContainer, 1, 162, 37));
      this.addSlot(new MerchantResultSlot(arg1_mc32d4c303def7353.player, arg2_mc32d4c303def7353, this.tradeContainer, 2, 220, 37));
      this.addStandardInventorySlots(arg1_mc32d4c303def7353, 108, 84);
   }

   public int getTraderLevel() {
      return this.merchantLevel;
   }

   public MerchantOffers getOffers() {
      return this.trader.getOffers();
   }

   public void setSelectionHint(int arg0_m296080bc2dc4f031) {
      this.tradeContainer.setSelectionHint(arg0_m296080bc2dc4f031);
   }

   private void moveFromInventoryToPaymentSlot(int arg0_m0de01f9539bd291a, ItemCost arg1_m0de01f9539bd291a) {
      for (int local3_1_m0de01f9539bd291a = 3; local3_1_m0de01f9539bd291a < 39; local3_1_m0de01f9539bd291a++) {
         ItemStack local4_2_m0de01f9539bd291a = this.slots.get(local3_1_m0de01f9539bd291a).getItem();
         if (!local4_2_m0de01f9539bd291a.isEmpty() && arg1_m0de01f9539bd291a.test(local4_2_m0de01f9539bd291a)) {
            ItemStack local5_3_m0de01f9539bd291a = this.tradeContainer.getItem(arg0_m0de01f9539bd291a);
            if (local5_3_m0de01f9539bd291a.isEmpty() || ItemStack.isSameItemSameComponents(local4_2_m0de01f9539bd291a, local5_3_m0de01f9539bd291a)) {
               int local6_5_m0de01f9539bd291a = local4_2_m0de01f9539bd291a.getMaxStackSize();
               int local7_6_m0de01f9539bd291a = Math.min(
                  local6_5_m0de01f9539bd291a - local5_3_m0de01f9539bd291a.getCount(), local4_2_m0de01f9539bd291a.getCount()
               );
               ItemStack local8_7_m0de01f9539bd291a = local4_2_m0de01f9539bd291a.copyWithCount(
                  local5_3_m0de01f9539bd291a.getCount() + local7_6_m0de01f9539bd291a
               );
               local4_2_m0de01f9539bd291a.shrink(local7_6_m0de01f9539bd291a);
               this.tradeContainer.setItem(arg0_m0de01f9539bd291a, local8_7_m0de01f9539bd291a);
               if (local8_7_m0de01f9539bd291a.getCount() >= local6_5_m0de01f9539bd291a) {
                  break;
               }
            }
         }
      }
   }

   public MerchantMenu(int arg0_m30bea72fc8e9ba45, Inventory arg1_m30bea72fc8e9ba45) {
      this(arg0_m30bea72fc8e9ba45, arg1_m30bea72fc8e9ba45, new ClientSideMerchant(arg1_m30bea72fc8e9ba45.player));
   }

   public void tryMoveItems(int arg0_m25cf45ff382edeba) {
      if (arg0_m25cf45ff382edeba >= 0 && this.getOffers().size() > arg0_m25cf45ff382edeba) {
         ItemStack local2_1_m25cf45ff382edeba = this.tradeContainer.getItem(0);
         if (!local2_1_m25cf45ff382edeba.isEmpty()) {
            if (!this.moveItemStackTo(local2_1_m25cf45ff382edeba, 3, 39, true)) {
               return;
            }

            this.tradeContainer.setItem(0, local2_1_m25cf45ff382edeba);
         }

         ItemStack local3_4_m25cf45ff382edeba = this.tradeContainer.getItem(1);
         if (!local3_4_m25cf45ff382edeba.isEmpty()) {
            if (!this.moveItemStackTo(local3_4_m25cf45ff382edeba, 3, 39, true)) {
               return;
            }

            this.tradeContainer.setItem(1, local3_4_m25cf45ff382edeba);
         }

         if (this.tradeContainer.getItem(0).isEmpty() && this.tradeContainer.getItem(1).isEmpty()) {
            MerchantOffer local4_7_m25cf45ff382edeba = this.getOffers().get(arg0_m25cf45ff382edeba);
            this.moveFromInventoryToPaymentSlot(0, local4_7_m25cf45ff382edeba.getItemCostA());
            local4_7_m25cf45ff382edeba.getItemCostB().ifPresent(arg0_m920e157c8d36cb9d -> this.moveFromInventoryToPaymentSlot(1, arg0_m920e157c8d36cb9d));
         }
      }
   }

   @Override
   public boolean stillValid(Player arg0_mc61886d0b3e4b995) {
      return this.trader.stillValid(arg0_mc61886d0b3e4b995);
   }

   public void setShowProgressBar(boolean arg0_m0a171464fe9acdde) {
      this.showProgressBar = arg0_m0a171464fe9acdde;
   }

   private void playTradeSound() {
      if (!this.trader.isClientSide()) {
         Entity local1_1_m69f24827e646e784 = (Entity)this.trader;
         local1_1_m69f24827e646e784.level()
            .playLocalSound(
               local1_1_m69f24827e646e784.getX(),
               local1_1_m69f24827e646e784.getY(),
               local1_1_m69f24827e646e784.getZ(),
               this.trader.getNotifyTradeSound(),
               SoundSource.NEUTRAL,
               1.0F,
               1.0F,
               false
            );
      }
   }

   public void setCanRestock(boolean arg0_m31af2c1db07b0c0e) {
      this.canRestock = arg0_m31af2c1db07b0c0e;
   }

   public int getFutureTraderXp() {
      return this.tradeContainer.getFutureXp();
   }

   public void setMerchantLevel(int arg0_mc39e847d409a72d0) {
      this.merchantLevel = arg0_mc39e847d409a72d0;
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m00fda90cbec4e5f8, int arg1_m00fda90cbec4e5f8) {
      ItemStack local3_1_m00fda90cbec4e5f8 = ItemStack.EMPTY;
      Slot local4_2_m00fda90cbec4e5f8 = this.slots.get(arg1_m00fda90cbec4e5f8);
      if (local4_2_m00fda90cbec4e5f8 != null && local4_2_m00fda90cbec4e5f8.hasItem()) {
         ItemStack local5_3_m00fda90cbec4e5f8 = local4_2_m00fda90cbec4e5f8.getItem();
         local3_1_m00fda90cbec4e5f8 = local5_3_m00fda90cbec4e5f8.copy();
         if (arg1_m00fda90cbec4e5f8 == 2) {
            if (!this.moveItemStackTo(local5_3_m00fda90cbec4e5f8, 3, 39, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_m00fda90cbec4e5f8.onQuickCraft(local5_3_m00fda90cbec4e5f8, local3_1_m00fda90cbec4e5f8);
            this.playTradeSound();
         } else if (arg1_m00fda90cbec4e5f8 != 0 && arg1_m00fda90cbec4e5f8 != 1) {
            if (arg1_m00fda90cbec4e5f8 >= 3 && arg1_m00fda90cbec4e5f8 < 30) {
               if (!this.moveItemStackTo(local5_3_m00fda90cbec4e5f8, 30, 39, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (arg1_m00fda90cbec4e5f8 >= 30 && arg1_m00fda90cbec4e5f8 < 39 && !this.moveItemStackTo(local5_3_m00fda90cbec4e5f8, 3, 30, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_m00fda90cbec4e5f8, 3, 39, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_m00fda90cbec4e5f8.isEmpty()) {
            local4_2_m00fda90cbec4e5f8.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_m00fda90cbec4e5f8.setChanged();
         }

         if (local5_3_m00fda90cbec4e5f8.getCount() == local3_1_m00fda90cbec4e5f8.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_m00fda90cbec4e5f8.onTake(arg0_m00fda90cbec4e5f8, local5_3_m00fda90cbec4e5f8);
      }

      return local3_1_m00fda90cbec4e5f8;
   }

   @Override
   public void removed(Player arg0_m16cd7c390a801991) {
      super.removed(arg0_m16cd7c390a801991);
      this.trader.setTradingPlayer(null);
      if (!this.trader.isClientSide()) {
         if (!arg0_m16cd7c390a801991.isAlive() || arg0_m16cd7c390a801991 instanceof ServerPlayer && ((ServerPlayer)arg0_m16cd7c390a801991).hasDisconnected()) {
            ItemStack local2_2_m16cd7c390a801991 = this.tradeContainer.removeItemNoUpdate(0);
            if (!local2_2_m16cd7c390a801991.isEmpty()) {
               arg0_m16cd7c390a801991.drop(local2_2_m16cd7c390a801991, false);
            }

            local2_2_m16cd7c390a801991 = this.tradeContainer.removeItemNoUpdate(1);
            if (!local2_2_m16cd7c390a801991.isEmpty()) {
               arg0_m16cd7c390a801991.drop(local2_2_m16cd7c390a801991, false);
            }
         } else if (arg0_m16cd7c390a801991 instanceof ServerPlayer) {
            arg0_m16cd7c390a801991.getInventory().placeItemBackInInventory(this.tradeContainer.removeItemNoUpdate(0));
            arg0_m16cd7c390a801991.getInventory().placeItemBackInInventory(this.tradeContainer.removeItemNoUpdate(1));
         }
      }
   }

   public void setXp(int arg0_m394148465706ebac) {
      this.trader.overrideXp(arg0_m394148465706ebac);
   }

   public void setOffers(MerchantOffers arg0_mf5b203c6b6fb8f38) {
      this.trader.overrideOffers(arg0_mf5b203c6b6fb8f38);
   }

   public boolean showProgressBar() {
      return this.showProgressBar;
   }
}
