package sg;

public enum AirParticleSpawnDirection {
   UP("Вверх"),
   DOWN("Вниз"),
   RANDOM("Случайно"),
   CAMERA("По камере");

   private static final sg.AirParticleSpawnDirection[] VALUES_CACHE = values();
   private final String displayName;

   AirParticleSpawnDirection(String displayName) {
      this.displayName = displayName;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public static sg.AirParticleSpawnDirection fromDisplayName(String input) {
      for (sg.AirParticleSpawnDirection candidate : VALUES_CACHE) {
         if (candidate.displayName.equals(input)) {
            return candidate;
         }
      }

      return RANDOM;
   }
}
