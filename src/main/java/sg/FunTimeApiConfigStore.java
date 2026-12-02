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
import lombok.Generated;

public final class FunTimeApiConfigStore {
   private static final String TOKEN_KEY = "token";
   private static final String SCOPE_KEY = "scope";
   private static final String TYPE_KEY = "type";
   private static final String KINDS_KEY = "kinds";
   private static final String LOOTS_KEY = "loots";
   private static final String PHASES_KEY = "phases";
   private static sg.FunTimeApiConfigStore instance;
   private final File file = new File(MinecraftAccess.clientDirectory, "funtime" + File.separator + "api.json");
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private String token = "";
   private String scope = "";
   private String type = "";
   private List<String> kinds = new ArrayList<>();
   private List<String> loots = new ArrayList<>();
   private List<String> phases = new ArrayList<>();
   private static final String TOKEN_NOT_SET_LABEL = "не задан";
   private static final String SHORT_TOKEN_MASK_CHARACTER = "*";
   private static final String LONG_TOKEN_MASK_CHARACTER = "*";
   private static final String WRITE_TOKEN_KEY = "token";
   private static final String WRITE_SCOPE_KEY = "scope";
   private static final String WRITE_TYPE_KEY = "type";
   private static final String WRITE_KINDS_KEY = "kinds";
   private static final String WRITE_LOOTS_KEY = "loots";
   private static final String WRITE_PHASES_KEY = "phases";
   private static final String CHECK_TOKEN_KEY = "token";
   private static final String CHECK_TOKEN_TYPE_KEY = "token";
   private static final String READ_TOKEN_KEY = "token";
   private static final String CHECK_SCOPE_KEY = "scope";
   private static final String CHECK_SCOPE_TYPE_KEY = "scope";
   private static final String READ_SCOPE_KEY = "scope";
   private static final String CHECK_TYPE_KEY = "type";
   private static final String CHECK_TYPE_PRIMITIVE_KEY = "type";
   private static final String READ_TYPE_KEY = "type";
   private static final String READ_KINDS_KEY = "kinds";
   private static final String READ_LOOTS_KEY = "loots";
   private static final String READ_PHASES_KEY = "phases";

   @Generated
   public String getScope() {
      return this.scope;
   }

   private static List<String> readStringList(JsonObject object, String key) {
      List<String> values = new ArrayList<>();
      if (object.has(key) && object.get(key).isJsonArray()) {
         for (JsonElement element : object.getAsJsonArray(key)) {
            if (element.isJsonPrimitive()) {
               values.add(element.getAsString());
            }
         }

         return values;
      } else {
         return values;
      }
   }

   @Generated
   public String getType() {
      return this.type;
   }

   public static sg.FunTimeApiConfigStore getInstance() {
      if (instance == null) {
         instance = new sg.FunTimeApiConfigStore();
      }

      return instance;
   }

   public boolean hasToken() {
      return this.token != null && !this.token.isBlank();
   }

   @Generated
   public List<String> getPhases() {
      return this.phases;
   }

   public void setToken(String token) {
      this.token = token == null ? "" : token.trim();
      this.save();
   }

   public void save() {
      File directory = this.file.getParentFile();
      if (directory != null && !directory.exists()) {
         directory.mkdirs();
      }

      try {
         JsonObject object = new JsonObject();
         object.addProperty(WRITE_TOKEN_KEY, this.token == null ? "" : this.token);
         object.addProperty(WRITE_SCOPE_KEY, this.scope);
         object.addProperty(WRITE_TYPE_KEY, this.type);
         object.add(WRITE_KINDS_KEY, toJsonArray(this.kinds));
         object.add(WRITE_LOOTS_KEY, toJsonArray(this.loots));
         object.add(WRITE_PHASES_KEY, toJsonArray(this.phases));
         Files.writeString(this.file.toPath(), this.gson.toJson(object));
      } catch (Exception error) {
         sg.ClientConsoleLog.error("funtime api config save error: " + error);
      }
   }

   @Generated
   public List<String> getLoots() {
      return this.loots;
   }

   public void setCapabilities(
      String scope,
      String type,
      List<String> kinds,
      List<String> loots,
      List<String> phases
   ) {
      this.scope = scope == null ? "" : scope;
      this.type = type == null ? "" : type;
      this.kinds = kinds == null ? new ArrayList<>() : new ArrayList<>(kinds);
      this.loots = loots == null ? new ArrayList<>() : new ArrayList<>(loots);
      this.phases = phases == null ? new ArrayList<>() : new ArrayList<>(phases);
      this.save();
   }

   public String maskedToken() {
      if (!this.hasToken()) {
         return TOKEN_NOT_SET_LABEL;
      } else {
         return this.token.length() <= 8
            ? SHORT_TOKEN_MASK_CHARACTER.repeat(this.token.length())
            : this.token.substring(0, 4) + LONG_TOKEN_MASK_CHARACTER.repeat(this.token.length() - 8) + this.token.substring(this.token.length() - 4);
      }
   }

   private static JsonArray toJsonArray(List<String> values) {
      JsonArray array = new JsonArray();
      values.forEach(array::add);
      return array;
   }

   @Generated
   public Gson getGson() {
      return this.gson;
   }

   @Generated
   public String getToken() {
      return this.token;
   }

   public void load() {
      if (this.file.exists()) {
         try {
            JsonElement root = JsonParser.parseString(Files.readString(this.file.toPath()));
            if (!root.isJsonObject()) {
               return;
            }

            JsonObject object = root.getAsJsonObject();
            if (object.has(CHECK_TOKEN_KEY) && object.get(CHECK_TOKEN_TYPE_KEY).isJsonPrimitive()) {
               this.token = object.get(READ_TOKEN_KEY).getAsString();
            }

            if (object.has(CHECK_SCOPE_KEY) && object.get(CHECK_SCOPE_TYPE_KEY).isJsonPrimitive()) {
               this.scope = object.get(READ_SCOPE_KEY).getAsString();
            }

            if (object.has(CHECK_TYPE_KEY) && object.get(CHECK_TYPE_PRIMITIVE_KEY).isJsonPrimitive()) {
               this.type = object.get(READ_TYPE_KEY).getAsString();
            }

            this.kinds = readStringList(object, READ_KINDS_KEY);
            this.loots = readStringList(object, READ_LOOTS_KEY);
            this.phases = readStringList(object, READ_PHASES_KEY);
         } catch (Exception error) {
            sg.ClientConsoleLog.error("funtime api config load error: " + error);
         }
      }
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @Generated
   public List<String> getKinds() {
      return this.kinds;
   }

   private FunTimeApiConfigStore() {
      this.load();
   }
}
