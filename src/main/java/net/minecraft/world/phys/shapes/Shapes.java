package net.minecraft.world.phys.shapes;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.math.DoubleMath;
import com.google.common.math.IntMath;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.Util;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

public final class Shapes {
   public static final double EPSILON = 1.0E-7;
   public static final double BIG_EPSILON = 1.0E-6;
   private static final VoxelShape BLOCK = Util.make(() -> {
      DiscreteVoxelShape local0_0_m1d3b5a22a4899dfa = new BitSetDiscreteVoxelShape(1, 1, 1);
      local0_0_m1d3b5a22a4899dfa.fill(0, 0, 0);
      return new CubeVoxelShape(local0_0_m1d3b5a22a4899dfa);
   });
   public static final VoxelShape INFINITY = box(
      Double.NEGATIVE_INFINITY,
      Double.NEGATIVE_INFINITY,
      Double.NEGATIVE_INFINITY,
      Double.POSITIVE_INFINITY,
      Double.POSITIVE_INFINITY,
      Double.POSITIVE_INFINITY
   );
   private static final VoxelShape EMPTY = new ArrayVoxelShape(
      new BitSetDiscreteVoxelShape(0, 0, 0),
      new DoubleArrayList(new double[]{0.0}),
      new DoubleArrayList(new double[]{0.0}),
      new DoubleArrayList(new double[]{0.0})
   );

   public static boolean faceShapeOccludes(VoxelShape arg0_m8bee44e229a1c32f, VoxelShape arg1_m8bee44e229a1c32f) {
      if (arg0_m8bee44e229a1c32f != block() && arg1_m8bee44e229a1c32f != block()) {
         return arg0_m8bee44e229a1c32f.isEmpty() && arg1_m8bee44e229a1c32f.isEmpty()
            ? false
            : !joinIsNotEmpty(block(), joinUnoptimized(arg0_m8bee44e229a1c32f, arg1_m8bee44e229a1c32f, BooleanOp.OR), BooleanOp.ONLY_FIRST);
      } else {
         return true;
      }
   }

   public static boolean joinIsNotEmpty(VoxelShape arg0_mdbf82d9716fe9f99, VoxelShape arg1_mdbf82d9716fe9f99, BooleanOp arg2_mdbf82d9716fe9f99) {
      if (arg2_mdbf82d9716fe9f99.apply(false, false)) {
         throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException());
      }

