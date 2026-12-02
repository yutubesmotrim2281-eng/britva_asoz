package net.minecraft.world.entity.animal.horse;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class SkeletonHorse extends AbstractHorse {
   private final SkeletonTrapGoal skeletonTrapGoal = new SkeletonTrapGoal(this);
   private static final int TRAP_MAX_LIFE = 18000;
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.SKELETON_HORSE
      .getDimensions()
      .withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0F, EntityType.SKELETON_HORSE.getHeight() - 0.03125F, 0.0F))
      .scale(0.5F);
   private boolean isTrap;
   private int trapTime;

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m82d1dbda534de2e9) {
      return SoundEvents.SKELETON_HORSE_HURT;
   }

   public SkeletonHorse(EntityType<? extends SkeletonHorse> arg0_m3e08a505b475c373, Level arg1_m3e08a505b475c373) {
      super(arg0_m3e08a505b475c373, arg1_m3e08a505b475c373);
   }

   public static boolean checkSkeletonHorseSpawnRules(
      EntityType<? extends Animal> arg0_m684466a904a2a56e,
      LevelAccessor arg1_m684466a904a2a56e,
      EntitySpawnReason arg2_m684466a904a2a56e,
      BlockPos arg3_m684466a904a2a56e,
      RandomSource arg4_m684466a904a2a56e
   ) {
      return !EntitySpawnReason.isSpawner(arg2_m684466a904a2a56e)
         ? Animal.checkAnimalSpawnRules(arg0_m684466a904a2a56e, arg1_m684466a904a2a56e, arg2_m684466a904a2a56e, arg3_m684466a904a2a56e, arg4_m684466a904a2a56e)
         : EntitySpawnReason.ignoresLightRequirements(arg2_m684466a904a2a56e) || isBrightEnoughToSpawn(arg1_m684466a904a2a56e, arg3_m684466a904a2a56e);
   }

   public boolean isTrap() {
      return this.isTrap;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.isTrap() && this.trapTime++ >= 18000) {
         this.discard();
      }
   }

   public void setTrap(boolean arg0_m6aaaa65c7113b013) {
      if (arg0_m6aaaa65c7113b013 != this.isTrap) {
         this.isTrap = arg0_m6aaaa65c7113b013;
         if (arg0_m6aaaa65c7113b013) {
            this.goalSelector.addGoal(1, this.skeletonTrapGoal);
         } else {
            this.goalSelector.removeGoal(this.skeletonTrapGoal);
         }
      }
   }

   @Override
   protected SoundEvent getSwimSound() {
      if (this.onGround()) {
         if (!this.isVehicle()) {
            return SoundEvents.SKELETON_HORSE_STEP_WATER;
         }

         this.gallopSoundCounter++;
         if (this.gallopSoundCounter > 5 && this.gallopSoundCounter % 3 == 0) {
            return SoundEvents.SKELETON_HORSE_GALLOP_WATER;
         }

         if (this.gallopSoundCounter <= 5) {
            return SoundEvents.SKELETON_HORSE_STEP_WATER;
         }
      }

      return SoundEvents.SKELETON_HORSE_SWIM;
   }

   @Override
   protected void randomizeAttributes(RandomSource arg0_m0742df620977f934) {
      this.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(generateJumpStrength(arg0_m0742df620977f934::nextDouble));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m94da143bb0fd75d1) {
      super.readAdditionalSaveData(arg0_m94da143bb0fd75d1);
      this.setTrap(arg0_m94da143bb0fd75d1.getBoolean("SkeletonTrap"));
      this.trapTime = arg0_m94da143bb0fd75d1.getInt("SkeletonTrapTime");
   }

   public static AttributeSupplier.Builder createAttributes() {
      return createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 15.0).add(Attributes.MOVEMENT_SPEED, 0.2F);
   }

   @Override
   protected void playJumpSound() {
      if (this.isInWater()) {
         this.playSound(SoundEvents.SKELETON_HORSE_JUMP_WATER, 0.4F, 1.0F);
      } else {
         super.playJumpSound();
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isEyeInFluid(FluidTags.WATER) ? SoundEvents.SKELETON_HORSE_AMBIENT_WATER : SoundEvents.SKELETON_HORSE_AMBIENT;
   }

   @Override
   protected void addBehaviourGoals() {
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m496ece87664c8975) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_m496ece87664c8975);
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m89c87d7629b55d2d, AgeableMob arg1_m89c87d7629b55d2d) {
      return EntityType.SKELETON_HORSE.create(arg0_m89c87d7629b55d2d, EntitySpawnReason.BREEDING);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SKELETON_HORSE_DEATH;
   }

   @Override
   protected float getWaterSlowDown() {
      return 0.96F;
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m55ae2935e9fed9b7, InteractionHand arg1_m55ae2935e9fed9b7) {
      return !this.isTamed() ? InteractionResult.PASS : super.mobInteract(arg0_m55ae2935e9fed9b7, arg1_m55ae2935e9fed9b7);
   }

   @Override
   protected void playSwimSound(float arg0_md0fb0cae79999970) {
      if (this.onGround()) {
         super.playSwimSound(0.3F);
      } else {
         super.playSwimSound(Math.min(0.1F, arg0_md0fb0cae79999970 * 25.0F));
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m6cc9255b5dce09ae) {
      super.addAdditionalSaveData(arg0_m6cc9255b5dce09ae);
      arg0_m6cc9255b5dce09ae.putBoolean("SkeletonTrap", this.isTrap());
      arg0_m6cc9255b5dce09ae.putInt("SkeletonTrapTime", this.trapTime);
   }
}
