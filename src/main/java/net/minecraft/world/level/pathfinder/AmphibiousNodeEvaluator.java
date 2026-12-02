package net.minecraft.world.level.pathfinder;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;

public class AmphibiousNodeEvaluator extends WalkNodeEvaluator {
   private final boolean prefersShallowSwimming;
   private float oldWalkableCost;
   private float oldWaterBorderCost;

   @Override
   public Node getStart() {
      return !this.mob.isInWater()
         ? super.getStart()
         : this.getStartNode(
            new BlockPos(Mth.floor(this.mob.getBoundingBox().minX), Mth.floor(this.mob.getBoundingBox().minY + 0.5), Mth.floor(this.mob.getBoundingBox().minZ))
         );
   }

   private boolean isVerticalNeighborValid(@Nullable Node arg0_m06f0a8cd888506cb, Node arg1_m06f0a8cd888506cb) {
      return this.isNeighborValid(arg0_m06f0a8cd888506cb, arg1_m06f0a8cd888506cb) && arg0_m06f0a8cd888506cb.type == PathType.WATER;
   }

   @Override
   public void done() {
      this.mob.setPathfindingMalus(PathType.WALKABLE, this.oldWalkableCost);
      this.mob.setPathfindingMalus(PathType.WATER_BORDER, this.oldWaterBorderCost);
      super.done();
   }

   @Override
   protected boolean isAmphibious() {
      return true;
   }

   public AmphibiousNodeEvaluator(boolean arg0_mdd4620ee1672f440) {
      this.prefersShallowSwimming = arg0_mdd4620ee1672f440;
   }

   @Override
   public Target getTarget(double arg0_m7ec2044db6e5bad3, double arg1_m7ec2044db6e5bad3, double arg2_m7ec2044db6e5bad3) {
      return this.getTargetNodeAt(arg0_m7ec2044db6e5bad3, arg1_m7ec2044db6e5bad3 + 0.5, arg2_m7ec2044db6e5bad3);
   }

   @Override
   public void prepare(PathNavigationRegion arg0_m65e18c45da11f7e0, Mob arg1_m65e18c45da11f7e0) {
      super.prepare(arg0_m65e18c45da11f7e0, arg1_m65e18c45da11f7e0);
      arg1_m65e18c45da11f7e0.setPathfindingMalus(PathType.WATER, 0.0F);
      this.oldWalkableCost = arg1_m65e18c45da11f7e0.getPathfindingMalus(PathType.WALKABLE);
      arg1_m65e18c45da11f7e0.setPathfindingMalus(PathType.WALKABLE, 6.0F);
      this.oldWaterBorderCost = arg1_m65e18c45da11f7e0.getPathfindingMalus(PathType.WATER_BORDER);
      arg1_m65e18c45da11f7e0.setPathfindingMalus(PathType.WATER_BORDER, 4.0F);
   }

