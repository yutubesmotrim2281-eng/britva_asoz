package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

@OnlyIn(Dist.CLIENT)
public class SectionOcclusionGraph {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Direction[] DIRECTIONS = Direction.values();
   private static final int MINIMUM_ADVANCED_CULLING_DISTANCE = 60;
   private static final double CEILED_SECTION_DIAGONAL = Math.ceil(Math.sqrt(3.0) * 16.0);
   private boolean needsFullUpdate = true;
   @Nullable
   private Future<?> fullUpdateTask;
   @Nullable
   private ViewArea viewArea;
   private final AtomicReference<SectionOcclusionGraph.GraphState> currentGraph = new AtomicReference<>();
   private final AtomicReference<SectionOcclusionGraph.GraphEvents> nextGraphEvents = new AtomicReference<>();
   private final AtomicBoolean needsFrustumUpdate = new AtomicBoolean(false);

   public void waitAndReset(@Nullable ViewArea arg0_m7ff2c66a8d75b6c1) {
      if (this.fullUpdateTask != null) {
         try {
            this.fullUpdateTask.get();
            this.fullUpdateTask = null;
         } catch (Exception local2_4_m7ff2c66a8d75b6c1) {
            LOGGER.warn("Full update failed", local2_4_m7ff2c66a8d75b6c1);
         }
      }

      this.viewArea = arg0_m7ff2c66a8d75b6c1;
      if (arg0_m7ff2c66a8d75b6c1 != null) {
         this.currentGraph.set(new SectionOcclusionGraph.GraphState(arg0_m7ff2c66a8d75b6c1));
         this.invalidate();
      } else {
         this.currentGraph.set(null);
      }
   }

   private boolean isInViewDistance(long arg0_m6969f19bda0008f0, long arg1_m6969f19bda0008f0) {
      return ChunkTrackingView.isInViewDistance(
         SectionPos.x(arg0_m6969f19bda0008f0),
         SectionPos.z(arg0_m6969f19bda0008f0),
         this.viewArea.getViewDistance(),
         SectionPos.x(arg1_m6969f19bda0008f0),
         SectionPos.z(arg1_m6969f19bda0008f0)
      );
   }

   private void addNeighbors(SectionOcclusionGraph.GraphEvents arg0_m3f04626225feb3d2, ChunkPos arg1_m3f04626225feb3d2) {
      arg0_m3f04626225feb3d2.chunksWhichReceivedNeighbors.add(ChunkPos.asLong(arg1_m3f04626225feb3d2.x - 1, arg1_m3f04626225feb3d2.z));
      arg0_m3f04626225feb3d2.chunksWhichReceivedNeighbors.add(ChunkPos.asLong(arg1_m3f04626225feb3d2.x, arg1_m3f04626225feb3d2.z - 1));
      arg0_m3f04626225feb3d2.chunksWhichReceivedNeighbors.add(ChunkPos.asLong(arg1_m3f04626225feb3d2.x + 1, arg1_m3f04626225feb3d2.z));
      arg0_m3f04626225feb3d2.chunksWhichReceivedNeighbors.add(ChunkPos.asLong(arg1_m3f04626225feb3d2.x, arg1_m3f04626225feb3d2.z + 1));
      arg0_m3f04626225feb3d2.chunksWhichReceivedNeighbors.add(ChunkPos.asLong(arg1_m3f04626225feb3d2.x - 1, arg1_m3f04626225feb3d2.z - 1));
      arg0_m3f04626225feb3d2.chunksWhichReceivedNeighbors.add(ChunkPos.asLong(arg1_m3f04626225feb3d2.x - 1, arg1_m3f04626225feb3d2.z + 1));
      arg0_m3f04626225feb3d2.chunksWhichReceivedNeighbors.add(ChunkPos.asLong(arg1_m3f04626225feb3d2.x + 1, arg1_m3f04626225feb3d2.z - 1));
      arg0_m3f04626225feb3d2.chunksWhichReceivedNeighbors.add(ChunkPos.asLong(arg1_m3f04626225feb3d2.x + 1, arg1_m3f04626225feb3d2.z + 1));
   }

