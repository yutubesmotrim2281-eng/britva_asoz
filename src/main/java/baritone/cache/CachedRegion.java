package baritone.cache;

import baritone.Baritone;
import baritone.api.cache.ICachedRegion;
import baritone.api.utils.BlockUtils;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import sg.BotDebugLog;

public final class CachedRegion implements ICachedRegion {
   private static final byte CHUNK_NOT_PRESENT = 0;
   private static final byte CHUNK_PRESENT = 1;
   private static final int CACHED_REGION_MAGIC = 456022911;
   private final CachedChunk[][] chunks = new CachedChunk[32][32];
   private final int x;
   private final int z;
   private final DimensionType dimension;
   private boolean hasUnsavedChanges;

   public synchronized void load(String arg0_m396ddf230f4d00b1) {
      try {
         Path local2_1_m396ddf230f4d00b1 = Paths.get(arg0_m396ddf230f4d00b1);
         if (!Files.exists(local2_1_m396ddf230f4d00b1)) {
            Files.createDirectories(local2_1_m396ddf230f4d00b1);
         }

         Path local3_3_m396ddf230f4d00b1 = getRegionFile(local2_1_m396ddf230f4d00b1, this.x, this.z);
         if (!Files.exists(local3_3_m396ddf230f4d00b1)) {
            return;
         }

         long local4_6_m396ddf230f4d00b1 = System.nanoTime() / 1000000L;

         try (
            FileInputStream local6_7_m396ddf230f4d00b1 = new FileInputStream(local3_3_m396ddf230f4d00b1.toFile());
            GZIPInputStream local7_8_m396ddf230f4d00b1 = new GZIPInputStream(local6_7_m396ddf230f4d00b1, 32768);
            DataInputStream local8_9_m396ddf230f4d00b1 = new DataInputStream(local7_8_m396ddf230f4d00b1);
         ) {
            int local9_10_m396ddf230f4d00b1 = local8_9_m396ddf230f4d00b1.readInt();
            if (local9_10_m396ddf230f4d00b1 != 456022911) {
               throw new IOException("Bad magic value " + local9_10_m396ddf230f4d00b1);
            }

            boolean[][] local10_12_m396ddf230f4d00b1 = new boolean[32][32];
            BitSet[][] local11_13_m396ddf230f4d00b1 = new BitSet[32][32];
            Map<String, List<BlockPos>>[][] local12_14_m396ddf230f4d00b1 = new Map[32][32];
            BlockState[][][] local13_15_m396ddf230f4d00b1 = new BlockState[32][32][];
            long[][] local14_16_m396ddf230f4d00b1 = new long[32][32];

            for (int local15_17_m396ddf230f4d00b1 = 0; local15_17_m396ddf230f4d00b1 < 32; local15_17_m396ddf230f4d00b1++) {
               for (int local16_18_m396ddf230f4d00b1 = 0; local16_18_m396ddf230f4d00b1 < 32; local16_18_m396ddf230f4d00b1++) {
                  int local17_19_m396ddf230f4d00b1 = local8_9_m396ddf230f4d00b1.read();
                  switch (local17_19_m396ddf230f4d00b1) {
                     case 1:
                        byte[] local18_21_m396ddf230f4d00b1 = new byte[CachedChunk.sizeInBytes(CachedChunk.size(this.dimension.height()))];
                        local8_9_m396ddf230f4d00b1.readFully(local18_21_m396ddf230f4d00b1);
                        local11_13_m396ddf230f4d00b1[local15_17_m396ddf230f4d00b1][local16_18_m396ddf230f4d00b1] = BitSet.valueOf(local18_21_m396ddf230f4d00b1);
                        local12_14_m396ddf230f4d00b1[local15_17_m396ddf230f4d00b1][local16_18_m396ddf230f4d00b1] = new HashMap<>();
                        local13_15_m396ddf230f4d00b1[local15_17_m396ddf230f4d00b1][local16_18_m396ddf230f4d00b1] = new BlockState[256];
                        local10_12_m396ddf230f4d00b1[local15_17_m396ddf230f4d00b1][local16_18_m396ddf230f4d00b1] = true;
                        break;
                     case 0:
                     default:
                        throw new IOException("Malformed stream");
                  }
               }
            }

            for (int local15_27_m396ddf230f4d00b1 = 0; local15_27_m396ddf230f4d00b1 < 32; local15_27_m396ddf230f4d00b1++) {
               for (int local16_28_m396ddf230f4d00b1 = 0; local16_28_m396ddf230f4d00b1 < 32; local16_28_m396ddf230f4d00b1++) {
                  if (local10_12_m396ddf230f4d00b1[local15_27_m396ddf230f4d00b1][local16_28_m396ddf230f4d00b1]) {
                     for (int local17_29_m396ddf230f4d00b1 = 0; local17_29_m396ddf230f4d00b1 < 256; local17_29_m396ddf230f4d00b1++) {
                        local13_15_m396ddf230f4d00b1[local15_27_m396ddf230f4d00b1][local16_28_m396ddf230f4d00b1][local17_29_m396ddf230f4d00b1] = BlockUtils.stringToBlockRequired(
                              local8_9_m396ddf230f4d00b1.readUTF()
                           )
                           .defaultBlockState();
                     }
                  }
               }
            }

            for (int local15_33_m396ddf230f4d00b1 = 0; local15_33_m396ddf230f4d00b1 < 32; local15_33_m396ddf230f4d00b1++) {
               for (int local16_34_m396ddf230f4d00b1 = 0; local16_34_m396ddf230f4d00b1 < 32; local16_34_m396ddf230f4d00b1++) {
                  if (local10_12_m396ddf230f4d00b1[local15_33_m396ddf230f4d00b1][local16_34_m396ddf230f4d00b1]) {
                     int local17_35_m396ddf230f4d00b1 = local8_9_m396ddf230f4d00b1.readShort() & '\uffff';

                     for (int local18_36_m396ddf230f4d00b1 = 0; local18_36_m396ddf230f4d00b1 < local17_35_m396ddf230f4d00b1; local18_36_m396ddf230f4d00b1++) {
                        String local19_37_m396ddf230f4d00b1 = local8_9_m396ddf230f4d00b1.readUTF();
                        BlockUtils.stringToBlockRequired(local19_37_m396ddf230f4d00b1);
                        List<BlockPos> local20_38_m396ddf230f4d00b1 = new ArrayList<>();
                        local12_14_m396ddf230f4d00b1[local15_33_m396ddf230f4d00b1][local16_34_m396ddf230f4d00b1]
                           .put(local19_37_m396ddf230f4d00b1, local20_38_m396ddf230f4d00b1);
                        int local21_39_m396ddf230f4d00b1 = local8_9_m396ddf230f4d00b1.readShort() & '\uffff';
                        if (local21_39_m396ddf230f4d00b1 == 0) {
                           local21_39_m396ddf230f4d00b1 = 65536;
                        }

                        for (int local22_41_m396ddf230f4d00b1 = 0; local22_41_m396ddf230f4d00b1 < local21_39_m396ddf230f4d00b1; local22_41_m396ddf230f4d00b1++) {
                           byte local23_42_m396ddf230f4d00b1 = local8_9_m396ddf230f4d00b1.readByte();
                           int local24_43_m396ddf230f4d00b1 = local23_42_m396ddf230f4d00b1 & 15;
                           int local25_44_m396ddf230f4d00b1 = local23_42_m396ddf230f4d00b1 >>> 4 & 15;
                           int local26_45_m396ddf230f4d00b1 = local8_9_m396ddf230f4d00b1.readInt();
                           local20_38_m396ddf230f4d00b1.add(
                              new BlockPos(local24_43_m396ddf230f4d00b1, local26_45_m396ddf230f4d00b1 + this.dimension.minY(), local25_44_m396ddf230f4d00b1)
                           );
                        }
                     }
                  }
               }
            }

            for (int local15_51_m396ddf230f4d00b1 = 0; local15_51_m396ddf230f4d00b1 < 32; local15_51_m396ddf230f4d00b1++) {
               for (int local16_52_m396ddf230f4d00b1 = 0; local16_52_m396ddf230f4d00b1 < 32; local16_52_m396ddf230f4d00b1++) {
                  if (local10_12_m396ddf230f4d00b1[local15_51_m396ddf230f4d00b1][local16_52_m396ddf230f4d00b1]) {
                     local14_16_m396ddf230f4d00b1[local15_51_m396ddf230f4d00b1][local16_52_m396ddf230f4d00b1] = local8_9_m396ddf230f4d00b1.readLong();
                  }
               }
            }

            for (int local15_56_m396ddf230f4d00b1 = 0; local15_56_m396ddf230f4d00b1 < 32; local15_56_m396ddf230f4d00b1++) {
               for (int local16_57_m396ddf230f4d00b1 = 0; local16_57_m396ddf230f4d00b1 < 32; local16_57_m396ddf230f4d00b1++) {
                  if (local10_12_m396ddf230f4d00b1[local15_56_m396ddf230f4d00b1][local16_57_m396ddf230f4d00b1]) {
                     int local17_58_m396ddf230f4d00b1 = this.x;
                     int local18_59_m396ddf230f4d00b1 = this.z;
                     int local19_60_m396ddf230f4d00b1 = local15_56_m396ddf230f4d00b1 + 32 * local17_58_m396ddf230f4d00b1;
                     int local20_61_m396ddf230f4d00b1 = local16_57_m396ddf230f4d00b1 + 32 * local18_59_m396ddf230f4d00b1;
                     this.chunks[local15_56_m396ddf230f4d00b1][local16_57_m396ddf230f4d00b1] = new CachedChunk(
                        local19_60_m396ddf230f4d00b1,
                        local20_61_m396ddf230f4d00b1,
                        this.dimension.height(),
                        local11_13_m396ddf230f4d00b1[local15_56_m396ddf230f4d00b1][local16_57_m396ddf230f4d00b1],
                        local13_15_m396ddf230f4d00b1[local15_56_m396ddf230f4d00b1][local16_57_m396ddf230f4d00b1],
                        local12_14_m396ddf230f4d00b1[local15_56_m396ddf230f4d00b1][local16_57_m396ddf230f4d00b1],
                        local14_16_m396ddf230f4d00b1[local15_56_m396ddf230f4d00b1][local16_57_m396ddf230f4d00b1]
                     );
                  }
               }
            }
         }

         this.removeExpired();
         this.hasUnsavedChanges = false;
         long var34 = System.nanoTime() / 1000000L;
         sg.BotDebugLog.log("cache", "регион " + this.x + "," + this.z + " загружен за " + (var34 - local4_6_m396ddf230f4d00b1) + " мс");
      } catch (Exception local2_86_m396ddf230f4d00b1) {
         System.out.println("Region " + this.x + "," + this.z + " is corrupted, skipping: " + local2_86_m396ddf230f4d00b1);
         sg.BotDebugLog.log("cache", "битый регион " + this.x + "," + this.z + ": " + local2_86_m396ddf230f4d00b1);
      }
   }

