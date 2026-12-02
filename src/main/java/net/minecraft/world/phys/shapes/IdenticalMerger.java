package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;

public class IdenticalMerger implements IndexMerger {
   private final DoubleList coords;

   @Override
   public boolean forMergedIndexes(IndexMerger.IndexConsumer arg0_m5406a1e3fe5050f6) {
      int local2_1_m5406a1e3fe5050f6 = this.coords.size() - 1;

      for (int local3_2_m5406a1e3fe5050f6 = 0; local3_2_m5406a1e3fe5050f6 < local2_1_m5406a1e3fe5050f6; local3_2_m5406a1e3fe5050f6++) {
         if (!arg0_m5406a1e3fe5050f6.merge(local3_2_m5406a1e3fe5050f6, local3_2_m5406a1e3fe5050f6, local3_2_m5406a1e3fe5050f6)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public DoubleList getList() {
      return this.coords;
   }

   @Override
   public int size() {
      return this.coords.size();
   }

   public IdenticalMerger(DoubleList arg0_m7353e66b0f61fb2c) {
      this.coords = arg0_m7353e66b0f61fb2c;
   }
}