   private void runUpdates(
      SectionOcclusionGraph.GraphStorage arg0_m5db3ddd13aaafc49,
      Vec3 arg1_m5db3ddd13aaafc49,
      Queue<SectionOcclusionGraph.Node> arg2_m5db3ddd13aaafc49,
      boolean arg3_m5db3ddd13aaafc49,
      Consumer<SectionRenderDispatcher.RenderSection> arg4_m5db3ddd13aaafc49,
      LongOpenHashSet arg5_m5db3ddd13aaafc49
   ) {
      int local7_1_m5db3ddd13aaafc49 = 16;
      BlockPos local8_2_m5db3ddd13aaafc49 = new BlockPos(
         Mth.floor(arg1_m5db3ddd13aaafc49.x / 16.0) * 16, Mth.floor(arg1_m5db3ddd13aaafc49.y / 16.0) * 16, Mth.floor(arg1_m5db3ddd13aaafc49.z / 16.0) * 16
      );
      long local9_3_m5db3ddd13aaafc49 = SectionPos.asLong(local8_2_m5db3ddd13aaafc49);
      BlockPos local11_4_m5db3ddd13aaafc49 = local8_2_m5db3ddd13aaafc49.offset(8, 8, 8);

      while (!arg2_m5db3ddd13aaafc49.isEmpty()) {
         SectionOcclusionGraph.Node local12_5_m5db3ddd13aaafc49 = arg2_m5db3ddd13aaafc49.poll();
         SectionRenderDispatcher.RenderSection local13_6_m5db3ddd13aaafc49 = local12_5_m5db3ddd13aaafc49.section;
         if (!arg5_m5db3ddd13aaafc49.contains(local12_5_m5db3ddd13aaafc49.section.getSectionNode())) {
            if (arg0_m5db3ddd13aaafc49.sectionTree.add(local12_5_m5db3ddd13aaafc49.section)) {
               arg4_m5db3ddd13aaafc49.accept(local12_5_m5db3ddd13aaafc49.section);
            }
         } else {
            local12_5_m5db3ddd13aaafc49.section
               .compiled
               .compareAndSet(SectionRenderDispatcher.CompiledSection.UNCOMPILED, SectionRenderDispatcher.CompiledSection.EMPTY);
         }

         boolean local14_12_m5db3ddd13aaafc49 = Math.abs(local13_6_m5db3ddd13aaafc49.getOrigin().getX() - local8_2_m5db3ddd13aaafc49.getX()) > 60
            || Math.abs(local13_6_m5db3ddd13aaafc49.getOrigin().getY() - local8_2_m5db3ddd13aaafc49.getY()) > 60
            || Math.abs(local13_6_m5db3ddd13aaafc49.getOrigin().getZ() - local8_2_m5db3ddd13aaafc49.getZ()) > 60;

         for (Direction local18_14_m5db3ddd13aaafc49 : DIRECTIONS) {
            SectionRenderDispatcher.RenderSection local19_15_m5db3ddd13aaafc49 = this.getRelativeFrom(
               local9_3_m5db3ddd13aaafc49, local13_6_m5db3ddd13aaafc49, local18_14_m5db3ddd13aaafc49
            );
            if (local19_15_m5db3ddd13aaafc49 != null
               && (!arg3_m5db3ddd13aaafc49 || !local12_5_m5db3ddd13aaafc49.hasDirection(local18_14_m5db3ddd13aaafc49.getOpposite()))) {
               if (arg3_m5db3ddd13aaafc49 && local12_5_m5db3ddd13aaafc49.hasSourceDirections()) {
                  SectionRenderDispatcher.CompiledSection local20_17_m5db3ddd13aaafc49 = local13_6_m5db3ddd13aaafc49.getCompiled();
                  boolean local21_18_m5db3ddd13aaafc49 = false;

                  for (int local22_19_m5db3ddd13aaafc49 = 0; local22_19_m5db3ddd13aaafc49 < DIRECTIONS.length; local22_19_m5db3ddd13aaafc49++) {
                     if (local12_5_m5db3ddd13aaafc49.hasSourceDirection(local22_19_m5db3ddd13aaafc49)
                        && local20_17_m5db3ddd13aaafc49.facesCanSeeEachother(
                           DIRECTIONS[local22_19_m5db3ddd13aaafc49].getOpposite(), local18_14_m5db3ddd13aaafc49
                        )) {
                        local21_18_m5db3ddd13aaafc49 = true;
                        break;
                     }
                  }

                  if (!local21_18_m5db3ddd13aaafc49) {
                     continue;
                  }
               }

               if (arg3_m5db3ddd13aaafc49 && local14_12_m5db3ddd13aaafc49) {
                  BlockPos local20_23_m5db3ddd13aaafc49 = local19_15_m5db3ddd13aaafc49.getOrigin();
                  BlockPos local21_36_m5db3ddd13aaafc49 = local20_23_m5db3ddd13aaafc49.offset(
                     (
                           local18_14_m5db3ddd13aaafc49.getAxis() == Direction.Axis.X
                              ? local11_4_m5db3ddd13aaafc49.getX() > local20_23_m5db3ddd13aaafc49.getX()
                              : local11_4_m5db3ddd13aaafc49.getX() < local20_23_m5db3ddd13aaafc49.getX()
                        )
                        ? 16
                        : 0,
                     (
                           local18_14_m5db3ddd13aaafc49.getAxis() == Direction.Axis.Y
                              ? local11_4_m5db3ddd13aaafc49.getY() > local20_23_m5db3ddd13aaafc49.getY()
                              : local11_4_m5db3ddd13aaafc49.getY() < local20_23_m5db3ddd13aaafc49.getY()
                        )
                        ? 16
                        : 0,
                     (
                           local18_14_m5db3ddd13aaafc49.getAxis() == Direction.Axis.Z
                              ? local11_4_m5db3ddd13aaafc49.getZ() > local20_23_m5db3ddd13aaafc49.getZ()
                              : local11_4_m5db3ddd13aaafc49.getZ() < local20_23_m5db3ddd13aaafc49.getZ()
                        )
                        ? 16
                        : 0
                  );
                  Vec3 local22_37_m5db3ddd13aaafc49 = new Vec3(
                     local21_36_m5db3ddd13aaafc49.getX(), local21_36_m5db3ddd13aaafc49.getY(), local21_36_m5db3ddd13aaafc49.getZ()
                  );
                  Vec3 local23_38_m5db3ddd13aaafc49 = arg1_m5db3ddd13aaafc49.subtract(local22_37_m5db3ddd13aaafc49).normalize().scale(CEILED_SECTION_DIAGONAL);
                  boolean local24_39_m5db3ddd13aaafc49 = true;

                  while (arg1_m5db3ddd13aaafc49.subtract(local22_37_m5db3ddd13aaafc49).lengthSqr() > 3600.0) {
                     local22_37_m5db3ddd13aaafc49 = local22_37_m5db3ddd13aaafc49.add(local23_38_m5db3ddd13aaafc49);
                     LevelHeightAccessor local25_40_m5db3ddd13aaafc49 = this.viewArea.getLevelHeightAccessor();
                     if (local22_37_m5db3ddd13aaafc49.y > local25_40_m5db3ddd13aaafc49.getMaxY()
                        || local22_37_m5db3ddd13aaafc49.y < local25_40_m5db3ddd13aaafc49.getMinY()) {
                        break;
                     }

                     SectionRenderDispatcher.RenderSection local26_42_m5db3ddd13aaafc49 = this.viewArea
                        .getRenderSectionAt(BlockPos.containing(local22_37_m5db3ddd13aaafc49.x, local22_37_m5db3ddd13aaafc49.y, local22_37_m5db3ddd13aaafc49.z));
                     if (local26_42_m5db3ddd13aaafc49 == null || arg0_m5db3ddd13aaafc49.sectionToNodeMap.get(local26_42_m5db3ddd13aaafc49) == null) {
                        local24_39_m5db3ddd13aaafc49 = false;
                        break;
                     }
                  }

                  if (!local24_39_m5db3ddd13aaafc49) {
                     continue;
                  }
               }

               SectionOcclusionGraph.Node local20_47_m5db3ddd13aaafc49 = arg0_m5db3ddd13aaafc49.sectionToNodeMap.get(local19_15_m5db3ddd13aaafc49);
               if (local20_47_m5db3ddd13aaafc49 != null) {
                  local20_47_m5db3ddd13aaafc49.addSourceDirection(local18_14_m5db3ddd13aaafc49);
               } else {
                  SectionOcclusionGraph.Node local21_49_m5db3ddd13aaafc49 = new SectionOcclusionGraph.Node(
                     local19_15_m5db3ddd13aaafc49, local18_14_m5db3ddd13aaafc49, local12_5_m5db3ddd13aaafc49.step + 1
                  );
                  local21_49_m5db3ddd13aaafc49.setDirections(local12_5_m5db3ddd13aaafc49.directions, local18_14_m5db3ddd13aaafc49);
                  if (local19_15_m5db3ddd13aaafc49.hasAllNeighbors()) {
                     arg2_m5db3ddd13aaafc49.add(local21_49_m5db3ddd13aaafc49);
                     arg0_m5db3ddd13aaafc49.sectionToNodeMap.put(local19_15_m5db3ddd13aaafc49, local21_49_m5db3ddd13aaafc49);
                  } else if (this.isInViewDistance(local9_3_m5db3ddd13aaafc49, local19_15_m5db3ddd13aaafc49.getSectionNode())) {
                     arg0_m5db3ddd13aaafc49.sectionToNodeMap.put(local19_15_m5db3ddd13aaafc49, local21_49_m5db3ddd13aaafc49);
                     arg0_m5db3ddd13aaafc49.chunksWaitingForNeighbors
                        .computeIfAbsent(ChunkPos.asLong(local19_15_m5db3ddd13aaafc49.getOrigin()), arg0_m513adfe95680082a -> new ArrayList<>())
                        .add(local19_15_m5db3ddd13aaafc49);
                  }
               }
            }
         }
      }
   }

