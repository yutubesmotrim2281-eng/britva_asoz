package baritone.api.process;

import baritone.api.pathing.goals.Goal;

public interface ICustomGoalProcess extends IBaritoneProcess {
   void path();

   Goal mostRecentGoal();

   Goal getGoal();

   void setGoal(Goal var1);

   default void setGoalAndPath(Goal arg0_m5bb5380ab0a127b6) {
      this.setGoal(arg0_m5bb5380ab0a127b6);
      this.path();
   }
}
