package baritone.api.command.exception;

import baritone.api.command.argument.ICommandArgument;

public abstract class CommandInvalidArgumentException extends CommandErrorMessageException {
   public final ICommandArgument arg;

   private static String formatMessage(ICommandArgument arg0_m0d86c3872663e1c1, String arg1_m0d86c3872663e1c1) {
      return String.format(
         "Error at argument #%s: %s",
         arg0_m0d86c3872663e1c1.getIndex() == -1 ? "<unknown>" : Integer.toString(arg0_m0d86c3872663e1c1.getIndex() + 1),
         arg1_m0d86c3872663e1c1
      );
   }

   protected CommandInvalidArgumentException(ICommandArgument arg0_m6ecfe0696c4f4b7d, String arg1_m6ecfe0696c4f4b7d, Throwable arg2_m6ecfe0696c4f4b7d) {
      super(formatMessage(arg0_m6ecfe0696c4f4b7d, arg1_m6ecfe0696c4f4b7d), arg2_m6ecfe0696c4f4b7d);
      this.arg = arg0_m6ecfe0696c4f4b7d;
   }

   protected CommandInvalidArgumentException(ICommandArgument arg0_m6b400402211ffdce, String arg1_m6b400402211ffdce) {
      super(formatMessage(arg0_m6b400402211ffdce, arg1_m6b400402211ffdce));
      this.arg = arg0_m6b400402211ffdce;
   }
}
