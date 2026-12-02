package net.minecraft.world.effect;

import java.util.function.ToIntFunction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

class InfestedMobEffect extends MobEffect {
   private final float chanceToSpawn;
   private final ToIntFunction<RandomSource> spawnedCount;

   @Override
   public void onMobHurt(
      ServerLevel arg0_m3fa92882eb4c539b,
      LivingEntity arg1_m3fa92882eb4c539b,
      int arg2_m3fa92882eb4c539b,
      DamageSource arg3_m3fa92882eb4c539b,
      float arg4_m3fa92882eb4c539b
   ) {
      if (arg1_m3fa92882eb4c539b.getRandom().nextFloat() <= this.chanceToSpawn) {
         int local6_1_m3fa92882eb4c539b = this.spawnedCount.applyAsInt(arg1_m3fa92882eb4c539b.getRandom());

         for (int local7_2_m3fa92882eb4c539b = 0; local7_2_m3fa92882eb4c539b < local6_1_m3fa92882eb4c539b; local7_2_m3fa92882eb4c539b++) {
            this.spawnSilverfish(
               arg0_m3fa92882eb4c539b,
               arg1_m3fa92882eb4c539b,
               arg1_m3fa92882eb4c539b.getX(),
               arg1_m3fa92882eb4c539b.getY() + arg1_m3fa92882eb4c539b.getBbHeight() / 2.0,
               arg1_m3fa92882eb4c539b.getZ()
            );
         }
      }
   }

   protected InfestedMobEffect(
      MobEffectCategory arg0_m84aa3b6cc394b840, int arg1_m84aa3b6cc394b840, float arg2_m84aa3b6cc394b840, ToIntFunction<RandomSource> arg3_m84aa3b6cc394b840
   ) {
      super(arg0_m84aa3b6cc394b840, arg1_m84aa3b6cc394b840, ParticleTypes.INFESTED);
      this.chanceToSpawn = arg2_m84aa3b6cc394b840;
      this.spawnedCount = arg3_m84aa3b6cc394b840;
   }

   private void spawnSilverfish(
      ServerLevel arg0_m657b9021f1bb488d,
      LivingEntity arg1_m657b9021f1bb488d,
      double arg2_m657b9021f1bb488d,
      double arg3_m657b9021f1bb488d,
      double arg4_m657b9021f1bb488d
   ) {
      Silverfish local9_1_m657b9021f1bb488d = EntityType.SILVERFISH.create(arg0_m657b9021f1bb488d, EntitySpawnReason.TRIGGERED);
      if (local9_1_m657b9021f1bb488d != null) {
         RandomSource local10_2_m657b9021f1bb488d = arg1_m657b9021f1bb488d.getRandom();
         float local11_3_m657b9021f1bb488d = (float) (Math.PI / 2);
         float local12_4_m657b9021f1bb488d = Mth.randomBetween(local10_2_m657b9021f1bb488d, (float) (-Math.PI / 2), (float) (Math.PI / 2));
         Vector3f local13_5_m657b9021f1bb488d = arg1_m657b9021f1bb488d.getLookAngle()
            .toVector3f()
            .mul(0.3F)
            .mul(1.0F, 1.5F, 1.0F)
            .rotateY(local12_4_m657b9021f1bb488d);
         local9_1_m657b9021f1bb488d.moveTo(
            arg2_m657b9021f1bb488d, arg3_m657b9021f1bb488d, arg4_m657b9021f1bb488d, arg0_m657b9021f1bb488d.getRandom().nextFloat() * 360.0F, 0.0F
         );
         local9_1_m657b9021f1bb488d.setDeltaMovement(new Vec3(local13_5_m657b9021f1bb488d));
         arg0_m657b9021f1bb488d.addFreshEntity(local9_1_m657b9021f1bb488d);
         local9_1_m657b9021f1bb488d.playSound(SoundEvents.SILVERFISH_HURT);
      }
   }
}
