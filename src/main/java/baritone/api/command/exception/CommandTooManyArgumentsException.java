package baritone.api.command.exception;

public class CommandTooManyArgumentsException extends CommandErrorMessageException {
   public CommandTooManyArgumentsException(int arg0_m6e839f36e2148b72) {
      super(String.format("Too many arguments (expected at most %d)", arg0_m6e839f36e2148b72));
   }
}
