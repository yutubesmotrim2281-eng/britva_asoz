package baritone.api.command.exception;

import baritone.api.command.ICommand;
import baritone.api.command.argument.ICommandArgument;
import baritone.api.utils.Helper;
import java.util.List;

public class CommandNotFoundException extends CommandException {
   public final String command;

   public CommandNotFoundException(String arg0_md2c4e631adbeee08) {
      super(String.format("Command not found: %s", arg0_md2c4e631adbeee08));
      this.command = arg0_md2c4e631adbeee08;
   }

   @Override
   public void handle(ICommand arg0_m6e8c4809324637eb, List<ICommandArgument> arg1_m6e8c4809324637eb) {
      Helper.HELPER.logDirect(this.getMessage());
   }
}