   public Octree getOctree() {
      return this.currentGraph.get().storage.sectionTree;
   }

   @Nullable
   @net.minecraft.util.VisibleForDebug
   public SectionOcclusionGraph.Node getNode(SectionRenderDispatcher.RenderSection arg0_m04f4f96d38b935af) {
      return this.currentGraph.get().storage.sectionToNodeMap.get(arg0_m04f4f96d38b935af);
   }

   @Nullable
   private SectionRenderDispatcher.RenderSection getRelativeFrom(
      long arg0_mb18c09143140f132, SectionRenderDispatcher.RenderSection arg1_mb18c09143140f132, Direction arg2_mb18c09143140f132
   ) {
      long local5_1_mb18c09143140f132 = arg1_mb18c09143140f132.getNeighborSectionNode(arg2_mb18c09143140f132);
      if (!this.isInViewDistance(arg0_mb18c09143140f132, local5_1_mb18c09143140f132)) {
         return null;
      } else {
         return Mth.abs(SectionPos.y(arg0_mb18c09143140f132) - SectionPos.y(local5_1_mb18c09143140f132)) > this.viewArea.getViewDistance()
            ? null
            : this.viewArea.getRenderSection(local5_1_mb18c09143140f132);
      }
   }

   public void update(
      boolean arg0_m107a7b61be8ffe54,
      Camera arg1_m107a7b61be8ffe54,
      Frustum arg2_m107a7b61be8ffe54,
      List<SectionRenderDispatcher.RenderSection> arg3_m107a7b61be8ffe54,
      LongOpenHashSet arg4_m107a7b61be8ffe54
   ) {
      Vec3 local6_1_m107a7b61be8ffe54 = arg1_m107a7b61be8ffe54.getPosition();
      if (this.needsFullUpdate && (this.fullUpdateTask == null || this.fullUpdateTask.isDone())) {
         this.scheduleFullUpdate(arg0_m107a7b61be8ffe54, arg1_m107a7b61be8ffe54, local6_1_m107a7b61be8ffe54, arg4_m107a7b61be8ffe54);
      }

      this.runPartialUpdate(arg0_m107a7b61be8ffe54, arg2_m107a7b61be8ffe54, arg3_m107a7b61be8ffe54, local6_1_m107a7b61be8ffe54, arg4_m107a7b61be8ffe54);
   }

