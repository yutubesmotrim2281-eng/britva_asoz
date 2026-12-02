package com.mojang.realmsclient.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class WorldTemplatePaginatedList extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public List<WorldTemplate> templates;
   public int page;
   public int size;
   public int total;

   public WorldTemplatePaginatedList() {
   }

   public boolean isLastPage() {
      return this.page * this.size >= this.total && this.page > 0 && this.total > 0 && this.size > 0;
   }

   public WorldTemplatePaginatedList(int arg0_m20b8e5d861fc15f5) {
      this.templates = Collections.emptyList();
      this.page = 0;
      this.size = arg0_m20b8e5d861fc15f5;
      this.total = -1;
   }

   public static WorldTemplatePaginatedList parse(String arg0_mc4a6d1fd57a08233) {
      WorldTemplatePaginatedList local1_1_mc4a6d1fd57a08233 = new WorldTemplatePaginatedList();
      local1_1_mc4a6d1fd57a08233.templates = Lists.newArrayList();

      try {
         JsonParser local2_3_mc4a6d1fd57a08233 = new JsonParser();
         JsonObject local3_4_mc4a6d1fd57a08233 = local2_3_mc4a6d1fd57a08233.parse(arg0_mc4a6d1fd57a08233).getAsJsonObject();
         if (local3_4_mc4a6d1fd57a08233.get("templates").isJsonArray()) {
            Iterator<JsonElement> local4_5_mc4a6d1fd57a08233 = local3_4_mc4a6d1fd57a08233.get("templates").getAsJsonArray().iterator();

            while (local4_5_mc4a6d1fd57a08233.hasNext()) {
               local1_1_mc4a6d1fd57a08233.templates.add(WorldTemplate.parse(local4_5_mc4a6d1fd57a08233.next().getAsJsonObject()));
            }
         }

         local1_1_mc4a6d1fd57a08233.page = JsonUtils.getIntOr("page", local3_4_mc4a6d1fd57a08233, 0);
         local1_1_mc4a6d1fd57a08233.size = JsonUtils.getIntOr("size", local3_4_mc4a6d1fd57a08233, 0);
         local1_1_mc4a6d1fd57a08233.total = JsonUtils.getIntOr("total", local3_4_mc4a6d1fd57a08233, 0);
      } catch (Exception local2_9_mc4a6d1fd57a08233) {
         LOGGER.error("Could not parse WorldTemplatePaginatedList: {}", local2_9_mc4a6d1fd57a08233.getMessage());
      }

      return local1_1_mc4a6d1fd57a08233;
   }
}
