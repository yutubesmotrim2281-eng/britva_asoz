package britva.client.config;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.chat.ClientChat;
import britva.client.module.api.Module;
import britva.client.module.api.Modules;
import britva.client.module.api.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.Generated;
import sg.ClientConsoleLog;

public final class ModuleConfigSerializer implements MinecraftAccess {
   private static ModuleConfigSerializer instance;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private final File configDirectory;
   private String currentConfigName;
   private long lastScanMillis;
   private static final long SCAN_INTERVAL_MILLIS = 1000L;
   private final Map<String, ModuleConfigSerializer.Scanned> scanCache;
   private List<ModuleConfigSerializer.Info> cachedConfigs;
   private static final String CONFIG_DIRECTORY_NAME = "configs";
   private static final String INITIAL_CONFIG_NAME = "default";
   private static final String STARTUP_CONFIG_NAME = "default";
   private static final String MODULES_EXISTS_KEY = "modules";
   private static final String MODULES_READ_KEY = "modules";
   private static final String CREATED_EXISTS_ON_SAVE_KEY = "created";
   private static final String CREATED_WRITE_ON_SAVE_KEY = "created";
   private static final String PLAYER_EXISTS_ON_SAVE_KEY = "player";
   private static final String PLAYER_WRITE_ON_SAVE_KEY = "player";
   private static final String MODULES_WRITE_KEY = "modules";
   private static final String PROTECTED_CONFIG_NAME = "default";
   private static final String FALLBACK_CONFIG_NAME = "default";
   private static final long SCAN_REFRESH_MILLIS = 1000L;
   private static final String DATE_FORMAT = "dd.MM.yyyy";
   private static final String DEFAULT_EXISTS_NAME = "default";
   private static final String DEFAULT_CREATE_NAME = "default";
   private static final String ENABLED_WRITE_KEY = "enabled";
   private static final String KEYBIND_WRITE_KEY = "key";
   private static final String HOLD_KEYBIND_WRITE_KEY = "hold";
   private static final String SETTING_NAME_WRITE_KEY = "name";
   private static final String SETTING_VALUE_WRITE_KEY = "value";
   private static final String SETTINGS_WRITE_KEY = "settings";
   private static final String KEYBIND_EXISTS_KEY = "key";
   private static final String KEYBIND_READ_KEY = "key";
   private static final String HOLD_KEYBIND_EXISTS_KEY = "hold";
   private static final String HOLD_KEYBIND_READ_KEY = "hold";
   private static final String SETTINGS_EXISTS_KEY = "settings";
   private static final String SETTINGS_READ_KEY = "settings";
   private static final String ENABLED_EXISTS_KEY = "enabled";
   private static final String EVENT_SEARCH_MODULE_NAME = "EventSearch";
   private static final String ENABLED_READ_KEY = "enabled";
   private static final String AUTO_CAPTCHA_MODULE_NAME = "AutoCaptcha";
   private static final String SETTING_VALUE_EXISTS_KEY = "value";
   private static final String SETTING_NAME_EXISTS_KEY = "name";
   private static final String SETTING_NAME_READ_KEY = "name";
   private static final String SETTING_VALUE_READ_KEY = "value";
   private static final String CREATED_NEW_KEY = "created";
   private static final String PLAYER_NEW_KEY = "player";
   private static final String CREATED_METADATA_EXISTS_KEY = "created";
   private static final String CREATED_METADATA_READ_KEY = "created";
   private static final String PLAYER_METADATA_EXISTS_KEY = "player";
   private static final String PLAYER_METADATA_READ_KEY = "player";
   private static final String EMPTY_CONFIG_NAME_FALLBACK = "default";
   private static final String INVALID_NAME_PATTERN = "[^a-zA-Z0-9_\\-]";
   private static final String INVALID_NAME_REPLACEMENT = "_";

   private String getUsername() {
      return BritvaClient.username;
   }

