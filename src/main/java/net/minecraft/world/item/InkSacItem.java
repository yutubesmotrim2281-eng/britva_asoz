package net.minecraft.world.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public class InkSacItem extends Item implements SignApplicator {
   @Override
   public boolean tryApplyToSign(
      Level arg0_m59b06d7fc6767f57, SignBlockEntity arg1_m59b06d7fc6767f57, boolean arg2_m59b06d7fc6767f57, Player arg3_m59b06d7fc6767f57
   ) {
      if (arg1_m59b06d7fc6767f57.updateText(arg0_m1350fab6c85c7960 -> arg0_m1350fab6c85c7960.setHasGlowingText(false), arg2_m59b06d7fc6767f57)) {
         arg0_m59b06d7fc6767f57.playSound((Player)null, arg1_m59b06d7fc6767f57.getBlockPos(), SoundEvents.INK_SAC_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
         return true;
      } else {
         return false;
      }
   }

   public InkSacItem(Item.Properties arg0_me0a9da41502a4922) {
      super(arg0_me0a9da41502a4922);
   }
}
