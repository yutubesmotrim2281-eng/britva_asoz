package net.minecraft.world.entity.animal;

import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Turtle extends Animal {
   private static final EntityDataAccessor<BlockPos> HOME_POS = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BLOCK_POS);
   private static final EntityDataAccessor<Boolean> HAS_EGG = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> LAYING_EGG = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<BlockPos> TRAVEL_POS = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BLOCK_POS);
   private static final EntityDataAccessor<Boolean> GOING_HOME = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TRAVELLING = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BOOLEAN);
   private static final float BABY_SCALE = 0.3F;
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.TURTLE
      .getDimensions()
      .withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0F, EntityType.TURTLE.getHeight(), -0.25F))
      .scale(0.3F);
   int layEggCounter;
   public static final TargetingConditions.Selector BABY_ON_LAND_SELECTOR = (arg0_m32870aeb9c6b1f74, arg1_m32870aeb9c6b1f74) -> arg0_m32870aeb9c6b1f74.isBaby()
      && !arg0_m32870aeb9c6b1f74.isInWater();

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.isAlive() && this.isLayingEgg() && this.layEggCounter >= 1 && this.layEggCounter % 5 == 0) {
         BlockPos local1_1_me7d14e7ecf3e1068 = this.blockPosition();
         if (TurtleEggBlock.onSand(this.level(), local1_1_me7d14e7ecf3e1068)) {
            this.level().levelEvent(2001, local1_1_me7d14e7ecf3e1068, Block.getId(this.level().getBlockState(local1_1_me7d14e7ecf3e1068.below())));
            this.gameEvent(GameEvent.ENTITY_ACTION);
         }
      }
   }

   @Override
   public void travel(Vec3 arg0_m148229c3277a903b) {
      if (this.isControlledByLocalInstance() && this.isInWater()) {
         this.moveRelative(0.1F, arg0_m148229c3277a903b);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
         if (this.getTarget() == null && (!this.isGoingHome() || !this.getHomePos().closerToCenterThan(this.position(), 20.0))) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
         }
      } else {
         super.travel(arg0_m148229c3277a903b);
      }
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return this.isBaby() ? SoundEvents.TURTLE_DEATH_BABY : SoundEvents.TURTLE_DEATH;
   }

   @Override
   public boolean canFallInLove() {
      return super.canFallInLove() && !this.hasEgg();
   }

   @Override
   protected void playSwimSound(float arg0_me4bf7ddc97498180) {
      super.playSwimSound(arg0_me4bf7ddc97498180 * 1.5F);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mf7b5217f2b6889bd,
      DifficultyInstance arg1_mf7b5217f2b6889bd,
      EntitySpawnReason arg2_mf7b5217f2b6889bd,
      @Nullable SpawnGroupData arg3_mf7b5217f2b6889bd
   ) {
      this.setHomePos(this.blockPosition());
      this.setTravelPos(BlockPos.ZERO);
      return super.finalizeSpawn(arg0_mf7b5217f2b6889bd, arg1_mf7b5217f2b6889bd, arg2_mf7b5217f2b6889bd, arg3_mf7b5217f2b6889bd);
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m032cbd224b2339d5) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_m032cbd224b2339d5);
   }

   @Override
   public float getAgeScale() {
      return this.isBaby() ? 0.3F : 1.0F;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m95ca9465a92d83d1) {
      return new Turtle.TurtlePathNavigation(this, arg0_m95ca9465a92d83d1);
   }

   boolean isGoingHome() {
      return this.entityData.get(GOING_HOME);
   }

   void setGoingHome(boolean arg0_me5111072498a9c4d) {
      this.entityData.set(GOING_HOME, arg0_me5111072498a9c4d);
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return !this.isInWater() && this.onGround() && !this.isBaby() ? SoundEvents.TURTLE_AMBIENT_LAND : super.getAmbientSound();
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m54f02f231abd6912) {
      super.addAdditionalSaveData(arg0_m54f02f231abd6912);
      arg0_m54f02f231abd6912.putInt("HomePosX", this.getHomePos().getX());
      arg0_m54f02f231abd6912.putInt("HomePosY", this.getHomePos().getY());
      arg0_m54f02f231abd6912.putInt("HomePosZ", this.getHomePos().getZ());
      arg0_m54f02f231abd6912.putBoolean("HasEgg", this.hasEgg());
      arg0_m54f02f231abd6912.putInt("TravelPosX", this.getTravelPos().getX());
      arg0_m54f02f231abd6912.putInt("TravelPosY", this.getTravelPos().getY());
      arg0_m54f02f231abd6912.putInt("TravelPosZ", this.getTravelPos().getZ());
   }

   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   public void setHomePos(BlockPos arg0_m4011279d1962dc03) {
      this.entityData.set(HOME_POS, arg0_m4011279d1962dc03);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m4dbaf2844b565733) {
      super.defineSynchedData(arg0_m4dbaf2844b565733);
      arg0_m4dbaf2844b565733.define(HOME_POS, BlockPos.ZERO);
      arg0_m4dbaf2844b565733.define(HAS_EGG, false);
      arg0_m4dbaf2844b565733.define(TRAVEL_POS, BlockPos.ZERO);
      arg0_m4dbaf2844b565733.define(GOING_HOME, false);
      arg0_m4dbaf2844b565733.define(TRAVELLING, false);
      arg0_m4dbaf2844b565733.define(LAYING_EGG, false);
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m5b70dad166aaba85, AgeableMob arg1_m5b70dad166aaba85) {
      return EntityType.TURTLE.create(arg0_m5b70dad166aaba85, EntitySpawnReason.BREEDING);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m4a6cf232312e7232) {
      int local2_1_m4a6cf232312e7232 = arg0_m4a6cf232312e7232.getInt("HomePosX");
      int local3_2_m4a6cf232312e7232 = arg0_m4a6cf232312e7232.getInt("HomePosY");
      int local4_3_m4a6cf232312e7232 = arg0_m4a6cf232312e7232.getInt("HomePosZ");
      this.setHomePos(new BlockPos(local2_1_m4a6cf232312e7232, local3_2_m4a6cf232312e7232, local4_3_m4a6cf232312e7232));
      super.readAdditionalSaveData(arg0_m4a6cf232312e7232);
      this.setHasEgg(arg0_m4a6cf232312e7232.getBoolean("HasEgg"));
      int local5_4_m4a6cf232312e7232 = arg0_m4a6cf232312e7232.getInt("TravelPosX");
      int local6_5_m4a6cf232312e7232 = arg0_m4a6cf232312e7232.getInt("TravelPosY");
      int local7_6_m4a6cf232312e7232 = arg0_m4a6cf232312e7232.getInt("TravelPosZ");
      this.setTravelPos(new BlockPos(local5_4_m4a6cf232312e7232, local6_5_m4a6cf232312e7232, local7_6_m4a6cf232312e7232));
   }

   public Turtle(EntityType<? extends Turtle> arg0_m12c9ed11f2d050af, Level arg1_m12c9ed11f2d050af) {
      super(arg0_m12c9ed11f2d050af, arg1_m12c9ed11f2d050af);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.setPathfindingMalus(PathType.DOOR_IRON_CLOSED, -1.0F);
      this.setPathfindingMalus(PathType.DOOR_WOOD_CLOSED, -1.0F);
      this.setPathfindingMalus(PathType.DOOR_OPEN, -1.0F);
      this.moveControl = new Turtle.TurtleMoveControl(this);
   }

   @Override
   protected void ageBoundaryReached() {
      super.ageBoundaryReached();
      if (!this.isBaby()
         && this.level() instanceof ServerLevel local1_1_m1ef26c2e772c7a05
         && local1_1_m1ef26c2e772c7a05.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
         this.spawnAtLocation(local1_1_m1ef26c2e772c7a05, Items.TURTLE_SCUTE, 1);
      }
   }

   @Override
   public boolean isFood(ItemStack arg0_m704615ea38843480) {
      return arg0_m704615ea38843480.is(ItemTags.TURTLE_FOOD);
   }

   void setLayingEgg(boolean arg0_m5010336531c2ddaa) {
      this.layEggCounter = arg0_m5010336531c2ddaa ? 1 : 0;
      this.entityData.set(LAYING_EGG, arg0_m5010336531c2ddaa);
   }

   BlockPos getTravelPos() {
      return this.entityData.get(TRAVEL_POS);
   }

   @Override
   public int getAmbientSoundInterval() {
      return 200;
   }

   public boolean hasEgg() {
      return this.entityData.get(HAS_EGG);
   }

   boolean isTravelling() {
      return this.entityData.get(TRAVELLING);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new Turtle.TurtlePanicGoal(this, 1.2));
      this.goalSelector.addGoal(1, new Turtle.TurtleBreedGoal(this, 1.0));
      this.goalSelector.addGoal(1, new Turtle.TurtleLayEggGoal(this, 1.0));
      this.goalSelector.addGoal(2, new TemptGoal(this, 1.1, arg0_m2e078b4773ce29ec -> arg0_m2e078b4773ce29ec.is(ItemTags.TURTLE_FOOD), false));
      this.goalSelector.addGoal(3, new Turtle.TurtleGoToWaterGoal(this, 1.0));
      this.goalSelector.addGoal(4, new Turtle.TurtleGoHomeGoal(this, 1.0));
      this.goalSelector.addGoal(7, new Turtle.TurtleTravelGoal(this, 1.0));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(9, new Turtle.TurtleRandomStrollGoal(this, 1.0, 100));
   }

   void setHasEgg(boolean arg0_m8611c30b3a9d3ba1) {
      this.entityData.set(HAS_EGG, arg0_m8611c30b3a9d3ba1);
   }

   void setTravelPos(BlockPos arg0_m09607cc9121a2efd) {
      this.entityData.set(TRAVEL_POS, arg0_m09607cc9121a2efd);
   }

   @Override
   protected float nextStep() {
      return this.moveDist + 0.15F;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.STEP_HEIGHT, 1.0);
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m6f1503a710b2c0f0, LevelReader arg1_m6f1503a710b2c0f0) {
      if (!this.isGoingHome() && arg1_m6f1503a710b2c0f0.getFluidState(arg0_m6f1503a710b2c0f0).is(FluidTags.WATER)) {
         return 10.0F;
      } else {
         return TurtleEggBlock.onSand(arg1_m6f1503a710b2c0f0, arg0_m6f1503a710b2c0f0)
            ? 10.0F
            : arg1_m6f1503a710b2c0f0.getPathfindingCostFromLightLevels(arg0_m6f1503a710b2c0f0);
      }
   }

   @Override
   public void thunderHit(ServerLevel arg0_me1a9aaedebce8ca0, LightningBolt arg1_me1a9aaedebce8ca0) {
      this.hurtServer(arg0_me1a9aaedebce8ca0, this.damageSources().lightningBolt(), Float.MAX_VALUE);
   }

   BlockPos getHomePos() {
      return this.entityData.get(HOME_POS);
   }

   @Override
   protected SoundEvent getSwimSound() {
      return SoundEvents.TURTLE_SWIM;
   }

   void setTravelling(boolean arg0_m2915ddae2b38ae59) {
      this.entityData.set(TRAVELLING, arg0_m2915ddae2b38ae59);
   }

   public static boolean checkTurtleSpawnRules(
      EntityType<Turtle> arg0_m15d55d8e1af0ac68,
      LevelAccessor arg1_m15d55d8e1af0ac68,
      EntitySpawnReason arg2_m15d55d8e1af0ac68,
      BlockPos arg3_m15d55d8e1af0ac68,
      RandomSource arg4_m15d55d8e1af0ac68
   ) {
      return arg3_m15d55d8e1af0ac68.getY() < arg1_m15d55d8e1af0ac68.getSeaLevel() + 4
         && TurtleEggBlock.onSand(arg1_m15d55d8e1af0ac68, arg3_m15d55d8e1af0ac68)
         && isBrightEnoughToSpawn(arg1_m15d55d8e1af0ac68, arg3_m15d55d8e1af0ac68);
   }

   @Override
   protected void playStepSound(BlockPos arg0_mf185451ef5d28395, BlockState arg1_mf185451ef5d28395) {
      SoundEvent local3_3_mf185451ef5d28395 = this.isBaby() ? SoundEvents.TURTLE_SHAMBLE_BABY : SoundEvents.TURTLE_SHAMBLE;
      this.playSound(local3_3_mf185451ef5d28395, 0.15F, 1.0F);
   }

   public boolean isLayingEgg() {
      return this.entityData.get(LAYING_EGG);
   }

   @Nullable
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_ma4a85c668c26c09e) {
      return this.isBaby() ? SoundEvents.TURTLE_HURT_BABY : SoundEvents.TURTLE_HURT;
   }

   static class TurtleBreedGoal extends BreedGoal {
      private final Turtle turtle;

      @Override
      protected void breed() {
         ServerPlayer local1_1_mc7d0d40ada25939b = this.animal.getLoveCause();
         if (local1_1_mc7d0d40ada25939b == null && this.partner.getLoveCause() != null) {
            local1_1_mc7d0d40ada25939b = this.partner.getLoveCause();
         }

         if (local1_1_mc7d0d40ada25939b != null) {
            local1_1_mc7d0d40ada25939b.awardStat(Stats.ANIMALS_BRED);
            CriteriaTriggers.BRED_ANIMALS.trigger(local1_1_mc7d0d40ada25939b, this.animal, this.partner, null);
         }

         this.turtle.setHasEgg(true);
         this.animal.setAge(6000);
         this.partner.setAge(6000);
         this.animal.resetLove();
         this.partner.resetLove();
         RandomSource local2_4_mc7d0d40ada25939b = this.animal.getRandom();
         if (getServerLevel(this.level).getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            this.level
               .addFreshEntity(
                  new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), local2_4_mc7d0d40ada25939b.nextInt(7) + 1)
               );
         }
      }

      TurtleBreedGoal(Turtle arg0_m34a121a337995608, double arg1_m34a121a337995608) {
         super(arg0_m34a121a337995608, arg1_m34a121a337995608);
         this.turtle = arg0_m34a121a337995608;
      }

      @Override
      public boolean canUse() {
         return super.canUse() && !this.turtle.hasEgg();
      }
   }

   static class TurtleGoHomeGoal extends Goal {
      private final Turtle turtle;
      private final double speedModifier;
      private boolean stuck;
      private int closeToHomeTryTicks;
      private static final int GIVE_UP_TICKS = 600;

      @Override
      public void start() {
         this.turtle.setGoingHome(true);
         this.stuck = false;
         this.closeToHomeTryTicks = 0;
      }

      @Override
      public void tick() {
         BlockPos local1_1_m66c710a6f766d2f6 = this.turtle.getHomePos();
         boolean local2_2_m66c710a6f766d2f6 = local1_1_m66c710a6f766d2f6.closerToCenterThan(this.turtle.position(), 16.0);
         if (local2_2_m66c710a6f766d2f6) {
            this.closeToHomeTryTicks++;
         }

         if (this.turtle.getNavigation().isDone()) {
            Vec3 local3_4_m66c710a6f766d2f6 = Vec3.atBottomCenterOf(local1_1_m66c710a6f766d2f6);
            Vec3 local4_5_m66c710a6f766d2f6 = DefaultRandomPos.getPosTowards(this.turtle, 16, 3, local3_4_m66c710a6f766d2f6, (float) (Math.PI / 10));
            if (local4_5_m66c710a6f766d2f6 == null) {
               local4_5_m66c710a6f766d2f6 = DefaultRandomPos.getPosTowards(this.turtle, 8, 7, local3_4_m66c710a6f766d2f6, (float) (Math.PI / 2));
            }

            if (local4_5_m66c710a6f766d2f6 != null
               && !local2_2_m66c710a6f766d2f6
               && !this.turtle.level().getBlockState(BlockPos.containing(local4_5_m66c710a6f766d2f6)).is(Blocks.WATER)) {
               local4_5_m66c710a6f766d2f6 = DefaultRandomPos.getPosTowards(this.turtle, 16, 5, local3_4_m66c710a6f766d2f6, (float) (Math.PI / 2));
            }

            if (local4_5_m66c710a6f766d2f6 == null) {
               this.stuck = true;
               return;
            }

            this.turtle.getNavigation().moveTo(local4_5_m66c710a6f766d2f6.x, local4_5_m66c710a6f766d2f6.y, local4_5_m66c710a6f766d2f6.z, this.speedModifier);
         }
      }

      @Override
      public void stop() {
         this.turtle.setGoingHome(false);
      }

      @Override
      public boolean canUse() {
         if (this.turtle.isBaby()) {
            return false;
         } else if (this.turtle.hasEgg()) {
            return true;
         } else {
            return this.turtle.getRandom().nextInt(reducedTickDelay(700)) != 0
               ? false
               : !this.turtle.getHomePos().closerToCenterThan(this.turtle.position(), 64.0);
         }
      }

      TurtleGoHomeGoal(Turtle arg0_ma9681716fc4ad453, double arg1_ma9681716fc4ad453) {
         this.turtle = arg0_ma9681716fc4ad453;
         this.speedModifier = arg1_ma9681716fc4ad453;
      }

      @Override
      public boolean canContinueToUse() {
         return !this.turtle.getHomePos().closerToCenterThan(this.turtle.position(), 7.0)
            && !this.stuck
            && this.closeToHomeTryTicks <= this.adjustedTickDelay(600);
      }
   }

   static class TurtleGoToWaterGoal extends MoveToBlockGoal {
      private static final int GIVE_UP_TICKS = 1200;
      private final Turtle turtle;

      TurtleGoToWaterGoal(Turtle arg0_m739529652e4da799, double arg1_m739529652e4da799) {
         super(arg0_m739529652e4da799, arg0_m739529652e4da799.isBaby() ? 2.0 : arg1_m739529652e4da799, 24);
         this.turtle = arg0_m739529652e4da799;
         this.verticalSearchStart = -1;
      }

      @Override
      public boolean canContinueToUse() {
         return !this.turtle.isInWater() && this.tryTicks <= 1200 && this.isValidTarget(this.turtle.level(), this.blockPos);
      }

      @Override
      public boolean canUse() {
         if (this.turtle.isBaby() && !this.turtle.isInWater()) {
            return super.canUse();
         } else {
            return !this.turtle.isGoingHome() && !this.turtle.isInWater() && !this.turtle.hasEgg() ? super.canUse() : false;
         }
      }

      @Override
      protected boolean isValidTarget(LevelReader arg0_mb644f7c5a682463b, BlockPos arg1_mb644f7c5a682463b) {
         return arg0_mb644f7c5a682463b.getBlockState(arg1_mb644f7c5a682463b).is(Blocks.WATER);
      }

      @Override
      public boolean shouldRecalculatePath() {
         return this.tryTicks % 160 == 0;
      }
   }

   static class TurtleLayEggGoal extends MoveToBlockGoal {
      private final Turtle turtle;

      TurtleLayEggGoal(Turtle arg0_mfd983cec1d19e483, double arg1_mfd983cec1d19e483) {
         super(arg0_mfd983cec1d19e483, arg1_mfd983cec1d19e483, 16);
         this.turtle = arg0_mfd983cec1d19e483;
      }

      @Override
      protected boolean isValidTarget(LevelReader arg0_mdce23418fb0ffadd, BlockPos arg1_mdce23418fb0ffadd) {
         return !arg0_mdce23418fb0ffadd.isEmptyBlock(arg1_mdce23418fb0ffadd.above())
            ? false
            : TurtleEggBlock.isSand(arg0_mdce23418fb0ffadd, arg1_mdce23418fb0ffadd);
      }

      @Override
      public void tick() {
         super.tick();
         BlockPos local1_1_m8592aa311df94bff = this.turtle.blockPosition();
         if (!this.turtle.isInWater() && this.isReachedTarget()) {
            if (this.turtle.layEggCounter < 1) {
               this.turtle.setLayingEgg(true);
            } else if (this.turtle.layEggCounter > this.adjustedTickDelay(200)) {
               Level local2_3_m8592aa311df94bff = this.turtle.level();
               local2_3_m8592aa311df94bff.playSound(
                  (Player)null,
                  local1_1_m8592aa311df94bff,
                  SoundEvents.TURTLE_LAY_EGG,
                  SoundSource.BLOCKS,
                  0.3F,
                  0.9F + local2_3_m8592aa311df94bff.random.nextFloat() * 0.2F
               );
               BlockPos local3_4_m8592aa311df94bff = this.blockPos.above();
               BlockState local4_5_m8592aa311df94bff = Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, this.turtle.random.nextInt(4) + 1);
               local2_3_m8592aa311df94bff.setBlock(local3_4_m8592aa311df94bff, local4_5_m8592aa311df94bff, 3);
               local2_3_m8592aa311df94bff.gameEvent(
                  GameEvent.BLOCK_PLACE, local3_4_m8592aa311df94bff, GameEvent.Context.of(this.turtle, local4_5_m8592aa311df94bff)
               );
               this.turtle.setHasEgg(false);
               this.turtle.setLayingEgg(false);
               this.turtle.setInLoveTime(600);
            }

            if (this.turtle.isLayingEgg()) {
               this.turtle.layEggCounter++;
            }
         }
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && this.turtle.hasEgg() && this.turtle.getHomePos().closerToCenterThan(this.turtle.position(), 9.0);
      }

      @Override
      public boolean canUse() {
         return this.turtle.hasEgg() && this.turtle.getHomePos().closerToCenterThan(this.turtle.position(), 9.0) ? super.canUse() : false;
      }
   }

   static class TurtleMoveControl extends MoveControl {
      private final Turtle turtle;

      TurtleMoveControl(Turtle arg0_mb796da0e29de1a92) {
         super(arg0_mb796da0e29de1a92);
         this.turtle = arg0_mb796da0e29de1a92;
      }

      @Override
      public void tick() {
         this.updateSpeed();
         if (this.operation == MoveControl.Operation.MOVE_TO && !this.turtle.getNavigation().isDone()) {
            double local1_1_m980f2ea3649077b5 = this.wantedX - this.turtle.getX();
            double local3_2_m980f2ea3649077b5 = this.wantedY - this.turtle.getY();
            double local5_3_m980f2ea3649077b5 = this.wantedZ - this.turtle.getZ();
            double local7_4_m980f2ea3649077b5 = Math.sqrt(
               local1_1_m980f2ea3649077b5 * local1_1_m980f2ea3649077b5
                  + local3_2_m980f2ea3649077b5 * local3_2_m980f2ea3649077b5
                  + local5_3_m980f2ea3649077b5 * local5_3_m980f2ea3649077b5
            );
            if (local7_4_m980f2ea3649077b5 < 1.0E-5F) {
               this.mob.setSpeed(0.0F);
            } else {
               local3_2_m980f2ea3649077b5 /= local7_4_m980f2ea3649077b5;
               float local9_6_m980f2ea3649077b5 = (float)(Mth.atan2(local5_3_m980f2ea3649077b5, local1_1_m980f2ea3649077b5) * 180.0 / (float) Math.PI) - 90.0F;
               this.turtle.setYRot(this.rotlerp(this.turtle.getYRot(), local9_6_m980f2ea3649077b5, 90.0F));
               this.turtle.yBodyRot = this.turtle.getYRot();
               float local10_7_m980f2ea3649077b5 = (float)(this.speedModifier * this.turtle.getAttributeValue(Attributes.MOVEMENT_SPEED));
               this.turtle.setSpeed(Mth.lerp(0.125F, this.turtle.getSpeed(), local10_7_m980f2ea3649077b5));
               this.turtle.setDeltaMovement(this.turtle.getDeltaMovement().add(0.0, this.turtle.getSpeed() * local3_2_m980f2ea3649077b5 * 0.1, 0.0));
            }
         } else {
            this.turtle.setSpeed(0.0F);
         }
      }

      private void updateSpeed() {
         if (this.turtle.isInWater()) {
            this.turtle.setDeltaMovement(this.turtle.getDeltaMovement().add(0.0, 0.005, 0.0));
            if (!this.turtle.getHomePos().closerToCenterThan(this.turtle.position(), 16.0)) {
               this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 2.0F, 0.08F));
            }

            if (this.turtle.isBaby()) {
               this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 3.0F, 0.06F));
            }
         } else if (this.turtle.onGround()) {
            this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 2.0F, 0.06F));
         }
      }
   }

   static class TurtlePanicGoal extends PanicGoal {
      @Override
      public boolean canUse() {
         if (!this.shouldPanic()) {
            return false;
         } else {
            BlockPos local1_2_m54cf9e58a615924d = this.lookForWater(this.mob.level(), this.mob, 7);
            if (local1_2_m54cf9e58a615924d != null) {
               this.posX = local1_2_m54cf9e58a615924d.getX();
               this.posY = local1_2_m54cf9e58a615924d.getY();
               this.posZ = local1_2_m54cf9e58a615924d.getZ();
               return true;
            } else {
               return this.findRandomPosition();
            }
         }
      }

      TurtlePanicGoal(Turtle arg0_m77e7760699602eac, double arg1_m77e7760699602eac) {
         super(arg0_m77e7760699602eac, arg1_m77e7760699602eac);
      }
   }

   static class TurtlePathNavigation extends AmphibiousPathNavigation {
      @Override
      public boolean isStableDestination(BlockPos var1) {
         return this.mob instanceof Turtle var2 && var2.isTravelling()
            ? this.level.getBlockState(var1).is(Blocks.WATER)
            : !this.level.getBlockState(var1.below()).isAir();
      }

      TurtlePathNavigation(Turtle var1, Level var2) {
         super(var1, var2);
      }
   }

   static class TurtleRandomStrollGoal extends RandomStrollGoal {
      private final Turtle turtle;

      TurtleRandomStrollGoal(Turtle arg0_m412451b2a64333a0, double arg1_m412451b2a64333a0, int arg2_m412451b2a64333a0) {
         super(arg0_m412451b2a64333a0, arg1_m412451b2a64333a0, arg2_m412451b2a64333a0);
         this.turtle = arg0_m412451b2a64333a0;
      }

      @Override
      public boolean canUse() {
         return !this.mob.isInWater() && !this.turtle.isGoingHome() && !this.turtle.hasEgg() ? super.canUse() : false;
      }
   }

   static class TurtleTravelGoal extends Goal {
      private final Turtle turtle;
      private final double speedModifier;
      private boolean stuck;

      @Override
      public void stop() {
         this.turtle.setTravelling(false);
         super.stop();
      }

      @Override
      public boolean canUse() {
         return !this.turtle.isGoingHome() && !this.turtle.hasEgg() && this.turtle.isInWater();
      }

      @Override
      public void tick() {
         if (this.turtle.getNavigation().isDone()) {
            Vec3 local1_1_m7dda2b5d9f6a4e3f = Vec3.atBottomCenterOf(this.turtle.getTravelPos());
            Vec3 local2_2_m7dda2b5d9f6a4e3f = DefaultRandomPos.getPosTowards(this.turtle, 16, 3, local1_1_m7dda2b5d9f6a4e3f, (float) (Math.PI / 10));
            if (local2_2_m7dda2b5d9f6a4e3f == null) {
               local2_2_m7dda2b5d9f6a4e3f = DefaultRandomPos.getPosTowards(this.turtle, 8, 7, local1_1_m7dda2b5d9f6a4e3f, (float) (Math.PI / 2));
            }

            if (local2_2_m7dda2b5d9f6a4e3f != null) {
               int local3_4_m7dda2b5d9f6a4e3f = Mth.floor(local2_2_m7dda2b5d9f6a4e3f.x);
               int local4_5_m7dda2b5d9f6a4e3f = Mth.floor(local2_2_m7dda2b5d9f6a4e3f.z);
               int local5_6_m7dda2b5d9f6a4e3f = 34;
               if (!this.turtle
                  .level()
                  .hasChunksAt(
                     local3_4_m7dda2b5d9f6a4e3f - 34, local4_5_m7dda2b5d9f6a4e3f - 34, local3_4_m7dda2b5d9f6a4e3f + 34, local4_5_m7dda2b5d9f6a4e3f + 34
                  )) {
                  local2_2_m7dda2b5d9f6a4e3f = null;
               }
            }

            if (local2_2_m7dda2b5d9f6a4e3f == null) {
               this.stuck = true;
               return;
            }

            this.turtle.getNavigation().moveTo(local2_2_m7dda2b5d9f6a4e3f.x, local2_2_m7dda2b5d9f6a4e3f.y, local2_2_m7dda2b5d9f6a4e3f.z, this.speedModifier);
         }
      }

      @Override
      public void start() {
         int local1_1_m39f3ee84dca56774 = 512;
         int local2_2_m39f3ee84dca56774 = 4;
         RandomSource local3_3_m39f3ee84dca56774 = this.turtle.random;
         int local4_4_m39f3ee84dca56774 = local3_3_m39f3ee84dca56774.nextInt(1025) - 512;
         int local5_5_m39f3ee84dca56774 = local3_3_m39f3ee84dca56774.nextInt(9) - 4;
         int local6_6_m39f3ee84dca56774 = local3_3_m39f3ee84dca56774.nextInt(1025) - 512;
         if (local5_5_m39f3ee84dca56774 + this.turtle.getY() > this.turtle.level().getSeaLevel() - 1) {
            local5_5_m39f3ee84dca56774 = 0;
         }

         BlockPos local7_8_m39f3ee84dca56774 = BlockPos.containing(
            local4_4_m39f3ee84dca56774 + this.turtle.getX(), local5_5_m39f3ee84dca56774 + this.turtle.getY(), local6_6_m39f3ee84dca56774 + this.turtle.getZ()
         );
         this.turtle.setTravelPos(local7_8_m39f3ee84dca56774);
         this.turtle.setTravelling(true);
         this.stuck = false;
      }

      @Override
      public boolean canContinueToUse() {
         return !this.turtle.getNavigation().isDone() && !this.stuck && !this.turtle.isGoingHome() && !this.turtle.isInLove() && !this.turtle.hasEgg();
      }

      TurtleTravelGoal(Turtle arg0_mfd653f6464e3aaa1, double arg1_mfd653f6464e3aaa1) {
         this.turtle = arg0_mfd653f6464e3aaa1;
         this.speedModifier = arg1_mfd653f6464e3aaa1;
      }
   }
}