   private void initializeQueueForFullUpdate(Camera arg0_me242efb6f8d59de7, Queue<SectionOcclusionGraph.Node> arg1_me242efb6f8d59de7) {
      BlockPos local3_1_me242efb6f8d59de7 = arg0_me242efb6f8d59de7.getBlockPosition();
      long local4_2_me242efb6f8d59de7 = SectionPos.asLong(local3_1_me242efb6f8d59de7);
      int local6_3_me242efb6f8d59de7 = SectionPos.y(local4_2_me242efb6f8d59de7);
      SectionRenderDispatcher.RenderSection local7_4_me242efb6f8d59de7 = this.viewArea.getRenderSection(local4_2_me242efb6f8d59de7);
      if (local7_4_me242efb6f8d59de7 == null) {
         LevelHeightAccessor local8_5_me242efb6f8d59de7 = this.viewArea.getLevelHeightAccessor();
         boolean local9_8_me242efb6f8d59de7 = local6_3_me242efb6f8d59de7 < local8_5_me242efb6f8d59de7.getMinSectionY();
         int local10_11_me242efb6f8d59de7 = local9_8_me242efb6f8d59de7
            ? local8_5_me242efb6f8d59de7.getMinSectionY()
            : local8_5_me242efb6f8d59de7.getMaxSectionY();
         int local11_12_me242efb6f8d59de7 = this.viewArea.getViewDistance();
         List<SectionOcclusionGraph.Node> local12_13_me242efb6f8d59de7 = Lists.newArrayList();
         int local13_14_me242efb6f8d59de7 = SectionPos.x(local4_2_me242efb6f8d59de7);
         int local14_15_me242efb6f8d59de7 = SectionPos.z(local4_2_me242efb6f8d59de7);

         for (int local15_16_me242efb6f8d59de7 = -local11_12_me242efb6f8d59de7;
            local15_16_me242efb6f8d59de7 <= local11_12_me242efb6f8d59de7;
            local15_16_me242efb6f8d59de7++
         ) {
            for (int local16_17_me242efb6f8d59de7 = -local11_12_me242efb6f8d59de7;
               local16_17_me242efb6f8d59de7 <= local11_12_me242efb6f8d59de7;
               local16_17_me242efb6f8d59de7++
            ) {
               SectionRenderDispatcher.RenderSection local17_18_me242efb6f8d59de7 = this.viewArea
                  .getRenderSection(
                     SectionPos.asLong(
                        local15_16_me242efb6f8d59de7 + local13_14_me242efb6f8d59de7,
                        local10_11_me242efb6f8d59de7,
                        local16_17_me242efb6f8d59de7 + local14_15_me242efb6f8d59de7
                     )
                  );
               if (local17_18_me242efb6f8d59de7 != null && this.isInViewDistance(local4_2_me242efb6f8d59de7, local17_18_me242efb6f8d59de7.getSectionNode())) {
                  Direction local18_21_me242efb6f8d59de7 = local9_8_me242efb6f8d59de7 ? Direction.UP : Direction.DOWN;
                  SectionOcclusionGraph.Node local19_22_me242efb6f8d59de7 = new SectionOcclusionGraph.Node(
                     local17_18_me242efb6f8d59de7, local18_21_me242efb6f8d59de7, 0
                  );
                  local19_22_me242efb6f8d59de7.setDirections(local19_22_me242efb6f8d59de7.directions, local18_21_me242efb6f8d59de7);
                  if (local15_16_me242efb6f8d59de7 > 0) {
                     local19_22_me242efb6f8d59de7.setDirections(local19_22_me242efb6f8d59de7.directions, Direction.EAST);
                  } else if (local15_16_me242efb6f8d59de7 < 0) {
                     local19_22_me242efb6f8d59de7.setDirections(local19_22_me242efb6f8d59de7.directions, Direction.WEST);
                  }

                  if (local16_17_me242efb6f8d59de7 > 0) {
                     local19_22_me242efb6f8d59de7.setDirections(local19_22_me242efb6f8d59de7.directions, Direction.SOUTH);
                  } else if (local16_17_me242efb6f8d59de7 < 0) {
                     local19_22_me242efb6f8d59de7.setDirections(local19_22_me242efb6f8d59de7.directions, Direction.NORTH);
                  }

                  local12_13_me242efb6f8d59de7.add(local19_22_me242efb6f8d59de7);
               }
            }
         }

         local12_13_me242efb6f8d59de7.sort(
            Comparator.comparingDouble(arg1_m106e78c192f4d985 -> local3_1_me242efb6f8d59de7.distSqr(arg1_m106e78c192f4d985.section.getOrigin().offset(8, 8, 8)))
         );
         arg1_me242efb6f8d59de7.addAll(local12_13_me242efb6f8d59de7);
      } else {
         arg1_me242efb6f8d59de7.add(new SectionOcclusionGraph.Node(local7_4_me242efb6f8d59de7, null, 0));
      }
   }

