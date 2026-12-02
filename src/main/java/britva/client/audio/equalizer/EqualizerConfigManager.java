package britva.client.audio.equalizer;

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
import sg.ClientConsoleLog;
import sg.OpenAlEqualizer;

public final class EqualizerConfigManager implements MinecraftAccess {
   private static EqualizerConfigManager INSTANCE;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private final File file;
   private final EqualizerProfile liveProfile;
   private final List<EqualizerPreset> userPresets;
   private String selectedPresetName;
   private boolean loaded;
   private static final String CONFIG_FILE_NAME = "equalizer.json";
   private static final String FALLBACK_PRESET_NAME = "Пресет";
   private static final String HAS_LIVE_KEY = "live";
   private static final String LOAD_LIVE_KEY = "live";
   private static final String HAS_PRESETS_KEY = "presets";
   private static final String LOAD_PRESETS_KEY = "presets";
   private static final String HAS_NAME_KEY = "name";
   private static final String LOAD_NAME_KEY = "name";
   private static final String HAS_SELECTED_KEY = "selected";
   private static final String LOAD_SELECTED_KEY = "selected";
   private static final String SAVE_SELECTED_KEY = "selected";
   private static final String SAVE_LIVE_KEY = "live";
   private static final String SAVE_NAME_KEY = "name";
   private static final String SAVE_PRESETS_KEY = "presets";
   private static final String SAVE_GAIN_KEY = "gain";
   private static final String SAVE_PREAMP_KEY = "preamp";
   private static final String HAS_GAIN_KEY = "gain";
   private static final String LOAD_GAIN_KEY = "gain";
   private static final String HAS_PREAMP_KEY = "preamp";
   private static final String LOAD_PREAMP_KEY = "preamp";

   private String generatePresetName() {
      for (int index = 1; index < 1000; index++) {
         String name = "Пресет " + index;
         if (this.findUserPreset(name) == null && !EqualizerPresets.contains(name)) {
            return name;
         }
      }

      return FALLBACK_PRESET_NAME;
   }

   public String getSelectedPresetName() {
      return this.selectedPresetName;
   }

   public void applyLiveProfile() {
      this.liveProfile.normalize();
      this.selectedPresetName = this.findMatchingPresetName();
      this.updateAudioFilter();
   }

   public EqualizerPreset saveUserPreset(String name) {
      String trimmedName = name == null ? "" : name.trim();
      if (trimmedName.isEmpty()) {
         trimmedName = this.generatePresetName();
      }

      if (EqualizerPresets.contains(trimmedName)) {
         return null;
      }

      EqualizerPreset preset = EqualizerPreset.user(trimmedName, this.liveProfile);
      EqualizerPreset existingPreset = this.findUserPreset(trimmedName);
      if (existingPreset != null) {
         this.userPresets.set(this.userPresets.indexOf(existingPreset), preset);
      } else {
         this.userPresets.add(preset);
      }

      this.selectedPresetName = preset.name();
      this.save();
      return preset;
   }

   public void load() {
      if (!this.loaded) {
         this.loaded = true;

         try {
            if (!this.file.exists()) {
               return;
            }

            JsonObject json = JsonParser.parseString(Files.readString(this.file.toPath())).getAsJsonObject();
            if (json.has(HAS_LIVE_KEY)) {
               this.deserializeProfile(json.getAsJsonObject(LOAD_LIVE_KEY), this.liveProfile);
            }

            this.liveProfile.normalize();
            this.userPresets.clear();
            if (json.has(HAS_PRESETS_KEY)) {
               for (JsonElement element : json.getAsJsonArray(LOAD_PRESETS_KEY)) {
                  if (element.isJsonObject()) {
                     JsonObject presetJson = element.getAsJsonObject();
                     String name = presetJson.has(HAS_NAME_KEY) ? presetJson.get(LOAD_NAME_KEY).getAsString().trim() : "";
                     if (!name.isEmpty()
                        && !EqualizerPresets.contains(name)
                        && this.findUserPreset(name) == null) {
                        EqualizerProfile profile = EqualizerProfile.createDefault();
                        this.deserializeProfile(presetJson, profile);
                        this.userPresets.add(EqualizerPreset.user(name, profile));
                     }
                  }
               }
            }

            this.selectedPresetName = json.has(HAS_SELECTED_KEY) ? json.get(LOAD_SELECTED_KEY).getAsString() : "";
            if (!this.selectedPresetName.isEmpty()
               && EqualizerPresets.get(this.selectedPresetName) == null
               && this.findUserPreset(this.selectedPresetName) == null) {
               this.selectedPresetName = "";
            }
         } catch (Throwable loadFailure) {
            sg.ClientConsoleLog.error("equalizer config load error: " + loadFailure);
         }
      }
   }

