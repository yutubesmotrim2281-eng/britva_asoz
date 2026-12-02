package net.minecraft.core;

import com.google.common.collect.AbstractIterator;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.concurrent.Immutable;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;

@Immutable
public class BlockPos extends Vec3i {
   public static final Codec<BlockPos> CODEC = Codec.INT_STREAM
      .<BlockPos>comapFlatMap(
         arg0_mca155289cbdfda13 -> Util.fixedSize(arg0_mca155289cbdfda13, 3)
            .map(arg0_m94386874f58b68fa -> new BlockPos(arg0_m94386874f58b68fa[0], arg0_m94386874f58b68fa[1], arg0_m94386874f58b68fa[2])),
         arg0_mfec18164008e7bba -> IntStream.of(arg0_mfec18164008e7bba.getX(), arg0_mfec18164008e7bba.getY(), arg0_mfec18164008e7bba.getZ())
      )
      .stable();
   public static final StreamCodec<ByteBuf, BlockPos> STREAM_CODEC = new StreamCodec<ByteBuf, BlockPos>() {
      public BlockPos decode(ByteBuf var1) {
         return FriendlyByteBuf.readBlockPos(var1);
      }

      public void encode(ByteBuf var1, BlockPos var2) {
         FriendlyByteBuf.writeBlockPos(var1, var2);
      }
   };
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final BlockPos ZERO = new BlockPos(0, 0, 0);
   public static final int PACKED_HORIZONTAL_LENGTH = 1 + Mth.log2(Mth.smallestEncompassingPowerOfTwo(30000000));
   public static final int PACKED_Y_LENGTH = 64 - 2 * PACKED_HORIZONTAL_LENGTH;
   private static final long PACKED_X_MASK = (1L << PACKED_HORIZONTAL_LENGTH) - 1L;
   private static final long PACKED_Y_MASK = (1L << PACKED_Y_LENGTH) - 1L;
   private static final long PACKED_Z_MASK = (1L << PACKED_HORIZONTAL_LENGTH) - 1L;
   private static final int Y_OFFSET = 0;
   private static final int Z_OFFSET = PACKED_Y_LENGTH;
   private static final int X_OFFSET = PACKED_Y_LENGTH + PACKED_HORIZONTAL_LENGTH;
   public static final int MAX_HORIZONTAL_COORDINATE = (1 << PACKED_HORIZONTAL_LENGTH) / 2 - 1;

   public static Stream<BlockPos> withinManhattanStream(
      BlockPos arg0_m804afd95cf7211cb, int arg1_m804afd95cf7211cb, int arg2_m804afd95cf7211cb, int arg3_m804afd95cf7211cb
   ) {
      return StreamSupport.stream(
         withinManhattan(arg0_m804afd95cf7211cb, arg1_m804afd95cf7211cb, arg2_m804afd95cf7211cb, arg3_m804afd95cf7211cb).spliterator(), false
      );
   }

   public BlockPos above() {
      return this.relative(Direction.UP);
   }

   public Vec3 clampLocationWithin(Vec3 arg0_m484c190c6d21db11) {
      return new Vec3(
         Mth.clamp(arg0_m484c190c6d21db11.x, this.getX() + 1.0E-5F, this.getX() + 1.0 - 1.0E-5F),
         Mth.clamp(arg0_m484c190c6d21db11.y, this.getY() + 1.0E-5F, this.getY() + 1.0 - 1.0E-5F),
         Mth.clamp(arg0_m484c190c6d21db11.z, this.getZ() + 1.0E-5F, this.getZ() + 1.0 - 1.0E-5F)
      );
   }

   public static Stream<BlockPos> betweenClosedStream(BoundingBox arg0_m4ea063e8e668d52d) {
      return betweenClosedStream(
         Math.min(arg0_m4ea063e8e668d52d.minX(), arg0_m4ea063e8e668d52d.maxX()),
         Math.min(arg0_m4ea063e8e668d52d.minY(), arg0_m4ea063e8e668d52d.maxY()),
         Math.min(arg0_m4ea063e8e668d52d.minZ(), arg0_m4ea063e8e668d52d.maxZ()),
         Math.max(arg0_m4ea063e8e668d52d.minX(), arg0_m4ea063e8e668d52d.maxX()),
         Math.max(arg0_m4ea063e8e668d52d.minY(), arg0_m4ea063e8e668d52d.maxY()),
         Math.max(arg0_m4ea063e8e668d52d.minZ(), arg0_m4ea063e8e668d52d.maxZ())
      );
   }

   public BlockPos(Vec3i arg0_mabd52cc50b77413c) {
      this(arg0_mabd52cc50b77413c.getX(), arg0_mabd52cc50b77413c.getY(), arg0_mabd52cc50b77413c.getZ());
   }

   public BlockPos atY(int arg0_ma48801fcc0cdbfd4) {
      return new BlockPos(this.getX(), arg0_ma48801fcc0cdbfd4, this.getZ());
   }

