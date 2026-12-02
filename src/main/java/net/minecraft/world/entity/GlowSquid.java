package net.minecraft.world.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class GlowSquid extends Squid {
   private static final EntityDataAccessor<Integer> DATA_DARK_TICKS_REMAINING = SynchedEntityData.defineId(GlowSquid.class, EntityDataSerializers.INT);

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.GLOW_SQUID_DEATH;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m09594ce42e73cfe3) {
      super.addAdditionalSaveData(arg0_m09594ce42e73cfe3);
      arg0_m09594ce42e73cfe3.putInt("DarkTicksRemaining", this.getDarkTicksRemaining());
   }

   @Override
   protected ParticleOptions getInkParticle() {
      return ParticleTypes.GLOW_SQUID_INK;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      int local1_1_m57cfd0d5a60116f6 = this.getDarkTicksRemaining();
      if (local1_1_m57cfd0d5a60116f6 > 0) {
         this.setDarkTicks(local1_1_m57cfd0d5a60116f6 - 1);
      }

      this.level().addParticle(ParticleTypes.GLOW, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, 0.0, 0.0);
   }

   public static boolean checkGlowSquidSpawnRules(
      EntityType<? extends LivingEntity> arg0_m45744e0ec9b9ea48,
      ServerLevelAccessor arg1_m45744e0ec9b9ea48,
      EntitySpawnReason arg2_m45744e0ec9b9ea48,
      BlockPos arg3_m45744e0ec9b9ea48,
      RandomSource arg4_m45744e0ec9b9ea48
   ) {
      return arg3_m45744e0ec9b9ea48.getY() <= arg1_m45744e0ec9b9ea48.getSeaLevel() - 33
         && arg1_m45744e0ec9b9ea48.getRawBrightness(arg3_m45744e0ec9b9ea48, 0) == 0
         && arg1_m45744e0ec9b9ea48.getBlockState(arg3_m45744e0ec9b9ea48).is(Blocks.WATER);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m5d18c1b594a52f3a, DamageSource arg1_m5d18c1b594a52f3a, float arg2_m5d18c1b594a52f3a) {
      boolean local4_1_m5d18c1b594a52f3a = super.hurtServer(arg0_m5d18c1b594a52f3a, arg1_m5d18c1b594a52f3a, arg2_m5d18c1b594a52f3a);
      if (local4_1_m5d18c1b594a52f3a) {
         this.setDarkTicks(100);
      }

      return local4_1_m5d18c1b594a52f3a;
   }

   public GlowSquid(EntityType<? extends GlowSquid> arg0_m1553affbb6d9b706, Level arg1_m1553affbb6d9b706) {
      super(arg0_m1553affbb6d9b706, arg1_m1553affbb6d9b706);
   }

   public int getDarkTicksRemaining() {
      return this.entityData.get(DATA_DARK_TICKS_REMAINING);
   }

   private void setDarkTicks(int arg0_m62d469603f0eda41) {
      this.entityData.set(DATA_DARK_TICKS_REMAINING, arg0_m62d469603f0eda41);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.GLOW_SQUID_AMBIENT;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mf2fcc0ebcbdde01c) {
      super.defineSynchedData(arg0_mf2fcc0ebcbdde01c);
      arg0_mf2fcc0ebcbdde01c.define(DATA_DARK_TICKS_REMAINING, 0);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m2f8b31766baa97c3) {
      super.readAdditionalSaveData(arg0_m2f8b31766baa97c3);
      this.setDarkTicks(arg0_m2f8b31766baa97c3.getInt("DarkTicksRemaining"));
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m4c21026e52a2119b) {
      return SoundEvents.GLOW_SQUID_HURT;
   }

   @Override
   protected SoundEvent getSquirtSound() {
      return SoundEvents.GLOW_SQUID_SQUIRT;
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m440e393a3a66f447, AgeableMob arg1_m440e393a3a66f447) {
      return EntityType.GLOW_SQUID.create(arg0_m440e393a3a66f447, EntitySpawnReason.BREEDING);
   }
}
