package net.minecraft.world.level.chunk.storage;

import com.mojang.datafixers.DataFixer;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import org.apache.commons.io.FileUtils;

public class RecreatingSimpleRegionStorage extends SimpleRegionStorage {
   private final IOWorker writeWorker;
   private final Path writeFolder;

   @Override
   public CompletableFuture<Void> write(ChunkPos arg0_mc02eea0dc45caba6, @Nullable CompoundTag arg1_mc02eea0dc45caba6) {
      return this.writeWorker.store(arg0_mc02eea0dc45caba6, arg1_mc02eea0dc45caba6);
   }

   @Override
   public void close() throws IOException {
      super.close();
      this.writeWorker.close();
      if (this.writeFolder.toFile().exists()) {
         FileUtils.deleteDirectory(this.writeFolder.toFile());
      }
   }

   public RecreatingSimpleRegionStorage(
      RegionStorageInfo arg0_m459a5560f328d0c8,
      Path arg1_m459a5560f328d0c8,
      RegionStorageInfo arg2_m459a5560f328d0c8,
      Path arg3_m459a5560f328d0c8,
      DataFixer arg4_m459a5560f328d0c8,
      boolean arg5_m459a5560f328d0c8,
      DataFixTypes arg6_m459a5560f328d0c8
   ) {
      super(arg0_m459a5560f328d0c8, arg1_m459a5560f328d0c8, arg4_m459a5560f328d0c8, arg5_m459a5560f328d0c8, arg6_m459a5560f328d0c8);
      this.writeFolder = arg3_m459a5560f328d0c8;
      this.writeWorker = new IOWorker(arg2_m459a5560f328d0c8, arg3_m459a5560f328d0c8, arg5_m459a5560f328d0c8);
   }
}
