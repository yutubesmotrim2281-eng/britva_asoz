package net.minecraft.world.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;
import net.minecraft.world.level.Level;

class WindChargedMobEffect extends MobEffect {
   @Override
   public void onMobRemoved(
      ServerLevel arg0_md91e80a9ff4e2d75, LivingEntity arg1_md91e80a9ff4e2d75, int arg2_md91e80a9ff4e2d75, Entity.RemovalReason arg3_md91e80a9ff4e2d75
   ) {
      if (arg3_md91e80a9ff4e2d75 == Entity.RemovalReason.KILLED) {
         double local5_1_md91e80a9ff4e2d75 = arg1_md91e80a9ff4e2d75.getX();
         double local7_2_md91e80a9ff4e2d75 = arg1_md91e80a9ff4e2d75.getY() + arg1_md91e80a9ff4e2d75.getBbHeight() / 2.0F;
         double local9_3_md91e80a9ff4e2d75 = arg1_md91e80a9ff4e2d75.getZ();
         float local11_4_md91e80a9ff4e2d75 = 3.0F + arg1_md91e80a9ff4e2d75.getRandom().nextFloat() * 2.0F;
         arg0_md91e80a9ff4e2d75.explode(
            arg1_md91e80a9ff4e2d75,
            null,
            AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR,
            local5_1_md91e80a9ff4e2d75,
            local7_2_md91e80a9ff4e2d75,
            local9_3_md91e80a9ff4e2d75,
            local11_4_md91e80a9ff4e2d75,
            false,
            Level.ExplosionInteraction.TRIGGER,
            ParticleTypes.GUST_EMITTER_SMALL,
            ParticleTypes.GUST_EMITTER_LARGE,
            SoundEvents.BREEZE_WIND_CHARGE_BURST
         );
      }
   }

   protected WindChargedMobEffect(MobEffectCategory arg0_m7ee5def235d3e7a0, int arg1_m7ee5def235d3e7a0) {
      super(arg0_m7ee5def235d3e7a0, arg1_m7ee5def235d3e7a0, ParticleTypes.SMALL_GUST);
   }
}
