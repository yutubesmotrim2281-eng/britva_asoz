package com.mojang.realmsclient.dto;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.Date;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class Backup extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public String backupId;
   public Date lastModifiedDate;
   public long size;
   private boolean uploadedVersion;
   public Map<String, String> metadata = Maps.newHashMap();
   public Map<String, String> changeList = Maps.newHashMap();

   public boolean isUploadedVersion() {
      return this.uploadedVersion;
   }

   public static Backup parse(JsonElement arg0_mebed1a0d83646640) {
      JsonObject local1_1_mebed1a0d83646640 = arg0_mebed1a0d83646640.getAsJsonObject();
      Backup local2_2_mebed1a0d83646640 = new Backup();

      try {
         local2_2_mebed1a0d83646640.backupId = JsonUtils.getStringOr("backupId", local1_1_mebed1a0d83646640, "");
         local2_2_mebed1a0d83646640.lastModifiedDate = JsonUtils.getDateOr("lastModifiedDate", local1_1_mebed1a0d83646640);
         local2_2_mebed1a0d83646640.size = JsonUtils.getLongOr("size", local1_1_mebed1a0d83646640, 0L);
         if (local1_1_mebed1a0d83646640.has("metadata")) {
            JsonObject local3_3_mebed1a0d83646640 = local1_1_mebed1a0d83646640.getAsJsonObject("metadata");

            for (Entry<String, JsonElement> local5_5_mebed1a0d83646640 : local3_3_mebed1a0d83646640.entrySet()) {
               if (!local5_5_mebed1a0d83646640.getValue().isJsonNull()) {
                  local2_2_mebed1a0d83646640.metadata.put(local5_5_mebed1a0d83646640.getKey(), local5_5_mebed1a0d83646640.getValue().getAsString());
               }
            }
         }
      } catch (Exception local3_9_mebed1a0d83646640) {
         LOGGER.error("Could not parse Backup: {}", local3_9_mebed1a0d83646640.getMessage());
      }

      return local2_2_mebed1a0d83646640;
   }

   public void setUploadedVersion(boolean arg0_m9b55bf7e41100871) {
      this.uploadedVersion = arg0_m9b55bf7e41100871;
   }
}
