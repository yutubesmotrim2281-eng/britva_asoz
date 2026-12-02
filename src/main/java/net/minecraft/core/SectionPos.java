package net.minecraft.core;

import it.unimi.dsi.fastutil.longs.LongConsumer;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.entity.EntityAccess;

public class SectionPos extends Vec3i {
   public static final int SECTION_BITS = 4;
   public static final int SECTION_SIZE = 16;
   public static final int SECTION_MASK = 15;
   public static final int SECTION_HALF_SIZE = 8;
   public static final int SECTION_MAX_INDEX = 15;
   private static final int PACKED_X_LENGTH = 22;
   private static final int PACKED_Y_LENGTH = 20;
   private static final int PACKED_Z_LENGTH = 22;
   private static final long PACKED_X_MASK = 4194303L;
   private static final long PACKED_Y_MASK = 1048575L;
   private static final long PACKED_Z_MASK = 4194303L;
   private static final int Y_OFFSET = 0;
   private static final int Z_OFFSET = 20;
   private static final int X_OFFSET = 42;
   private static final int RELATIVE_X_SHIFT = 8;
   private static final int RELATIVE_Y_SHIFT = 0;
   private static final int RELATIVE_Z_SHIFT = 4;

   public BlockPos center() {
      int local1_1_mdff4b0f7418880ab = 8;
      return this.origin().offset(8, 8, 8);
   }

   public static void aroundAndAtBlockPos(BlockPos arg0_m093e9d619eb450eb, LongConsumer arg1_m093e9d619eb450eb) {
      aroundAndAtBlockPos(arg0_m093e9d619eb450eb.getX(), arg0_m093e9d619eb450eb.getY(), arg0_m093e9d619eb450eb.getZ(), arg1_m093e9d619eb450eb);
   }

   public static long getZeroNode(long arg0_m26ed887d11f745bd) {
      return arg0_m26ed887d11f745bd & -1048576L;
   }

   public static SectionPos of(EntityAccess arg0_m44fd5fe72f8bb4d5) {
      return of(arg0_m44fd5fe72f8bb4d5.blockPosition());
   }

   public static int sectionRelative(int arg0_mcb06927461749ebb) {
      return arg0_mcb06927461749ebb & 15;
   }

   public static int y(long arg0_ma0dd6a66f3c8933a) {
      return (int)(arg0_ma0dd6a66f3c8933a << 44 >> 44);
   }

   SectionPos(int arg0_m52e3a3216c3afbb2, int arg1_m52e3a3216c3afbb2, int arg2_m52e3a3216c3afbb2) {
      super(arg0_m52e3a3216c3afbb2, arg1_m52e3a3216c3afbb2, arg2_m52e3a3216c3afbb2);
   }

   public static long asLong(BlockPos arg0_maf4f2b2323668399) {
      return asLong(
         blockToSectionCoord(arg0_maf4f2b2323668399.getX()),
         blockToSectionCoord(arg0_maf4f2b2323668399.getY()),
         blockToSectionCoord(arg0_maf4f2b2323668399.getZ())
      );
   }

   public static long offset(long arg0_m59654d3d567eb235, int arg1_m59654d3d567eb235, int arg2_m59654d3d567eb235, int arg3_m59654d3d567eb235) {
      return asLong(
         x(arg0_m59654d3d567eb235) + arg1_m59654d3d567eb235,
         y(arg0_m59654d3d567eb235) + arg2_m59654d3d567eb235,
         z(arg0_m59654d3d567eb235) + arg3_m59654d3d567eb235
      );
   }

   public static int sectionRelativeX(short arg0_me56a707e7cc4a614) {
      return arg0_me56a707e7cc4a614 >>> 8 & 15;
   }

   public static SectionPos of(BlockPos arg0_m62b7341a0116150c) {
      return new SectionPos(
         blockToSectionCoord(arg0_m62b7341a0116150c.getX()),
         blockToSectionCoord(arg0_m62b7341a0116150c.getY()),
         blockToSectionCoord(arg0_m62b7341a0116150c.getZ())
      );
   }

   public static Stream<SectionPos> aroundChunk(
      ChunkPos arg0_mfb73c4f401ed1dda, int arg1_mfb73c4f401ed1dda, int arg2_mfb73c4f401ed1dda, int arg3_mfb73c4f401ed1dda
   ) {
      int local4_1_mfb73c4f401ed1dda = arg0_mfb73c4f401ed1dda.x;
      int local5_2_mfb73c4f401ed1dda = arg0_mfb73c4f401ed1dda.z;
      return betweenClosedStream(
         local4_1_mfb73c4f401ed1dda - arg1_mfb73c4f401ed1dda,
         arg2_mfb73c4f401ed1dda,
         local5_2_mfb73c4f401ed1dda - arg1_mfb73c4f401ed1dda,
         local4_1_mfb73c4f401ed1dda + arg1_mfb73c4f401ed1dda,
         arg3_mfb73c4f401ed1dda,
         local5_2_mfb73c4f401ed1dda + arg1_mfb73c4f401ed1dda
      );
   }