   private static Path getRegionFile(Path arg0_ma2e6da6e55566ff9, int arg1_ma2e6da6e55566ff9, int arg2_ma2e6da6e55566ff9) {
      return Paths.get(arg0_ma2e6da6e55566ff9.toString(), "r." + arg1_ma2e6da6e55566ff9 + "." + arg2_ma2e6da6e55566ff9 + ".bcr");
   }

   CachedRegion(int arg0_m15ebcfb29a5b7b6a, int arg1_m15ebcfb29a5b7b6a, DimensionType arg2_m15ebcfb29a5b7b6a) {
      this.x = arg0_m15ebcfb29a5b7b6a;
      this.z = arg1_m15ebcfb29a5b7b6a;
      this.hasUnsavedChanges = false;
      this.dimension = arg2_m15ebcfb29a5b7b6a;
   }

   public final ArrayList<BlockPos> getLocationsOf(String arg0_md39198f1489627b4) {
      ArrayList<BlockPos> local2_1_md39198f1489627b4 = new ArrayList<>();

      for (int local3_2_md39198f1489627b4 = 0; local3_2_md39198f1489627b4 < 32; local3_2_md39198f1489627b4++) {
         for (int local4_3_md39198f1489627b4 = 0; local4_3_md39198f1489627b4 < 32; local4_3_md39198f1489627b4++) {
            if (this.chunks[local3_2_md39198f1489627b4][local4_3_md39198f1489627b4] != null) {
               ArrayList<BlockPos> local5_5_md39198f1489627b4 = this.chunks[local3_2_md39198f1489627b4][local4_3_md39198f1489627b4]
                  .getAbsoluteBlocks(arg0_md39198f1489627b4);
               if (local5_5_md39198f1489627b4 != null) {
                  local2_1_md39198f1489627b4.addAll(local5_5_md39198f1489627b4);
               }
            }
         }
      }

      return local2_1_md39198f1489627b4;
   }

