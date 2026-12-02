package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class SchematicaCommand extends Command {
   @Override
   public Stream<String> tabComplete(String arg0_m1607d0f8741b7296, IArgConsumer arg1_m1607d0f8741b7296) {
      return Stream.empty();
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("Builds the schematic currently open in Schematica.", "", "Usage:", "> schematica");
   }

   @Override
   public void execute(String arg0_m409de4d5b534e58e, IArgConsumer arg1_m409de4d5b534e58e) throws CommandException {
      arg1_m409de4d5b534e58e.requireMax(0);
      this.baritone.getBuilderProcess().buildOpenSchematic();
   }

   public SchematicaCommand(IBaritone arg0_mdc206fbdce9491ac) {
      super(arg0_mdc206fbdce9491ac, "schematica");
   }

   @Override
   public String getShortDesc() {
      return "Builds the loaded schematic";
   }
}