   private EqualizerPreset findUserPreset(String name) {
      if (name == null) {
         return null;
      }

      String trimmedName = name.trim();

      for (EqualizerPreset preset : this.userPresets) {
         if (preset.name().equalsIgnoreCase(trimmedName)) {
            return preset;
         }
      }

      return null;
   }

   private JsonObject serializeProfile(EqualizerProfile profile) {
      JsonObject json = new JsonObject();
      JsonArray gains = new JsonArray();

      for (EqualizerBand band : EqualizerBand.BANDS) {
         gains.add(profile.getGain(band));
      }

      json.add(SAVE_GAIN_KEY, gains);
      json.addProperty(SAVE_PREAMP_KEY, profile.preamp);
      return json;
   }

   public EqualizerProfile getLiveProfile() {
      return this.liveProfile;
   }

   public void updateAudioFilter() {
      sg.OpenAlEqualizer.updateProfile(this.liveProfile);
   }

   private void deserializeProfile(JsonObject json, EqualizerProfile profile) {
      if (json != null) {
         if (json.has(HAS_GAIN_KEY)) {
            JsonArray gains = json.getAsJsonArray(LOAD_GAIN_KEY);
            if (gains.size() == EqualizerBand.COUNT) {
               for (EqualizerBand band : EqualizerBand.BANDS) {
                  profile.setGain(band, gains.get(band.ordinal()).getAsFloat());
               }
            }
         }

         if (json.has(HAS_PREAMP_KEY)) {
            profile.preamp = json.get(LOAD_PREAMP_KEY).getAsFloat();
         }

         profile.normalize();
      }
   }

   public void reset() {
      this.liveProfile.reset();
      this.selectedPresetName = this.findMatchingPresetName();
      this.updateAudioFilter();
      this.save();
   }

   public boolean hasUserPreset(String name) {
      return this.findUserPreset(name) != null;
   }

   public void selectPreset(EqualizerPreset preset) {
      if (preset != null) {
         this.liveProfile.copyFrom(preset.profile());
         this.selectedPresetName = preset.name();
         this.updateAudioFilter();
         this.save();
      }
   }

   private EqualizerConfigManager() {
      this.file = new File(clientDirectory, CONFIG_FILE_NAME);
      this.liveProfile = EqualizerProfile.createDefault();
      this.userPresets = new ArrayList<>();
      this.selectedPresetName = "";
      this.load();
   }

   public static EqualizerConfigManager getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new EqualizerConfigManager();
      }

      return INSTANCE;
   }

   public void save() {
      try {
         JsonObject json = new JsonObject();
         json.addProperty(SAVE_SELECTED_KEY, this.selectedPresetName);
         json.add(SAVE_LIVE_KEY, this.serializeProfile(this.liveProfile));
         JsonArray presets = new JsonArray();

         for (EqualizerPreset preset : this.userPresets) {
            JsonObject presetJson = this.serializeProfile(preset.profile());
            presetJson.addProperty(SAVE_NAME_KEY, preset.name());
            presets.add(presetJson);
         }

         json.add(SAVE_PRESETS_KEY, presets);
         clientDirectory.mkdirs();
         Files.writeString(this.file.toPath(), this.gson.toJson(json));
      } catch (Throwable saveFailure) {
         sg.ClientConsoleLog.error("equalizer config save error: " + saveFailure);
      }
   }

   public List<EqualizerPreset> getAllPresets() {
      List<EqualizerPreset> presets = new ArrayList<>(EqualizerPresets.getAll());
      presets.addAll(this.userPresets);
      return presets;
   }

   public boolean removeUserPreset(String name) {
      EqualizerPreset preset = this.findUserPreset(name);
      if (preset == null) {
         return false;
      }

      this.userPresets.remove(preset);
      if (this.selectedPresetName.equalsIgnoreCase(preset.name())) {
         this.selectedPresetName = this.findMatchingPresetName();
      }

      this.save();
      return true;
   }

   private String findMatchingPresetName() {
      for (EqualizerPreset preset : this.getAllPresets()) {
         if (preset.profile().matches(this.liveProfile)) {
            return preset.name();
         }
      }

      return "";
   }
}
