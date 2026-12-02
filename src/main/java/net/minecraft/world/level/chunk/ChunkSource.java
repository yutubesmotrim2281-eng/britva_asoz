package net.minecraft.world.level.chunk;

import java.io.IOException;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LevelLightEngine;

public abstract class ChunkSource implements LightChunkGetter, AutoCloseable {
   public void updateChunkForced(ChunkPos arg0_mfd8c971270d5f077, boolean arg1_mfd8c971270d5f077) {
   }

   public void setSpawnSettings(boolean arg0_m1e40fd2592aa3b7d) {
   }

   public abstract void tick(BooleanSupplier var1, boolean var2);

   public abstract LevelLightEngine getLightEngine();

   @Nullable
   public LevelChunk getChunk(int arg0_maf8aafb6209d8826, int arg1_maf8aafb6209d8826, boolean arg2_maf8aafb6209d8826) {
      return (LevelChunk)this.getChunk(arg0_maf8aafb6209d8826, arg1_maf8aafb6209d8826, ChunkStatus.FULL, arg2_maf8aafb6209d8826);
   }

   @Nullable
   public LevelChunk getChunkNow(int arg0_md4a8fe154cecb5ee, int arg1_md4a8fe154cecb5ee) {
      return this.getChunk(arg0_md4a8fe154cecb5ee, arg1_md4a8fe154cecb5ee, false);
   }

   public void onSectionEmptinessChanged(int arg0_mfb659db9153fb115, int arg1_mfb659db9153fb115, int arg2_mfb659db9153fb115, boolean arg3_mfb659db9153fb115) {
   }

   @Nullable
   public abstract ChunkAccess getChunk(int var1, int var2, ChunkStatus var3, boolean var4);

   public abstract String gatherStats();

   public boolean hasChunk(int arg0_m9ed54b0139945c79, int arg1_m9ed54b0139945c79) {
      return this.getChunk(arg0_m9ed54b0139945c79, arg1_m9ed54b0139945c79, ChunkStatus.FULL, false) != null;
   }

   public abstract int getLoadedChunksCount();

   @Override
   public void close() throws IOException {
   }

   @Nullable
   @Override
   public LightChunk getChunkForLighting(int arg0_m41eff28c9b9d068e, int arg1_m41eff28c9b9d068e) {
      return this.getChunk(arg0_m41eff28c9b9d068e, arg1_m41eff28c9b9d068e, ChunkStatus.EMPTY, false);
   }
}
