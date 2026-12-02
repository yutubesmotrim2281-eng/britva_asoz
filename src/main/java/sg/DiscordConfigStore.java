package sg;

import britva.client.api.MinecraftAccess;
import britva.client.discord.DiscordRichPresence;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

public class DiscordConfigStore {
   private static sg.DiscordConfigStore instance;
   private final File file = new File(MinecraftAccess.clientDirectory, "discord" + File.separator + "rpc.json");
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private List<DiscordRichPresence.Button> buttons = new ArrayList<>();
   public static final TypeToken<List<DiscordRichPresence.Button>> BUTTON_LIST_TYPE = new TypeToken<List<DiscordRichPresence.Button>>() {};

   public static sg.DiscordConfigStore getInstance() {
      if (instance == null) {
         instance = new sg.DiscordConfigStore();
      }

      return instance;
   }

   @Generated
   public Gson getGson() {
      return this.gson;
   }

   public void setButtons(List<DiscordRichPresence.Button> buttons) {
      this.buttons = new ArrayList<>(buttons == null ? List.of() : buttons);
      this.save();
   }

   private void save() {
      try {
         File directory = this.file.getParentFile();
         if (directory != null && !directory.exists() && !directory.mkdirs()) {
            sg.ClientConsoleLog.error("DiscordConfig: не смог создать папку " + directory);
            return;
         }

         Files.writeString(this.file.toPath(), this.gson.toJson(new sg.DiscordConfigStore.StoredButtons(this.buttons)));
      } catch (Exception writeError) {
         sg.ClientConsoleLog.error("DiscordConfig: не смог записать " + this.file + " — " + writeError.getMessage());
      }
   }

   private DiscordConfigStore() {
      this.load();
   }

   @Generated
   public List<DiscordRichPresence.Button> getButtons() {
      return this.buttons;
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   private void load() {
      try {
         if (!this.file.exists()) {
            return;
         }

         sg.DiscordConfigStore.StoredButtons storedButtons = this.gson
            .fromJson(Files.readString(this.file.toPath()), sg.DiscordConfigStore.StoredButtons.class);
         if (storedButtons == null) {
            return;
         }

         this.buttons = storedButtons.buttons == null ? new ArrayList<>() : new ArrayList<>(storedButtons.buttons);
         this.buttons
            .removeIf(
               button -> button == null
                  || button.name() == null
                  || button.name().isBlank()
                  || button.url() == null
                  || button.url().isBlank()
            );
         this.buttons.removeIf(button -> DiscordRichPresence.REQUIRED_BUTTON_LABEL.equals(button.name()));

         while (this.buttons.size() > 1) {
            this.buttons.remove(this.buttons.size() - 1);
         }
      } catch (Exception readError) {
         sg.ClientConsoleLog.error("DiscordConfig: не смог прочитать " + this.file + " — " + readError.getMessage());
      }
   }

   private record StoredButtons(List<DiscordRichPresence.Button> buttons) {
   }
}
