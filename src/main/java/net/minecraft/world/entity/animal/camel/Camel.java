package net.minecraft.world.entity.animal.camel;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Dynamic;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class Camel extends AbstractHorse {
   public static final float BABY_SCALE = 0.45F;
   public static final int DASH_COOLDOWN_TICKS = 55;
   public static final int MAX_HEAD_Y_ROT = 30;
   private static final float RUNNING_SPEED_BONUS = 0.1F;
   private static final float DASH_VERTICAL_MOMENTUM = 1.4285F;
   private static final float DASH_HORIZONTAL_MOMENTUM = 22.2222F;
   private static final int DASH_MINIMUM_DURATION_TICKS = 5;
   private static final int SITDOWN_DURATION_TICKS = 40;
   private static final int STANDUP_DURATION_TICKS = 52;
   private static final int IDLE_MINIMAL_DURATION_TICKS = 80;
   private static final float SITTING_HEIGHT_DIFFERENCE = 1.43F;
   public static final EntityDataAccessor<Boolean> DASH = SynchedEntityData.defineId(Camel.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Long> LAST_POSE_CHANGE_TICK = SynchedEntityData.defineId(Camel.class, EntityDataSerializers.LONG);
   public final AnimationState sitAnimationState = new AnimationState();
   public final AnimationState sitPoseAnimationState = new AnimationState();
   public final AnimationState sitUpAnimationState = new AnimationState();
   public final AnimationState idleAnimationState = new AnimationState();
   public final AnimationState dashAnimationState = new AnimationState();
   private static final EntityDimensions SITTING_DIMENSIONS = EntityDimensions.scalable(EntityType.CAMEL.getWidth(), EntityType.CAMEL.getHeight() - 1.43F)
      .withEyeHeight(0.845F);
   private int dashCooldown = 0;
   private int idleAnimationTimeout = 0;

   private boolean isVisuallySittingDown() {
      return this.isCamelSitting() && this.getPoseTime() < 40L && this.getPoseTime() >= 0L;
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m9ea81e075e73977b) {
      return arg0_m9ea81e075e73977b == Pose.SITTING ? SITTING_DIMENSIONS.scale(this.getAgeScale()) : super.getDefaultDimensions(arg0_m9ea81e075e73977b);
   }

   @Override
   public float getAgeScale() {
      return this.isBaby() ? 0.45F : 1.0F;
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new Camel.CamelBodyRotationControl(this);
   }

   private void resetLastPoseChangeTickToFullStand(long arg0_m39dbe345df884c03) {
      this.resetLastPoseChangeTick(Math.max(0L, arg0_m39dbe345df884c03 - 52L - 1L));
   }

   private double getBodyAnchorAnimationYOffset(
      boolean arg0_m57d48b6a560909f0, float arg1_m57d48b6a560909f0, EntityDimensions arg2_m57d48b6a560909f0, float arg3_m57d48b6a560909f0
   ) {
      double local5_1_m57d48b6a560909f0 = arg2_m57d48b6a560909f0.height() - 0.375F * arg3_m57d48b6a560909f0;
      float local7_2_m57d48b6a560909f0 = arg3_m57d48b6a560909f0 * 1.43F;
      float local8_3_m57d48b6a560909f0 = local7_2_m57d48b6a560909f0 - arg3_m57d48b6a560909f0 * 0.2F;
      float local9_4_m57d48b6a560909f0 = local7_2_m57d48b6a560909f0 - local8_3_m57d48b6a560909f0;
      boolean local10_5_m57d48b6a560909f0 = this.isInPoseTransition();
      boolean local11_6_m57d48b6a560909f0 = this.isCamelSitting();
      if (local10_5_m57d48b6a560909f0) {
         int local12_9_m57d48b6a560909f0 = local11_6_m57d48b6a560909f0 ? 40 : 52;
         int local13_10_m57d48b6a560909f0;
         float local14_13_m57d48b6a560909f0;
         if (local11_6_m57d48b6a560909f0) {
            local13_10_m57d48b6a560909f0 = 28;
            local14_13_m57d48b6a560909f0 = arg0_m57d48b6a560909f0 ? 0.5F : 0.1F;
         } else {
            local13_10_m57d48b6a560909f0 = arg0_m57d48b6a560909f0 ? 24 : 32;
            local14_13_m57d48b6a560909f0 = arg0_m57d48b6a560909f0 ? 0.6F : 0.35F;
         }

         float local15_21_m57d48b6a560909f0 = Mth.clamp((float)this.getPoseTime() + arg1_m57d48b6a560909f0, 0.0F, local12_9_m57d48b6a560909f0);
         boolean local16_24_m57d48b6a560909f0 = local15_21_m57d48b6a560909f0 < local13_10_m57d48b6a560909f0;
         float local17_27_m57d48b6a560909f0 = local16_24_m57d48b6a560909f0
            ? local15_21_m57d48b6a560909f0 / local13_10_m57d48b6a560909f0
            : (local15_21_m57d48b6a560909f0 - local13_10_m57d48b6a560909f0) / (local12_9_m57d48b6a560909f0 - local13_10_m57d48b6a560909f0);
         float local18_28_m57d48b6a560909f0 = local7_2_m57d48b6a560909f0 - local14_13_m57d48b6a560909f0 * local8_3_m57d48b6a560909f0;
         local5_1_m57d48b6a560909f0 += local11_6_m57d48b6a560909f0
            ? Mth.lerp(
               local17_27_m57d48b6a560909f0,
               local16_24_m57d48b6a560909f0 ? local7_2_m57d48b6a560909f0 : local18_28_m57d48b6a560909f0,
               local16_24_m57d48b6a560909f0 ? local18_28_m57d48b6a560909f0 : local9_4_m57d48b6a560909f0
            )
            : Mth.lerp(
               local17_27_m57d48b6a560909f0,
               local16_24_m57d48b6a560909f0
                  ? local9_4_m57d48b6a560909f0 - local7_2_m57d48b6a560909f0
                  : local9_4_m57d48b6a560909f0 - local18_28_m57d48b6a560909f0,
               local16_24_m57d48b6a560909f0 ? local9_4_m57d48b6a560909f0 - local18_28_m57d48b6a560909f0 : 0.0F
            );
      }

      if (local11_6_m57d48b6a560909f0 && !local10_5_m57d48b6a560909f0) {
         local5_1_m57d48b6a560909f0 += local9_4_m57d48b6a560909f0;
      }

      return local5_1_m57d48b6a560909f0;
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mfdebd153ef935339,
      DifficultyInstance arg1_mfdebd153ef935339,
      EntitySpawnReason arg2_mfdebd153ef935339,
      @Nullable SpawnGroupData arg3_mfdebd153ef935339
   ) {
      CamelAi.initMemories(this, arg0_mfdebd153ef935339.getRandom());
      this.resetLastPoseChangeTickToFullStand(arg0_mfdebd153ef935339.getLevel().getGameTime());
      return super.finalizeSpawn(arg0_mfdebd153ef935339, arg1_mfdebd153ef935339, arg2_mfdebd153ef935339, arg3_mfdebd153ef935339);
   }

   @Override
   public boolean handleLeashAtDistance(Entity arg0_m9807d856b9698bcb, float arg1_m9807d856b9698bcb) {
      if (arg1_m9807d856b9698bcb > 6.0F && this.isCamelSitting() && !this.isInPoseTransition() && this.canCamelChangePose()) {
         this.standUp();
      }

      return true;
   }

   @Override
   protected Brain.Provider<Camel> brainProvider() {
      return CamelAi.brainProvider();
   }

   public boolean canCamelChangePose() {
      return this.wouldNotSuffocateAtTargetPose(this.isCamelSitting() ? Pose.STANDING : Pose.SITTING);
   }

   @Override
   public boolean isTamed() {
      return true;
   }

   @Override
   public void handleStartJump(int arg0_m66b6719be80b89bf) {
      this.makeSound(SoundEvents.CAMEL_DASH);
      this.gameEvent(GameEvent.ENTITY_ACTION);
      this.setDashing(true);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m1d7e7e223404bee3) {
      super.readAdditionalSaveData(arg0_m1d7e7e223404bee3);
      long local2_1_m1d7e7e223404bee3 = arg0_m1d7e7e223404bee3.getLong("LastPoseTick");
      if (local2_1_m1d7e7e223404bee3 < 0L) {
         this.setPose(Pose.SITTING);
      }

      this.resetLastPoseChangeTick(local2_1_m1d7e7e223404bee3);
   }

   public boolean isDashing() {
      return this.entityData.get(DASH);
   }

   @Override
   protected void playStepSound(BlockPos arg0_m4ff5264a3fb16996, BlockState arg1_m4ff5264a3fb16996) {
      if (arg1_m4ff5264a3fb16996.is(BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS)) {
         this.playSound(SoundEvents.CAMEL_STEP_SAND, 1.0F, 1.0F);
      } else {
         this.playSound(SoundEvents.CAMEL_STEP, 1.0F, 1.0F);
      }
   }

   public void setDashing(boolean arg0_m4308c972b367dcad) {
      this.entityData.set(DASH, arg0_m4308c972b367dcad);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m0cc9f390cfb94069) {
      super.defineSynchedData(arg0_m0cc9f390cfb94069);
      arg0_m0cc9f390cfb94069.define(DASH, false);
      arg0_m0cc9f390cfb94069.define(LAST_POSE_CHANGE_TICK, 0L);
   }

   public void sitDown() {
      if (!this.isCamelSitting()) {
         this.makeSound(SoundEvents.CAMEL_SIT);
         this.setPose(Pose.SITTING);
         this.gameEvent(GameEvent.ENTITY_ACTION);
         this.resetLastPoseChangeTick(-this.level().getGameTime());
      }
   }

   @Override
   public void travel(Vec3 arg0_m211ea2d2fa09be35) {
      if (this.refuseToMove() && this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
         arg0_m211ea2d2fa09be35 = arg0_m211ea2d2fa09be35.multiply(0.0, 1.0, 0.0);
      }

      super.travel(arg0_m211ea2d2fa09be35);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m81be5dfd5a5bd4f7) {
      super.addAdditionalSaveData(arg0_m81be5dfd5a5bd4f7);
      arg0_m81be5dfd5a5bd4f7.putLong("LastPoseTick", this.entityData.get(LAST_POSE_CHANGE_TICK));
   }

   @Override
   protected void executeRidersJump(float arg0_m3f920ced913d6f9f, Vec3 arg1_m3f920ced913d6f9f) {
      double local3_1_m3f920ced913d6f9f = this.getJumpPower();
      this.addDeltaMovement(
         this.getLookAngle()
            .multiply(1.0, 0.0, 1.0)
            .normalize()
            .scale(22.2222F * arg0_m3f920ced913d6f9f * this.getAttributeValue(Attributes.MOVEMENT_SPEED) * this.getBlockSpeedFactor())
            .add(0.0, 1.4285F * arg0_m3f920ced913d6f9f * local3_1_m3f920ced913d6f9f, 0.0)
      );
      this.dashCooldown = 55;
      this.setDashing(true);
      this.hasImpulse = true;
   }

   @Override
   protected void tickRidden(Player arg0_m149d29698ee74eac, Vec3 arg1_m149d29698ee74eac) {
      super.tickRidden(arg0_m149d29698ee74eac, arg1_m149d29698ee74eac);
      if (arg0_m149d29698ee74eac.zza > 0.0F && this.isCamelSitting() && !this.isInPoseTransition()) {
         this.standUp();
      }
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m74f47e2d23105dfa, InteractionHand arg1_m74f47e2d23105dfa) {
      ItemStack local3_1_m74f47e2d23105dfa = arg0_m74f47e2d23105dfa.getItemInHand(arg1_m74f47e2d23105dfa);
      if (arg0_m74f47e2d23105dfa.isSecondaryUseActive() && !this.isBaby()) {
         this.openCustomInventoryScreen(arg0_m74f47e2d23105dfa);
         return InteractionResult.SUCCESS;
      }

      InteractionResult local4_3_m74f47e2d23105dfa = local3_1_m74f47e2d23105dfa.interactLivingEntity(arg0_m74f47e2d23105dfa, this, arg1_m74f47e2d23105dfa);
      if (local4_3_m74f47e2d23105dfa.consumesAction()) {
         return local4_3_m74f47e2d23105dfa;
      }

      if (this.isFood(local3_1_m74f47e2d23105dfa)) {
         return this.fedFood(arg0_m74f47e2d23105dfa, local3_1_m74f47e2d23105dfa);
      }

      if (this.getPassengers().size() < 2 && !this.isBaby()) {
         this.doPlayerRide(arg0_m74f47e2d23105dfa);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   protected float getRiddenSpeed(Player arg0_mb67a066f88f50f03) {
      float local2_3_mb67a066f88f50f03 = arg0_mb67a066f88f50f03.isSprinting() && this.getJumpCooldown() == 0 ? 0.1F : 0.0F;
      return (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) + local2_3_mb67a066f88f50f03;
   }

   public void standUpInstantly() {
      this.setPose(Pose.STANDING);
      this.gameEvent(GameEvent.ENTITY_ACTION);
      this.resetLastPoseChangeTickToFullStand(this.level().getGameTime());
   }

   @Override
   protected boolean canAddPassenger(Entity arg0_mb4a1445746873c3b) {
      return this.getPassengers().size() <= 2;
   }

   @Override
   public boolean canSprint() {
      return true;
   }

   @Override
   public void onPlayerJump(int arg0_m87066233d5088134) {
      if (this.isSaddled() && this.dashCooldown <= 0 && this.onGround()) {
         super.onPlayerJump(arg0_m87066233d5088134);
      }
   }

   @Nullable
   @Override
   protected SoundEvent getEatingSound() {
      return SoundEvents.CAMEL_EAT;
   }

   @VisibleForTesting
   public void resetLastPoseChangeTick(long arg0_m7c104366b566bc5b) {
      this.entityData.set(LAST_POSE_CHANGE_TICK, arg0_m7c104366b566bc5b);
   }

   public boolean refuseToMove() {
      return this.isCamelSitting() || this.isInPoseTransition();
   }

   @Override
   public int getMaxHeadYRot() {
      return 30;
   }

   @Override
   public boolean canMate(Animal arg0_m432d60fb11b35518) {
      return arg0_m432d60fb11b35518 != this
         && arg0_m432d60fb11b35518 instanceof Camel local2_1_m432d60fb11b35518
         && this.canParent()
         && local2_1_m432d60fb11b35518.canParent();
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_mf8d8150c5e535163) {
      return CamelAi.makeBrain(this.brainProvider().makeBrain(arg0_mf8d8150c5e535163));
   }

   @Nullable
   public Camel getBreedOffspring(ServerLevel arg0_m20a251471ed3af02, AgeableMob arg1_m20a251471ed3af02) {
      return EntityType.CAMEL.create(arg0_m20a251471ed3af02, EntitySpawnReason.BREEDING);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m459cede663651d3f) {
      if (!this.firstTick && DASH.equals(arg0_m459cede663651d3f)) {
         this.dashCooldown = this.dashCooldown == 0 ? 55 : this.dashCooldown;
      }

      super.onSyncedDataUpdated(arg0_m459cede663651d3f);
   }

   public boolean isCamelSitting() {
      return this.entityData.get(LAST_POSE_CHANGE_TICK) < 0L;
   }

   @Override
   protected boolean handleEating(Player arg0_md61ec2d4ddbe47e0, ItemStack arg1_md61ec2d4ddbe47e0) {
      if (!this.isFood(arg1_md61ec2d4ddbe47e0)) {
         return false;
      }

      boolean local3_4_md61ec2d4ddbe47e0 = this.getHealth() < this.getMaxHealth();
      if (local3_4_md61ec2d4ddbe47e0) {
         this.heal(2.0F);
      }

      boolean local4_8_md61ec2d4ddbe47e0 = this.isTamed() && this.getAge() == 0 && this.canFallInLove();
      if (local4_8_md61ec2d4ddbe47e0) {
         this.setInLove(arg0_md61ec2d4ddbe47e0);
      }

      boolean local5_10_md61ec2d4ddbe47e0 = this.isBaby();
      if (local5_10_md61ec2d4ddbe47e0) {
         this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
         if (!this.level().isClientSide) {
            this.ageUp(10);
         }
      }

      if (!local3_4_md61ec2d4ddbe47e0 && !local4_8_md61ec2d4ddbe47e0 && !local5_10_md61ec2d4ddbe47e0) {
         return false;
      }

      if (!this.isSilent()) {
         SoundEvent local6_13_md61ec2d4ddbe47e0 = this.getEatingSound();
         if (local6_13_md61ec2d4ddbe47e0 != null) {
            this.level()
               .playSound(
                  null,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  local6_13_md61ec2d4ddbe47e0,
                  this.getSoundSource(),
                  1.0F,
                  1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
               );
         }
      }

      this.gameEvent(GameEvent.EAT);
      return true;
   }

   @Override
   protected boolean canPerformRearing() {
      return false;
   }

   public boolean isCamelVisuallySitting() {
      return this.getPoseTime() < 0L != this.isCamelSitting();
   }

   @Override
   public void handleStopJump() {
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.CAMEL_AMBIENT;
   }

   @Override
   public int getJumpCooldown() {
      return this.dashCooldown;
   }

   @Override
   protected Vec3 getRiddenInput(Player arg0_md7badd08d1d7b6fe, Vec3 arg1_md7badd08d1d7b6fe) {
      return this.refuseToMove() ? Vec3.ZERO : super.getRiddenInput(arg0_md7badd08d1d7b6fe, arg1_md7badd08d1d7b6fe);
   }

   @Override
   protected Vec2 getRiddenRotation(LivingEntity arg0_m2f1ec36921f9f321) {
      return this.refuseToMove() ? new Vec2(this.getXRot(), this.getYRot()) : super.getRiddenRotation(arg0_m2f1ec36921f9f321);
   }

   public Camel(EntityType<? extends Camel> arg0_m6707572828773bdf, Level arg1_m6707572828773bdf) {
      super(arg0_m6707572828773bdf, arg1_m6707572828773bdf);
      this.moveControl = new Camel.CamelMoveControl();
      this.lookControl = new Camel.CamelLookControl();
      GroundPathNavigation local3_1_m6707572828773bdf = (GroundPathNavigation)this.getNavigation();
      local3_1_m6707572828773bdf.setCanFloat(true);
      local3_1_m6707572828773bdf.setCanWalkOverFences(true);
   }

   public boolean isInPoseTransition() {
      long local1_1_m5e522d4f0c1c0b96 = this.getPoseTime();
      return local1_1_m5e522d4f0c1c0b96 < (this.isCamelSitting() ? 40 : 52);
   }

   @Override
   protected void registerGoals() {
   }

   public long getPoseTime() {
      return this.level().getGameTime() - Math.abs(this.entityData.get(LAST_POSE_CHANGE_TICK));
   }

   private void setupAnimationStates() {
      if (this.idleAnimationTimeout <= 0) {
         this.idleAnimationTimeout = this.random.nextInt(40) + 80;
         this.idleAnimationState.start(this.tickCount);
      } else {
         this.idleAnimationTimeout--;
      }

      if (this.isCamelVisuallySitting()) {
         this.sitUpAnimationState.stop();
         this.dashAnimationState.stop();
         if (this.isVisuallySittingDown()) {
            this.sitAnimationState.startIfStopped(this.tickCount);
            this.sitPoseAnimationState.stop();
         } else {
            this.sitAnimationState.stop();
            this.sitPoseAnimationState.startIfStopped(this.tickCount);
         }
      } else {
         this.sitAnimationState.stop();
         this.sitPoseAnimationState.stop();
         this.dashAnimationState.animateWhen(this.isDashing(), this.tickCount);
         this.sitUpAnimationState.animateWhen(this.isInPoseTransition() && this.getPoseTime() >= 0L, this.tickCount);
      }
   }

   public void standUp() {
      if (this.isCamelSitting()) {
         this.makeSound(SoundEvents.CAMEL_STAND);
         this.setPose(Pose.STANDING);
         this.gameEvent(GameEvent.ENTITY_ACTION);
         this.resetLastPoseChangeTick(this.level().getGameTime());
      }
   }

   @Override
   public SoundEvent getSaddleSoundEvent() {
      return SoundEvents.CAMEL_SADDLE;
   }

   @Override
   public Vec3 getLeashOffset(float arg0_md267d4923f9531f2) {
      EntityDimensions local2_1_md267d4923f9531f2 = this.getDimensions(this.getPose());
      float local3_2_md267d4923f9531f2 = this.getAgeScale();
      return new Vec3(
         0.0,
         this.getBodyAnchorAnimationYOffset(true, arg0_md267d4923f9531f2, local2_1_md267d4923f9531f2, local3_2_md267d4923f9531f2)
            - 0.2F * local3_2_md267d4923f9531f2,
         local2_1_md267d4923f9531f2.width() * 0.56F
      );
   }

   public static AttributeSupplier.Builder createAttributes() {
      return createBaseHorseAttributes()
         .add(Attributes.MAX_HEALTH, 32.0)
         .add(Attributes.MOVEMENT_SPEED, 0.09F)
         .add(Attributes.JUMP_STRENGTH, 0.42F)
         .add(Attributes.STEP_HEIGHT, 1.5);
   }

   @Override
   public boolean canJump() {
      return !this.refuseToMove() && super.canJump();
   }

   @Override
   protected void updateWalkAnimation(float arg0_m1b6edd4036b30c58) {
      float local2_1_m1b6edd4036b30c58;
      if (this.getPose() == Pose.STANDING && !this.dashAnimationState.isStarted()) {
         local2_1_m1b6edd4036b30c58 = Math.min(arg0_m1b6edd4036b30c58 * 6.0F, 1.0F);
      } else {
         local2_1_m1b6edd4036b30c58 = 0.0F;
      }

      this.walkAnimation.update(local2_1_m1b6edd4036b30c58, 0.2F, this.isBaby() ? 3.0F : 1.0F);
   }

   @Override
   public boolean isFood(ItemStack arg0_mc134a09147a3382b) {
      return arg0_mc134a09147a3382b.is(ItemTags.CAMEL_FOOD);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m4c0d73a19bc13918) {
      ProfilerFiller local2_1_m4c0d73a19bc13918 = Profiler.get();
      local2_1_m4c0d73a19bc13918.push("camelBrain");
      Brain<?> local3_2_m4c0d73a19bc13918 = this.getBrain();
      ((Brain<Camel>)local3_2_m4c0d73a19bc13918).tick(arg0_m4c0d73a19bc13918, this);
      local2_1_m4c0d73a19bc13918.pop();
      local2_1_m4c0d73a19bc13918.push("camelActivityUpdate");
      CamelAi.updateActivity(this);
      local2_1_m4c0d73a19bc13918.pop();
      super.customServerAiStep(arg0_m4c0d73a19bc13918);
   }

   @Override
   protected void actuallyHurt(ServerLevel arg0_m504b27cfd59c39db, DamageSource arg1_m504b27cfd59c39db, float arg2_m504b27cfd59c39db) {
      this.standUpInstantly();
      super.actuallyHurt(arg0_m504b27cfd59c39db, arg1_m504b27cfd59c39db, arg2_m504b27cfd59c39db);
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m5cc3ad16605afff5) {
      return SoundEvents.CAMEL_HURT;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isDashing() && this.dashCooldown < 50 && (this.onGround() || this.isInLiquid() || this.isPassenger())) {
         this.setDashing(false);
      }

      if (this.dashCooldown > 0) {
         this.dashCooldown--;
         if (this.dashCooldown == 0) {
            this.level().playSound((Player)null, this.blockPosition(), SoundEvents.CAMEL_DASH_READY, SoundSource.NEUTRAL, 1.0F, 1.0F);
         }
      }

      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }

      if (this.refuseToMove()) {
         this.clampHeadRotationToBody();
      }

      if (this.isCamelSitting() && this.isInWater()) {
         this.standUpInstantly();
      }
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity arg0_me9990e4ffe8d3678, EntityDimensions arg1_me9990e4ffe8d3678, float arg2_me9990e4ffe8d3678) {
      int local4_1_me9990e4ffe8d3678 = Math.max(this.getPassengers().indexOf(arg0_me9990e4ffe8d3678), 0);
      boolean local5_4_me9990e4ffe8d3678 = local4_1_me9990e4ffe8d3678 == 0;
      float local6_5_me9990e4ffe8d3678 = 0.5F;
      float local7_8_me9990e4ffe8d3678 = (float)(
         this.isRemoved() ? 0.01F : this.getBodyAnchorAnimationYOffset(local5_4_me9990e4ffe8d3678, 0.0F, arg1_me9990e4ffe8d3678, arg2_me9990e4ffe8d3678)
      );
      if (this.getPassengers().size() > 1) {
         if (!local5_4_me9990e4ffe8d3678) {
            local6_5_me9990e4ffe8d3678 = -0.7F;
         }

         if (arg0_me9990e4ffe8d3678 instanceof Animal) {
            local6_5_me9990e4ffe8d3678 += 0.2F;
         }
      }

      return new Vec3(0.0, local7_8_me9990e4ffe8d3678, local6_5_me9990e4ffe8d3678 * arg2_me9990e4ffe8d3678).yRot(-this.getYRot() * (float) (Math.PI / 180.0));
   }

   @Override
   public void openCustomInventoryScreen(Player arg0_m2b86ccda2704dbef) {
      if (!this.level().isClientSide) {
         arg0_m2b86ccda2704dbef.openHorseInventory(this, this.inventory);
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CAMEL_DEATH;
   }

   class CamelBodyRotationControl extends BodyRotationControl {
      @Override
      public void clientTick() {
         if (!Camel.this.refuseToMove()) {
            super.clientTick();
         }
      }

      public CamelBodyRotationControl(Camel var2) {
         super(var2);
      }
   }

   class CamelLookControl extends LookControl {
      @Override
      public void tick() {
         if (!Camel.this.hasControllingPassenger()) {
            super.tick();
         }
      }

      CamelLookControl() {
         super(Camel.this);
      }
   }

   class CamelMoveControl extends MoveControl {
      @Override
      public void tick() {
         if (this.operation == MoveControl.Operation.MOVE_TO
            && !Camel.this.isLeashed()
            && Camel.this.isCamelSitting()
            && !Camel.this.isInPoseTransition()
            && Camel.this.canCamelChangePose()) {
            Camel.this.standUp();
         }

         super.tick();
      }

      public CamelMoveControl() {
         super(Camel.this);
      }
   }
}
