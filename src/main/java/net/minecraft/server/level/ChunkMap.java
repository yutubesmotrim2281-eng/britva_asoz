package net.minecraft.server.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.Mth;
import net.minecraft.util.StaticCache2D;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;
import net.minecraft.nbt.NbtException;

public class ChunkMap extends ChunkStorage implements GeneratingChunkMap, ChunkHolder.PlayerProvider {
   private static final ChunkResult<List<ChunkAccess>> UNLOADED_CHUNK_LIST_RESULT = ChunkResult.error("Unloaded chunks found in range");
   private static final CompletableFuture<ChunkResult<List<ChunkAccess>>> UNLOADED_CHUNK_LIST_FUTURE = CompletableFuture.completedFuture(
      UNLOADED_CHUNK_LIST_RESULT
   );
   private static final byte CHUNK_TYPE_REPLACEABLE = -1;
   private static final byte CHUNK_TYPE_UNKNOWN = 0;
   private static final byte CHUNK_TYPE_FULL = 1;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int CHUNK_SAVED_PER_TICK = 200;
   private static final int CHUNK_SAVED_EAGERLY_PER_TICK = 20;
   private static final int EAGER_CHUNK_SAVE_COOLDOWN_IN_MILLIS = 10000;
   private static final int MAX_ACTIVE_CHUNK_WRITES = 128;
   public static final int MIN_VIEW_DISTANCE = 2;
   public static final int MAX_VIEW_DISTANCE = 32;
   public static final int FORCED_TICKET_LEVEL = ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
   private final Long2ObjectLinkedOpenHashMap<ChunkHolder> updatingChunkMap = new Long2ObjectLinkedOpenHashMap<>();
   private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> visibleChunkMap = this.updatingChunkMap.clone();
   private final Long2ObjectLinkedOpenHashMap<ChunkHolder> pendingUnloads = new Long2ObjectLinkedOpenHashMap<>();
   private final List<ChunkGenerationTask> pendingGenerationTasks = new ArrayList<>();
   final ServerLevel level;
   private final ThreadedLevelLightEngine lightEngine;
   private final BlockableEventLoop<Runnable> mainThreadExecutor;
   private final RandomState randomState;
   private final ChunkGeneratorStructureState chunkGeneratorState;
   private final Supplier<DimensionDataStorage> overworldDataStorage;
   private final PoiManager poiManager;
   final LongSet toDrop = new LongOpenHashSet();
   private boolean modified;
   private final ChunkTaskDispatcher worldgenTaskDispatcher;
   private final ChunkTaskDispatcher lightTaskDispatcher;
   private final ChunkProgressListener progressListener;
   private final ChunkStatusUpdateListener chunkStatusListener;
   private final ChunkMap.DistanceManager distanceManager;
   private final AtomicInteger tickingGenerated = new AtomicInteger();
   private final String storageName;
   private final PlayerMap playerMap = new PlayerMap();
   private final Int2ObjectMap<ChunkMap.TrackedEntity> entityMap = new Int2ObjectOpenHashMap<>();
   private final Long2ByteMap chunkTypeCache = new Long2ByteOpenHashMap();
   private final Long2LongMap nextChunkSaveTime = new Long2LongOpenHashMap();
   private final LongSet chunksToEagerlySave = new LongLinkedOpenHashSet();
   private final Queue<Runnable> unloadQueue = Queues.newConcurrentLinkedQueue();
   private final AtomicInteger activeChunkWrites = new AtomicInteger();
   private int serverViewDistance;
   private final WorldGenContext worldGenContext;

   private boolean skipPlayer(ServerPlayer arg0_md29c2bd0a862ddbc) {
      return arg0_md29c2bd0a862ddbc.isSpectator() && !this.level.getGameRules().getBoolean(GameRules.RULE_SPECTATORSGENERATECHUNKS);
   }

   public net.minecraft.server.level.DistanceManager getDistanceManager() {
      return this.distanceManager;
   }

   public List<ServerPlayer> getPlayersCloseForSpawning(ChunkPos arg0_m256c58f5de832230) {
      long local2_1_m256c58f5de832230 = arg0_m256c58f5de832230.toLong();
      if (!this.distanceManager.hasPlayersNearby(local2_1_m256c58f5de832230)) {
         return List.of();
      }

      Builder<ServerPlayer> local4_3_m256c58f5de832230 = ImmutableList.builder();

      for (ServerPlayer local6_5_m256c58f5de832230 : this.playerMap.getAllPlayers()) {
         if (this.playerIsCloseEnoughForSpawning(local6_5_m256c58f5de832230, arg0_m256c58f5de832230)) {
            local4_3_m256c58f5de832230.add(local6_5_m256c58f5de832230);
         }
      }

      return local4_3_m256c58f5de832230.build();
   }

   private static double euclideanDistanceSquared(ChunkPos arg0_mf05c1365e5b3de52, Entity arg1_mf05c1365e5b3de52) {
      double local2_1_mf05c1365e5b3de52 = SectionPos.sectionToBlockCoord(arg0_mf05c1365e5b3de52.x, 8);
      double local4_2_mf05c1365e5b3de52 = SectionPos.sectionToBlockCoord(arg0_mf05c1365e5b3de52.z, 8);
      double local6_3_mf05c1365e5b3de52 = local2_1_mf05c1365e5b3de52 - arg1_mf05c1365e5b3de52.getX();
      double local8_4_mf05c1365e5b3de52 = local4_2_mf05c1365e5b3de52 - arg1_mf05c1365e5b3de52.getZ();
      return local6_3_mf05c1365e5b3de52 * local6_3_mf05c1365e5b3de52 + local8_4_mf05c1365e5b3de52 * local8_4_mf05c1365e5b3de52;
   }

   @Override
   public CompletableFuture<ChunkAccess> applyStep(
      GenerationChunkHolder arg0_m537f46cce97b0f0f, ChunkStep arg1_m537f46cce97b0f0f, StaticCache2D<GenerationChunkHolder> arg2_m537f46cce97b0f0f
   ) {
      ChunkPos local4_1_m537f46cce97b0f0f = arg0_m537f46cce97b0f0f.getPos();
      if (arg1_m537f46cce97b0f0f.targetStatus() == ChunkStatus.EMPTY) {
         return this.scheduleChunkLoad(local4_1_m537f46cce97b0f0f);
      }

      try {
         GenerationChunkHolder local5_3_m537f46cce97b0f0f = arg2_m537f46cce97b0f0f.get(local4_1_m537f46cce97b0f0f.x, local4_1_m537f46cce97b0f0f.z);
         ChunkAccess local6_4_m537f46cce97b0f0f = local5_3_m537f46cce97b0f0f.getChunkIfPresentUnchecked(arg1_m537f46cce97b0f0f.targetStatus().getParent());
         if (local6_4_m537f46cce97b0f0f == null) {
            throw new IllegalStateException("Parent chunk missing");
         }

         CompletableFuture<ChunkAccess> local7_6_m537f46cce97b0f0f = arg1_m537f46cce97b0f0f.apply(
            this.worldGenContext, arg2_m537f46cce97b0f0f, local6_4_m537f46cce97b0f0f
         );
         this.progressListener.onStatusChange(local4_1_m537f46cce97b0f0f, arg1_m537f46cce97b0f0f.targetStatus());
         return local7_6_m537f46cce97b0f0f;
      } catch (Exception local5_9_m537f46cce97b0f0f) {
         local5_9_m537f46cce97b0f0f.getStackTrace();
         CrashReport local6_10_m537f46cce97b0f0f = CrashReport.forThrowable(local5_9_m537f46cce97b0f0f, "Exception generating new chunk");
         CrashReportCategory local7_11_m537f46cce97b0f0f = local6_10_m537f46cce97b0f0f.addCategory("Chunk to be generated");
         local7_11_m537f46cce97b0f0f.setDetail("Status being generated", () -> arg1_m537f46cce97b0f0f.targetStatus().getName());
         local7_11_m537f46cce97b0f0f.setDetail("Location", String.format(Locale.ROOT, "%d,%d", local4_1_m537f46cce97b0f0f.x, local4_1_m537f46cce97b0f0f.z));
         local7_11_m537f46cce97b0f0f.setDetail("Position hash", ChunkPos.asLong(local4_1_m537f46cce97b0f0f.x, local4_1_m537f46cce97b0f0f.z));
         local7_11_m537f46cce97b0f0f.setDetail("Generator", this.generator());
         this.mainThreadExecutor.execute(() -> {
            throw new ReportedException(local6_10_m537f46cce97b0f0f);
         });
         throw new ReportedException(local6_10_m537f46cce97b0f0f);
      }
   }

   public void move(ServerPlayer arg0_m51eb1a33eb0be89d) {
      for (ChunkMap.TrackedEntity local3_2_m51eb1a33eb0be89d : this.entityMap.values()) {
         if (local3_2_m51eb1a33eb0be89d.entity == arg0_m51eb1a33eb0be89d) {
            local3_2_m51eb1a33eb0be89d.updatePlayers(this.level.players());
         } else {
            local3_2_m51eb1a33eb0be89d.updatePlayer(arg0_m51eb1a33eb0be89d);
         }
      }

      SectionPos local2_6_m51eb1a33eb0be89d = arg0_m51eb1a33eb0be89d.getLastSectionPos();
      SectionPos local3_7_m51eb1a33eb0be89d = SectionPos.of(arg0_m51eb1a33eb0be89d);
      boolean local4_8_m51eb1a33eb0be89d = this.playerMap.ignored(arg0_m51eb1a33eb0be89d);
      boolean local5_9_m51eb1a33eb0be89d = this.skipPlayer(arg0_m51eb1a33eb0be89d);
      boolean local6_12_m51eb1a33eb0be89d = local2_6_m51eb1a33eb0be89d.asLong() != local3_7_m51eb1a33eb0be89d.asLong();
      if (local6_12_m51eb1a33eb0be89d || local4_8_m51eb1a33eb0be89d != local5_9_m51eb1a33eb0be89d) {
         this.updatePlayerPos(arg0_m51eb1a33eb0be89d);
         if (!local4_8_m51eb1a33eb0be89d) {
            this.distanceManager.removePlayer(local2_6_m51eb1a33eb0be89d, arg0_m51eb1a33eb0be89d);
         }

         if (!local5_9_m51eb1a33eb0be89d) {
            this.distanceManager.addPlayer(local3_7_m51eb1a33eb0be89d, arg0_m51eb1a33eb0be89d);
         }

         if (!local4_8_m51eb1a33eb0be89d && local5_9_m51eb1a33eb0be89d) {
            this.playerMap.ignorePlayer(arg0_m51eb1a33eb0be89d);
         }

         if (local4_8_m51eb1a33eb0be89d && !local5_9_m51eb1a33eb0be89d) {
            this.playerMap.unIgnorePlayer(arg0_m51eb1a33eb0be89d);
         }

         this.updateChunkTracking(arg0_m51eb1a33eb0be89d);
      }
   }

