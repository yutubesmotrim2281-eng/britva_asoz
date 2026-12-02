package net.minecraft.server.players;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.StringUtil;
import org.slf4j.Logger;

public class GameProfileCache {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int GAMEPROFILES_MRU_LIMIT = 1000;
   private static final int GAMEPROFILES_EXPIRATION_MONTHS = 1;
   private static boolean usesAuthentication;
   private final Map<String, GameProfileCache.GameProfileInfo> profilesByName = Maps.newConcurrentMap();
   private final Map<UUID, GameProfileCache.GameProfileInfo> profilesByUUID = Maps.newConcurrentMap();
   private final Map<String, CompletableFuture<Optional<GameProfile>>> requests = Maps.newConcurrentMap();
   private final GameProfileRepository profileRepository;
   private final Gson gson = new GsonBuilder().create();
   private final File file;
   private final AtomicLong operationCount = new AtomicLong();
   @Nullable
   private Executor executor;

   public void setExecutor(Executor arg0_mc88230320a8ce2d9) {
      this.executor = arg0_mc88230320a8ce2d9;
   }

   public CompletableFuture<Optional<GameProfile>> getAsync(String arg0_m75e2a625b1d396b7) {
      if (this.executor == null) {
         throw new IllegalStateException("No executor");
      }

      CompletableFuture<Optional<GameProfile>> local2_2_m75e2a625b1d396b7 = this.requests.get(arg0_m75e2a625b1d396b7);
      if (local2_2_m75e2a625b1d396b7 != null) {
         return local2_2_m75e2a625b1d396b7;
      }

      CompletableFuture<Optional<GameProfile>> local3_4_m75e2a625b1d396b7 = CompletableFuture.<Optional<GameProfile>>supplyAsync(
            () -> this.get(arg0_m75e2a625b1d396b7), Util.backgroundExecutor().forName("getProfile")
         )
         .whenCompleteAsync((arg1_m1549b048ded45180, arg2_m1549b048ded45180) -> this.requests.remove(arg0_m75e2a625b1d396b7), this.executor);
      this.requests.put(arg0_m75e2a625b1d396b7, local3_4_m75e2a625b1d396b7);
      return local3_4_m75e2a625b1d396b7;
   }

   public static void setUsesAuthentication(boolean arg0_m32db6850a98818bb) {
      usesAuthentication = arg0_m32db6850a98818bb;
   }

   private static DateFormat createDateFormat() {
      return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
   }

   public Optional<GameProfile> get(String arg0_mbe564fbbd7d5686c) {
      String local2_1_mbe564fbbd7d5686c = arg0_mbe564fbbd7d5686c.toLowerCase(Locale.ROOT);
      GameProfileCache.GameProfileInfo local3_2_mbe564fbbd7d5686c = this.profilesByName.get(local2_1_mbe564fbbd7d5686c);
      boolean local4_3_mbe564fbbd7d5686c = false;
      if (local3_2_mbe564fbbd7d5686c != null && new Date().getTime() >= local3_2_mbe564fbbd7d5686c.expirationDate.getTime()) {
         this.profilesByUUID.remove(local3_2_mbe564fbbd7d5686c.getProfile().getId());
         this.profilesByName.remove(local3_2_mbe564fbbd7d5686c.getProfile().getName().toLowerCase(Locale.ROOT));
         local4_3_mbe564fbbd7d5686c = true;
         local3_2_mbe564fbbd7d5686c = null;
      }

      Optional<GameProfile> local5_5_mbe564fbbd7d5686c;
      if (local3_2_mbe564fbbd7d5686c != null) {
         local3_2_mbe564fbbd7d5686c.setLastAccess(this.getNextOperation());
         local5_5_mbe564fbbd7d5686c = Optional.of(local3_2_mbe564fbbd7d5686c.getProfile());
      } else {
         local5_5_mbe564fbbd7d5686c = lookupGameProfile(this.profileRepository, local2_1_mbe564fbbd7d5686c);
         if (local5_5_mbe564fbbd7d5686c.isPresent()) {
            this.add(local5_5_mbe564fbbd7d5686c.get());
            local4_3_mbe564fbbd7d5686c = false;
         }
      }

      if (local4_3_mbe564fbbd7d5686c) {
         this.save();
      }

      return local5_5_mbe564fbbd7d5686c;
   }

   private static Optional<GameProfile> createUnknownProfile(String arg0_mc8dbf71b1d9017b4) {
      return usesAuthentication() ? Optional.empty() : Optional.of(UUIDUtil.createOfflineProfile(arg0_mc8dbf71b1d9017b4));
   }