   private void scheduleFullUpdate(
      boolean arg0_m1ce51c017c4180e0, Camera arg1_m1ce51c017c4180e0, Vec3 arg2_m1ce51c017c4180e0, LongOpenHashSet arg3_m1ce51c017c4180e0
   ) {
      this.needsFullUpdate = false;
      LongOpenHashSet local5_1_m1ce51c017c4180e0 = arg3_m1ce51c017c4180e0.clone();
      this.fullUpdateTask = CompletableFuture.runAsync(
         () -> {
            SectionOcclusionGraph.GraphState local5_1_mcd61cd65d41bcaec = new SectionOcclusionGraph.GraphState(this.viewArea);
            this.nextGraphEvents.set(local5_1_mcd61cd65d41bcaec.events);
            Queue<SectionOcclusionGraph.Node> local6_2_mcd61cd65d41bcaec = Queues.newArrayDeque();
            this.initializeQueueForFullUpdate(arg1_m1ce51c017c4180e0, local6_2_mcd61cd65d41bcaec);
            local6_2_mcd61cd65d41bcaec.forEach(
               arg1_m76a0f25add28270c -> local5_1_mcd61cd65d41bcaec.storage.sectionToNodeMap.put(arg1_m76a0f25add28270c.section, arg1_m76a0f25add28270c)
            );
            this.runUpdates(
               local5_1_mcd61cd65d41bcaec.storage,
               arg2_m1ce51c017c4180e0,
               local6_2_mcd61cd65d41bcaec,
               arg0_m1ce51c017c4180e0,
               arg0_m54d43abc8a02fda7 -> {},
               local5_1_m1ce51c017c4180e0
            );
            this.currentGraph.set(local5_1_mcd61cd65d41bcaec);
            this.nextGraphEvents.set(null);
            this.needsFrustumUpdate.set(true);
         },
         Util.backgroundExecutor()
      );
   }

