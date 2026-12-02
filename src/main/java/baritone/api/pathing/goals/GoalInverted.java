package baritone.api.pathing.goals;

import java.util.Objects;

public class GoalInverted implements Goal {
   public final Goal origin;

   public GoalInverted(Goal arg0_m178535b3089104cb) {
      this.origin = arg0_m178535b3089104cb;
   }

   @Override
   public double heuristic(int arg0_ma6393d6ab3bf8e9d, int arg1_ma6393d6ab3bf8e9d, int arg2_ma6393d6ab3bf8e9d) {
      return -this.origin.heuristic(arg0_ma6393d6ab3bf8e9d, arg1_ma6393d6ab3bf8e9d, arg2_ma6393d6ab3bf8e9d);
   }

   @Override
   public boolean isInGoal(int arg0_m18718ebe6712aea4, int arg1_m18718ebe6712aea4, int arg2_m18718ebe6712aea4) {
      return false;
   }

   @Override
   public boolean equals(Object arg0_m3760c66da46cc6ba) {
      if (this == arg0_m3760c66da46cc6ba) {
         return true;
      } else if (arg0_m3760c66da46cc6ba != null && this.getClass() == arg0_m3760c66da46cc6ba.getClass()) {
         GoalInverted local2_4_m3760c66da46cc6ba = (GoalInverted)arg0_m3760c66da46cc6ba;
         return Objects.equals(this.origin, local2_4_m3760c66da46cc6ba.origin);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.origin.hashCode() * 495796690;
   }

   @Override
   public double heuristic() {
      return Double.NEGATIVE_INFINITY;
   }

   @Override
   public String toString() {
      return String.format("GoalInverted{%s}", this.origin.toString());
   }
}
