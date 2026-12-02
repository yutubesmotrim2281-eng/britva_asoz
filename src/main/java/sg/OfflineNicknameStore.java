package sg;

import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.core.UUIDUtil;

public class OfflineNicknameStore {
   private static sg.OfflineNicknameStore instance;
   private final File file = new File(MinecraftAccess.clientDirectory, "alt" + File.separator + "alts.json");
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private List<sg.OfflineNicknameEntry> entries = new ArrayList<>();
   private static final String RESET_NICKNAME = "paznoprads";
   private static final String FALLBACK_NICKNAME = "paznoprads";

   private void normalizeSelection() {
      if (this.entries == null) {
         this.entries = new ArrayList<>();
      }

      this.entries
         .removeIf(
            entry -> entry == null || entry.nickname == null || entry.nickname.isBlank()
         );
      sg.OfflineNicknameEntry currentEntry = this.entries.stream().filter(entry -> entry.current).findFirst().orElse(null);
      if (currentEntry == null && !this.entries.isEmpty()) {
         currentEntry = this.entries.getFirst();
         currentEntry.current = true;
      }

      sg.OfflineNicknameEntry selectedEntry = currentEntry;
      this.entries.forEach(entry -> entry.current = entry == selectedEntry);
   }

   public void add(String nickname) {
      if (nickname != null && !nickname.isBlank()) {
         if (this.entries == null) {
            this.entries = new ArrayList<>();
         }

         if (!this.entries
            .stream()
            .anyMatch(entry -> entry != null && nickname.equals(entry.nickname))) {
            this.entries.add(new sg.OfflineNicknameEntry(nickname, false, System.currentTimeMillis()));
            this.normalizeSelection();
            this.save();
         }
      }
   }

   public void syncAndSave() {
      this.normalizeSelection();
      this.syncCurrentUser();
      this.save();
   }

   public void reset() {
      this.entries.clear();
      this.applyNickname(RESET_NICKNAME);
      this.save();
   }

   private void load() {
      if (this.file.exists()) {
         try {
            sg.OfflineNicknameEntry[] loadedEntries = this.gson.fromJson(Files.readString(this.file.toPath()), sg.OfflineNicknameEntry[].class);
            if (loadedEntries != null) {
               this.entries = new ArrayList<>(List.of(loadedEntries));
            }
         } catch (IOException loadFailure) {
            sg.ClientConsoleLog.error("error: " + loadFailure);
         }
      }
   }

   public void remove(String nickname) {
      this.entries.removeIf(entry -> entry.nickname.equals(nickname));
      this.normalizeSelection();
      this.save();
   }

   private void applyNickname(String nickname) {
      Minecraft minecraft = Minecraft.getInstance();
      User previousUser = minecraft.getUser();
      minecraft.user = new User(
         nickname,
         UUIDUtil.createOfflinePlayerUUID(nickname),
         previousUser.getAccessToken(),
         previousUser.getXuid(),
         previousUser.getClientId(),
         previousUser.getType()
      );
   }

   public void applySelected() {
      sg.OfflineNicknameEntry currentEntry = this.entries.stream().filter(entry -> entry.current).findFirst().orElse(null);
      this.applyNickname(currentEntry == null ? FALLBACK_NICKNAME : currentEntry.nickname);
   }

   private void syncCurrentUser() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.getUser() != null) {
         try {
            BotSession controlledSession = BotSessionManager.getInstance().getControlledSession();
            if (controlledSession != null && !controlledSession.isPrimaryAccount()) {
               return;
            }
         } catch (Throwable sessionLookupFailure) {
         }

         String currentNickname = minecraft.getUser().getName();
         if (currentNickname != null && !currentNickname.isBlank()) {
            sg.OfflineNicknameEntry currentEntry = this.entries
               .stream()
               .filter(entry -> entry.current)
               .findFirst()
               .orElse(null);
            if (currentEntry == null || !currentNickname.equals(currentEntry.nickname)) {
               sg.OfflineNicknameEntry matchingEntry = this.entries
                  .stream()
                  .filter(entry -> currentNickname.equals(entry.nickname))
                  .findFirst()
                  .orElse(null);
               if (matchingEntry == null) {
                  matchingEntry = new sg.OfflineNicknameEntry(currentNickname, true, System.currentTimeMillis());
                  this.entries.add(matchingEntry);
               }

               sg.OfflineNicknameEntry selectedEntry = matchingEntry;
               this.entries.forEach(entry -> entry.current = entry == selectedEntry);
            }
         }
      }
   }

   public static sg.OfflineNicknameStore getInstance() {
      if (instance == null) {
         instance = new sg.OfflineNicknameStore();
      }

      return instance;
   }

   private void save() {
      System.out.println(this.file.getAbsolutePath());
      if (!this.file.exists()) {
         this.file.getParentFile().mkdirs();
      }

      try {
         Files.writeString(this.file.toPath(), this.gson.toJson(this.entries));
      } catch (IOException saveFailure) {
         sg.ClientConsoleLog.error("error: " + saveFailure);
      }
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @Generated
   public Gson getGson() {
      return this.gson;
   }

   private OfflineNicknameStore() {
      this.load();
      this.normalizeSelection();
   }

   @Generated
   public List<sg.OfflineNicknameEntry> getEntries() {
      return this.entries;
   }

   public void select(String nickname) {
      if (nickname != null) {
         if (this.entries == null) {
            this.entries = new ArrayList<>();
         }

         boolean foundNickname = false;

         for (int entryIndex = 0; entryIndex < this.entries.size(); entryIndex++) {
            sg.OfflineNicknameEntry entry = this.entries.get(entryIndex);
            if (entry != null) {
               entry.current = false;
               if (entry.nickname != null && entry.nickname.equals(nickname)) {
                  entry.current = true;
                  entry.selectedAt = System.currentTimeMillis();
                  foundNickname = true;
               }
            }
         }

         if (!foundNickname) {
            this.entries.add(new sg.OfflineNicknameEntry(nickname, true, System.currentTimeMillis()));
         }

         this.applySelected();
         this.save();
      }
   }
}