   @Override
   public int getNeighbors(Node[] arg0_ma5108d8769c32536, Node arg1_ma5108d8769c32536) {
      int local3_1_ma5108d8769c32536 = super.getNeighbors(arg0_ma5108d8769c32536, arg1_ma5108d8769c32536);
      PathType local4_2_ma5108d8769c32536 = this.getCachedPathType(arg1_ma5108d8769c32536.x, arg1_ma5108d8769c32536.y + 1, arg1_ma5108d8769c32536.z);
      PathType local5_3_ma5108d8769c32536 = this.getCachedPathType(arg1_ma5108d8769c32536.x, arg1_ma5108d8769c32536.y, arg1_ma5108d8769c32536.z);
      int local6_4_ma5108d8769c32536;
      if (this.mob.getPathfindingMalus(local4_2_ma5108d8769c32536) >= 0.0F && local5_3_ma5108d8769c32536 != PathType.STICKY_HONEY) {
         local6_4_ma5108d8769c32536 = Mth.floor(Math.max(1.0F, this.mob.maxUpStep()));
      } else {
         local6_4_ma5108d8769c32536 = 0;
      }

      double local7_7_ma5108d8769c32536 = this.getFloorLevel(new BlockPos(arg1_ma5108d8769c32536.x, arg1_ma5108d8769c32536.y, arg1_ma5108d8769c32536.z));
      Node local9_8_ma5108d8769c32536 = this.findAcceptedNode(
         arg1_ma5108d8769c32536.x,
         arg1_ma5108d8769c32536.y + 1,
         arg1_ma5108d8769c32536.z,
         Math.max(0, local6_4_ma5108d8769c32536 - 1),
         local7_7_ma5108d8769c32536,
         Direction.UP,
         local5_3_ma5108d8769c32536
      );
      Node local10_9_ma5108d8769c32536 = this.findAcceptedNode(
         arg1_ma5108d8769c32536.x,
         arg1_ma5108d8769c32536.y - 1,
         arg1_ma5108d8769c32536.z,
         local6_4_ma5108d8769c32536,
         local7_7_ma5108d8769c32536,
         Direction.DOWN,
         local5_3_ma5108d8769c32536
      );
      if (this.isVerticalNeighborValid(local9_8_ma5108d8769c32536, arg1_ma5108d8769c32536)) {
         arg0_ma5108d8769c32536[local3_1_ma5108d8769c32536++] = local9_8_ma5108d8769c32536;
      }

      if (this.isVerticalNeighborValid(local10_9_ma5108d8769c32536, arg1_ma5108d8769c32536) && local5_3_ma5108d8769c32536 != PathType.TRAPDOOR) {
         arg0_ma5108d8769c32536[local3_1_ma5108d8769c32536++] = local10_9_ma5108d8769c32536;
      }

      for (int local11_12_ma5108d8769c32536 = 0; local11_12_ma5108d8769c32536 < local3_1_ma5108d8769c32536; local11_12_ma5108d8769c32536++) {
         Node local12_13_ma5108d8769c32536 = arg0_ma5108d8769c32536[local11_12_ma5108d8769c32536];
         if (local12_13_ma5108d8769c32536.type == PathType.WATER
            && this.prefersShallowSwimming
            && local12_13_ma5108d8769c32536.y < this.mob.level().getSeaLevel() - 10) {
            local12_13_ma5108d8769c32536.costMalus++;
         }
      }

      return local3_1_ma5108d8769c32536;
   }

   @Override
   public PathType getPathType(PathfindingContext arg0_m117cb4f155e4c51e, int arg1_m117cb4f155e4c51e, int arg2_m117cb4f155e4c51e, int arg3_m117cb4f155e4c51e) {
      PathType local5_1_m117cb4f155e4c51e = arg0_m117cb4f155e4c51e.getPathTypeFromState(arg1_m117cb4f155e4c51e, arg2_m117cb4f155e4c51e, arg3_m117cb4f155e4c51e);
      if (local5_1_m117cb4f155e4c51e == PathType.WATER) {
         BlockPos.MutableBlockPos local6_2_m117cb4f155e4c51e = new BlockPos.MutableBlockPos();

         for (Direction local10_4_m117cb4f155e4c51e : Direction.values()) {
            local6_2_m117cb4f155e4c51e.set(arg1_m117cb4f155e4c51e, arg2_m117cb4f155e4c51e, arg3_m117cb4f155e4c51e).move(local10_4_m117cb4f155e4c51e);
            PathType local11_5_m117cb4f155e4c51e = arg0_m117cb4f155e4c51e.getPathTypeFromState(
               local6_2_m117cb4f155e4c51e.getX(), local6_2_m117cb4f155e4c51e.getY(), local6_2_m117cb4f155e4c51e.getZ()
            );
            if (local11_5_m117cb4f155e4c51e == PathType.BLOCKED) {
               return PathType.WATER_BORDER;
            }
         }

         return PathType.WATER;
      } else {
         return super.getPathType(arg0_m117cb4f155e4c51e, arg1_m117cb4f155e4c51e, arg2_m117cb4f155e4c51e, arg3_m117cb4f155e4c51e);
      }
   }
}