   public void save(String name) {
      name = this.sanitizeName(name);

      try {
         File file = this.configFile(name);
         JsonObject json = file.exists() ? readJson(file) : null;
         if (json == null) {
            json = this.createConfigJson();
         }

         if (!json.has(CREATED_EXISTS_ON_SAVE_KEY)) {
            json.addProperty(CREATED_WRITE_ON_SAVE_KEY, System.currentTimeMillis());
         }

         if (!json.has(PLAYER_EXISTS_ON_SAVE_KEY)) {
            json.addProperty(PLAYER_WRITE_ON_SAVE_KEY, this.getUsername());
         }

         JsonObject modulesJson = new JsonObject();

         for (Module module : Modules.getInstance().getModules()) {
            modulesJson.add(module.getName(), this.serializeModule(module));
         }

         json.add(MODULES_WRITE_KEY, modulesJson);
         this.configDirectory.mkdirs();
         Files.writeString(file.toPath(), this.gson.toJson(json));
         this.currentConfigName = name;
         this.lastScanMillis = 0L;
      } catch (Throwable saveFailure) {
         sg.ClientConsoleLog.error("module config save error: " + saveFailure);
      }
   }

   public String formatDate(long timestamp) {
      return new SimpleDateFormat(DATE_FORMAT, Locale.ROOT).format(new Date(timestamp));
   }

   private static boolean allowsSessionScopedEnabledRestore(Module module) {
      return module.getName().equals(AUTO_CAPTCHA_MODULE_NAME);
   }

   @Generated
   public String getCurrentConfigName() {
      return this.currentConfigName;
   }

   private JsonObject createConfigJson() {
      JsonObject json = new JsonObject();
      json.addProperty(CREATED_NEW_KEY, System.currentTimeMillis());
      json.addProperty(PLAYER_NEW_KEY, this.getUsername());
      return json;
   }

   private void ensureDefaultConfig() {
      this.configDirectory.mkdirs();
      if (!this.configFile(DEFAULT_EXISTS_NAME).exists()) {
         this.save(DEFAULT_CREATE_NAME);
      }
   }

   public List<ModuleConfigSerializer.Info> listConfigs() {
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.lastScanMillis >= SCAN_REFRESH_MILLIS) {
         this.lastScanMillis = nowMillis;
         this.refreshConfigList();
      }

      List<ModuleConfigSerializer.Info> configInfos = new ArrayList<>(this.cachedConfigs.size());

      for (ModuleConfigSerializer.Info info : this.cachedConfigs) {
         configInfos.add(
            new ModuleConfigSerializer.Info(
               info.name(),
               info.player(),
               info.created(),
               info.name().equals(this.currentConfigName)
            )
         );
      }

