package baritone.command.defaults;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class RepackCommand extends Command {
   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("Repack chunks around you. This basically re-caches them.", "", "Usage:", "> repack - Repack chunks.");
   }

   public RepackCommand(IBaritone arg0_m762133214cd698b1) {
      super(arg0_m762133214cd698b1, "repack", "rescan");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m082f1cf604709801, IArgConsumer arg1_m082f1cf604709801) {
      return Stream.empty();
   }

   @Override
   public String getShortDesc() {
      return "Re-cache chunks";
   }

   @Override
   public void execute(String arg0_m592d22457a6f53a3, IArgConsumer arg1_m592d22457a6f53a3) throws CommandException {
      arg1_m592d22457a6f53a3.requireMax(0);
      this.logDirect(String.format("Queued %d chunks for repacking", BaritoneAPI.getProvider().getWorldScanner().repack(this.ctx)));
   }
}
