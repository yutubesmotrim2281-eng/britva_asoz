package com.mojang.realmsclient.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.ValueObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsServerList extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public List<RealmsServer> servers;

   public static com.mojang.realmsclient.dto.RealmsServerList parse(String arg0_m3b45b2b1ddfa24e0) {
      com.mojang.realmsclient.dto.RealmsServerList local1_1_m3b45b2b1ddfa24e0 = new com.mojang.realmsclient.dto.RealmsServerList();
      local1_1_m3b45b2b1ddfa24e0.servers = new ArrayList<>();

      try {
         JsonObject local2_3_m3b45b2b1ddfa24e0 = JsonParser.parseString(arg0_m3b45b2b1ddfa24e0).getAsJsonObject();
         if (local2_3_m3b45b2b1ddfa24e0.get("servers").isJsonArray()) {
            for (JsonElement local4_5_m3b45b2b1ddfa24e0 : local2_3_m3b45b2b1ddfa24e0.get("servers").getAsJsonArray()) {
               local1_1_m3b45b2b1ddfa24e0.servers.add(RealmsServer.parse(local4_5_m3b45b2b1ddfa24e0.getAsJsonObject()));
            }
         }
      } catch (Exception local2_9_m3b45b2b1ddfa24e0) {
         LOGGER.error("Could not parse McoServerList: {}", local2_9_m3b45b2b1ddfa24e0.getMessage());
      }

      return local1_1_m3b45b2b1ddfa24e0;
   }
}