   public BlockPos rotate(Rotation arg0_ma11dcd58d508102b) {
      switch (arg0_ma11dcd58d508102b) {
         case NONE:
         default:
            return this;
         case CLOCKWISE_90:
            return new BlockPos(-this.getZ(), this.getY(), this.getX());
         case CLOCKWISE_180:
            return new BlockPos(-this.getX(), this.getY(), -this.getZ());
         case COUNTERCLOCKWISE_90:
            return new BlockPos(this.getZ(), this.getY(), -this.getX());
      }
   }

   public static long getFlatIndex(long arg0_m9390e4b34a4f342a) {
      return arg0_m9390e4b34a4f342a & -16L;
   }

   public BlockPos north(int arg0_m30884687c03d7b0e) {
      return this.relative(Direction.NORTH, arg0_m30884687c03d7b0e);
   }

   public static Stream<BlockPos> betweenClosedStream(
      int arg0_m770de98d6f18a306,
      int arg1_m770de98d6f18a306,
      int arg2_m770de98d6f18a306,
      int arg3_m770de98d6f18a306,
      int arg4_m770de98d6f18a306,
      int arg5_m770de98d6f18a306
   ) {
      return StreamSupport.stream(
         betweenClosed(
               arg0_m770de98d6f18a306, arg1_m770de98d6f18a306, arg2_m770de98d6f18a306, arg3_m770de98d6f18a306, arg4_m770de98d6f18a306, arg5_m770de98d6f18a306
            )
            .spliterator(),
         false
      );
   }

   public BlockPos multiply(int arg0_m9ca314a15a79f7e4) {
      if (arg0_m9ca314a15a79f7e4 == 1) {
         return this;
      } else {
         return arg0_m9ca314a15a79f7e4 == 0
            ? ZERO
            : new BlockPos(this.getX() * arg0_m9ca314a15a79f7e4, this.getY() * arg0_m9ca314a15a79f7e4, this.getZ() * arg0_m9ca314a15a79f7e4);
      }
   }

   public BlockPos south() {
      return this.relative(Direction.SOUTH);
   }

   public BlockPos east() {
      return this.relative(Direction.EAST);
   }

   public BlockPos relative(Direction.Axis arg0_mf25280acb5ca1ea9, int arg1_mf25280acb5ca1ea9) {
      if (arg1_mf25280acb5ca1ea9 == 0) {
         return this;
      }

      int local3_4_mf25280acb5ca1ea9 = arg0_mf25280acb5ca1ea9 == Direction.Axis.X ? arg1_mf25280acb5ca1ea9 : 0;
      int local4_7_mf25280acb5ca1ea9 = arg0_mf25280acb5ca1ea9 == Direction.Axis.Y ? arg1_mf25280acb5ca1ea9 : 0;
      int local5_10_mf25280acb5ca1ea9 = arg0_mf25280acb5ca1ea9 == Direction.Axis.Z ? arg1_mf25280acb5ca1ea9 : 0;
      return new BlockPos(this.getX() + local3_4_mf25280acb5ca1ea9, this.getY() + local4_7_mf25280acb5ca1ea9, this.getZ() + local5_10_mf25280acb5ca1ea9);
   }

   public static int getZ(long arg0_m7b19ecf9ebb33bb3) {
      return (int)(arg0_m7b19ecf9ebb33bb3 << 64 - Z_OFFSET - PACKED_HORIZONTAL_LENGTH >> 64 - PACKED_HORIZONTAL_LENGTH);
   }

   public BlockPos offset(Vec3i arg0_m06fbaf3cd8bff6d0) {
      return this.offset(arg0_m06fbaf3cd8bff6d0.getX(), arg0_m06fbaf3cd8bff6d0.getY(), arg0_m06fbaf3cd8bff6d0.getZ());
   }

   public BlockPos immutable() {
      return this;
   }

   public static Optional<BlockPos> findClosestMatch(
      BlockPos arg0_mb279d7921c4d1c65, int arg1_mb279d7921c4d1c65, int arg2_mb279d7921c4d1c65, Predicate<BlockPos> arg3_mb279d7921c4d1c65
   ) {
      for (BlockPos local5_2_mb279d7921c4d1c65 : withinManhattan(arg0_mb279d7921c4d1c65, arg1_mb279d7921c4d1c65, arg2_mb279d7921c4d1c65, arg1_mb279d7921c4d1c65)) {
         if (arg3_mb279d7921c4d1c65.test(local5_2_mb279d7921c4d1c65)) {
            return Optional.of(local5_2_mb279d7921c4d1c65);
         }
      }

      return Optional.empty();
   }

   public static int getX(long arg0_m04c5e6ed555f415b) {
      return (int)(arg0_m04c5e6ed555f415b << 64 - X_OFFSET - PACKED_HORIZONTAL_LENGTH >> 64 - PACKED_HORIZONTAL_LENGTH);
   }

   public BlockPos above(int arg0_md03433ad02650d8d) {
      return this.relative(Direction.UP, arg0_md03433ad02650d8d);
   }

