package net.minecraft.client;

import com.mojang.util.UndashedUuid;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class User {
   private final String name;
   private final UUID uuid;
   private final String accessToken;
   private final Optional<String> xuid;
   private final Optional<String> clientId;
   private final User.Type type;

   public String getName() {
      return this.name;
   }

   public String getSessionId() {
      return "token:" + this.accessToken + ":" + UndashedUuid.toString(this.uuid);
   }

   public User.Type getType() {
      return this.type;
   }

   public UUID getProfileId() {
      return this.uuid;
   }

   public String getAccessToken() {
      return this.accessToken;
   }

   public Optional<String> getXuid() {
      return this.xuid;
   }

   public User(String var1, UUID var2, String var3, Optional<String> var4, Optional<String> var5, User.Type var6) {
      this.name = var1;
      this.uuid = var2;
      this.accessToken = var3;
      this.xuid = var4;
      this.clientId = var5;
      this.type = var6;
   }

   public Optional<String> getClientId() {
      return this.clientId;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Type {
      LEGACY("legacy"),
      MOJANG("mojang"),
      MSA("msa");

      private static final Map<String, User.Type> BY_NAME = Arrays.stream(values()).collect(Collectors.toMap(var0 -> var0.name, Function.identity()));
      private final String name;

      Type(String var3) {
         this.name = var3;
      }

      @Nullable
      public static User.Type byName(String var0) {
         return BY_NAME.get(var0.toLowerCase(Locale.ROOT));
      }

      public String getName() {
         return this.name;
      }
   }
}
