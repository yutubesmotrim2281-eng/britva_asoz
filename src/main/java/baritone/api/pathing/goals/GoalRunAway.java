package baritone.api.pathing.goals;

import baritone.api.utils.SettingsUtil;
import it.unimi.dsi.fastutil.doubles.DoubleIterator;
import it.unimi.dsi.fastutil.doubles.DoubleOpenHashSet;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.core.BlockPos;

public class GoalRunAway implements Goal {
   private final BlockPos[] from;
   private final int distanceSq;
   private final Integer maintainY;

   @Override
   public String toString() {
      return this.maintainY != null
         ? String.format("GoalRunAwayFromMaintainY y=%s, %s", SettingsUtil.maybeCensor(this.maintainY), Arrays.asList(this.from))
         : "GoalRunAwayFrom" + Arrays.<BlockPos>asList(this.from);
   }

   public GoalRunAway(double arg0_m3c17dc6739a1be60, Integer arg1_m3c17dc6739a1be60, BlockPos... arg2_m3c17dc6739a1be60) {
      if (arg2_m3c17dc6739a1be60.length == 0) {
         throw new IllegalArgumentException("Positions to run away from must not be empty");
      }

      this.from = arg2_m3c17dc6739a1be60;
      this.distanceSq = (int)(arg0_m3c17dc6739a1be60 * arg0_m3c17dc6739a1be60);
      this.maintainY = arg1_m3c17dc6739a1be60;
   }

   @Override
   public double heuristic(int arg0_mafcae99be1bf81f3, int arg1_mafcae99be1bf81f3, int arg2_mafcae99be1bf81f3) {
      double local4_1_mafcae99be1bf81f3 = Double.MAX_VALUE;

      for (BlockPos local9_3_mafcae99be1bf81f3 : this.from) {
         double local10_4_mafcae99be1bf81f3 = GoalXZ.calculate(
            local9_3_mafcae99be1bf81f3.getX() - arg0_mafcae99be1bf81f3, local9_3_mafcae99be1bf81f3.getZ() - arg2_mafcae99be1bf81f3
         );
         if (local10_4_mafcae99be1bf81f3 < local4_1_mafcae99be1bf81f3) {
            local4_1_mafcae99be1bf81f3 = local10_4_mafcae99be1bf81f3;
         }
      }

      local4_1_mafcae99be1bf81f3 = -local4_1_mafcae99be1bf81f3;
      if (this.maintainY != null) {
         local4_1_mafcae99be1bf81f3 = local4_1_mafcae99be1bf81f3 * 0.6 + GoalYLevel.calculate(this.maintainY, arg1_mafcae99be1bf81f3) * 1.5;
      }

      return local4_1_mafcae99be1bf81f3;
   }

   @Override
   public boolean equals(Object arg0_m034a325d8db064a8) {
      if (this == arg0_m034a325d8db064a8) {
         return true;
      } else if (arg0_m034a325d8db064a8 != null && this.getClass() == arg0_m034a325d8db064a8.getClass()) {
         GoalRunAway local2_4_m034a325d8db064a8 = (GoalRunAway)arg0_m034a325d8db064a8;
         return this.distanceSq == local2_4_m034a325d8db064a8.distanceSq
            && Arrays.equals(this.from, local2_4_m034a325d8db064a8.from)
            && Objects.equals(this.maintainY, local2_4_m034a325d8db064a8.maintainY);
      } else {
         return false;
      }
   }