   void updatePlayerStatus(ServerPlayer arg0_m7c1b9e52407770a5, boolean arg1_m7c1b9e52407770a5) {
      boolean local3_1_m7c1b9e52407770a5 = this.skipPlayer(arg0_m7c1b9e52407770a5);
      boolean local4_2_m7c1b9e52407770a5 = this.playerMap.ignoredOrUnknown(arg0_m7c1b9e52407770a5);
      if (arg1_m7c1b9e52407770a5) {
         this.playerMap.addPlayer(arg0_m7c1b9e52407770a5, local3_1_m7c1b9e52407770a5);
         this.updatePlayerPos(arg0_m7c1b9e52407770a5);
         if (!local3_1_m7c1b9e52407770a5) {
            this.distanceManager.addPlayer(SectionPos.of(arg0_m7c1b9e52407770a5), arg0_m7c1b9e52407770a5);
         }

         arg0_m7c1b9e52407770a5.setChunkTrackingView(ChunkTrackingView.EMPTY);
         this.updateChunkTracking(arg0_m7c1b9e52407770a5);
      } else {
         SectionPos local5_5_m7c1b9e52407770a5 = arg0_m7c1b9e52407770a5.getLastSectionPos();
         this.playerMap.removePlayer(arg0_m7c1b9e52407770a5);
         if (!local4_2_m7c1b9e52407770a5) {
            this.distanceManager.removePlayer(local5_5_m7c1b9e52407770a5, arg0_m7c1b9e52407770a5);
         }

         this.applyChunkTrackingView(arg0_m7c1b9e52407770a5, ChunkTrackingView.EMPTY);
      }
   }

   @Nullable
   protected ChunkHolder getVisibleChunkIfPresent(long arg0_m83bb0415da73e679) {
      return this.visibleChunkMap.get(arg0_m83bb0415da73e679);
   }

   boolean anyPlayerCloseEnoughForSpawning(ChunkPos arg0_m79f78b6501369444) {
      return !this.distanceManager.hasPlayersNearby(arg0_m79f78b6501369444.toLong())
         ? false
         : this.anyPlayerCloseEnoughForSpawningInternal(arg0_m79f78b6501369444);
   }

   public CompletableFuture<ChunkResult<LevelChunk>> prepareTickingChunk(ChunkHolder arg0_m5ef8fa807a11afba) {
      CompletableFuture<ChunkResult<List<ChunkAccess>>> local2_1_m5ef8fa807a11afba = this.getChunkRangeFuture(
         arg0_m5ef8fa807a11afba, 1, arg0_mcd31ce8e5ab61354 -> ChunkStatus.FULL
      );
      CompletableFuture<ChunkResult<LevelChunk>> local3_2_m5ef8fa807a11afba = local2_1_m5ef8fa807a11afba.thenApplyAsync(
         arg1_mf977a6deebf9cc5d -> arg1_mf977a6deebf9cc5d.map(
            arg1_m5a5f71a14ef09d41 -> {
               LevelChunk local3_1_m5a5f71a14ef09d41 = (LevelChunk)arg1_m5a5f71a14ef09d41.get(arg1_m5a5f71a14ef09d41.size() / 2);
               local3_1_m5a5f71a14ef09d41.postProcessGeneration(this.level);
               this.level.startTickingChunk(local3_1_m5a5f71a14ef09d41);
               CompletableFuture<?> local4_2_m5a5f71a14ef09d41 = arg0_m5ef8fa807a11afba.getSendSyncFuture();
               if (local4_2_m5a5f71a14ef09d41.isDone()) {
                  this.onChunkReadyToSend(arg0_m5ef8fa807a11afba, local3_1_m5a5f71a14ef09d41);
               } else {
                  local4_2_m5a5f71a14ef09d41.thenAcceptAsync(
                     arg2_m9ffdd9a44fb8dd5b -> this.onChunkReadyToSend(arg0_m5ef8fa807a11afba, local3_1_m5a5f71a14ef09d41), this.mainThreadExecutor
                  );
               }

               return local3_1_m5a5f71a14ef09d41;
            }
         ),
         this.mainThreadExecutor
      );
      local3_2_m5ef8fa807a11afba.handle((arg0_mea2fb79f4cf8ab56, arg1_mea2fb79f4cf8ab56) -> {
         this.tickingGenerated.getAndIncrement();
         return null;
      });
      return local3_2_m5ef8fa807a11afba;
   }

   @Nullable
   public LevelChunk getChunkToSend(long arg0_m203c24fd9fdadbd6) {
      ChunkHolder local3_1_m203c24fd9fdadbd6 = this.getVisibleChunkIfPresent(arg0_m203c24fd9fdadbd6);
      return local3_1_m203c24fd9fdadbd6 == null ? null : local3_1_m203c24fd9fdadbd6.getChunkToSend();
   }

   private boolean saveChunkIfNeeded(ChunkHolder arg0_me5fac5a4a02d077a, long arg1_me5fac5a4a02d077a) {
      if (arg0_me5fac5a4a02d077a.wasAccessibleSinceLastSave() && arg0_me5fac5a4a02d077a.isReadyForSaving()) {
         ChunkAccess local4_1_me5fac5a4a02d077a = arg0_me5fac5a4a02d077a.getLatestChunk();
         if (!(local4_1_me5fac5a4a02d077a instanceof ImposterProtoChunk) && !(local4_1_me5fac5a4a02d077a instanceof LevelChunk)) {
            return false;
         }

         if (!local4_1_me5fac5a4a02d077a.isUnsaved()) {
            return false;
         }

         long local5_4_me5fac5a4a02d077a = local4_1_me5fac5a4a02d077a.getPos().toLong();
         long local7_5_me5fac5a4a02d077a = this.nextChunkSaveTime.getOrDefault(local5_4_me5fac5a4a02d077a, -1L);
         if (arg1_me5fac5a4a02d077a < local7_5_me5fac5a4a02d077a) {
            return false;
         }

         boolean local9_7_me5fac5a4a02d077a = this.save(local4_1_me5fac5a4a02d077a);
         arg0_me5fac5a4a02d077a.refreshAccessibility();
         if (local9_7_me5fac5a4a02d077a) {
            this.nextChunkSaveTime.put(local5_4_me5fac5a4a02d077a, arg1_me5fac5a4a02d077a + 10000L);
         }

         return local9_7_me5fac5a4a02d077a;
      } else {
         return false;
      }
   }

   public CompletableFuture<ChunkResult<LevelChunk>> prepareEntityTickingChunk(ChunkHolder arg0_m6d7b1dce33fcf415) {
      return this.getChunkRangeFuture(arg0_m6d7b1dce33fcf415, 2, arg0_m839344c20016720e -> ChunkStatus.FULL)
         .thenApply(
            arg0_m9c631dfb20f0f9a5 -> arg0_m9c631dfb20f0f9a5.map(
               arg0_m0a06d5c490392bbf -> (LevelChunk)arg0_m0a06d5c490392bbf.get(arg0_m0a06d5c490392bbf.size() / 2)
            )
         );
   }

   boolean isChunkTracked(ServerPlayer arg0_mdcc08052b386f73c, int arg1_mdcc08052b386f73c, int arg2_mdcc08052b386f73c) {
      return arg0_mdcc08052b386f73c.getChunkTrackingView().contains(arg1_mdcc08052b386f73c, arg2_mdcc08052b386f73c)
         && !arg0_mdcc08052b386f73c.connection.chunkSender.isPending(ChunkPos.asLong(arg1_mdcc08052b386f73c, arg2_mdcc08052b386f73c));
   }

   protected void setServerViewDistance(int arg0_ma61ae4b820a0d724) {
      int local2_1_ma61ae4b820a0d724 = Mth.clamp(arg0_ma61ae4b820a0d724, 2, 32);
      if (local2_1_ma61ae4b820a0d724 != this.serverViewDistance) {
         this.serverViewDistance = local2_1_ma61ae4b820a0d724;
         this.distanceManager.updatePlayerTickets(this.serverViewDistance);

         for (ServerPlayer local4_3_ma61ae4b820a0d724 : this.playerMap.getAllPlayers()) {
            this.updateChunkTracking(local4_3_ma61ae4b820a0d724);
         }
      }
   }

   private void setChunkUnsaved(ChunkPos arg0_m7dc254243562d3e8) {
      this.chunksToEagerlySave.add(arg0_m7dc254243562d3e8.toLong());
   }

   private void onChunkReadyToSend(ChunkHolder arg0_m4269ee6dfe0ba49e, LevelChunk arg1_m4269ee6dfe0ba49e) {
      ChunkPos local3_1_m4269ee6dfe0ba49e = arg1_m4269ee6dfe0ba49e.getPos();

      for (ServerPlayer local5_3_m4269ee6dfe0ba49e : this.playerMap.getAllPlayers()) {
         if (local5_3_m4269ee6dfe0ba49e.getChunkTrackingView().contains(local3_1_m4269ee6dfe0ba49e)) {
            markChunkPendingToSend(local5_3_m4269ee6dfe0ba49e, arg1_m4269ee6dfe0ba49e);
         }
      }

      this.level.getChunkSource().onChunkReadyToSend(arg0_m4269ee6dfe0ba49e);
   }

   @Override
   public void close() throws IOException {
      try {
         this.worldgenTaskDispatcher.close();
         this.lightTaskDispatcher.close();
         this.poiManager.close();
      } finally {
         super.close();
      }
   }

   private void saveChunksEagerly(BooleanSupplier arg0_m9b89c9c2f8bc3bff) {
      long local2_1_m9b89c9c2f8bc3bff = Util.getMillis();
      int local4_2_m9b89c9c2f8bc3bff = 0;
      LongIterator local5_3_m9b89c9c2f8bc3bff = this.chunksToEagerlySave.iterator();

      while (
         local4_2_m9b89c9c2f8bc3bff < 20 && this.activeChunkWrites.get() < 128 && arg0_m9b89c9c2f8bc3bff.getAsBoolean() && local5_3_m9b89c9c2f8bc3bff.hasNext()
      ) {
         long local6_4_m9b89c9c2f8bc3bff = local5_3_m9b89c9c2f8bc3bff.nextLong();
         ChunkHolder local8_5_m9b89c9c2f8bc3bff = this.visibleChunkMap.get(local6_4_m9b89c9c2f8bc3bff);
         ChunkAccess local9_8_m9b89c9c2f8bc3bff = local8_5_m9b89c9c2f8bc3bff != null ? local8_5_m9b89c9c2f8bc3bff.getLatestChunk() : null;
         if (local9_8_m9b89c9c2f8bc3bff == null || !local9_8_m9b89c9c2f8bc3bff.isUnsaved()) {
            local5_3_m9b89c9c2f8bc3bff.remove();
         } else if (this.saveChunkIfNeeded(local8_5_m9b89c9c2f8bc3bff, local2_1_m9b89c9c2f8bc3bff)) {
            local4_2_m9b89c9c2f8bc3bff++;
            local5_3_m9b89c9c2f8bc3bff.remove();
         }
      }
   }

