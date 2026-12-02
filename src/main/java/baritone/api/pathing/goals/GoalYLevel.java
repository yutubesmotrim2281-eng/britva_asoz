package baritone.api.pathing.goals;

import baritone.api.pathing.movement.ActionCosts;
import baritone.api.utils.SettingsUtil;

public class GoalYLevel implements Goal, ActionCosts {
   public final int level;

   @Override
   public String toString() {
      return String.format("GoalYLevel{y=%s}", SettingsUtil.maybeCensor(this.level));
   }

   @Override
   public int hashCode() {
      return this.level * 1271009915;
   }

   public static double calculate(int arg0_mc8b8bea01bb08cf9, int arg1_mc8b8bea01bb08cf9) {
      if (arg1_mc8b8bea01bb08cf9 > arg0_mc8b8bea01bb08cf9) {
         return FALL_N_BLOCKS_COST[2] / 2.0 * (arg1_mc8b8bea01bb08cf9 - arg0_mc8b8bea01bb08cf9);
      } else {
         return arg1_mc8b8bea01bb08cf9 < arg0_mc8b8bea01bb08cf9 ? (arg0_mc8b8bea01bb08cf9 - arg1_mc8b8bea01bb08cf9) * JUMP_ONE_BLOCK_COST : 0.0;
      }
   }

   @Override
   public boolean isInGoal(int arg0_mc98cb214b50414d3, int arg1_mc98cb214b50414d3, int arg2_mc98cb214b50414d3) {
      return arg1_mc98cb214b50414d3 == this.level;
   }

   public GoalYLevel(int arg0_mc3bd747ec41ece60) {
      this.level = arg0_mc3bd747ec41ece60;
   }

   @Override
   public double heuristic(int arg0_mf67f2e0a8eb44173, int arg1_mf67f2e0a8eb44173, int arg2_mf67f2e0a8eb44173) {
      return calculate(this.level, arg1_mf67f2e0a8eb44173);
   }

   @Override
   public boolean equals(Object arg0_m65ee62949a921f2d) {
      if (this == arg0_m65ee62949a921f2d) {
         return true;
      } else if (arg0_m65ee62949a921f2d != null && this.getClass() == arg0_m65ee62949a921f2d.getClass()) {
         GoalYLevel local2_4_m65ee62949a921f2d = (GoalYLevel)arg0_m65ee62949a921f2d;
         return this.level == local2_4_m65ee62949a921f2d.level;
      } else {
         return false;
      }
   }
}