   public static Iterable<BlockPos> randomBetweenClosed(
      RandomSource arg0_m6e4c6915383fa79a,
      int arg1_m6e4c6915383fa79a,
      int arg2_m6e4c6915383fa79a,
      int arg3_m6e4c6915383fa79a,
      int arg4_m6e4c6915383fa79a,
      int arg5_m6e4c6915383fa79a,
      int arg6_m6e4c6915383fa79a,
      int arg7_m6e4c6915383fa79a
   ) {
      int local8_1_m6e4c6915383fa79a = arg5_m6e4c6915383fa79a - arg2_m6e4c6915383fa79a + 1;
      int local9_2_m6e4c6915383fa79a = arg6_m6e4c6915383fa79a - arg3_m6e4c6915383fa79a + 1;
      int local10_3_m6e4c6915383fa79a = arg7_m6e4c6915383fa79a - arg4_m6e4c6915383fa79a + 1;
      return () -> new AbstractIterator<BlockPos>() {
         final BlockPos.MutableBlockPos nextPos = new BlockPos.MutableBlockPos();
         int counter = arg1_m6e4c6915383fa79a;

         protected BlockPos computeNext() {
            if (this.counter <= 0) {
               return this.endOfData();
            }

            BlockPos.MutableBlockPos var1 = this.nextPos
               .set(
                  arg2_m6e4c6915383fa79a + arg0_m6e4c6915383fa79a.nextInt(local8_1_m6e4c6915383fa79a),
                  arg3_m6e4c6915383fa79a + arg0_m6e4c6915383fa79a.nextInt(local9_2_m6e4c6915383fa79a),
                  arg4_m6e4c6915383fa79a + arg0_m6e4c6915383fa79a.nextInt(local10_3_m6e4c6915383fa79a)
               );
            this.counter--;
            return var1;
         }
      };
   }

   public static Stream<BlockPos> betweenClosedStream(AABB arg0_m3e796009ca807fae) {
      return betweenClosedStream(
         Mth.floor(arg0_m3e796009ca807fae.minX),
         Mth.floor(arg0_m3e796009ca807fae.minY),
         Mth.floor(arg0_m3e796009ca807fae.minZ),
         Mth.floor(arg0_m3e796009ca807fae.maxX),
         Mth.floor(arg0_m3e796009ca807fae.maxY),
         Mth.floor(arg0_m3e796009ca807fae.maxZ)
      );
   }

   public static Iterable<BlockPos> betweenClosed(AABB arg0_mdf8ac844feead938) {
      BlockPos local1_1_mdf8ac844feead938 = containing(arg0_mdf8ac844feead938.minX, arg0_mdf8ac844feead938.minY, arg0_mdf8ac844feead938.minZ);
      BlockPos local2_2_mdf8ac844feead938 = containing(arg0_mdf8ac844feead938.maxX, arg0_mdf8ac844feead938.maxY, arg0_mdf8ac844feead938.maxZ);
      return betweenClosed(local1_1_mdf8ac844feead938, local2_2_mdf8ac844feead938);
   }

   public BlockPos north() {
      return this.relative(Direction.NORTH);
   }

   public BlockPos(int arg0_m8caa1ed7f6bf9761, int arg1_m8caa1ed7f6bf9761, int arg2_m8caa1ed7f6bf9761) {
      super(arg0_m8caa1ed7f6bf9761, arg1_m8caa1ed7f6bf9761, arg2_m8caa1ed7f6bf9761);
   }

   public static Iterable<BlockPos> betweenClosed(
      int arg0_m0504a2aafcdfe6fb,
      int arg1_m0504a2aafcdfe6fb,
      int arg2_m0504a2aafcdfe6fb,
      int arg3_m0504a2aafcdfe6fb,
      int arg4_m0504a2aafcdfe6fb,
      int arg5_m0504a2aafcdfe6fb
   ) {
      int local6_1_m0504a2aafcdfe6fb = arg3_m0504a2aafcdfe6fb - arg0_m0504a2aafcdfe6fb + 1;
      int local7_2_m0504a2aafcdfe6fb = arg4_m0504a2aafcdfe6fb - arg1_m0504a2aafcdfe6fb + 1;
      int local8_3_m0504a2aafcdfe6fb = arg5_m0504a2aafcdfe6fb - arg2_m0504a2aafcdfe6fb + 1;
      int local9_4_m0504a2aafcdfe6fb = local6_1_m0504a2aafcdfe6fb * local7_2_m0504a2aafcdfe6fb * local8_3_m0504a2aafcdfe6fb;
      return () -> new AbstractIterator<BlockPos>() {
         private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
         private int index;

         protected BlockPos computeNext() {
            if (this.index == local9_4_m0504a2aafcdfe6fb) {
               return this.endOfData();
            }

            int local1_2_me4d74a02145862f9 = this.index % local6_1_m0504a2aafcdfe6fb;
            int local2_3_me4d74a02145862f9 = this.index / local6_1_m0504a2aafcdfe6fb;
            int local3_4_me4d74a02145862f9 = local2_3_me4d74a02145862f9 % local7_2_m0504a2aafcdfe6fb;
            int local4_5_me4d74a02145862f9 = local2_3_me4d74a02145862f9 / local7_2_m0504a2aafcdfe6fb;
            this.index++;
            return this.cursor
               .set(
                  arg0_m0504a2aafcdfe6fb + local1_2_me4d74a02145862f9,
                  arg1_m0504a2aafcdfe6fb + local3_4_me4d74a02145862f9,
                  arg2_m0504a2aafcdfe6fb + local4_5_me4d74a02145862f9
               );
         }
      };
   }