   private boolean isExistingChunkFull(ChunkPos arg0_mc9e6b9dc2bf4c392) {
      byte local2_1_mc9e6b9dc2bf4c392 = this.chunkTypeCache.get(arg0_mc9e6b9dc2bf4c392.toLong());
      if (local2_1_mc9e6b9dc2bf4c392 != 0) {
         return local2_1_mc9e6b9dc2bf4c392 == 1;
      }

      CompoundTag local3_5_mc9e6b9dc2bf4c392;
      try {
         local3_5_mc9e6b9dc2bf4c392 = this.readChunk(arg0_mc9e6b9dc2bf4c392).join().orElse(null);
         if (local3_5_mc9e6b9dc2bf4c392 == null) {
            this.markPositionReplaceable(arg0_mc9e6b9dc2bf4c392);
            return false;
         }
      } catch (Exception local4_9_mc9e6b9dc2bf4c392) {
         LOGGER.error("Failed to read chunk {}", arg0_mc9e6b9dc2bf4c392, local4_9_mc9e6b9dc2bf4c392);
         this.markPositionReplaceable(arg0_mc9e6b9dc2bf4c392);
         return false;
      }

      ChunkType local4_11_mc9e6b9dc2bf4c392 = SerializableChunkData.getChunkTypeFromTag(local3_5_mc9e6b9dc2bf4c392);
      return this.markPosition(arg0_mc9e6b9dc2bf4c392, local4_11_mc9e6b9dc2bf4c392) == 1;
   }

   private CompoundTag upgradeChunkTag(CompoundTag arg0_m0bb0e9e74683e27e) {
      return this.upgradeChunkTag(this.level.dimension(), this.overworldDataStorage, arg0_m0bb0e9e74683e27e, this.generator().getTypeNameForDataFixer());
   }

   protected IntSupplier getChunkQueueLevel(long arg0_m2dc6f512d1931405) {
      return () -> {
         ChunkHolder local3_1_m156bf55ac7921665 = this.getVisibleChunkIfPresent(arg0_m2dc6f512d1931405);
         return local3_1_m156bf55ac7921665 == null
            ? ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1
            : Math.min(local3_1_m156bf55ac7921665.getQueueLevel(), ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1);
      };
   }

   void dumpChunks(Writer arg0_md2886271e40da119) throws IOException {
      CsvOutput local2_1_md2886271e40da119 = CsvOutput.builder()
         .addColumn("x")
         .addColumn("z")
         .addColumn("level")
         .addColumn("in_memory")
         .addColumn("status")
         .addColumn("full_status")
         .addColumn("accessible_ready")
         .addColumn("ticking_ready")
         .addColumn("entity_ticking_ready")
         .addColumn("ticket")
         .addColumn("spawning")
         .addColumn("block_entity_count")
         .addColumn("ticking_ticket")
         .addColumn("ticking_level")
         .addColumn("block_ticks")
         .addColumn("fluid_ticks")
         .build(arg0_md2886271e40da119);
      TickingTracker local3_2_md2886271e40da119 = this.distanceManager.tickingTracker();

      for (Entry<ChunkHolder> local5_4_md2886271e40da119 : this.visibleChunkMap.long2ObjectEntrySet()) {
         long local6_5_md2886271e40da119 = local5_4_md2886271e40da119.getLongKey();
         ChunkPos local8_6_md2886271e40da119 = new ChunkPos(local6_5_md2886271e40da119);
         ChunkHolder local9_7_md2886271e40da119 = local5_4_md2886271e40da119.getValue();
         Optional<ChunkAccess> local10_8_md2886271e40da119 = Optional.ofNullable(local9_7_md2886271e40da119.getLatestChunk());
         Optional<LevelChunk> local11_9_md2886271e40da119 = local10_8_md2886271e40da119.flatMap(
            arg0_m02c536a5c264c5e3 -> arg0_m02c536a5c264c5e3 instanceof LevelChunk ? Optional.of((LevelChunk)arg0_m02c536a5c264c5e3) : Optional.empty()
         );
         local2_1_md2886271e40da119.writeRow(
            local8_6_md2886271e40da119.x,
            local8_6_md2886271e40da119.z,
            local9_7_md2886271e40da119.getTicketLevel(),
            local10_8_md2886271e40da119.isPresent(),
            local10_8_md2886271e40da119.map(ChunkAccess::getPersistedStatus).orElse(null),
            local11_9_md2886271e40da119.map(LevelChunk::getFullStatus).orElse(null),
            printFuture(local9_7_md2886271e40da119.getFullChunkFuture()),
            printFuture(local9_7_md2886271e40da119.getTickingChunkFuture()),
            printFuture(local9_7_md2886271e40da119.getEntityTickingChunkFuture()),
            this.distanceManager.getTicketDebugString(local6_5_md2886271e40da119),
            this.anyPlayerCloseEnoughForSpawning(local8_6_md2886271e40da119),
            local11_9_md2886271e40da119.<Integer>map(arg0_m3c4df469037361bf -> arg0_m3c4df469037361bf.getBlockEntities().size()).orElse(0),
            local3_2_md2886271e40da119.getTicketDebugString(local6_5_md2886271e40da119),
            local3_2_md2886271e40da119.getLevel(local6_5_md2886271e40da119),
            local11_9_md2886271e40da119.<Integer>map(arg0_m410987cce7b560b4 -> arg0_m410987cce7b560b4.getBlockTicks().count()).orElse(0),
            local11_9_md2886271e40da119.<Integer>map(arg0_m66faacc06adf444a -> arg0_m66faacc06adf444a.getFluidTicks().count()).orElse(0)
         );
      }
   }

   public int size() {
      return this.visibleChunkMap.size();
   }

   private boolean save(ChunkAccess arg0_m212ce81de8399b74) {
      this.poiManager.flush(arg0_m212ce81de8399b74.getPos());
      if (!arg0_m212ce81de8399b74.tryMarkSaved()) {
         return false;
      }

      ChunkPos local2_2_m212ce81de8399b74 = arg0_m212ce81de8399b74.getPos();

      try {
         ChunkStatus local3_3_m212ce81de8399b74 = arg0_m212ce81de8399b74.getPersistedStatus();
         if (local3_3_m212ce81de8399b74.getChunkType() != ChunkType.LEVELCHUNK) {
            if (this.isExistingChunkFull(local2_2_m212ce81de8399b74)) {
               return false;
            }

            if (local3_3_m212ce81de8399b74 == ChunkStatus.EMPTY && arg0_m212ce81de8399b74.getAllStarts().values().stream().noneMatch(StructureStart::isValid)) {
               return false;
            }
         }

         Profiler.get().incrementCounter("chunkSave");
         this.activeChunkWrites.incrementAndGet();
         SerializableChunkData local4_8_m212ce81de8399b74 = SerializableChunkData.copyOf(this.level, arg0_m212ce81de8399b74);
         CompletableFuture<CompoundTag> local5_9_m212ce81de8399b74 = CompletableFuture.supplyAsync(local4_8_m212ce81de8399b74::write, Util.backgroundExecutor());
         this.write(local2_2_m212ce81de8399b74, local5_9_m212ce81de8399b74::join).handle((arg1_m74212aeb9fea083b, arg2_m74212aeb9fea083b) -> {
            if (arg2_m74212aeb9fea083b != null) {
               this.level.getServer().reportChunkSaveFailure(arg2_m74212aeb9fea083b, this.storageInfo(), local2_2_m212ce81de8399b74);
            }

            this.activeChunkWrites.decrementAndGet();
            return null;
         });
         this.markPosition(local2_2_m212ce81de8399b74, local3_3_m212ce81de8399b74.getChunkType());
         return true;
      } catch (Exception local3_12_m212ce81de8399b74) {
         this.level.getServer().reportChunkSaveFailure(local3_12_m212ce81de8399b74, this.storageInfo(), local2_2_m212ce81de8399b74);
         return false;
      }
   }

   public String getStorageName() {
      return this.storageName;
   }

   private void processUnloads(BooleanSupplier arg0_m4d5a9f779cd76254) {
      for (LongIterator local2_1_m4d5a9f779cd76254 = this.toDrop.iterator(); local2_1_m4d5a9f779cd76254.hasNext(); local2_1_m4d5a9f779cd76254.remove()) {
         long local3_2_m4d5a9f779cd76254 = local2_1_m4d5a9f779cd76254.nextLong();
         ChunkHolder local5_3_m4d5a9f779cd76254 = this.updatingChunkMap.get(local3_2_m4d5a9f779cd76254);
         if (local5_3_m4d5a9f779cd76254 != null) {
            this.updatingChunkMap.remove(local3_2_m4d5a9f779cd76254);
            this.pendingUnloads.put(local3_2_m4d5a9f779cd76254, local5_3_m4d5a9f779cd76254);
            this.modified = true;
            this.scheduleUnload(local3_2_m4d5a9f779cd76254, local5_3_m4d5a9f779cd76254);
         }
      }

      int local2_6_m4d5a9f779cd76254 = Math.max(0, this.unloadQueue.size() - 2000);

      Runnable local3_8_m4d5a9f779cd76254;
      while ((local2_6_m4d5a9f779cd76254 > 0 || arg0_m4d5a9f779cd76254.getAsBoolean()) && (local3_8_m4d5a9f779cd76254 = this.unloadQueue.poll()) != null) {
         local2_6_m4d5a9f779cd76254--;
         local3_8_m4d5a9f779cd76254.run();
      }

      this.saveChunksEagerly(arg0_m4d5a9f779cd76254);
   }

   private void markChunkPendingToSend(ServerPlayer arg0_m8ee79d0f2959448f, ChunkPos arg1_m8ee79d0f2959448f) {
      LevelChunk local3_1_m8ee79d0f2959448f = this.getChunkToSend(arg1_m8ee79d0f2959448f.toLong());
      if (local3_1_m8ee79d0f2959448f != null) {
         markChunkPendingToSend(arg0_m8ee79d0f2959448f, local3_1_m8ee79d0f2959448f);
      }
   }

