package net.minecraft.world.entity.projectile;

import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class DragonFireball extends AbstractHurtingProjectile {
   public static final float SPLASH_RANGE = 4.0F;

   @Override
   protected ParticleOptions getTrailParticle() {
      return ParticleTypes.DRAGON_BREATH;
   }

   @Override
   protected boolean shouldBurn() {
      return false;
   }

   public DragonFireball(Level arg0_m2278f650c1308c87, LivingEntity arg1_m2278f650c1308c87, Vec3 arg2_m2278f650c1308c87) {
      super(EntityType.DRAGON_FIREBALL, arg1_m2278f650c1308c87, arg2_m2278f650c1308c87, arg0_m2278f650c1308c87);
   }

   @Override
   protected void onHit(HitResult arg0_m7df9faa8c417753c) {
      super.onHit(arg0_m7df9faa8c417753c);
      if ((arg0_m7df9faa8c417753c.getType() != HitResult.Type.ENTITY || !this.ownedBy(((EntityHitResult)arg0_m7df9faa8c417753c).getEntity()))
         && !this.level().isClientSide) {
         List<LivingEntity> local2_2_m7df9faa8c417753c = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0, 2.0, 4.0));
         AreaEffectCloud local3_3_m7df9faa8c417753c = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
         Entity local4_4_m7df9faa8c417753c = this.getOwner();
         if (local4_4_m7df9faa8c417753c instanceof LivingEntity) {
            local3_3_m7df9faa8c417753c.setOwner((LivingEntity)local4_4_m7df9faa8c417753c);
         }

         local3_3_m7df9faa8c417753c.setParticle(ParticleTypes.DRAGON_BREATH);
         local3_3_m7df9faa8c417753c.setRadius(3.0F);
         local3_3_m7df9faa8c417753c.setDuration(600);
         local3_3_m7df9faa8c417753c.setRadiusPerTick((7.0F - local3_3_m7df9faa8c417753c.getRadius()) / local3_3_m7df9faa8c417753c.getDuration());
         local3_3_m7df9faa8c417753c.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 1));
         if (!local2_2_m7df9faa8c417753c.isEmpty()) {
            for (LivingEntity local6_7_m7df9faa8c417753c : local2_2_m7df9faa8c417753c) {
               double local7_8_m7df9faa8c417753c = this.distanceToSqr(local6_7_m7df9faa8c417753c);
               if (local7_8_m7df9faa8c417753c < 16.0) {
                  local3_3_m7df9faa8c417753c.setPos(local6_7_m7df9faa8c417753c.getX(), local6_7_m7df9faa8c417753c.getY(), local6_7_m7df9faa8c417753c.getZ());
                  break;
               }
            }
         }

         this.level().levelEvent(2006, this.blockPosition(), this.isSilent() ? -1 : 1);
         this.level().addFreshEntity(local3_3_m7df9faa8c417753c);
         this.discard();
      }
   }

   public DragonFireball(EntityType<? extends DragonFireball> arg0_m4eadc251b8381294, Level arg1_m4eadc251b8381294) {
      super(arg0_m4eadc251b8381294, arg1_m4eadc251b8381294);
   }
}
