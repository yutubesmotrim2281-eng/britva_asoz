package baritone.pathing.calc.openset;

import baritone.pathing.calc.PathNode;
import java.util.Arrays;

public final class BinaryHeapOpenSet implements IOpenSet {
   private static final int INITIAL_CAPACITY = 1024;
   private PathNode[] array;
   private int size = 0;

   public int size() {
      return this.size;
   }

   @Override
   public final void update(PathNode arg0_m561da32d4b00d5af) {
      int local2_1_m561da32d4b00d5af = arg0_m561da32d4b00d5af.heapPosition;
      int local3_2_m561da32d4b00d5af = local2_1_m561da32d4b00d5af >>> 1;
      double local4_3_m561da32d4b00d5af = arg0_m561da32d4b00d5af.combinedCost;

      for (PathNode local6_4_m561da32d4b00d5af = this.array[local3_2_m561da32d4b00d5af];
         local2_1_m561da32d4b00d5af > 1 && local6_4_m561da32d4b00d5af.combinedCost > local4_3_m561da32d4b00d5af;
         local6_4_m561da32d4b00d5af = this.array[local3_2_m561da32d4b00d5af]
      ) {
         this.array[local2_1_m561da32d4b00d5af] = local6_4_m561da32d4b00d5af;
         this.array[local3_2_m561da32d4b00d5af] = arg0_m561da32d4b00d5af;
         arg0_m561da32d4b00d5af.heapPosition = local3_2_m561da32d4b00d5af;
         local6_4_m561da32d4b00d5af.heapPosition = local2_1_m561da32d4b00d5af;
         local2_1_m561da32d4b00d5af = local3_2_m561da32d4b00d5af;
         local3_2_m561da32d4b00d5af = local2_1_m561da32d4b00d5af >>> 1;
      }
   }

   @Override
   public final PathNode removeLowest() {
      if (this.size == 0) {
         throw new IllegalStateException("Cannot remove from empty heap");
      }

      PathNode local1_2_m7d1281ee3893beed = this.array[1];
      PathNode local2_3_m7d1281ee3893beed = this.array[this.size];
      this.array[1] = local2_3_m7d1281ee3893beed;
      local2_3_m7d1281ee3893beed.heapPosition = 1;
      this.array[this.size] = null;
      this.size--;
      local1_2_m7d1281ee3893beed.heapPosition = -1;
      if (this.size < 2) {
         return local1_2_m7d1281ee3893beed;
      }

      int local3_5_m7d1281ee3893beed = 1;
      int local4_6_m7d1281ee3893beed = 2;
      double local5_7_m7d1281ee3893beed = local2_3_m7d1281ee3893beed.combinedCost;

      do {
         PathNode local7_8_m7d1281ee3893beed = this.array[local4_6_m7d1281ee3893beed];
         double local8_9_m7d1281ee3893beed = local7_8_m7d1281ee3893beed.combinedCost;
         if (local4_6_m7d1281ee3893beed < this.size) {
            PathNode local10_10_m7d1281ee3893beed = this.array[local4_6_m7d1281ee3893beed + 1];
            double local11_11_m7d1281ee3893beed = local10_10_m7d1281ee3893beed.combinedCost;
            if (local8_9_m7d1281ee3893beed > local11_11_m7d1281ee3893beed) {
               local4_6_m7d1281ee3893beed++;
               local8_9_m7d1281ee3893beed = local11_11_m7d1281ee3893beed;
               local7_8_m7d1281ee3893beed = local10_10_m7d1281ee3893beed;
            }
         }

         if (local5_7_m7d1281ee3893beed <= local8_9_m7d1281ee3893beed) {
            break;
         }

         this.array[local3_5_m7d1281ee3893beed] = local7_8_m7d1281ee3893beed;
         this.array[local4_6_m7d1281ee3893beed] = local2_3_m7d1281ee3893beed;
         local2_3_m7d1281ee3893beed.heapPosition = local4_6_m7d1281ee3893beed;
         local7_8_m7d1281ee3893beed.heapPosition = local3_5_m7d1281ee3893beed;
         local3_5_m7d1281ee3893beed = local4_6_m7d1281ee3893beed;
      } while ((local4_6_m7d1281ee3893beed <<= 1) <= this.size);

      return local1_2_m7d1281ee3893beed;
   }

   @Override
   public final boolean isEmpty() {
      return this.size == 0;
   }

   public BinaryHeapOpenSet(int arg0_md349879acfe4fa12) {
      this.array = new PathNode[arg0_md349879acfe4fa12];
   }

   public BinaryHeapOpenSet() {
      this(1024);
   }

   @Override
   public final void insert(PathNode arg0_m9ffe1b27b81ce41e) {
      if (this.size >= this.array.length - 1) {
         this.array = Arrays.copyOf(this.array, this.array.length << 1);
      }

      this.size++;
      arg0_m9ffe1b27b81ce41e.heapPosition = this.size;
      this.array[this.size] = arg0_m9ffe1b27b81ce41e;
      this.update(arg0_m9ffe1b27b81ce41e);
   }
}
