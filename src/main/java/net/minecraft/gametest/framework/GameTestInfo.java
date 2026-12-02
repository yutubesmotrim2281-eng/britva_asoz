package net.minecraft.gametest.framework;

import com.google.common.base.Stopwatch;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2LongMap.Entry;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.gametest.framework.GameTestTimeoutException;

public class GameTestInfo {
   private final TestFunction testFunction;
   @Nullable
   private BlockPos structureBlockPos;
   @Nullable
   private BlockPos northWestCorner;
   private final ServerLevel level;
   private final Collection<GameTestListener> listeners = Lists.newArrayList();
   private final int timeoutTicks;
   private final Collection<GameTestSequence> sequences = Lists.newCopyOnWriteArrayList();
   private final Object2LongMap<Runnable> runAtTickTimeMap = new Object2LongOpenHashMap<>();
   private long startTick;
   private int ticksToWaitForChunkLoading = 20;
   private boolean placedStructure;
   private boolean chunksLoaded;
   private long tickCount;
   private boolean started;
   private final RetryOptions retryOptions;
   private final Stopwatch timer = Stopwatch.createUnstarted();
   private boolean done;
   private final Rotation rotation;
   @Nullable
   private Throwable error;
   @Nullable
   private StructureBlockEntity structureBlockEntity;

   @Nullable
   public BlockPos getStructureBlockPos() {
      return this.structureBlockPos;
   }

   public GameTestInfo placeStructure() {
      if (this.placedStructure) {
         return this;
      }

      this.ticksToWaitForChunkLoading = 0;
      this.placedStructure = true;
      StructureBlockEntity local1_2_m2ca4ac7dba9f1d9c = this.getStructureBlockEntity();
      local1_2_m2ca4ac7dba9f1d9c.placeStructure(this.level);
      BoundingBox local2_3_m2ca4ac7dba9f1d9c = StructureUtils.getStructureBoundingBox(local1_2_m2ca4ac7dba9f1d9c);
      this.level.getBlockTicks().clearArea(local2_3_m2ca4ac7dba9f1d9c);
      this.level.clearBlockEvents(local2_3_m2ca4ac7dba9f1d9c);
      return this;
   }

   GameTestSequence createSequence() {
      GameTestSequence local1_1_m8ec62bdfd84512ee = new GameTestSequence(this);
      this.sequences.add(local1_1_m8ec62bdfd84512ee);
      return local1_1_m8ec62bdfd84512ee;
   }

   public long getRunTime() {
      return this.timer.elapsed(TimeUnit.MILLISECONDS);
   }

   public GameTestInfo startExecution(int arg0_mc9a946e14414b6b0) {
      this.startTick = this.level.getGameTime() + this.testFunction.setupTicks() + arg0_mc9a946e14414b6b0;
      this.timer.start();
      return this;
   }

   public int maxAttempts() {
      return this.testFunction.maxAttempts();
   }

   public Stream<GameTestListener> getListeners() {
      return this.listeners.stream();
   }

   private void tickInternal() {
      this.tickCount = this.level.getGameTime() - this.startTick;
      if (this.tickCount >= 0L) {
         if (!this.started) {
            this.startTest();
         }

         ObjectIterator<Entry<Runnable>> local1_2_mba73946932950d17 = this.runAtTickTimeMap.object2LongEntrySet().iterator();

         while (local1_2_mba73946932950d17.hasNext()) {
            Entry<Runnable> local2_3_mba73946932950d17 = local1_2_mba73946932950d17.next();
            if (local2_3_mba73946932950d17.getLongValue() <= this.tickCount) {
               try {
                  local2_3_mba73946932950d17.getKey().run();
               } catch (Exception local3_7_mba73946932950d17) {
                  this.fail(local3_7_mba73946932950d17);
               }

               local1_2_mba73946932950d17.remove();
            }
         }

         if (this.tickCount > this.timeoutTicks) {
            if (this.sequences.isEmpty()) {
               this.fail(new net.minecraft.gametest.framework.GameTestTimeoutException("Didn't succeed or fail within " + this.testFunction.maxTicks() + " ticks"));
            } else {
               this.sequences.forEach(arg0_m82e6f69af7dc797a -> arg0_m82e6f69af7dc797a.tickAndFailIfNotComplete(this.tickCount));
               if (this.error == null) {
                  this.fail(new net.minecraft.gametest.framework.GameTestTimeoutException("No sequences finished"));
               }
            }
         } else {
            this.sequences.forEach(arg0_mb3e0112f5746ea17 -> arg0_mb3e0112f5746ea17.tickAndContinue(this.tickCount));
         }
      }
   }

