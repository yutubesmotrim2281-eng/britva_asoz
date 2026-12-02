package net.minecraft.world.entity.ai.navigation;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class PathNavigation {
   private static final int MAX_TIME_RECOMPUTE = 20;
   private static final int STUCK_CHECK_INTERVAL = 100;
   private static final float STUCK_THRESHOLD_DISTANCE_FACTOR = 0.25F;
   protected final Mob mob;
   protected final Level level;
   @Nullable
   protected Path path;
   protected double speedModifier;
   protected int tick;
   protected int lastStuckCheck;
   protected Vec3 lastStuckCheckPos = Vec3.ZERO;
   protected Vec3i timeoutCachedNode = Vec3i.ZERO;
   protected long timeoutTimer;
   protected long lastTimeoutCheck;
   protected double timeoutLimit;
   protected float maxDistanceToWaypoint = 0.5F;
   protected boolean hasDelayedRecomputation;
   protected long timeLastRecompute;
   protected NodeEvaluator nodeEvaluator;
   @Nullable
   private BlockPos targetPos;
   private int reachRange;
   private float maxVisitedNodesMultiplier = 1.0F;
   private final PathFinder pathFinder;
   private boolean isStuck;
   private float requiredPathLength = 16.0F;

   public void setSpeedModifier(double arg0_meb771db04934bc2e) {
      this.speedModifier = arg0_meb771db04934bc2e;
   }

   @Nullable
   public Path createPath(BlockPos arg0_m1c05546e7f555d72, int arg1_m1c05546e7f555d72, int arg2_m1c05546e7f555d72) {
      return this.createPath(ImmutableSet.of(arg0_m1c05546e7f555d72), 8, false, arg1_m1c05546e7f555d72, arg2_m1c05546e7f555d72);
   }

   public float getMaxDistanceToWaypoint() {
      return this.maxDistanceToWaypoint;
   }

   public boolean canFloat() {
      return this.nodeEvaluator.canFloat();
   }

   @Nullable
   protected Path createPath(Set<BlockPos> arg0_mcfa38828d93dd710, int arg1_mcfa38828d93dd710, boolean arg2_mcfa38828d93dd710, int arg3_mcfa38828d93dd710) {
      return this.createPath(arg0_mcfa38828d93dd710, arg1_mcfa38828d93dd710, arg2_mcfa38828d93dd710, arg3_mcfa38828d93dd710, this.getMaxPathLength());
   }

   public PathNavigation(Mob arg0_mb8c88c15e96ce19b, Level arg1_mb8c88c15e96ce19b) {
      this.mob = arg0_mb8c88c15e96ce19b;
      this.level = arg1_mb8c88c15e96ce19b;
      this.pathFinder = this.createPathFinder(Mth.floor(arg0_mb8c88c15e96ce19b.getAttributeBaseValue(Attributes.FOLLOW_RANGE) * 16.0));
   }

   protected boolean canMoveDirectly(Vec3 arg0_m9ca37cea48c7e6b9, Vec3 arg1_m9ca37cea48c7e6b9) {
      return false;
   }

   protected double getGroundY(Vec3 arg0_m9cec0fe435cba316) {
      BlockPos local2_1_m9cec0fe435cba316 = BlockPos.containing(arg0_m9cec0fe435cba316);
      return this.level.getBlockState(local2_1_m9cec0fe435cba316.below()).isAir()
         ? arg0_m9cec0fe435cba316.y
         : WalkNodeEvaluator.getFloorLevel(this.level, local2_1_m9cec0fe435cba316);
   }

   public boolean isStableDestination(BlockPos arg0_m0cdb7485344be75d) {
      BlockPos local2_1_m0cdb7485344be75d = arg0_m0cdb7485344be75d.below();
      return this.level.getBlockState(local2_1_m0cdb7485344be75d).isSolidRender();
   }

   protected abstract Vec3 getTempMobPos();

   public void tick() {
      this.tick++;
      if (this.hasDelayedRecomputation) {
         this.recomputePath();
      }

      if (!this.isDone()) {
         if (this.canUpdatePath()) {
            this.followThePath();
         } else if (this.path != null && !this.path.isDone()) {
            Vec3 local1_3_mabce975f72b8ff1b = this.getTempMobPos();
            Vec3 local2_4_mabce975f72b8ff1b = this.path.getNextEntityPos(this.mob);
            if (local1_3_mabce975f72b8ff1b.y > local2_4_mabce975f72b8ff1b.y
               && !this.mob.onGround()
               && Mth.floor(local1_3_mabce975f72b8ff1b.x) == Mth.floor(local2_4_mabce975f72b8ff1b.x)
               && Mth.floor(local1_3_mabce975f72b8ff1b.z) == Mth.floor(local2_4_mabce975f72b8ff1b.z)) {
               this.path.advance();
            }
         }

         DebugPackets.sendPathFindingPacket(this.level, this.mob, this.path, this.maxDistanceToWaypoint);
         if (!this.isDone()) {
            Vec3 local1_6_mabce975f72b8ff1b = this.path.getNextEntityPos(this.mob);
            this.mob
               .getMoveControl()
               .setWantedPosition(local1_6_mabce975f72b8ff1b.x, this.getGroundY(local1_6_mabce975f72b8ff1b), local1_6_mabce975f72b8ff1b.z, this.speedModifier);
         }
      }
   }

   protected void trimPath() {
      if (this.path != null) {
         for (int local1_1_mca15e00cc685743c = 0; local1_1_mca15e00cc685743c < this.path.getNodeCount(); local1_1_mca15e00cc685743c++) {
            Node local2_2_mca15e00cc685743c = this.path.getNode(local1_1_mca15e00cc685743c);
            Node local3_5_mca15e00cc685743c = local1_1_mca15e00cc685743c + 1 < this.path.getNodeCount()
               ? this.path.getNode(local1_1_mca15e00cc685743c + 1)
               : null;
            BlockState local4_6_mca15e00cc685743c = this.level
               .getBlockState(new BlockPos(local2_2_mca15e00cc685743c.x, local2_2_mca15e00cc685743c.y, local2_2_mca15e00cc685743c.z));
            if (local4_6_mca15e00cc685743c.is(BlockTags.CAULDRONS)) {
               this.path
                  .replaceNode(
                     local1_1_mca15e00cc685743c,
                     local2_2_mca15e00cc685743c.cloneAndMove(local2_2_mca15e00cc685743c.x, local2_2_mca15e00cc685743c.y + 1, local2_2_mca15e00cc685743c.z)
                  );
               if (local3_5_mca15e00cc685743c != null && local2_2_mca15e00cc685743c.y >= local3_5_mca15e00cc685743c.y) {
                  this.path
                     .replaceNode(
                        local1_1_mca15e00cc685743c + 1,
                        local2_2_mca15e00cc685743c.cloneAndMove(local3_5_mca15e00cc685743c.x, local2_2_mca15e00cc685743c.y + 1, local3_5_mca15e00cc685743c.z)
                     );
               }
            }
         }
      }
   }

   @Nullable
   public Path createPath(Stream<BlockPos> arg0_mb4225cbb836c5f74, int arg1_mb4225cbb836c5f74) {
      return this.createPath(arg0_mb4225cbb836c5f74.collect(Collectors.toSet()), 8, false, arg1_mb4225cbb836c5f74);
   }

   protected void followThePath() {
      Vec3 local1_1_mf010aae8b5c9c567 = this.getTempMobPos();
      this.maxDistanceToWaypoint = this.mob.getBbWidth() > 0.75F ? this.mob.getBbWidth() / 2.0F : 0.75F - this.mob.getBbWidth() / 2.0F;
      Vec3i local2_4_mf010aae8b5c9c567 = this.path.getNextNodePos();
      double local3_5_mf010aae8b5c9c567 = Math.abs(this.mob.getX() - (local2_4_mf010aae8b5c9c567.getX() + 0.5));
      double local5_6_mf010aae8b5c9c567 = Math.abs(this.mob.getY() - local2_4_mf010aae8b5c9c567.getY());
      double local7_7_mf010aae8b5c9c567 = Math.abs(this.mob.getZ() - (local2_4_mf010aae8b5c9c567.getZ() + 0.5));
      boolean local9_10_mf010aae8b5c9c567 = local3_5_mf010aae8b5c9c567 < this.maxDistanceToWaypoint
         && local7_7_mf010aae8b5c9c567 < this.maxDistanceToWaypoint
         && local5_6_mf010aae8b5c9c567 < 1.0;
      if (local9_10_mf010aae8b5c9c567 || this.canCutCorner(this.path.getNextNode().type) && this.shouldTargetNextNodeInDirection(local1_1_mf010aae8b5c9c567)) {
         this.path.advance();
      }

      this.doStuckDetection(local1_1_mf010aae8b5c9c567);
   }

   public boolean moveTo(
      double arg0_m44723f62c0ec5b45, double arg1_m44723f62c0ec5b45, double arg2_m44723f62c0ec5b45, int arg3_m44723f62c0ec5b45, double arg4_m44723f62c0ec5b45
   ) {
      return this.moveTo(
         this.createPath(arg0_m44723f62c0ec5b45, arg1_m44723f62c0ec5b45, arg2_m44723f62c0ec5b45, arg3_m44723f62c0ec5b45), arg4_m44723f62c0ec5b45
      );
   }

   public boolean shouldRecomputePath(BlockPos arg0_m0586d5ea338a1483) {
      if (this.hasDelayedRecomputation) {
         return false;
      } else if (this.path != null && !this.path.isDone() && this.path.getNodeCount() != 0) {
         Node local2_2_m0586d5ea338a1483 = this.path.getEndNode();
         Vec3 local3_3_m0586d5ea338a1483 = new Vec3(
            (local2_2_m0586d5ea338a1483.x + this.mob.getX()) / 2.0,
            (local2_2_m0586d5ea338a1483.y + this.mob.getY()) / 2.0,
            (local2_2_m0586d5ea338a1483.z + this.mob.getZ()) / 2.0
         );
         return arg0_m0586d5ea338a1483.closerToCenterThan(local3_3_m0586d5ea338a1483, this.path.getNodeCount() - this.path.getNextNodeIndex());
      } else {
         return false;
      }
   }

   public NodeEvaluator getNodeEvaluator() {
      return this.nodeEvaluator;
   }

   protected abstract boolean canUpdatePath();

   public boolean isDone() {
      return this.path == null || this.path.isDone();
   }

   @Nullable
   public Path createPath(Set<BlockPos> arg0_m3ca80ebe3c0d8d25, int arg1_m3ca80ebe3c0d8d25) {
      return this.createPath(arg0_m3ca80ebe3c0d8d25, 8, false, arg1_m3ca80ebe3c0d8d25);
   }

   private void resetStuckTimeout() {
      this.timeoutCachedNode = Vec3i.ZERO;
      this.timeoutTimer = 0L;
      this.timeoutLimit = 0.0;
      this.isStuck = false;
   }

   @Nullable
   public final Path createPath(double arg0_mb2d1f7a648fc9850, double arg1_mb2d1f7a648fc9850, double arg2_mb2d1f7a648fc9850, int arg3_mb2d1f7a648fc9850) {
      return this.createPath(BlockPos.containing(arg0_mb2d1f7a648fc9850, arg1_mb2d1f7a648fc9850, arg2_mb2d1f7a648fc9850), arg3_mb2d1f7a648fc9850);
   }

   public void setMaxVisitedNodesMultiplier(float arg0_m8be5b527381cae01) {
      this.maxVisitedNodesMultiplier = arg0_m8be5b527381cae01;
   }

   private float getMaxPathLength() {
      return Math.max((float)this.mob.getAttributeValue(Attributes.FOLLOW_RANGE), this.requiredPathLength);
   }

   protected abstract PathFinder createPathFinder(int var1);

   private void timeoutPath() {
      this.resetStuckTimeout();
      this.stop();
   }

   public void resetMaxVisitedNodesMultiplier() {
      this.maxVisitedNodesMultiplier = 1.0F;
   }

   public void setRequiredPathLength(float arg0_m6315d799968340be) {
      this.requiredPathLength = arg0_m6315d799968340be;
      this.updatePathfinderMaxVisitedNodes();
   }

   public void setCanFloat(boolean arg0_mf3299ec724546a5f) {
      this.nodeEvaluator.setCanFloat(arg0_mf3299ec724546a5f);
   }

   @Nullable
   protected Path createPath(
      Set<BlockPos> arg0_ma7f617387fe6d32b,
      int arg1_ma7f617387fe6d32b,
      boolean arg2_ma7f617387fe6d32b,
      int arg3_ma7f617387fe6d32b,
      float arg4_ma7f617387fe6d32b
   ) {
      if (arg0_ma7f617387fe6d32b.isEmpty()) {
         return null;
      }

      if (this.mob.getY() < this.level.getMinY()) {
         return null;
      }

      if (!this.canUpdatePath()) {
         return null;
      }

      if (this.path != null && !this.path.isDone() && arg0_ma7f617387fe6d32b.contains(this.targetPos)) {
         return this.path;
      }

      ProfilerFiller local6_5_ma7f617387fe6d32b = Profiler.get();
      local6_5_ma7f617387fe6d32b.push("pathfind");
      BlockPos local7_8_ma7f617387fe6d32b = arg2_ma7f617387fe6d32b ? this.mob.blockPosition().above() : this.mob.blockPosition();
      int local8_9_ma7f617387fe6d32b = (int)(arg4_ma7f617387fe6d32b + arg1_ma7f617387fe6d32b);
      PathNavigationRegion local9_10_ma7f617387fe6d32b = new PathNavigationRegion(
         this.level,
         local7_8_ma7f617387fe6d32b.offset(-local8_9_ma7f617387fe6d32b, -local8_9_ma7f617387fe6d32b, -local8_9_ma7f617387fe6d32b),
         local7_8_ma7f617387fe6d32b.offset(local8_9_ma7f617387fe6d32b, local8_9_ma7f617387fe6d32b, local8_9_ma7f617387fe6d32b)
      );
      Path local10_11_ma7f617387fe6d32b = this.pathFinder
         .findPath(
            local9_10_ma7f617387fe6d32b, this.mob, arg0_ma7f617387fe6d32b, arg4_ma7f617387fe6d32b, arg3_ma7f617387fe6d32b, this.maxVisitedNodesMultiplier
         );
      local6_5_ma7f617387fe6d32b.pop();
      if (local10_11_ma7f617387fe6d32b != null && local10_11_ma7f617387fe6d32b.getTarget() != null) {
         this.targetPos = local10_11_ma7f617387fe6d32b.getTarget();
         this.reachRange = arg3_ma7f617387fe6d32b;
         this.resetStuckTimeout();
      }

      return local10_11_ma7f617387fe6d32b;
   }

   @Nullable
   public Path getPath() {
      return this.path;
   }

   public boolean isInProgress() {
      return !this.isDone();
   }

   private boolean shouldTargetNextNodeInDirection(Vec3 arg0_m0200dbad74a6750d) {
      if (this.path.getNextNodeIndex() + 1 >= this.path.getNodeCount()) {
         return false;
      }

      Vec3 local2_2_m0200dbad74a6750d = Vec3.atBottomCenterOf(this.path.getNextNodePos());
      if (!arg0_m0200dbad74a6750d.closerThan(local2_2_m0200dbad74a6750d, 2.0)) {
         return false;
      }

      if (this.canMoveDirectly(arg0_m0200dbad74a6750d, this.path.getNextEntityPos(this.mob))) {
         return true;
      }

      Vec3 local3_5_m0200dbad74a6750d = Vec3.atBottomCenterOf(this.path.getNodePos(this.path.getNextNodeIndex() + 1));
      Vec3 local4_6_m0200dbad74a6750d = local2_2_m0200dbad74a6750d.subtract(arg0_m0200dbad74a6750d);
      Vec3 local5_7_m0200dbad74a6750d = local3_5_m0200dbad74a6750d.subtract(arg0_m0200dbad74a6750d);
      double local6_8_m0200dbad74a6750d = local4_6_m0200dbad74a6750d.lengthSqr();
      double local8_9_m0200dbad74a6750d = local5_7_m0200dbad74a6750d.lengthSqr();
      boolean local10_12_m0200dbad74a6750d = local8_9_m0200dbad74a6750d < local6_8_m0200dbad74a6750d;
      boolean local11_15_m0200dbad74a6750d = local6_8_m0200dbad74a6750d < 0.5;
      if (!local10_12_m0200dbad74a6750d && !local11_15_m0200dbad74a6750d) {
         return false;
      }

      Vec3 local12_17_m0200dbad74a6750d = local4_6_m0200dbad74a6750d.normalize();
      Vec3 local13_18_m0200dbad74a6750d = local5_7_m0200dbad74a6750d.normalize();
      return local13_18_m0200dbad74a6750d.dot(local12_17_m0200dbad74a6750d) < 0.0;
   }

   protected static boolean isClearForMovementBetween(
      Mob arg0_m198e38c8421491ce, Vec3 arg1_m198e38c8421491ce, Vec3 arg2_m198e38c8421491ce, boolean arg3_m198e38c8421491ce
   ) {
      Vec3 local4_1_m198e38c8421491ce = new Vec3(
         arg2_m198e38c8421491ce.x, arg2_m198e38c8421491ce.y + arg0_m198e38c8421491ce.getBbHeight() * 0.5, arg2_m198e38c8421491ce.z
      );
      return arg0_m198e38c8421491ce.level()
            .clip(
               new ClipContext(
                  arg1_m198e38c8421491ce,
                  local4_1_m198e38c8421491ce,
                  ClipContext.Block.COLLIDER,
                  arg3_m198e38c8421491ce ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE,
                  arg0_m198e38c8421491ce
               )
            )
            .getType()
         == HitResult.Type.MISS;
   }

   public void recomputePath() {
      if (this.level.getGameTime() - this.timeLastRecompute > 20L) {
         if (this.targetPos != null) {
            this.path = null;
            this.path = this.createPath(this.targetPos, this.reachRange);
            this.timeLastRecompute = this.level.getGameTime();
            this.hasDelayedRecomputation = false;
         }
      } else {
         this.hasDelayedRecomputation = true;
      }
   }

   public boolean moveTo(Entity arg0_m10855e0ed4508772, double arg1_m10855e0ed4508772) {
      Path local4_1_m10855e0ed4508772 = this.createPath(arg0_m10855e0ed4508772, 1);
      return local4_1_m10855e0ed4508772 != null && this.moveTo(local4_1_m10855e0ed4508772, arg1_m10855e0ed4508772);
   }

   public void updatePathfinderMaxVisitedNodes() {
      int local1_1_m363ce05a2aa52e6f = Mth.floor(this.getMaxPathLength() * 16.0F);
      this.pathFinder.setMaxVisitedNodes(local1_1_m363ce05a2aa52e6f);
   }

   @Nullable
   public BlockPos getTargetPos() {
      return this.targetPos;
   }

   public void stop() {
      this.path = null;
   }

   protected void doStuckDetection(Vec3 arg0_ma6499a53fc3ff9bf) {
      if (this.tick - this.lastStuckCheck > 100) {
         float local2_3_ma6499a53fc3ff9bf = this.mob.getSpeed() >= 1.0F ? this.mob.getSpeed() : this.mob.getSpeed() * this.mob.getSpeed();
         float local3_4_ma6499a53fc3ff9bf = local2_3_ma6499a53fc3ff9bf * 100.0F * 0.25F;
         if (arg0_ma6499a53fc3ff9bf.distanceToSqr(this.lastStuckCheckPos) < local3_4_ma6499a53fc3ff9bf * local3_4_ma6499a53fc3ff9bf) {
            this.isStuck = true;
            this.stop();
         } else {
            this.isStuck = false;
         }

         this.lastStuckCheck = this.tick;
         this.lastStuckCheckPos = arg0_ma6499a53fc3ff9bf;
      }

      if (this.path != null && !this.path.isDone()) {
         Vec3i local2_8_ma6499a53fc3ff9bf = this.path.getNextNodePos();
         long local3_9_ma6499a53fc3ff9bf = this.level.getGameTime();
         if (local2_8_ma6499a53fc3ff9bf.equals(this.timeoutCachedNode)) {
            this.timeoutTimer = this.timeoutTimer + (local3_9_ma6499a53fc3ff9bf - this.lastTimeoutCheck);
         } else {
            this.timeoutCachedNode = local2_8_ma6499a53fc3ff9bf;
            double local5_11_ma6499a53fc3ff9bf = arg0_ma6499a53fc3ff9bf.distanceTo(Vec3.atBottomCenterOf(this.timeoutCachedNode));
            this.timeoutLimit = this.mob.getSpeed() > 0.0F ? local5_11_ma6499a53fc3ff9bf / this.mob.getSpeed() * 20.0 : 0.0;
         }

         if (this.timeoutLimit > 0.0 && this.timeoutTimer > this.timeoutLimit * 3.0) {
            this.timeoutPath();
         }

         this.lastTimeoutCheck = local3_9_ma6499a53fc3ff9bf;
      }
   }

   public boolean isStuck() {
      return this.isStuck;
   }

   @Nullable
   public Path createPath(Entity arg0_m6a94cdd9b9e35e41, int arg1_m6a94cdd9b9e35e41) {
      return this.createPath(ImmutableSet.of(arg0_m6a94cdd9b9e35e41.blockPosition()), 16, true, arg1_m6a94cdd9b9e35e41);
   }

   public boolean moveTo(@Nullable Path arg0_m66d4970c314ece88, double arg1_m66d4970c314ece88) {
      if (arg0_m66d4970c314ece88 == null) {
         this.path = null;
         return false;
      }

      if (!arg0_m66d4970c314ece88.sameAs(this.path)) {
         this.path = arg0_m66d4970c314ece88;
      }

      if (this.isDone()) {
         return false;
      }

      this.trimPath();
      if (this.path.getNodeCount() <= 0) {
         return false;
      }

      this.speedModifier = arg1_m66d4970c314ece88;
      Vec3 local4_5_m66d4970c314ece88 = this.getTempMobPos();
      this.lastStuckCheck = this.tick;
      this.lastStuckCheckPos = local4_5_m66d4970c314ece88;
      return true;
   }

   @Nullable
   public Path createPath(BlockPos arg0_ma35c6cb4d142fe36, int arg1_ma35c6cb4d142fe36) {
      return this.createPath(ImmutableSet.of(arg0_ma35c6cb4d142fe36), 8, false, arg1_ma35c6cb4d142fe36);
   }

   public boolean moveTo(double arg0_m4ed63c22f671b379, double arg1_m4ed63c22f671b379, double arg2_m4ed63c22f671b379, double arg3_m4ed63c22f671b379) {
      return this.moveTo(this.createPath(arg0_m4ed63c22f671b379, arg1_m4ed63c22f671b379, arg2_m4ed63c22f671b379, 1), arg3_m4ed63c22f671b379);
   }

   public boolean canCutCorner(PathType arg0_madf3104ccc32caa3) {
      return arg0_madf3104ccc32caa3 != PathType.DANGER_FIRE
         && arg0_madf3104ccc32caa3 != PathType.DANGER_OTHER
         && arg0_madf3104ccc32caa3 != PathType.WALKABLE_DOOR;
   }
}
