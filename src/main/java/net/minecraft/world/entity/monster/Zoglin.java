package net.minecraft.world.entity.monster;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class Zoglin extends Monster implements HoglinBase {
   private static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(Zoglin.class, EntityDataSerializers.BOOLEAN);
   private static final int MAX_HEALTH = 40;
   private static final int ATTACK_KNOCKBACK = 1;
   private static final float KNOCKBACK_RESISTANCE = 0.6F;
   private static final int ATTACK_DAMAGE = 6;
   private static final float BABY_ATTACK_DAMAGE = 0.5F;
   private static final int ATTACK_INTERVAL = 40;
   private static final int BABY_ATTACK_INTERVAL = 15;
   private static final int ATTACK_DURATION = 200;
   private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.3F;
   private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.4F;
   private int attackAnimationRemainingTicks;
   protected static final ImmutableList<? extends SensorType<? extends Sensor<? super Zoglin>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS
   );
   protected static final ImmutableList<? extends MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.NEAREST_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.PATH,
      MemoryModuleType.ATTACK_TARGET,
      MemoryModuleType.ATTACK_COOLING_DOWN
   );

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 40.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3F)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.6F)
         .add(Attributes.ATTACK_KNOCKBACK, 1.0)
         .add(Attributes.ATTACK_DAMAGE, 6.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mcacaa58a756fbff7) {
      super.defineSynchedData(arg0_mcacaa58a756fbff7);
      arg0_mcacaa58a756fbff7.define(DATA_BABY_ID, false);
   }

   @Override
   public void setBaby(boolean arg0_m332849ffa9f815e5) {
      this.getEntityData().set(DATA_BABY_ID, arg0_m332849ffa9f815e5);
      if (!this.level().isClientSide && arg0_m332849ffa9f815e5) {
         this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0.5);
      }
   }

   public Zoglin(EntityType<? extends Zoglin> arg0_ma108df66be03e95b, Level arg1_ma108df66be03e95b) {
      super(arg0_ma108df66be03e95b, arg1_ma108df66be03e95b);
      this.xpReward = 5;
   }

   private static void initFightActivity(Brain<Zoglin> arg0_m4aebc889cbfbf891) {
      arg0_m4aebc889cbfbf891.addActivityAndRemoveMemoryWhenStopped(
         Activity.FIGHT,
         10,
         ImmutableList.of(
            SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0F),
            BehaviorBuilder.triggerIf(Zoglin::isAdult, MeleeAttack.create(40)),
            BehaviorBuilder.triggerIf(Zoglin::isBaby, MeleeAttack.create(15)),
            StopAttackingIfTargetInvalid.create()
         ),
         MemoryModuleType.ATTACK_TARGET
      );
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   @Override
   protected void blockedByShield(LivingEntity arg0_md6542fecd71aefa1) {
      if (!this.isBaby()) {
         HoglinBase.throwTarget(this, arg0_md6542fecd71aefa1);
      }
   }

   @Override
   public Brain<Zoglin> getBrain() {
      return (Brain<Zoglin>)super.getBrain();
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_m72dfbd982175b9ca) {
      Brain<Zoglin> local2_1_m72dfbd982175b9ca = this.brainProvider().makeBrain(arg0_m72dfbd982175b9ca);
      initCoreActivity(local2_1_m72dfbd982175b9ca);
      initIdleActivity(local2_1_m72dfbd982175b9ca);
      initFightActivity(local2_1_m72dfbd982175b9ca);
      local2_1_m72dfbd982175b9ca.setCoreActivities(ImmutableSet.of(Activity.CORE));
      local2_1_m72dfbd982175b9ca.setDefaultActivity(Activity.IDLE);
      local2_1_m72dfbd982175b9ca.useDefaultActivity();
      return local2_1_m72dfbd982175b9ca;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m9025e80489e2f73f) {
      return SoundEvents.ZOGLIN_HURT;
   }

   @Override
   public void aiStep() {
      if (this.attackAnimationRemainingTicks > 0) {
         this.attackAnimationRemainingTicks--;
      }

      super.aiStep();
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mc27bcae383b951c5,
      DifficultyInstance arg1_mc27bcae383b951c5,
      EntitySpawnReason arg2_mc27bcae383b951c5,
      @Nullable SpawnGroupData arg3_mc27bcae383b951c5
   ) {
      if (arg0_mc27bcae383b951c5.getRandom().nextFloat() < 0.2F) {
         this.setBaby(true);
      }

      return super.finalizeSpawn(arg0_mc27bcae383b951c5, arg1_mc27bcae383b951c5, arg2_mc27bcae383b951c5, arg3_mc27bcae383b951c5);
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m3789df86ce13a93a) {
      super.addAdditionalSaveData(arg0_m3789df86ce13a93a);
      if (this.isBaby()) {
         arg0_m3789df86ce13a93a.putBoolean("IsBaby", true);
      }
   }

   @Override
   public void handleEntityEvent(byte arg0_mfc3da37abf69b6b4) {
      if (arg0_mfc3da37abf69b6b4 == 4) {
         this.attackAnimationRemainingTicks = 10;
         this.makeSound(SoundEvents.ZOGLIN_ATTACK);
      } else {
         super.handleEntityEvent(arg0_mfc3da37abf69b6b4);
      }
   }

   @Override
   public int getAttackAnimationRemainingTicks() {
      return this.attackAnimationRemainingTicks;
   }

   private boolean isTargetable(ServerLevel arg0_m916b498445f6adb2, LivingEntity arg1_m916b498445f6adb2) {
      EntityType<?> local3_1_m916b498445f6adb2 = arg1_m916b498445f6adb2.getType();
      return local3_1_m916b498445f6adb2 != EntityType.ZOGLIN
         && local3_1_m916b498445f6adb2 != EntityType.CREEPER
         && Sensor.isEntityAttackable(arg0_m916b498445f6adb2, this, arg1_m916b498445f6adb2);
   }

   private void setAttackTarget(LivingEntity arg0_m7308b394bf385be7) {
      this.brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
      this.brain.setMemoryWithExpiry(MemoryModuleType.ATTACK_TARGET, arg0_m7308b394bf385be7, 200L);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_md5b9f6354091ec9a, DamageSource arg1_md5b9f6354091ec9a, float arg2_md5b9f6354091ec9a) {
      boolean local4_1_md5b9f6354091ec9a = super.hurtServer(arg0_md5b9f6354091ec9a, arg1_md5b9f6354091ec9a, arg2_md5b9f6354091ec9a);
      if (local4_1_md5b9f6354091ec9a && arg1_md5b9f6354091ec9a.getEntity() instanceof LivingEntity local5_2_md5b9f6354091ec9a) {
         if (this.canAttack(local5_2_md5b9f6354091ec9a)
            && !BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(this, local5_2_md5b9f6354091ec9a, 4.0)) {
            this.setAttackTarget(local5_2_md5b9f6354091ec9a);
         }

         return true;
      } else {
         return local4_1_md5b9f6354091ec9a;
      }
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.getTargetFromBrain();
   }

   @Override
   protected SoundEvent getAmbientSound() {
      if (this.level().isClientSide) {
         return null;
      } else {
         return this.brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET) ? SoundEvents.ZOGLIN_ANGRY : SoundEvents.ZOGLIN_AMBIENT;
      }
   }

   @Override
   public boolean isBaby() {
      return this.getEntityData().get(DATA_BABY_ID);
   }

   private static void initIdleActivity(Brain<Zoglin> arg0_m78a729d9fef3ce05) {
      arg0_m78a729d9fef3ce05.addActivity(
         Activity.IDLE,
         10,
         ImmutableList.of(
            StartAttacking.create(
               (arg0_m3b3f1e4f60ece9d4, arg1_m3b3f1e4f60ece9d4) -> arg1_m3b3f1e4f60ece9d4.findNearestValidAttackTarget(arg0_m3b3f1e4f60ece9d4)
            ),
            SetEntityLookTargetSometimes.create(8.0F, UniformInt.of(30, 60)),
            new RunOne<>(
               ImmutableList.of(
                  Pair.of(RandomStroll.stroll(0.4F), 2), Pair.of(SetWalkTargetFromLookTarget.create(0.4F, 3), 2), Pair.of(new DoNothing(30, 60), 1)
               )
            )
         )
      );
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m6ffe6085d244b63f) {
      ProfilerFiller local2_1_m6ffe6085d244b63f = Profiler.get();
      local2_1_m6ffe6085d244b63f.push("zoglinBrain");
      this.getBrain().tick(arg0_m6ffe6085d244b63f, this);
      local2_1_m6ffe6085d244b63f.pop();
      this.updateActivity();
   }

   protected void updateActivity() {
      Activity local1_1_m6d60912e2aa7d243 = this.brain.getActiveNonCoreActivity().orElse(null);
      this.brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
      Activity local2_2_m6d60912e2aa7d243 = this.brain.getActiveNonCoreActivity().orElse(null);
      if (local2_2_m6d60912e2aa7d243 == Activity.FIGHT && local1_1_m6d60912e2aa7d243 != Activity.FIGHT) {
         this.playAngrySound();
      }

      this.setAggressive(this.brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
   }

   public boolean isAdult() {
      return !this.isBaby();
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mf859fe39b95cff53) {
      super.onSyncedDataUpdated(arg0_mf859fe39b95cff53);
      if (DATA_BABY_ID.equals(arg0_mf859fe39b95cff53)) {
         this.refreshDimensions();
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ZOGLIN_DEATH;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mcded2ce26f4936bb) {
      super.readAdditionalSaveData(arg0_mcded2ce26f4936bb);
      if (arg0_mcded2ce26f4936bb.getBoolean("IsBaby")) {
         this.setBaby(true);
      }
   }

   @Override
   protected void playStepSound(BlockPos arg0_m9218ff411b7a136b, BlockState arg1_m9218ff411b7a136b) {
      this.playSound(SoundEvents.ZOGLIN_STEP, 0.15F, 1.0F);
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m5ea702f68e680cee, Entity arg1_m5ea702f68e680cee) {
      if (arg1_m5ea702f68e680cee instanceof LivingEntity local3_1_m5ea702f68e680cee) {
         this.attackAnimationRemainingTicks = 10;
         arg0_m5ea702f68e680cee.broadcastEntityEvent(this, (byte)4);
         this.makeSound(SoundEvents.ZOGLIN_ATTACK);
         return HoglinBase.hurtAndThrowTarget(arg0_m5ea702f68e680cee, this, local3_1_m5ea702f68e680cee);
      } else {
         return false;
      }
   }

   @Override
   protected Brain.Provider<Zoglin> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   protected void playAngrySound() {
      this.makeSound(SoundEvents.ZOGLIN_ANGRY);
   }

   private Optional<? extends LivingEntity> findNearestValidAttackTarget(ServerLevel arg0_m8a83235a2f7e22b3) {
      return this.getBrain()
         .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
         .orElse(NearestVisibleLivingEntities.empty())
         .findClosest(arg1_me9ea726597a44592 -> this.isTargetable(arg0_m8a83235a2f7e22b3, arg1_me9ea726597a44592));
   }

   private static void initCoreActivity(Brain<Zoglin> arg0_ma802e2834af1a656) {
      arg0_ma802e2834af1a656.addActivity(Activity.CORE, 0, ImmutableList.of(new LookAtTargetSink(45, 90), new MoveToTargetSink()));
   }
}