   public static void aroundAndAtBlockPos(long arg0_m9e7a41bca29d4be4, LongConsumer arg1_m9e7a41bca29d4be4) {
      aroundAndAtBlockPos(
         BlockPos.getX(arg0_m9e7a41bca29d4be4), BlockPos.getY(arg0_m9e7a41bca29d4be4), BlockPos.getZ(arg0_m9e7a41bca29d4be4), arg1_m9e7a41bca29d4be4
      );
   }

   public static int sectionRelativeY(short arg0_m0fab63b6ae89c8c1) {
      return arg0_m0fab63b6ae89c8c1 >>> 0 & 15;
   }

   public static int x(long arg0_m63d9a93783e6cf74) {
      return (int)(arg0_m63d9a93783e6cf74 << 0 >> 42);
   }

   public int y() {
      return this.getY();
   }

   public static int posToSectionCoord(double arg0_m5f6a94c8def53e54) {
      return blockToSectionCoord(Mth.floor(arg0_m5f6a94c8def53e54));
   }

   public static int sectionToBlockCoord(int arg0_m7ab7508ec6adf012) {
      return arg0_m7ab7508ec6adf012 << 4;
   }

   public int relativeToBlockZ(short arg0_md29e9870c0d75322) {
      return this.minBlockZ() + sectionRelativeZ(arg0_md29e9870c0d75322);
   }

   public long asLong() {
      return asLong(this.x(), this.y(), this.z());
   }

   public static SectionPos of(ChunkPos arg0_m32706e1178e50de4, int arg1_m32706e1178e50de4) {
      return new SectionPos(arg0_m32706e1178e50de4.x, arg1_m32706e1178e50de4, arg0_m32706e1178e50de4.z);
   }

   public SectionPos offset(int arg0_mc9b67edd462b6d88, int arg1_mc9b67edd462b6d88, int arg2_mc9b67edd462b6d88) {
      return arg0_mc9b67edd462b6d88 == 0 && arg1_mc9b67edd462b6d88 == 0 && arg2_mc9b67edd462b6d88 == 0
         ? this
         : new SectionPos(this.x() + arg0_mc9b67edd462b6d88, this.y() + arg1_mc9b67edd462b6d88, this.z() + arg2_mc9b67edd462b6d88);
   }

   public Stream<BlockPos> blocksInside() {
      return BlockPos.betweenClosedStream(this.minBlockX(), this.minBlockY(), this.minBlockZ(), this.maxBlockX(), this.maxBlockY(), this.maxBlockZ());
   }

   public static SectionPos of(Position arg0_mcd4d8d3d6fcd7338) {
      return new SectionPos(
         blockToSectionCoord(arg0_mcd4d8d3d6fcd7338.x()), blockToSectionCoord(arg0_mcd4d8d3d6fcd7338.y()), blockToSectionCoord(arg0_mcd4d8d3d6fcd7338.z())
      );
   }

   public int z() {
      return this.getZ();
   }

   public int minBlockY() {
      return sectionToBlockCoord(this.y());
   }

   public static int z(long arg0_m2b126925fef15ef0) {
      return (int)(arg0_m2b126925fef15ef0 << 22 >> 42);
   }

   public int x() {
      return this.getX();
   }

   public ChunkPos chunk() {
      return new ChunkPos(this.x(), this.z());
   }

   public static SectionPos of(long arg0_medece84ee494467a) {
      return new SectionPos(x(arg0_medece84ee494467a), y(arg0_medece84ee494467a), z(arg0_medece84ee494467a));
   }

