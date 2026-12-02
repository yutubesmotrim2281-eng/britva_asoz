package baritone.api.command.exception;

public class CommandNotEnoughArgumentsException extends CommandErrorMessageException {
   public CommandNotEnoughArgumentsException(int arg0_m695de4c820290012) {
      super(String.format("Not enough arguments (expected at least %d)", arg0_m695de4c820290012));
   }
}
