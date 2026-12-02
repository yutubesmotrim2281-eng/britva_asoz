package net.minecraft.world.entity.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class Husk extends Zombie {
   @Override
   public boolean doHurtTarget(ServerLevel arg0_me8d7ea1d087b93e9, Entity arg1_me8d7ea1d087b93e9) {
      boolean local3_1_me8d7ea1d087b93e9 = super.doHurtTarget(arg0_me8d7ea1d087b93e9, arg1_me8d7ea1d087b93e9);
      if (local3_1_me8d7ea1d087b93e9 && this.getMainHandItem().isEmpty() && arg1_me8d7ea1d087b93e9 instanceof LivingEntity) {
         float local4_2_me8d7ea1d087b93e9 = this.level().getCurrentDifficultyAt(this.blockPosition()).getEffectiveDifficulty();
         ((LivingEntity)arg1_me8d7ea1d087b93e9).addEffect(new MobEffectInstance(MobEffects.HUNGER, 140 * (int)local4_2_me8d7ea1d087b93e9), this);
      }

      return local3_1_me8d7ea1d087b93e9;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.HUSK_DEATH;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_maccb0917e8193cdc) {
      return SoundEvents.HUSK_HURT;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.HUSK_AMBIENT;
   }

   @Override
   protected ItemStack getSkull() {
      return ItemStack.EMPTY;
   }

   @Override
   protected boolean isSunSensitive() {
      return false;
   }

   @Override
   protected boolean convertsInWater() {
      return true;
   }

   public Husk(EntityType<? extends Husk> arg0_m0fac9825a0ebd650, Level arg1_m0fac9825a0ebd650) {
      super(arg0_m0fac9825a0ebd650, arg1_m0fac9825a0ebd650);
   }

   @Override
   protected void doUnderWaterConversion() {
      this.convertToZombieType(EntityType.ZOMBIE);
      if (!this.isSilent()) {
         this.level().levelEvent(null, 1041, this.blockPosition(), 0);
      }
   }

   public static boolean checkHuskSpawnRules(
      EntityType<Husk> arg0_mf61fd7d8d1f2f95d,
      ServerLevelAccessor arg1_mf61fd7d8d1f2f95d,
      EntitySpawnReason arg2_mf61fd7d8d1f2f95d,
      BlockPos arg3_mf61fd7d8d1f2f95d,
      RandomSource arg4_mf61fd7d8d1f2f95d
   ) {
      return checkMonsterSpawnRules(arg0_mf61fd7d8d1f2f95d, arg1_mf61fd7d8d1f2f95d, arg2_mf61fd7d8d1f2f95d, arg3_mf61fd7d8d1f2f95d, arg4_mf61fd7d8d1f2f95d)
         && (EntitySpawnReason.isSpawner(arg2_mf61fd7d8d1f2f95d) || arg1_mf61fd7d8d1f2f95d.canSeeSky(arg3_mf61fd7d8d1f2f95d));
   }

   @Override
   protected SoundEvent getStepSound() {
      return SoundEvents.HUSK_STEP;
   }
}
