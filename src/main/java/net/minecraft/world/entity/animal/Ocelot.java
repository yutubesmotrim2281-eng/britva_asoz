package net.minecraft.world.entity.animal;

import java.util.function.Predicate;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class Ocelot extends Animal {
   public static final double CROUCH_SPEED_MOD = 0.6;
   public static final double WALK_SPEED_MOD = 0.8;
   public static final double SPRINT_SPEED_MOD = 1.33;
   private static final EntityDataAccessor<Boolean> DATA_TRUSTING = SynchedEntityData.defineId(Ocelot.class, EntityDataSerializers.BOOLEAN);
   @Nullable
   private Ocelot.OcelotAvoidEntityGoal<Player> ocelotAvoidPlayersGoal;
   @Nullable
   private Ocelot.OcelotTemptGoal temptGoal;

   boolean isTrusting() {
      return this.entityData.get(DATA_TRUSTING);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m09b9cae1cb977eb5) {
      super.readAdditionalSaveData(arg0_m09b9cae1cb977eb5);
      this.setTrusting(arg0_m09b9cae1cb977eb5.getBoolean("Trusting"));
   }

   @Override
   public void handleEntityEvent(byte arg0_m2c4604223ced9aaf) {
      if (arg0_m2c4604223ced9aaf == 41) {
         this.spawnTrustingParticles(true);
      } else if (arg0_m2c4604223ced9aaf == 40) {
         this.spawnTrustingParticles(false);
      } else {
         super.handleEntityEvent(arg0_m2c4604223ced9aaf);
      }
   }

   private void setTrusting(boolean arg0_m4c32f019cff6ad04) {
      this.entityData.set(DATA_TRUSTING, arg0_m4c32f019cff6ad04);
      this.reassessTrustingGoals();
   }

   protected void reassessTrustingGoals() {
      if (this.ocelotAvoidPlayersGoal == null) {
         this.ocelotAvoidPlayersGoal = new Ocelot.OcelotAvoidEntityGoal<>(this, Player.class, 16.0F, 0.8, 1.33);
      }

      this.goalSelector.removeGoal(this.ocelotAvoidPlayersGoal);
      if (!this.isTrusting()) {
         this.goalSelector.addGoal(4, this.ocelotAvoidPlayersGoal);
      }
   }

   @Override
   protected void registerGoals() {
      this.temptGoal = new Ocelot.OcelotTemptGoal(this, 0.6, arg0_m6bb1864be774821c -> arg0_m6bb1864be774821c.is(ItemTags.OCELOT_FOOD), true);
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(3, this.temptGoal);
      this.goalSelector.addGoal(7, new LeapAtTargetGoal(this, 0.3F));
      this.goalSelector.addGoal(8, new OcelotAttackGoal(this));
      this.goalSelector.addGoal(9, new BreedGoal(this, 0.8));
      this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 0.8, 1.0000001E-5F));
      this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Chicken.class, false));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Turtle.class, 10, false, false, Turtle.BABY_ON_LAND_SELECTOR));
   }

   public static boolean checkOcelotSpawnRules(
      EntityType<Ocelot> arg0_mbeb1166de478edab,
      LevelAccessor arg1_mbeb1166de478edab,
      EntitySpawnReason arg2_mbeb1166de478edab,
      BlockPos arg3_mbeb1166de478edab,
      RandomSource arg4_mbeb1166de478edab
   ) {
      return arg4_mbeb1166de478edab.nextInt(3) != 0;
   }

   @Override
   public void customServerAiStep(ServerLevel arg0_m9f3e744818f4ad76) {
      if (this.getMoveControl().hasWanted()) {
         double local2_1_m9f3e744818f4ad76 = this.getMoveControl().getSpeedModifier();
         if (local2_1_m9f3e744818f4ad76 == 0.6) {
            this.setPose(Pose.CROUCHING);
            this.setSprinting(false);
         } else if (local2_1_m9f3e744818f4ad76 == 1.33) {
            this.setPose(Pose.STANDING);
            this.setSprinting(true);
         } else {
            this.setPose(Pose.STANDING);
            this.setSprinting(false);
         }
      } else {
         this.setPose(Pose.STANDING);
         this.setSprinting(false);
      }
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.OCELOT_AMBIENT;
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m112bb967ff8a7647, InteractionHand arg1_m112bb967ff8a7647) {
      ItemStack local3_1_m112bb967ff8a7647 = arg0_m112bb967ff8a7647.getItemInHand(arg1_m112bb967ff8a7647);
      if ((this.temptGoal == null || this.temptGoal.isRunning())
         && !this.isTrusting()
         && this.isFood(local3_1_m112bb967ff8a7647)
         && arg0_m112bb967ff8a7647.distanceToSqr(this) < 9.0) {
         this.usePlayerItem(arg0_m112bb967ff8a7647, arg1_m112bb967ff8a7647, local3_1_m112bb967ff8a7647);
         if (!this.level().isClientSide) {
            if (this.random.nextInt(3) == 0) {
               this.setTrusting(true);
               this.spawnTrustingParticles(true);
               this.level().broadcastEntityEvent(this, (byte)41);
            } else {
               this.spawnTrustingParticles(false);
               this.level().broadcastEntityEvent(this, (byte)40);
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(arg0_m112bb967ff8a7647, arg1_m112bb967ff8a7647);
      }
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m9e76c3402a3fb991) {
      return !this.isTrusting() && this.tickCount > 2400;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mafe64270ad4424f2,
      DifficultyInstance arg1_mafe64270ad4424f2,
      EntitySpawnReason arg2_mafe64270ad4424f2,
      @Nullable SpawnGroupData arg3_mafe64270ad4424f2
   ) {
      if (arg3_mafe64270ad4424f2 == null) {
         arg3_mafe64270ad4424f2 = new AgeableMob.AgeableMobGroupData(1.0F);
      }

      return super.finalizeSpawn(arg0_mafe64270ad4424f2, arg1_mafe64270ad4424f2, arg2_mafe64270ad4424f2, arg3_mafe64270ad4424f2);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m8e3bcc823159b857) {
      return SoundEvents.OCELOT_HURT;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m72d1ae1ec66346d9) {
      super.defineSynchedData(arg0_m72d1ae1ec66346d9);
      arg0_m72d1ae1ec66346d9.define(DATA_TRUSTING, false);
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.5F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   private void spawnTrustingParticles(boolean arg0_m80d4827badbd248d) {
      ParticleOptions local2_1_m80d4827badbd248d = ParticleTypes.HEART;
      if (!arg0_m80d4827badbd248d) {
         local2_1_m80d4827badbd248d = ParticleTypes.SMOKE;
      }

      for (int local3_3_m80d4827badbd248d = 0; local3_3_m80d4827badbd248d < 7; local3_3_m80d4827badbd248d++) {
         double local4_4_m80d4827badbd248d = this.random.nextGaussian() * 0.02;
         double local6_5_m80d4827badbd248d = this.random.nextGaussian() * 0.02;
         double local8_6_m80d4827badbd248d = this.random.nextGaussian() * 0.02;
         this.level()
            .addParticle(
               local2_1_m80d4827badbd248d,
               this.getRandomX(1.0),
               this.getRandomY() + 0.5,
               this.getRandomZ(1.0),
               local4_4_m80d4827badbd248d,
               local6_5_m80d4827badbd248d,
               local8_6_m80d4827badbd248d
            );
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mb5133d76d99c3432) {
      super.addAdditionalSaveData(arg0_mb5133d76d99c3432);
      arg0_mb5133d76d99c3432.putBoolean("Trusting", this.isTrusting());
   }

   @Nullable
   public Ocelot getBreedOffspring(ServerLevel arg0_m05e5b6b55d40aa4e, AgeableMob arg1_m05e5b6b55d40aa4e) {
      return EntityType.OCELOT.create(arg0_m05e5b6b55d40aa4e, EntitySpawnReason.BREEDING);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.OCELOT_DEATH;
   }

   @Override
   public boolean isSteppingCarefully() {
      return this.isCrouching() || super.isSteppingCarefully();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.3F).add(Attributes.ATTACK_DAMAGE, 3.0);
   }

   @Override
   public int getAmbientSoundInterval() {
      return 900;
   }

   @Override
   public boolean isFood(ItemStack arg0_m7a0846d52e9ea1e3) {
      return arg0_m7a0846d52e9ea1e3.is(ItemTags.OCELOT_FOOD);
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_m637585bd7f60d099) {
      if (arg0_m637585bd7f60d099.isUnobstructed(this) && !arg0_m637585bd7f60d099.containsAnyLiquid(this.getBoundingBox())) {
         BlockPos local2_1_m637585bd7f60d099 = this.blockPosition();
         if (local2_1_m637585bd7f60d099.getY() < arg0_m637585bd7f60d099.getSeaLevel()) {
            return false;
         }

         BlockState local3_3_m637585bd7f60d099 = arg0_m637585bd7f60d099.getBlockState(local2_1_m637585bd7f60d099.below());
         if (local3_3_m637585bd7f60d099.is(Blocks.GRASS_BLOCK) || local3_3_m637585bd7f60d099.is(BlockTags.LEAVES)) {
            return true;
         }
      }

      return false;
   }

   public Ocelot(EntityType<? extends Ocelot> arg0_md20efa95e9463d42, Level arg1_md20efa95e9463d42) {
      super(arg0_md20efa95e9463d42, arg1_md20efa95e9463d42);
      this.reassessTrustingGoals();
   }

   static class OcelotAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
      private final Ocelot ocelot;

      @Override
      public boolean canContinueToUse() {
         return !this.ocelot.isTrusting() && super.canContinueToUse();
      }

      @Override
      public boolean canUse() {
         return !this.ocelot.isTrusting() && super.canUse();
      }

      public OcelotAvoidEntityGoal(
         Ocelot arg0_m08a448f3e5aa6e3f,
         Class<T> arg1_m08a448f3e5aa6e3f,
         float arg2_m08a448f3e5aa6e3f,
         double arg3_m08a448f3e5aa6e3f,
         double arg4_m08a448f3e5aa6e3f
      ) {
         super(
            arg0_m08a448f3e5aa6e3f,
            arg1_m08a448f3e5aa6e3f,
            arg2_m08a448f3e5aa6e3f,
            arg3_m08a448f3e5aa6e3f,
            arg4_m08a448f3e5aa6e3f,
            EntitySelector.NO_CREATIVE_OR_SPECTATOR::test
         );
         this.ocelot = arg0_m08a448f3e5aa6e3f;
      }
   }

   static class OcelotTemptGoal extends TemptGoal {
      private final Ocelot ocelot;

      public OcelotTemptGoal(
         Ocelot arg0_m9db6352586bf5de7, double arg1_m9db6352586bf5de7, Predicate<ItemStack> arg2_m9db6352586bf5de7, boolean arg3_m9db6352586bf5de7
      ) {
         super(arg0_m9db6352586bf5de7, arg1_m9db6352586bf5de7, arg2_m9db6352586bf5de7, arg3_m9db6352586bf5de7);
         this.ocelot = arg0_m9db6352586bf5de7;
      }

      @Override
      protected boolean canScare() {
         return super.canScare() && !this.ocelot.isTrusting();
      }
   }
}
