package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.core.Direction;

public enum ForDirection implements IDatatypeFor<Direction> {
   INSTANCE;

   public Direction get(IDatatypeContext arg0_m56c88e3889c2ab7b) throws CommandException {
      return Direction.valueOf(arg0_m56c88e3889c2ab7b.getConsumer().getString().toUpperCase(Locale.US));
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m0cdc0d712d35a533) throws CommandException {
      return new TabCompleteHelper()
         .append(Stream.of(Direction.values()).map(Direction::getName).map(String::toLowerCase))
         .filterPrefix(arg0_m0cdc0d712d35a533.getConsumer().getString())
         .stream();
   }
}
