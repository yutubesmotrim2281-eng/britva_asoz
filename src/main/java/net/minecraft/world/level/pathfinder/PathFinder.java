package net.minecraft.world.level.pathfinder;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;

public class PathFinder {
   private static final float FUDGING = 1.5F;
   private final Node[] neighbors = new Node[32];
   private int maxVisitedNodes;
   private final NodeEvaluator nodeEvaluator;
   private static final boolean DEBUG = false;
   private final BinaryHeap openSet = new BinaryHeap();

   public void setMaxVisitedNodes(int arg0_m9077c52aaf0d3efb) {
      this.maxVisitedNodes = arg0_m9077c52aaf0d3efb;
   }

   public PathFinder(NodeEvaluator arg0_mb074c6f73ceb4d2e, int arg1_mb074c6f73ceb4d2e) {
      this.nodeEvaluator = arg0_mb074c6f73ceb4d2e;
      this.maxVisitedNodes = arg1_mb074c6f73ceb4d2e;
   }

   private Path reconstructPath(Node arg0_m8c989789a6ea56ec, BlockPos arg1_m8c989789a6ea56ec, boolean arg2_m8c989789a6ea56ec) {
      List<Node> local4_1_m8c989789a6ea56ec = Lists.newArrayList();
      Node local5_2_m8c989789a6ea56ec = arg0_m8c989789a6ea56ec;
      local4_1_m8c989789a6ea56ec.add(0, arg0_m8c989789a6ea56ec);

      while (local5_2_m8c989789a6ea56ec.cameFrom != null) {
         local5_2_m8c989789a6ea56ec = local5_2_m8c989789a6ea56ec.cameFrom;
         local4_1_m8c989789a6ea56ec.add(0, local5_2_m8c989789a6ea56ec);
      }

      return new Path(local4_1_m8c989789a6ea56ec, arg1_m8c989789a6ea56ec, arg2_m8c989789a6ea56ec);
   }

   protected float distance(Node arg0_mb240f03a7efd3c71, Node arg1_mb240f03a7efd3c71) {
      return arg0_mb240f03a7efd3c71.distanceTo(arg1_mb240f03a7efd3c71);
   }

   @Nullable
   public Path findPath(
      PathNavigationRegion arg0_mab940a2a07a29db3,
      Mob arg1_mab940a2a07a29db3,
      Set<BlockPos> arg2_mab940a2a07a29db3,
      float arg3_mab940a2a07a29db3,
      int arg4_mab940a2a07a29db3,
      float arg5_mab940a2a07a29db3
   ) {
      this.openSet.clear();
      this.nodeEvaluator.prepare(arg0_mab940a2a07a29db3, arg1_mab940a2a07a29db3);
      Node local7_1_mab940a2a07a29db3 = this.nodeEvaluator.getStart();
      if (local7_1_mab940a2a07a29db3 == null) {
         return null;
      }

      Map<Target, BlockPos> local8_3_mab940a2a07a29db3 = arg2_mab940a2a07a29db3.stream()
         .collect(
            Collectors.toMap(
               arg0_m8e99aca1b14a4e99 -> this.nodeEvaluator
                  .getTarget(arg0_m8e99aca1b14a4e99.getX(), arg0_m8e99aca1b14a4e99.getY(), arg0_m8e99aca1b14a4e99.getZ()),
               Function.identity()
            )
         );
      Path local9_4_mab940a2a07a29db3 = this.findPath(
         local7_1_mab940a2a07a29db3, local8_3_mab940a2a07a29db3, arg3_mab940a2a07a29db3, arg4_mab940a2a07a29db3, arg5_mab940a2a07a29db3
      );
      this.nodeEvaluator.done();
      return local9_4_mab940a2a07a29db3;
   }

