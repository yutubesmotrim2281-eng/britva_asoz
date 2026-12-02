package com.mojang.realmsclient.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ServerActivityList extends ValueObject {
   public long periodInMillis;
   public List<ServerActivity> serverActivities = Lists.newArrayList();

   public static ServerActivityList parse(String arg0_m7a48d7f045ca1468) {
      ServerActivityList local1_1_m7a48d7f045ca1468 = new ServerActivityList();
      JsonParser local2_2_m7a48d7f045ca1468 = new JsonParser();

      try {
         JsonElement local3_3_m7a48d7f045ca1468 = local2_2_m7a48d7f045ca1468.parse(arg0_m7a48d7f045ca1468);
         JsonObject local4_4_m7a48d7f045ca1468 = local3_3_m7a48d7f045ca1468.getAsJsonObject();
         local1_1_m7a48d7f045ca1468.periodInMillis = JsonUtils.getLongOr("periodInMillis", local4_4_m7a48d7f045ca1468, -1L);
         JsonElement local5_5_m7a48d7f045ca1468 = local4_4_m7a48d7f045ca1468.get("playerActivityDto");
         if (local5_5_m7a48d7f045ca1468 != null && local5_5_m7a48d7f045ca1468.isJsonArray()) {
            for (JsonElement local7_7_m7a48d7f045ca1468 : local5_5_m7a48d7f045ca1468.getAsJsonArray()) {
               ServerActivity local8_8_m7a48d7f045ca1468 = ServerActivity.parse(local7_7_m7a48d7f045ca1468.getAsJsonObject());
               local1_1_m7a48d7f045ca1468.serverActivities.add(local8_8_m7a48d7f045ca1468);
            }
         }
      } catch (Exception var9) {
      }

      return local1_1_m7a48d7f045ca1468;
   }
}
