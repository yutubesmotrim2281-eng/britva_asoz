package baritone.api.pathing.goals;

import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.SettingsUtil;
import baritone.api.utils.interfaces.IGoalRenderPos;
import it.unimi.dsi.fastutil.doubles.DoubleIterator;
import it.unimi.dsi.fastutil.doubles.DoubleOpenHashSet;
import net.minecraft.core.BlockPos;

public class GoalNear implements Goal, IGoalRenderPos {
   private final int x;
   private final int y;
   private final int z;
   private final int rangeSq;

   @Override
   public int hashCode() {
      return (int)BetterBlockPos.longHash(this.x, this.y, this.z) + this.rangeSq;
   }

   @Override
   public BlockPos getGoalPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   @Override
   public boolean equals(Object arg0_m8c019f704b9f5f4a) {
      if (this == arg0_m8c019f704b9f5f4a) {
         return true;
      } else if (arg0_m8c019f704b9f5f4a != null && this.getClass() == arg0_m8c019f704b9f5f4a.getClass()) {
         GoalNear local2_4_m8c019f704b9f5f4a = (GoalNear)arg0_m8c019f704b9f5f4a;
         return this.x == local2_4_m8c019f704b9f5f4a.x
            && this.y == local2_4_m8c019f704b9f5f4a.y
            && this.z == local2_4_m8c019f704b9f5f4a.z
            && this.rangeSq == local2_4_m8c019f704b9f5f4a.rangeSq;
      } else {
         return false;
      }
   }

   public GoalNear(BlockPos arg0_mb405dc7936e443c7, int arg1_mb405dc7936e443c7) {
      this.x = arg0_mb405dc7936e443c7.getX();
      this.y = arg0_mb405dc7936e443c7.getY();
      this.z = arg0_mb405dc7936e443c7.getZ();
      this.rangeSq = arg1_mb405dc7936e443c7 * arg1_mb405dc7936e443c7;
   }

   @Override
   public double heuristic(int arg0_mb569292d3ba92da4, int arg1_mb569292d3ba92da4, int arg2_mb569292d3ba92da4) {
      int local4_1_mb569292d3ba92da4 = arg0_mb569292d3ba92da4 - this.x;
      int local5_2_mb569292d3ba92da4 = arg1_mb569292d3ba92da4 - this.y;
      int local6_3_mb569292d3ba92da4 = arg2_mb569292d3ba92da4 - this.z;
      return GoalBlock.calculate(local4_1_mb569292d3ba92da4, local5_2_mb569292d3ba92da4, local6_3_mb569292d3ba92da4);
   }

   @Override
   public String toString() {
      return String.format(
         "GoalNear{x=%s, y=%s, z=%s, rangeSq=%d}",
         SettingsUtil.maybeCensor(this.x),
         SettingsUtil.maybeCensor(this.y),
         SettingsUtil.maybeCensor(this.z),
         this.rangeSq
      );
   }

   @Override
   public boolean isInGoal(int arg0_mc8199b25cf0b219c, int arg1_mc8199b25cf0b219c, int arg2_mc8199b25cf0b219c) {
      int local4_1_mc8199b25cf0b219c = arg0_mc8199b25cf0b219c - this.x;
      int local5_2_mc8199b25cf0b219c = arg1_mc8199b25cf0b219c - this.y;
      int local6_3_mc8199b25cf0b219c = arg2_mc8199b25cf0b219c - this.z;
      return local4_1_mc8199b25cf0b219c * local4_1_mc8199b25cf0b219c
            + local5_2_mc8199b25cf0b219c * local5_2_mc8199b25cf0b219c
            + local6_3_mc8199b25cf0b219c * local6_3_mc8199b25cf0b219c
         <= this.rangeSq;
   }

   @Override
   public double heuristic() {
      int local1_1_m3754ae8614c72b6e = (int)Math.ceil(Math.sqrt(this.rangeSq));
      DoubleOpenHashSet local2_2_m3754ae8614c72b6e = new DoubleOpenHashSet();
      double local3_3_m3754ae8614c72b6e = Double.POSITIVE_INFINITY;

      for (int local5_4_m3754ae8614c72b6e = -local1_1_m3754ae8614c72b6e; local5_4_m3754ae8614c72b6e <= local1_1_m3754ae8614c72b6e; local5_4_m3754ae8614c72b6e++) {
         for (int local6_5_m3754ae8614c72b6e = -local1_1_m3754ae8614c72b6e;
            local6_5_m3754ae8614c72b6e <= local1_1_m3754ae8614c72b6e;
            local6_5_m3754ae8614c72b6e++
         ) {
            for (int local7_6_m3754ae8614c72b6e = -local1_1_m3754ae8614c72b6e;
               local7_6_m3754ae8614c72b6e <= local1_1_m3754ae8614c72b6e;
               local7_6_m3754ae8614c72b6e++
            ) {
               double local8_7_m3754ae8614c72b6e = this.heuristic(
                  this.x + local5_4_m3754ae8614c72b6e, this.y + local6_5_m3754ae8614c72b6e, this.z + local7_6_m3754ae8614c72b6e
               );
               if (local8_7_m3754ae8614c72b6e < local3_3_m3754ae8614c72b6e
                  && this.isInGoal(this.x + local5_4_m3754ae8614c72b6e, this.y + local6_5_m3754ae8614c72b6e, this.z + local7_6_m3754ae8614c72b6e)) {
                  local2_2_m3754ae8614c72b6e.add(local8_7_m3754ae8614c72b6e);
               } else {
                  local3_3_m3754ae8614c72b6e = Math.min(local3_3_m3754ae8614c72b6e, local8_7_m3754ae8614c72b6e);
               }
            }
         }
      }

      double local5_13_m3754ae8614c72b6e = Double.NEGATIVE_INFINITY;
      DoubleIterator local7_14_m3754ae8614c72b6e = local2_2_m3754ae8614c72b6e.iterator();

      while (local7_14_m3754ae8614c72b6e.hasNext()) {
         double local8_15_m3754ae8614c72b6e = local7_14_m3754ae8614c72b6e.nextDouble();
         if (local8_15_m3754ae8614c72b6e < local3_3_m3754ae8614c72b6e) {
            local5_13_m3754ae8614c72b6e = Math.max(local5_13_m3754ae8614c72b6e, local8_15_m3754ae8614c72b6e);
         }
      }

      return local5_13_m3754ae8614c72b6e;
   }
}