   protected void saveAllChunks(boolean arg0_mec8738d8f5ae5800) {
      if (arg0_mec8738d8f5ae5800) {
         List<ChunkHolder> local2_1_mec8738d8f5ae5800 = this.visibleChunkMap
            .values()
            .stream()
            .filter(ChunkHolder::wasAccessibleSinceLastSave)
            .peek(ChunkHolder::refreshAccessibility)
            .toList();
         MutableBoolean local3_2_mec8738d8f5ae5800 = new MutableBoolean();

         do {
            local3_2_mec8738d8f5ae5800.setFalse();
            local2_1_mec8738d8f5ae5800.stream()
               .map(arg0_m53b5aafb0f4824e7 -> {
                  this.mainThreadExecutor.managedBlock(arg0_m53b5aafb0f4824e7::isReadyForSaving);
                  return arg0_m53b5aafb0f4824e7.getLatestChunk();
               })
               .filter(arg0_m528355b3747bd6c3 -> arg0_m528355b3747bd6c3 instanceof ImposterProtoChunk || arg0_m528355b3747bd6c3 instanceof LevelChunk)
               .filter(this::save)
               .forEach(arg1_mb1b3d1f3b6b51f68 -> local3_2_mec8738d8f5ae5800.setTrue());
         } while (local3_2_mec8738d8f5ae5800.isTrue());

         this.poiManager.flushAll();
         this.processUnloads(() -> true);
         this.flushWorker();
      } else {
         this.nextChunkSaveTime.clear();
         long local2_5_mec8738d8f5ae5800 = Util.getMillis();

         for (ChunkHolder local5_7_mec8738d8f5ae5800 : this.visibleChunkMap.values()) {
            this.saveChunkIfNeeded(local5_7_mec8738d8f5ae5800, local2_5_mec8738d8f5ae5800);
         }
      }
   }

   protected void tick() {
      for (ServerPlayer local2_2_m80824de529f3cb98 : this.playerMap.getAllPlayers()) {
         this.updateChunkTracking(local2_2_m80824de529f3cb98);
      }

      List<ServerPlayer> local1_5_m80824de529f3cb98 = Lists.newArrayList();
      List<ServerPlayer> local2_6_m80824de529f3cb98 = this.level.players();

      for (ChunkMap.TrackedEntity local4_8_m80824de529f3cb98 : this.entityMap.values()) {
         SectionPos local5_9_m80824de529f3cb98 = local4_8_m80824de529f3cb98.lastSectionPos;
         SectionPos local6_10_m80824de529f3cb98 = SectionPos.of(local4_8_m80824de529f3cb98.entity);
         boolean local7_13_m80824de529f3cb98 = !Objects.equals(local5_9_m80824de529f3cb98, local6_10_m80824de529f3cb98);
         if (local7_13_m80824de529f3cb98) {
            local4_8_m80824de529f3cb98.updatePlayers(local2_6_m80824de529f3cb98);
            Entity local8_14_m80824de529f3cb98 = local4_8_m80824de529f3cb98.entity;
            if (local8_14_m80824de529f3cb98 instanceof ServerPlayer) {
               local1_5_m80824de529f3cb98.add((ServerPlayer)local8_14_m80824de529f3cb98);
            }

            local4_8_m80824de529f3cb98.lastSectionPos = local6_10_m80824de529f3cb98;
         }

         if (local7_13_m80824de529f3cb98 || this.distanceManager.inEntityTickingRange(local6_10_m80824de529f3cb98.chunk().toLong())) {
            local4_8_m80824de529f3cb98.serverEntity.sendChanges();
         }
      }

      if (!local1_5_m80824de529f3cb98.isEmpty()) {
         for (ChunkMap.TrackedEntity local4_21_m80824de529f3cb98 : this.entityMap.values()) {
            local4_21_m80824de529f3cb98.updatePlayers(local1_5_m80824de529f3cb98);
         }
      }
   }

   @Override
   public List<ServerPlayer> getPlayers(ChunkPos arg0_m4b2bca44384bbe64, boolean arg1_m4b2bca44384bbe64) {
      Set<ServerPlayer> local3_1_m4b2bca44384bbe64 = this.playerMap.getAllPlayers();
      Builder<ServerPlayer> local4_2_m4b2bca44384bbe64 = ImmutableList.builder();

      for (ServerPlayer local6_4_m4b2bca44384bbe64 : local3_1_m4b2bca44384bbe64) {
         if (arg1_m4b2bca44384bbe64 && this.isChunkOnTrackedBorder(local6_4_m4b2bca44384bbe64, arg0_m4b2bca44384bbe64.x, arg0_m4b2bca44384bbe64.z)
            || !arg1_m4b2bca44384bbe64 && this.isChunkTracked(local6_4_m4b2bca44384bbe64, arg0_m4b2bca44384bbe64.x, arg0_m4b2bca44384bbe64.z)) {
            local4_2_m4b2bca44384bbe64.add(local6_4_m4b2bca44384bbe64);
         }
      }

      return local4_2_m4b2bca44384bbe64.build();
   }

   protected void removeEntity(Entity arg0_m8658562773ccac50) {
      if (arg0_m8658562773ccac50 instanceof ServerPlayer local2_1_m8658562773ccac50) {
         this.updatePlayerStatus(local2_1_m8658562773ccac50, false);

         for (ChunkMap.TrackedEntity local4_3_m8658562773ccac50 : this.entityMap.values()) {
            local4_3_m8658562773ccac50.removePlayer(local2_1_m8658562773ccac50);
         }
      }

      ChunkMap.TrackedEntity local2_6_m8658562773ccac50 = this.entityMap.remove(arg0_m8658562773ccac50.getId());
      if (local2_6_m8658562773ccac50 != null) {
         local2_6_m8658562773ccac50.broadcastRemoved();
      }
   }

   protected boolean promoteChunkMap() {
      if (!this.modified) {
         return false;
      }

      this.visibleChunkMap = this.updatingChunkMap.clone();
      this.modified = false;
      return true;
   }

   public String getChunkDebugData(ChunkPos arg0_mdeb626127177b2c0) {
      ChunkHolder local2_1_mdeb626127177b2c0 = this.getVisibleChunkIfPresent(arg0_mdeb626127177b2c0.toLong());
      if (local2_1_mdeb626127177b2c0 == null) {
         return "null";
      }

      String local3_3_mdeb626127177b2c0 = local2_1_mdeb626127177b2c0.getTicketLevel() + "\n";
      ChunkStatus local4_4_mdeb626127177b2c0 = local2_1_mdeb626127177b2c0.getLatestStatus();
      ChunkAccess local5_5_mdeb626127177b2c0 = local2_1_mdeb626127177b2c0.getLatestChunk();
      if (local4_4_mdeb626127177b2c0 != null) {
         local3_3_mdeb626127177b2c0 = local3_3_mdeb626127177b2c0 + "St: §" + local4_4_mdeb626127177b2c0.getIndex() + local4_4_mdeb626127177b2c0 + "§r\n";
      }

      if (local5_5_mdeb626127177b2c0 != null) {
         local3_3_mdeb626127177b2c0 = local3_3_mdeb626127177b2c0
            + "Ch: §"
            + local5_5_mdeb626127177b2c0.getPersistedStatus().getIndex()
            + local5_5_mdeb626127177b2c0.getPersistedStatus()
            + "§r\n";
      }

      FullChunkStatus local6_8_mdeb626127177b2c0 = local2_1_mdeb626127177b2c0.getFullStatus();
      local3_3_mdeb626127177b2c0 = local3_3_mdeb626127177b2c0 + "§" + local6_8_mdeb626127177b2c0.ordinal() + local6_8_mdeb626127177b2c0;
      return local3_3_mdeb626127177b2c0 + "§r";
   }

   int getPlayerViewDistance(ServerPlayer arg0_ma448f43b835eec96) {
      return Mth.clamp(arg0_ma448f43b835eec96.requestedViewDistance(), 2, this.serverViewDistance);
   }

   private void markPositionReplaceable(ChunkPos arg0_m68f36e5e959c7e20) {
      this.chunkTypeCache.put(arg0_m68f36e5e959c7e20.toLong(), (byte)-1);
   }

   private ChunkAccess handleChunkLoadFailure(Throwable arg0_mcee929d846133518, ChunkPos arg1_mcee929d846133518) {
      Throwable local3_4_mcee929d846133518 = arg0_mcee929d846133518 instanceof CompletionException local4_1_mcee929d846133518
         ? local4_1_mcee929d846133518.getCause()
         : arg0_mcee929d846133518;
      Throwable local4_8_mcee929d846133518 = local3_4_mcee929d846133518 instanceof ReportedException local5_5_mcee929d846133518
         ? local5_5_mcee929d846133518.getCause()
         : local3_4_mcee929d846133518;
      boolean local5_9_mcee929d846133518 = local4_8_mcee929d846133518 instanceof Error;
      boolean local6_13_mcee929d846133518 = local4_8_mcee929d846133518 instanceof IOException || local4_8_mcee929d846133518 instanceof net.minecraft.nbt.NbtException;
      if (!local5_9_mcee929d846133518) {
         if (!local6_13_mcee929d846133518) {
         }

         this.level.getServer().reportChunkLoadFailure(local4_8_mcee929d846133518, this.storageInfo(), arg1_mcee929d846133518);
         return this.createEmptyChunk(arg1_mcee929d846133518);
      } else {
         CrashReport local7_16_mcee929d846133518 = CrashReport.forThrowable(arg0_mcee929d846133518, "Exception loading chunk");
         CrashReportCategory local8_17_mcee929d846133518 = local7_16_mcee929d846133518.addCategory("Chunk being loaded");
         local8_17_mcee929d846133518.setDetail("pos", arg1_mcee929d846133518);
         this.markPositionReplaceable(arg1_mcee929d846133518);
         throw new ReportedException(local7_16_mcee929d846133518);
      }
   }

   private static void dropChunk(ServerPlayer arg0_m1fe9cb76dbd87a2b, ChunkPos arg1_m1fe9cb76dbd87a2b) {
      arg0_m1fe9cb76dbd87a2b.connection.chunkSender.dropChunk(arg0_m1fe9cb76dbd87a2b, arg1_m1fe9cb76dbd87a2b);
   }