   public void add(GameProfile arg0_m4afdedb7ebe08ded) {
      Calendar local2_1_m4afdedb7ebe08ded = Calendar.getInstance();
      local2_1_m4afdedb7ebe08ded.setTime(new Date());
      local2_1_m4afdedb7ebe08ded.add(2, 1);
      Date local3_2_m4afdedb7ebe08ded = local2_1_m4afdedb7ebe08ded.getTime();
      GameProfileCache.GameProfileInfo local4_3_m4afdedb7ebe08ded = new GameProfileCache.GameProfileInfo(arg0_m4afdedb7ebe08ded, local3_2_m4afdedb7ebe08ded);
      this.safeAdd(local4_3_m4afdedb7ebe08ded);
      this.save();
   }

   public Optional<GameProfile> get(UUID arg0_mcefd7a742e55bdd6) {
      GameProfileCache.GameProfileInfo local2_1_mcefd7a742e55bdd6 = this.profilesByUUID.get(arg0_mcefd7a742e55bdd6);
      if (local2_1_mcefd7a742e55bdd6 == null) {
         return Optional.empty();
      }

      local2_1_mcefd7a742e55bdd6.setLastAccess(this.getNextOperation());
      return Optional.of(local2_1_mcefd7a742e55bdd6.getProfile());
   }

   private void safeAdd(GameProfileCache.GameProfileInfo arg0_ma1b243f75724b632) {
      GameProfile local2_1_ma1b243f75724b632 = arg0_ma1b243f75724b632.getProfile();
      arg0_ma1b243f75724b632.setLastAccess(this.getNextOperation());
      this.profilesByName.put(local2_1_ma1b243f75724b632.getName().toLowerCase(Locale.ROOT), arg0_ma1b243f75724b632);
      this.profilesByUUID.put(local2_1_ma1b243f75724b632.getId(), arg0_ma1b243f75724b632);
   }

   private Stream<GameProfileCache.GameProfileInfo> getTopMRUProfiles(int arg0_m30670792458be67f) {
      return ImmutableList.copyOf(this.profilesByUUID.values())
         .stream()
         .sorted(Comparator.comparing(GameProfileCache.GameProfileInfo::getLastAccess).reversed())
         .limit(arg0_m30670792458be67f);
   }

   private static JsonElement writeGameProfile(GameProfileCache.GameProfileInfo arg0_mb4c4429f734f68d5, DateFormat arg1_mb4c4429f734f68d5) {
      JsonObject local2_1_mb4c4429f734f68d5 = new JsonObject();
      local2_1_mb4c4429f734f68d5.addProperty("name", arg0_mb4c4429f734f68d5.getProfile().getName());
      local2_1_mb4c4429f734f68d5.addProperty("uuid", arg0_mb4c4429f734f68d5.getProfile().getId().toString());
      local2_1_mb4c4429f734f68d5.addProperty("expiresOn", arg1_mb4c4429f734f68d5.format(arg0_mb4c4429f734f68d5.getExpirationDate()));
      return local2_1_mb4c4429f734f68d5;
   }

   public void clearExecutor() {
      this.executor = null;
   }

   public List<GameProfileCache.GameProfileInfo> load() {
      List<GameProfileCache.GameProfileInfo> local1_1_med667c98286e1113 = Lists.newArrayList();

      try {
         Object local2_8_med667c98286e1113;
         try (Reader local3_2_med667c98286e1113 = Files.newReader(this.file, StandardCharsets.UTF_8)) {
            JsonArray local4_3_med667c98286e1113 = this.gson.fromJson(local3_2_med667c98286e1113, JsonArray.class);
            if (local4_3_med667c98286e1113 != null) {
               DateFormat local5_4_med667c98286e1113 = createDateFormat();
               local4_3_med667c98286e1113.forEach(
                  arg2_mf58eb49c7e374eb0 -> readGameProfile(arg2_mf58eb49c7e374eb0, local5_4_med667c98286e1113).ifPresent(local1_1_med667c98286e1113::add)
               );
               return local1_1_med667c98286e1113;
            }

            local2_8_med667c98286e1113 = local1_1_med667c98286e1113;
         }

         return (List<GameProfileCache.GameProfileInfo>)local2_8_med667c98286e1113;
      } catch (FileNotFoundException var9) {
      } catch (JsonParseException | IOException local2_18_med667c98286e1113) {
         LOGGER.warn("Failed to load profile cache {}", this.file, local2_18_med667c98286e1113);
      }

      return local1_1_med667c98286e1113;
   }

   private static Optional<GameProfile> lookupGameProfile(GameProfileRepository arg0_me21ead894fc49069, String arg1_me21ead894fc49069) {
      if (!StringUtil.isValidPlayerName(arg1_me21ead894fc49069)) {
         return createUnknownProfile(arg1_me21ead894fc49069);
      }

      final AtomicReference<GameProfile> local2_2_me21ead894fc49069 = new AtomicReference<>();
      ProfileLookupCallback local3_3_me21ead894fc49069 = new ProfileLookupCallback() {
         @Override
         public void onProfileLookupFailed(String var1, Exception var2) {
            local2_2_me21ead894fc49069.set(null);
         }

         @Override
         public void onProfileLookupSucceeded(GameProfile var1) {
            local2_2_me21ead894fc49069.set(var1);
         }
      };
      arg0_me21ead894fc49069.findProfilesByNames(new String[]{arg1_me21ead894fc49069}, local3_3_me21ead894fc49069);
      GameProfile local4_4_me21ead894fc49069 = local2_2_me21ead894fc49069.get();
      return local4_4_me21ead894fc49069 != null ? Optional.of(local4_4_me21ead894fc49069) : createUnknownProfile(arg1_me21ead894fc49069);
   }

