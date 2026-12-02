package net.minecraft.world.level.chunk.storage;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.MapCodec;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.LegacyStructureDataHandler;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class ChunkStorage implements AutoCloseable {
   public static final int LAST_MONOLYTH_STRUCTURE_DATA_VERSION = 1493;
   private final IOWorker worker;
   protected final DataFixer fixerUpper;
   @Nullable
   private volatile LegacyStructureDataHandler legacyStructureHandler;

   public ChunkScanAccess chunkScanner() {
      return this.worker;
   }

   public static int getVersion(CompoundTag arg0_m28b77912a6d67ca1) {
      return NbtUtils.getDataVersion(arg0_m28b77912a6d67ca1, -1);
   }

   private static void removeDatafixingContext(CompoundTag arg0_m23cc38cae9b26d5b) {
      arg0_m23cc38cae9b26d5b.remove("__context");
   }

   public boolean isOldChunkAround(ChunkPos arg0_m6479ceb5453ce3d5, int arg1_m6479ceb5453ce3d5) {
      return this.worker.isOldChunkAround(arg0_m6479ceb5453ce3d5, arg1_m6479ceb5453ce3d5);
   }

   private LegacyStructureDataHandler getLegacyStructureHandler(
      ResourceKey<Level> arg0_mfad6c17866db1093, Supplier<DimensionDataStorage> arg1_mfad6c17866db1093
   ) {
      LegacyStructureDataHandler local3_1_mfad6c17866db1093 = this.legacyStructureHandler;
      if (local3_1_mfad6c17866db1093 == null) {
         synchronized (this) {
            local3_1_mfad6c17866db1093 = this.legacyStructureHandler;
            if (local3_1_mfad6c17866db1093 == null) {
               this.legacyStructureHandler = local3_1_mfad6c17866db1093 = LegacyStructureDataHandler.getLegacyStructureHandler(
                  arg0_mfad6c17866db1093, arg1_mfad6c17866db1093.get()
               );
            }
         }
      }

      return local3_1_mfad6c17866db1093;
   }

   @Override
   public void close() throws IOException {
      this.worker.close();
   }

   public CompletableFuture<Void> write(ChunkPos arg0_me4af225b4000de18, Supplier<CompoundTag> arg1_me4af225b4000de18) {
      this.handleLegacyStructureIndex(arg0_me4af225b4000de18);
      return this.worker.store(arg0_me4af225b4000de18, arg1_me4af225b4000de18);
   }

   public CompletableFuture<Optional<CompoundTag>> read(ChunkPos arg0_mea96146d3aaae4af) {
      return this.worker.loadAsync(arg0_mea96146d3aaae4af);
   }

   public static void injectDatafixingContext(
      CompoundTag arg0_m0e5ef136259d3e7e,
      ResourceKey<Level> arg1_m0e5ef136259d3e7e,
      Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>> arg2_m0e5ef136259d3e7e
   ) {
      CompoundTag local3_1_m0e5ef136259d3e7e = new CompoundTag();
      local3_1_m0e5ef136259d3e7e.putString("dimension", arg1_m0e5ef136259d3e7e.location().toString());
      arg2_m0e5ef136259d3e7e.ifPresent(
         arg1_mdf176d8ee89f00fb -> local3_1_m0e5ef136259d3e7e.putString("generator", arg1_mdf176d8ee89f00fb.location().toString())
      );
      arg0_m0e5ef136259d3e7e.put("__context", local3_1_m0e5ef136259d3e7e);
   }

   protected RegionStorageInfo storageInfo() {
      return this.worker.storageInfo();
   }

   protected void handleLegacyStructureIndex(ChunkPos arg0_mee3393ce7bdfd622) {
      if (this.legacyStructureHandler != null) {
         this.legacyStructureHandler.removeIndex(arg0_mee3393ce7bdfd622.toLong());
      }
   }

   public ChunkStorage(RegionStorageInfo arg0_m752e11bd7fb4ffcb, Path arg1_m752e11bd7fb4ffcb, DataFixer arg2_m752e11bd7fb4ffcb, boolean arg3_m752e11bd7fb4ffcb) {
      this.fixerUpper = arg2_m752e11bd7fb4ffcb;
      this.worker = new IOWorker(arg0_m752e11bd7fb4ffcb, arg1_m752e11bd7fb4ffcb, arg3_m752e11bd7fb4ffcb);
   }

   public CompoundTag upgradeChunkTag(
      ResourceKey<Level> arg0_m1328e67a06bb6ec1,
      Supplier<DimensionDataStorage> arg1_m1328e67a06bb6ec1,
      CompoundTag arg2_m1328e67a06bb6ec1,
      Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>> arg3_m1328e67a06bb6ec1
   ) {
      int local5_1_m1328e67a06bb6ec1 = getVersion(arg2_m1328e67a06bb6ec1);
      if (local5_1_m1328e67a06bb6ec1 == SharedConstants.getCurrentVersion().getDataVersion().getVersion()) {
         return arg2_m1328e67a06bb6ec1;
      }

      try {
         if (local5_1_m1328e67a06bb6ec1 < 1493) {
            arg2_m1328e67a06bb6ec1 = DataFixTypes.CHUNK.update(this.fixerUpper, arg2_m1328e67a06bb6ec1, local5_1_m1328e67a06bb6ec1, 1493);
            if (arg2_m1328e67a06bb6ec1.getCompound("Level").getBoolean("hasLegacyStructureData")) {
               LegacyStructureDataHandler local6_3_m1328e67a06bb6ec1 = this.getLegacyStructureHandler(arg0_m1328e67a06bb6ec1, arg1_m1328e67a06bb6ec1);
               arg2_m1328e67a06bb6ec1 = local6_3_m1328e67a06bb6ec1.updateFromLegacy(arg2_m1328e67a06bb6ec1);
            }
         }

         injectDatafixingContext(arg2_m1328e67a06bb6ec1, arg0_m1328e67a06bb6ec1, arg3_m1328e67a06bb6ec1);
         arg2_m1328e67a06bb6ec1 = DataFixTypes.CHUNK
            .updateToCurrentVersion(this.fixerUpper, arg2_m1328e67a06bb6ec1, Math.max(1493, local5_1_m1328e67a06bb6ec1));
         removeDatafixingContext(arg2_m1328e67a06bb6ec1);
         NbtUtils.addCurrentDataVersion(arg2_m1328e67a06bb6ec1);
         return arg2_m1328e67a06bb6ec1;
      } catch (Exception local6_7_m1328e67a06bb6ec1) {
         CrashReport local7_8_m1328e67a06bb6ec1 = CrashReport.forThrowable(local6_7_m1328e67a06bb6ec1, "Updated chunk");
         CrashReportCategory local8_9_m1328e67a06bb6ec1 = local7_8_m1328e67a06bb6ec1.addCategory("Updated chunk details");
         local8_9_m1328e67a06bb6ec1.setDetail("Data version", local5_1_m1328e67a06bb6ec1);
         throw new ReportedException(local7_8_m1328e67a06bb6ec1);
      }
   }

   public void flushWorker() {
      this.worker.synchronize(true).join();
   }
}
