package net.minecraft.world.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public class GlowInkSacItem extends Item implements SignApplicator {
   public GlowInkSacItem(Item.Properties arg0_mfa0f3ae3925c344e) {
      super(arg0_mfa0f3ae3925c344e);
   }

   @Override
   public boolean tryApplyToSign(
      Level arg0_m5a1f123203793c88, SignBlockEntity arg1_m5a1f123203793c88, boolean arg2_m5a1f123203793c88, Player arg3_m5a1f123203793c88
   ) {
      if (arg1_m5a1f123203793c88.updateText(arg0_m9b27c27bf99fa5ae -> arg0_m9b27c27bf99fa5ae.setHasGlowingText(true), arg2_m5a1f123203793c88)) {
         arg0_m5a1f123203793c88.playSound((Player)null, arg1_m5a1f123203793c88.getBlockPos(), SoundEvents.GLOW_INK_SAC_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
         return true;
      } else {
         return false;
      }
   }
}