   public void addSectionsInFrustum(
      Frustum arg0_mc29628062af603e6,
      List<SectionRenderDispatcher.RenderSection> arg1_mc29628062af603e6,
      List<SectionRenderDispatcher.RenderSection> arg2_mc29628062af603e6
   ) {
      this.currentGraph
         .get()
         .storage()
         .sectionTree
         .visitNodes((arg2_md1dd2112ae46cee6, arg3_md1dd2112ae46cee6, arg4_md1dd2112ae46cee6, arg5_md1dd2112ae46cee6) -> {
            SectionRenderDispatcher.RenderSection local6_1_md1dd2112ae46cee6 = arg2_md1dd2112ae46cee6.getSection();
            if (local6_1_md1dd2112ae46cee6 != null) {
               arg1_mc29628062af603e6.add(local6_1_md1dd2112ae46cee6);
               if (arg5_md1dd2112ae46cee6) {
                  arg2_mc29628062af603e6.add(local6_1_md1dd2112ae46cee6);
               }
            }
         }, arg0_mc29628062af603e6, 32);
   }

   private void runPartialUpdate(
      boolean arg0_m8eff01cfc95e779f,
      Frustum arg1_m8eff01cfc95e779f,
      List<SectionRenderDispatcher.RenderSection> arg2_m8eff01cfc95e779f,
      Vec3 arg3_m8eff01cfc95e779f,
      LongOpenHashSet arg4_m8eff01cfc95e779f
   ) {
      SectionOcclusionGraph.GraphState local6_1_m8eff01cfc95e779f = this.currentGraph.get();
      this.queueSectionsWithNewNeighbors(local6_1_m8eff01cfc95e779f);
      if (!local6_1_m8eff01cfc95e779f.events.sectionsToPropagateFrom.isEmpty()) {
         Queue<SectionOcclusionGraph.Node> local7_2_m8eff01cfc95e779f = Queues.newArrayDeque();

         while (!local6_1_m8eff01cfc95e779f.events.sectionsToPropagateFrom.isEmpty()) {
            SectionRenderDispatcher.RenderSection local8_3_m8eff01cfc95e779f = local6_1_m8eff01cfc95e779f.events.sectionsToPropagateFrom.poll();
            SectionOcclusionGraph.Node local9_4_m8eff01cfc95e779f = local6_1_m8eff01cfc95e779f.storage.sectionToNodeMap.get(local8_3_m8eff01cfc95e779f);
            if (local9_4_m8eff01cfc95e779f != null && local9_4_m8eff01cfc95e779f.section == local8_3_m8eff01cfc95e779f) {
               local7_2_m8eff01cfc95e779f.add(local9_4_m8eff01cfc95e779f);
            }
         }

         Frustum local8_7_m8eff01cfc95e779f = LevelRenderer.offsetFrustum(arg1_m8eff01cfc95e779f);
         Consumer<SectionRenderDispatcher.RenderSection> local9_8_m8eff01cfc95e779f = arg1_mf2ad6db3a837dfca -> {
            if (local8_7_m8eff01cfc95e779f.isVisible(arg1_mf2ad6db3a837dfca.getBoundingBox())) {
               this.needsFrustumUpdate.set(true);
            }
         };
         this.runUpdates(
            local6_1_m8eff01cfc95e779f.storage,
            arg3_m8eff01cfc95e779f,
            local7_2_m8eff01cfc95e779f,
            arg0_m8eff01cfc95e779f,
            local9_8_m8eff01cfc95e779f,
            arg4_m8eff01cfc95e779f
         );
      }
   }

