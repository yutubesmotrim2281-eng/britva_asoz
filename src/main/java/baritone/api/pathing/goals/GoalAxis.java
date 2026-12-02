package baritone.api.pathing.goals;

import baritone.api.BaritoneAPI;

public class GoalAxis implements Goal {
   private static final double SQRT_2_OVER_2 = Math.sqrt(2.0) / 2.0;

   @Override
   public boolean isInGoal(int arg0_m8e2ef3b4261fe032, int arg1_m8e2ef3b4261fe032, int arg2_m8e2ef3b4261fe032) {
      return arg1_m8e2ef3b4261fe032 == BaritoneAPI.getSettings().axisHeight.value
         && (arg0_m8e2ef3b4261fe032 == 0 || arg2_m8e2ef3b4261fe032 == 0 || Math.abs(arg0_m8e2ef3b4261fe032) == Math.abs(arg2_m8e2ef3b4261fe032));
   }

   @Override
   public boolean equals(Object arg0_m9dc5755ac639001d) {
      return arg0_m9dc5755ac639001d.getClass() == GoalAxis.class;
   }

   @Override
   public double heuristic(int arg0_m7de92e81fd8b5223, int arg1_m7de92e81fd8b5223, int arg2_m7de92e81fd8b5223) {
      int local4_1_m7de92e81fd8b5223 = Math.abs(arg0_m7de92e81fd8b5223);
      int local5_2_m7de92e81fd8b5223 = Math.abs(arg2_m7de92e81fd8b5223);
      int local6_3_m7de92e81fd8b5223 = Math.min(local4_1_m7de92e81fd8b5223, local5_2_m7de92e81fd8b5223);
      int local7_4_m7de92e81fd8b5223 = Math.max(local4_1_m7de92e81fd8b5223, local5_2_m7de92e81fd8b5223);
      int local8_5_m7de92e81fd8b5223 = local7_4_m7de92e81fd8b5223 - local6_3_m7de92e81fd8b5223;
      double local9_6_m7de92e81fd8b5223 = Math.min(local4_1_m7de92e81fd8b5223, Math.min(local5_2_m7de92e81fd8b5223, local8_5_m7de92e81fd8b5223 * SQRT_2_OVER_2));
      return local9_6_m7de92e81fd8b5223 * BaritoneAPI.getSettings().costHeuristic.value
         + GoalYLevel.calculate(BaritoneAPI.getSettings().axisHeight.value, arg1_m7de92e81fd8b5223);
   }

   @Override
   public int hashCode() {
      return 201385781;
   }

   @Override
   public String toString() {
      return "GoalAxis";
   }
}
