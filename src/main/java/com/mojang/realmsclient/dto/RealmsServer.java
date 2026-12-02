package com.mojang.realmsclient.dto;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.slf4j.Logger;
import com.mojang.realmsclient.dto.PlayerInfo;

@OnlyIn(Dist.CLIENT)
public class RealmsServer extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int NO_VALUE = -1;
   public long id;
   @Nullable
   public String remoteSubscriptionId;
   @Nullable
   public String name;
   public String motd;
   public RealmsServer.State state;
   @Nullable
   public String owner;
   public UUID ownerUUID = Util.NIL_UUID;
   public List<com.mojang.realmsclient.dto.PlayerInfo> players;
   public Map<Integer, RealmsWorldOptions> slots;
   public boolean expired;
   public boolean expiredTrial;
   public int daysLeft;
   public RealmsServer.WorldType worldType;
   public boolean isHardcore;
   public int gameMode;
   public int activeSlot;
   @Nullable
   public String minigameName;
   public int minigameId;
   @Nullable
   public String minigameImage;
   public long parentRealmId = -1L;
   @Nullable
   public String parentWorldName;
   public String activeVersion = "";
   public RealmsServer.Compatibility compatibility = RealmsServer.Compatibility.UNVERIFIABLE;

   public static RealmsServer parse(JsonObject arg0_m60258a2c752144d6) {
      RealmsServer local1_1_m60258a2c752144d6 = new RealmsServer();

      try {
         local1_1_m60258a2c752144d6.id = JsonUtils.getLongOr("id", arg0_m60258a2c752144d6, -1L);
         local1_1_m60258a2c752144d6.remoteSubscriptionId = JsonUtils.getStringOr("remoteSubscriptionId", arg0_m60258a2c752144d6, null);
         local1_1_m60258a2c752144d6.name = JsonUtils.getStringOr("name", arg0_m60258a2c752144d6, null);
         local1_1_m60258a2c752144d6.motd = JsonUtils.getStringOr("motd", arg0_m60258a2c752144d6, "");
         local1_1_m60258a2c752144d6.state = getState(JsonUtils.getStringOr("state", arg0_m60258a2c752144d6, RealmsServer.State.CLOSED.name()));
         local1_1_m60258a2c752144d6.owner = JsonUtils.getStringOr("owner", arg0_m60258a2c752144d6, null);
         if (arg0_m60258a2c752144d6.get("players") != null && arg0_m60258a2c752144d6.get("players").isJsonArray()) {
            local1_1_m60258a2c752144d6.players = parseInvited(arg0_m60258a2c752144d6.get("players").getAsJsonArray());
            sortInvited(local1_1_m60258a2c752144d6);
         } else {
            local1_1_m60258a2c752144d6.players = Lists.newArrayList();
         }

         local1_1_m60258a2c752144d6.daysLeft = JsonUtils.getIntOr("daysLeft", arg0_m60258a2c752144d6, 0);
         local1_1_m60258a2c752144d6.expired = JsonUtils.getBooleanOr("expired", arg0_m60258a2c752144d6, false);
         local1_1_m60258a2c752144d6.expiredTrial = JsonUtils.getBooleanOr("expiredTrial", arg0_m60258a2c752144d6, false);
         local1_1_m60258a2c752144d6.worldType = getWorldType(JsonUtils.getStringOr("worldType", arg0_m60258a2c752144d6, RealmsServer.WorldType.NORMAL.name()));
         local1_1_m60258a2c752144d6.isHardcore = JsonUtils.getBooleanOr("isHardcore", arg0_m60258a2c752144d6, false);
         local1_1_m60258a2c752144d6.gameMode = JsonUtils.getIntOr("gameMode", arg0_m60258a2c752144d6, -1);
         local1_1_m60258a2c752144d6.ownerUUID = JsonUtils.getUuidOr("ownerUUID", arg0_m60258a2c752144d6, Util.NIL_UUID);
         if (arg0_m60258a2c752144d6.get("slots") != null && arg0_m60258a2c752144d6.get("slots").isJsonArray()) {
            local1_1_m60258a2c752144d6.slots = parseSlots(arg0_m60258a2c752144d6.get("slots").getAsJsonArray());
         } else {
            local1_1_m60258a2c752144d6.slots = createEmptySlots();
         }

         local1_1_m60258a2c752144d6.minigameName = JsonUtils.getStringOr("minigameName", arg0_m60258a2c752144d6, null);
         local1_1_m60258a2c752144d6.activeSlot = JsonUtils.getIntOr("activeSlot", arg0_m60258a2c752144d6, -1);
         local1_1_m60258a2c752144d6.minigameId = JsonUtils.getIntOr("minigameId", arg0_m60258a2c752144d6, -1);
         local1_1_m60258a2c752144d6.minigameImage = JsonUtils.getStringOr("minigameImage", arg0_m60258a2c752144d6, null);
         local1_1_m60258a2c752144d6.parentRealmId = JsonUtils.getLongOr("parentWorldId", arg0_m60258a2c752144d6, -1L);
         local1_1_m60258a2c752144d6.parentWorldName = JsonUtils.getStringOr("parentWorldName", arg0_m60258a2c752144d6, null);
         local1_1_m60258a2c752144d6.activeVersion = JsonUtils.getStringOr("activeVersion", arg0_m60258a2c752144d6, "");
         local1_1_m60258a2c752144d6.compatibility = getCompatibility(
            JsonUtils.getStringOr("compatibility", arg0_m60258a2c752144d6, RealmsServer.Compatibility.UNVERIFIABLE.name())
         );
      } catch (Exception local2_8_m60258a2c752144d6) {
         LOGGER.error("Could not parse McoServer: {}", local2_8_m60258a2c752144d6.getMessage());
      }

      return local1_1_m60258a2c752144d6;
   }

   private static Map<Integer, RealmsWorldOptions> createEmptySlots() {
      Map<Integer, RealmsWorldOptions> local0_0_m5f390e55346028f9 = Maps.newHashMap();
      local0_0_m5f390e55346028f9.put(1, RealmsWorldOptions.createEmptyDefaults());
      local0_0_m5f390e55346028f9.put(2, RealmsWorldOptions.createEmptyDefaults());
      local0_0_m5f390e55346028f9.put(3, RealmsWorldOptions.createEmptyDefaults());
      return local0_0_m5f390e55346028f9;
   }

   public boolean needsUpgrade() {
      return this.compatibility.needsUpgrade();
   }

   private static Map<Integer, RealmsWorldOptions> parseSlots(JsonArray arg0_m8856641f165a58e5) {
      Map<Integer, RealmsWorldOptions> local1_1_m8856641f165a58e5 = Maps.newHashMap();

      for (JsonElement local3_3_m8856641f165a58e5 : arg0_m8856641f165a58e5) {
         try {
            JsonObject local4_4_m8856641f165a58e5 = local3_3_m8856641f165a58e5.getAsJsonObject();
            JsonElement local5_5_m8856641f165a58e5 = JsonParser.parseString(local4_4_m8856641f165a58e5.get("options").getAsString());
            RealmsSettings local6_6_m8856641f165a58e5 = parseSettings(local4_4_m8856641f165a58e5.get("settings"));
            RealmsWorldOptions local7_7_m8856641f165a58e5;
            if (local5_5_m8856641f165a58e5 == null) {
               local7_7_m8856641f165a58e5 = RealmsWorldOptions.createDefaults();
            } else {
               local7_7_m8856641f165a58e5 = RealmsWorldOptions.parse(local5_5_m8856641f165a58e5.getAsJsonObject(), local6_6_m8856641f165a58e5);
            }

            int local8_10_m8856641f165a58e5 = JsonUtils.getIntOr("slotId", local4_4_m8856641f165a58e5, -1);
            local1_1_m8856641f165a58e5.put(local8_10_m8856641f165a58e5, local7_7_m8856641f165a58e5);
         } catch (Exception var9) {
         }
      }

      for (int local2_15_m8856641f165a58e5 = 1; local2_15_m8856641f165a58e5 <= 3; local2_15_m8856641f165a58e5++) {
         if (!local1_1_m8856641f165a58e5.containsKey(local2_15_m8856641f165a58e5)) {
            local1_1_m8856641f165a58e5.put(local2_15_m8856641f165a58e5, RealmsWorldOptions.createEmptyDefaults());
         }
      }

      return local1_1_m8856641f165a58e5;
   }

   public String getDescription() {
      return this.motd;
   }

   private static void sortInvited(RealmsServer arg0_m855ba7619de79464) {
      arg0_m855ba7619de79464.players
         .sort(
            (arg0_m96f054ff96f9f90f, arg1_m96f054ff96f9f90f) -> ComparisonChain.start()
               .compareFalseFirst(arg1_m96f054ff96f9f90f.getAccepted(), arg0_m96f054ff96f9f90f.getAccepted())
               .compare(arg0_m96f054ff96f9f90f.getName().toLowerCase(Locale.ROOT), arg1_m96f054ff96f9f90f.getName().toLowerCase(Locale.ROOT))
               .result()
         );
   }

   public static RealmsServer parse(String arg0_mf05c4f310f2db85a) {
      try {
         return parse(new JsonParser().parse(arg0_mf05c4f310f2db85a).getAsJsonObject());
      } catch (Exception local1_3_mf05c4f310f2db85a) {
         LOGGER.error("Could not parse McoServer: {}", local1_3_mf05c4f310f2db85a.getMessage());
         return new RealmsServer();
      }
   }

   public String getWorldName(int arg0_mc52cefc5e79a8fd3) {
      return this.name == null
         ? this.slots.get(arg0_mc52cefc5e79a8fd3).getSlotName(arg0_mc52cefc5e79a8fd3)
         : this.name + " (" + this.slots.get(arg0_mc52cefc5e79a8fd3).getSlotName(arg0_mc52cefc5e79a8fd3) + ")";
   }

   public boolean needsDowngrade() {
      return this.compatibility.needsDowngrade();
   }

   public Map<Integer, RealmsWorldOptions> cloneSlots(Map<Integer, RealmsWorldOptions> arg0_m0e0e31c1bb26667c) {
      Map<Integer, RealmsWorldOptions> local2_1_m0e0e31c1bb26667c = Maps.newHashMap();

      for (Entry<Integer, RealmsWorldOptions> local4_3_m0e0e31c1bb26667c : arg0_m0e0e31c1bb26667c.entrySet()) {
         local2_1_m0e0e31c1bb26667c.put(local4_3_m0e0e31c1bb26667c.getKey(), local4_3_m0e0e31c1bb26667c.getValue().clone());
      }

      return local2_1_m0e0e31c1bb26667c;
   }

   private static RealmsServer.State getState(String arg0_m0338222bd1c70fca) {
      try {
         return RealmsServer.State.valueOf(arg0_m0338222bd1c70fca);
      } catch (Exception local1_3_m0338222bd1c70fca) {
         return RealmsServer.State.CLOSED;
      }
   }

   public boolean isCompatible() {
      return this.compatibility.isCompatible();
   }

   public boolean isMinigameActive() {
      return this.worldType == RealmsServer.WorldType.MINIGAME;
   }

   @Nullable
   public String getMinigameName() {
      return this.minigameName;
   }

   private static boolean readBoolean(JsonObject arg0_m5d0cb05df4fede0e, String arg1_m5d0cb05df4fede0e, boolean arg2_m5d0cb05df4fede0e) {
      String local3_1_m5d0cb05df4fede0e = JsonUtils.getStringOr("name", arg0_m5d0cb05df4fede0e, null);
      return local3_1_m5d0cb05df4fede0e != null && local3_1_m5d0cb05df4fede0e.equals(arg1_m5d0cb05df4fede0e)
         ? JsonUtils.getBooleanOr("value", arg0_m5d0cb05df4fede0e, arg2_m5d0cb05df4fede0e)
         : arg2_m5d0cb05df4fede0e;
   }

   public ServerData toServerData(String arg0_m6cf8a56d77a7a8b2) {
      return new ServerData(Objects.requireNonNullElse(this.name, "unknown server"), arg0_m6cf8a56d77a7a8b2, ServerData.Type.REALM);
   }

   public static RealmsServer.Compatibility getCompatibility(@Nullable String arg0_m8e97f5ec5eb38b80) {
      try {
         return RealmsServer.Compatibility.valueOf(arg0_m8e97f5ec5eb38b80);
      } catch (Exception local1_3_m8e97f5ec5eb38b80) {
         return RealmsServer.Compatibility.UNVERIFIABLE;
      }
   }

   public RealmsServer clone() {
      RealmsServer local1_1_m783d08ce4d98d468 = new RealmsServer();
      local1_1_m783d08ce4d98d468.id = this.id;
      local1_1_m783d08ce4d98d468.remoteSubscriptionId = this.remoteSubscriptionId;
      local1_1_m783d08ce4d98d468.name = this.name;
      local1_1_m783d08ce4d98d468.motd = this.motd;
      local1_1_m783d08ce4d98d468.state = this.state;
      local1_1_m783d08ce4d98d468.owner = this.owner;
      local1_1_m783d08ce4d98d468.players = this.players;
      local1_1_m783d08ce4d98d468.slots = this.cloneSlots(this.slots);
      local1_1_m783d08ce4d98d468.expired = this.expired;
      local1_1_m783d08ce4d98d468.expiredTrial = this.expiredTrial;
      local1_1_m783d08ce4d98d468.daysLeft = this.daysLeft;
      local1_1_m783d08ce4d98d468.worldType = this.worldType;
      local1_1_m783d08ce4d98d468.isHardcore = this.isHardcore;
      local1_1_m783d08ce4d98d468.gameMode = this.gameMode;
      local1_1_m783d08ce4d98d468.ownerUUID = this.ownerUUID;
      local1_1_m783d08ce4d98d468.minigameName = this.minigameName;
      local1_1_m783d08ce4d98d468.activeSlot = this.activeSlot;
      local1_1_m783d08ce4d98d468.minigameId = this.minigameId;
      local1_1_m783d08ce4d98d468.minigameImage = this.minigameImage;
      local1_1_m783d08ce4d98d468.parentWorldName = this.parentWorldName;
      local1_1_m783d08ce4d98d468.parentRealmId = this.parentRealmId;
      local1_1_m783d08ce4d98d468.activeVersion = this.activeVersion;
      local1_1_m783d08ce4d98d468.compatibility = this.compatibility;
      return local1_1_m783d08ce4d98d468;
   }

   private static RealmsSettings parseSettings(JsonElement arg0_m3549e3a8b1d6b827) {
      boolean local1_1_m3549e3a8b1d6b827 = false;
      if (arg0_m3549e3a8b1d6b827.isJsonArray()) {
         for (JsonElement local3_3_m3549e3a8b1d6b827 : arg0_m3549e3a8b1d6b827.getAsJsonArray()) {
            JsonObject local4_4_m3549e3a8b1d6b827 = local3_3_m3549e3a8b1d6b827.getAsJsonObject();
            local1_1_m3549e3a8b1d6b827 = readBoolean(local4_4_m3549e3a8b1d6b827, "hardcore", local1_1_m3549e3a8b1d6b827);
         }
      }

      return new RealmsSettings(local1_1_m3549e3a8b1d6b827);
   }

   @Override
   public boolean equals(Object arg0_mfe24636b28df3957) {
      if (arg0_mfe24636b28df3957 == null) {
         return false;
      }

      if (arg0_mfe24636b28df3957 == this) {
         return true;
      }

      if (arg0_mfe24636b28df3957.getClass() != this.getClass()) {
         return false;
      }

      RealmsServer local2_4_mfe24636b28df3957 = (RealmsServer)arg0_mfe24636b28df3957;
      return new EqualsBuilder()
         .append(this.id, local2_4_mfe24636b28df3957.id)
         .append(this.name, local2_4_mfe24636b28df3957.name)
         .append(this.motd, local2_4_mfe24636b28df3957.motd)
         .append(this.state, local2_4_mfe24636b28df3957.state)
         .append(this.owner, local2_4_mfe24636b28df3957.owner)
         .append(this.expired, local2_4_mfe24636b28df3957.expired)
         .append(this.worldType, this.worldType)
         .isEquals();
   }

   public void setName(String arg0_m06675a7571794d23) {
      this.name = arg0_m06675a7571794d23;
   }

   @Nullable
   public String getName() {
      return this.name;
   }

   public boolean isSnapshotRealm() {
      return this.parentRealmId != -1L;
   }

   private static List<com.mojang.realmsclient.dto.PlayerInfo> parseInvited(JsonArray arg0_m5fa43938ccac7c63) {
      List<com.mojang.realmsclient.dto.PlayerInfo> local1_1_m5fa43938ccac7c63 = Lists.newArrayList();

      for (JsonElement local3_3_m5fa43938ccac7c63 : arg0_m5fa43938ccac7c63) {
         try {
            JsonObject local4_4_m5fa43938ccac7c63 = local3_3_m5fa43938ccac7c63.getAsJsonObject();
            com.mojang.realmsclient.dto.PlayerInfo local5_5_m5fa43938ccac7c63 = new com.mojang.realmsclient.dto.PlayerInfo();
            local5_5_m5fa43938ccac7c63.setName(JsonUtils.getStringOr("name", local4_4_m5fa43938ccac7c63, null));
            local5_5_m5fa43938ccac7c63.setUuid(JsonUtils.getUuidOr("uuid", local4_4_m5fa43938ccac7c63, Util.NIL_UUID));
            local5_5_m5fa43938ccac7c63.setOperator(JsonUtils.getBooleanOr("operator", local4_4_m5fa43938ccac7c63, false));
            local5_5_m5fa43938ccac7c63.setAccepted(JsonUtils.getBooleanOr("accepted", local4_4_m5fa43938ccac7c63, false));
            local5_5_m5fa43938ccac7c63.setOnline(JsonUtils.getBooleanOr("online", local4_4_m5fa43938ccac7c63, false));
            local1_1_m5fa43938ccac7c63.add(local5_5_m5fa43938ccac7c63);
         } catch (Exception var6) {
         }
      }

      return local1_1_m5fa43938ccac7c63;
   }

   private static RealmsServer.WorldType getWorldType(String arg0_mf74a531f1e63f15d) {
      try {
         return RealmsServer.WorldType.valueOf(arg0_mf74a531f1e63f15d);
      } catch (Exception local1_3_mf74a531f1e63f15d) {
         return RealmsServer.WorldType.NORMAL;
      }
   }

   public void setDescription(String arg0_mc463bc1802a6f7ea) {
      this.motd = arg0_mc463bc1802a6f7ea;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.id, this.name, this.motd, this.state, this.owner, this.expired);
   }

   @OnlyIn(Dist.CLIENT)
   public enum Compatibility {
      UNVERIFIABLE,
      INCOMPATIBLE,
      RELEASE_TYPE_INCOMPATIBLE,
      NEEDS_DOWNGRADE,
      NEEDS_UPGRADE,
      COMPATIBLE;

      public boolean isCompatible() {
         return this == COMPATIBLE;
      }

      public boolean needsUpgrade() {
         return this == NEEDS_UPGRADE;
      }

      public boolean needsDowngrade() {
         return this == NEEDS_DOWNGRADE;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class McoServerComparator implements Comparator<RealmsServer> {
      private final String refOwner;

      public McoServerComparator(String arg0_m6017314b324a7a31) {
         this.refOwner = arg0_m6017314b324a7a31;
      }

      public int compare(RealmsServer arg0_m6ce11321b37a03ce, RealmsServer arg1_m6ce11321b37a03ce) {
         return ComparisonChain.start()
            .compareTrueFirst(arg0_m6ce11321b37a03ce.isSnapshotRealm(), arg1_m6ce11321b37a03ce.isSnapshotRealm())
            .compareTrueFirst(
               arg0_m6ce11321b37a03ce.state == RealmsServer.State.UNINITIALIZED, arg1_m6ce11321b37a03ce.state == RealmsServer.State.UNINITIALIZED
            )
            .compareTrueFirst(arg0_m6ce11321b37a03ce.expiredTrial, arg1_m6ce11321b37a03ce.expiredTrial)
            .compareTrueFirst(Objects.equals(arg0_m6ce11321b37a03ce.owner, this.refOwner), Objects.equals(arg1_m6ce11321b37a03ce.owner, this.refOwner))
            .compareFalseFirst(arg0_m6ce11321b37a03ce.expired, arg1_m6ce11321b37a03ce.expired)
            .compareTrueFirst(arg0_m6ce11321b37a03ce.state == RealmsServer.State.OPEN, arg1_m6ce11321b37a03ce.state == RealmsServer.State.OPEN)
            .compare(arg0_m6ce11321b37a03ce.id, arg1_m6ce11321b37a03ce.id)
            .result();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum State {
      CLOSED,
      OPEN,
      UNINITIALIZED;
   }

   @OnlyIn(Dist.CLIENT)
   public enum WorldType {
      NORMAL,
      MINIGAME,
      ADVENTUREMAP,
      EXPERIENCE,
      INSPIRATION;
   }
}
