package net.minecraft;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntStack;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockUtil {
   public static Optional<BlockPos> getTopConnectedBlock(
      BlockGetter arg0_m25bbfe1734471bc2,
      BlockPos arg1_m25bbfe1734471bc2,
      Block arg2_m25bbfe1734471bc2,
      Direction arg3_m25bbfe1734471bc2,
      Block arg4_m25bbfe1734471bc2
   ) {
      BlockPos.MutableBlockPos local5_1_m25bbfe1734471bc2 = arg1_m25bbfe1734471bc2.mutable();

      BlockState local6_2_m25bbfe1734471bc2;
      do {
         local5_1_m25bbfe1734471bc2.move(arg3_m25bbfe1734471bc2);
         local6_2_m25bbfe1734471bc2 = arg0_m25bbfe1734471bc2.getBlockState(local5_1_m25bbfe1734471bc2);
      } while (local6_2_m25bbfe1734471bc2.is(arg2_m25bbfe1734471bc2));

      return local6_2_m25bbfe1734471bc2.is(arg4_m25bbfe1734471bc2) ? Optional.of(local5_1_m25bbfe1734471bc2) : Optional.empty();
   }

   @VisibleForTesting
   static Pair<BlockUtil.IntBounds, Integer> getMaxRectangleLocation(int[] arg0_m79cd5bfd3d76b942) {
      int local1_1_m79cd5bfd3d76b942 = 0;
      int local2_2_m79cd5bfd3d76b942 = 0;
      int local3_3_m79cd5bfd3d76b942 = 0;
      IntStack local4_4_m79cd5bfd3d76b942 = new IntArrayList();
      local4_4_m79cd5bfd3d76b942.push(0);

      for (int local5_5_m79cd5bfd3d76b942 = 1; local5_5_m79cd5bfd3d76b942 <= arg0_m79cd5bfd3d76b942.length; local5_5_m79cd5bfd3d76b942++) {
         int local6_8_m79cd5bfd3d76b942 = local5_5_m79cd5bfd3d76b942 == arg0_m79cd5bfd3d76b942.length ? 0 : arg0_m79cd5bfd3d76b942[local5_5_m79cd5bfd3d76b942];

         while (!local4_4_m79cd5bfd3d76b942.isEmpty()) {
            int local7_9_m79cd5bfd3d76b942 = arg0_m79cd5bfd3d76b942[local4_4_m79cd5bfd3d76b942.topInt()];
            if (local6_8_m79cd5bfd3d76b942 >= local7_9_m79cd5bfd3d76b942) {
               local4_4_m79cd5bfd3d76b942.push(local5_5_m79cd5bfd3d76b942);
               break;
            }

            local4_4_m79cd5bfd3d76b942.popInt();
            int local8_13_m79cd5bfd3d76b942 = local4_4_m79cd5bfd3d76b942.isEmpty() ? 0 : local4_4_m79cd5bfd3d76b942.topInt() + 1;
            if (local7_9_m79cd5bfd3d76b942 * (local5_5_m79cd5bfd3d76b942 - local8_13_m79cd5bfd3d76b942)
               > local3_3_m79cd5bfd3d76b942 * (local2_2_m79cd5bfd3d76b942 - local1_1_m79cd5bfd3d76b942)) {
               local2_2_m79cd5bfd3d76b942 = local5_5_m79cd5bfd3d76b942;
               local1_1_m79cd5bfd3d76b942 = local8_13_m79cd5bfd3d76b942;
               local3_3_m79cd5bfd3d76b942 = local7_9_m79cd5bfd3d76b942;
            }
         }

         if (local4_4_m79cd5bfd3d76b942.isEmpty()) {
            local4_4_m79cd5bfd3d76b942.push(local5_5_m79cd5bfd3d76b942);
         }
      }

      return new Pair<>(new BlockUtil.IntBounds(local1_1_m79cd5bfd3d76b942, local2_2_m79cd5bfd3d76b942 - 1), local3_3_m79cd5bfd3d76b942);
   }

   public static BlockUtil.FoundRectangle getLargestRectangleAround(
      BlockPos arg0_mc2f57f4391cffd26,
      Direction.Axis arg1_mc2f57f4391cffd26,
      int arg2_mc2f57f4391cffd26,
      Direction.Axis arg3_mc2f57f4391cffd26,
      int arg4_mc2f57f4391cffd26,
      Predicate<BlockPos> arg5_mc2f57f4391cffd26
   ) {
      BlockPos.MutableBlockPos local6_1_mc2f57f4391cffd26 = arg0_mc2f57f4391cffd26.mutable();
      Direction local7_2_mc2f57f4391cffd26 = Direction.get(Direction.AxisDirection.NEGATIVE, arg1_mc2f57f4391cffd26);
      Direction local8_3_mc2f57f4391cffd26 = local7_2_mc2f57f4391cffd26.getOpposite();
      Direction local9_4_mc2f57f4391cffd26 = Direction.get(Direction.AxisDirection.NEGATIVE, arg3_mc2f57f4391cffd26);
      Direction local10_5_mc2f57f4391cffd26 = local9_4_mc2f57f4391cffd26.getOpposite();
      int local11_6_mc2f57f4391cffd26 = getLimit(
         arg5_mc2f57f4391cffd26, local6_1_mc2f57f4391cffd26.set(arg0_mc2f57f4391cffd26), local7_2_mc2f57f4391cffd26, arg2_mc2f57f4391cffd26
      );
      int local12_7_mc2f57f4391cffd26 = getLimit(
         arg5_mc2f57f4391cffd26, local6_1_mc2f57f4391cffd26.set(arg0_mc2f57f4391cffd26), local8_3_mc2f57f4391cffd26, arg2_mc2f57f4391cffd26
      );
      int local13_8_mc2f57f4391cffd26 = local11_6_mc2f57f4391cffd26;
      BlockUtil.IntBounds[] local14_9_mc2f57f4391cffd26 = new BlockUtil.IntBounds[local11_6_mc2f57f4391cffd26 + 1 + local12_7_mc2f57f4391cffd26];
      local14_9_mc2f57f4391cffd26[local11_6_mc2f57f4391cffd26] = new BlockUtil.IntBounds(
         getLimit(arg5_mc2f57f4391cffd26, local6_1_mc2f57f4391cffd26.set(arg0_mc2f57f4391cffd26), local9_4_mc2f57f4391cffd26, arg4_mc2f57f4391cffd26),
         getLimit(arg5_mc2f57f4391cffd26, local6_1_mc2f57f4391cffd26.set(arg0_mc2f57f4391cffd26), local10_5_mc2f57f4391cffd26, arg4_mc2f57f4391cffd26)
      );
      int local15_10_mc2f57f4391cffd26 = local14_9_mc2f57f4391cffd26[local11_6_mc2f57f4391cffd26].min;

      for (int local16_11_mc2f57f4391cffd26 = 1; local16_11_mc2f57f4391cffd26 <= local11_6_mc2f57f4391cffd26; local16_11_mc2f57f4391cffd26++) {
         BlockUtil.IntBounds local17_12_mc2f57f4391cffd26 = local14_9_mc2f57f4391cffd26[local13_8_mc2f57f4391cffd26 - (local16_11_mc2f57f4391cffd26 - 1)];
         local14_9_mc2f57f4391cffd26[local13_8_mc2f57f4391cffd26 - local16_11_mc2f57f4391cffd26] = new BlockUtil.IntBounds(
            getLimit(
               arg5_mc2f57f4391cffd26,
               local6_1_mc2f57f4391cffd26.set(arg0_mc2f57f4391cffd26).move(local7_2_mc2f57f4391cffd26, local16_11_mc2f57f4391cffd26),
               local9_4_mc2f57f4391cffd26,
               local17_12_mc2f57f4391cffd26.min
            ),
            getLimit(
               arg5_mc2f57f4391cffd26,
               local6_1_mc2f57f4391cffd26.set(arg0_mc2f57f4391cffd26).move(local7_2_mc2f57f4391cffd26, local16_11_mc2f57f4391cffd26),
               local10_5_mc2f57f4391cffd26,
               local17_12_mc2f57f4391cffd26.max
            )
         );
      }

      for (int local16_15_mc2f57f4391cffd26 = 1; local16_15_mc2f57f4391cffd26 <= local12_7_mc2f57f4391cffd26; local16_15_mc2f57f4391cffd26++) {
         BlockUtil.IntBounds local17_16_mc2f57f4391cffd26 = local14_9_mc2f57f4391cffd26[local13_8_mc2f57f4391cffd26 + local16_15_mc2f57f4391cffd26 - 1];
         local14_9_mc2f57f4391cffd26[local13_8_mc2f57f4391cffd26 + local16_15_mc2f57f4391cffd26] = new BlockUtil.IntBounds(
            getLimit(
               arg5_mc2f57f4391cffd26,
               local6_1_mc2f57f4391cffd26.set(arg0_mc2f57f4391cffd26).move(local8_3_mc2f57f4391cffd26, local16_15_mc2f57f4391cffd26),
               local9_4_mc2f57f4391cffd26,
               local17_16_mc2f57f4391cffd26.min
            ),
            getLimit(
               arg5_mc2f57f4391cffd26,
               local6_1_mc2f57f4391cffd26.set(arg0_mc2f57f4391cffd26).move(local8_3_mc2f57f4391cffd26, local16_15_mc2f57f4391cffd26),
               local10_5_mc2f57f4391cffd26,
               local17_16_mc2f57f4391cffd26.max
            )
         );
      }

      int local16_19_mc2f57f4391cffd26 = 0;
      int local17_20_mc2f57f4391cffd26 = 0;
      int local18_21_mc2f57f4391cffd26 = 0;
      int local19_22_mc2f57f4391cffd26 = 0;
      int[] local20_23_mc2f57f4391cffd26 = new int[local14_9_mc2f57f4391cffd26.length];

      for (int local21_24_mc2f57f4391cffd26 = local15_10_mc2f57f4391cffd26; local21_24_mc2f57f4391cffd26 >= 0; local21_24_mc2f57f4391cffd26--) {
         for (int local22_25_mc2f57f4391cffd26 = 0; local22_25_mc2f57f4391cffd26 < local14_9_mc2f57f4391cffd26.length; local22_25_mc2f57f4391cffd26++) {
            BlockUtil.IntBounds local23_26_mc2f57f4391cffd26 = local14_9_mc2f57f4391cffd26[local22_25_mc2f57f4391cffd26];
            int local24_27_mc2f57f4391cffd26 = local15_10_mc2f57f4391cffd26 - local23_26_mc2f57f4391cffd26.min;
            int local25_28_mc2f57f4391cffd26 = local15_10_mc2f57f4391cffd26 + local23_26_mc2f57f4391cffd26.max;
            local20_23_mc2f57f4391cffd26[local22_25_mc2f57f4391cffd26] = local21_24_mc2f57f4391cffd26 >= local24_27_mc2f57f4391cffd26
                  && local21_24_mc2f57f4391cffd26 <= local25_28_mc2f57f4391cffd26
               ? local25_28_mc2f57f4391cffd26 + 1 - local21_24_mc2f57f4391cffd26
               : 0;
         }

         Pair<BlockUtil.IntBounds, Integer> local22_33_mc2f57f4391cffd26 = getMaxRectangleLocation(local20_23_mc2f57f4391cffd26);
         BlockUtil.IntBounds local23_34_mc2f57f4391cffd26 = local22_33_mc2f57f4391cffd26.getFirst();
         int local24_35_mc2f57f4391cffd26 = 1 + local23_34_mc2f57f4391cffd26.max - local23_34_mc2f57f4391cffd26.min;
         int local25_36_mc2f57f4391cffd26 = local22_33_mc2f57f4391cffd26.getSecond();
         if (local24_35_mc2f57f4391cffd26 * local25_36_mc2f57f4391cffd26 > local18_21_mc2f57f4391cffd26 * local19_22_mc2f57f4391cffd26) {
            local16_19_mc2f57f4391cffd26 = local23_34_mc2f57f4391cffd26.min;
            local17_20_mc2f57f4391cffd26 = local21_24_mc2f57f4391cffd26;
            local18_21_mc2f57f4391cffd26 = local24_35_mc2f57f4391cffd26;
            local19_22_mc2f57f4391cffd26 = local25_36_mc2f57f4391cffd26;
         }
      }

      return new BlockUtil.FoundRectangle(
         arg0_mc2f57f4391cffd26.relative(arg1_mc2f57f4391cffd26, local16_19_mc2f57f4391cffd26 - local13_8_mc2f57f4391cffd26)
            .relative(arg3_mc2f57f4391cffd26, local17_20_mc2f57f4391cffd26 - local15_10_mc2f57f4391cffd26),
         local18_21_mc2f57f4391cffd26,
         local19_22_mc2f57f4391cffd26
      );
   }

   private static int getLimit(
      Predicate<BlockPos> arg0_m542d1a4246e3eab1, BlockPos.MutableBlockPos arg1_m542d1a4246e3eab1, Direction arg2_m542d1a4246e3eab1, int arg3_m542d1a4246e3eab1
   ) {
      int local4_1_m542d1a4246e3eab1 = 0;

      while (local4_1_m542d1a4246e3eab1 < arg3_m542d1a4246e3eab1 && arg0_m542d1a4246e3eab1.test(arg1_m542d1a4246e3eab1.move(arg2_m542d1a4246e3eab1))) {
         local4_1_m542d1a4246e3eab1++;
      }

      return local4_1_m542d1a4246e3eab1;
   }

   public static class FoundRectangle {
      public final BlockPos minCorner;
      public final int axis1Size;
      public final int axis2Size;

      public FoundRectangle(BlockPos arg0_mc2a2d34eabe0e6e2, int arg1_mc2a2d34eabe0e6e2, int arg2_mc2a2d34eabe0e6e2) {
         this.minCorner = arg0_mc2a2d34eabe0e6e2;
         this.axis1Size = arg1_mc2a2d34eabe0e6e2;
         this.axis2Size = arg2_mc2a2d34eabe0e6e2;
      }
   }

   public static class IntBounds {
      public final int min;
      public final int max;

      @Override
      public String toString() {
         return "IntBounds{min=" + this.min + ", max=" + this.max + "}";
      }

      public IntBounds(int arg0_m2010650654d94509, int arg1_m2010650654d94509) {
         this.min = arg0_m2010650654d94509;
         this.max = arg1_m2010650654d94509;
      }
   }
}