   public final synchronized void save(String arg0_mb078bfa93fcfd534) {
      if (this.hasUnsavedChanges) {
         this.removeExpired();

         try {
            Path local2_3_mb078bfa93fcfd534 = Paths.get(arg0_mb078bfa93fcfd534);
            if (!Files.exists(local2_3_mb078bfa93fcfd534)) {
               Files.createDirectories(local2_3_mb078bfa93fcfd534);
            }

            System.out.println("Saving region " + this.x + "," + this.z + " to disk " + local2_3_mb078bfa93fcfd534);
            Path local3_5_mb078bfa93fcfd534 = getRegionFile(local2_3_mb078bfa93fcfd534, this.x, this.z);
            if (!Files.exists(local3_5_mb078bfa93fcfd534)) {
               Files.createFile(local3_5_mb078bfa93fcfd534);
            }

            try (
               FileOutputStream local4_7_mb078bfa93fcfd534 = new FileOutputStream(local3_5_mb078bfa93fcfd534.toFile());
               GZIPOutputStream local5_8_mb078bfa93fcfd534 = new GZIPOutputStream(local4_7_mb078bfa93fcfd534, 16384);
               DataOutputStream local6_9_mb078bfa93fcfd534 = new DataOutputStream(local5_8_mb078bfa93fcfd534);
            ) {
               local6_9_mb078bfa93fcfd534.writeInt(456022911);

               for (int local7_10_mb078bfa93fcfd534 = 0; local7_10_mb078bfa93fcfd534 < 32; local7_10_mb078bfa93fcfd534++) {
                  for (int local8_11_mb078bfa93fcfd534 = 0; local8_11_mb078bfa93fcfd534 < 32; local8_11_mb078bfa93fcfd534++) {
                     CachedChunk local9_12_mb078bfa93fcfd534 = this.chunks[local7_10_mb078bfa93fcfd534][local8_11_mb078bfa93fcfd534];
                     if (local9_12_mb078bfa93fcfd534 == null) {
                        local6_9_mb078bfa93fcfd534.write(0);
                     } else {
                        local6_9_mb078bfa93fcfd534.write(1);
                        byte[] local10_14_mb078bfa93fcfd534 = local9_12_mb078bfa93fcfd534.toByteArray();
                        local6_9_mb078bfa93fcfd534.write(local10_14_mb078bfa93fcfd534);
                        local6_9_mb078bfa93fcfd534.write(new byte[local9_12_mb078bfa93fcfd534.sizeInBytes - local10_14_mb078bfa93fcfd534.length]);
                     }
                  }
               }

               for (int local7_18_mb078bfa93fcfd534 = 0; local7_18_mb078bfa93fcfd534 < 32; local7_18_mb078bfa93fcfd534++) {
                  for (int local8_19_mb078bfa93fcfd534 = 0; local8_19_mb078bfa93fcfd534 < 32; local8_19_mb078bfa93fcfd534++) {
                     if (this.chunks[local7_18_mb078bfa93fcfd534][local8_19_mb078bfa93fcfd534] != null) {
                        for (int local9_20_mb078bfa93fcfd534 = 0; local9_20_mb078bfa93fcfd534 < 256; local9_20_mb078bfa93fcfd534++) {
                           local6_9_mb078bfa93fcfd534.writeUTF(
                              BlockUtils.blockToString(
                                 this.chunks[local7_18_mb078bfa93fcfd534][local8_19_mb078bfa93fcfd534].getOverview()[local9_20_mb078bfa93fcfd534].getBlock()
                              )
                           );
                        }
                     }
                  }
               }

               for (int local7_24_mb078bfa93fcfd534 = 0; local7_24_mb078bfa93fcfd534 < 32; local7_24_mb078bfa93fcfd534++) {
                  for (int local8_25_mb078bfa93fcfd534 = 0; local8_25_mb078bfa93fcfd534 < 32; local8_25_mb078bfa93fcfd534++) {
                     if (this.chunks[local7_24_mb078bfa93fcfd534][local8_25_mb078bfa93fcfd534] != null) {
                        Map<String, List<BlockPos>> local9_26_mb078bfa93fcfd534 = this.chunks[local7_24_mb078bfa93fcfd534][local8_25_mb078bfa93fcfd534]
                           .getRelativeBlocks();
                        local6_9_mb078bfa93fcfd534.writeShort(local9_26_mb078bfa93fcfd534.entrySet().size());

                        for (Entry<String, List<BlockPos>> local11_28_mb078bfa93fcfd534 : local9_26_mb078bfa93fcfd534.entrySet()) {
                           local6_9_mb078bfa93fcfd534.writeUTF(local11_28_mb078bfa93fcfd534.getKey());
                           local6_9_mb078bfa93fcfd534.writeShort(local11_28_mb078bfa93fcfd534.getValue().size());

                           for (BlockPos local13_30_mb078bfa93fcfd534 : local11_28_mb078bfa93fcfd534.getValue()) {
                              local6_9_mb078bfa93fcfd534.writeByte((byte)(local13_30_mb078bfa93fcfd534.getZ() << 4 | local13_30_mb078bfa93fcfd534.getX()));
                              local6_9_mb078bfa93fcfd534.writeInt(local13_30_mb078bfa93fcfd534.getY() - this.dimension.minY());
                           }
                        }
                     }
                  }
               }

               for (int local7_36_mb078bfa93fcfd534 = 0; local7_36_mb078bfa93fcfd534 < 32; local7_36_mb078bfa93fcfd534++) {
                  for (int local8_37_mb078bfa93fcfd534 = 0; local8_37_mb078bfa93fcfd534 < 32; local8_37_mb078bfa93fcfd534++) {
                     if (this.chunks[local7_36_mb078bfa93fcfd534][local8_37_mb078bfa93fcfd534] != null) {
                        local6_9_mb078bfa93fcfd534.writeLong(this.chunks[local7_36_mb078bfa93fcfd534][local8_37_mb078bfa93fcfd534].cacheTimestamp);
                     }
                  }
               }
            }

            this.hasUnsavedChanges = false;
            System.out.println("Saved region successfully");
         } catch (Exception local2_61_mb078bfa93fcfd534) {
            local2_61_mb078bfa93fcfd534.printStackTrace();
         }
      }
   }

