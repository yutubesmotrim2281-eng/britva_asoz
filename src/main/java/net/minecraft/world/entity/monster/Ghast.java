package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Ghast extends FlyingMob implements Enemy {
   private static final EntityDataAccessor<Boolean> DATA_IS_CHARGING = SynchedEntityData.defineId(Ghast.class, EntityDataSerializers.BOOLEAN);
   private int explosionPower = 1;

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.GHAST_AMBIENT;
   }

   @Override
   protected float getSoundVolume() {
      return 5.0F;
   }

   public boolean isCharging() {
      return this.entityData.get(DATA_IS_CHARGING);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m884fca4beb3672e3) {
      return SoundEvents.GHAST_HURT;
   }

   private static boolean isReflectedFireball(DamageSource arg0_m144627a86066fadd) {
      return arg0_m144627a86066fadd.getDirectEntity() instanceof LargeFireball && arg0_m144627a86066fadd.getEntity() instanceof Player;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return true;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.GHAST_DEATH;
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   @Override
   public boolean isInvulnerableTo(ServerLevel arg0_mae7ca80de1aa848c, DamageSource arg1_mae7ca80de1aa848c) {
      return this.isInvulnerable() && !arg1_mae7ca80de1aa848c.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
         || !isReflectedFireball(arg1_mae7ca80de1aa848c) && super.isInvulnerableTo(arg0_mae7ca80de1aa848c, arg1_mae7ca80de1aa848c);
   }

   public static boolean checkGhastSpawnRules(
      EntityType<Ghast> arg0_m6e31b42fcb6d8518,
      LevelAccessor arg1_m6e31b42fcb6d8518,
      EntitySpawnReason arg2_m6e31b42fcb6d8518,
      BlockPos arg3_m6e31b42fcb6d8518,
      RandomSource arg4_m6e31b42fcb6d8518
   ) {
      return arg1_m6e31b42fcb6d8518.getDifficulty() != Difficulty.PEACEFUL
         && arg4_m6e31b42fcb6d8518.nextInt(20) == 0
         && checkMobSpawnRules(arg0_m6e31b42fcb6d8518, arg1_m6e31b42fcb6d8518, arg2_m6e31b42fcb6d8518, arg3_m6e31b42fcb6d8518, arg4_m6e31b42fcb6d8518);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mf81cd872567387d0) {
      super.defineSynchedData(arg0_mf81cd872567387d0);
      arg0_mf81cd872567387d0.define(DATA_IS_CHARGING, false);
   }

   @Override
   public int getMaxSpawnClusterSize() {
      return 1;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m650661370145705b, DamageSource arg1_m650661370145705b, float arg2_m650661370145705b) {
      if (isReflectedFireball(arg1_m650661370145705b)) {
         super.hurtServer(arg0_m650661370145705b, arg1_m650661370145705b, 1000.0F);
         return true;
      } else {
         return this.isInvulnerableTo(arg0_m650661370145705b, arg1_m650661370145705b)
            ? false
            : super.hurtServer(arg0_m650661370145705b, arg1_m650661370145705b, arg2_m650661370145705b);
      }
   }

   public int getExplosionPower() {
      return this.explosionPower;
   }

   public Ghast(EntityType<? extends Ghast> arg0_m379c443dfcedfe2c, Level arg1_m379c443dfcedfe2c) {
      super(arg0_m379c443dfcedfe2c, arg1_m379c443dfcedfe2c);
      this.xpReward = 5;
      this.moveControl = new Ghast.GhastMoveControl(this);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m837da35ee786e0a1) {
      super.addAdditionalSaveData(arg0_m837da35ee786e0a1);
      arg0_m837da35ee786e0a1.putByte("ExplosionPower", (byte)this.explosionPower);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.FOLLOW_RANGE, 100.0);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m6527731841f8a7e8) {
      super.readAdditionalSaveData(arg0_m6527731841f8a7e8);
      if (arg0_m6527731841f8a7e8.contains("ExplosionPower", 99)) {
         this.explosionPower = arg0_m6527731841f8a7e8.getByte("ExplosionPower");
      }
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(5, new Ghast.RandomFloatAroundGoal(this));
      this.goalSelector.addGoal(7, new Ghast.GhastLookGoal(this));
      this.goalSelector.addGoal(7, new Ghast.GhastShootFireballGoal(this));
      this.targetSelector
         .addGoal(
            1,
            new NearestAttackableTargetGoal<>(
               this,
               Player.class,
               10,
               true,
               false,
               (arg0_m2b4056f68d7ec102, arg1_m2b4056f68d7ec102) -> Math.abs(arg0_m2b4056f68d7ec102.getY() - this.getY()) <= 4.0
            )
         );
   }

   public void setCharging(boolean arg0_m77b3546c718b3cbc) {
      this.entityData.set(DATA_IS_CHARGING, arg0_m77b3546c718b3cbc);
   }

   static class GhastLookGoal extends Goal {
      private final Ghast ghast;

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public boolean canUse() {
         return true;
      }

      public GhastLookGoal(Ghast arg0_mb5c24cfcc403bffd) {
         this.ghast = arg0_mb5c24cfcc403bffd;
         this.setFlags(EnumSet.of(Goal.Flag.LOOK));
      }

      @Override
      public void tick() {
         if (this.ghast.getTarget() == null) {
            Vec3 local1_1_mc48d822ef32c10c4 = this.ghast.getDeltaMovement();
            this.ghast.setYRot(-((float)Mth.atan2(local1_1_mc48d822ef32c10c4.x, local1_1_mc48d822ef32c10c4.z)) * (180.0F / (float)Math.PI));
            this.ghast.yBodyRot = this.ghast.getYRot();
         } else {
            LivingEntity local1_4_mc48d822ef32c10c4 = this.ghast.getTarget();
            double local2_5_mc48d822ef32c10c4 = 64.0;
            if (local1_4_mc48d822ef32c10c4.distanceToSqr(this.ghast) < 4096.0) {
               double local4_6_mc48d822ef32c10c4 = local1_4_mc48d822ef32c10c4.getX() - this.ghast.getX();
               double local6_7_mc48d822ef32c10c4 = local1_4_mc48d822ef32c10c4.getZ() - this.ghast.getZ();
               this.ghast.setYRot(-((float)Mth.atan2(local4_6_mc48d822ef32c10c4, local6_7_mc48d822ef32c10c4)) * (180.0F / (float)Math.PI));
               this.ghast.yBodyRot = this.ghast.getYRot();
            }
         }
      }
   }

   static class GhastMoveControl extends MoveControl {
      private final Ghast ghast;
      private int floatDuration;

      public GhastMoveControl(Ghast arg0_mae8202d87c8b3056) {
         super(arg0_mae8202d87c8b3056);
         this.ghast = arg0_mae8202d87c8b3056;
      }

      private boolean canReach(Vec3 arg0_me77ae1d62f5bcbe7, int arg1_me77ae1d62f5bcbe7) {
         AABB local3_1_me77ae1d62f5bcbe7 = this.ghast.getBoundingBox();

         for (int local4_2_me77ae1d62f5bcbe7 = 1; local4_2_me77ae1d62f5bcbe7 < arg1_me77ae1d62f5bcbe7; local4_2_me77ae1d62f5bcbe7++) {
            local3_1_me77ae1d62f5bcbe7 = local3_1_me77ae1d62f5bcbe7.move(arg0_me77ae1d62f5bcbe7);
            if (!this.ghast.level().noCollision(this.ghast, local3_1_me77ae1d62f5bcbe7)) {
               return false;
            }
         }

         return true;
      }

      @Override
      public void tick() {
         if (this.operation == MoveControl.Operation.MOVE_TO && this.floatDuration-- <= 0) {
            this.floatDuration = this.floatDuration + this.ghast.getRandom().nextInt(5) + 2;
            Vec3 local1_1_m7bf4f0b79a6e52b1 = new Vec3(this.wantedX - this.ghast.getX(), this.wantedY - this.ghast.getY(), this.wantedZ - this.ghast.getZ());
            double local2_2_m7bf4f0b79a6e52b1 = local1_1_m7bf4f0b79a6e52b1.length();
            local1_1_m7bf4f0b79a6e52b1 = local1_1_m7bf4f0b79a6e52b1.normalize();
            if (this.canReach(local1_1_m7bf4f0b79a6e52b1, Mth.ceil(local2_2_m7bf4f0b79a6e52b1))) {
               this.ghast.setDeltaMovement(this.ghast.getDeltaMovement().add(local1_1_m7bf4f0b79a6e52b1.scale(0.1)));
            } else {
               this.operation = MoveControl.Operation.WAIT;
            }
         }
      }
   }

   static class GhastShootFireballGoal extends Goal {
      private final Ghast ghast;
      public int chargeTime;

      public GhastShootFireballGoal(Ghast arg0_m2d164f8f6254f565) {
         this.ghast = arg0_m2d164f8f6254f565;
      }

      @Override
      public boolean canUse() {
         return this.ghast.getTarget() != null;
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public void start() {
         this.chargeTime = 0;
      }

      @Override
      public void stop() {
         this.ghast.setCharging(false);
      }

      @Override
      public void tick() {
         LivingEntity local1_1_m450dd743cc67a50a = this.ghast.getTarget();
         if (local1_1_m450dd743cc67a50a != null) {
            double local2_2_m450dd743cc67a50a = 64.0;
            if (local1_1_m450dd743cc67a50a.distanceToSqr(this.ghast) < 4096.0 && this.ghast.hasLineOfSight(local1_1_m450dd743cc67a50a)) {
               Level local4_3_m450dd743cc67a50a = this.ghast.level();
               this.chargeTime++;
               if (this.chargeTime == 10 && !this.ghast.isSilent()) {
                  local4_3_m450dd743cc67a50a.levelEvent(null, 1015, this.ghast.blockPosition(), 0);
               }

               if (this.chargeTime == 20) {
                  double local5_5_m450dd743cc67a50a = 4.0;
                  Vec3 local7_6_m450dd743cc67a50a = this.ghast.getViewVector(1.0F);
                  double local8_7_m450dd743cc67a50a = local1_1_m450dd743cc67a50a.getX() - (this.ghast.getX() + local7_6_m450dd743cc67a50a.x * 4.0);
                  double local10_8_m450dd743cc67a50a = local1_1_m450dd743cc67a50a.getY(0.5) - (0.5 + this.ghast.getY(0.5));
                  double local12_9_m450dd743cc67a50a = local1_1_m450dd743cc67a50a.getZ() - (this.ghast.getZ() + local7_6_m450dd743cc67a50a.z * 4.0);
                  Vec3 local14_10_m450dd743cc67a50a = new Vec3(local8_7_m450dd743cc67a50a, local10_8_m450dd743cc67a50a, local12_9_m450dd743cc67a50a);
                  if (!this.ghast.isSilent()) {
                     local4_3_m450dd743cc67a50a.levelEvent(null, 1016, this.ghast.blockPosition(), 0);
                  }

                  LargeFireball local15_12_m450dd743cc67a50a = new LargeFireball(
                     local4_3_m450dd743cc67a50a, this.ghast, local14_10_m450dd743cc67a50a.normalize(), this.ghast.getExplosionPower()
                  );
                  local15_12_m450dd743cc67a50a.setPos(
                     this.ghast.getX() + local7_6_m450dd743cc67a50a.x * 4.0,
                     this.ghast.getY(0.5) + 0.5,
                     local15_12_m450dd743cc67a50a.getZ() + local7_6_m450dd743cc67a50a.z * 4.0
                  );
                  local4_3_m450dd743cc67a50a.addFreshEntity(local15_12_m450dd743cc67a50a);
                  this.chargeTime = -40;
               }
            } else if (this.chargeTime > 0) {
               this.chargeTime--;
            }

            this.ghast.setCharging(this.chargeTime > 10);
         }
      }
   }

   static class RandomFloatAroundGoal extends Goal {
      private final Ghast ghast;

      @Override
      public void start() {
         RandomSource local1_1_m93ec4faa4f7f12c6 = this.ghast.getRandom();
         double local2_2_m93ec4faa4f7f12c6 = this.ghast.getX() + (local1_1_m93ec4faa4f7f12c6.nextFloat() * 2.0F - 1.0F) * 16.0F;
         double local4_3_m93ec4faa4f7f12c6 = this.ghast.getY() + (local1_1_m93ec4faa4f7f12c6.nextFloat() * 2.0F - 1.0F) * 16.0F;
         double local6_4_m93ec4faa4f7f12c6 = this.ghast.getZ() + (local1_1_m93ec4faa4f7f12c6.nextFloat() * 2.0F - 1.0F) * 16.0F;
         this.ghast.getMoveControl().setWantedPosition(local2_2_m93ec4faa4f7f12c6, local4_3_m93ec4faa4f7f12c6, local6_4_m93ec4faa4f7f12c6, 1.0);
      }

      @Override
      public boolean canContinueToUse() {
         return false;
      }

      @Override
      public boolean canUse() {
         MoveControl local1_1_m313d81507b618059 = this.ghast.getMoveControl();
         if (!local1_1_m313d81507b618059.hasWanted()) {
            return true;
         }

         double local2_3_m313d81507b618059 = local1_1_m313d81507b618059.getWantedX() - this.ghast.getX();
         double local4_4_m313d81507b618059 = local1_1_m313d81507b618059.getWantedY() - this.ghast.getY();
         double local6_5_m313d81507b618059 = local1_1_m313d81507b618059.getWantedZ() - this.ghast.getZ();
         double local8_6_m313d81507b618059 = local2_3_m313d81507b618059 * local2_3_m313d81507b618059
            + local4_4_m313d81507b618059 * local4_4_m313d81507b618059
            + local6_5_m313d81507b618059 * local6_5_m313d81507b618059;
         return local8_6_m313d81507b618059 < 1.0 || local8_6_m313d81507b618059 > 3600.0;
      }

      public RandomFloatAroundGoal(Ghast arg0_m22a377eb84628e96) {
         this.ghast = arg0_m22a377eb84628e96;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
   }
}
