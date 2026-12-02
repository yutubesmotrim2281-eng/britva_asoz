package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public final class CubeVoxelShape extends VoxelShape {
   @Override
   protected int findIndex(Direction.Axis arg0_md7fd8f3965ee6b6f, double arg1_md7fd8f3965ee6b6f) {
      int local4_1_md7fd8f3965ee6b6f = this.shape.getSize(arg0_md7fd8f3965ee6b6f);
      return Mth.floor(Mth.clamp(arg1_md7fd8f3965ee6b6f * local4_1_md7fd8f3965ee6b6f, -1.0, local4_1_md7fd8f3965ee6b6f));
   }

   @Override
   public DoubleList getCoords(Direction.Axis arg0_m7bebf139cfe9fd1f) {
      return new CubePointRange(this.shape.getSize(arg0_m7bebf139cfe9fd1f));
   }

   protected CubeVoxelShape(DiscreteVoxelShape arg0_m257252e56828d61c) {
      super(arg0_m257252e56828d61c);
   }
}
