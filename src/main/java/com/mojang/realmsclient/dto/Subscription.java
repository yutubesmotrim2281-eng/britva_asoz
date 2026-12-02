package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class Subscription extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public long startDate;
   public int daysLeft;
   public Subscription.SubscriptionType type = Subscription.SubscriptionType.NORMAL;

   private static Subscription.SubscriptionType typeFrom(String arg0_m59b694bec3a695f1) {
      try {
         return Subscription.SubscriptionType.valueOf(arg0_m59b694bec3a695f1);
      } catch (Exception local1_3_m59b694bec3a695f1) {
         return Subscription.SubscriptionType.NORMAL;
      }
   }

   public static Subscription parse(String arg0_m80a2aa52fb0f7b8e) {
      Subscription local1_1_m80a2aa52fb0f7b8e = new Subscription();

      try {
         JsonParser local2_2_m80a2aa52fb0f7b8e = new JsonParser();
         JsonObject local3_3_m80a2aa52fb0f7b8e = local2_2_m80a2aa52fb0f7b8e.parse(arg0_m80a2aa52fb0f7b8e).getAsJsonObject();
         local1_1_m80a2aa52fb0f7b8e.startDate = JsonUtils.getLongOr("startDate", local3_3_m80a2aa52fb0f7b8e, 0L);
         local1_1_m80a2aa52fb0f7b8e.daysLeft = JsonUtils.getIntOr("daysLeft", local3_3_m80a2aa52fb0f7b8e, 0);
         local1_1_m80a2aa52fb0f7b8e.type = typeFrom(
            JsonUtils.getStringOr("subscriptionType", local3_3_m80a2aa52fb0f7b8e, Subscription.SubscriptionType.NORMAL.name())
         );
      } catch (Exception local2_6_m80a2aa52fb0f7b8e) {
         LOGGER.error("Could not parse Subscription: {}", local2_6_m80a2aa52fb0f7b8e.getMessage());
      }

      return local1_1_m80a2aa52fb0f7b8e;
   }

   @OnlyIn(Dist.CLIENT)
   public enum SubscriptionType {
      NORMAL,
      RECURRING;
   }
}