   public static void aroundAndAtBlockPos(
      int arg0_mc0a980fc114f7e6d, int arg1_mc0a980fc114f7e6d, int arg2_mc0a980fc114f7e6d, LongConsumer arg3_mc0a980fc114f7e6d
   ) {
      int local4_1_mc0a980fc114f7e6d = blockToSectionCoord(arg0_mc0a980fc114f7e6d - 1);
      int local5_2_mc0a980fc114f7e6d = blockToSectionCoord(arg0_mc0a980fc114f7e6d + 1);
      int local6_3_mc0a980fc114f7e6d = blockToSectionCoord(arg1_mc0a980fc114f7e6d - 1);
      int local7_4_mc0a980fc114f7e6d = blockToSectionCoord(arg1_mc0a980fc114f7e6d + 1);
      int local8_5_mc0a980fc114f7e6d = blockToSectionCoord(arg2_mc0a980fc114f7e6d - 1);
      int local9_6_mc0a980fc114f7e6d = blockToSectionCoord(arg2_mc0a980fc114f7e6d + 1);
      if (local4_1_mc0a980fc114f7e6d == local5_2_mc0a980fc114f7e6d
         && local6_3_mc0a980fc114f7e6d == local7_4_mc0a980fc114f7e6d
         && local8_5_mc0a980fc114f7e6d == local9_6_mc0a980fc114f7e6d) {
         arg3_mc0a980fc114f7e6d.accept(asLong(local4_1_mc0a980fc114f7e6d, local6_3_mc0a980fc114f7e6d, local8_5_mc0a980fc114f7e6d));
      } else {
         for (int local10_8_mc0a980fc114f7e6d = local4_1_mc0a980fc114f7e6d;
            local10_8_mc0a980fc114f7e6d <= local5_2_mc0a980fc114f7e6d;
            local10_8_mc0a980fc114f7e6d++
         ) {
            for (int local11_9_mc0a980fc114f7e6d = local6_3_mc0a980fc114f7e6d;
               local11_9_mc0a980fc114f7e6d <= local7_4_mc0a980fc114f7e6d;
               local11_9_mc0a980fc114f7e6d++
            ) {
               for (int local12_10_mc0a980fc114f7e6d = local8_5_mc0a980fc114f7e6d;
                  local12_10_mc0a980fc114f7e6d <= local9_6_mc0a980fc114f7e6d;
                  local12_10_mc0a980fc114f7e6d++
               ) {
                  arg3_mc0a980fc114f7e6d.accept(asLong(local10_8_mc0a980fc114f7e6d, local11_9_mc0a980fc114f7e6d, local12_10_mc0a980fc114f7e6d));
               }
            }
         }
      }
   }

   public static long blockToSection(long arg0_mae0fa980e1270316) {
      return asLong(
         blockToSectionCoord(BlockPos.getX(arg0_mae0fa980e1270316)),
         blockToSectionCoord(BlockPos.getY(arg0_mae0fa980e1270316)),
         blockToSectionCoord(BlockPos.getZ(arg0_mae0fa980e1270316))
      );
   }

   public int maxBlockZ() {
      return sectionToBlockCoord(this.z(), 15);
   }

   public int relativeToBlockY(short arg0_m2661b71700353ff5) {
      return this.minBlockY() + sectionRelativeY(arg0_m2661b71700353ff5);
   }

   public BlockPos origin() {
      return new BlockPos(sectionToBlockCoord(this.x()), sectionToBlockCoord(this.y()), sectionToBlockCoord(this.z()));
   }

   public int minBlockZ() {
      return sectionToBlockCoord(this.z());
   }

   public static int blockToSectionCoord(int arg0_md49278f9c4f53a2b) {
      return arg0_md49278f9c4f53a2b >> 4;
   }

   public int relativeToBlockX(short arg0_m64f880dc8803df61) {
      return this.minBlockX() + sectionRelativeX(arg0_m64f880dc8803df61);
   }

   public BlockPos relativeToBlockPos(short arg0_m058f6fbdbc33f2a8) {
      return new BlockPos(
         this.relativeToBlockX(arg0_m058f6fbdbc33f2a8), this.relativeToBlockY(arg0_m058f6fbdbc33f2a8), this.relativeToBlockZ(arg0_m058f6fbdbc33f2a8)
      );
   }

   public int minBlockX() {
      return sectionToBlockCoord(this.x());
   }

   public static int sectionRelativeZ(short arg0_mb213ad5f9aa6e39b) {
      return arg0_mb213ad5f9aa6e39b >>> 4 & 15;
   }

   public int maxBlockY() {
      return sectionToBlockCoord(this.y(), 15);
   }

   public static long getZeroNode(int arg0_m31db6c01e7707e43, int arg1_m31db6c01e7707e43) {
      return getZeroNode(asLong(arg0_m31db6c01e7707e43, 0, arg1_m31db6c01e7707e43));
   }

   public static int sectionToBlockCoord(int arg0_mdfaf1fa9c3196677, int arg1_mdfaf1fa9c3196677) {
      return sectionToBlockCoord(arg0_mdfaf1fa9c3196677) + arg1_mdfaf1fa9c3196677;
   }

