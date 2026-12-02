package net.minecraft.world.entity.animal.goat;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Goat extends Animal {
   public static final EntityDimensions LONG_JUMPING_DIMENSIONS = EntityDimensions.scalable(0.9F, 1.3F).scale(0.7F);
   private static final int ADULT_ATTACK_DAMAGE = 2;
   private static final int BABY_ATTACK_DAMAGE = 1;
   protected static final ImmutableList<SensorType<? extends Sensor<? super Goat>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES,
      SensorType.NEAREST_PLAYERS,
      SensorType.NEAREST_ITEMS,
      SensorType.NEAREST_ADULT,
      SensorType.HURT_BY,
      SensorType.GOAT_TEMPTATIONS
   );
   protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.PATH,
      MemoryModuleType.ATE_RECENTLY,
      MemoryModuleType.BREED_TARGET,
      MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS,
      MemoryModuleType.LONG_JUMP_MID_JUMP,
      MemoryModuleType.TEMPTING_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ADULT,
      MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
      MemoryModuleType.IS_TEMPTED,
      MemoryModuleType.RAM_COOLDOWN_TICKS,
      MemoryModuleType.RAM_TARGET,
      MemoryModuleType.IS_PANICKING
   );
   public static final int GOAT_FALL_DAMAGE_REDUCTION = 10;
   public static final double GOAT_SCREAMING_CHANCE = 0.02;
   public static final double UNIHORN_CHANCE = 0.1F;
   private static final EntityDataAccessor<Boolean> DATA_IS_SCREAMING_GOAT = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_HAS_LEFT_HORN = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_HAS_RIGHT_HORN = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);
   private boolean isLoweringHead;
   private int lowerHeadTick;

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m287ddcb79d785bb9) {
      return this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_HURT : SoundEvents.GOAT_HURT;
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m477dcb515a2d2b81) {
      return arg0_m477dcb515a2d2b81 == Pose.LONG_JUMPING
         ? LONG_JUMPING_DIMENSIONS.scale(this.getAgeScale())
         : super.getDefaultDimensions(arg0_m477dcb515a2d2b81);
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   public boolean isScreamingGoat() {
      return this.entityData.get(DATA_IS_SCREAMING_GOAT);
   }

   public static boolean checkGoatSpawnRules(
      EntityType<? extends Animal> arg0_m02a9905a6d0d2aff,
      LevelAccessor arg1_m02a9905a6d0d2aff,
      EntitySpawnReason arg2_m02a9905a6d0d2aff,
      BlockPos arg3_m02a9905a6d0d2aff,
      RandomSource arg4_m02a9905a6d0d2aff
   ) {
      return arg1_m02a9905a6d0d2aff.getBlockState(arg3_m02a9905a6d0d2aff.below()).is(BlockTags.GOATS_SPAWNABLE_ON)
         && isBrightEnoughToSpawn(arg1_m02a9905a6d0d2aff, arg3_m02a9905a6d0d2aff);
   }

   public boolean hasRightHorn() {
      return this.entityData.get(DATA_HAS_RIGHT_HORN);
   }

   public void setScreamingGoat(boolean arg0_m1e6f9984a78efc36) {
      this.entityData.set(DATA_IS_SCREAMING_GOAT, arg0_m1e6f9984a78efc36);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_DEATH : SoundEvents.GOAT_DEATH;
   }

   public boolean dropHorn() {
      boolean local1_1_mefff5903055ab81d = this.hasLeftHorn();
      boolean local2_2_mefff5903055ab81d = this.hasRightHorn();
      if (!local1_1_mefff5903055ab81d && !local2_2_mefff5903055ab81d) {
         return false;
      }

      EntityDataAccessor<Boolean> local3_4_mefff5903055ab81d;
      if (!local1_1_mefff5903055ab81d) {
         local3_4_mefff5903055ab81d = DATA_HAS_RIGHT_HORN;
      } else if (!local2_2_mefff5903055ab81d) {
         local3_4_mefff5903055ab81d = DATA_HAS_LEFT_HORN;
      } else {
         local3_4_mefff5903055ab81d = this.random.nextBoolean() ? DATA_HAS_LEFT_HORN : DATA_HAS_RIGHT_HORN;
      }

      this.entityData.set(local3_4_mefff5903055ab81d, false);
      Vec3 local4_11_mefff5903055ab81d = this.position();
      ItemStack local5_12_mefff5903055ab81d = this.createHorn();
      double local6_13_mefff5903055ab81d = Mth.randomBetween(this.random, -0.2F, 0.2F);
      double local8_14_mefff5903055ab81d = Mth.randomBetween(this.random, 0.3F, 0.7F);
      double local10_15_mefff5903055ab81d = Mth.randomBetween(this.random, -0.2F, 0.2F);
      ItemEntity local12_16_mefff5903055ab81d = new ItemEntity(
         this.level(),
         local4_11_mefff5903055ab81d.x(),
         local4_11_mefff5903055ab81d.y(),
         local4_11_mefff5903055ab81d.z(),
         local5_12_mefff5903055ab81d,
         local6_13_mefff5903055ab81d,
         local8_14_mefff5903055ab81d,
         local10_15_mefff5903055ab81d
      );
      this.level().addFreshEntity(local12_16_mefff5903055ab81d);
      return true;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.2F).add(Attributes.ATTACK_DAMAGE, 2.0);
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_m7687e66bd64e48e6) {
      return GoatAi.makeBrain(this.brainProvider().makeBrain(arg0_m7687e66bd64e48e6));
   }

   @Override
   protected void ageBoundaryReached() {
      if (this.isBaby()) {
         this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0);
         this.removeHorns();
      } else {
         this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0);
         this.addHorns();
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m89ce027264abacdb) {
      super.defineSynchedData(arg0_m89ce027264abacdb);
      arg0_m89ce027264abacdb.define(DATA_IS_SCREAMING_GOAT, false);
      arg0_m89ce027264abacdb.define(DATA_HAS_LEFT_HORN, true);
      arg0_m89ce027264abacdb.define(DATA_HAS_RIGHT_HORN, true);
   }

   @Override
   public boolean isFood(ItemStack arg0_m0b2359acaa3ac77b) {
      return arg0_m0b2359acaa3ac77b.is(ItemTags.GOAT_FOOD);
   }

   public boolean hasLeftHorn() {
      return this.entityData.get(DATA_HAS_LEFT_HORN);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m6c2bdbb06d78b1ce) {
      super.addAdditionalSaveData(arg0_m6c2bdbb06d78b1ce);
      arg0_m6c2bdbb06d78b1ce.putBoolean("IsScreamingGoat", this.isScreamingGoat());
      arg0_m6c2bdbb06d78b1ce.putBoolean("HasLeftHorn", this.hasLeftHorn());
      arg0_m6c2bdbb06d78b1ce.putBoolean("HasRightHorn", this.hasRightHorn());
   }

   @Override
   protected int calculateFallDamage(float arg0_md854c75bfd5a6208, float arg1_md854c75bfd5a6208) {
      return super.calculateFallDamage(arg0_md854c75bfd5a6208, arg1_md854c75bfd5a6208) - 10;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_AMBIENT : SoundEvents.GOAT_AMBIENT;
   }

   @Override
   protected void playStepSound(BlockPos arg0_mbd8c1d61c487889b, BlockState arg1_mbd8c1d61c487889b) {
      this.playSound(SoundEvents.GOAT_STEP, 0.15F, 1.0F);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m9f377a5a0f300481, InteractionHand arg1_m9f377a5a0f300481) {
      ItemStack local3_1_m9f377a5a0f300481 = arg0_m9f377a5a0f300481.getItemInHand(arg1_m9f377a5a0f300481);
      if (local3_1_m9f377a5a0f300481.is(Items.BUCKET) && !this.isBaby()) {
         arg0_m9f377a5a0f300481.playSound(this.getMilkingSound(), 1.0F, 1.0F);
         ItemStack local4_2_m9f377a5a0f300481 = ItemUtils.createFilledResult(
            local3_1_m9f377a5a0f300481, arg0_m9f377a5a0f300481, Items.MILK_BUCKET.getDefaultInstance()
         );
         arg0_m9f377a5a0f300481.setItemInHand(arg1_m9f377a5a0f300481, local4_2_m9f377a5a0f300481);
         return InteractionResult.SUCCESS;
      }

      InteractionResult local4_4_m9f377a5a0f300481 = super.mobInteract(arg0_m9f377a5a0f300481, arg1_m9f377a5a0f300481);
      if (local4_4_m9f377a5a0f300481.consumesAction() && this.isFood(local3_1_m9f377a5a0f300481)) {
         this.playEatingSound();
      }

      return local4_4_m9f377a5a0f300481;
   }

   @Nullable
   public Goat getBreedOffspring(ServerLevel arg0_m2608871c5d5f21f6, AgeableMob arg1_m2608871c5d5f21f6) {
      Goat local3_1_m2608871c5d5f21f6 = EntityType.GOAT.create(arg0_m2608871c5d5f21f6, EntitySpawnReason.BREEDING);
      if (local3_1_m2608871c5d5f21f6 != null) {
         GoatAi.initMemories(local3_1_m2608871c5d5f21f6, arg0_m2608871c5d5f21f6.getRandom());
         boolean local5_10_m2608871c5d5f21f6 = (arg0_m2608871c5d5f21f6.getRandom().nextBoolean() ? this : arg1_m2608871c5d5f21f6) instanceof Goat local6_5_m2608871c5d5f21f6
               && local6_5_m2608871c5d5f21f6.isScreamingGoat()
            || arg0_m2608871c5d5f21f6.getRandom().nextDouble() < 0.02;
         local3_1_m2608871c5d5f21f6.setScreamingGoat(local5_10_m2608871c5d5f21f6);
      }

      return local3_1_m2608871c5d5f21f6;
   }

   @Override
   public void setYHeadRot(float arg0_mf05fadfd0ead7bdb) {
      int local2_1_mf05fadfd0ead7bdb = this.getMaxHeadYRot();
      float local3_2_mf05fadfd0ead7bdb = Mth.degreesDifference(this.yBodyRot, arg0_mf05fadfd0ead7bdb);
      float local4_3_mf05fadfd0ead7bdb = Mth.clamp(local3_2_mf05fadfd0ead7bdb, -local2_1_mf05fadfd0ead7bdb, local2_1_mf05fadfd0ead7bdb);
      super.setYHeadRot(this.yBodyRot + local4_3_mf05fadfd0ead7bdb);
   }

   @Override
   public Brain<Goat> getBrain() {
      return (Brain<Goat>)super.getBrain();
   }

   @Override
   public int getMaxHeadYRot() {
      return 15;
   }

   @Override
   public void handleEntityEvent(byte arg0_mb32371caedb06473) {
      if (arg0_mb32371caedb06473 == 58) {
         this.isLoweringHead = true;
      } else if (arg0_mb32371caedb06473 == 59) {
         this.isLoweringHead = false;
      } else {
         super.handleEntityEvent(arg0_mb32371caedb06473);
      }
   }

   @Override
   public void aiStep() {
      if (this.isLoweringHead) {
         this.lowerHeadTick++;
      } else {
         this.lowerHeadTick -= 2;
      }

      this.lowerHeadTick = Mth.clamp(this.lowerHeadTick, 0, 20);
      super.aiStep();
   }

   public float getRammingXHeadRot() {
      return this.lowerHeadTick / 20.0F * 30.0F * (float) (Math.PI / 180.0);
   }

   public Goat(EntityType<? extends Goat> arg0_mc9c76b6c1c8237a1, Level arg1_mc9c76b6c1c8237a1) {
      super(arg0_mc9c76b6c1c8237a1, arg1_mc9c76b6c1c8237a1);
      this.getNavigation().setCanFloat(true);
      this.setPathfindingMalus(PathType.POWDER_SNOW, -1.0F);
      this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, -1.0F);
   }

   @Override
   protected void playEatingSound() {
      this.level()
         .playSound(
            null,
            this,
            this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_EAT : SoundEvents.GOAT_EAT,
            SoundSource.NEUTRAL,
            1.0F,
            Mth.randomBetween(this.level().random, 0.8F, 1.2F)
         );
   }

   public void addHorns() {
      this.entityData.set(DATA_HAS_LEFT_HORN, true);
      this.entityData.set(DATA_HAS_RIGHT_HORN, true);
   }

   public void removeHorns() {
      this.entityData.set(DATA_HAS_LEFT_HORN, false);
      this.entityData.set(DATA_HAS_RIGHT_HORN, false);
   }

   @Override
   protected Brain.Provider<Goat> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   public ItemStack createHorn() {
      RandomSource local1_1_m26953dcaca97bbc4 = RandomSource.create(this.getUUID().hashCode());
      TagKey<Instrument> local2_4_m26953dcaca97bbc4 = this.isScreamingGoat() ? InstrumentTags.SCREAMING_GOAT_HORNS : InstrumentTags.REGULAR_GOAT_HORNS;
      return this.level()
         .registryAccess()
         .lookupOrThrow(Registries.INSTRUMENT)
         .getRandomElementOf(local2_4_m26953dcaca97bbc4, local1_1_m26953dcaca97bbc4)
         .map(arg0_m89ab9e380c676b54 -> InstrumentItem.create(Items.GOAT_HORN, (Holder<Instrument>)arg0_m89ab9e380c676b54))
         .orElseGet(() -> new ItemStack(Items.GOAT_HORN));
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_me9b2ad8ea97e6c24,
      DifficultyInstance arg1_me9b2ad8ea97e6c24,
      EntitySpawnReason arg2_me9b2ad8ea97e6c24,
      @Nullable SpawnGroupData arg3_me9b2ad8ea97e6c24
   ) {
      RandomSource local5_1_me9b2ad8ea97e6c24 = arg0_me9b2ad8ea97e6c24.getRandom();
      GoatAi.initMemories(this, local5_1_me9b2ad8ea97e6c24);
      this.setScreamingGoat(local5_1_me9b2ad8ea97e6c24.nextDouble() < 0.02);
      this.ageBoundaryReached();
      if (!this.isBaby() && local5_1_me9b2ad8ea97e6c24.nextFloat() < 0.1F) {
         EntityDataAccessor<Boolean> local6_6_me9b2ad8ea97e6c24 = local5_1_me9b2ad8ea97e6c24.nextBoolean() ? DATA_HAS_LEFT_HORN : DATA_HAS_RIGHT_HORN;
         this.entityData.set(local6_6_me9b2ad8ea97e6c24, false);
      }

      return super.finalizeSpawn(arg0_me9b2ad8ea97e6c24, arg1_me9b2ad8ea97e6c24, arg2_me9b2ad8ea97e6c24, arg3_me9b2ad8ea97e6c24);
   }

   protected SoundEvent getMilkingSound() {
      return this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_MILK : SoundEvents.GOAT_MILK;
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m1885c21cb578ca7f) {
      ProfilerFiller local2_1_m1885c21cb578ca7f = Profiler.get();
      local2_1_m1885c21cb578ca7f.push("goatBrain");
      this.getBrain().tick(arg0_m1885c21cb578ca7f, this);
      local2_1_m1885c21cb578ca7f.pop();
      local2_1_m1885c21cb578ca7f.push("goatActivityUpdate");
      GoatAi.updateActivity(this);
      local2_1_m1885c21cb578ca7f.pop();
      super.customServerAiStep(arg0_m1885c21cb578ca7f);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_maeb0e1009e5eeea5) {
      super.readAdditionalSaveData(arg0_maeb0e1009e5eeea5);
      this.setScreamingGoat(arg0_maeb0e1009e5eeea5.getBoolean("IsScreamingGoat"));
      this.entityData.set(DATA_HAS_LEFT_HORN, arg0_maeb0e1009e5eeea5.getBoolean("HasLeftHorn"));
      this.entityData.set(DATA_HAS_RIGHT_HORN, arg0_maeb0e1009e5eeea5.getBoolean("HasRightHorn"));
   }
}
