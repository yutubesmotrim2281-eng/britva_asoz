package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.core.Direction;

public enum ForAxis implements IDatatypeFor<Direction.Axis> {
   INSTANCE;

   public Direction.Axis get(IDatatypeContext arg0_m6e1bd42f49e6225a) throws CommandException {
      return Direction.Axis.valueOf(arg0_m6e1bd42f49e6225a.getConsumer().getString().toUpperCase(Locale.US));
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_mdb679aa66af57f9e) throws CommandException {
      return new TabCompleteHelper()
         .append(Stream.of(Direction.Axis.values()).map(Direction.Axis::getName).map(String::toLowerCase))
         .filterPrefix(arg0_mdb679aa66af57f9e.getConsumer().getString())
         .stream();
   }
}