   private void queueSectionsWithNewNeighbors(SectionOcclusionGraph.GraphState arg0_m62c657005506545c) {
      LongIterator local2_1_m62c657005506545c = arg0_m62c657005506545c.events.chunksWhichReceivedNeighbors.iterator();

      while (local2_1_m62c657005506545c.hasNext()) {
         long local3_2_m62c657005506545c = local2_1_m62c657005506545c.nextLong();
         List<SectionRenderDispatcher.RenderSection> local5_3_m62c657005506545c = arg0_m62c657005506545c.storage
            .chunksWaitingForNeighbors
            .get(local3_2_m62c657005506545c);
         if (local5_3_m62c657005506545c != null && local5_3_m62c657005506545c.get(0).hasAllNeighbors()) {
            arg0_m62c657005506545c.events.sectionsToPropagateFrom.addAll(local5_3_m62c657005506545c);
            arg0_m62c657005506545c.storage.chunksWaitingForNeighbors.remove(local3_2_m62c657005506545c);
         }
      }

      arg0_m62c657005506545c.events.chunksWhichReceivedNeighbors.clear();
   }

   public void schedulePropagationFrom(SectionRenderDispatcher.RenderSection arg0_m3caaaba3e6605938) {
      SectionOcclusionGraph.GraphEvents local2_1_m3caaaba3e6605938 = this.nextGraphEvents.get();
      if (local2_1_m3caaaba3e6605938 != null) {
         local2_1_m3caaaba3e6605938.sectionsToPropagateFrom.add(arg0_m3caaaba3e6605938);
      }

      SectionOcclusionGraph.GraphEvents local3_3_m3caaaba3e6605938 = this.currentGraph.get().events;
      if (local3_3_m3caaaba3e6605938 != local2_1_m3caaaba3e6605938) {
         local3_3_m3caaaba3e6605938.sectionsToPropagateFrom.add(arg0_m3caaaba3e6605938);
      }
   }

   public boolean consumeFrustumUpdate() {
      return this.needsFrustumUpdate.compareAndSet(true, false);
   }

   public void invalidate() {
      this.needsFullUpdate = true;
   }

   public void onChunkReadyToRender(ChunkPos arg0_mae4ad9b85fe6fbd8) {
      SectionOcclusionGraph.GraphEvents local2_1_mae4ad9b85fe6fbd8 = this.nextGraphEvents.get();
      if (local2_1_mae4ad9b85fe6fbd8 != null) {
         this.addNeighbors(local2_1_mae4ad9b85fe6fbd8, arg0_mae4ad9b85fe6fbd8);
      }

      SectionOcclusionGraph.GraphEvents local3_3_mae4ad9b85fe6fbd8 = this.currentGraph.get().events;
      if (local3_3_mae4ad9b85fe6fbd8 != local2_1_mae4ad9b85fe6fbd8) {
         this.addNeighbors(local3_3_mae4ad9b85fe6fbd8, arg0_mae4ad9b85fe6fbd8);
      }
   }

   @OnlyIn(Dist.CLIENT)
   record GraphEvents(LongSet chunksWhichReceivedNeighbors, BlockingQueue<SectionRenderDispatcher.RenderSection> sectionsToPropagateFrom) {
      GraphEvents() {
         this(new LongOpenHashSet(), new LinkedBlockingQueue<>());
      }
   }

