package net.minecraft.world.level.chunk.storage;

import com.mojang.datafixers.DataFixer;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import org.apache.commons.io.FileUtils;

public class RecreatingChunkStorage extends ChunkStorage {
   private final IOWorker writeWorker;
   private final Path writeFolder;

   public RecreatingChunkStorage(
      RegionStorageInfo arg0_mc9db8faea82bd975,
      Path arg1_mc9db8faea82bd975,
      RegionStorageInfo arg2_mc9db8faea82bd975,
      Path arg3_mc9db8faea82bd975,
      DataFixer arg4_mc9db8faea82bd975,
      boolean arg5_mc9db8faea82bd975
   ) {
      super(arg0_mc9db8faea82bd975, arg1_mc9db8faea82bd975, arg4_mc9db8faea82bd975, arg5_mc9db8faea82bd975);
      this.writeFolder = arg3_mc9db8faea82bd975;
      this.writeWorker = new IOWorker(arg2_mc9db8faea82bd975, arg3_mc9db8faea82bd975, arg5_mc9db8faea82bd975);
   }

   @Override
   public CompletableFuture<Void> write(ChunkPos arg0_m6e197d0fe4dab2ac, Supplier<CompoundTag> arg1_m6e197d0fe4dab2ac) {
      this.handleLegacyStructureIndex(arg0_m6e197d0fe4dab2ac);
      return this.writeWorker.store(arg0_m6e197d0fe4dab2ac, arg1_m6e197d0fe4dab2ac);
   }

   @Override
   public void close() throws IOException {
      super.close();
      this.writeWorker.close();
      if (this.writeFolder.toFile().exists()) {
         FileUtils.deleteDirectory(this.writeFolder.toFile());
      }
   }
}
