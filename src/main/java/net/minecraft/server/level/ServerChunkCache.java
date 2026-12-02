package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public class ServerChunkCache extends ChunkSource {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final DistanceManager distanceManager;
   private final ServerLevel level;
   final Thread mainThread;
   final ThreadedLevelLightEngine lightEngine;
   private final ServerChunkCache.MainThreadExecutor mainThreadProcessor;
   public final ChunkMap chunkMap;
   private final DimensionDataStorage dataStorage;
   private long lastInhabitedUpdate;
   private boolean spawnEnemies = true;
   private boolean spawnFriendlies = true;
   private static final int CACHE_SIZE = 4;
   private final long[] lastChunkPos = new long[4];
   private final ChunkStatus[] lastChunkStatus = new ChunkStatus[4];
   private final ChunkAccess[] lastChunk = new ChunkAccess[4];
   private final List<LevelChunk> tickingChunks = new ArrayList<>();
   private final Set<ChunkHolder> chunkHoldersToBroadcast = new ReferenceOpenHashSet<>();
   @Nullable
   @net.minecraft.util.VisibleForDebug
   private NaturalSpawner.SpawnState lastSpawnState;

   public ChunkGenerator getGenerator() {
      return this.chunkMap.generator();
   }

   public void broadcast(Entity arg0_mee60308eea421c45, Packet<?> arg1_mee60308eea421c45) {
      this.chunkMap.broadcast(arg0_mee60308eea421c45, arg1_mee60308eea421c45);
   }

   public int getTickingGenerated() {
      return this.chunkMap.getTickingGenerated();
   }

   public void blockChanged(BlockPos arg0_mc633f938457f3019) {
      int local2_1_mc633f938457f3019 = SectionPos.blockToSectionCoord(arg0_mc633f938457f3019.getX());
      int local3_2_mc633f938457f3019 = SectionPos.blockToSectionCoord(arg0_mc633f938457f3019.getZ());
      ChunkHolder local4_3_mc633f938457f3019 = this.getVisibleChunkIfPresent(ChunkPos.asLong(local2_1_mc633f938457f3019, local3_2_mc633f938457f3019));
      if (local4_3_mc633f938457f3019 != null && local4_3_mc633f938457f3019.blockChanged(arg0_mc633f938457f3019)) {
         this.chunkHoldersToBroadcast.add(local4_3_mc633f938457f3019);
      }
   }

   public PoiManager getPoiManager() {
      return this.chunkMap.getPoiManager();
   }

   private void getFullChunk(long arg0_mddc725e2e203e76f, Consumer<LevelChunk> arg1_mddc725e2e203e76f) {
      ChunkHolder local4_1_mddc725e2e203e76f = this.getVisibleChunkIfPresent(arg0_mddc725e2e203e76f);
      if (local4_1_mddc725e2e203e76f != null) {
         local4_1_mddc725e2e203e76f.getFullChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).ifSuccess(arg1_mddc725e2e203e76f);
      }
   }

   private void clearCache() {
      Arrays.fill(this.lastChunkPos, ChunkPos.INVALID_CHUNK_POS);
      Arrays.fill(this.lastChunkStatus, null);
      Arrays.fill(this.lastChunk, null);
   }

   @Override
   public void onLightUpdate(LightLayer arg0_m13f048158b9f5494, SectionPos arg1_m13f048158b9f5494) {
      this.mainThreadProcessor.execute(() -> {
         ChunkHolder local3_1_mafd466358a6c12e1 = this.getVisibleChunkIfPresent(arg1_m13f048158b9f5494.chunk().toLong());
         if (local3_1_mafd466358a6c12e1 != null && local3_1_mafd466358a6c12e1.sectionLightChanged(arg0_m13f048158b9f5494, arg1_m13f048158b9f5494.y())) {
            this.chunkHoldersToBroadcast.add(local3_1_mafd466358a6c12e1);
         }
      });
   }

   public void removeEntity(Entity arg0_m685968834cdfb6f0) {
      this.chunkMap.removeEntity(arg0_m685968834cdfb6f0);
   }

   @Override
   public void tick(BooleanSupplier arg0_m2c1bb508cb0f18ac, boolean arg1_m2c1bb508cb0f18ac) {
      ProfilerFiller local3_1_m2c1bb508cb0f18ac = Profiler.get();
      local3_1_m2c1bb508cb0f18ac.push("purge");
      if (this.level.tickRateManager().runsNormally() || !arg1_m2c1bb508cb0f18ac) {
         this.distanceManager.purgeStaleTickets();
      }

      this.runDistanceManagerUpdates();
      local3_1_m2c1bb508cb0f18ac.popPush("chunks");
      if (arg1_m2c1bb508cb0f18ac) {
         this.tickChunks();
         this.chunkMap.tick();
      }

      local3_1_m2c1bb508cb0f18ac.popPush("unload");
      this.chunkMap.tick(arg0_m2c1bb508cb0f18ac);
      local3_1_m2c1bb508cb0f18ac.pop();
      this.clearCache();
   }

   public void addEntity(Entity arg0_m3855380b11b4e464) {
      this.chunkMap.addEntity(arg0_m3855380b11b4e464);
   }

   private void tickChunks(ProfilerFiller arg0_m444067872991da1e, long arg1_m444067872991da1e, List<LevelChunk> arg2_m444067872991da1e) {
      arg0_m444067872991da1e.popPush("naturalSpawnCount");
      int local5_1_m444067872991da1e = this.distanceManager.getNaturalSpawnChunkCount();
      NaturalSpawner.SpawnState local6_2_m444067872991da1e = NaturalSpawner.createState(
         local5_1_m444067872991da1e, this.level.getAllEntities(), this::getFullChunk, new LocalMobCapCalculator(this.chunkMap)
      );
      this.lastSpawnState = local6_2_m444067872991da1e;
      arg0_m444067872991da1e.popPush("spawnAndTick");
      boolean local7_3_m444067872991da1e = this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
      int local8_4_m444067872991da1e = this.level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
      List<MobCategory> local9_9_m444067872991da1e;
      if (local7_3_m444067872991da1e && (this.spawnEnemies || this.spawnFriendlies)) {
         boolean local10_8_m444067872991da1e = this.level.getLevelData().getGameTime() % 400L == 0L;
         local9_9_m444067872991da1e = NaturalSpawner.getFilteredSpawningCategories(
            local6_2_m444067872991da1e, this.spawnFriendlies, this.spawnEnemies, local10_8_m444067872991da1e
         );
      } else {
         local9_9_m444067872991da1e = List.of();
      }

      for (LevelChunk local11_13_m444067872991da1e : arg2_m444067872991da1e) {
         ChunkPos local12_14_m444067872991da1e = local11_13_m444067872991da1e.getPos();
         local11_13_m444067872991da1e.incrementInhabitedTime(arg1_m444067872991da1e);
         if (!local9_9_m444067872991da1e.isEmpty() && this.level.getWorldBorder().isWithinBounds(local12_14_m444067872991da1e)) {
            NaturalSpawner.spawnForChunk(this.level, local11_13_m444067872991da1e, local6_2_m444067872991da1e, local9_9_m444067872991da1e);
         }

         if (this.level.shouldTickBlocksAt(local12_14_m444067872991da1e.toLong())) {
            this.level.tickChunk(local11_13_m444067872991da1e, local8_4_m444067872991da1e);
         }
      }

      arg0_m444067872991da1e.popPush("customSpawners");
      if (local7_3_m444067872991da1e) {
         this.level.tickCustomSpawners(this.spawnEnemies, this.spawnFriendlies);
      }
   }

   public String getChunkDebugData(ChunkPos arg0_m510f11d59bf4504e) {
      return this.chunkMap.getChunkDebugData(arg0_m510f11d59bf4504e);
   }

   public <T> void removeRegionTicket(
      TicketType<T> arg0_m56ebcf730733fb42, ChunkPos arg1_m56ebcf730733fb42, int arg2_m56ebcf730733fb42, T arg3_m56ebcf730733fb42
   ) {
      this.distanceManager.removeRegionTicket(arg0_m56ebcf730733fb42, arg1_m56ebcf730733fb42, arg2_m56ebcf730733fb42, arg3_m56ebcf730733fb42);
   }

   @VisibleForTesting
   public int getPendingTasksCount() {
      return this.mainThreadProcessor.getPendingTasksCount();
   }

   private void tickChunks() {
      long local1_1_m210bcb2bcc375a67 = this.level.getGameTime();
      long local3_2_m210bcb2bcc375a67 = local1_1_m210bcb2bcc375a67 - this.lastInhabitedUpdate;
      this.lastInhabitedUpdate = local1_1_m210bcb2bcc375a67;
      if (!this.level.isDebug()) {
         ProfilerFiller local5_3_m210bcb2bcc375a67 = Profiler.get();
         local5_3_m210bcb2bcc375a67.push("pollingChunks");
         if (this.level.tickRateManager().runsNormally()) {
            List<LevelChunk> local6_4_m210bcb2bcc375a67 = this.tickingChunks;

            try {
               local5_3_m210bcb2bcc375a67.push("filteringTickingChunks");
               this.collectTickingChunks(local6_4_m210bcb2bcc375a67);
               local5_3_m210bcb2bcc375a67.popPush("shuffleChunks");
               Util.shuffle(local6_4_m210bcb2bcc375a67, this.level.random);
               this.tickChunks(local5_3_m210bcb2bcc375a67, local3_2_m210bcb2bcc375a67, local6_4_m210bcb2bcc375a67);
               local5_3_m210bcb2bcc375a67.pop();
            } finally {
               local6_4_m210bcb2bcc375a67.clear();
            }
         }

         this.broadcastChangedChunks(local5_3_m210bcb2bcc375a67);
         local5_3_m210bcb2bcc375a67.pop();
      }
   }

   public ThreadedLevelLightEngine getLightEngine() {
      return this.lightEngine;
   }

   @Nullable
   @Override
   public LevelChunk getChunkNow(int arg0_m53588eef484a457a, int arg1_m53588eef484a457a) {
      if (Thread.currentThread() != this.mainThread) {
         return null;
      }

      Profiler.get().incrementCounter("getChunkNow");
      long local3_2_m53588eef484a457a = ChunkPos.asLong(arg0_m53588eef484a457a, arg1_m53588eef484a457a);

      for (int local5_3_m53588eef484a457a = 0; local5_3_m53588eef484a457a < 4; local5_3_m53588eef484a457a++) {
         if (local3_2_m53588eef484a457a == this.lastChunkPos[local5_3_m53588eef484a457a]
            && this.lastChunkStatus[local5_3_m53588eef484a457a] == ChunkStatus.FULL) {
            ChunkAccess local6_4_m53588eef484a457a = this.lastChunk[local5_3_m53588eef484a457a];
            return local6_4_m53588eef484a457a instanceof LevelChunk ? (LevelChunk)local6_4_m53588eef484a457a : null;
         }
      }

      ChunkHolder local5_9_m53588eef484a457a = this.getVisibleChunkIfPresent(local3_2_m53588eef484a457a);
      if (local5_9_m53588eef484a457a == null) {
         return null;
      }

      ChunkAccess local6_11_m53588eef484a457a = local5_9_m53588eef484a457a.getChunkIfPresent(ChunkStatus.FULL);
      if (local6_11_m53588eef484a457a != null) {
         this.storeInCache(local3_2_m53588eef484a457a, local6_11_m53588eef484a457a, ChunkStatus.FULL);
         if (local6_11_m53588eef484a457a instanceof LevelChunk) {
            return (LevelChunk)local6_11_m53588eef484a457a;
         }
      }

      return null;
   }

   public void removeTicketsOnClosing() {
      this.distanceManager.removeTicketsOnClosing();
   }

   private void storeInCache(long arg0_m4616f3c5f84708dc, @Nullable ChunkAccess arg1_m4616f3c5f84708dc, ChunkStatus arg2_m4616f3c5f84708dc) {
      for (int local5_1_m4616f3c5f84708dc = 3; local5_1_m4616f3c5f84708dc > 0; local5_1_m4616f3c5f84708dc--) {
         this.lastChunkPos[local5_1_m4616f3c5f84708dc] = this.lastChunkPos[local5_1_m4616f3c5f84708dc - 1];
         this.lastChunkStatus[local5_1_m4616f3c5f84708dc] = this.lastChunkStatus[local5_1_m4616f3c5f84708dc - 1];
         this.lastChunk[local5_1_m4616f3c5f84708dc] = this.lastChunk[local5_1_m4616f3c5f84708dc - 1];
      }

      this.lastChunkPos[0] = arg0_m4616f3c5f84708dc;
      this.lastChunkStatus[0] = arg2_m4616f3c5f84708dc;
      this.lastChunk[0] = arg1_m4616f3c5f84708dc;
   }

   public void setViewDistance(int arg0_mb941cc40cf25a553) {
      this.chunkMap.setServerViewDistance(arg0_mb941cc40cf25a553);
   }

   public CompletableFuture<ChunkResult<ChunkAccess>> getChunkFuture(
      int arg0_mdfaec634d9180f9a, int arg1_mdfaec634d9180f9a, ChunkStatus arg2_mdfaec634d9180f9a, boolean arg3_mdfaec634d9180f9a
   ) {
      boolean local5_3_mdfaec634d9180f9a = Thread.currentThread() == this.mainThread;
      CompletableFuture<ChunkResult<ChunkAccess>> local6_4_mdfaec634d9180f9a;
      if (local5_3_mdfaec634d9180f9a) {
         local6_4_mdfaec634d9180f9a = this.getChunkFutureMainThread(
            arg0_mdfaec634d9180f9a, arg1_mdfaec634d9180f9a, arg2_mdfaec634d9180f9a, arg3_mdfaec634d9180f9a
         );
         this.mainThreadProcessor.managedBlock(local6_4_mdfaec634d9180f9a::isDone);
      } else {
         local6_4_mdfaec634d9180f9a = CompletableFuture.<CompletableFuture<ChunkResult<ChunkAccess>>>supplyAsync(
               () -> this.getChunkFutureMainThread(arg0_mdfaec634d9180f9a, arg1_mdfaec634d9180f9a, arg2_mdfaec634d9180f9a, arg3_mdfaec634d9180f9a),
               this.mainThreadProcessor
            )
            .thenCompose(arg0_mcda96a0598e13350 -> (CompletionStage<ChunkResult<ChunkAccess>>)arg0_mcda96a0598e13350);
      }

      return local6_4_mdfaec634d9180f9a;
   }

   public <T> void addRegionTicket(TicketType<T> arg0_m9bd09d7ec2b151ab, ChunkPos arg1_m9bd09d7ec2b151ab, int arg2_m9bd09d7ec2b151ab, T arg3_m9bd09d7ec2b151ab) {
      this.distanceManager.addRegionTicket(arg0_m9bd09d7ec2b151ab, arg1_m9bd09d7ec2b151ab, arg2_m9bd09d7ec2b151ab, arg3_m9bd09d7ec2b151ab);
   }

   @Nullable
   @Override
   public LightChunk getChunkForLighting(int arg0_m7d3b05041798ab77, int arg1_m7d3b05041798ab77) {
      long local3_1_m7d3b05041798ab77 = ChunkPos.asLong(arg0_m7d3b05041798ab77, arg1_m7d3b05041798ab77);
      ChunkHolder local5_2_m7d3b05041798ab77 = this.getVisibleChunkIfPresent(local3_1_m7d3b05041798ab77);
      return local5_2_m7d3b05041798ab77 == null ? null : local5_2_m7d3b05041798ab77.getChunkIfPresentUnchecked(ChunkStatus.INITIALIZE_LIGHT.getParent());
   }

   public void move(ServerPlayer arg0_m9fd4090228fdd860) {
      if (!arg0_m9fd4090228fdd860.isRemoved()) {
         this.chunkMap.move(arg0_m9fd4090228fdd860);
      }
   }

   boolean runDistanceManagerUpdates() {
      boolean local1_1_m238823808589852a = this.distanceManager.runAllUpdates(this.chunkMap);
      boolean local2_2_m238823808589852a = this.chunkMap.promoteChunkMap();
      this.chunkMap.runGenerationTasks();
      if (!local1_1_m238823808589852a && !local2_2_m238823808589852a) {
         return false;
      }

      this.clearCache();
      return true;
   }

   @Override
   public boolean hasChunk(int arg0_mb17913017a875200, int arg1_mb17913017a875200) {
      ChunkHolder local3_1_mb17913017a875200 = this.getVisibleChunkIfPresent(new ChunkPos(arg0_mb17913017a875200, arg1_mb17913017a875200).toLong());
      int local4_2_mb17913017a875200 = ChunkLevel.byStatus(ChunkStatus.FULL);
      return !this.chunkAbsent(local3_1_mb17913017a875200, local4_2_mb17913017a875200);
   }

   public void setSimulationDistance(int arg0_m91bcf1eb4b9b1a0e) {
      this.distanceManager.updateSimulationDistance(arg0_m91bcf1eb4b9b1a0e);
   }

   @Override
   public void setSpawnSettings(boolean arg0_mbda0fc78a476d0c8) {
      this.spawnEnemies = arg0_mbda0fc78a476d0c8;
      this.spawnFriendlies = this.spawnFriendlies;
   }

   public boolean isPositionTicking(long arg0_m54712edf8bd478f0) {
      if (!this.level.shouldTickBlocksAt(arg0_m54712edf8bd478f0)) {
         return false;
      }

      ChunkHolder local3_2_m54712edf8bd478f0 = this.getVisibleChunkIfPresent(arg0_m54712edf8bd478f0);
      return local3_2_m54712edf8bd478f0 == null
         ? false
         : local3_2_m54712edf8bd478f0.getTickingChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).isSuccess();
   }

   @Override
   public void updateChunkForced(ChunkPos arg0_m77a8d13e4780761a, boolean arg1_m77a8d13e4780761a) {
      this.distanceManager.updateChunkForced(arg0_m77a8d13e4780761a, arg1_m77a8d13e4780761a);
   }

   private boolean chunkAbsent(@Nullable ChunkHolder arg0_mf43d0326047c9894, int arg1_mf43d0326047c9894) {
      return arg0_mf43d0326047c9894 == null || arg0_mf43d0326047c9894.getTicketLevel() > arg1_mf43d0326047c9894;
   }

   @Nullable
   @net.minecraft.util.VisibleForDebug
   public NaturalSpawner.SpawnState getLastSpawnState() {
      return this.lastSpawnState;
   }

   public Level getLevel() {
      return this.level;
   }

   public RandomState randomState() {
      return this.chunkMap.randomState();
   }

   private void collectTickingChunks(List<LevelChunk> arg0_me94241360c4a1600) {
      this.chunkMap.forEachSpawnCandidateChunk(arg1_m8606ae8601e29314 -> {
         LevelChunk local3_1_m8606ae8601e29314 = arg1_m8606ae8601e29314.getTickingChunk();
         if (local3_1_m8606ae8601e29314 != null && this.level.isNaturalSpawningAllowed(arg1_m8606ae8601e29314.getPos())) {
            arg0_me94241360c4a1600.add(local3_1_m8606ae8601e29314);
         }
      });
   }

   @Nullable
   @Override
   public ChunkAccess getChunk(int arg0_m60de6cfda3d9c4dc, int arg1_m60de6cfda3d9c4dc, ChunkStatus arg2_m60de6cfda3d9c4dc, boolean arg3_m60de6cfda3d9c4dc) {
      if (Thread.currentThread() != this.mainThread) {
         return CompletableFuture.<ChunkAccess>supplyAsync(
               () -> this.getChunk(arg0_m60de6cfda3d9c4dc, arg1_m60de6cfda3d9c4dc, arg2_m60de6cfda3d9c4dc, arg3_m60de6cfda3d9c4dc), this.mainThreadProcessor
            )
            .join();
      }

      ProfilerFiller local5_2_m60de6cfda3d9c4dc = Profiler.get();
      local5_2_m60de6cfda3d9c4dc.incrementCounter("getChunk");
      long local6_3_m60de6cfda3d9c4dc = ChunkPos.asLong(arg0_m60de6cfda3d9c4dc, arg1_m60de6cfda3d9c4dc);

      for (int local8_4_m60de6cfda3d9c4dc = 0; local8_4_m60de6cfda3d9c4dc < 4; local8_4_m60de6cfda3d9c4dc++) {
         if (local6_3_m60de6cfda3d9c4dc == this.lastChunkPos[local8_4_m60de6cfda3d9c4dc]
            && arg2_m60de6cfda3d9c4dc == this.lastChunkStatus[local8_4_m60de6cfda3d9c4dc]) {
            ChunkAccess local9_5_m60de6cfda3d9c4dc = this.lastChunk[local8_4_m60de6cfda3d9c4dc];
            if (local9_5_m60de6cfda3d9c4dc != null || !arg3_m60de6cfda3d9c4dc) {
               return local9_5_m60de6cfda3d9c4dc;
            }
         }
      }

      local5_2_m60de6cfda3d9c4dc.incrementCounter("getChunkCacheMiss");
      CompletableFuture<ChunkResult<ChunkAccess>> local8_9_m60de6cfda3d9c4dc = this.getChunkFutureMainThread(
         arg0_m60de6cfda3d9c4dc, arg1_m60de6cfda3d9c4dc, arg2_m60de6cfda3d9c4dc, arg3_m60de6cfda3d9c4dc
      );
      this.mainThreadProcessor.managedBlock(local8_9_m60de6cfda3d9c4dc::isDone);
      ChunkResult<ChunkAccess> local9_10_m60de6cfda3d9c4dc = local8_9_m60de6cfda3d9c4dc.join();
      ChunkAccess local10_11_m60de6cfda3d9c4dc = local9_10_m60de6cfda3d9c4dc.orElse(null);
      if (local10_11_m60de6cfda3d9c4dc == null && arg3_m60de6cfda3d9c4dc) {
         throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Chunk not there when requested: " + local9_10_m60de6cfda3d9c4dc.getError()));
      }

      this.storeInCache(local6_3_m60de6cfda3d9c4dc, local10_11_m60de6cfda3d9c4dc, arg2_m60de6cfda3d9c4dc);
      return local10_11_m60de6cfda3d9c4dc;
   }

   public void onChunkReadyToSend(ChunkHolder arg0_m5b397dc51349b3bc) {
      if (arg0_m5b397dc51349b3bc.hasChangesToBroadcast()) {
         this.chunkHoldersToBroadcast.add(arg0_m5b397dc51349b3bc);
      }
   }

   public boolean pollTask() {
      return this.mainThreadProcessor.pollTask();
   }

   public void save(boolean arg0_mda33bc7f36ce155e) {
      this.runDistanceManagerUpdates();
      this.chunkMap.saveAllChunks(arg0_mda33bc7f36ce155e);
   }

   public DimensionDataStorage getDataStorage() {
      return this.dataStorage;
   }

   @Override
   public String gatherStats() {
      return Integer.toString(this.getLoadedChunksCount());
   }

   @Override
   public int getLoadedChunksCount() {
      return this.chunkMap.size();
   }

   public void broadcastAndSend(Entity arg0_m5de91a5b0f143a49, Packet<?> arg1_m5de91a5b0f143a49) {
      this.chunkMap.broadcastAndSend(arg0_m5de91a5b0f143a49, arg1_m5de91a5b0f143a49);
   }

   public ChunkGeneratorStructureState getGeneratorState() {
      return this.chunkMap.generatorState();
   }

   @Override
   public void close() throws IOException {
      this.save(true);
      this.dataStorage.close();
      this.lightEngine.close();
      this.chunkMap.close();
   }

   private void broadcastChangedChunks(ProfilerFiller arg0_mca7829f98f687153) {
      arg0_mca7829f98f687153.push("broadcast");

      for (ChunkHolder local3_2_mca7829f98f687153 : this.chunkHoldersToBroadcast) {
         LevelChunk local4_3_mca7829f98f687153 = local3_2_mca7829f98f687153.getTickingChunk();
         if (local4_3_mca7829f98f687153 != null) {
            local3_2_mca7829f98f687153.broadcastChanges(local4_3_mca7829f98f687153);
         }
      }

      this.chunkHoldersToBroadcast.clear();
      arg0_mca7829f98f687153.pop();
   }

   private CompletableFuture<ChunkResult<ChunkAccess>> getChunkFutureMainThread(
      int arg0_m8491536bb1691c8b, int arg1_m8491536bb1691c8b, ChunkStatus arg2_m8491536bb1691c8b, boolean arg3_m8491536bb1691c8b
   ) {
      ChunkPos local5_1_m8491536bb1691c8b = new ChunkPos(arg0_m8491536bb1691c8b, arg1_m8491536bb1691c8b);
      long local6_2_m8491536bb1691c8b = local5_1_m8491536bb1691c8b.toLong();
      int local8_3_m8491536bb1691c8b = ChunkLevel.byStatus(arg2_m8491536bb1691c8b);
      ChunkHolder local9_4_m8491536bb1691c8b = this.getVisibleChunkIfPresent(local6_2_m8491536bb1691c8b);
      if (arg3_m8491536bb1691c8b) {
         this.distanceManager.addTicket(TicketType.UNKNOWN, local5_1_m8491536bb1691c8b, local8_3_m8491536bb1691c8b, local5_1_m8491536bb1691c8b);
         if (this.chunkAbsent(local9_4_m8491536bb1691c8b, local8_3_m8491536bb1691c8b)) {
            ProfilerFiller local10_5_m8491536bb1691c8b = Profiler.get();
            local10_5_m8491536bb1691c8b.push("chunkLoad");
            this.runDistanceManagerUpdates();
            local9_4_m8491536bb1691c8b = this.getVisibleChunkIfPresent(local6_2_m8491536bb1691c8b);
            local10_5_m8491536bb1691c8b.pop();
            if (this.chunkAbsent(local9_4_m8491536bb1691c8b, local8_3_m8491536bb1691c8b)) {
               throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("No chunk holder after ticket has been added"));
            }
         }
      }

      return this.chunkAbsent(local9_4_m8491536bb1691c8b, local8_3_m8491536bb1691c8b)
         ? GenerationChunkHolder.UNLOADED_CHUNK_FUTURE
         : local9_4_m8491536bb1691c8b.scheduleChunkGenerationTask(arg2_m8491536bb1691c8b, this.chunkMap);
   }

   public ServerChunkCache(
      ServerLevel arg0_mca912547cf3d728d,
      LevelStorageSource.LevelStorageAccess arg1_mca912547cf3d728d,
      DataFixer arg2_mca912547cf3d728d,
      StructureTemplateManager arg3_mca912547cf3d728d,
      Executor arg4_mca912547cf3d728d,
      ChunkGenerator arg5_mca912547cf3d728d,
      int arg6_mca912547cf3d728d,
      int arg7_mca912547cf3d728d,
      boolean arg8_mca912547cf3d728d,
      ChunkProgressListener arg9_mca912547cf3d728d,
      ChunkStatusUpdateListener arg10_mca912547cf3d728d,
      Supplier<DimensionDataStorage> arg11_mca912547cf3d728d
   ) {
      this.level = arg0_mca912547cf3d728d;
      this.mainThreadProcessor = new ServerChunkCache.MainThreadExecutor(arg0_mca912547cf3d728d);
      this.mainThread = Thread.currentThread();
      Path local13_1_mca912547cf3d728d = arg1_mca912547cf3d728d.getDimensionPath(arg0_mca912547cf3d728d.dimension()).resolve("data");

      try {
         FileUtil.createDirectoriesSafe(local13_1_mca912547cf3d728d);
      } catch (IOException local14_4_mca912547cf3d728d) {
         LOGGER.error("Failed to create dimension data storage directory", local14_4_mca912547cf3d728d);
      }

      this.dataStorage = new DimensionDataStorage(local13_1_mca912547cf3d728d, arg2_mca912547cf3d728d, arg0_mca912547cf3d728d.registryAccess());
      this.chunkMap = new ChunkMap(
         arg0_mca912547cf3d728d,
         arg1_mca912547cf3d728d,
         arg2_mca912547cf3d728d,
         arg3_mca912547cf3d728d,
         arg4_mca912547cf3d728d,
         this.mainThreadProcessor,
         this,
         arg5_mca912547cf3d728d,
         arg9_mca912547cf3d728d,
         arg10_mca912547cf3d728d,
         arg11_mca912547cf3d728d,
         arg6_mca912547cf3d728d,
         arg8_mca912547cf3d728d
      );
      this.lightEngine = this.chunkMap.getLightEngine();
      this.distanceManager = this.chunkMap.getDistanceManager();
      this.distanceManager.updateSimulationDistance(arg7_mca912547cf3d728d);
      this.clearCache();
   }

   public ChunkScanAccess chunkScanner() {
      return this.chunkMap.chunkScanner();
   }

   @Nullable
   private ChunkHolder getVisibleChunkIfPresent(long arg0_m0934383ab556758a) {
      return this.chunkMap.getVisibleChunkIfPresent(arg0_m0934383ab556758a);
   }

   record ChunkAndHolder(LevelChunk chunk, ChunkHolder holder) {
   }

   final class MainThreadExecutor extends BlockableEventLoop<Runnable> {
      @Override
      protected void doRunTask(Runnable var1) {
         Profiler.get().incrementCounter("runTask");
         super.doRunTask(var1);
      }

      @Override
      protected boolean shouldRun(Runnable var1) {
         return true;
      }

      @Override
      public boolean pollTask() {
         if (ServerChunkCache.this.runDistanceManagerUpdates()) {
            return true;
         }

         ServerChunkCache.this.lightEngine.tryScheduleUpdate();
         return super.pollTask();
      }

      @Override
      public Runnable wrapRunnable(Runnable var1) {
         return var1;
      }

      @Override
      protected boolean scheduleExecutables() {
         return true;
      }

      MainThreadExecutor(Level var2) {
         super("Chunk source main thread executor for " + var2.dimension().location());
      }

      @Override
      protected Thread getRunningThread() {
         return ServerChunkCache.this.mainThread;
      }

      @Override
      public void managedBlock(BooleanSupplier var1) {
         super.managedBlock(() -> MinecraftServer.throwIfFatalException() && var1.getAsBoolean());
      }
   }
}
