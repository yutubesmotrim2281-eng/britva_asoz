package baritone.process;

import baritone.Baritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.process.ICustomGoalProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.utils.BaritoneProcessHelper;

public final class CustomGoalProcess extends BaritoneProcessHelper implements ICustomGoalProcess {
   private Goal goal;
   private Goal mostRecentGoal;
   private CustomGoalProcess.State state;

   @Override
   public Goal getGoal() {
      return this.goal;
   }

   @Override
   public Goal mostRecentGoal() {
      return this.mostRecentGoal;
   }

   @Override
   public boolean isActive() {
      return this.state != CustomGoalProcess.State.NONE;
   }

   @Override
   public void path() {
      this.state = CustomGoalProcess.State.PATH_REQUESTED;
   }

   @Override
   public void onLostControl() {
      this.state = CustomGoalProcess.State.NONE;
      this.goal = null;
   }

   @Override
   public String displayName0() {
      return "Custom Goal " + this.goal;
   }

   public void retarget(Goal arg0_m8dd6b75720918323) {
      this.goal = arg0_m8dd6b75720918323;
      this.mostRecentGoal = arg0_m8dd6b75720918323;
      if (this.state == CustomGoalProcess.State.EXECUTING) {
         this.baritone.getPathingBehavior().secretInternalRetarget(arg0_m8dd6b75720918323);
      } else {
         this.state = CustomGoalProcess.State.PATH_REQUESTED;
      }
   }

   public CustomGoalProcess(Baritone arg0_m4f125adab2dc6216) {
      super(arg0_m4f125adab2dc6216);
   }

   @Override
   public PathingCommand onTick(boolean arg0_mf47442a5650be768, boolean arg1_mf47442a5650be768) {
      switch (this.state) {
         case GOAL_SET:
            return new PathingCommand(this.goal, PathingCommandType.CANCEL_AND_SET_GOAL);
         case PATH_REQUESTED:
            PathingCommand local3_3_mf47442a5650be768 = new PathingCommand(this.goal, PathingCommandType.FORCE_REVALIDATE_GOAL_AND_PATH);
            this.state = CustomGoalProcess.State.EXECUTING;
            return local3_3_mf47442a5650be768;
         case EXECUTING:
            if (arg0_mf47442a5650be768) {
               this.onLostControl();
               return new PathingCommand(this.goal, PathingCommandType.CANCEL_AND_SET_GOAL);
            } else {
               if (this.goal == null || this.goal.isInGoal(this.ctx.playerFeet()) && this.goal.isInGoal(this.baritone.getPathingBehavior().pathStart())) {
                  this.onLostControl();
                  if (Baritone.settings().disconnectOnArrival.value) {
                     this.ctx.world().disconnect();
                  }

                  if (Baritone.settings().notificationOnPathComplete.value) {
                     this.logNotification("Pathing complete", false);
                  }

                  return new PathingCommand(this.goal, PathingCommandType.CANCEL_AND_SET_GOAL);
               }

               return new PathingCommand(this.goal, PathingCommandType.SET_GOAL_AND_PATH);
            }
         default:
            throw new IllegalStateException("Unexpected state " + this.state);
      }
   }

   @Override
   public void setGoal(Goal arg0_m4697fcf41d382d00) {
      this.goal = arg0_m4697fcf41d382d00;
      this.mostRecentGoal = arg0_m4697fcf41d382d00;
      if (this.baritone.getElytraProcess().isActive()) {
         this.baritone.getElytraProcess().pathTo(arg0_m4697fcf41d382d00);
      }

      if (this.state == CustomGoalProcess.State.NONE) {
         this.state = CustomGoalProcess.State.GOAL_SET;
      }

      if (this.state == CustomGoalProcess.State.EXECUTING) {
         this.state = CustomGoalProcess.State.PATH_REQUESTED;
      }
   }

   protected enum State {
      NONE,
      GOAL_SET,
      PATH_REQUESTED,
      EXECUTING;
   }
}
