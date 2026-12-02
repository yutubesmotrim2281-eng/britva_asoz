package com.mojang.realmsclient.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.dto.ValueObject;
import java.util.Iterator;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class BackupList extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public List<Backup> backups;

   public static com.mojang.realmsclient.dto.BackupList parse(String arg0_m47a7bd580221183e) {
      JsonParser local1_1_m47a7bd580221183e = new JsonParser();
      com.mojang.realmsclient.dto.BackupList local2_2_m47a7bd580221183e = new com.mojang.realmsclient.dto.BackupList();
      local2_2_m47a7bd580221183e.backups = Lists.newArrayList();

      try {
         JsonElement local3_4_m47a7bd580221183e = local1_1_m47a7bd580221183e.parse(arg0_m47a7bd580221183e).getAsJsonObject().get("backups");
         if (local3_4_m47a7bd580221183e.isJsonArray()) {
            Iterator<JsonElement> local4_5_m47a7bd580221183e = local3_4_m47a7bd580221183e.getAsJsonArray().iterator();

            while (local4_5_m47a7bd580221183e.hasNext()) {
               local2_2_m47a7bd580221183e.backups.add(Backup.parse(local4_5_m47a7bd580221183e.next()));
            }
         }
      } catch (Exception local3_8_m47a7bd580221183e) {
         LOGGER.error("Could not parse BackupList: {}", local3_8_m47a7bd580221183e.getMessage());
      }

      return local2_2_m47a7bd580221183e;
   }
}
