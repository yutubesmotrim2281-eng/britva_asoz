package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.RelativeGoalXZ;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.GoalXZ;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ExploreCommand extends Command {
   @Override
   public void execute(String arg0_m1d49ec922a218524, IArgConsumer arg1_m1d49ec922a218524) throws CommandException {
      if (arg1_m1d49ec922a218524.hasAny()) {
         arg1_m1d49ec922a218524.requireExactly(2);
      } else {
         arg1_m1d49ec922a218524.requireMax(0);
      }

      GoalXZ local3_5_m1d49ec922a218524 = arg1_m1d49ec922a218524.hasAny()
         ? arg1_m1d49ec922a218524.getDatatypePost(RelativeGoalXZ.INSTANCE, this.ctx.playerFeet())
         : new GoalXZ(this.ctx.playerFeet());
      this.baritone.getExploreProcess().explore(local3_5_m1d49ec922a218524.getX(), local3_5_m1d49ec922a218524.getZ());
      this.logDirect(String.format("Exploring from %s", local3_5_m1d49ec922a218524.toString()));
   }

   @Override
   public String getShortDesc() {
      return "Explore things";
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "Tell Baritone to explore randomly. If you used explorefilter before this, it will be applied.",
         "",
         "Usage:",
         "> explore - Explore from your current position.",
         "> explore <x> <z> - Explore from the specified X and Z position."
      );
   }

   @Override
   public Stream<String> tabComplete(String arg0_m896bd8eef9fbc35d, IArgConsumer arg1_m896bd8eef9fbc35d) {
      return arg1_m896bd8eef9fbc35d.hasAtMost(2) ? arg1_m896bd8eef9fbc35d.tabCompleteDatatype(RelativeGoalXZ.INSTANCE) : Stream.empty();
   }

   public ExploreCommand(IBaritone arg0_m940ea5a441f25ebc) {
      super(arg0_m940ea5a441f25ebc, "explore");
   }
}
