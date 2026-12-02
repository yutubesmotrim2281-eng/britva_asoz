package net.minecraft.world.effect;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

class HealOrHarmMobEffect extends InstantenousMobEffect {
   private final boolean isHarm;

   @Override
   public boolean applyEffectTick(ServerLevel arg0_m5efe22f63aac81b0, LivingEntity arg1_m5efe22f63aac81b0, int arg2_m5efe22f63aac81b0) {
      if (this.isHarm == arg1_m5efe22f63aac81b0.isInvertedHealAndHarm()) {
         arg1_m5efe22f63aac81b0.heal(Math.max(4 << arg2_m5efe22f63aac81b0, 0));
      } else {
         arg1_m5efe22f63aac81b0.hurtServer(arg0_m5efe22f63aac81b0, arg1_m5efe22f63aac81b0.damageSources().magic(), 6 << arg2_m5efe22f63aac81b0);
      }

      return true;
   }

   @Override
   public void applyInstantenousEffect(
      ServerLevel arg0_m9ac6188b12d0ceee,
      @Nullable Entity arg1_m9ac6188b12d0ceee,
      @Nullable Entity arg2_m9ac6188b12d0ceee,
      LivingEntity arg3_m9ac6188b12d0ceee,
      int arg4_m9ac6188b12d0ceee,
      double arg5_m9ac6188b12d0ceee
   ) {
      if (this.isHarm == arg3_m9ac6188b12d0ceee.isInvertedHealAndHarm()) {
         int local8_1_m9ac6188b12d0ceee = (int)(arg5_m9ac6188b12d0ceee * (4 << arg4_m9ac6188b12d0ceee) + 0.5);
         arg3_m9ac6188b12d0ceee.heal(local8_1_m9ac6188b12d0ceee);
      } else {
         int local8_4_m9ac6188b12d0ceee = (int)(arg5_m9ac6188b12d0ceee * (6 << arg4_m9ac6188b12d0ceee) + 0.5);
         if (arg1_m9ac6188b12d0ceee == null) {
            arg3_m9ac6188b12d0ceee.hurtServer(arg0_m9ac6188b12d0ceee, arg3_m9ac6188b12d0ceee.damageSources().magic(), local8_4_m9ac6188b12d0ceee);
         } else {
            arg3_m9ac6188b12d0ceee.hurtServer(
               arg0_m9ac6188b12d0ceee,
               arg3_m9ac6188b12d0ceee.damageSources().indirectMagic(arg1_m9ac6188b12d0ceee, arg2_m9ac6188b12d0ceee),
               local8_4_m9ac6188b12d0ceee
            );
         }
      }
   }

   public HealOrHarmMobEffect(MobEffectCategory arg0_m67395241334fa2bf, int arg1_m67395241334fa2bf, boolean arg2_m67395241334fa2bf) {
      super(arg0_m67395241334fa2bf, arg1_m67395241334fa2bf);
      this.isHarm = arg2_m67395241334fa2bf;
   }
}
