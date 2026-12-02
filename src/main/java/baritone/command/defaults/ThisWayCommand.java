package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.GoalXZ;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ThisWayCommand extends Command {
   @Override
   public String getShortDesc() {
      return "Travel in your current direction";
   }

   public ThisWayCommand(IBaritone arg0_medcd4e0b37d92808) {
      super(arg0_medcd4e0b37d92808, "thisway", "forward");
   }

   @Override
   public void execute(String arg0_m20bc3f9abc10f1b1, IArgConsumer arg1_m20bc3f9abc10f1b1) throws CommandException {
      arg1_m20bc3f9abc10f1b1.requireExactly(1);
      GoalXZ local3_1_m20bc3f9abc10f1b1 = GoalXZ.fromDirection(
         this.ctx.playerFeetAsVec(), this.ctx.player().getYHeadRot(), arg1_m20bc3f9abc10f1b1.getAs(Double.class)
      );
      this.baritone.getCustomGoalProcess().setGoal(local3_1_m20bc3f9abc10f1b1);
      this.logDirect(String.format("Goal: %s", local3_1_m20bc3f9abc10f1b1));
   }

   @Override
   public Stream<String> tabComplete(String arg0_me50745f88cbb2ad2, IArgConsumer arg1_me50745f88cbb2ad2) {
      return Stream.empty();
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "Creates a GoalXZ some amount of blocks in the direction you're currently looking",
         "",
         "Usage:",
         "> thisway <distance> - makes a GoalXZ distance blocks in front of you"
      );
   }
}
