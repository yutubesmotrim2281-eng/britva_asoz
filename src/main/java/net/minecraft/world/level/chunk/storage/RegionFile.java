package net.minecraft.world.level.chunk.storage;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

public class RegionFile implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SECTOR_BYTES = 4096;
   @VisibleForTesting
   protected static final int SECTOR_INTS = 1024;
   private static final int CHUNK_HEADER_SIZE = 5;
   private static final int HEADER_OFFSET = 0;
   private static final ByteBuffer PADDING_BUFFER = ByteBuffer.allocateDirect(1);
   private static final String EXTERNAL_FILE_EXTENSION = ".mcc";
   private static final int EXTERNAL_STREAM_FLAG = 128;
   private static final int EXTERNAL_CHUNK_THRESHOLD = 256;
   private static final int CHUNK_NOT_PRESENT = 0;
   final RegionStorageInfo info;
   private final Path path;
   private final FileChannel file;
   private final Path externalFileDir;
   final RegionFileVersion version;
   private final ByteBuffer header = ByteBuffer.allocateDirect(8192);
   private final IntBuffer offsets;
   private final IntBuffer timestamps;
   @VisibleForTesting
   protected final RegionBitmap usedSectors = new RegionBitmap();

   private static int getNumSectors(int arg0_m1a28567aabc1d2e0) {
      return arg0_m1a28567aabc1d2e0 & 0xFF;
   }

   protected synchronized void write(ChunkPos arg0_m7af668cefcd7951b, ByteBuffer arg1_m7af668cefcd7951b) throws IOException {
      int local3_1_m7af668cefcd7951b = getOffsetIndex(arg0_m7af668cefcd7951b);
      int local4_2_m7af668cefcd7951b = this.offsets.get(local3_1_m7af668cefcd7951b);
      int local5_3_m7af668cefcd7951b = getSectorNumber(local4_2_m7af668cefcd7951b);
      int local6_4_m7af668cefcd7951b = getNumSectors(local4_2_m7af668cefcd7951b);
      int local7_5_m7af668cefcd7951b = arg1_m7af668cefcd7951b.remaining();
      int local8_6_m7af668cefcd7951b = sizeToSectors(local7_5_m7af668cefcd7951b);
      int local9_8_m7af668cefcd7951b;
      RegionFile.CommitOp local10_9_m7af668cefcd7951b;
      if (local8_6_m7af668cefcd7951b >= 256) {
         Path local11_7_m7af668cefcd7951b = this.getExternalChunkPath(arg0_m7af668cefcd7951b);
         LOGGER.warn(
            "Saving oversized chunk {} ({} bytes} to external file {}", arg0_m7af668cefcd7951b, local7_5_m7af668cefcd7951b, local11_7_m7af668cefcd7951b
         );
         local8_6_m7af668cefcd7951b = 1;
         local9_8_m7af668cefcd7951b = this.usedSectors.allocate(local8_6_m7af668cefcd7951b);
         local10_9_m7af668cefcd7951b = this.writeToExternalFile(local11_7_m7af668cefcd7951b, arg1_m7af668cefcd7951b);
         ByteBuffer local12_10_m7af668cefcd7951b = this.createExternalStub();
         this.file.write(local12_10_m7af668cefcd7951b, local9_8_m7af668cefcd7951b * 4096);
      } else {
         local9_8_m7af668cefcd7951b = this.usedSectors.allocate(local8_6_m7af668cefcd7951b);
         local10_9_m7af668cefcd7951b = () -> Files.deleteIfExists(this.getExternalChunkPath(arg0_m7af668cefcd7951b));
         this.file.write(arg1_m7af668cefcd7951b, local9_8_m7af668cefcd7951b * 4096);
      }

      this.offsets.put(local3_1_m7af668cefcd7951b, this.packSectorOffset(local9_8_m7af668cefcd7951b, local8_6_m7af668cefcd7951b));
      this.timestamps.put(local3_1_m7af668cefcd7951b, getTimestamp());
      this.writeHeader();
      local10_9_m7af668cefcd7951b.run();
      if (local5_3_m7af668cefcd7951b != 0) {
         this.usedSectors.free(local5_3_m7af668cefcd7951b, local6_4_m7af668cefcd7951b);
      }
   }

   public void clear(ChunkPos arg0_me31762effc15cff4) throws IOException {
      int local2_1_me31762effc15cff4 = getOffsetIndex(arg0_me31762effc15cff4);
      int local3_2_me31762effc15cff4 = this.offsets.get(local2_1_me31762effc15cff4);
      if (local3_2_me31762effc15cff4 != 0) {
         this.offsets.put(local2_1_me31762effc15cff4, 0);
         this.timestamps.put(local2_1_me31762effc15cff4, getTimestamp());
         this.writeHeader();
         Files.deleteIfExists(this.getExternalChunkPath(arg0_me31762effc15cff4));
         this.usedSectors.free(getSectorNumber(local3_2_me31762effc15cff4), getNumSectors(local3_2_me31762effc15cff4));
      }
   }

   private int packSectorOffset(int arg0_m823db40697fe0703, int arg1_m823db40697fe0703) {
      return arg0_m823db40697fe0703 << 8 | arg1_m823db40697fe0703;
   }

   public DataOutputStream getChunkDataOutputStream(ChunkPos arg0_m5c9306202a48e1a7) throws IOException {
      return new DataOutputStream(this.version.wrap(new RegionFile.ChunkBuffer(arg0_m5c9306202a48e1a7)));
   }

   public void flush() throws IOException {
      this.file.force(true);
   }

   private void writeHeader() throws IOException {
      this.header.position(0);
      this.file.write(this.header, 0L);
   }

   private static int sizeToSectors(int arg0_m9621b1d2354d4c11) {
      return (arg0_m9621b1d2354d4c11 + 4096 - 1) / 4096;
   }

   private static int getSectorNumber(int arg0_m23619fdd65b81bd3) {
      return arg0_m23619fdd65b81bd3 >> 8 & 16777215;
   }

   public boolean doesChunkExist(ChunkPos arg0_m0095280be97608dc) {
      int local2_1_m0095280be97608dc = this.getOffset(arg0_m0095280be97608dc);
      if (local2_1_m0095280be97608dc == 0) {
         return false;
      }

      int local3_3_m0095280be97608dc = getSectorNumber(local2_1_m0095280be97608dc);
      int local4_4_m0095280be97608dc = getNumSectors(local2_1_m0095280be97608dc);
      ByteBuffer local5_5_m0095280be97608dc = ByteBuffer.allocate(5);

      try {
         this.file.read(local5_5_m0095280be97608dc, local3_3_m0095280be97608dc * 4096);
         local5_5_m0095280be97608dc.flip();
         if (local5_5_m0095280be97608dc.remaining() != 5) {
            return false;
         }

         int local6_8_m0095280be97608dc = local5_5_m0095280be97608dc.getInt();
         byte local7_9_m0095280be97608dc = local5_5_m0095280be97608dc.get();
         if (isExternalStreamChunk(local7_9_m0095280be97608dc)) {
            if (!RegionFileVersion.isValidVersion(getExternalChunkVersion(local7_9_m0095280be97608dc))) {
               return false;
            }

            if (!Files.isRegularFile(this.getExternalChunkPath(arg0_m0095280be97608dc))) {
               return false;
            }
         } else {
            if (!RegionFileVersion.isValidVersion(local7_9_m0095280be97608dc)) {
               return false;
            }

            if (local6_8_m0095280be97608dc == 0) {
               return false;
            }

            int local8_18_m0095280be97608dc = local6_8_m0095280be97608dc - 1;
            if (local8_18_m0095280be97608dc < 0 || local8_18_m0095280be97608dc > 4096 * local4_4_m0095280be97608dc) {
               return false;
            }
         }

         return true;
      } catch (IOException local6_24_m0095280be97608dc) {
         return false;
      }
   }

   private static byte getExternalChunkVersion(byte arg0_m34fd99a5e233b949) {
      return (byte)(arg0_m34fd99a5e233b949 & -129);
   }

   private Path getExternalChunkPath(ChunkPos arg0_mc6d9238b87d7ffa3) {
      String local2_1_mc6d9238b87d7ffa3 = "c." + arg0_mc6d9238b87d7ffa3.x + "." + arg0_mc6d9238b87d7ffa3.z + ".mcc";
      return this.externalFileDir.resolve(local2_1_mc6d9238b87d7ffa3);
   }

   public RegionFile(RegionStorageInfo arg0_mff53d956f6499759, Path arg1_mff53d956f6499759, Path arg2_mff53d956f6499759, boolean arg3_mff53d956f6499759) throws IOException {
      this(arg0_mff53d956f6499759, arg1_mff53d956f6499759, arg2_mff53d956f6499759, RegionFileVersion.getSelected(), arg3_mff53d956f6499759);
   }

   private int getOffset(ChunkPos arg0_ma846ea26fb8a45c7) {
      return this.offsets.get(getOffsetIndex(arg0_ma846ea26fb8a45c7));
   }

   public boolean hasChunk(ChunkPos arg0_m2eb15f7ebeb3ddad) {
      return this.getOffset(arg0_m2eb15f7ebeb3ddad) != 0;
   }

   private static int getTimestamp() {
      return (int)(Util.getEpochMillis() / 1000L);
   }

   @Nullable
   private DataInputStream createChunkInputStream(ChunkPos arg0_ma65212eca9a1c862, byte arg1_ma65212eca9a1c862, InputStream arg2_ma65212eca9a1c862) throws IOException {
      RegionFileVersion local4_1_ma65212eca9a1c862 = RegionFileVersion.fromId(arg1_ma65212eca9a1c862);
      if (local4_1_ma65212eca9a1c862 == RegionFileVersion.VERSION_CUSTOM) {
         String local5_2_ma65212eca9a1c862 = new DataInputStream(arg2_ma65212eca9a1c862).readUTF();
         ResourceLocation local6_3_ma65212eca9a1c862 = ResourceLocation.tryParse(local5_2_ma65212eca9a1c862);
         if (local6_3_ma65212eca9a1c862 != null) {
            LOGGER.error("Unrecognized custom compression {}", local6_3_ma65212eca9a1c862);
            return null;
         } else {
            LOGGER.error("Invalid custom compression id {}", local5_2_ma65212eca9a1c862);
            return null;
         }
      } else if (local4_1_ma65212eca9a1c862 == null) {
         LOGGER.error("Chunk {} has invalid chunk stream version {}", arg0_ma65212eca9a1c862, arg1_ma65212eca9a1c862);
         return null;
      } else {
         return new DataInputStream(local4_1_ma65212eca9a1c862.wrap(arg2_ma65212eca9a1c862));
      }
   }

   private static ByteArrayInputStream createStream(ByteBuffer arg0_m57f1aba257e4d4c2, int arg1_m57f1aba257e4d4c2) {
      return new ByteArrayInputStream(arg0_m57f1aba257e4d4c2.array(), arg0_m57f1aba257e4d4c2.position(), arg1_m57f1aba257e4d4c2);
   }

   private void padToFullSector() throws IOException {
      int local1_1_mcfe88c99c7077696 = (int)this.file.size();
      int local2_2_mcfe88c99c7077696 = sizeToSectors(local1_1_mcfe88c99c7077696) * 4096;
      if (local1_1_mcfe88c99c7077696 != local2_2_mcfe88c99c7077696) {
         ByteBuffer local3_3_mcfe88c99c7077696 = PADDING_BUFFER.duplicate();
         local3_3_mcfe88c99c7077696.position(0);
         this.file.write(local3_3_mcfe88c99c7077696, local2_2_mcfe88c99c7077696 - 1);
      }
   }

   @Nullable
   private DataInputStream createExternalChunkInputStream(ChunkPos arg0_m8829b3ddd7e376f0, byte arg1_m8829b3ddd7e376f0) throws IOException {
      Path local3_1_m8829b3ddd7e376f0 = this.getExternalChunkPath(arg0_m8829b3ddd7e376f0);
      if (!Files.isRegularFile(local3_1_m8829b3ddd7e376f0)) {
         LOGGER.error("External chunk path {} is not file", local3_1_m8829b3ddd7e376f0);
         return null;
      } else {
         return this.createChunkInputStream(arg0_m8829b3ddd7e376f0, arg1_m8829b3ddd7e376f0, Files.newInputStream(local3_1_m8829b3ddd7e376f0));
      }
   }

   @Nullable
   public synchronized DataInputStream getChunkDataInputStream(ChunkPos arg0_m1b2606251bc16e30) throws IOException {
      int local2_1_m1b2606251bc16e30 = this.getOffset(arg0_m1b2606251bc16e30);
      if (local2_1_m1b2606251bc16e30 == 0) {
         return null;
      }

      int local3_3_m1b2606251bc16e30 = getSectorNumber(local2_1_m1b2606251bc16e30);
      int local4_4_m1b2606251bc16e30 = getNumSectors(local2_1_m1b2606251bc16e30);
      int local5_5_m1b2606251bc16e30 = local4_4_m1b2606251bc16e30 * 4096;
      ByteBuffer local6_6_m1b2606251bc16e30 = ByteBuffer.allocate(local5_5_m1b2606251bc16e30);
      this.file.read(local6_6_m1b2606251bc16e30, local3_3_m1b2606251bc16e30 * 4096);
      local6_6_m1b2606251bc16e30.flip();
      if (local6_6_m1b2606251bc16e30.remaining() < 5) {
         LOGGER.error(
            "Chunk {} header is truncated: expected {} but read {}", arg0_m1b2606251bc16e30, local5_5_m1b2606251bc16e30, local6_6_m1b2606251bc16e30.remaining()
         );
         return null;
      }

      int local7_8_m1b2606251bc16e30 = local6_6_m1b2606251bc16e30.getInt();
      byte local8_9_m1b2606251bc16e30 = local6_6_m1b2606251bc16e30.get();
      if (local7_8_m1b2606251bc16e30 == 0) {
         LOGGER.warn("Chunk {} is allocated, but stream is missing", arg0_m1b2606251bc16e30);
         return null;
      }

      int local9_11_m1b2606251bc16e30 = local7_8_m1b2606251bc16e30 - 1;
      if (isExternalStreamChunk(local8_9_m1b2606251bc16e30)) {
         if (local9_11_m1b2606251bc16e30 != 0) {
            LOGGER.warn("Chunk has both internal and external streams");
         }

         return this.createExternalChunkInputStream(arg0_m1b2606251bc16e30, getExternalChunkVersion(local8_9_m1b2606251bc16e30));
      } else if (local9_11_m1b2606251bc16e30 > local6_6_m1b2606251bc16e30.remaining()) {
         LOGGER.error(
            "Chunk {} stream is truncated: expected {} but read {}",
            arg0_m1b2606251bc16e30,
            local9_11_m1b2606251bc16e30,
            local6_6_m1b2606251bc16e30.remaining()
         );
         return null;
      } else if (local9_11_m1b2606251bc16e30 < 0) {
         LOGGER.error("Declared size {} of chunk {} is negative", local7_8_m1b2606251bc16e30, arg0_m1b2606251bc16e30);
         return null;
      } else {
         JvmProfiler.INSTANCE.onRegionFileRead(this.info, arg0_m1b2606251bc16e30, this.version, local9_11_m1b2606251bc16e30);
         return this.createChunkInputStream(
            arg0_m1b2606251bc16e30, local8_9_m1b2606251bc16e30, createStream(local6_6_m1b2606251bc16e30, local9_11_m1b2606251bc16e30)
         );
      }
   }

   private ByteBuffer createExternalStub() {
      ByteBuffer local1_1_mde29c2d015e77b0d = ByteBuffer.allocate(5);
      local1_1_mde29c2d015e77b0d.putInt(1);
      local1_1_mde29c2d015e77b0d.put((byte)(this.version.getId() | 128));
      local1_1_mde29c2d015e77b0d.flip();
      return local1_1_mde29c2d015e77b0d;
   }

   private static boolean isExternalStreamChunk(byte arg0_m6c6da565ea54ee84) {
      return (arg0_m6c6da565ea54ee84 & 128) != 0;
   }

   @Override
   public void close() throws IOException {
      try {
         this.padToFullSector();
      } finally {
         try {
            this.file.force(true);
         } finally {
            this.file.close();
         }
      }
   }

   public Path getPath() {
      return this.path;
   }

   private RegionFile.CommitOp writeToExternalFile(Path arg0_mdda4e0b5ce84f4ce, ByteBuffer arg1_mdda4e0b5ce84f4ce) throws IOException {
      Path local3_1_mdda4e0b5ce84f4ce = Files.createTempFile(this.externalFileDir, "tmp", null);

      try (FileChannel local4_2_mdda4e0b5ce84f4ce = FileChannel.open(local3_1_mdda4e0b5ce84f4ce, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
         arg1_mdda4e0b5ce84f4ce.position(5);
         local4_2_mdda4e0b5ce84f4ce.write(arg1_mdda4e0b5ce84f4ce);
      }

      return () -> Files.move(local3_1_mdda4e0b5ce84f4ce, arg0_mdda4e0b5ce84f4ce, StandardCopyOption.REPLACE_EXISTING);
   }

   public RegionFile(
      RegionStorageInfo arg0_m0c040c78ddbb6ba5,
      Path arg1_m0c040c78ddbb6ba5,
      Path arg2_m0c040c78ddbb6ba5,
      RegionFileVersion arg3_m0c040c78ddbb6ba5,
      boolean arg4_m0c040c78ddbb6ba5
   ) throws IOException {
      this.info = arg0_m0c040c78ddbb6ba5;
      this.path = arg1_m0c040c78ddbb6ba5;
      this.version = arg3_m0c040c78ddbb6ba5;
      if (!Files.isDirectory(arg2_m0c040c78ddbb6ba5)) {
         throw new IllegalArgumentException("Expected directory, got " + arg2_m0c040c78ddbb6ba5.toAbsolutePath());
      }

      this.externalFileDir = arg2_m0c040c78ddbb6ba5;
      this.offsets = this.header.asIntBuffer();
      this.offsets.limit(1024);
      this.header.position(4096);
      this.timestamps = this.header.asIntBuffer();
      if (arg4_m0c040c78ddbb6ba5) {
         this.file = FileChannel.open(
            arg1_m0c040c78ddbb6ba5, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.DSYNC
         );
      } else {
         this.file = FileChannel.open(arg1_m0c040c78ddbb6ba5, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE);
      }

      this.usedSectors.force(0, 2);
      this.header.position(0);
      int local6_4_m0c040c78ddbb6ba5 = this.file.read(this.header, 0L);
      if (local6_4_m0c040c78ddbb6ba5 != -1) {
         if (local6_4_m0c040c78ddbb6ba5 != 8192) {
            LOGGER.warn("Region file {} has truncated header: {}", arg1_m0c040c78ddbb6ba5, local6_4_m0c040c78ddbb6ba5);
         }

         long local7_6_m0c040c78ddbb6ba5 = Files.size(arg1_m0c040c78ddbb6ba5);

         for (int local9_7_m0c040c78ddbb6ba5 = 0; local9_7_m0c040c78ddbb6ba5 < 1024; local9_7_m0c040c78ddbb6ba5++) {
            int local10_8_m0c040c78ddbb6ba5 = this.offsets.get(local9_7_m0c040c78ddbb6ba5);
            if (local10_8_m0c040c78ddbb6ba5 != 0) {
               int local11_9_m0c040c78ddbb6ba5 = getSectorNumber(local10_8_m0c040c78ddbb6ba5);
               int local12_10_m0c040c78ddbb6ba5 = getNumSectors(local10_8_m0c040c78ddbb6ba5);
               if (local11_9_m0c040c78ddbb6ba5 < 2) {
                  LOGGER.warn(
                     "Region file {} has invalid sector at index: {}; sector {} overlaps with header",
                     arg1_m0c040c78ddbb6ba5,
                     local9_7_m0c040c78ddbb6ba5,
                     local11_9_m0c040c78ddbb6ba5
                  );
                  this.offsets.put(local9_7_m0c040c78ddbb6ba5, 0);
               } else if (local12_10_m0c040c78ddbb6ba5 == 0) {
                  LOGGER.warn("Region file {} has an invalid sector at index: {}; size has to be > 0", arg1_m0c040c78ddbb6ba5, local9_7_m0c040c78ddbb6ba5);
                  this.offsets.put(local9_7_m0c040c78ddbb6ba5, 0);
               } else if (local11_9_m0c040c78ddbb6ba5 * 4096L > local7_6_m0c040c78ddbb6ba5) {
                  LOGGER.warn(
                     "Region file {} has an invalid sector at index: {}; sector {} is out of bounds",
                     arg1_m0c040c78ddbb6ba5,
                     local9_7_m0c040c78ddbb6ba5,
                     local11_9_m0c040c78ddbb6ba5
                  );
                  this.offsets.put(local9_7_m0c040c78ddbb6ba5, 0);
               } else {
                  this.usedSectors.force(local11_9_m0c040c78ddbb6ba5, local12_10_m0c040c78ddbb6ba5);
               }
            }
         }
      }
   }

   private static int getOffsetIndex(ChunkPos arg0_m1b6fc50f879733e9) {
      return arg0_m1b6fc50f879733e9.getRegionLocalX() + arg0_m1b6fc50f879733e9.getRegionLocalZ() * 32;
   }

   class ChunkBuffer extends ByteArrayOutputStream {
      private final ChunkPos pos;

      public ChunkBuffer(ChunkPos arg1_mfe4eaf71c6d203b0) {
         super(8096);
         super.write(0);
         super.write(0);
         super.write(0);
         super.write(0);
         super.write(RegionFile.this.version.getId());
         this.pos = arg1_mfe4eaf71c6d203b0;
      }

      @Override
      public void close() throws IOException {
         ByteBuffer local1_1_m25219f6028fe1651 = ByteBuffer.wrap(this.buf, 0, this.count);
         int local2_2_m25219f6028fe1651 = this.count - 5 + 1;
         JvmProfiler.INSTANCE.onRegionFileWrite(RegionFile.this.info, this.pos, RegionFile.this.version, local2_2_m25219f6028fe1651);
         local1_1_m25219f6028fe1651.putInt(0, local2_2_m25219f6028fe1651);
         RegionFile.this.write(this.pos, local1_1_m25219f6028fe1651);
      }
   }

   interface CommitOp {
      void run() throws IOException;
   }
}
