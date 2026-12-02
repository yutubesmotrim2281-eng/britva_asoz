package net.minecraft.world.entity.animal.sniffer;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

public class SnifferAi {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_LOOK_DISTANCE = 6;
   static final List<SensorType<? extends Sensor<? super Sniffer>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.NEAREST_PLAYERS, SensorType.SNIFFER_TEMPTATIONS
   );
   static final List<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.PATH,
      MemoryModuleType.IS_PANICKING,
      MemoryModuleType.SNIFFER_SNIFFING_TARGET,
      MemoryModuleType.SNIFFER_DIGGING,
      MemoryModuleType.SNIFFER_HAPPY,
      MemoryModuleType.SNIFF_COOLDOWN,
      MemoryModuleType.SNIFFER_EXPLORED_POSITIONS,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.BREED_TARGET,
      MemoryModuleType.TEMPTING_PLAYER,
      MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
      MemoryModuleType.IS_TEMPTED
   );
   private static final int SNIFFING_COOLDOWN_TICKS = 9600;
   private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0F;
   private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0F;
   private static final float SPEED_MULTIPLIER_WHEN_SNIFFING = 1.25F;
   private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25F;

   protected static Brain<?> makeBrain(Brain<Sniffer> var0) {
      initCoreActivity(var0);
      initIdleActivity(var0);
      initSniffingActivity(var0);
      initDigActivity(var0);
      var0.setCoreActivities(Set.of(Activity.CORE));
      var0.setDefaultActivity(Activity.IDLE);
      var0.useDefaultActivity();
      return var0;
   }

   private static void initCoreActivity(Brain<Sniffer> var0) {
      var0.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim<Sniffer>(0.8F), new AnimalPanic<Sniffer>(2.0F) {
         protected void start(ServerLevel arg0_m5ca838042e2b7c58, Sniffer arg1_m5ca838042e2b7c58, long arg2_m5ca838042e2b7c58) {
            SnifferAi.resetSniffing(arg1_m5ca838042e2b7c58);
            super.start(arg0_m5ca838042e2b7c58, arg1_m5ca838042e2b7c58, arg2_m5ca838042e2b7c58);
         }
      }, new MoveToTargetSink(500, 700), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)));
   }

   private static void initSniffingActivity(Brain<Sniffer> var0) {
      var0.addActivityWithConditions(
         Activity.SNIFF,
         ImmutableList.of(Pair.of(0, new SnifferAi.Searching())),
         Set.of(
            Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT),
            Pair.of(MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_PRESENT),
            Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_PRESENT)
         )
      );
   }

   private static void initDigActivity(Brain<Sniffer> var0) {
      var0.addActivityWithConditions(
         Activity.DIG,
         ImmutableList.of(Pair.of(0, new SnifferAi.Digging(160, 180)), Pair.of(0, new SnifferAi.FinishedDigging(40))),
         Set.of(
            Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT),
            Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
            Pair.of(MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_PRESENT)
         )
      );
   }

   static void updateActivity(Sniffer var0) {
      var0.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.DIG, Activity.SNIFF, Activity.IDLE));
   }

   private static void initIdleActivity(Brain<Sniffer> var0) {
      var0.addActivityWithConditions(
         Activity.IDLE,
         ImmutableList.of(
            Pair.of(0, new AnimalMakeLove(EntityType.SNIFFER) {
               @Override
               protected void start(ServerLevel arg0_m4306e4925c2b40a0, Animal arg1_m4306e4925c2b40a0, long arg2_m4306e4925c2b40a0) {
                  SnifferAi.resetSniffing((Sniffer)arg1_m4306e4925c2b40a0);
                  super.start(arg0_m4306e4925c2b40a0, arg1_m4306e4925c2b40a0, arg2_m4306e4925c2b40a0);
               }
            }),
            Pair.of(1, new FollowTemptation(var0x -> 1.25F, var0x -> var0x.isBaby() ? 2.5 : 3.5) {
               @Override
               protected void start(ServerLevel arg0_md208502a9a2e2437, PathfinderMob arg1_md208502a9a2e2437, long arg2_md208502a9a2e2437) {
                  SnifferAi.resetSniffing((Sniffer)arg1_md208502a9a2e2437);
                  super.start(arg0_md208502a9a2e2437, arg1_md208502a9a2e2437, arg2_md208502a9a2e2437);
               }
            }),
            Pair.of(2, new LookAtTargetSink(45, 90)),
            Pair.of(3, new SnifferAi.FeelingHappy(40, 100)),
            Pair.of(
               4,
               new RunOne(
                  ImmutableList.of(
                     Pair.of(SetWalkTargetFromLookTarget.create(1.0F, 3), 2),
                     Pair.of(new SnifferAi.Scenting(40, 80), 1),
                     Pair.of(new SnifferAi.Sniffing(40, 80), 1),
                     Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 6.0F), 1),
                     Pair.of(RandomStroll.stroll(1.0F), 1),
                     Pair.of(new DoNothing(5, 20), 2)
                  )
               )
            )
         ),
         Set.of(Pair.of(MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_ABSENT))
      );
   }

   static Sniffer resetSniffing(Sniffer var0) {
      var0.getBrain().eraseMemory(MemoryModuleType.SNIFFER_DIGGING);
      var0.getBrain().eraseMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
      return var0.transitionTo(Sniffer.State.IDLING);
   }

   public static Predicate<ItemStack> getTemptations() {
      return var0 -> var0.is(ItemTags.SNIFFER_FOOD);
   }

   static class Digging extends Behavior<Sniffer> {
      protected void stop(ServerLevel arg0_mfd0b10b8802754cf, Sniffer arg1_mfd0b10b8802754cf, long arg2_mfd0b10b8802754cf) {
         boolean local5_1_mfd0b10b8802754cf = this.timedOut(arg2_mfd0b10b8802754cf);
         if (local5_1_mfd0b10b8802754cf) {
            arg1_mfd0b10b8802754cf.getBrain().setMemoryWithExpiry(MemoryModuleType.SNIFF_COOLDOWN, Unit.INSTANCE, 9600L);
         } else {
            SnifferAi.resetSniffing(arg1_mfd0b10b8802754cf);
         }
      }

      protected void start(ServerLevel arg0_mbf47286e07e2856a, Sniffer arg1_mbf47286e07e2856a, long arg2_mbf47286e07e2856a) {
         arg1_mbf47286e07e2856a.transitionTo(Sniffer.State.DIGGING);
      }

      Digging(int arg0_mc1b4bbe3cdd80713, int arg1_mc1b4bbe3cdd80713) {
         super(
            Map.of(
               MemoryModuleType.IS_PANICKING,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.WALK_TARGET,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.SNIFFER_DIGGING,
               MemoryStatus.VALUE_PRESENT,
               MemoryModuleType.SNIFF_COOLDOWN,
               MemoryStatus.VALUE_ABSENT
            ),
            arg0_mc1b4bbe3cdd80713,
            arg1_mc1b4bbe3cdd80713
         );
      }

      protected boolean canStillUse(ServerLevel arg0_mff6fbddbd5c0645f, Sniffer arg1_mff6fbddbd5c0645f, long arg2_mff6fbddbd5c0645f) {
         return arg1_mff6fbddbd5c0645f.getBrain().getMemory(MemoryModuleType.SNIFFER_DIGGING).isPresent()
            && arg1_mff6fbddbd5c0645f.canDig()
            && !arg1_mff6fbddbd5c0645f.isInLove();
      }

      protected boolean checkExtraStartConditions(ServerLevel arg0_mb67506fab349bcb0, Sniffer arg1_mb67506fab349bcb0) {
         return arg1_mb67506fab349bcb0.canSniff();
      }
   }

   static class FeelingHappy extends Behavior<Sniffer> {
      protected boolean canStillUse(ServerLevel arg0_maf9f0d85a2b4c6fe, Sniffer arg1_maf9f0d85a2b4c6fe, long arg2_maf9f0d85a2b4c6fe) {
         return true;
      }

      FeelingHappy(int arg0_md411ca71e073e1e5, int arg1_md411ca71e073e1e5) {
         super(Map.of(MemoryModuleType.SNIFFER_HAPPY, MemoryStatus.VALUE_PRESENT), arg0_md411ca71e073e1e5, arg1_md411ca71e073e1e5);
      }

      protected void start(ServerLevel arg0_m6c6a044abce15d73, Sniffer arg1_m6c6a044abce15d73, long arg2_m6c6a044abce15d73) {
         arg1_m6c6a044abce15d73.transitionTo(Sniffer.State.FEELING_HAPPY);
      }

      protected void stop(ServerLevel arg0_md64d2582c8f06f95, Sniffer arg1_md64d2582c8f06f95, long arg2_md64d2582c8f06f95) {
         arg1_md64d2582c8f06f95.transitionTo(Sniffer.State.IDLING);
         arg1_md64d2582c8f06f95.getBrain().eraseMemory(MemoryModuleType.SNIFFER_HAPPY);
      }
   }

   static class FinishedDigging extends Behavior<Sniffer> {
      protected void stop(ServerLevel arg0_m38291f0d9c5059a5, Sniffer arg1_m38291f0d9c5059a5, long arg2_m38291f0d9c5059a5) {
         boolean local5_1_m38291f0d9c5059a5 = this.timedOut(arg2_m38291f0d9c5059a5);
         arg1_m38291f0d9c5059a5.transitionTo(Sniffer.State.IDLING).onDiggingComplete(local5_1_m38291f0d9c5059a5);
         arg1_m38291f0d9c5059a5.getBrain().eraseMemory(MemoryModuleType.SNIFFER_DIGGING);
         arg1_m38291f0d9c5059a5.getBrain().setMemory(MemoryModuleType.SNIFFER_HAPPY, true);
      }

      FinishedDigging(int arg0_mef835d588d92a409) {
         super(
            Map.of(
               MemoryModuleType.IS_PANICKING,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.WALK_TARGET,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.SNIFFER_DIGGING,
               MemoryStatus.VALUE_PRESENT,
               MemoryModuleType.SNIFF_COOLDOWN,
               MemoryStatus.VALUE_PRESENT
            ),
            arg0_mef835d588d92a409,
            arg0_mef835d588d92a409
         );
      }

      protected boolean canStillUse(ServerLevel arg0_m96cc3e479e2eca64, Sniffer arg1_m96cc3e479e2eca64, long arg2_m96cc3e479e2eca64) {
         return arg1_m96cc3e479e2eca64.getBrain().getMemory(MemoryModuleType.SNIFFER_DIGGING).isPresent();
      }

      protected void start(ServerLevel arg0_mc3ddebf959ce0d81, Sniffer arg1_mc3ddebf959ce0d81, long arg2_mc3ddebf959ce0d81) {
         arg1_mc3ddebf959ce0d81.transitionTo(Sniffer.State.RISING);
      }

      protected boolean checkExtraStartConditions(ServerLevel arg0_m3a5cfb881870fd38, Sniffer arg1_m3a5cfb881870fd38) {
         return true;
      }
   }

   static class Scenting extends Behavior<Sniffer> {
      Scenting(int arg0_mc5864fc5e9c9be83, int arg1_mc5864fc5e9c9be83) {
         super(
            Map.of(
               MemoryModuleType.IS_PANICKING,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.SNIFFER_DIGGING,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.SNIFFER_SNIFFING_TARGET,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.SNIFFER_HAPPY,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.BREED_TARGET,
               MemoryStatus.VALUE_ABSENT
            ),
            arg0_mc5864fc5e9c9be83,
            arg1_mc5864fc5e9c9be83
         );
      }

      protected void stop(ServerLevel arg0_m5b44f2092d6a7d79, Sniffer arg1_m5b44f2092d6a7d79, long arg2_m5b44f2092d6a7d79) {
         arg1_m5b44f2092d6a7d79.transitionTo(Sniffer.State.IDLING);
      }

      protected boolean checkExtraStartConditions(ServerLevel arg0_ma26b0cc1d4eb0b12, Sniffer arg1_ma26b0cc1d4eb0b12) {
         return !arg1_ma26b0cc1d4eb0b12.isTempted();
      }

      protected void start(ServerLevel arg0_m45b43743ed931195, Sniffer arg1_m45b43743ed931195, long arg2_m45b43743ed931195) {
         arg1_m45b43743ed931195.transitionTo(Sniffer.State.SCENTING);
      }

      protected boolean canStillUse(ServerLevel arg0_m5ac408d88fc364dc, Sniffer arg1_m5ac408d88fc364dc, long arg2_m5ac408d88fc364dc) {
         return true;
      }
   }

   static class Searching extends Behavior<Sniffer> {
      protected boolean checkExtraStartConditions(ServerLevel arg0_mdf0c0267e2c99646, Sniffer arg1_mdf0c0267e2c99646) {
         return arg1_mdf0c0267e2c99646.canSniff();
      }

      Searching() {
         super(
            Map.of(
               MemoryModuleType.WALK_TARGET,
               MemoryStatus.VALUE_PRESENT,
               MemoryModuleType.IS_PANICKING,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.SNIFFER_SNIFFING_TARGET,
               MemoryStatus.VALUE_PRESENT
            ),
            600
         );
      }

      protected boolean canStillUse(ServerLevel arg0_m1bf5bf4e26274197, Sniffer arg1_m1bf5bf4e26274197, long arg2_m1bf5bf4e26274197) {
         if (!arg1_m1bf5bf4e26274197.canSniff()) {
            arg1_m1bf5bf4e26274197.transitionTo(Sniffer.State.IDLING);
            return false;
         } else {
            Optional<BlockPos> local5_2_m1bf5bf4e26274197 = arg1_m1bf5bf4e26274197.getBrain()
               .getMemory(MemoryModuleType.WALK_TARGET)
               .map(WalkTarget::getTarget)
               .map(PositionTracker::currentBlockPosition);
            Optional<BlockPos> local6_3_m1bf5bf4e26274197 = arg1_m1bf5bf4e26274197.getBrain().getMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
            return !local5_2_m1bf5bf4e26274197.isEmpty() && !local6_3_m1bf5bf4e26274197.isEmpty()
               ? local6_3_m1bf5bf4e26274197.get().equals(local5_2_m1bf5bf4e26274197.get())
               : false;
         }
      }

      protected void stop(ServerLevel arg0_mbbab1017379a7998, Sniffer arg1_mbbab1017379a7998, long arg2_mbbab1017379a7998) {
         if (arg1_mbbab1017379a7998.canDig() && arg1_mbbab1017379a7998.canSniff()) {
            arg1_mbbab1017379a7998.getBrain().setMemory(MemoryModuleType.SNIFFER_DIGGING, true);
         }

         arg1_mbbab1017379a7998.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
         arg1_mbbab1017379a7998.getBrain().eraseMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
      }

      protected void start(ServerLevel arg0_m28b3432a8a560dbb, Sniffer arg1_m28b3432a8a560dbb, long arg2_m28b3432a8a560dbb) {
         arg1_m28b3432a8a560dbb.transitionTo(Sniffer.State.SEARCHING);
      }
   }

   static class Sniffing extends Behavior<Sniffer> {
      protected boolean checkExtraStartConditions(ServerLevel arg0_m78023eef8e8fa4ef, Sniffer arg1_m78023eef8e8fa4ef) {
         return !arg1_m78023eef8e8fa4ef.isBaby() && arg1_m78023eef8e8fa4ef.canSniff();
      }

      protected void stop(ServerLevel arg0_md239b43f5b03f7f1, Sniffer arg1_md239b43f5b03f7f1, long arg2_md239b43f5b03f7f1) {
         boolean local5_1_md239b43f5b03f7f1 = this.timedOut(arg2_md239b43f5b03f7f1);
         arg1_md239b43f5b03f7f1.transitionTo(Sniffer.State.IDLING);
         if (local5_1_md239b43f5b03f7f1) {
            arg1_md239b43f5b03f7f1.calculateDigPosition().ifPresent(arg1_medd444d98267d7ef -> {
               arg1_md239b43f5b03f7f1.getBrain().setMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET, arg1_medd444d98267d7ef);
               arg1_md239b43f5b03f7f1.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(arg1_medd444d98267d7ef, 1.25F, 0));
            });
         }
      }

      protected boolean canStillUse(ServerLevel arg0_me7edbc7d9036abcc, Sniffer arg1_me7edbc7d9036abcc, long arg2_me7edbc7d9036abcc) {
         return arg1_me7edbc7d9036abcc.canSniff();
      }

      Sniffing(int arg0_m5a48e414a2acd58a, int arg1_m5a48e414a2acd58a) {
         super(
            Map.of(
               MemoryModuleType.WALK_TARGET,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.SNIFFER_SNIFFING_TARGET,
               MemoryStatus.VALUE_ABSENT,
               MemoryModuleType.SNIFF_COOLDOWN,
               MemoryStatus.VALUE_ABSENT
            ),
            arg0_m5a48e414a2acd58a,
            arg1_m5a48e414a2acd58a
         );
      }

      protected void start(ServerLevel arg0_mf1252db315817547, Sniffer arg1_mf1252db315817547, long arg2_mf1252db315817547) {
         arg1_mf1252db315817547.transitionTo(Sniffer.State.SNIFFING);
      }
   }
}
