package net.minecraft.world.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

class RaidOmenMobEffect extends MobEffect {
   protected RaidOmenMobEffect(MobEffectCategory arg0_m26819279e70eca24, int arg1_m26819279e70eca24, ParticleOptions arg2_m26819279e70eca24) {
      super(arg0_m26819279e70eca24, arg1_m26819279e70eca24, arg2_m26819279e70eca24);
   }

   @Override
   public boolean applyEffectTick(ServerLevel arg0_ma57d0df0a8104ef1, LivingEntity arg1_ma57d0df0a8104ef1, int arg2_ma57d0df0a8104ef1) {
      if (arg1_ma57d0df0a8104ef1 instanceof ServerPlayer local4_1_ma57d0df0a8104ef1 && !arg1_ma57d0df0a8104ef1.isSpectator()) {
         BlockPos local5_2_ma57d0df0a8104ef1 = local4_1_ma57d0df0a8104ef1.getRaidOmenPosition();
         if (local5_2_ma57d0df0a8104ef1 != null) {
            arg0_ma57d0df0a8104ef1.getRaids().createOrExtendRaid(local4_1_ma57d0df0a8104ef1, local5_2_ma57d0df0a8104ef1);
            local4_1_ma57d0df0a8104ef1.clearRaidOmenPosition();
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int arg0_mea7d52594c2c056d, int arg1_mea7d52594c2c056d) {
      return arg0_mea7d52594c2c056d == 1;
   }
}
