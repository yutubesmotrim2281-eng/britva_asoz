package net.minecraft.world.level.chunk;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gameevent.EuclideanGameEventListenerRegistry;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.TickContainerAccess;
import org.slf4j.Logger;

public class LevelChunk extends ChunkAccess {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final TickingBlockEntity NULL_TICKER = new TickingBlockEntity() {
      @Override
      public String getType() {
         return "<null>";
      }

      @Override
      public boolean isRemoved() {
         return true;
      }

      @Override
      public BlockPos getPos() {
         return BlockPos.ZERO;
      }

      @Override
      public void tick() {
      }
   };
   private final Map<BlockPos, LevelChunk.RebindableTickingBlockEntityWrapper> tickersInLevel = Maps.newHashMap();
   private boolean loaded;
   final Level level;
   @Nullable
   private Supplier<FullChunkStatus> fullStatus;
   @Nullable
   private LevelChunk.PostLoadProcessor postLoad;
   private final Int2ObjectMap<GameEventListenerRegistry> gameEventListenerRegistrySections;
   private final LevelChunkTicks<Block> blockTicks;
   private final LevelChunkTicks<Fluid> fluidTicks;
   private LevelChunk.UnsavedListener unsavedListener = arg0_m168bbbbb086fefec -> {};

   @Override
   public void setBlockEntity(BlockEntity arg0_md8326436afd7955f) {
      BlockPos local2_1_md8326436afd7955f = arg0_md8326436afd7955f.getBlockPos();
      BlockState local3_2_md8326436afd7955f = this.getBlockState(local2_1_md8326436afd7955f);
      if (!local3_2_md8326436afd7955f.hasBlockEntity()) {
         LOGGER.warn(
            "Trying to set block entity {} at position {}, but state {} does not allow it",
            arg0_md8326436afd7955f,
            local2_1_md8326436afd7955f,
            local3_2_md8326436afd7955f
         );
      } else {
         BlockState local4_4_md8326436afd7955f = arg0_md8326436afd7955f.getBlockState();
         if (local3_2_md8326436afd7955f != local4_4_md8326436afd7955f) {
            if (!arg0_md8326436afd7955f.getType().isValid(local3_2_md8326436afd7955f)) {
               LOGGER.warn(
                  "Trying to set block entity {} at position {}, but state {} does not allow it",
                  arg0_md8326436afd7955f,
                  local2_1_md8326436afd7955f,
                  local3_2_md8326436afd7955f
               );
               return;
            }

            if (local3_2_md8326436afd7955f.getBlock() != local4_4_md8326436afd7955f.getBlock()) {
               LOGGER.warn(
                  "Block state mismatch on block entity {} in position {}, {} != {}, updating",
                  arg0_md8326436afd7955f,
                  local2_1_md8326436afd7955f,
                  local3_2_md8326436afd7955f,
                  local4_4_md8326436afd7955f
               );
            }

            arg0_md8326436afd7955f.setBlockState(local3_2_md8326436afd7955f);
         }

         arg0_md8326436afd7955f.setLevel(this.level);
         arg0_md8326436afd7955f.clearRemoved();
         BlockEntity local5_8_md8326436afd7955f = this.blockEntities.put(local2_1_md8326436afd7955f.immutable(), arg0_md8326436afd7955f);
         if (local5_8_md8326436afd7955f != null && local5_8_md8326436afd7955f != arg0_md8326436afd7955f) {
            local5_8_md8326436afd7955f.setRemoved();
         }
      }
   }

   public void replaceWithPacketData(
      FriendlyByteBuf arg0_mf3d21e8249b96b1d,
      CompoundTag arg1_mf3d21e8249b96b1d,
      Consumer<ClientboundLevelChunkPacketData.BlockEntityTagOutput> arg2_mf3d21e8249b96b1d
   ) {
      this.clearAllBlockEntities();

      for (LevelChunkSection local7_2_mf3d21e8249b96b1d : this.sections) {
         local7_2_mf3d21e8249b96b1d.read(arg0_mf3d21e8249b96b1d);
      }

      for (Heightmap.Types local7_6_mf3d21e8249b96b1d : Heightmap.Types.values()) {
         String local8_7_mf3d21e8249b96b1d = local7_6_mf3d21e8249b96b1d.getSerializationKey();
         if (arg1_mf3d21e8249b96b1d.contains(local8_7_mf3d21e8249b96b1d, 12)) {
            this.setHeightmap(local7_6_mf3d21e8249b96b1d, arg1_mf3d21e8249b96b1d.getLongArray(local8_7_mf3d21e8249b96b1d));
         }
      }

      this.initializeLightSources();
      arg2_mf3d21e8249b96b1d.accept((arg0_m3ab0f279314b8345, arg1_m3ab0f279314b8345, arg2_m3ab0f279314b8345) -> {
         BlockEntity local4_1_m3ab0f279314b8345 = this.getBlockEntity(arg0_m3ab0f279314b8345, LevelChunk.EntityCreationType.IMMEDIATE);
         if (local4_1_m3ab0f279314b8345 != null && arg2_m3ab0f279314b8345 != null && local4_1_m3ab0f279314b8345.getType() == arg1_m3ab0f279314b8345) {
            local4_1_m3ab0f279314b8345.loadWithComponents(arg2_m3ab0f279314b8345, this.level.registryAccess());
         }
      });
   }

   public FullChunkStatus getFullStatus() {
      return this.fullStatus == null ? FullChunkStatus.FULL : this.fullStatus.get();
   }

