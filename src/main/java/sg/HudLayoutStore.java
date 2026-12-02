package sg;

import britva.client.api.MinecraftAccess;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;

public class HudLayoutStore {
   private static final String POSITIONS_KEY = "positions";
   private static final String GROUPS_KEY = "groups";
   private static sg.HudLayoutStore instance;
   private final File file = new File(MinecraftAccess.clientDirectory, "drag" + File.separator + "drags.json");
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private Map<String, sg.HudLayoutStore.Position> positions = new HashMap<>();
   private List<sg.HudLayoutStore.HudGroup> groups = new ArrayList<>();
   private static final float PRESERVE_WIDTH = -1.0F;
   private static final float PRESERVE_HEIGHT = -1.0F;
   private static final String CHECK_POSITIONS_KEY = "positions";
   private static final String READ_POSITIONS_KEY = "positions";
   private static final String READ_GROUPS_KEY = "groups";

   public void setGroups(List<sg.HudLayoutStore.HudGroup> groups) {
      this.groups = new ArrayList<>(groups);
      this.save();
   }

   public void setPosition(
      String element, float x, float y, float width, float height
   ) {
      sg.HudLayoutStore.Position previous = this.positions.get(element);
      if (width < 0.0F || height < 0.0F) {
         width = previous == null ? 0.0F : previous.width;
         height = previous == null ? 0.0F : previous.height;
      }

      this.positions
         .put(element, new sg.HudLayoutStore.Position(x, y, width, height));
      this.save();
   }

   private HudLayoutStore() {
      this.load();
   }

   public void save() {
      if (!this.file.exists()) {
         this.file.getParentFile().mkdirs();
      }

      try {
         Files.writeString(this.file.toPath(), this.gson.toJson(new sg.HudLayoutStore.LayoutData(this.positions, this.groups)));
      } catch (IOException error) {
         sg.ClientConsoleLog.error("error: " + error);
      }
   }

   private void loadData(JsonObject root) {
      JsonElement positionsElement = root.get(READ_POSITIONS_KEY);
      JsonElement groupsElement = root.get(READ_GROUPS_KEY);
      Map<String, sg.HudLayoutStore.Position> loadedPositions = this.gson
         .fromJson(positionsElement, (new TypeToken<Map<String, sg.HudLayoutStore.Position>>() {}).getType());
      List<sg.HudLayoutStore.HudGroup> loadedGroups = this.gson
         .fromJson(groupsElement, (new TypeToken<List<sg.HudLayoutStore.HudGroup>>() {}).getType());
      if (loadedPositions != null) {
         this.positions = loadedPositions;
      }

      this.groups = loadedGroups == null ? new ArrayList<>() : loadedGroups;
   }

   public sg.HudLayoutStore.Position getPosition(String element) {
      return this.positions.get(element);
   }

   public void setPosition(String element, float x, float y) {
      this.setPosition(element, x, y, PRESERVE_WIDTH, PRESERVE_HEIGHT);
   }

   public void load() {
      if (this.file.exists()) {
         try {
            String json = Files.readString(this.file.toPath());
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (root.has(CHECK_POSITIONS_KEY)) {
               this.loadData(root);
            } else {
               this.positions = this.gson.fromJson(root, (new TypeToken<Map<String, sg.HudLayoutStore.Position>>() {}).getType());
            }
         } catch (Exception error) {
            sg.ClientConsoleLog.error("error: " + error);
         }
      }
   }

   public static sg.HudLayoutStore getInstance() {
      if (instance == null) {
         instance = new sg.HudLayoutStore();
      }

      return instance;
   }

   public List<sg.HudLayoutStore.HudGroup> getGroups() {
      return new ArrayList<>(this.groups);
   }

   private static class LayoutData {
      @SerializedName("positions")
      public Map<String, sg.HudLayoutStore.Position> positions;
      @SerializedName("groups")
      public List<sg.HudLayoutStore.HudGroup> groups;

      @Generated
      public LayoutData(Map<String, sg.HudLayoutStore.Position> positions, List<sg.HudLayoutStore.HudGroup> groups) {
         this.positions = positions;
         this.groups = groups;
      }
   }

   public static class HudGroup {
      @SerializedName("top")
      public String top;
      @SerializedName("bottom")
      public String bottom;
      @SerializedName("x")
      public Float x;
      @SerializedName("y")
      public Float y;

      @Generated
      public HudGroup(String top, String bottom, Float x, Float y) {
         this.top = top;
         this.bottom = bottom;
         this.x = x;
         this.y = y;
      }
   }

   public static class Position {
      @SerializedName("x")
      public float x;
      @SerializedName("y")
      public float y;
      @SerializedName("w")
      public float width;
      @SerializedName("h")
      public float height;

      public boolean hasSize() {
         return this.width > 0.0F && this.height > 0.0F;
      }

      public Position(float x, float y) {
         this(x, y, 0.0F, 0.0F);
      }

      public Position(float x, float y, float width, float height) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
      }
   }
}