   @Override
   public double heuristic() {
      int local1_1_maec6a06a78283eaf = (int)Math.ceil(Math.sqrt(this.distanceSq));
      int local2_2_maec6a06a78283eaf = Integer.MAX_VALUE;
      int local3_3_maec6a06a78283eaf = Integer.MAX_VALUE;
      int local4_4_maec6a06a78283eaf = Integer.MAX_VALUE;
      int local5_5_maec6a06a78283eaf = Integer.MIN_VALUE;
      int local6_6_maec6a06a78283eaf = Integer.MIN_VALUE;
      int local7_7_maec6a06a78283eaf = Integer.MIN_VALUE;

      for (BlockPos local11_9_maec6a06a78283eaf : this.from) {
         local2_2_maec6a06a78283eaf = Math.min(local2_2_maec6a06a78283eaf, local11_9_maec6a06a78283eaf.getX() - local1_1_maec6a06a78283eaf);
         local3_3_maec6a06a78283eaf = Math.min(local3_3_maec6a06a78283eaf, local11_9_maec6a06a78283eaf.getY() - local1_1_maec6a06a78283eaf);
         local4_4_maec6a06a78283eaf = Math.min(local4_4_maec6a06a78283eaf, local11_9_maec6a06a78283eaf.getZ() - local1_1_maec6a06a78283eaf);
         local5_5_maec6a06a78283eaf = Math.max(local2_2_maec6a06a78283eaf, local11_9_maec6a06a78283eaf.getX() + local1_1_maec6a06a78283eaf);
         local6_6_maec6a06a78283eaf = Math.max(local3_3_maec6a06a78283eaf, local11_9_maec6a06a78283eaf.getY() + local1_1_maec6a06a78283eaf);
         local7_7_maec6a06a78283eaf = Math.max(local4_4_maec6a06a78283eaf, local11_9_maec6a06a78283eaf.getZ() + local1_1_maec6a06a78283eaf);
      }

      DoubleOpenHashSet local8_12_maec6a06a78283eaf = new DoubleOpenHashSet();
      double local9_13_maec6a06a78283eaf = Double.POSITIVE_INFINITY;

      for (int local11_14_maec6a06a78283eaf = local2_2_maec6a06a78283eaf;
         local11_14_maec6a06a78283eaf <= local5_5_maec6a06a78283eaf;
         local11_14_maec6a06a78283eaf++
      ) {
         for (int local12_15_maec6a06a78283eaf = local3_3_maec6a06a78283eaf;
            local12_15_maec6a06a78283eaf <= local6_6_maec6a06a78283eaf;
            local12_15_maec6a06a78283eaf++
         ) {
            for (int local13_16_maec6a06a78283eaf = local4_4_maec6a06a78283eaf;
               local13_16_maec6a06a78283eaf <= local7_7_maec6a06a78283eaf;
               local13_16_maec6a06a78283eaf++
            ) {
               double local14_17_maec6a06a78283eaf = this.heuristic(local11_14_maec6a06a78283eaf, local12_15_maec6a06a78283eaf, local13_16_maec6a06a78283eaf);
               if (local14_17_maec6a06a78283eaf < local9_13_maec6a06a78283eaf
                  && this.isInGoal(local11_14_maec6a06a78283eaf, local12_15_maec6a06a78283eaf, local13_16_maec6a06a78283eaf)) {
                  local8_12_maec6a06a78283eaf.add(local14_17_maec6a06a78283eaf);
               } else {
                  local9_13_maec6a06a78283eaf = Math.min(local9_13_maec6a06a78283eaf, local14_17_maec6a06a78283eaf);
               }
            }
         }
      }

      double local11_23_maec6a06a78283eaf = Double.NEGATIVE_INFINITY;
      DoubleIterator local13_24_maec6a06a78283eaf = local8_12_maec6a06a78283eaf.iterator();

      while (local13_24_maec6a06a78283eaf.hasNext()) {
         double local14_25_maec6a06a78283eaf = local13_24_maec6a06a78283eaf.nextDouble();
         if (local14_25_maec6a06a78283eaf < local9_13_maec6a06a78283eaf) {
            local11_23_maec6a06a78283eaf = Math.max(local11_23_maec6a06a78283eaf, local14_25_maec6a06a78283eaf);
         }
      }

      return local11_23_maec6a06a78283eaf;
   }

   @Override
   public boolean isInGoal(int arg0_md6297245a72fcd4d, int arg1_md6297245a72fcd4d, int arg2_md6297245a72fcd4d) {
      if (this.maintainY != null && this.maintainY != arg1_md6297245a72fcd4d) {
         return false;
      }

      for (BlockPos local7_3_md6297245a72fcd4d : this.from) {
         int local8_4_md6297245a72fcd4d = arg0_md6297245a72fcd4d - local7_3_md6297245a72fcd4d.getX();
         int local9_5_md6297245a72fcd4d = arg2_md6297245a72fcd4d - local7_3_md6297245a72fcd4d.getZ();
         int local10_6_md6297245a72fcd4d = local8_4_md6297245a72fcd4d * local8_4_md6297245a72fcd4d + local9_5_md6297245a72fcd4d * local9_5_md6297245a72fcd4d;
         if (local10_6_md6297245a72fcd4d < this.distanceSq) {
            return false;
         }
      }

      return true;
   }

   public GoalRunAway(double arg0_m5c13191e6075c76e, BlockPos... arg1_m5c13191e6075c76e) {
      this(arg0_m5c13191e6075c76e, null, arg1_m5c13191e6075c76e);
   }

   @Override
   public int hashCode() {
      int local1_1_m13d53d8a99b77e68 = Arrays.hashCode(this.from);
      local1_1_m13d53d8a99b77e68 = local1_1_m13d53d8a99b77e68 * 1196803141 + this.distanceSq;
      return local1_1_m13d53d8a99b77e68 * -2053788840 + this.maintainY;
   }
}
