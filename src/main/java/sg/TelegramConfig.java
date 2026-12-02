package sg;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;

public class TelegramConfig {
   private final Properties properties = new Properties();
   private static final String CLIENT_DIRECTORY = "britva";
   private static final String CONFIG_FILENAME = "telegram.gg";
   private static final String MISSING_CONFIG_MESSAGE = "Config file not found. Creating a new one.";
   private static final String DEFAULT_CLIENT_ID_KEY = "clientId";
   private static final String DEFAULT_BOT_TOKEN_KEY = "botToken";
   private static final String READ_CLIENT_ID_KEY = "clientId";
   private static final String READ_BOT_TOKEN_KEY = "botToken";
   private static final String WRITE_CLIENT_ID_KEY = "clientId";
   private static final String WRITE_BOT_TOKEN_KEY = "botToken";

   public TelegramConfig() {
      this.load();
   }

   private void load() {
      try (InputStream input = Files.newInputStream(this.getFile())) {
         this.properties.load(input);
      } catch (IOException loadFailure) {
         System.out.println(MISSING_CONFIG_MESSAGE);
         this.createDefaults();
      }
   }

   public void setBotToken(String botToken) {
      this.properties.setProperty(WRITE_BOT_TOKEN_KEY, botToken);
      this.save();
   }

   private void createDefaults() {
      this.properties.setProperty(DEFAULT_CLIENT_ID_KEY, "");
      this.properties.setProperty(DEFAULT_BOT_TOKEN_KEY, "");
      this.save();
   }

   private Path getFile() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve(CLIENT_DIRECTORY).resolve(CONFIG_FILENAME);
   }

   public void setClientId(String clientId) {
      this.properties.setProperty(WRITE_CLIENT_ID_KEY, clientId);
      this.save();
   }

   public String getBotToken() {
      return this.properties.getProperty(READ_BOT_TOKEN_KEY);
   }

   private void save() {
      try {
         Path file = this.getFile();
         Files.createDirectories(file.getParent());

         try (OutputStream output = Files.newOutputStream(file)) {
            this.properties.store(output, null);
         }
      } catch (IOException saveFailure) {
         saveFailure.printStackTrace();
      }
   }

   public String getClientId() {
      return this.properties.getProperty(READ_CLIENT_ID_KEY);
   }
}
