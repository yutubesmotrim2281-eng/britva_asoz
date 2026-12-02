package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class WorldTemplate extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public String id = "";
   public String name = "";
   public String version = "";
   public String author = "";
   public String link = "";
   @Nullable
   public String image;
   public String trailer = "";
   public String recommendedPlayers = "";
   public WorldTemplate.WorldTemplateType type = WorldTemplate.WorldTemplateType.WORLD_TEMPLATE;

   public static WorldTemplate parse(JsonObject arg0_m99f663f9cf7d4a07) {
      WorldTemplate local1_1_m99f663f9cf7d4a07 = new WorldTemplate();

      try {
         local1_1_m99f663f9cf7d4a07.id = JsonUtils.getStringOr("id", arg0_m99f663f9cf7d4a07, "");
         local1_1_m99f663f9cf7d4a07.name = JsonUtils.getStringOr("name", arg0_m99f663f9cf7d4a07, "");
         local1_1_m99f663f9cf7d4a07.version = JsonUtils.getStringOr("version", arg0_m99f663f9cf7d4a07, "");
         local1_1_m99f663f9cf7d4a07.author = JsonUtils.getStringOr("author", arg0_m99f663f9cf7d4a07, "");
         local1_1_m99f663f9cf7d4a07.link = JsonUtils.getStringOr("link", arg0_m99f663f9cf7d4a07, "");
         local1_1_m99f663f9cf7d4a07.image = JsonUtils.getStringOr("image", arg0_m99f663f9cf7d4a07, null);
         local1_1_m99f663f9cf7d4a07.trailer = JsonUtils.getStringOr("trailer", arg0_m99f663f9cf7d4a07, "");
         local1_1_m99f663f9cf7d4a07.recommendedPlayers = JsonUtils.getStringOr("recommendedPlayers", arg0_m99f663f9cf7d4a07, "");
         local1_1_m99f663f9cf7d4a07.type = WorldTemplate.WorldTemplateType.valueOf(
            JsonUtils.getStringOr("type", arg0_m99f663f9cf7d4a07, WorldTemplate.WorldTemplateType.WORLD_TEMPLATE.name())
         );
      } catch (Exception local2_4_m99f663f9cf7d4a07) {
         LOGGER.error("Could not parse WorldTemplate: {}", local2_4_m99f663f9cf7d4a07.getMessage());
      }

      return local1_1_m99f663f9cf7d4a07;
   }

   @OnlyIn(Dist.CLIENT)
   public enum WorldTemplateType {
      WORLD_TEMPLATE,
      MINIGAME,
      ADVENTUREMAP,
      EXPERIENCE,
      INSPIRATION;
   }
}