   public BlockPos south(int arg0_m40792bf08288e163) {
      return this.relative(Direction.SOUTH, arg0_m40792bf08288e163);
   }

   public static long offset(long arg0_m7ea4d307da01bd44, int arg1_m7ea4d307da01bd44, int arg2_m7ea4d307da01bd44, int arg3_m7ea4d307da01bd44) {
      return asLong(
         getX(arg0_m7ea4d307da01bd44) + arg1_m7ea4d307da01bd44,
         getY(arg0_m7ea4d307da01bd44) + arg2_m7ea4d307da01bd44,
         getZ(arg0_m7ea4d307da01bd44) + arg3_m7ea4d307da01bd44
      );
   }

   public BlockPos west(int arg0_m0d35a79838468066) {
      return this.relative(Direction.WEST, arg0_m0d35a79838468066);
   }

   public BlockPos offset(int arg0_mc67cdcffa0129092, int arg1_mc67cdcffa0129092, int arg2_mc67cdcffa0129092) {
      return arg0_mc67cdcffa0129092 == 0 && arg1_mc67cdcffa0129092 == 0 && arg2_mc67cdcffa0129092 == 0
         ? this
         : new BlockPos(this.getX() + arg0_mc67cdcffa0129092, this.getY() + arg1_mc67cdcffa0129092, this.getZ() + arg2_mc67cdcffa0129092);
   }

   public BlockPos relative(Direction arg0_m99adfdf5edb5abec, int arg1_m99adfdf5edb5abec) {
      return arg1_m99adfdf5edb5abec == 0
         ? this
         : new BlockPos(
            this.getX() + arg0_m99adfdf5edb5abec.getStepX() * arg1_m99adfdf5edb5abec,
            this.getY() + arg0_m99adfdf5edb5abec.getStepY() * arg1_m99adfdf5edb5abec,
            this.getZ() + arg0_m99adfdf5edb5abec.getStepZ() * arg1_m99adfdf5edb5abec
         );
   }

   public static BlockPos min(BlockPos arg0_m412abf905b1238de, BlockPos arg1_m412abf905b1238de) {
      return new BlockPos(
         Math.min(arg0_m412abf905b1238de.getX(), arg1_m412abf905b1238de.getX()),
         Math.min(arg0_m412abf905b1238de.getY(), arg1_m412abf905b1238de.getY()),
         Math.min(arg0_m412abf905b1238de.getZ(), arg1_m412abf905b1238de.getZ())
      );
   }

   public static Iterable<BlockPos> withinManhattan(
      BlockPos arg0_me42c0d3997a277ee, int arg1_me42c0d3997a277ee, int arg2_me42c0d3997a277ee, int arg3_me42c0d3997a277ee
   ) {
      int local4_1_me42c0d3997a277ee = arg1_me42c0d3997a277ee + arg2_me42c0d3997a277ee + arg3_me42c0d3997a277ee;
      int local5_2_me42c0d3997a277ee = arg0_me42c0d3997a277ee.getX();
      int local6_3_me42c0d3997a277ee = arg0_me42c0d3997a277ee.getY();
      int local7_4_me42c0d3997a277ee = arg0_me42c0d3997a277ee.getZ();
      return () -> new AbstractIterator<BlockPos>() {
         private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
         private int currentDepth;
         private int maxX;
         private int maxY;
         private int x;
         private int y;
         private boolean zMirror;

         protected BlockPos computeNext() {
            if (this.zMirror) {
               this.zMirror = false;
               this.cursor.setZ(local7_4_me42c0d3997a277ee - (this.cursor.getZ() - local7_4_me42c0d3997a277ee));
               return this.cursor;
            }

            BlockPos local1_2_m6a79503e0ee8dc2a;
            for (local1_2_m6a79503e0ee8dc2a = null; local1_2_m6a79503e0ee8dc2a == null; this.y++) {
               if (this.y > this.maxY) {
                  this.x++;
                  if (this.x > this.maxX) {
                     this.currentDepth++;
                     if (this.currentDepth > local4_1_me42c0d3997a277ee) {
                        return this.endOfData();
                     }

                     this.maxX = Math.min(arg1_me42c0d3997a277ee, this.currentDepth);
                     this.x = -this.maxX;
                  }

                  this.maxY = Math.min(arg2_me42c0d3997a277ee, this.currentDepth - Math.abs(this.x));
                  this.y = -this.maxY;
               }

               int local2_6_m6a79503e0ee8dc2a = this.x;
               int local3_7_m6a79503e0ee8dc2a = this.y;
               int local4_8_m6a79503e0ee8dc2a = this.currentDepth - Math.abs(local2_6_m6a79503e0ee8dc2a) - Math.abs(local3_7_m6a79503e0ee8dc2a);
               if (local4_8_m6a79503e0ee8dc2a <= arg3_me42c0d3997a277ee) {
                  this.zMirror = local4_8_m6a79503e0ee8dc2a != 0;
                  local1_2_m6a79503e0ee8dc2a = this.cursor
                     .set(
                        local5_2_me42c0d3997a277ee + local2_6_m6a79503e0ee8dc2a,
                        local6_3_me42c0d3997a277ee + local3_7_m6a79503e0ee8dc2a,
                        local7_4_me42c0d3997a277ee + local4_8_m6a79503e0ee8dc2a
                     );
               }
            }

            return local1_2_m6a79503e0ee8dc2a;
         }
      };
   }

