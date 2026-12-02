package baritone.api.process;

public interface IBaritoneProcess {
   double DEFAULT_PRIORITY = -1.0;

   PathingCommand onTick(boolean var1, boolean var2);

   default String displayName() {
      return !this.isActive() ? "INACTIVE" : this.displayName0();
   }

   default double priority() {
      return -1.0;
   }

   void onLostControl();

   String displayName0();

   boolean isActive();

   boolean isTemporary();
}
