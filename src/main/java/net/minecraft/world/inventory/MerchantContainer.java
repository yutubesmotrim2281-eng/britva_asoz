package net.minecraft.world.inventory;

import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public class MerchantContainer implements Container {
   private final Merchant merchant;
   private final NonNullList<ItemStack> itemStacks = NonNullList.withSize(3, ItemStack.EMPTY);
   @Nullable
   private MerchantOffer activeOffer;
   private int selectionHint;
   private int futureXp;

   @Override
   public void setItem(int arg0_m3ce18c261d71131b, ItemStack arg1_m3ce18c261d71131b) {
      this.itemStacks.set(arg0_m3ce18c261d71131b, arg1_m3ce18c261d71131b);
      arg1_m3ce18c261d71131b.limitSize(this.getMaxStackSize(arg1_m3ce18c261d71131b));
      if (this.isPaymentSlot(arg0_m3ce18c261d71131b)) {
         this.updateSellItem();
      }
   }

   public void setSelectionHint(int arg0_m966de10a79298053) {
      this.selectionHint = arg0_m966de10a79298053;
      this.updateSellItem();
   }

   @Nullable
   public MerchantOffer getActiveOffer() {
      return this.activeOffer;
   }

   public MerchantContainer(Merchant arg0_m044d06cc6bd0d1d8) {
      this.merchant = arg0_m044d06cc6bd0d1d8;
   }

   public int getFutureXp() {
      return this.futureXp;
   }

   @Override
   public void clearContent() {
      this.itemStacks.clear();
   }

   @Override
   public ItemStack removeItem(int arg0_mbbebcf02e1ba9ecc, int arg1_mbbebcf02e1ba9ecc) {
      ItemStack local3_1_mbbebcf02e1ba9ecc = this.itemStacks.get(arg0_mbbebcf02e1ba9ecc);
      if (arg0_mbbebcf02e1ba9ecc == 2 && !local3_1_mbbebcf02e1ba9ecc.isEmpty()) {
         return ContainerHelper.removeItem(this.itemStacks, arg0_mbbebcf02e1ba9ecc, local3_1_mbbebcf02e1ba9ecc.getCount());
      }

      ItemStack local4_3_mbbebcf02e1ba9ecc = ContainerHelper.removeItem(this.itemStacks, arg0_mbbebcf02e1ba9ecc, arg1_mbbebcf02e1ba9ecc);
      if (!local4_3_mbbebcf02e1ba9ecc.isEmpty() && this.isPaymentSlot(arg0_mbbebcf02e1ba9ecc)) {
         this.updateSellItem();
      }

      return local4_3_mbbebcf02e1ba9ecc;
   }

   @Override
   public void setChanged() {
      this.updateSellItem();
   }

   @Override
   public int getContainerSize() {
      return this.itemStacks.size();
   }

   @Override
   public ItemStack getItem(int arg0_m82d16d3d6ac4ce4a) {
      return this.itemStacks.get(arg0_m82d16d3d6ac4ce4a);
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_m8137547139e5e1cb) {
      return ContainerHelper.takeItem(this.itemStacks, arg0_m8137547139e5e1cb);
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack local2_2_m795a69eede205001 : this.itemStacks) {
         if (!local2_2_m795a69eede205001.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private boolean isPaymentSlot(int arg0_m5c9b8ba4c652c0e0) {
      return arg0_m5c9b8ba4c652c0e0 == 0 || arg0_m5c9b8ba4c652c0e0 == 1;
   }

   public void updateSellItem() {
      this.activeOffer = null;
      ItemStack local1_1_m8b3cb84eb8a916a9;
      ItemStack local2_2_m8b3cb84eb8a916a9;
      if (this.itemStacks.get(0).isEmpty()) {
         local1_1_m8b3cb84eb8a916a9 = this.itemStacks.get(1);
         local2_2_m8b3cb84eb8a916a9 = ItemStack.EMPTY;
      } else {
         local1_1_m8b3cb84eb8a916a9 = this.itemStacks.get(0);
         local2_2_m8b3cb84eb8a916a9 = this.itemStacks.get(1);
      }

      if (local1_1_m8b3cb84eb8a916a9.isEmpty()) {
         this.setItem(2, ItemStack.EMPTY);
         this.futureXp = 0;
      } else {
         MerchantOffers local3_7_m8b3cb84eb8a916a9 = this.merchant.getOffers();
         if (!local3_7_m8b3cb84eb8a916a9.isEmpty()) {
            MerchantOffer local4_8_m8b3cb84eb8a916a9 = local3_7_m8b3cb84eb8a916a9.getRecipeFor(
               local1_1_m8b3cb84eb8a916a9, local2_2_m8b3cb84eb8a916a9, this.selectionHint
            );
            if (local4_8_m8b3cb84eb8a916a9 == null || local4_8_m8b3cb84eb8a916a9.isOutOfStock()) {
               this.activeOffer = local4_8_m8b3cb84eb8a916a9;
               local4_8_m8b3cb84eb8a916a9 = local3_7_m8b3cb84eb8a916a9.getRecipeFor(local2_2_m8b3cb84eb8a916a9, local1_1_m8b3cb84eb8a916a9, this.selectionHint);
            }

            if (local4_8_m8b3cb84eb8a916a9 != null && !local4_8_m8b3cb84eb8a916a9.isOutOfStock()) {
               this.activeOffer = local4_8_m8b3cb84eb8a916a9;
               this.setItem(2, local4_8_m8b3cb84eb8a916a9.assemble());
               this.futureXp = local4_8_m8b3cb84eb8a916a9.getXp();
            } else {
               this.setItem(2, ItemStack.EMPTY);
               this.futureXp = 0;
            }
         }

         this.merchant.notifyTradeUpdated(this.getItem(2));
      }
   }

   @Override
   public boolean stillValid(Player arg0_m78f689e3ade9f478) {
      return this.merchant.getTradingPlayer() == arg0_m78f689e3ade9f478;
   }
}
