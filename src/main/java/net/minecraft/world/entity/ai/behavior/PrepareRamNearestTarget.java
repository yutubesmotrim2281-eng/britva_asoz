package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

public class PrepareRamNearestTarget<E extends PathfinderMob> extends Behavior<E> {
   public static final int TIME_OUT_DURATION = 160;
   private final ToIntFunction<E> getCooldownOnFail;
   private final int minRamDistance;
   private final int maxRamDistance;
   private final float walkSpeed;
   private final TargetingConditions ramTargeting;
   private final int ramPrepareTime;
   private final Function<E, SoundEvent> getPrepareRamSound;
   private Optional<Long> reachedRamPositionTimestamp = Optional.empty();
   private Optional<PrepareRamNearestTarget.RamCandidate> ramCandidate = Optional.empty();

   protected void stop(ServerLevel arg0_m7afa45ff880da334, E arg1_m7afa45ff880da334, long arg2_m7afa45ff880da334) {
      Brain<?> local5_1_m7afa45ff880da334 = arg1_m7afa45ff880da334.getBrain();
      if (!local5_1_m7afa45ff880da334.hasMemoryValue(MemoryModuleType.RAM_TARGET)) {
         arg0_m7afa45ff880da334.broadcastEntityEvent(arg1_m7afa45ff880da334, (byte)59);
         local5_1_m7afa45ff880da334.setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, this.getCooldownOnFail.applyAsInt(arg1_m7afa45ff880da334));
      }
   }

   private Vec3 getEdgeOfBlock(BlockPos arg0_mb44ce99ba48de0a9, BlockPos arg1_mb44ce99ba48de0a9) {
      double local3_1_mb44ce99ba48de0a9 = 0.5;
      double local5_2_mb44ce99ba48de0a9 = 0.5 * Mth.sign(arg1_mb44ce99ba48de0a9.getX() - arg0_mb44ce99ba48de0a9.getX());
      double local7_3_mb44ce99ba48de0a9 = 0.5 * Mth.sign(arg1_mb44ce99ba48de0a9.getZ() - arg0_mb44ce99ba48de0a9.getZ());
      return Vec3.atBottomCenterOf(arg1_mb44ce99ba48de0a9).add(local5_2_mb44ce99ba48de0a9, 0.0, local7_3_mb44ce99ba48de0a9);
   }

   private Optional<BlockPos> calculateRammingStartPosition(PathfinderMob arg0_m1117ef8b7b1b48fc, LivingEntity arg1_m1117ef8b7b1b48fc) {
      BlockPos local3_1_m1117ef8b7b1b48fc = arg1_m1117ef8b7b1b48fc.blockPosition();
      if (!this.isWalkableBlock(arg0_m1117ef8b7b1b48fc, local3_1_m1117ef8b7b1b48fc)) {
         return Optional.empty();
      }

      List<BlockPos> local4_3_m1117ef8b7b1b48fc = Lists.newArrayList();
      BlockPos.MutableBlockPos local5_4_m1117ef8b7b1b48fc = local3_1_m1117ef8b7b1b48fc.mutable();

      for (Direction local7_6_m1117ef8b7b1b48fc : Direction.Plane.HORIZONTAL) {
         local5_4_m1117ef8b7b1b48fc.set(local3_1_m1117ef8b7b1b48fc);

         for (int local8_7_m1117ef8b7b1b48fc = 0; local8_7_m1117ef8b7b1b48fc < this.maxRamDistance; local8_7_m1117ef8b7b1b48fc++) {
            if (!this.isWalkableBlock(arg0_m1117ef8b7b1b48fc, local5_4_m1117ef8b7b1b48fc.move(local7_6_m1117ef8b7b1b48fc))) {
               local5_4_m1117ef8b7b1b48fc.move(local7_6_m1117ef8b7b1b48fc.getOpposite());
               break;
            }
         }

         if (local5_4_m1117ef8b7b1b48fc.distManhattan(local3_1_m1117ef8b7b1b48fc) >= this.minRamDistance) {
            local4_3_m1117ef8b7b1b48fc.add(local5_4_m1117ef8b7b1b48fc.immutable());
         }
      }

      PathNavigation local6_12_m1117ef8b7b1b48fc = arg0_m1117ef8b7b1b48fc.getNavigation();
      return local4_3_m1117ef8b7b1b48fc.stream()
         .sorted(Comparator.comparingDouble(arg0_m1117ef8b7b1b48fc.blockPosition()::distSqr))
         .filter(arg1_m8366b68dcb1ff735 -> {
            Path local2_1_m8366b68dcb1ff735 = local6_12_m1117ef8b7b1b48fc.createPath(arg1_m8366b68dcb1ff735, 0);
            return local2_1_m8366b68dcb1ff735 != null && local2_1_m8366b68dcb1ff735.canReach();
         })
         .findFirst();
   }

   protected void start(ServerLevel arg0_mf27f093e24a121c4, PathfinderMob arg1_mf27f093e24a121c4, long arg2_mf27f093e24a121c4) {
      Brain<?> local5_1_mf27f093e24a121c4 = arg1_mf27f093e24a121c4.getBrain();
      local5_1_mf27f093e24a121c4.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
         .flatMap(
            arg2_mb189699f9623a92a -> arg2_mb189699f9623a92a.findClosest(
               arg2_m1efbeb503157e5de -> this.ramTargeting.test(arg0_mf27f093e24a121c4, arg1_mf27f093e24a121c4, arg2_m1efbeb503157e5de)
            )
         )
         .ifPresent(arg1_mf6c27443f459eaaa -> this.chooseRamPosition(arg1_mf27f093e24a121c4, arg1_mf6c27443f459eaaa));
   }

   private boolean isWalkableBlock(PathfinderMob arg0_ma006b8500a4d306e, BlockPos arg1_ma006b8500a4d306e) {
      return arg0_ma006b8500a4d306e.getNavigation().isStableDestination(arg1_ma006b8500a4d306e)
         && arg0_ma006b8500a4d306e.getPathfindingMalus(WalkNodeEvaluator.getPathTypeStatic(arg0_ma006b8500a4d306e, arg1_ma006b8500a4d306e)) == 0.0F;
   }

   protected void tick(ServerLevel arg0_m66ab441330aba487, E arg1_m66ab441330aba487, long arg2_m66ab441330aba487) {
      if (!this.ramCandidate.isEmpty()) {
         arg1_m66ab441330aba487.getBrain()
            .setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.ramCandidate.get().getStartPosition(), this.walkSpeed, 0));
         arg1_m66ab441330aba487.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(this.ramCandidate.get().getTarget(), true));
         boolean local5_3_m66ab441330aba487 = !this.ramCandidate.get().getTarget().blockPosition().equals(this.ramCandidate.get().getTargetPosition());
         if (local5_3_m66ab441330aba487) {
            arg0_m66ab441330aba487.broadcastEntityEvent(arg1_m66ab441330aba487, (byte)59);
            arg1_m66ab441330aba487.getNavigation().stop();
            this.chooseRamPosition(arg1_m66ab441330aba487, this.ramCandidate.get().target);
         } else {
            BlockPos local6_5_m66ab441330aba487 = arg1_m66ab441330aba487.blockPosition();
            if (local6_5_m66ab441330aba487.equals(this.ramCandidate.get().getStartPosition())) {
               arg0_m66ab441330aba487.broadcastEntityEvent(arg1_m66ab441330aba487, (byte)58);
               if (this.reachedRamPositionTimestamp.isEmpty()) {
                  this.reachedRamPositionTimestamp = Optional.of(arg2_m66ab441330aba487);
               }

               if (arg2_m66ab441330aba487 - this.reachedRamPositionTimestamp.get() >= this.ramPrepareTime) {
                  arg1_m66ab441330aba487.getBrain()
                     .setMemory(MemoryModuleType.RAM_TARGET, this.getEdgeOfBlock(local6_5_m66ab441330aba487, this.ramCandidate.get().getTargetPosition()));
                  arg0_m66ab441330aba487.playSound(
                     null,
                     arg1_m66ab441330aba487,
                     this.getPrepareRamSound.apply(arg1_m66ab441330aba487),
                     SoundSource.NEUTRAL,
                     1.0F,
                     arg1_m66ab441330aba487.getVoicePitch()
                  );
                  this.ramCandidate = Optional.empty();
               }
            }
         }
      }
   }

   private void chooseRamPosition(PathfinderMob arg0_m062bf4eb69aed78a, LivingEntity arg1_m062bf4eb69aed78a) {
      this.reachedRamPositionTimestamp = Optional.empty();
      this.ramCandidate = this.calculateRammingStartPosition(arg0_m062bf4eb69aed78a, arg1_m062bf4eb69aed78a)
         .map(
            arg1_m092cd49d8541efed -> new PrepareRamNearestTarget.RamCandidate(
               arg1_m092cd49d8541efed, arg1_m062bf4eb69aed78a.blockPosition(), arg1_m062bf4eb69aed78a
            )
         );
   }

   protected boolean canStillUse(ServerLevel arg0_m744928221bd6da2b, PathfinderMob arg1_m744928221bd6da2b, long arg2_m744928221bd6da2b) {
      return this.ramCandidate.isPresent() && this.ramCandidate.get().getTarget().isAlive();
   }

   public PrepareRamNearestTarget(
      ToIntFunction<E> arg0_m81455718e6dd9d88,
      int arg1_m81455718e6dd9d88,
      int arg2_m81455718e6dd9d88,
      float arg3_m81455718e6dd9d88,
      TargetingConditions arg4_m81455718e6dd9d88,
      int arg5_m81455718e6dd9d88,
      Function<E, SoundEvent> arg6_m81455718e6dd9d88
   ) {
      super(
         ImmutableMap.of(
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.RAM_COOLDOWN_TICKS,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.RAM_TARGET,
            MemoryStatus.VALUE_ABSENT
         ),
         160
      );
      this.getCooldownOnFail = arg0_m81455718e6dd9d88;
      this.minRamDistance = arg1_m81455718e6dd9d88;
      this.maxRamDistance = arg2_m81455718e6dd9d88;
      this.walkSpeed = arg3_m81455718e6dd9d88;
      this.ramTargeting = arg4_m81455718e6dd9d88;
      this.ramPrepareTime = arg5_m81455718e6dd9d88;
      this.getPrepareRamSound = arg6_m81455718e6dd9d88;
   }

   public static class RamCandidate {
      private final BlockPos startPosition;
      private final BlockPos targetPosition;
      final LivingEntity target;

      public BlockPos getTargetPosition() {
         return this.targetPosition;
      }

      public LivingEntity getTarget() {
         return this.target;
      }

      public BlockPos getStartPosition() {
         return this.startPosition;
      }

      public RamCandidate(BlockPos var1, BlockPos var2, LivingEntity var3) {
         this.startPosition = var1;
         this.targetPosition = var2;
         this.target = var3;
      }
   }
}
