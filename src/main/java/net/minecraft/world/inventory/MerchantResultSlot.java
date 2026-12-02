package net.minecraft.world.inventory;

import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;

public class MerchantResultSlot extends Slot {
   private final MerchantContainer slots;
   private final Player player;
   private int removeCount;
   private final Merchant merchant;

   @Override
   public boolean mayPlace(ItemStack arg0_me28a40f67dc7f152) {
      return false;
   }

   @Override
   protected void onQuickCraft(ItemStack arg0_m550b1cc9739600f4, int arg1_m550b1cc9739600f4) {
      this.removeCount += arg1_m550b1cc9739600f4;
      this.checkTakeAchievements(arg0_m550b1cc9739600f4);
   }

   public MerchantResultSlot(
      Player arg0_mfbccfecd88692452,
      Merchant arg1_mfbccfecd88692452,
      MerchantContainer arg2_mfbccfecd88692452,
      int arg3_mfbccfecd88692452,
      int arg4_mfbccfecd88692452,
      int arg5_mfbccfecd88692452
   ) {
      super(arg2_mfbccfecd88692452, arg3_mfbccfecd88692452, arg4_mfbccfecd88692452, arg5_mfbccfecd88692452);
      this.player = arg0_mfbccfecd88692452;
      this.merchant = arg1_mfbccfecd88692452;
      this.slots = arg2_mfbccfecd88692452;
   }

   @Override
   public ItemStack remove(int arg0_m3169ba6c839cabf4) {
      if (this.hasItem()) {
         this.removeCount = this.removeCount + Math.min(arg0_m3169ba6c839cabf4, this.getItem().getCount());
      }

      return super.remove(arg0_m3169ba6c839cabf4);
   }

   @Override
   protected void checkTakeAchievements(ItemStack arg0_mcfe2c4dac1d29042) {
      arg0_mcfe2c4dac1d29042.onCraftedBy(this.player.level(), this.player, this.removeCount);
      this.removeCount = 0;
   }

   @Override
   public void onTake(Player arg0_md78796fa0b538e76, ItemStack arg1_md78796fa0b538e76) {
      this.checkTakeAchievements(arg1_md78796fa0b538e76);
      MerchantOffer local3_1_md78796fa0b538e76 = this.slots.getActiveOffer();
      if (local3_1_md78796fa0b538e76 != null) {
         ItemStack local4_2_md78796fa0b538e76 = this.slots.getItem(0);
         ItemStack local5_3_md78796fa0b538e76 = this.slots.getItem(1);
         if (local3_1_md78796fa0b538e76.take(local4_2_md78796fa0b538e76, local5_3_md78796fa0b538e76)
            || local3_1_md78796fa0b538e76.take(local5_3_md78796fa0b538e76, local4_2_md78796fa0b538e76)) {
            this.merchant.notifyTrade(local3_1_md78796fa0b538e76);
            arg0_md78796fa0b538e76.awardStat(Stats.TRADED_WITH_VILLAGER);
            this.slots.setItem(0, local4_2_md78796fa0b538e76);
            this.slots.setItem(1, local5_3_md78796fa0b538e76);
         }

         this.merchant.overrideXp(this.merchant.getVillagerXp() + local3_1_md78796fa0b538e76.getXp());
      }
   }
}
