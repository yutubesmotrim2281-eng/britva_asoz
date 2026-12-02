package net.minecraft.world.level.chunk.storage;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.util.ExceptionCollector;
import net.minecraft.world.level.ChunkPos;

public final class RegionFileStorage implements AutoCloseable {
   public static final String ANVIL_EXTENSION = ".mca";
   private static final int MAX_CACHE_SIZE = 256;
   private final Long2ObjectLinkedOpenHashMap<RegionFile> regionCache = new Long2ObjectLinkedOpenHashMap<>();
   private final RegionStorageInfo info;
   private final Path folder;
   private final boolean sync;

   private RegionFile getRegionFile(ChunkPos arg0_m812aaf34a86da30b) throws IOException {
      long local2_1_m812aaf34a86da30b = ChunkPos.asLong(arg0_m812aaf34a86da30b.getRegionX(), arg0_m812aaf34a86da30b.getRegionZ());
      RegionFile local4_2_m812aaf34a86da30b = this.regionCache.getAndMoveToFirst(local2_1_m812aaf34a86da30b);
      if (local4_2_m812aaf34a86da30b != null) {
         return local4_2_m812aaf34a86da30b;
      }

      if (this.regionCache.size() >= 256) {
         this.regionCache.removeLast().close();
      }

      FileUtil.createDirectoriesSafe(this.folder);
      Path local5_5_m812aaf34a86da30b = this.folder.resolve("r." + arg0_m812aaf34a86da30b.getRegionX() + "." + arg0_m812aaf34a86da30b.getRegionZ() + ".mca");
      RegionFile local6_6_m812aaf34a86da30b = new RegionFile(this.info, local5_5_m812aaf34a86da30b, this.folder, this.sync);
      this.regionCache.putAndMoveToFirst(local2_1_m812aaf34a86da30b, local6_6_m812aaf34a86da30b);
      return local6_6_m812aaf34a86da30b;
   }

   @Nullable
   public CompoundTag read(ChunkPos arg0_m00afaa001dd4fd76) throws IOException {
      RegionFile local2_1_m00afaa001dd4fd76 = this.getRegionFile(arg0_m00afaa001dd4fd76);

      try (DataInputStream local4_2_m00afaa001dd4fd76 = local2_1_m00afaa001dd4fd76.getChunkDataInputStream(arg0_m00afaa001dd4fd76)) {
         return local4_2_m00afaa001dd4fd76 == null ? null : NbtIo.read(local4_2_m00afaa001dd4fd76);
      }
   }

   public void scanChunk(ChunkPos arg0_m879e6bc6e35a63bc, StreamTagVisitor arg1_m879e6bc6e35a63bc) throws IOException {
      RegionFile local3_1_m879e6bc6e35a63bc = this.getRegionFile(arg0_m879e6bc6e35a63bc);

      try (DataInputStream local4_2_m879e6bc6e35a63bc = local3_1_m879e6bc6e35a63bc.getChunkDataInputStream(arg0_m879e6bc6e35a63bc)) {
         if (local4_2_m879e6bc6e35a63bc != null) {
            NbtIo.parse(local4_2_m879e6bc6e35a63bc, arg1_m879e6bc6e35a63bc, NbtAccounter.unlimitedHeap());
         }
      }
   }

   protected void write(ChunkPos arg0_ma418780c329e6d5f, @Nullable CompoundTag arg1_ma418780c329e6d5f) throws IOException {
      RegionFile local3_1_ma418780c329e6d5f = this.getRegionFile(arg0_ma418780c329e6d5f);
      if (arg1_ma418780c329e6d5f == null) {
         local3_1_ma418780c329e6d5f.clear(arg0_ma418780c329e6d5f);
      } else {
         try (DataOutputStream local4_3_ma418780c329e6d5f = local3_1_ma418780c329e6d5f.getChunkDataOutputStream(arg0_ma418780c329e6d5f)) {
            NbtIo.write(arg1_ma418780c329e6d5f, local4_3_ma418780c329e6d5f);
         }
      }
   }

   RegionFileStorage(RegionStorageInfo arg0_md0da5a79f467e402, Path arg1_md0da5a79f467e402, boolean arg2_md0da5a79f467e402) {
      this.folder = arg1_md0da5a79f467e402;
      this.sync = arg2_md0da5a79f467e402;
      this.info = arg0_md0da5a79f467e402;
   }

   public void flush() throws IOException {
      for (RegionFile local2_2_mad880ad93f6c19a5 : this.regionCache.values()) {
         local2_2_mad880ad93f6c19a5.flush();
      }
   }

   public RegionStorageInfo info() {
      return this.info;
   }

   @Override
   public void close() throws IOException {
      ExceptionCollector<IOException> local1_1_m2c233c39f09dc479 = new ExceptionCollector<>();

      for (RegionFile local3_3_m2c233c39f09dc479 : this.regionCache.values()) {
         try {
            local3_3_m2c233c39f09dc479.close();
         } catch (IOException local4_6_m2c233c39f09dc479) {
            local1_1_m2c233c39f09dc479.add(local4_6_m2c233c39f09dc479);
         }
      }

      local1_1_m2c233c39f09dc479.throwIfPresent();
   }
}