   public final synchronized void removeExpired() {
      long local1_1_m5da9073720f0f2c9 = Baritone.settings().cachedChunksExpirySeconds.value;
      if (local1_1_m5da9073720f0f2c9 >= 0L) {
         long local3_3_m5da9073720f0f2c9 = System.currentTimeMillis();
         long local5_4_m5da9073720f0f2c9 = local3_3_m5da9073720f0f2c9 - local1_1_m5da9073720f0f2c9 * 1000L;

         for (int local7_5_m5da9073720f0f2c9 = 0; local7_5_m5da9073720f0f2c9 < 32; local7_5_m5da9073720f0f2c9++) {
            for (int local8_6_m5da9073720f0f2c9 = 0; local8_6_m5da9073720f0f2c9 < 32; local8_6_m5da9073720f0f2c9++) {
               if (this.chunks[local7_5_m5da9073720f0f2c9][local8_6_m5da9073720f0f2c9] != null
                  && this.chunks[local7_5_m5da9073720f0f2c9][local8_6_m5da9073720f0f2c9].cacheTimestamp < local5_4_m5da9073720f0f2c9) {
                  System.out
                     .println(
                        "Removing chunk "
                           + (local7_5_m5da9073720f0f2c9 + 32 * this.x)
                           + ","
                           + (local8_6_m5da9073720f0f2c9 + 32 * this.z)
                           + " because it was cached "
                           + (local3_3_m5da9073720f0f2c9 - this.chunks[local7_5_m5da9073720f0f2c9][local8_6_m5da9073720f0f2c9].cacheTimestamp) / 1000L
                           + " seconds ago, and max age is "
                           + local1_1_m5da9073720f0f2c9
                     );
                  this.chunks[local7_5_m5da9073720f0f2c9][local8_6_m5da9073720f0f2c9] = null;
               }
            }
         }
      }
   }

