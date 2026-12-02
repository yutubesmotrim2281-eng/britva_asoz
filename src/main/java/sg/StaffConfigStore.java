package sg;

import britva.client.api.MinecraftAccess;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.Generated;

public final class StaffConfigStore {
   private static final String NAME_KEY = "name";
   private static final String NOTE_KEY = "note";
   private static sg.StaffConfigStore instance;
   private final File file = new File(MinecraftAccess.clientDirectory, "staff" + File.separator + "staff.json");
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private List<sg.StaffConfigStore.Entry> entries = new ArrayList<>();
   private static final String WRITE_NAME_KEY = "name";
   private static final String WRITE_NOTE_KEY = "note";
   private static final String CHECK_NAME_KEY = "name";
   private static final String READ_NAME_KEY = "name";
   private static final String CHECK_NOTE_KEY = "note";
   private static final String READ_NOTE_KEY = "note";

   public boolean remove(String name) {
      boolean removed = this.entries.removeIf(entry -> entry.name.equalsIgnoreCase(name));
      if (removed) {
         this.save();
      }

      return removed;
   }

   public static sg.StaffConfigStore getInstance() {
      if (instance == null) {
         instance = new sg.StaffConfigStore();
      }

      return instance;
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   public void save() {
      File directory = this.file.getParentFile();
      if (directory != null && !directory.exists()) {
         directory.mkdirs();
      }

      try {
         JsonArray array = new JsonArray();

         for (sg.StaffConfigStore.Entry entry : this.entries) {
            JsonObject object = new JsonObject();
            object.addProperty(WRITE_NAME_KEY, entry.name);
            object.addProperty(WRITE_NOTE_KEY, entry.note == null ? "" : entry.note);
            array.add(object);
         }

         Files.writeString(this.file.toPath(), this.gson.toJson(array));
      } catch (Exception error) {
         sg.ClientConsoleLog.error("staff save error: " + error);
      }
   }

   @Generated
   public Gson getGson() {
      return this.gson;
   }

   public void put(String name, String note) {
      if (name != null && !name.isBlank()) {
         this.entries.removeIf(entry -> entry.name.equalsIgnoreCase(name));
         this.entries.add(new sg.StaffConfigStore.Entry(name, note == null ? "" : note));
         this.save();
      }
   }

   private static String firstStringValue(JsonObject object) {
      for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
         JsonElement value = entry.getValue();
         if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            return value.getAsString();
         }
      }

      return null;
   }

   public void load() {
      if (this.file.exists()) {
         try {
            JsonElement root = JsonParser.parseString(Files.readString(this.file.toPath()));
            if (!root.isJsonArray()) {
               return;
            }

            List<sg.StaffConfigStore.Entry> entries = new ArrayList<>();

            for (JsonElement element : root.getAsJsonArray()) {
               if (element.isJsonPrimitive()) {
                  String name = element.getAsString();
                  if (!name.isBlank()) {
                     entries.add(new sg.StaffConfigStore.Entry(name, ""));
                  }
               } else if (element.isJsonObject()) {
                  JsonObject object = element.getAsJsonObject();
                  String name = object.has(CHECK_NAME_KEY)
                     ? object.get(READ_NAME_KEY).getAsString()
                     : firstStringValue(object);
                  if (name != null && !name.isBlank()) {
                     String note = object.has(CHECK_NOTE_KEY) ? object.get(READ_NOTE_KEY).getAsString() : "";
                     entries.add(new sg.StaffConfigStore.Entry(name, note));
                  }
               }
            }

            this.entries = entries;
         } catch (Exception error) {
            sg.ClientConsoleLog.error("staff load error: " + error);
         }
      }
   }

   public void clear() {
      this.entries.clear();
      this.save();
   }

   @Generated
   public List<sg.StaffConfigStore.Entry> getEntries() {
      return this.entries;
   }

   private StaffConfigStore() {
      this.load();
   }

   public static final class Entry {
      private final String name;
      private final String note;

      @Generated
      public String getName() {
         return this.name;
      }

      @Generated
      public String getNote() {
         return this.note;
      }

      public Entry(String name, String note) {
         this.name = name;
         this.note = note == null ? "" : note;
      }
   }
}