   @Override
   public void markUnsaved() {
      boolean local1_1_m0a15b39ed4d01765 = this.isUnsaved();
      super.markUnsaved();
      if (!local1_1_m0a15b39ed4d01765) {
         this.unsavedListener.setUnsaved(this.chunkPos);
      }
   }

   @Override
   public ChunkStatus getPersistedStatus() {
      return ChunkStatus.FULL;
   }

   private <T extends BlockEntity> void addGameEventListener(T arg0_m6210ab3380b35efa, ServerLevel arg1_m6210ab3380b35efa) {
      Block local3_1_m6210ab3380b35efa = arg0_m6210ab3380b35efa.getBlockState().getBlock();
      if (local3_1_m6210ab3380b35efa instanceof EntityBlock) {
         GameEventListener local4_2_m6210ab3380b35efa = ((EntityBlock)local3_1_m6210ab3380b35efa).getListener(arg1_m6210ab3380b35efa, arg0_m6210ab3380b35efa);
         if (local4_2_m6210ab3380b35efa != null) {
            this.getListenerRegistry(SectionPos.blockToSectionCoord(arg0_m6210ab3380b35efa.getBlockPos().getY())).register(local4_2_m6210ab3380b35efa);
         }
      }
   }

   public boolean isEmpty() {
      return false;
   }

   public void postProcessGeneration(ServerLevel arg0_mf7db75c0f15b03bb) {
      ChunkPos local2_1_mf7db75c0f15b03bb = this.getPos();

      for (int local3_2_mf7db75c0f15b03bb = 0; local3_2_mf7db75c0f15b03bb < this.postProcessing.length; local3_2_mf7db75c0f15b03bb++) {
         if (this.postProcessing[local3_2_mf7db75c0f15b03bb] != null) {
            for (Short local5_4_mf7db75c0f15b03bb : this.postProcessing[local3_2_mf7db75c0f15b03bb]) {
               BlockPos local6_5_mf7db75c0f15b03bb = ProtoChunk.unpackOffsetCoordinates(
                  local5_4_mf7db75c0f15b03bb, this.getSectionYFromSectionIndex(local3_2_mf7db75c0f15b03bb), local2_1_mf7db75c0f15b03bb
               );
               BlockState local7_6_mf7db75c0f15b03bb = this.getBlockState(local6_5_mf7db75c0f15b03bb);
               FluidState local8_7_mf7db75c0f15b03bb = local7_6_mf7db75c0f15b03bb.getFluidState();
               if (!local8_7_mf7db75c0f15b03bb.isEmpty()) {
                  local8_7_mf7db75c0f15b03bb.tick(arg0_mf7db75c0f15b03bb, local6_5_mf7db75c0f15b03bb, local7_6_mf7db75c0f15b03bb);
               }

               if (!(local7_6_mf7db75c0f15b03bb.getBlock() instanceof LiquidBlock)) {
                  BlockState local9_9_mf7db75c0f15b03bb = Block.updateFromNeighbourShapes(
                     local7_6_mf7db75c0f15b03bb, arg0_mf7db75c0f15b03bb, local6_5_mf7db75c0f15b03bb
                  );
                  if (local9_9_mf7db75c0f15b03bb != local7_6_mf7db75c0f15b03bb) {
                     arg0_mf7db75c0f15b03bb.setBlock(local6_5_mf7db75c0f15b03bb, local9_9_mf7db75c0f15b03bb, 20);
                  }
               }
            }

            this.postProcessing[local3_2_mf7db75c0f15b03bb].clear();
         }
      }

      for (BlockPos local4_15_mf7db75c0f15b03bb : ImmutableList.copyOf(this.pendingBlockEntities.keySet())) {
         this.getBlockEntity(local4_15_mf7db75c0f15b03bb);
      }

      this.pendingBlockEntities.clear();
      this.upgradeData.upgrade(this);
   }

   @Override
   public TickContainerAccess<Fluid> getFluidTicks() {
      return this.fluidTicks;
   }

   @Nullable
   private BlockEntity promotePendingBlockEntity(BlockPos arg0_m35e1b87ee5fe3664, CompoundTag arg1_m35e1b87ee5fe3664) {
      BlockState local3_1_m35e1b87ee5fe3664 = this.getBlockState(arg0_m35e1b87ee5fe3664);
      BlockEntity local4_2_m35e1b87ee5fe3664;
      if ("DUMMY".equals(arg1_m35e1b87ee5fe3664.getString("id"))) {
         if (local3_1_m35e1b87ee5fe3664.hasBlockEntity()) {
            local4_2_m35e1b87ee5fe3664 = ((EntityBlock)local3_1_m35e1b87ee5fe3664.getBlock())
               .newBlockEntity(arg0_m35e1b87ee5fe3664, local3_1_m35e1b87ee5fe3664);
         } else {
            local4_2_m35e1b87ee5fe3664 = null;
            LOGGER.warn(
               "Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", arg0_m35e1b87ee5fe3664, local3_1_m35e1b87ee5fe3664
            );
         }
      } else {
         local4_2_m35e1b87ee5fe3664 = BlockEntity.loadStatic(
            arg0_m35e1b87ee5fe3664, local3_1_m35e1b87ee5fe3664, arg1_m35e1b87ee5fe3664, this.level.registryAccess()
         );
      }

      if (local4_2_m35e1b87ee5fe3664 != null) {
         local4_2_m35e1b87ee5fe3664.setLevel(this.level);
         this.addAndRegisterBlockEntity(local4_2_m35e1b87ee5fe3664);
      } else {
         LOGGER.warn("Tried to load a block entity for block {} but failed at location {}", local3_1_m35e1b87ee5fe3664, arg0_m35e1b87ee5fe3664);
      }

      return local4_2_m35e1b87ee5fe3664;
   }

