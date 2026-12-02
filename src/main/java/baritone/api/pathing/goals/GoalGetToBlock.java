package baritone.api.pathing.goals;

import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.SettingsUtil;
import baritone.api.utils.interfaces.IGoalRenderPos;
import net.minecraft.core.BlockPos;

public class GoalGetToBlock implements Goal, IGoalRenderPos {
   public final int x;
   public final int y;
   public final int z;

   @Override
   public boolean equals(Object arg0_mb3182823e65c21eb) {
      if (this == arg0_mb3182823e65c21eb) {
         return true;
      } else if (arg0_mb3182823e65c21eb != null && this.getClass() == arg0_mb3182823e65c21eb.getClass()) {
         GoalGetToBlock local2_4_mb3182823e65c21eb = (GoalGetToBlock)arg0_mb3182823e65c21eb;
         return this.x == local2_4_mb3182823e65c21eb.x && this.y == local2_4_mb3182823e65c21eb.y && this.z == local2_4_mb3182823e65c21eb.z;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return (int)BetterBlockPos.longHash(this.x, this.y, this.z) * -49639096;
   }

   public GoalGetToBlock(BlockPos arg0_mf20122618fb868f7) {
      this.x = arg0_mf20122618fb868f7.getX();
      this.y = arg0_mf20122618fb868f7.getY();
      this.z = arg0_mf20122618fb868f7.getZ();
   }

   @Override
   public BlockPos getGoalPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   @Override
   public double heuristic(int arg0_mecb8ddd75a20ccdc, int arg1_mecb8ddd75a20ccdc, int arg2_mecb8ddd75a20ccdc) {
      int local4_1_mecb8ddd75a20ccdc = arg0_mecb8ddd75a20ccdc - this.x;
      int local5_2_mecb8ddd75a20ccdc = arg1_mecb8ddd75a20ccdc - this.y;
      int local6_3_mecb8ddd75a20ccdc = arg2_mecb8ddd75a20ccdc - this.z;
      return GoalBlock.calculate(
         local4_1_mecb8ddd75a20ccdc, local5_2_mecb8ddd75a20ccdc < 0 ? local5_2_mecb8ddd75a20ccdc + 1 : local5_2_mecb8ddd75a20ccdc, local6_3_mecb8ddd75a20ccdc
      );
   }

   @Override
   public boolean isInGoal(int arg0_mc2a63d3fd9de2b89, int arg1_mc2a63d3fd9de2b89, int arg2_mc2a63d3fd9de2b89) {
      int local4_1_mc2a63d3fd9de2b89 = arg0_mc2a63d3fd9de2b89 - this.x;
      int local5_2_mc2a63d3fd9de2b89 = arg1_mc2a63d3fd9de2b89 - this.y;
      int local6_3_mc2a63d3fd9de2b89 = arg2_mc2a63d3fd9de2b89 - this.z;
      return Math.abs(local4_1_mc2a63d3fd9de2b89)
            + Math.abs(local5_2_mc2a63d3fd9de2b89 < 0 ? local5_2_mc2a63d3fd9de2b89 + 1 : local5_2_mc2a63d3fd9de2b89)
            + Math.abs(local6_3_mc2a63d3fd9de2b89)
         <= 1;
   }

   @Override
   public String toString() {
      return String.format(
         "GoalGetToBlock{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.y), SettingsUtil.maybeCensor(this.z)
      );
   }
}
