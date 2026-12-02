package sg;

public enum MenuWorldTimeOfDay {
   MORNING("Утро", 1000L),
   DAY("День", 6000L),
   EVENING("Вечер", 12300L),
   NIGHT("Ночь", 18000L);

   private static final long TICKS_PER_DAY = 24000L;
   private final String displayName;
   final long ticks;

   MenuWorldTimeOfDay(String displayName, long ticks) {
      this.displayName = displayName;
      this.ticks = ticks;
   }

   public String displayName() {
      return this.displayName;
   }

   static sg.MenuWorldTimeOfDay nearest(long ticks) {
      long dayTicks = Math.floorMod(ticks, 24000L);
      sg.MenuWorldTimeOfDay nearestTime = MORNING;
      long smallestDistance = Long.MAX_VALUE;

      for (sg.MenuWorldTimeOfDay candidateTime : values()) {
         long distance = Math.abs(candidateTime.ticks - dayTicks);
         distance = Math.min(distance, 24000L - distance);
         if (distance < smallestDistance) {
            smallestDistance = distance;
            nearestTime = candidateTime;
         }
      }

      return nearestTime;
   }
}
