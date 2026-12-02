package com.mojang.realmsclient.dto;

import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.realmsclient.dto.ValueObject;
import java.util.Set;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Ops extends ValueObject {
   public Set<String> ops = Sets.newHashSet();

   public static com.mojang.realmsclient.dto.Ops parse(String arg0_m3c5173107360191c) {
      com.mojang.realmsclient.dto.Ops local1_1_m3c5173107360191c = new com.mojang.realmsclient.dto.Ops();
      JsonParser local2_2_m3c5173107360191c = new JsonParser();

      try {
         JsonElement local3_3_m3c5173107360191c = local2_2_m3c5173107360191c.parse(arg0_m3c5173107360191c);
         JsonObject local4_4_m3c5173107360191c = local3_3_m3c5173107360191c.getAsJsonObject();
         JsonElement local5_5_m3c5173107360191c = local4_4_m3c5173107360191c.get("ops");
         if (local5_5_m3c5173107360191c.isJsonArray()) {
            for (JsonElement local7_7_m3c5173107360191c : local5_5_m3c5173107360191c.getAsJsonArray()) {
               local1_1_m3c5173107360191c.ops.add(local7_7_m3c5173107360191c.getAsString());
            }
         }
      } catch (Exception var8) {
      }

      return local1_1_m3c5173107360191c;
   }
}
