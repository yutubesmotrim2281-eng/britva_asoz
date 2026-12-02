package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class FlyNodeEvaluator extends WalkNodeEvaluator {
   private final Long2ObjectMap<PathType> pathTypeByPosCache = new Long2ObjectOpenHashMap<>();
   private static final float SMALL_MOB_SIZE = 1.0F;
   private static final float SMALL_MOB_INFLATED_START_NODE_BOUNDING_BOX = 1.1F;
   private static final int MAX_START_NODE_CANDIDATES = 10;

   @Override
   public int getNeighbors(Node[] arg0_md2af64e67c14491e, Node arg1_md2af64e67c14491e) {
      int local3_1_md2af64e67c14491e = 0;
      Node local4_2_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x, arg1_md2af64e67c14491e.y, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local4_2_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local4_2_md2af64e67c14491e;
      }

      Node local5_4_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y, arg1_md2af64e67c14491e.z);
      if (this.isOpen(local5_4_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local5_4_md2af64e67c14491e;
      }

      Node local6_6_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y, arg1_md2af64e67c14491e.z);
      if (this.isOpen(local6_6_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local6_6_md2af64e67c14491e;
      }

      Node local7_8_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x, arg1_md2af64e67c14491e.y, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local7_8_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local7_8_md2af64e67c14491e;
      }

      Node local8_10_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z);
      if (this.isOpen(local8_10_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local8_10_md2af64e67c14491e;
      }

      Node local9_12_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z);
      if (this.isOpen(local9_12_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local9_12_md2af64e67c14491e;
      }

      Node local10_14_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local10_14_md2af64e67c14491e) && this.hasMalus(local4_2_md2af64e67c14491e) && this.hasMalus(local8_10_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local10_14_md2af64e67c14491e;
      }

      Node local11_16_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z);
      if (this.isOpen(local11_16_md2af64e67c14491e) && this.hasMalus(local5_4_md2af64e67c14491e) && this.hasMalus(local8_10_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local11_16_md2af64e67c14491e;
      }

      Node local12_18_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z);
      if (this.isOpen(local12_18_md2af64e67c14491e) && this.hasMalus(local6_6_md2af64e67c14491e) && this.hasMalus(local8_10_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local12_18_md2af64e67c14491e;
      }

      Node local13_20_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local13_20_md2af64e67c14491e) && this.hasMalus(local7_8_md2af64e67c14491e) && this.hasMalus(local8_10_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local13_20_md2af64e67c14491e;
      }

      Node local14_22_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local14_22_md2af64e67c14491e) && this.hasMalus(local4_2_md2af64e67c14491e) && this.hasMalus(local9_12_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local14_22_md2af64e67c14491e;
      }

      Node local15_24_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z);
      if (this.isOpen(local15_24_md2af64e67c14491e) && this.hasMalus(local5_4_md2af64e67c14491e) && this.hasMalus(local9_12_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local15_24_md2af64e67c14491e;
      }

      Node local16_26_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z);
      if (this.isOpen(local16_26_md2af64e67c14491e) && this.hasMalus(local6_6_md2af64e67c14491e) && this.hasMalus(local9_12_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local16_26_md2af64e67c14491e;
      }

      Node local17_28_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local17_28_md2af64e67c14491e) && this.hasMalus(local7_8_md2af64e67c14491e) && this.hasMalus(local9_12_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local17_28_md2af64e67c14491e;
      }

      Node local18_30_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local18_30_md2af64e67c14491e) && this.hasMalus(local7_8_md2af64e67c14491e) && this.hasMalus(local6_6_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local18_30_md2af64e67c14491e;
      }

      Node local19_32_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local19_32_md2af64e67c14491e) && this.hasMalus(local4_2_md2af64e67c14491e) && this.hasMalus(local6_6_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local19_32_md2af64e67c14491e;
      }

      Node local20_34_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local20_34_md2af64e67c14491e) && this.hasMalus(local7_8_md2af64e67c14491e) && this.hasMalus(local5_4_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local20_34_md2af64e67c14491e;
      }

      Node local21_36_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local21_36_md2af64e67c14491e) && this.hasMalus(local4_2_md2af64e67c14491e) && this.hasMalus(local5_4_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local21_36_md2af64e67c14491e;
      }

      Node local22_38_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local22_38_md2af64e67c14491e)
         && this.hasMalus(local18_30_md2af64e67c14491e)
         && this.hasMalus(local7_8_md2af64e67c14491e)
         && this.hasMalus(local6_6_md2af64e67c14491e)
         && this.hasMalus(local8_10_md2af64e67c14491e)
         && this.hasMalus(local13_20_md2af64e67c14491e)
         && this.hasMalus(local12_18_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local22_38_md2af64e67c14491e;
      }

      Node local23_40_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local23_40_md2af64e67c14491e)
         && this.hasMalus(local19_32_md2af64e67c14491e)
         && this.hasMalus(local4_2_md2af64e67c14491e)
         && this.hasMalus(local6_6_md2af64e67c14491e)
         && this.hasMalus(local8_10_md2af64e67c14491e)
         && this.hasMalus(local10_14_md2af64e67c14491e)
         && this.hasMalus(local12_18_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local23_40_md2af64e67c14491e;
      }

      Node local24_42_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local24_42_md2af64e67c14491e)
         && this.hasMalus(local20_34_md2af64e67c14491e)
         && this.hasMalus(local7_8_md2af64e67c14491e)
         && this.hasMalus(local5_4_md2af64e67c14491e)
         && this.hasMalus(local8_10_md2af64e67c14491e)
         && this.hasMalus(local13_20_md2af64e67c14491e)
         && this.hasMalus(local11_16_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local24_42_md2af64e67c14491e;
      }

      Node local25_44_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y + 1, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local25_44_md2af64e67c14491e)
         && this.hasMalus(local21_36_md2af64e67c14491e)
         && this.hasMalus(local4_2_md2af64e67c14491e)
         && this.hasMalus(local5_4_md2af64e67c14491e)
         && this.hasMalus(local8_10_md2af64e67c14491e)
         && this.hasMalus(local10_14_md2af64e67c14491e)
         && this.hasMalus(local11_16_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local25_44_md2af64e67c14491e;
      }

      Node local26_46_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local26_46_md2af64e67c14491e)
         && this.hasMalus(local18_30_md2af64e67c14491e)
         && this.hasMalus(local7_8_md2af64e67c14491e)
         && this.hasMalus(local6_6_md2af64e67c14491e)
         && this.hasMalus(local9_12_md2af64e67c14491e)
         && this.hasMalus(local17_28_md2af64e67c14491e)
         && this.hasMalus(local16_26_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local26_46_md2af64e67c14491e;
      }

      Node local27_48_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x + 1, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local27_48_md2af64e67c14491e)
         && this.hasMalus(local19_32_md2af64e67c14491e)
         && this.hasMalus(local4_2_md2af64e67c14491e)
         && this.hasMalus(local6_6_md2af64e67c14491e)
         && this.hasMalus(local9_12_md2af64e67c14491e)
         && this.hasMalus(local14_22_md2af64e67c14491e)
         && this.hasMalus(local16_26_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local27_48_md2af64e67c14491e;
      }

      Node local28_50_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z - 1);
      if (this.isOpen(local28_50_md2af64e67c14491e)
         && this.hasMalus(local20_34_md2af64e67c14491e)
         && this.hasMalus(local7_8_md2af64e67c14491e)
         && this.hasMalus(local5_4_md2af64e67c14491e)
         && this.hasMalus(local9_12_md2af64e67c14491e)
         && this.hasMalus(local17_28_md2af64e67c14491e)
         && this.hasMalus(local15_24_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local28_50_md2af64e67c14491e;
      }

      Node local29_52_md2af64e67c14491e = this.findAcceptedNode(arg1_md2af64e67c14491e.x - 1, arg1_md2af64e67c14491e.y - 1, arg1_md2af64e67c14491e.z + 1);
      if (this.isOpen(local29_52_md2af64e67c14491e)
         && this.hasMalus(local21_36_md2af64e67c14491e)
         && this.hasMalus(local4_2_md2af64e67c14491e)
         && this.hasMalus(local5_4_md2af64e67c14491e)
         && this.hasMalus(local9_12_md2af64e67c14491e)
         && this.hasMalus(local14_22_md2af64e67c14491e)
         && this.hasMalus(local15_24_md2af64e67c14491e)) {
         arg0_md2af64e67c14491e[local3_1_md2af64e67c14491e++] = local29_52_md2af64e67c14491e;
      }

      return local3_1_md2af64e67c14491e;
   }

   @Override
   public Target getTarget(double arg0_m0b836291507755d5, double arg1_m0b836291507755d5, double arg2_m0b836291507755d5) {
      return this.getTargetNodeAt(arg0_m0b836291507755d5, arg1_m0b836291507755d5, arg2_m0b836291507755d5);
   }

   private boolean isOpen(@Nullable Node arg0_mb03804aae58dd523) {
      return arg0_mb03804aae58dd523 != null && !arg0_mb03804aae58dd523.closed;
   }

   @Override
   public void prepare(PathNavigationRegion arg0_m70e3ddc5d1ba6c5f, Mob arg1_m70e3ddc5d1ba6c5f) {
      super.prepare(arg0_m70e3ddc5d1ba6c5f, arg1_m70e3ddc5d1ba6c5f);
      this.pathTypeByPosCache.clear();
      arg1_m70e3ddc5d1ba6c5f.onPathfindingStart();
   }

   @Override
   protected boolean canStartAt(BlockPos arg0_m12c415dd16d4f390) {
      PathType local2_1_m12c415dd16d4f390 = this.getCachedPathType(arg0_m12c415dd16d4f390.getX(), arg0_m12c415dd16d4f390.getY(), arg0_m12c415dd16d4f390.getZ());
      return this.mob.getPathfindingMalus(local2_1_m12c415dd16d4f390) >= 0.0F;
   }

   @Override
   protected PathType getCachedPathType(int arg0_m1dc661d248edcb92, int arg1_m1dc661d248edcb92, int arg2_m1dc661d248edcb92) {
      return this.pathTypeByPosCache
         .computeIfAbsent(
            BlockPos.asLong(arg0_m1dc661d248edcb92, arg1_m1dc661d248edcb92, arg2_m1dc661d248edcb92),
            arg3_m10f04d3637e98793 -> this.getPathTypeOfMob(
               this.currentContext, arg0_m1dc661d248edcb92, arg1_m1dc661d248edcb92, arg2_m1dc661d248edcb92, this.mob
            )
         );
   }

   private Iterable<BlockPos> iteratePathfindingStartNodeCandidatePositions(Mob arg0_md246e9e101833155) {
      AABB local2_1_md246e9e101833155 = arg0_md246e9e101833155.getBoundingBox();
      boolean local3_4_md246e9e101833155 = local2_1_md246e9e101833155.getSize() < 1.0;
      if (!local3_4_md246e9e101833155) {
         return List.of(
            BlockPos.containing(local2_1_md246e9e101833155.minX, arg0_md246e9e101833155.getBlockY(), local2_1_md246e9e101833155.minZ),
            BlockPos.containing(local2_1_md246e9e101833155.minX, arg0_md246e9e101833155.getBlockY(), local2_1_md246e9e101833155.maxZ),
            BlockPos.containing(local2_1_md246e9e101833155.maxX, arg0_md246e9e101833155.getBlockY(), local2_1_md246e9e101833155.minZ),
            BlockPos.containing(local2_1_md246e9e101833155.maxX, arg0_md246e9e101833155.getBlockY(), local2_1_md246e9e101833155.maxZ)
         );
      }

      double local4_6_md246e9e101833155 = Math.max(0.0, 1.1F - local2_1_md246e9e101833155.getZsize());
      double local6_7_md246e9e101833155 = Math.max(0.0, 1.1F - local2_1_md246e9e101833155.getXsize());
      double local8_8_md246e9e101833155 = Math.max(0.0, 1.1F - local2_1_md246e9e101833155.getYsize());
      AABB local10_9_md246e9e101833155 = local2_1_md246e9e101833155.inflate(local6_7_md246e9e101833155, local8_8_md246e9e101833155, local4_6_md246e9e101833155);
      return BlockPos.randomBetweenClosed(
         arg0_md246e9e101833155.getRandom(),
         10,
         Mth.floor(local10_9_md246e9e101833155.minX),
         Mth.floor(local10_9_md246e9e101833155.minY),
         Mth.floor(local10_9_md246e9e101833155.minZ),
         Mth.floor(local10_9_md246e9e101833155.maxX),
         Mth.floor(local10_9_md246e9e101833155.maxY),
         Mth.floor(local10_9_md246e9e101833155.maxZ)
      );
   }

   @Nullable
   protected Node findAcceptedNode(int arg0_mf5e595157a103fd9, int arg1_mf5e595157a103fd9, int arg2_mf5e595157a103fd9) {
      Node local4_1_mf5e595157a103fd9 = null;
      PathType local5_2_mf5e595157a103fd9 = this.getCachedPathType(arg0_mf5e595157a103fd9, arg1_mf5e595157a103fd9, arg2_mf5e595157a103fd9);
      float local6_3_mf5e595157a103fd9 = this.mob.getPathfindingMalus(local5_2_mf5e595157a103fd9);
      if (local6_3_mf5e595157a103fd9 >= 0.0F) {
         local4_1_mf5e595157a103fd9 = this.getNode(arg0_mf5e595157a103fd9, arg1_mf5e595157a103fd9, arg2_mf5e595157a103fd9);
         local4_1_mf5e595157a103fd9.type = local5_2_mf5e595157a103fd9;
         local4_1_mf5e595157a103fd9.costMalus = Math.max(local4_1_mf5e595157a103fd9.costMalus, local6_3_mf5e595157a103fd9);
         if (local5_2_mf5e595157a103fd9 == PathType.WALKABLE) {
            local4_1_mf5e595157a103fd9.costMalus++;
         }
      }

      return local4_1_mf5e595157a103fd9;
   }

   @Override
   public void done() {
      this.mob.onPathfindingDone();
      this.pathTypeByPosCache.clear();
      super.done();
   }

   @Override
   public PathType getPathType(PathfindingContext arg0_m3a56f15a245e887a, int arg1_m3a56f15a245e887a, int arg2_m3a56f15a245e887a, int arg3_m3a56f15a245e887a) {
      PathType local5_1_m3a56f15a245e887a = arg0_m3a56f15a245e887a.getPathTypeFromState(arg1_m3a56f15a245e887a, arg2_m3a56f15a245e887a, arg3_m3a56f15a245e887a);
      if (local5_1_m3a56f15a245e887a == PathType.OPEN && arg2_m3a56f15a245e887a >= arg0_m3a56f15a245e887a.level().getMinY() + 1) {
         BlockPos local6_2_m3a56f15a245e887a = new BlockPos(arg1_m3a56f15a245e887a, arg2_m3a56f15a245e887a - 1, arg3_m3a56f15a245e887a);
         PathType local7_3_m3a56f15a245e887a = arg0_m3a56f15a245e887a.getPathTypeFromState(
            local6_2_m3a56f15a245e887a.getX(), local6_2_m3a56f15a245e887a.getY(), local6_2_m3a56f15a245e887a.getZ()
         );
         if (local7_3_m3a56f15a245e887a == PathType.DAMAGE_FIRE || local7_3_m3a56f15a245e887a == PathType.LAVA) {
            local5_1_m3a56f15a245e887a = PathType.DAMAGE_FIRE;
         } else if (local7_3_m3a56f15a245e887a == PathType.DAMAGE_OTHER) {
            local5_1_m3a56f15a245e887a = PathType.DAMAGE_OTHER;
         } else if (local7_3_m3a56f15a245e887a == PathType.COCOA) {
            local5_1_m3a56f15a245e887a = PathType.COCOA;
         } else if (local7_3_m3a56f15a245e887a == PathType.FENCE) {
            if (!local6_2_m3a56f15a245e887a.equals(arg0_m3a56f15a245e887a.mobPosition())) {
               local5_1_m3a56f15a245e887a = PathType.FENCE;
            }
         } else {
            local5_1_m3a56f15a245e887a = local7_3_m3a56f15a245e887a != PathType.WALKABLE
                  && local7_3_m3a56f15a245e887a != PathType.OPEN
                  && local7_3_m3a56f15a245e887a != PathType.WATER
               ? PathType.WALKABLE
               : PathType.OPEN;
         }
      }

      if (local5_1_m3a56f15a245e887a == PathType.WALKABLE || local5_1_m3a56f15a245e887a == PathType.OPEN) {
         local5_1_m3a56f15a245e887a = checkNeighbourBlocks(
            arg0_m3a56f15a245e887a, arg1_m3a56f15a245e887a, arg2_m3a56f15a245e887a, arg3_m3a56f15a245e887a, local5_1_m3a56f15a245e887a
         );
      }

      return local5_1_m3a56f15a245e887a;
   }

   @Override
   public Node getStart() {
      int local1_1_m61746ab3efaa6edb;
      if (this.canFloat() && this.mob.isInWater()) {
         local1_1_m61746ab3efaa6edb = this.mob.getBlockY();
         BlockPos.MutableBlockPos local2_2_m61746ab3efaa6edb = new BlockPos.MutableBlockPos(this.mob.getX(), local1_1_m61746ab3efaa6edb, this.mob.getZ());

         for (BlockState local3_3_m61746ab3efaa6edb = this.currentContext.getBlockState(local2_2_m61746ab3efaa6edb);
            local3_3_m61746ab3efaa6edb.is(Blocks.WATER);
            local3_3_m61746ab3efaa6edb = this.currentContext.getBlockState(local2_2_m61746ab3efaa6edb)
         ) {
            local2_2_m61746ab3efaa6edb.set(this.mob.getX(), ++local1_1_m61746ab3efaa6edb, this.mob.getZ());
         }
      } else {
         local1_1_m61746ab3efaa6edb = Mth.floor(this.mob.getY() + 0.5);
      }

      BlockPos local2_7_m61746ab3efaa6edb = BlockPos.containing(this.mob.getX(), local1_1_m61746ab3efaa6edb, this.mob.getZ());
      if (!this.canStartAt(local2_7_m61746ab3efaa6edb)) {
         for (BlockPos local4_9_m61746ab3efaa6edb : this.iteratePathfindingStartNodeCandidatePositions(this.mob)) {
            if (this.canStartAt(local4_9_m61746ab3efaa6edb)) {
               return super.getStartNode(local4_9_m61746ab3efaa6edb);
            }
         }
      }

      return super.getStartNode(local2_7_m61746ab3efaa6edb);
   }

   private boolean hasMalus(@Nullable Node arg0_m213c83b9b1cc4364) {
      return arg0_m213c83b9b1cc4364 != null && arg0_m213c83b9b1cc4364.costMalus >= 0.0F;
   }
}