   @Nullable
   public Throwable getError() {
      return this.error;
   }

   public boolean isFlaky() {
      return this.testFunction.isFlaky();
   }

   private void startTest() {
      if (!this.started) {
         this.started = true;

         try {
            this.testFunction.run(new GameTestHelper(this));
         } catch (Exception local1_4_me4043f29e6ce77c7) {
            this.fail(local1_4_me4043f29e6ce77c7);
         }
      }
   }

   public void setRunAtTickTime(long arg0_ma23a6569a247422e, Runnable arg1_ma23a6569a247422e) {
      this.runAtTickTimeMap.put(arg1_ma23a6569a247422e, arg0_ma23a6569a247422e);
   }

   public boolean hasSucceeded() {
      return this.done && this.error == null;
   }

   private boolean ensureStructureIsPlaced() {
      if (this.placedStructure) {
         return true;
      } else if (this.ticksToWaitForChunkLoading > 0) {
         this.ticksToWaitForChunkLoading--;
         return false;
      } else {
         this.placeStructure().startExecution(0);
         return true;
      }
   }

   public void fail(Throwable arg0_m3ce2795f97c6ce64) {
      this.error = arg0_m3ce2795f97c6ce64;
      this.finish();
   }

   public String getStructureName() {
      return this.testFunction.structureName();
   }

   public AABB getStructureBounds() {
      StructureBlockEntity local1_1_m34a0ef2e73114230 = this.getStructureBlockEntity();
      return StructureUtils.getStructureBounds(local1_1_m34a0ef2e73114230);
   }

   public void addListener(GameTestListener arg0_ma34ae03824a924fd) {
      this.listeners.add(arg0_ma34ae03824a924fd);
   }

   public String getTestName() {
      return this.testFunction.testName();
   }

   public void tick(GameTestRunner arg0_m3cb060f7aea59dd9) {
      if (!this.isDone()) {
         if (this.structureBlockEntity == null) {
            this.fail(new IllegalStateException("Running test without structure block entity"));
         }

         if (this.chunksLoaded
            || StructureUtils.getStructureBoundingBox(this.structureBlockEntity)
               .intersectingChunks()
               .allMatch(arg0_m9d720895e00aaecf -> this.level.isPositionEntityTicking(arg0_m9d720895e00aaecf.getWorldPosition()))) {
            this.chunksLoaded = true;
            if (this.ensureStructureIsPlaced()) {
               this.tickInternal();
               if (this.isDone()) {
                  if (this.error != null) {
                     this.listeners.forEach(arg1_me4f9082798e709bd -> arg1_me4f9082798e709bd.testFailed(this, arg0_m3cb060f7aea59dd9));
                  } else {
                     this.listeners.forEach(arg1_m22ee7bb0f0ffde7b -> arg1_m22ee7bb0f0ffde7b.testPassed(this, arg0_m3cb060f7aea59dd9));
                  }
               }
            }
         }
      }
   }

   public boolean hasFailed() {
      return this.error != null;
   }

   public int requiredSuccesses() {
      return this.testFunction.requiredSuccesses();
   }

   public BlockPos getTestOrigin() {
      return StructureUtils.getStructureOrigin(this.structureBlockEntity);
   }

   public GameTestInfo(
      TestFunction arg0_m3fdcd4867a08422f, Rotation arg1_m3fdcd4867a08422f, ServerLevel arg2_m3fdcd4867a08422f, RetryOptions arg3_m3fdcd4867a08422f
   ) {
      this.testFunction = arg0_m3fdcd4867a08422f;
      this.level = arg2_m3fdcd4867a08422f;
      this.retryOptions = arg3_m3fdcd4867a08422f;
      this.timeoutTicks = arg0_m3fdcd4867a08422f.maxTicks();
      this.rotation = arg0_m3fdcd4867a08422f.rotation().getRotated(arg1_m3fdcd4867a08422f);
   }

   public ServerLevel getLevel() {
      return this.level;
   }

