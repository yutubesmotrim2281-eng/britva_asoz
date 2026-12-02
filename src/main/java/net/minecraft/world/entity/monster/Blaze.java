package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Blaze extends Monster {
   private float allowedHeightOffset = 0.5F;
   private int nextHeightOffsetChangeTick;
   private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Blaze.class, EntityDataSerializers.BYTE);

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(4, new Blaze.BlazeAttackGoal(this));
      this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0, 0.0F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.BLAZE_AMBIENT;
   }

   @Override
   public void aiStep() {
      if (!this.onGround() && this.getDeltaMovement().y < 0.0) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
      }

      if (this.level().isClientSide) {
         if (this.random.nextInt(24) == 0 && !this.isSilent()) {
            this.level()
               .playLocalSound(
                  this.getX() + 0.5,
                  this.getY() + 0.5,
                  this.getZ() + 0.5,
                  SoundEvents.BLAZE_BURN,
                  this.getSoundSource(),
                  1.0F + this.random.nextFloat(),
                  this.random.nextFloat() * 0.7F + 0.3F,
                  false
               );
         }

         for (int local1_3_m90e374b681f0e3de = 0; local1_3_m90e374b681f0e3de < 2; local1_3_m90e374b681f0e3de++) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.0, 0.0);
         }
      }

      super.aiStep();
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m58609aa79bbbd99f) {
      this.nextHeightOffsetChangeTick--;
      if (this.nextHeightOffsetChangeTick <= 0) {
         this.nextHeightOffsetChangeTick = 100;
         this.allowedHeightOffset = (float)this.random.triangle(0.5, 6.891);
      }

      LivingEntity local2_2_m58609aa79bbbd99f = this.getTarget();
      if (local2_2_m58609aa79bbbd99f != null
         && local2_2_m58609aa79bbbd99f.getEyeY() > this.getEyeY() + this.allowedHeightOffset
         && this.canAttack(local2_2_m58609aa79bbbd99f)) {
         Vec3 local3_3_m58609aa79bbbd99f = this.getDeltaMovement();
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, (0.3F - local3_3_m58609aa79bbbd99f.y) * 0.3F, 0.0));
         this.hasImpulse = true;
      }

      super.customServerAiStep(arg0_m58609aa79bbbd99f);
   }

   public Blaze(EntityType<? extends Blaze> arg0_m7f17842cb05435a2, Level arg1_m7f17842cb05435a2) {
      super(arg0_m7f17842cb05435a2, arg1_m7f17842cb05435a2);
      this.setPathfindingMalus(PathType.WATER, -1.0F);
      this.setPathfindingMalus(PathType.LAVA, 8.0F);
      this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
      this.xpReward = 10;
   }

   private boolean isCharged() {
      return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.BLAZE_DEATH;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m638064db5dffbbf9) {
      return SoundEvents.BLAZE_HURT;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mbcea9559770742bf) {
      super.defineSynchedData(arg0_mbcea9559770742bf);
      arg0_mbcea9559770742bf.define(DATA_FLAGS_ID, (byte)0);
   }

   @Override
   public boolean isSensitiveToWater() {
      return true;
   }

   @Override
   public boolean isOnFire() {
      return this.isCharged();
   }

   void setCharged(boolean arg0_mdfcab7813696c292) {
      byte local2_1_mdfcab7813696c292 = this.entityData.get(DATA_FLAGS_ID);
      if (arg0_mdfcab7813696c292) {
         local2_1_mdfcab7813696c292 = (byte)(local2_1_mdfcab7813696c292 | 1);
      } else {
         local2_1_mdfcab7813696c292 = (byte)(local2_1_mdfcab7813696c292 & -2);
      }

      this.entityData.set(DATA_FLAGS_ID, local2_1_mdfcab7813696c292);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.MOVEMENT_SPEED, 0.23F).add(Attributes.FOLLOW_RANGE, 48.0);
   }

   @Override
   public float getLightLevelDependentMagicValue() {
      return 1.0F;
   }

   static class BlazeAttackGoal extends Goal {
      private final Blaze blaze;
      private int attackStep;
      private int attackTime;
      private int lastSeen;

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      private double getFollowDistance() {
         return this.blaze.getAttributeValue(Attributes.FOLLOW_RANGE);
      }

      @Override
      public boolean canUse() {
         LivingEntity local1_1_m634b38d3fe7cb4c7 = this.blaze.getTarget();
         return local1_1_m634b38d3fe7cb4c7 != null && local1_1_m634b38d3fe7cb4c7.isAlive() && this.blaze.canAttack(local1_1_m634b38d3fe7cb4c7);
      }

      @Override
      public void stop() {
         this.blaze.setCharged(false);
         this.lastSeen = 0;
      }

      @Override
      public void start() {
         this.attackStep = 0;
      }

      public BlazeAttackGoal(Blaze arg0_ma88b3c50bc571f01) {
         this.blaze = arg0_ma88b3c50bc571f01;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public void tick() {
         this.attackTime--;
         LivingEntity local1_1_mdc83d03f97f65498 = this.blaze.getTarget();
         if (local1_1_mdc83d03f97f65498 != null) {
            boolean local2_2_mdc83d03f97f65498 = this.blaze.getSensing().hasLineOfSight(local1_1_mdc83d03f97f65498);
            if (local2_2_mdc83d03f97f65498) {
               this.lastSeen = 0;
            } else {
               this.lastSeen++;
            }

            double local3_5_mdc83d03f97f65498 = this.blaze.distanceToSqr(local1_1_mdc83d03f97f65498);
            if (local3_5_mdc83d03f97f65498 < 4.0) {
               if (!local2_2_mdc83d03f97f65498) {
                  return;
               }

               if (this.attackTime <= 0) {
                  this.attackTime = 20;
                  this.blaze.doHurtTarget(getServerLevel(this.blaze), local1_1_mdc83d03f97f65498);
               }

               this.blaze
                  .getMoveControl()
                  .setWantedPosition(local1_1_mdc83d03f97f65498.getX(), local1_1_mdc83d03f97f65498.getY(), local1_1_mdc83d03f97f65498.getZ(), 1.0);
            } else if (local3_5_mdc83d03f97f65498 < this.getFollowDistance() * this.getFollowDistance() && local2_2_mdc83d03f97f65498) {
               double local5_9_mdc83d03f97f65498 = local1_1_mdc83d03f97f65498.getX() - this.blaze.getX();
               double local7_10_mdc83d03f97f65498 = local1_1_mdc83d03f97f65498.getY(0.5) - this.blaze.getY(0.5);
               double local9_11_mdc83d03f97f65498 = local1_1_mdc83d03f97f65498.getZ() - this.blaze.getZ();
               if (this.attackTime <= 0) {
                  this.attackStep++;
                  if (this.attackStep == 1) {
                     this.attackTime = 60;
                     this.blaze.setCharged(true);
                  } else if (this.attackStep <= 4) {
                     this.attackTime = 6;
                  } else {
                     this.attackTime = 100;
                     this.attackStep = 0;
                     this.blaze.setCharged(false);
                  }

                  if (this.attackStep > 1) {
                     double local11_15_mdc83d03f97f65498 = Math.sqrt(Math.sqrt(local3_5_mdc83d03f97f65498)) * 0.5;
                     if (!this.blaze.isSilent()) {
                        this.blaze.level().levelEvent(null, 1018, this.blaze.blockPosition(), 0);
                     }

                     for (int local13_17_mdc83d03f97f65498 = 0; local13_17_mdc83d03f97f65498 < 1; local13_17_mdc83d03f97f65498++) {
                        Vec3 local14_18_mdc83d03f97f65498 = new Vec3(
                           this.blaze.getRandom().triangle(local5_9_mdc83d03f97f65498, 2.297 * local11_15_mdc83d03f97f65498),
                           local7_10_mdc83d03f97f65498,
                           this.blaze.getRandom().triangle(local9_11_mdc83d03f97f65498, 2.297 * local11_15_mdc83d03f97f65498)
                        );
                        SmallFireball local15_19_mdc83d03f97f65498 = new SmallFireball(this.blaze.level(), this.blaze, local14_18_mdc83d03f97f65498.normalize());
                        local15_19_mdc83d03f97f65498.setPos(
                           local15_19_mdc83d03f97f65498.getX(), this.blaze.getY(0.5) + 0.5, local15_19_mdc83d03f97f65498.getZ()
                        );
                        this.blaze.level().addFreshEntity(local15_19_mdc83d03f97f65498);
                     }
                  }
               }

               this.blaze.getLookControl().setLookAt(local1_1_mdc83d03f97f65498, 10.0F, 10.0F);
            } else if (this.lastSeen < 5) {
               this.blaze
                  .getMoveControl()
                  .setWantedPosition(local1_1_mdc83d03f97f65498.getX(), local1_1_mdc83d03f97f65498.getY(), local1_1_mdc83d03f97f65498.getZ(), 1.0);
            }

            super.tick();
         }
      }
   }
}