   public Vec3 getCenter() {
      return Vec3.atCenterOf(this);
   }

   public Vec3 getBottomCenter() {
      return Vec3.atBottomCenterOf(this);
   }

   public static BlockPos of(long arg0_m3754d5c17d998cf0) {
      return new BlockPos(getX(arg0_m3754d5c17d998cf0), getY(arg0_m3754d5c17d998cf0), getZ(arg0_m3754d5c17d998cf0));
   }

   public BlockPos.MutableBlockPos mutable() {
      return new BlockPos.MutableBlockPos(this.getX(), this.getY(), this.getZ());
   }

   public BlockPos below() {
      return this.relative(Direction.DOWN);
   }

   public static int breadthFirstTraversal(
      BlockPos arg0_mc1446170929775e9,
      int arg1_mc1446170929775e9,
      int arg2_mc1446170929775e9,
      BiConsumer<BlockPos, Consumer<BlockPos>> arg3_mc1446170929775e9,
      Function<BlockPos, BlockPos.TraversalNodeStatus> arg4_mc1446170929775e9
   ) {
      Queue<Pair<BlockPos, Integer>> local5_1_mc1446170929775e9 = new ArrayDeque<>();
      LongSet local6_2_mc1446170929775e9 = new LongOpenHashSet();
      local5_1_mc1446170929775e9.add(Pair.of(arg0_mc1446170929775e9, 0));
      int local7_3_mc1446170929775e9 = 0;

      while (!local5_1_mc1446170929775e9.isEmpty()) {
         Pair<BlockPos, Integer> local8_4_mc1446170929775e9 = local5_1_mc1446170929775e9.poll();
         BlockPos local9_5_mc1446170929775e9 = local8_4_mc1446170929775e9.getLeft();
         int local10_6_mc1446170929775e9 = local8_4_mc1446170929775e9.getRight();
         long local11_7_mc1446170929775e9 = local9_5_mc1446170929775e9.asLong();
         if (local6_2_mc1446170929775e9.add(local11_7_mc1446170929775e9)) {
            BlockPos.TraversalNodeStatus local13_8_mc1446170929775e9 = arg4_mc1446170929775e9.apply(local9_5_mc1446170929775e9);
            if (local13_8_mc1446170929775e9 != BlockPos.TraversalNodeStatus.SKIP) {
               if (local13_8_mc1446170929775e9 == BlockPos.TraversalNodeStatus.STOP) {
                  break;
               }

               if (++local7_3_mc1446170929775e9 >= arg2_mc1446170929775e9) {
                  return local7_3_mc1446170929775e9;
               }

               if (local10_6_mc1446170929775e9 < arg1_mc1446170929775e9) {
                  arg3_mc1446170929775e9.accept(
                     local9_5_mc1446170929775e9,
                     arg2_me6b7677f59663a87 -> local5_1_mc1446170929775e9.add(Pair.of(arg2_me6b7677f59663a87, local10_6_mc1446170929775e9 + 1))
                  );
               }
            }
         }
      }

      return local7_3_mc1446170929775e9;
   }

   public BlockPos relative(Direction arg0_m45721a7eda7b8615) {
      return new BlockPos(
         this.getX() + arg0_m45721a7eda7b8615.getStepX(), this.getY() + arg0_m45721a7eda7b8615.getStepY(), this.getZ() + arg0_m45721a7eda7b8615.getStepZ()
      );
   }

   public long asLong() {
      return asLong(this.getX(), this.getY(), this.getZ());
   }

   public static Iterable<BlockPos> betweenClosed(BlockPos arg0_madfff5436d65f0ad, BlockPos arg1_madfff5436d65f0ad) {
      return betweenClosed(
         Math.min(arg0_madfff5436d65f0ad.getX(), arg1_madfff5436d65f0ad.getX()),
         Math.min(arg0_madfff5436d65f0ad.getY(), arg1_madfff5436d65f0ad.getY()),
         Math.min(arg0_madfff5436d65f0ad.getZ(), arg1_madfff5436d65f0ad.getZ()),
         Math.max(arg0_madfff5436d65f0ad.getX(), arg1_madfff5436d65f0ad.getX()),
         Math.max(arg0_madfff5436d65f0ad.getY(), arg1_madfff5436d65f0ad.getY()),
         Math.max(arg0_madfff5436d65f0ad.getZ(), arg1_madfff5436d65f0ad.getZ())
      );
   }

   public static long asLong(int arg0_m139726fd9d7eac13, int arg1_m139726fd9d7eac13, int arg2_m139726fd9d7eac13) {
      long local3_1_m139726fd9d7eac13 = 0L;
      local3_1_m139726fd9d7eac13 |= (arg0_m139726fd9d7eac13 & PACKED_X_MASK) << X_OFFSET;
      local3_1_m139726fd9d7eac13 |= (arg1_m139726fd9d7eac13 & PACKED_Y_MASK) << 0;
      return local3_1_m139726fd9d7eac13 | (arg2_m139726fd9d7eac13 & PACKED_Z_MASK) << Z_OFFSET;
   }

