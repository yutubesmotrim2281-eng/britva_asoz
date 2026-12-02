package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.util.Objects;

public class UserBanList extends StoredUserList<GameProfile, UserBanListEntry> {
   public UserBanList(File arg0_mbcb4db15ec499731) {
      super(arg0_mbcb4db15ec499731);
   }

   @Override
   public String[] getUserList() {
      return this.getEntries().stream().map(StoredUserEntry::getUser).filter(Objects::nonNull).map(GameProfile::getName).toArray(String[]::new);
   }

   public boolean isBanned(GameProfile arg0_m0994d02c87cbc06a) {
      return this.contains(arg0_m0994d02c87cbc06a);
   }

   protected String getKeyForUser(GameProfile arg0_me47abb2b9855606f) {
      return arg0_me47abb2b9855606f.getId().toString();
   }

   @Override
   protected StoredUserEntry<GameProfile> createEntry(JsonObject arg0_mfbd6780c4768c0ac) {
      return new UserBanListEntry(arg0_mfbd6780c4768c0ac);
   }
}
