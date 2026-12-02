package com.mojang.realmsclient.dto;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsServerPlayerLists extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public Map<Long, List<ProfileResult>> servers = Map.of();

   public List<ProfileResult> getProfileResultsFor(long arg0_m87800fe661350e8a) {
      List<ProfileResult> local3_1_m87800fe661350e8a = this.servers.get(arg0_m87800fe661350e8a);
      return local3_1_m87800fe661350e8a != null ? local3_1_m87800fe661350e8a : List.of();
   }

   public static RealmsServerPlayerLists parse(String arg0_me2fcc31094004e67) {
      RealmsServerPlayerLists local1_1_me2fcc31094004e67 = new RealmsServerPlayerLists();
      Builder<Long, List<ProfileResult>> local2_2_me2fcc31094004e67 = ImmutableMap.builder();

      try {
         JsonObject local3_3_me2fcc31094004e67 = GsonHelper.parse(arg0_me2fcc31094004e67);
         if (GsonHelper.isArrayNode(local3_3_me2fcc31094004e67, "lists")) {
            for (JsonElement local5_5_me2fcc31094004e67 : local3_3_me2fcc31094004e67.getAsJsonArray("lists")) {
               JsonObject local6_6_me2fcc31094004e67 = local5_5_me2fcc31094004e67.getAsJsonObject();
               String local7_7_me2fcc31094004e67 = JsonUtils.getStringOr("playerList", local6_6_me2fcc31094004e67, null);
               List<ProfileResult> local8_9_me2fcc31094004e67;
               if (local7_7_me2fcc31094004e67 != null) {
                  JsonElement local9_8_me2fcc31094004e67 = JsonParser.parseString(local7_7_me2fcc31094004e67);
                  if (local9_8_me2fcc31094004e67.isJsonArray()) {
                     local8_9_me2fcc31094004e67 = parsePlayers(local9_8_me2fcc31094004e67.getAsJsonArray());
                  } else {
                     local8_9_me2fcc31094004e67 = Lists.newArrayList();
                  }
               } else {
                  local8_9_me2fcc31094004e67 = Lists.newArrayList();
               }

               local2_2_me2fcc31094004e67.put(JsonUtils.getLongOr("serverId", local6_6_me2fcc31094004e67, -1L), local8_9_me2fcc31094004e67);
            }
         }
      } catch (Exception local3_17_me2fcc31094004e67) {
         LOGGER.error("Could not parse RealmsServerPlayerLists: {}", local3_17_me2fcc31094004e67.getMessage());
      }

      local1_1_me2fcc31094004e67.servers = local2_2_me2fcc31094004e67.build();
      return local1_1_me2fcc31094004e67;
   }

   private static List<ProfileResult> parsePlayers(JsonArray arg0_mdad13146b6a9c2b0) {
      List<ProfileResult> local1_1_mdad13146b6a9c2b0 = new ArrayList<>(arg0_mdad13146b6a9c2b0.size());
      MinecraftSessionService local2_2_mdad13146b6a9c2b0 = Minecraft.getInstance().getMinecraftSessionService();

      for (JsonElement local4_4_mdad13146b6a9c2b0 : arg0_mdad13146b6a9c2b0) {
         if (local4_4_mdad13146b6a9c2b0.isJsonObject()) {
            UUID local5_5_mdad13146b6a9c2b0 = JsonUtils.getUuidOr("playerId", local4_4_mdad13146b6a9c2b0.getAsJsonObject(), null);
            if (local5_5_mdad13146b6a9c2b0 != null && !Minecraft.getInstance().isLocalPlayer(local5_5_mdad13146b6a9c2b0)) {
               try {
                  ProfileResult local6_7_mdad13146b6a9c2b0 = local2_2_mdad13146b6a9c2b0.fetchProfile(local5_5_mdad13146b6a9c2b0, false);
                  if (local6_7_mdad13146b6a9c2b0 != null) {
                     local1_1_mdad13146b6a9c2b0.add(local6_7_mdad13146b6a9c2b0);
                  }
               } catch (Exception local6_10_mdad13146b6a9c2b0) {
                  LOGGER.error("Could not get name for {}", local5_5_mdad13146b6a9c2b0, local6_10_mdad13146b6a9c2b0);
               }
            }
         }
      }

      return local1_1_mdad13146b6a9c2b0;
   }
}