   private <T extends BlockEntity> TickingBlockEntity createTicker(T arg0_mde5e27d4a2c5ab37, BlockEntityTicker<T> arg1_mde5e27d4a2c5ab37) {
      return new LevelChunk.BoundTickingBlockEntity<>(arg0_mde5e27d4a2c5ab37, arg1_mde5e27d4a2c5ab37);
   }

   @Override
   public ChunkAccess.PackedTicks getTicksForSerialization(long arg0_m0288ced938e18960) {
      return new ChunkAccess.PackedTicks(this.blockTicks.pack(arg0_m0288ced938e18960), this.fluidTicks.pack(arg0_m0288ced938e18960));
   }

   private boolean isInLevel() {
      return this.loaded || this.level.isClientSide();
   }

   @Nullable
   public BlockEntity getBlockEntity(BlockPos arg0_m3e9569c4a9eb35e2, LevelChunk.EntityCreationType arg1_m3e9569c4a9eb35e2) {
      BlockEntity local3_1_m3e9569c4a9eb35e2 = this.blockEntities.get(arg0_m3e9569c4a9eb35e2);
      if (local3_1_m3e9569c4a9eb35e2 == null) {
         CompoundTag local4_2_m3e9569c4a9eb35e2 = this.pendingBlockEntities.remove(arg0_m3e9569c4a9eb35e2);
         if (local4_2_m3e9569c4a9eb35e2 != null) {
            BlockEntity local5_3_m3e9569c4a9eb35e2 = this.promotePendingBlockEntity(arg0_m3e9569c4a9eb35e2, local4_2_m3e9569c4a9eb35e2);
            if (local5_3_m3e9569c4a9eb35e2 != null) {
               return local5_3_m3e9569c4a9eb35e2;
            }
         }
      }

      if (local3_1_m3e9569c4a9eb35e2 == null) {
         if (arg1_m3e9569c4a9eb35e2 == LevelChunk.EntityCreationType.IMMEDIATE) {
            local3_1_m3e9569c4a9eb35e2 = this.createBlockEntity(arg0_m3e9569c4a9eb35e2);
            if (local3_1_m3e9569c4a9eb35e2 != null) {
               this.addAndRegisterBlockEntity(local3_1_m3e9569c4a9eb35e2);
            }
         }
      } else if (local3_1_m3e9569c4a9eb35e2.isRemoved()) {
         this.blockEntities.remove(arg0_m3e9569c4a9eb35e2);
         return null;
      }

      return local3_1_m3e9569c4a9eb35e2;
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_md34afdb87971a3f5) {
      int local2_1_md34afdb87971a3f5 = arg0_md34afdb87971a3f5.getX();
      int local3_2_md34afdb87971a3f5 = arg0_md34afdb87971a3f5.getY();
      int local4_3_md34afdb87971a3f5 = arg0_md34afdb87971a3f5.getZ();
      if (this.level.isDebug()) {
         BlockState local5_4_md34afdb87971a3f5 = null;
         if (local3_2_md34afdb87971a3f5 == 60) {
            local5_4_md34afdb87971a3f5 = Blocks.BARRIER.defaultBlockState();
         }

         if (local3_2_md34afdb87971a3f5 == 70) {
            local5_4_md34afdb87971a3f5 = DebugLevelSource.getBlockStateFor(local2_1_md34afdb87971a3f5, local4_3_md34afdb87971a3f5);
         }

         return local5_4_md34afdb87971a3f5 == null ? Blocks.AIR.defaultBlockState() : local5_4_md34afdb87971a3f5;
      } else {
         try {
            int local5_10_md34afdb87971a3f5 = this.getSectionIndex(local3_2_md34afdb87971a3f5);
            if (local5_10_md34afdb87971a3f5 >= 0 && local5_10_md34afdb87971a3f5 < this.sections.length) {
               LevelChunkSection local6_11_md34afdb87971a3f5 = this.sections[local5_10_md34afdb87971a3f5];
               if (!local6_11_md34afdb87971a3f5.hasOnlyAir()) {
                  return local6_11_md34afdb87971a3f5.getBlockState(
                     local2_1_md34afdb87971a3f5 & 15, local3_2_md34afdb87971a3f5 & 15, local4_3_md34afdb87971a3f5 & 15
                  );
               }
            }

            return Blocks.AIR.defaultBlockState();
         } catch (Throwable local5_16_md34afdb87971a3f5) {
            CrashReport local6_17_md34afdb87971a3f5 = CrashReport.forThrowable(local5_16_md34afdb87971a3f5, "Getting block state");
            CrashReportCategory local7_18_md34afdb87971a3f5 = local6_17_md34afdb87971a3f5.addCategory("Block being got");
            local7_18_md34afdb87971a3f5.setDetail(
               "Location", () -> CrashReportCategory.formatLocation(this, local2_1_md34afdb87971a3f5, local3_2_md34afdb87971a3f5, local4_3_md34afdb87971a3f5)
            );
            throw new ReportedException(local6_17_md34afdb87971a3f5);
         }
      }
   }

   public void unpackTicks(long arg0_m50144a976376f8d0) {
      this.blockTicks.unpack(arg0_m50144a976376f8d0);
      this.fluidTicks.unpack(arg0_m50144a976376f8d0);
   }