   public static short sectionRelativePos(BlockPos arg0_m804680710fdce2fa) {
      int local1_1_m804680710fdce2fa = sectionRelative(arg0_m804680710fdce2fa.getX());
      int local2_2_m804680710fdce2fa = sectionRelative(arg0_m804680710fdce2fa.getY());
      int local3_3_m804680710fdce2fa = sectionRelative(arg0_m804680710fdce2fa.getZ());
      return (short)(local1_1_m804680710fdce2fa << 8 | local3_3_m804680710fdce2fa << 4 | local2_2_m804680710fdce2fa << 0);
   }

   public static SectionPos of(int arg0_m8bf806aa86d144bd, int arg1_m8bf806aa86d144bd, int arg2_m8bf806aa86d144bd) {
      return new SectionPos(arg0_m8bf806aa86d144bd, arg1_m8bf806aa86d144bd, arg2_m8bf806aa86d144bd);
   }

   public static long asLong(int arg0_mc733729b8e271474, int arg1_mc733729b8e271474, int arg2_mc733729b8e271474) {
      long local3_1_mc733729b8e271474 = 0L;
      local3_1_mc733729b8e271474 |= (arg0_mc733729b8e271474 & 4194303L) << 42;
      local3_1_mc733729b8e271474 |= (arg1_mc733729b8e271474 & 1048575L) << 0;
      return local3_1_mc733729b8e271474 | (arg2_mc733729b8e271474 & 4194303L) << 20;
   }

   public static long offset(long arg0_m3417fbccd94c5532, Direction arg1_m3417fbccd94c5532) {
      return offset(arg0_m3417fbccd94c5532, arg1_m3417fbccd94c5532.getStepX(), arg1_m3417fbccd94c5532.getStepY(), arg1_m3417fbccd94c5532.getStepZ());
   }

   public static int blockToSectionCoord(double arg0_m9943fd815c0d8aa2) {
      return Mth.floor(arg0_m9943fd815c0d8aa2) >> 4;
   }

   public static SectionPos bottomOf(ChunkAccess arg0_medb9c2ff78edf066) {
      return of(arg0_medb9c2ff78edf066.getPos(), arg0_medb9c2ff78edf066.getMinSectionY());
   }

   public static Stream<SectionPos> cube(SectionPos arg0_m983b727c50d74acf, int arg1_m983b727c50d74acf) {
      int local2_1_m983b727c50d74acf = arg0_m983b727c50d74acf.x();
      int local3_2_m983b727c50d74acf = arg0_m983b727c50d74acf.y();
      int local4_3_m983b727c50d74acf = arg0_m983b727c50d74acf.z();
      return betweenClosedStream(
         local2_1_m983b727c50d74acf - arg1_m983b727c50d74acf,
         local3_2_m983b727c50d74acf - arg1_m983b727c50d74acf,
         local4_3_m983b727c50d74acf - arg1_m983b727c50d74acf,
         local2_1_m983b727c50d74acf + arg1_m983b727c50d74acf,
         local3_2_m983b727c50d74acf + arg1_m983b727c50d74acf,
         local4_3_m983b727c50d74acf + arg1_m983b727c50d74acf
      );
   }

   public static Stream<SectionPos> betweenClosedStream(
      final int arg0_md3949aead3632eb9,
      final int arg1_md3949aead3632eb9,
      final int arg2_md3949aead3632eb9,
      final int arg3_md3949aead3632eb9,
      final int arg4_md3949aead3632eb9,
      final int arg5_md3949aead3632eb9
   ) {
      return StreamSupport.stream(
         new AbstractSpliterator<SectionPos>(
            (arg3_md3949aead3632eb9 - arg0_md3949aead3632eb9 + 1)
               * (arg4_md3949aead3632eb9 - arg1_md3949aead3632eb9 + 1)
               * (arg5_md3949aead3632eb9 - arg2_md3949aead3632eb9 + 1),
            64
         ) {
            final Cursor3D cursor = new Cursor3D(
               arg0_md3949aead3632eb9, arg1_md3949aead3632eb9, arg2_md3949aead3632eb9, arg3_md3949aead3632eb9, arg4_md3949aead3632eb9, arg5_md3949aead3632eb9
            );

            @Override
            public boolean tryAdvance(Consumer<? super SectionPos> arg0_m867c1e88ef924887) {
               if (this.cursor.advance()) {
                  arg0_m867c1e88ef924887.accept(new SectionPos(this.cursor.nextX(), this.cursor.nextY(), this.cursor.nextZ()));
                  return true;
               } else {
                  return false;
               }
            }
         },
         false
      );
   }

   public int maxBlockX() {
      return sectionToBlockCoord(this.x(), 15);
   }
}
