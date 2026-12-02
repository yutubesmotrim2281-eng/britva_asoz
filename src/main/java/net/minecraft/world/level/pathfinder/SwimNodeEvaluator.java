package net.minecraft.world.level.pathfinder;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class SwimNodeEvaluator extends NodeEvaluator {
   private final boolean allowBreaching;
   private final Long2ObjectMap<PathType> pathTypesByPosCache = new Long2ObjectOpenHashMap<>();

   @Override
   public Node getStart() {
      return this.getNode(Mth.floor(this.mob.getBoundingBox().minX), Mth.floor(this.mob.getBoundingBox().minY + 0.5), Mth.floor(this.mob.getBoundingBox().minZ));
   }

   @Override
   public void done() {
      super.done();
      this.pathTypesByPosCache.clear();
   }

   @Override
   public PathType getPathTypeOfMob(
      PathfindingContext arg0_me4e26fcd559db8d2, int arg1_me4e26fcd559db8d2, int arg2_me4e26fcd559db8d2, int arg3_me4e26fcd559db8d2, Mob arg4_me4e26fcd559db8d2
   ) {
      BlockPos.MutableBlockPos local6_1_me4e26fcd559db8d2 = new BlockPos.MutableBlockPos();

      for (int local7_2_me4e26fcd559db8d2 = arg1_me4e26fcd559db8d2;
         local7_2_me4e26fcd559db8d2 < arg1_me4e26fcd559db8d2 + this.entityWidth;
         local7_2_me4e26fcd559db8d2++
      ) {
         for (int local8_3_me4e26fcd559db8d2 = arg2_me4e26fcd559db8d2;
            local8_3_me4e26fcd559db8d2 < arg2_me4e26fcd559db8d2 + this.entityHeight;
            local8_3_me4e26fcd559db8d2++
         ) {
            for (int local9_4_me4e26fcd559db8d2 = arg3_me4e26fcd559db8d2;
               local9_4_me4e26fcd559db8d2 < arg3_me4e26fcd559db8d2 + this.entityDepth;
               local9_4_me4e26fcd559db8d2++
            ) {
               BlockState local10_5_me4e26fcd559db8d2 = arg0_me4e26fcd559db8d2.getBlockState(
                  local6_1_me4e26fcd559db8d2.set(local7_2_me4e26fcd559db8d2, local8_3_me4e26fcd559db8d2, local9_4_me4e26fcd559db8d2)
               );
               FluidState local11_6_me4e26fcd559db8d2 = local10_5_me4e26fcd559db8d2.getFluidState();
               if (local11_6_me4e26fcd559db8d2.isEmpty()
                  && local10_5_me4e26fcd559db8d2.isPathfindable(PathComputationType.WATER)
                  && local10_5_me4e26fcd559db8d2.isAir()) {
                  return PathType.BREACH;
               }

               if (!local11_6_me4e26fcd559db8d2.is(FluidTags.WATER)) {
                  return PathType.BLOCKED;
               }
            }
         }
      }

      BlockState local7_12_me4e26fcd559db8d2 = arg0_me4e26fcd559db8d2.getBlockState(local6_1_me4e26fcd559db8d2);
      return local7_12_me4e26fcd559db8d2.isPathfindable(PathComputationType.WATER) ? PathType.WATER : PathType.BLOCKED;
   }

   @Override
   public int getNeighbors(Node[] arg0_m3483590401750334, Node arg1_m3483590401750334) {
      int local3_1_m3483590401750334 = 0;
      Map<Direction, Node> local4_2_m3483590401750334 = Maps.newEnumMap(Direction.class);

      for (Direction local8_4_m3483590401750334 : Direction.values()) {
         Node local9_5_m3483590401750334 = this.findAcceptedNode(
            arg1_m3483590401750334.x + local8_4_m3483590401750334.getStepX(),
            arg1_m3483590401750334.y + local8_4_m3483590401750334.getStepY(),
            arg1_m3483590401750334.z + local8_4_m3483590401750334.getStepZ()
         );
         local4_2_m3483590401750334.put(local8_4_m3483590401750334, local9_5_m3483590401750334);
         if (this.isNodeValid(local9_5_m3483590401750334)) {
            arg0_m3483590401750334[local3_1_m3483590401750334++] = local9_5_m3483590401750334;
         }
      }

      for (Direction local6_9_m3483590401750334 : Direction.Plane.HORIZONTAL) {
         Direction local7_10_m3483590401750334 = local6_9_m3483590401750334.getClockWise();
         if (hasMalus(local4_2_m3483590401750334.get(local6_9_m3483590401750334)) && hasMalus(local4_2_m3483590401750334.get(local7_10_m3483590401750334))) {
            Node local8_11_m3483590401750334 = this.findAcceptedNode(
               arg1_m3483590401750334.x + local6_9_m3483590401750334.getStepX() + local7_10_m3483590401750334.getStepX(),
               arg1_m3483590401750334.y,
               arg1_m3483590401750334.z + local6_9_m3483590401750334.getStepZ() + local7_10_m3483590401750334.getStepZ()
            );
            if (this.isNodeValid(local8_11_m3483590401750334)) {
               arg0_m3483590401750334[local3_1_m3483590401750334++] = local8_11_m3483590401750334;
            }
         }
      }

      return local3_1_m3483590401750334;
   }

   @Override
   public Target getTarget(double arg0_mfc5051401c7dab11, double arg1_mfc5051401c7dab11, double arg2_mfc5051401c7dab11) {
      return this.getTargetNodeAt(arg0_mfc5051401c7dab11, arg1_mfc5051401c7dab11, arg2_mfc5051401c7dab11);
   }

   @Override
   public PathType getPathType(PathfindingContext arg0_m2cb3a778ac1e982c, int arg1_m2cb3a778ac1e982c, int arg2_m2cb3a778ac1e982c, int arg3_m2cb3a778ac1e982c) {
      return this.getPathTypeOfMob(arg0_m2cb3a778ac1e982c, arg1_m2cb3a778ac1e982c, arg2_m2cb3a778ac1e982c, arg3_m2cb3a778ac1e982c, this.mob);
   }

   public SwimNodeEvaluator(boolean arg0_mcfb93d7b2c1f9215) {
      this.allowBreaching = arg0_mcfb93d7b2c1f9215;
   }

   @Nullable
   protected Node findAcceptedNode(int arg0_maa4994733131ea53, int arg1_maa4994733131ea53, int arg2_maa4994733131ea53) {
      Node local4_1_maa4994733131ea53 = null;
      PathType local5_2_maa4994733131ea53 = this.getCachedBlockType(arg0_maa4994733131ea53, arg1_maa4994733131ea53, arg2_maa4994733131ea53);
      if (this.allowBreaching && local5_2_maa4994733131ea53 == PathType.BREACH || local5_2_maa4994733131ea53 == PathType.WATER) {
         float local6_5_maa4994733131ea53 = this.mob.getPathfindingMalus(local5_2_maa4994733131ea53);
         if (local6_5_maa4994733131ea53 >= 0.0F) {
            local4_1_maa4994733131ea53 = this.getNode(arg0_maa4994733131ea53, arg1_maa4994733131ea53, arg2_maa4994733131ea53);
            local4_1_maa4994733131ea53.type = local5_2_maa4994733131ea53;
            local4_1_maa4994733131ea53.costMalus = Math.max(local4_1_maa4994733131ea53.costMalus, local6_5_maa4994733131ea53);
            if (this.currentContext.level().getFluidState(new BlockPos(arg0_maa4994733131ea53, arg1_maa4994733131ea53, arg2_maa4994733131ea53)).isEmpty()) {
               local4_1_maa4994733131ea53.costMalus += 8.0F;
            }
         }
      }

      return local4_1_maa4994733131ea53;
   }

   private static boolean hasMalus(@Nullable Node arg0_mc6deef47e166ef63) {
      return arg0_mc6deef47e166ef63 != null && arg0_mc6deef47e166ef63.costMalus >= 0.0F;
   }

   @Override
   public void prepare(PathNavigationRegion arg0_m8f4045eeb95ba0c0, Mob arg1_m8f4045eeb95ba0c0) {
      super.prepare(arg0_m8f4045eeb95ba0c0, arg1_m8f4045eeb95ba0c0);
      this.pathTypesByPosCache.clear();
   }

   protected PathType getCachedBlockType(int arg0_mbea33d23efc0434f, int arg1_mbea33d23efc0434f, int arg2_mbea33d23efc0434f) {
      return this.pathTypesByPosCache
         .computeIfAbsent(
            BlockPos.asLong(arg0_mbea33d23efc0434f, arg1_mbea33d23efc0434f, arg2_mbea33d23efc0434f),
            arg3_mc060d2f1f6e5aef2 -> this.getPathType(this.currentContext, arg0_mbea33d23efc0434f, arg1_mbea33d23efc0434f, arg2_mbea33d23efc0434f)
         );
   }

   protected boolean isNodeValid(@Nullable Node arg0_m11a5ede79953e0c9) {
      return arg0_m11a5ede79953e0c9 != null && !arg0_m11a5ede79953e0c9.closed;
   }
}
