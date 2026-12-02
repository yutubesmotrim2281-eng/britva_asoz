package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalAxis;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class AxisCommand extends Command {
   @Override
   public void execute(String arg0_mf36d540867cae2cf, IArgConsumer arg1_mf36d540867cae2cf) throws CommandException {
      arg1_mf36d540867cae2cf.requireMax(0);
      Goal local3_1_mf36d540867cae2cf = new GoalAxis();
      this.baritone.getCustomGoalProcess().setGoal(local3_1_mf36d540867cae2cf);
      this.logDirect(String.format("Goal: %s", local3_1_mf36d540867cae2cf.toString()));
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("The axis command sets a goal that tells Baritone to head towards the nearest axis. That is, X=0 or Z=0.", "", "Usage:", "> axis");
   }

   @Override
   public Stream<String> tabComplete(String arg0_mb39fe409df9c0940, IArgConsumer arg1_mb39fe409df9c0940) {
      return Stream.empty();
   }

   @Override
   public String getShortDesc() {
      return "Set a goal to the axes";
   }

   public AxisCommand(IBaritone arg0_m641be5cf56c30e78) {
      super(arg0_m641be5cf56c30e78, "axis", "highway");
   }
}