   protected void tick(BooleanSupplier arg0_mf0b352909d3cc9fa) {
      ProfilerFiller local2_1_mf0b352909d3cc9fa = Profiler.get();
      local2_1_mf0b352909d3cc9fa.push("poi");
      this.poiManager.tick(arg0_mf0b352909d3cc9fa);
      local2_1_mf0b352909d3cc9fa.popPush("chunk_unload");
      if (!this.level.noSave()) {
         this.processUnloads(arg0_mf0b352909d3cc9fa);
      }

      local2_1_mf0b352909d3cc9fa.pop();
   }

   private void updatePlayerPos(ServerPlayer arg0_m5d3708e8e63d0737) {
      SectionPos local2_1_m5d3708e8e63d0737 = SectionPos.of(arg0_m5d3708e8e63d0737);
      arg0_m5d3708e8e63d0737.setLastSectionPos(local2_1_m5d3708e8e63d0737);
   }

   private void applyChunkTrackingView(ServerPlayer arg0_m1089825230cec852, ChunkTrackingView arg1_m1089825230cec852) {
      if (arg0_m1089825230cec852.level() == this.level) {
         ChunkTrackingView local3_1_m1089825230cec852 = arg0_m1089825230cec852.getChunkTrackingView();
         if (arg1_m1089825230cec852 instanceof ChunkTrackingView.Positioned local4_2_m1089825230cec852
            && !(
               local3_1_m1089825230cec852 instanceof ChunkTrackingView.Positioned local5_3_m1089825230cec852
                  && local5_3_m1089825230cec852.center().equals(local4_2_m1089825230cec852.center())
            )) {
            arg0_m1089825230cec852.connection
               .send(new ClientboundSetChunkCacheCenterPacket(local4_2_m1089825230cec852.center().x, local4_2_m1089825230cec852.center().z));
         }

         ChunkTrackingView.difference(
            local3_1_m1089825230cec852,
            arg1_m1089825230cec852,
            arg1_mdb80c32386a1a1ea -> this.markChunkPendingToSend(arg0_m1089825230cec852, arg1_mdb80c32386a1a1ea),
            arg1_mb5592bdf12071006 -> dropChunk(arg0_m1089825230cec852, arg1_mb5592bdf12071006)
         );
         arg0_m1089825230cec852.setChunkTrackingView(arg1_m1089825230cec852);
      }
   }

   protected void addEntity(Entity arg0_m5e567a7d0642980c) {
      if (!(arg0_m5e567a7d0642980c instanceof EnderDragonPart)) {
         EntityType<?> local2_1_m5e567a7d0642980c = arg0_m5e567a7d0642980c.getType();
         int local3_2_m5e567a7d0642980c = local2_1_m5e567a7d0642980c.clientTrackingRange() * 16;
         if (local3_2_m5e567a7d0642980c != 0) {
            int local4_3_m5e567a7d0642980c = local2_1_m5e567a7d0642980c.updateInterval();
            if (this.entityMap.containsKey(arg0_m5e567a7d0642980c.getId())) {
               throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Entity is already tracked!"));
            }

            ChunkMap.TrackedEntity local5_5_m5e567a7d0642980c = new ChunkMap.TrackedEntity(
               arg0_m5e567a7d0642980c, local3_2_m5e567a7d0642980c, local4_3_m5e567a7d0642980c, local2_1_m5e567a7d0642980c.trackDeltas()
            );
            this.entityMap.put(arg0_m5e567a7d0642980c.getId(), local5_5_m5e567a7d0642980c);
            local5_5_m5e567a7d0642980c.updatePlayers(this.level.players());
            if (arg0_m5e567a7d0642980c instanceof ServerPlayer local6_6_m5e567a7d0642980c) {
               this.updatePlayerStatus(local6_6_m5e567a7d0642980c, true);

               for (ChunkMap.TrackedEntity local8_8_m5e567a7d0642980c : this.entityMap.values()) {
                  if (local8_8_m5e567a7d0642980c.entity != local6_6_m5e567a7d0642980c) {
                     local8_8_m5e567a7d0642980c.updatePlayer(local6_6_m5e567a7d0642980c);
                  }
               }
            }
         }
      }
   }

   private void runGenerationTask(ChunkGenerationTask arg0_me1b77da9f227f4ca) {
      GenerationChunkHolder local2_1_me1b77da9f227f4ca = arg0_me1b77da9f227f4ca.getCenter();
      this.worldgenTaskDispatcher.submit(() -> {
         CompletableFuture<?> local2_1_mdca86aade7818a47 = arg0_me1b77da9f227f4ca.runUntilWait();
         if (local2_1_mdca86aade7818a47 != null) {
            local2_1_mdca86aade7818a47.thenRun(() -> this.runGenerationTask(arg0_me1b77da9f227f4ca));
         }
      }, local2_1_me1b77da9f227f4ca.getPos().toLong(), local2_1_me1b77da9f227f4ca::getQueueLevel);
   }

   @Override
   public void releaseGeneration(GenerationChunkHolder arg0_m22f3008e6369e490) {
      arg0_m22f3008e6369e490.decreaseGenerationRefCount();
   }

   public void broadcast(Entity arg0_mb9e3cafca83a0a99, Packet<?> arg1_mb9e3cafca83a0a99) {
      ChunkMap.TrackedEntity local3_1_mb9e3cafca83a0a99 = this.entityMap.get(arg0_mb9e3cafca83a0a99.getId());
      if (local3_1_mb9e3cafca83a0a99 != null) {
         local3_1_mb9e3cafca83a0a99.broadcast(arg1_mb9e3cafca83a0a99);
      }
   }

   @Nullable
   protected ChunkHolder getUpdatingChunkIfPresent(long arg0_m493aab40c12ac72c) {
      return this.updatingChunkMap.get(arg0_m493aab40c12ac72c);
   }

   public CompletableFuture<ChunkResult<LevelChunk>> prepareAccessibleChunk(ChunkHolder arg0_m516aa6eb6f09f964) {
      return this.getChunkRangeFuture(arg0_m516aa6eb6f09f964, 1, ChunkLevel::getStatusAroundFullChunk)
         .thenApply(
            arg0_m636c096958031e1d -> arg0_m636c096958031e1d.map(
               arg0_m33bedb29f657ca9f -> (LevelChunk)arg0_m33bedb29f657ca9f.get(arg0_m33bedb29f657ca9f.size() / 2)
            )
         );
   }

   @Override
   public GenerationChunkHolder acquireGeneration(long arg0_m4f06fe99d3efdbfe) {
      ChunkHolder local3_1_m4f06fe99d3efdbfe = this.updatingChunkMap.get(arg0_m4f06fe99d3efdbfe);
      local3_1_m4f06fe99d3efdbfe.increaseGenerationRefCount();
      return local3_1_m4f06fe99d3efdbfe;
   }

   public void resendBiomesForChunks(List<ChunkAccess> arg0_mc1725e4753c7b246) {
      Map<ServerPlayer, List<LevelChunk>> local2_1_mc1725e4753c7b246 = new HashMap<>();

      for (ChunkAccess local4_3_mc1725e4753c7b246 : arg0_mc1725e4753c7b246) {
         ChunkPos local5_4_mc1725e4753c7b246 = local4_3_mc1725e4753c7b246.getPos();
         LevelChunk local6_6_mc1725e4753c7b246;
         if (local4_3_mc1725e4753c7b246 instanceof LevelChunk local7_5_mc1725e4753c7b246) {
            local6_6_mc1725e4753c7b246 = local7_5_mc1725e4753c7b246;
         } else {
            local6_6_mc1725e4753c7b246 = this.level.getChunk(local5_4_mc1725e4753c7b246.x, local5_4_mc1725e4753c7b246.z);
         }

         for (ServerPlayer local8_10_mc1725e4753c7b246 : this.getPlayers(local5_4_mc1725e4753c7b246, false)) {
            local2_1_mc1725e4753c7b246.computeIfAbsent(local8_10_mc1725e4753c7b246, arg0_me4f45d81772b6b16 -> new ArrayList<>())
               .add(local6_6_mc1725e4753c7b246);
         }
      }

      local2_1_mc1725e4753c7b246.forEach(
         (arg0_mba3c57124ca9ca9f, arg1_mba3c57124ca9ca9f) -> arg0_mba3c57124ca9ca9f.connection
            .send(ClientboundChunksBiomesPacket.forChunks((List<LevelChunk>)arg1_mba3c57124ca9ca9f))
      );
   }

   @Nullable
   ChunkHolder updateChunkScheduling(
      long arg0_m3cb1b1d2dc0eeb27, int arg1_m3cb1b1d2dc0eeb27, @Nullable ChunkHolder arg2_m3cb1b1d2dc0eeb27, int arg3_m3cb1b1d2dc0eeb27
   ) {
      if (!ChunkLevel.isLoaded(arg3_m3cb1b1d2dc0eeb27) && !ChunkLevel.isLoaded(arg1_m3cb1b1d2dc0eeb27)) {
         return arg2_m3cb1b1d2dc0eeb27;
      }

      if (arg2_m3cb1b1d2dc0eeb27 != null) {
         arg2_m3cb1b1d2dc0eeb27.setTicketLevel(arg1_m3cb1b1d2dc0eeb27);
      }

      if (arg2_m3cb1b1d2dc0eeb27 != null) {
         if (!ChunkLevel.isLoaded(arg1_m3cb1b1d2dc0eeb27)) {
            this.toDrop.add(arg0_m3cb1b1d2dc0eeb27);
         } else {
            this.toDrop.remove(arg0_m3cb1b1d2dc0eeb27);
         }
      }

      if (ChunkLevel.isLoaded(arg1_m3cb1b1d2dc0eeb27) && arg2_m3cb1b1d2dc0eeb27 == null) {
         arg2_m3cb1b1d2dc0eeb27 = this.pendingUnloads.remove(arg0_m3cb1b1d2dc0eeb27);
         if (arg2_m3cb1b1d2dc0eeb27 != null) {
            arg2_m3cb1b1d2dc0eeb27.setTicketLevel(arg1_m3cb1b1d2dc0eeb27);
         } else {
            arg2_m3cb1b1d2dc0eeb27 = new ChunkHolder(
               new ChunkPos(arg0_m3cb1b1d2dc0eeb27), arg1_m3cb1b1d2dc0eeb27, this.level, this.lightEngine, this::onLevelChange, this
            );
         }

         this.updatingChunkMap.put(arg0_m3cb1b1d2dc0eeb27, arg2_m3cb1b1d2dc0eeb27);
         this.modified = true;
      }

      return arg2_m3cb1b1d2dc0eeb27;
   }

   public int getTickingGenerated() {
      return this.tickingGenerated.get();
   }

   void onFullChunkStatusChange(ChunkPos arg0_m591d10e18751d991, FullChunkStatus arg1_m591d10e18751d991) {
      this.chunkStatusListener.onChunkStatusChange(arg0_m591d10e18751d991, arg1_m591d10e18751d991);
   }

