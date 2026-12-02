package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.pathing.calc.IPathingControlManager;
import baritone.api.process.IBaritoneProcess;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ETACommand extends Command {
   public ETACommand(IBaritone arg0_mcb2d55f857780d22) {
      super(arg0_mcb2d55f857780d22, "eta");
   }

   @Override
   public String getShortDesc() {
      return "View the current ETA";
   }

   @Override
   public void execute(String arg0_m313134412c9b0523, IArgConsumer arg1_m313134412c9b0523) throws CommandException {
      arg1_m313134412c9b0523.requireMax(0);
      IPathingControlManager local3_1_m313134412c9b0523 = this.baritone.getPathingControlManager();
      IBaritoneProcess local4_2_m313134412c9b0523 = local3_1_m313134412c9b0523.mostRecentInControl().orElse(null);
      if (local4_2_m313134412c9b0523 == null) {
         throw new CommandInvalidStateException("No process in control");
      }

      IPathingBehavior local5_4_m313134412c9b0523 = this.baritone.getPathingBehavior();
      double local6_5_m313134412c9b0523 = local5_4_m313134412c9b0523.ticksRemainingInSegment().orElse(Double.NaN);
      double local8_6_m313134412c9b0523 = local5_4_m313134412c9b0523.estimatedTicksToGoal().orElse(Double.NaN);
      this.logDirect(
         String.format(
            "Next segment: %.1fs (%.0f ticks)\nGoal: %.1fs (%.0f ticks)",
            local6_5_m313134412c9b0523 / 20.0,
            local6_5_m313134412c9b0523,
            local8_6_m313134412c9b0523 / 20.0,
            local8_6_m313134412c9b0523
         )
      );
   }

   @Override
   public Stream<String> tabComplete(String arg0_m2bb3e7f9beed75d6, IArgConsumer arg1_m2bb3e7f9beed75d6) {
      return Stream.empty();
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The ETA command provides information about the estimated time until the next segment.",
         "and the goal",
         "",
         "Be aware that the ETA to your goal is really unprecise",
         "",
         "Usage:",
         "> eta - View ETA, if present"
      );
   }
}
