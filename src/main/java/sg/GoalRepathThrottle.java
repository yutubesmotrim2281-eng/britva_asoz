package sg;

public final class GoalRepathThrottle {
   public static final int REPATH_INTERVAL_TICKS = 20;
   private boolean hasGoal;
   private int lastX;
   private int lastY;
   private int lastZ;
   private long lastUpdateTick;
   private static final long INITIAL_UPDATE_TICK = -1000L;
   private static final long MIN_REPATH_TICKS = 20L;

   public void recordGoal(int x, int y, int z, long tick) {
      this.hasGoal = true;
      this.lastX = x;
      this.lastY = y;
      this.lastZ = z;
      this.lastUpdateTick = tick;
   }

   public boolean shouldRepath(
      int x, int y, int z, long tick
   ) {
      return !this.hasGoal
         || x != this.lastX
         || y != this.lastY
         || z != this.lastZ
         || tick - this.lastUpdateTick >= MIN_REPATH_TICKS;
   }

   public void reset() {
      this.hasGoal = false;
   }

   public GoalRepathThrottle() {
      this.lastUpdateTick = INITIAL_UPDATE_TICK;
   }
}