      return configInfos;
   }

   private File configFile(String name) {
      return new File(this.configDirectory, this.sanitizeName(name) + ".json");
   }

   private String sanitizeName(String name) {
      return name != null && !name.isBlank() ? name.trim().replaceAll(INVALID_NAME_PATTERN, INVALID_NAME_REPLACEMENT) : EMPTY_CONFIG_NAME_FALLBACK;
   }

   private void restoreModule(Module module, JsonObject json) {
      if (json != null) {
         if (json.has(KEYBIND_EXISTS_KEY)) {
            module.setKeybind(json.get(KEYBIND_READ_KEY).getAsInt());
         }

         if (json.has(HOLD_KEYBIND_EXISTS_KEY)) {
            module.setHoldKeybind(json.get(HOLD_KEYBIND_READ_KEY).getAsBoolean());
         }

         if (json.has(SETTINGS_EXISTS_KEY)) {
            this.restoreSettings(module, json.getAsJsonArray(SETTINGS_READ_KEY));
         }

         module.onConfigLoaded();
         if (json.has(ENABLED_EXISTS_KEY)
            && (!module.isSessionScoped() || allowsSessionScopedEnabledRestore(module))
            && !module.getName().equals(EVENT_SEARCH_MODULE_NAME)) {
            module.setEnabled(json.get(ENABLED_READ_KEY).getAsBoolean());
         }
      }
   }

   public boolean load(String name) {
      name = this.sanitizeName(name);
      File file = this.configFile(name);
      if (!file.exists()) {
         ClientChat.send("Config not found: " + name);
         return false;
      }

      try {
         JsonObject json = readJson(file);
         if (json == null) {
            sg.ClientConsoleLog.error("module config load error: " + file.getName() + " пустой или не JSON");
            return false;
         }

         JsonObject modulesJson = json.has(MODULES_EXISTS_KEY) ? json.getAsJsonObject(MODULES_READ_KEY) : new JsonObject();
         Module.suppressSettingChangeHandlers = true;

         try {
            for (Module module : Modules.getInstance().getModules()) {
               this.restoreModule(module, modulesJson.getAsJsonObject(module.getName()));
            }
         } finally {
            Module.suppressSettingChangeHandlers = false;
         }

         this.currentConfigName = name;
         this.lastScanMillis = 0L;
         return true;
      } catch (Throwable loadFailure) {
         sg.ClientConsoleLog.error("module config load error: " + loadFailure);
         return false;
      }
   }

   private ModuleConfigSerializer.Info readConfigInfo(File file) {
      try {
         JsonObject json = readJson(file);
         if (json == null) {
            sg.ClientConsoleLog.error("module config list: " + file.getName() + " пустой или не JSON — пропущен");
            return null;
         } else {
            String name = file.getName().substring(0, file.getName().length() - 5);
            long created = json.has(CREATED_METADATA_EXISTS_KEY)
               ? json.get(CREATED_METADATA_READ_KEY).getAsLong()
               : file.lastModified();
            String player = json.has(PLAYER_METADATA_EXISTS_KEY) ? json.get(PLAYER_METADATA_READ_KEY).getAsString() : this.getUsername();
            return new ModuleConfigSerializer.Info(name, player, created, false);
         }
      } catch (Throwable metadataReadFailure) {
         sg.ClientConsoleLog.error("module config list error: " + file.getName() + ": " + metadataReadFailure);
         return null;
      }
   }

   public void saveCurrent() {
      this.save(this.currentConfigName);
   }

   public void loadDefault() {
      this.ensureDefaultConfig();
      this.load(STARTUP_CONFIG_NAME);
   }

   public void openConfigDirectory() {
      try {
         this.getConfigDirectory().mkdirs();
         Runtime.getRuntime().exec("explorer.exe \"" + this.configDirectory.getAbsolutePath() + "\"");
      } catch (Throwable openDirectoryFailure) {
         sg.ClientConsoleLog.error("module config dir error: " + openDirectoryFailure);
      }
   }

   public static ModuleConfigSerializer getInstance() {
      if (instance == null) {
         instance = new ModuleConfigSerializer();
      }

      return instance;
   }

   private void refreshConfigList() {
      this.ensureDefaultConfig();
      File[] files = this.configDirectory.listFiles(new FilenameFilter() {
         private static final String CONFIG_EXTENSION = ".json";

         @Override
         public boolean accept(File directory, String name) {
            return name.endsWith(CONFIG_EXTENSION);
         }
      });
      List<ModuleConfigSerializer.Info> configInfos = new ArrayList<>();
      Map<String, ModuleConfigSerializer.Scanned> nextScanCache = new HashMap<>();
      if (files != null) {
         for (File file : files) {
            ModuleConfigSerializer.Scanned cachedScan = this.scanCache.get(file.getName());
            long modified = file.lastModified();
            long length = file.length();
            ModuleConfigSerializer.Scanned scan = cachedScan != null
                  && cachedScan.modified() == modified
                  && cachedScan.length() == length
               ? cachedScan
               : new ModuleConfigSerializer.Scanned(
                  modified, length, this.readConfigInfo(file)
               );
            nextScanCache.put(file.getName(), scan);
            if (scan.info() != null) {
               configInfos.add(scan.info());
            }
         }
      }

      this.scanCache.clear();
      this.scanCache.putAll(nextScanCache);
      configInfos.sort(new Comparator<ModuleConfigSerializer.Info>() {
         public int compare(ModuleConfigSerializer.Info left, ModuleConfigSerializer.Info right) {
            return left.name().compareTo(right.name());
         }
      });
      this.cachedConfigs = configInfos;
   }

   private JsonObject serializeModule(Module module) {
      JsonObject moduleJson = new JsonObject();
      moduleJson.addProperty(
         ENABLED_WRITE_KEY, (!module.isSessionScoped() || allowsSessionScopedEnabledRestore(module)) && module.isEnabled()
      );
      moduleJson.addProperty(KEYBIND_WRITE_KEY, module.getKeybind());
      moduleJson.addProperty(HOLD_KEYBIND_WRITE_KEY, module.isHoldKeybind());
      JsonArray settingsJson = new JsonArray();

      for (Setting<?> setting : module.getSettings()) {
         JsonObject settingJson = new JsonObject();
         settingJson.addProperty(SETTING_NAME_WRITE_KEY, setting.getName());
         settingJson.add(SETTING_VALUE_WRITE_KEY, setting.serialize());
         settingsJson.add(settingJson);
      }

      moduleJson.add(SETTINGS_WRITE_KEY, settingsJson);
      return moduleJson;
   }

   public boolean deleteConfig(String name) {
      name = this.sanitizeName(name);
      if (name.equals(PROTECTED_CONFIG_NAME)) {
         return false;
      }

      File file = this.configFile(name);
      if (!file.exists()) {
         return false;
      }

      boolean deleted = file.delete();
      this.lastScanMillis = 0L;
      if (deleted && this.currentConfigName.equals(name)) {
         this.load(FALLBACK_CONFIG_NAME);
      }

      return deleted;
   }

   public ModuleConfigSerializer() {
      this.configDirectory = new File(clientDirectory, CONFIG_DIRECTORY_NAME);
      this.currentConfigName = INITIAL_CONFIG_NAME;
      this.scanCache = new HashMap<>();
      this.cachedConfigs = List.of();
   }

   private static JsonObject readJson(File file) throws IOException {
      String jsonText = Files.readString(file.toPath());
      if (jsonText.isBlank()) {
         return null;
      }

      JsonElement json = JsonParser.parseString(jsonText);
      return json.isJsonObject() ? json.getAsJsonObject() : null;
   }

   public File getConfigDirectory() {
      this.ensureDefaultConfig();
      return this.configDirectory;
   }

   private void restoreSettings(Module module, JsonArray settingsJson) {
      List<Setting<?>> settings = module.getSettings();
      Map<String, ArrayDeque<Setting<?>>> settingsByName = new HashMap<>();

      for (Setting<?> setting : settings) {
         settingsByName.computeIfAbsent(setting.getName(), settingName -> new ArrayDeque<>())
            .add(setting);
      }

      for (int settingIndex = 0; settingIndex < settingsJson.size(); settingIndex++) {
         JsonElement element = settingsJson.get(settingIndex);
         if (element.isJsonObject()) {
            JsonObject settingJson = element.getAsJsonObject();
            if (settingJson.has(SETTING_VALUE_EXISTS_KEY)) {
               Setting<?> setting = null;
               if (settingJson.has(SETTING_NAME_EXISTS_KEY)) {
                  ArrayDeque<Setting<?>> matchingSettings = settingsByName.get(settingJson.get(SETTING_NAME_READ_KEY).getAsString());
                  if (matchingSettings != null) {
                     setting = matchingSettings.poll();
                  }
               } else if (settingIndex < settings.size()) {
                  setting = settings.get(settingIndex);
               }

               if (setting != null) {
                  try {
                     setting.deserialize(settingJson.get(SETTING_VALUE_READ_KEY));
                  } catch (Throwable settingLoadFailure) {
                     sg.ClientConsoleLog.error("setting load error " + module.getName() + ": " + settingLoadFailure);
                  }
               }
            }
         }
      }
   }

   public record Info(String name, String player, long created, boolean current) {
   }

   private record Scanned(long modified, long length, ModuleConfigSerializer.Info info) {
   }
}
