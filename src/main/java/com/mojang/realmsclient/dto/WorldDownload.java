package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class WorldDownload extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public String downloadLink;
   public String resourcePackUrl;
   public String resourcePackHash;

   public static WorldDownload parse(String arg0_md26004504ad0ced5) {
      JsonParser local1_1_md26004504ad0ced5 = new JsonParser();
      JsonObject local2_2_md26004504ad0ced5 = local1_1_md26004504ad0ced5.parse(arg0_md26004504ad0ced5).getAsJsonObject();
      WorldDownload local3_3_md26004504ad0ced5 = new WorldDownload();

      try {
         local3_3_md26004504ad0ced5.downloadLink = JsonUtils.getStringOr("downloadLink", local2_2_md26004504ad0ced5, "");
         local3_3_md26004504ad0ced5.resourcePackUrl = JsonUtils.getStringOr("resourcePackUrl", local2_2_md26004504ad0ced5, "");
         local3_3_md26004504ad0ced5.resourcePackHash = JsonUtils.getStringOr("resourcePackHash", local2_2_md26004504ad0ced5, "");
      } catch (Exception local4_6_md26004504ad0ced5) {
         LOGGER.error("Could not parse WorldDownload: {}", local4_6_md26004504ad0ced5.getMessage());
      }

      return local3_3_md26004504ad0ced5;
   }
}
