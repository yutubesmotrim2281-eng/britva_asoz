package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsServerAddress extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   public String address;
   @Nullable
   public String resourcePackUrl;
   @Nullable
   public String resourcePackHash;

   public static RealmsServerAddress parse(String arg0_m2333d697762dc5d1) {
      RealmsServerAddress local1_1_m2333d697762dc5d1 = new RealmsServerAddress();

      try {
         JsonObject local2_2_m2333d697762dc5d1 = JsonParser.parseString(arg0_m2333d697762dc5d1).getAsJsonObject();
         local1_1_m2333d697762dc5d1.address = JsonUtils.getStringOr("address", local2_2_m2333d697762dc5d1, null);
         local1_1_m2333d697762dc5d1.resourcePackUrl = JsonUtils.getStringOr("resourcePackUrl", local2_2_m2333d697762dc5d1, null);
         local1_1_m2333d697762dc5d1.resourcePackHash = JsonUtils.getStringOr("resourcePackHash", local2_2_m2333d697762dc5d1, null);
      } catch (Exception local2_5_m2333d697762dc5d1) {
         LOGGER.error("Could not parse RealmsServerAddress: {}", local2_5_m2333d697762dc5d1.getMessage());
      }

      return local1_1_m2333d697762dc5d1;
   }
}
