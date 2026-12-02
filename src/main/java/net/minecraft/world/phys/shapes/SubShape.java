package net.minecraft.world.phys.shapes;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public final class SubShape extends DiscreteVoxelShape {
   private final DiscreteVoxelShape parent;
   private final int startX;
   private final int startY;
   private final int startZ;
   private final int endX;
   private final int endY;
   private final int endZ;

   private int clampToShape(Direction.Axis arg0_m1cce0040c6aaf5fb, int arg1_m1cce0040c6aaf5fb) {
      int local3_1_m1cce0040c6aaf5fb = arg0_m1cce0040c6aaf5fb.choose(this.startX, this.startY, this.startZ);
      int local4_2_m1cce0040c6aaf5fb = arg0_m1cce0040c6aaf5fb.choose(this.endX, this.endY, this.endZ);
      return Mth.clamp(arg1_m1cce0040c6aaf5fb, local3_1_m1cce0040c6aaf5fb, local4_2_m1cce0040c6aaf5fb) - local3_1_m1cce0040c6aaf5fb;
   }

   @Override
   public int firstFull(Direction.Axis arg0_m9c084fcab663ed6d) {
      return this.clampToShape(arg0_m9c084fcab663ed6d, this.parent.firstFull(arg0_m9c084fcab663ed6d));
   }

   @Override
   public int lastFull(Direction.Axis arg0_md9b42428370d4716) {
      return this.clampToShape(arg0_md9b42428370d4716, this.parent.lastFull(arg0_md9b42428370d4716));
   }

   @Override
   public void fill(int arg0_m241972d86b329009, int arg1_m241972d86b329009, int arg2_m241972d86b329009) {
      this.parent.fill(this.startX + arg0_m241972d86b329009, this.startY + arg1_m241972d86b329009, this.startZ + arg2_m241972d86b329009);
   }

   @Override
   public boolean isFull(int arg0_m204cdc0e9b57992e, int arg1_m204cdc0e9b57992e, int arg2_m204cdc0e9b57992e) {
      return this.parent.isFull(this.startX + arg0_m204cdc0e9b57992e, this.startY + arg1_m204cdc0e9b57992e, this.startZ + arg2_m204cdc0e9b57992e);
   }

   protected SubShape(
      DiscreteVoxelShape arg0_m7d61051854ae632b,
      int arg1_m7d61051854ae632b,
      int arg2_m7d61051854ae632b,
      int arg3_m7d61051854ae632b,
      int arg4_m7d61051854ae632b,
      int arg5_m7d61051854ae632b,
      int arg6_m7d61051854ae632b
   ) {
      super(arg4_m7d61051854ae632b - arg1_m7d61051854ae632b, arg5_m7d61051854ae632b - arg2_m7d61051854ae632b, arg6_m7d61051854ae632b - arg3_m7d61051854ae632b);
      this.parent = arg0_m7d61051854ae632b;
      this.startX = arg1_m7d61051854ae632b;
      this.startY = arg2_m7d61051854ae632b;
      this.startZ = arg3_m7d61051854ae632b;
      this.endX = arg4_m7d61051854ae632b;
      this.endY = arg5_m7d61051854ae632b;
      this.endZ = arg6_m7d61051854ae632b;
   }
}
