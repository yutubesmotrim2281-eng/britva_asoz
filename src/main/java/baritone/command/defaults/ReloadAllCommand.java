package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ReloadAllCommand extends Command {
   @Override
   public void execute(String arg0_m068786998a4a54da, IArgConsumer arg1_m068786998a4a54da) throws CommandException {
      arg1_m068786998a4a54da.requireMax(0);
      this.ctx.worldData().getCachedWorld().reloadAllFromDisk();
      this.logDirect("Reloaded");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("The reloadall command reloads Baritone's world cache.", "", "Usage:", "> reloadall");
   }

   @Override
   public String getShortDesc() {
      return "Reloads Baritone's cache for this world";
   }

   public ReloadAllCommand(IBaritone arg0_maca8bf29d792253f) {
      super(arg0_maca8bf29d792253f, "reloadall");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m44b429ac7405d694, IArgConsumer arg1_m44b429ac7405d694) {
      return Stream.empty();
   }
}
