package net.minecraft.gametest.framework;

class ExhaustedAttemptsException extends Throwable {
   public ExhaustedAttemptsException(int arg0_m57257f527f137470, int arg1_m57257f527f137470, GameTestInfo arg2_m57257f527f137470) {
      super(
         "Not enough successes: "
            + arg1_m57257f527f137470
            + " out of "
            + arg0_m57257f527f137470
            + " attempts. Required successes: "
            + arg2_m57257f527f137470.requiredSuccesses()
            + ". max attempts: "
            + arg2_m57257f527f137470.maxAttempts()
            + ".",
         arg2_m57257f527f137470.getError()
      );
   }
}
