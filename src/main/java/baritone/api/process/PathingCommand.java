package baritone.api.process;

import baritone.api.pathing.goals.Goal;
import java.util.Objects;

public class PathingCommand {
   public final Goal goal;
   public final PathingCommandType commandType;

   @Override
   public String toString() {
      return this.commandType + " " + this.goal;
   }

   public PathingCommand(Goal arg0_med25c1e8d303b0b2, PathingCommandType arg1_med25c1e8d303b0b2) {
      Objects.requireNonNull(arg1_med25c1e8d303b0b2);
      this.goal = arg0_med25c1e8d303b0b2;
      this.commandType = arg1_med25c1e8d303b0b2;
   }
}
