package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ForceCancelCommand extends Command {
   @Override
   public Stream<String> tabComplete(String arg0_me0b5284d8ead136c, IArgConsumer arg1_me0b5284d8ead136c) {
      return Stream.empty();
   }

   public ForceCancelCommand(IBaritone arg0_m8ba762aa0a6a0e66) {
      super(arg0_m8ba762aa0a6a0e66, "forcecancel");
   }

   @Override
   public String getShortDesc() {
      return "Force cancel";
   }

   @Override
   public void execute(String arg0_m1245be89f552b8f5, IArgConsumer arg1_m1245be89f552b8f5) throws CommandException {
      arg1_m1245be89f552b8f5.requireMax(0);
      IPathingBehavior local3_1_m1245be89f552b8f5 = this.baritone.getPathingBehavior();
      local3_1_m1245be89f552b8f5.cancelEverything();
      local3_1_m1245be89f552b8f5.forceCancel();
      this.logDirect("ok force canceled");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("Like cancel, but more forceful.", "", "Usage:", "> forcecancel");
   }
}
