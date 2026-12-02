package baritone.api.pathing.movement;

public enum MovementStatus {
   PREPPING(false),
   WAITING(false),
   RUNNING(false),
   SUCCESS(true),
   UNREACHABLE(true),
   FAILED(true),
   CANCELED(true);

   private final boolean complete;

   MovementStatus(boolean arg2_m2a18dc1690e0ab3b) {
      this.complete = arg2_m2a18dc1690e0ab3b;
   }

   public final boolean isComplete() {
      return this.complete;
   }
}
