package net.minecraft.server.level.progress;

import javax.annotation.Nullable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkProgressListener {
   void onStatusChange(ChunkPos var1, @Nullable ChunkStatus var2);

   void start();

   static int calculateDiameter(int arg0_m74fbb03278bec44a) {
      return 2 * arg0_m74fbb03278bec44a + 1;
   }

   void stop();

   void updateSpawnPos(ChunkPos var1);
}
