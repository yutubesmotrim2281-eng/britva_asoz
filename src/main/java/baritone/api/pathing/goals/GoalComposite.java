package baritone.api.pathing.goals;

import java.util.Arrays;

public class GoalComposite implements Goal {
   private final Goal[] goals;

   @Override
   public int hashCode() {
      return Arrays.hashCode(this.goals);
   }

   public Goal[] goals() {
      return this.goals;
   }

   @Override
   public boolean isInGoal(int arg0_m9a971b43b994ad61, int arg1_m9a971b43b994ad61, int arg2_m9a971b43b994ad61) {
      for (Goal local7_2_m9a971b43b994ad61 : this.goals) {
         if (local7_2_m9a971b43b994ad61.isInGoal(arg0_m9a971b43b994ad61, arg1_m9a971b43b994ad61, arg2_m9a971b43b994ad61)) {
            return true;
         }
      }

      return false;
   }

   public GoalComposite(Goal... arg0_mc5aa7e68cf3a4a32) {
      this.goals = arg0_mc5aa7e68cf3a4a32;
   }

   @Override
   public String toString() {
      return "GoalComposite" + Arrays.toString(this.goals);
   }

   @Override
   public double heuristic(int arg0_me5c4d159024ebb65, int arg1_me5c4d159024ebb65, int arg2_me5c4d159024ebb65) {
      double local4_1_me5c4d159024ebb65 = Double.MAX_VALUE;

      for (Goal local9_3_me5c4d159024ebb65 : this.goals) {
         local4_1_me5c4d159024ebb65 = Math.min(
            local4_1_me5c4d159024ebb65, local9_3_me5c4d159024ebb65.heuristic(arg0_me5c4d159024ebb65, arg1_me5c4d159024ebb65, arg2_me5c4d159024ebb65)
         );
      }

      return local4_1_me5c4d159024ebb65;
   }

   @Override
   public boolean equals(Object arg0_m30a3280f97a907a6) {
      if (this == arg0_m30a3280f97a907a6) {
         return true;
      } else if (arg0_m30a3280f97a907a6 != null && this.getClass() == arg0_m30a3280f97a907a6.getClass()) {
         GoalComposite local2_4_m30a3280f97a907a6 = (GoalComposite)arg0_m30a3280f97a907a6;
         return Arrays.equals(this.goals, local2_4_m30a3280f97a907a6.goals);
      } else {
         return false;
      }
   }

   @Override
   public double heuristic() {
      double local1_1_m3ec03d4541836b5f = Double.MAX_VALUE;

      for (Goal local6_3_m3ec03d4541836b5f : this.goals) {
         local1_1_m3ec03d4541836b5f = Math.min(local1_1_m3ec03d4541836b5f, local6_3_m3ec03d4541836b5f.heuristic());
      }

      return local1_1_m3ec03d4541836b5f;
   }
}
