package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Arrays;
import net.minecraft.Util;
import net.minecraft.core.Direction;

public class ArrayVoxelShape extends VoxelShape {
   private final DoubleList xs;
   private final DoubleList ys;
   private final DoubleList zs;

   protected ArrayVoxelShape(
      DiscreteVoxelShape arg0_m97508c4464416655, double[] arg1_m97508c4464416655, double[] arg2_m97508c4464416655, double[] arg3_m97508c4464416655
   ) {
      this(
         arg0_m97508c4464416655,
         DoubleArrayList.wrap(Arrays.copyOf(arg1_m97508c4464416655, arg0_m97508c4464416655.getXSize() + 1)),
         DoubleArrayList.wrap(Arrays.copyOf(arg2_m97508c4464416655, arg0_m97508c4464416655.getYSize() + 1)),
         DoubleArrayList.wrap(Arrays.copyOf(arg3_m97508c4464416655, arg0_m97508c4464416655.getZSize() + 1))
      );
   }

   ArrayVoxelShape(
      DiscreteVoxelShape arg0_mf6ffe297156cecc8, DoubleList arg1_mf6ffe297156cecc8, DoubleList arg2_mf6ffe297156cecc8, DoubleList arg3_mf6ffe297156cecc8
   ) {
      super(arg0_mf6ffe297156cecc8);
      int local5_1_mf6ffe297156cecc8 = arg0_mf6ffe297156cecc8.getXSize() + 1;
      int local6_2_mf6ffe297156cecc8 = arg0_mf6ffe297156cecc8.getYSize() + 1;
      int local7_3_mf6ffe297156cecc8 = arg0_mf6ffe297156cecc8.getZSize() + 1;
      if (local5_1_mf6ffe297156cecc8 == arg1_mf6ffe297156cecc8.size()
         && local6_2_mf6ffe297156cecc8 == arg2_mf6ffe297156cecc8.size()
         && local7_3_mf6ffe297156cecc8 == arg3_mf6ffe297156cecc8.size()) {
         this.xs = arg1_mf6ffe297156cecc8;
         this.ys = arg2_mf6ffe297156cecc8;
         this.zs = arg3_mf6ffe297156cecc8;
      } else {
         throw (IllegalArgumentException)Util.pauseInIde(
            new IllegalArgumentException("Lengths of point arrays must be consistent with the size of the VoxelShape.")
         );
      }
   }

   @Override
   public DoubleList getCoords(Direction.Axis arg0_m511789279c417bb3) {
      switch (arg0_m511789279c417bb3) {
         case X:
            return this.xs;
         case Y:
            return this.ys;
         case Z:
            return this.zs;
         default:
            throw new IllegalArgumentException();
      }
   }
}
