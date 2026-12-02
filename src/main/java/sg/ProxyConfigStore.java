package sg;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import org.apache.commons.io.FileUtils;

public class ProxyConfigStore {
   private static final File configFile = resolveClientPath(sg.ProxyConfigStore.CONFIG_FILENAME).toFile();
   public static HashMap<String, sg.ProxyConfig> proxiesByAccount = new HashMap<>();
   public static String selectedAccount = "";
   private static final String CLIENT_DIRECTORY = "britva";
   private static final String CREATE_ERROR = "Error creating proxyconfig.json file";
   private static final String LOAD_ENABLED_KEY = "proxy-enabled";
   private static final String LOAD_ACCOUNTS_KEY = "accounts";
   private static final String READ_ERROR = "Error reading proxyconfig.json file";
   private static final String SAVE_ENABLED_KEY = "proxy-enabled";
   private static final String SAVE_ACCOUNTS_KEY = "accounts";
   private static final String WRITE_ERROR = "Error writing proxyconfig.json file";
   private static final String CONFIG_FILENAME = "proxyconfig.json";

   public static void ensureParentDirectory(Path path) {
      Path parent = path.getParent();
      if (parent != null) {
         ensureDirectory(parent);
      }
   }

   public static Path getClientDirectory() {
      return ensureDirectory(getGameDirectory().resolve(CLIENT_DIRECTORY));
   }

   public static void load() {
      try {
         if (!configFile.exists()) {
            ensureParentDirectory(configFile.toPath());
            if (!configFile.createNewFile()) {
               System.out.println(CREATE_ERROR);
            }

            return;
         }

         String json = FileUtils.readFileToString(configFile, StandardCharsets.UTF_8);
         if (!json.isEmpty()) {
            JsonObject root = new JsonParser().parse(json).getAsJsonObject();
            sg.ProxyState.enabled = root.get(LOAD_ENABLED_KEY).getAsBoolean();
            Type accountMapType = (new TypeToken<HashMap<String, sg.ProxyConfig>>() {}).getType();
            proxiesByAccount = new Gson().fromJson(root.get(LOAD_ACCOUNTS_KEY), accountMapType);
            if (proxiesByAccount == null) {
               proxiesByAccount = new HashMap<>();
            }
         }
      } catch (Exception loadFailure) {
         System.out.println(READ_ERROR);
         loadFailure.printStackTrace();
      }
   }

   private static Path ensureDirectory(Path directory) {
      File directoryFile = directory.toFile();
      if (!directoryFile.exists() && !directoryFile.mkdirs()) {
         throw new RuntimeException("Cannot create directory: " + directoryFile.getAbsolutePath());
      }

      if (!directoryFile.isDirectory()) {
         throw new RuntimeException("Path is not a directory: " + directoryFile.getAbsolutePath());
      }

      try {
         return directoryFile.getCanonicalFile().toPath();
      } catch (IOException canonicalPathFailure) {
         return directoryFile.getAbsoluteFile().toPath().normalize();
      }
   }

   public static Path getGameDirectory() {
      return Minecraft.getInstance().gameDirectory.toPath().toAbsolutePath().normalize();
   }

   public static void setDefaultProxy(sg.ProxyConfig proxy) {
      proxiesByAccount.put("", proxy);
   }

   public static Path resolveClientPath(String filename) {
      return getClientDirectory().resolve(filename).toAbsolutePath().normalize();
   }

   public static void save() {
      try {
         JsonElement accountsJson = new Gson().toJsonTree(proxiesByAccount);
         JsonObject root = new JsonObject();
         root.addProperty(SAVE_ENABLED_KEY, sg.ProxyState.enabled);
         root.add(SAVE_ACCOUNTS_KEY, accountsJson);
         Gson gson = new GsonBuilder().setPrettyPrinting().create();
         FileUtils.write(configFile, gson.toJson(root), StandardCharsets.UTF_8);
      } catch (IOException saveFailure) {
         System.out.println(WRITE_ERROR);
         saveFailure.printStackTrace();
      }
   }
}
