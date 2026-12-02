package baritone.api.pathing.goals;

import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.SettingsUtil;
import baritone.api.utils.interfaces.IGoalRenderPos;
import net.minecraft.core.BlockPos;

public class GoalBlock implements Goal, IGoalRenderPos {
   public final int x;
   public final int y;
   public final int z;

   @Override
   public int hashCode() {
      return (int)BetterBlockPos.longHash(this.x, this.y, this.z) * 905165533;
   }

   public static double calculate(double arg0_m30ecdda5a17c3dba, int arg1_m30ecdda5a17c3dba, double arg2_m30ecdda5a17c3dba) {
      double local5_1_m30ecdda5a17c3dba = 0.0;
      local5_1_m30ecdda5a17c3dba += GoalYLevel.calculate(0, arg1_m30ecdda5a17c3dba);
      return local5_1_m30ecdda5a17c3dba + GoalXZ.calculate(arg0_m30ecdda5a17c3dba, arg2_m30ecdda5a17c3dba);
   }

   @Override
   public BlockPos getGoalPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   @Override
   public boolean isInGoal(int arg0_m6f92ffb16a95a1d7, int arg1_m6f92ffb16a95a1d7, int arg2_m6f92ffb16a95a1d7) {
      return arg0_m6f92ffb16a95a1d7 == this.x && arg1_m6f92ffb16a95a1d7 == this.y && arg2_m6f92ffb16a95a1d7 == this.z;
   }

   @Override
   public boolean equals(Object arg0_m6a5963f77e300058) {
      if (this == arg0_m6a5963f77e300058) {
         return true;
      } else if (arg0_m6a5963f77e300058 != null && this.getClass() == arg0_m6a5963f77e300058.getClass()) {
         GoalBlock local2_4_m6a5963f77e300058 = (GoalBlock)arg0_m6a5963f77e300058;
         return this.x == local2_4_m6a5963f77e300058.x && this.y == local2_4_m6a5963f77e300058.y && this.z == local2_4_m6a5963f77e300058.z;
      } else {
         return false;
      }
   }

   public GoalBlock(BlockPos arg0_m4be23f5143d78e00) {
      this(arg0_m4be23f5143d78e00.getX(), arg0_m4be23f5143d78e00.getY(), arg0_m4be23f5143d78e00.getZ());
   }

   @Override
   public double heuristic(int arg0_me3fc579c2dc0aba3, int arg1_me3fc579c2dc0aba3, int arg2_me3fc579c2dc0aba3) {
      int local4_1_me3fc579c2dc0aba3 = arg0_me3fc579c2dc0aba3 - this.x;
      int local5_2_me3fc579c2dc0aba3 = arg1_me3fc579c2dc0aba3 - this.y;
      int local6_3_me3fc579c2dc0aba3 = arg2_me3fc579c2dc0aba3 - this.z;
      return calculate(local4_1_me3fc579c2dc0aba3, local5_2_me3fc579c2dc0aba3, local6_3_me3fc579c2dc0aba3);
   }

   @Override
   public String toString() {
      return String.format("GoalBlock{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.y), SettingsUtil.maybeCensor(this.z));
   }

   public GoalBlock(int arg0_me9ad7cecd5c2332c, int arg1_me9ad7cecd5c2332c, int arg2_me9ad7cecd5c2332c) {
      this.x = arg0_me9ad7cecd5c2332c;
      this.y = arg1_me9ad7cecd5c2332c;
      this.z = arg2_me9ad7cecd5c2332c;
   }
}
