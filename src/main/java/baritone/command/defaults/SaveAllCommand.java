package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class SaveAllCommand extends Command {
   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("The saveall command saves Baritone's world cache.", "", "Usage:", "> saveall");
   }

   @Override
   public String getShortDesc() {
      return "Saves Baritone's cache for this world";
   }

   public SaveAllCommand(IBaritone arg0_m29ae53e5bddc100c) {
      super(arg0_m29ae53e5bddc100c, "saveall");
   }

   @Override
   public Stream<String> tabComplete(String arg0_mfd494aa99bfc5b1f, IArgConsumer arg1_mfd494aa99bfc5b1f) {
      return Stream.empty();
   }

   @Override
   public void execute(String arg0_m94af0753e2b12b83, IArgConsumer arg1_m94af0753e2b12b83) throws CommandException {
      arg1_m94af0753e2b12b83.requireMax(0);
      this.ctx.worldData().getCachedWorld().save();
      this.logDirect("Saved");
   }
}
