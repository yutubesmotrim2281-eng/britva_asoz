package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.ForBlockOptionalMeta;
import baritone.api.command.datatypes.RelativeCoordinate;
import baritone.api.command.datatypes.RelativeGoal;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.Goal;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.BlockOptionalMeta;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class GotoCommand extends Command {
   @Override
   public Stream<String> tabComplete(String arg0_m1fea40b8fda2ff70, IArgConsumer arg1_m1fea40b8fda2ff70) throws CommandException {
      arg1_m1fea40b8fda2ff70.requireMax(1);
      return arg1_m1fea40b8fda2ff70.tabCompleteDatatype(ForBlockOptionalMeta.INSTANCE);
   }

   @Override
   public String getShortDesc() {
      return "Go to a coordinate or block";
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The goto command tells Baritone to head towards a given goal or block.",
         "",
         "Wherever a coordinate is expected, you can use ~ just like in regular Minecraft commands. Or, you can just use regular numbers.",
         "",
         "Usage:",
         "> goto <block> - Go to a block, wherever it is in the world",
         "> goto <y> - Go to a Y level",
         "> goto <x> <z> - Go to an X,Z position",
         "> goto <x> <y> <z> - Go to an X,Y,Z position"
      );
   }

   @Override
   public void execute(String arg0_mb4846c31f522b670, IArgConsumer arg1_mb4846c31f522b670) throws CommandException {
      if (arg1_mb4846c31f522b670.peekDatatypeOrNull(RelativeCoordinate.INSTANCE) != null) {
         arg1_mb4846c31f522b670.requireMax(3);
         BetterBlockPos local3_1_mb4846c31f522b670 = this.ctx.playerFeet();
         Goal local4_2_mb4846c31f522b670 = arg1_mb4846c31f522b670.getDatatypePost(RelativeGoal.INSTANCE, local3_1_mb4846c31f522b670);
         this.logDirect(String.format("Going to: %s", local4_2_mb4846c31f522b670.toString()));
         this.baritone.getCustomGoalProcess().setGoalAndPath(local4_2_mb4846c31f522b670);
      } else {
         arg1_mb4846c31f522b670.requireMax(1);
         BlockOptionalMeta local3_4_mb4846c31f522b670 = arg1_mb4846c31f522b670.getDatatypeFor(ForBlockOptionalMeta.INSTANCE);
         this.baritone.getGetToBlockProcess().getToBlock(local3_4_mb4846c31f522b670);
      }
   }

   protected GotoCommand(IBaritone arg0_m96d69c35121fb275) {
      super(arg0_m96d69c35121fb275, "goto");
   }
}
