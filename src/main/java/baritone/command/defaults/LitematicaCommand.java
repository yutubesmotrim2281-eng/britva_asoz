package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class LitematicaCommand extends Command {
   @Override
   public String getShortDesc() {
      return "Builds the loaded schematic";
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("Build a schematic currently open in Litematica.", "", "Usage:", "> litematica", "> litematica <#>");
   }

   @Override
   public Stream<String> tabComplete(String arg0_mb3cf2eab9a88319d, IArgConsumer arg1_mb3cf2eab9a88319d) {
      return Stream.empty();
   }

   @Override
   public void execute(String arg0_mc7f3663d1f9ab2ff, IArgConsumer arg1_mc7f3663d1f9ab2ff) throws CommandException {
      arg1_mc7f3663d1f9ab2ff.requireMax(1);
      int local3_3_mc7f3663d1f9ab2ff = arg1_mc7f3663d1f9ab2ff.hasAny() ? arg1_mc7f3663d1f9ab2ff.getAs(Integer.class) - 1 : 0;
      this.baritone.getBuilderProcess().buildOpenLitematic(local3_3_mc7f3663d1f9ab2ff);
   }

   public LitematicaCommand(IBaritone arg0_mcb6671aab84dc285) {
      super(arg0_mcb6671aab84dc285, "litematica");
   }
}
