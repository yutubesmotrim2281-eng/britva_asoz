package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;

public class CubePointRange extends AbstractDoubleList {
   private final int parts;

   @Override
   public int size() {
      return this.parts + 1;
   }

   public CubePointRange(int arg0_m16948663a20b0d31) {
      if (arg0_m16948663a20b0d31 <= 0) {
         throw new IllegalArgumentException("Need at least 1 part");
      }

      this.parts = arg0_m16948663a20b0d31;
   }

   @Override
   public double getDouble(int arg0_ma516943c9c644864) {
      return (double)arg0_ma516943c9c644864 / this.parts;
   }
}
