package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.ai.behavior.UpdateActivityFromSchedule;
import net.minecraft.world.entity.ai.behavior.SetRaidStatus;
import net.minecraft.world.entity.ai.behavior.ResetRaidStatus;
import net.minecraft.world.entity.ai.behavior.WakeUp;

public class VillagerGoalPackages {
   private static final float STROLL_SPEED_MODIFIER = 0.4F;
   public static final int INTERACT_DIST_SQR = 5;
   public static final int INTERACT_WALKUP_DIST = 2;
   public static final float INTERACT_SPEED_MODIFIER = 0.5F;

   private static Pair<Integer, BehaviorControl<LivingEntity>> getFullLookBehavior() {
      return Pair.of(
         5,
         new RunOne<>(
            ImmutableList.of(
               Pair.of(SetEntityLookTarget.create(EntityType.CAT, 8.0F), 8),
               Pair.of(SetEntityLookTarget.create(EntityType.VILLAGER, 8.0F), 2),
               Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0F), 2),
               Pair.of(SetEntityLookTarget.create(MobCategory.CREATURE, 8.0F), 1),
               Pair.of(SetEntityLookTarget.create(MobCategory.WATER_CREATURE, 8.0F), 1),
               Pair.of(SetEntityLookTarget.create(MobCategory.AXOLOTLS, 8.0F), 1),
               Pair.of(SetEntityLookTarget.create(MobCategory.UNDERGROUND_WATER_CREATURE, 8.0F), 1),
               Pair.of(SetEntityLookTarget.create(MobCategory.WATER_AMBIENT, 8.0F), 1),
               Pair.of(SetEntityLookTarget.create(MobCategory.MONSTER, 8.0F), 1),
               Pair.of(new DoNothing(30, 60), 2)
            )
         )
      );
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getPlayPackage(float arg0_m70f63ee4d02e1efe) {
      return ImmutableList.of(
         Pair.of(0, new MoveToTargetSink(80, 120)),
         getFullLookBehavior(),
         Pair.of(5, PlayTagWithOtherKids.create()),
         Pair.of(
            5,
            new RunOne<>(
               ImmutableMap.of(MemoryModuleType.VISIBLE_VILLAGER_BABIES, MemoryStatus.VALUE_ABSENT),
               ImmutableList.of(
                  Pair.of(InteractWith.of(EntityType.VILLAGER, 8, MemoryModuleType.INTERACTION_TARGET, arg0_m70f63ee4d02e1efe, 2), 2),
                  Pair.of(InteractWith.of(EntityType.CAT, 8, MemoryModuleType.INTERACTION_TARGET, arg0_m70f63ee4d02e1efe, 2), 1),
                  Pair.of(VillageBoundRandomStroll.create(arg0_m70f63ee4d02e1efe), 1),
                  Pair.of(SetWalkTargetFromLookTarget.create(arg0_m70f63ee4d02e1efe, 2), 1),
                  Pair.of(new JumpOnBed(arg0_m70f63ee4d02e1efe), 2),
                  Pair.of(new DoNothing(20, 40), 2)
               )
            )
         ),
         Pair.of(99, net.minecraft.world.entity.ai.behavior.UpdateActivityFromSchedule.create())
      );
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getHidePackage(
      VillagerProfession arg0_m7a85dadcf0e8aaa3, float arg1_m7a85dadcf0e8aaa3
   ) {
      int local2_1_m7a85dadcf0e8aaa3 = 2;
      return ImmutableList.of(
         Pair.of(0, SetHiddenState.create(15, 3)), Pair.of(1, LocateHidingPlace.create(32, arg1_m7a85dadcf0e8aaa3 * 1.25F, 2)), getMinimalLookBehavior()
      );
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getRaidPackage(
      VillagerProfession arg0_m0cea1d84f406acfc, float arg1_m0cea1d84f406acfc
   ) {
      return ImmutableList.of(
         Pair.of(
            0,
            BehaviorBuilder.sequence(
               BehaviorBuilder.triggerIf(VillagerGoalPackages::raidExistsAndNotVictory),
               TriggerGate.triggerOneShuffled(
                  ImmutableList.of(
                     Pair.of(MoveToSkySeeingSpot.create(arg1_m0cea1d84f406acfc), 5), Pair.of(VillageBoundRandomStroll.create(arg1_m0cea1d84f406acfc * 1.1F), 2)
                  )
               )
            )
         ),
         Pair.of(0, new CelebrateVillagersSurvivedRaid(600, 600)),
         Pair.of(
            2,
            BehaviorBuilder.sequence(
               BehaviorBuilder.triggerIf(VillagerGoalPackages::raidExistsAndActive), LocateHidingPlace.create(24, arg1_m0cea1d84f406acfc * 1.4F, 1)
            )
         ),
         getMinimalLookBehavior(),
         Pair.of(99, net.minecraft.world.entity.ai.behavior.ResetRaidStatus.create())
      );
   }

   private static boolean validateBedPoi(ServerLevel arg0_m1238846c1fae2f1b, BlockPos arg1_m1238846c1fae2f1b) {
      BlockState local2_1_m1238846c1fae2f1b = arg0_m1238846c1fae2f1b.getBlockState(arg1_m1238846c1fae2f1b);
      return local2_1_m1238846c1fae2f1b.is(BlockTags.BEDS) && !local2_1_m1238846c1fae2f1b.getValue(BedBlock.OCCUPIED);
   }

   private static boolean raidExistsAndActive(ServerLevel arg0_m138687db23164061, LivingEntity arg1_m138687db23164061) {
      Raid local2_1_m138687db23164061 = arg0_m138687db23164061.getRaidAt(arg1_m138687db23164061.blockPosition());
      return local2_1_m138687db23164061 != null
         && local2_1_m138687db23164061.isActive()
         && !local2_1_m138687db23164061.isVictory()
         && !local2_1_m138687db23164061.isLoss();
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getRestPackage(
      VillagerProfession arg0_mec81b2462c9f0ed2, float arg1_mec81b2462c9f0ed2
   ) {
      return ImmutableList.of(
         Pair.of(2, SetWalkTargetFromBlockMemory.create(MemoryModuleType.HOME, arg1_mec81b2462c9f0ed2, 1, 150, 1200)),
         Pair.of(3, ValidateNearbyPoi.create(arg0_m7a4a7ff86c9c1125 -> arg0_m7a4a7ff86c9c1125.is(PoiTypes.HOME), MemoryModuleType.HOME)),
         Pair.of(3, new SleepInBed()),
         Pair.of(
            5,
            new RunOne<>(
               ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.VALUE_ABSENT),
               ImmutableList.of(
                  Pair.of(SetClosestHomeAsWalkTarget.create(arg1_mec81b2462c9f0ed2), 1),
                  Pair.of(InsideBrownianWalk.create(arg1_mec81b2462c9f0ed2), 4),
                  Pair.of(GoToClosestVillage.create(arg1_mec81b2462c9f0ed2, 4), 2),
                  Pair.of(new DoNothing(20, 40), 2)
               )
            )
         ),
         getMinimalLookBehavior(),
         Pair.of(99, net.minecraft.world.entity.ai.behavior.UpdateActivityFromSchedule.create())
      );
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getMeetPackage(
      VillagerProfession arg0_m5d1ff075136ed730, float arg1_m5d1ff075136ed730
   ) {
      return ImmutableList.of(
         Pair.of(
            2,
            TriggerGate.triggerOneShuffled(
               ImmutableList.of(Pair.of(StrollAroundPoi.create(MemoryModuleType.MEETING_POINT, 0.4F, 40), 2), Pair.of(SocializeAtBell.create(), 2))
            )
         ),
         Pair.of(10, new ShowTradesToPlayer(400, 1600)),
         Pair.of(10, SetLookAndInteract.create(EntityType.PLAYER, 4)),
         Pair.of(2, SetWalkTargetFromBlockMemory.create(MemoryModuleType.MEETING_POINT, arg1_m5d1ff075136ed730, 6, 100, 200)),
         Pair.of(3, new GiveGiftToHero(100)),
         Pair.of(3, ValidateNearbyPoi.create(arg0_mfe08103d8a2a3447 -> arg0_mfe08103d8a2a3447.is(PoiTypes.MEETING), MemoryModuleType.MEETING_POINT)),
         Pair.of(
            3,
            new GateBehavior<>(
               ImmutableMap.of(),
               ImmutableSet.of(MemoryModuleType.INTERACTION_TARGET),
               GateBehavior.OrderPolicy.ORDERED,
               GateBehavior.RunningPolicy.RUN_ONE,
               ImmutableList.of(Pair.of(new TradeWithVillager(), 1))
            )
         ),
         getFullLookBehavior(),
         Pair.of(99, net.minecraft.world.entity.ai.behavior.UpdateActivityFromSchedule.create())
      );
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getPreRaidPackage(
      VillagerProfession arg0_m36b30d3711b8488e, float arg1_m36b30d3711b8488e
   ) {
      return ImmutableList.of(
         Pair.of(0, RingBell.create()),
         Pair.of(
            0,
            TriggerGate.triggerOneShuffled(
               ImmutableList.of(
                  Pair.of(SetWalkTargetFromBlockMemory.create(MemoryModuleType.MEETING_POINT, arg1_m36b30d3711b8488e * 1.5F, 2, 150, 200), 6),
                  Pair.of(VillageBoundRandomStroll.create(arg1_m36b30d3711b8488e * 1.5F), 2)
               )
            )
         ),
         getMinimalLookBehavior(),
         Pair.of(99, net.minecraft.world.entity.ai.behavior.ResetRaidStatus.create())
      );
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getCorePackage(
      VillagerProfession arg0_m3b43af3f0c4d858c, float arg1_m3b43af3f0c4d858c
   ) {
      return ImmutableList.of(
         Pair.of(0, new Swim<>(0.8F)),
         Pair.of(0, InteractWithDoor.create()),
         Pair.of(0, new LookAtTargetSink(45, 90)),
         Pair.of(0, new VillagerPanicTrigger()),
         Pair.of(0, net.minecraft.world.entity.ai.behavior.WakeUp.create()),
         Pair.of(0, ReactToBell.create()),
         Pair.of(0, net.minecraft.world.entity.ai.behavior.SetRaidStatus.create()),
         Pair.of(0, ValidateNearbyPoi.create(arg0_m3b43af3f0c4d858c.heldJobSite(), MemoryModuleType.JOB_SITE)),
         Pair.of(0, ValidateNearbyPoi.create(arg0_m3b43af3f0c4d858c.acquirableJobSite(), MemoryModuleType.POTENTIAL_JOB_SITE)),
         Pair.of(1, new MoveToTargetSink()),
         Pair.of(2, PoiCompetitorScan.create()),
         Pair.of(3, new LookAndFollowTradingPlayerSink(arg1_m3b43af3f0c4d858c)),
         Pair.of(5, GoToWantedItem.create(arg1_m3b43af3f0c4d858c, false, 4)),
         Pair.of(
            6,
            AcquirePoi.create(
               arg0_m3b43af3f0c4d858c.acquirableJobSite(),
               MemoryModuleType.JOB_SITE,
               MemoryModuleType.POTENTIAL_JOB_SITE,
               true,
               Optional.empty(),
               (arg0_mb98643e8f222f86c, arg1_mb98643e8f222f86c) -> true
            )
         ),
         Pair.of(7, new GoToPotentialJobSite(arg1_m3b43af3f0c4d858c)),
         Pair.of(8, YieldJobSite.create(arg1_m3b43af3f0c4d858c)),
         Pair.of(
            10,
            AcquirePoi.create(
               arg0_m98e652579d571661 -> arg0_m98e652579d571661.is(PoiTypes.HOME),
               MemoryModuleType.HOME,
               false,
               Optional.of((byte)14),
               VillagerGoalPackages::validateBedPoi
            )
         ),
         Pair.of(
            10,
            AcquirePoi.create(
               arg0_mca683176c12c2ba1 -> arg0_mca683176c12c2ba1.is(PoiTypes.MEETING), MemoryModuleType.MEETING_POINT, true, Optional.of((byte)14)
            )
         ),
         Pair.of(10, AssignProfessionFromJobSite.create()),
         Pair.of(10, ResetProfession.create())
      );
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getIdlePackage(
      VillagerProfession arg0_m20103302911a20ab, float arg1_m20103302911a20ab
   ) {
      return ImmutableList.of(
         Pair.of(
            2,
            new RunOne<>(
               ImmutableList.of(
                  Pair.of(InteractWith.of(EntityType.VILLAGER, 8, MemoryModuleType.INTERACTION_TARGET, arg1_m20103302911a20ab, 2), 2),
                  Pair.of(
                     InteractWith.of(
                        EntityType.VILLAGER, 8, AgeableMob::canBreed, AgeableMob::canBreed, MemoryModuleType.BREED_TARGET, arg1_m20103302911a20ab, 2
                     ),
                     1
                  ),
                  Pair.of(InteractWith.of(EntityType.CAT, 8, MemoryModuleType.INTERACTION_TARGET, arg1_m20103302911a20ab, 2), 1),
                  Pair.of(VillageBoundRandomStroll.create(arg1_m20103302911a20ab), 1),
                  Pair.of(SetWalkTargetFromLookTarget.create(arg1_m20103302911a20ab, 2), 1),
                  Pair.of(new JumpOnBed(arg1_m20103302911a20ab), 1),
                  Pair.of(new DoNothing(30, 60), 1)
               )
            )
         ),
         Pair.of(3, new GiveGiftToHero(100)),
         Pair.of(3, SetLookAndInteract.create(EntityType.PLAYER, 4)),
         Pair.of(3, new ShowTradesToPlayer(400, 1600)),
         Pair.of(
            3,
            new GateBehavior<>(
               ImmutableMap.of(),
               ImmutableSet.of(MemoryModuleType.INTERACTION_TARGET),
               GateBehavior.OrderPolicy.ORDERED,
               GateBehavior.RunningPolicy.RUN_ONE,
               ImmutableList.of(Pair.of(new TradeWithVillager(), 1))
            )
         ),
         Pair.of(
            3,
            new GateBehavior<>(
               ImmutableMap.of(),
               ImmutableSet.of(MemoryModuleType.BREED_TARGET),
               GateBehavior.OrderPolicy.ORDERED,
               GateBehavior.RunningPolicy.RUN_ONE,
               ImmutableList.of(Pair.of(new VillagerMakeLove(), 1))
            )
         ),
         getFullLookBehavior(),
         Pair.of(99, net.minecraft.world.entity.ai.behavior.UpdateActivityFromSchedule.create())
      );
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getWorkPackage(
      VillagerProfession arg0_mcb84398624df72a4, float arg1_mcb84398624df72a4
   ) {
      WorkAtPoi local2_1_mcb84398624df72a4;
      if (arg0_mcb84398624df72a4 == VillagerProfession.FARMER) {
         local2_1_mcb84398624df72a4 = new WorkAtComposter();
      } else {
         local2_1_mcb84398624df72a4 = new WorkAtPoi();
      }

      return ImmutableList.of(
         getMinimalLookBehavior(),
         Pair.of(
            5,
            new RunOne<>(
               ImmutableList.of(
                  Pair.of(local2_1_mcb84398624df72a4, 7),
                  Pair.of(StrollAroundPoi.create(MemoryModuleType.JOB_SITE, 0.4F, 4), 2),
                  Pair.of(StrollToPoi.create(MemoryModuleType.JOB_SITE, 0.4F, 1, 10), 5),
                  Pair.of(StrollToPoiList.create(MemoryModuleType.SECONDARY_JOB_SITE, arg1_mcb84398624df72a4, 1, 6, MemoryModuleType.JOB_SITE), 5),
                  Pair.of(new HarvestFarmland(), arg0_mcb84398624df72a4 == VillagerProfession.FARMER ? 2 : 5),
                  Pair.of(new UseBonemeal(), arg0_mcb84398624df72a4 == VillagerProfession.FARMER ? 4 : 7)
               )
            )
         ),
         Pair.of(10, new ShowTradesToPlayer(400, 1600)),
         Pair.of(10, SetLookAndInteract.create(EntityType.PLAYER, 4)),
         Pair.of(2, SetWalkTargetFromBlockMemory.create(MemoryModuleType.JOB_SITE, arg1_mcb84398624df72a4, 9, 100, 1200)),
         Pair.of(3, new GiveGiftToHero(100)),
         Pair.of(99, net.minecraft.world.entity.ai.behavior.UpdateActivityFromSchedule.create())
      );
   }

   private static Pair<Integer, BehaviorControl<LivingEntity>> getMinimalLookBehavior() {
      return Pair.of(
         5,
         new RunOne<>(
            ImmutableList.of(
               Pair.of(SetEntityLookTarget.create(EntityType.VILLAGER, 8.0F), 2),
               Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0F), 2),
               Pair.of(new DoNothing(30, 60), 8)
            )
         )
      );
   }

   private static boolean raidExistsAndNotVictory(ServerLevel arg0_mc796a454ecf2686d, LivingEntity arg1_mc796a454ecf2686d) {
      Raid local2_1_mc796a454ecf2686d = arg0_mc796a454ecf2686d.getRaidAt(arg1_mc796a454ecf2686d.blockPosition());
      return local2_1_mc796a454ecf2686d != null && local2_1_mc796a454ecf2686d.isVictory();
   }

   public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getPanicPackage(
      VillagerProfession arg0_m92d15ebaf2be3b54, float arg1_m92d15ebaf2be3b54
   ) {
      float local2_1_m92d15ebaf2be3b54 = arg1_m92d15ebaf2be3b54 * 1.5F;
      return ImmutableList.of(
         Pair.of(0, VillagerCalmDown.create()),
         Pair.of(1, SetWalkTargetAwayFrom.entity(MemoryModuleType.NEAREST_HOSTILE, local2_1_m92d15ebaf2be3b54, 6, false)),
         Pair.of(1, SetWalkTargetAwayFrom.entity(MemoryModuleType.HURT_BY_ENTITY, local2_1_m92d15ebaf2be3b54, 6, false)),
         Pair.of(3, VillageBoundRandomStroll.create(local2_1_m92d15ebaf2be3b54, 2, 2)),
         getMinimalLookBehavior()
      );
   }
}
