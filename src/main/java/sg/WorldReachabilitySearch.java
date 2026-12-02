package sg;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;

public final class WorldReachabilitySearch {
   public static final double рК = 1.25;
   private static final int Ду = 26;
   private static final int Д3 = 12;
   private static final int ДП = 12;
   private static final int Дэ = 38;
   private static final long Iе = 67108863L;
   private static final long Iи = 4095L;
   private static final long I诶 = 67108863L;
   private static final ThreadLocal<sg.WorldReachabilitySearch.Work> WORK_CACHE = ThreadLocal.withInitial(sg.WorldReachabilitySearch.Work::new);
   private static final byte Б = 1;
   private static final byte byteValue = 2;
   private static final byte 西 = 4;
   private static final byte Й = 8;
   private static final long PACKED_X_MASK = 67108863L;
   private static final long PACKED_Y_MASK = 4095L;
   private static final long PACKED_Z_MASK = 67108863L;
   private static final double MAX_STEP_RISE = 1.25;
   private static final double WATER_TO_LAND_UPWARD_PENALTY = 4.0;
   private static final double WATER_TO_LAND_FLAT_PENALTY = 2.0;
   private static final double PRIMARY_WATER_DIAGONAL = 1.414;
   private static final double ALTERNATE_WATER_DIAGONAL = 1.414;
   private static final double WALK_DIAGONAL = 1.414;
   private static final double STEP_UP_COST = 3.9;
   private static final double STEP_DOWN_COST = 0.5;
   private static final double DROP_TO_WATER_BASE_COST = 2.0;
   private static final double DROP_TO_LAND_BASE_COST = 2.0;
   private static final double INITIAL_PRIMARY_EXIT_BEST = Double.MAX_VALUE;
   private static final double INITIAL_ALTERNATE_EXIT_BEST = Double.MAX_VALUE;
   private static final double WATER_EXIT_UPWARD_PENALTY = 4.0;
   private static final double WATER_EXIT_FLAT_PENALTY = 2.0;
   private static final double INITIAL_PRIMARY_EXIT_DIAGONAL = 1.414;
   private static final double INITIAL_ALTERNATE_EXIT_DIAGONAL = 1.414;
   private static final double EXIT_COST_LIMIT = Double.MAX_VALUE;
   private static final double PROPAGATED_PRIMARY_EXIT_DIAGONAL = 1.414;
   private static final double PROPAGATED_ALTERNATE_EXIT_DIAGONAL = 1.414;

   public static int unpackY(long packedPosition) {
      return (int)(packedPosition << 52 >> 52);
   }

   public static int unpackZ(long packedPosition) {
      return (int)(packedPosition << 26 >> 38);
   }

