package net.minecraft.world.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SpyglassItem extends Item {
   public static final int USE_DURATION = 1200;
   public static final float ZOOM_FOV_MODIFIER = 0.1F;

   @Override
   public InteractionResult use(Level arg0_m2f58b18bebe59229, Player arg1_m2f58b18bebe59229, InteractionHand arg2_m2f58b18bebe59229) {
      arg1_m2f58b18bebe59229.playSound(SoundEvents.SPYGLASS_USE, 1.0F, 1.0F);
      arg1_m2f58b18bebe59229.awardStat(Stats.ITEM_USED.get(this));
      return ItemUtils.startUsingInstantly(arg0_m2f58b18bebe59229, arg1_m2f58b18bebe59229, arg2_m2f58b18bebe59229);
   }

   public SpyglassItem(Item.Properties arg0_m812019a4beb0c8a7) {
      super(arg0_m812019a4beb0c8a7);
   }

   @Override
   public ItemStack finishUsingItem(ItemStack arg0_m6147d9364fc4ca06, Level arg1_m6147d9364fc4ca06, LivingEntity arg2_m6147d9364fc4ca06) {
      this.stopUsing(arg2_m6147d9364fc4ca06);
      return arg0_m6147d9364fc4ca06;
   }

   private void stopUsing(LivingEntity arg0_mfcf2d9b022271b35) {
      arg0_mfcf2d9b022271b35.playSound(SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F);
   }

   @Override
   public boolean releaseUsing(ItemStack arg0_meb3d86d87d5007c3, Level arg1_meb3d86d87d5007c3, LivingEntity arg2_meb3d86d87d5007c3, int arg3_meb3d86d87d5007c3) {
      this.stopUsing(arg2_meb3d86d87d5007c3);
      return true;
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack arg0_mb4710dc7b37fddcd) {
      return ItemUseAnimation.SPYGLASS;
   }

   @Override
   public int getUseDuration(ItemStack arg0_mfd11cfa175aebb83, LivingEntity arg1_mfd11cfa175aebb83) {
      return 1200;
   }
}