      boolean local3_2_mdbf82d9716fe9f99 = arg0_mdbf82d9716fe9f99.isEmpty();
      boolean local4_3_mdbf82d9716fe9f99 = arg1_mdbf82d9716fe9f99.isEmpty();
      if (!local3_2_mdbf82d9716fe9f99 && !local4_3_mdbf82d9716fe9f99) {
         if (arg0_mdbf82d9716fe9f99 == arg1_mdbf82d9716fe9f99) {
            return arg2_mdbf82d9716fe9f99.apply(true, true);
         }

         boolean local5_5_mdbf82d9716fe9f99 = arg2_mdbf82d9716fe9f99.apply(true, false);
         boolean local6_6_mdbf82d9716fe9f99 = arg2_mdbf82d9716fe9f99.apply(false, true);

         for (Direction.Axis local10_8_mdbf82d9716fe9f99 : AxisCycle.AXIS_VALUES) {
            if (arg0_mdbf82d9716fe9f99.max(local10_8_mdbf82d9716fe9f99) < arg1_mdbf82d9716fe9f99.min(local10_8_mdbf82d9716fe9f99) - 1.0E-7) {
               return local5_5_mdbf82d9716fe9f99 || local6_6_mdbf82d9716fe9f99;
            }

            if (arg1_mdbf82d9716fe9f99.max(local10_8_mdbf82d9716fe9f99) < arg0_mdbf82d9716fe9f99.min(local10_8_mdbf82d9716fe9f99) - 1.0E-7) {
               return local5_5_mdbf82d9716fe9f99 || local6_6_mdbf82d9716fe9f99;
            }
         }

         IndexMerger local7_18_mdbf82d9716fe9f99 = createIndexMerger(
            1,
            arg0_mdbf82d9716fe9f99.getCoords(Direction.Axis.X),
            arg1_mdbf82d9716fe9f99.getCoords(Direction.Axis.X),
            local5_5_mdbf82d9716fe9f99,
            local6_6_mdbf82d9716fe9f99
         );
         IndexMerger local8_19_mdbf82d9716fe9f99 = createIndexMerger(
            local7_18_mdbf82d9716fe9f99.size() - 1,
            arg0_mdbf82d9716fe9f99.getCoords(Direction.Axis.Y),
            arg1_mdbf82d9716fe9f99.getCoords(Direction.Axis.Y),
            local5_5_mdbf82d9716fe9f99,
            local6_6_mdbf82d9716fe9f99
         );
         IndexMerger local9_20_mdbf82d9716fe9f99 = createIndexMerger(
            (local7_18_mdbf82d9716fe9f99.size() - 1) * (local8_19_mdbf82d9716fe9f99.size() - 1),
            arg0_mdbf82d9716fe9f99.getCoords(Direction.Axis.Z),
            arg1_mdbf82d9716fe9f99.getCoords(Direction.Axis.Z),
            local5_5_mdbf82d9716fe9f99,
            local6_6_mdbf82d9716fe9f99
         );
         return joinIsNotEmpty(
            local7_18_mdbf82d9716fe9f99,
            local8_19_mdbf82d9716fe9f99,
            local9_20_mdbf82d9716fe9f99,
            arg0_mdbf82d9716fe9f99.shape,
            arg1_mdbf82d9716fe9f99.shape,
            arg2_mdbf82d9716fe9f99
         );
      } else {
         return arg2_mdbf82d9716fe9f99.apply(!local3_2_mdbf82d9716fe9f99, !local4_3_mdbf82d9716fe9f99);
      }
   }

   public static boolean mergedFaceOccludes(VoxelShape arg0_m29dfd9c42a044111, VoxelShape arg1_m29dfd9c42a044111, Direction arg2_m29dfd9c42a044111) {
      if (arg0_m29dfd9c42a044111 != block() && arg1_m29dfd9c42a044111 != block()) {
         Direction.Axis local3_1_m29dfd9c42a044111 = arg2_m29dfd9c42a044111.getAxis();
         Direction.AxisDirection local4_2_m29dfd9c42a044111 = arg2_m29dfd9c42a044111.getAxisDirection();
         VoxelShape local5_5_m29dfd9c42a044111 = local4_2_m29dfd9c42a044111 == Direction.AxisDirection.POSITIVE
            ? arg0_m29dfd9c42a044111
            : arg1_m29dfd9c42a044111;
         VoxelShape local6_8_m29dfd9c42a044111 = local4_2_m29dfd9c42a044111 == Direction.AxisDirection.POSITIVE
            ? arg1_m29dfd9c42a044111
            : arg0_m29dfd9c42a044111;
         if (!DoubleMath.fuzzyEquals(local5_5_m29dfd9c42a044111.max(local3_1_m29dfd9c42a044111), 1.0, 1.0E-7)) {
            local5_5_m29dfd9c42a044111 = empty();
         }

         if (!DoubleMath.fuzzyEquals(local6_8_m29dfd9c42a044111.min(local3_1_m29dfd9c42a044111), 0.0, 1.0E-7)) {
            local6_8_m29dfd9c42a044111 = empty();
         }

         return !joinIsNotEmpty(
            block(),
            joinUnoptimized(
               new SliceShape(local5_5_m29dfd9c42a044111, local3_1_m29dfd9c42a044111, local5_5_m29dfd9c42a044111.shape.getSize(local3_1_m29dfd9c42a044111) - 1),
               new SliceShape(local6_8_m29dfd9c42a044111, local3_1_m29dfd9c42a044111, 0),
               BooleanOp.OR
            ),
            BooleanOp.ONLY_FIRST
         );
      } else {
         return true;
      }
   }

   @VisibleForTesting
   protected static int findBits(double arg0_m774c3aa855e8e860, double arg1_m774c3aa855e8e860) {
      if (!(arg0_m774c3aa855e8e860 < -1.0E-7) && !(arg1_m774c3aa855e8e860 > 1.0000001)) {
         for (int local4_1_m774c3aa855e8e860 = 0; local4_1_m774c3aa855e8e860 <= 3; local4_1_m774c3aa855e8e860++) {
            int local5_2_m774c3aa855e8e860 = 1 << local4_1_m774c3aa855e8e860;
            double local6_3_m774c3aa855e8e860 = arg0_m774c3aa855e8e860 * local5_2_m774c3aa855e8e860;
            double local8_4_m774c3aa855e8e860 = arg1_m774c3aa855e8e860 * local5_2_m774c3aa855e8e860;
            boolean local10_7_m774c3aa855e8e860 = Math.abs(local6_3_m774c3aa855e8e860 - Math.round(local6_3_m774c3aa855e8e860))
               < 1.0E-7 * local5_2_m774c3aa855e8e860;
            boolean local11_10_m774c3aa855e8e860 = Math.abs(local8_4_m774c3aa855e8e860 - Math.round(local8_4_m774c3aa855e8e860))
               < 1.0E-7 * local5_2_m774c3aa855e8e860;
            if (local10_7_m774c3aa855e8e860 && local11_10_m774c3aa855e8e860) {
               return local4_1_m774c3aa855e8e860;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static VoxelShape box(
      double arg0_m30c26c25cee71d76,
      double arg1_m30c26c25cee71d76,
      double arg2_m30c26c25cee71d76,
      double arg3_m30c26c25cee71d76,
      double arg4_m30c26c25cee71d76,
      double arg5_m30c26c25cee71d76
   ) {
      if (!(arg0_m30c26c25cee71d76 > arg3_m30c26c25cee71d76)
         && !(arg1_m30c26c25cee71d76 > arg4_m30c26c25cee71d76)
         && !(arg2_m30c26c25cee71d76 > arg5_m30c26c25cee71d76)) {
         return create(
            arg0_m30c26c25cee71d76, arg1_m30c26c25cee71d76, arg2_m30c26c25cee71d76, arg3_m30c26c25cee71d76, arg4_m30c26c25cee71d76, arg5_m30c26c25cee71d76
         );
      } else {
         throw new IllegalArgumentException("The min values need to be smaller or equals to the max values");
      }
   }

   public static VoxelShape joinUnoptimized(VoxelShape arg0_mf474e794917e86fc, VoxelShape arg1_mf474e794917e86fc, BooleanOp arg2_mf474e794917e86fc) {
      if (arg2_mf474e794917e86fc.apply(false, false)) {
         throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException());
      }

      if (arg0_mf474e794917e86fc == arg1_mf474e794917e86fc) {
         return arg2_mf474e794917e86fc.apply(true, true) ? arg0_mf474e794917e86fc : empty();
      }

      boolean local3_5_mf474e794917e86fc = arg2_mf474e794917e86fc.apply(true, false);
      boolean local4_6_mf474e794917e86fc = arg2_mf474e794917e86fc.apply(false, true);
      if (arg0_mf474e794917e86fc.isEmpty()) {
         return local4_6_mf474e794917e86fc ? arg1_mf474e794917e86fc : empty();
      }

      if (arg1_mf474e794917e86fc.isEmpty()) {
         return local3_5_mf474e794917e86fc ? arg0_mf474e794917e86fc : empty();
      }

      IndexMerger local5_13_mf474e794917e86fc = createIndexMerger(
         1,
         arg0_mf474e794917e86fc.getCoords(Direction.Axis.X),
         arg1_mf474e794917e86fc.getCoords(Direction.Axis.X),
         local3_5_mf474e794917e86fc,
         local4_6_mf474e794917e86fc
      );
      IndexMerger local6_14_mf474e794917e86fc = createIndexMerger(
         local5_13_mf474e794917e86fc.size() - 1,
         arg0_mf474e794917e86fc.getCoords(Direction.Axis.Y),
         arg1_mf474e794917e86fc.getCoords(Direction.Axis.Y),
         local3_5_mf474e794917e86fc,
         local4_6_mf474e794917e86fc
      );
      IndexMerger local7_15_mf474e794917e86fc = createIndexMerger(
         (local5_13_mf474e794917e86fc.size() - 1) * (local6_14_mf474e794917e86fc.size() - 1),
         arg0_mf474e794917e86fc.getCoords(Direction.Axis.Z),
         arg1_mf474e794917e86fc.getCoords(Direction.Axis.Z),
         local3_5_mf474e794917e86fc,
         local4_6_mf474e794917e86fc
      );
      BitSetDiscreteVoxelShape local8_16_mf474e794917e86fc = BitSetDiscreteVoxelShape.join(
         arg0_mf474e794917e86fc.shape,
         arg1_mf474e794917e86fc.shape,
         local5_13_mf474e794917e86fc,
         local6_14_mf474e794917e86fc,
         local7_15_mf474e794917e86fc,
         arg2_mf474e794917e86fc
      );
      return local5_13_mf474e794917e86fc instanceof DiscreteCubeMerger
            && local6_14_mf474e794917e86fc instanceof DiscreteCubeMerger
            && local7_15_mf474e794917e86fc instanceof DiscreteCubeMerger
         ? new CubeVoxelShape(local8_16_mf474e794917e86fc)
         : new ArrayVoxelShape(
            local8_16_mf474e794917e86fc, local5_13_mf474e794917e86fc.getList(), local6_14_mf474e794917e86fc.getList(), local7_15_mf474e794917e86fc.getList()
         );
   }

   public static VoxelShape join(VoxelShape arg0_m15cd9f6cd56e576e, VoxelShape arg1_m15cd9f6cd56e576e, BooleanOp arg2_m15cd9f6cd56e576e) {
      return joinUnoptimized(arg0_m15cd9f6cd56e576e, arg1_m15cd9f6cd56e576e, arg2_m15cd9f6cd56e576e).optimize();
   }

   private static boolean joinIsNotEmpty(
      IndexMerger arg0_m13d264e3550ded84,
      IndexMerger arg1_m13d264e3550ded84,
      IndexMerger arg2_m13d264e3550ded84,
      DiscreteVoxelShape arg3_m13d264e3550ded84,
      DiscreteVoxelShape arg4_m13d264e3550ded84,
      BooleanOp arg5_m13d264e3550ded84
   ) {
      return !arg0_m13d264e3550ded84.forMergedIndexes(
         (arg5_m7a67f87c9fc3dfcc, arg6_m7a67f87c9fc3dfcc, arg7_m7a67f87c9fc3dfcc) -> arg1_m13d264e3550ded84.forMergedIndexes(
            (arg6_mf146469e637c9cd5, arg7_mf146469e637c9cd5, arg8_mf146469e637c9cd5) -> arg2_m13d264e3550ded84.forMergedIndexes(
               (arg7_m8d7aa0b22718d796, arg8_m8d7aa0b22718d796, arg9_m8d7aa0b22718d796) -> !arg5_m13d264e3550ded84.apply(
                  arg3_m13d264e3550ded84.isFullWide(arg5_m7a67f87c9fc3dfcc, arg6_mf146469e637c9cd5, arg7_m8d7aa0b22718d796),
                  arg4_m13d264e3550ded84.isFullWide(arg6_m7a67f87c9fc3dfcc, arg7_mf146469e637c9cd5, arg8_m8d7aa0b22718d796)
               )
            )
         )
      );
   }

   public static double collide(
      Direction.Axis arg0_m74e0ef8959b1b0c4, AABB arg1_m74e0ef8959b1b0c4, Iterable<VoxelShape> arg2_m74e0ef8959b1b0c4, double arg3_m74e0ef8959b1b0c4
   ) {
      for (VoxelShape local6_2_m74e0ef8959b1b0c4 : arg2_m74e0ef8959b1b0c4) {
         if (Math.abs(arg3_m74e0ef8959b1b0c4) < 1.0E-7) {
            return 0.0;
         }

         arg3_m74e0ef8959b1b0c4 = local6_2_m74e0ef8959b1b0c4.collide(arg0_m74e0ef8959b1b0c4, arg1_m74e0ef8959b1b0c4, arg3_m74e0ef8959b1b0c4);
      }

      return arg3_m74e0ef8959b1b0c4;
   }

   public static boolean blockOccudes(VoxelShape arg0_m8e4b346b480b1b14, VoxelShape arg1_m8e4b346b480b1b14, Direction arg2_m8e4b346b480b1b14) {
      if (arg0_m8e4b346b480b1b14 == block() && arg1_m8e4b346b480b1b14 == block()) {
         return true;
      }

      if (arg1_m8e4b346b480b1b14.isEmpty()) {
         return false;
      }

      Direction.Axis local3_3_m8e4b346b480b1b14 = arg2_m8e4b346b480b1b14.getAxis();
      Direction.AxisDirection local4_4_m8e4b346b480b1b14 = arg2_m8e4b346b480b1b14.getAxisDirection();
      VoxelShape local5_7_m8e4b346b480b1b14 = local4_4_m8e4b346b480b1b14 == Direction.AxisDirection.POSITIVE ? arg0_m8e4b346b480b1b14 : arg1_m8e4b346b480b1b14;
      VoxelShape local6_10_m8e4b346b480b1b14 = local4_4_m8e4b346b480b1b14 == Direction.AxisDirection.POSITIVE ? arg1_m8e4b346b480b1b14 : arg0_m8e4b346b480b1b14;
      BooleanOp local7_13_m8e4b346b480b1b14 = local4_4_m8e4b346b480b1b14 == Direction.AxisDirection.POSITIVE ? BooleanOp.ONLY_FIRST : BooleanOp.ONLY_SECOND;
      return DoubleMath.fuzzyEquals(local5_7_m8e4b346b480b1b14.max(local3_3_m8e4b346b480b1b14), 1.0, 1.0E-7)
         && DoubleMath.fuzzyEquals(local6_10_m8e4b346b480b1b14.min(local3_3_m8e4b346b480b1b14), 0.0, 1.0E-7)
         && !joinIsNotEmpty(
            new SliceShape(local5_7_m8e4b346b480b1b14, local3_3_m8e4b346b480b1b14, local5_7_m8e4b346b480b1b14.shape.getSize(local3_3_m8e4b346b480b1b14) - 1),
            new SliceShape(local6_10_m8e4b346b480b1b14, local3_3_m8e4b346b480b1b14, 0),
            local7_13_m8e4b346b480b1b14
         );
   }

   public static VoxelShape create(AABB arg0_m37ce0350abe5c70a) {
      return create(
         arg0_m37ce0350abe5c70a.minX,
         arg0_m37ce0350abe5c70a.minY,
         arg0_m37ce0350abe5c70a.minZ,
         arg0_m37ce0350abe5c70a.maxX,
         arg0_m37ce0350abe5c70a.maxY,
         arg0_m37ce0350abe5c70a.maxZ
      );
   }

   public static VoxelShape create(
      double arg0_m5668687cedde66e8,
      double arg1_m5668687cedde66e8,
      double arg2_m5668687cedde66e8,
      double arg3_m5668687cedde66e8,
      double arg4_m5668687cedde66e8,
      double arg5_m5668687cedde66e8
   ) {
      if (!(arg3_m5668687cedde66e8 - arg0_m5668687cedde66e8 < 1.0E-7)
         && !(arg4_m5668687cedde66e8 - arg1_m5668687cedde66e8 < 1.0E-7)
         && !(arg5_m5668687cedde66e8 - arg2_m5668687cedde66e8 < 1.0E-7)) {
         int local12_1_m5668687cedde66e8 = findBits(arg0_m5668687cedde66e8, arg3_m5668687cedde66e8);
         int local13_2_m5668687cedde66e8 = findBits(arg1_m5668687cedde66e8, arg4_m5668687cedde66e8);
         int local14_3_m5668687cedde66e8 = findBits(arg2_m5668687cedde66e8, arg5_m5668687cedde66e8);
         if (local12_1_m5668687cedde66e8 < 0 || local13_2_m5668687cedde66e8 < 0 || local14_3_m5668687cedde66e8 < 0) {
            return new ArrayVoxelShape(
               BLOCK.shape,
               DoubleArrayList.wrap(new double[]{arg0_m5668687cedde66e8, arg3_m5668687cedde66e8}),
               DoubleArrayList.wrap(new double[]{arg1_m5668687cedde66e8, arg4_m5668687cedde66e8}),
               DoubleArrayList.wrap(new double[]{arg2_m5668687cedde66e8, arg5_m5668687cedde66e8})
            );
         }

         if (local12_1_m5668687cedde66e8 == 0 && local13_2_m5668687cedde66e8 == 0 && local14_3_m5668687cedde66e8 == 0) {
            return block();
         }

         int local15_7_m5668687cedde66e8 = 1 << local12_1_m5668687cedde66e8;
         int local16_8_m5668687cedde66e8 = 1 << local13_2_m5668687cedde66e8;
         int local17_9_m5668687cedde66e8 = 1 << local14_3_m5668687cedde66e8;
         BitSetDiscreteVoxelShape local18_10_m5668687cedde66e8 = BitSetDiscreteVoxelShape.withFilledBounds(
            local15_7_m5668687cedde66e8,
            local16_8_m5668687cedde66e8,
            local17_9_m5668687cedde66e8,
            (int)Math.round(arg0_m5668687cedde66e8 * local15_7_m5668687cedde66e8),
            (int)Math.round(arg1_m5668687cedde66e8 * local16_8_m5668687cedde66e8),
            (int)Math.round(arg2_m5668687cedde66e8 * local17_9_m5668687cedde66e8),
            (int)Math.round(arg3_m5668687cedde66e8 * local15_7_m5668687cedde66e8),
            (int)Math.round(arg4_m5668687cedde66e8 * local16_8_m5668687cedde66e8),
            (int)Math.round(arg5_m5668687cedde66e8 * local17_9_m5668687cedde66e8)
         );
         return new CubeVoxelShape(local18_10_m5668687cedde66e8);
      } else {
         return empty();
      }
   }

   public static VoxelShape empty() {
      return EMPTY;
   }

   @VisibleForTesting
   protected static IndexMerger createIndexMerger(
      int arg0_m06ae4c9a9a9680a5,
      DoubleList arg1_m06ae4c9a9a9680a5,
      DoubleList arg2_m06ae4c9a9a9680a5,
      boolean arg3_m06ae4c9a9a9680a5,
      boolean arg4_m06ae4c9a9a9680a5
   ) {
      int local5_1_m06ae4c9a9a9680a5 = arg1_m06ae4c9a9a9680a5.size() - 1;
      int local6_2_m06ae4c9a9a9680a5 = arg2_m06ae4c9a9a9680a5.size() - 1;
      if (arg1_m06ae4c9a9a9680a5 instanceof CubePointRange && arg2_m06ae4c9a9a9680a5 instanceof CubePointRange) {
         long local7_3_m06ae4c9a9a9680a5 = lcm(local5_1_m06ae4c9a9a9680a5, local6_2_m06ae4c9a9a9680a5);
         if (arg0_m06ae4c9a9a9680a5 * local7_3_m06ae4c9a9a9680a5 <= 256L) {
            return new DiscreteCubeMerger(local5_1_m06ae4c9a9a9680a5, local6_2_m06ae4c9a9a9680a5);
         }
      }

      if (arg1_m06ae4c9a9a9680a5.getDouble(local5_1_m06ae4c9a9a9680a5) < arg2_m06ae4c9a9a9680a5.getDouble(0) - 1.0E-7) {
         return new NonOverlappingMerger(arg1_m06ae4c9a9a9680a5, arg2_m06ae4c9a9a9680a5, false);
      } else if (arg2_m06ae4c9a9a9680a5.getDouble(local6_2_m06ae4c9a9a9680a5) < arg1_m06ae4c9a9a9680a5.getDouble(0) - 1.0E-7) {
         return new NonOverlappingMerger(arg2_m06ae4c9a9a9680a5, arg1_m06ae4c9a9a9680a5, true);
      } else {
         return local5_1_m06ae4c9a9a9680a5 == local6_2_m06ae4c9a9a9680a5 && Objects.equals(arg1_m06ae4c9a9a9680a5, arg2_m06ae4c9a9a9680a5)
            ? new IdenticalMerger(arg1_m06ae4c9a9a9680a5)
            : new IndirectMerger(arg1_m06ae4c9a9a9680a5, arg2_m06ae4c9a9a9680a5, arg3_m06ae4c9a9a9680a5, arg4_m06ae4c9a9a9680a5);
      }
   }

   public static VoxelShape or(VoxelShape arg0_m209451633e99d257, VoxelShape arg1_m209451633e99d257) {
      return join(arg0_m209451633e99d257, arg1_m209451633e99d257, BooleanOp.OR);
   }

   protected static long lcm(int arg0_m1c54049a3b6dc69d, int arg1_m1c54049a3b6dc69d) {
      return (long)arg0_m1c54049a3b6dc69d * (arg1_m1c54049a3b6dc69d / IntMath.gcd(arg0_m1c54049a3b6dc69d, arg1_m1c54049a3b6dc69d));
   }

   public static VoxelShape or(VoxelShape arg0_m3f6ffee52b9a16d1, VoxelShape... arg1_m3f6ffee52b9a16d1) {
      return Arrays.stream(arg1_m3f6ffee52b9a16d1).reduce(arg0_m3f6ffee52b9a16d1, Shapes::or);
   }

   public static VoxelShape block() {
      return BLOCK;
   }

   public interface DoubleLineConsumer {
      void consume(double var1, double var3, double var5, double var7, double var9, double var11);
   }
}
