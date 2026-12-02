package baritone.utils;

import baritone.api.pathing.goals.Goal;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.pathing.movement.CalculationContext;

public class PathingCommandContext extends PathingCommand {
   public final CalculationContext desiredCalcContext;

   public PathingCommandContext(Goal arg0_m6531e21259eeaf82, PathingCommandType arg1_m6531e21259eeaf82, CalculationContext arg2_m6531e21259eeaf82) {
      super(arg0_m6531e21259eeaf82, arg1_m6531e21259eeaf82);
      this.desiredCalcContext = arg2_m6531e21259eeaf82;
   }
}