   private void removeBlockEntityTicker(BlockPos arg0_mf6e5c9694f7d31fd) {
      LevelChunk.RebindableTickingBlockEntityWrapper local2_1_mf6e5c9694f7d31fd = this.tickersInLevel.remove(arg0_mf6e5c9694f7d31fd);
      if (local2_1_mf6e5c9694f7d31fd != null) {
         local2_1_mf6e5c9694f7d31fd.rebind(NULL_TICKER);
      }
   }

   public LevelChunk(
      Level arg0_m6636d01cbfda7cdb,
      ChunkPos arg1_m6636d01cbfda7cdb,
      UpgradeData arg2_m6636d01cbfda7cdb,
      LevelChunkTicks<Block> arg3_m6636d01cbfda7cdb,
      LevelChunkTicks<Fluid> arg4_m6636d01cbfda7cdb,
      long arg5_m6636d01cbfda7cdb,
      @Nullable LevelChunkSection[] arg6_m6636d01cbfda7cdb,
      @Nullable LevelChunk.PostLoadProcessor arg7_m6636d01cbfda7cdb,
      @Nullable BlendingData arg8_m6636d01cbfda7cdb
   ) {
      super(
         arg1_m6636d01cbfda7cdb,
         arg2_m6636d01cbfda7cdb,
         arg0_m6636d01cbfda7cdb,
         arg0_m6636d01cbfda7cdb.registryAccess().lookupOrThrow(Registries.BIOME),
         arg5_m6636d01cbfda7cdb,
         arg6_m6636d01cbfda7cdb,
         arg8_m6636d01cbfda7cdb
      );
      this.level = arg0_m6636d01cbfda7cdb;
      this.gameEventListenerRegistrySections = new Int2ObjectOpenHashMap<>();

      for (Heightmap.Types local14_2_m6636d01cbfda7cdb : Heightmap.Types.values()) {
         if (ChunkStatus.FULL.heightmapsAfter().contains(local14_2_m6636d01cbfda7cdb)) {
            this.heightmaps.put(local14_2_m6636d01cbfda7cdb, new Heightmap(this, local14_2_m6636d01cbfda7cdb));
         }
      }

      this.postLoad = arg7_m6636d01cbfda7cdb;
      this.blockTicks = arg3_m6636d01cbfda7cdb;
      this.fluidTicks = arg4_m6636d01cbfda7cdb;
   }

   @Deprecated
   @Override
   public void addEntity(Entity arg0_m0ed8e70e585b745d) {
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_mdc183094a49a10e8) {
      return this.getBlockEntity(arg0_mdc183094a49a10e8, LevelChunk.EntityCreationType.CHECK);
   }

   public void setUnsavedListener(LevelChunk.UnsavedListener arg0_m6a9d3c773f4724e6) {
      this.unsavedListener = arg0_m6a9d3c773f4724e6;
      if (this.isUnsaved()) {
         arg0_m6a9d3c773f4724e6.setUnsaved(this.chunkPos);
      }
   }

   public void setFullStatus(Supplier<FullChunkStatus> arg0_m3e1cfadb91877c6e) {
      this.fullStatus = arg0_m3e1cfadb91877c6e;
   }

   private <T extends BlockEntity> void removeGameEventListener(T arg0_mc52b1f876ed0f0a9, ServerLevel arg1_mc52b1f876ed0f0a9) {
      Block local3_1_mc52b1f876ed0f0a9 = arg0_mc52b1f876ed0f0a9.getBlockState().getBlock();
      if (local3_1_mc52b1f876ed0f0a9 instanceof EntityBlock) {
         GameEventListener local4_2_mc52b1f876ed0f0a9 = ((EntityBlock)local3_1_mc52b1f876ed0f0a9).getListener(arg1_mc52b1f876ed0f0a9, arg0_mc52b1f876ed0f0a9);
         if (local4_2_mc52b1f876ed0f0a9 != null) {
            int local5_3_mc52b1f876ed0f0a9 = SectionPos.blockToSectionCoord(arg0_mc52b1f876ed0f0a9.getBlockPos().getY());
            GameEventListenerRegistry local6_4_mc52b1f876ed0f0a9 = this.getListenerRegistry(local5_3_mc52b1f876ed0f0a9);
            local6_4_mc52b1f876ed0f0a9.unregister(local4_2_mc52b1f876ed0f0a9);
         }
      }
   }

   public void clearAllBlockEntities() {
      this.blockEntities.values().forEach(BlockEntity::setRemoved);
      this.blockEntities.clear();
      this.tickersInLevel.values().forEach(arg0_mb07c66e259002caa -> arg0_mb07c66e259002caa.rebind(NULL_TICKER));
      this.tickersInLevel.clear();
   }

