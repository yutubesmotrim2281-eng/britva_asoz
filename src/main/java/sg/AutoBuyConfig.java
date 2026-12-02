package sg;

import britva.client.autobuy.AutoBuyItemRegistry;

import britva.client.api.MinecraftAccess;
import britva.client.autobuy.AutoBuyItem;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import lombok.Generated;

public class AutoBuyConfig {
   private static sg.AutoBuyConfig instance;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private Map<String, sg.AutoBuyConfig.ItemData> items = new HashMap<>();
   private static final String ENABLED_KEY_ALIAS = "enabled";
   private static final String PRICE_KEY_ALIAS = "price";
   private static final Map<String, String> legacyItemAliases = Map.of(sg.AutoBuyConfig.LEGACY_PLAYER_HEAD_NAME, sg.AutoBuyConfig.CURRENT_PLAYER_HEAD_NAME, sg.AutoBuyConfig.LEGACY_SPAWNER_NAME, sg.AutoBuyConfig.CURRENT_SPAWNER_NAME);
   private final Map<String, JsonElement> guiSettings = new HashMap<>();
   private String activeFilename;
   private static final String DEFAULT_FILENAME = "autobuy.json";
   private static final String LOAD_ITEMS_PRESENT_KEY = "items";
   private static final String LOAD_ITEMS_KEY = "items";
   private static final String LOAD_ENABLED_PRESENT_KEY = "enabled";
   private static final String LOAD_ENABLED_KEY = "enabled";
   private static final String LOAD_PRICE_PRESENT_KEY = "price";
   private static final String LOAD_PRICE_KEY = "price";
   private static final String LOAD_GUI_PRESENT_KEY = "guiSettings";
   private static final String LOAD_GUI_KEY = "guiSettings";
   private static final String ALTERNATE_PRESET_FILENAME = "pitux.json";
   private static final String DEFAULT_PRESET_FILENAME = "autobuy.json";
   private static final String PRESET_ENABLED_KEY = "enabled";
   private static final String PRESET_PRICE_KEY = "price";
   private static final String PRESET_ITEMS_KEY = "items";
   private static final String PRESET_GUI_KEY = "guiSettings";
   private static final String TRANSIENT_SEARCH_OPTION = "Search Item";
   private static final String TRANSIENT_VALUE_KEY = "value";
   private static final String TRANSIENT_BIND_PRESENT_KEY = "bind";
   private static final String TRANSIENT_BIND_KEY = "bind";
   private static final String ACTIVE_ENABLED_KEY = "enabled";
   private static final String ACTIVE_PRICE_KEY = "price";
   private static final String ACTIVE_ITEMS_KEY = "items";
   private static final String ACTIVE_GUI_KEY = "guiSettings";
   private static final String LEGACY_PLAYER_HEAD_NAME = "Голова игрока";
   private static final String CURRENT_PLAYER_HEAD_NAME = "Сфера Афины";
   private static final String LEGACY_SPAWNER_NAME = "Спавнер";
   private static final String CURRENT_SPAWNER_NAME = "Рассадник монстров";

   private File getActiveFile() {
      return new File(MinecraftAccess.clientDirectory, "autobuy" + File.separator + this.activeFilename);
   }

   private JsonElement stripTransientValue(JsonElement element, sg.BindableOption<?> option) {
      JsonObject storedOption = element != null && element.isJsonObject()
         ? element.getAsJsonObject().deepCopy()
         : new JsonObject();
      storedOption.remove(TRANSIENT_VALUE_KEY);
      if (option.hasBind() && !storedOption.has(TRANSIENT_BIND_PRESENT_KEY)) {
         storedOption.addProperty(TRANSIENT_BIND_KEY, option.getBind());
      }

      return storedOption;
   }

   public void loadDefault() {
      this.loadPreset(false);
   }

   public void loadOptions(sg.OptionPanel panel) {
      this.loadOptions(panel.getOptions());
   }

