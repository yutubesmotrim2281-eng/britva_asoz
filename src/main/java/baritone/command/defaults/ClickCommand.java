package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ClickCommand extends Command {
   public ClickCommand(IBaritone arg0_md5cecb9fd0ceda74) {
      super(arg0_md5cecb9fd0ceda74, "click");
   }

   @Override
   public void execute(String arg0_m06f6e6fe32f57fb1, IArgConsumer arg1_m06f6e6fe32f57fb1) throws CommandException {
      arg1_m06f6e6fe32f57fb1.requireMax(0);
      this.baritone.openClick();
      this.logDirect("aight dude");
   }

   @Override
   public Stream<String> tabComplete(String arg0_mc9ccd2ef1982569f, IArgConsumer arg1_mc9ccd2ef1982569f) {
      return Stream.empty();
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("Opens click dude", "", "Usage:", "> click");
   }

   @Override
   public String getShortDesc() {
      return "Open click";
   }
}
