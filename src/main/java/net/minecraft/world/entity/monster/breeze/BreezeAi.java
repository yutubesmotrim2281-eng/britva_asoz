package net.minecraft.world.entity.monster.breeze;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

public class BreezeAi {
   public static final float SPEED_MULTIPLIER_WHEN_SLIDING = 0.6F;
   public static final float JUMP_CIRCLE_INNER_RADIUS = 4.0F;
   public static final float JUMP_CIRCLE_MIDDLE_RADIUS = 8.0F;
   public static final float JUMP_CIRCLE_OUTER_RADIUS = 24.0F;
   static final List<SensorType<? extends Sensor<? super Breeze>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.NEAREST_PLAYERS, SensorType.BREEZE_ATTACK_ENTITY_SENSOR
   );
   static final List<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_ATTACKABLE,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.ATTACK_TARGET,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.BREEZE_JUMP_COOLDOWN,
      MemoryModuleType.BREEZE_JUMP_INHALING,
      MemoryModuleType.BREEZE_SHOOT,
      MemoryModuleType.BREEZE_SHOOT_CHARGING,
      MemoryModuleType.BREEZE_SHOOT_RECOVERING,
      MemoryModuleType.BREEZE_SHOOT_COOLDOWN,
      MemoryModuleType.BREEZE_JUMP_TARGET,
      MemoryModuleType.BREEZE_LEAVING_WATER,
      MemoryModuleType.HURT_BY,
      MemoryModuleType.HURT_BY_ENTITY,
      MemoryModuleType.PATH
   );
   private static final int TICKS_TO_REMEMBER_SEEN_TARGET = 100;

   private static void initIdleActivity(Brain<Breeze> var0) {
      var0.addActivity(
         Activity.IDLE,
         ImmutableList.of(
            Pair.of(0, StartAttacking.create((var0x, var1) -> var1.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE))),
            Pair.of(1, StartAttacking.create((var0x, var1) -> var1.getHurtBy())),
            Pair.of(2, new BreezeAi.SlideToTargetSink(20, 40)),
            Pair.of(3, new RunOne<>(ImmutableList.of(Pair.of(new DoNothing(20, 100), 1), Pair.of(RandomStroll.stroll(0.6F), 2))))
         )
      );
   }

   protected static Brain<?> makeBrain(Breeze var0, Brain<Breeze> var1) {
      initCoreActivity(var1);
      initIdleActivity(var1);
      initFightActivity(var0, var1);
      var1.setCoreActivities(Set.of(Activity.CORE));
      var1.setDefaultActivity(Activity.FIGHT);
      var1.useDefaultActivity();
      return var1;
   }

   static void updateActivity(Breeze var0) {
      var0.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
   }

   private static void initCoreActivity(Brain<Breeze> var0) {
      var0.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim<Breeze>(0.8F), new LookAtTargetSink(45, 90)));
   }

   private static void initFightActivity(Breeze var0, Brain<Breeze> var1) {
      var1.addActivityWithConditions(
         Activity.FIGHT,
         ImmutableList.of(
            Pair.of(0, StopAttackingIfTargetInvalid.create(Sensor.wasEntityAttackableLastNTicks(var0, 100).negate()::test)),
            Pair.of(1, new Shoot()),
            Pair.of(2, new LongJump()),
            Pair.of(3, new ShootWhenStuck()),
            Pair.of(4, new Slide())
         ),
         ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT))
      );
   }

   public static class SlideToTargetSink extends MoveToTargetSink {
      @Override
      protected void start(ServerLevel arg0_m9b5b2eba97901394, Mob arg1_m9b5b2eba97901394, long arg2_m9b5b2eba97901394) {
         super.start(arg0_m9b5b2eba97901394, arg1_m9b5b2eba97901394, arg2_m9b5b2eba97901394);
         arg1_m9b5b2eba97901394.playSound(SoundEvents.BREEZE_SLIDE);
         arg1_m9b5b2eba97901394.setPose(Pose.SLIDING);
      }

      @Override
      protected void stop(ServerLevel arg0_mc972ad08d26d3c50, Mob arg1_mc972ad08d26d3c50, long arg2_mc972ad08d26d3c50) {
         super.stop(arg0_mc972ad08d26d3c50, arg1_mc972ad08d26d3c50, arg2_mc972ad08d26d3c50);
         arg1_mc972ad08d26d3c50.setPose(Pose.STANDING);
         if (arg1_mc972ad08d26d3c50.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
            arg1_mc972ad08d26d3c50.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT, Unit.INSTANCE, 60L);
         }
      }

      @VisibleForTesting
      public SlideToTargetSink(int arg0_ma8a7a7e378f6655a, int arg1_ma8a7a7e378f6655a) {
         super(arg0_ma8a7a7e378f6655a, arg1_ma8a7a7e378f6655a);
      }
   }
}
