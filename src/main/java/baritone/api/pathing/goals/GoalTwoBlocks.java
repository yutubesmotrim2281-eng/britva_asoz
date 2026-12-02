package baritone.api.pathing.goals;

import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.SettingsUtil;
import baritone.api.utils.interfaces.IGoalRenderPos;
import net.minecraft.core.BlockPos;

public class GoalTwoBlocks implements Goal, IGoalRenderPos {
   protected final int x;
   protected final int y;
   protected final int z;

   @Override
   public BlockPos getGoalPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   @Override
   public boolean equals(Object arg0_ma4eeee8bef80d304) {
      if (this == arg0_ma4eeee8bef80d304) {
         return true;
      } else if (arg0_ma4eeee8bef80d304 != null && this.getClass() == arg0_ma4eeee8bef80d304.getClass()) {
         GoalTwoBlocks local2_4_ma4eeee8bef80d304 = (GoalTwoBlocks)arg0_ma4eeee8bef80d304;
         return this.x == local2_4_ma4eeee8bef80d304.x && this.y == local2_4_ma4eeee8bef80d304.y && this.z == local2_4_ma4eeee8bef80d304.z;
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return String.format(
         "GoalTwoBlocks{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.y), SettingsUtil.maybeCensor(this.z)
      );
   }

   @Override
   public double heuristic(int arg0_mf10bdc530f691ef9, int arg1_mf10bdc530f691ef9, int arg2_mf10bdc530f691ef9) {
      int local4_1_mf10bdc530f691ef9 = arg0_mf10bdc530f691ef9 - this.x;
      int local5_2_mf10bdc530f691ef9 = arg1_mf10bdc530f691ef9 - this.y;
      int local6_3_mf10bdc530f691ef9 = arg2_mf10bdc530f691ef9 - this.z;
      return GoalBlock.calculate(
         local4_1_mf10bdc530f691ef9, local5_2_mf10bdc530f691ef9 < 0 ? local5_2_mf10bdc530f691ef9 + 1 : local5_2_mf10bdc530f691ef9, local6_3_mf10bdc530f691ef9
      );
   }

   @Override
   public int hashCode() {
      return (int)BetterBlockPos.longHash(this.x, this.y, this.z) * 516508351;
   }

   public GoalTwoBlocks(BlockPos arg0_m0c600d29b3b08b0c) {
      this(arg0_m0c600d29b3b08b0c.getX(), arg0_m0c600d29b3b08b0c.getY(), arg0_m0c600d29b3b08b0c.getZ());
   }

   @Override
   public boolean isInGoal(int arg0_m318a58f02962b921, int arg1_m318a58f02962b921, int arg2_m318a58f02962b921) {
      return arg0_m318a58f02962b921 == this.x && (arg1_m318a58f02962b921 == this.y || arg1_m318a58f02962b921 == this.y - 1) && arg2_m318a58f02962b921 == this.z;
   }

   public GoalTwoBlocks(int arg0_m259e27693dee255c, int arg1_m259e27693dee255c, int arg2_m259e27693dee255c) {
      this.x = arg0_m259e27693dee255c;
      this.y = arg1_m259e27693dee255c;
      this.z = arg2_m259e27693dee255c;
   }
}
