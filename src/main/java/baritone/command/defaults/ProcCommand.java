package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.pathing.calc.IPathingControlManager;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.PathingCommand;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ProcCommand extends Command {
   public ProcCommand(IBaritone arg0_m8ebca25d8dab521b) {
      super(arg0_m8ebca25d8dab521b, "proc");
   }

   @Override
   public void execute(String arg0_m5aed92d52df450af, IArgConsumer arg1_m5aed92d52df450af) throws CommandException {
      arg1_m5aed92d52df450af.requireMax(0);
      IPathingControlManager local3_1_m5aed92d52df450af = this.baritone.getPathingControlManager();
      IBaritoneProcess local4_2_m5aed92d52df450af = local3_1_m5aed92d52df450af.mostRecentInControl().orElse(null);
      if (local4_2_m5aed92d52df450af == null) {
         throw new CommandInvalidStateException("No process in control");
      }

      this.logDirect(
         String.format(
            "Class: %s\nPriority: %f\nTemporary: %b\nDisplay name: %s\nLast command: %s",
            local4_2_m5aed92d52df450af.getClass().getTypeName(),
            local4_2_m5aed92d52df450af.priority(),
            local4_2_m5aed92d52df450af.isTemporary(),
            local4_2_m5aed92d52df450af.displayName(),
            local3_1_m5aed92d52df450af.mostRecentCommand().map(PathingCommand::toString).orElse("None")
         )
      );
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The proc command provides miscellaneous information about the process currently controlling Baritone.",
         "",
         "You are not expected to understand this if you aren't familiar with how Baritone works.",
         "",
         "Usage:",
         "> proc - View process information, if present"
      );
   }

   @Override
   public String getShortDesc() {
      return "View process state information";
   }

   @Override
   public Stream<String> tabComplete(String arg0_mab8b18ada8df29db, IArgConsumer arg1_mab8b18ada8df29db) {
      return Stream.empty();
   }
}
