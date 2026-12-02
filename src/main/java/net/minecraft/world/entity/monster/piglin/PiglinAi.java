package net.minecraft.world.entity.monster.piglin;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BackUpIfTooClose;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.CopyMemoryWithExpiry;
import net.minecraft.world.entity.ai.behavior.CrossbowAttack;
import net.minecraft.world.entity.ai.behavior.DismountOrSkipMounting;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.GoToTargetLocation;
import net.minecraft.world.entity.ai.behavior.GoToWantedItem;
import net.minecraft.world.entity.ai.behavior.InteractWith;
import net.minecraft.world.entity.ai.behavior.InteractWithDoor;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.Mount;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetLookAndInteract;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StartCelebratingIfTargetDead;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.StopBeingAngryIfTargetDead;
import net.minecraft.world.entity.ai.behavior.TriggerGate;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.monster.piglin.RememberIfHoglinWasKilled;

public class PiglinAi {
   public static final int REPELLENT_DETECTION_RANGE_HORIZONTAL = 8;
   public static final int REPELLENT_DETECTION_RANGE_VERTICAL = 4;
   public static final Item BARTERING_ITEM = Items.GOLD_INGOT;
   private static final int PLAYER_ANGER_RANGE = 16;
   private static final int ANGER_DURATION = 600;
   private static final int ADMIRE_DURATION = 119;
   private static final int MAX_DISTANCE_TO_WALK_TO_ITEM = 9;
   private static final int MAX_TIME_TO_WALK_TO_ITEM = 200;
   private static final int HOW_LONG_TIME_TO_DISABLE_ADMIRE_WALKING_IF_CANT_REACH_ITEM = 200;
   private static final int CELEBRATION_TIME = 300;
   protected static final UniformInt TIME_BETWEEN_HUNTS = TimeUtil.rangeOfSeconds(30, 120);
   private static final int BABY_FLEE_DURATION_AFTER_GETTING_HIT = 100;
   private static final int HIT_BY_PLAYER_MEMORY_TIMEOUT = 400;
   private static final int MAX_WALK_DISTANCE_TO_START_RIDING = 8;
   private static final UniformInt RIDE_START_INTERVAL = TimeUtil.rangeOfSeconds(10, 40);
   private static final UniformInt RIDE_DURATION = TimeUtil.rangeOfSeconds(10, 30);
   private static final UniformInt RETREAT_DURATION = TimeUtil.rangeOfSeconds(5, 20);
   private static final int MELEE_ATTACK_COOLDOWN = 20;
   private static final int EAT_COOLDOWN = 200;
   private static final int DESIRED_DISTANCE_FROM_ENTITY_WHEN_AVOIDING = 12;
   private static final int MAX_LOOK_DIST = 8;
   private static final int MAX_LOOK_DIST_FOR_PLAYER_HOLDING_LOVED_ITEM = 14;
   private static final int INTERACTION_RANGE = 8;
   private static final int MIN_DESIRED_DIST_FROM_TARGET_WHEN_HOLDING_CROSSBOW = 5;
   private static final float SPEED_WHEN_STRAFING_BACK_FROM_TARGET = 0.75F;
   private static final int DESIRED_DISTANCE_FROM_ZOMBIFIED = 6;
   private static final UniformInt AVOID_ZOMBIFIED_DURATION = TimeUtil.rangeOfSeconds(5, 7);
   private static final UniformInt BABY_AVOID_NEMESIS_DURATION = TimeUtil.rangeOfSeconds(5, 7);
   private static final float PROBABILITY_OF_CELEBRATION_DANCE = 0.1F;
   private static final float SPEED_MULTIPLIER_WHEN_AVOIDING = 1.0F;
   private static final float SPEED_MULTIPLIER_WHEN_RETREATING = 1.0F;
   private static final float SPEED_MULTIPLIER_WHEN_MOUNTING = 0.8F;
   private static final float SPEED_MULTIPLIER_WHEN_GOING_TO_WANTED_ITEM = 1.0F;
   private static final float SPEED_MULTIPLIER_WHEN_GOING_TO_CELEBRATE_LOCATION = 1.0F;
   private static final float SPEED_MULTIPLIER_WHEN_DANCING = 0.6F;
   private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.6F;

