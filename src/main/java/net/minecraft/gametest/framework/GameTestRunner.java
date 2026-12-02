package net.minecraft.gametest.framework;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

public class GameTestRunner {
   public static final int DEFAULT_TESTS_PER_ROW = 8;
   private static final Logger LOGGER = LogUtils.getLogger();
   final ServerLevel level;
   private final GameTestTicker testTicker;
   private final List<GameTestInfo> allTestInfos;
   private ImmutableList<GameTestBatch> batches;
   final List<GameTestBatchListener> batchListeners = Lists.newArrayList();
   private final List<GameTestInfo> scheduledForRerun = Lists.newArrayList();
   private final GameTestRunner.GameTestBatcher testBatcher;
   private boolean stopped = true;
   @Nullable
   GameTestBatch currentBatch;
   private final GameTestRunner.StructureSpawner existingStructureSpawner;
   private final GameTestRunner.StructureSpawner newStructureSpawner;
   final boolean haltOnError;

   private Optional<GameTestInfo> spawn(GameTestInfo arg0_mfb86c4d5cd2b2684) {
      return arg0_mfb86c4d5cd2b2684.getStructureBlockPos() == null
         ? this.newStructureSpawner.spawnStructure(arg0_mfb86c4d5cd2b2684)
         : this.existingStructureSpawner.spawnStructure(arg0_mfb86c4d5cd2b2684);
   }

   public List<GameTestInfo> getTestInfos() {
      return this.allTestInfos;
   }

   public void start() {
      this.stopped = false;
      this.runBatch(0);
   }

   public void rerunTest(GameTestInfo arg0_m91c69417c7cd10a0) {
      GameTestInfo local2_1_m91c69417c7cd10a0 = arg0_m91c69417c7cd10a0.copyReset();
      arg0_m91c69417c7cd10a0.getListeners()
         .forEach(arg2_m21576fa7af7c62f1 -> arg2_m21576fa7af7c62f1.testAddedForRerun(arg0_m91c69417c7cd10a0, local2_1_m91c69417c7cd10a0, this));
      this.allTestInfos.add(local2_1_m91c69417c7cd10a0);
      this.scheduledForRerun.add(local2_1_m91c69417c7cd10a0);
      if (this.stopped) {
         this.runScheduledRerunTests();
      }
   }

   public void stop() {
      this.stopped = true;
      if (this.currentBatch != null) {
         this.currentBatch.afterBatchFunction().accept(this.level);
      }
   }

   protected GameTestRunner(
      GameTestRunner.GameTestBatcher arg0_ma4bdb9de5c2ff368,
      Collection<GameTestBatch> arg1_ma4bdb9de5c2ff368,
      ServerLevel arg2_ma4bdb9de5c2ff368,
      GameTestTicker arg3_ma4bdb9de5c2ff368,
      GameTestRunner.StructureSpawner arg4_ma4bdb9de5c2ff368,
      GameTestRunner.StructureSpawner arg5_ma4bdb9de5c2ff368,
      boolean arg6_ma4bdb9de5c2ff368
   ) {
      this.level = arg2_ma4bdb9de5c2ff368;
      this.testTicker = arg3_ma4bdb9de5c2ff368;
      this.testBatcher = arg0_ma4bdb9de5c2ff368;
      this.existingStructureSpawner = arg4_ma4bdb9de5c2ff368;
      this.newStructureSpawner = arg5_ma4bdb9de5c2ff368;
      this.batches = ImmutableList.copyOf(arg1_ma4bdb9de5c2ff368);
      this.haltOnError = arg6_ma4bdb9de5c2ff368;
      this.allTestInfos = this.batches
         .stream()
         .flatMap(arg0_m62e263044ad09c9b -> arg0_m62e263044ad09c9b.gameTestInfos().stream())
         .collect(Util.toMutableList());
      arg3_ma4bdb9de5c2ff368.setRunner(this);
      this.allTestInfos.forEach(arg0_m1cf1a38d904fa08c -> arg0_m1cf1a38d904fa08c.addListener(new ReportGameListener()));
   }

