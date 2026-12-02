package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import javax.annotation.Nullable;

public class ServerOpListEntry extends StoredUserEntry<GameProfile> {
   private final int level;
   private final boolean bypassesPlayerLimit;

   public ServerOpListEntry(GameProfile arg0_mdc6bb70c858c3ae8, int arg1_mdc6bb70c858c3ae8, boolean arg2_mdc6bb70c858c3ae8) {
      super(arg0_mdc6bb70c858c3ae8);
      this.level = arg1_mdc6bb70c858c3ae8;
      this.bypassesPlayerLimit = arg2_mdc6bb70c858c3ae8;
   }

   public boolean getBypassesPlayerLimit() {
      return this.bypassesPlayerLimit;
   }

   @Override
   protected void serialize(JsonObject arg0_m0f2bedc92cb60383) {
      if (this.getUser() != null) {
         arg0_m0f2bedc92cb60383.addProperty("uuid", this.getUser().getId().toString());
         arg0_m0f2bedc92cb60383.addProperty("name", this.getUser().getName());
         arg0_m0f2bedc92cb60383.addProperty("level", this.level);
         arg0_m0f2bedc92cb60383.addProperty("bypassesPlayerLimit", this.bypassesPlayerLimit);
      }
   }

   @Nullable
   private static GameProfile createGameProfile(JsonObject arg0_mf613f5135715426a) {
      if (arg0_mf613f5135715426a.has("uuid") && arg0_mf613f5135715426a.has("name")) {
         String local1_1_mf613f5135715426a = arg0_mf613f5135715426a.get("uuid").getAsString();

         UUID local2_2_mf613f5135715426a;
         try {
            local2_2_mf613f5135715426a = UUID.fromString(local1_1_mf613f5135715426a);
         } catch (Throwable local3_4_mf613f5135715426a) {
            return null;
         }

         return new GameProfile(local2_2_mf613f5135715426a, arg0_mf613f5135715426a.get("name").getAsString());
      } else {
         return null;
      }
   }

   public ServerOpListEntry(JsonObject arg0_m56f3c2ac560b680b) {
      super(createGameProfile(arg0_m56f3c2ac560b680b));
      this.level = arg0_m56f3c2ac560b680b.has("level") ? arg0_m56f3c2ac560b680b.get("level").getAsInt() : 0;
      this.bypassesPlayerLimit = arg0_m56f3c2ac560b680b.has("bypassesPlayerLimit") && arg0_m56f3c2ac560b680b.get("bypassesPlayerLimit").getAsBoolean();
   }

   public int getLevel() {
      return this.level;
   }
}
