package net.minecraft.world.entity.animal.axolotl;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.BinaryAnimator;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Axolotl extends Animal implements VariantHolder<Axolotl.Variant>, Bucketable {
   public static final int TOTAL_PLAYDEAD_TIME = 200;
   private static final int POSE_ANIMATION_TICKS = 10;
   protected static final ImmutableList<? extends SensorType<? extends Sensor<? super Axolotl>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_ADULT, SensorType.HURT_BY, SensorType.AXOLOTL_ATTACKABLES, SensorType.AXOLOTL_TEMPTATIONS
   );
   protected static final ImmutableList<? extends MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.BREED_TARGET,
      MemoryModuleType.NEAREST_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.PATH,
      MemoryModuleType.ATTACK_TARGET,
      MemoryModuleType.ATTACK_COOLING_DOWN,
      MemoryModuleType.NEAREST_VISIBLE_ADULT,
      MemoryModuleType.HURT_BY_ENTITY,
      MemoryModuleType.PLAY_DEAD_TICKS,
      MemoryModuleType.NEAREST_ATTACKABLE,
      MemoryModuleType.TEMPTING_PLAYER,
      MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
      MemoryModuleType.IS_TEMPTED,
      MemoryModuleType.HAS_HUNTING_COOLDOWN,
      MemoryModuleType.IS_PANICKING
   );
   private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_PLAYING_DEAD = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.BOOLEAN);
   public static final double PLAYER_REGEN_DETECTION_RANGE = 20.0;
   public static final int RARE_VARIANT_CHANCE = 1200;
   private static final int AXOLOTL_TOTAL_AIR_SUPPLY = 6000;
   public static final String VARIANT_TAG = "Variant";
   private static final int REHYDRATE_AIR_SUPPLY = 1800;
   private static final int REGEN_BUFF_MAX_DURATION = 2400;
   public final BinaryAnimator playingDeadAnimator = new BinaryAnimator(10, Mth::easeInOutSine);
   public final BinaryAnimator inWaterAnimator = new BinaryAnimator(10, Mth::easeInOutSine);
   public final BinaryAnimator onGroundAnimator = new BinaryAnimator(10, Mth::easeInOutSine);
   public final BinaryAnimator movingAnimator = new BinaryAnimator(10, Mth::easeInOutSine);
   private static final int REGEN_BUFF_BASE_DURATION = 100;

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m0526ab2761d93eed,
      DifficultyInstance arg1_m0526ab2761d93eed,
      EntitySpawnReason arg2_m0526ab2761d93eed,
      @Nullable SpawnGroupData arg3_m0526ab2761d93eed
   ) {
      boolean local5_1_m0526ab2761d93eed = false;
      if (arg2_m0526ab2761d93eed == EntitySpawnReason.BUCKET) {
         return arg3_m0526ab2761d93eed;
      }

      RandomSource local6_3_m0526ab2761d93eed = arg0_m0526ab2761d93eed.getRandom();
      if (arg3_m0526ab2761d93eed instanceof Axolotl.AxolotlGroupData) {
         if (((Axolotl.AxolotlGroupData)arg3_m0526ab2761d93eed).getGroupSize() >= 2) {
            local5_1_m0526ab2761d93eed = true;
         }
      } else {
         arg3_m0526ab2761d93eed = new Axolotl.AxolotlGroupData(
            Axolotl.Variant.getCommonSpawnVariant(local6_3_m0526ab2761d93eed), Axolotl.Variant.getCommonSpawnVariant(local6_3_m0526ab2761d93eed)
         );
      }

      this.setVariant(((Axolotl.AxolotlGroupData)arg3_m0526ab2761d93eed).getVariant(local6_3_m0526ab2761d93eed));
      if (local5_1_m0526ab2761d93eed) {
         this.setAge(-24000);
      }

      return super.finalizeSpawn(arg0_m0526ab2761d93eed, arg1_m0526ab2761d93eed, arg2_m0526ab2761d93eed, arg3_m0526ab2761d93eed);
   }

   public void setPlayingDead(boolean arg0_m665a9c1d070460e4) {
      this.entityData.set(DATA_PLAYING_DEAD, arg0_m665a9c1d070460e4);
   }

   @Override
   public void playAmbientSound() {
      if (!this.isPlayingDead()) {
         super.playAmbientSound();
      }
   }

   @Override
   protected SoundEvent getSwimSplashSound() {
      return SoundEvents.AXOLOTL_SPLASH;
   }

   @Override
   public void loadFromBucketTag(CompoundTag arg0_m9b25a9d341a9870c) {
      Bucketable.loadDefaultDataFromBucketTag(this, arg0_m9b25a9d341a9870c);
      this.setVariant(Axolotl.Variant.byId(arg0_m9b25a9d341a9870c.getInt("Variant")));
      if (arg0_m9b25a9d341a9870c.contains("Age")) {
         this.setAge(arg0_m9b25a9d341a9870c.getInt("Age"));
      }

      if (arg0_m9b25a9d341a9870c.contains("HuntingCooldown")) {
         this.getBrain().setMemoryWithExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN, true, arg0_m9b25a9d341a9870c.getLong("HuntingCooldown"));
      }
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_mbe8c2cf708e092ee) {
      return AxolotlAi.makeBrain(this.brainProvider().makeBrain(arg0_mbe8c2cf708e092ee));
   }

   @Override
   public int getMaxHeadYRot() {
      return 1;
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_md3451cb29ff55aea) {
      ProfilerFiller local2_1_md3451cb29ff55aea = Profiler.get();
      local2_1_md3451cb29ff55aea.push("axolotlBrain");
      this.getBrain().tick(arg0_md3451cb29ff55aea, this);
      local2_1_md3451cb29ff55aea.pop();
      local2_1_md3451cb29ff55aea.push("axolotlActivityUpdate");
      AxolotlAi.updateActivity(this);
      local2_1_md3451cb29ff55aea.pop();
      if (!this.isNoAi()) {
         Optional<Integer> local3_2_md3451cb29ff55aea = this.getBrain().getMemory(MemoryModuleType.PLAY_DEAD_TICKS);
         this.setPlayingDead(local3_2_md3451cb29ff55aea.isPresent() && local3_2_md3451cb29ff55aea.get() > 0);
      }
   }

   public void rehydrate() {
      int local1_1_m2011d497f8782559 = this.getAirSupply() + 1800;
      this.setAirSupply(Math.min(local1_1_m2011d497f8782559, this.getMaxAirSupply()));
   }

   @Override
   protected SoundEvent getSwimSound() {
      return SoundEvents.AXOLOTL_SWIM;
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.getTargetFromBrain();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m01c4781817ad47dc) {
      return SoundEvents.AXOLOTL_HURT;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, 14.0)
         .add(Attributes.MOVEMENT_SPEED, 1.0)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   @Override
   public boolean fromBucket() {
      return this.entityData.get(FROM_BUCKET);
   }

   @Override
   public SoundEvent getPickupSound() {
      return SoundEvents.BUCKET_FILL_AXOLOTL;
   }

   @Override
   public ItemStack getBucketItemStack() {
      return new ItemStack(Items.AXOLOTL_BUCKET);
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   @Override
   public boolean canBeSeenAsEnemy() {
      return !this.isPlayingDead() && super.canBeSeenAsEnemy();
   }

   public void setVariant(Axolotl.Variant arg0_m70b029fc093983ae) {
      this.entityData.set(DATA_VARIANT, arg0_m70b029fc093983ae.getId());
   }

   @Override
   public Brain<Axolotl> getBrain() {
      return (Brain<Axolotl>)super.getBrain();
   }

   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m40207099dfef1bf7, LevelReader arg1_m40207099dfef1bf7) {
      return 0.0F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m8184a850e1788be9) {
      super.addAdditionalSaveData(arg0_m8184a850e1788be9);
      arg0_m8184a850e1788be9.putInt("Variant", this.getVariant().getId());
      arg0_m8184a850e1788be9.putBoolean("FromBucket", this.fromBucket());
   }

   private void tickAnimations() {
      Axolotl.AnimationState local1_1_m21bdb3c0bf6c3a0b;
      if (this.isPlayingDead()) {
         local1_1_m21bdb3c0bf6c3a0b = Axolotl.AnimationState.PLAYING_DEAD;
      } else if (this.isInWaterOrBubble()) {
         local1_1_m21bdb3c0bf6c3a0b = Axolotl.AnimationState.IN_WATER;
      } else if (this.onGround()) {
         local1_1_m21bdb3c0bf6c3a0b = Axolotl.AnimationState.ON_GROUND;
      } else {
         local1_1_m21bdb3c0bf6c3a0b = Axolotl.AnimationState.IN_AIR;
      }

      this.playingDeadAnimator.tick(local1_1_m21bdb3c0bf6c3a0b == Axolotl.AnimationState.PLAYING_DEAD);
      this.inWaterAnimator.tick(local1_1_m21bdb3c0bf6c3a0b == Axolotl.AnimationState.IN_WATER);
      this.onGroundAnimator.tick(local1_1_m21bdb3c0bf6c3a0b == Axolotl.AnimationState.ON_GROUND);
      boolean local2_17_m21bdb3c0bf6c3a0b = this.walkAnimation.isMoving() || this.getXRot() != this.xRotO || this.getYRot() != this.yRotO;
      this.movingAnimator.tick(local2_17_m21bdb3c0bf6c3a0b);
   }

   @Override
   public void travel(Vec3 arg0_m532a00b9f62fe4ac) {
      if (this.isControlledByLocalInstance() && this.isInWater()) {
         this.moveRelative(this.getSpeed(), arg0_m532a00b9f62fe4ac);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
      } else {
         super.travel(arg0_m532a00b9f62fe4ac);
      }
   }

   @Override
   protected void usePlayerItem(Player arg0_m650c5c338dea6f6d, InteractionHand arg1_m650c5c338dea6f6d, ItemStack arg2_m650c5c338dea6f6d) {
      if (arg2_m650c5c338dea6f6d.is(Items.TROPICAL_FISH_BUCKET)) {
         arg0_m650c5c338dea6f6d.setItemInHand(
            arg1_m650c5c338dea6f6d, ItemUtils.createFilledResult(arg2_m650c5c338dea6f6d, arg0_m650c5c338dea6f6d, new ItemStack(Items.WATER_BUCKET))
         );
      } else {
         super.usePlayerItem(arg0_m650c5c338dea6f6d, arg1_m650c5c338dea6f6d, arg2_m650c5c338dea6f6d);
      }
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_mbd390c9a667bc09a, AgeableMob arg1_mbd390c9a667bc09a) {
      Axolotl local3_1_mbd390c9a667bc09a = EntityType.AXOLOTL.create(arg0_mbd390c9a667bc09a, EntitySpawnReason.BREEDING);
      if (local3_1_mbd390c9a667bc09a != null) {
         Axolotl.Variant local4_2_mbd390c9a667bc09a;
         if (useRareVariant(this.random)) {
            local4_2_mbd390c9a667bc09a = Axolotl.Variant.getRareSpawnVariant(this.random);
         } else {
            local4_2_mbd390c9a667bc09a = this.random.nextBoolean() ? this.getVariant() : ((Axolotl)arg1_mbd390c9a667bc09a).getVariant();
         }

         local3_1_mbd390c9a667bc09a.setVariant(local4_2_mbd390c9a667bc09a);
         local3_1_mbd390c9a667bc09a.setPersistenceRequired();
      }

      return local3_1_mbd390c9a667bc09a;
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.AXOLOTL_DEATH;
   }

   @Override
   public boolean requiresCustomPersistence() {
      return super.requiresCustomPersistence() || this.fromBucket();
   }

   public static boolean checkAxolotlSpawnRules(
      EntityType<? extends LivingEntity> arg0_ma17c5e2d37a8caa2,
      ServerLevelAccessor arg1_ma17c5e2d37a8caa2,
      EntitySpawnReason arg2_ma17c5e2d37a8caa2,
      BlockPos arg3_ma17c5e2d37a8caa2,
      RandomSource arg4_ma17c5e2d37a8caa2
   ) {
      return arg1_ma17c5e2d37a8caa2.getBlockState(arg3_ma17c5e2d37a8caa2.below()).is(BlockTags.AXOLOTLS_SPAWNABLE_ON);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m5dba1dcbfe0e1680) {
      super.readAdditionalSaveData(arg0_m5dba1dcbfe0e1680);
      this.setVariant(Axolotl.Variant.byId(arg0_m5dba1dcbfe0e1680.getInt("Variant")));
      this.setFromBucket(arg0_m5dba1dcbfe0e1680.getBoolean("FromBucket"));
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m0baa96740b8f4520) {
      super.defineSynchedData(arg0_m0baa96740b8f4520);
      arg0_m0baa96740b8f4520.define(DATA_VARIANT, 0);
      arg0_m0baa96740b8f4520.define(DATA_PLAYING_DEAD, false);
      arg0_m0baa96740b8f4520.define(FROM_BUCKET, false);
   }

   protected void handleAirSupply(int arg0_me8960d32e2ab4ed3) {
      if (this.isAlive() && !this.isInWaterRainOrBubble()) {
         this.setAirSupply(arg0_me8960d32e2ab4ed3 - 1);
         if (this.getAirSupply() == -20) {
            this.setAirSupply(0);
            this.hurt(this.damageSources().dryOut(), 2.0F);
         }
      } else {
         this.setAirSupply(this.getMaxAirSupply());
      }
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Override
   public boolean isFood(ItemStack arg0_md167c9df3f188534) {
      return arg0_md167c9df3f188534.is(ItemTags.AXOLOTL_FOOD);
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m03d33c7abaa15b0a) {
      return new AmphibiousPathNavigation(this, arg0_m03d33c7abaa15b0a);
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m09e347d3bb91fe28) {
      return !this.fromBucket() && !this.hasCustomName();
   }

   public Axolotl(EntityType<? extends Axolotl> arg0_m95be394dc7bbb948, Level arg1_m95be394dc7bbb948) {
      super(arg0_m95be394dc7bbb948, arg1_m95be394dc7bbb948);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.moveControl = new Axolotl.AxolotlMoveControl(this);
      this.lookControl = new Axolotl.AxolotlLookControl(this, 20);
   }

   public void applySupportingEffects(Player arg0_mfe2156597739f4d1) {
      MobEffectInstance local2_1_mfe2156597739f4d1 = arg0_mfe2156597739f4d1.getEffect(MobEffects.REGENERATION);
      if (local2_1_mfe2156597739f4d1 == null || local2_1_mfe2156597739f4d1.endsWithin(2399)) {
         int local3_5_mfe2156597739f4d1 = local2_1_mfe2156597739f4d1 != null ? local2_1_mfe2156597739f4d1.getDuration() : 0;
         int local4_6_mfe2156597739f4d1 = Math.min(2400, 100 + local3_5_mfe2156597739f4d1);
         arg0_mfe2156597739f4d1.addEffect(new MobEffectInstance(MobEffects.REGENERATION, local4_6_mfe2156597739f4d1, 0), this);
      }

      arg0_mfe2156597739f4d1.removeEffect(MobEffects.DIG_SLOWDOWN);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m14299caa2a9c5eb0, DamageSource arg1_m14299caa2a9c5eb0, float arg2_m14299caa2a9c5eb0) {
      float local4_1_m14299caa2a9c5eb0 = this.getHealth();
      if (!this.isNoAi()
         && this.level().random.nextInt(3) == 0
         && (this.level().random.nextInt(3) < arg2_m14299caa2a9c5eb0 || local4_1_m14299caa2a9c5eb0 / this.getMaxHealth() < 0.5F)
         && arg2_m14299caa2a9c5eb0 < local4_1_m14299caa2a9c5eb0
         && this.isInWater()
         && (arg1_m14299caa2a9c5eb0.getEntity() != null || arg1_m14299caa2a9c5eb0.getDirectEntity() != null)
         && !this.isPlayingDead()) {
         this.brain.setMemory(MemoryModuleType.PLAY_DEAD_TICKS, 200);
      }

      return super.hurtServer(arg0_m14299caa2a9c5eb0, arg1_m14299caa2a9c5eb0, arg2_m14299caa2a9c5eb0);
   }

   @Override
   protected Brain.Provider<Axolotl> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   private static boolean useRareVariant(RandomSource arg0_mcb8d06426543c91a) {
      return arg0_mcb8d06426543c91a.nextInt(1200) == 0;
   }

   public Axolotl.Variant getVariant() {
      return Axolotl.Variant.byId(this.entityData.get(DATA_VARIANT));
   }

   @Override
   public void setFromBucket(boolean arg0_mbc9bb43bd55504e3) {
      this.entityData.set(FROM_BUCKET, arg0_mbc9bb43bd55504e3);
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_mc77022a0b87779ff) {
      return arg0_mc77022a0b87779ff.isUnobstructed(this);
   }

   @Override
   public int getMaxHeadXRot() {
      return 1;
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return this.isInWater() ? SoundEvents.AXOLOTL_IDLE_WATER : SoundEvents.AXOLOTL_IDLE_AIR;
   }

   @Override
   public void baseTick() {
      int local1_1_m091f979dcece69e6 = this.getAirSupply();
      super.baseTick();
      if (!this.isNoAi()) {
         this.handleAirSupply(local1_1_m091f979dcece69e6);
      }

      if (this.level().isClientSide()) {
         this.tickAnimations();
      }
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m3274e3291f955c4c, InteractionHand arg1_m3274e3291f955c4c) {
      return Bucketable.bucketMobPickup(arg0_m3274e3291f955c4c, arg1_m3274e3291f955c4c, this)
         .orElse(super.mobInteract(arg0_m3274e3291f955c4c, arg1_m3274e3291f955c4c));
   }

   @Override
   public void saveToBucketTag(ItemStack arg0_m4be1f26c870d94db) {
      Bucketable.saveDefaultDataToBucketTag(this, arg0_m4be1f26c870d94db);
      CustomData.update(DataComponents.BUCKET_ENTITY_DATA, arg0_m4be1f26c870d94db, arg0_m86918303c0f8e1b0 -> {
         arg0_m86918303c0f8e1b0.putInt("Variant", this.getVariant().getId());
         arg0_m86918303c0f8e1b0.putInt("Age", this.getAge());
         Brain<?> local2_1_m86918303c0f8e1b0 = this.getBrain();
         if (local2_1_m86918303c0f8e1b0.hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN)) {
            arg0_m86918303c0f8e1b0.putLong("HuntingCooldown", local2_1_m86918303c0f8e1b0.getTimeUntilExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN));
         }
      });
   }

   @Override
   public void playAttackSound() {
      this.playSound(SoundEvents.AXOLOTL_ATTACK, 1.0F, 1.0F);
   }

   public static void onStopAttacking(ServerLevel arg0_mf76325f27340c7ad, Axolotl arg1_mf76325f27340c7ad, LivingEntity arg2_mf76325f27340c7ad) {
      if (arg2_mf76325f27340c7ad.isDeadOrDying()) {
         DamageSource local3_1_mf76325f27340c7ad = arg2_mf76325f27340c7ad.getLastDamageSource();
         if (local3_1_mf76325f27340c7ad != null) {
            Entity local4_2_mf76325f27340c7ad = local3_1_mf76325f27340c7ad.getEntity();
            if (local4_2_mf76325f27340c7ad != null && local4_2_mf76325f27340c7ad.getType() == EntityType.PLAYER) {
               Player local5_3_mf76325f27340c7ad = (Player)local4_2_mf76325f27340c7ad;
               List<Player> local6_4_mf76325f27340c7ad = arg0_mf76325f27340c7ad.getEntitiesOfClass(
                  Player.class, arg1_mf76325f27340c7ad.getBoundingBox().inflate(20.0)
               );
               if (local6_4_mf76325f27340c7ad.contains(local5_3_mf76325f27340c7ad)) {
                  arg1_mf76325f27340c7ad.applySupportingEffects(local5_3_mf76325f27340c7ad);
               }
            }
         }
      }
   }

   @Override
   public int getMaxAirSupply() {
      return 6000;
   }

   public boolean isPlayingDead() {
      return this.entityData.get(DATA_PLAYING_DEAD);
   }

   public enum AnimationState {
      PLAYING_DEAD,
      IN_WATER,
      ON_GROUND,
      IN_AIR;
   }

   public static class AxolotlGroupData extends AgeableMob.AgeableMobGroupData {
      public final Axolotl.Variant[] types;

      public Axolotl.Variant getVariant(RandomSource var1) {
         return this.types[var1.nextInt(this.types.length)];
      }

      public AxolotlGroupData(Axolotl.Variant... var1) {
         super(false);
         this.types = var1;
      }
   }

   class AxolotlLookControl extends SmoothSwimmingLookControl {
      @Override
      public void tick() {
         if (!Axolotl.this.isPlayingDead()) {
            super.tick();
         }
      }

      public AxolotlLookControl(Axolotl arg1_mdb9be83ca3fb5b6c, int arg2_mdb9be83ca3fb5b6c) {
         super(arg1_mdb9be83ca3fb5b6c, arg2_mdb9be83ca3fb5b6c);
      }
   }

   static class AxolotlMoveControl extends SmoothSwimmingMoveControl {
      private final Axolotl axolotl;

      public AxolotlMoveControl(Axolotl var1) {
         super(var1, 85, 10, 0.1F, 0.5F, false);
         this.axolotl = var1;
      }

      @Override
      public void tick() {
         if (!this.axolotl.isPlayingDead()) {
            super.tick();
         }
      }
   }

   public enum Variant implements StringRepresentable {
      LUCY(0, "lucy", true),
      WILD(1, "wild", true),
      GOLD(2, "gold", true),
      CYAN(3, "cyan", true),
      BLUE(4, "blue", false);

      private static final IntFunction<Axolotl.Variant> BY_ID = ByIdMap.continuous(Axolotl.Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
      public static final Codec<Axolotl.Variant> CODEC = StringRepresentable.fromEnum(Axolotl.Variant::values);
      private final int id;
      private final String name;
      private final boolean common;

      Variant(int arg2_m35e7df0b402fdcc3, String arg3_m35e7df0b402fdcc3, boolean arg4_m35e7df0b402fdcc3) {
         this.id = arg2_m35e7df0b402fdcc3;
         this.name = arg3_m35e7df0b402fdcc3;
         this.common = arg4_m35e7df0b402fdcc3;
      }

      public int getId() {
         return this.id;
      }

      public String getName() {
         return this.name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public static Axolotl.Variant byId(int arg0_m5187c3d8205f8276) {
         return BY_ID.apply(arg0_m5187c3d8205f8276);
      }

      public static Axolotl.Variant getCommonSpawnVariant(RandomSource arg0_mf3ef37f1183a2264) {
         return getSpawnVariant(arg0_mf3ef37f1183a2264, true);
      }

      public static Axolotl.Variant getRareSpawnVariant(RandomSource arg0_mf9e906be2ecdd064) {
         return getSpawnVariant(arg0_mf9e906be2ecdd064, false);
      }

      private static Axolotl.Variant getSpawnVariant(RandomSource arg0_m4f151066cdbe3c32, boolean arg1_m4f151066cdbe3c32) {
         Axolotl.Variant[] local2_1_m4f151066cdbe3c32 = Arrays.stream(values())
            .filter(arg1_m06fd2ab5fb8b721b -> arg1_m06fd2ab5fb8b721b.common == arg1_m4f151066cdbe3c32)
            .toArray(Axolotl.Variant[]::new);
         return Util.getRandom(local2_1_m4f151066cdbe3c32, arg0_m4f151066cdbe3c32);
      }
   }
}
