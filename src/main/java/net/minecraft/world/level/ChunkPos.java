package net.minecraft.world.level;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class ChunkPos {
   public static final Codec<ChunkPos> CODEC = Codec.INT_STREAM
      .<ChunkPos>comapFlatMap(
         arg0_m21fe6d0ebb8ce2c6 -> Util.fixedSize(arg0_m21fe6d0ebb8ce2c6, 2)
            .map(arg0_md53fc2d49eac5dbd -> new ChunkPos(arg0_md53fc2d49eac5dbd[0], arg0_md53fc2d49eac5dbd[1])),
         arg0_mf4ab32bf13e8e6d3 -> IntStream.of(arg0_mf4ab32bf13e8e6d3.x, arg0_mf4ab32bf13e8e6d3.z)
      )
      .stable();
   public static final StreamCodec<ByteBuf, ChunkPos> STREAM_CODEC = new StreamCodec<ByteBuf, ChunkPos>() {
      public void encode(ByteBuf var1, ChunkPos var2) {
         FriendlyByteBuf.writeChunkPos(var1, var2);
      }

      public ChunkPos decode(ByteBuf var1) {
         return FriendlyByteBuf.readChunkPos(var1);
      }
   };
   private static final int SAFETY_MARGIN = 1056;
   public static final long INVALID_CHUNK_POS = asLong(1875066, 1875066);
   private static final int SAFETY_MARGIN_CHUNKS = (32 + ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL).accumulatedDependencies().size() + 1) * 2;
   public static final int MAX_COORDINATE_VALUE = SectionPos.blockToSectionCoord(BlockPos.MAX_HORIZONTAL_COORDINATE) - SAFETY_MARGIN_CHUNKS;
   public static final ChunkPos ZERO = new ChunkPos(0, 0);
   private static final long COORD_BITS = 32L;
   private static final long COORD_MASK = 4294967295L;
   private static final int REGION_BITS = 5;
   public static final int REGION_SIZE = 32;
   private static final int REGION_MASK = 31;
   public static final int REGION_MAX_INDEX = 31;
   public final int x;
   public final int z;
   private static final int HASH_A = 1664525;
   private static final int HASH_C = 1013904223;
   private static final int HASH_Z_XOR = -559038737;

   public static long asLong(int arg0_m540aad0c0f5b0816, int arg1_m540aad0c0f5b0816) {
      return arg0_m540aad0c0f5b0816 & 4294967295L | (arg1_m540aad0c0f5b0816 & 4294967295L) << 32;
   }

   public int getChessboardDistance(ChunkPos arg0_ma5805962b29fd47c) {
      return this.getChessboardDistance(arg0_ma5805962b29fd47c.x, arg0_ma5805962b29fd47c.z);
   }

   public BlockPos getWorldPosition() {
      return new BlockPos(this.getMinBlockX(), 0, this.getMinBlockZ());
   }

   public long toLong() {
      return asLong(this.x, this.z);
   }

   @Override
   public boolean equals(Object arg0_mb80f08e5cb168c54) {
      if (this == arg0_mb80f08e5cb168c54) {
         return true;
      } else {
         return arg0_mb80f08e5cb168c54 instanceof ChunkPos local2_2_mb80f08e5cb168c54
            ? this.x == local2_2_mb80f08e5cb168c54.x && this.z == local2_2_mb80f08e5cb168c54.z
            : false;
      }
   }

   public static int getX(long arg0_m32c724b4b10b0e37) {
      return (int)(arg0_m32c724b4b10b0e37 & 4294967295L);
   }

   public int distanceSquared(ChunkPos arg0_m4382fd087aec6f41) {
      return this.distanceSquared(arg0_m4382fd087aec6f41.x, arg0_m4382fd087aec6f41.z);
   }

   public static Stream<ChunkPos> rangeClosed(ChunkPos arg0_m2e01ff31d3a615c3, int arg1_m2e01ff31d3a615c3) {
      return rangeClosed(
         new ChunkPos(arg0_m2e01ff31d3a615c3.x - arg1_m2e01ff31d3a615c3, arg0_m2e01ff31d3a615c3.z - arg1_m2e01ff31d3a615c3),
         new ChunkPos(arg0_m2e01ff31d3a615c3.x + arg1_m2e01ff31d3a615c3, arg0_m2e01ff31d3a615c3.z + arg1_m2e01ff31d3a615c3)
      );
   }

   public int getMinBlockX() {
      return SectionPos.sectionToBlockCoord(this.x);
   }

   public ChunkPos(BlockPos arg0_mc66c017f37a522d3) {
      this.x = SectionPos.blockToSectionCoord(arg0_mc66c017f37a522d3.getX());
      this.z = SectionPos.blockToSectionCoord(arg0_mc66c017f37a522d3.getZ());
   }

   public static int getZ(long arg0_m329175dc351eaf40) {
      return (int)(arg0_m329175dc351eaf40 >>> 32 & 4294967295L);
   }

   public static ChunkPos minFromRegion(int arg0_mc20cbde1c872f89e, int arg1_mc20cbde1c872f89e) {
      return new ChunkPos(arg0_mc20cbde1c872f89e << 5, arg1_mc20cbde1c872f89e << 5);
   }

   public int getMiddleBlockX() {
      return this.getBlockX(8);
   }

   public int getRegionZ() {
      return this.z >> 5;
   }

   @Override
   public int hashCode() {
      return hash(this.x, this.z);
   }

   public int getBlockZ(int arg0_m284c2e0b8efb713d) {
      return SectionPos.sectionToBlockCoord(this.z, arg0_m284c2e0b8efb713d);
   }

   public static Stream<ChunkPos> rangeClosed(final ChunkPos arg0_md25978ef80c3a6ca, final ChunkPos arg1_md25978ef80c3a6ca) {
      int local2_1_md25978ef80c3a6ca = Math.abs(arg0_md25978ef80c3a6ca.x - arg1_md25978ef80c3a6ca.x) + 1;
      int local3_2_md25978ef80c3a6ca = Math.abs(arg0_md25978ef80c3a6ca.z - arg1_md25978ef80c3a6ca.z) + 1;
      final int local4_5_md25978ef80c3a6ca = arg0_md25978ef80c3a6ca.x < arg1_md25978ef80c3a6ca.x ? 1 : -1;
      final int local5_8_md25978ef80c3a6ca = arg0_md25978ef80c3a6ca.z < arg1_md25978ef80c3a6ca.z ? 1 : -1;
      return StreamSupport.stream(new AbstractSpliterator<ChunkPos>(local2_1_md25978ef80c3a6ca * local3_2_md25978ef80c3a6ca, 64) {
         @Nullable
         private ChunkPos pos;

         @Override
         public boolean tryAdvance(Consumer<? super ChunkPos> arg0_md5f8a834db38e3ff) {
            if (this.pos == null) {
               this.pos = arg0_md25978ef80c3a6ca;
            } else {
               int local2_2_md5f8a834db38e3ff = this.pos.x;
               int local3_3_md5f8a834db38e3ff = this.pos.z;
               if (local2_2_md5f8a834db38e3ff == arg1_md25978ef80c3a6ca.x) {
                  if (local3_3_md5f8a834db38e3ff == arg1_md25978ef80c3a6ca.z) {
                     return false;
                  }

                  this.pos = new ChunkPos(arg0_md25978ef80c3a6ca.x, local3_3_md5f8a834db38e3ff + local5_8_md25978ef80c3a6ca);
               } else {
                  this.pos = new ChunkPos(local2_2_md5f8a834db38e3ff + local4_5_md25978ef80c3a6ca, local3_3_md5f8a834db38e3ff);
               }
            }

            arg0_md5f8a834db38e3ff.accept(this.pos);
            return true;
         }
      }, false);
   }

   public int getBlockX(int arg0_ma8b549259c0efc2d) {
      return SectionPos.sectionToBlockCoord(this.x, arg0_ma8b549259c0efc2d);
   }

   public int getMiddleBlockZ() {
      return this.getBlockZ(8);
   }

   public int getMaxBlockZ() {
      return this.getBlockZ(15);
   }

   public int getMaxBlockX() {
      return this.getBlockX(15);
   }

   public static int hash(int arg0_m2f3e2b7b3c5aaea4, int arg1_m2f3e2b7b3c5aaea4) {
      int local2_1_m2f3e2b7b3c5aaea4 = 1664525 * arg0_m2f3e2b7b3c5aaea4 + 1013904223;
      int local3_2_m2f3e2b7b3c5aaea4 = 1664525 * (arg1_m2f3e2b7b3c5aaea4 ^ -559038737) + 1013904223;
      return local2_1_m2f3e2b7b3c5aaea4 ^ local3_2_m2f3e2b7b3c5aaea4;
   }

   public int getChessboardDistance(int arg0_mfb35e3dc5dc67a03, int arg1_mfb35e3dc5dc67a03) {
      return Math.max(Math.abs(this.x - arg0_mfb35e3dc5dc67a03), Math.abs(this.z - arg1_mfb35e3dc5dc67a03));
   }

   public int getRegionLocalZ() {
      return this.z & 31;
   }

   public int getRegionX() {
      return this.x >> 5;
   }

   public static long asLong(BlockPos arg0_m23115bc9f538b4c4) {
      return asLong(SectionPos.blockToSectionCoord(arg0_m23115bc9f538b4c4.getX()), SectionPos.blockToSectionCoord(arg0_m23115bc9f538b4c4.getZ()));
   }

   public BlockPos getBlockAt(int arg0_m0d8979aac5cd5c95, int arg1_m0d8979aac5cd5c95, int arg2_m0d8979aac5cd5c95) {
      return new BlockPos(this.getBlockX(arg0_m0d8979aac5cd5c95), arg1_m0d8979aac5cd5c95, this.getBlockZ(arg2_m0d8979aac5cd5c95));
   }

   public BlockPos getMiddleBlockPosition(int arg0_m8e323d98a85f4045) {
      return new BlockPos(this.getMiddleBlockX(), arg0_m8e323d98a85f4045, this.getMiddleBlockZ());
   }

   public ChunkPos(int arg0_mbe58ed7ff0dfabb5, int arg1_mbe58ed7ff0dfabb5) {
      this.x = arg0_mbe58ed7ff0dfabb5;
      this.z = arg1_mbe58ed7ff0dfabb5;
   }

   private int distanceSquared(int arg0_m52c9047985c3d11c, int arg1_m52c9047985c3d11c) {
      int local3_1_m52c9047985c3d11c = arg0_m52c9047985c3d11c - this.x;
      int local4_2_m52c9047985c3d11c = arg1_m52c9047985c3d11c - this.z;
      return local3_1_m52c9047985c3d11c * local3_1_m52c9047985c3d11c + local4_2_m52c9047985c3d11c * local4_2_m52c9047985c3d11c;
   }

   @Override
   public String toString() {
      return "[" + this.x + ", " + this.z + "]";
   }

   public ChunkPos(long arg0_m5a9cd9d22e585b01) {
      this.x = (int)arg0_m5a9cd9d22e585b01;
      this.z = (int)(arg0_m5a9cd9d22e585b01 >> 32);
   }

   public int distanceSquared(long arg0_mc165a05dab99fcdb) {
      return this.distanceSquared(getX(arg0_mc165a05dab99fcdb), getZ(arg0_mc165a05dab99fcdb));
   }

   public static ChunkPos maxFromRegion(int arg0_m6710b8fe9e742b34, int arg1_m6710b8fe9e742b34) {
      return new ChunkPos((arg0_m6710b8fe9e742b34 << 5) + 31, (arg1_m6710b8fe9e742b34 << 5) + 31);
   }

   public int getMinBlockZ() {
      return SectionPos.sectionToBlockCoord(this.z);
   }

   public int getRegionLocalX() {
      return this.x & 31;
   }
}
