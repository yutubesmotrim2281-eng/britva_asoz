package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.util.Objects;

public class UserWhiteList extends StoredUserList<GameProfile, UserWhiteListEntry> {
   @Override
   protected StoredUserEntry<GameProfile> createEntry(JsonObject arg0_md0214f505b7b6b6f) {
      return new UserWhiteListEntry(arg0_md0214f505b7b6b6f);
   }

   protected String getKeyForUser(GameProfile arg0_ma4b374f4e7e9595f) {
      return arg0_ma4b374f4e7e9595f.getId().toString();
   }

   public UserWhiteList(File arg0_mc1ca45815d2cb48b) {
      super(arg0_mc1ca45815d2cb48b);
   }

   public boolean isWhiteListed(GameProfile arg0_mb4a6172d2628e475) {
      return this.contains(arg0_mb4a6172d2628e475);
   }

   @Override
   public String[] getUserList() {
      return this.getEntries().stream().map(StoredUserEntry::getUser).filter(Objects::nonNull).map(GameProfile::getName).toArray(String[]::new);
   }
}