   @Override
   public String toString() {
      return this.getTestName();
   }

   long getTick() {
      return this.tickCount;
   }

   public TestFunction getTestFunction() {
      return this.testFunction;
   }

   void setStructureBlockPos(BlockPos arg0_m9a1d8831f0125a62) {
      this.structureBlockPos = arg0_m9a1d8831f0125a62;
   }

   public Rotation getRotation() {
      return this.rotation;
   }

   public RetryOptions retryOptions() {
      return this.retryOptions;
   }

   public StructureBlockEntity getStructureBlockEntity() {
      if (this.structureBlockEntity == null) {
         if (this.structureBlockPos == null) {
            throw new IllegalStateException("Could not find a structureBlockEntity for this GameTestInfo");
         }

         this.structureBlockEntity = (StructureBlockEntity)this.level.getBlockEntity(this.structureBlockPos);
         if (this.structureBlockEntity == null) {
            throw new IllegalStateException("Could not find a structureBlockEntity at the given coordinate " + this.structureBlockPos);
         }
      }

      return this.structureBlockEntity;
   }

   public void setNorthWestCorner(BlockPos arg0_mdffbc7c526ef62e8) {
      this.northWestCorner = arg0_mdffbc7c526ef62e8;
   }

   private void finish() {
      if (!this.done) {
         this.done = true;
         if (this.timer.isRunning()) {
            this.timer.stop();
         }
      }
   }

   public int getTimeoutTicks() {
      return this.timeoutTicks;
   }

   public boolean isRequired() {
      return this.testFunction.required();
   }

   public boolean isOptional() {
      return !this.testFunction.required();
   }

   public BlockPos getOrCalculateNorthwestCorner() {
      if (this.northWestCorner == null) {
         BoundingBox local1_1_m44c883e78216813b = StructureUtils.getStructureBoundingBox(this.getStructureBlockEntity());
         this.northWestCorner = new BlockPos(local1_1_m44c883e78216813b.minX(), local1_1_m44c883e78216813b.minY(), local1_1_m44c883e78216813b.minZ());
      }

      return this.northWestCorner;
   }

   public GameTestInfo prepareTestStructure() {
      BlockPos local1_1_m99f4b40afd5dce82 = this.getOrCalculateNorthwestCorner();
      this.structureBlockEntity = StructureUtils.prepareTestStructure(this, local1_1_m99f4b40afd5dce82, this.getRotation(), this.level);
      this.structureBlockPos = this.structureBlockEntity.getBlockPos();
      StructureUtils.addCommandBlockAndButtonToStartTest(this.structureBlockPos, new BlockPos(1, 0, -1), this.getRotation(), this.level);
      StructureUtils.encaseStructure(this.getStructureBounds(), this.level, !this.testFunction.skyAccess());
      this.listeners.forEach(arg0_ma63bef20e668a528 -> arg0_ma63bef20e668a528.testStructureLoaded(this));
      return this;
   }

   public GameTestInfo copyReset() {
      GameTestInfo local1_1_m1dd6bdeac8dfa3c7 = new GameTestInfo(this.testFunction, this.rotation, this.level, this.retryOptions());
      if (this.northWestCorner != null) {
         local1_1_m1dd6bdeac8dfa3c7.setNorthWestCorner(this.northWestCorner);
      }

      if (this.structureBlockPos != null) {
         local1_1_m1dd6bdeac8dfa3c7.setStructureBlockPos(this.structureBlockPos);
      }

      return local1_1_m1dd6bdeac8dfa3c7;
   }

   public boolean hasStarted() {
      return this.started;
   }

   public void succeed() {
      if (this.error == null) {
         this.finish();
         AABB local1_1_m4609440f9e23787c = this.getStructureBounds();
         List<Entity> local2_2_m4609440f9e23787c = this.getLevel()
            .getEntitiesOfClass(Entity.class, local1_1_m4609440f9e23787c.inflate(1.0), arg0_mab985939c256a6a9 -> !(arg0_mab985939c256a6a9 instanceof Player));
         local2_2_m4609440f9e23787c.forEach(arg0_m37ff7b4dfda41ad7 -> arg0_m37ff7b4dfda41ad7.remove(Entity.RemovalReason.DISCARDED));
      }
   }

   public boolean isDone() {
      return this.done;
   }
}
