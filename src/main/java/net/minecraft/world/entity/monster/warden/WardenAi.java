package net.minecraft.world.entity.monster.warden;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.GoToTargetLocation;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.warden.Digging;
import net.minecraft.world.entity.ai.behavior.warden.Emerging;
import net.minecraft.world.entity.ai.behavior.warden.ForceUnmount;
import net.minecraft.world.entity.ai.behavior.warden.Roar;
import net.minecraft.world.entity.ai.behavior.warden.SetRoarTarget;
import net.minecraft.world.entity.ai.behavior.warden.SetWardenLookTarget;
import net.minecraft.world.entity.ai.behavior.warden.Sniffing;
import net.minecraft.world.entity.ai.behavior.warden.SonicBoom;
import net.minecraft.world.entity.ai.behavior.warden.TryToSniff;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

public class WardenAi {
   private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.5F;
   private static final float SPEED_MULTIPLIER_WHEN_INVESTIGATING = 0.7F;
   private static final float SPEED_MULTIPLIER_WHEN_FIGHTING = 1.2F;
   private static final int MELEE_ATTACK_COOLDOWN = 18;
   private static final int DIGGING_DURATION = Mth.ceil(100.0F);
   public static final int EMERGE_DURATION = Mth.ceil(133.59999F);
   public static final int ROAR_DURATION = Mth.ceil(84.0F);
   private static final int SNIFFING_DURATION = Mth.ceil(83.2F);
   public static final int DIGGING_COOLDOWN = 1200;
   private static final int DISTURBANCE_LOCATION_EXPIRY_TIME = 100;
   private static final List<SensorType<? extends Sensor<? super Warden>>> SENSOR_TYPES = List.of(SensorType.NEAREST_PLAYERS, SensorType.WARDEN_ENTITY_SENSOR);
   private static final List<MemoryModuleType<?>> MEMORY_TYPES = List.of(
      MemoryModuleType.NEAREST_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_NEMESIS,
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.PATH,
      MemoryModuleType.ATTACK_TARGET,
      MemoryModuleType.ATTACK_COOLING_DOWN,
      MemoryModuleType.NEAREST_ATTACKABLE,
      MemoryModuleType.ROAR_TARGET,
      MemoryModuleType.DISTURBANCE_LOCATION,
      MemoryModuleType.RECENT_PROJECTILE,
      MemoryModuleType.IS_SNIFFING,
      MemoryModuleType.IS_EMERGING,
      MemoryModuleType.ROAR_SOUND_DELAY,
      MemoryModuleType.DIG_COOLDOWN,
      MemoryModuleType.ROAR_SOUND_COOLDOWN,
      MemoryModuleType.SNIFF_COOLDOWN,
      MemoryModuleType.TOUCH_COOLDOWN,
      MemoryModuleType.VIBRATION_COOLDOWN,
      MemoryModuleType.SONIC_BOOM_COOLDOWN,
      MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN,
      MemoryModuleType.SONIC_BOOM_SOUND_DELAY
   );
   private static final BehaviorControl<Warden> DIG_COOLDOWN_SETTER = BehaviorBuilder.create(
      arg0_m9b05d883bd788ca9 -> arg0_m9b05d883bd788ca9.group(arg0_m9b05d883bd788ca9.registered(MemoryModuleType.DIG_COOLDOWN))
         .apply(arg0_m9b05d883bd788ca9, arg1_m58273ccee1347693 -> (arg2_me682dd03ae4aae06, arg3_me682dd03ae4aae06, arg4_me682dd03ae4aae06) -> {
            if (arg0_m9b05d883bd788ca9.tryGet(arg1_m58273ccee1347693).isPresent()) {
               arg1_m58273ccee1347693.setWithExpiry(Unit.INSTANCE, 1200L);
            }

            return true;
         })
   );