   private void runScheduledRerunTests() {
      if (!this.scheduledForRerun.isEmpty()) {
         LOGGER.info(
            "Starting re-run of tests: {}",
            this.scheduledForRerun
               .stream()
               .map(arg0_mba12ddfaabdab8d9 -> arg0_mba12ddfaabdab8d9.getTestFunction().testName())
               .collect(Collectors.joining(", "))
         );
         this.batches = ImmutableList.copyOf(this.testBatcher.batch(this.scheduledForRerun));
         this.scheduledForRerun.clear();
         this.stopped = false;
         this.runBatch(0);
      } else {
         this.batches = ImmutableList.of();
         this.stopped = true;
      }
   }

   private Collection<GameTestInfo> createStructuresForBatch(Collection<GameTestInfo> arg0_m5025e2251845cb9f) {
      return arg0_m5025e2251845cb9f.stream().map(this::spawn).flatMap(Optional::stream).toList();
   }

   public static void clearMarkers(ServerLevel arg0_me40c73b4b6462b40) {
      DebugPackets.sendGameTestClearPacket(arg0_me40c73b4b6462b40);
   }

   void runBatch(final int arg0_maa8e72552942e4c5) {
      if (arg0_maa8e72552942e4c5 >= this.batches.size()) {
         this.runScheduledRerunTests();
      } else {
         this.currentBatch = this.batches.get(arg0_maa8e72552942e4c5);
         this.existingStructureSpawner.onBatchStart(this.level);
         this.newStructureSpawner.onBatchStart(this.level);
         Collection<GameTestInfo> local2_2_maa8e72552942e4c5 = this.createStructuresForBatch(this.currentBatch.gameTestInfos());
         String local3_3_maa8e72552942e4c5 = this.currentBatch.name();
         LOGGER.info("Running test batch '{}' ({} tests)...", local3_3_maa8e72552942e4c5, local2_2_maa8e72552942e4c5.size());
         this.currentBatch.beforeBatchFunction().accept(this.level);
         this.batchListeners.forEach(arg0_mc1c3e057f7552057 -> arg0_mc1c3e057f7552057.testBatchStarting(this.currentBatch));
         final MultipleTestTracker local4_4_maa8e72552942e4c5 = new MultipleTestTracker();
         local2_2_maa8e72552942e4c5.forEach(local4_4_maa8e72552942e4c5::addTestToTrack);
         local4_4_maa8e72552942e4c5.addListener(
            new GameTestListener() {
               @Override
               public void testFailed(GameTestInfo arg0_m4529ab5d11e75122, GameTestRunner arg1_m4529ab5d11e75122) {
                  if (GameTestRunner.this.haltOnError) {
                     GameTestRunner.this.currentBatch.afterBatchFunction().accept(GameTestRunner.this.level);
                     LongSet local3_1_m4529ab5d11e75122 = new LongArraySet(GameTestRunner.this.level.getForcedChunks());
                     local3_1_m4529ab5d11e75122.forEach(
                        arg0_m17ecd788b80a16e6 -> GameTestRunner.this.level
                           .setChunkForced(ChunkPos.getX(arg0_m17ecd788b80a16e6), ChunkPos.getZ(arg0_m17ecd788b80a16e6), false)
                     );
                     GameTestTicker.SINGLETON.clear();
                  } else {
                     this.testCompleted();
                  }
               }

               @Override
               public void testAddedForRerun(GameTestInfo arg0_m6986fa6c5c21e36a, GameTestInfo arg1_m6986fa6c5c21e36a, GameTestRunner arg2_m6986fa6c5c21e36a) {
               }

               @Override
               public void testStructureLoaded(GameTestInfo arg0_mcea5846c9c2a82e1) {
               }

               private void testCompleted() {
                  if (local4_4_maa8e72552942e4c5.isDone()) {
                     GameTestRunner.this.currentBatch.afterBatchFunction().accept(GameTestRunner.this.level);
                     GameTestRunner.this.batchListeners
                        .forEach(arg0_mde564b29e3f11912 -> arg0_mde564b29e3f11912.testBatchFinished(GameTestRunner.this.currentBatch));
                     LongSet local1_1_m7e408be209674011 = new LongArraySet(GameTestRunner.this.level.getForcedChunks());
                     local1_1_m7e408be209674011.forEach(
                        arg0_m9c31fe5e4699c954 -> GameTestRunner.this.level
                           .setChunkForced(ChunkPos.getX(arg0_m9c31fe5e4699c954), ChunkPos.getZ(arg0_m9c31fe5e4699c954), false)
                     );
                     GameTestRunner.this.runBatch(arg0_maa8e72552942e4c5 + 1);
                  }
               }

               @Override
               public void testPassed(GameTestInfo arg0_m9524683a83fc163a, GameTestRunner arg1_m9524683a83fc163a) {
                  this.testCompleted();
               }
            }
         );
         local2_2_maa8e72552942e4c5.forEach(this.testTicker::add);
      }
   }

