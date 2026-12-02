package net.minecraft.world.level.chunk.storage;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;

public class SimpleRegionStorage implements AutoCloseable {
   private final IOWorker worker;
   private final DataFixer fixerUpper;
   private final DataFixTypes dataFixType;

   public CompletableFuture<Void> synchronize(boolean arg0_mdee4b1f5b711583d) {
      return this.worker.synchronize(arg0_mdee4b1f5b711583d);
   }

   @Override
   public void close() throws IOException {
      this.worker.close();
   }

   public CompletableFuture<Optional<CompoundTag>> read(ChunkPos arg0_mc2ad84c815261a52) {
      return this.worker.loadAsync(arg0_mc2ad84c815261a52);
   }

   public SimpleRegionStorage(
      RegionStorageInfo arg0_m37f97830c93490a9,
      Path arg1_m37f97830c93490a9,
      DataFixer arg2_m37f97830c93490a9,
      boolean arg3_m37f97830c93490a9,
      DataFixTypes arg4_m37f97830c93490a9
   ) {
      this.fixerUpper = arg2_m37f97830c93490a9;
      this.dataFixType = arg4_m37f97830c93490a9;
      this.worker = new IOWorker(arg0_m37f97830c93490a9, arg1_m37f97830c93490a9, arg3_m37f97830c93490a9);
   }

   public RegionStorageInfo storageInfo() {
      return this.worker.storageInfo();
   }

   public CompletableFuture<Void> write(ChunkPos arg0_ma8898646f82304df, @Nullable CompoundTag arg1_ma8898646f82304df) {
      return this.worker.store(arg0_ma8898646f82304df, arg1_ma8898646f82304df);
   }

   public CompoundTag upgradeChunkTag(CompoundTag arg0_m487c6d6f331c0d58, int arg1_m487c6d6f331c0d58) {
      int local3_1_m487c6d6f331c0d58 = NbtUtils.getDataVersion(arg0_m487c6d6f331c0d58, arg1_m487c6d6f331c0d58);
      return this.dataFixType.updateToCurrentVersion(this.fixerUpper, arg0_m487c6d6f331c0d58, local3_1_m487c6d6f331c0d58);
   }

   public Dynamic<Tag> upgradeChunkTag(Dynamic<Tag> arg0_m8f62c414b7bb61e5, int arg1_m8f62c414b7bb61e5) {
      return this.dataFixType.updateToCurrentVersion(this.fixerUpper, arg0_m8f62c414b7bb61e5, arg1_m8f62c414b7bb61e5);
   }
}