   @OnlyIn(Dist.CLIENT)
   record GraphState(SectionOcclusionGraph.GraphStorage storage, SectionOcclusionGraph.GraphEvents events) {
      GraphState(ViewArea var1) {
         this(new SectionOcclusionGraph.GraphStorage(var1), new SectionOcclusionGraph.GraphEvents());
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class GraphStorage {
      public final SectionOcclusionGraph.SectionToNodeMap sectionToNodeMap;
      public final Octree sectionTree;
      public final Long2ObjectMap<List<SectionRenderDispatcher.RenderSection>> chunksWaitingForNeighbors;

      public GraphStorage(ViewArea var1) {
         this.sectionToNodeMap = new SectionOcclusionGraph.SectionToNodeMap(var1.sections.length);
         this.sectionTree = new Octree(var1.getCameraSectionPos(), var1.getViewDistance(), var1.sectionGridSizeY, var1.level.getMinY());
         this.chunksWaitingForNeighbors = new Long2ObjectOpenHashMap<>();
      }
   }

   @OnlyIn(Dist.CLIENT)
   @net.minecraft.util.VisibleForDebug
   public static class Node {
      @net.minecraft.util.VisibleForDebug
      protected final SectionRenderDispatcher.RenderSection section;
      private byte sourceDirections;
      byte directions;
      @net.minecraft.util.VisibleForDebug
      public final int step;

      @net.minecraft.util.VisibleForDebug
      public boolean hasSourceDirection(int arg0_macb41a9ee8fc2496) {
         return (this.sourceDirections & 1 << arg0_macb41a9ee8fc2496) > 0;
      }

      Node(SectionRenderDispatcher.RenderSection arg0_m4b8bdbd64da46747, @Nullable Direction arg1_m4b8bdbd64da46747, int arg2_m4b8bdbd64da46747) {
         this.section = arg0_m4b8bdbd64da46747;
         if (arg1_m4b8bdbd64da46747 != null) {
            this.addSourceDirection(arg1_m4b8bdbd64da46747);
         }

         this.step = arg2_m4b8bdbd64da46747;
      }

      boolean hasSourceDirections() {
         return this.sourceDirections != 0;
      }

      void addSourceDirection(Direction arg0_m5689b9e4e36adfaf) {
         this.sourceDirections = (byte)(this.sourceDirections | this.sourceDirections | 1 << arg0_m5689b9e4e36adfaf.ordinal());
      }

      @Override
      public int hashCode() {
         return Long.hashCode(this.section.getSectionNode());
      }

      boolean hasDirection(Direction arg0_mf0f6279d0abd4278) {
         return (this.directions & 1 << arg0_mf0f6279d0abd4278.ordinal()) > 0;
      }

      void setDirections(byte arg0_md0d57f0c4a18408c, Direction arg1_md0d57f0c4a18408c) {
         this.directions = (byte)(this.directions | arg0_md0d57f0c4a18408c | 1 << arg1_md0d57f0c4a18408c.ordinal());
      }

      @Override
      public boolean equals(Object arg0_mafbaaf8035400a24) {
         return arg0_mafbaaf8035400a24 instanceof SectionOcclusionGraph.Node local2_1_mafbaaf8035400a24
            ? this.section.getSectionNode() == local2_1_mafbaaf8035400a24.section.getSectionNode()
            : false;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class SectionToNodeMap {
      private final SectionOcclusionGraph.Node[] nodes;

      @Nullable
      public SectionOcclusionGraph.Node get(SectionRenderDispatcher.RenderSection arg0_m8f930eb29c253aa1) {
         int local2_1_m8f930eb29c253aa1 = arg0_m8f930eb29c253aa1.index;
         return local2_1_m8f930eb29c253aa1 >= 0 && local2_1_m8f930eb29c253aa1 < this.nodes.length ? this.nodes[local2_1_m8f930eb29c253aa1] : null;
      }

      SectionToNodeMap(int arg0_m1663309150f5f9f6) {
         this.nodes = new SectionOcclusionGraph.Node[arg0_m1663309150f5f9f6];
      }

      public void put(SectionRenderDispatcher.RenderSection arg0_mfe08850a6350e4e6, SectionOcclusionGraph.Node arg1_mfe08850a6350e4e6) {
         this.nodes[arg0_mfe08850a6350e4e6.index] = arg1_mfe08850a6350e4e6;
      }
   }
}