   public void addListener(GameTestBatchListener arg0_mbcac804f63987fdc) {
      this.batchListeners.add(arg0_mbcac804f63987fdc);
   }

   public static class Builder {
      private final ServerLevel level;
      private final GameTestTicker testTicker = GameTestTicker.SINGLETON;
      private GameTestRunner.GameTestBatcher batcher = GameTestBatchFactory.fromGameTestInfo();
      private GameTestRunner.StructureSpawner existingStructureSpawner = GameTestRunner.StructureSpawner.IN_PLACE;
      private GameTestRunner.StructureSpawner newStructureSpawner = GameTestRunner.StructureSpawner.NOT_SET;
      private final Collection<GameTestBatch> batches;
      private boolean haltOnError = false;

      public static GameTestRunner.Builder fromBatches(Collection<GameTestBatch> arg0_m854b403baf0323a9, ServerLevel arg1_m854b403baf0323a9) {
         return new GameTestRunner.Builder(arg0_m854b403baf0323a9, arg1_m854b403baf0323a9);
      }

      public GameTestRunner.Builder haltOnError(boolean arg0_m8719dbbf00464b2c) {
         this.haltOnError = arg0_m8719dbbf00464b2c;
         return this;
      }

      public GameTestRunner.Builder newStructureSpawner(GameTestRunner.StructureSpawner arg0_m31f012f6c184199d) {
         this.newStructureSpawner = arg0_m31f012f6c184199d;
         return this;
      }

      public GameTestRunner.Builder existingStructureSpawner(StructureGridSpawner arg0_m7d87e72836e95b3f) {
         this.existingStructureSpawner = arg0_m7d87e72836e95b3f;
         return this;
      }

      private Builder(Collection<GameTestBatch> arg0_mae2e45b1ce920110, ServerLevel arg1_mae2e45b1ce920110) {
         this.batches = arg0_mae2e45b1ce920110;
         this.level = arg1_mae2e45b1ce920110;
      }

      public GameTestRunner build() {
         return new GameTestRunner(
            this.batcher, this.batches, this.level, this.testTicker, this.existingStructureSpawner, this.newStructureSpawner, this.haltOnError
         );
      }

      public static GameTestRunner.Builder fromInfo(Collection<GameTestInfo> arg0_m57279e70bde3fdc6, ServerLevel arg1_m57279e70bde3fdc6) {
         return fromBatches(GameTestBatchFactory.fromGameTestInfo().batch(arg0_m57279e70bde3fdc6), arg1_m57279e70bde3fdc6);
      }

      public GameTestRunner.Builder batcher(GameTestRunner.GameTestBatcher arg0_mb2ca4cdc4448d7a5) {
         this.batcher = arg0_mb2ca4cdc4448d7a5;
         return this;
      }
   }

   public interface GameTestBatcher {
      Collection<GameTestBatch> batch(Collection<GameTestInfo> var1);
   }

   public interface StructureSpawner {
      GameTestRunner.StructureSpawner IN_PLACE = var0 -> Optional.of(var0.prepareTestStructure().placeStructure().startExecution(1));
      GameTestRunner.StructureSpawner NOT_SET = var0 -> Optional.empty();

      default void onBatchStart(ServerLevel var1) {
      }

      Optional<GameTestInfo> spawnStructure(GameTestInfo var1);
   }
}
