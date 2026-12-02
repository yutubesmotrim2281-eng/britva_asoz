package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class GcCommand extends Command {
   @Override
   public void execute(String arg0_me6ac026e8b62e5d6, IArgConsumer arg1_me6ac026e8b62e5d6) throws CommandException {
      arg1_me6ac026e8b62e5d6.requireMax(0);
      System.gc();
      this.logDirect("ok called System.gc()");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("Calls System.gc().", "", "Usage:", "> gc");
   }

   @Override
   public String getShortDesc() {
      return "Call System.gc()";
   }

   public GcCommand(IBaritone arg0_m5e8cd997d571cafc) {
      super(arg0_m5e8cd997d571cafc, "gc");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m87d4b6a143a36435, IArgConsumer arg1_m87d4b6a143a36435) {
      return Stream.empty();
   }
}
