package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class NonOverlappingMerger extends AbstractDoubleList implements IndexMerger {
   private final DoubleList lower;
   private final DoubleList upper;
   private final boolean swap;

   @Override
   public DoubleList getList() {
      return this;
   }

   protected NonOverlappingMerger(DoubleList arg0_m36b68a8facdc148f, DoubleList arg1_m36b68a8facdc148f, boolean arg2_m36b68a8facdc148f) {
      this.lower = arg0_m36b68a8facdc148f;
      this.upper = arg1_m36b68a8facdc148f;
      this.swap = arg2_m36b68a8facdc148f;
   }

   private boolean forNonSwappedIndexes(IndexMerger.IndexConsumer arg0_m52b397926acc8856) {
      int local2_1_m52b397926acc8856 = this.lower.size();

      for (int local3_2_m52b397926acc8856 = 0; local3_2_m52b397926acc8856 < local2_1_m52b397926acc8856; local3_2_m52b397926acc8856++) {
         if (!arg0_m52b397926acc8856.merge(local3_2_m52b397926acc8856, -1, local3_2_m52b397926acc8856)) {
            return false;
         }
      }

      int local3_5_m52b397926acc8856 = this.upper.size() - 1;

      for (int local4_6_m52b397926acc8856 = 0; local4_6_m52b397926acc8856 < local3_5_m52b397926acc8856; local4_6_m52b397926acc8856++) {
         if (!arg0_m52b397926acc8856.merge(local2_1_m52b397926acc8856 - 1, local4_6_m52b397926acc8856, local2_1_m52b397926acc8856 + local4_6_m52b397926acc8856)
            )
          {
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean forMergedIndexes(IndexMerger.IndexConsumer arg0_m82a69a74d0327dbc) {
      return this.swap
         ? this.forNonSwappedIndexes(
            (arg1_mc2b2b47413bd5a57, arg2_mc2b2b47413bd5a57, arg3_mc2b2b47413bd5a57) -> arg0_m82a69a74d0327dbc.merge(
               arg2_mc2b2b47413bd5a57, arg1_mc2b2b47413bd5a57, arg3_mc2b2b47413bd5a57
            )
         )
         : this.forNonSwappedIndexes(arg0_m82a69a74d0327dbc);
   }

   @Override
   public double getDouble(int arg0_m1b2be1f5bf99ba1b) {
      return arg0_m1b2be1f5bf99ba1b < this.lower.size()
         ? this.lower.getDouble(arg0_m1b2be1f5bf99ba1b)
         : this.upper.getDouble(arg0_m1b2be1f5bf99ba1b - this.lower.size());
   }

   @Override
   public int size() {
      return this.lower.size() + this.upper.size();
   }
}