   @Deprecated
   public static Stream<BlockPos> squareOutSouthEast(BlockPos arg0_mfb634c0b5f31ecf9) {
      return Stream.of(arg0_mfb634c0b5f31ecf9, arg0_mfb634c0b5f31ecf9.south(), arg0_mfb634c0b5f31ecf9.east(), arg0_mfb634c0b5f31ecf9.south().east());
   }

   public BlockPos cross(Vec3i arg0_m96b447a71afa64ce) {
      return new BlockPos(
         this.getY() * arg0_m96b447a71afa64ce.getZ() - this.getZ() * arg0_m96b447a71afa64ce.getY(),
         this.getZ() * arg0_m96b447a71afa64ce.getX() - this.getX() * arg0_m96b447a71afa64ce.getZ(),
         this.getX() * arg0_m96b447a71afa64ce.getY() - this.getY() * arg0_m96b447a71afa64ce.getX()
      );
   }

   public static Iterable<BlockPos> randomInCube(
      RandomSource arg0_m1dae121fb56ae7af, int arg1_m1dae121fb56ae7af, BlockPos arg2_m1dae121fb56ae7af, int arg3_m1dae121fb56ae7af
   ) {
      return randomBetweenClosed(
         arg0_m1dae121fb56ae7af,
         arg1_m1dae121fb56ae7af,
         arg2_m1dae121fb56ae7af.getX() - arg3_m1dae121fb56ae7af,
         arg2_m1dae121fb56ae7af.getY() - arg3_m1dae121fb56ae7af,
         arg2_m1dae121fb56ae7af.getZ() - arg3_m1dae121fb56ae7af,
         arg2_m1dae121fb56ae7af.getX() + arg3_m1dae121fb56ae7af,
         arg2_m1dae121fb56ae7af.getY() + arg3_m1dae121fb56ae7af,
         arg2_m1dae121fb56ae7af.getZ() + arg3_m1dae121fb56ae7af
      );
   }

   public BlockPos subtract(Vec3i arg0_m9c5041727789c841) {
      return this.offset(-arg0_m9c5041727789c841.getX(), -arg0_m9c5041727789c841.getY(), -arg0_m9c5041727789c841.getZ());
   }

   public static BlockPos containing(Position arg0_md92dbb024e6eff1b) {
      return containing(arg0_md92dbb024e6eff1b.x(), arg0_md92dbb024e6eff1b.y(), arg0_md92dbb024e6eff1b.z());
   }

   public static long offset(long arg0_m95826a1f63dc2c9a, Direction arg1_m95826a1f63dc2c9a) {
      return offset(arg0_m95826a1f63dc2c9a, arg1_m95826a1f63dc2c9a.getStepX(), arg1_m95826a1f63dc2c9a.getStepY(), arg1_m95826a1f63dc2c9a.getStepZ());
   }

   public static int getY(long arg0_mecdcb5c49424eea7) {
      return (int)(arg0_mecdcb5c49424eea7 << 64 - PACKED_Y_LENGTH >> 64 - PACKED_Y_LENGTH);
   }

   public BlockPos east(int arg0_madf5519468edb498) {
      return this.relative(Direction.EAST, arg0_madf5519468edb498);
   }

   public BlockPos west() {
      return this.relative(Direction.WEST);
   }

   public BlockPos below(int arg0_ma132cb1ac04b85f9) {
      return this.relative(Direction.DOWN, arg0_ma132cb1ac04b85f9);
   }

   public static Stream<BlockPos> betweenClosedStream(BlockPos arg0_md3cd4cc8ea86a5c2, BlockPos arg1_md3cd4cc8ea86a5c2) {
      return StreamSupport.stream(betweenClosed(arg0_md3cd4cc8ea86a5c2, arg1_md3cd4cc8ea86a5c2).spliterator(), false);
   }

   public static Iterable<BlockPos.MutableBlockPos> spiralAround(
      BlockPos arg0_mce48f122ee9e192e, int arg1_mce48f122ee9e192e, Direction arg2_mce48f122ee9e192e, Direction arg3_mce48f122ee9e192e
   ) {
      Validate.validState(arg2_mce48f122ee9e192e.getAxis() != arg3_mce48f122ee9e192e.getAxis(), "The two directions cannot be on the same axis");
      return () -> new AbstractIterator<BlockPos.MutableBlockPos>() {
         private final Direction[] directions = new Direction[]{
            arg2_mce48f122ee9e192e, arg3_mce48f122ee9e192e, arg2_mce48f122ee9e192e.getOpposite(), arg3_mce48f122ee9e192e.getOpposite()
         };
         private final BlockPos.MutableBlockPos cursor = arg0_mce48f122ee9e192e.mutable().move(arg3_mce48f122ee9e192e);
         private final int legs = 4 * arg1_mce48f122ee9e192e;
         private int leg = -1;
         private int legSize;
         private int legIndex;
         private int lastX = this.cursor.getX();
         private int lastY = this.cursor.getY();
         private int lastZ = this.cursor.getZ();

         protected BlockPos.MutableBlockPos computeNext() {
            this.cursor.set(this.lastX, this.lastY, this.lastZ).move(this.directions[(this.leg + 4) % 4]);
            this.lastX = this.cursor.getX();
            this.lastY = this.cursor.getY();
            this.lastZ = this.cursor.getZ();
            if (this.legIndex >= this.legSize) {
               if (this.leg >= this.legs) {
                  return this.endOfData();
               }

               this.leg++;
               this.legIndex = 0;
               this.legSize = this.leg / 2 + 1;
            }

            this.legIndex++;
            return this.cursor;
         }
      };
   }

