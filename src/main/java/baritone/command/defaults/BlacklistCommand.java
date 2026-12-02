package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.process.IGetToBlockProcess;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class BlacklistCommand extends Command {
   @Override
   public void execute(String arg0_m4ebc35a025b87e5d, IArgConsumer arg1_m4ebc35a025b87e5d) throws CommandException {
      arg1_m4ebc35a025b87e5d.requireMax(0);
      IGetToBlockProcess local3_1_m4ebc35a025b87e5d = this.baritone.getGetToBlockProcess();
      if (!local3_1_m4ebc35a025b87e5d.isActive()) {
         throw new CommandInvalidStateException("GetToBlockProcess is not currently active");
      }

      if (local3_1_m4ebc35a025b87e5d.blacklistClosest()) {
         this.logDirect("Blacklisted closest instances");
      } else {
         throw new CommandInvalidStateException("No known locations, unable to blacklist");
      }
   }

   @Override
   public Stream<String> tabComplete(String arg0_m014b5b50af1322ea, IArgConsumer arg1_m014b5b50af1322ea) {
      return Stream.empty();
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "While going to a block this command blacklists the closest block so that Baritone won't attempt to get to it.", "", "Usage:", "> blacklist"
      );
   }

   @Override
   public String getShortDesc() {
      return "Blacklist closest block";
   }

   public BlacklistCommand(IBaritone arg0_m4c2d3bac21c391fe) {
      super(arg0_m4c2d3bac21c391fe, "blacklist");
   }
}
