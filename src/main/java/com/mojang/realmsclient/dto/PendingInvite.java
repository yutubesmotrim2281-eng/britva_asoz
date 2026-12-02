package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.Date;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class PendingInvite extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public String invitationId;
   public String realmName;
   public String realmOwnerName;
   public UUID realmOwnerUuid;
   public Date date;

   public static PendingInvite parse(JsonObject arg0_m81ec6a73bf79cc54) {
      PendingInvite local1_1_m81ec6a73bf79cc54 = new PendingInvite();

      try {
         local1_1_m81ec6a73bf79cc54.invitationId = JsonUtils.getStringOr("invitationId", arg0_m81ec6a73bf79cc54, "");
         local1_1_m81ec6a73bf79cc54.realmName = JsonUtils.getStringOr("worldName", arg0_m81ec6a73bf79cc54, "");
         local1_1_m81ec6a73bf79cc54.realmOwnerName = JsonUtils.getStringOr("worldOwnerName", arg0_m81ec6a73bf79cc54, "");
         local1_1_m81ec6a73bf79cc54.realmOwnerUuid = JsonUtils.getUuidOr("worldOwnerUuid", arg0_m81ec6a73bf79cc54, Util.NIL_UUID);
         local1_1_m81ec6a73bf79cc54.date = JsonUtils.getDateOr("date", arg0_m81ec6a73bf79cc54);
      } catch (Exception local2_4_m81ec6a73bf79cc54) {
         LOGGER.error("Could not parse PendingInvite: {}", local2_4_m81ec6a73bf79cc54.getMessage());
      }

      return local1_1_m81ec6a73bf79cc54;
   }
}
