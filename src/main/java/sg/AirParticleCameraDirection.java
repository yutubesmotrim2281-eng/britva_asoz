package sg;

public enum AirParticleCameraDirection {
   TOWARD("К игроку"),
   AWAY("От игрока"),
   LEFT("Влево"),
   RIGHT("Вправо"),
   ORBIT("По кругу");

   private static final sg.AirParticleCameraDirection[] VALUES_CACHE = values();
   private final String displayName;

   AirParticleCameraDirection(String displayName) {
      this.displayName = displayName;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public static sg.AirParticleCameraDirection fromDisplayName(String input) {
      for (sg.AirParticleCameraDirection candidate : VALUES_CACHE) {
         if (candidate.displayName.equals(input)) {
            return candidate;
         }
      }

      return TOWARD;
   }
}
