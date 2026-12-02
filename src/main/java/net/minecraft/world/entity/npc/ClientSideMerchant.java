package net.minecraft.world.entity.npc;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public class ClientSideMerchant implements Merchant {
   private final Player source;
   private MerchantOffers offers = new MerchantOffers();
   private int xp;

   @Override
   public void overrideOffers(MerchantOffers arg0_mf9b008553bfc5b6c) {
      this.offers = arg0_mf9b008553bfc5b6c;
   }

   @Override
   public void setTradingPlayer(@Nullable Player arg0_m22221e92a8a1358b) {
   }

   @Override
   public int getVillagerXp() {
      return this.xp;
   }

   @Override
   public boolean stillValid(Player arg0_m308790469e2edc3f) {
      return this.source == arg0_m308790469e2edc3f;
   }

   @Override
   public void overrideXp(int arg0_m43d5c30038c8e955) {
      this.xp = arg0_m43d5c30038c8e955;
   }

   @Override
   public boolean isClientSide() {
      return this.source.level().isClientSide;
   }

   @Override
   public void notifyTrade(MerchantOffer arg0_m0b30c733e8e9944b) {
      arg0_m0b30c733e8e9944b.increaseUses();
   }

   @Override
   public boolean showProgressBar() {
      return true;
   }

   public ClientSideMerchant(Player arg0_me3744c61ff608ca6) {
      this.source = arg0_me3744c61ff608ca6;
   }

   @Override
   public SoundEvent getNotifyTradeSound() {
      return SoundEvents.VILLAGER_YES;
   }

   @Override
   public void notifyTradeUpdated(ItemStack arg0_m8822583928dd65df) {
   }

   @Override
   public Player getTradingPlayer() {
      return this.source;
   }

   @Override
   public MerchantOffers getOffers() {
      return this.offers;
   }
}
