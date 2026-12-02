package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.TracingExecutor;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.SectionBufferBuilderPool;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SectionRenderDispatcher {
   private final CompileTaskDynamicQueue compileQueue = new CompileTaskDynamicQueue();
   private final Queue<Runnable> toUpload = Queues.newConcurrentLinkedQueue();
   final SectionBufferBuilderPack fixedBuffers;
   private final SectionBufferBuilderPool bufferPool;
   private volatile int toBatchCount;
   private volatile boolean closed;
   private final ConsecutiveExecutor consecutiveExecutor;
   private final TracingExecutor executor;
   ClientLevel level;
   final LevelRenderer renderer;
   private Vec3 camera = Vec3.ZERO;
   final SectionCompiler sectionCompiler;

   public SectionRenderDispatcher(
      ClientLevel var1, LevelRenderer var2, TracingExecutor var3, RenderBuffers var4, BlockRenderDispatcher var5, BlockEntityRenderDispatcher var6
   ) {
      this.level = var1;
      this.renderer = var2;
      this.fixedBuffers = var4.fixedBufferPack();
      this.bufferPool = var4.sectionBufferPool();
      this.executor = var3;
      this.consecutiveExecutor = new ConsecutiveExecutor(var3, "Section Renderer");
      this.consecutiveExecutor.schedule(this::runTask);
      this.sectionCompiler = new SectionCompiler(var5, var6);
   }

   public void setLevel(ClientLevel var1) {
      this.level = var1;
   }

   public CompletableFuture<Void> uploadSectionIndexBuffer(ByteBufferBuilder.Result var1, VertexBuffer var2) {
      return this.closed ? CompletableFuture.completedFuture(null) : CompletableFuture.runAsync(() -> {
         if (var2.isInvalid()) {
            var1.close();
         } else {
            try (Zone var2x = Profiler.get().zone("Upload Section Indices")) {
               var2.bind();
               var2.uploadIndexBuffer(var1);
               VertexBuffer.unbind();
            }
         }
      }, this.toUpload::add);
   }

   public void blockUntilClear() {
      this.clearBatchQueue();
   }

   public int getFreeBufferCount() {
      return this.bufferPool.getFreeBufferCount();
   }

   public void rebuildSectionSync(SectionRenderDispatcher.RenderSection var1, RenderRegionCache var2) {
      var1.compileSync(var2);
   }

   public Vec3 getCameraPosition() {
      return this.camera;
   }

   public String getStats() {
      return String.format(Locale.ROOT, "pC: %03d, pU: %02d, aB: %02d", this.toBatchCount, this.toUpload.size(), this.bufferPool.getFreeBufferCount());
   }

   private void runTask() {
      if (!this.closed && !this.bufferPool.isEmpty()) {
         SectionRenderDispatcher.RenderSection.CompileTask var1 = this.compileQueue.poll(this.getCameraPosition());
         if (var1 != null) {
            SectionBufferBuilderPack var2 = Objects.requireNonNull(this.bufferPool.acquire());
            this.toBatchCount = this.compileQueue.size();
            CompletableFuture.<CompletableFuture<SectionRenderDispatcher.SectionTaskResult>>supplyAsync(
                  () -> var1.doTask(var2), this.executor.forName(var1.name())
               )
               .thenCompose(var0 -> (CompletionStage<SectionRenderDispatcher.SectionTaskResult>)var0)
               .whenComplete((var3, var4) -> {
                  if (var4 != null) {
                     Minecraft.getInstance().delayCrash(CrashReport.forThrowable(var4, "Batching sections"));
                  } else {
                     var1.isCompleted.set(true);
                     this.consecutiveExecutor.schedule(() -> {
                        if (var3 == SectionRenderDispatcher.SectionTaskResult.SUCCESSFUL) {
                           var2.clearAll();
                        } else {
                           var2.discardAll();
                        }

                        this.bufferPool.release(var2);
                        this.runTask();
                     });
                  }
               });
         }
      }
   }

   public boolean isQueueEmpty() {
      return this.toBatchCount == 0 && this.toUpload.isEmpty();
   }

   public CompletableFuture<Void> uploadSectionLayer(MeshData var1, VertexBuffer var2) {
      return this.closed ? CompletableFuture.completedFuture(null) : CompletableFuture.runAsync(() -> {
         if (var2.isInvalid()) {
            var1.close();
         } else {
            try (Zone var2x = Profiler.get().zone("Upload Section Layer")) {
               var2.bind();
               var2.upload(var1);
               VertexBuffer.unbind();
            }
         }
      }, this.toUpload::add);
   }

   private void clearBatchQueue() {
      this.compileQueue.clear();
      this.toBatchCount = 0;
   }

   public void schedule(SectionRenderDispatcher.RenderSection.CompileTask var1) {
      if (!this.closed) {
         this.consecutiveExecutor.schedule(() -> {
            if (!this.closed) {
               this.compileQueue.add(var1);
               this.toBatchCount = this.compileQueue.size();
               this.runTask();
            }
         });
      }
   }

   public int getToUpload() {
      return this.toUpload.size();
   }

   public int getToBatchCount() {
      return this.toBatchCount;
   }

   public void dispose() {
      this.closed = true;
      this.clearBatchQueue();
      this.uploadAllPendingUploads();
   }

   public void uploadAllPendingUploads() {
      Runnable var1;
      while ((var1 = this.toUpload.poll()) != null) {
         var1.run();
      }
   }

   public void setCamera(Vec3 var1) {
      this.camera = var1;
   }

   @OnlyIn(Dist.CLIENT)
   public static class CompiledSection {
      public static final SectionRenderDispatcher.CompiledSection UNCOMPILED = new SectionRenderDispatcher.CompiledSection() {
         @Override
         public boolean facesCanSeeEachother(Direction var1, Direction var2) {
            return false;
         }
      };
      public static final SectionRenderDispatcher.CompiledSection EMPTY = new SectionRenderDispatcher.CompiledSection() {
         @Override
         public boolean facesCanSeeEachother(Direction var1, Direction var2) {
            return true;
         }
      };
      final Set<RenderType> hasBlocks = new ObjectArraySet<>(RenderType.chunkBufferLayers().size());
      final List<BlockEntity> renderableBlockEntities = Lists.newArrayList();
      VisibilitySet visibilitySet = new VisibilitySet();
      @Nullable
      MeshData.SortState transparencyState;

      public boolean isEmpty(RenderType var1) {
         return !this.hasBlocks.contains(var1);
      }

      public boolean hasRenderableLayers() {
         return !this.hasBlocks.isEmpty();
      }

      public List<BlockEntity> getRenderableBlockEntities() {
         return this.renderableBlockEntities;
      }

      public boolean facesCanSeeEachother(Direction var1, Direction var2) {
         return this.visibilitySet.visibilityBetween(var1, var2);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class RenderSection {
      public static final int SIZE = 16;
      public final int index;
      public final AtomicReference<SectionRenderDispatcher.CompiledSection> compiled = new AtomicReference<>(SectionRenderDispatcher.CompiledSection.UNCOMPILED);
      public final AtomicReference<SectionRenderDispatcher.TranslucencyPointOfView> pointOfView = new AtomicReference<>(null);
      @Nullable
      private SectionRenderDispatcher.RenderSection.RebuildTask lastRebuildTask;
      @Nullable
      private SectionRenderDispatcher.RenderSection.ResortTransparencyTask lastResortTransparencyTask;
      private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
      private final Map<RenderType, VertexBuffer> buffers = RenderType.chunkBufferLayers()
         .stream()
         .collect(
            Collectors.toMap(arg0_mfc699636a1780cc0 -> (RenderType)arg0_mfc699636a1780cc0, arg0_mb22d080135d63135 -> new VertexBuffer(BufferUsage.STATIC_WRITE))
         );
      private AABB bb;
      private boolean dirty = true;
      long sectionNode = SectionPos.asLong(-1, -1, -1);
      final BlockPos.MutableBlockPos origin = new BlockPos.MutableBlockPos(-1, -1, -1);
      private boolean playerChanged;

      public void rebuildSectionAsync(SectionRenderDispatcher arg0_maef70f34d1a115e1, RenderRegionCache arg1_maef70f34d1a115e1) {
         SectionRenderDispatcher.RenderSection.CompileTask local3_1_maef70f34d1a115e1 = this.createCompileTask(arg1_maef70f34d1a115e1);
         arg0_maef70f34d1a115e1.schedule(local3_1_maef70f34d1a115e1);
      }

      public void resortTransparency(SectionRenderDispatcher arg0_m2d3d97787b7ffc23) {
         this.lastResortTransparencyTask = new SectionRenderDispatcher.RenderSection.ResortTransparencyTask(this.getCompiled());
         arg0_m2d3d97787b7ffc23.schedule(this.lastResortTransparencyTask);
      }

      public void setNotDirty() {
         this.dirty = false;
         this.playerChanged = false;
      }

      public VertexBuffer getBuffer(RenderType arg0_m6b7b42803d2acbab) {
         return this.buffers.get(arg0_m6b7b42803d2acbab);
      }

      public SectionRenderDispatcher.RenderSection.CompileTask createCompileTask(RenderRegionCache arg0_mca10418b6cc7bbbe) {
         this.cancelTasks();
         RenderChunkRegion local2_1_mca10418b6cc7bbbe = arg0_mca10418b6cc7bbbe.createRegion(SectionRenderDispatcher.this.level, SectionPos.of(this.sectionNode));
         boolean local3_4_mca10418b6cc7bbbe = this.compiled.get() != SectionRenderDispatcher.CompiledSection.UNCOMPILED;
         this.lastRebuildTask = new SectionRenderDispatcher.RenderSection.RebuildTask(local2_1_mca10418b6cc7bbbe, local3_4_mca10418b6cc7bbbe);
         return this.lastRebuildTask;
      }

      public boolean transparencyResortingScheduled() {
         return this.lastResortTransparencyTask != null && !this.lastResortTransparencyTask.isCompleted.get();
      }

      public BlockPos getOrigin() {
         return this.origin;
      }

      private void reset() {
         this.cancelTasks();
         this.compiled.set(SectionRenderDispatcher.CompiledSection.UNCOMPILED);
         this.pointOfView.set(null);
         this.dirty = true;
      }

      void updateGlobalBlockEntities(Collection<BlockEntity> arg0_m4672aa0a6b2d6fe8) {
         Set<BlockEntity> local2_1_m4672aa0a6b2d6fe8 = Sets.newHashSet(arg0_m4672aa0a6b2d6fe8);
         Set<BlockEntity> local3_3_m4672aa0a6b2d6fe8;
         synchronized (this.globalBlockEntities) {
            local3_3_m4672aa0a6b2d6fe8 = Sets.newHashSet(this.globalBlockEntities);
            local2_1_m4672aa0a6b2d6fe8.removeAll(this.globalBlockEntities);
            local3_3_m4672aa0a6b2d6fe8.removeAll(arg0_m4672aa0a6b2d6fe8);
            this.globalBlockEntities.clear();
            this.globalBlockEntities.addAll(arg0_m4672aa0a6b2d6fe8);
         }

         SectionRenderDispatcher.this.renderer.updateGlobalBlockEntities(local3_3_m4672aa0a6b2d6fe8, local2_1_m4672aa0a6b2d6fe8);
      }

      private boolean doesChunkExistAt(long arg0_m13d561966c05d4c3) {
         ChunkAccess local3_1_m13d561966c05d4c3 = SectionRenderDispatcher.this.level
            .getChunk(SectionPos.x(arg0_m13d561966c05d4c3), SectionPos.z(arg0_m13d561966c05d4c3), ChunkStatus.FULL, false);
         return local3_1_m13d561966c05d4c3 != null
            && SectionRenderDispatcher.this.level.getLightEngine().lightOnInColumn(SectionPos.getZeroNode(arg0_m13d561966c05d4c3));
      }

      public SectionRenderDispatcher.CompiledSection getCompiled() {
         return this.compiled.get();
      }

      VertexSorting createVertexSorting() {
         Vec3 local1_1_m22670fa7af6b594f = SectionRenderDispatcher.this.getCameraPosition();
         return VertexSorting.byDistance(
            (float)(local1_1_m22670fa7af6b594f.x - this.origin.getX()),
            (float)(local1_1_m22670fa7af6b594f.y - this.origin.getY()),
            (float)(local1_1_m22670fa7af6b594f.z - this.origin.getZ())
         );
      }

      public long getNeighborSectionNode(Direction arg0_m77451e23bd8c9234) {
         return SectionPos.offset(this.sectionNode, arg0_m77451e23bd8c9234);
      }

      void setCompiled(SectionRenderDispatcher.CompiledSection arg0_m84376e042e3169bb) {
         this.compiled.set(arg0_m84376e042e3169bb);
         SectionRenderDispatcher.this.renderer.addRecentlyCompiledSection(this);
      }

      protected double getDistToPlayerSqr() {
         Camera local1_1_m1d33a49c70be51ab = Minecraft.getInstance().gameRenderer.getMainCamera();
         double local2_2_m1d33a49c70be51ab = this.bb.minX + 8.0 - local1_1_m1d33a49c70be51ab.getPosition().x;
         double local4_3_m1d33a49c70be51ab = this.bb.minY + 8.0 - local1_1_m1d33a49c70be51ab.getPosition().y;
         double local6_4_m1d33a49c70be51ab = this.bb.minZ + 8.0 - local1_1_m1d33a49c70be51ab.getPosition().z;
         return local2_2_m1d33a49c70be51ab * local2_2_m1d33a49c70be51ab
            + local4_3_m1d33a49c70be51ab * local4_3_m1d33a49c70be51ab
            + local6_4_m1d33a49c70be51ab * local6_4_m1d33a49c70be51ab;
      }

      public AABB getBoundingBox() {
         return this.bb;
      }

      public boolean hasTranslucentGeometry() {
         return this.getCompiled().hasBlocks.contains(RenderType.translucent());
      }

      public boolean isDirtyFromPlayer() {
         return this.dirty && this.playerChanged;
      }

      protected void cancelTasks() {
         if (this.lastRebuildTask != null) {
            this.lastRebuildTask.cancel();
            this.lastRebuildTask = null;
         }

         if (this.lastResortTransparencyTask != null) {
            this.lastResortTransparencyTask.cancel();
            this.lastResortTransparencyTask = null;
         }
      }

      public void setSectionNode(long arg0_m8fa54ee9236f9106) {
         this.reset();
         this.sectionNode = arg0_m8fa54ee9236f9106;
         int local3_1_m8fa54ee9236f9106 = SectionPos.sectionToBlockCoord(SectionPos.x(arg0_m8fa54ee9236f9106));
         int local4_2_m8fa54ee9236f9106 = SectionPos.sectionToBlockCoord(SectionPos.y(arg0_m8fa54ee9236f9106));
         int local5_3_m8fa54ee9236f9106 = SectionPos.sectionToBlockCoord(SectionPos.z(arg0_m8fa54ee9236f9106));
         this.origin.set(local3_1_m8fa54ee9236f9106, local4_2_m8fa54ee9236f9106, local5_3_m8fa54ee9236f9106);
         this.bb = new AABB(
            local3_1_m8fa54ee9236f9106,
            local4_2_m8fa54ee9236f9106,
            local5_3_m8fa54ee9236f9106,
            local3_1_m8fa54ee9236f9106 + 16,
            local4_2_m8fa54ee9236f9106 + 16,
            local5_3_m8fa54ee9236f9106 + 16
         );
      }

      public RenderSection(int arg1_m40bb06a5812848a6, long arg2_m40bb06a5812848a6) {
         this.index = arg1_m40bb06a5812848a6;
         this.setSectionNode(arg2_m40bb06a5812848a6);
      }

      public long getSectionNode() {
         return this.sectionNode;
      }

      public boolean isDirty() {
         return this.dirty;
      }

      public void releaseBuffers() {
         this.reset();
         this.buffers.values().forEach(VertexBuffer::close);
      }

      public void setDirty(boolean arg0_mc40d33dad3f2773a) {
         boolean local2_1_mc40d33dad3f2773a = this.dirty;
         this.dirty = true;
         this.playerChanged = arg0_mc40d33dad3f2773a | (local2_1_mc40d33dad3f2773a && this.playerChanged);
      }

      public void compileSync(RenderRegionCache arg0_m2a06805c448e6470) {
         SectionRenderDispatcher.RenderSection.CompileTask local2_1_m2a06805c448e6470 = this.createCompileTask(arg0_m2a06805c448e6470);
         local2_1_m2a06805c448e6470.doTask(SectionRenderDispatcher.this.fixedBuffers);
      }

      public boolean hasAllNeighbors() {
         int local1_1_m6af6cb51e5f2754c = 24;
         return !(this.getDistToPlayerSqr() > 576.0)
            ? true
            : this.doesChunkExistAt(SectionPos.offset(this.sectionNode, Direction.WEST))
               && this.doesChunkExistAt(SectionPos.offset(this.sectionNode, Direction.NORTH))
               && this.doesChunkExistAt(SectionPos.offset(this.sectionNode, Direction.EAST))
               && this.doesChunkExistAt(SectionPos.offset(this.sectionNode, Direction.SOUTH))
               && this.doesChunkExistAt(SectionPos.offset(this.sectionNode, -1, 0, -1))
               && this.doesChunkExistAt(SectionPos.offset(this.sectionNode, -1, 0, 1))
               && this.doesChunkExistAt(SectionPos.offset(this.sectionNode, 1, 0, -1))
               && this.doesChunkExistAt(SectionPos.offset(this.sectionNode, 1, 0, 1));
      }

      @OnlyIn(Dist.CLIENT)
      public abstract class CompileTask {
         protected final AtomicBoolean isCancelled = new AtomicBoolean(false);
         protected final AtomicBoolean isCompleted = new AtomicBoolean(false);
         protected final boolean isRecompile;

         protected abstract String name();

         public BlockPos getOrigin() {
            return RenderSection.this.origin;
         }

         public abstract CompletableFuture<SectionRenderDispatcher.SectionTaskResult> doTask(SectionBufferBuilderPack var1);

         public abstract void cancel();

         public CompileTask(boolean arg1_m77fb0c0604d7d339) {
            this.isRecompile = arg1_m77fb0c0604d7d339;
         }

         public boolean isRecompile() {
            return this.isRecompile;
         }
      }

      @OnlyIn(Dist.CLIENT)
      class RebuildTask extends SectionRenderDispatcher.RenderSection.CompileTask {
         @Nullable
         protected volatile RenderChunkRegion region;

         @Override
         protected String name() {
            return "rend_chk_rebuild";
         }

         public RebuildTask(@Nullable RenderChunkRegion arg1_mefc0b5552e31add4, boolean arg2_mefc0b5552e31add4) {
            super(arg2_mefc0b5552e31add4);
            this.region = arg1_mefc0b5552e31add4;
         }

         @Override
         public void cancel() {
            this.region = null;
            if (this.isCancelled.compareAndSet(false, true)) {
               RenderSection.this.setDirty(false);
            }
         }

         @Override
         public CompletableFuture<SectionRenderDispatcher.SectionTaskResult> doTask(SectionBufferBuilderPack arg0_m9be69fa96d6a9ca8) {
            if (this.isCancelled.get()) {
               return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.CANCELLED);
            }

            RenderChunkRegion local2_2_m9be69fa96d6a9ca8 = this.region;
            this.region = null;
            if (local2_2_m9be69fa96d6a9ca8 == null) {
               RenderSection.this.setCompiled(SectionRenderDispatcher.CompiledSection.EMPTY);
               return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.SUCCESSFUL);
            }

            SectionPos local3_4_m9be69fa96d6a9ca8 = SectionPos.of(RenderSection.this.origin);
            if (this.isCancelled.get()) {
               return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.CANCELLED);
            }

            SectionCompiler.Results local4_7_m9be69fa96d6a9ca8;
            try (Zone local5_6_m9be69fa96d6a9ca8 = Profiler.get().zone("Compile Section")) {
               local4_7_m9be69fa96d6a9ca8 = SectionRenderDispatcher.this.sectionCompiler
                  .compile(local3_4_m9be69fa96d6a9ca8, local2_2_m9be69fa96d6a9ca8, RenderSection.this.createVertexSorting(), arg0_m9be69fa96d6a9ca8);
            }

            SectionRenderDispatcher.TranslucencyPointOfView local5_14_m9be69fa96d6a9ca8 = SectionRenderDispatcher.TranslucencyPointOfView.of(
               SectionRenderDispatcher.this.getCameraPosition(), RenderSection.this.sectionNode
            );
            RenderSection.this.updateGlobalBlockEntities(local4_7_m9be69fa96d6a9ca8.globalBlockEntities);
            if (this.isCancelled.get()) {
               local4_7_m9be69fa96d6a9ca8.release();
               return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.CANCELLED);
            } else {
               SectionRenderDispatcher.CompiledSection local6_16_m9be69fa96d6a9ca8 = new SectionRenderDispatcher.CompiledSection();
               local6_16_m9be69fa96d6a9ca8.visibilitySet = local4_7_m9be69fa96d6a9ca8.visibilitySet;
               local6_16_m9be69fa96d6a9ca8.renderableBlockEntities.addAll(local4_7_m9be69fa96d6a9ca8.blockEntities);
               local6_16_m9be69fa96d6a9ca8.transparencyState = local4_7_m9be69fa96d6a9ca8.transparencyState;
               List<CompletableFuture<Void>> local7_17_m9be69fa96d6a9ca8 = new ArrayList<>(local4_7_m9be69fa96d6a9ca8.renderedLayers.size());
               local4_7_m9be69fa96d6a9ca8.renderedLayers
                  .forEach(
                     (arg2_m93c3bfc0da9c6d91, arg3_m93c3bfc0da9c6d91) -> {
                        local7_17_m9be69fa96d6a9ca8.add(
                           SectionRenderDispatcher.this.uploadSectionLayer(arg3_m93c3bfc0da9c6d91, RenderSection.this.getBuffer(arg2_m93c3bfc0da9c6d91))
                        );
                        local6_16_m9be69fa96d6a9ca8.hasBlocks.add(arg2_m93c3bfc0da9c6d91);
                     }
                  );
               return Util.sequenceFailFast(local7_17_m9be69fa96d6a9ca8)
                  .handle(
                     (arg2_mda2b9ee5bbd4f923, arg3_mda2b9ee5bbd4f923) -> {
                        if (arg3_mda2b9ee5bbd4f923 != null
                           && !(arg3_mda2b9ee5bbd4f923 instanceof CancellationException)
                           && !(arg3_mda2b9ee5bbd4f923 instanceof InterruptedException)) {
                           Minecraft.getInstance().delayCrash(CrashReport.forThrowable(arg3_mda2b9ee5bbd4f923, "Rendering section"));
                        }

                        if (this.isCancelled.get()) {
                           return SectionRenderDispatcher.SectionTaskResult.CANCELLED;
                        }

                        RenderSection.this.setCompiled(local6_16_m9be69fa96d6a9ca8);
                        RenderSection.this.pointOfView.set(local5_14_m9be69fa96d6a9ca8);
                        return SectionRenderDispatcher.SectionTaskResult.SUCCESSFUL;
                     }
                  );
            }
         }
      }

      @OnlyIn(Dist.CLIENT)
      class ResortTransparencyTask extends SectionRenderDispatcher.RenderSection.CompileTask {
         private final SectionRenderDispatcher.CompiledSection compiledSection;

         @Override
         public CompletableFuture<SectionRenderDispatcher.SectionTaskResult> doTask(SectionBufferBuilderPack var1) {
            if (this.isCancelled.get()) {
               return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.CANCELLED);
            }

            MeshData.SortState var2 = this.compiledSection.transparencyState;
            if (var2 != null && !this.compiledSection.isEmpty(RenderType.translucent())) {
               VertexSorting var3 = RenderSection.this.createVertexSorting();
               SectionRenderDispatcher.TranslucencyPointOfView var4 = SectionRenderDispatcher.TranslucencyPointOfView.of(
                  SectionRenderDispatcher.this.getCameraPosition(), RenderSection.this.sectionNode
               );
               if (var4.equals(RenderSection.this.pointOfView.get()) && !var4.isAxisAligned()) {
                  return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.CANCELLED);
               } else {
                  ByteBufferBuilder.Result var5 = var2.buildSortedIndexBuffer(var1.buffer(RenderType.translucent()), var3);
                  if (var5 == null) {
                     return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.CANCELLED);
                  } else if (this.isCancelled.get()) {
                     var5.close();
                     return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.CANCELLED);
                  } else {
                     java.util.concurrent.CompletableFuture<net.minecraft.client.renderer.chunk.SectionRenderDispatcher.SectionTaskResult> var6 = SectionRenderDispatcher.this.uploadSectionIndexBuffer(
                           var5, RenderSection.this.getBuffer(RenderType.translucent())
                        )
                        .thenApply(var0 -> SectionRenderDispatcher.SectionTaskResult.CANCELLED);
                     return var6.handle((var2x, var3x) -> {
                        if (var3x != null && !(var3x instanceof CancellationException) && !(var3x instanceof InterruptedException)) {
                           Minecraft.getInstance().delayCrash(CrashReport.forThrowable(var3x, "Rendering section"));
                        }

                        if (this.isCancelled.get()) {
                           return SectionRenderDispatcher.SectionTaskResult.CANCELLED;
                        }

                        RenderSection.this.pointOfView.set(var4);
                        return SectionRenderDispatcher.SectionTaskResult.SUCCESSFUL;
                     });
                  }
               }
            } else {
               return CompletableFuture.completedFuture(SectionRenderDispatcher.SectionTaskResult.CANCELLED);
            }
         }

         public ResortTransparencyTask(SectionRenderDispatcher.CompiledSection var2) {
            super(true);
            this.compiledSection = var2;
         }

         @Override
         protected String name() {
            return "rend_chk_sort";
         }

         @Override
         public void cancel() {
            this.isCancelled.set(true);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   enum SectionTaskResult {
      SUCCESSFUL,
      CANCELLED;
   }

   @OnlyIn(Dist.CLIENT)
   public static final class TranslucencyPointOfView {
      private int x;
      private int y;
      private int z;

      private static int getCoordinate(double arg0_mcc3d1f4d7e3f90ab, int arg1_mcc3d1f4d7e3f90ab) {
         int local3_1_mcc3d1f4d7e3f90ab = SectionPos.blockToSectionCoord(arg0_mcc3d1f4d7e3f90ab) - arg1_mcc3d1f4d7e3f90ab;
         return Mth.clamp(local3_1_mcc3d1f4d7e3f90ab, -1, 1);
      }

      public SectionRenderDispatcher.TranslucencyPointOfView set(Vec3 arg0_m8763d22451e64806, long arg1_m8763d22451e64806) {
         this.x = getCoordinate(arg0_m8763d22451e64806.x(), SectionPos.x(arg1_m8763d22451e64806));
         this.y = getCoordinate(arg0_m8763d22451e64806.y(), SectionPos.y(arg1_m8763d22451e64806));
         this.z = getCoordinate(arg0_m8763d22451e64806.z(), SectionPos.z(arg1_m8763d22451e64806));
         return this;
      }

      public boolean isAxisAligned() {
         return this.x == 0 || this.y == 0 || this.z == 0;
      }

      @Override
      public boolean equals(Object arg0_m1e166b5a342a886d) {
         if (arg0_m1e166b5a342a886d == this) {
            return true;
         } else {
            return arg0_m1e166b5a342a886d instanceof SectionRenderDispatcher.TranslucencyPointOfView local2_2_m1e166b5a342a886d
               ? this.x == local2_2_m1e166b5a342a886d.x && this.y == local2_2_m1e166b5a342a886d.y && this.z == local2_2_m1e166b5a342a886d.z
               : false;
         }
      }

      public static SectionRenderDispatcher.TranslucencyPointOfView of(Vec3 arg0_m076850467555b0b9, long arg1_m076850467555b0b9) {
         return new SectionRenderDispatcher.TranslucencyPointOfView().set(arg0_m076850467555b0b9, arg1_m076850467555b0b9);
      }
   }
}
