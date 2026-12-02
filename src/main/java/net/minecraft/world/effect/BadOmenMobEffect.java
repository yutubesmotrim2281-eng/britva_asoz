package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raid;

class BadOmenMobEffect extends MobEffect {
   @Override
   public boolean shouldApplyEffectTickThisTick(int arg0_m9180cdbe18f4242b, int arg1_m9180cdbe18f4242b) {
      return true;
   }

   @Override
   public boolean applyEffectTick(ServerLevel arg0_mb83b12e6dd80618f, LivingEntity arg1_mb83b12e6dd80618f, int arg2_mb83b12e6dd80618f) {
      if (arg1_mb83b12e6dd80618f instanceof ServerPlayer local4_1_mb83b12e6dd80618f
         && !local4_1_mb83b12e6dd80618f.isSpectator()
         && arg0_mb83b12e6dd80618f.getDifficulty() != Difficulty.PEACEFUL
         && arg0_mb83b12e6dd80618f.isVillage(local4_1_mb83b12e6dd80618f.blockPosition())) {
         Raid local5_2_mb83b12e6dd80618f = arg0_mb83b12e6dd80618f.getRaidAt(local4_1_mb83b12e6dd80618f.blockPosition());
         if (local5_2_mb83b12e6dd80618f == null || local5_2_mb83b12e6dd80618f.getRaidOmenLevel() < local5_2_mb83b12e6dd80618f.getMaxRaidOmenLevel()) {
            local4_1_mb83b12e6dd80618f.addEffect(new MobEffectInstance(MobEffects.RAID_OMEN, 600, arg2_mb83b12e6dd80618f));
            local4_1_mb83b12e6dd80618f.setRaidOmenPosition(local4_1_mb83b12e6dd80618f.blockPosition());
            return false;
         }
      }

      return true;
   }

   protected BadOmenMobEffect(MobEffectCategory arg0_mbcead9e5c217cf64, int arg1_mbcead9e5c217cf64) {
      super(arg0_mbcead9e5c217cf64, arg1_mbcead9e5c217cf64);
   }
}