   @Nullable
   @Override
   public BlockState setBlockState(BlockPos arg0_m0ba49343dd60bf8a, BlockState arg1_m0ba49343dd60bf8a, boolean arg2_m0ba49343dd60bf8a) {
      int local4_1_m0ba49343dd60bf8a = arg0_m0ba49343dd60bf8a.getY();
      LevelChunkSection local5_2_m0ba49343dd60bf8a = this.getSection(this.getSectionIndex(local4_1_m0ba49343dd60bf8a));
      boolean local6_3_m0ba49343dd60bf8a = local5_2_m0ba49343dd60bf8a.hasOnlyAir();
      if (local6_3_m0ba49343dd60bf8a && arg1_m0ba49343dd60bf8a.isAir()) {
         return null;
      }

      int local7_5_m0ba49343dd60bf8a = arg0_m0ba49343dd60bf8a.getX() & 15;
      int local8_6_m0ba49343dd60bf8a = local4_1_m0ba49343dd60bf8a & 15;
      int local9_7_m0ba49343dd60bf8a = arg0_m0ba49343dd60bf8a.getZ() & 15;
      BlockState local10_8_m0ba49343dd60bf8a = local5_2_m0ba49343dd60bf8a.setBlockState(
         local7_5_m0ba49343dd60bf8a, local8_6_m0ba49343dd60bf8a, local9_7_m0ba49343dd60bf8a, arg1_m0ba49343dd60bf8a
      );
      if (local10_8_m0ba49343dd60bf8a == arg1_m0ba49343dd60bf8a) {
         return null;
      }

      Block local11_10_m0ba49343dd60bf8a = arg1_m0ba49343dd60bf8a.getBlock();
      this.heightmaps
         .get(Heightmap.Types.MOTION_BLOCKING)
         .update(local7_5_m0ba49343dd60bf8a, local4_1_m0ba49343dd60bf8a, local9_7_m0ba49343dd60bf8a, arg1_m0ba49343dd60bf8a);
      this.heightmaps
         .get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES)
         .update(local7_5_m0ba49343dd60bf8a, local4_1_m0ba49343dd60bf8a, local9_7_m0ba49343dd60bf8a, arg1_m0ba49343dd60bf8a);
      this.heightmaps
         .get(Heightmap.Types.OCEAN_FLOOR)
         .update(local7_5_m0ba49343dd60bf8a, local4_1_m0ba49343dd60bf8a, local9_7_m0ba49343dd60bf8a, arg1_m0ba49343dd60bf8a);
      this.heightmaps
         .get(Heightmap.Types.WORLD_SURFACE)
         .update(local7_5_m0ba49343dd60bf8a, local4_1_m0ba49343dd60bf8a, local9_7_m0ba49343dd60bf8a, arg1_m0ba49343dd60bf8a);
      boolean local12_11_m0ba49343dd60bf8a = local5_2_m0ba49343dd60bf8a.hasOnlyAir();
      if (local6_3_m0ba49343dd60bf8a != local12_11_m0ba49343dd60bf8a) {
         this.level.getChunkSource().getLightEngine().updateSectionStatus(arg0_m0ba49343dd60bf8a, local12_11_m0ba49343dd60bf8a);
         this.level
            .getChunkSource()
            .onSectionEmptinessChanged(
               this.chunkPos.x, SectionPos.blockToSectionCoord(local4_1_m0ba49343dd60bf8a), this.chunkPos.z, local12_11_m0ba49343dd60bf8a
            );
      }

      if (LightEngine.hasDifferentLightProperties(local10_8_m0ba49343dd60bf8a, arg1_m0ba49343dd60bf8a)) {
         ProfilerFiller local13_13_m0ba49343dd60bf8a = Profiler.get();
         local13_13_m0ba49343dd60bf8a.push("updateSkyLightSources");
         this.skyLightSources.update(this, local7_5_m0ba49343dd60bf8a, local4_1_m0ba49343dd60bf8a, local9_7_m0ba49343dd60bf8a);
         local13_13_m0ba49343dd60bf8a.popPush("queueCheckLight");
         this.level.getChunkSource().getLightEngine().checkBlock(arg0_m0ba49343dd60bf8a);
         local13_13_m0ba49343dd60bf8a.pop();
      }

      boolean local13_15_m0ba49343dd60bf8a = local10_8_m0ba49343dd60bf8a.hasBlockEntity();
      if (!this.level.isClientSide) {
         local10_8_m0ba49343dd60bf8a.onRemove(this.level, arg0_m0ba49343dd60bf8a, arg1_m0ba49343dd60bf8a, arg2_m0ba49343dd60bf8a);
      } else if (!local10_8_m0ba49343dd60bf8a.is(local11_10_m0ba49343dd60bf8a) && local13_15_m0ba49343dd60bf8a) {
         this.removeBlockEntity(arg0_m0ba49343dd60bf8a);
      }

      if (!local5_2_m0ba49343dd60bf8a.getBlockState(local7_5_m0ba49343dd60bf8a, local8_6_m0ba49343dd60bf8a, local9_7_m0ba49343dd60bf8a)
         .is(local11_10_m0ba49343dd60bf8a)) {
         return null;
      }

      if (!this.level.isClientSide) {
         arg1_m0ba49343dd60bf8a.onPlace(this.level, arg0_m0ba49343dd60bf8a, local10_8_m0ba49343dd60bf8a, arg2_m0ba49343dd60bf8a);
      }

      if (arg1_m0ba49343dd60bf8a.hasBlockEntity()) {
         BlockEntity local14_20_m0ba49343dd60bf8a = this.getBlockEntity(arg0_m0ba49343dd60bf8a, LevelChunk.EntityCreationType.CHECK);
         if (local14_20_m0ba49343dd60bf8a != null && !local14_20_m0ba49343dd60bf8a.isValidBlockState(arg1_m0ba49343dd60bf8a)) {
            LOGGER.warn(
               "Found mismatched block entity @ {}: type = {}, state = {}",
               arg0_m0ba49343dd60bf8a,
               local14_20_m0ba49343dd60bf8a.getType().builtInRegistryHolder().key().location(),
               arg1_m0ba49343dd60bf8a
            );
            this.removeBlockEntity(arg0_m0ba49343dd60bf8a);
            local14_20_m0ba49343dd60bf8a = null;
         }

         if (local14_20_m0ba49343dd60bf8a == null) {
            local14_20_m0ba49343dd60bf8a = ((EntityBlock)local11_10_m0ba49343dd60bf8a).newBlockEntity(arg0_m0ba49343dd60bf8a, arg1_m0ba49343dd60bf8a);
            if (local14_20_m0ba49343dd60bf8a != null) {
               this.addAndRegisterBlockEntity(local14_20_m0ba49343dd60bf8a);
            }
         } else {
            local14_20_m0ba49343dd60bf8a.setBlockState(arg1_m0ba49343dd60bf8a);
            this.updateBlockEntityTicker(local14_20_m0ba49343dd60bf8a);
         }
      }