   public static BlockPos containing(double arg0_m35fbf4b85933bda9, double arg1_m35fbf4b85933bda9, double arg2_m35fbf4b85933bda9) {
      return new BlockPos(Mth.floor(arg0_m35fbf4b85933bda9), Mth.floor(arg1_m35fbf4b85933bda9), Mth.floor(arg2_m35fbf4b85933bda9));
   }

   public static BlockPos max(BlockPos arg0_mde8ce42a152c8028, BlockPos arg1_mde8ce42a152c8028) {
      return new BlockPos(
         Math.max(arg0_mde8ce42a152c8028.getX(), arg1_mde8ce42a152c8028.getX()),
         Math.max(arg0_mde8ce42a152c8028.getY(), arg1_mde8ce42a152c8028.getY()),
         Math.max(arg0_mde8ce42a152c8028.getZ(), arg1_mde8ce42a152c8028.getZ())
      );
   }

   public static class MutableBlockPos extends BlockPos {
      public BlockPos.MutableBlockPos set(AxisCycle arg0_md238c10674d8b887, int arg1_md238c10674d8b887, int arg2_md238c10674d8b887, int arg3_md238c10674d8b887) {
         return this.set(
            arg0_md238c10674d8b887.cycle(arg1_md238c10674d8b887, arg2_md238c10674d8b887, arg3_md238c10674d8b887, Direction.Axis.X),
            arg0_md238c10674d8b887.cycle(arg1_md238c10674d8b887, arg2_md238c10674d8b887, arg3_md238c10674d8b887, Direction.Axis.Y),
            arg0_md238c10674d8b887.cycle(arg1_md238c10674d8b887, arg2_md238c10674d8b887, arg3_md238c10674d8b887, Direction.Axis.Z)
         );
      }

      public BlockPos.MutableBlockPos set(long arg0_medf0f31179054755) {
         return this.set(getX(arg0_medf0f31179054755), getY(arg0_medf0f31179054755), getZ(arg0_medf0f31179054755));
      }

      public BlockPos.MutableBlockPos setX(int arg0_mfbd419b6aefe62ef) {
         super.setX(arg0_mfbd419b6aefe62ef);
         return this;
      }

      public BlockPos.MutableBlockPos move(Vec3i arg0_md18f520b431b9b86) {
         return this.set(this.getX() + arg0_md18f520b431b9b86.getX(), this.getY() + arg0_md18f520b431b9b86.getY(), this.getZ() + arg0_md18f520b431b9b86.getZ());
      }

      public MutableBlockPos(int arg0_m50f50ba785fc7f4f, int arg1_m50f50ba785fc7f4f, int arg2_m50f50ba785fc7f4f) {
         super(arg0_m50f50ba785fc7f4f, arg1_m50f50ba785fc7f4f, arg2_m50f50ba785fc7f4f);
      }

      @Override
      public BlockPos offset(int arg0_mc05324d690281338, int arg1_mc05324d690281338, int arg2_mc05324d690281338) {
         return super.offset(arg0_mc05324d690281338, arg1_mc05324d690281338, arg2_mc05324d690281338).immutable();
      }

      @Override
      public BlockPos multiply(int arg0_m94f1b7200e4cd33d) {
         return super.multiply(arg0_m94f1b7200e4cd33d).immutable();
      }

      public BlockPos.MutableBlockPos set(double arg0_mf7132b242863a815, double arg1_mf7132b242863a815, double arg2_mf7132b242863a815) {
         return this.set(Mth.floor(arg0_mf7132b242863a815), Mth.floor(arg1_mf7132b242863a815), Mth.floor(arg2_mf7132b242863a815));
      }

      public BlockPos.MutableBlockPos set(int arg0_mc8e4b2bd567a5e32, int arg1_mc8e4b2bd567a5e32, int arg2_mc8e4b2bd567a5e32) {
         this.setX(arg0_mc8e4b2bd567a5e32);
         this.setY(arg1_mc8e4b2bd567a5e32);
         this.setZ(arg2_mc8e4b2bd567a5e32);
         return this;
      }

      public BlockPos.MutableBlockPos clamp(Direction.Axis arg0_mdf6f3c79124fe08c, int arg1_mdf6f3c79124fe08c, int arg2_mdf6f3c79124fe08c) {
         switch (arg0_mdf6f3c79124fe08c) {
            case X:
               return this.set(Mth.clamp(this.getX(), arg1_mdf6f3c79124fe08c, arg2_mdf6f3c79124fe08c), this.getY(), this.getZ());
            case Y:
               return this.set(this.getX(), Mth.clamp(this.getY(), arg1_mdf6f3c79124fe08c, arg2_mdf6f3c79124fe08c), this.getZ());
            case Z:
               return this.set(this.getX(), this.getY(), Mth.clamp(this.getZ(), arg1_mdf6f3c79124fe08c, arg2_mdf6f3c79124fe08c));
            default:
               throw new IllegalStateException("Unable to clamp axis " + arg0_mdf6f3c79124fe08c);
         }
      }

