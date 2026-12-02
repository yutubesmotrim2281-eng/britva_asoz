package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.mojang.realmsclient.util.JsonUtils;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ServerActivity extends ValueObject {
   @Nullable
   public String profileUuid;
   public long joinTime;
   public long leaveTime;

   public static ServerActivity parse(JsonObject arg0_mf2c4e32819c31063) {
      ServerActivity local1_1_mf2c4e32819c31063 = new ServerActivity();

      try {
         local1_1_mf2c4e32819c31063.profileUuid = JsonUtils.getStringOr("profileUuid", arg0_mf2c4e32819c31063, null);
         local1_1_mf2c4e32819c31063.joinTime = JsonUtils.getLongOr("joinTime", arg0_mf2c4e32819c31063, Long.MIN_VALUE);
         local1_1_mf2c4e32819c31063.leaveTime = JsonUtils.getLongOr("leaveTime", arg0_mf2c4e32819c31063, Long.MIN_VALUE);
      } catch (Exception var3) {
      }

      return local1_1_mf2c4e32819c31063;
   }
}
