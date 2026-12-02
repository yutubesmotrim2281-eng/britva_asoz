package sg;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;

public record ServerEvent(
   String server,
   String type,
   String id,
   String loot,
   sg.ServerEventPhase phase,
   long deadlineAt,
   boolean timed,
   Boolean located,
   sg.ServerEvent.EventLocation coords,
   String extra,
   String raw
) {
   private static final String KEY_SERVER = "server";
   private static final String KEY_EVENTS = "events";
   private static final String KEY_TYPE = "event-type";
   private static final String KEY_TIME = "time-seconds-left";
   private static final String KEY_LOCATED = "location-announced";
   private static final String KEY_PHASE = "phase";
   private static final String KEY_LOCATION = "location-event";
   private static final String KEY_ID = "id";
   private static final String KEY_LOOT = "loot";
   private static final String NO_LOOT = "null";
   private static final String[] ID_KEYS = new String[]{"id", "event-id", "eventId", "event", "event-name", "name"};
   public static final Comparator<sg.ServerEvent> ORDER = Comparator.<sg.ServerEvent>comparingInt(
         event -> event.phase == null ? 2 : event.phase.getSortPriority()
      )
      .thenComparingInt(event -> event.timed ? 0 : 1)
      .thenComparingLong(sg.ServerEvent::deadlineAt);

   public sg.ServerEventKind kind() {
      return sg.ServerEventKind.parse(this.id);
   }

   public String coordsText() {
      return this.coords == null ? "" : this.coords.toString();
   }

   public int phaseColor(int fallbackColor) {
      return this.phase == null ? fallbackColor : this.phase.getColor();
   }

   public int left() {
      return !this.timed ? -1 : (int)Math.max(0L, (this.deadlineAt - System.currentTimeMillis()) / 1000L);
   }

   public String location() {
      if (this.located == null) {
         return "";
      } else {
         return this.located ? "локация объявлена" : "локация не объявлена";
      }
   }

   private static void collect(JsonElement json, String serverFallback, List<sg.ServerEvent> events) {
      if (json != null && !json.isJsonNull()) {
         if (json.isJsonArray()) {
            json.getAsJsonArray()
               .forEach(element -> collect(element, serverFallback, events));
         } else if (json.isJsonObject()) {
            JsonObject jsonObject = json.getAsJsonObject();
            if (jsonObject.has("events")) {
               String serverName = string(jsonObject, "server");
               collect(
                  jsonObject.get("events"),
                  serverName.isEmpty() ? serverFallback : serverName,
                  events
               );
            } else {
               events.add(of(jsonObject, serverFallback));
            }
         }
      }
   }

   private static String loot(JsonObject json, Set<String> consumedKeys) {
      consumedKeys.add("loot");
      String loot = string(json, "loot");
      return loot.equalsIgnoreCase("null") ? "" : loot;
   }

   public String serverName() {
      return sg.AnarchyServerNames.displayName(this.server);
   }

   private static String findId(JsonObject json, Set<String> consumedKeys) {
      for (Entry<String, JsonElement> entry : json.entrySet()) {
         if (!consumedKeys.contains(entry.getKey()) && entry.getValue().isJsonPrimitive()) {
            String value = entry.getValue().getAsString();
            if (sg.ServerEventKind.isKnown(value)) {
               consumedKeys.add(entry.getKey());
               return value;
            }
         }
      }

      for (String key : ID_KEYS) {
         if (!consumedKeys.contains(key)
            && json.has(key)
            && json.get(key).isJsonPrimitive()) {
            String value = json.get(key).getAsString();
            if (!value.isBlank()) {
               consumedKeys.add(key);
               return value;
            }
         }
      }

      return "";
   }

   public String timerLabel() {
      if (this.phase == null) {
         return this.counting() ? "до появления" : "";
      } else {
         return !this.counting() ? "" : this.phase.getTimerLabel();
      }
   }

   public String title() {
      sg.ServerEventKind kind = this.kind();
      if (kind != null) {
         return kind.getDisplayName();
      } else {
         return !this.id.isEmpty() ? this.id : "Скоро событие";
      }
   }

   public static List<sg.ServerEvent> parse(JsonElement json) {
      List<sg.ServerEvent> events = new ArrayList<>();
      collect(json, "", events);
      events.sort(ORDER);
      return events;
   }

   private static sg.ServerEvent.EventLocation coords(JsonObject json) {
      if (json.has("location-event") && json.get("location-event").isJsonObject()) {
         JsonObject location = json.getAsJsonObject("location-event");
         return number(location, "x") && number(location, "z")
            ? new sg.ServerEvent.EventLocation(
               location.get("x").getAsInt(),
               number(location, "y") ? location.get("y").getAsInt() : 0,
               location.get("z").getAsInt()
            )
            : null;
      } else {
         return null;
      }
   }

   private static String string(JsonObject json, String key) {
      return json.has(key) && json.get(key).isJsonPrimitive()
         ? json.get(key).getAsString()
         : "";
   }

   public String clock() {
      if (!this.counting()) {
         return "";
      }

      int secondsLeft = this.left();
      return secondsLeft / 60 + ":" + (secondsLeft % 60 < 10 ? "0" : "") + secondsLeft % 60;
   }

   public sg.ServerEventLootTier lootLevel() {
      return sg.ServerEventLootTier.parse(this.loot);
   }

   public String lootName() {
      sg.ServerEventLootTier tier = this.lootLevel();
      if (tier != null) {
         return tier.getDisplayName();
      } else {
         return this.loot == null ? "" : this.loot;
      }
   }

   private static sg.ServerEvent of(JsonObject json, String serverFallback) {
      Set<String> consumedKeys = new HashSet<>(
         List.of("event-type", "time-seconds-left", "location-announced", "server", "phase", "location-event")
      );
      String eventType = string(json, "event-type");
      boolean timed = number(json, "time-seconds-left");
      long deadlineAt = timed
         ? System.currentTimeMillis() + json.get("time-seconds-left").getAsLong() * 1000L
         : 0L;
      Boolean located = null;
      if (json.has("location-announced") && json.get("location-announced").isJsonPrimitive()) {
         located = json.get("location-announced").getAsBoolean();
      }

      String id = findId(json, consumedKeys);
      String loot = loot(json, consumedKeys);
      sg.ServerEventPhase phase = sg.ServerEventPhase.parse(string(json, "phase"));
      sg.ServerEvent.EventLocation coords = coords(json);
      StringBuilder extra = new StringBuilder();

      for (Entry<String, JsonElement> entry : json.entrySet()) {
         if (!consumedKeys.contains(entry.getKey()) && !entry.getValue().isJsonNull()) {
            if (extra.length() > 0) {
               extra.append(" · ");
            }

            extra.append(entry.getKey())
               .append(": ")
               .append(sg.JsonDisplayFormatter.format(entry.getValue()));
         }
      }

      String serverName = string(json, "server");
      return new sg.ServerEvent(
         serverName.isEmpty() ? serverFallback : serverName,
         eventType,
         id,
         loot,
         phase,
         deadlineAt,
         timed,
         located,
         coords,
         extra.toString(),
         sg.JsonDisplayFormatter.format(json)
      );
   }

   public boolean counting() {
      return this.left() <= 0 ? false : this.phase == null || this.phase.isTimed();
   }

   private static void append(StringBuilder text, String part) {
      if (part != null && !part.isEmpty()) {
         if (text.length() > 0) {
            text.append(" · ");
         }

         text.append(part);
      }
   }

   public boolean unknown() {
      return this.id.isEmpty() && this.phase == null;
   }

   public String subtitle() {
      StringBuilder subtitle = new StringBuilder();
      append(subtitle, this.serverName());
      append(subtitle, this.lootName());
      append(subtitle, this.phase == null ? this.location() : this.phase.getDisplayName());
      append(subtitle, this.coordsText());
      append(subtitle, this.extra);
      return subtitle.toString();
   }

   public boolean hasCoords() {
      return this.coords != null;
   }

   private static boolean number(JsonObject json, String key) {
      return json.has(key)
         && json.get(key).isJsonPrimitive()
         && json.get(key).getAsJsonPrimitive().isNumber();
   }

   public record EventLocation(int x, int y, int z) {
      @Override
      public String toString() {
         return this.x + " " + this.y + " " + this.z;
      }
   }
}