   public void saveActive() {
      File file = this.getActiveFile();

      try {
         JsonObject root = new JsonObject();
         JsonObject itemJson = new JsonObject();

         for (Entry<String, sg.AutoBuyConfig.ItemData> entry : this.items.entrySet()) {
            JsonObject item = new JsonObject();
            item.addProperty(ACTIVE_ENABLED_KEY, entry.getValue().enabled);
            item.addProperty(ACTIVE_PRICE_KEY, entry.getValue().price);
            itemJson.add(entry.getKey(), item);
         }

         root.add(ACTIVE_ITEMS_KEY, itemJson);
         JsonObject guiJson = new JsonObject();

         for (Entry<String, JsonElement> entry : this.guiSettings.entrySet()) {
            guiJson.add(entry.getKey(), entry.getValue());
         }

         root.add(ACTIVE_GUI_KEY, guiJson);
         file.getParentFile().mkdirs();
         Files.writeString(file.toPath(), this.gson.toJson(root));
      } catch (IOException writeError) {
         sg.ClientConsoleLog.error("Аб конфиг запись ошибко: " + writeError);
      }
   }

   private void captureOption(sg.BindableOption<?> option) {
      try {
         JsonElement optionJson = option.toJson();
         this.guiSettings
            .put(
               option.getName(),
               option.getName().equals(TRANSIENT_SEARCH_OPTION) ? this.stripTransientValue(optionJson, option) : optionJson
            );
      } catch (Exception optionSaveFailure) {
         sg.ClientConsoleLog.error("Set save error [" + option.getName() + "]: " + optionSaveFailure);
      }
   }

   public void loadPreset(boolean alternatePreset) {
      File presetFile = this.resolvePresetFile(alternatePreset);
      this.items.clear();
      this.guiSettings.clear();
      if (presetFile.exists()) {
         try {
            String presetText = Files.readString(presetFile.toPath());
            JsonObject presetRoot = JsonParser.parseString(presetText).getAsJsonObject();
            if (presetRoot.has(LOAD_ITEMS_PRESENT_KEY)) {
               JsonObject itemSettings = presetRoot.getAsJsonObject(LOAD_ITEMS_KEY);

               for (Entry<String, JsonElement> itemEntry : itemSettings.entrySet()) {
                  String itemName = itemEntry.getKey();
                  String currentAlias = legacyItemAliases.get(itemName);
                  if (currentAlias != null) {
                     if (itemSettings.has(currentAlias)) {
                        continue;
                     }

                     itemName = currentAlias;
                  }

                  JsonObject itemJson = itemEntry.getValue().getAsJsonObject();
                  sg.AutoBuyConfig.ItemData itemData = new sg.AutoBuyConfig.ItemData();
                  if (itemJson.has(LOAD_ENABLED_PRESENT_KEY)) {
                     itemData.enabled = itemJson.get(LOAD_ENABLED_KEY).getAsBoolean();
                  }

                  if (itemJson.has(LOAD_PRICE_PRESENT_KEY)) {
                     itemData.price = itemJson.get(LOAD_PRICE_KEY).getAsInt();
                  }

                  this.items.put(itemName, itemData);
               }
            }

            if (presetRoot.has(LOAD_GUI_PRESENT_KEY)) {
               JsonObject guiSettings = presetRoot.getAsJsonObject(LOAD_GUI_KEY);

               for (Entry<String, JsonElement> guiEntry : guiSettings.entrySet()) {
                  this.guiSettings.put(guiEntry.getKey(), guiEntry.getValue());
               }
            }
         } catch (Exception presetLoadFailure) {
            sg.ClientConsoleLog.error("Аб конфиг загрузко ошибко: " + presetLoadFailure);
         }
      }

      boolean addedMissingItems = false;

      for (AutoBuyItem registeredItem : AutoBuyItemRegistry.getItems()) {
         sg.AutoBuyConfig.ItemData savedItemData = this.items.get(registeredItem.getName());
         if (savedItemData != null) {
            registeredItem.setEnabledWithoutSaving(savedItemData.enabled);
            registeredItem.setPriceWithoutSaving(savedItemData.price);
         } else {
            this.items.put(registeredItem.getName(), new sg.AutoBuyConfig.ItemData(registeredItem.isEnabled(), registeredItem.getPrice()));
            addedMissingItems = true;
         }
      }

      if (addedMissingItems || !presetFile.exists()) {
         this.savePreset(alternatePreset);
      }
   }