   protected ChunkGeneratorStructureState generatorState() {
      return this.chunkGeneratorState;
   }

   protected PoiManager getPoiManager() {
      return this.poiManager;
   }

   public boolean hasWork() {
      return this.lightEngine.hasLightWork()
         || !this.pendingUnloads.isEmpty()
         || !this.updatingChunkMap.isEmpty()
         || this.poiManager.hasWork()
         || !this.toDrop.isEmpty()
         || !this.unloadQueue.isEmpty()
         || this.worldgenTaskDispatcher.hasWork()
         || this.lightTaskDispatcher.hasWork()
         || this.distanceManager.hasTickets();
   }

   private void scheduleUnload(long arg0_me414653ae0c162e4, ChunkHolder arg1_me414653ae0c162e4) {
      CompletableFuture<?> local4_1_me414653ae0c162e4 = arg1_me414653ae0c162e4.getSaveSyncFuture();
      local4_1_me414653ae0c162e4.thenRunAsync(() -> {
         CompletableFuture<?> local5_1_m0401850cee64b538 = arg1_me414653ae0c162e4.getSaveSyncFuture();
         if (local5_1_m0401850cee64b538 != local4_1_me414653ae0c162e4) {
            this.scheduleUnload(arg0_me414653ae0c162e4, arg1_me414653ae0c162e4);
         } else {
            ChunkAccess local6_3_m0401850cee64b538 = arg1_me414653ae0c162e4.getLatestChunk();
            if (this.pendingUnloads.remove(arg0_me414653ae0c162e4, arg1_me414653ae0c162e4) && local6_3_m0401850cee64b538 != null) {
               if (local6_3_m0401850cee64b538 instanceof LevelChunk local7_4_m0401850cee64b538) {
                  local7_4_m0401850cee64b538.setLoaded(false);
               }

               this.save(local6_3_m0401850cee64b538);
               if (local6_3_m0401850cee64b538 instanceof LevelChunk local7_6_m0401850cee64b538) {
                  this.level.unload(local7_6_m0401850cee64b538);
               }

               this.lightEngine.updateChunkStatus(local6_3_m0401850cee64b538.getPos());
               this.lightEngine.tryScheduleUpdate();
               this.progressListener.onStatusChange(local6_3_m0401850cee64b538.getPos(), null);
               this.nextChunkSaveTime.remove(local6_3_m0401850cee64b538.getPos().toLong());
            }
         }
      }, this.unloadQueue::add).whenComplete((arg1_mad4646bba35b1cf6, arg2_mad4646bba35b1cf6) -> {
         if (arg2_mad4646bba35b1cf6 != null) {
            LOGGER.error("Failed to save chunk {}", arg1_me414653ae0c162e4.getPos(), arg2_mad4646bba35b1cf6);
         }
      });
   }

   protected Iterable<ChunkHolder> getChunks() {
      return Iterables.unmodifiableIterable(this.visibleChunkMap.values());
   }

   void forEachSpawnCandidateChunk(Consumer<ChunkHolder> arg0_mac2d9bfec5ad69b5) {
      LongIterator local2_1_mac2d9bfec5ad69b5 = this.distanceManager.getSpawnCandidateChunks();

      while (local2_1_mac2d9bfec5ad69b5.hasNext()) {
         long local3_2_mac2d9bfec5ad69b5 = local2_1_mac2d9bfec5ad69b5.nextLong();
         ChunkHolder local5_3_mac2d9bfec5ad69b5 = this.visibleChunkMap.get(local3_2_mac2d9bfec5ad69b5);
         if (local5_3_mac2d9bfec5ad69b5 != null && this.anyPlayerCloseEnoughForSpawningInternal(local5_3_mac2d9bfec5ad69b5.getPos())) {
            arg0_mac2d9bfec5ad69b5.accept(local5_3_mac2d9bfec5ad69b5);
         }
      }
   }

   private boolean anyPlayerCloseEnoughForSpawningInternal(ChunkPos arg0_m13cccf07d6ac3053) {
      for (ServerPlayer local3_2_m13cccf07d6ac3053 : this.playerMap.getAllPlayers()) {
         if (this.playerIsCloseEnoughForSpawning(local3_2_m13cccf07d6ac3053, arg0_m13cccf07d6ac3053)) {
            return true;
         }
      }

      return false;
   }

   private void onLevelChange(
      ChunkPos arg0_mb74fef85fe513a5d, IntSupplier arg1_mb74fef85fe513a5d, int arg2_mb74fef85fe513a5d, IntConsumer arg3_mb74fef85fe513a5d
   ) {
      this.worldgenTaskDispatcher.onLevelChange(arg0_mb74fef85fe513a5d, arg1_mb74fef85fe513a5d, arg2_mb74fef85fe513a5d, arg3_mb74fef85fe513a5d);
      this.lightTaskDispatcher.onLevelChange(arg0_mb74fef85fe513a5d, arg1_mb74fef85fe513a5d, arg2_mb74fef85fe513a5d, arg3_mb74fef85fe513a5d);
   }

   private ChunkAccess createEmptyChunk(ChunkPos arg0_mc51fee3a9c274b4e) {
      this.markPositionReplaceable(arg0_mc51fee3a9c274b4e);
      return new ProtoChunk(arg0_mc51fee3a9c274b4e, UpgradeData.EMPTY, this.level, this.level.registryAccess().lookupOrThrow(Registries.BIOME), null);
   }

   private CompletableFuture<Optional<CompoundTag>> readChunk(ChunkPos arg0_m797f795292592770) {
      return this.read(arg0_m797f795292592770)
         .thenApplyAsync(arg0_mb44cc2b0cd4da161 -> arg0_mb44cc2b0cd4da161.map(this::upgradeChunkTag), Util.backgroundExecutor().forName("upgradeChunk"));
   }

   protected RandomState randomState() {
      return this.randomState;
   }

   public ChunkMap(
      ServerLevel arg0_m2c671e89187185d6,
      LevelStorageSource.LevelStorageAccess arg1_m2c671e89187185d6,
      DataFixer arg2_m2c671e89187185d6,
      StructureTemplateManager arg3_m2c671e89187185d6,
      Executor arg4_m2c671e89187185d6,
      BlockableEventLoop<Runnable> arg5_m2c671e89187185d6,
      LightChunkGetter arg6_m2c671e89187185d6,
      ChunkGenerator arg7_m2c671e89187185d6,
      ChunkProgressListener arg8_m2c671e89187185d6,
      ChunkStatusUpdateListener arg9_m2c671e89187185d6,
      Supplier<DimensionDataStorage> arg10_m2c671e89187185d6,
      int arg11_m2c671e89187185d6,
      boolean arg12_m2c671e89187185d6
   ) {
      super(
         new RegionStorageInfo(arg1_m2c671e89187185d6.getLevelId(), arg0_m2c671e89187185d6.dimension(), "chunk"),
         arg1_m2c671e89187185d6.getDimensionPath(arg0_m2c671e89187185d6.dimension()).resolve("region"),
         arg2_m2c671e89187185d6,
         arg12_m2c671e89187185d6
      );
      Path local14_1_m2c671e89187185d6 = arg1_m2c671e89187185d6.getDimensionPath(arg0_m2c671e89187185d6.dimension());
      this.storageName = local14_1_m2c671e89187185d6.getFileName().toString();
      this.level = arg0_m2c671e89187185d6;
      RegistryAccess local15_2_m2c671e89187185d6 = arg0_m2c671e89187185d6.registryAccess();
      long local16_3_m2c671e89187185d6 = arg0_m2c671e89187185d6.getSeed();
      if (arg7_m2c671e89187185d6 instanceof NoiseBasedChunkGenerator local18_4_m2c671e89187185d6) {
         this.randomState = RandomState.create(
            local18_4_m2c671e89187185d6.generatorSettings().value(), local15_2_m2c671e89187185d6.lookupOrThrow(Registries.NOISE), local16_3_m2c671e89187185d6
         );
      } else {
         this.randomState = RandomState.create(
            NoiseGeneratorSettings.dummy(), local15_2_m2c671e89187185d6.lookupOrThrow(Registries.NOISE), local16_3_m2c671e89187185d6
         );
      }

      this.chunkGeneratorState = arg7_m2c671e89187185d6.createState(
         local15_2_m2c671e89187185d6.lookupOrThrow(Registries.STRUCTURE_SET), this.randomState, local16_3_m2c671e89187185d6
      );
      this.mainThreadExecutor = arg5_m2c671e89187185d6;
      ConsecutiveExecutor local18_7_m2c671e89187185d6 = new ConsecutiveExecutor(arg4_m2c671e89187185d6, "worldgen");
      this.progressListener = arg8_m2c671e89187185d6;
      this.chunkStatusListener = arg9_m2c671e89187185d6;
      ConsecutiveExecutor local19_8_m2c671e89187185d6 = new ConsecutiveExecutor(arg4_m2c671e89187185d6, "light");
      this.worldgenTaskDispatcher = new ChunkTaskDispatcher(local18_7_m2c671e89187185d6, arg4_m2c671e89187185d6);
      this.lightTaskDispatcher = new ChunkTaskDispatcher(local19_8_m2c671e89187185d6, arg4_m2c671e89187185d6);
      this.lightEngine = new ThreadedLevelLightEngine(
         arg6_m2c671e89187185d6, this, this.level.dimensionType().hasSkyLight(), local19_8_m2c671e89187185d6, this.lightTaskDispatcher
      );
      this.distanceManager = new ChunkMap.DistanceManager(arg4_m2c671e89187185d6, arg5_m2c671e89187185d6);
      this.overworldDataStorage = arg10_m2c671e89187185d6;
      this.poiManager = new PoiManager(
         new RegionStorageInfo(arg1_m2c671e89187185d6.getLevelId(), arg0_m2c671e89187185d6.dimension(), "poi"),
         local14_1_m2c671e89187185d6.resolve("poi"),
         arg2_m2c671e89187185d6,
         arg12_m2c671e89187185d6,
         local15_2_m2c671e89187185d6,
         arg0_m2c671e89187185d6.getServer(),
         arg0_m2c671e89187185d6
      );
      this.setServerViewDistance(arg11_m2c671e89187185d6);
      this.worldGenContext = new WorldGenContext(
         arg0_m2c671e89187185d6, arg7_m2c671e89187185d6, arg3_m2c671e89187185d6, this.lightEngine, arg5_m2c671e89187185d6, this::setChunkUnsaved
      );
   }

