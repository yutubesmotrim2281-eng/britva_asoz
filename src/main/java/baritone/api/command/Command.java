package baritone.api.command;

import baritone.api.IBaritone;
import baritone.api.utils.IPlayerContext;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class Command implements ICommand {
   protected IBaritone baritone;
   protected IPlayerContext ctx;
   protected final List<String> names;

   @Override
   public final List<String> getNames() {
      return this.names;
   }

   protected Command(IBaritone arg0_m0b53e741f2af982c, String... arg1_m0b53e741f2af982c) {
      this.names = Collections.unmodifiableList(
         Stream.of(arg1_m0b53e741f2af982c).map(arg0_me5bba34966cdc7c4 -> arg0_me5bba34966cdc7c4.toLowerCase(Locale.US)).collect(Collectors.toList())
      );
      this.baritone = arg0_m0b53e741f2af982c;
      this.ctx = arg0_m0b53e741f2af982c.getPlayerContext();
   }
}