      this.markUnsaved();
      return local10_8_m0ba49343dd60bf8a;
   }

   private void removeGameEventListenerRegistry(int arg0_m6248b20549e9ac48) {
      this.gameEventListenerRegistrySections.remove(arg0_m6248b20549e9ac48);
   }

   public Level getLevel() {
      return this.level;
   }

   public void setLoaded(boolean arg0_m451dbd797efe6704) {
      this.loaded = arg0_m451dbd797efe6704;
   }

   public Map<BlockPos, BlockEntity> getBlockEntities() {
      return this.blockEntities;
   }

   public void addAndRegisterBlockEntity(BlockEntity arg0_m3ab8587cd23948db) {
      this.setBlockEntity(arg0_m3ab8587cd23948db);
      if (this.isInLevel()) {
         if (this.level instanceof ServerLevel local2_1_m3ab8587cd23948db) {
            this.addGameEventListener(arg0_m3ab8587cd23948db, local2_1_m3ab8587cd23948db);
         }

         this.updateBlockEntityTicker(arg0_m3ab8587cd23948db);
      }
   }

   public void unregisterTickContainerFromLevel(ServerLevel arg0_m542c7da72e05aa15) {
      arg0_m542c7da72e05aa15.getBlockTicks().removeContainer(this.chunkPos);
      arg0_m542c7da72e05aa15.getFluidTicks().removeContainer(this.chunkPos);
   }

   @Override
   public GameEventListenerRegistry getListenerRegistry(int arg0_mdb329adb23621d21) {
      return this.level instanceof ServerLevel local2_1_mdb329adb23621d21
         ? this.gameEventListenerRegistrySections
            .computeIfAbsent(
               arg0_mdb329adb23621d21,
               arg2_mffe2a0d3b3ba08bd -> new EuclideanGameEventListenerRegistry(
                  local2_1_mdb329adb23621d21, arg0_mdb329adb23621d21, this::removeGameEventListenerRegistry
               )
            )
         : super.getListenerRegistry(arg0_mdb329adb23621d21);
   }

   public void runPostLoad() {
      if (this.postLoad != null) {
         this.postLoad.run(this);
         this.postLoad = null;
      }
   }

   private <T extends BlockEntity> void updateBlockEntityTicker(T arg0_md1411a85c5cbf9bd) {
      BlockState local2_1_md1411a85c5cbf9bd = arg0_md1411a85c5cbf9bd.getBlockState();
      BlockEntityTicker<T> local3_2_md1411a85c5cbf9bd = local2_1_md1411a85c5cbf9bd.getTicker(this.level, (BlockEntityType<T>)arg0_md1411a85c5cbf9bd.getType());
      if (local3_2_md1411a85c5cbf9bd == null) {
         this.removeBlockEntityTicker(arg0_md1411a85c5cbf9bd.getBlockPos());
      } else {
         this.tickersInLevel
            .compute(
               arg0_md1411a85c5cbf9bd.getBlockPos(),
               (arg2_m560dd9fc4f010d5a, arg3_m560dd9fc4f010d5a) -> {
                  TickingBlockEntity local5_1_m560dd9fc4f010d5a = this.createTicker(arg0_md1411a85c5cbf9bd, local3_2_md1411a85c5cbf9bd);
                  if (arg3_m560dd9fc4f010d5a != null) {
                     arg3_m560dd9fc4f010d5a.rebind(local5_1_m560dd9fc4f010d5a);
                     return (LevelChunk.RebindableTickingBlockEntityWrapper)arg3_m560dd9fc4f010d5a;
                  } else if (this.isInLevel()) {
                     LevelChunk.RebindableTickingBlockEntityWrapper local6_3_m560dd9fc4f010d5a = new LevelChunk.RebindableTickingBlockEntityWrapper(
                        local5_1_m560dd9fc4f010d5a
                     );
                     this.level.addBlockEntityTicker(local6_3_m560dd9fc4f010d5a);
                     return local6_3_m560dd9fc4f010d5a;
                  } else {
                     return null;
                  }
               }
            );
      }
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m1510523efecf9798) {
      return this.getFluidState(arg0_m1510523efecf9798.getX(), arg0_m1510523efecf9798.getY(), arg0_m1510523efecf9798.getZ());
   }

   public void registerTickContainerInLevel(ServerLevel arg0_mfafc56039db837ac) {
      arg0_mfafc56039db837ac.getBlockTicks().addContainer(this.chunkPos, this.blockTicks);
      arg0_mfafc56039db837ac.getFluidTicks().addContainer(this.chunkPos, this.fluidTicks);
   }

   @Override
   public TickContainerAccess<Block> getBlockTicks() {
      return this.blockTicks;
   }

   public void registerAllBlockEntitiesAfterLevelLoad() {
      this.blockEntities.values().forEach(arg0_me0065d2cb84dd228 -> {
         if (this.level instanceof ServerLevel local2_2_me0065d2cb84dd228) {
            this.addGameEventListener(arg0_me0065d2cb84dd228, local2_2_me0065d2cb84dd228);
         }

         this.updateBlockEntityTicker(arg0_me0065d2cb84dd228);
      });
   }

   @Override
   public void removeBlockEntity(BlockPos arg0_mc2582da05cc6ebe9) {
      if (this.isInLevel()) {
         BlockEntity local2_1_mc2582da05cc6ebe9 = this.blockEntities.remove(arg0_mc2582da05cc6ebe9);
         if (local2_1_mc2582da05cc6ebe9 != null) {
            if (this.level instanceof ServerLevel local3_2_mc2582da05cc6ebe9) {
               this.removeGameEventListener(local2_1_mc2582da05cc6ebe9, local3_2_mc2582da05cc6ebe9);
            }

            local2_1_mc2582da05cc6ebe9.setRemoved();
         }
      }

      this.removeBlockEntityTicker(arg0_mc2582da05cc6ebe9);
   }

   public LevelChunk(Level arg0_m52b09c9e87495ff8, ChunkPos arg1_m52b09c9e87495ff8) {
      this(arg0_m52b09c9e87495ff8, arg1_m52b09c9e87495ff8, UpgradeData.EMPTY, new LevelChunkTicks<>(), new LevelChunkTicks<>(), 0L, null, null, null);
   }

   @Nullable
   private BlockEntity createBlockEntity(BlockPos arg0_ma3a74b9c8a92b208) {
      BlockState local2_1_ma3a74b9c8a92b208 = this.getBlockState(arg0_ma3a74b9c8a92b208);
      return !local2_1_ma3a74b9c8a92b208.hasBlockEntity()
         ? null
         : ((EntityBlock)local2_1_ma3a74b9c8a92b208.getBlock()).newBlockEntity(arg0_ma3a74b9c8a92b208, local2_1_ma3a74b9c8a92b208);
   }

   boolean isTicking(BlockPos arg0_mebd78ae3a62e1db8) {
      if (!this.level.getWorldBorder().isWithinBounds(arg0_mebd78ae3a62e1db8)) {
         return false;
      } else {
         return this.level instanceof ServerLevel local2_2_mebd78ae3a62e1db8
            ? this.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING)
               && local2_2_mebd78ae3a62e1db8.areEntitiesLoaded(ChunkPos.asLong(arg0_mebd78ae3a62e1db8))
            : true;
      }
   }

   public void replaceBiomes(FriendlyByteBuf arg0_mf6d47b7c81fa5ebb) {
      for (LevelChunkSection local5_2_mf6d47b7c81fa5ebb : this.sections) {
         local5_2_mf6d47b7c81fa5ebb.readBiomes(arg0_mf6d47b7c81fa5ebb);
      }
   }

   public FluidState getFluidState(int arg0_mc3b7edb747b73ffe, int arg1_mc3b7edb747b73ffe, int arg2_mc3b7edb747b73ffe) {
      try {
         int local4_1_mc3b7edb747b73ffe = this.getSectionIndex(arg1_mc3b7edb747b73ffe);
         if (local4_1_mc3b7edb747b73ffe >= 0 && local4_1_mc3b7edb747b73ffe < this.sections.length) {
            LevelChunkSection local5_2_mc3b7edb747b73ffe = this.sections[local4_1_mc3b7edb747b73ffe];
            if (!local5_2_mc3b7edb747b73ffe.hasOnlyAir()) {
               return local5_2_mc3b7edb747b73ffe.getFluidState(arg0_mc3b7edb747b73ffe & 15, arg1_mc3b7edb747b73ffe & 15, arg2_mc3b7edb747b73ffe & 15);
            }
         }

         return Fluids.EMPTY.defaultFluidState();
      } catch (Throwable local4_7_mc3b7edb747b73ffe) {
         CrashReport local5_8_mc3b7edb747b73ffe = CrashReport.forThrowable(local4_7_mc3b7edb747b73ffe, "Getting fluid state");
         CrashReportCategory local6_9_mc3b7edb747b73ffe = local5_8_mc3b7edb747b73ffe.addCategory("Block being got");
         local6_9_mc3b7edb747b73ffe.setDetail(
            "Location", () -> CrashReportCategory.formatLocation(this, arg0_mc3b7edb747b73ffe, arg1_mc3b7edb747b73ffe, arg2_mc3b7edb747b73ffe)
         );
         throw new ReportedException(local5_8_mc3b7edb747b73ffe);
      }
   }

   @Nullable
   @Override
   public CompoundTag getBlockEntityNbtForSaving(BlockPos arg0_m3eb0b5cbd908bfca, HolderLookup.Provider arg1_m3eb0b5cbd908bfca) {
      BlockEntity local3_1_m3eb0b5cbd908bfca = this.getBlockEntity(arg0_m3eb0b5cbd908bfca);
      if (local3_1_m3eb0b5cbd908bfca != null && !local3_1_m3eb0b5cbd908bfca.isRemoved()) {
         CompoundTag local4_2_m3eb0b5cbd908bfca = local3_1_m3eb0b5cbd908bfca.saveWithFullMetadata(this.level.registryAccess());
         local4_2_m3eb0b5cbd908bfca.putBoolean("keepPacked", false);
         return local4_2_m3eb0b5cbd908bfca;
      }

      CompoundTag local4_4_m3eb0b5cbd908bfca = this.pendingBlockEntities.get(arg0_m3eb0b5cbd908bfca);
      if (local4_4_m3eb0b5cbd908bfca != null) {
         local4_4_m3eb0b5cbd908bfca = local4_4_m3eb0b5cbd908bfca.copy();
         local4_4_m3eb0b5cbd908bfca.putBoolean("keepPacked", true);
      }

      return local4_4_m3eb0b5cbd908bfca;
   }

   public LevelChunk(ServerLevel arg0_me53e18cf30962301, ProtoChunk arg1_me53e18cf30962301, @Nullable LevelChunk.PostLoadProcessor arg2_me53e18cf30962301) {
      this(
         arg0_me53e18cf30962301,
         arg1_me53e18cf30962301.getPos(),
         arg1_me53e18cf30962301.getUpgradeData(),
         arg1_me53e18cf30962301.unpackBlockTicks(),
         arg1_me53e18cf30962301.unpackFluidTicks(),
         arg1_me53e18cf30962301.getInhabitedTime(),
         arg1_me53e18cf30962301.getSections(),
         arg2_me53e18cf30962301,
         arg1_me53e18cf30962301.getBlendingData()
      );
      if (!Collections.disjoint(arg1_me53e18cf30962301.pendingBlockEntities.keySet(), arg1_me53e18cf30962301.blockEntities.keySet())) {
         LOGGER.error("Chunk at {} contains duplicated block entities", arg1_me53e18cf30962301.getPos());
      }

      for (BlockEntity local5_3_me53e18cf30962301 : arg1_me53e18cf30962301.getBlockEntities().values()) {
         this.setBlockEntity(local5_3_me53e18cf30962301);
      }

      this.pendingBlockEntities.putAll(arg1_me53e18cf30962301.getBlockEntityNbts());

      for (int local4_6_me53e18cf30962301 = 0; local4_6_me53e18cf30962301 < arg1_me53e18cf30962301.getPostProcessing().length; local4_6_me53e18cf30962301++) {
         this.postProcessing[local4_6_me53e18cf30962301] = arg1_me53e18cf30962301.getPostProcessing()[local4_6_me53e18cf30962301];
      }

      this.setAllStarts(arg1_me53e18cf30962301.getAllStarts());
      this.setAllReferences(arg1_me53e18cf30962301.getAllReferences());

      for (Entry<Heightmap.Types, Heightmap> local5_9_me53e18cf30962301 : arg1_me53e18cf30962301.getHeightmaps()) {
         if (ChunkStatus.FULL.heightmapsAfter().contains(local5_9_me53e18cf30962301.getKey())) {
            this.setHeightmap(local5_9_me53e18cf30962301.getKey(), local5_9_me53e18cf30962301.getValue().getRawData());
         }
      }

      this.skyLightSources = arg1_me53e18cf30962301.skyLightSources;
      this.setLightCorrect(arg1_me53e18cf30962301.isLightCorrect());
      this.markUnsaved();
   }

   class BoundTickingBlockEntity<T extends BlockEntity> implements TickingBlockEntity {
      private final T blockEntity;
      private final BlockEntityTicker<T> ticker;
      private boolean loggedInvalidBlockState;

      @Override
      public void tick() {
         if (!this.blockEntity.isRemoved() && this.blockEntity.hasLevel()) {
            BlockPos var1 = this.blockEntity.getBlockPos();
            if (LevelChunk.this.isTicking(var1)) {
               try {
                  ProfilerFiller var2 = Profiler.get();
                  var2.push(this::getType);
                  BlockState var6 = LevelChunk.this.getBlockState(var1);
                  if (this.blockEntity.getType().isValid(var6)) {
                     this.ticker.tick(LevelChunk.this.level, this.blockEntity.getBlockPos(), var6, this.blockEntity);
                     this.loggedInvalidBlockState = false;
                  } else if (!this.loggedInvalidBlockState) {
                     this.loggedInvalidBlockState = true;
                     LevelChunk.LOGGER
                        .warn("Block entity {} @ {} state {} invalid for ticking:", LogUtils.defer(this::getType), LogUtils.defer(this::getPos), var6);
                  }

                  var2.pop();
               } catch (Throwable var5) {
                  CrashReport var3 = CrashReport.forThrowable(var5, "Ticking block entity");
                  CrashReportCategory var4 = var3.addCategory("Block entity being ticked");
                  this.blockEntity.fillCrashReportCategory(var4);
                  throw new ReportedException(var3);
               }
            }
         }
      }

      @Override
      public String toString() {
         return "Level ticker for " + this.getType() + "@" + this.getPos();
      }

      @Override
      public String getType() {
         return BlockEntityType.getKey(this.blockEntity.getType()).toString();
      }

      @Override
      public boolean isRemoved() {
         return this.blockEntity.isRemoved();
      }

      @Override
      public BlockPos getPos() {
         return this.blockEntity.getBlockPos();
      }

      BoundTickingBlockEntity(T var2, BlockEntityTicker<T> var3) {
         this.blockEntity = (T)var2;
         this.ticker = var3;
      }
   }

   public enum EntityCreationType {
      IMMEDIATE,
      QUEUED,
      CHECK;
   }

   @FunctionalInterface
   public interface PostLoadProcessor {
      void run(LevelChunk var1);
   }

   static class RebindableTickingBlockEntityWrapper implements TickingBlockEntity {
      private TickingBlockEntity ticker;

      @Override
      public boolean isRemoved() {
         return this.ticker.isRemoved();
      }

      @Override
      public void tick() {
         this.ticker.tick();
      }

      void rebind(TickingBlockEntity var1) {
         this.ticker = var1;
      }

      @Override
      public String getType() {
         return this.ticker.getType();
      }

      @Override
      public String toString() {
         return this.ticker + " <wrapped>";
      }

      @Override
      public BlockPos getPos() {
         return this.ticker.getPos();
      }

      RebindableTickingBlockEntityWrapper(TickingBlockEntity var1) {
         this.ticker = var1;
      }
   }

   @FunctionalInterface
   public interface UnsavedListener {
      void setUnsaved(ChunkPos var1);
   }
}
