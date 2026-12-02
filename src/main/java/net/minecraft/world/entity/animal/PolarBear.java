package net.minecraft.world.entity.animal;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

public class PolarBear extends Animal implements NeutralMob {
   private static final EntityDataAccessor<Boolean> DATA_STANDING_ID = SynchedEntityData.defineId(PolarBear.class, EntityDataSerializers.BOOLEAN);
   private static final float STAND_ANIMATION_TICKS = 6.0F;
   private float clientSideStandAnimationO;
   private float clientSideStandAnimation;
   private int warningSoundTicks;
   private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
   private int remainingPersistentAngerTime;
   @Nullable
   private UUID persistentAngerTarget;

   @Override
   public void startPersistentAngerTimer() {
      this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
   }

   protected void playWarningSound() {
      if (this.warningSoundTicks <= 0) {
         this.makeSound(SoundEvents.POLAR_BEAR_WARNING);
         this.warningSoundTicks = 40;
      }
   }

   public void setStanding(boolean arg0_m6b6d28d0a6152e80) {
      this.entityData.set(DATA_STANDING_ID, arg0_m6b6d28d0a6152e80);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m847285b04d1806f4) {
      super.defineSynchedData(arg0_m847285b04d1806f4);
      arg0_m847285b04d1806f4.define(DATA_STANDING_ID, false);
   }

   @Override
   public int getRemainingPersistentAngerTime() {
      return this.remainingPersistentAngerTime;
   }

