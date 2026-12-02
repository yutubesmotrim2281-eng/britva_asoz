package net.minecraft.server.level.progress;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.slf4j.Logger;

public class LoggerChunkProgressListener implements ChunkProgressListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final int maxCount;
   private int count;
   private long startTime;
   private long nextTickTime = Long.MAX_VALUE;

   @Override
   public void updateSpawnPos(ChunkPos arg0_m336e00026a9001ee) {
      this.nextTickTime = Util.getMillis();
      this.startTime = this.nextTickTime;
   }

   public static LoggerChunkProgressListener create(int arg0_m54cf97d6011f93da) {
      int local1_1_m54cf97d6011f93da = ChunkProgressListener.calculateDiameter(arg0_m54cf97d6011f93da);
      return new LoggerChunkProgressListener(local1_1_m54cf97d6011f93da * local1_1_m54cf97d6011f93da);
   }

   @Override
   public void onStatusChange(ChunkPos arg0_m3ba4e4fea9828ac2, @Nullable ChunkStatus arg1_m3ba4e4fea9828ac2) {
      if (arg1_m3ba4e4fea9828ac2 == ChunkStatus.FULL) {
         this.count++;
      }

      int local3_2_m3ba4e4fea9828ac2 = this.getProgress();
      if (Util.getMillis() > this.nextTickTime) {
         this.nextTickTime += 500L;
         LOGGER.info(Component.translatable("menu.preparingSpawn", Mth.clamp(local3_2_m3ba4e4fea9828ac2, 0, 100)).getString());
      }
   }

   public static LoggerChunkProgressListener createCompleted() {
      return new LoggerChunkProgressListener(0);
   }

   @Override
   public void stop() {
      LOGGER.info("Time elapsed: {} ms", Util.getMillis() - this.startTime);
      this.nextTickTime = Long.MAX_VALUE;
   }

   private LoggerChunkProgressListener(int arg0_m795fe424169f5d71) {
      this.maxCount = arg0_m795fe424169f5d71;
   }

   @Override
   public void start() {
   }

   public static LoggerChunkProgressListener createFromGameruleRadius(int arg0_m272d696fe7a36ce9) {
      return arg0_m272d696fe7a36ce9 > 0 ? create(arg0_m272d696fe7a36ce9 + 1) : createCompleted();
   }

   public int getProgress() {
      return this.maxCount == 0 ? 100 : Mth.floor(this.count * 100.0F / this.maxCount);
   }
}
