package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.RelativeCoordinate;
import baritone.api.command.datatypes.RelativeGoal;
import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.pathing.goals.Goal;
import baritone.api.process.ICustomGoalProcess;
import baritone.api.utils.BetterBlockPos;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class GoalCommand extends Command {
   @Override
   public String getShortDesc() {
      return "Set or clear the goal";
   }

   @Override
   public void execute(String arg0_mf18f5b4890a4991b, IArgConsumer arg1_mf18f5b4890a4991b) throws CommandException {
      ICustomGoalProcess local3_1_mf18f5b4890a4991b = this.baritone.getCustomGoalProcess();
      if (arg1_mf18f5b4890a4991b.hasAny() && Arrays.asList("reset", "clear", "none").contains(arg1_mf18f5b4890a4991b.peekString())) {
         arg1_mf18f5b4890a4991b.requireMax(1);
         if (local3_1_mf18f5b4890a4991b.getGoal() != null) {
            local3_1_mf18f5b4890a4991b.setGoal(null);
            this.logDirect("Cleared goal");
         } else {
            this.logDirect("There was no goal to clear");
         }
      } else {
         arg1_mf18f5b4890a4991b.requireMax(3);
         BetterBlockPos local4_4_mf18f5b4890a4991b = this.ctx.playerFeet();
         Goal local5_5_mf18f5b4890a4991b = arg1_mf18f5b4890a4991b.getDatatypePost(RelativeGoal.INSTANCE, local4_4_mf18f5b4890a4991b);
         local3_1_mf18f5b4890a4991b.setGoal(local5_5_mf18f5b4890a4991b);
         this.logDirect(String.format("Goal: %s", local5_5_mf18f5b4890a4991b.toString()));
      }
   }

   public GoalCommand(IBaritone arg0_mbb7114f21949c473) {
      super(arg0_mbb7114f21949c473, "goal");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The goal command allows you to set or clear Baritone's goal.",
         "",
         "Wherever a coordinate is expected, you can use ~ just like in regular Minecraft commands. Or, you can just use regular numbers.",
         "",
         "Usage:",
         "> goal - Set the goal to your current position",
         "> goal <reset/clear/none> - Erase the goal",
         "> goal <y> - Set the goal to a Y level",
         "> goal <x> <z> - Set the goal to an X,Z position",
         "> goal <x> <y> <z> - Set the goal to an X,Y,Z position"
      );
   }

   @Override
   public Stream<String> tabComplete(String arg0_mb97b0f7be2f66308, IArgConsumer arg1_mb97b0f7be2f66308) throws CommandException {
      TabCompleteHelper local3_1_mb97b0f7be2f66308 = new TabCompleteHelper();
      if (arg1_mb97b0f7be2f66308.hasExactlyOne()) {
         local3_1_mb97b0f7be2f66308.append("reset", "clear", "none", "~");
      } else if (arg1_mb97b0f7be2f66308.hasAtMost(3)) {
         while (arg1_mb97b0f7be2f66308.has(2) && arg1_mb97b0f7be2f66308.peekDatatypeOrNull(RelativeCoordinate.INSTANCE) != null) {
            arg1_mb97b0f7be2f66308.get();
            if (!arg1_mb97b0f7be2f66308.has(2)) {
               local3_1_mb97b0f7be2f66308.append("~");
            }
         }
      }

      return local3_1_mb97b0f7be2f66308.filterPrefix(arg1_mb97b0f7be2f66308.getString()).stream();
   }
}