   private static void initIdleActivity(Brain<Piglin> arg0_m2d5ffde0086378c8) {
      arg0_m2d5ffde0086378c8.addActivity(
         Activity.IDLE,
         10,
         ImmutableList.of(
            SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 14.0F),
            StartAttacking.<Piglin>create(
               (arg0_m1fa46928f43b31d6, arg1_m1fa46928f43b31d6) -> arg1_m1fa46928f43b31d6.isAdult(), PiglinAi::findNearestValidAttackTarget
            ),
            BehaviorBuilder.triggerIf(Piglin::canHunt, StartHuntingHoglin.create()),
            avoidRepellent(),
            babySometimesRideBabyHoglin(),
            createIdleLookBehaviors(),
            createIdleMovementBehaviors(),
            SetLookAndInteract.create(EntityType.PLAYER, 4)
         )
      );
   }

   private static void broadcastRetreat(Piglin arg0_m903ee333cb8a4d1f, LivingEntity arg1_m903ee333cb8a4d1f) {
      getVisibleAdultPiglins(arg0_m903ee333cb8a4d1f)
         .stream()
         .filter(arg0_m14a8bd3f3f131fbd -> arg0_m14a8bd3f3f131fbd instanceof Piglin)
         .forEach(arg1_mc4871f1646c60f1e -> retreatFromNearestTarget((Piglin)arg1_mc4871f1646c60f1e, arg1_m903ee333cb8a4d1f));
   }

   private static BehaviorControl<PathfinderMob> avoidRepellent() {
      return SetWalkTargetAwayFrom.pos(MemoryModuleType.NEAREST_REPELLENT, 1.0F, 8, false);
   }

   private static void setAngerTargetToNearestTargetablePlayerIfFound(
      ServerLevel arg0_mda793f99028c0857, AbstractPiglin arg1_mda793f99028c0857, LivingEntity arg2_mda793f99028c0857
   ) {
      Optional<Player> local3_1_mda793f99028c0857 = getNearestVisibleTargetablePlayer(arg1_mda793f99028c0857);
      if (local3_1_mda793f99028c0857.isPresent()) {
         setAngerTarget(arg0_mda793f99028c0857, arg1_mda793f99028c0857, local3_1_mda793f99028c0857.get());
      } else {
         setAngerTarget(arg0_mda793f99028c0857, arg1_mda793f99028c0857, arg2_mda793f99028c0857);
      }
   }

   public static Optional<LivingEntity> getAvoidTarget(Piglin arg0_m4678e2f470bf6a9b) {
      return arg0_m4678e2f470bf6a9b.getBrain().hasMemoryValue(MemoryModuleType.AVOID_TARGET)
         ? arg0_m4678e2f470bf6a9b.getBrain().getMemory(MemoryModuleType.AVOID_TARGET)
         : Optional.empty();
   }

   private static boolean wasHurtRecently(LivingEntity arg0_m465a1fa3230797ef) {
      return arg0_m465a1fa3230797ef.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY);
   }

   private static void setAvoidTargetAndDontHuntForAWhile(Piglin arg0_m4e5837b791634450, LivingEntity arg1_m4e5837b791634450) {
      arg0_m4e5837b791634450.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
      arg0_m4e5837b791634450.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
      arg0_m4e5837b791634450.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      arg0_m4e5837b791634450.getBrain()
         .setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, arg1_m4e5837b791634450, RETREAT_DURATION.sample(arg0_m4e5837b791634450.level().random));
      dontKillAnyMoreHoglinsForAWhile(arg0_m4e5837b791634450);
   }

   protected static boolean isIdle(AbstractPiglin arg0_md471bd4d699a765d) {
      return arg0_md471bd4d699a765d.getBrain().isActive(Activity.IDLE);
   }

   private static void initCelebrateActivity(Brain<Piglin> arg0_m9b8b62fc0846549a) {
      arg0_m9b8b62fc0846549a.addActivityAndRemoveMemoryWhenStopped(
         Activity.CELEBRATE,
         10,
         ImmutableList.of(
            avoidRepellent(),
            SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 14.0F),
            StartAttacking.<Piglin>create(
               (arg0_ma07e41c33a312e9a, arg1_ma07e41c33a312e9a) -> arg1_ma07e41c33a312e9a.isAdult(), PiglinAi::findNearestValidAttackTarget
            ),
            BehaviorBuilder.triggerIf(
               arg0_m5278fa949003336f -> !arg0_m5278fa949003336f.isDancing(), GoToTargetLocation.create(MemoryModuleType.CELEBRATE_LOCATION, 2, 1.0F)
            ),
            BehaviorBuilder.triggerIf(Piglin::isDancing, GoToTargetLocation.create(MemoryModuleType.CELEBRATE_LOCATION, 4, 0.6F)),
            new RunOne<Piglin>(
               ImmutableList.of(
                  Pair.of(SetEntityLookTarget.create(EntityType.PIGLIN, 8.0F), 1),
                  Pair.of(RandomStroll.stroll(0.6F, 2, 1), 1),
                  Pair.of(new DoNothing(10, 20), 1)
               )
            )
         ),
         MemoryModuleType.CELEBRATE_LOCATION
      );
   }

   private static void eat(Piglin arg0_m34f1a00fc9f2843b) {
      arg0_m34f1a00fc9f2843b.getBrain().setMemoryWithExpiry(MemoryModuleType.ATE_RECENTLY, true, 200L);
   }

   protected static void cancelAdmiring(ServerLevel arg0_mc6f6b9fbef15ad19, Piglin arg1_mc6f6b9fbef15ad19) {
      if (isAdmiringItem(arg1_mc6f6b9fbef15ad19) && !arg1_mc6f6b9fbef15ad19.getOffhandItem().isEmpty()) {
         arg1_mc6f6b9fbef15ad19.spawnAtLocation(arg0_mc6f6b9fbef15ad19, arg1_mc6f6b9fbef15ad19.getOffhandItem());
         arg1_mc6f6b9fbef15ad19.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
      }
   }

   private static boolean wantsToStopFleeing(Piglin arg0_m07d9be4976947840) {
      Brain<Piglin> local1_1_m07d9be4976947840 = arg0_m07d9be4976947840.getBrain();
      if (!local1_1_m07d9be4976947840.hasMemoryValue(MemoryModuleType.AVOID_TARGET)) {
         return true;
      } else {
         LivingEntity local2_3_m07d9be4976947840 = local1_1_m07d9be4976947840.getMemory(MemoryModuleType.AVOID_TARGET).get();
         EntityType<?> local3_4_m07d9be4976947840 = local2_3_m07d9be4976947840.getType();
         if (local3_4_m07d9be4976947840 == EntityType.HOGLIN) {
            return piglinsEqualOrOutnumberHoglins(arg0_m07d9be4976947840);
         } else {
            return isZombified(local3_4_m07d9be4976947840)
               ? !local1_1_m07d9be4976947840.isMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, local2_3_m07d9be4976947840)
               : false;
         }
      }
   }

   private static void initRideHoglinActivity(Brain<Piglin> arg0_mcf90830b4abdd2e5) {
      arg0_mcf90830b4abdd2e5.addActivityAndRemoveMemoryWhenStopped(
         Activity.RIDE,
         10,
         ImmutableList.of(
            Mount.create(0.8F),
            SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 8.0F),
            BehaviorBuilder.sequence(
               BehaviorBuilder.triggerIf(Entity::isPassenger),
               TriggerGate.triggerOneShuffled(
                  ImmutableList.<Pair<? extends Trigger<? super LivingEntity>, Integer>>builder()
                     .addAll(createLookBehaviors())
                     .add(Pair.of(BehaviorBuilder.triggerIf(arg0_m96a0b96518f1db32 -> true), 1))
                     .build()
               )
            ),
            DismountOrSkipMounting.<Piglin>create(8, PiglinAi::wantsToStopRiding)
         ),
         MemoryModuleType.RIDE_TARGET
      );
   }

   private static boolean isBarterCurrency(ItemStack arg0_mcf5b694edcb16fc0) {
      return arg0_mcf5b694edcb16fc0.is(BARTERING_ITEM);
   }

   private static void holdInOffhand(ServerLevel arg0_m993e3e4ddef0dccf, Piglin arg1_m993e3e4ddef0dccf, ItemStack arg2_m993e3e4ddef0dccf) {
      if (isHoldingItemInOffHand(arg1_m993e3e4ddef0dccf)) {
         arg1_m993e3e4ddef0dccf.spawnAtLocation(arg0_m993e3e4ddef0dccf, arg1_m993e3e4ddef0dccf.getItemInHand(InteractionHand.OFF_HAND));
      }

      arg1_m993e3e4ddef0dccf.holdInOffHand(arg2_m993e3e4ddef0dccf);
   }

   protected static boolean isLovedItem(ItemStack arg0_m4d6cfbd2f66e5b1d) {
      return arg0_m4d6cfbd2f66e5b1d.is(ItemTags.PIGLIN_LOVED);
   }

   private static boolean isNearRepellent(Piglin arg0_me51979993e97b149) {
      return arg0_me51979993e97b149.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_REPELLENT);
   }

   protected static void wasHurtBy(ServerLevel arg0_ma68c6a5da2cdc9c4, Piglin arg1_ma68c6a5da2cdc9c4, LivingEntity arg2_ma68c6a5da2cdc9c4) {
      if (!(arg2_ma68c6a5da2cdc9c4 instanceof Piglin)) {
         if (isHoldingItemInOffHand(arg1_ma68c6a5da2cdc9c4)) {
            stopHoldingOffHandItem(arg0_ma68c6a5da2cdc9c4, arg1_ma68c6a5da2cdc9c4, false);
         }

         Brain<Piglin> local3_2_ma68c6a5da2cdc9c4 = arg1_ma68c6a5da2cdc9c4.getBrain();
         local3_2_ma68c6a5da2cdc9c4.eraseMemory(MemoryModuleType.CELEBRATE_LOCATION);
         local3_2_ma68c6a5da2cdc9c4.eraseMemory(MemoryModuleType.DANCING);
         local3_2_ma68c6a5da2cdc9c4.eraseMemory(MemoryModuleType.ADMIRING_ITEM);
         if (arg2_ma68c6a5da2cdc9c4 instanceof Player) {
            local3_2_ma68c6a5da2cdc9c4.setMemoryWithExpiry(MemoryModuleType.ADMIRING_DISABLED, true, 400L);
         }

         getAvoidTarget(arg1_ma68c6a5da2cdc9c4).ifPresent(arg2_mbceee201495011a8 -> {
            if (arg2_mbceee201495011a8.getType() != arg2_ma68c6a5da2cdc9c4.getType()) {
               local3_2_ma68c6a5da2cdc9c4.eraseMemory(MemoryModuleType.AVOID_TARGET);
            }
         });
         if (arg1_ma68c6a5da2cdc9c4.isBaby()) {
            local3_2_ma68c6a5da2cdc9c4.setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, arg2_ma68c6a5da2cdc9c4, 100L);
            if (Sensor.isEntityAttackableIgnoringLineOfSight(arg0_ma68c6a5da2cdc9c4, arg1_ma68c6a5da2cdc9c4, arg2_ma68c6a5da2cdc9c4)) {
               broadcastAngerTarget(arg0_ma68c6a5da2cdc9c4, arg1_ma68c6a5da2cdc9c4, arg2_ma68c6a5da2cdc9c4);
            }
         } else if (arg2_ma68c6a5da2cdc9c4.getType() == EntityType.HOGLIN && hoglinsOutnumberPiglins(arg1_ma68c6a5da2cdc9c4)) {
            setAvoidTargetAndDontHuntForAWhile(arg1_ma68c6a5da2cdc9c4, arg2_ma68c6a5da2cdc9c4);
            broadcastRetreat(arg1_ma68c6a5da2cdc9c4, arg2_ma68c6a5da2cdc9c4);
         } else {
            maybeRetaliate(arg0_ma68c6a5da2cdc9c4, arg1_ma68c6a5da2cdc9c4, arg2_ma68c6a5da2cdc9c4);
         }
      }
   }

   protected static void stopHoldingOffHandItem(ServerLevel arg0_mef189d003460f843, Piglin arg1_mef189d003460f843, boolean arg2_mef189d003460f843) {
      ItemStack local3_1_mef189d003460f843 = arg1_mef189d003460f843.getItemInHand(InteractionHand.OFF_HAND);
      arg1_mef189d003460f843.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
      if (arg1_mef189d003460f843.isAdult()) {
         boolean local4_2_mef189d003460f843 = isBarterCurrency(local3_1_mef189d003460f843);
         if (arg2_mef189d003460f843 && local4_2_mef189d003460f843) {
            throwItems(arg1_mef189d003460f843, getBarterResponseItems(arg1_mef189d003460f843));
         } else if (!local4_2_mef189d003460f843) {
            boolean local5_6_mef189d003460f843 = !arg1_mef189d003460f843.equipItemIfPossible(arg0_mef189d003460f843, local3_1_mef189d003460f843).isEmpty();
            if (!local5_6_mef189d003460f843) {
               putInInventory(arg1_mef189d003460f843, local3_1_mef189d003460f843);
            }
         }
      } else {
         boolean local4_11_mef189d003460f843 = !arg1_mef189d003460f843.equipItemIfPossible(arg0_mef189d003460f843, local3_1_mef189d003460f843).isEmpty();
         if (!local4_11_mef189d003460f843) {
            ItemStack local5_12_mef189d003460f843 = arg1_mef189d003460f843.getMainHandItem();
            if (isLovedItem(local5_12_mef189d003460f843)) {
               putInInventory(arg1_mef189d003460f843, local5_12_mef189d003460f843);
            } else {
               throwItems(arg1_mef189d003460f843, Collections.singletonList(local5_12_mef189d003460f843));
            }

            arg1_mef189d003460f843.holdInMainHand(local3_1_mef189d003460f843);
         }
      }
   }

   private static Vec3 getRandomNearbyPos(Piglin arg0_m1270086910fe221a) {
      Vec3 local1_1_m1270086910fe221a = LandRandomPos.getPos(arg0_m1270086910fe221a, 4, 2);
      return local1_1_m1270086910fe221a == null ? arg0_m1270086910fe221a.position() : local1_1_m1270086910fe221a;
   }

   private static SoundEvent getSoundForActivity(Piglin arg0_me95fef3a02d9cc79, Activity arg1_me95fef3a02d9cc79) {
      if (arg1_me95fef3a02d9cc79 == Activity.FIGHT) {
         return SoundEvents.PIGLIN_ANGRY;
      } else if (arg0_me95fef3a02d9cc79.isConverting()) {
         return SoundEvents.PIGLIN_RETREAT;
      } else if (arg1_me95fef3a02d9cc79 == Activity.AVOID && isNearAvoidTarget(arg0_me95fef3a02d9cc79)) {
         return SoundEvents.PIGLIN_RETREAT;
      } else if (arg1_me95fef3a02d9cc79 == Activity.ADMIRE_ITEM) {
         return SoundEvents.PIGLIN_ADMIRING_ITEM;
      } else if (arg1_me95fef3a02d9cc79 == Activity.CELEBRATE) {
         return SoundEvents.PIGLIN_CELEBRATE;
      } else if (seesPlayerHoldingLovedItem(arg0_me95fef3a02d9cc79)) {
         return SoundEvents.PIGLIN_JEALOUS;
      } else {
         return isNearRepellent(arg0_me95fef3a02d9cc79) ? SoundEvents.PIGLIN_RETREAT : SoundEvents.PIGLIN_AMBIENT;
      }
   }

   public static Optional<Player> getNearestVisibleTargetablePlayer(AbstractPiglin arg0_m9f57f973ae71015c) {
      return arg0_m9f57f973ae71015c.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER)
         ? arg0_m9f57f973ae71015c.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER)
         : Optional.empty();
   }

   private static void admireGoldItem(LivingEntity arg0_m1e16cf16fbe37043) {
      arg0_m1e16cf16fbe37043.getBrain().setMemoryWithExpiry(MemoryModuleType.ADMIRING_ITEM, true, 119L);
   }

   private static boolean piglinsEqualOrOutnumberHoglins(Piglin arg0_m9375d7305b3773a1) {
      return !hoglinsOutnumberPiglins(arg0_m9375d7305b3773a1);
   }

   private static BehaviorControl<Piglin> avoidZombified() {
      return CopyMemoryWithExpiry.create(
         PiglinAi::isNearZombified, MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, MemoryModuleType.AVOID_TARGET, AVOID_ZOMBIFIED_DURATION
      );
   }

   private static void throwItemsTowardPlayer(Piglin arg0_mfc9645413171eca1, Player arg1_mfc9645413171eca1, List<ItemStack> arg2_mfc9645413171eca1) {
      throwItemsTowardPos(arg0_mfc9645413171eca1, arg2_mfc9645413171eca1, arg1_mfc9645413171eca1.position());
   }

   private static RunOne<LivingEntity> createIdleLookBehaviors() {
      return new RunOne<>(
         ImmutableList.<Pair<? extends BehaviorControl<? super LivingEntity>, Integer>>builder()
            .addAll(createLookBehaviors())
            .add(Pair.of(new DoNothing(30, 60), 1))
            .build()
      );
   }

   private static boolean hoglinsOutnumberPiglins(Piglin arg0_m6f636fa699264f1a) {
      int local1_1_m6f636fa699264f1a = arg0_m6f636fa699264f1a.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT).orElse(0) + 1;
      int local2_2_m6f636fa699264f1a = arg0_m6f636fa699264f1a.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT).orElse(0);
      return local2_2_m6f636fa699264f1a > local1_1_m6f636fa699264f1a;
   }

   protected static void initMemories(Piglin arg0_mf231ace8f75d26b9, RandomSource arg1_mf231ace8f75d26b9) {
      int local2_1_mf231ace8f75d26b9 = TIME_BETWEEN_HUNTS.sample(arg1_mf231ace8f75d26b9);
      arg0_mf231ace8f75d26b9.getBrain().setMemoryWithExpiry(MemoryModuleType.HUNTED_RECENTLY, true, local2_1_mf231ace8f75d26b9);
   }

   private static RunOne<Piglin> createIdleMovementBehaviors() {
      return new RunOne<>(
         ImmutableList.of(
            Pair.of(RandomStroll.stroll(0.6F), 2),
            Pair.of(InteractWith.of(EntityType.PIGLIN, 8, MemoryModuleType.INTERACTION_TARGET, 0.6F, 2), 2),
            Pair.of(BehaviorBuilder.triggerIf(PiglinAi::doesntSeeAnyPlayerHoldingLovedItem, SetWalkTargetFromLookTarget.create(0.6F, 3)), 2),
            Pair.of(new DoNothing(30, 60), 1)
         )
      );
   }

   public static void angerNearbyPiglins(ServerLevel arg0_mc0990f94384f4ef9, Player arg1_mc0990f94384f4ef9, boolean arg2_mc0990f94384f4ef9) {
      List<Piglin> local3_1_mc0990f94384f4ef9 = arg1_mc0990f94384f4ef9.level()
         .getEntitiesOfClass(Piglin.class, arg1_mc0990f94384f4ef9.getBoundingBox().inflate(16.0));
      local3_1_mc0990f94384f4ef9.stream()
         .filter(PiglinAi::isIdle)
         .filter(arg2_m3a63205bfaf83066 -> !arg2_mc0990f94384f4ef9 || BehaviorUtils.canSee(arg2_m3a63205bfaf83066, arg1_mc0990f94384f4ef9))
         .forEach(arg2_m77ed39d225ce3e11 -> {
            if (arg0_mc0990f94384f4ef9.getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER)) {
               setAngerTargetToNearestTargetablePlayerIfFound(arg0_mc0990f94384f4ef9, arg2_m77ed39d225ce3e11, arg1_mc0990f94384f4ef9);
            } else {
               setAngerTarget(arg0_mc0990f94384f4ef9, arg2_m77ed39d225ce3e11, arg1_mc0990f94384f4ef9);
            }
         });
   }

   protected static void dontKillAnyMoreHoglinsForAWhile(AbstractPiglin arg0_m042203838a64db2b) {
      arg0_m042203838a64db2b.getBrain()
         .setMemoryWithExpiry(MemoryModuleType.HUNTED_RECENTLY, true, TIME_BETWEEN_HUNTS.sample(arg0_m042203838a64db2b.level().random));
   }

   private static void retreatFromNearestTarget(Piglin arg0_m9bc41e2f30e1771f, LivingEntity arg1_m9bc41e2f30e1771f) {
      Brain<Piglin> local2_1_m9bc41e2f30e1771f = arg0_m9bc41e2f30e1771f.getBrain();
      LivingEntity local3_2_m9bc41e2f30e1771f = BehaviorUtils.getNearestTarget(
         arg0_m9bc41e2f30e1771f, local2_1_m9bc41e2f30e1771f.getMemory(MemoryModuleType.AVOID_TARGET), arg1_m9bc41e2f30e1771f
      );
      local3_2_m9bc41e2f30e1771f = BehaviorUtils.getNearestTarget(
         arg0_m9bc41e2f30e1771f, local2_1_m9bc41e2f30e1771f.getMemory(MemoryModuleType.ATTACK_TARGET), local3_2_m9bc41e2f30e1771f
      );
      setAvoidTargetAndDontHuntForAWhile(arg0_m9bc41e2f30e1771f, local3_2_m9bc41e2f30e1771f);
   }

   private static boolean isBabyRidingBaby(Piglin arg0_me959d8446d28cbdb) {
      if (!arg0_me959d8446d28cbdb.isBaby()) {
         return false;
      }

      Entity local1_2_me959d8446d28cbdb = arg0_me959d8446d28cbdb.getVehicle();
      return local1_2_me959d8446d28cbdb instanceof Piglin && ((Piglin)local1_2_me959d8446d28cbdb).isBaby()
         || local1_2_me959d8446d28cbdb instanceof Hoglin && ((Hoglin)local1_2_me959d8446d28cbdb).isBaby();
   }

   private static boolean isAdmiringDisabled(Piglin arg0_m5eb0a65ac921612a) {
      return arg0_m5eb0a65ac921612a.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_DISABLED);
   }

   protected static List<AbstractPiglin> getVisibleAdultPiglins(Piglin arg0_mb5b9b809777a1c3f) {
      return arg0_mb5b9b809777a1c3f.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS).orElse(ImmutableList.of());
   }

   protected static boolean wantsToPickup(Piglin arg0_m94edb0ff9c47da38, ItemStack arg1_m94edb0ff9c47da38) {
      if (arg0_m94edb0ff9c47da38.isBaby() && arg1_m94edb0ff9c47da38.is(ItemTags.IGNORED_BY_PIGLIN_BABIES)) {
         return false;
      } else if (arg1_m94edb0ff9c47da38.is(ItemTags.PIGLIN_REPELLENTS)) {
         return false;
      } else if (isAdmiringDisabled(arg0_m94edb0ff9c47da38) && arg0_m94edb0ff9c47da38.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
         return false;
      } else if (isBarterCurrency(arg1_m94edb0ff9c47da38)) {
         return isNotHoldingLovedItemInOffHand(arg0_m94edb0ff9c47da38);
      } else {
         boolean local2_5_m94edb0ff9c47da38 = arg0_m94edb0ff9c47da38.canAddToInventory(arg1_m94edb0ff9c47da38);
         if (arg1_m94edb0ff9c47da38.is(Items.GOLD_NUGGET)) {
            return local2_5_m94edb0ff9c47da38;
         } else if (isFood(arg1_m94edb0ff9c47da38)) {
            return !hasEatenRecently(arg0_m94edb0ff9c47da38) && local2_5_m94edb0ff9c47da38;
         } else {
            return !isLovedItem(arg1_m94edb0ff9c47da38)
               ? arg0_m94edb0ff9c47da38.canReplaceCurrentItem(arg1_m94edb0ff9c47da38)
               : isNotHoldingLovedItemInOffHand(arg0_m94edb0ff9c47da38) && local2_5_m94edb0ff9c47da38;
         }
      }
   }

   private static Optional<LivingEntity> getAngerTarget(AbstractPiglin arg0_m335bcdfaf565c108) {
      return BehaviorUtils.getLivingEntityFromUUIDMemory(arg0_m335bcdfaf565c108, MemoryModuleType.ANGRY_AT);
   }

   private static boolean isNearZombified(Piglin arg0_m50b877a0de85f496) {
      Brain<Piglin> local1_1_m50b877a0de85f496 = arg0_m50b877a0de85f496.getBrain();
      if (local1_1_m50b877a0de85f496.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED)) {
         LivingEntity local2_2_m50b877a0de85f496 = local1_1_m50b877a0de85f496.getMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED).get();
         return arg0_m50b877a0de85f496.closerThan(local2_2_m50b877a0de85f496, 6.0);
      } else {
         return false;
      }
   }

   protected static Brain<?> makeBrain(Piglin arg0_m327af70f204bd72b, Brain<Piglin> arg1_m327af70f204bd72b) {
      initCoreActivity(arg1_m327af70f204bd72b);
      initIdleActivity(arg1_m327af70f204bd72b);
      initAdmireItemActivity(arg1_m327af70f204bd72b);
      initFightActivity(arg0_m327af70f204bd72b, arg1_m327af70f204bd72b);
      initCelebrateActivity(arg1_m327af70f204bd72b);
      initRetreatActivity(arg1_m327af70f204bd72b);
      initRideHoglinActivity(arg1_m327af70f204bd72b);
      arg1_m327af70f204bd72b.setCoreActivities(ImmutableSet.of(Activity.CORE));
      arg1_m327af70f204bd72b.setDefaultActivity(Activity.IDLE);
      arg1_m327af70f204bd72b.useDefaultActivity();
      return arg1_m327af70f204bd72b;
   }

   private static boolean hasCrossbow(LivingEntity arg0_m1056a21f83d1f898) {
      return arg0_m1056a21f83d1f898.isHolding(Items.CROSSBOW);
   }

   public static boolean isWearingSafeArmor(LivingEntity arg0_m73bf21c6e088c1d5) {
      for (ItemStack local2_2_m73bf21c6e088c1d5 : arg0_m73bf21c6e088c1d5.getArmorAndBodyArmorSlots()) {
         if (local2_2_m73bf21c6e088c1d5.is(ItemTags.PIGLIN_SAFE_ARMOR)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isHoldingItemInOffHand(Piglin arg0_mef9c5be682507631) {
      return !arg0_mef9c5be682507631.getOffhandItem().isEmpty();
   }

   protected static void broadcastUniversalAnger(ServerLevel arg0_m417592a0030f2b3d, AbstractPiglin arg1_m417592a0030f2b3d) {
      getAdultPiglins(arg1_m417592a0030f2b3d)
         .forEach(
            arg1_m6c4f8a5acebd5788 -> getNearestVisibleTargetablePlayer(arg1_m6c4f8a5acebd5788)
               .ifPresent(arg2_m7f92a0ef8f9763c6 -> setAngerTarget(arg0_m417592a0030f2b3d, arg1_m6c4f8a5acebd5788, arg2_m7f92a0ef8f9763c6))
         );
   }

   protected static void updateActivity(Piglin arg0_mbfec2b17634b9b1e) {
      Brain<Piglin> local1_1_mbfec2b17634b9b1e = arg0_mbfec2b17634b9b1e.getBrain();
      Activity local2_2_mbfec2b17634b9b1e = local1_1_mbfec2b17634b9b1e.getActiveNonCoreActivity().orElse(null);
      local1_1_mbfec2b17634b9b1e.setActiveActivityToFirstValid(
         ImmutableList.of(Activity.ADMIRE_ITEM, Activity.FIGHT, Activity.AVOID, Activity.CELEBRATE, Activity.RIDE, Activity.IDLE)
      );
      Activity local3_3_mbfec2b17634b9b1e = local1_1_mbfec2b17634b9b1e.getActiveNonCoreActivity().orElse(null);
      if (local2_2_mbfec2b17634b9b1e != local3_3_mbfec2b17634b9b1e) {
         getSoundForCurrentActivity(arg0_mbfec2b17634b9b1e).ifPresent(arg0_mbfec2b17634b9b1e::makeSound);
      }

      arg0_mbfec2b17634b9b1e.setAggressive(local1_1_mbfec2b17634b9b1e.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
      if (!local1_1_mbfec2b17634b9b1e.hasMemoryValue(MemoryModuleType.RIDE_TARGET) && isBabyRidingBaby(arg0_mbfec2b17634b9b1e)) {
         arg0_mbfec2b17634b9b1e.stopRiding();
      }

      if (!local1_1_mbfec2b17634b9b1e.hasMemoryValue(MemoryModuleType.CELEBRATE_LOCATION)) {
         local1_1_mbfec2b17634b9b1e.eraseMemory(MemoryModuleType.DANCING);
      }

      arg0_mbfec2b17634b9b1e.setDancing(local1_1_mbfec2b17634b9b1e.hasMemoryValue(MemoryModuleType.DANCING));
   }

   protected static void broadcastAngerTarget(ServerLevel arg0_m9a9d6c4eb4b024ef, AbstractPiglin arg1_m9a9d6c4eb4b024ef, LivingEntity arg2_m9a9d6c4eb4b024ef) {
      getAdultPiglins(arg1_m9a9d6c4eb4b024ef).forEach(arg2_mbf38a5f90f3e1945 -> {
         if (arg2_m9a9d6c4eb4b024ef.getType() != EntityType.HOGLIN || arg2_mbf38a5f90f3e1945.canHunt() && ((Hoglin)arg2_m9a9d6c4eb4b024ef).canBeHunted()) {
            setAngerTargetIfCloserThanCurrent(arg0_m9a9d6c4eb4b024ef, arg2_mbf38a5f90f3e1945, arg2_m9a9d6c4eb4b024ef);
         }
      });
   }

   private static void initAdmireItemActivity(Brain<Piglin> arg0_me7dc470a17e563fc) {
      arg0_me7dc470a17e563fc.addActivityAndRemoveMemoryWhenStopped(
         Activity.ADMIRE_ITEM,
         10,
         ImmutableList.of(
            GoToWantedItem.create(PiglinAi::isNotHoldingLovedItemInOffHand, 1.0F, true, 9),
            StopAdmiringIfItemTooFarAway.create(9),
            StopAdmiringIfTiredOfTryingToReachItem.create(200, 200)
         ),
         MemoryModuleType.ADMIRING_ITEM
      );
   }

   private static void throwItemsTowardRandomPos(Piglin arg0_m464acbfae1f8a800, List<ItemStack> arg1_m464acbfae1f8a800) {
      throwItemsTowardPos(arg0_m464acbfae1f8a800, arg1_m464acbfae1f8a800, getRandomNearbyPos(arg0_m464acbfae1f8a800));
   }

   private static Optional<? extends LivingEntity> findNearestValidAttackTarget(ServerLevel arg0_ma70caccc03f5c829, Piglin arg1_ma70caccc03f5c829) {
      Brain<Piglin> local2_1_ma70caccc03f5c829 = arg1_ma70caccc03f5c829.getBrain();
      if (isNearZombified(arg1_ma70caccc03f5c829)) {
         return Optional.empty();
      }

      Optional<LivingEntity> local3_3_ma70caccc03f5c829 = BehaviorUtils.getLivingEntityFromUUIDMemory(arg1_ma70caccc03f5c829, MemoryModuleType.ANGRY_AT);
      if (local3_3_ma70caccc03f5c829.isPresent()
         && Sensor.isEntityAttackableIgnoringLineOfSight(arg0_ma70caccc03f5c829, arg1_ma70caccc03f5c829, local3_3_ma70caccc03f5c829.get())) {
         return local3_3_ma70caccc03f5c829;
      }

      if (local2_1_ma70caccc03f5c829.hasMemoryValue(MemoryModuleType.UNIVERSAL_ANGER)) {
         Optional<Player> local4_5_ma70caccc03f5c829 = local2_1_ma70caccc03f5c829.getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
         if (local4_5_ma70caccc03f5c829.isPresent()) {
            return local4_5_ma70caccc03f5c829;
         }
      }

      Optional<Mob> local4_7_ma70caccc03f5c829 = local2_1_ma70caccc03f5c829.getMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS);
      if (local4_7_ma70caccc03f5c829.isPresent()) {
         return local4_7_ma70caccc03f5c829;
      }

      Optional<Player> local5_9_ma70caccc03f5c829 = local2_1_ma70caccc03f5c829.getMemory(MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD);
      return local5_9_ma70caccc03f5c829.isPresent()
            && Sensor.isEntityAttackable(arg0_ma70caccc03f5c829, arg1_ma70caccc03f5c829, local5_9_ma70caccc03f5c829.get())
         ? local5_9_ma70caccc03f5c829
         : Optional.empty();
   }

   private static void stopWalking(Piglin arg0_md8fc7d48846a43df) {
      arg0_md8fc7d48846a43df.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      arg0_md8fc7d48846a43df.getNavigation().stop();
   }

   private static boolean doesntSeeAnyPlayerHoldingLovedItem(LivingEntity arg0_m908ace4b08625626) {
      return !seesPlayerHoldingLovedItem(arg0_m908ace4b08625626);
   }

   private static boolean isNearestValidAttackTarget(ServerLevel arg0_mc30c7c4ee445ec85, Piglin arg1_mc30c7c4ee445ec85, LivingEntity arg2_mc30c7c4ee445ec85) {
      return findNearestValidAttackTarget(arg0_mc30c7c4ee445ec85, arg1_mc30c7c4ee445ec85)
         .filter(arg1_m994baec8deff4ecd -> arg1_m994baec8deff4ecd == arg2_mc30c7c4ee445ec85)
         .isPresent();
   }

   private static void setAngerTargetIfCloserThanCurrent(
      ServerLevel arg0_m0ace4dbd6c10b278, AbstractPiglin arg1_m0ace4dbd6c10b278, LivingEntity arg2_m0ace4dbd6c10b278
   ) {
      Optional<LivingEntity> local3_1_m0ace4dbd6c10b278 = getAngerTarget(arg1_m0ace4dbd6c10b278);
      LivingEntity local4_2_m0ace4dbd6c10b278 = BehaviorUtils.getNearestTarget(arg1_m0ace4dbd6c10b278, local3_1_m0ace4dbd6c10b278, arg2_m0ace4dbd6c10b278);
      if (!local3_1_m0ace4dbd6c10b278.isPresent() || local3_1_m0ace4dbd6c10b278.get() != local4_2_m0ace4dbd6c10b278) {
         setAngerTarget(arg0_m0ace4dbd6c10b278, arg1_m0ace4dbd6c10b278, local4_2_m0ace4dbd6c10b278);
      }
   }

   private static void throwItems(Piglin arg0_m4ac52346d5a30d98, List<ItemStack> arg1_m4ac52346d5a30d98) {
      Optional<Player> local2_1_m4ac52346d5a30d98 = arg0_m4ac52346d5a30d98.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER);
      if (local2_1_m4ac52346d5a30d98.isPresent()) {
         throwItemsTowardPlayer(arg0_m4ac52346d5a30d98, local2_1_m4ac52346d5a30d98.get(), arg1_m4ac52346d5a30d98);
      } else {
         throwItemsTowardRandomPos(arg0_m4ac52346d5a30d98, arg1_m4ac52346d5a30d98);
      }
   }

   private static List<AbstractPiglin> getAdultPiglins(AbstractPiglin arg0_m6d26251090c4468a) {
      return arg0_m6d26251090c4468a.getBrain().getMemory(MemoryModuleType.NEARBY_ADULT_PIGLINS).orElse(ImmutableList.of());
   }

   private static boolean isNearAvoidTarget(Piglin arg0_me6da24891383d595) {
      Brain<Piglin> local1_1_me6da24891383d595 = arg0_me6da24891383d595.getBrain();
      return !local1_1_me6da24891383d595.hasMemoryValue(MemoryModuleType.AVOID_TARGET)
         ? false
         : local1_1_me6da24891383d595.getMemory(MemoryModuleType.AVOID_TARGET).get().closerThan(arg0_me6da24891383d595, 12.0);
   }

   private static void initCoreActivity(Brain<Piglin> arg0_m6ec9019e958a78d9) {
      arg0_m6ec9019e958a78d9.addActivity(
         Activity.CORE,
         0,
         ImmutableList.of(
            new LookAtTargetSink(45, 90),
            new MoveToTargetSink(),
            InteractWithDoor.create(),
            babyAvoidNemesis(),
            avoidZombified(),
            StopHoldingItemIfNoLongerAdmiring.create(),
            StartAdmiringItemIfSeen.create(119),
            StartCelebratingIfTargetDead.create(300, PiglinAi::wantsToDance),
            StopBeingAngryIfTargetDead.create()
         )
      );
   }

   private static void putInInventory(Piglin arg0_mbb9f2f9cae951a7b, ItemStack arg1_mbb9f2f9cae951a7b) {
      ItemStack local2_1_mbb9f2f9cae951a7b = arg0_mbb9f2f9cae951a7b.addToInventory(arg1_mbb9f2f9cae951a7b);
      throwItemsTowardRandomPos(arg0_mbb9f2f9cae951a7b, Collections.singletonList(local2_1_mbb9f2f9cae951a7b));
   }

   private static BehaviorControl<LivingEntity> babySometimesRideBabyHoglin() {
      SetEntityLookTargetSometimes.Ticker local0_0_mb9f34c79120add5c = new SetEntityLookTargetSometimes.Ticker(RIDE_START_INTERVAL);
      return CopyMemoryWithExpiry.create(
         arg1_m7bfb2b0aa7ad4221 -> arg1_m7bfb2b0aa7ad4221.isBaby() && local0_0_mb9f34c79120add5c.tickDownAndCheck(arg1_m7bfb2b0aa7ad4221.level().random),
         MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN,
         MemoryModuleType.RIDE_TARGET,
         RIDE_DURATION
      );
   }

   private static boolean hasEatenRecently(Piglin arg0_mafc2d4c2561bbbab) {
      return arg0_mafc2d4c2561bbbab.getBrain().hasMemoryValue(MemoryModuleType.ATE_RECENTLY);
   }

   public static Optional<SoundEvent> getSoundForCurrentActivity(Piglin arg0_m807b859c6ce2fd6d) {
      return arg0_m807b859c6ce2fd6d.getBrain()
         .getActiveNonCoreActivity()
         .map(arg1_me51c1b231e26adf0 -> getSoundForActivity(arg0_m807b859c6ce2fd6d, arg1_me51c1b231e26adf0));
   }

   protected static void pickUpItem(ServerLevel arg0_m1aefeabcd0a8a451, Piglin arg1_m1aefeabcd0a8a451, ItemEntity arg2_m1aefeabcd0a8a451) {
      stopWalking(arg1_m1aefeabcd0a8a451);
      ItemStack local3_1_m1aefeabcd0a8a451;
      if (arg2_m1aefeabcd0a8a451.getItem().is(Items.GOLD_NUGGET)) {
         arg1_m1aefeabcd0a8a451.take(arg2_m1aefeabcd0a8a451, arg2_m1aefeabcd0a8a451.getItem().getCount());
         local3_1_m1aefeabcd0a8a451 = arg2_m1aefeabcd0a8a451.getItem();
         arg2_m1aefeabcd0a8a451.discard();
      } else {
         arg1_m1aefeabcd0a8a451.take(arg2_m1aefeabcd0a8a451, 1);
         local3_1_m1aefeabcd0a8a451 = removeOneItemFromItemEntity(arg2_m1aefeabcd0a8a451);
      }

      if (isLovedItem(local3_1_m1aefeabcd0a8a451)) {
         arg1_m1aefeabcd0a8a451.getBrain().eraseMemory(MemoryModuleType.TIME_TRYING_TO_REACH_ADMIRE_ITEM);
         holdInOffhand(arg0_m1aefeabcd0a8a451, arg1_m1aefeabcd0a8a451, local3_1_m1aefeabcd0a8a451);
         admireGoldItem(arg1_m1aefeabcd0a8a451);
      } else if (isFood(local3_1_m1aefeabcd0a8a451) && !hasEatenRecently(arg1_m1aefeabcd0a8a451)) {
         eat(arg1_m1aefeabcd0a8a451);
      } else {
         boolean local4_8_m1aefeabcd0a8a451 = !arg1_m1aefeabcd0a8a451.equipItemIfPossible(arg0_m1aefeabcd0a8a451, local3_1_m1aefeabcd0a8a451)
            .equals(ItemStack.EMPTY);
         if (!local4_8_m1aefeabcd0a8a451) {
            putInInventory(arg1_m1aefeabcd0a8a451, local3_1_m1aefeabcd0a8a451);
         }
      }
   }

   private static BehaviorControl<Piglin> babyAvoidNemesis() {
      return CopyMemoryWithExpiry.create(Piglin::isBaby, MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.AVOID_TARGET, BABY_AVOID_NEMESIS_DURATION);
   }

   private static void throwItemsTowardPos(Piglin arg0_m179885f440f6f876, List<ItemStack> arg1_m179885f440f6f876, Vec3 arg2_m179885f440f6f876) {
      if (!arg1_m179885f440f6f876.isEmpty()) {
         arg0_m179885f440f6f876.swing(InteractionHand.OFF_HAND);

         for (ItemStack local4_2_m179885f440f6f876 : arg1_m179885f440f6f876) {
            BehaviorUtils.throwItem(arg0_m179885f440f6f876, local4_2_m179885f440f6f876, arg2_m179885f440f6f876.add(0.0, 1.0, 0.0));
         }
      }
   }

   public static boolean isPlayerHoldingLovedItem(LivingEntity arg0_m8b6659088a24995d) {
      return arg0_m8b6659088a24995d.getType() == EntityType.PLAYER && arg0_m8b6659088a24995d.isHolding(PiglinAi::isLovedItem);
   }

   private static boolean isAdmiringItem(Piglin arg0_m1b6257a9b47e5520) {
      return arg0_m1b6257a9b47e5520.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_ITEM);
   }

   protected static void maybeRetaliate(ServerLevel arg0_m563353c3e30932f3, AbstractPiglin arg1_m563353c3e30932f3, LivingEntity arg2_m563353c3e30932f3) {
      if (!arg1_m563353c3e30932f3.getBrain().isActive(Activity.AVOID)
         && Sensor.isEntityAttackableIgnoringLineOfSight(arg0_m563353c3e30932f3, arg1_m563353c3e30932f3, arg2_m563353c3e30932f3)
         && !BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(arg1_m563353c3e30932f3, arg2_m563353c3e30932f3, 4.0)) {
         if (arg2_m563353c3e30932f3.getType() == EntityType.PLAYER && arg0_m563353c3e30932f3.getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER)) {
            setAngerTargetToNearestTargetablePlayerIfFound(arg0_m563353c3e30932f3, arg1_m563353c3e30932f3, arg2_m563353c3e30932f3);
            broadcastUniversalAnger(arg0_m563353c3e30932f3, arg1_m563353c3e30932f3);
         } else {
            setAngerTarget(arg0_m563353c3e30932f3, arg1_m563353c3e30932f3, arg2_m563353c3e30932f3);
            broadcastAngerTarget(arg0_m563353c3e30932f3, arg1_m563353c3e30932f3, arg2_m563353c3e30932f3);
         }
      }
   }

   private static List<ItemStack> getBarterResponseItems(Piglin arg0_m82c97ef58f53dc5d) {
      LootTable local1_1_m82c97ef58f53dc5d = arg0_m82c97ef58f53dc5d.level().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.PIGLIN_BARTERING);
      return local1_1_m82c97ef58f53dc5d.getRandomItems(
         new LootParams.Builder((ServerLevel)arg0_m82c97ef58f53dc5d.level())
            .withParameter(LootContextParams.THIS_ENTITY, arg0_m82c97ef58f53dc5d)
            .create(LootContextParamSets.PIGLIN_BARTER)
      );
   }

   protected static void setAngerTarget(ServerLevel arg0_m58f25880bda0b1ed, AbstractPiglin arg1_m58f25880bda0b1ed, LivingEntity arg2_m58f25880bda0b1ed) {
      if (Sensor.isEntityAttackableIgnoringLineOfSight(arg0_m58f25880bda0b1ed, arg1_m58f25880bda0b1ed, arg2_m58f25880bda0b1ed)) {
         arg1_m58f25880bda0b1ed.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
         arg1_m58f25880bda0b1ed.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, arg2_m58f25880bda0b1ed.getUUID(), 600L);
         if (arg2_m58f25880bda0b1ed.getType() == EntityType.HOGLIN && arg1_m58f25880bda0b1ed.canHunt()) {
            dontKillAnyMoreHoglinsForAWhile(arg1_m58f25880bda0b1ed);
         }

         if (arg2_m58f25880bda0b1ed.getType() == EntityType.PLAYER && arg0_m58f25880bda0b1ed.getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER)) {
            arg1_m58f25880bda0b1ed.getBrain().setMemoryWithExpiry(MemoryModuleType.UNIVERSAL_ANGER, true, 600L);
         }
      }
   }

   private static boolean seesPlayerHoldingLovedItem(LivingEntity arg0_m8395306d1809ee28) {
      return arg0_m8395306d1809ee28.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM);
   }

   private static boolean isNotHoldingLovedItemInOffHand(Piglin arg0_m43a92bcecf88d57a) {
      return arg0_m43a92bcecf88d57a.getOffhandItem().isEmpty() || !isLovedItem(arg0_m43a92bcecf88d57a.getOffhandItem());
   }

   private static boolean isFood(ItemStack arg0_m8049e05363dc1800) {
      return arg0_m8049e05363dc1800.is(ItemTags.PIGLIN_FOOD);
   }

   private static void initFightActivity(Piglin arg0_m55310681003178c7, Brain<Piglin> arg1_m55310681003178c7) {
      arg1_m55310681003178c7.addActivityAndRemoveMemoryWhenStopped(
         Activity.FIGHT,
         10,
         ImmutableList.of(
            StopAttackingIfTargetInvalid.create(
               (arg1_m4c7f955da4aec18b, arg2_m4c7f955da4aec18b) -> !isNearestValidAttackTarget(
                  arg1_m4c7f955da4aec18b, arg0_m55310681003178c7, arg2_m4c7f955da4aec18b
               )
            ),
            BehaviorBuilder.triggerIf(PiglinAi::hasCrossbow, BackUpIfTooClose.create(5, 0.75F)),
            SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0F),
            MeleeAttack.create(20),
            new CrossbowAttack<Piglin, LivingEntity>(),
            RememberIfHoglinWasKilled.create(),
            EraseMemoryIf.create(PiglinAi::isNearZombified, MemoryModuleType.ATTACK_TARGET)
         ),
         MemoryModuleType.ATTACK_TARGET
      );
   }

   private static ItemStack removeOneItemFromItemEntity(ItemEntity arg0_m1d26fc59416dd9e9) {
      ItemStack local1_1_m1d26fc59416dd9e9 = arg0_m1d26fc59416dd9e9.getItem();
      ItemStack local2_2_m1d26fc59416dd9e9 = local1_1_m1d26fc59416dd9e9.split(1);
      if (local1_1_m1d26fc59416dd9e9.isEmpty()) {
         arg0_m1d26fc59416dd9e9.discard();
      } else {
         arg0_m1d26fc59416dd9e9.setItem(local1_1_m1d26fc59416dd9e9);
      }

      return local2_2_m1d26fc59416dd9e9;
   }

   private static boolean wantsToDance(LivingEntity arg0_md972079a2081c8b1, LivingEntity arg1_md972079a2081c8b1) {
      return arg1_md972079a2081c8b1.getType() != EntityType.HOGLIN
         ? false
         : RandomSource.create(arg0_md972079a2081c8b1.level().getGameTime()).nextFloat() < 0.1F;
   }

   private static ImmutableList<Pair<OneShot<LivingEntity>, Integer>> createLookBehaviors() {
      return ImmutableList.of(
         Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0F), 1),
         Pair.of(SetEntityLookTarget.create(EntityType.PIGLIN, 8.0F), 1),
         Pair.of(SetEntityLookTarget.create(8.0F), 1)
      );
   }

   public static InteractionResult mobInteract(
      ServerLevel arg0_mba5ad95688a84a15, Piglin arg1_mba5ad95688a84a15, Player arg2_mba5ad95688a84a15, InteractionHand arg3_mba5ad95688a84a15
   ) {
      ItemStack local4_1_mba5ad95688a84a15 = arg2_mba5ad95688a84a15.getItemInHand(arg3_mba5ad95688a84a15);
      if (canAdmire(arg1_mba5ad95688a84a15, local4_1_mba5ad95688a84a15)) {
         ItemStack local5_2_mba5ad95688a84a15 = local4_1_mba5ad95688a84a15.consumeAndReturn(1, arg2_mba5ad95688a84a15);
         holdInOffhand(arg0_mba5ad95688a84a15, arg1_mba5ad95688a84a15, local5_2_mba5ad95688a84a15);
         admireGoldItem(arg1_mba5ad95688a84a15);
         stopWalking(arg1_mba5ad95688a84a15);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   protected static boolean canAdmire(Piglin arg0_mbad29664603d7044, ItemStack arg1_mbad29664603d7044) {
      return !isAdmiringDisabled(arg0_mbad29664603d7044)
         && !isAdmiringItem(arg0_mbad29664603d7044)
         && arg0_mbad29664603d7044.isAdult()
         && isBarterCurrency(arg1_mbad29664603d7044);
   }

   private static boolean wantsToStopRiding(Piglin arg0_m6b92659308cf03c8, Entity arg1_m6b92659308cf03c8) {
      return arg1_m6b92659308cf03c8 instanceof Mob local2_1_m6b92659308cf03c8
         ? !local2_1_m6b92659308cf03c8.isBaby()
            || !local2_1_m6b92659308cf03c8.isAlive()
            || wasHurtRecently(arg0_m6b92659308cf03c8)
            || wasHurtRecently(local2_1_m6b92659308cf03c8)
            || local2_1_m6b92659308cf03c8 instanceof Piglin && local2_1_m6b92659308cf03c8.getVehicle() == null
         : false;
   }

   public static boolean isZombified(EntityType<?> arg0_m8daf6f1f7a169e57) {
      return arg0_m8daf6f1f7a169e57 == EntityType.ZOMBIFIED_PIGLIN || arg0_m8daf6f1f7a169e57 == EntityType.ZOGLIN;
   }

   private static void initRetreatActivity(Brain<Piglin> arg0_m8b6e5a9af3084139) {
      arg0_m8b6e5a9af3084139.addActivityAndRemoveMemoryWhenStopped(
         Activity.AVOID,
         10,
         ImmutableList.of(
            SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, 1.0F, 12, true),
            createIdleLookBehaviors(),
            createIdleMovementBehaviors(),
            EraseMemoryIf.<Piglin>create(PiglinAi::wantsToStopFleeing, MemoryModuleType.AVOID_TARGET)
         ),
         MemoryModuleType.AVOID_TARGET
      );
   }
}