      public MutableBlockPos() {
         this(0, 0, 0);
      }

      public BlockPos.MutableBlockPos setY(int arg0_m08f3774ed3597211) {
         super.setY(arg0_m08f3774ed3597211);
         return this;
      }

      @Override
      public BlockPos relative(Direction.Axis arg0_m5a9cf4550abaef13, int arg1_m5a9cf4550abaef13) {
         return super.relative(arg0_m5a9cf4550abaef13, arg1_m5a9cf4550abaef13).immutable();
      }

      public MutableBlockPos(double arg0_mdd0a70f3bde2e558, double arg1_mdd0a70f3bde2e558, double arg2_mdd0a70f3bde2e558) {
         this(Mth.floor(arg0_mdd0a70f3bde2e558), Mth.floor(arg1_mdd0a70f3bde2e558), Mth.floor(arg2_mdd0a70f3bde2e558));
      }

      public BlockPos.MutableBlockPos setWithOffset(Vec3i arg0_m3db7702b6b73aadd, Vec3i arg1_m3db7702b6b73aadd) {
         return this.set(
            arg0_m3db7702b6b73aadd.getX() + arg1_m3db7702b6b73aadd.getX(),
            arg0_m3db7702b6b73aadd.getY() + arg1_m3db7702b6b73aadd.getY(),
            arg0_m3db7702b6b73aadd.getZ() + arg1_m3db7702b6b73aadd.getZ()
         );
      }

      public BlockPos.MutableBlockPos move(Direction arg0_ma64f83571aa84e89, int arg1_ma64f83571aa84e89) {
         return this.set(
            this.getX() + arg0_ma64f83571aa84e89.getStepX() * arg1_ma64f83571aa84e89,
            this.getY() + arg0_ma64f83571aa84e89.getStepY() * arg1_ma64f83571aa84e89,
            this.getZ() + arg0_ma64f83571aa84e89.getStepZ() * arg1_ma64f83571aa84e89
         );
      }

      public BlockPos.MutableBlockPos setWithOffset(Vec3i arg0_mc40023092f0ac1fb, Direction arg1_mc40023092f0ac1fb) {
         return this.set(
            arg0_mc40023092f0ac1fb.getX() + arg1_mc40023092f0ac1fb.getStepX(),
            arg0_mc40023092f0ac1fb.getY() + arg1_mc40023092f0ac1fb.getStepY(),
            arg0_mc40023092f0ac1fb.getZ() + arg1_mc40023092f0ac1fb.getStepZ()
         );
      }

      @Override
      public BlockPos rotate(Rotation arg0_m9401da074d827a7c) {
         return super.rotate(arg0_m9401da074d827a7c).immutable();
      }

      public BlockPos.MutableBlockPos setZ(int arg0_m2b2a6ef61d4a16e9) {
         super.setZ(arg0_m2b2a6ef61d4a16e9);
         return this;
      }

      @Override
      public BlockPos relative(Direction arg0_mf6e41bd354d84d58, int arg1_mf6e41bd354d84d58) {
         return super.relative(arg0_mf6e41bd354d84d58, arg1_mf6e41bd354d84d58).immutable();
      }

      public BlockPos.MutableBlockPos move(int arg0_mcea7fe8a8a90557c, int arg1_mcea7fe8a8a90557c, int arg2_mcea7fe8a8a90557c) {
         return this.set(this.getX() + arg0_mcea7fe8a8a90557c, this.getY() + arg1_mcea7fe8a8a90557c, this.getZ() + arg2_mcea7fe8a8a90557c);
      }

      public BlockPos.MutableBlockPos set(Vec3i arg0_m3a322c0788b85c75) {
         return this.set(arg0_m3a322c0788b85c75.getX(), arg0_m3a322c0788b85c75.getY(), arg0_m3a322c0788b85c75.getZ());
      }

      public BlockPos.MutableBlockPos setWithOffset(
         Vec3i arg0_m13e197bdf93f752a, int arg1_m13e197bdf93f752a, int arg2_m13e197bdf93f752a, int arg3_m13e197bdf93f752a
      ) {
         return this.set(
            arg0_m13e197bdf93f752a.getX() + arg1_m13e197bdf93f752a,
            arg0_m13e197bdf93f752a.getY() + arg2_m13e197bdf93f752a,
            arg0_m13e197bdf93f752a.getZ() + arg3_m13e197bdf93f752a
         );
      }

      @Override
      public BlockPos immutable() {
         return new BlockPos(this);
      }

      public BlockPos.MutableBlockPos move(Direction arg0_m80db7fbd0db5d312) {
         return this.move(arg0_m80db7fbd0db5d312, 1);
      }
   }

   public enum TraversalNodeStatus {
      ACCEPT,
      SKIP,
      STOP;
   }
}
