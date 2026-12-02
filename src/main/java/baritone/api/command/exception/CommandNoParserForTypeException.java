package baritone.api.command.exception;

public class CommandNoParserForTypeException extends CommandUnhandledException {
   public CommandNoParserForTypeException(Class<?> arg0_me5801b1f0fa82efb) {
      super(String.format("Could not find a handler for type %s", arg0_me5801b1f0fa82efb.getSimpleName()));
   }
}