   public static void setDisturbanceLocation(Warden arg0_md18a900596342425, BlockPos arg1_md18a900596342425) {
      if (arg0_md18a900596342425.level().getWorldBorder().isWithinBounds(arg1_md18a900596342425)
         && !arg0_md18a900596342425.getEntityAngryAt().isPresent()
         && !arg0_md18a900596342425.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).isPresent()) {
         setDigCooldown(arg0_md18a900596342425);
         arg0_md18a900596342425.getBrain().setMemoryWithExpiry(MemoryModuleType.SNIFF_COOLDOWN, Unit.INSTANCE, 100L);
         arg0_md18a900596342425.getBrain().setMemoryWithExpiry(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(arg1_md18a900596342425), 100L);
         arg0_md18a900596342425.getBrain().setMemoryWithExpiry(MemoryModuleType.DISTURBANCE_LOCATION, arg1_md18a900596342425, 100L);
         arg0_md18a900596342425.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      }
   }

   public static void updateActivity(Warden arg0_ma4ef6d5eef5803a1) {
      arg0_ma4ef6d5eef5803a1.getBrain()
         .setActiveActivityToFirstValid(
            ImmutableList.of(Activity.EMERGE, Activity.DIG, Activity.ROAR, Activity.FIGHT, Activity.INVESTIGATE, Activity.SNIFF, Activity.IDLE)
         );
   }

   private static void initCoreActivity(Brain<Warden> arg0_m85f524f784d96320) {
      arg0_m85f524f784d96320.addActivity(
         Activity.CORE, 0, ImmutableList.of(new Swim<>(0.8F), SetWardenLookTarget.create(), new LookAtTargetSink(45, 90), new MoveToTargetSink())
      );
   }

   private static void initEmergeActivity(Brain<Warden> arg0_mc109ada054b3b6ed) {
      arg0_mc109ada054b3b6ed.addActivityAndRemoveMemoryWhenStopped(
         Activity.EMERGE, 5, ImmutableList.of(new Emerging<>(EMERGE_DURATION)), MemoryModuleType.IS_EMERGING
      );
   }

   private static void initDiggingActivity(Brain<Warden> arg0_m352ab1950f907cd0) {
      arg0_m352ab1950f907cd0.addActivityWithConditions(
         Activity.DIG,
         ImmutableList.of(Pair.of(0, new ForceUnmount()), Pair.of(1, new Digging<>(DIGGING_DURATION))),
         ImmutableSet.of(Pair.of(MemoryModuleType.ROAR_TARGET, MemoryStatus.VALUE_ABSENT), Pair.of(MemoryModuleType.DIG_COOLDOWN, MemoryStatus.VALUE_ABSENT))
      );
   }

   private static void initRoarActivity(Brain<Warden> arg0_m294705b2a00cc296) {
      arg0_m294705b2a00cc296.addActivityAndRemoveMemoryWhenStopped(Activity.ROAR, 10, ImmutableList.of(new Roar()), MemoryModuleType.ROAR_TARGET);
   }

   private static void onTargetInvalid(ServerLevel arg0_mdf287de9d72aa0b4, Warden arg1_mdf287de9d72aa0b4, LivingEntity arg2_mdf287de9d72aa0b4) {
      if (!arg1_mdf287de9d72aa0b4.canTargetEntity(arg2_mdf287de9d72aa0b4)) {
         arg1_mdf287de9d72aa0b4.clearAnger(arg2_mdf287de9d72aa0b4);
      }

      setDigCooldown(arg1_mdf287de9d72aa0b4);
   }

   private static boolean isTarget(Warden arg0_m4774a8b58df185e4, LivingEntity arg1_m4774a8b58df185e4) {
      return arg0_m4774a8b58df185e4.getBrain()
         .getMemory(MemoryModuleType.ATTACK_TARGET)
         .filter(arg1_m21593c161163519d -> arg1_m21593c161163519d == arg1_m4774a8b58df185e4)
         .isPresent();
   }

   private static void initSniffingActivity(Brain<Warden> arg0_m3ba3fb656679d84c) {
      arg0_m3ba3fb656679d84c.addActivityAndRemoveMemoryWhenStopped(
         Activity.SNIFF, 5, ImmutableList.of(SetRoarTarget.create(Warden::getEntityAngryAt), new Sniffing<>(SNIFFING_DURATION)), MemoryModuleType.IS_SNIFFING
      );
   }

   private static void initInvestigateActivity(Brain<Warden> arg0_m1153e5295fe948e1) {
      arg0_m1153e5295fe948e1.addActivityAndRemoveMemoryWhenStopped(
         Activity.INVESTIGATE,
         5,
         ImmutableList.of(SetRoarTarget.create(Warden::getEntityAngryAt), GoToTargetLocation.create(MemoryModuleType.DISTURBANCE_LOCATION, 2, 0.7F)),
         MemoryModuleType.DISTURBANCE_LOCATION
      );
   }

   public static void setDigCooldown(LivingEntity arg0_ma8366bde3ad2e3f2) {
      if (arg0_ma8366bde3ad2e3f2.getBrain().hasMemoryValue(MemoryModuleType.DIG_COOLDOWN)) {
         arg0_ma8366bde3ad2e3f2.getBrain().setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 1200L);
      }
   }

   protected static Brain<?> makeBrain(Warden arg0_m216f340bc9a94aca, Dynamic<?> arg1_m216f340bc9a94aca) {
      Brain.Provider<Warden> local2_1_m216f340bc9a94aca = Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
      Brain<Warden> local3_2_m216f340bc9a94aca = local2_1_m216f340bc9a94aca.makeBrain(arg1_m216f340bc9a94aca);
      initCoreActivity(local3_2_m216f340bc9a94aca);
      initEmergeActivity(local3_2_m216f340bc9a94aca);
      initDiggingActivity(local3_2_m216f340bc9a94aca);
      initIdleActivity(local3_2_m216f340bc9a94aca);
      initRoarActivity(local3_2_m216f340bc9a94aca);
      initFightActivity(arg0_m216f340bc9a94aca, local3_2_m216f340bc9a94aca);
      initInvestigateActivity(local3_2_m216f340bc9a94aca);
      initSniffingActivity(local3_2_m216f340bc9a94aca);
      local3_2_m216f340bc9a94aca.setCoreActivities(ImmutableSet.of(Activity.CORE));
      local3_2_m216f340bc9a94aca.setDefaultActivity(Activity.IDLE);
      local3_2_m216f340bc9a94aca.useDefaultActivity();
      return local3_2_m216f340bc9a94aca;
   }

   private static void initFightActivity(Warden arg0_m847e6fad1aacef77, Brain<Warden> arg1_m847e6fad1aacef77) {
      arg1_m847e6fad1aacef77.addActivityAndRemoveMemoryWhenStopped(
         Activity.FIGHT,
         10,
         ImmutableList.of(
            DIG_COOLDOWN_SETTER,
            StopAttackingIfTargetInvalid.<Warden>create(
               (arg1_ma704f19dd6e9dc8b, arg2_ma704f19dd6e9dc8b) -> !arg0_m847e6fad1aacef77.getAngerLevel().isAngry()
                  || !arg0_m847e6fad1aacef77.canTargetEntity(arg2_ma704f19dd6e9dc8b),
               WardenAi::onTargetInvalid,
               false
            ),
            SetEntityLookTarget.create(
               arg1_m0a8acb9661fb58a8 -> isTarget(arg0_m847e6fad1aacef77, arg1_m0a8acb9661fb58a8),
               (float)arg0_m847e6fad1aacef77.getAttributeValue(Attributes.FOLLOW_RANGE)
            ),
            SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.2F),
            new SonicBoom(),
            MeleeAttack.create(18)
         ),
         MemoryModuleType.ATTACK_TARGET
      );
   }

   private static void initIdleActivity(Brain<Warden> arg0_mf18bd0b4e96ef81a) {
      arg0_mf18bd0b4e96ef81a.addActivity(
         Activity.IDLE,
         10,
         ImmutableList.of(
            SetRoarTarget.create(Warden::getEntityAngryAt),
            TryToSniff.create(),
            new RunOne<>(
               ImmutableMap.of(MemoryModuleType.IS_SNIFFING, MemoryStatus.VALUE_ABSENT),
               ImmutableList.of(Pair.of(RandomStroll.stroll(0.5F), 2), Pair.of(new DoNothing(30, 60), 1))
            )
         )
      );
   }
}
