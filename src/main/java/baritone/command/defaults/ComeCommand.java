package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.GoalBlock;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ComeCommand extends Command {
   @Override
   public void execute(String arg0_m9d3073e5b0af20e0, IArgConsumer arg1_m9d3073e5b0af20e0) throws CommandException {
      arg1_m9d3073e5b0af20e0.requireMax(0);
      this.baritone.getCustomGoalProcess().setGoalAndPath(new GoalBlock(this.ctx.viewerPos()));
      this.logDirect("Coming");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The come command tells Baritone to head towards your camera.",
         "",
         "This can be useful in hacked clients where freecam doesn't move your player position.",
         "",
         "Usage:",
         "> come"
      );
   }

   public ComeCommand(IBaritone arg0_m9e5bb966bcca9dee) {
      super(arg0_m9e5bb966bcca9dee, "come");
   }

   @Override
   public Stream<String> tabComplete(String arg0_mebe798138dc178b5, IArgConsumer arg1_mebe798138dc178b5) {
      return Stream.empty();
   }

   @Override
   public String getShortDesc() {
      return "Start heading towards your camera";
   }
}
