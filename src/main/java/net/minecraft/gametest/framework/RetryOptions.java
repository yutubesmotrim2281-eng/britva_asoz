package net.minecraft.gametest.framework;

public record RetryOptions(int numberOfTries, boolean haltOnFailure) {
   private static final RetryOptions NO_RETRIES = new RetryOptions(1, true);

   public static RetryOptions noRetries() {
      return NO_RETRIES;
   }

   public boolean hasTriesLeft(int arg0_m9d41184a2dfe4da7, int arg1_m9d41184a2dfe4da7) {
      boolean local3_3_m9d41184a2dfe4da7 = arg0_m9d41184a2dfe4da7 != arg1_m9d41184a2dfe4da7;
      boolean local4_7_m9d41184a2dfe4da7 = this.unlimitedTries() || arg0_m9d41184a2dfe4da7 < this.numberOfTries;
      return local4_7_m9d41184a2dfe4da7 && (!local3_3_m9d41184a2dfe4da7 || !this.haltOnFailure);
   }

   public boolean hasRetries() {
      return this.numberOfTries != 1;
   }

   public boolean unlimitedTries() {
      return this.numberOfTries < 1;
   }
}
