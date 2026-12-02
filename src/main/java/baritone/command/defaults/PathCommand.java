package baritone.command.defaults;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.process.ICustomGoalProcess;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class PathCommand extends Command {
   public PathCommand(IBaritone arg0_m2dad8070a674872c) {
      super(arg0_m2dad8070a674872c, "path");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m9091c067a66cb197, IArgConsumer arg1_m9091c067a66cb197) throws CommandException {
      return Stream.empty();
   }

   @Override
   public void execute(String arg0_m796331bd2e7b2698, IArgConsumer arg1_m796331bd2e7b2698) throws CommandException {
      ICustomGoalProcess local3_1_m796331bd2e7b2698 = this.baritone.getCustomGoalProcess();
      arg1_m796331bd2e7b2698.requireMax(0);
      BaritoneAPI.getProvider().getWorldScanner().repack(this.ctx);
      local3_1_m796331bd2e7b2698.path();
      this.logDirect("Now pathing");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("The path command tells Baritone to head towards the current goal.", "", "Usage:", "> path - Start the pathing.");
   }

   @Override
   public String getShortDesc() {
      return "Start heading towards the goal";
   }
}
