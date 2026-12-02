package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.util.Objects;

public class ServerOpList extends StoredUserList<GameProfile, ServerOpListEntry> {
   protected String getKeyForUser(GameProfile arg0_m123518dd252853bf) {
      return arg0_m123518dd252853bf.getId().toString();
   }

   @Override
   protected StoredUserEntry<GameProfile> createEntry(JsonObject arg0_m8eb7f7d4fe4179f2) {
      return new ServerOpListEntry(arg0_m8eb7f7d4fe4179f2);
   }

   public boolean canBypassPlayerLimit(GameProfile arg0_m3ec168e0034e6a58) {
      ServerOpListEntry local2_1_m3ec168e0034e6a58 = this.get(arg0_m3ec168e0034e6a58);
      return local2_1_m3ec168e0034e6a58 != null ? local2_1_m3ec168e0034e6a58.getBypassesPlayerLimit() : false;
   }

   @Override
   public String[] getUserList() {
      return this.getEntries().stream().map(StoredUserEntry::getUser).filter(Objects::nonNull).map(GameProfile::getName).toArray(String[]::new);
   }

   public ServerOpList(File arg0_mbc117e847f731027) {
      super(arg0_mbc117e847f731027);
   }
}
