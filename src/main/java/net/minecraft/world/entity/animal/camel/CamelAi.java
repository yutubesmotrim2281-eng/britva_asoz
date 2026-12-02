package net.minecraft.world.entity.animal.camel;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomLookAround;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;

public class CamelAi {
   private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 4.0F;
   private static final float SPEED_MULTIPLIER_WHEN_IDLING = 2.0F;
   private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 2.5F;
   private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 2.5F;
   private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 1.0F;
   private static final UniformInt ADULT_FOLLOW_RANGE = UniformInt.of(5, 16);
   private static final ImmutableList<SensorType<? extends Sensor<? super Camel>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.CAMEL_TEMPTATIONS, SensorType.NEAREST_ADULT
   );
   private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.IS_PANICKING,
      MemoryModuleType.HURT_BY,
      MemoryModuleType.HURT_BY_ENTITY,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.PATH,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.TEMPTING_PLAYER,
      MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
      MemoryModuleType.GAZE_COOLDOWN_TICKS,
      MemoryModuleType.IS_TEMPTED,
      MemoryModuleType.BREED_TARGET,
      MemoryModuleType.NEAREST_VISIBLE_ADULT
   );

   public static Brain.Provider<Camel> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   private static void initCoreActivity(Brain<Camel> var0) {
      var0.addActivity(
         Activity.CORE,
         0,
         ImmutableList.of(
            new Swim<Camel>(0.8F),
            new CamelAi.CamelPanic(4.0F),
            new LookAtTargetSink(45, 90),
            new MoveToTargetSink(),
            new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
            new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
         )
      );
   }

   public static Predicate<ItemStack> getTemptations() {
      return var0 -> var0.is(ItemTags.CAMEL_FOOD);
   }

   public static void updateActivity(Camel var0) {
      var0.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE));
   }

   protected static void initMemories(Camel var0, RandomSource var1) {
   }

   protected static Brain<?> makeBrain(Brain<Camel> var0) {
      initCoreActivity(var0);
      initIdleActivity(var0);
      var0.setCoreActivities(ImmutableSet.of(Activity.CORE));
      var0.setDefaultActivity(Activity.IDLE);
      var0.useDefaultActivity();
      return var0;
   }

   private static void initIdleActivity(Brain<Camel> var0) {
      var0.addActivity(
         Activity.IDLE,
         ImmutableList.of(
            Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0F, UniformInt.of(30, 60))),
            Pair.of(1, new AnimalMakeLove(EntityType.CAMEL)),
            Pair.of(
               2,
               new RunOne<>(
                  ImmutableList.of(
                     Pair.of(new FollowTemptation(var0x -> 2.5F, var0x -> var0x.isBaby() ? 2.5 : 3.5), 1),
                     Pair.of(BehaviorBuilder.triggerIf(Predicate.not(Camel::refuseToMove), BabyFollowAdult.create(ADULT_FOLLOW_RANGE, 2.5F)), 1)
                  )
               )
            ),
            Pair.of(3, new RandomLookAround(UniformInt.of(150, 250), 30.0F, 0.0F, 0.0F)),
            Pair.of(
               4,
               new RunOne<>(
                  ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                  ImmutableList.of(
                     Pair.of(BehaviorBuilder.triggerIf(Predicate.not(Camel::refuseToMove), RandomStroll.stroll(2.0F)), 1),
                     Pair.of(BehaviorBuilder.triggerIf(Predicate.not(Camel::refuseToMove), SetWalkTargetFromLookTarget.create(2.0F, 3)), 1),
                     Pair.of(new CamelAi.RandomSitting(20), 1),
                     Pair.of(new DoNothing(30, 60), 1)
                  )
               )
            )
         )
      );
   }

   public static class CamelPanic extends AnimalPanic<Camel> {
      protected void start(ServerLevel arg0_me835145f69317caf, Camel arg1_me835145f69317caf, long arg2_me835145f69317caf) {
         arg1_me835145f69317caf.standUpInstantly();
         super.start(arg0_me835145f69317caf, arg1_me835145f69317caf, arg2_me835145f69317caf);
      }

      public CamelPanic(float arg0_m9586cccf510e2148) {
         super(arg0_m9586cccf510e2148);
      }
   }

   public static class RandomSitting extends Behavior<Camel> {
      private final int minimalPoseTicks;

      protected void start(ServerLevel arg0_m69732949ab5fcd24, Camel arg1_m69732949ab5fcd24, long arg2_m69732949ab5fcd24) {
         if (arg1_m69732949ab5fcd24.isCamelSitting()) {
            arg1_m69732949ab5fcd24.standUp();
         } else if (!arg1_m69732949ab5fcd24.isPanicking()) {
            arg1_m69732949ab5fcd24.sitDown();
         }
      }

      protected boolean checkExtraStartConditions(ServerLevel arg0_m0efe22b6c6c73281, Camel arg1_m0efe22b6c6c73281) {
         return !arg1_m0efe22b6c6c73281.isInWater()
            && arg1_m0efe22b6c6c73281.getPoseTime() >= this.minimalPoseTicks
            && !arg1_m0efe22b6c6c73281.isLeashed()
            && arg1_m0efe22b6c6c73281.onGround()
            && !arg1_m0efe22b6c6c73281.hasControllingPassenger()
            && arg1_m0efe22b6c6c73281.canCamelChangePose();
      }

      public RandomSitting(int arg0_m12faea2d869a5b27) {
         super(ImmutableMap.of());
         this.minimalPoseTicks = arg0_m12faea2d869a5b27 * 20;
      }
   }
}
