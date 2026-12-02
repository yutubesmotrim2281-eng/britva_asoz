package net.minecraft.world.entity.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;

public class MagmaCube extends Slime {
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mea3d4395948e3491) {
      return this.isTiny() ? SoundEvents.MAGMA_CUBE_HURT_SMALL : SoundEvents.MAGMA_CUBE_HURT;
   }

   @Override
   protected void jumpInLiquid(TagKey<Fluid> arg0_m10cf4bb8d7ac732e) {
      if (arg0_m10cf4bb8d7ac732e == FluidTags.LAVA) {
         Vec3 local2_1_m10cf4bb8d7ac732e = this.getDeltaMovement();
         this.setDeltaMovement(local2_1_m10cf4bb8d7ac732e.x, 0.22F + this.getSize() * 0.05F, local2_1_m10cf4bb8d7ac732e.z);
         this.hasImpulse = true;
      } else {
         super.jumpInLiquid(arg0_m10cf4bb8d7ac732e);
      }
   }

   @Override
   protected int getJumpDelay() {
      return super.getJumpDelay() * 4;
   }

   public static boolean checkMagmaCubeSpawnRules(
      EntityType<MagmaCube> arg0_mb114e2fa9198884a,
      LevelAccessor arg1_mb114e2fa9198884a,
      EntitySpawnReason arg2_mb114e2fa9198884a,
      BlockPos arg3_mb114e2fa9198884a,
      RandomSource arg4_mb114e2fa9198884a
   ) {
      return arg1_mb114e2fa9198884a.getDifficulty() != Difficulty.PEACEFUL;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return this.isTiny() ? SoundEvents.MAGMA_CUBE_DEATH_SMALL : SoundEvents.MAGMA_CUBE_DEATH;
   }

   @Override
   public void jumpFromGround() {
      Vec3 local1_1_mbaf5e4cf0d34b633 = this.getDeltaMovement();
      float local2_2_mbaf5e4cf0d34b633 = this.getSize() * 0.1F;
      this.setDeltaMovement(local1_1_mbaf5e4cf0d34b633.x, this.getJumpPower() + local2_2_mbaf5e4cf0d34b633, local1_1_mbaf5e4cf0d34b633.z);
      this.hasImpulse = true;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.2F);
   }

   @Override
   protected SoundEvent getJumpSound() {
      return SoundEvents.MAGMA_CUBE_JUMP;
   }

   @Override
   public void setSize(int arg0_m0197fd91abc27188, boolean arg1_m0197fd91abc27188) {
      super.setSize(arg0_m0197fd91abc27188, arg1_m0197fd91abc27188);
      this.getAttribute(Attributes.ARMOR).setBaseValue(arg0_m0197fd91abc27188 * 3);
   }

   @Override
   public boolean isOnFire() {
      return false;
   }

   @Override
   protected void decreaseSquish() {
      this.targetSquish *= 0.9F;
   }

   public MagmaCube(EntityType<? extends MagmaCube> arg0_m450d157706064a34, Level arg1_m450d157706064a34) {
      super(arg0_m450d157706064a34, arg1_m450d157706064a34);
   }

   @Override
   protected ParticleOptions getParticleType() {
      return ParticleTypes.FLAME;
   }

   @Override
   protected SoundEvent getSquishSound() {
      return this.isTiny() ? SoundEvents.MAGMA_CUBE_SQUISH_SMALL : SoundEvents.MAGMA_CUBE_SQUISH;
   }

   @Override
   protected float getAttackDamage() {
      return super.getAttackDamage() + 2.0F;
   }

   @Override
   protected boolean isDealsDamage() {
      return this.isEffectiveAi();
   }

   @Override
   public float getLightLevelDependentMagicValue() {
      return 1.0F;
   }
}