   private CompletableFuture<ChunkAccess> scheduleChunkLoad(ChunkPos arg0_m3d339ac982bb9f78) {
      CompletableFuture<Optional<SerializableChunkData>> local2_1_m3d339ac982bb9f78 = this.readChunk(arg0_m3d339ac982bb9f78)
         .thenApplyAsync(arg1_mb1fbebdded25974c -> arg1_mb1fbebdded25974c.map(arg1_mc504d15d0c6c4a37 -> {
            SerializableChunkData local3_1_mc504d15d0c6c4a37 = SerializableChunkData.parse(this.level, this.level.registryAccess(), arg1_mc504d15d0c6c4a37);
            if (local3_1_mc504d15d0c6c4a37 == null) {
               LOGGER.error("Chunk file at {} is missing level data, skipping", arg0_m3d339ac982bb9f78);
            }

            return local3_1_mc504d15d0c6c4a37;
         }), Util.backgroundExecutor().forName("parseChunk"));
      CompletableFuture<?> local3_2_m3d339ac982bb9f78 = this.poiManager.prefetch(arg0_m3d339ac982bb9f78);
      return local2_1_m3d339ac982bb9f78.<Object, Optional<SerializableChunkData>>thenCombine(
            (CompletionStage<? extends Object>)local3_2_m3d339ac982bb9f78, (arg0_md10ad298ce9613d0, arg1_md10ad298ce9613d0) -> arg0_md10ad298ce9613d0
         )
         .thenApplyAsync(
            arg1_mf0ea974c92fcb75d -> {
               Profiler.get().incrementCounter("chunkLoad");
               if (arg1_mf0ea974c92fcb75d.isPresent()) {
                  ChunkAccess local3_1_mf0ea974c92fcb75d = arg1_mf0ea974c92fcb75d.get()
                     .read(this.level, this.poiManager, this.storageInfo(), arg0_m3d339ac982bb9f78);
                  this.markPosition(arg0_m3d339ac982bb9f78, local3_1_mf0ea974c92fcb75d.getPersistedStatus().getChunkType());
                  return local3_1_mf0ea974c92fcb75d;
               } else {
                  return this.createEmptyChunk(arg0_m3d339ac982bb9f78);
               }
            },
            this.mainThreadExecutor
         )
         .exceptionallyAsync(arg1_m0ead14e51ccb0713 -> this.handleChunkLoadFailure(arg1_m0ead14e51ccb0713, arg0_m3d339ac982bb9f78), this.mainThreadExecutor);
   }

   protected void broadcastAndSend(Entity arg0_m169292c7bc225151, Packet<?> arg1_m169292c7bc225151) {
      ChunkMap.TrackedEntity local3_1_m169292c7bc225151 = this.entityMap.get(arg0_m169292c7bc225151.getId());
      if (local3_1_m169292c7bc225151 != null) {
         local3_1_m169292c7bc225151.broadcastAndSend(arg1_m169292c7bc225151);
      }
   }

   public void waitForLightBeforeSending(ChunkPos arg0_m3ae017cd4c0d7ea6, int arg1_m3ae017cd4c0d7ea6) {
      int local3_1_m3ae017cd4c0d7ea6 = arg1_m3ae017cd4c0d7ea6 + 1;
      ChunkPos.rangeClosed(arg0_m3ae017cd4c0d7ea6, local3_1_m3ae017cd4c0d7ea6).forEach(arg0_m24b9d3fe5d98af1e -> {
         ChunkHolder local2_1_m24b9d3fe5d98af1e = this.getVisibleChunkIfPresent(arg0_m24b9d3fe5d98af1e.toLong());
         if (local2_1_m24b9d3fe5d98af1e != null) {
            local2_1_m24b9d3fe5d98af1e.addSendDependency(this.lightEngine.waitForPendingTasks(arg0_m24b9d3fe5d98af1e.x, arg0_m24b9d3fe5d98af1e.z));
         }
      });
   }

   public ReportedException debugFuturesAndCreateReportedException(IllegalStateException arg0_mffb8aa4e0f8633d6, String arg1_mffb8aa4e0f8633d6) {
      StringBuilder local3_1_mffb8aa4e0f8633d6 = new StringBuilder();
      Consumer<ChunkHolder> local4_2_mffb8aa4e0f8633d6 = arg1_ma96e33c8366a6923 -> arg1_ma96e33c8366a6923.getAllFutures()
         .forEach(
            arg2_m8e0af8b43e99d3ee -> {
               ChunkStatus local3_1_m8e0af8b43e99d3ee = arg2_m8e0af8b43e99d3ee.getFirst();
               CompletableFuture<ChunkResult<ChunkAccess>> local4_2_m8e0af8b43e99d3ee = arg2_m8e0af8b43e99d3ee.getSecond();
               if (local4_2_m8e0af8b43e99d3ee != null && local4_2_m8e0af8b43e99d3ee.isDone() && local4_2_m8e0af8b43e99d3ee.join() == null) {
                  local3_1_mffb8aa4e0f8633d6.append(arg1_ma96e33c8366a6923.getPos())
                     .append(" - status: ")
                     .append(local3_1_m8e0af8b43e99d3ee)
                     .append(" future: ")
                     .append(local4_2_m8e0af8b43e99d3ee)
                     .append(System.lineSeparator());
               }
            }
         );
      local3_1_mffb8aa4e0f8633d6.append("Updating:").append(System.lineSeparator());
      this.updatingChunkMap.values().forEach(local4_2_mffb8aa4e0f8633d6);
      local3_1_mffb8aa4e0f8633d6.append("Visible:").append(System.lineSeparator());
      this.visibleChunkMap.values().forEach(local4_2_mffb8aa4e0f8633d6);
      CrashReport local5_3_mffb8aa4e0f8633d6 = CrashReport.forThrowable(arg0_mffb8aa4e0f8633d6, "Chunk loading");
      CrashReportCategory local6_4_mffb8aa4e0f8633d6 = local5_3_mffb8aa4e0f8633d6.addCategory("Chunk loading");
      local6_4_mffb8aa4e0f8633d6.setDetail("Details", arg1_mffb8aa4e0f8633d6);
      local6_4_mffb8aa4e0f8633d6.setDetail("Futures", local3_1_mffb8aa4e0f8633d6);
      return new ReportedException(local5_3_mffb8aa4e0f8633d6);
   }

   private static void markChunkPendingToSend(ServerPlayer arg0_mda104bcbdbea92c7, LevelChunk arg1_mda104bcbdbea92c7) {
      arg0_mda104bcbdbea92c7.connection.chunkSender.markChunkPendingToSend(arg1_mda104bcbdbea92c7);
   }

   protected ThreadedLevelLightEngine getLightEngine() {
      return this.lightEngine;
   }

   private void updateChunkTracking(ServerPlayer arg0_m352d547eb70a78e1) {
      ChunkPos local2_1_m352d547eb70a78e1 = arg0_m352d547eb70a78e1.chunkPosition();
      int local3_2_m352d547eb70a78e1 = this.getPlayerViewDistance(arg0_m352d547eb70a78e1);
      if (!(
         arg0_m352d547eb70a78e1.getChunkTrackingView() instanceof ChunkTrackingView.Positioned local4_3_m352d547eb70a78e1
            && local4_3_m352d547eb70a78e1.center().equals(local2_1_m352d547eb70a78e1)
            && local4_3_m352d547eb70a78e1.viewDistance() == local3_2_m352d547eb70a78e1
      )) {
         this.applyChunkTrackingView(arg0_m352d547eb70a78e1, ChunkTrackingView.of(local2_1_m352d547eb70a78e1, local3_2_m352d547eb70a78e1));
      }
   }

   private byte markPosition(ChunkPos arg0_md74d8781f61d3b75, ChunkType arg1_md74d8781f61d3b75) {
      return this.chunkTypeCache.put(arg0_md74d8781f61d3b75.toLong(), (byte)(arg1_md74d8781f61d3b75 == ChunkType.PROTOCHUNK ? -1 : 1));
   }

   private CompletableFuture<ChunkResult<List<ChunkAccess>>> getChunkRangeFuture(
      ChunkHolder arg0_mdb9133d01486daac, int arg1_mdb9133d01486daac, IntFunction<ChunkStatus> arg2_mdb9133d01486daac
   ) {
      if (arg1_mdb9133d01486daac == 0) {
         ChunkStatus local4_1_mdb9133d01486daac = arg2_mdb9133d01486daac.apply(0);
         return arg0_mdb9133d01486daac.scheduleChunkGenerationTask(local4_1_mdb9133d01486daac, this)
            .thenApply(arg0_mb45c152e03fe980a -> arg0_mb45c152e03fe980a.map(List::of));
      }

      int local4_3_mdb9133d01486daac = Mth.square(arg1_mdb9133d01486daac * 2 + 1);
      List<CompletableFuture<ChunkResult<ChunkAccess>>> local5_4_mdb9133d01486daac = new ArrayList<>(local4_3_mdb9133d01486daac);
      ChunkPos local6_5_mdb9133d01486daac = arg0_mdb9133d01486daac.getPos();

      for (int local7_6_mdb9133d01486daac = -arg1_mdb9133d01486daac; local7_6_mdb9133d01486daac <= arg1_mdb9133d01486daac; local7_6_mdb9133d01486daac++) {
         for (int local8_7_mdb9133d01486daac = -arg1_mdb9133d01486daac; local8_7_mdb9133d01486daac <= arg1_mdb9133d01486daac; local8_7_mdb9133d01486daac++) {
            int local9_8_mdb9133d01486daac = Math.max(Math.abs(local8_7_mdb9133d01486daac), Math.abs(local7_6_mdb9133d01486daac));
            long local10_9_mdb9133d01486daac = ChunkPos.asLong(
               local6_5_mdb9133d01486daac.x + local8_7_mdb9133d01486daac, local6_5_mdb9133d01486daac.z + local7_6_mdb9133d01486daac
            );
            ChunkHolder local12_10_mdb9133d01486daac = this.getUpdatingChunkIfPresent(local10_9_mdb9133d01486daac);
            if (local12_10_mdb9133d01486daac == null) {
               return UNLOADED_CHUNK_LIST_FUTURE;
            }

            ChunkStatus local13_12_mdb9133d01486daac = arg2_mdb9133d01486daac.apply(local9_8_mdb9133d01486daac);
            local5_4_mdb9133d01486daac.add(local12_10_mdb9133d01486daac.scheduleChunkGenerationTask(local13_12_mdb9133d01486daac, this));
         }
      }

      return Util.sequence(local5_4_mdb9133d01486daac).thenApply(arg0_m26ab3dcb3ea0c6ff -> {
         List<ChunkAccess> local2_1_m26ab3dcb3ea0c6ff = new ArrayList<>(arg0_m26ab3dcb3ea0c6ff.size());

         for (ChunkResult<ChunkAccess> local4_3_m26ab3dcb3ea0c6ff : arg0_m26ab3dcb3ea0c6ff) {
            if (local4_3_m26ab3dcb3ea0c6ff == null) {
               throw this.debugFuturesAndCreateReportedException(new IllegalStateException("At least one of the chunk futures were null"), "n/a");
            }

            ChunkAccess local5_5_m26ab3dcb3ea0c6ff = local4_3_m26ab3dcb3ea0c6ff.orElse(null);
            if (local5_5_m26ab3dcb3ea0c6ff == null) {
               return UNLOADED_CHUNK_LIST_RESULT;
            }

            local2_1_m26ab3dcb3ea0c6ff.add(local5_5_m26ab3dcb3ea0c6ff);
         }

         return ChunkResult.of(local2_1_m26ab3dcb3ea0c6ff);
      });
   }