   @Override
   public final int getZ() {
      return this.z;
   }

   public final synchronized void updateCachedChunk(int arg0_m53bf1b25365efe88, int arg1_m53bf1b25365efe88, CachedChunk arg2_m53bf1b25365efe88) {
      this.chunks[arg0_m53bf1b25365efe88][arg1_m53bf1b25365efe88] = arg2_m53bf1b25365efe88;
      this.hasUnsavedChanges = true;
   }

   @Override
   public final BlockState getBlock(int arg0_m5c2b80cacbf9e8e1, int arg1_m5c2b80cacbf9e8e1, int arg2_m5c2b80cacbf9e8e1) {
      int local4_1_m5c2b80cacbf9e8e1 = arg1_m5c2b80cacbf9e8e1 - this.dimension.minY();
      CachedChunk local5_2_m5c2b80cacbf9e8e1 = this.chunks[arg0_m5c2b80cacbf9e8e1 >> 4][arg2_m5c2b80cacbf9e8e1 >> 4];
      return local5_2_m5c2b80cacbf9e8e1 != null
         ? local5_2_m5c2b80cacbf9e8e1.getBlock(arg0_m5c2b80cacbf9e8e1 & 15, local4_1_m5c2b80cacbf9e8e1, arg2_m5c2b80cacbf9e8e1 & 15, this.dimension)
         : null;
   }

