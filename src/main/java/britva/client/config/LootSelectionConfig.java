package britva.client.config;

import britva.client.api.MinecraftAccess;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import sg.LootItemCatalog;
import sg.ClientConsoleLog;
import sg.VolcanoLootCatalog;

public final class LootSelectionConfig implements MinecraftAccess {
   private static LootSelectionConfig LOOT_INSTANCE;
   private static LootSelectionConfig VB_LOOT_INSTANCE;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private final File file;
   private final Predicate<String> defaultEnabled;
   private final Supplier<List<sg.LootItemCatalog.Entry>> catalogSupplier;
   private int revision;
   private final Map<String, Boolean> overrides = new HashMap<>();
   private static final String LOOT_FILE_NAME = "loot.json";
   private static final String VB_LOOT_FILE_NAME = "vbloot.json";

   public static LootSelectionConfig getLootConfig() {
      if (LOOT_INSTANCE == null) {
         LOOT_INSTANCE = new LootSelectionConfig(LOOT_FILE_NAME, sg.LootItemCatalog::isDefaultEnabled, sg.LootItemCatalog::entries);
      }

      return LOOT_INSTANCE;
   }

   public int countEnabled() {
      int count = 0;

      for (sg.LootItemCatalog.Entry entry : this.catalogSupplier.get()) {
         if (this.isEnabled(entry.id())) {
            count++;
         }
      }

      return count;
   }

   public void setAllEnabled(boolean enabled) {
      for (sg.LootItemCatalog.Entry entry : this.catalogSupplier.get()) {
         if (enabled == entry.on()) {
            this.overrides.remove(entry.id());
         } else {
            this.overrides.put(entry.id(), enabled);
         }
      }

      this.revision++;
      this.save();
   }

   public int getRevision() {
      return this.revision;
   }

   public void reset() {
      this.overrides.clear();
      this.revision++;
      this.save();
   }

   public void save() {
      try {
         JsonObject json = new JsonObject();
         this.overrides.forEach(json::addProperty);
         if (!this.file.getParentFile().exists() && !this.file.getParentFile().mkdirs()) {
            return;
         }

         Files.writeString(this.file.toPath(), this.gson.toJson(json));
      } catch (Exception saveFailure) {
         sg.ClientConsoleLog.error("loot config save error: " + saveFailure);
      }
   }

   private LootSelectionConfig(
      String fileName, Predicate<String> defaultEnabled, Supplier<List<sg.LootItemCatalog.Entry>> catalogSupplier
   ) {
      this.file = new File(clientDirectory, fileName);
      this.defaultEnabled = defaultEnabled;
      this.catalogSupplier = catalogSupplier;
      this.load();
   }

   public boolean isEnabled(String id) {
      Boolean overrideValue = this.overrides.get(id);
      return overrideValue != null ? overrideValue : this.defaultEnabled.test(id);
   }

   public void toggle(String id) {
      this.setEnabled(id, !this.isEnabled(id));
   }

   private void load() {
      try {
         if (!this.file.exists()) {
            return;
         }

         JsonObject json = JsonParser.parseString(Files.readString(this.file.toPath())).getAsJsonObject();

         for (String id : json.keySet()) {
            this.overrides.put(id, json.get(id).getAsBoolean());
         }
      } catch (Exception loadFailure) {
         sg.ClientConsoleLog.error("loot config load error: " + loadFailure);
      }
   }

   public void setEnabled(String id, boolean enabled) {
      boolean defaultValue = this.defaultEnabled.test(id);
      if (enabled == defaultValue) {
         this.overrides.remove(id);
      } else {
         this.overrides.put(id, enabled);
      }

      this.revision++;
      this.save();
   }

   public static LootSelectionConfig getVbLootConfig() {
      if (VB_LOOT_INSTANCE == null) {
         VB_LOOT_INSTANCE = new LootSelectionConfig(VB_LOOT_FILE_NAME, sg.VolcanoLootCatalog::defaultEnabled, sg.VolcanoLootCatalog::entries);
      }

      return VB_LOOT_INSTANCE;
   }

   public boolean isDefault() {
      return this.overrides.isEmpty();
   }
}
