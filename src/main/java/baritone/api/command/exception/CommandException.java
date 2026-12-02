package baritone.api.command.exception;

public abstract class CommandException extends Exception implements ICommandException {
   protected CommandException(String arg0_m66edbb83f5be63d7) {
      super(arg0_m66edbb83f5be63d7);
   }

   protected CommandException(String arg0_mcf367f9dcc3c8385, Throwable arg1_mcf367f9dcc3c8385) {
      super(arg0_mcf367f9dcc3c8385, arg1_mcf367f9dcc3c8385);
   }
}
