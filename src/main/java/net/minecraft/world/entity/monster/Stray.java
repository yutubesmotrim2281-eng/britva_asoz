package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class Stray extends AbstractSkeleton {
   @Override
   protected AbstractArrow getArrow(ItemStack arg0_mafd15906747aab65, float arg1_mafd15906747aab65, @Nullable ItemStack arg2_mafd15906747aab65) {
      AbstractArrow local4_1_mafd15906747aab65 = super.getArrow(arg0_mafd15906747aab65, arg1_mafd15906747aab65, arg2_mafd15906747aab65);
      if (local4_1_mafd15906747aab65 instanceof Arrow) {
         ((Arrow)local4_1_mafd15906747aab65).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600));
      }

      return local4_1_mafd15906747aab65;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m1f9f9791b6a9992e) {
      return SoundEvents.STRAY_HURT;
   }

   public static boolean checkStraySpawnRules(
      EntityType<Stray> arg0_m2f981fc06e0f6330,
      ServerLevelAccessor arg1_m2f981fc06e0f6330,
      EntitySpawnReason arg2_m2f981fc06e0f6330,
      BlockPos arg3_m2f981fc06e0f6330,
      RandomSource arg4_m2f981fc06e0f6330
   ) {
      BlockPos local5_1_m2f981fc06e0f6330 = arg3_m2f981fc06e0f6330;

      do {
         local5_1_m2f981fc06e0f6330 = local5_1_m2f981fc06e0f6330.above();
      } while (arg1_m2f981fc06e0f6330.getBlockState(local5_1_m2f981fc06e0f6330).is(Blocks.POWDER_SNOW));

      return checkMonsterSpawnRules(arg0_m2f981fc06e0f6330, arg1_m2f981fc06e0f6330, arg2_m2f981fc06e0f6330, arg3_m2f981fc06e0f6330, arg4_m2f981fc06e0f6330)
         && (EntitySpawnReason.isSpawner(arg2_m2f981fc06e0f6330) || arg1_m2f981fc06e0f6330.canSeeSky(local5_1_m2f981fc06e0f6330.below()));
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.STRAY_AMBIENT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.STRAY_DEATH;
   }

   @Override
   SoundEvent getStepSound() {
      return SoundEvents.STRAY_STEP;
   }

   public Stray(EntityType<? extends Stray> arg0_mb9e02d28813a416a, Level arg1_mb9e02d28813a416a) {
      super(arg0_mb9e02d28813a416a, arg1_mb9e02d28813a416a);
   }
}
