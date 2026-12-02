package net.minecraft.world.entity.monster.piglin;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class PiglinBrute extends AbstractPiglin {
   private static final int MAX_HEALTH = 50;
   private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.35F;
   private static final int ATTACK_DAMAGE = 7;
   private static final double TARGETING_RANGE = 12.0;
   protected static final ImmutableList<SensorType<? extends Sensor<? super PiglinBrute>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.NEAREST_ITEMS, SensorType.HURT_BY, SensorType.PIGLIN_BRUTE_SPECIFIC_SENSOR
   );
   protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.DOORS_TO_CLOSE,
      MemoryModuleType.NEAREST_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS,
      MemoryModuleType.NEARBY_ADULT_PIGLINS,
      MemoryModuleType.HURT_BY,
      MemoryModuleType.HURT_BY_ENTITY,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.ATTACK_TARGET,
      MemoryModuleType.ATTACK_COOLING_DOWN,
      MemoryModuleType.INTERACTION_TARGET,
      MemoryModuleType.PATH,
      MemoryModuleType.ANGRY_AT,
      MemoryModuleType.NEAREST_VISIBLE_NEMESIS,
      MemoryModuleType.HOME
   );

   @Override
   public PiglinArmPose getArmPose() {
      return this.isAggressive() && this.isHoldingMeleeWeapon() ? PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON : PiglinArmPose.DEFAULT;
   }

   public PiglinBrute(EntityType<? extends PiglinBrute> arg0_m4ea826dfd83d4768, Level arg1_m4ea826dfd83d4768) {
      super(arg0_m4ea826dfd83d4768, arg1_m4ea826dfd83d4768);
      this.xpReward = 20;
   }

   @Override
   public Brain<PiglinBrute> getBrain() {
      return (Brain<PiglinBrute>)super.getBrain();
   }

   @Override
   public boolean wantsToPickUp(ServerLevel arg0_ma3c8349444f6101c, ItemStack arg1_ma3c8349444f6101c) {
      return arg1_ma3c8349444f6101c.is(Items.GOLDEN_AXE) ? super.wantsToPickUp(arg0_ma3c8349444f6101c, arg1_ma3c8349444f6101c) : false;
   }

   @Override
   protected void playConvertedSound() {
      this.makeSound(SoundEvents.PIGLIN_BRUTE_CONVERTED_TO_ZOMBIFIED);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mfd903ce0989d4a8d, DamageSource arg1_mfd903ce0989d4a8d, float arg2_mfd903ce0989d4a8d) {
      boolean local4_1_mfd903ce0989d4a8d = super.hurtServer(arg0_mfd903ce0989d4a8d, arg1_mfd903ce0989d4a8d, arg2_mfd903ce0989d4a8d);
      if (local4_1_mfd903ce0989d4a8d && arg1_mfd903ce0989d4a8d.getEntity() instanceof LivingEntity local5_2_mfd903ce0989d4a8d) {
         PiglinBruteAi.wasHurtBy(arg0_mfd903ce0989d4a8d, this, local5_2_mfd903ce0989d4a8d);
      }

      return local4_1_mfd903ce0989d4a8d;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 50.0)
         .add(Attributes.MOVEMENT_SPEED, 0.35F)
         .add(Attributes.ATTACK_DAMAGE, 7.0)
         .add(Attributes.FOLLOW_RANGE, 12.0);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m846e1fcbfb13df04) {
      ProfilerFiller local2_1_m846e1fcbfb13df04 = Profiler.get();
      local2_1_m846e1fcbfb13df04.push("piglinBruteBrain");
      this.getBrain().tick(arg0_m846e1fcbfb13df04, this);
      local2_1_m846e1fcbfb13df04.pop();
      PiglinBruteAi.updateActivity(this);
      PiglinBruteAi.maybePlayActivitySound(this);
      super.customServerAiStep(arg0_m846e1fcbfb13df04);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mefd526a6fc710262) {
      return SoundEvents.PIGLIN_BRUTE_HURT;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.PIGLIN_BRUTE_AMBIENT;
   }

   protected void playAngrySound() {
      this.makeSound(SoundEvents.PIGLIN_BRUTE_ANGRY);
   }

   @Override
   protected Brain.Provider<PiglinBrute> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PIGLIN_BRUTE_DEATH;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m542d9b0dd585f998,
      DifficultyInstance arg1_m542d9b0dd585f998,
      EntitySpawnReason arg2_m542d9b0dd585f998,
      @Nullable SpawnGroupData arg3_m542d9b0dd585f998
   ) {
      PiglinBruteAi.initMemories(this);
      this.populateDefaultEquipmentSlots(arg0_m542d9b0dd585f998.getRandom(), arg1_m542d9b0dd585f998);
      return super.finalizeSpawn(arg0_m542d9b0dd585f998, arg1_m542d9b0dd585f998, arg2_m542d9b0dd585f998, arg3_m542d9b0dd585f998);
   }

   @Override
   public boolean canHunt() {
      return false;
   }

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_ma2a8587b60289300, DifficultyInstance arg1_ma2a8587b60289300) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_AXE));
   }

   @Override
   protected void playStepSound(BlockPos arg0_mf546815cb6cf530f, BlockState arg1_mf546815cb6cf530f) {
      this.playSound(SoundEvents.PIGLIN_BRUTE_STEP, 0.15F, 1.0F);
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_m20a307fb9afbbf7e) {
      return PiglinBruteAi.makeBrain(this, this.brainProvider().makeBrain(arg0_m20a307fb9afbbf7e));
   }
}
