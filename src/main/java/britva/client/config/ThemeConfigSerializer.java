package britva.client.config;

import britva.client.api.MinecraftAccess;
import britva.client.ui.theme.ThemeManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Files;
import lombok.Generated;
import sg.ClientConsoleLog;

public final class ThemeConfigSerializer implements MinecraftAccess {
   private static final ThemeConfigSerializer INSTANCE = new ThemeConfigSerializer();
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private final File file;
   private static final String FILE_NAME = "themes.json";
   private static final String INDEX_PRESENT_KEY = "index";
   private static final String READ_INDEX_KEY = "index";
   private static final String CURRENT_PRESENT_KEY = "current";
   private static final String READ_CURRENT_KEY = "current";
   private static final String CUSTOM_PRESENT_KEY = "custom";
   private static final String READ_CUSTOM_KEY = "custom";
   private static final String WRITE_INDEX_KEY = "index";
   private static final String WRITE_CURRENT_KEY = "current";
   private static final String WRITE_CUSTOM_KEY = "custom";

   public ThemeConfigSerializer() {
      this.file = new File(clientDirectory, FILE_NAME);
   }

   @Generated
   public static ThemeConfigSerializer getInstance() {
      return INSTANCE;
   }

   public void load(ThemeManager themes) {
      if (!this.file.exists()) {
         this.save(themes);
      } else {
         try {
            JsonObject json = JsonParser.parseString(Files.readString(this.file.toPath())).getAsJsonObject();
            boolean indexRestored = false;
            if (json.has(INDEX_PRESENT_KEY)) {
               indexRestored = themes.restoreSelectedIndex(json.get(READ_INDEX_KEY).getAsInt());
            }

            if (!indexRestored && json.has(CURRENT_PRESENT_KEY)) {
               themes.restoreSelectedName(json.get(READ_CURRENT_KEY).getAsString());
            }

            if (json.has(CUSTOM_PRESENT_KEY)) {
               this.readPalette(themes.getCustomPalette().colors(), json.getAsJsonArray(READ_CUSTOM_KEY));
            }

            themes.validateSelection();
         } catch (Throwable loadFailure) {
            sg.ClientConsoleLog.error("theme config load error: " + loadFailure);
         }
      }
   }

   private void readPalette(int[] colors, JsonArray paletteJson) {
      for (int colorIndex = 0;
         colorIndex < colors.length && colorIndex < paletteJson.size();
         colorIndex++
      ) {
         colors[colorIndex] = paletteJson.get(colorIndex).getAsInt();
      }
   }

   public void save(ThemeManager themes) {
      try {
         JsonObject json = new JsonObject();
         int selectedIndex = themes.getSelectedIndex();
         if (selectedIndex >= -1) {
            json.addProperty(WRITE_INDEX_KEY, selectedIndex);
         }

         json.addProperty(WRITE_CURRENT_KEY, themes.getSelectedName());
         JsonArray paletteJson = new JsonArray();

         for (int color : themes.getCustomPalette().colors()) {
            paletteJson.add(color);
         }

         json.add(WRITE_CUSTOM_KEY, paletteJson);
         this.file.getParentFile().mkdirs();
         Files.writeString(this.file.toPath(), this.gson.toJson(json));
      } catch (Throwable saveFailure) {
         sg.ClientConsoleLog.error("theme config save error: " + saveFailure);
      }
   }
}
