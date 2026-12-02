package net.minecraft.world.entity.monster;

import com.google.common.annotations.VisibleForTesting;
import java.util.EnumSet;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.ConversionType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

public class Slime extends Mob implements Enemy {
   private static final EntityDataAccessor<Integer> ID_SIZE = SynchedEntityData.defineId(Slime.class, EntityDataSerializers.INT);
   public static final int MIN_SIZE = 1;
   public static final int MAX_SIZE = 127;
   public static final int MAX_NATURAL_SIZE = 4;
   public float targetSquish;
   public float squish;
   public float oSquish;
   private boolean wasOnGround;

   protected void decreaseSquish() {
      this.targetSquish *= 0.6F;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new Slime.SlimeFloatGoal(this));
      this.goalSelector.addGoal(2, new Slime.SlimeAttackGoal(this));
      this.goalSelector.addGoal(3, new Slime.SlimeRandomDirectionGoal(this));
      this.goalSelector.addGoal(5, new Slime.SlimeKeepOnJumpingGoal(this));
      this.targetSelector
         .addGoal(
            1,
            new NearestAttackableTargetGoal<>(
               this,
               Player.class,
               10,
               true,
               false,
               (arg0_m8a3b5bd47ad26fe4, arg1_m8a3b5bd47ad26fe4) -> Math.abs(arg0_m8a3b5bd47ad26fe4.getY() - this.getY()) <= 4.0
            )
         );
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
   }

   protected boolean isDealsDamage() {
      return !this.isTiny() && this.isEffectiveAi();
   }

   @Override
   public void refreshDimensions() {
      double local1_1_m73149a67809a40cc = this.getX();
      double local3_2_m73149a67809a40cc = this.getY();
      double local5_3_m73149a67809a40cc = this.getZ();
      super.refreshDimensions();
      this.setPos(local1_1_m73149a67809a40cc, local3_2_m73149a67809a40cc, local5_3_m73149a67809a40cc);
   }

   @Override
   public int getMaxHeadXRot() {
      return 0;
   }

   @Override
   public void push(Entity arg0_mf3988bead612d934) {
      super.push(arg0_mf3988bead612d934);
      if (arg0_mf3988bead612d934 instanceof IronGolem && this.isDealsDamage()) {
         this.dealDamage((LivingEntity)arg0_mf3988bead612d934);
      }
   }

   public Slime(EntityType<? extends Slime> arg0_m58c3ac942af54acb, Level arg1_m58c3ac942af54acb) {
      super(arg0_m58c3ac942af54acb, arg1_m58c3ac942af54acb);
      this.fixupDimensions();
      this.moveControl = new Slime.SlimeMoveControl(this);
   }

   public int getSize() {
      return this.entityData.get(ID_SIZE);
   }

   @Override
   public void remove(Entity.RemovalReason arg0_maaaed6a14fb556f6) {
      int local2_1_maaaed6a14fb556f6 = this.getSize();
      if (!this.level().isClientSide && local2_1_maaaed6a14fb556f6 > 1 && this.isDeadOrDying()) {
         float local3_2_maaaed6a14fb556f6 = this.getDimensions(this.getPose()).width();
         float local4_3_maaaed6a14fb556f6 = local3_2_maaaed6a14fb556f6 / 2.0F;
         int local5_4_maaaed6a14fb556f6 = local2_1_maaaed6a14fb556f6 / 2;
         int local6_5_maaaed6a14fb556f6 = 2 + this.random.nextInt(3);
         PlayerTeam local7_6_maaaed6a14fb556f6 = this.getTeam();

         for (int local8_7_maaaed6a14fb556f6 = 0; local8_7_maaaed6a14fb556f6 < local6_5_maaaed6a14fb556f6; local8_7_maaaed6a14fb556f6++) {
            float local9_8_maaaed6a14fb556f6 = (local8_7_maaaed6a14fb556f6 % 2 - 0.5F) * local4_3_maaaed6a14fb556f6;
            float local10_9_maaaed6a14fb556f6 = (local8_7_maaaed6a14fb556f6 / 2 - 0.5F) * local4_3_maaaed6a14fb556f6;
            this.convertTo(
               this.getType(),
               new ConversionParams(ConversionType.SPLIT_ON_DEATH, false, false, local7_6_maaaed6a14fb556f6),
               EntitySpawnReason.TRIGGERED,
               arg3_m9056651298ad1002 -> {
                  arg3_m9056651298ad1002.setSize(local5_4_maaaed6a14fb556f6, true);
                  arg3_m9056651298ad1002.moveTo(
                     this.getX() + local9_8_maaaed6a14fb556f6,
                     this.getY() + 0.5,
                     this.getZ() + local10_9_maaaed6a14fb556f6,
                     this.random.nextFloat() * 360.0F,
                     0.0F
                  );
               }
            );
         }
      }

      super.remove(arg0_maaaed6a14fb556f6);
   }

   protected int getJumpDelay() {
      return this.random.nextInt(20) + 10;
   }

   public boolean isTiny() {
      return this.getSize() <= 1;
   }

   protected SoundEvent getSquishSound() {
      return this.isTiny() ? SoundEvents.SLIME_SQUISH_SMALL : SoundEvents.SLIME_SQUISH;
   }

   @Override
   public void jumpFromGround() {
      Vec3 local1_1_mdb38188966e3f874 = this.getDeltaMovement();
      this.setDeltaMovement(local1_1_mdb38188966e3f874.x, this.getJumpPower(), local1_1_mdb38188966e3f874.z);
      this.hasImpulse = true;
   }

   @Override
   public void tick() {
      this.oSquish = this.squish;
      this.squish = this.squish + (this.targetSquish - this.squish) * 0.5F;
      super.tick();
      if (this.onGround() && !this.wasOnGround) {
         float local1_1_m4e18f4feddb7f58c = this.getDimensions(this.getPose()).width() * 2.0F;
         float local2_2_m4e18f4feddb7f58c = local1_1_m4e18f4feddb7f58c / 2.0F;

         for (int local3_3_m4e18f4feddb7f58c = 0; local3_3_m4e18f4feddb7f58c < local1_1_m4e18f4feddb7f58c * 16.0F; local3_3_m4e18f4feddb7f58c++) {
            float local4_4_m4e18f4feddb7f58c = this.random.nextFloat() * (float) (Math.PI * 2);
            float local5_5_m4e18f4feddb7f58c = this.random.nextFloat() * 0.5F + 0.5F;
            float local6_6_m4e18f4feddb7f58c = Mth.sin(local4_4_m4e18f4feddb7f58c) * local2_2_m4e18f4feddb7f58c * local5_5_m4e18f4feddb7f58c;
            float local7_7_m4e18f4feddb7f58c = Mth.cos(local4_4_m4e18f4feddb7f58c) * local2_2_m4e18f4feddb7f58c * local5_5_m4e18f4feddb7f58c;
            this.level()
               .addParticle(
                  this.getParticleType(), this.getX() + local6_6_m4e18f4feddb7f58c, this.getY(), this.getZ() + local7_7_m4e18f4feddb7f58c, 0.0, 0.0, 0.0
               );
         }

         this.playSound(this.getSquishSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
         this.targetSquish = -0.5F;
      } else if (!this.onGround() && this.wasOnGround) {
         this.targetSquish = 1.0F;
      }

      this.wasOnGround = this.onGround();
      this.decreaseSquish();
   }

   @Override
   public EntityType<? extends Slime> getType() {
      return (EntityType<? extends Slime>)super.getType();
   }

   @VisibleForTesting
   public void setSize(int arg0_m682ce70cf281f2da, boolean arg1_m682ce70cf281f2da) {
      int local3_1_m682ce70cf281f2da = Mth.clamp(arg0_m682ce70cf281f2da, 1, 127);
      this.entityData.set(ID_SIZE, local3_1_m682ce70cf281f2da);
      this.reapplyPosition();
      this.refreshDimensions();
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(local3_1_m682ce70cf281f2da * local3_1_m682ce70cf281f2da);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2F + 0.1F * local3_1_m682ce70cf281f2da);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(local3_1_m682ce70cf281f2da);
      if (arg1_m682ce70cf281f2da) {
         this.setHealth(this.getMaxHealth());
      }

      this.xpReward = local3_1_m682ce70cf281f2da;
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity arg0_m934b884dfe653e2d, EntityDimensions arg1_m934b884dfe653e2d, float arg2_m934b884dfe653e2d) {
      return new Vec3(0.0, arg1_m934b884dfe653e2d.height() - 0.015625 * this.getSize() * arg2_m934b884dfe653e2d, 0.0);
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return this.getSize() > 0;
   }

   float getSoundPitch() {
      float local1_3_m1bc721baf57a453b = this.isTiny() ? 1.4F : 0.8F;
      return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * local1_3_m1bc721baf57a453b;
   }

   protected float getAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m2fc49ace637f1438,
      DifficultyInstance arg1_m2fc49ace637f1438,
      EntitySpawnReason arg2_m2fc49ace637f1438,
      @Nullable SpawnGroupData arg3_m2fc49ace637f1438
   ) {
      RandomSource local5_1_m2fc49ace637f1438 = arg0_m2fc49ace637f1438.getRandom();
      int local6_2_m2fc49ace637f1438 = local5_1_m2fc49ace637f1438.nextInt(3);
      if (local6_2_m2fc49ace637f1438 < 2 && local5_1_m2fc49ace637f1438.nextFloat() < 0.5F * arg1_m2fc49ace637f1438.getSpecialMultiplier()) {
         local6_2_m2fc49ace637f1438++;
      }

      int local7_4_m2fc49ace637f1438 = 1 << local6_2_m2fc49ace637f1438;
      this.setSize(local7_4_m2fc49ace637f1438, true);
      return super.finalizeSpawn(arg0_m2fc49ace637f1438, arg1_m2fc49ace637f1438, arg2_m2fc49ace637f1438, arg3_m2fc49ace637f1438);
   }

   public static boolean checkSlimeSpawnRules(
      EntityType<Slime> arg0_m42e7116c01f52fe6,
      LevelAccessor arg1_m42e7116c01f52fe6,
      EntitySpawnReason arg2_m42e7116c01f52fe6,
      BlockPos arg3_m42e7116c01f52fe6,
      RandomSource arg4_m42e7116c01f52fe6
   ) {
      if (arg1_m42e7116c01f52fe6.getDifficulty() != Difficulty.PEACEFUL) {
         if (EntitySpawnReason.isSpawner(arg2_m42e7116c01f52fe6)) {
            return checkMobSpawnRules(arg0_m42e7116c01f52fe6, arg1_m42e7116c01f52fe6, arg2_m42e7116c01f52fe6, arg3_m42e7116c01f52fe6, arg4_m42e7116c01f52fe6);
         }

         if (arg1_m42e7116c01f52fe6.getBiome(arg3_m42e7116c01f52fe6).is(BiomeTags.ALLOWS_SURFACE_SLIME_SPAWNS)
            && arg3_m42e7116c01f52fe6.getY() > 50
            && arg3_m42e7116c01f52fe6.getY() < 70
            && arg4_m42e7116c01f52fe6.nextFloat() < 0.5F
            && arg4_m42e7116c01f52fe6.nextFloat() < arg1_m42e7116c01f52fe6.getMoonBrightness()
            && arg1_m42e7116c01f52fe6.getMaxLocalRawBrightness(arg3_m42e7116c01f52fe6) <= arg4_m42e7116c01f52fe6.nextInt(8)) {
            return checkMobSpawnRules(arg0_m42e7116c01f52fe6, arg1_m42e7116c01f52fe6, arg2_m42e7116c01f52fe6, arg3_m42e7116c01f52fe6, arg4_m42e7116c01f52fe6);
         }

         if (!(arg1_m42e7116c01f52fe6 instanceof WorldGenLevel)) {
            return false;
         }

         ChunkPos local5_4_m42e7116c01f52fe6 = new ChunkPos(arg3_m42e7116c01f52fe6);
         boolean local6_7_m42e7116c01f52fe6 = WorldgenRandom.seedSlimeChunk(
                  local5_4_m42e7116c01f52fe6.x, local5_4_m42e7116c01f52fe6.z, ((WorldGenLevel)arg1_m42e7116c01f52fe6).getSeed(), 987234911L
               )
               .nextInt(10)
            == 0;
         if (arg4_m42e7116c01f52fe6.nextInt(10) == 0 && local6_7_m42e7116c01f52fe6 && arg3_m42e7116c01f52fe6.getY() < 40) {
            return checkMobSpawnRules(arg0_m42e7116c01f52fe6, arg1_m42e7116c01f52fe6, arg2_m42e7116c01f52fe6, arg3_m42e7116c01f52fe6, arg4_m42e7116c01f52fe6);
         }
      }

      return false;
   }

   @Override
   public void playerTouch(Player arg0_m5ea7dd9c521d1b9f) {
      if (this.isDealsDamage()) {
         this.dealDamage(arg0_m5ea7dd9c521d1b9f);
      }
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   protected void dealDamage(LivingEntity arg0_m3ea1d68ec7a76970) {
      if (this.level() instanceof ServerLevel local2_1_m3ea1d68ec7a76970
         && this.isAlive()
         && this.isWithinMeleeAttackRange(arg0_m3ea1d68ec7a76970)
         && this.hasLineOfSight(arg0_m3ea1d68ec7a76970)) {
         DamageSource local3_2_m3ea1d68ec7a76970 = this.damageSources().mobAttack(this);
         if (arg0_m3ea1d68ec7a76970.hurtServer(local2_1_m3ea1d68ec7a76970, local3_2_m3ea1d68ec7a76970, this.getAttackDamage())) {
            this.playSound(SoundEvents.SLIME_ATTACK, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            EnchantmentHelper.doPostAttackEffects(local2_1_m3ea1d68ec7a76970, arg0_m3ea1d68ec7a76970, local3_2_m3ea1d68ec7a76970);
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m3eb15d330be5d550) {
      super.defineSynchedData(arg0_m3eb15d330be5d550);
      arg0_m3eb15d330be5d550.define(ID_SIZE, 1);
   }

   protected ParticleOptions getParticleType() {
      return ParticleTypes.ITEM_SLIME;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_me5ec2691c94dafc7) {
      if (ID_SIZE.equals(arg0_me5ec2691c94dafc7)) {
         this.refreshDimensions();
         this.setYRot(this.yHeadRot);
         this.yBodyRot = this.yHeadRot;
         if (this.isInWater() && this.random.nextInt(20) == 0) {
            this.doWaterSplashEffect();
         }
      }

      super.onSyncedDataUpdated(arg0_me5ec2691c94dafc7);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mb908e6eea6d9b5e2) {
      super.addAdditionalSaveData(arg0_mb908e6eea6d9b5e2);
      arg0_mb908e6eea6d9b5e2.putInt("Size", this.getSize() - 1);
      arg0_mb908e6eea6d9b5e2.putBoolean("wasOnGround", this.wasOnGround);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return this.isTiny() ? SoundEvents.SLIME_DEATH_SMALL : SoundEvents.SLIME_DEATH;
   }

   @Override
   protected float getSoundVolume() {
      return 0.4F * this.getSize();
   }

   protected SoundEvent getJumpSound() {
      return this.isTiny() ? SoundEvents.SLIME_JUMP_SMALL : SoundEvents.SLIME_JUMP;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m78d195f6ac043b8d) {
      return this.isTiny() ? SoundEvents.SLIME_HURT_SMALL : SoundEvents.SLIME_HURT;
   }

   protected boolean doPlayJumpSound() {
      return this.getSize() > 0;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m47ec191cc114da99) {
      this.setSize(arg0_m47ec191cc114da99.getInt("Size") + 1, false);
      super.readAdditionalSaveData(arg0_m47ec191cc114da99);
      this.wasOnGround = arg0_m47ec191cc114da99.getBoolean("wasOnGround");
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m43646c2a6273b23f) {
      return super.getDefaultDimensions(arg0_m43646c2a6273b23f).scale(this.getSize());
   }

   static class SlimeAttackGoal extends Goal {
      private final Slime slime;
      private int growTiredTimer;

      @Override
      public boolean canUse() {
         LivingEntity var1 = this.slime.getTarget();
         if (var1 == null) {
            return false;
         } else {
            return !this.slime.canAttack(var1) ? false : this.slime.getMoveControl() instanceof Slime.SlimeMoveControl;
         }
      }

      public SlimeAttackGoal(Slime var1) {
         this.slime = var1;
         this.setFlags(EnumSet.of(Goal.Flag.LOOK));
      }

      @Override
      public void start() {
         this.growTiredTimer = reducedTickDelay(300);
         super.start();
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public void tick() {
         LivingEntity var1 = this.slime.getTarget();
         if (var1 != null) {
            this.slime.lookAt(var1, 10.0F, 10.0F);
         }

         if (this.slime.getMoveControl() instanceof Slime.SlimeMoveControl var2) {
            var2.setDirection(this.slime.getYRot(), this.slime.isDealsDamage());
         }
      }

      @Override
      public boolean canContinueToUse() {
         LivingEntity var1 = this.slime.getTarget();
         if (var1 == null) {
            return false;
         } else {
            return !this.slime.canAttack(var1) ? false : --this.growTiredTimer > 0;
         }
      }
   }

   static class SlimeFloatGoal extends Goal {
      private final Slime slime;

      @Override
      public void tick() {
         if (this.slime.getRandom().nextFloat() < 0.8F) {
            this.slime.getJumpControl().jump();
         }

         if (this.slime.getMoveControl() instanceof Slime.SlimeMoveControl var1) {
            var1.setWantedMovement(1.2);
         }
      }

      @Override
      public boolean canUse() {
         return (this.slime.isInWater() || this.slime.isInLava()) && this.slime.getMoveControl() instanceof Slime.SlimeMoveControl;
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public SlimeFloatGoal(Slime var1) {
         this.slime = var1;
         this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
         var1.getNavigation().setCanFloat(true);
      }
   }

   static class SlimeKeepOnJumpingGoal extends Goal {
      private final Slime slime;

      public SlimeKeepOnJumpingGoal(Slime var1) {
         this.slime = var1;
         this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
      }

      @Override
      public void tick() {
         if (this.slime.getMoveControl() instanceof Slime.SlimeMoveControl var1) {
            var1.setWantedMovement(1.0);
         }
      }

      @Override
      public boolean canUse() {
         return !this.slime.isPassenger();
      }
   }

   static class SlimeMoveControl extends MoveControl {
      private float yRot;
      private int jumpDelay;
      private final Slime slime;
      private boolean isAggressive;

      public void setDirection(float arg0_m1efb9533a9ab9998, boolean arg1_m1efb9533a9ab9998) {
         this.yRot = arg0_m1efb9533a9ab9998;
         this.isAggressive = arg1_m1efb9533a9ab9998;
      }

      public void setWantedMovement(double arg0_ma244b2fa3ab6d4c3) {
         this.speedModifier = arg0_ma244b2fa3ab6d4c3;
         this.operation = MoveControl.Operation.MOVE_TO;
      }

      @Override
      public void tick() {
         this.mob.setYRot(this.rotlerp(this.mob.getYRot(), this.yRot, 90.0F));
         this.mob.yHeadRot = this.mob.getYRot();
         this.mob.yBodyRot = this.mob.getYRot();
         if (this.operation != MoveControl.Operation.MOVE_TO) {
            this.mob.setZza(0.0F);
         } else {
            this.operation = MoveControl.Operation.WAIT;
            if (this.mob.onGround()) {
               this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
               if (this.jumpDelay-- <= 0) {
                  this.jumpDelay = this.slime.getJumpDelay();
                  if (this.isAggressive) {
                     this.jumpDelay /= 3;
                  }

                  this.slime.getJumpControl().jump();
                  if (this.slime.doPlayJumpSound()) {
                     this.slime.playSound(this.slime.getJumpSound(), this.slime.getSoundVolume(), this.slime.getSoundPitch());
                  }
               } else {
                  this.slime.xxa = 0.0F;
                  this.slime.zza = 0.0F;
                  this.mob.setSpeed(0.0F);
               }
            } else {
               this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            }
         }
      }

      public SlimeMoveControl(Slime arg0_m2794f9fb13a2e799) {
         super(arg0_m2794f9fb13a2e799);
         this.slime = arg0_m2794f9fb13a2e799;
         this.yRot = 180.0F * arg0_m2794f9fb13a2e799.getYRot() / (float) Math.PI;
      }
   }

   static class SlimeRandomDirectionGoal extends Goal {
      private final Slime slime;
      private float chosenDegrees;
      private int nextRandomizeTime;

      public SlimeRandomDirectionGoal(Slime var1) {
         this.slime = var1;
         this.setFlags(EnumSet.of(Goal.Flag.LOOK));
      }

      @Override
      public void tick() {
         if (--this.nextRandomizeTime <= 0) {
            this.nextRandomizeTime = this.adjustedTickDelay(40 + this.slime.getRandom().nextInt(60));
            this.chosenDegrees = this.slime.getRandom().nextInt(360);
         }

         if (this.slime.getMoveControl() instanceof Slime.SlimeMoveControl var1) {
            var1.setDirection(this.chosenDegrees, false);
         }
      }

      @Override
      public boolean canUse() {
         return this.slime.getTarget() == null
            && (this.slime.onGround() || this.slime.isInWater() || this.slime.isInLava() || this.slime.hasEffect(MobEffects.LEVITATION))
            && this.slime.getMoveControl() instanceof Slime.SlimeMoveControl;
      }
   }
}
