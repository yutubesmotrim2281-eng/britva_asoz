package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class VersionCommand extends Command {
   @Override
   public String getShortDesc() {
      return "View the Baritone version";
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The version command prints the version of Baritone you're currently running.", "", "Usage:", "> version - View version information, if present"
      );
   }

   public VersionCommand(IBaritone arg0_mbb1ec17a563b5195) {
      super(arg0_mbb1ec17a563b5195, "version");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m6708cad0f7afcb0f, IArgConsumer arg1_m6708cad0f7afcb0f) {
      return Stream.empty();
   }

   @Override
   public void execute(String arg0_m592e66150a87c909, IArgConsumer arg1_m592e66150a87c909) throws CommandException {
      arg1_m592e66150a87c909.requireMax(0);
      String local3_1_m592e66150a87c909 = this.getClass().getPackage().getImplementationVersion();
      if (local3_1_m592e66150a87c909 == null) {
         throw new CommandInvalidStateException("Null version (this is normal in a dev environment)");
      }

      this.logDirect(String.format("You are running Baritone v%s", local3_1_m592e66150a87c909));
   }
}