   private static Optional<GameProfileCache.GameProfileInfo> readGameProfile(JsonElement arg0_m3de1ed13afb6462e, DateFormat arg1_m3de1ed13afb6462e) {
      if (arg0_m3de1ed13afb6462e.isJsonObject()) {
         JsonObject local2_1_m3de1ed13afb6462e = arg0_m3de1ed13afb6462e.getAsJsonObject();
         JsonElement local3_2_m3de1ed13afb6462e = local2_1_m3de1ed13afb6462e.get("name");
         JsonElement local4_3_m3de1ed13afb6462e = local2_1_m3de1ed13afb6462e.get("uuid");
         JsonElement local5_4_m3de1ed13afb6462e = local2_1_m3de1ed13afb6462e.get("expiresOn");
         if (local3_2_m3de1ed13afb6462e != null && local4_3_m3de1ed13afb6462e != null) {
            String local6_5_m3de1ed13afb6462e = local4_3_m3de1ed13afb6462e.getAsString();
            String local7_6_m3de1ed13afb6462e = local3_2_m3de1ed13afb6462e.getAsString();
            Date local8_7_m3de1ed13afb6462e = null;
            if (local5_4_m3de1ed13afb6462e != null) {
               try {
                  local8_7_m3de1ed13afb6462e = arg1_m3de1ed13afb6462e.parse(local5_4_m3de1ed13afb6462e.getAsString());
               } catch (ParseException var12) {
               }
            }

            if (local7_6_m3de1ed13afb6462e != null && local6_5_m3de1ed13afb6462e != null && local8_7_m3de1ed13afb6462e != null) {
               UUID local9_13_m3de1ed13afb6462e;
               try {
                  local9_13_m3de1ed13afb6462e = UUID.fromString(local6_5_m3de1ed13afb6462e);
               } catch (Throwable local10_15_m3de1ed13afb6462e) {
                  return Optional.empty();
               }

               return Optional.of(
                  new GameProfileCache.GameProfileInfo(new GameProfile(local9_13_m3de1ed13afb6462e, local7_6_m3de1ed13afb6462e), local8_7_m3de1ed13afb6462e)
               );
            } else {
               return Optional.empty();
            }
         } else {
            return Optional.empty();
         }
      } else {
         return Optional.empty();
      }
   }

   private long getNextOperation() {
      return this.operationCount.incrementAndGet();
   }

   public void save() {
      JsonArray local1_1_m4eb3410c44fc129b = new JsonArray();
      DateFormat local2_2_m4eb3410c44fc129b = createDateFormat();
      this.getTopMRUProfiles(1000)
         .forEach(arg2_m324f76e0b6c9afa8 -> local1_1_m4eb3410c44fc129b.add(writeGameProfile(arg2_m324f76e0b6c9afa8, local2_2_m4eb3410c44fc129b)));
      String local3_3_m4eb3410c44fc129b = this.gson.toJson(local1_1_m4eb3410c44fc129b);

      try (Writer local4_4_m4eb3410c44fc129b = Files.newWriter(this.file, StandardCharsets.UTF_8)) {
         local4_4_m4eb3410c44fc129b.write(local3_3_m4eb3410c44fc129b);
      } catch (IOException var9) {
      }
   }

   private static boolean usesAuthentication() {
      return usesAuthentication;
   }

   public GameProfileCache(GameProfileRepository arg0_m4e9031540d6a2bf7, File arg1_m4e9031540d6a2bf7) {
      this.profileRepository = arg0_m4e9031540d6a2bf7;
      this.file = arg1_m4e9031540d6a2bf7;
      Lists.reverse(this.load()).forEach(this::safeAdd);
   }

   static class GameProfileInfo {
      private final GameProfile profile;
      final Date expirationDate;
      private volatile long lastAccess;

      public void setLastAccess(long arg0_m548d593acb8f6ab1) {
         this.lastAccess = arg0_m548d593acb8f6ab1;
      }

      public long getLastAccess() {
         return this.lastAccess;
      }

      public GameProfile getProfile() {
         return this.profile;
      }

      public Date getExpirationDate() {
         return this.expirationDate;
      }

      GameProfileInfo(GameProfile arg0_m702b060c0ef22bd6, Date arg1_m702b060c0ef22bd6) {
         this.profile = arg0_m702b060c0ef22bd6;
         this.expirationDate = arg1_m702b060c0ef22bd6;
      }
   }
}
