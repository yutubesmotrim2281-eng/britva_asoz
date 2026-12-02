package com.mojang.realmsclient.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.PendingInvite;
import com.mojang.realmsclient.dto.ValueObject;
import java.util.Iterator;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class PendingInvitesList extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public List<PendingInvite> pendingInvites = Lists.newArrayList();

   public static com.mojang.realmsclient.dto.PendingInvitesList parse(String arg0_m65c7d5f45046e83e) {
      com.mojang.realmsclient.dto.PendingInvitesList local1_1_m65c7d5f45046e83e = new com.mojang.realmsclient.dto.PendingInvitesList();

      try {
         JsonParser local2_2_m65c7d5f45046e83e = new JsonParser();
         JsonObject local3_3_m65c7d5f45046e83e = local2_2_m65c7d5f45046e83e.parse(arg0_m65c7d5f45046e83e).getAsJsonObject();
         if (local3_3_m65c7d5f45046e83e.get("invites").isJsonArray()) {
            Iterator<JsonElement> local4_4_m65c7d5f45046e83e = local3_3_m65c7d5f45046e83e.get("invites").getAsJsonArray().iterator();

            while (local4_4_m65c7d5f45046e83e.hasNext()) {
               local1_1_m65c7d5f45046e83e.pendingInvites.add(PendingInvite.parse(local4_4_m65c7d5f45046e83e.next().getAsJsonObject()));
            }
         }
      } catch (Exception local2_7_m65c7d5f45046e83e) {
         LOGGER.error("Could not parse PendingInvitesList: {}", local2_7_m65c7d5f45046e83e.getMessage());
      }

      return local1_1_m65c7d5f45046e83e;
   }
}
