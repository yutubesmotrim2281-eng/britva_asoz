package net.minecraft.world.entity.animal.frog;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FrogVariant;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.phys.Vec3;

public class Frog extends Animal implements VariantHolder<Holder<FrogVariant>> {
   protected static final ImmutableList<SensorType<? extends Sensor<? super Frog>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.FROG_ATTACKABLES, SensorType.FROG_TEMPTATIONS, SensorType.IS_IN_WATER
   );
   protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.NEAREST_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.PATH,
      MemoryModuleType.BREED_TARGET,
      MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS,
      MemoryModuleType.LONG_JUMP_MID_JUMP,
      MemoryModuleType.ATTACK_TARGET,
      MemoryModuleType.TEMPTING_PLAYER,
      MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
      MemoryModuleType.IS_TEMPTED,
      MemoryModuleType.HURT_BY,
      MemoryModuleType.HURT_BY_ENTITY,
      MemoryModuleType.NEAREST_ATTACKABLE,
      MemoryModuleType.IS_IN_WATER,
      MemoryModuleType.IS_PREGNANT,
      MemoryModuleType.IS_PANICKING,
      MemoryModuleType.UNREACHABLE_TONGUE_TARGETS
   );
   private static final EntityDataAccessor<Holder<FrogVariant>> DATA_VARIANT_ID = SynchedEntityData.defineId(Frog.class, EntityDataSerializers.FROG_VARIANT);
   private static final EntityDataAccessor<OptionalInt> DATA_TONGUE_TARGET_ID = SynchedEntityData.defineId(
      Frog.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT
   );
   private static final int FROG_FALL_DAMAGE_REDUCTION = 5;
   public static final String VARIANT_KEY = "variant";
   private static final ResourceKey<FrogVariant> DEFAULT_VARIANT = FrogVariant.TEMPERATE;
   public final AnimationState jumpAnimationState = new AnimationState();
   public final AnimationState croakAnimationState = new AnimationState();
   public final AnimationState tongueAnimationState = new AnimationState();
   public final AnimationState swimIdleAnimationState = new AnimationState();

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_m47c755754a3d0a81) {
      return FrogAi.makeBrain(this.brainProvider().makeBrain(arg0_m47c755754a3d0a81));
   }

   public Frog(EntityType<? extends Animal> arg0_m5063b2a66c007290, Level arg1_m5063b2a66c007290) {
      super(arg0_m5063b2a66c007290, arg1_m5063b2a66c007290);
      this.lookControl = new Frog.FrogLookControl(this);
      this.setPathfindingMalus(PathType.WATER, 4.0F);
      this.setPathfindingMalus(PathType.TRAPDOOR, -1.0F);
      this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_mc959ee79d465becf) {
      return new Frog.FrogPathNavigation(this, arg0_mc959ee79d465becf);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MOVEMENT_SPEED, 1.0)
         .add(Attributes.MAX_HEALTH, 10.0)
         .add(Attributes.ATTACK_DAMAGE, 10.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   @Override
   public boolean isFood(ItemStack arg0_m88d3c8c62b6ab3a2) {
      return arg0_m88d3c8c62b6ab3a2.is(ItemTags.FROG_FOOD);
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.getTargetFromBrain();
   }

   @Override
   public void tick() {
      if (this.level().isClientSide()) {
         this.swimIdleAnimationState.animateWhen(this.isInWaterOrBubble() && !this.walkAnimation.isMoving(), this.tickCount);
      }

      super.tick();
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_ma4810346ca2992e8) {
      if (DATA_POSE.equals(arg0_ma4810346ca2992e8)) {
         Pose local2_1_ma4810346ca2992e8 = this.getPose();
         if (local2_1_ma4810346ca2992e8 == Pose.LONG_JUMPING) {
            this.jumpAnimationState.start(this.tickCount);
         } else {
            this.jumpAnimationState.stop();
         }

         if (local2_1_ma4810346ca2992e8 == Pose.CROAKING) {
            this.croakAnimationState.start(this.tickCount);
         } else {
            this.croakAnimationState.stop();
         }

         if (local2_1_ma4810346ca2992e8 == Pose.USING_TONGUE) {
            this.tongueAnimationState.start(this.tickCount);
         } else {
            this.tongueAnimationState.stop();
         }
      }

      super.onSyncedDataUpdated(arg0_ma4810346ca2992e8);
   }

   public void setTongueTarget(Entity arg0_m6d8e07f6126afaaf) {
      this.entityData.set(DATA_TONGUE_TARGET_ID, OptionalInt.of(arg0_m6d8e07f6126afaaf.getId()));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m440592e694445454) {
      super.readAdditionalSaveData(arg0_m440592e694445454);
      Optional.ofNullable(ResourceLocation.tryParse(arg0_m440592e694445454.getString("variant")))
         .map(arg0_m3b723422ece9e777 -> ResourceKey.create(Registries.FROG_VARIANT, arg0_m3b723422ece9e777))
         .flatMap(BuiltInRegistries.FROG_VARIANT::get)
         .ifPresent(this::setVariant);
   }

   @Override
   protected void playStepSound(BlockPos arg0_m8766d2b8d36a1195, BlockState arg1_m8766d2b8d36a1195) {
      this.playSound(SoundEvents.FROG_STEP, 0.15F, 1.0F);
   }

   public Holder<FrogVariant> getVariant() {
      return this.entityData.get(DATA_VARIANT_ID);
   }

   @Override
   public int getMaxHeadYRot() {
      return 5;
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mf70629bb14894175,
      DifficultyInstance arg1_mf70629bb14894175,
      EntitySpawnReason arg2_mf70629bb14894175,
      @Nullable SpawnGroupData arg3_mf70629bb14894175
   ) {
      Holder<Biome> local5_1_mf70629bb14894175 = arg0_mf70629bb14894175.getBiome(this.blockPosition());
      if (local5_1_mf70629bb14894175.is(BiomeTags.SPAWNS_COLD_VARIANT_FROGS)) {
         this.setVariant(BuiltInRegistries.FROG_VARIANT.getOrThrow(FrogVariant.COLD));
      } else if (local5_1_mf70629bb14894175.is(BiomeTags.SPAWNS_WARM_VARIANT_FROGS)) {
         this.setVariant(BuiltInRegistries.FROG_VARIANT.getOrThrow(FrogVariant.WARM));
      } else {
         this.setVariant(BuiltInRegistries.FROG_VARIANT.getOrThrow(DEFAULT_VARIANT));
      }

      FrogAi.initMemories(this, arg0_mf70629bb14894175.getRandom());
      return super.finalizeSpawn(arg0_mf70629bb14894175, arg1_mf70629bb14894175, arg2_mf70629bb14894175, arg3_mf70629bb14894175);
   }

   @Override
   protected void updateWalkAnimation(float arg0_m379d4a5d5e3f4046) {
      float local2_1_m379d4a5d5e3f4046;
      if (this.jumpAnimationState.isStarted()) {
         local2_1_m379d4a5d5e3f4046 = 0.0F;
      } else {
         local2_1_m379d4a5d5e3f4046 = Math.min(arg0_m379d4a5d5e3f4046 * 25.0F, 1.0F);
      }

      this.walkAnimation.update(local2_1_m379d4a5d5e3f4046, 0.4F, this.isBaby() ? 3.0F : 1.0F);
   }

   @Override
   public int getHeadRotSpeed() {
      return 35;
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.FROG_DEATH;
   }

   @Override
   public boolean isBaby() {
      return false;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m03a6afc3598d5136) {
      super.addAdditionalSaveData(arg0_m03a6afc3598d5136);
      arg0_m03a6afc3598d5136.putString("variant", this.getVariant().unwrapKey().orElse(DEFAULT_VARIANT).location().toString());
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.FROG_AMBIENT;
   }

   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mb3727c10fcbc2e60) {
      super.defineSynchedData(arg0_mb3727c10fcbc2e60);
      arg0_mb3727c10fcbc2e60.define(DATA_VARIANT_ID, BuiltInRegistries.FROG_VARIANT.getOrThrow(DEFAULT_VARIANT));
      arg0_mb3727c10fcbc2e60.define(DATA_TONGUE_TARGET_ID, OptionalInt.empty());
   }

   @Override
   public Brain<Frog> getBrain() {
      return (Brain<Frog>)super.getBrain();
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_mdef9c8fd8f361576, AgeableMob arg1_mdef9c8fd8f361576) {
      Frog local3_1_mdef9c8fd8f361576 = EntityType.FROG.create(arg0_mdef9c8fd8f361576, EntitySpawnReason.BREEDING);
      if (local3_1_mdef9c8fd8f361576 != null) {
         FrogAi.initMemories(local3_1_mdef9c8fd8f361576, arg0_mdef9c8fd8f361576.getRandom());
      }

      return local3_1_mdef9c8fd8f361576;
   }

   @Override
   public void spawnChildFromBreeding(ServerLevel arg0_m5b3df5644787d76f, Animal arg1_m5b3df5644787d76f) {
      this.finalizeSpawnChildFromBreeding(arg0_m5b3df5644787d76f, arg1_m5b3df5644787d76f, null);
      this.getBrain().setMemory(MemoryModuleType.IS_PREGNANT, Unit.INSTANCE);
   }

   @Override
   protected Brain.Provider<Frog> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   @Override
   public void travel(Vec3 arg0_ma7c2ad518995c685) {
      if (this.isControlledByLocalInstance() && this.isInWater()) {
         this.moveRelative(this.getSpeed(), arg0_ma7c2ad518995c685);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
      } else {
         super.travel(arg0_ma7c2ad518995c685);
      }
   }

   @Override
   protected int calculateFallDamage(float arg0_meff29aa373a325f7, float arg1_meff29aa373a325f7) {
      return super.calculateFallDamage(arg0_meff29aa373a325f7, arg1_meff29aa373a325f7) - 5;
   }

   @Override
   public void playEatingSound() {
      this.level().playSound(null, this, SoundEvents.FROG_EAT, SoundSource.NEUTRAL, 2.0F, 1.0F);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_mc09aae342558f26b) {
      ProfilerFiller local2_1_mc09aae342558f26b = Profiler.get();
      local2_1_mc09aae342558f26b.push("frogBrain");
      this.getBrain().tick(arg0_mc09aae342558f26b, this);
      local2_1_mc09aae342558f26b.pop();
      local2_1_mc09aae342558f26b.push("frogActivityUpdate");
      FrogAi.updateActivity(this);
      local2_1_mc09aae342558f26b.pop();
      super.customServerAiStep(arg0_mc09aae342558f26b);
   }

   public static boolean canEat(LivingEntity arg0_m968266d1df9acc58) {
      return arg0_m968266d1df9acc58 instanceof Slime local1_1_m968266d1df9acc58 && local1_1_m968266d1df9acc58.getSize() != 1
         ? false
         : arg0_m968266d1df9acc58.getType().is(EntityTypeTags.FROG_FOOD);
   }

   public static boolean checkFrogSpawnRules(
      EntityType<? extends Animal> arg0_mc8032563e2d4c095,
      LevelAccessor arg1_mc8032563e2d4c095,
      EntitySpawnReason arg2_mc8032563e2d4c095,
      BlockPos arg3_mc8032563e2d4c095,
      RandomSource arg4_mc8032563e2d4c095
   ) {
      return arg1_mc8032563e2d4c095.getBlockState(arg3_mc8032563e2d4c095.below()).is(BlockTags.FROGS_SPAWNABLE_ON)
         && isBrightEnoughToSpawn(arg1_mc8032563e2d4c095, arg3_mc8032563e2d4c095);
   }

   public Optional<Entity> getTongueTarget() {
      return this.entityData.get(DATA_TONGUE_TARGET_ID).stream().mapToObj(this.level()::getEntity).filter(Objects::nonNull).findFirst();
   }

   @Nullable
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m85dbb0fa8bfa258b) {
      return SoundEvents.FROG_HURT;
   }

   public void eraseTongueTarget() {
      this.entityData.set(DATA_TONGUE_TARGET_ID, OptionalInt.empty());
   }

   public void setVariant(Holder<FrogVariant> arg0_m29be400a1a710845) {
      this.entityData.set(DATA_VARIANT_ID, arg0_m29be400a1a710845);
   }

   @Override
   public void setBaby(boolean arg0_m2781bb6c53b248db) {
   }

   class FrogLookControl extends LookControl {
      @Override
      protected boolean resetXRotOnTick() {
         return Frog.this.getTongueTarget().isEmpty();
      }

      FrogLookControl(Mob var2) {
         super(var2);
      }
   }

   static class FrogNodeEvaluator extends AmphibiousNodeEvaluator {
      private final BlockPos.MutableBlockPos belowPos = new BlockPos.MutableBlockPos();

      @Override
      public PathType getPathType(PathfindingContext arg0_m96b1c69558627760, int arg1_m96b1c69558627760, int arg2_m96b1c69558627760, int arg3_m96b1c69558627760) {
         this.belowPos.set(arg1_m96b1c69558627760, arg2_m96b1c69558627760 - 1, arg3_m96b1c69558627760);
         BlockState local5_1_m96b1c69558627760 = arg0_m96b1c69558627760.getBlockState(this.belowPos);
         return local5_1_m96b1c69558627760.is(BlockTags.FROG_PREFER_JUMP_TO)
            ? PathType.OPEN
            : super.getPathType(arg0_m96b1c69558627760, arg1_m96b1c69558627760, arg2_m96b1c69558627760, arg3_m96b1c69558627760);
      }

      @Override
      public Node getStart() {
         return !this.mob.isInWater()
            ? super.getStart()
            : this.getStartNode(
               new BlockPos(Mth.floor(this.mob.getBoundingBox().minX), Mth.floor(this.mob.getBoundingBox().minY), Mth.floor(this.mob.getBoundingBox().minZ))
            );
      }

      public FrogNodeEvaluator(boolean arg0_m43a414ca8ac53762) {
         super(arg0_m43a414ca8ac53762);
      }
   }

   static class FrogPathNavigation extends AmphibiousPathNavigation {
      @Override
      protected PathFinder createPathFinder(int arg0_mff9ee30254a6726a) {
         this.nodeEvaluator = new Frog.FrogNodeEvaluator(true);
         return new PathFinder(this.nodeEvaluator, arg0_mff9ee30254a6726a);
      }

      @Override
      public boolean canCutCorner(PathType arg0_m42f89a9f070be2bd) {
         return arg0_m42f89a9f070be2bd != PathType.WATER_BORDER && super.canCutCorner(arg0_m42f89a9f070be2bd);
      }

      FrogPathNavigation(Frog arg0_mf10ffad7494eabb1, Level arg1_mf10ffad7494eabb1) {
         super(arg0_mf10ffad7494eabb1, arg1_mf10ffad7494eabb1);
      }
   }
}
