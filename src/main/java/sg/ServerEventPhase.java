package sg;

import britva.client.render.ColorUtils;
import java.util.Locale;

public enum ServerEventPhase {
   WAITING("WAITING", "Ожидание", "ожидание", false, ColorUtils.rgb(148, 163, 184)),
   STARTING("STARTING", "Запускается", "до старта", true, ColorUtils.rgb(34, 211, 238)),
   ACTIVATING("ACTIVATING", "Активация", "до активации", true, ColorUtils.rgb(250, 204, 21)),
   RUNNING("RUNNING", "Идёт", "до завершения", true, ColorUtils.rgb(34, 197, 94)),
   OPENED("OPENED", "Открыт", "до исчезновения", true, ColorUtils.rgb(251, 146, 60)),
   LOOTING("LOOTING", "Лут готов", "до исчезновения", true, ColorUtils.rgb(250, 204, 21)),
   CLOSED("CLOSED", "Завершён", "завершён", false, ColorUtils.rgb(100, 116, 139));

   private final String wireKey;
   private final String displayName;
   private final String timerLabel;
   private final boolean timed;
   private final int color;

   ServerEventPhase(
      String wireKey, String displayName, String timerLabel, boolean timed, int color
   ) {
      this.wireKey = wireKey;
      this.displayName = displayName;
      this.timerLabel = timerLabel;
      this.timed = timed;
      this.color = color;
   }

   public String getWireKey() {
      return this.wireKey;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getTimerLabel() {
      return this.timerLabel;
   }

   public boolean isTimed() {
      return this.timed;
   }

   public int getColor() {
      return this.color;
   }

   public int getSortPriority() {
      return switch (this) {
         case WAITING -> 3;
         case STARTING, ACTIVATING, RUNNING -> 2;
         case OPENED -> 1;
         case LOOTING -> 0;
         case CLOSED -> 4;
      };
   }

   public static sg.ServerEventPhase parse(String input) {
      if (input != null && !input.isBlank()) {
         String normalized = input.toUpperCase(Locale.ROOT).replace("-", "_").replace(" ", "_");

         for (sg.ServerEventPhase candidate : values()) {
            if (candidate.wireKey.equals(normalized)) {
               return candidate;
            }
         }

         return null;
      } else {
         return null;
      }
   }
}