   public final synchronized CachedChunk mostRecentlyModified() {
      CachedChunk local1_1_m8fb2278c5ffb4c7c = null;

      for (int local2_2_m8fb2278c5ffb4c7c = 0; local2_2_m8fb2278c5ffb4c7c < 32; local2_2_m8fb2278c5ffb4c7c++) {
         for (int local3_3_m8fb2278c5ffb4c7c = 0; local3_3_m8fb2278c5ffb4c7c < 32; local3_3_m8fb2278c5ffb4c7c++) {
            if (this.chunks[local2_2_m8fb2278c5ffb4c7c][local3_3_m8fb2278c5ffb4c7c] != null
               && (
                  local1_1_m8fb2278c5ffb4c7c == null
                     || this.chunks[local2_2_m8fb2278c5ffb4c7c][local3_3_m8fb2278c5ffb4c7c].cacheTimestamp > local1_1_m8fb2278c5ffb4c7c.cacheTimestamp
               )) {
               local1_1_m8fb2278c5ffb4c7c = this.chunks[local2_2_m8fb2278c5ffb4c7c][local3_3_m8fb2278c5ffb4c7c];
            }
         }
      }

      return local1_1_m8fb2278c5ffb4c7c;
   }

   @Override
   public final int getX() {
      return this.x;
   }

   @Override
   public final boolean isCached(int arg0_m12cb0da82da6dd50, int arg1_m12cb0da82da6dd50) {
      return this.chunks[arg0_m12cb0da82da6dd50 >> 4][arg1_m12cb0da82da6dd50 >> 4] != null;
   }
}
