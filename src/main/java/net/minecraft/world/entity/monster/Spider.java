package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class Spider extends Monster {
   private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Spider.class, EntityDataSerializers.BYTE);
   private static final float SPIDER_SPECIAL_EFFECT_CHANCE = 0.1F;

   public boolean isClimbing() {
      return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SPIDER_AMBIENT;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_md06ae2bd0554486a) {
      super.defineSynchedData(arg0_md06ae2bd0554486a);
      arg0_md06ae2bd0554486a.define(DATA_FLAGS_ID, (byte)0);
   }

   public void setClimbing(boolean arg0_m0e729b1b2e01dc87) {
      byte local2_1_m0e729b1b2e01dc87 = this.entityData.get(DATA_FLAGS_ID);
      if (arg0_m0e729b1b2e01dc87) {
         local2_1_m0e729b1b2e01dc87 = (byte)(local2_1_m0e729b1b2e01dc87 | 1);
      } else {
         local2_1_m0e729b1b2e01dc87 = (byte)(local2_1_m0e729b1b2e01dc87 & -2);
      }

      this.entityData.set(DATA_FLAGS_ID, local2_1_m0e729b1b2e01dc87);
   }

   @Override
   public void makeStuckInBlock(BlockState arg0_m72f709f265555c66, Vec3 arg1_m72f709f265555c66) {
      if (!arg0_m72f709f265555c66.is(Blocks.COBWEB)) {
         super.makeStuckInBlock(arg0_m72f709f265555c66, arg1_m72f709f265555c66);
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SPIDER_DEATH;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m541a445da6f05e7d) {
      return new WallClimberNavigation(this, arg0_m541a445da6f05e7d);
   }

   @Override
   public boolean canBeAffected(MobEffectInstance arg0_mb9c032a39d349b4a) {
      return arg0_mb9c032a39d349b4a.is(MobEffects.POISON) ? false : super.canBeAffected(arg0_mb9c032a39d349b4a);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mdeabdf2b48a4b7da) {
      return SoundEvents.SPIDER_HURT;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m2845631f6267569b,
      DifficultyInstance arg1_m2845631f6267569b,
      EntitySpawnReason arg2_m2845631f6267569b,
      @Nullable SpawnGroupData arg3_m2845631f6267569b
   ) {
      arg3_m2845631f6267569b = super.finalizeSpawn(arg0_m2845631f6267569b, arg1_m2845631f6267569b, arg2_m2845631f6267569b, arg3_m2845631f6267569b);
      RandomSource local5_1_m2845631f6267569b = arg0_m2845631f6267569b.getRandom();
      if (local5_1_m2845631f6267569b.nextInt(100) == 0) {
         Skeleton local6_2_m2845631f6267569b = EntityType.SKELETON.create(this.level(), EntitySpawnReason.JOCKEY);
         if (local6_2_m2845631f6267569b != null) {
            local6_2_m2845631f6267569b.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
            local6_2_m2845631f6267569b.finalizeSpawn(arg0_m2845631f6267569b, arg1_m2845631f6267569b, arg2_m2845631f6267569b, null);
            local6_2_m2845631f6267569b.startRiding(this);
         }
      }

      if (arg3_m2845631f6267569b == null) {
         arg3_m2845631f6267569b = new Spider.SpiderEffectsGroupData();
         if (arg0_m2845631f6267569b.getDifficulty() == Difficulty.HARD
            && local5_1_m2845631f6267569b.nextFloat() < 0.1F * arg1_m2845631f6267569b.getSpecialMultiplier()) {
            ((Spider.SpiderEffectsGroupData)arg3_m2845631f6267569b).setRandomEffect(local5_1_m2845631f6267569b);
         }
      }

      if (arg3_m2845631f6267569b instanceof Spider.SpiderEffectsGroupData local6_5_m2845631f6267569b) {
         Holder<MobEffect> local7_6_m2845631f6267569b = local6_5_m2845631f6267569b.effect;
         if (local7_6_m2845631f6267569b != null) {
            this.addEffect(new MobEffectInstance(local7_6_m2845631f6267569b, -1));
         }
      }

      return arg3_m2845631f6267569b;
   }

   @Override
   protected void playStepSound(BlockPos arg0_m0d09fe9e0fb133a1, BlockState arg1_m0d09fe9e0fb133a1) {
      this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
   }

   @Override
   public boolean onClimbable() {
      return this.isClimbing();
   }

   public Spider(EntityType<? extends Spider> arg0_m1f88ec1daf56d7dc, Level arg1_m1f88ec1daf56d7dc) {
      super(arg0_m1f88ec1daf56d7dc, arg1_m1f88ec1daf56d7dc);
   }

   @Override
   public Vec3 getVehicleAttachmentPoint(Entity arg0_m7601453cd08f03c2) {
      return arg0_m7601453cd08f03c2.getBbWidth() <= this.getBbWidth()
         ? new Vec3(0.0, 0.3125 * this.getScale(), 0.0)
         : super.getVehicleAttachmentPoint(arg0_m7601453cd08f03c2);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         this.setClimbing(this.horizontalCollision);
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.3F);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector
         .addGoal(2, new AvoidEntityGoal<>(this, Armadillo.class, 6.0F, 1.0, 1.2, arg0_m7f57f32b3e4760d0 -> !((Armadillo)arg0_m7f57f32b3e4760d0).isScared()));
      this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(4, new Spider.SpiderAttackGoal(this));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new Spider.SpiderTargetGoal<>(this, Player.class));
      this.targetSelector.addGoal(3, new Spider.SpiderTargetGoal<>(this, IronGolem.class));
   }

   static class SpiderAttackGoal extends MeleeAttackGoal {
      @Override
      public boolean canUse() {
         return super.canUse() && !this.mob.isVehicle();
      }

      @Override
      public boolean canContinueToUse() {
         float local1_1_m8efc76a89c352eae = this.mob.getLightLevelDependentMagicValue();
         if (local1_1_m8efc76a89c352eae >= 0.5F && this.mob.getRandom().nextInt(100) == 0) {
            this.mob.setTarget(null);
            return false;
         } else {
            return super.canContinueToUse();
         }
      }

      public SpiderAttackGoal(Spider arg0_mb766a23adcdd7e4c) {
         super(arg0_mb766a23adcdd7e4c, 1.0, true);
      }
   }

   public static class SpiderEffectsGroupData implements SpawnGroupData {
      @Nullable
      public Holder<MobEffect> effect;

      public void setRandomEffect(RandomSource arg0_m9d2225bbeceeb29d) {
         int local2_1_m9d2225bbeceeb29d = arg0_m9d2225bbeceeb29d.nextInt(5);
         if (local2_1_m9d2225bbeceeb29d <= 1) {
            this.effect = MobEffects.MOVEMENT_SPEED;
         } else if (local2_1_m9d2225bbeceeb29d <= 2) {
            this.effect = MobEffects.DAMAGE_BOOST;
         } else if (local2_1_m9d2225bbeceeb29d <= 3) {
            this.effect = MobEffects.REGENERATION;
         } else if (local2_1_m9d2225bbeceeb29d <= 4) {
            this.effect = MobEffects.INVISIBILITY;
         }
      }
   }

   static class SpiderTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
      public SpiderTargetGoal(Spider arg0_mfa24a03415ed1cca, Class<T> arg1_mfa24a03415ed1cca) {
         super(arg0_mfa24a03415ed1cca, arg1_mfa24a03415ed1cca, true);
      }

      @Override
      public boolean canUse() {
         float local1_1_m5bb68bf9cbf9275b = this.mob.getLightLevelDependentMagicValue();
         return local1_1_m5bb68bf9cbf9275b >= 0.5F ? false : super.canUse();
      }
   }
}
