package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleLists;

public class IndirectMerger implements IndexMerger {
   private static final DoubleList EMPTY = DoubleLists.unmodifiable(DoubleArrayList.wrap(new double[]{0.0}));
   private final double[] result;
   private final int[] firstIndices;
   private final int[] secondIndices;
   private final int resultLength;

   @Override
   public boolean forMergedIndexes(IndexMerger.IndexConsumer arg0_m9badff5a32ac4301) {
      int local2_1_m9badff5a32ac4301 = this.resultLength - 1;

      for (int local3_2_m9badff5a32ac4301 = 0; local3_2_m9badff5a32ac4301 < local2_1_m9badff5a32ac4301; local3_2_m9badff5a32ac4301++) {
         if (!arg0_m9badff5a32ac4301.merge(
            this.firstIndices[local3_2_m9badff5a32ac4301], this.secondIndices[local3_2_m9badff5a32ac4301], local3_2_m9badff5a32ac4301
         )) {
            return false;
         }
      }

      return true;
   }

   public IndirectMerger(DoubleList arg0_m0fd217b676c4f267, DoubleList arg1_m0fd217b676c4f267, boolean arg2_m0fd217b676c4f267, boolean arg3_m0fd217b676c4f267) {
      double local5_1_m0fd217b676c4f267 = Double.NaN;
      int local7_2_m0fd217b676c4f267 = arg0_m0fd217b676c4f267.size();
      int local8_3_m0fd217b676c4f267 = arg1_m0fd217b676c4f267.size();
      int local9_4_m0fd217b676c4f267 = local7_2_m0fd217b676c4f267 + local8_3_m0fd217b676c4f267;
      this.result = new double[local9_4_m0fd217b676c4f267];
      this.firstIndices = new int[local9_4_m0fd217b676c4f267];
      this.secondIndices = new int[local9_4_m0fd217b676c4f267];
      boolean local10_7_m0fd217b676c4f267 = !arg2_m0fd217b676c4f267;
      boolean local11_10_m0fd217b676c4f267 = !arg3_m0fd217b676c4f267;
      int local12_11_m0fd217b676c4f267 = 0;
      int local13_12_m0fd217b676c4f267 = 0;
      int local14_13_m0fd217b676c4f267 = 0;

      while (true) {
         boolean local15_16_m0fd217b676c4f267 = local13_12_m0fd217b676c4f267 >= local7_2_m0fd217b676c4f267;
         boolean local16_19_m0fd217b676c4f267 = local14_13_m0fd217b676c4f267 >= local8_3_m0fd217b676c4f267;
         if (local15_16_m0fd217b676c4f267 && local16_19_m0fd217b676c4f267) {
            this.resultLength = Math.max(1, local12_11_m0fd217b676c4f267);
            return;
         }

         boolean local17_24_m0fd217b676c4f267 = !local15_16_m0fd217b676c4f267
            && (
               local16_19_m0fd217b676c4f267
                  || arg0_m0fd217b676c4f267.getDouble(local13_12_m0fd217b676c4f267) < arg1_m0fd217b676c4f267.getDouble(local14_13_m0fd217b676c4f267) + 1.0E-7
            );
         if (local17_24_m0fd217b676c4f267) {
            local13_12_m0fd217b676c4f267++;
            if (local10_7_m0fd217b676c4f267 && (local14_13_m0fd217b676c4f267 == 0 || local16_19_m0fd217b676c4f267)) {
               continue;
            }
         } else {
            local14_13_m0fd217b676c4f267++;
            if (local11_10_m0fd217b676c4f267 && (local13_12_m0fd217b676c4f267 == 0 || local15_16_m0fd217b676c4f267)) {
               continue;
            }
         }

         int local18_27_m0fd217b676c4f267 = local13_12_m0fd217b676c4f267 - 1;
         int local19_28_m0fd217b676c4f267 = local14_13_m0fd217b676c4f267 - 1;
         double local20_31_m0fd217b676c4f267 = local17_24_m0fd217b676c4f267
            ? arg0_m0fd217b676c4f267.getDouble(local18_27_m0fd217b676c4f267)
            : arg1_m0fd217b676c4f267.getDouble(local19_28_m0fd217b676c4f267);
         if (!(local5_1_m0fd217b676c4f267 >= local20_31_m0fd217b676c4f267 - 1.0E-7)) {
            this.firstIndices[local12_11_m0fd217b676c4f267] = local18_27_m0fd217b676c4f267;
            this.secondIndices[local12_11_m0fd217b676c4f267] = local19_28_m0fd217b676c4f267;
            this.result[local12_11_m0fd217b676c4f267] = local20_31_m0fd217b676c4f267;
            local12_11_m0fd217b676c4f267++;
            local5_1_m0fd217b676c4f267 = local20_31_m0fd217b676c4f267;
         } else {
            this.firstIndices[local12_11_m0fd217b676c4f267 - 1] = local18_27_m0fd217b676c4f267;
            this.secondIndices[local12_11_m0fd217b676c4f267 - 1] = local19_28_m0fd217b676c4f267;
         }
      }
   }

   @Override
   public DoubleList getList() {
      return this.resultLength <= 1 ? EMPTY : DoubleArrayList.wrap(this.result, this.resultLength);
   }

   @Override
   public int size() {
      return this.resultLength;
   }
}
