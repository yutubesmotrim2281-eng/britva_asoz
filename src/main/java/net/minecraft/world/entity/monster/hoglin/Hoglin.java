package net.minecraft.world.entity.monster.hoglin;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class Hoglin extends Animal implements HoglinBase, Enemy {
   private static final EntityDataAccessor<Boolean> DATA_IMMUNE_TO_ZOMBIFICATION = SynchedEntityData.defineId(Hoglin.class, EntityDataSerializers.BOOLEAN);
   private static final int MAX_HEALTH = 40;
   private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.3F;
   private static final int ATTACK_KNOCKBACK = 1;
   private static final float KNOCKBACK_RESISTANCE = 0.6F;
   private static final int ATTACK_DAMAGE = 6;
   private static final float BABY_ATTACK_DAMAGE = 0.5F;
   public static final int CONVERSION_TIME = 300;
   private int attackAnimationRemainingTicks;
   private int timeInOverworld;
   private boolean cannotBeHunted;
   protected static final ImmutableList<? extends SensorType<? extends Sensor<? super Hoglin>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.NEAREST_ADULT, SensorType.HOGLIN_SPECIFIC_SENSOR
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
      MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN,
      MemoryModuleType.AVOID_TARGET,
      MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT,
      MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT,
      MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS,
      MemoryModuleType.NEAREST_VISIBLE_ADULT,
      MemoryModuleType.NEAREST_REPELLENT,
      MemoryModuleType.PACIFIED,
      MemoryModuleType.IS_PANICKING
   );

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m1847aa30a48de72f) {
      super.addAdditionalSaveData(arg0_m1847aa30a48de72f);
      if (this.isImmuneToZombification()) {
         arg0_m1847aa30a48de72f.putBoolean("IsImmuneToZombification", true);
      }

      arg0_m1847aa30a48de72f.putInt("TimeInOverworld", this.timeInOverworld);
      if (this.cannotBeHunted) {
         arg0_m1847aa30a48de72f.putBoolean("CannotBeHunted", true);
      }
   }

   @Override
   public InteractionResult mobInteract(Player arg0_ma6454c19c1ed8935, InteractionHand arg1_ma6454c19c1ed8935) {
      InteractionResult local3_1_ma6454c19c1ed8935 = super.mobInteract(arg0_ma6454c19c1ed8935, arg1_ma6454c19c1ed8935);
      if (local3_1_ma6454c19c1ed8935.consumesAction()) {
         this.setPersistenceRequired();
      }

      return local3_1_ma6454c19c1ed8935;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m4784901b2fa17434) {
      super.readAdditionalSaveData(arg0_m4784901b2fa17434);
      this.setImmuneToZombification(arg0_m4784901b2fa17434.getBoolean("IsImmuneToZombification"));
      this.timeInOverworld = arg0_m4784901b2fa17434.getInt("TimeInOverworld");
      this.setCannotBeHunted(arg0_m4784901b2fa17434.getBoolean("CannotBeHunted"));
   }

   @Override
   protected void ageBoundaryReached() {
      if (this.isBaby()) {
         this.xpReward = 3;
         this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0.5);
      } else {
         this.xpReward = 5;
         this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0);
      }
   }

   @Override
   public boolean isFood(ItemStack arg0_mf963d10714bcee2a) {
      return arg0_mf963d10714bcee2a.is(ItemTags.HOGLIN_FOOD);
   }

   public boolean isConverting() {
      return !this.level().dimensionType().piglinSafe() && !this.isImmuneToZombification() && !this.isNoAi();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 40.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3F)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.6F)
         .add(Attributes.ATTACK_KNOCKBACK, 1.0)
         .add(Attributes.ATTACK_DAMAGE, 6.0);
   }

   @VisibleForTesting
   public void setTimeInOverworld(int arg0_mbe3204b1671ed125) {
      this.timeInOverworld = arg0_mbe3204b1671ed125;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.level().isClientSide ? null : HoglinAi.getSoundForCurrentActivity(this).orElse(null);
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_m37382d0880f0122f) {
      return HoglinAi.makeBrain(this.brainProvider().makeBrain(arg0_m37382d0880f0122f));
   }

   @Override
   public int getAttackAnimationRemainingTicks() {
      return this.attackAnimationRemainingTicks;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m3c81ef40a67fbf73) {
      return SoundEvents.HOGLIN_HURT;
   }

   @Override
   public void handleEntityEvent(byte arg0_md216fb4801a64cdb) {
      if (arg0_md216fb4801a64cdb == 4) {
         this.attackAnimationRemainingTicks = 10;
         this.makeSound(SoundEvents.HOGLIN_ATTACK);
      } else {
         super.handleEntityEvent(arg0_md216fb4801a64cdb);
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.HOGLIN_DEATH;
   }

   public static boolean checkHoglinSpawnRules(
      EntityType<Hoglin> arg0_me0f5c879cae916c5,
      LevelAccessor arg1_me0f5c879cae916c5,
      EntitySpawnReason arg2_me0f5c879cae916c5,
      BlockPos arg3_me0f5c879cae916c5,
      RandomSource arg4_me0f5c879cae916c5
   ) {
      return !arg1_me0f5c879cae916c5.getBlockState(arg3_me0f5c879cae916c5.below()).is(Blocks.NETHER_WART_BLOCK);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m71a2c28893ef975e) {
      super.defineSynchedData(arg0_m71a2c28893ef975e);
      arg0_m71a2c28893ef975e.define(DATA_IMMUNE_TO_ZOMBIFICATION, false);
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m88eb6891b38ab73f) {
      return !this.isPersistenceRequired();
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   private void finishConversion() {
      this.convertTo(
         EntityType.ZOGLIN,
         ConversionParams.single(this, true, false),
         arg0_m83c0fbb0d1d07dea -> arg0_m83c0fbb0d1d07dea.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0))
      );
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m0faa7a13f2c2f957) {
      ProfilerFiller local2_1_m0faa7a13f2c2f957 = Profiler.get();
      local2_1_m0faa7a13f2c2f957.push("hoglinBrain");
      this.getBrain().tick(arg0_m0faa7a13f2c2f957, this);
      local2_1_m0faa7a13f2c2f957.pop();
      HoglinAi.updateActivity(this);
      if (this.isConverting()) {
         this.timeInOverworld++;
         if (this.timeInOverworld > 300) {
            this.makeSound(SoundEvents.HOGLIN_CONVERTED_TO_ZOMBIFIED);
            this.finishConversion();
         }
      } else {
         this.timeInOverworld = 0;
      }
   }

   @Override
   public void aiStep() {
      if (this.attackAnimationRemainingTicks > 0) {
         this.attackAnimationRemainingTicks--;
      }

      super.aiStep();
   }

   @Override
   public boolean shouldDropExperience() {
      return true;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m13407325069eeff7,
      DifficultyInstance arg1_m13407325069eeff7,
      EntitySpawnReason arg2_m13407325069eeff7,
      @Nullable SpawnGroupData arg3_m13407325069eeff7
   ) {
      if (arg0_m13407325069eeff7.getRandom().nextFloat() < 0.2F) {
         this.setBaby(true);
      }

      return super.finalizeSpawn(arg0_m13407325069eeff7, arg1_m13407325069eeff7, arg2_m13407325069eeff7, arg3_m13407325069eeff7);
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m91238193fe23aab6, LevelReader arg1_m91238193fe23aab6) {
      if (HoglinAi.isPosNearNearestRepellent(this, arg0_m91238193fe23aab6)) {
         return -1.0F;
      } else {
         return arg1_m91238193fe23aab6.getBlockState(arg0_m91238193fe23aab6.below()).is(Blocks.CRIMSON_NYLIUM) ? 10.0F : 0.0F;
      }
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.getTargetFromBrain();
   }

   private void setCannotBeHunted(boolean arg0_m6eaef31eabb2e084) {
      this.cannotBeHunted = arg0_m6eaef31eabb2e084;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m55e6b2771b3064a6, DamageSource arg1_m55e6b2771b3064a6, float arg2_m55e6b2771b3064a6) {
      boolean local4_1_m55e6b2771b3064a6 = super.hurtServer(arg0_m55e6b2771b3064a6, arg1_m55e6b2771b3064a6, arg2_m55e6b2771b3064a6);
      if (local4_1_m55e6b2771b3064a6 && arg1_m55e6b2771b3064a6.getEntity() instanceof LivingEntity local5_2_m55e6b2771b3064a6) {
         HoglinAi.wasHurtBy(arg0_m55e6b2771b3064a6, this, local5_2_m55e6b2771b3064a6);
      }

      return local4_1_m55e6b2771b3064a6;
   }

   @Override
   public Brain<Hoglin> getBrain() {
      return (Brain<Hoglin>)super.getBrain();
   }

   @Override
   protected void blockedByShield(LivingEntity arg0_me8d4d4492a04f991) {
      if (this.isAdult()) {
         HoglinBase.throwTarget(this, arg0_me8d4d4492a04f991);
      }
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_me099059a407cef4d, Entity arg1_me099059a407cef4d) {
      if (arg1_me099059a407cef4d instanceof LivingEntity local3_1_me099059a407cef4d) {
         this.attackAnimationRemainingTicks = 10;
         this.level().broadcastEntityEvent(this, (byte)4);
         this.makeSound(SoundEvents.HOGLIN_ATTACK);
         HoglinAi.onHitTarget(this, local3_1_me099059a407cef4d);
         return HoglinBase.hurtAndThrowTarget(arg0_me099059a407cef4d, this, local3_1_me099059a407cef4d);
      } else {
         return false;
      }
   }

   public void setImmuneToZombification(boolean arg0_mbcbcc2b90ea4de4c) {
      this.getEntityData().set(DATA_IMMUNE_TO_ZOMBIFICATION, arg0_mbcbcc2b90ea4de4c);
   }

   public Hoglin(EntityType<? extends Hoglin> arg0_medc53524a9cee3c5, Level arg1_medc53524a9cee3c5) {
      super(arg0_medc53524a9cee3c5, arg1_medc53524a9cee3c5);
      this.xpReward = 5;
   }

   @Override
   protected SoundEvent getSwimSound() {
      return SoundEvents.HOSTILE_SWIM;
   }

   @Override
   public boolean canFallInLove() {
      return !HoglinAi.isPacified(this) && super.canFallInLove();
   }

   public boolean canBeHunted() {
      return this.isAdult() && !this.cannotBeHunted;
   }

   @Override
   protected int getBaseExperienceReward(ServerLevel arg0_m41721f0e0f48f16d) {
      return this.xpReward;
   }

   private boolean isImmuneToZombification() {
      return this.getEntityData().get(DATA_IMMUNE_TO_ZOMBIFICATION);
   }

   @Override
   protected void playStepSound(BlockPos arg0_m3cd6039d3ce2a816, BlockState arg1_m3cd6039d3ce2a816) {
      this.playSound(SoundEvents.HOGLIN_STEP, 0.15F, 1.0F);
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m5b9f25e36a6944be, AgeableMob arg1_m5b9f25e36a6944be) {
      Hoglin local3_1_m5b9f25e36a6944be = EntityType.HOGLIN.create(arg0_m5b9f25e36a6944be, EntitySpawnReason.BREEDING);
      if (local3_1_m5b9f25e36a6944be != null) {
         local3_1_m5b9f25e36a6944be.setPersistenceRequired();
      }

      return local3_1_m5b9f25e36a6944be;
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   @Override
   protected Brain.Provider<Hoglin> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   public boolean isAdult() {
      return !this.isBaby();
   }

   @Override
   protected SoundEvent getSwimSplashSound() {
      return SoundEvents.HOSTILE_SPLASH;
   }
}