   @Nullable
   private Path findPath(
      Node arg0_mebe6136847fcbe11,
      Map<Target, BlockPos> arg1_mebe6136847fcbe11,
      float arg2_mebe6136847fcbe11,
      int arg3_mebe6136847fcbe11,
      float arg4_mebe6136847fcbe11
   ) {
      ProfilerFiller local6_1_mebe6136847fcbe11 = Profiler.get();
      local6_1_mebe6136847fcbe11.push("find_path");
      local6_1_mebe6136847fcbe11.markForCharting(MetricCategory.PATH_FINDING);
      Set<Target> local7_2_mebe6136847fcbe11 = arg1_mebe6136847fcbe11.keySet();
      arg0_mebe6136847fcbe11.g = 0.0F;
      arg0_mebe6136847fcbe11.h = this.getBestH(arg0_mebe6136847fcbe11, local7_2_mebe6136847fcbe11);
      arg0_mebe6136847fcbe11.f = arg0_mebe6136847fcbe11.h;
      this.openSet.clear();
      this.openSet.insert(arg0_mebe6136847fcbe11);
      Set<Node> local8_3_mebe6136847fcbe11 = ImmutableSet.of();
      int local9_4_mebe6136847fcbe11 = 0;
      Set<Target> local10_5_mebe6136847fcbe11 = Sets.newHashSetWithExpectedSize(local7_2_mebe6136847fcbe11.size());
      int local11_6_mebe6136847fcbe11 = (int)(this.maxVisitedNodes * arg4_mebe6136847fcbe11);

      while (!this.openSet.isEmpty()) {
         if (++local9_4_mebe6136847fcbe11 >= local11_6_mebe6136847fcbe11) {
            break;
         }

         Node local12_8_mebe6136847fcbe11 = this.openSet.pop();
         local12_8_mebe6136847fcbe11.closed = true;

         for (Target local14_10_mebe6136847fcbe11 : local7_2_mebe6136847fcbe11) {
            if (local12_8_mebe6136847fcbe11.distanceManhattan(local14_10_mebe6136847fcbe11) <= arg3_mebe6136847fcbe11) {
               local14_10_mebe6136847fcbe11.setReached();
               local10_5_mebe6136847fcbe11.add(local14_10_mebe6136847fcbe11);
            }
         }

         if (!local10_5_mebe6136847fcbe11.isEmpty()) {
            break;
         }

         if (!(local12_8_mebe6136847fcbe11.distanceTo(arg0_mebe6136847fcbe11) >= arg2_mebe6136847fcbe11)) {
            int local13_14_mebe6136847fcbe11 = this.nodeEvaluator.getNeighbors(this.neighbors, local12_8_mebe6136847fcbe11);

            for (int local14_15_mebe6136847fcbe11 = 0; local14_15_mebe6136847fcbe11 < local13_14_mebe6136847fcbe11; local14_15_mebe6136847fcbe11++) {
               Node local15_16_mebe6136847fcbe11 = this.neighbors[local14_15_mebe6136847fcbe11];
               float local16_17_mebe6136847fcbe11 = this.distance(local12_8_mebe6136847fcbe11, local15_16_mebe6136847fcbe11);
               local15_16_mebe6136847fcbe11.walkedDistance = local12_8_mebe6136847fcbe11.walkedDistance + local16_17_mebe6136847fcbe11;
               float local17_18_mebe6136847fcbe11 = local12_8_mebe6136847fcbe11.g + local16_17_mebe6136847fcbe11 + local15_16_mebe6136847fcbe11.costMalus;
               if (local15_16_mebe6136847fcbe11.walkedDistance < arg2_mebe6136847fcbe11
                  && (!local15_16_mebe6136847fcbe11.inOpenSet() || local17_18_mebe6136847fcbe11 < local15_16_mebe6136847fcbe11.g)) {
                  local15_16_mebe6136847fcbe11.cameFrom = local12_8_mebe6136847fcbe11;
                  local15_16_mebe6136847fcbe11.g = local17_18_mebe6136847fcbe11;
                  local15_16_mebe6136847fcbe11.h = this.getBestH(local15_16_mebe6136847fcbe11, local7_2_mebe6136847fcbe11) * 1.5F;
                  if (local15_16_mebe6136847fcbe11.inOpenSet()) {
                     this.openSet.changeCost(local15_16_mebe6136847fcbe11, local15_16_mebe6136847fcbe11.g + local15_16_mebe6136847fcbe11.h);
                  } else {
                     local15_16_mebe6136847fcbe11.f = local15_16_mebe6136847fcbe11.g + local15_16_mebe6136847fcbe11.h;
                     this.openSet.insert(local15_16_mebe6136847fcbe11);
                  }
               }
            }
         }
      }

      Optional<Path> local12_26_mebe6136847fcbe11 = !local10_5_mebe6136847fcbe11.isEmpty()
         ? local10_5_mebe6136847fcbe11.stream()
            .map(arg1_medbb565a11322aac -> this.reconstructPath(arg1_medbb565a11322aac.getBestNode(), arg1_mebe6136847fcbe11.get(arg1_medbb565a11322aac), true))
            .min(Comparator.comparingInt(Path::getNodeCount))
         : local7_2_mebe6136847fcbe11.stream()
            .map(
               arg1_m0dfa27302b718e73 -> this.reconstructPath(arg1_m0dfa27302b718e73.getBestNode(), arg1_mebe6136847fcbe11.get(arg1_m0dfa27302b718e73), false)
            )
            .min(Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount));
      local6_1_mebe6136847fcbe11.pop();
      return local12_26_mebe6136847fcbe11.isEmpty() ? null : local12_26_mebe6136847fcbe11.get();
   }

   private float getBestH(Node arg0_m199604f086eca357, Set<Target> arg1_m199604f086eca357) {
      float local3_1_m199604f086eca357 = Float.MAX_VALUE;

      for (Target local5_3_m199604f086eca357 : arg1_m199604f086eca357) {
         float local6_4_m199604f086eca357 = arg0_m199604f086eca357.distanceTo(local5_3_m199604f086eca357);
         local5_3_m199604f086eca357.updateBest(local6_4_m199604f086eca357, arg0_m199604f086eca357);
         local3_1_m199604f086eca357 = Math.min(local6_4_m199604f086eca357, local3_1_m199604f086eca357);
      }

      return local3_1_m199604f086eca357;
   }
}