   public static boolean checkPolarBearSpawnRules(
      EntityType<PolarBear> arg0_mc4a1383308b17f7e,
      LevelAccessor arg1_mc4a1383308b17f7e,
      EntitySpawnReason arg2_mc4a1383308b17f7e,
      BlockPos arg3_mc4a1383308b17f7e,
      RandomSource arg4_mc4a1383308b17f7e
   ) {
      Holder<Biome> local5_1_mc4a1383308b17f7e = arg1_mc4a1383308b17f7e.getBiome(arg3_mc4a1383308b17f7e);
      return !local5_1_mc4a1383308b17f7e.is(BiomeTags.POLAR_BEARS_SPAWN_ON_ALTERNATE_BLOCKS)
         ? checkAnimalSpawnRules(arg0_mc4a1383308b17f7e, arg1_mc4a1383308b17f7e, arg2_mc4a1383308b17f7e, arg3_mc4a1383308b17f7e, arg4_mc4a1383308b17f7e)
         : isBrightEnoughToSpawn(arg1_mc4a1383308b17f7e, arg3_mc4a1383308b17f7e)
            && arg1_mc4a1383308b17f7e.getBlockState(arg3_mc4a1383308b17f7e.below()).is(BlockTags.POLAR_BEARS_SPAWNABLE_ON_ALTERNATE);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, 30.0)
         .add(Attributes.FOLLOW_RANGE, 20.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.ATTACK_DAMAGE, 6.0);
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m0122f768fe776970,
      DifficultyInstance arg1_m0122f768fe776970,
      EntitySpawnReason arg2_m0122f768fe776970,
      @Nullable SpawnGroupData arg3_m0122f768fe776970
   ) {
      if (arg3_m0122f768fe776970 == null) {
         arg3_m0122f768fe776970 = new AgeableMob.AgeableMobGroupData(1.0F);
      }

      return super.finalizeSpawn(arg0_m0122f768fe776970, arg1_m0122f768fe776970, arg2_m0122f768fe776970, arg3_m0122f768fe776970);
   }

   @Nullable
   @Override
   public UUID getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         if (this.clientSideStandAnimation != this.clientSideStandAnimationO) {
            this.refreshDimensions();
         }

         this.clientSideStandAnimationO = this.clientSideStandAnimation;
         if (this.isStanding()) {
            this.clientSideStandAnimation = Mth.clamp(this.clientSideStandAnimation + 1.0F, 0.0F, 6.0F);
         } else {
            this.clientSideStandAnimation = Mth.clamp(this.clientSideStandAnimation - 1.0F, 0.0F, 6.0F);
         }
      }

      if (this.warningSoundTicks > 0) {
         this.warningSoundTicks--;
      }

      if (!this.level().isClientSide) {
         this.updatePersistentAnger((ServerLevel)this.level(), true);
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.POLAR_BEAR_DEATH;
   }

   @Override
   public void setPersistentAngerTarget(@Nullable UUID arg0_m0a68510b928ff10e) {
      this.persistentAngerTarget = arg0_m0a68510b928ff10e;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m3e8a85a2fc46e9fc) {
      super.readAdditionalSaveData(arg0_m3e8a85a2fc46e9fc);
      this.readPersistentAngerSaveData(this.level(), arg0_m3e8a85a2fc46e9fc);
   }

   @Override
   protected float getWaterSlowDown() {
      return 0.98F;
   }

   public boolean isStanding() {
      return this.entityData.get(DATA_STANDING_ID);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m2b46fd0cb1d060c2) {
      super.addAdditionalSaveData(arg0_m2b46fd0cb1d060c2);
      this.addPersistentAngerSaveData(arg0_m2b46fd0cb1d060c2);
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_md069cc917117ea0b, AgeableMob arg1_md069cc917117ea0b) {
      return EntityType.POLAR_BEAR.create(arg0_md069cc917117ea0b, EntitySpawnReason.BREEDING);
   }

   @Override
   public void setRemainingPersistentAngerTime(int arg0_md0cc3f8a2ef8eb3d) {
      this.remainingPersistentAngerTime = arg0_md0cc3f8a2ef8eb3d;
   }

   public float getStandingAnimationScale(float arg0_mf9e3e1c0998741bb) {
      return Mth.lerp(arg0_mf9e3e1c0998741bb, this.clientSideStandAnimationO, this.clientSideStandAnimation) / 6.0F;
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m4f7be802f39acab0) {
      if (this.clientSideStandAnimation > 0.0F) {
         float local2_1_m4f7be802f39acab0 = this.clientSideStandAnimation / 6.0F;
         float local3_2_m4f7be802f39acab0 = 1.0F + local2_1_m4f7be802f39acab0;
         return super.getDefaultDimensions(arg0_m4f7be802f39acab0).scale(1.0F, local3_2_m4f7be802f39acab0);
      } else {
         return super.getDefaultDimensions(arg0_m4f7be802f39acab0);
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m2de23305b137c280) {
      return SoundEvents.POLAR_BEAR_HURT;
   }

   @Override
   public boolean isFood(ItemStack arg0_m4acc126fad9eaf38) {
      return false;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isBaby() ? SoundEvents.POLAR_BEAR_AMBIENT_BABY : SoundEvents.POLAR_BEAR_AMBIENT;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PolarBear.PolarBearMeleeAttackGoal());
      this.goalSelector
         .addGoal(
            1,
            new PanicGoal(
               this, 2.0, arg0_m950cb5bce86db1e5 -> arg0_m950cb5bce86db1e5.isBaby() ? DamageTypeTags.PANIC_CAUSES : DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES
            )
         );
      this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
      this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new PolarBear.PolarBearHurtByTargetGoal());
      this.targetSelector.addGoal(2, new PolarBear.PolarBearAttackPlayersGoal());
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Fox.class, 10, true, true, null));
      this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, false));
   }

   public PolarBear(EntityType<? extends PolarBear> arg0_mfa613adb63acf9dc, Level arg1_mfa613adb63acf9dc) {
      super(arg0_mfa613adb63acf9dc, arg1_mfa613adb63acf9dc);
   }

   @Override
   protected void playStepSound(BlockPos arg0_m02dffd9674385b03, BlockState arg1_m02dffd9674385b03) {
      this.playSound(SoundEvents.POLAR_BEAR_STEP, 0.15F, 1.0F);
   }

   class PolarBearAttackPlayersGoal extends NearestAttackableTargetGoal<Player> {
      @Override
      public boolean canUse() {
         if (PolarBear.this.isBaby()) {
            return false;
         }

         if (super.canUse()) {
            for (PolarBear var2 : PolarBear.this.level().getEntitiesOfClass(PolarBear.class, PolarBear.this.getBoundingBox().inflate(8.0, 4.0, 8.0))) {
               if (var2.isBaby()) {
                  return true;
               }
            }
         }

         return false;
      }

      @Override
      protected double getFollowDistance() {
         return super.getFollowDistance() * 0.5;
      }

      public PolarBearAttackPlayersGoal() {
         super(PolarBear.this, Player.class, 20, true, true, null);
      }
   }

   class PolarBearHurtByTargetGoal extends HurtByTargetGoal {
      public PolarBearHurtByTargetGoal() {
         super(PolarBear.this);
      }

      @Override
      protected void alertOther(Mob var1, LivingEntity var2) {
         if (var1 instanceof PolarBear && !var1.isBaby()) {
            super.alertOther(var1, var2);
         }
      }

      @Override
      public void start() {
         super.start();
         if (PolarBear.this.isBaby()) {
            this.alertOthers();
            this.stop();
         }
      }
   }

   class PolarBearMeleeAttackGoal extends MeleeAttackGoal {
      public PolarBearMeleeAttackGoal() {
         super(PolarBear.this, 1.25, true);
      }

      @Override
      protected void checkAndPerformAttack(LivingEntity var1) {
         if (this.canPerformAttack(var1)) {
            this.resetAttackCooldown();
            this.mob.doHurtTarget(getServerLevel(this.mob), var1);
            PolarBear.this.setStanding(false);
         } else if (this.mob.distanceToSqr(var1) < (var1.getBbWidth() + 3.0F) * (var1.getBbWidth() + 3.0F)) {
            if (this.isTimeToAttack()) {
               PolarBear.this.setStanding(false);
               this.resetAttackCooldown();
            }

            if (this.getTicksUntilNextAttack() <= 10) {
               PolarBear.this.setStanding(true);
               PolarBear.this.playWarningSound();
            }
         } else {
            this.resetAttackCooldown();
            PolarBear.this.setStanding(false);
         }
      }

      @Override
      public void stop() {
         PolarBear.this.setStanding(false);
         super.stop();
      }
   }
}
