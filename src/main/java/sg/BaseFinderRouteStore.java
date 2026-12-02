package sg;

import britva.client.api.MinecraftAccess;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public final class BaseFinderRouteStore {
   private static final Map<String, sg.BaseFinderRouteStore.Point> routes = new HashMap<>();
   private static boolean loaded;
   private static final String FILE_NAME = "basefinder_route.json";
   private static final String READ_RING_KEY = "ring";
   private static final String READ_CORNER_KEY = "corner";
   private static final String READ_LEGS_KEY = "legs";
   private static final String READ_LAPS_KEY = "laps";
   private static final String CHECK_PHASE_KEY = "phase";
   private static final String READ_PHASE_KEY = "phase";
   private static final String DEFAULT_PHASE = "GO_CORNER";
   private static final String WRITE_RING_KEY = "ring";
   private static final String WRITE_CORNER_KEY = "corner";
   private static final String WRITE_LEGS_KEY = "legs";
   private static final String WRITE_LAPS_KEY = "laps";
   private static final String WRITE_PHASE_KEY = "phase";

   private static void save() {
      try {
         JsonObject root = new JsonObject();
         routes.forEach((serverKey, point) -> {
            JsonObject object = new JsonObject();
            object.addProperty(WRITE_RING_KEY, point.ringRadius());
            object.addProperty(WRITE_CORNER_KEY, point.cornerIndex());
            object.addProperty(WRITE_LEGS_KEY, point.legsDone());
            object.addProperty(WRITE_LAPS_KEY, point.lapsDone());
            object.addProperty(WRITE_PHASE_KEY, point.phase());
            root.add(serverKey, object);
         });
         File file = file();
         if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
         }

         Files.writeString(file.toPath(), root.toString(), StandardCharsets.UTF_8);
      } catch (Throwable saveFailure) {
      }
   }

   public static synchronized void put(String serverKey, sg.BaseFinderRouteStore.Point point) {
      load();
      routes.put(normalizeKey(serverKey), point);
      save();
   }

   private static String normalizeKey(String serverKey) {
      return serverKey == null ? "" : serverKey.toLowerCase();
   }

   private static void load() {
      if (!loaded) {
         loaded = true;

         try {
            File file = file();
            if (!file.isFile()) {
               return;
            }

            JsonElement root = JsonParser.parseString(Files.readString(file.toPath(), StandardCharsets.UTF_8));
            if (!root.isJsonObject()) {
               return;
            }

            for (Entry<String, JsonElement> entry : root.getAsJsonObject().entrySet()) {
               if (entry.getValue().isJsonObject()) {
                  JsonObject object = entry.getValue().getAsJsonObject();
                  routes.put(
                     entry.getKey(),
                     new sg.BaseFinderRouteStore.Point(
                        getIntOrZero(object, READ_RING_KEY),
                        getIntOrZero(object, READ_CORNER_KEY),
                        getIntOrZero(object, READ_LEGS_KEY),
                        getIntOrZero(object, READ_LAPS_KEY),
                        object.has(CHECK_PHASE_KEY) ? object.get(READ_PHASE_KEY).getAsString() : DEFAULT_PHASE
                     )
                  );
               }
            }
         } catch (Throwable loadFailure) {
         }
      }
   }

   public static synchronized sg.BaseFinderRouteStore.Point get(String serverKey) {
      load();
      return routes.get(normalizeKey(serverKey));
   }

   public static synchronized void remove(String serverKey) {
      load();
      if (routes.remove(normalizeKey(serverKey)) != null) {
         save();
      }
   }

   private static int getIntOrZero(JsonObject object, String key) {
      try {
         return object.has(key) ? object.get(key).getAsInt() : 0;
      } catch (Exception parseFailure) {
         return 0;
      }
   }

   private BaseFinderRouteStore() {
   }

   private static File file() {
      return new File(MinecraftAccess.clientDirectory, FILE_NAME);
   }

   public record Point(int ringRadius, int cornerIndex, int legsDone, int lapsDone, String phase) {
   }
}
