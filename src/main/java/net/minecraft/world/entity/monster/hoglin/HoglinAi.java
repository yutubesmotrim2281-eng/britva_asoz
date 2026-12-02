package net.minecraft.world.entity.monster.hoglin;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.BecomePassiveIfMemoryPresent;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.schedule.Activity;

public class HoglinAi {
   public static final int REPELLENT_DETECTION_RANGE_HORIZONTAL = 8;
   public static final int REPELLENT_DETECTION_RANGE_VERTICAL = 4;
   private static final UniformInt RETREAT_DURATION = TimeUtil.rangeOfSeconds(5, 20);
   private static final int ATTACK_DURATION = 200;
   private static final int DESIRED_DISTANCE_FROM_PIGLIN_WHEN_IDLING = 8;
   private static final int DESIRED_DISTANCE_FROM_PIGLIN_WHEN_RETREATING = 15;
   private static final int ATTACK_INTERVAL = 40;
   private static final int BABY_ATTACK_INTERVAL = 15;
   private static final int REPELLENT_PACIFY_TIME = 200;
   private static final UniformInt ADULT_FOLLOW_RANGE = UniformInt.of(5, 16);
   private static final float SPEED_MULTIPLIER_WHEN_AVOIDING_REPELLENT = 1.0F;
   private static final float SPEED_MULTIPLIER_WHEN_RETREATING = 1.3F;
   private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 0.6F;
   private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.4F;
   private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 0.6F;

   private static void setAttackTarget(Hoglin arg0_m32e84a9805385b53, LivingEntity arg1_m32e84a9805385b53) {
      Brain<Hoglin> local2_1_m32e84a9805385b53 = arg0_m32e84a9805385b53.getBrain();
      local2_1_m32e84a9805385b53.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
      local2_1_m32e84a9805385b53.eraseMemory(MemoryModuleType.BREED_TARGET);
      local2_1_m32e84a9805385b53.setMemoryWithExpiry(MemoryModuleType.ATTACK_TARGET, arg1_m32e84a9805385b53, 200L);
   }

   private static RunOne<Hoglin> createIdleMovementBehaviors() {
      return new RunOne<>(
         ImmutableList.of(Pair.of(RandomStroll.stroll(0.4F), 2), Pair.of(SetWalkTargetFromLookTarget.create(0.4F, 3), 2), Pair.of(new DoNothing(30, 60), 1))
      );
   }

