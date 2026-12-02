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
public class RealmsNews extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   public String newsLink;

   public static RealmsNews parse(String arg0_m99627ff30a2fdd80) {
      RealmsNews local1_1_m99627ff30a2fdd80 = new RealmsNews();

      try {
         JsonObject local2_2_m99627ff30a2fdd80 = JsonParser.parseString(arg0_m99627ff30a2fdd80).getAsJsonObject();
         local1_1_m99627ff30a2fdd80.newsLink = JsonUtils.getStringOr("newsLink", local2_2_m99627ff30a2fdd80, null);
      } catch (Exception local2_5_m99627ff30a2fdd80) {
         LOGGER.error("Could not parse RealmsNews: {}", local2_5_m99627ff30a2fdd80.getMessage());
      }

      return local1_1_m99627ff30a2fdd80;
   }
}
