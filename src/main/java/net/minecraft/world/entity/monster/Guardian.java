package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Guardian extends Monster {
   protected static final int ATTACK_TIME = 80;
   private static final EntityDataAccessor<Boolean> DATA_ID_MOVING = SynchedEntityData.defineId(Guardian.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_ID_ATTACK_TARGET = SynchedEntityData.defineId(Guardian.class, EntityDataSerializers.INT);
   private float clientSideTailAnimation;
   private float clientSideTailAnimationO;
   private float clientSideTailAnimationSpeed;
   private float clientSideSpikesAnimation;
   private float clientSideSpikesAnimationO;
   @Nullable
   private LivingEntity clientSideCachedAttackTarget;
   private int clientSideAttackTime;
   private boolean clientSideTouchedGround;
   @Nullable
   protected RandomStrollGoal randomStrollGoal;

   @Override
   protected void registerGoals() {
      MoveTowardsRestrictionGoal local1_1_m70d9babe46ca4928 = new MoveTowardsRestrictionGoal(this, 1.0);
      this.randomStrollGoal = new RandomStrollGoal(this, 1.0, 80);
      this.goalSelector.addGoal(4, new Guardian.GuardianAttackGoal(this));
      this.goalSelector.addGoal(5, local1_1_m70d9babe46ca4928);
      this.goalSelector.addGoal(7, this.randomStrollGoal);
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Guardian.class, 12.0F, 0.01F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.randomStrollGoal.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      local1_1_m70d9babe46ca4928.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, new Guardian.GuardianAttackSelector(this)));
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.EVENTS;
   }

   @Override
   public void aiStep() {
      if (this.isAlive()) {
         if (this.level().isClientSide) {
            this.clientSideTailAnimationO = this.clientSideTailAnimation;
            if (!this.isInWater()) {
               this.clientSideTailAnimationSpeed = 2.0F;
               Vec3 local1_1_m52aa027b61c175e1 = this.getDeltaMovement();
               if (local1_1_m52aa027b61c175e1.y > 0.0 && this.clientSideTouchedGround && !this.isSilent()) {
                  this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), this.getFlopSound(), this.getSoundSource(), 1.0F, 1.0F, false);
               }

               this.clientSideTouchedGround = local1_1_m52aa027b61c175e1.y < 0.0 && this.level().loadedAndEntityCanStandOn(this.blockPosition().below(), this);
            } else if (this.isMoving()) {
               if (this.clientSideTailAnimationSpeed < 0.5F) {
                  this.clientSideTailAnimationSpeed = 4.0F;
               } else {
                  this.clientSideTailAnimationSpeed = this.clientSideTailAnimationSpeed + (0.5F - this.clientSideTailAnimationSpeed) * 0.1F;
               }
            } else {
               this.clientSideTailAnimationSpeed = this.clientSideTailAnimationSpeed + (0.125F - this.clientSideTailAnimationSpeed) * 0.2F;
            }

            this.clientSideTailAnimation = this.clientSideTailAnimation + this.clientSideTailAnimationSpeed;
            this.clientSideSpikesAnimationO = this.clientSideSpikesAnimation;
            if (!this.isInWaterOrBubble()) {
               this.clientSideSpikesAnimation = this.random.nextFloat();
            } else if (this.isMoving()) {
               this.clientSideSpikesAnimation = this.clientSideSpikesAnimation + (0.0F - this.clientSideSpikesAnimation) * 0.25F;
            } else {
               this.clientSideSpikesAnimation = this.clientSideSpikesAnimation + (1.0F - this.clientSideSpikesAnimation) * 0.06F;
            }

            if (this.isMoving() && this.isInWater()) {
               Vec3 local1_13_m52aa027b61c175e1 = this.getViewVector(0.0F);

               for (int local2_14_m52aa027b61c175e1 = 0; local2_14_m52aa027b61c175e1 < 2; local2_14_m52aa027b61c175e1++) {
                  this.level()
                     .addParticle(
                        ParticleTypes.BUBBLE,
                        this.getRandomX(0.5) - local1_13_m52aa027b61c175e1.x * 1.5,
                        this.getRandomY() - local1_13_m52aa027b61c175e1.y * 1.5,
                        this.getRandomZ(0.5) - local1_13_m52aa027b61c175e1.z * 1.5,
                        0.0,
                        0.0,
                        0.0
                     );
               }
            }

            if (this.hasActiveAttackTarget()) {
               if (this.clientSideAttackTime < this.getAttackDuration()) {
                  this.clientSideAttackTime++;
               }

               LivingEntity local1_17_m52aa027b61c175e1 = this.getActiveAttackTarget();
               if (local1_17_m52aa027b61c175e1 != null) {
                  this.getLookControl().setLookAt(local1_17_m52aa027b61c175e1, 90.0F, 90.0F);
                  this.getLookControl().tick();
                  double local2_18_m52aa027b61c175e1 = this.getAttackAnimationScale(0.0F);
                  double local4_19_m52aa027b61c175e1 = local1_17_m52aa027b61c175e1.getX() - this.getX();
                  double local6_20_m52aa027b61c175e1 = local1_17_m52aa027b61c175e1.getY(0.5) - this.getEyeY();
                  double local8_21_m52aa027b61c175e1 = local1_17_m52aa027b61c175e1.getZ() - this.getZ();
                  double local10_22_m52aa027b61c175e1 = Math.sqrt(
                     local4_19_m52aa027b61c175e1 * local4_19_m52aa027b61c175e1
                        + local6_20_m52aa027b61c175e1 * local6_20_m52aa027b61c175e1
                        + local8_21_m52aa027b61c175e1 * local8_21_m52aa027b61c175e1
                  );
                  local4_19_m52aa027b61c175e1 /= local10_22_m52aa027b61c175e1;
                  local6_20_m52aa027b61c175e1 /= local10_22_m52aa027b61c175e1;
                  local8_21_m52aa027b61c175e1 /= local10_22_m52aa027b61c175e1;
                  double local12_23_m52aa027b61c175e1 = this.random.nextDouble();

                  while (local12_23_m52aa027b61c175e1 < local10_22_m52aa027b61c175e1) {
                     local12_23_m52aa027b61c175e1 += 1.8 - local2_18_m52aa027b61c175e1 + this.random.nextDouble() * (1.7 - local2_18_m52aa027b61c175e1);
                     this.level()
                        .addParticle(
                           ParticleTypes.BUBBLE,
                           this.getX() + local4_19_m52aa027b61c175e1 * local12_23_m52aa027b61c175e1,
                           this.getEyeY() + local6_20_m52aa027b61c175e1 * local12_23_m52aa027b61c175e1,
                           this.getZ() + local8_21_m52aa027b61c175e1 * local12_23_m52aa027b61c175e1,
                           0.0,
                           0.0,
                           0.0
                        );
                  }
               }
            }
         }

         if (this.isInWaterOrBubble()) {
            this.setAirSupply(300);
         } else if (this.onGround()) {
            this.setDeltaMovement(
               this.getDeltaMovement().add((this.random.nextFloat() * 2.0F - 1.0F) * 0.4F, 0.5, (this.random.nextFloat() * 2.0F - 1.0F) * 0.4F)
            );
            this.setYRot(this.random.nextFloat() * 360.0F);
            this.setOnGround(false);
            this.hasImpulse = true;
         }

         if (this.hasActiveAttackTarget()) {
            this.setYRot(this.yHeadRot);
         }
      }

      super.aiStep();
   }

   @Override
   public int getAmbientSoundInterval() {
      return 160;
   }

   public int getAttackDuration() {
      return 80;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isInWaterOrBubble() ? SoundEvents.GUARDIAN_AMBIENT : SoundEvents.GUARDIAN_AMBIENT_LAND;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m1287eceb347cb82c) {
      return new WaterBoundPathNavigation(this, arg0_m1287eceb347cb82c);
   }

   void setActiveAttackTarget(int arg0_me3a15de32b7ed632) {
      this.entityData.set(DATA_ID_ATTACK_TARGET, arg0_me3a15de32b7ed632);
   }

   @Nullable
   public LivingEntity getActiveAttackTarget() {
      if (!this.hasActiveAttackTarget()) {
         return null;
      }

      if (this.level().isClientSide) {
         if (this.clientSideCachedAttackTarget != null) {
            return this.clientSideCachedAttackTarget;
         } else {
            Entity local1_3_ma740a5b1fa9bf1d2 = this.level().getEntity(this.entityData.get(DATA_ID_ATTACK_TARGET));
            if (local1_3_ma740a5b1fa9bf1d2 instanceof LivingEntity) {
               this.clientSideCachedAttackTarget = (LivingEntity)local1_3_ma740a5b1fa9bf1d2;
               return this.clientSideCachedAttackTarget;
            } else {
               return null;
            }
         }
      } else {
         return this.getTarget();
      }
   }

   public float getClientSideAttackTime() {
      return this.clientSideAttackTime;
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m167ce60a5c888fd1, LevelReader arg1_m167ce60a5c888fd1) {
      return arg1_m167ce60a5c888fd1.getFluidState(arg0_m167ce60a5c888fd1).is(FluidTags.WATER)
         ? 10.0F + arg1_m167ce60a5c888fd1.getPathfindingCostFromLightLevels(arg0_m167ce60a5c888fd1)
         : super.getWalkTargetValue(arg0_m167ce60a5c888fd1, arg1_m167ce60a5c888fd1);
   }

   public boolean hasActiveAttackTarget() {
      return this.entityData.get(DATA_ID_ATTACK_TARGET) != 0;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m1976f008058f9041, DamageSource arg1_m1976f008058f9041, float arg2_m1976f008058f9041) {
      if (!this.isMoving()
         && !arg1_m1976f008058f9041.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)
         && !arg1_m1976f008058f9041.is(DamageTypes.THORNS)
         && arg1_m1976f008058f9041.getDirectEntity() instanceof LivingEntity local4_1_m1976f008058f9041) {
         local4_1_m1976f008058f9041.hurtServer(arg0_m1976f008058f9041, this.damageSources().thorns(this), 2.0F);
      }

      if (this.randomStrollGoal != null) {
         this.randomStrollGoal.trigger();
      }

      return super.hurtServer(arg0_m1976f008058f9041, arg1_m1976f008058f9041, arg2_m1976f008058f9041);
   }

   public Guardian(EntityType<? extends Guardian> arg0_m828c5923abf18eaf, Level arg1_m828c5923abf18eaf) {
      super(arg0_m828c5923abf18eaf, arg1_m828c5923abf18eaf);
      this.xpReward = 10;
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.moveControl = new Guardian.GuardianMoveControl(this);
      this.clientSideTailAnimation = this.random.nextFloat();
      this.clientSideTailAnimationO = this.clientSideTailAnimation;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_me0a1c8c0d81c3173) {
      return this.isInWaterOrBubble() ? SoundEvents.GUARDIAN_HURT : SoundEvents.GUARDIAN_HURT_LAND;
   }

   public static boolean checkGuardianSpawnRules(
      EntityType<? extends Guardian> arg0_m1648bc18f9f48843,
      LevelAccessor arg1_m1648bc18f9f48843,
      EntitySpawnReason arg2_m1648bc18f9f48843,
      BlockPos arg3_m1648bc18f9f48843,
      RandomSource arg4_m1648bc18f9f48843
   ) {
      return (arg4_m1648bc18f9f48843.nextInt(20) == 0 || !arg1_m1648bc18f9f48843.canSeeSkyFromBelowWater(arg3_m1648bc18f9f48843))
         && arg1_m1648bc18f9f48843.getDifficulty() != Difficulty.PEACEFUL
         && (EntitySpawnReason.isSpawner(arg2_m1648bc18f9f48843) || arg1_m1648bc18f9f48843.getFluidState(arg3_m1648bc18f9f48843).is(FluidTags.WATER))
         && arg1_m1648bc18f9f48843.getFluidState(arg3_m1648bc18f9f48843.below()).is(FluidTags.WATER);
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_me3f4e486eaefde32) {
      return arg0_me3f4e486eaefde32.isUnobstructed(this);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m0945d4ce05cf686d) {
      super.defineSynchedData(arg0_m0945d4ce05cf686d);
      arg0_m0945d4ce05cf686d.define(DATA_ID_MOVING, false);
      arg0_m0945d4ce05cf686d.define(DATA_ID_ATTACK_TARGET, 0);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mb91f031a754ba8a5) {
      super.onSyncedDataUpdated(arg0_mb91f031a754ba8a5);
      if (DATA_ID_ATTACK_TARGET.equals(arg0_mb91f031a754ba8a5)) {
         this.clientSideAttackTime = 0;
         this.clientSideCachedAttackTarget = null;
      }
   }

   public float getTailAnimation(float arg0_m9ffcafc13cc77d3b) {
      return Mth.lerp(arg0_m9ffcafc13cc77d3b, this.clientSideTailAnimationO, this.clientSideTailAnimation);
   }

   public float getSpikesAnimation(float arg0_ma2d701c80d2c8691) {
      return Mth.lerp(arg0_ma2d701c80d2c8691, this.clientSideSpikesAnimationO, this.clientSideSpikesAnimation);
   }

   @Override
   public void travel(Vec3 arg0_mfc63f1ce756a2b5f) {
      if (this.isControlledByLocalInstance() && this.isInWater()) {
         this.moveRelative(0.1F, arg0_mfc63f1ce756a2b5f);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
         if (!this.isMoving() && this.getTarget() == null) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
         }
      } else {
         super.travel(arg0_mfc63f1ce756a2b5f);
      }
   }

   @Override
   public int getMaxHeadXRot() {
      return 180;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.MAX_HEALTH, 30.0);
   }

   protected SoundEvent getFlopSound() {
      return SoundEvents.GUARDIAN_FLOP;
   }

   public boolean isMoving() {
      return this.entityData.get(DATA_ID_MOVING);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return this.isInWaterOrBubble() ? SoundEvents.GUARDIAN_DEATH : SoundEvents.GUARDIAN_DEATH_LAND;
   }

   void setMoving(boolean arg0_mb824991fc5b27fc0) {
      this.entityData.set(DATA_ID_MOVING, arg0_mb824991fc5b27fc0);
   }

   public float getAttackAnimationScale(float arg0_mf18bbf7e2109efb0) {
      return (this.clientSideAttackTime + arg0_mf18bbf7e2109efb0) / this.getAttackDuration();
   }

   static class GuardianAttackGoal extends Goal {
      private final Guardian guardian;
      private int attackTime;
      private final boolean elder;

      @Override
      public void stop() {
         this.guardian.setActiveAttackTarget(0);
         this.guardian.setTarget(null);
         this.guardian.randomStrollGoal.trigger();
      }

      public GuardianAttackGoal(Guardian arg0_mdeb3ee4a2f25951e) {
         this.guardian = arg0_mdeb3ee4a2f25951e;
         this.elder = arg0_mdeb3ee4a2f25951e instanceof ElderGuardian;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public void start() {
         this.attackTime = -10;
         this.guardian.getNavigation().stop();
         LivingEntity local1_1_mc104c9c6cf10613d = this.guardian.getTarget();
         if (local1_1_mc104c9c6cf10613d != null) {
            this.guardian.getLookControl().setLookAt(local1_1_mc104c9c6cf10613d, 90.0F, 90.0F);
         }

         this.guardian.hasImpulse = true;
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && (this.elder || this.guardian.getTarget() != null && this.guardian.distanceToSqr(this.guardian.getTarget()) > 9.0);
      }

      @Override
      public void tick() {
         LivingEntity local1_1_mde422613dab17dab = this.guardian.getTarget();
         if (local1_1_mde422613dab17dab != null) {
            this.guardian.getNavigation().stop();
            this.guardian.getLookControl().setLookAt(local1_1_mde422613dab17dab, 90.0F, 90.0F);
            if (!this.guardian.hasLineOfSight(local1_1_mde422613dab17dab)) {
               this.guardian.setTarget(null);
            } else {
               this.attackTime++;
               if (this.attackTime == 0) {
                  this.guardian.setActiveAttackTarget(local1_1_mde422613dab17dab.getId());
                  if (!this.guardian.isSilent()) {
                     this.guardian.level().broadcastEntityEvent(this.guardian, (byte)21);
                  }
               } else if (this.attackTime >= this.guardian.getAttackDuration()) {
                  float local2_4_mde422613dab17dab = 1.0F;
                  if (this.guardian.level().getDifficulty() == Difficulty.HARD) {
                     local2_4_mde422613dab17dab += 2.0F;
                  }

                  if (this.elder) {
                     local2_4_mde422613dab17dab += 2.0F;
                  }

                  ServerLevel local3_7_mde422613dab17dab = getServerLevel(this.guardian);
                  local1_1_mde422613dab17dab.hurtServer(
                     local3_7_mde422613dab17dab, this.guardian.damageSources().indirectMagic(this.guardian, this.guardian), local2_4_mde422613dab17dab
                  );
                  this.guardian.doHurtTarget(local3_7_mde422613dab17dab, local1_1_mde422613dab17dab);
                  this.guardian.setTarget(null);
               }

               super.tick();
            }
         }
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public boolean canUse() {
         LivingEntity local1_1_ma8afdff137344f37 = this.guardian.getTarget();
         return local1_1_ma8afdff137344f37 != null && local1_1_ma8afdff137344f37.isAlive();
      }
   }

   static class GuardianAttackSelector implements TargetingConditions.Selector {
      private final Guardian guardian;

      public GuardianAttackSelector(Guardian var1) {
         this.guardian = var1;
      }

      @Override
      public boolean test(@Nullable LivingEntity var1, ServerLevel var2) {
         return (var1 instanceof Player || var1 instanceof Squid || var1 instanceof Axolotl) && var1.distanceToSqr(this.guardian) > 9.0;
      }
   }

   static class GuardianMoveControl extends MoveControl {
      private final Guardian guardian;

      public GuardianMoveControl(Guardian arg0_md28ff949528f3014) {
         super(arg0_md28ff949528f3014);
         this.guardian = arg0_md28ff949528f3014;
      }

      @Override
      public void tick() {
         if (this.operation == MoveControl.Operation.MOVE_TO && !this.guardian.getNavigation().isDone()) {
            Vec3 local1_1_m564f8cd64aec2b9a = new Vec3(
               this.wantedX - this.guardian.getX(), this.wantedY - this.guardian.getY(), this.wantedZ - this.guardian.getZ()
            );
            double local2_2_m564f8cd64aec2b9a = local1_1_m564f8cd64aec2b9a.length();
            double local4_3_m564f8cd64aec2b9a = local1_1_m564f8cd64aec2b9a.x / local2_2_m564f8cd64aec2b9a;
            double local6_4_m564f8cd64aec2b9a = local1_1_m564f8cd64aec2b9a.y / local2_2_m564f8cd64aec2b9a;
            double local8_5_m564f8cd64aec2b9a = local1_1_m564f8cd64aec2b9a.z / local2_2_m564f8cd64aec2b9a;
            float local10_6_m564f8cd64aec2b9a = (float)(Mth.atan2(local1_1_m564f8cd64aec2b9a.z, local1_1_m564f8cd64aec2b9a.x) * 180.0 / (float) Math.PI)
               - 90.0F;
            this.guardian.setYRot(this.rotlerp(this.guardian.getYRot(), local10_6_m564f8cd64aec2b9a, 90.0F));
            this.guardian.yBodyRot = this.guardian.getYRot();
            float local11_7_m564f8cd64aec2b9a = (float)(this.speedModifier * this.guardian.getAttributeValue(Attributes.MOVEMENT_SPEED));
            float local12_8_m564f8cd64aec2b9a = Mth.lerp(0.125F, this.guardian.getSpeed(), local11_7_m564f8cd64aec2b9a);
            this.guardian.setSpeed(local12_8_m564f8cd64aec2b9a);
            double local13_9_m564f8cd64aec2b9a = Math.sin((this.guardian.tickCount + this.guardian.getId()) * 0.5) * 0.05;
            double local15_10_m564f8cd64aec2b9a = Math.cos(this.guardian.getYRot() * (float) (Math.PI / 180.0));
            double local17_11_m564f8cd64aec2b9a = Math.sin(this.guardian.getYRot() * (float) (Math.PI / 180.0));
            double local19_12_m564f8cd64aec2b9a = Math.sin((this.guardian.tickCount + this.guardian.getId()) * 0.75) * 0.05;
            this.guardian
               .setDeltaMovement(
                  this.guardian
                     .getDeltaMovement()
                     .add(
                        local13_9_m564f8cd64aec2b9a * local15_10_m564f8cd64aec2b9a,
                        local19_12_m564f8cd64aec2b9a * (local17_11_m564f8cd64aec2b9a + local15_10_m564f8cd64aec2b9a) * 0.25
                           + local12_8_m564f8cd64aec2b9a * local6_4_m564f8cd64aec2b9a * 0.1,
                        local13_9_m564f8cd64aec2b9a * local17_11_m564f8cd64aec2b9a
                     )
               );
            LookControl local21_13_m564f8cd64aec2b9a = this.guardian.getLookControl();
            double local22_14_m564f8cd64aec2b9a = this.guardian.getX() + local4_3_m564f8cd64aec2b9a * 2.0;
            double local24_15_m564f8cd64aec2b9a = this.guardian.getEyeY() + local6_4_m564f8cd64aec2b9a / local2_2_m564f8cd64aec2b9a;
            double local26_16_m564f8cd64aec2b9a = this.guardian.getZ() + local8_5_m564f8cd64aec2b9a * 2.0;
            double local28_17_m564f8cd64aec2b9a = local21_13_m564f8cd64aec2b9a.getWantedX();
            double local30_18_m564f8cd64aec2b9a = local21_13_m564f8cd64aec2b9a.getWantedY();
            double local32_19_m564f8cd64aec2b9a = local21_13_m564f8cd64aec2b9a.getWantedZ();
            if (!local21_13_m564f8cd64aec2b9a.isLookingAtTarget()) {
               local28_17_m564f8cd64aec2b9a = local22_14_m564f8cd64aec2b9a;
               local30_18_m564f8cd64aec2b9a = local24_15_m564f8cd64aec2b9a;
               local32_19_m564f8cd64aec2b9a = local26_16_m564f8cd64aec2b9a;
            }

            this.guardian
               .getLookControl()
               .setLookAt(
                  Mth.lerp(0.125, local28_17_m564f8cd64aec2b9a, local22_14_m564f8cd64aec2b9a),
                  Mth.lerp(0.125, local30_18_m564f8cd64aec2b9a, local24_15_m564f8cd64aec2b9a),
                  Mth.lerp(0.125, local32_19_m564f8cd64aec2b9a, local26_16_m564f8cd64aec2b9a),
                  10.0F,
                  40.0F
               );
            this.guardian.setMoving(true);
         } else {
            this.guardian.setSpeed(0.0F);
            this.guardian.setMoving(false);
         }
      }
   }
}
