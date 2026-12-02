package baritone.api.pathing.goals;

import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.SettingsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class GoalStrictDirection implements Goal {
   public final int x;
   public final int y;
   public final int z;
   public final int dx;
   public final int dz;

   public GoalStrictDirection(BlockPos arg0_ma0f59c3b4338b5d1, Direction arg1_ma0f59c3b4338b5d1) {
      this.x = arg0_ma0f59c3b4338b5d1.getX();
      this.y = arg0_ma0f59c3b4338b5d1.getY();
      this.z = arg0_ma0f59c3b4338b5d1.getZ();
      this.dx = arg1_ma0f59c3b4338b5d1.getStepX();
      this.dz = arg1_ma0f59c3b4338b5d1.getStepZ();
      if (this.dx == 0 && this.dz == 0) {
         throw new IllegalArgumentException(arg1_ma0f59c3b4338b5d1 + "");
      }
   }

   @Override
   public double heuristic(int arg0_m7305277733272ab1, int arg1_m7305277733272ab1, int arg2_m7305277733272ab1) {
      int local4_1_m7305277733272ab1 = (arg0_m7305277733272ab1 - this.x) * this.dx + (arg2_m7305277733272ab1 - this.z) * this.dz;
      int local5_2_m7305277733272ab1 = Math.abs((arg0_m7305277733272ab1 - this.x) * this.dz) + Math.abs((arg2_m7305277733272ab1 - this.z) * this.dx);
      int local6_3_m7305277733272ab1 = Math.abs(arg1_m7305277733272ab1 - this.y);
      double local7_4_m7305277733272ab1 = -local4_1_m7305277733272ab1 * 100;
      local7_4_m7305277733272ab1 += local5_2_m7305277733272ab1 * 1000;
      return local7_4_m7305277733272ab1 + local6_3_m7305277733272ab1 * 1000;
   }

   @Override
   public String toString() {
      return String.format(
         "GoalStrictDirection{x=%s, y=%s, z=%s, dx=%s, dz=%s}",
         SettingsUtil.maybeCensor(this.x),
         SettingsUtil.maybeCensor(this.y),
         SettingsUtil.maybeCensor(this.z),
         SettingsUtil.maybeCensor(this.dx),
         SettingsUtil.maybeCensor(this.dz)
      );
   }

   @Override
   public boolean isInGoal(int arg0_m8988af38d73e5af8, int arg1_m8988af38d73e5af8, int arg2_m8988af38d73e5af8) {
      return false;
   }

   @Override
   public int hashCode() {
      int local1_1_m24ef9e7084631dec = (int)BetterBlockPos.longHash(this.x, this.y, this.z);
      local1_1_m24ef9e7084631dec = local1_1_m24ef9e7084631dec * 630627507 + this.dx;
      return local1_1_m24ef9e7084631dec * -283028380 + this.dz;
   }

   @Override
   public double heuristic() {
      return Double.NEGATIVE_INFINITY;
   }

   @Override
   public boolean equals(Object arg0_m589861a47334c6f9) {
      if (this == arg0_m589861a47334c6f9) {
         return true;
      } else if (arg0_m589861a47334c6f9 != null && this.getClass() == arg0_m589861a47334c6f9.getClass()) {
         GoalStrictDirection local2_4_m589861a47334c6f9 = (GoalStrictDirection)arg0_m589861a47334c6f9;
         return this.x == local2_4_m589861a47334c6f9.x
            && this.y == local2_4_m589861a47334c6f9.y
            && this.z == local2_4_m589861a47334c6f9.z
            && this.dx == local2_4_m589861a47334c6f9.dx
            && this.dz == local2_4_m589861a47334c6f9.dz;
      } else {
         return false;
      }
   }
}
