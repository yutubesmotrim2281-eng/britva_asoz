package net.minecraft.world.item.trading;

import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;

public interface Merchant {
   SoundEvent getNotifyTradeSound();

   void overrideOffers(MerchantOffers var1);

   MerchantOffers getOffers();

   boolean isClientSide();

   boolean stillValid(Player var1);

   @Nullable
   Player getTradingPlayer();

   void setTradingPlayer(@Nullable Player var1);

   default void openTradingScreen(Player arg0_m3f53313ba2656891, Component arg1_m3f53313ba2656891, int arg2_m3f53313ba2656891) {
      OptionalInt local4_1_m3f53313ba2656891 = arg0_m3f53313ba2656891.openMenu(
         new SimpleMenuProvider(
            (arg0_mb1c31d7a621016ba, arg1_mb1c31d7a621016ba, arg2_mb1c31d7a621016ba) -> new MerchantMenu(arg0_mb1c31d7a621016ba, arg1_mb1c31d7a621016ba, this),
            arg1_m3f53313ba2656891
         )
      );
      if (local4_1_m3f53313ba2656891.isPresent()) {
         MerchantOffers local5_2_m3f53313ba2656891 = this.getOffers();
         if (!local5_2_m3f53313ba2656891.isEmpty()) {
            arg0_m3f53313ba2656891.sendMerchantOffers(
               local4_1_m3f53313ba2656891.getAsInt(),
               local5_2_m3f53313ba2656891,
               arg2_m3f53313ba2656891,
               this.getVillagerXp(),
               this.showProgressBar(),
               this.canRestock()
            );
         }
      }
   }

   void notifyTrade(MerchantOffer var1);

   int getVillagerXp();

   boolean showProgressBar();

   void overrideXp(int var1);

   void notifyTradeUpdated(ItemStack var1);

   default boolean canRestock() {
      return false;
   }
}