   private boolean isChunkOnTrackedBorder(ServerPlayer arg0_mf918b04acb528d19, int arg1_mf918b04acb528d19, int arg2_mf918b04acb528d19) {
      if (!this.isChunkTracked(arg0_mf918b04acb528d19, arg1_mf918b04acb528d19, arg2_mf918b04acb528d19)) {
         return false;
      }

      for (int local4_2_mf918b04acb528d19 = -1; local4_2_mf918b04acb528d19 <= 1; local4_2_mf918b04acb528d19++) {
         for (int local5_3_mf918b04acb528d19 = -1; local5_3_mf918b04acb528d19 <= 1; local5_3_mf918b04acb528d19++) {
            if ((local4_2_mf918b04acb528d19 != 0 || local5_3_mf918b04acb528d19 != 0)
               && !this.isChunkTracked(
                  arg0_mf918b04acb528d19, arg1_mf918b04acb528d19 + local4_2_mf918b04acb528d19, arg2_mf918b04acb528d19 + local5_3_mf918b04acb528d19
               )) {
               return true;
            }
         }
      }

      return false;
   }

   protected ChunkGenerator generator() {
      return this.worldGenContext.generator();
   }

   @Override
   public void runGenerationTasks() {
      this.pendingGenerationTasks.forEach(this::runGenerationTask);
      this.pendingGenerationTasks.clear();
   }

   private boolean playerIsCloseEnoughForSpawning(ServerPlayer arg0_mb10c9f2b5056c3c5, ChunkPos arg1_mb10c9f2b5056c3c5) {
      if (arg0_mb10c9f2b5056c3c5.isSpectator()) {
         return false;
      }

      double local3_2_mb10c9f2b5056c3c5 = euclideanDistanceSquared(arg1_mb10c9f2b5056c3c5, arg0_mb10c9f2b5056c3c5);
      return local3_2_mb10c9f2b5056c3c5 < 16384.0;
   }

   private static String printFuture(CompletableFuture<ChunkResult<LevelChunk>> arg0_md13c91589e006794) {
      try {
         ChunkResult<LevelChunk> local1_1_md13c91589e006794 = arg0_md13c91589e006794.getNow(null);
         if (local1_1_md13c91589e006794 != null) {
            return local1_1_md13c91589e006794.isSuccess() ? "done" : "unloaded";
         } else {
            return "not completed";
         }
      } catch (CompletionException local1_7_md13c91589e006794) {
         return "failed " + local1_7_md13c91589e006794.getCause().getMessage();
      } catch (CancellationException local1_9_md13c91589e006794) {
         return "cancelled";
      }
   }

   @Override
   public ChunkGenerationTask scheduleGenerationTask(ChunkStatus arg0_m6b3b5c4a15e1fe86, ChunkPos arg1_m6b3b5c4a15e1fe86) {
      ChunkGenerationTask local3_1_m6b3b5c4a15e1fe86 = ChunkGenerationTask.create(this, arg0_m6b3b5c4a15e1fe86, arg1_m6b3b5c4a15e1fe86);
      this.pendingGenerationTasks.add(local3_1_m6b3b5c4a15e1fe86);
      return local3_1_m6b3b5c4a15e1fe86;
   }

   class DistanceManager extends net.minecraft.server.level.DistanceManager {
      @Override
      protected boolean isChunkToRemove(long arg0_m740100a366277f7b) {
         return ChunkMap.this.toDrop.contains(arg0_m740100a366277f7b);
      }

      @Nullable
      @Override
      protected ChunkHolder updateChunkScheduling(
         long arg0_m0cbaf72d9fde979f, int arg1_m0cbaf72d9fde979f, @Nullable ChunkHolder arg2_m0cbaf72d9fde979f, int arg3_m0cbaf72d9fde979f
      ) {
         return ChunkMap.this.updateChunkScheduling(arg0_m0cbaf72d9fde979f, arg1_m0cbaf72d9fde979f, arg2_m0cbaf72d9fde979f, arg3_m0cbaf72d9fde979f);
      }

      protected DistanceManager(Executor arg1_me03c098221391262, Executor arg2_me03c098221391262) {
         super(arg1_me03c098221391262, arg2_me03c098221391262);
      }

      @Nullable
      @Override
      protected ChunkHolder getChunk(long arg0_m1928fdc870652f68) {
         return ChunkMap.this.getUpdatingChunkIfPresent(arg0_m1928fdc870652f68);
      }
   }

   class TrackedEntity {
      final ServerEntity serverEntity;
      final Entity entity;
      private final int range;
      SectionPos lastSectionPos;
      private final Set<ServerPlayerConnection> seenBy = Sets.newIdentityHashSet();

      public void broadcast(Packet<?> arg0_m9f83f61aafd43bea) {
         for (ServerPlayerConnection local3_2_m9f83f61aafd43bea : this.seenBy) {
            local3_2_m9f83f61aafd43bea.send(arg0_m9f83f61aafd43bea);
         }
      }

      public void broadcastRemoved() {
         for (ServerPlayerConnection local2_2_m32ffa6189ff3ed75 : this.seenBy) {
            this.serverEntity.removePairing(local2_2_m32ffa6189ff3ed75.getPlayer());
         }
      }

      public void updatePlayers(List<ServerPlayer> arg0_me5d39299860e8225) {
         for (ServerPlayer local3_2_me5d39299860e8225 : arg0_me5d39299860e8225) {
            this.updatePlayer(local3_2_me5d39299860e8225);
         }
      }

      private int getEffectiveRange() {
         int local1_1_m1c7800046f251a20 = this.range;

         for (Entity local3_3_m1c7800046f251a20 : this.entity.getIndirectPassengers()) {
            int local4_4_m1c7800046f251a20 = local3_3_m1c7800046f251a20.getType().clientTrackingRange() * 16;
            if (local4_4_m1c7800046f251a20 > local1_1_m1c7800046f251a20) {
               local1_1_m1c7800046f251a20 = local4_4_m1c7800046f251a20;
            }
         }

         return this.scaledRange(local1_1_m1c7800046f251a20);
      }

      @Override
      public int hashCode() {
         return this.entity.getId();
      }

      public void broadcastAndSend(Packet<?> arg0_m2affc51191ac7417) {
         this.broadcast(arg0_m2affc51191ac7417);
         if (this.entity instanceof ServerPlayer) {
            ((ServerPlayer)this.entity).connection.send(arg0_m2affc51191ac7417);
         }
      }

      public void removePlayer(ServerPlayer arg0_m292b3bb69b4a20e3) {
         if (this.seenBy.remove(arg0_m292b3bb69b4a20e3.connection)) {
            this.serverEntity.removePairing(arg0_m292b3bb69b4a20e3);
         }
      }

      private int scaledRange(int arg0_mcd2118d982521234) {
         return ChunkMap.this.level.getServer().getScaledTrackingDistance(arg0_mcd2118d982521234);
      }

      public void updatePlayer(ServerPlayer arg0_m86bf22c60f7889b9) {
         if (arg0_m86bf22c60f7889b9 != this.entity) {
            Vec3 local2_1_m86bf22c60f7889b9 = arg0_m86bf22c60f7889b9.position().subtract(this.entity.position());
            int local3_2_m86bf22c60f7889b9 = ChunkMap.this.getPlayerViewDistance(arg0_m86bf22c60f7889b9);
            double local4_3_m86bf22c60f7889b9 = Math.min(this.getEffectiveRange(), local3_2_m86bf22c60f7889b9 * 16);
            double local6_4_m86bf22c60f7889b9 = local2_1_m86bf22c60f7889b9.x * local2_1_m86bf22c60f7889b9.x
               + local2_1_m86bf22c60f7889b9.z * local2_1_m86bf22c60f7889b9.z;
            double local8_5_m86bf22c60f7889b9 = local4_3_m86bf22c60f7889b9 * local4_3_m86bf22c60f7889b9;
            boolean local10_8_m86bf22c60f7889b9 = local6_4_m86bf22c60f7889b9 <= local8_5_m86bf22c60f7889b9
               && this.entity.broadcastToPlayer(arg0_m86bf22c60f7889b9)
               && ChunkMap.this.isChunkTracked(arg0_m86bf22c60f7889b9, this.entity.chunkPosition().x, this.entity.chunkPosition().z);
            if (local10_8_m86bf22c60f7889b9) {
               if (this.seenBy.add(arg0_m86bf22c60f7889b9.connection)) {
                  this.serverEntity.addPairing(arg0_m86bf22c60f7889b9);
               }
            } else if (this.seenBy.remove(arg0_m86bf22c60f7889b9.connection)) {
               this.serverEntity.removePairing(arg0_m86bf22c60f7889b9);
            }
         }
      }

      public TrackedEntity(Entity arg1_m76dc1c12e326598a, int arg2_m76dc1c12e326598a, int arg3_m76dc1c12e326598a, boolean arg4_m76dc1c12e326598a) {
         this.serverEntity = new ServerEntity(ChunkMap.this.level, arg1_m76dc1c12e326598a, arg3_m76dc1c12e326598a, arg4_m76dc1c12e326598a, this::broadcast);
         this.entity = arg1_m76dc1c12e326598a;
         this.range = arg2_m76dc1c12e326598a;
         this.lastSectionPos = SectionPos.of(arg1_m76dc1c12e326598a);
      }

      @Override
      public boolean equals(Object arg0_m751ee54af0e9d2cf) {
         return arg0_m751ee54af0e9d2cf instanceof ChunkMap.TrackedEntity
            ? ((ChunkMap.TrackedEntity)arg0_m751ee54af0e9d2cf).entity.getId() == this.entity.getId()
            : false;
      }
   }
}
