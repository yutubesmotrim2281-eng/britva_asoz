package britva.client.friend;

import britva.client.api.MinecraftAccess;
import java.io.File;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class FriendManager implements MinecraftAccess {
   public final Set<String> friends = new HashSet<>();
   public final File file;
   private static final String FRIENDS_FILE = "britva/friends.cfg";
   private static final String SHUTDOWN_SAVE_ERROR = "Ошибка при сохранении списка друзей при завершении игры.";

   public boolean isFriend(Player player) {
      return this.isFriend(player.getName().getString());
   }

   private String normalizeName(String name) {
      return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
   }

   public boolean isFriend(String name) {
      return this.friends.contains(this.normalizeName(name));
   }

   public void removeFriend(String name) {
      this.friends.remove(this.normalizeName(name));
      this.save();
   }

   public void addFriend(String name) {
      this.addWithoutSaving(name);
      this.save();
   }

   private void addWithoutSaving(String name) {
      if (name != null && !name.isBlank()) {
         this.friends.add(this.normalizeName(name));
      }
   }

   private void save() {
      try {
         Files.write(this.file.toPath(), this.friends);
      } catch (Exception saveFailure) {
         throw new RuntimeException(saveFailure);
      }
   }

   public void clear() {
      this.friends.clear();
      this.save();
   }

   public void initialize() {
      this.load();
      this.installShutdownHook();
   }

   public void load() {
      try {
         this.friends.clear();
         if (this.file.exists()) {
            Files.readAllLines(this.file.toPath()).forEach(this::addWithoutSaving);
         } else {
            this.file.getParentFile().mkdirs();
            this.file.createNewFile();
         }
      } catch (Exception loadFailure) {
         throw new RuntimeException(loadFailure);
      }
   }

   public boolean toggleFriend(String name) {
      if (this.isFriend(name)) {
         this.removeFriend(name);
         return false;
      } else {
         this.addFriend(name);
         return true;
      }
   }

   public FriendManager() {
      this.file = new File(Minecraft.getInstance().gameDirectory, FRIENDS_FILE);
   }

   @Generated
   public Set<String> getFriends() {
      return this.friends;
   }

   private void installShutdownHook() {
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {
         try {
            this.save();
         } catch (Exception shutdownSaveFailure) {
            shutdownSaveFailure.printStackTrace();
            System.err.println(SHUTDOWN_SAVE_ERROR);
         }
      }));
   }
}
