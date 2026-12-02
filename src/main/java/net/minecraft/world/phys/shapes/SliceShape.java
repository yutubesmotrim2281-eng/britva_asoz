package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.core.Direction;

public class SliceShape extends VoxelShape {
   private final VoxelShape delegate;
   private final Direction.Axis axis;
   private static final DoubleList SLICE_COORDS = new CubePointRange(1);

   public SliceShape(VoxelShape arg0_m5d80d2f597145d2d, Direction.Axis arg1_m5d80d2f597145d2d, int arg2_m5d80d2f597145d2d) {
      super(makeSlice(arg0_m5d80d2f597145d2d.shape, arg1_m5d80d2f597145d2d, arg2_m5d80d2f597145d2d));
      this.delegate = arg0_m5d80d2f597145d2d;
      this.axis = arg1_m5d80d2f597145d2d;
   }

   @Override
   public DoubleList getCoords(Direction.Axis arg0_mac727c63d26bc6be) {
      return arg0_mac727c63d26bc6be == this.axis ? SLICE_COORDS : this.delegate.getCoords(arg0_mac727c63d26bc6be);
   }

   private static DiscreteVoxelShape makeSlice(DiscreteVoxelShape arg0_m8d63f18fb5983f9e, Direction.Axis arg1_m8d63f18fb5983f9e, int arg2_m8d63f18fb5983f9e) {
      return new SubShape(
         arg0_m8d63f18fb5983f9e,
         arg1_m8d63f18fb5983f9e.choose(arg2_m8d63f18fb5983f9e, 0, 0),
         arg1_m8d63f18fb5983f9e.choose(0, arg2_m8d63f18fb5983f9e, 0),
         arg1_m8d63f18fb5983f9e.choose(0, 0, arg2_m8d63f18fb5983f9e),
         arg1_m8d63f18fb5983f9e.choose(arg2_m8d63f18fb5983f9e + 1, arg0_m8d63f18fb5983f9e.xSize, arg0_m8d63f18fb5983f9e.xSize),
         arg1_m8d63f18fb5983f9e.choose(arg0_m8d63f18fb5983f9e.ySize, arg2_m8d63f18fb5983f9e + 1, arg0_m8d63f18fb5983f9e.ySize),
         arg1_m8d63f18fb5983f9e.choose(arg0_m8d63f18fb5983f9e.zSize, arg0_m8d63f18fb5983f9e.zSize, arg2_m8d63f18fb5983f9e + 1)
      );
   }
}
