package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class LightEngine<M extends DataLayerStorageMap<M>, S extends LayerLightSectionStorage<M>> implements LayerLightEventListener {
   public static final int MAX_LEVEL = 15;
   protected static final int MIN_OPACITY = 1;
   protected static final long PULL_LIGHT_IN_ENTRY = LightEngine.QueueEntry.decreaseAllDirections(1);
   private static final int MIN_QUEUE_SIZE = 512;
   protected static final Direction[] PROPAGATION_DIRECTIONS = Direction.values();
   protected final LightChunkGetter chunkSource;
   protected final S storage;
   private final LongOpenHashSet blockNodesToCheck = new LongOpenHashSet(512, 0.5F);
   private final LongArrayFIFOQueue decreaseQueue = new LongArrayFIFOQueue();
   private final LongArrayFIFOQueue increaseQueue = new LongArrayFIFOQueue();
   private static final int CACHE_SIZE = 2;
   private final long[] lastChunkPos = new long[2];
   private final LightChunk[] lastChunk = new LightChunk[2];

   protected void enqueueIncrease(long arg0_mcf7e6ffe59ca2ad8, long arg1_mcf7e6ffe59ca2ad8) {
      this.increaseQueue.enqueue(arg0_mcf7e6ffe59ca2ad8);
      this.increaseQueue.enqueue(arg1_mcf7e6ffe59ca2ad8);
   }

   protected abstract void propagateDecrease(long var1, long var3);

   private void clearChunkCache() {
      Arrays.fill(this.lastChunkPos, ChunkPos.INVALID_CHUNK_POS);
      Arrays.fill(this.lastChunk, null);
   }

   protected void enqueueDecrease(long arg0_m991580ba7356ffe6, long arg1_m991580ba7356ffe6) {
      this.decreaseQueue.enqueue(arg0_m991580ba7356ffe6);
      this.decreaseQueue.enqueue(arg1_m991580ba7356ffe6);
   }

   @Override
   public void setLightEnabled(ChunkPos arg0_m0ff74568b294785c, boolean arg1_m0ff74568b294785c) {
      this.storage.setLightEnabled(SectionPos.getZeroNode(arg0_m0ff74568b294785c.x, arg0_m0ff74568b294785c.z), arg1_m0ff74568b294785c);
   }

   public static VoxelShape getOcclusionShape(BlockState arg0_mc5f667a011d0e6fb, Direction arg1_mc5f667a011d0e6fb) {
      return isEmptyShape(arg0_mc5f667a011d0e6fb) ? Shapes.empty() : arg0_mc5f667a011d0e6fb.getFaceOcclusionShape(arg1_mc5f667a011d0e6fb);
   }

   protected abstract void checkNode(long var1);

   @Override
   public boolean hasLightWork() {
      return this.storage.hasInconsistencies() || !this.blockNodesToCheck.isEmpty() || !this.decreaseQueue.isEmpty() || !this.increaseQueue.isEmpty();
   }

   public static int getLightBlockInto(
      BlockState arg0_m27deedcb55ed225d, BlockState arg1_m27deedcb55ed225d, Direction arg2_m27deedcb55ed225d, int arg3_m27deedcb55ed225d
   ) {
      boolean local4_1_m27deedcb55ed225d = isEmptyShape(arg0_m27deedcb55ed225d);
      boolean local5_2_m27deedcb55ed225d = isEmptyShape(arg1_m27deedcb55ed225d);
      if (local4_1_m27deedcb55ed225d && local5_2_m27deedcb55ed225d) {
         return arg3_m27deedcb55ed225d;
      }

      VoxelShape local6_6_m27deedcb55ed225d = local4_1_m27deedcb55ed225d ? Shapes.empty() : arg0_m27deedcb55ed225d.getOcclusionShape();
      VoxelShape local7_9_m27deedcb55ed225d = local5_2_m27deedcb55ed225d ? Shapes.empty() : arg1_m27deedcb55ed225d.getOcclusionShape();
      return Shapes.mergedFaceOccludes(local6_6_m27deedcb55ed225d, local7_9_m27deedcb55ed225d, arg2_m27deedcb55ed225d) ? 16 : arg3_m27deedcb55ed225d;
   }

   @Nullable
   @Override
   public DataLayer getDataLayerData(SectionPos arg0_m9793f21dbe86f7c1) {
      return this.storage.getDataLayerData(arg0_m9793f21dbe86f7c1.asLong());
   }

   public static boolean hasDifferentLightProperties(BlockState arg0_m39378c9f6a867a48, BlockState arg1_m39378c9f6a867a48) {
      return arg1_m39378c9f6a867a48 == arg0_m39378c9f6a867a48
         ? false
         : arg1_m39378c9f6a867a48.getLightBlock() != arg0_m39378c9f6a867a48.getLightBlock()
            || arg1_m39378c9f6a867a48.getLightEmission() != arg0_m39378c9f6a867a48.getLightEmission()
            || arg1_m39378c9f6a867a48.useShapeForLightOcclusion()
            || arg0_m39378c9f6a867a48.useShapeForLightOcclusion();
   }

   public LayerLightSectionStorage.SectionType getDebugSectionType(long arg0_m4368fe69184ba622) {
      return this.storage.getDebugSectionType(arg0_m4368fe69184ba622);
   }

   private int propagateDecreases() {
      int local1_1_m1db88dab6c22f3ee;
      for (local1_1_m1db88dab6c22f3ee = 0; !this.decreaseQueue.isEmpty(); local1_1_m1db88dab6c22f3ee++) {
         long local2_2_m1db88dab6c22f3ee = this.decreaseQueue.dequeueLong();
         long local4_3_m1db88dab6c22f3ee = this.decreaseQueue.dequeueLong();
         this.propagateDecrease(local2_2_m1db88dab6c22f3ee, local4_3_m1db88dab6c22f3ee);
      }

      return local1_1_m1db88dab6c22f3ee;
   }

   @Override
   public int getLightValue(BlockPos arg0_ma28a68ed51d85efc) {
      return this.storage.getLightValue(arg0_ma28a68ed51d85efc.asLong());
   }

   public String getDebugData(long arg0_m3502210f3b6d0a62) {
      return this.getDebugSectionType(arg0_m3502210f3b6d0a62).display();
   }

   protected boolean shapeOccludes(BlockState arg0_m597720767f1a2ade, BlockState arg1_m597720767f1a2ade, Direction arg2_m597720767f1a2ade) {
      VoxelShape local4_1_m597720767f1a2ade = getOcclusionShape(arg0_m597720767f1a2ade, arg2_m597720767f1a2ade);
      VoxelShape local5_2_m597720767f1a2ade = getOcclusionShape(arg1_m597720767f1a2ade, arg2_m597720767f1a2ade.getOpposite());
      return Shapes.faceShapeOccludes(local4_1_m597720767f1a2ade, local5_2_m597720767f1a2ade);
   }

   protected BlockState getState(BlockPos arg0_m8f03b889b1630cb0) {
      int local2_1_m8f03b889b1630cb0 = SectionPos.blockToSectionCoord(arg0_m8f03b889b1630cb0.getX());
      int local3_2_m8f03b889b1630cb0 = SectionPos.blockToSectionCoord(arg0_m8f03b889b1630cb0.getZ());
      LightChunk local4_3_m8f03b889b1630cb0 = this.getChunk(local2_1_m8f03b889b1630cb0, local3_2_m8f03b889b1630cb0);
      return local4_3_m8f03b889b1630cb0 == null ? Blocks.BEDROCK.defaultBlockState() : local4_3_m8f03b889b1630cb0.getBlockState(arg0_m8f03b889b1630cb0);
   }

   protected LightEngine(LightChunkGetter arg0_m8690019e62e1bf98, S arg1_m8690019e62e1bf98) {
      this.chunkSource = arg0_m8690019e62e1bf98;
      this.storage = arg1_m8690019e62e1bf98;
      this.clearChunkCache();
   }

   public void retainData(ChunkPos arg0_m835369f4d6e84088, boolean arg1_m835369f4d6e84088) {
      this.storage.retainData(SectionPos.getZeroNode(arg0_m835369f4d6e84088.x, arg0_m835369f4d6e84088.z), arg1_m835369f4d6e84088);
   }

   protected static boolean isEmptyShape(BlockState arg0_m84a4cf4d8d225c73) {
      return !arg0_m84a4cf4d8d225c73.canOcclude() || !arg0_m84a4cf4d8d225c73.useShapeForLightOcclusion();
   }

   private int propagateIncreases() {
      int local1_1_m21f1dd650a9d44ce;
      for (local1_1_m21f1dd650a9d44ce = 0; !this.increaseQueue.isEmpty(); local1_1_m21f1dd650a9d44ce++) {
         long local2_2_m21f1dd650a9d44ce = this.increaseQueue.dequeueLong();
         long local4_3_m21f1dd650a9d44ce = this.increaseQueue.dequeueLong();
         int local6_4_m21f1dd650a9d44ce = this.storage.getStoredLevel(local2_2_m21f1dd650a9d44ce);
         int local7_5_m21f1dd650a9d44ce = LightEngine.QueueEntry.getFromLevel(local4_3_m21f1dd650a9d44ce);
         if (LightEngine.QueueEntry.isIncreaseFromEmission(local4_3_m21f1dd650a9d44ce) && local6_4_m21f1dd650a9d44ce < local7_5_m21f1dd650a9d44ce) {
            this.storage.setStoredLevel(local2_2_m21f1dd650a9d44ce, local7_5_m21f1dd650a9d44ce);
            local6_4_m21f1dd650a9d44ce = local7_5_m21f1dd650a9d44ce;
         }

         if (local6_4_m21f1dd650a9d44ce == local7_5_m21f1dd650a9d44ce) {
            this.propagateIncrease(local2_2_m21f1dd650a9d44ce, local4_3_m21f1dd650a9d44ce, local6_4_m21f1dd650a9d44ce);
         }
      }

      return local1_1_m21f1dd650a9d44ce;
   }

   @Override
   public int runLightUpdates() {
      LongIterator local1_1_mcc49ff92f7978590 = this.blockNodesToCheck.iterator();

      while (local1_1_mcc49ff92f7978590.hasNext()) {
         this.checkNode(local1_1_mcc49ff92f7978590.nextLong());
      }

      this.blockNodesToCheck.clear();
      this.blockNodesToCheck.trim(512);
      int local2_3_mcc49ff92f7978590 = 0;
      local2_3_mcc49ff92f7978590 += this.propagateDecreases();
      local2_3_mcc49ff92f7978590 += this.propagateIncreases();
      this.clearChunkCache();
      this.storage.markNewInconsistencies(this);
      this.storage.swapSectionMap();
      return local2_3_mcc49ff92f7978590;
   }

   protected int getOpacity(BlockState arg0_m68a3529118dd1613) {
      return Math.max(1, arg0_m68a3529118dd1613.getLightBlock());
   }

   @Override
   public void checkBlock(BlockPos arg0_mc54492e76150e387) {
      this.blockNodesToCheck.add(arg0_mc54492e76150e387.asLong());
   }

   protected abstract void propagateIncrease(long var1, long var3, int var5);

   @Nullable
   protected LightChunk getChunk(int arg0_mebc093ef1c0004f3, int arg1_mebc093ef1c0004f3) {
      long local3_1_mebc093ef1c0004f3 = ChunkPos.asLong(arg0_mebc093ef1c0004f3, arg1_mebc093ef1c0004f3);

      for (int local5_2_mebc093ef1c0004f3 = 0; local5_2_mebc093ef1c0004f3 < 2; local5_2_mebc093ef1c0004f3++) {
         if (local3_1_mebc093ef1c0004f3 == this.lastChunkPos[local5_2_mebc093ef1c0004f3]) {
            return this.lastChunk[local5_2_mebc093ef1c0004f3];
         }
      }

      LightChunk local5_5_mebc093ef1c0004f3 = this.chunkSource.getChunkForLighting(arg0_mebc093ef1c0004f3, arg1_mebc093ef1c0004f3);

      for (int local6_6_mebc093ef1c0004f3 = 1; local6_6_mebc093ef1c0004f3 > 0; local6_6_mebc093ef1c0004f3--) {
         this.lastChunkPos[local6_6_mebc093ef1c0004f3] = this.lastChunkPos[local6_6_mebc093ef1c0004f3 - 1];
         this.lastChunk[local6_6_mebc093ef1c0004f3] = this.lastChunk[local6_6_mebc093ef1c0004f3 - 1];
      }

      this.lastChunkPos[0] = local3_1_mebc093ef1c0004f3;
      this.lastChunk[0] = local5_5_mebc093ef1c0004f3;
      return local5_5_mebc093ef1c0004f3;
   }

   @Override
   public void updateSectionStatus(SectionPos arg0_m4df0813e03af1838, boolean arg1_m4df0813e03af1838) {
      this.storage.updateSectionStatus(arg0_m4df0813e03af1838.asLong(), arg1_m4df0813e03af1838);
   }

   public void queueSectionData(long arg0_m14a9f07536200976, @Nullable DataLayer arg1_m14a9f07536200976) {
      this.storage.queueSectionData(arg0_m14a9f07536200976, arg1_m14a9f07536200976);
   }

   public static class QueueEntry {
      private static final int FROM_LEVEL_BITS = 4;
      private static final int DIRECTION_BITS = 6;
      private static final long LEVEL_MASK = 15L;
      private static final long DIRECTIONS_MASK = 1008L;
      private static final long FLAG_FROM_EMPTY_SHAPE = 1024L;
      private static final long FLAG_INCREASE_FROM_EMISSION = 2048L;

      private static long withLevel(long arg0_m8302c1e2ebbddb90, int arg1_m8302c1e2ebbddb90) {
         return arg0_m8302c1e2ebbddb90 & -16L | arg1_m8302c1e2ebbddb90 & 15L;
      }

      public static long decreaseSkipOneDirection(int arg0_m323f1613217b9ee5, Direction arg1_m323f1613217b9ee5) {
         long local2_1_m323f1613217b9ee5 = withoutDirection(1008L, arg1_m323f1613217b9ee5);
         return withLevel(local2_1_m323f1613217b9ee5, arg0_m323f1613217b9ee5);
      }

      public static boolean shouldPropagateInDirection(long arg0_m3095a73d2f0e4656, Direction arg1_m3095a73d2f0e4656) {
         return (arg0_m3095a73d2f0e4656 & 1L << arg1_m3095a73d2f0e4656.ordinal() + 4) != 0L;
      }

      public static long decreaseAllDirections(int arg0_mdd7426185204cc0e) {
         return withLevel(1008L, arg0_mdd7426185204cc0e);
      }

      public static long increaseSkipOneDirection(int arg0_m678774cb3d738cd8, boolean arg1_m678774cb3d738cd8, Direction arg2_m678774cb3d738cd8) {
         long local3_1_m678774cb3d738cd8 = withoutDirection(1008L, arg2_m678774cb3d738cd8);
         if (arg1_m678774cb3d738cd8) {
            local3_1_m678774cb3d738cd8 |= 1024L;
         }

         return withLevel(local3_1_m678774cb3d738cd8, arg0_m678774cb3d738cd8);
      }

      private static long withDirection(long arg0_mc37a152874427f71, Direction arg1_mc37a152874427f71) {
         return arg0_mc37a152874427f71 | 1L << arg1_mc37a152874427f71.ordinal() + 4;
      }

      private static long withoutDirection(long arg0_m5186ba576d3ad3d3, Direction arg1_m5186ba576d3ad3d3) {
         return arg0_m5186ba576d3ad3d3 & ~(1L << arg1_m5186ba576d3ad3d3.ordinal() + 4);
      }

      public static boolean isFromEmptyShape(long arg0_m9258683771a6c16a) {
         return (arg0_m9258683771a6c16a & 1024L) != 0L;
      }

      public static long increaseSkySourceInDirections(
         boolean arg0_mc03d0d3695733d5e,
         boolean arg1_mc03d0d3695733d5e,
         boolean arg2_mc03d0d3695733d5e,
         boolean arg3_mc03d0d3695733d5e,
         boolean arg4_mc03d0d3695733d5e
      ) {
         long local5_1_mc03d0d3695733d5e = withLevel(0L, 15);
         if (arg0_mc03d0d3695733d5e) {
            local5_1_mc03d0d3695733d5e = withDirection(local5_1_mc03d0d3695733d5e, Direction.DOWN);
         }

         if (arg1_mc03d0d3695733d5e) {
            local5_1_mc03d0d3695733d5e = withDirection(local5_1_mc03d0d3695733d5e, Direction.NORTH);
         }

         if (arg2_mc03d0d3695733d5e) {
            local5_1_mc03d0d3695733d5e = withDirection(local5_1_mc03d0d3695733d5e, Direction.SOUTH);
         }

         if (arg3_mc03d0d3695733d5e) {
            local5_1_mc03d0d3695733d5e = withDirection(local5_1_mc03d0d3695733d5e, Direction.WEST);
         }

         if (arg4_mc03d0d3695733d5e) {
            local5_1_mc03d0d3695733d5e = withDirection(local5_1_mc03d0d3695733d5e, Direction.EAST);
         }

         return local5_1_mc03d0d3695733d5e;
      }

      public static long increaseOnlyOneDirection(int arg0_m0065f3238bd90b2d, boolean arg1_m0065f3238bd90b2d, Direction arg2_m0065f3238bd90b2d) {
         long local3_1_m0065f3238bd90b2d = 0L;
         if (arg1_m0065f3238bd90b2d) {
            local3_1_m0065f3238bd90b2d |= 1024L;
         }

         local3_1_m0065f3238bd90b2d = withDirection(local3_1_m0065f3238bd90b2d, arg2_m0065f3238bd90b2d);
         return withLevel(local3_1_m0065f3238bd90b2d, arg0_m0065f3238bd90b2d);
      }

      public static boolean isIncreaseFromEmission(long arg0_m811934da3dbf7a56) {
         return (arg0_m811934da3dbf7a56 & 2048L) != 0L;
      }

      public static long increaseLightFromEmission(int arg0_m516333df7c6420e5, boolean arg1_m516333df7c6420e5) {
         long local2_1_m516333df7c6420e5 = 1008L;
         local2_1_m516333df7c6420e5 |= 2048L;
         if (arg1_m516333df7c6420e5) {
            local2_1_m516333df7c6420e5 |= 1024L;
         }

         return withLevel(local2_1_m516333df7c6420e5, arg0_m516333df7c6420e5);
      }

      public static int getFromLevel(long arg0_m58d6bc22f7c75d46) {
         return (int)(arg0_m58d6bc22f7c75d46 & 15L);
      }
   }
}