   private static sg.WorldReachabilitySearch.Snap buildSnapshot(
      sg.WorldReachabilitySearch.Work work,
      int originX,
      int originY,
      int originZ,
      sg.WorldReachabilitySearch.Params params,
      int startNode
   ) {
      int settledCount = work.settledCount;
      int[] landComponentIds = new int[work.nodeCount];
      Arrays.fill(landComponentIds, -1);
      int[] queue = new int[Math.max(16, settledCount)];
      int[] landComponentSizes = new int[Math.max(16, settledCount)];
      int landComponentCount = 0;

      for (int componentSeedIndex = 0; componentSeedIndex < settledCount; componentSeedIndex++) {
         int componentSeedNode = work.settledNodes[componentSeedIndex];
         if (landComponentIds[componentSeedNode] < 0) {
            int componentSeedCell = work.nodeCells[componentSeedNode];
            if (work.isStandable(
               work.cellX(componentSeedCell),
               work.cellY(componentSeedCell),
               work.cellZ(componentSeedCell)
            )) {
               int componentId = landComponentCount++;
               int componentSize = 0;
               int queueHead = 0;
               int queueTail = 0;
               landComponentIds[componentSeedNode] = componentId;
               queue[queueTail++] = componentSeedNode;

               while (queueHead < queueTail) {
                  int componentNode = queue[queueHead++];
                  int componentCell = work.nodeCells[componentNode];
                  int componentX = work.cellX(componentCell);
                  int componentY = work.cellY(componentCell);
                  int componentZ = work.cellZ(componentCell);
                  componentSize++;

                  for (int componentOffsetX = -1; componentOffsetX <= 1; componentOffsetX++) {
                     for (int componentOffsetZ = -1; componentOffsetZ <= 1; componentOffsetZ++) {
                        if (componentOffsetX != 0 || componentOffsetZ != 0) {
                           boolean componentDiagonal = componentOffsetX != 0 && componentOffsetZ != 0;

                           for (int componentOffsetY = componentDiagonal ? 0 : -1;
                              componentOffsetY <= (componentDiagonal ? 0 : 1);
                              componentOffsetY++
                           ) {
                              int componentNeighbor = work.findNode(
                                 componentX + componentOffsetX,
                                 componentY + componentOffsetY,
                                 componentZ + componentOffsetZ
                              );
                              if (componentNeighbor >= 0
                                 && landComponentIds[componentNeighbor] < 0
                                 && work.settledCosts[componentNeighbor] >= 0
                                 && work.isStandable(
                                    componentX + componentOffsetX,
                                    componentY + componentOffsetY,
                                    componentZ + componentOffsetZ
                                 )
                                 && (
                                    !componentDiagonal
                                       || work.isStandable(
                                             componentX + componentOffsetX,
                                             componentY,
                                             componentZ
                                          )
                                          && work.isStandable(
                                             componentX,
                                             componentY,
                                             componentZ + componentOffsetZ
                                          )
                                 )) {
                                 landComponentIds[componentNeighbor] = componentId;
                                 queue[queueTail++] = componentNeighbor;
                              }
                           }
                        }
                     }
                  }
               }

               landComponentSizes[componentId] = componentSize;
            }
         }
      }

      byte[] nodeFlags = new byte[work.nodeCount];
      int mainLandCount = 0;
      if (landComponentCount > 0) {
         int largestComponent = 0;

         for (int componentSizeIndex = 0; componentSizeIndex < landComponentCount; componentSizeIndex++) {
            largestComponent = Math.max(largestComponent, landComponentSizes[componentSizeIndex]);
         }

         int mainLandThreshold = Math.min(largestComponent, Math.max(40, largestComponent / 4));

         for (int mainLandIndex = 0; mainLandIndex < settledCount; mainLandIndex++) {
            int mainLandNode = work.settledNodes[mainLandIndex];
            if (landComponentIds[mainLandNode] >= 0
               && landComponentSizes[landComponentIds[mainLandNode]] >= mainLandThreshold) {
               nodeFlags[mainLandNode] = (byte)(nodeFlags[mainLandNode] | 1);
               mainLandCount++;
            }
         }
      }

      int[] exitCosts = new int[work.nodeCount];
      Arrays.fill(exitCosts, -1);
      int[] alternateExitCosts = new int[work.nodeCount];
      boolean[] waterNodes = new boolean[work.nodeCount];
      int waterCount = 0;

      for (int waterIndex = 0; waterIndex < settledCount; waterIndex++) {
         int waterNode = work.settledNodes[waterIndex];
         int waterCell = work.nodeCells[waterNode];
         int waterX = work.cellX(waterCell);
         int waterY = work.cellY(waterCell);
         int waterZ = work.cellZ(waterCell);
         if (!work.isStandable(waterX, waterY, waterZ)
            && work.isWaterSurface(waterX, waterY, waterZ)) {
            waterNodes[waterNode] = true;
            waterCount++;
         }
      }

      int waterTouchedCount = 0;

      for (int waterTouchedIndex = 0; waterTouchedIndex < settledCount; waterTouchedIndex++) {
         int waterTouchedNode = work.settledNodes[waterTouchedIndex];
         int pathPredecessor = work.predecessors[waterTouchedNode];
         if (waterNodes[waterTouchedNode]
            || pathPredecessor >= 0 && (nodeFlags[pathPredecessor] & 8) != 0) {
            nodeFlags[waterTouchedNode] = (byte)(nodeFlags[waterTouchedNode] | 8);
            waterTouchedCount++;
         }
      }

      int exitCount = 0;
      if (waterCount > 0 && mainLandCount > 0) {
         double waterCost = params.waterCost;
         double alternateWaterCost = params.effectiveAlternateWaterCost();
         double[] bestExitCosts = new double[work.nodeCount];
         double[] bestAlternateExitCosts = new double[work.nodeCount];
         Arrays.fill(bestExitCosts, Double.POSITIVE_INFINITY);
         work.heapSize = 0;

         for (int exitSeedIndex = 0; exitSeedIndex < settledCount; exitSeedIndex++) {
            int exitSeedNode = work.settledNodes[exitSeedIndex];
            if (waterNodes[exitSeedNode]) {
               int exitSeedCell = work.nodeCells[exitSeedNode];
               int exitSeedX = work.cellX(exitSeedCell);
               int exitSeedY = work.cellY(exitSeedCell);
               int exitSeedZ = work.cellZ(exitSeedCell);
               double bestExitCost = INITIAL_PRIMARY_EXIT_BEST;
               double bestAlternateExitCost = INITIAL_ALTERNATE_EXIT_BEST;

               for (int exitOffsetX = -1; exitOffsetX <= 1; exitOffsetX++) {
                  for (int exitOffsetZ = -1; exitOffsetZ <= 1; exitOffsetZ++) {
                     if (exitOffsetX != 0 || exitOffsetZ != 0) {
                        boolean exitDiagonal = exitOffsetX != 0 && exitOffsetZ != 0;

                        for (int exitOffsetY = exitDiagonal ? 0 : -1;
                           exitOffsetY <= (exitDiagonal ? 0 : 1);
                           exitOffsetY++
                        ) {
                           int exitLandNeighbor = work.findNode(
                              exitSeedX + exitOffsetX,
                              exitSeedY + exitOffsetY,
                              exitSeedZ + exitOffsetZ
                           );
                           if (exitLandNeighbor >= 0
                              && (nodeFlags[exitLandNeighbor] & 1) != 0
                              && (
                                 !exitDiagonal
                                    || work.isStandableOrWater(
                                          exitSeedX + exitOffsetX,
                                          exitSeedY,
                                          exitSeedZ
                                       )
                                       && work.isStandableOrWater(
                                          exitSeedX,
                                          exitSeedY,
                                          exitSeedZ + exitOffsetZ
                                       )
                              )) {
                              double exitTransitionPenalty = exitOffsetY > 0 ? WATER_EXIT_UPWARD_PENALTY : WATER_EXIT_FLAT_PENALTY;
                              double initialExitCost = (exitDiagonal ? INITIAL_PRIMARY_EXIT_DIAGONAL : 1.0) * waterCost
                                 + exitTransitionPenalty;
                              if (initialExitCost < bestExitCost) {
                                 bestExitCost = initialExitCost;
                                 bestAlternateExitCost = (exitDiagonal ? INITIAL_ALTERNATE_EXIT_DIAGONAL : 1.0) * alternateWaterCost
                                    + exitTransitionPenalty;
                              }
                           }
                        }
                     }
                  }
               }

               if (bestExitCost < EXIT_COST_LIMIT) {
                  bestExitCosts[exitSeedNode] = bestExitCost;
                  bestAlternateExitCosts[exitSeedNode] = bestAlternateExitCost;
                  work.pushHeap(bestExitCost, exitSeedNode);
               }
            }
         }

         while (work.heapSize > 0) {
            int exitNode = work.popHeap();
            double exitCost = work.lastPoppedCost;
            if (exitCosts[exitNode] < 0) {
               exitCosts[exitNode] = (int)Math.round(exitCost);
               alternateExitCosts[exitNode] = (int)Math.round(bestAlternateExitCosts[exitNode]);
               exitCount++;
               int exitCell = work.nodeCells[exitNode];
               int exitX = work.cellX(exitCell);
               int exitY = work.cellY(exitCell);
               int exitZ = work.cellZ(exitCell);

               for (int propagationOffsetX = -1; propagationOffsetX <= 1; propagationOffsetX++) {
                  for (int propagationOffsetZ = -1; propagationOffsetZ <= 1; propagationOffsetZ++) {
                     if (propagationOffsetX != 0 || propagationOffsetZ != 0) {
                        boolean propagationDiagonal = propagationOffsetX != 0 && propagationOffsetZ != 0;

                        for (int propagationOffsetY = 0;
                           propagationOffsetY <= (propagationDiagonal ? 0 : 1);
                           propagationOffsetY++
                        ) {
                           int exitWaterNeighbor = work.findNode(
                              exitX + propagationOffsetX,
                              exitY + propagationOffsetY,
                              exitZ + propagationOffsetZ
                           );
                           if (exitWaterNeighbor >= 0
                              && waterNodes[exitWaterNeighbor]
                              && exitCosts[exitWaterNeighbor] < 0
                              && (
                                 !propagationDiagonal
                                    || work.isStandableOrWater(
                                          exitX + propagationOffsetX,
                                          exitY,
                                          exitZ
                                       )
                                       && work.isStandableOrWater(
                                          exitX,
                                          exitY,
                                          exitZ + propagationOffsetZ
                                       )
                              )) {
                              double propagatedExitCost = exitCost
                                 + (propagationDiagonal ? PROPAGATED_PRIMARY_EXIT_DIAGONAL : 1.0) * waterCost;
                              if (!(bestExitCosts[exitWaterNeighbor] <= propagatedExitCost)) {
                                 bestExitCosts[exitWaterNeighbor] = propagatedExitCost;
                                 bestAlternateExitCosts[exitWaterNeighbor] = bestAlternateExitCosts[exitNode]
                                    + (propagationDiagonal ? PROPAGATED_ALTERNATE_EXIT_DIAGONAL : 1.0) * alternateWaterCost;
                                 work.pushHeap(propagatedExitCost, exitWaterNeighbor);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         for (int knownExitIndex = 0; knownExitIndex < settledCount; knownExitIndex++) {
            int knownExitNode = work.settledNodes[knownExitIndex];
            if (exitCosts[knownExitNode] >= 0) {
               nodeFlags[knownExitNode] = (byte)(nodeFlags[knownExitNode] | 4);
            }
         }
      }

      int[] reverseOffsets = new int[work.nodeCount + 1];

      for (int edgeCountIndex = 0; edgeCountIndex < work.edgeCount; edgeCountIndex++) {
         if (work.settledCosts[work.edgeTargets[edgeCountIndex]] >= 0
            && work.settledCosts[work.edgeSources[edgeCountIndex]] >= 0) {
            reverseOffsets[work.edgeTargets[edgeCountIndex] + 1]++;
         }
      }

      for (int prefixNode = 0; prefixNode < work.nodeCount; prefixNode++) {
         reverseOffsets[prefixNode + 1] = reverseOffsets[prefixNode + 1]
            + reverseOffsets[prefixNode];
      }

      int[] reverseWriteOffsets = Arrays.copyOf(reverseOffsets, work.nodeCount);
      int[] reverseSources = new int[Math.max(1, reverseOffsets[work.nodeCount])];

      for (int edgeWriteIndex = 0; edgeWriteIndex < work.edgeCount; edgeWriteIndex++) {
         int edgeTarget = work.edgeTargets[edgeWriteIndex];
         int edgeSource = work.edgeSources[edgeWriteIndex];
         if (work.settledCosts[edgeTarget] >= 0 && work.settledCosts[edgeSource] >= 0) {
            reverseSources[reverseWriteOffsets[edgeTarget]++] = edgeSource;
         }
      }

      boolean[] returnableNodes = new boolean[work.nodeCount];
      int returnableCount = 0;
      if (mainLandCount > 0) {
         returnableCount = markReturnableNodes(
            work,
            nodeFlags,
            true,
            -1,
            reverseOffsets,
            reverseSources,
            returnableNodes,
            queue
         );
         if (!returnableNodes[startNode]) {
            Arrays.fill(returnableNodes, false);
            returnableCount = 0;
         }
      }

      if (returnableCount == 0) {
         returnableCount = markReturnableNodes(
            work,
            nodeFlags,
            false,
            startNode,
            reverseOffsets,
            reverseSources,
            returnableNodes,
            queue
         );
      }

      for (int returnableIndex = 0; returnableIndex < settledCount; returnableIndex++) {
         int returnableNode = work.settledNodes[returnableIndex];
         if (returnableNodes[returnableNode]) {
            nodeFlags[returnableNode] = (byte)(nodeFlags[returnableNode] | 2);
         }
      }

      sg.WorldReachabilitySearch.Index index = new sg.WorldReachabilitySearch.Index(settledCount);

      for (int indexEntry = 0; indexEntry < settledCount; indexEntry++) {
         int indexNode = work.settledNodes[indexEntry];
         int indexCell = work.nodeCells[indexNode];
         index.put(
            packPosition(
               work.cellX(indexCell),
               work.cellY(indexCell),
               work.cellZ(indexCell)
            ),
            work.settledCosts[indexNode],
            exitCosts[indexNode],
            nodeFlags[indexNode],
            (int)Math.round(work.alternateCosts[indexNode]),
            alternateExitCosts[indexNode]
         );
      }

      sg.WorldReachabilitySearch.Snap snapshot = new sg.WorldReachabilitySearch.Snap(
         originX,
         originY,
         originZ,
         new sg.WorldReachabilitySearch.StepsView(index, index.costs),
         new sg.WorldReachabilitySearch.ExitView(index, exitCount, index.exitCosts),
         new sg.WorldReachabilitySearch.FlagSet(index, (byte)1, mainLandCount),
         new sg.WorldReachabilitySearch.FlagSet(index, (byte)2, returnableCount)
      );
      snapshot.alternateCosts = new sg.WorldReachabilitySearch.StepsView(index, index.alternateCosts);
      snapshot.alternateExitCosts = new sg.WorldReachabilitySearch.ExitView(
         index, exitCount, index.alternateExitCosts
      );
      snapshot.waterTouchedPath = new sg.WorldReachabilitySearch.FlagSet(index, (byte)8, waterTouchedCount);
      if (params.capturePredecessors) {
         Map<Long, Long> predecessors = new HashMap<>();

         for (int predecessorNode = 0; predecessorNode < work.nodeCount; predecessorNode++) {
            if (work.predecessors[predecessorNode] >= 0) {
               int predecessorCell = work.nodeCells[predecessorNode];
               int previousCell = work.nodeCells[work.predecessors[predecessorNode]];
               predecessors.put(
                  packPosition(
                     work.cellX(predecessorCell),
                     work.cellY(predecessorCell),
                     work.cellZ(predecessorCell)
                  ),
                  packPosition(
                     work.cellX(previousCell),
                     work.cellY(previousCell),
                     work.cellZ(previousCell)
                  )
               );
            }
         }

         snapshot.predecessors = predecessors;
      }

      work.cells = null;
      return snapshot;
   }

   private static void relaxDropNeighbor(
      sg.WorldReachabilitySearch.Work work,
      int sourceNode,
      double cost,
      int x,
      int y,
      int z
   ) {
      int targetNode = work.getOrCreateNode(x, y, z);
      if (targetNode >= 0) {
         work.addEdge(sourceNode, targetNode);
         if (work.settledCosts[targetNode] < 0) {
            if (!(work.bestCosts[targetNode] <= cost)) {
               work.bestCosts[targetNode] = cost;
               work.alternateCosts[targetNode] = work.alternateCosts[sourceNode]
                  + (cost - work.bestCosts[sourceNode]);
               work.predecessors[targetNode] = sourceNode;
               work.pushHeap(cost, targetNode);
            }
         }
      }
   }

   private WorldReachabilitySearch() {
   }

   public static long packPosition(int x, int y, int z) {
      return (x & PACKED_X_MASK) << 38 | y & PACKED_Y_MASK | (z & PACKED_Z_MASK) << 12;
   }

   public static int cacheHorizontalRadius(sg.WorldReachabilitySearch.Params params) {
      return params.horizontalRadius + params.verticalRadius + 3;
   }

   public static sg.WorldReachabilitySearch.Snap search(
      sg.WorldReachabilitySearch.Cells cells,
      int originX,
      int originY,
      int originZ,
      sg.WorldReachabilitySearch.Params params
   ) {
      sg.WorldReachabilitySearch.Work work = WORK_CACHE.get();
      work.reset(cells, originX, originY, originZ, params);
      double walkCost = params.walkCost;
      double alternateWaterCost = params.effectiveAlternateWaterCost();
      int startNode = work.getOrCreateNode(originX, originY, originZ);
      work.bestCosts[startNode] = 0.0;
      work.alternateCosts[startNode] = 0.0;
      work.pushHeap(0.0, startNode);
      int settledWaterCount = 0;

      while (work.heapSize > 0 && work.settledCount - Math.min(settledWaterCount, 3000) < params.maxReachedNodes) {
         int node = work.popHeap();
         double cost = work.lastPoppedCost;
         if (work.settledCosts[node] < 0) {
            work.settledCosts[node] = (int)Math.round(cost);
            if (work.settledCount >= work.settledNodes.length) {
               work.settledNodes = Arrays.copyOf(work.settledNodes, work.settledNodes.length * 2);
            }

            work.settledNodes[work.settledCount++] = node;
            int cell = work.nodeCells[node];
            int x = work.cellX(cell);
            int y = work.cellY(cell);
            int z = work.cellZ(cell);
            boolean inWater = !work.isStandable(
                  x, y, z
               )
               && work.isWaterSurface(x, y, z);
            if (inWater) {
               settledWaterCount++;
            }

            for (int offsetX = -1; offsetX <= 1; offsetX++) {
               for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                  if (offsetX != 0 || offsetZ != 0) {
                     boolean diagonal = offsetX != 0 && offsetZ != 0;
                     boolean hasNeighbor = false;

                     for (int offsetY = diagonal ? 0 : -1;
                        offsetY <= (diagonal ? 0 : 1);
                        offsetY++
                     ) {
                        int nextX = x + offsetX;
                        int nextY = y + offsetY;
                        int nextZ = z + offsetZ;
                        if (Math.abs(nextX - originX) <= params.horizontalRadius
                           && Math.abs(nextZ - originZ) <= params.horizontalRadius
                           && Math.abs(nextY - originY) <= params.verticalRadius) {
                           boolean nextStandable = work.isStandable(
                              nextX, nextY, nextZ
                           );
                           boolean nextWater = !nextStandable
                              && work.isWaterSurface(nextX, nextY, nextZ);
                           if ((nextStandable || nextWater)
                              && (
                                 !diagonal
                                    || work.isStandableOrWater(
                                          x + offsetX,
                                          y,
                                          z
                                       )
                                       && work.isStandableOrWater(
                                          x,
                                          y,
                                          z + offsetZ
                                       )
                              )
                              && (
                                 !inWater && !nextWater
                                    || offsetY <= 0
                                    || inWater && nextStandable
                              )
                              && (
                                 inWater
                                    || nextWater
                                    || offsetY < 0
                                    || !(
                                       nextY
                                             + work.cachedFloorHeightOffset(
                                                nextX, nextY, nextZ
                                             )
                                             - (
                                                y
                                                   + work.cachedFloorHeightOffset(
                                                      x, y, z
                                                   )
                                             )
                                          > MAX_STEP_RISE
                                    )
                              )
                              && (
                                 inWater
                                    || nextWater
                                    || offsetY <= 0
                                    || work.isAirCell(
                                       x, y + 2, z
                                    )
                              )
                              && (
                                 inWater
                                    || nextWater
                                    || offsetY >= 0
                                    || work.isAirCell(
                                       nextX, y + 1, nextZ
                                    )
                              )) {
                              hasNeighbor = true;
                              int nextNode = work.getOrCreateNode(
                                 nextX, nextY, nextZ
                              );
                              if (nextNode >= 0) {
                                 work.addEdge(node, nextNode);
                                 if (work.settledCosts[nextNode] < 0) {
                                    double stepCost;
                                    double alternateStepCost;
                                    if (!inWater && !nextWater) {
                                       stepCost = diagonal
                                          ? walkCost * WALK_DIAGONAL
                                          : walkCost;
                                       if (offsetY > 0) {
                                          stepCost += STEP_UP_COST;
                                       } else if (offsetY < 0) {
                                          stepCost += STEP_DOWN_COST;
                                       }

                                       alternateStepCost = stepCost;
                                    } else {
                                       double waterTransitionPenalty = (!inWater ? 1.0 : 0.0)
                                          + (nextStandable ? (offsetY > 0 ? WATER_TO_LAND_UPWARD_PENALTY : WATER_TO_LAND_FLAT_PENALTY) : 0.0);
                                       stepCost = (diagonal ? PRIMARY_WATER_DIAGONAL : 1.0) * params.waterCost
                                          + waterTransitionPenalty;
                                       alternateStepCost = (diagonal ? ALTERNATE_WATER_DIAGONAL : 1.0) * alternateWaterCost
                                          + waterTransitionPenalty;
                                    }

                                    double nextCost = cost + stepCost;
                                    if (!(work.bestCosts[nextNode] <= nextCost)) {
                                       work.bestCosts[nextNode] = nextCost;
                                       work.alternateCosts[nextNode] = work.alternateCosts[node]
                                          + alternateStepCost;
                                       work.predecessors[nextNode] = node;
                                       work.pushHeap(nextCost, nextNode);
                                    }
                                 }
                              }
                           }
                        }
                     }

                     if (!diagonal && !hasNeighbor) {
                        int dropX = x + offsetX;
                        int dropZ = z + offsetZ;
                        if (work.isAirCell(dropX, y, dropZ)
                           && work.isAirCell(dropX, y - 1, dropZ)
                           && work.isAirCell(dropX, y + 1, dropZ)) {
                           int maxFallDistance = params.maxFallDistance;

                           for (int fallDistance = 2;
                              fallDistance <= maxFallDistance + 3;
                              fallDistance++
                           ) {
                              int dropY = y - fallDistance;
                              if (Math.abs(dropY - originY) > params.verticalRadius) {
                                 break;
                              }

                              if (work.isWaterSurface(dropX, dropY, dropZ)) {
                                 relaxDropNeighbor(
                                    work,
                                    node,
                                    cost + walkCost + DROP_TO_WATER_BASE_COST + fallDistance,
                                    dropX,
                                    dropY,
                                    dropZ
                                 );
                                 break;
                              }

                              if (fallDistance > maxFallDistance) {
                                 if (!work.isAirCell(dropX, dropY, dropZ)) {
                                    break;
                                 }
                              } else {
                                 if (work.isStandable(dropX, dropY, dropZ)) {
                                    relaxDropNeighbor(
                                       work,
                                       node,
                                       cost + walkCost + DROP_TO_LAND_BASE_COST + fallDistance,
                                       dropX,
                                       dropY,
                                       dropZ
                                    );
                                    break;
                                 }

                                 if (!work.isAirCell(dropX, dropY, dropZ)) {
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return buildSnapshot(
         work,
         originX,
         originY,
         originZ,
         params,
         startNode
      );
   }

   private static int markReturnableNodes(
      sg.WorldReachabilitySearch.Work work,
      byte[] flags,
      boolean seedMainLand,
      int startNode,
      int[] reverseOffsets,
      int[] reverseSources,
      boolean[] visited,
      int[] queue
   ) {
      int queueHead = 0;
      int queueTail = 0;
      int visitedCount = 0;
      if (seedMainLand) {
         for (int reachedIndex = 0; reachedIndex < work.settledCount; reachedIndex++) {
            int seedNode = work.settledNodes[reachedIndex];
            if ((flags[seedNode] & 1) != 0 && !visited[seedNode]) {
               visited[seedNode] = true;
               visitedCount++;
               queue[queueTail++] = seedNode;
            }
         }
      } else if (startNode >= 0 && work.settledCosts[startNode] >= 0 && !visited[startNode]) {
         visited[startNode] = true;
         visitedCount++;
         queue[queueTail++] = startNode;
      }

      while (queueHead < queueTail) {
         int node = queue[queueHead++];

         for (int edgeIndex = reverseOffsets[node];
            edgeIndex < reverseOffsets[node + 1];
            edgeIndex++
         ) {
            int sourceNode = reverseSources[edgeIndex];
            if (!visited[sourceNode]) {
               visited[sourceNode] = true;
               visitedCount++;
               queue[queueTail++] = sourceNode;
            }
         }
      }

      return visitedCount;
   }

   public static int unpackX(long packedPosition) {
      return (int)(packedPosition << 0 >> 38);
   }

   public interface Cells {
      default double floorHeightOffset(int x, int y, int z) {
         return 0.0;
      }

      boolean isAirCell(int x, int y, int z);

      boolean isWaterSurface(int x, int y, int z);

      boolean isStandable(int x, int y, int z);
   }

   private static final class ExitView extends AbstractMap<Long, Integer> {
      final sg.WorldReachabilitySearch.Index index;
      final int count;
      final int[] values;

      @Override
      public int size() {
         return this.count;
      }

      @Override
      public boolean containsKey(Object key) {
         int slot = this.index.findSlot(key);
         return slot >= 0 && (this.index.flags[slot] & 4) != 0;
      }

      ExitView(sg.WorldReachabilitySearch.Index index, int count, int[] values) {
         this.index = index;
         this.count = count;
         this.values = values;
      }

      @Override
      public Set<Entry<Long, Integer>> entrySet() {
         return new AbstractSet<Entry<Long, Integer>>() {
            @Override
            public int size() {
               return sg.WorldReachabilitySearch.ExitView.this.count;
            }

            @Override
            public Iterator<Entry<Long, Integer>> iterator() {
               return new sg.WorldReachabilitySearch.SlotIterator<Entry<Long, Integer>>(sg.WorldReachabilitySearch.ExitView.this.index) {
                  Entry<Long, Integer> mapSlot(int slot) {
                     return new SimpleImmutableEntry<>(this.index.keys[slot], sg.WorldReachabilitySearch.ExitView.this.values[slot]);
                  }

                  @Override
                  boolean acceptsSlot(int slot) {
                     return (this.index.flags[slot] & 4) != 0;
                  }
               };
            }
         };
      }

      @Override
      public boolean isEmpty() {
         return this.count == 0;
      }

      public Integer get(Object key) {
         int slot = this.index.findSlot(key);
         return slot >= 0 && (this.index.flags[slot] & 4) != 0 ? this.values[slot] : null;
      }
   }

   private static final class FlagSet extends AbstractSet<Long> {
      final sg.WorldReachabilitySearch.Index index;
      final byte flagMask;
      final int count;

      @Override
      public Iterator<Long> iterator() {
         return new sg.WorldReachabilitySearch.SlotIterator<Long>(this.index) {
            Long mapSlot(int slot) {
               return this.index.keys[slot];
            }

            @Override
            boolean acceptsSlot(int slot) {
               return (this.index.flags[slot] & sg.WorldReachabilitySearch.FlagSet.this.flagMask) != 0;
            }
         };
      }

      @Override
      public int size() {
         return this.count;
      }

      FlagSet(sg.WorldReachabilitySearch.Index index, byte flagMask, int count) {
         this.index = index;
         this.flagMask = flagMask;
         this.count = count;
      }

      @Override
      public boolean contains(Object key) {
         int slot = this.index.findSlot(key);
         return slot >= 0 && (this.index.flags[slot] & this.flagMask) != 0;
      }

      @Override
      public boolean isEmpty() {
         return this.count == 0;
      }
   }

   private static final class Index {
      final long[] keys;
      final int[] costs;
      final int[] exitCosts;
      final int[] alternateCosts;
      final int[] alternateExitCosts;
      final byte[] flags;
      final boolean[] occupied;
      final int mask;
      int size;
      private static final long HASH_MULTIPLIER = -49064778989728563L;

      int findSlot(Object key) {
         if (!(key instanceof Long)) {
            return -1;
         }

         long packedPosition = (Long)key;

         for (int slot = hashKey(packedPosition) & this.mask;
            this.occupied[slot];
            slot = slot + 1 & this.mask
         ) {
            if (this.keys[slot] == packedPosition) {
               return slot;
            }
         }

         return -1;
      }

      static int hashKey(long key) {
         key ^= key >>> 33;
         key *= HASH_MULTIPLIER;
         key ^= key >>> 33;
         return (int)key;
      }

      void put(
         long key,
         int cost,
         int exitCost,
         byte flags,
         int alternateCost,
         int alternateExitCost
      ) {
         int slot = hashKey(key) & this.mask;

         while (this.occupied[slot] && this.keys[slot] != key) {
            slot = slot + 1 & this.mask;
         }

         if (!this.occupied[slot]) {
            this.size++;
         }

         this.occupied[slot] = true;
         this.keys[slot] = key;
         this.costs[slot] = cost;
         this.exitCosts[slot] = exitCost;
         this.alternateCosts[slot] = alternateCost;
         this.alternateExitCosts[slot] = alternateExitCost;
         this.flags[slot] = flags;
      }

      Index(int expectedSize) {
         int capacity = Integer.highestOneBit(Math.max(8, expectedSize * 2)) << 1;
         this.keys = new long[capacity];
         this.costs = new int[capacity];
         this.exitCosts = new int[capacity];
         this.alternateCosts = new int[capacity];
         this.alternateExitCosts = new int[capacity];
         this.flags = new byte[capacity];
         this.occupied = new boolean[capacity];
         this.mask = capacity - 1;
      }
   }

   public static final class Params {
      public double walkCost;
      public int horizontalRadius;
      public int verticalRadius;
      public int maxReachedNodes;
      public int maxFallDistance;
      public double waterCost;
      public double alternateWaterCost;
      public boolean capturePredecessors;
      private static final double DEFAULT_WALK_COST = 3.571428571428571;
      private static final double DEFAULT_WATER_COST = 9.0;

      double effectiveAlternateWaterCost() {
         return Double.isNaN(this.alternateWaterCost) ? this.waterCost : this.alternateWaterCost;
      }

      public Params() {
         this.walkCost = DEFAULT_WALK_COST;
         this.horizontalRadius = 30;
         this.verticalRadius = 15;
         this.maxReachedNodes = 4000;
         this.maxFallDistance = 3;
         this.waterCost = DEFAULT_WATER_COST;
         this.alternateWaterCost = Double.NaN;
      }

      public boolean sameParameters(sg.WorldReachabilitySearch.Params other) {
         return other != null
            && Double.compare(this.walkCost, other.walkCost) == 0
            && this.horizontalRadius == other.horizontalRadius
            && this.verticalRadius == other.verticalRadius
            && this.maxReachedNodes == other.maxReachedNodes
            && this.maxFallDistance == other.maxFallDistance
            && Double.compare(this.waterCost, other.waterCost) == 0
            && Double.compare(this.alternateWaterCost, other.alternateWaterCost) == 0
            && this.capturePredecessors == other.capturePredecessors;
      }
   }

   private abstract static class SlotIterator<T> implements Iterator<T> {
      final sg.WorldReachabilitySearch.Index index;
      int slot = -1;

      abstract boolean acceptsSlot(int slot);

      private void advanceToNextSlot() {
         do {
            this.slot++;
         } while (this.slot < this.index.keys.length && (!this.index.occupied[this.slot] || !this.acceptsSlot(this.slot)));
      }

      @Override
      public boolean hasNext() {
         return this.slot < this.index.keys.length;
      }

      @Override
      public T next() {
         if (!this.hasNext()) {
            throw new NoSuchElementException();
         }

         T value = this.mapSlot(this.slot);
         this.advanceToNextSlot();
         return value;
      }

      SlotIterator(sg.WorldReachabilitySearch.Index index) {
         this.index = index;
         this.advanceToNextSlot();
      }

      abstract T mapSlot(int slot);
   }

   public static final class Snap {
      public final int originX;
      public final int originY;
      public final int originZ;
      public final Map<Long, Integer> costs;
      public final Map<Long, Integer> exitCosts;
      public Map<Long, Integer> alternateCosts = Collections.emptyMap();
      public Map<Long, Integer> alternateExitCosts = Collections.emptyMap();
      public final Set<Long> mainLand;
      public final Set<Long> returnable;
      public Map<Long, Long> predecessors = Collections.emptyMap();
      public Set<Long> waterTouchedPath = Collections.emptySet();
      private static final int MAX_PATH_LENGTH = 100000;

      Snap(
         int originX,
         int originY,
         int originZ,
         Map<Long, Integer> costs,
         Map<Long, Integer> exitCosts,
         Set<Long> mainLand,
         Set<Long> returnable
      ) {
         this.originX = originX;
         this.originY = originY;
         this.originZ = originZ;
         this.costs = costs;
         this.exitCosts = exitCosts;
         this.mainLand = mainLand;
         this.returnable = returnable;
      }

      public boolean isOutsideReturnableArea(int x, int y, int z) {
         long packedPosition = sg.WorldReachabilitySearch.packPosition(x, y, z);
         return !this.returnable.isEmpty() && this.costs.containsKey(packedPosition) && !this.returnable.contains(packedPosition);
      }

      public List<Long> reconstructPath(int x, int y, int z) {
         List<Long> path = new ArrayList<>();
         long currentPosition = sg.WorldReachabilitySearch.packPosition(x, y, z);
         if (!this.costs.containsKey(currentPosition)) {
            return path;
         }

         long originPosition = sg.WorldReachabilitySearch.packPosition(this.originX, this.originY, this.originZ);
         int pathLength = 0;

         while (pathLength++ < MAX_PATH_LENGTH) {
            path.add(currentPosition);
            if (currentPosition == originPosition) {
               break;
            }

            Long predecessor = this.predecessors.get(currentPosition);
            if (predecessor == null) {
               return new ArrayList<>();
            }

            currentPosition = predecessor;
         }

         Collections.reverse(path);
         return path;
      }
   }

   private static final class StepsView extends AbstractMap<Long, Integer> {
      final sg.WorldReachabilitySearch.Index index;
      final int[] values;

      @Override
      public Set<Entry<Long, Integer>> entrySet() {
         return new AbstractSet<Entry<Long, Integer>>() {
            @Override
            public int size() {
               return sg.WorldReachabilitySearch.StepsView.this.index.size;
            }

            @Override
            public Iterator<Entry<Long, Integer>> iterator() {
               return new sg.WorldReachabilitySearch.SlotIterator<Entry<Long, Integer>>(sg.WorldReachabilitySearch.StepsView.this.index) {
                  Entry<Long, Integer> mapSlot(int slot) {
                     return new SimpleImmutableEntry<>(this.index.keys[slot], sg.WorldReachabilitySearch.StepsView.this.values[slot]);
                  }

                  @Override
                  boolean acceptsSlot(int slot) {
                     return true;
                  }
               };
            }
         };
      }

      StepsView(sg.WorldReachabilitySearch.Index index, int[] values) {
         this.index = index;
         this.values = values;
      }

      @Override
      public Set<Long> keySet() {
         return new AbstractSet<Long>() {
            @Override
            public int size() {
               return sg.WorldReachabilitySearch.StepsView.this.index.size;
            }

            @Override
            public boolean contains(Object key) {
               return sg.WorldReachabilitySearch.StepsView.this.index.findSlot(key) >= 0;
            }

            @Override
            public Iterator<Long> iterator() {
               return new sg.WorldReachabilitySearch.SlotIterator<Long>(sg.WorldReachabilitySearch.StepsView.this.index) {
                  @Override
                  boolean acceptsSlot(int slot) {
                     return true;
                  }

                  Long mapSlot(int slot) {
                     return this.index.keys[slot];
                  }
               };
            }
         };
      }

      @Override
      public boolean isEmpty() {
         return this.index.size == 0;
      }

      @Override
      public int size() {
         return this.index.size;
      }

      @Override
      public boolean containsKey(Object key) {
         return this.index.findSlot(key) >= 0;
      }

      public Integer get(Object key) {
         int slot = this.index.findSlot(key);
         return slot < 0 ? null : this.values[slot];
      }
   }

   private static final class Work {
      int minX;
      int minY;
      int minZ;
      int sizeX;
      int sizeY;
      int sizeZ;
      int generation;
      int[] cellGenerations = new int[0];
      byte[] cellFlags = new byte[0];
      float[] floorHeights = new float[0];
      int[] cellNodeIds = new int[0];
      int nodeCount;
      int[] nodeCells = new int[1024];
      double[] bestCosts = new double[1024];
      double[] alternateCosts = new double[1024];
      int[] settledCosts = new int[1024];
      int[] predecessors = new int[1024];
      int settledCount;
      int[] settledNodes = new int[1024];
      int edgeCount;
      int[] edgeSources = new int[4096];
      int[] edgeTargets = new int[4096];
      int heapSize;
      double[] heapCosts = new double[1024];
      int[] heapNodes = new int[1024];
      sg.WorldReachabilitySearch.Cells cells;
      double lastPoppedCost;

      double cachedFloorHeightOffset(int x, int y, int z) {
         int cellIndex = this.cellIndex(x, y, z);
         if (cellIndex < 0) {
            return this.cells.floorHeightOffset(x, y, z);
         }

         this.initializeCellForGeneration(cellIndex);
         int flags = this.cellFlags[cellIndex];
         if ((flags & 64) == 0) {
            this.floorHeights[cellIndex] = (float)this.cells.floorHeightOffset(x, y, z);
            this.cellFlags[cellIndex] = (byte)(flags | 64);
         }

         return this.floorHeights[cellIndex];
      }

      int getOrCreateNode(int x, int y, int z) {
         int cellIndex = this.cellIndex(x, y, z);
         if (cellIndex < 0) {
            return -1;
         }

         this.initializeCellForGeneration(cellIndex);
         int node = this.cellNodeIds[cellIndex];
         if (node < 0) {
            node = this.nodeCount++;
            if (node >= this.nodeCells.length) {
               int newCapacity = this.nodeCells.length * 2;
               this.nodeCells = Arrays.copyOf(this.nodeCells, newCapacity);
               this.bestCosts = Arrays.copyOf(this.bestCosts, newCapacity);
               this.alternateCosts = Arrays.copyOf(this.alternateCosts, newCapacity);
               this.settledCosts = Arrays.copyOf(this.settledCosts, newCapacity);
               this.predecessors = Arrays.copyOf(this.predecessors, newCapacity);
            }

            this.nodeCells[node] = cellIndex;
            this.bestCosts[node] = Double.POSITIVE_INFINITY;
            this.alternateCosts[node] = 0.0;
            this.settledCosts[node] = -1;
            this.predecessors[node] = -1;
            this.cellNodeIds[cellIndex] = node;
         }

         return node;
      }

      int cellIndex(int x, int y, int z) {
         int localX = x - this.minX;
         int localY = y - this.minY;
         int localZ = z - this.minZ;
         return localX >= 0
               && localY >= 0
               && localZ >= 0
               && localX < this.sizeX
               && localY < this.sizeY
               && localZ < this.sizeZ
            ? (localX * this.sizeZ + localZ) * this.sizeY + localY
            : -1;
      }

      int cellY(int cellIndex) {
         return cellIndex % this.sizeY + this.minY;
      }

      int popHeap() {
         this.lastPoppedCost = this.heapCosts[0];
         int node = this.heapNodes[0];
         int newSize = --this.heapSize;
         if (newSize > 0) {
            double lastCost = this.heapCosts[newSize];
            int lastNode = this.heapNodes[newSize];
            int slot = 0;
            int nonLeafCount = newSize >>> 1;

            while (slot < nonLeafCount) {
               int childSlot = (slot << 1) + 1;
               double childCost = this.heapCosts[childSlot];
               int rightChildSlot = childSlot + 1;
               if (rightChildSlot < newSize
                  && Double.compare(childCost, this.heapCosts[rightChildSlot]) > 0) {
                  childSlot = rightChildSlot;
                  childCost = this.heapCosts[childSlot];
               }

               if (Double.compare(lastCost, childCost) <= 0) {
                  break;
               }

               this.heapCosts[slot] = childCost;
               this.heapNodes[slot] = this.heapNodes[childSlot];
               slot = childSlot;
            }

            this.heapCosts[slot] = lastCost;
            this.heapNodes[slot] = lastNode;
         }

         return node;
      }

      boolean isAirCell(int x, int y, int z) {
         int cellIndex = this.cellIndex(x, y, z);
         if (cellIndex < 0) {
            return this.cells.isAirCell(x, y, z);
         }

         this.initializeCellForGeneration(cellIndex);
         int flags = this.cellFlags[cellIndex];
         if ((flags & 16) == 0) {
            flags |= 16;
            if (this.cells.isAirCell(x, y, z)) {
               flags |= 32;
            }

            this.cellFlags[cellIndex] = (byte)flags;
         }

         return (flags & 32) != 0;
      }

      int cellX(int cellIndex) {
         return cellIndex / (this.sizeY * this.sizeZ) + this.minX;
      }

      void addEdge(int sourceNode, int targetNode) {
         if (this.edgeCount >= this.edgeSources.length) {
            this.edgeSources = Arrays.copyOf(this.edgeSources, this.edgeSources.length * 2);
            this.edgeTargets = Arrays.copyOf(this.edgeTargets, this.edgeTargets.length * 2);
         }

         this.edgeSources[this.edgeCount] = sourceNode;
         this.edgeTargets[this.edgeCount] = targetNode;
         this.edgeCount++;
      }

      int findNode(int x, int y, int z) {
         int cellIndex = this.cellIndex(x, y, z);
         return cellIndex >= 0 && this.cellGenerations[cellIndex] == this.generation ? this.cellNodeIds[cellIndex] : -1;
      }

      boolean isStandable(int x, int y, int z) {
         int cellIndex = this.cellIndex(x, y, z);
         if (cellIndex < 0) {
            return this.cells.isStandable(x, y, z);
         }

         this.initializeCellForGeneration(cellIndex);
         int flags = this.cellFlags[cellIndex];
         if ((flags & 1) == 0) {
            flags |= 1;
            if (this.cells.isStandable(x, y, z)) {
               flags |= 2;
            }

            this.cellFlags[cellIndex] = (byte)flags;
         }

         return (flags & 2) != 0;
      }

      void pushHeap(double cost, int node) {
         if (this.heapSize >= this.heapCosts.length) {
            this.heapCosts = Arrays.copyOf(this.heapCosts, this.heapCosts.length * 2);
            this.heapNodes = Arrays.copyOf(this.heapNodes, this.heapNodes.length * 2);
         }

         int slot = this.heapSize++;

         while (slot > 0) {
            int parentSlot = slot - 1 >>> 1;
            if (Double.compare(cost, this.heapCosts[parentSlot]) >= 0) {
               break;
            }

            this.heapCosts[slot] = this.heapCosts[parentSlot];
            this.heapNodes[slot] = this.heapNodes[parentSlot];
            slot = parentSlot;
         }

         this.heapCosts[slot] = cost;
         this.heapNodes[slot] = node;
      }

      int cellZ(int cellIndex) {
         return cellIndex / this.sizeY % this.sizeZ + this.minZ;
      }

      private void initializeCellForGeneration(int cellIndex) {
         if (this.cellGenerations[cellIndex] != this.generation) {
            this.cellGenerations[cellIndex] = this.generation;
            this.cellFlags[cellIndex] = 0;
            this.cellNodeIds[cellIndex] = -1;
         }
      }

      void reset(
         sg.WorldReachabilitySearch.Cells cells,
         int originX,
         int originY,
         int originZ,
         sg.WorldReachabilitySearch.Params params
      ) {
         this.cells = cells;
         int horizontalExtent = params.horizontalRadius + params.verticalRadius + 3;
         this.minX = originX - horizontalExtent;
         this.minZ = originZ - horizontalExtent;
         this.minY = originY - params.verticalRadius - 3;
         this.sizeX = this.sizeZ = 2 * horizontalExtent + 1;
         this.sizeY = 2 * params.verticalRadius + 7;
         int cellCount = this.sizeX * this.sizeY * this.sizeZ;
         if (this.cellGenerations.length < cellCount) {
            this.cellGenerations = new int[cellCount];
            this.cellFlags = new byte[cellCount];
            this.floorHeights = new float[cellCount];
            this.cellNodeIds = new int[cellCount];
            this.generation = 0;
         }

         if (++this.generation == 0) {
            Arrays.fill(this.cellGenerations, 0);
            this.generation = 1;
         }

         this.nodeCount = 0;
         this.settledCount = 0;
         this.edgeCount = 0;
         this.heapSize = 0;
      }

      boolean isStandableOrWater(int x, int y, int z) {
         return this.isStandable(x, y, z)
            || this.isWaterSurface(x, y, z);
      }

      boolean isWaterSurface(int x, int y, int z) {
         int cellIndex = this.cellIndex(x, y, z);
         if (cellIndex < 0) {
            return this.cells.isWaterSurface(x, y, z);
         }

         this.initializeCellForGeneration(cellIndex);
         int flags = this.cellFlags[cellIndex];
         if ((flags & 4) == 0) {
            flags |= 4;
            if (this.cells.isWaterSurface(x, y, z)) {
               flags |= 8;
            }

            this.cellFlags[cellIndex] = (byte)flags;
         }

         return (flags & 8) != 0;
      }
   }
}
