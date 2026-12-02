package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WalkNodeEvaluator extends NodeEvaluator {
   public static final double SPACE_BETWEEN_WALL_POSTS = 0.5;
   private static final double DEFAULT_MOB_JUMP_HEIGHT = 1.125;
   private final Long2ObjectMap<PathType> pathTypesByPosCacheByMob = new Long2ObjectOpenHashMap<>();
   private final Object2BooleanMap<AABB> collisionCache = new Object2BooleanOpenHashMap<>();
   private final Node[] reusableNeighbors = new Node[Direction.Plane.HORIZONTAL.length()];

   private Node getBlockedNode(int arg0_ma7a428cfb9ce38b3, int arg1_ma7a428cfb9ce38b3, int arg2_ma7a428cfb9ce38b3) {
      Node local4_1_ma7a428cfb9ce38b3 = this.getNode(arg0_ma7a428cfb9ce38b3, arg1_ma7a428cfb9ce38b3, arg2_ma7a428cfb9ce38b3);
      local4_1_ma7a428cfb9ce38b3.type = PathType.BLOCKED;
      local4_1_ma7a428cfb9ce38b3.costMalus = -1.0F;
      return local4_1_ma7a428cfb9ce38b3;
   }

   private Node getClosedNode(int arg0_m9808c44e49161fa4, int arg1_m9808c44e49161fa4, int arg2_m9808c44e49161fa4, PathType arg3_m9808c44e49161fa4) {
      Node local5_1_m9808c44e49161fa4 = this.getNode(arg0_m9808c44e49161fa4, arg1_m9808c44e49161fa4, arg2_m9808c44e49161fa4);
      local5_1_m9808c44e49161fa4.closed = true;
      local5_1_m9808c44e49161fa4.type = arg3_m9808c44e49161fa4;
      local5_1_m9808c44e49161fa4.costMalus = arg3_m9808c44e49161fa4.getMalus();
      return local5_1_m9808c44e49161fa4;
   }

   protected boolean canStartAt(BlockPos arg0_m021ec3902c03880a) {
      PathType local2_1_m021ec3902c03880a = this.getCachedPathType(arg0_m021ec3902c03880a.getX(), arg0_m021ec3902c03880a.getY(), arg0_m021ec3902c03880a.getZ());
      return local2_1_m021ec3902c03880a != PathType.OPEN && this.mob.getPathfindingMalus(local2_1_m021ec3902c03880a) >= 0.0F;
   }

   private boolean hasCollisions(AABB arg0_md00cfba78ece0ca2) {
      return this.collisionCache
         .computeIfAbsent(arg0_md00cfba78ece0ca2, arg1_m883031667596e854 -> !this.currentContext.level().noCollision(this.mob, arg0_md00cfba78ece0ca2));
   }

   @Nullable
   protected Node findAcceptedNode(
      int arg0_m356e69dd05e78945,
      int arg1_m356e69dd05e78945,
      int arg2_m356e69dd05e78945,
      int arg3_m356e69dd05e78945,
      double arg4_m356e69dd05e78945,
      Direction arg5_m356e69dd05e78945,
      PathType arg6_m356e69dd05e78945
   ) {
      Node local9_1_m356e69dd05e78945 = null;
      BlockPos.MutableBlockPos local10_2_m356e69dd05e78945 = new BlockPos.MutableBlockPos();
      double local11_3_m356e69dd05e78945 = this.getFloorLevel(
         local10_2_m356e69dd05e78945.set(arg0_m356e69dd05e78945, arg1_m356e69dd05e78945, arg2_m356e69dd05e78945)
      );
      if (local11_3_m356e69dd05e78945 - arg4_m356e69dd05e78945 > this.getMobJumpHeight()) {
         return null;
      }

      PathType local13_5_m356e69dd05e78945 = this.getCachedPathType(arg0_m356e69dd05e78945, arg1_m356e69dd05e78945, arg2_m356e69dd05e78945);
      float local14_6_m356e69dd05e78945 = this.mob.getPathfindingMalus(local13_5_m356e69dd05e78945);
      if (local14_6_m356e69dd05e78945 >= 0.0F) {
         local9_1_m356e69dd05e78945 = this.getNodeAndUpdateCostToMax(
            arg0_m356e69dd05e78945, arg1_m356e69dd05e78945, arg2_m356e69dd05e78945, local13_5_m356e69dd05e78945, local14_6_m356e69dd05e78945
         );
      }

      if (doesBlockHavePartialCollision(arg6_m356e69dd05e78945)
         && local9_1_m356e69dd05e78945 != null
         && local9_1_m356e69dd05e78945.costMalus >= 0.0F
         && !this.canReachWithoutCollision(local9_1_m356e69dd05e78945)) {
         local9_1_m356e69dd05e78945 = null;
      }

      if (local13_5_m356e69dd05e78945 != PathType.WALKABLE && (!this.isAmphibious() || local13_5_m356e69dd05e78945 != PathType.WATER)) {
         if ((local9_1_m356e69dd05e78945 == null || local9_1_m356e69dd05e78945.costMalus < 0.0F)
            && arg3_m356e69dd05e78945 > 0
            && (local13_5_m356e69dd05e78945 != PathType.FENCE || this.canWalkOverFences())
            && local13_5_m356e69dd05e78945 != PathType.UNPASSABLE_RAIL
            && local13_5_m356e69dd05e78945 != PathType.TRAPDOOR
            && local13_5_m356e69dd05e78945 != PathType.POWDER_SNOW) {
            local9_1_m356e69dd05e78945 = this.tryJumpOn(
               arg0_m356e69dd05e78945,
               arg1_m356e69dd05e78945,
               arg2_m356e69dd05e78945,
               arg3_m356e69dd05e78945,
               arg4_m356e69dd05e78945,
               arg5_m356e69dd05e78945,
               arg6_m356e69dd05e78945,
               local10_2_m356e69dd05e78945
            );
         } else if (!this.isAmphibious() && local13_5_m356e69dd05e78945 == PathType.WATER && !this.canFloat()) {
            local9_1_m356e69dd05e78945 = this.tryFindFirstNonWaterBelow(
               arg0_m356e69dd05e78945, arg1_m356e69dd05e78945, arg2_m356e69dd05e78945, local9_1_m356e69dd05e78945
            );
         } else if (local13_5_m356e69dd05e78945 == PathType.OPEN) {
            local9_1_m356e69dd05e78945 = this.tryFindFirstGroundNodeBelow(arg0_m356e69dd05e78945, arg1_m356e69dd05e78945, arg2_m356e69dd05e78945);
         } else if (doesBlockHavePartialCollision(local13_5_m356e69dd05e78945) && local9_1_m356e69dd05e78945 == null) {
            local9_1_m356e69dd05e78945 = this.getClosedNode(arg0_m356e69dd05e78945, arg1_m356e69dd05e78945, arg2_m356e69dd05e78945, local13_5_m356e69dd05e78945);
         }

         return local9_1_m356e69dd05e78945;
      } else {
         return local9_1_m356e69dd05e78945;
      }
   }

   @Override
   public void prepare(PathNavigationRegion arg0_m960337cff12a0c48, Mob arg1_m960337cff12a0c48) {
      super.prepare(arg0_m960337cff12a0c48, arg1_m960337cff12a0c48);
      arg1_m960337cff12a0c48.onPathfindingStart();
   }

   private static boolean doesBlockHavePartialCollision(PathType arg0_ma46c69ea9ac7e25b) {
      return arg0_ma46c69ea9ac7e25b == PathType.FENCE
         || arg0_ma46c69ea9ac7e25b == PathType.DOOR_WOOD_CLOSED
         || arg0_ma46c69ea9ac7e25b == PathType.DOOR_IRON_CLOSED;
   }

   protected boolean isDiagonalValid(Node arg0_m13be378a492bc8af, @Nullable Node arg1_m13be378a492bc8af, @Nullable Node arg2_m13be378a492bc8af) {
      if (arg2_m13be378a492bc8af == null
         || arg1_m13be378a492bc8af == null
         || arg2_m13be378a492bc8af.y > arg0_m13be378a492bc8af.y
         || arg1_m13be378a492bc8af.y > arg0_m13be378a492bc8af.y) {
         return false;
      } else if (arg1_m13be378a492bc8af.type != PathType.WALKABLE_DOOR && arg2_m13be378a492bc8af.type != PathType.WALKABLE_DOOR) {
         boolean local4_5_m13be378a492bc8af = arg2_m13be378a492bc8af.type == PathType.FENCE
            && arg1_m13be378a492bc8af.type == PathType.FENCE
            && this.mob.getBbWidth() < 0.5;
         return (arg2_m13be378a492bc8af.y < arg0_m13be378a492bc8af.y || arg2_m13be378a492bc8af.costMalus >= 0.0F || local4_5_m13be378a492bc8af)
            && (arg1_m13be378a492bc8af.y < arg0_m13be378a492bc8af.y || arg1_m13be378a492bc8af.costMalus >= 0.0F || local4_5_m13be378a492bc8af);
      } else {
         return false;
      }
   }

   @Override
   public int getNeighbors(Node[] arg0_mcb6417837fb62036, Node arg1_mcb6417837fb62036) {
      int local3_1_mcb6417837fb62036 = 0;
      int local4_2_mcb6417837fb62036 = 0;
      PathType local5_3_mcb6417837fb62036 = this.getCachedPathType(arg1_mcb6417837fb62036.x, arg1_mcb6417837fb62036.y + 1, arg1_mcb6417837fb62036.z);
      PathType local6_4_mcb6417837fb62036 = this.getCachedPathType(arg1_mcb6417837fb62036.x, arg1_mcb6417837fb62036.y, arg1_mcb6417837fb62036.z);
      if (this.mob.getPathfindingMalus(local5_3_mcb6417837fb62036) >= 0.0F && local6_4_mcb6417837fb62036 != PathType.STICKY_HONEY) {
         local4_2_mcb6417837fb62036 = Mth.floor(Math.max(1.0F, this.mob.maxUpStep()));
      }

      double local7_6_mcb6417837fb62036 = this.getFloorLevel(new BlockPos(arg1_mcb6417837fb62036.x, arg1_mcb6417837fb62036.y, arg1_mcb6417837fb62036.z));

      for (Direction local10_8_mcb6417837fb62036 : Direction.Plane.HORIZONTAL) {
         Node local11_9_mcb6417837fb62036 = this.findAcceptedNode(
            arg1_mcb6417837fb62036.x + local10_8_mcb6417837fb62036.getStepX(),
            arg1_mcb6417837fb62036.y,
            arg1_mcb6417837fb62036.z + local10_8_mcb6417837fb62036.getStepZ(),
            local4_2_mcb6417837fb62036,
            local7_6_mcb6417837fb62036,
            local10_8_mcb6417837fb62036,
            local6_4_mcb6417837fb62036
         );
         this.reusableNeighbors[local10_8_mcb6417837fb62036.get2DDataValue()] = local11_9_mcb6417837fb62036;
         if (this.isNeighborValid(local11_9_mcb6417837fb62036, arg1_mcb6417837fb62036)) {
            arg0_mcb6417837fb62036[local3_1_mcb6417837fb62036++] = local11_9_mcb6417837fb62036;
         }
      }

      for (Direction local10_13_mcb6417837fb62036 : Direction.Plane.HORIZONTAL) {
         Direction local11_14_mcb6417837fb62036 = local10_13_mcb6417837fb62036.getClockWise();
         if (this.isDiagonalValid(
            arg1_mcb6417837fb62036,
            this.reusableNeighbors[local10_13_mcb6417837fb62036.get2DDataValue()],
            this.reusableNeighbors[local11_14_mcb6417837fb62036.get2DDataValue()]
         )) {
            Node local12_15_mcb6417837fb62036 = this.findAcceptedNode(
               arg1_mcb6417837fb62036.x + local10_13_mcb6417837fb62036.getStepX() + local11_14_mcb6417837fb62036.getStepX(),
               arg1_mcb6417837fb62036.y,
               arg1_mcb6417837fb62036.z + local10_13_mcb6417837fb62036.getStepZ() + local11_14_mcb6417837fb62036.getStepZ(),
               local4_2_mcb6417837fb62036,
               local7_6_mcb6417837fb62036,
               local10_13_mcb6417837fb62036,
               local6_4_mcb6417837fb62036
            );
            if (this.isDiagonalValid(local12_15_mcb6417837fb62036)) {
               arg0_mcb6417837fb62036[local3_1_mcb6417837fb62036++] = local12_15_mcb6417837fb62036;
            }
         }
      }

      return local3_1_mcb6417837fb62036;
   }

   @Override
   public PathType getPathType(PathfindingContext arg0_m452bda83efc93593, int arg1_m452bda83efc93593, int arg2_m452bda83efc93593, int arg3_m452bda83efc93593) {
      return getPathTypeStatic(arg0_m452bda83efc93593, new BlockPos.MutableBlockPos(arg1_m452bda83efc93593, arg2_m452bda83efc93593, arg3_m452bda83efc93593));
   }

   @Nullable
   private Node tryFindFirstNonWaterBelow(
      int arg0_m850de1d7fd6a0cb0, int arg1_m850de1d7fd6a0cb0, int arg2_m850de1d7fd6a0cb0, @Nullable Node arg3_m850de1d7fd6a0cb0
   ) {
      arg1_m850de1d7fd6a0cb0--;

      while (arg1_m850de1d7fd6a0cb0 > this.mob.level().getMinY()) {
         PathType local5_2_m850de1d7fd6a0cb0 = this.getCachedPathType(arg0_m850de1d7fd6a0cb0, arg1_m850de1d7fd6a0cb0, arg2_m850de1d7fd6a0cb0);
         if (local5_2_m850de1d7fd6a0cb0 != PathType.WATER) {
            return arg3_m850de1d7fd6a0cb0;
         }

         arg3_m850de1d7fd6a0cb0 = this.getNodeAndUpdateCostToMax(
            arg0_m850de1d7fd6a0cb0,
            arg1_m850de1d7fd6a0cb0,
            arg2_m850de1d7fd6a0cb0,
            local5_2_m850de1d7fd6a0cb0,
            this.mob.getPathfindingMalus(local5_2_m850de1d7fd6a0cb0)
         );
         arg1_m850de1d7fd6a0cb0--;
      }

      return arg3_m850de1d7fd6a0cb0;
   }

   protected boolean isNeighborValid(@Nullable Node arg0_m518673c1c4ebcd5b, Node arg1_m518673c1c4ebcd5b) {
      return arg0_m518673c1c4ebcd5b != null
         && !arg0_m518673c1c4ebcd5b.closed
         && (arg0_m518673c1c4ebcd5b.costMalus >= 0.0F || arg1_m518673c1c4ebcd5b.costMalus < 0.0F);
   }

   protected Node getStartNode(BlockPos arg0_ma8d70231d993ac74) {
      Node local2_1_ma8d70231d993ac74 = this.getNode(arg0_ma8d70231d993ac74);
      local2_1_ma8d70231d993ac74.type = this.getCachedPathType(local2_1_ma8d70231d993ac74.x, local2_1_ma8d70231d993ac74.y, local2_1_ma8d70231d993ac74.z);
      local2_1_ma8d70231d993ac74.costMalus = this.mob.getPathfindingMalus(local2_1_ma8d70231d993ac74.type);
      return local2_1_ma8d70231d993ac74;
   }

   @Override
   public PathType getPathTypeOfMob(
      PathfindingContext arg0_mb6f74b67bd4155aa, int arg1_mb6f74b67bd4155aa, int arg2_mb6f74b67bd4155aa, int arg3_mb6f74b67bd4155aa, Mob arg4_mb6f74b67bd4155aa
   ) {
      Set<PathType> local6_1_mb6f74b67bd4155aa = this.getPathTypeWithinMobBB(
         arg0_mb6f74b67bd4155aa, arg1_mb6f74b67bd4155aa, arg2_mb6f74b67bd4155aa, arg3_mb6f74b67bd4155aa
      );
      if (local6_1_mb6f74b67bd4155aa.contains(PathType.FENCE)) {
         return PathType.FENCE;
      }

      if (local6_1_mb6f74b67bd4155aa.contains(PathType.UNPASSABLE_RAIL)) {
         return PathType.UNPASSABLE_RAIL;
      }

      PathType local7_4_mb6f74b67bd4155aa = PathType.BLOCKED;

      for (PathType local9_6_mb6f74b67bd4155aa : local6_1_mb6f74b67bd4155aa) {
         if (arg4_mb6f74b67bd4155aa.getPathfindingMalus(local9_6_mb6f74b67bd4155aa) < 0.0F) {
            return local9_6_mb6f74b67bd4155aa;
         }

         if (arg4_mb6f74b67bd4155aa.getPathfindingMalus(local9_6_mb6f74b67bd4155aa) >= arg4_mb6f74b67bd4155aa.getPathfindingMalus(local7_4_mb6f74b67bd4155aa)) {
            local7_4_mb6f74b67bd4155aa = local9_6_mb6f74b67bd4155aa;
         }
      }

      return this.entityWidth <= 1
            && local7_4_mb6f74b67bd4155aa != PathType.OPEN
            && arg4_mb6f74b67bd4155aa.getPathfindingMalus(local7_4_mb6f74b67bd4155aa) == 0.0F
            && this.getPathType(arg0_mb6f74b67bd4155aa, arg1_mb6f74b67bd4155aa, arg2_mb6f74b67bd4155aa, arg3_mb6f74b67bd4155aa) == PathType.OPEN
         ? PathType.OPEN
         : local7_4_mb6f74b67bd4155aa;
   }

   public static PathType checkNeighbourBlocks(
      PathfindingContext arg0_ma231ab69e7e43d3c,
      int arg1_ma231ab69e7e43d3c,
      int arg2_ma231ab69e7e43d3c,
      int arg3_ma231ab69e7e43d3c,
      PathType arg4_ma231ab69e7e43d3c
   ) {
      for (int local5_1_ma231ab69e7e43d3c = -1; local5_1_ma231ab69e7e43d3c <= 1; local5_1_ma231ab69e7e43d3c++) {
         for (int local6_2_ma231ab69e7e43d3c = -1; local6_2_ma231ab69e7e43d3c <= 1; local6_2_ma231ab69e7e43d3c++) {
            for (int local7_3_ma231ab69e7e43d3c = -1; local7_3_ma231ab69e7e43d3c <= 1; local7_3_ma231ab69e7e43d3c++) {
               if (local5_1_ma231ab69e7e43d3c != 0 || local7_3_ma231ab69e7e43d3c != 0) {
                  PathType local8_5_ma231ab69e7e43d3c = arg0_ma231ab69e7e43d3c.getPathTypeFromState(
                     arg1_ma231ab69e7e43d3c + local5_1_ma231ab69e7e43d3c,
                     arg2_ma231ab69e7e43d3c + local6_2_ma231ab69e7e43d3c,
                     arg3_ma231ab69e7e43d3c + local7_3_ma231ab69e7e43d3c
                  );
                  if (local8_5_ma231ab69e7e43d3c == PathType.DAMAGE_OTHER) {
                     return PathType.DANGER_OTHER;
                  }

                  if (local8_5_ma231ab69e7e43d3c == PathType.DAMAGE_FIRE || local8_5_ma231ab69e7e43d3c == PathType.LAVA) {
                     return PathType.DANGER_FIRE;
                  }

                  if (local8_5_ma231ab69e7e43d3c == PathType.WATER) {
                     return PathType.WATER_BORDER;
                  }

                  if (local8_5_ma231ab69e7e43d3c == PathType.DAMAGE_CAUTIOUS) {
                     return PathType.DAMAGE_CAUTIOUS;
                  }
               }
            }
         }
      }

      return arg4_ma231ab69e7e43d3c;
   }

   protected boolean isDiagonalValid(@Nullable Node arg0_m6ba2a4fb4c699cd2) {
      if (arg0_m6ba2a4fb4c699cd2 != null && !arg0_m6ba2a4fb4c699cd2.closed) {
         return arg0_m6ba2a4fb4c699cd2.type == PathType.WALKABLE_DOOR ? false : arg0_m6ba2a4fb4c699cd2.costMalus >= 0.0F;
      } else {
         return false;
      }
   }

   public Set<PathType> getPathTypeWithinMobBB(
      PathfindingContext arg0_m7fb077898e76e139, int arg1_m7fb077898e76e139, int arg2_m7fb077898e76e139, int arg3_m7fb077898e76e139
   ) {
      EnumSet<PathType> local5_1_m7fb077898e76e139 = EnumSet.noneOf(PathType.class);

      for (int local6_2_m7fb077898e76e139 = 0; local6_2_m7fb077898e76e139 < this.entityWidth; local6_2_m7fb077898e76e139++) {
         for (int local7_3_m7fb077898e76e139 = 0; local7_3_m7fb077898e76e139 < this.entityHeight; local7_3_m7fb077898e76e139++) {
            for (int local8_4_m7fb077898e76e139 = 0; local8_4_m7fb077898e76e139 < this.entityDepth; local8_4_m7fb077898e76e139++) {
               int local9_5_m7fb077898e76e139 = local6_2_m7fb077898e76e139 + arg1_m7fb077898e76e139;
               int local10_6_m7fb077898e76e139 = local7_3_m7fb077898e76e139 + arg2_m7fb077898e76e139;
               int local11_7_m7fb077898e76e139 = local8_4_m7fb077898e76e139 + arg3_m7fb077898e76e139;
               PathType local12_8_m7fb077898e76e139 = this.getPathType(
                  arg0_m7fb077898e76e139, local9_5_m7fb077898e76e139, local10_6_m7fb077898e76e139, local11_7_m7fb077898e76e139
               );
               BlockPos local13_9_m7fb077898e76e139 = this.mob.blockPosition();
               boolean local14_10_m7fb077898e76e139 = this.canPassDoors();
               if (local12_8_m7fb077898e76e139 == PathType.DOOR_WOOD_CLOSED && this.canOpenDoors() && local14_10_m7fb077898e76e139) {
                  local12_8_m7fb077898e76e139 = PathType.WALKABLE_DOOR;
               }

               if (local12_8_m7fb077898e76e139 == PathType.DOOR_OPEN && !local14_10_m7fb077898e76e139) {
                  local12_8_m7fb077898e76e139 = PathType.BLOCKED;
               }

               if (local12_8_m7fb077898e76e139 == PathType.RAIL
                  && this.getPathType(
                        arg0_m7fb077898e76e139, local13_9_m7fb077898e76e139.getX(), local13_9_m7fb077898e76e139.getY(), local13_9_m7fb077898e76e139.getZ()
                     )
                     != PathType.RAIL
                  && this.getPathType(
                        arg0_m7fb077898e76e139, local13_9_m7fb077898e76e139.getX(), local13_9_m7fb077898e76e139.getY() - 1, local13_9_m7fb077898e76e139.getZ()
                     )
                     != PathType.RAIL) {
                  local12_8_m7fb077898e76e139 = PathType.UNPASSABLE_RAIL;
               }

               local5_1_m7fb077898e76e139.add(local12_8_m7fb077898e76e139);
            }
         }
      }

      return local5_1_m7fb077898e76e139;
   }

   @Override
   public Target getTarget(double arg0_m00002a1454a03c50, double arg1_m00002a1454a03c50, double arg2_m00002a1454a03c50) {
      return this.getTargetNodeAt(arg0_m00002a1454a03c50, arg1_m00002a1454a03c50, arg2_m00002a1454a03c50);
   }

   public static double getFloorLevel(BlockGetter arg0_m1f3e97c7f039f48c, BlockPos arg1_m1f3e97c7f039f48c) {
      BlockPos local2_1_m1f3e97c7f039f48c = arg1_m1f3e97c7f039f48c.below();
      VoxelShape local3_2_m1f3e97c7f039f48c = arg0_m1f3e97c7f039f48c.getBlockState(local2_1_m1f3e97c7f039f48c)
         .getCollisionShape(arg0_m1f3e97c7f039f48c, local2_1_m1f3e97c7f039f48c);
      return local2_1_m1f3e97c7f039f48c.getY() + (local3_2_m1f3e97c7f039f48c.isEmpty() ? 0.0 : local3_2_m1f3e97c7f039f48c.max(Direction.Axis.Y));
   }

   @Override
   public void done() {
      this.mob.onPathfindingDone();
      this.pathTypesByPosCacheByMob.clear();
      this.collisionCache.clear();
      super.done();
   }

   protected PathType getCachedPathType(int arg0_m18a320dc8b0adaea, int arg1_m18a320dc8b0adaea, int arg2_m18a320dc8b0adaea) {
      return this.pathTypesByPosCacheByMob
         .computeIfAbsent(
            BlockPos.asLong(arg0_m18a320dc8b0adaea, arg1_m18a320dc8b0adaea, arg2_m18a320dc8b0adaea),
            arg3_m151f0d8d2d087d22 -> this.getPathTypeOfMob(
               this.currentContext, arg0_m18a320dc8b0adaea, arg1_m18a320dc8b0adaea, arg2_m18a320dc8b0adaea, this.mob
            )
         );
   }

   private Node getNodeAndUpdateCostToMax(
      int arg0_mc142aa460f5a0a49, int arg1_mc142aa460f5a0a49, int arg2_mc142aa460f5a0a49, PathType arg3_mc142aa460f5a0a49, float arg4_mc142aa460f5a0a49
   ) {
      Node local6_1_mc142aa460f5a0a49 = this.getNode(arg0_mc142aa460f5a0a49, arg1_mc142aa460f5a0a49, arg2_mc142aa460f5a0a49);
      local6_1_mc142aa460f5a0a49.type = arg3_mc142aa460f5a0a49;
      local6_1_mc142aa460f5a0a49.costMalus = Math.max(local6_1_mc142aa460f5a0a49.costMalus, arg4_mc142aa460f5a0a49);
      return local6_1_mc142aa460f5a0a49;
   }

   protected double getFloorLevel(BlockPos arg0_mbb478bcd40dd0d8a) {
      BlockGetter local2_1_mbb478bcd40dd0d8a = this.currentContext.level();
      return (this.canFloat() || this.isAmphibious()) && local2_1_mbb478bcd40dd0d8a.getFluidState(arg0_mbb478bcd40dd0d8a).is(FluidTags.WATER)
         ? arg0_mbb478bcd40dd0d8a.getY() + 0.5
         : getFloorLevel(local2_1_mbb478bcd40dd0d8a, arg0_mbb478bcd40dd0d8a);
   }

   public static PathType getPathTypeStatic(Mob arg0_mcdc62a6c4dd58fb3, BlockPos arg1_mcdc62a6c4dd58fb3) {
      return getPathTypeStatic(new PathfindingContext(arg0_mcdc62a6c4dd58fb3.level(), arg0_mcdc62a6c4dd58fb3), arg1_mcdc62a6c4dd58fb3.mutable());
   }

   @Override
   public Node getStart() {
      BlockPos.MutableBlockPos local1_1_mab6e96f3d2b999ac = new BlockPos.MutableBlockPos();
      int local2_2_mab6e96f3d2b999ac = this.mob.getBlockY();
      BlockState local3_3_mab6e96f3d2b999ac = this.currentContext
         .getBlockState(local1_1_mab6e96f3d2b999ac.set(this.mob.getX(), local2_2_mab6e96f3d2b999ac, this.mob.getZ()));
      if (!this.mob.canStandOnFluid(local3_3_mab6e96f3d2b999ac.getFluidState())) {
         if (this.canFloat() && this.mob.isInWater()) {
            while (true) {
               if (!local3_3_mab6e96f3d2b999ac.is(Blocks.WATER) && local3_3_mab6e96f3d2b999ac.getFluidState() != Fluids.WATER.getSource(false)) {
                  local2_2_mab6e96f3d2b999ac--;
                  break;
               }

               local3_3_mab6e96f3d2b999ac = this.currentContext
                  .getBlockState(local1_1_mab6e96f3d2b999ac.set(this.mob.getX(), ++local2_2_mab6e96f3d2b999ac, this.mob.getZ()));
            }
         } else if (this.mob.onGround()) {
            local2_2_mab6e96f3d2b999ac = Mth.floor(this.mob.getY() + 0.5);
         } else {
            local1_1_mab6e96f3d2b999ac.set(this.mob.getX(), this.mob.getY() + 1.0, this.mob.getZ());

            while (local1_1_mab6e96f3d2b999ac.getY() > this.currentContext.level().getMinY()) {
               local2_2_mab6e96f3d2b999ac = local1_1_mab6e96f3d2b999ac.getY();
               local1_1_mab6e96f3d2b999ac.setY(local1_1_mab6e96f3d2b999ac.getY() - 1);
               BlockState local4_9_mab6e96f3d2b999ac = this.currentContext.getBlockState(local1_1_mab6e96f3d2b999ac);
               if (!local4_9_mab6e96f3d2b999ac.isAir() && !local4_9_mab6e96f3d2b999ac.isPathfindable(PathComputationType.LAND)) {
                  break;
               }
            }
         }
      } else {
         while (this.mob.canStandOnFluid(local3_3_mab6e96f3d2b999ac.getFluidState())) {
            local3_3_mab6e96f3d2b999ac = this.currentContext
               .getBlockState(local1_1_mab6e96f3d2b999ac.set(this.mob.getX(), ++local2_2_mab6e96f3d2b999ac, this.mob.getZ()));
         }

         local2_2_mab6e96f3d2b999ac--;
      }

      BlockPos local4_14_mab6e96f3d2b999ac = this.mob.blockPosition();
      if (!this.canStartAt(local1_1_mab6e96f3d2b999ac.set(local4_14_mab6e96f3d2b999ac.getX(), local2_2_mab6e96f3d2b999ac, local4_14_mab6e96f3d2b999ac.getZ()))) {
         AABB local5_15_mab6e96f3d2b999ac = this.mob.getBoundingBox();
         if (this.canStartAt(local1_1_mab6e96f3d2b999ac.set(local5_15_mab6e96f3d2b999ac.minX, local2_2_mab6e96f3d2b999ac, local5_15_mab6e96f3d2b999ac.minZ))
            || this.canStartAt(local1_1_mab6e96f3d2b999ac.set(local5_15_mab6e96f3d2b999ac.minX, local2_2_mab6e96f3d2b999ac, local5_15_mab6e96f3d2b999ac.maxZ))
            || this.canStartAt(local1_1_mab6e96f3d2b999ac.set(local5_15_mab6e96f3d2b999ac.maxX, local2_2_mab6e96f3d2b999ac, local5_15_mab6e96f3d2b999ac.minZ))
            || this.canStartAt(local1_1_mab6e96f3d2b999ac.set(local5_15_mab6e96f3d2b999ac.maxX, local2_2_mab6e96f3d2b999ac, local5_15_mab6e96f3d2b999ac.maxZ))) {
            return this.getStartNode(local1_1_mab6e96f3d2b999ac);
         }
      }

      return this.getStartNode(new BlockPos(local4_14_mab6e96f3d2b999ac.getX(), local2_2_mab6e96f3d2b999ac, local4_14_mab6e96f3d2b999ac.getZ()));
   }

   private double getMobJumpHeight() {
      return Math.max(1.125, this.mob.maxUpStep());
   }

   @Nullable
   private Node tryJumpOn(
      int arg0_m6e638732c78f0412,
      int arg1_m6e638732c78f0412,
      int arg2_m6e638732c78f0412,
      int arg3_m6e638732c78f0412,
      double arg4_m6e638732c78f0412,
      Direction arg5_m6e638732c78f0412,
      PathType arg6_m6e638732c78f0412,
      BlockPos.MutableBlockPos arg7_m6e638732c78f0412
   ) {
      Node local10_1_m6e638732c78f0412 = this.findAcceptedNode(
         arg0_m6e638732c78f0412,
         arg1_m6e638732c78f0412 + 1,
         arg2_m6e638732c78f0412,
         arg3_m6e638732c78f0412 - 1,
         arg4_m6e638732c78f0412,
         arg5_m6e638732c78f0412,
         arg6_m6e638732c78f0412
      );
      if (local10_1_m6e638732c78f0412 == null) {
         return null;
      }

      if (this.mob.getBbWidth() >= 1.0F) {
         return local10_1_m6e638732c78f0412;
      }

      if (local10_1_m6e638732c78f0412.type != PathType.OPEN && local10_1_m6e638732c78f0412.type != PathType.WALKABLE) {
         return local10_1_m6e638732c78f0412;
      }

      double local11_5_m6e638732c78f0412 = arg0_m6e638732c78f0412 - arg5_m6e638732c78f0412.getStepX() + 0.5;
      double local13_6_m6e638732c78f0412 = arg2_m6e638732c78f0412 - arg5_m6e638732c78f0412.getStepZ() + 0.5;
      double local15_7_m6e638732c78f0412 = this.mob.getBbWidth() / 2.0;
      AABB local17_8_m6e638732c78f0412 = new AABB(
         local11_5_m6e638732c78f0412 - local15_7_m6e638732c78f0412,
         this.getFloorLevel(arg7_m6e638732c78f0412.set(local11_5_m6e638732c78f0412, arg1_m6e638732c78f0412 + 1, local13_6_m6e638732c78f0412)) + 0.001,
         local13_6_m6e638732c78f0412 - local15_7_m6e638732c78f0412,
         local11_5_m6e638732c78f0412 + local15_7_m6e638732c78f0412,
         this.mob.getBbHeight()
            + this.getFloorLevel(
               arg7_m6e638732c78f0412.set((double)local10_1_m6e638732c78f0412.x, (double)local10_1_m6e638732c78f0412.y, (double)local10_1_m6e638732c78f0412.z)
            )
            - 0.002,
         local13_6_m6e638732c78f0412 + local15_7_m6e638732c78f0412
      );
      return this.hasCollisions(local17_8_m6e638732c78f0412) ? null : local10_1_m6e638732c78f0412;
   }

   protected boolean isAmphibious() {
      return false;
   }

   public static PathType getPathTypeStatic(PathfindingContext arg0_m58cd409aa780a0ff, BlockPos.MutableBlockPos arg1_m58cd409aa780a0ff) {
      int local2_1_m58cd409aa780a0ff = arg1_m58cd409aa780a0ff.getX();
      int local3_2_m58cd409aa780a0ff = arg1_m58cd409aa780a0ff.getY();
      int local4_3_m58cd409aa780a0ff = arg1_m58cd409aa780a0ff.getZ();
      PathType local5_4_m58cd409aa780a0ff = arg0_m58cd409aa780a0ff.getPathTypeFromState(
         local2_1_m58cd409aa780a0ff, local3_2_m58cd409aa780a0ff, local4_3_m58cd409aa780a0ff
      );
      if (local5_4_m58cd409aa780a0ff == PathType.OPEN && local3_2_m58cd409aa780a0ff >= arg0_m58cd409aa780a0ff.level().getMinY() + 1) {
         return switch (arg0_m58cd409aa780a0ff.getPathTypeFromState(local2_1_m58cd409aa780a0ff, local3_2_m58cd409aa780a0ff - 1, local4_3_m58cd409aa780a0ff)) {
            case OPEN, WATER, LAVA, WALKABLE -> PathType.OPEN;
            case DAMAGE_FIRE -> PathType.DAMAGE_FIRE;
            case DAMAGE_OTHER -> PathType.DAMAGE_OTHER;
            case STICKY_HONEY -> PathType.STICKY_HONEY;
            case POWDER_SNOW -> PathType.DANGER_POWDER_SNOW;
            case DAMAGE_CAUTIOUS -> PathType.DAMAGE_CAUTIOUS;
            case TRAPDOOR -> PathType.DANGER_TRAPDOOR;
            default -> checkNeighbourBlocks(
               arg0_m58cd409aa780a0ff, local2_1_m58cd409aa780a0ff, local3_2_m58cd409aa780a0ff, local4_3_m58cd409aa780a0ff, PathType.WALKABLE
            );
         };
      } else {
         return local5_4_m58cd409aa780a0ff;
      }
   }

   protected static PathType getPathTypeFromState(BlockGetter arg0_mea64c74d66f16364, BlockPos arg1_mea64c74d66f16364) {
      BlockState local2_1_mea64c74d66f16364 = arg0_mea64c74d66f16364.getBlockState(arg1_mea64c74d66f16364);
      Block local3_2_mea64c74d66f16364 = local2_1_mea64c74d66f16364.getBlock();
      if (local2_1_mea64c74d66f16364.isAir()) {
         return PathType.OPEN;
      }

      if (local2_1_mea64c74d66f16364.is(BlockTags.TRAPDOORS)
         || local2_1_mea64c74d66f16364.is(Blocks.LILY_PAD)
         || local2_1_mea64c74d66f16364.is(Blocks.BIG_DRIPLEAF)) {
         return PathType.TRAPDOOR;
      }

      if (local2_1_mea64c74d66f16364.is(Blocks.POWDER_SNOW)) {
         return PathType.POWDER_SNOW;
      }

      if (local2_1_mea64c74d66f16364.is(Blocks.CACTUS) || local2_1_mea64c74d66f16364.is(Blocks.SWEET_BERRY_BUSH)) {
         return PathType.DAMAGE_OTHER;
      }

      if (local2_1_mea64c74d66f16364.is(Blocks.HONEY_BLOCK)) {
         return PathType.STICKY_HONEY;
      }

      if (local2_1_mea64c74d66f16364.is(Blocks.COCOA)) {
         return PathType.COCOA;
      }

      if (!local2_1_mea64c74d66f16364.is(Blocks.WITHER_ROSE) && !local2_1_mea64c74d66f16364.is(Blocks.POINTED_DRIPSTONE)) {
         FluidState local4_11_mea64c74d66f16364 = local2_1_mea64c74d66f16364.getFluidState();
         if (local4_11_mea64c74d66f16364.is(FluidTags.LAVA)) {
            return PathType.LAVA;
         }

         if (isBurningBlock(local2_1_mea64c74d66f16364)) {
            return PathType.DAMAGE_FIRE;
         }

         if (local3_2_mea64c74d66f16364 instanceof DoorBlock local5_14_mea64c74d66f16364) {
            if (local2_1_mea64c74d66f16364.getValue(DoorBlock.OPEN)) {
               return PathType.DOOR_OPEN;
            } else {
               return local5_14_mea64c74d66f16364.type().canOpenByHand() ? PathType.DOOR_WOOD_CLOSED : PathType.DOOR_IRON_CLOSED;
            }
         } else {
            if (local3_2_mea64c74d66f16364 instanceof BaseRailBlock) {
               return PathType.RAIL;
            }

            if (local3_2_mea64c74d66f16364 instanceof LeavesBlock) {
               return PathType.LEAVES;
            }

            if (!local2_1_mea64c74d66f16364.is(BlockTags.FENCES)
               && !local2_1_mea64c74d66f16364.is(BlockTags.WALLS)
               && (!(local3_2_mea64c74d66f16364 instanceof FenceGateBlock) || local2_1_mea64c74d66f16364.getValue(FenceGateBlock.OPEN))) {
               if (!local2_1_mea64c74d66f16364.isPathfindable(PathComputationType.LAND)) {
                  return PathType.BLOCKED;
               } else {
                  return local4_11_mea64c74d66f16364.is(FluidTags.WATER) ? PathType.WATER : PathType.OPEN;
               }
            } else {
               return PathType.FENCE;
            }
         }
      } else {
         return PathType.DAMAGE_CAUTIOUS;
      }
   }

   private Node tryFindFirstGroundNodeBelow(int arg0_m90419022e01fed0f, int arg1_m90419022e01fed0f, int arg2_m90419022e01fed0f) {
      for (int local4_1_m90419022e01fed0f = arg1_m90419022e01fed0f - 1; local4_1_m90419022e01fed0f >= this.mob.level().getMinY(); local4_1_m90419022e01fed0f--) {
         if (arg1_m90419022e01fed0f - local4_1_m90419022e01fed0f > this.mob.getMaxFallDistance()) {
            return this.getBlockedNode(arg0_m90419022e01fed0f, local4_1_m90419022e01fed0f, arg2_m90419022e01fed0f);
         }

         PathType local5_3_m90419022e01fed0f = this.getCachedPathType(arg0_m90419022e01fed0f, local4_1_m90419022e01fed0f, arg2_m90419022e01fed0f);
         float local6_4_m90419022e01fed0f = this.mob.getPathfindingMalus(local5_3_m90419022e01fed0f);
         if (local5_3_m90419022e01fed0f != PathType.OPEN) {
            if (local6_4_m90419022e01fed0f >= 0.0F) {
               return this.getNodeAndUpdateCostToMax(
                  arg0_m90419022e01fed0f, local4_1_m90419022e01fed0f, arg2_m90419022e01fed0f, local5_3_m90419022e01fed0f, local6_4_m90419022e01fed0f
               );
            }

            return this.getBlockedNode(arg0_m90419022e01fed0f, local4_1_m90419022e01fed0f, arg2_m90419022e01fed0f);
         }
      }

      return this.getBlockedNode(arg0_m90419022e01fed0f, arg1_m90419022e01fed0f, arg2_m90419022e01fed0f);
   }

   private boolean canReachWithoutCollision(Node arg0_m7eac4b9718174e78) {
      AABB local2_1_m7eac4b9718174e78 = this.mob.getBoundingBox();
      Vec3 local3_2_m7eac4b9718174e78 = new Vec3(
         arg0_m7eac4b9718174e78.x - this.mob.getX() + local2_1_m7eac4b9718174e78.getXsize() / 2.0,
         arg0_m7eac4b9718174e78.y - this.mob.getY() + local2_1_m7eac4b9718174e78.getYsize() / 2.0,
         arg0_m7eac4b9718174e78.z - this.mob.getZ() + local2_1_m7eac4b9718174e78.getZsize() / 2.0
      );
      int local4_3_m7eac4b9718174e78 = Mth.ceil(local3_2_m7eac4b9718174e78.length() / local2_1_m7eac4b9718174e78.getSize());
      local3_2_m7eac4b9718174e78 = local3_2_m7eac4b9718174e78.scale(1.0F / local4_3_m7eac4b9718174e78);

      for (int local5_4_m7eac4b9718174e78 = 1; local5_4_m7eac4b9718174e78 <= local4_3_m7eac4b9718174e78; local5_4_m7eac4b9718174e78++) {
         local2_1_m7eac4b9718174e78 = local2_1_m7eac4b9718174e78.move(local3_2_m7eac4b9718174e78);
         if (this.hasCollisions(local2_1_m7eac4b9718174e78)) {
            return false;
         }
      }

      return true;
   }
}