   public static sg.AutoBuyConfig getInstance() {
      if (instance == null) {
         instance = new sg.AutoBuyConfig();
      }

      return instance;
   }

   public void saveOptions(sg.OptionPanel panel) {
      this.saveOptions(panel.getOptions());
   }

   public void openConfigDirectory() {
      try {
         File configDirectory = this.getActiveFile().getParentFile();
         if (!configDirectory.exists()) {
            configDirectory.mkdirs();
         }

         Runtime.getRuntime().exec("explorer.exe \"" + configDirectory.getAbsolutePath() + "\"");
      } catch (Exception openDirectoryFailure) {
         sg.ClientConsoleLog.error("Не удалось открыть папку конфига: " + openDirectoryFailure);
      }
   }

   public void loadOptions(Iterable<sg.BindableOption<?>> options) {
      for (sg.BindableOption<?> option : options) {
         JsonElement optionJson = this.guiSettings.get(option.getName());
         if (optionJson != null) {
            try {
               option.fromJson(optionJson);
            } catch (Exception optionLoadFailure) {
               sg.ClientConsoleLog.error("Set load error [" + option.getName() + "]: " + optionLoadFailure);
            }
         }
      }
   }

   @Generated
   public Map<String, JsonElement> getGuiSettings() {
      return this.guiSettings;
   }

   private File resolvePresetFile(boolean alternatePreset) {
      return new File(MinecraftAccess.clientDirectory, "autobuy" + File.separator + (alternatePreset ? ALTERNATE_PRESET_FILENAME : DEFAULT_PRESET_FILENAME));
   }

   public void saveOptions(Iterable<sg.BindableOption<?>> options) {
      options.forEach(this::captureOption);
      this.saveActive();
   }

   public void updatePrice(AutoBuyItem item, boolean alternatePreset) {
      sg.AutoBuyConfig.ItemData itemData = this.items.get(item.getName());
      if (itemData != null) {
         itemData.price = item.getPrice();
      } else {
         this.items.put(item.getName(), new sg.AutoBuyConfig.ItemData(item.isEnabled(), item.getPrice()));
      }

      this.savePreset(alternatePreset);
   }

   public AutoBuyConfig() {
      this.activeFilename = DEFAULT_FILENAME;
   }

   public void savePreset(boolean alternatePreset) {
      File file = this.resolvePresetFile(alternatePreset);

      try {
         JsonObject root = new JsonObject();
         JsonObject itemJson = new JsonObject();

         for (Entry<String, sg.AutoBuyConfig.ItemData> entry : this.items.entrySet()) {
            JsonObject item = new JsonObject();
            item.addProperty(PRESET_ENABLED_KEY, entry.getValue().enabled);
            item.addProperty(PRESET_PRICE_KEY, entry.getValue().price);
            itemJson.add(entry.getKey(), item);
         }

         root.add(PRESET_ITEMS_KEY, itemJson);
         JsonObject guiJson = new JsonObject();

         for (Entry<String, JsonElement> entry : this.guiSettings.entrySet()) {
            guiJson.add(entry.getKey(), entry.getValue());
         }

         root.add(PRESET_GUI_KEY, guiJson);
         file.getParentFile().mkdirs();
         Files.writeString(file.toPath(), this.gson.toJson(root));
      } catch (IOException writeError) {
         sg.ClientConsoleLog.error("Аб конфиг запись ошибко: " + writeError);
      }
   }

   public void updateEnabled(AutoBuyItem item, boolean alternatePreset) {
      sg.AutoBuyConfig.ItemData itemData = this.items.get(item.getName());
      if (itemData != null) {
         itemData.enabled = item.isEnabled();
      } else {
         this.items.put(item.getName(), new sg.AutoBuyConfig.ItemData(item.isEnabled(), item.getPrice()));
      }

      this.savePreset(alternatePreset);
   }

   private static class ItemData {
      boolean enabled;
      int price;

      ItemData(boolean enabled, int price) {
         this.enabled = enabled;
         this.price = price;
      }

      ItemData() {
      }
   }
}
