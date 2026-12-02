package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalInverted;
import baritone.api.process.ICustomGoalProcess;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class InvertCommand extends Command {
   @Override
   public String getShortDesc() {
      return "Run away from the current goal";
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The invert command tells Baritone to head away from the current goal rather than towards it.", "", "Usage:", "> invert - Invert the current goal."
      );
   }

   @Override
   public Stream<String> tabComplete(String arg0_m60e871a6de9b1947, IArgConsumer arg1_m60e871a6de9b1947) {
      return Stream.empty();
   }

   @Override
   public void execute(String arg0_mf5e8f3c43d23b314, IArgConsumer arg1_mf5e8f3c43d23b314) throws CommandException {
      arg1_mf5e8f3c43d23b314.requireMax(0);
      ICustomGoalProcess local3_1_mf5e8f3c43d23b314 = this.baritone.getCustomGoalProcess();
      Goal local4_2_mf5e8f3c43d23b314;
      if ((local4_2_mf5e8f3c43d23b314 = local3_1_mf5e8f3c43d23b314.getGoal()) == null) {
         throw new CommandInvalidStateException("No goal");
      }

      if (local4_2_mf5e8f3c43d23b314 instanceof GoalInverted) {
         local4_2_mf5e8f3c43d23b314 = ((GoalInverted)local4_2_mf5e8f3c43d23b314).origin;
      } else {
         local4_2_mf5e8f3c43d23b314 = new GoalInverted(local4_2_mf5e8f3c43d23b314);
      }

      local3_1_mf5e8f3c43d23b314.setGoalAndPath(local4_2_mf5e8f3c43d23b314);
      this.logDirect(String.format("Goal: %s", local4_2_mf5e8f3c43d23b314.toString()));
   }

   public InvertCommand(IBaritone arg0_m29f948fd409a4fea) {
      super(arg0_m29f948fd409a4fea, "invert");
   }
}