   private static boolean isNearRepellent(Hoglin arg0_md14356de75a3eb68) {
      return arg0_md14356de75a3eb68.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_REPELLENT);
   }

   private static Optional<? extends LivingEntity> findNearestValidAttackTarget(ServerLevel arg0_m56bab16bd7af8831, Hoglin arg1_m56bab16bd7af8831) {
      return !isPacified(arg1_m56bab16bd7af8831) && !isBreeding(arg1_m56bab16bd7af8831)
         ? arg1_m56bab16bd7af8831.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER)
         : Optional.empty();
   }

   private static void initRetreatActivity(Brain<Hoglin> arg0_ma0b2883a8fdc57b2) {
      arg0_ma0b2883a8fdc57b2.addActivityAndRemoveMemoryWhenStopped(
         Activity.AVOID,
         10,
         ImmutableList.of(
            SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, 1.3F, 15, false),
            createIdleMovementBehaviors(),
            SetEntityLookTargetSometimes.create(8.0F, UniformInt.of(30, 60)),
            EraseMemoryIf.<Hoglin>create(HoglinAi::wantsToStopFleeing, MemoryModuleType.AVOID_TARGET)
         ),
         MemoryModuleType.AVOID_TARGET
      );
   }

   private static void initIdleActivity(Brain<Hoglin> arg0_m464f4381638ba8dc) {
      arg0_m464f4381638ba8dc.addActivity(
         Activity.IDLE,
         10,
         ImmutableList.of(
            BecomePassiveIfMemoryPresent.create(MemoryModuleType.NEAREST_REPELLENT, 200),
            new AnimalMakeLove(EntityType.HOGLIN, 0.6F, 2),
            SetWalkTargetAwayFrom.pos(MemoryModuleType.NEAREST_REPELLENT, 1.0F, 8, true),
            StartAttacking.create(HoglinAi::findNearestValidAttackTarget),
            BehaviorBuilder.triggerIf(Hoglin::isAdult, SetWalkTargetAwayFrom.entity(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN, 0.4F, 8, false)),
            SetEntityLookTargetSometimes.create(8.0F, UniformInt.of(30, 60)),
            BabyFollowAdult.create(ADULT_FOLLOW_RANGE, 0.6F),
            createIdleMovementBehaviors()
         )
      );
   }

   protected static void onHitTarget(Hoglin arg0_md018392758ab9952, LivingEntity arg1_md018392758ab9952) {
      if (!arg0_md018392758ab9952.isBaby()) {
         if (arg1_md018392758ab9952.getType() == EntityType.PIGLIN && piglinsOutnumberHoglins(arg0_md018392758ab9952)) {
            setAvoidTarget(arg0_md018392758ab9952, arg1_md018392758ab9952);
            broadcastRetreat(arg0_md018392758ab9952, arg1_md018392758ab9952);
         } else {
            broadcastAttackTarget(arg0_md018392758ab9952, arg1_md018392758ab9952);
         }
      }
   }

   private static boolean piglinsOutnumberHoglins(Hoglin arg0_m05e31683264d9234) {
      if (arg0_m05e31683264d9234.isBaby()) {
         return false;
      }

      int local1_2_m05e31683264d9234 = arg0_m05e31683264d9234.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT).orElse(0);
      int local2_3_m05e31683264d9234 = arg0_m05e31683264d9234.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT).orElse(0) + 1;
      return local1_2_m05e31683264d9234 > local2_3_m05e31683264d9234;
   }

   static boolean isPosNearNearestRepellent(Hoglin arg0_m20e1981a7a398daf, BlockPos arg1_m20e1981a7a398daf) {
      Optional<BlockPos> local2_1_m20e1981a7a398daf = arg0_m20e1981a7a398daf.getBrain().getMemory(MemoryModuleType.NEAREST_REPELLENT);
      return local2_1_m20e1981a7a398daf.isPresent() && local2_1_m20e1981a7a398daf.get().closerThan(arg1_m20e1981a7a398daf, 8.0);
   }

   private static void broadcastRetreat(Hoglin arg0_m0e213c14952af6a3, LivingEntity arg1_m0e213c14952af6a3) {
      getVisibleAdultHoglins(arg0_m0e213c14952af6a3)
         .forEach(arg1_md3f18aeec1e2d95e -> retreatFromNearestTarget(arg1_md3f18aeec1e2d95e, arg1_m0e213c14952af6a3));
   }

   private static void setAvoidTarget(Hoglin arg0_me34a7b1776ced9b3, LivingEntity arg1_me34a7b1776ced9b3) {
      arg0_me34a7b1776ced9b3.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
      arg0_me34a7b1776ced9b3.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      arg0_me34a7b1776ced9b3.getBrain()
         .setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, arg1_me34a7b1776ced9b3, RETREAT_DURATION.sample(arg0_me34a7b1776ced9b3.level().random));
   }

   private static void retreatFromNearestTarget(Hoglin arg0_m82fd54c8b3474791, LivingEntity arg1_m82fd54c8b3474791) {
      Brain<Hoglin> local2_1_m82fd54c8b3474791 = arg0_m82fd54c8b3474791.getBrain();
      LivingEntity local3_2_m82fd54c8b3474791 = BehaviorUtils.getNearestTarget(
         arg0_m82fd54c8b3474791, local2_1_m82fd54c8b3474791.getMemory(MemoryModuleType.AVOID_TARGET), arg1_m82fd54c8b3474791
      );
      local3_2_m82fd54c8b3474791 = BehaviorUtils.getNearestTarget(
         arg0_m82fd54c8b3474791, local2_1_m82fd54c8b3474791.getMemory(MemoryModuleType.ATTACK_TARGET), local3_2_m82fd54c8b3474791
      );
      setAvoidTarget(arg0_m82fd54c8b3474791, local3_2_m82fd54c8b3474791);
   }

   protected static void updateActivity(Hoglin arg0_ma80695218646f35f) {
      Brain<Hoglin> local1_1_ma80695218646f35f = arg0_ma80695218646f35f.getBrain();
      Activity local2_2_ma80695218646f35f = local1_1_ma80695218646f35f.getActiveNonCoreActivity().orElse(null);
      local1_1_ma80695218646f35f.setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.AVOID, Activity.IDLE));
      Activity local3_3_ma80695218646f35f = local1_1_ma80695218646f35f.getActiveNonCoreActivity().orElse(null);
      if (local2_2_ma80695218646f35f != local3_3_ma80695218646f35f) {
         getSoundForCurrentActivity(arg0_ma80695218646f35f).ifPresent(arg0_ma80695218646f35f::makeSound);
      }

      arg0_ma80695218646f35f.setAggressive(local1_1_ma80695218646f35f.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
   }

   private static List<Hoglin> getVisibleAdultHoglins(Hoglin arg0_mc020d84e8a5fda2a) {
      return arg0_mc020d84e8a5fda2a.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS).orElse(ImmutableList.of());
   }

   private static void initCoreActivity(Brain<Hoglin> arg0_mea2b786406ee61ce) {
      arg0_mea2b786406ee61ce.addActivity(Activity.CORE, 0, ImmutableList.of(new LookAtTargetSink(45, 90), new MoveToTargetSink()));
   }

   private static boolean isBreeding(Hoglin arg0_m79497b1fd3379a70) {
      return arg0_m79497b1fd3379a70.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET);
   }

   private static SoundEvent getSoundForActivity(Hoglin arg0_m35d4b07af9499705, Activity arg1_m35d4b07af9499705) {
      if (arg1_m35d4b07af9499705 == Activity.AVOID || arg0_m35d4b07af9499705.isConverting()) {
         return SoundEvents.HOGLIN_RETREAT;
      } else if (arg1_m35d4b07af9499705 == Activity.FIGHT) {
         return SoundEvents.HOGLIN_ANGRY;
      } else {
         return isNearRepellent(arg0_m35d4b07af9499705) ? SoundEvents.HOGLIN_RETREAT : SoundEvents.HOGLIN_AMBIENT;
      }
   }

   private static void setAttackTargetIfCloserThanCurrent(Hoglin arg0_m248e32b55c5646a0, LivingEntity arg1_m248e32b55c5646a0) {
      if (!isPacified(arg0_m248e32b55c5646a0)) {
         Optional<LivingEntity> local2_1_m248e32b55c5646a0 = arg0_m248e32b55c5646a0.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
         LivingEntity local3_2_m248e32b55c5646a0 = BehaviorUtils.getNearestTarget(arg0_m248e32b55c5646a0, local2_1_m248e32b55c5646a0, arg1_m248e32b55c5646a0);
         setAttackTarget(arg0_m248e32b55c5646a0, local3_2_m248e32b55c5646a0);
      }
   }

   private static void maybeRetaliate(ServerLevel arg0_m44f142d5d78cb571, Hoglin arg1_m44f142d5d78cb571, LivingEntity arg2_m44f142d5d78cb571) {
      if ((!arg1_m44f142d5d78cb571.getBrain().isActive(Activity.AVOID) || arg2_m44f142d5d78cb571.getType() != EntityType.PIGLIN)
         && arg2_m44f142d5d78cb571.getType() != EntityType.HOGLIN
         && !BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(arg1_m44f142d5d78cb571, arg2_m44f142d5d78cb571, 4.0)
         && Sensor.isEntityAttackable(arg0_m44f142d5d78cb571, arg1_m44f142d5d78cb571, arg2_m44f142d5d78cb571)) {
         setAttackTarget(arg1_m44f142d5d78cb571, arg2_m44f142d5d78cb571);
         broadcastAttackTarget(arg1_m44f142d5d78cb571, arg2_m44f142d5d78cb571);
      }
   }

   protected static Brain<?> makeBrain(Brain<Hoglin> arg0_mdd8516fa3d2d5f28) {
      initCoreActivity(arg0_mdd8516fa3d2d5f28);
      initIdleActivity(arg0_mdd8516fa3d2d5f28);
      initFightActivity(arg0_mdd8516fa3d2d5f28);
      initRetreatActivity(arg0_mdd8516fa3d2d5f28);
      arg0_mdd8516fa3d2d5f28.setCoreActivities(ImmutableSet.of(Activity.CORE));
      arg0_mdd8516fa3d2d5f28.setDefaultActivity(Activity.IDLE);
      arg0_mdd8516fa3d2d5f28.useDefaultActivity();
      return arg0_mdd8516fa3d2d5f28;
   }

   public static Optional<SoundEvent> getSoundForCurrentActivity(Hoglin arg0_m87923c016bcdaf0c) {
      return arg0_m87923c016bcdaf0c.getBrain()
         .getActiveNonCoreActivity()
         .map(arg1_m0ebb46552de38efb -> getSoundForActivity(arg0_m87923c016bcdaf0c, arg1_m0ebb46552de38efb));
   }

   private static void broadcastAttackTarget(Hoglin arg0_m1de2de68fa937c91, LivingEntity arg1_m1de2de68fa937c91) {
      getVisibleAdultHoglins(arg0_m1de2de68fa937c91)
         .forEach(arg1_ma59c070d4417e6c7 -> setAttackTargetIfCloserThanCurrent(arg1_ma59c070d4417e6c7, arg1_m1de2de68fa937c91));
   }

   private static void initFightActivity(Brain<Hoglin> arg0_m83860cccd1b6c606) {
      arg0_m83860cccd1b6c606.addActivityAndRemoveMemoryWhenStopped(
         Activity.FIGHT,
         10,
         ImmutableList.of(
            BecomePassiveIfMemoryPresent.create(MemoryModuleType.NEAREST_REPELLENT, 200),
            new AnimalMakeLove(EntityType.HOGLIN, 0.6F, 2),
            SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0F),
            BehaviorBuilder.triggerIf(Hoglin::isAdult, MeleeAttack.create(40)),
            BehaviorBuilder.triggerIf(AgeableMob::isBaby, MeleeAttack.create(15)),
            StopAttackingIfTargetInvalid.create(),
            EraseMemoryIf.create(HoglinAi::isBreeding, MemoryModuleType.ATTACK_TARGET)
         ),
         MemoryModuleType.ATTACK_TARGET
      );
   }

   protected static boolean isPacified(Hoglin arg0_m4de6a32937a2cd5e) {
      return arg0_m4de6a32937a2cd5e.getBrain().hasMemoryValue(MemoryModuleType.PACIFIED);
   }

   private static boolean wantsToStopFleeing(Hoglin arg0_mf8ddf3671ec590e2) {
      return arg0_mf8ddf3671ec590e2.isAdult() && !piglinsOutnumberHoglins(arg0_mf8ddf3671ec590e2);
   }

   protected static void wasHurtBy(ServerLevel arg0_m0f339bc5a96c5f50, Hoglin arg1_m0f339bc5a96c5f50, LivingEntity arg2_m0f339bc5a96c5f50) {
      Brain<Hoglin> local3_1_m0f339bc5a96c5f50 = arg1_m0f339bc5a96c5f50.getBrain();
      local3_1_m0f339bc5a96c5f50.eraseMemory(MemoryModuleType.PACIFIED);
      local3_1_m0f339bc5a96c5f50.eraseMemory(MemoryModuleType.BREED_TARGET);
      if (arg1_m0f339bc5a96c5f50.isBaby()) {
         retreatFromNearestTarget(arg1_m0f339bc5a96c5f50, arg2_m0f339bc5a96c5f50);
      } else {
         maybeRetaliate(arg0_m0f339bc5a96c5f50, arg1_m0f339bc5a96c5f50, arg2_m0f339bc5a96c5f50);
      }
   }
}
