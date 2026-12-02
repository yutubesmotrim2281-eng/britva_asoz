package net.minecraft.world.entity.animal.armadillo;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.entity.ai.behavior.OneShot;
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

public class ArmadilloAi {
   private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0F;
   private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0F;
   private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25F;
   private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 1.25F;
   private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 1.0F;
   private static final double DEFAULT_CLOSE_ENOUGH_DIST = 2.0;
   private static final double BABY_CLOSE_ENOUGH_DIST = 1.0;
   private static final UniformInt ADULT_FOLLOW_RANGE = UniformInt.of(5, 16);
   private static final ImmutableList<SensorType<? extends Sensor<? super Armadillo>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.ARMADILLO_TEMPTATIONS, SensorType.NEAREST_ADULT, SensorType.ARMADILLO_SCARE_DETECTED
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
      MemoryModuleType.NEAREST_VISIBLE_ADULT,
      MemoryModuleType.DANGER_DETECTED_RECENTLY
   );
   private static final OneShot<Armadillo> ARMADILLO_ROLLING_OUT = BehaviorBuilder.create(
      arg0_m8195e37ae9d82a98 -> arg0_m8195e37ae9d82a98.group(arg0_m8195e37ae9d82a98.absent(MemoryModuleType.DANGER_DETECTED_RECENTLY))
         .apply(arg0_m8195e37ae9d82a98, arg0_m799e990fd0df8ab2 -> (arg0_md47927cd88ba08fc, arg1_md47927cd88ba08fc, arg2_md47927cd88ba08fc) -> {
            if (arg1_md47927cd88ba08fc.isScared()) {
               arg1_md47927cd88ba08fc.rollOut();
               return true;
            } else {
               return false;
            }
         })
   );

   public static Brain.Provider<Armadillo> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   private static void initCoreActivity(Brain<Armadillo> arg0_mdbc8caec19e03ace) {
      arg0_mdbc8caec19e03ace.addActivity(
         Activity.CORE,
         0,
         ImmutableList.of(
            new Swim<>(0.8F),
            new ArmadilloAi.ArmadilloPanic(2.0F),
            new LookAtTargetSink(45, 90),
            new MoveToTargetSink() {
               @Override
               protected boolean checkExtraStartConditions(ServerLevel var1, Mob var2) {
                  return var2 instanceof Armadillo var3 && var3.isScared() ? false : super.checkExtraStartConditions(var1, var2);
               }
            },
            new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
            new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS),
            ARMADILLO_ROLLING_OUT
         )
      );
   }

   private static void initScaredActivity(Brain<Armadillo> arg0_md692f8fc5fbfbe83) {
      arg0_md692f8fc5fbfbe83.addActivityWithConditions(
         Activity.PANIC,
         ImmutableList.of(Pair.of(0, new ArmadilloAi.ArmadilloBallUp())),
         Set.of(
            Pair.of(MemoryModuleType.DANGER_DETECTED_RECENTLY, MemoryStatus.VALUE_PRESENT), Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT)
         )
      );
   }

   public static void updateActivity(Armadillo arg0_mb0b294bde7a3a85d) {
      arg0_mb0b294bde7a3a85d.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.IDLE));
   }

   private static void initIdleActivity(Brain<Armadillo> arg0_m64fc3fe88d6a820b) {
      arg0_m64fc3fe88d6a820b.addActivity(
         Activity.IDLE,
         ImmutableList.of(
            Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0F, UniformInt.of(30, 60))),
            Pair.of(1, new AnimalMakeLove(EntityType.ARMADILLO, 1.0F, 1)),
            Pair.of(
               2,
               new RunOne<>(
                  ImmutableList.of(
                     Pair.of(new FollowTemptation(arg0_m10cc139e9bcaab73 -> 1.25F, arg0_m1cf1ccaaba0558b0 -> arg0_m1cf1ccaaba0558b0.isBaby() ? 1.0 : 2.0), 1),
                     Pair.of(BabyFollowAdult.create(ADULT_FOLLOW_RANGE, 1.25F), 1)
                  )
               )
            ),
            Pair.of(3, new RandomLookAround(UniformInt.of(150, 250), 30.0F, 0.0F, 0.0F)),
            Pair.of(
               4,
               new RunOne<>(
                  ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                  ImmutableList.of(
                     Pair.of(RandomStroll.stroll(1.0F), 1), Pair.of(SetWalkTargetFromLookTarget.create(1.0F, 3), 1), Pair.of(new DoNothing(30, 60), 1)
                  )
               )
            )
         )
      );
   }

   protected static Brain<?> makeBrain(Brain<Armadillo> arg0_m2257d85aa2cbf9ca) {
      initCoreActivity(arg0_m2257d85aa2cbf9ca);
      initIdleActivity(arg0_m2257d85aa2cbf9ca);
      initScaredActivity(arg0_m2257d85aa2cbf9ca);
      arg0_m2257d85aa2cbf9ca.setCoreActivities(Set.of(Activity.CORE));
      arg0_m2257d85aa2cbf9ca.setDefaultActivity(Activity.IDLE);
      arg0_m2257d85aa2cbf9ca.useDefaultActivity();
      return arg0_m2257d85aa2cbf9ca;
   }

   public static Predicate<ItemStack> getTemptations() {
      return arg0_mec11896cae9122fa -> arg0_mec11896cae9122fa.is(ItemTags.ARMADILLO_FOOD);
   }

   public static class ArmadilloBallUp extends Behavior<Armadillo> {
      static final int BALL_UP_STAY_IN_STATE = 5 * TimeUtil.SECONDS_PER_MINUTE * 20;
      static final int TICKS_DELAY_TO_DETERMINE_IF_DANGER_IS_STILL_AROUND = 5;
      static final int DANGER_DETECTED_RECENTLY_DANGER_THRESHOLD = 75;
      int nextPeekTimer = 0;
      boolean dangerWasAround;

      protected boolean canStillUse(ServerLevel arg0_mb65c7b28f0e7750f, Armadillo arg1_mb65c7b28f0e7750f, long arg2_mb65c7b28f0e7750f) {
         return arg1_mb65c7b28f0e7750f.getState().isThreatened();
      }

      protected void tick(ServerLevel arg0_mbf47a2cac7554d17, Armadillo arg1_mbf47a2cac7554d17, long arg2_mbf47a2cac7554d17) {
         super.tick(arg0_mbf47a2cac7554d17, arg1_mbf47a2cac7554d17, arg2_mbf47a2cac7554d17);
         if (this.nextPeekTimer > 0) {
            this.nextPeekTimer--;
         }

         if (arg1_mbf47a2cac7554d17.shouldSwitchToScaredState()) {
            arg1_mbf47a2cac7554d17.switchToState(Armadillo.ArmadilloState.SCARED);
            if (arg1_mbf47a2cac7554d17.onGround()) {
               arg1_mbf47a2cac7554d17.playSound(SoundEvents.ARMADILLO_LAND);
            }
         } else {
            Armadillo.ArmadilloState local5_3_mbf47a2cac7554d17 = arg1_mbf47a2cac7554d17.getState();
            long local6_4_mbf47a2cac7554d17 = arg1_mbf47a2cac7554d17.getBrain().getTimeUntilExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY);
            boolean local8_7_mbf47a2cac7554d17 = local6_4_mbf47a2cac7554d17 > 75L;
            if (local8_7_mbf47a2cac7554d17 != this.dangerWasAround) {
               this.nextPeekTimer = this.pickNextPeekTimer(arg1_mbf47a2cac7554d17);
            }

            this.dangerWasAround = local8_7_mbf47a2cac7554d17;
            if (local5_3_mbf47a2cac7554d17 == Armadillo.ArmadilloState.SCARED) {
               if (this.nextPeekTimer == 0 && arg1_mbf47a2cac7554d17.onGround() && local8_7_mbf47a2cac7554d17) {
                  arg0_mbf47a2cac7554d17.broadcastEntityEvent(arg1_mbf47a2cac7554d17, (byte)64);
                  this.nextPeekTimer = this.pickNextPeekTimer(arg1_mbf47a2cac7554d17);
               }

               if (local6_4_mbf47a2cac7554d17 < Armadillo.ArmadilloState.UNROLLING.animationDuration()) {
                  arg1_mbf47a2cac7554d17.playSound(SoundEvents.ARMADILLO_UNROLL_START);
                  arg1_mbf47a2cac7554d17.switchToState(Armadillo.ArmadilloState.UNROLLING);
               }
            } else if (local5_3_mbf47a2cac7554d17 == Armadillo.ArmadilloState.UNROLLING
               && local6_4_mbf47a2cac7554d17 > Armadillo.ArmadilloState.UNROLLING.animationDuration()) {
               arg1_mbf47a2cac7554d17.switchToState(Armadillo.ArmadilloState.SCARED);
            }
         }
      }

      protected void start(ServerLevel arg0_m6c05a0a5768f9368, Armadillo arg1_m6c05a0a5768f9368, long arg2_m6c05a0a5768f9368) {
         arg1_m6c05a0a5768f9368.rollUp();
      }

      protected void stop(ServerLevel arg0_m3a5c1ee0176bcac1, Armadillo arg1_m3a5c1ee0176bcac1, long arg2_m3a5c1ee0176bcac1) {
         if (!arg1_m3a5c1ee0176bcac1.canStayRolledUp()) {
            arg1_m3a5c1ee0176bcac1.rollOut();
         }
      }

      public ArmadilloBallUp() {
         super(Map.of(), BALL_UP_STAY_IN_STATE);
      }

      protected boolean checkExtraStartConditions(ServerLevel arg0_m59c738be421400aa, Armadillo arg1_m59c738be421400aa) {
         return arg1_m59c738be421400aa.onGround();
      }

      private int pickNextPeekTimer(Armadillo arg0_mac7ea16bb40e56b4) {
         return Armadillo.ArmadilloState.SCARED.animationDuration() + arg0_mac7ea16bb40e56b4.getRandom().nextIntBetweenInclusive(100, 400);
      }
   }

   public static class ArmadilloPanic extends AnimalPanic<Armadillo> {
      protected void start(ServerLevel arg0_m9770fdf339a7d839, Armadillo arg1_m9770fdf339a7d839, long arg2_m9770fdf339a7d839) {
         arg1_m9770fdf339a7d839.rollOut();
         super.start(arg0_m9770fdf339a7d839, arg1_m9770fdf339a7d839, arg2_m9770fdf339a7d839);
      }

      public ArmadilloPanic(float arg0_mac1694b3d5e9649d) {
         super(arg0_mac1694b3d5e9649d, arg0_m58586e67cec47998 -> DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES);
      }
   }
}
