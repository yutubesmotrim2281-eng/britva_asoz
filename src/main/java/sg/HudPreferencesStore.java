package sg;

import britva.client.api.MinecraftAccess;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;

public final class HudPreferencesStore {
   private static final String ELEMENTS_KEY = "elements";
   private static final String SCALE_KEY = "scale";
   private static final String OPTIONS_KEY = "options";
   private static final long SAVE_INTERVAL_MS = 500L;
   private static sg.HudPreferencesStore instance;
   private final File file = new File(MinecraftAccess.clientDirectory, "drag" + File.separator + "hud_prefs.json");
   private final Map<String, Float> scales = new HashMap<>();
   private final Map<String, Map<String, Boolean>> options = new HashMap<>();
   private boolean dirty;
   private long lastSaveMillis;
   private static final float MIN_SCALE = 0.5F;
   private static final float DEFAULT_SCALE_THRESHOLD = 1.0E-4F;
   private static final long SAVE_THROTTLE_MS = 500L;
   private static final String WRITE_SCALE_KEY = "scale";
   private static final String WRITE_OPTIONS_KEY = "options";
   private static final String WRITE_ELEMENTS_KEY = "elements";
   private static final String CHECK_ELEMENTS_KEY = "elements";
   private static final String READ_ELEMENTS_KEY = "elements";
   private static final String CHECK_SCALE_KEY = "scale";
   private static final String READ_SCALE_KEY = "scale";
   private static final String CHECK_OPTIONS_KEY = "options";
   private static final String CHECK_OPTIONS_TYPE_KEY = "options";
   private static final String READ_OPTIONS_KEY = "options";

   public void clear() {
      this.scales.clear();
      this.options.clear();
      this.dirty = true;
      this.save();
   }

   public void save() {
      if (this.dirty) {
         this.dirty = false;
         this.lastSaveMillis = System.currentTimeMillis();
         JsonObject root = new JsonObject();
         JsonObject elements = new JsonObject();
         Set<String> elementNames = new TreeSet<>(this.scales.keySet());
         elementNames.addAll(this.options.keySet());

         for (String elementName : elementNames) {
            JsonObject element = new JsonObject();
            Float scale = this.scales.get(elementName);
            if (scale != null) {
               element.addProperty(WRITE_SCALE_KEY, scale);
            }

            Map<String, Boolean> options = this.options.get(elementName);
            if (options != null && !options.isEmpty()) {
               JsonObject optionsObject = new JsonObject();

               for (Entry<String, Boolean> option : options.entrySet()) {
                  optionsObject.addProperty(option.getKey(), option.getValue());
               }

               element.add(WRITE_OPTIONS_KEY, optionsObject);
            }

            elements.add(elementName, element);
         }

         root.add(WRITE_ELEMENTS_KEY, elements);

         try {
            if (!this.file.exists()) {
               this.file.getParentFile().mkdirs();
            }

            Files.writeString(this.file.toPath(), new GsonBuilder().setPrettyPrinting().create().toJson(root));
         } catch (Exception error) {
            sg.ClientConsoleLog.error("hud prefs: " + error);
         }
      }
   }

   private void markDirty() {
      this.dirty = true;
      if (System.currentTimeMillis() - this.lastSaveMillis >= SAVE_THROTTLE_MS) {
         this.save();
      }
   }

   private HudPreferencesStore() {
      this.load();
   }

   public float getScale(String element) {
      Float scale = this.scales.get(element);
      return scale == null ? 1.0F : scale;
   }

   public void setOption(String element, String option, boolean value) {
      this.options.computeIfAbsent(element, missingElementName -> new HashMap<>()).put(option, value);
      this.markDirty();
      this.save();
   }

   public void setScale(String element, float scale) {
      float clampedScale = Math.max(MIN_SCALE, Math.min(2.0F, scale));
      if (Math.abs(clampedScale - 1.0F) < DEFAULT_SCALE_THRESHOLD) {
         this.scales.remove(element);
      } else {
         this.scales.put(element, clampedScale);
      }

      this.markDirty();
   }

   private void load() {
      if (this.file.exists()) {
         try {
            JsonObject root = JsonParser.parseString(Files.readString(this.file.toPath())).getAsJsonObject();
            if (!root.has(CHECK_ELEMENTS_KEY)) {
               return;
            }

            JsonObject elements = root.getAsJsonObject(READ_ELEMENTS_KEY);

            for (Entry<String, JsonElement> element : elements.entrySet()) {
               if (element.getValue().isJsonObject()) {
                  JsonObject preferences = element.getValue().getAsJsonObject();
                  if (preferences.has(CHECK_SCALE_KEY)) {
                     this.scales.put(element.getKey(), preferences.get(READ_SCALE_KEY).getAsFloat());
                  }

                  if (preferences.has(CHECK_OPTIONS_KEY) && preferences.get(CHECK_OPTIONS_TYPE_KEY).isJsonObject()) {
                     Map<String, Boolean> options = new HashMap<>();

                     for (Entry<String, JsonElement> option : preferences.getAsJsonObject(READ_OPTIONS_KEY).entrySet()) {
                        if (option.getValue().isJsonPrimitive()) {
                           options.put(option.getKey(), option.getValue().getAsBoolean());
                        }
                     }

                     this.options.put(element.getKey(), options);
                  }
               }
            }
         } catch (Exception error) {
            sg.ClientConsoleLog.error("hud prefs: " + error);
         }
      }
   }

   public static sg.HudPreferencesStore getInstance() {
      if (instance == null) {
         instance = new sg.HudPreferencesStore();
      }

      return instance;
   }

   public boolean getOption(String element, String option, boolean fallback) {
      Map<String, Boolean> options = this.options.get(element);
      Boolean value = options == null ? null : options.get(option);
      return value == null ? fallback : value;
   }
}
