package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

class AbsorptionMobEffect extends MobEffect {
   protected AbsorptionMobEffect(MobEffectCategory arg0_m8d97ebb0e89109d4, int arg1_m8d97ebb0e89109d4) {
      super(arg0_m8d97ebb0e89109d4, arg1_m8d97ebb0e89109d4);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int arg0_mbf9f6a583b29c4ba, int arg1_mbf9f6a583b29c4ba) {
      return true;
   }

   @Override
   public void onEffectStarted(LivingEntity arg0_mb73dc9ec614eff95, int arg1_mb73dc9ec614eff95) {
      super.onEffectStarted(arg0_mb73dc9ec614eff95, arg1_mb73dc9ec614eff95);
      arg0_mb73dc9ec614eff95.setAbsorptionAmount(Math.max(arg0_mb73dc9ec614eff95.getAbsorptionAmount(), 4 * (1 + arg1_mb73dc9ec614eff95)));
   }

   @Override
   public boolean applyEffectTick(ServerLevel arg0_m11bed57abefd6735, LivingEntity arg1_m11bed57abefd6735, int arg2_m11bed57abefd6735) {
      return arg1_m11bed57abefd6735.getAbsorptionAmount() > 0.0F;
   }
}
