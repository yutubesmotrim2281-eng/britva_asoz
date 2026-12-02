package net.minecraft.server.level.progress;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class StoringChunkProgressListener implements ChunkProgressListener {
   private final LoggerChunkProgressListener delegate;
   private final Long2ObjectOpenHashMap<ChunkStatus> statuses = new Long2ObjectOpenHashMap<>();
   private ChunkPos spawnPos = new ChunkPos(0, 0);
   private final int fullDiameter;
   private final int radius;
   private final int diameter;
   private boolean started;

   public int getFullDiameter() {
      return this.fullDiameter;
   }

   @Override
   public void onStatusChange(ChunkPos arg0_m45c07c508f5ee12a, @Nullable ChunkStatus arg1_m45c07c508f5ee12a) {
      if (this.started) {
         this.delegate.onStatusChange(arg0_m45c07c508f5ee12a, arg1_m45c07c508f5ee12a);
         if (arg1_m45c07c508f5ee12a == null) {
            this.statuses.remove(arg0_m45c07c508f5ee12a.toLong());
         } else {
            this.statuses.put(arg0_m45c07c508f5ee12a.toLong(), arg1_m45c07c508f5ee12a);
         }
      }
   }

   @Override
   public void stop() {
      this.started = false;
      this.delegate.stop();
   }

   public int getProgress() {
      return this.delegate.getProgress();
   }

   public static StoringChunkProgressListener createCompleted() {
      return new StoringChunkProgressListener(LoggerChunkProgressListener.createCompleted(), 0, 0, 0);
   }

   @Nullable
   public ChunkStatus getStatus(int arg0_m34d52a52db0e75c4, int arg1_m34d52a52db0e75c4) {
      return this.statuses.get(ChunkPos.asLong(arg0_m34d52a52db0e75c4 + this.spawnPos.x - this.radius, arg1_m34d52a52db0e75c4 + this.spawnPos.z - this.radius));
   }

   @Override
   public void start() {
      this.started = true;
      this.statuses.clear();
      this.delegate.start();
   }

   public static StoringChunkProgressListener createFromGameruleRadius(int arg0_m38e3cb1b1ee0dd20) {
      return arg0_m38e3cb1b1ee0dd20 > 0 ? create(arg0_m38e3cb1b1ee0dd20 + 1) : createCompleted();
   }

   public int getDiameter() {
      return this.diameter;
   }

   @Override
   public void updateSpawnPos(ChunkPos arg0_m6f35f5d85798c0b1) {
      if (this.started) {
         this.delegate.updateSpawnPos(arg0_m6f35f5d85798c0b1);
         this.spawnPos = arg0_m6f35f5d85798c0b1;
      }
   }

   public static StoringChunkProgressListener create(int arg0_m0d689653afdaafef) {
      LoggerChunkProgressListener local1_1_m0d689653afdaafef = LoggerChunkProgressListener.create(arg0_m0d689653afdaafef);
      int local2_2_m0d689653afdaafef = ChunkProgressListener.calculateDiameter(arg0_m0d689653afdaafef);
      int local3_3_m0d689653afdaafef = arg0_m0d689653afdaafef + ChunkLevel.RADIUS_AROUND_FULL_CHUNK;
      int local4_4_m0d689653afdaafef = ChunkProgressListener.calculateDiameter(local3_3_m0d689653afdaafef);
      return new StoringChunkProgressListener(local1_1_m0d689653afdaafef, local2_2_m0d689653afdaafef, local3_3_m0d689653afdaafef, local4_4_m0d689653afdaafef);
   }

   private StoringChunkProgressListener(
      LoggerChunkProgressListener arg0_m84195f1c5f420135, int arg1_m84195f1c5f420135, int arg2_m84195f1c5f420135, int arg3_m84195f1c5f420135
   ) {
      this.delegate = arg0_m84195f1c5f420135;
      this.fullDiameter = arg1_m84195f1c5f420135;
      this.radius = arg2_m84195f1c5f420135;
      this.diameter = arg3_m84195f1c5f420135;
   }
}
