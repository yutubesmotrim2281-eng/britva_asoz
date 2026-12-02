package sg;

import britva.client.api.MinecraftAccess;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BotConfigStore {
   private static sg.BotConfigStore instance;
   private final File file;
   private final File legacyFile;
   private final Gson gson;
   private List<sg.BotAccountConfig> accounts;
   private static final String APPDATA_ENV = "APPDATA";
   private static final String APPDATA_DIRECTORY = "Britva";
   private static final String HOME_PROPERTY = "user.home";
   private static final String HOME_DIRECTORY = ".britva";
   private static final String BOTS_DIRECTORY = "bots";
   private static final String BOTS_FILE = "bots.json";
   private static final String MINE_ANARCHY_MIGRATION_MESSAGE = "bots: анархии шахты вынесены в свои поля, у хрея они теперь отдельные";

   public void setMineAnarchies(String nickname, String first, String second, String third) {
      sg.BotAccountConfig account = this.getOrCreate(nickname);
      account.mineAnarchy1 = first == null ? "" : first.trim();
      account.mineAnarchy2 = second == null ? "" : second.trim();
      account.mineAnarchy3 = third == null ? "" : third.trim();
      this.save();
   }

   public boolean addOrUpdatePassword(String nickname, String password) {
      if (nickname != null && !nickname.isBlank()) {
         sg.BotAccountConfig account = this.find(nickname);
         if (account != null) {
            account.password = password == null ? "" : password;
            this.save();
            return false;
         } else {
            this.accounts.add(new sg.BotAccountConfig(nickname, password));
            this.save();
            return true;
         }
      } else {
         return false;
      }
   }

   private BotConfigStore() {
      this.file = new File(storageDirectory(), BOTS_FILE);
      this.legacyFile = new File(MinecraftAccess.clientDirectory, "bots" + File.separator + "bots.json");
      this.gson = new GsonBuilder().setPrettyPrinting().create();
      this.accounts = new ArrayList<>();
      this.load();
   }

   private sg.BotAccountConfig getOrCreate(String nickname) {
      sg.BotAccountConfig account = this.find(nickname);
      if (account == null) {
         account = new sg.BotAccountConfig(nickname, "");
         this.accounts.add(account);
      }

      return account;
   }

   public sg.BotAccountConfig find(String nickname) {
      for (sg.BotAccountConfig account : this.accounts) {
         if (account.nickname != null && account.nickname.equalsIgnoreCase(nickname)) {
            return account;
         }
      }

      return null;
   }

   public void update(String nickname, Consumer<sg.BotAccountConfig> updater) {
      sg.BotAccountConfig account = this.getOrCreate(nickname);
      updater.accept(account);
      this.save();
   }

   public void setBrewing(String nickname, String potion, boolean sell) {
      sg.BotAccountConfig account = this.getOrCreate(nickname);
      account.brewPotion = potion == null ? "" : potion.trim();
      account.brewSell = sell;
      this.save();
   }

   public boolean remove(String nickname) {
      boolean removed = this.accounts
         .removeIf(account -> account.nickname != null && account.nickname.equalsIgnoreCase(nickname));
      if (removed) {
         this.save();
      }

      return removed;
   }

   private void save() {
      File directory = this.file.getParentFile();
      if (directory != null && !directory.isDirectory()) {
         directory.mkdirs();
      }

      try {
         Files.writeString(this.file.toPath(), this.gson.toJson(this.accounts));
      } catch (IOException error) {
         sg.ClientConsoleLog.error("bots save: " + error);
      }
   }

   private void load() {
      File inputFile = this.file.exists() ? this.file : this.legacyFile;
      if (inputFile.exists()) {
         boolean migrated = false;

         try {
            sg.BotAccountConfig[] loadedAccounts = this.gson.fromJson(Files.readString(inputFile.toPath()), sg.BotAccountConfig[].class);
            if (loadedAccounts != null) {
               this.accounts = new ArrayList<>();

               for (sg.BotAccountConfig account : loadedAccounts) {
                  if (account != null) {
                     account.normalizeNullStrings();
                     if (account.migrateLegacyMineAnarchies()) {
                        migrated = true;
                     }

                     this.accounts.add(account);
                  }
               }
            }
         } catch (Exception error) {
            sg.ClientConsoleLog.error("bots load: " + error);
         }

         this.accounts.removeIf(account -> account == null || account.nickname == null || account.nickname.isBlank());
         if (inputFile == this.legacyFile && !this.accounts.isEmpty()) {
            sg.ClientConsoleLog.error("bots: перенёс " + this.accounts.size() + " аккаунтов в " + this.file);
            this.save();
         } else if (migrated) {
            sg.ClientConsoleLog.error(MINE_ANARCHY_MIGRATION_MESSAGE);
            this.save();
         }
      }
   }

   private static File storageDirectory() {
      String appData = System.getenv(APPDATA_ENV);
      File rootDirectory = appData != null && !appData.isBlank()
         ? new File(appData, APPDATA_DIRECTORY)
         : new File(System.getProperty(HOME_PROPERTY), HOME_DIRECTORY);
      return new File(rootDirectory, BOTS_DIRECTORY);
   }

   public sg.BotAccountConfig addOrUpdateConnection(
      String nickname,
      String password,
      boolean proxyEnabled,
      boolean socks4,
      String proxyAddress,
      String proxyUsername,
      String proxyPassword
   ) {
      if (nickname != null && !nickname.isBlank()) {
         sg.BotAccountConfig account = this.find(nickname);
         if (account == null) {
            account = new sg.BotAccountConfig(nickname, password);
            this.accounts.add(account);
         } else if (password != null && !password.isBlank()) {
            account.password = password;
         }

         account.proxyEnabled = proxyEnabled;
         account.socks4 = socks4;
         account.proxyAddress = proxyAddress == null ? "" : proxyAddress.trim();
         account.proxyUsername = proxyUsername == null ? "" : proxyUsername.trim();
         account.proxyPassword = proxyPassword == null ? "" : proxyPassword;
         this.save();
         return account;
      } else {
         return null;
      }
   }

   public void setCrafting(String nickname, String item, boolean sell) {
      sg.BotAccountConfig account = this.getOrCreate(nickname);
      account.craftItem = item == null ? "" : item.trim();
      account.craftSell = sell;
      this.save();
   }

   public static sg.BotConfigStore getInstance() {
      if (instance == null) {
         instance = new sg.BotConfigStore();
      }

      return instance;
   }

   public void setAnarchies(String nickname, String first, String second) {
      sg.BotAccountConfig account = this.find(nickname);
      if (account == null) {
         account = new sg.BotAccountConfig(nickname, "");
         this.accounts.add(account);
      }

      account.anarchy1 = first == null ? "" : first.trim();
      account.anarchy2 = second == null ? "" : second.trim();
      this.save();
   }

   public List<sg.BotAccountConfig> getAccounts() {
      return this.accounts;
   }
}
