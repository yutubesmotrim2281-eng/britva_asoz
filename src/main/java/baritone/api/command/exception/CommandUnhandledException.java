package baritone.api.command.exception;

import baritone.api.command.ICommand;
import baritone.api.command.argument.ICommandArgument;
import baritone.api.utils.Helper;
import java.util.List;

public class CommandUnhandledException extends RuntimeException implements ICommandException {
   public CommandUnhandledException(String arg0_mc7fb16a9f17daf27) {
      super(arg0_mc7fb16a9f17daf27);
   }

   public CommandUnhandledException(Throwable arg0_m247ff598b8ff0c3c) {
      super(arg0_m247ff598b8ff0c3c);
   }

   @Override
   public void handle(ICommand arg0_m83bf2083981beda7, List<ICommandArgument> arg1_m83bf2083981beda7) {
      Helper.HELPER.logUnhandledException(this);
   }
}
