package net.minecraft.world.phys.shapes;

import com.google.common.math.IntMath;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public final class DiscreteCubeMerger implements IndexMerger {
   private final CubePointRange result;
   private final int firstDiv;
   private final int secondDiv;

   @Override
   public boolean forMergedIndexes(IndexMerger.IndexConsumer arg0_mc4fca714834adfff) {
      int local2_1_mc4fca714834adfff = this.result.size() - 1;

      for (int local3_2_mc4fca714834adfff = 0; local3_2_mc4fca714834adfff < local2_1_mc4fca714834adfff; local3_2_mc4fca714834adfff++) {
         if (!arg0_mc4fca714834adfff.merge(local3_2_mc4fca714834adfff / this.secondDiv, local3_2_mc4fca714834adfff / this.firstDiv, local3_2_mc4fca714834adfff)
            )
          {
            return false;
         }
      }

      return true;
   }

   DiscreteCubeMerger(int arg0_mb8cc1d0a9a33b359, int arg1_mb8cc1d0a9a33b359) {
      this.result = new CubePointRange((int)Shapes.lcm(arg0_mb8cc1d0a9a33b359, arg1_mb8cc1d0a9a33b359));
      int local3_1_mb8cc1d0a9a33b359 = IntMath.gcd(arg0_mb8cc1d0a9a33b359, arg1_mb8cc1d0a9a33b359);
      this.firstDiv = arg0_mb8cc1d0a9a33b359 / local3_1_mb8cc1d0a9a33b359;
      this.secondDiv = arg1_mb8cc1d0a9a33b359 / local3_1_mb8cc1d0a9a33b359;
   }

   @Override
   public int size() {
      return this.result.size();
   }

   @Override
   public DoubleList getList() {
      return this.result;
   }
}
