package sg;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.world.phys.Vec3;

public final class ServerEventChatParser {
   private static final Pattern EVENT_HEADER_PATTERN = Pattern.compile(sg.ServerEventChatParser.EVENT_HEADER_REGEX);
   private static final Pattern NEXT_EVENT_PATTERN = Pattern.compile(sg.ServerEventChatParser.NEXT_EVENT_REGEX);
   private static final Pattern COORDINATES_PATTERN = Pattern.compile(sg.ServerEventChatParser.COORDINATES_REGEX);
   private static final Pattern MINUTES_PATTERN = Pattern.compile(sg.ServerEventChatParser.MINUTES_REGEX);
   private static final Pattern SECONDS_PATTERN = Pattern.compile(sg.ServerEventChatParser.SECONDS_REGEX);
   private static final String NEXT_EVENT_LABEL = "До следующего ивента";
   private static final long MISSING_NEXT_EVENT_TIME = -1L;
   private static final long SECONDS_PER_MINUTE = 60L;
   private static final long MISSING_DURATION = -1L;
   private static final String EVENT_HEADER_REGEX = "^\\[\\d+]\\s*(.+?):\\s*$";
   private static final String NEXT_EVENT_REGEX = "\\[\\d+]\\s*До следующего ивента:\\s*(.+)";
   private static final String COORDINATES_REGEX = "Координаты:\\s*\\[\\s*(-?\\d+)\\s+(-?\\d+)\\s+(-?\\d+)\\s*]";
   private static final String MINUTES_REGEX = "(\\d+)\\s*мин";
   private static final String SECONDS_REGEX = "(\\d+)\\s*сек";

   public static sg.ServerEventChatParser.Kind parseKind(String message) {
      Matcher headerMatcher = EVENT_HEADER_PATTERN.matcher(message);
      if (!headerMatcher.matches()) {
         return null;
      }

      String headerName = headerMatcher.group(1);

      for (sg.ServerEventChatParser.Kind kind : sg.ServerEventChatParser.Kind.values()) {
         if (headerName.contains(kind.headerName)) {
            return kind;
         }
      }

      return null;
   }

   public static Vec3 parseCoordinates(String message) {
      Matcher coordinatesMatcher = COORDINATES_PATTERN.matcher(message);
      return !coordinatesMatcher.find()
         ? null
         : new Vec3(
            Integer.parseInt(coordinatesMatcher.group(1)),
            Integer.parseInt(coordinatesMatcher.group(2)),
            Integer.parseInt(coordinatesMatcher.group(3))
         );
   }

   private ServerEventChatParser() {
   }

   public static boolean isEventHeader(String message) {
      return EVENT_HEADER_PATTERN.matcher(message).matches() && !message.contains(NEXT_EVENT_LABEL);
   }

   public static long parseNextEventSeconds(String message) {
      Matcher nextEventMatcher = NEXT_EVENT_PATTERN.matcher(message);
      return nextEventMatcher.find() ? parseDurationSeconds(nextEventMatcher.group(1)) : MISSING_NEXT_EVENT_TIME;
   }

   public static long parseDurationSeconds(String text) {
      long durationSeconds = 0L;
      boolean hasDuration = false;
      Matcher durationMatcher = MINUTES_PATTERN.matcher(text);
      if (durationMatcher.find()) {
         durationSeconds += Long.parseLong(durationMatcher.group(1)) * SECONDS_PER_MINUTE;
         hasDuration = true;
      }

      durationMatcher = SECONDS_PATTERN.matcher(text);
      if (durationMatcher.find()) {
         durationSeconds += Long.parseLong(durationMatcher.group(1));
         hasDuration = true;
      }

      return hasDuration ? durationSeconds : MISSING_DURATION;
   }

   public enum Kind {
      METEOR("Метеоритный дождь", "Метеорит"),
      BEACON("Маяк убийца", "Маяк");

      public final String headerName;
      public final String shortName;

      Kind(String headerName, String shortName) {
         this.headerName = headerName;
         this.shortName = shortName;
      }
   }
}
