package com.mojang.realmsclient.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.util.UndashedUuid;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class JsonUtils {
   public static Date getDateOr(String arg0_mc7ad23827c1c966f, JsonObject arg1_mc7ad23827c1c966f) {
      JsonElement local2_1_mc7ad23827c1c966f = arg1_mc7ad23827c1c966f.get(arg0_mc7ad23827c1c966f);
      return local2_1_mc7ad23827c1c966f != null ? new Date(Long.parseLong(local2_1_mc7ad23827c1c966f.getAsString())) : new Date();
   }

   @Nullable
   public static <T> T getOptional(String arg0_mb9776638fa44e858, JsonObject arg1_mb9776638fa44e858, Function<JsonObject, T> arg2_mb9776638fa44e858) {
      JsonElement local3_1_mb9776638fa44e858 = arg1_mb9776638fa44e858.get(arg0_mb9776638fa44e858);
      if (local3_1_mb9776638fa44e858 == null || local3_1_mb9776638fa44e858.isJsonNull()) {
         return null;
      } else if (!local3_1_mb9776638fa44e858.isJsonObject()) {
         throw new IllegalStateException("Required property " + arg0_mb9776638fa44e858 + " was not a JsonObject as espected");
      } else {
         return arg2_mb9776638fa44e858.apply(local3_1_mb9776638fa44e858.getAsJsonObject());
      }
   }

   @Nullable
   public static UUID getUuidOr(String arg0_m98869d067c6cdd33, JsonObject arg1_m98869d067c6cdd33, @Nullable UUID arg2_m98869d067c6cdd33) {
      String local3_1_m98869d067c6cdd33 = getStringOr(arg0_m98869d067c6cdd33, arg1_m98869d067c6cdd33, null);
      return local3_1_m98869d067c6cdd33 == null ? arg2_m98869d067c6cdd33 : UndashedUuid.fromStringLenient(local3_1_m98869d067c6cdd33);
   }

   public static int getIntOr(String arg0_m93c58a17ac34f526, JsonObject arg1_m93c58a17ac34f526, int arg2_m93c58a17ac34f526) {
      JsonElement local3_1_m93c58a17ac34f526 = arg1_m93c58a17ac34f526.get(arg0_m93c58a17ac34f526);
      if (local3_1_m93c58a17ac34f526 != null) {
         return local3_1_m93c58a17ac34f526.isJsonNull() ? arg2_m93c58a17ac34f526 : local3_1_m93c58a17ac34f526.getAsInt();
      } else {
         return arg2_m93c58a17ac34f526;
      }
   }

   public static String getRequiredString(String arg0_m2903215fd972aae0, JsonObject arg1_m2903215fd972aae0) {
      String local2_1_m2903215fd972aae0 = getStringOr(arg0_m2903215fd972aae0, arg1_m2903215fd972aae0, null);
      if (local2_1_m2903215fd972aae0 == null) {
         throw new IllegalStateException("Missing required property: " + arg0_m2903215fd972aae0);
      } else {
         return local2_1_m2903215fd972aae0;
      }
   }

   public static boolean getBooleanOr(String arg0_m2e12b35115f35d81, JsonObject arg1_m2e12b35115f35d81, boolean arg2_m2e12b35115f35d81) {
      JsonElement local3_1_m2e12b35115f35d81 = arg1_m2e12b35115f35d81.get(arg0_m2e12b35115f35d81);
      if (local3_1_m2e12b35115f35d81 != null) {
         return local3_1_m2e12b35115f35d81.isJsonNull() ? arg2_m2e12b35115f35d81 : local3_1_m2e12b35115f35d81.getAsBoolean();
      } else {
         return arg2_m2e12b35115f35d81;
      }
   }

   public static <T> T getRequired(String arg0_mbc7351ffced8234b, JsonObject arg1_mbc7351ffced8234b, Function<JsonObject, T> arg2_mbc7351ffced8234b) {
      JsonElement local3_1_mbc7351ffced8234b = arg1_mbc7351ffced8234b.get(arg0_mbc7351ffced8234b);
      if (local3_1_mbc7351ffced8234b == null || local3_1_mbc7351ffced8234b.isJsonNull()) {
         throw new IllegalStateException("Missing required property: " + arg0_mbc7351ffced8234b);
      } else if (!local3_1_mbc7351ffced8234b.isJsonObject()) {
         throw new IllegalStateException("Required property " + arg0_mbc7351ffced8234b + " was not a JsonObject as espected");
      } else {
         return arg2_mbc7351ffced8234b.apply(local3_1_mbc7351ffced8234b.getAsJsonObject());
      }
   }

   public static String getRequiredStringOr(String arg0_maedf936937863f6b, JsonObject arg1_maedf936937863f6b, String arg2_maedf936937863f6b) {
      return getStringOr(arg0_maedf936937863f6b, arg1_maedf936937863f6b, arg2_maedf936937863f6b);
   }

   public static long getLongOr(String arg0_m4d0eba3e270cde92, JsonObject arg1_m4d0eba3e270cde92, long arg2_m4d0eba3e270cde92) {
      JsonElement local4_1_m4d0eba3e270cde92 = arg1_m4d0eba3e270cde92.get(arg0_m4d0eba3e270cde92);
      if (local4_1_m4d0eba3e270cde92 != null) {
         return local4_1_m4d0eba3e270cde92.isJsonNull() ? arg2_m4d0eba3e270cde92 : local4_1_m4d0eba3e270cde92.getAsLong();
      } else {
         return arg2_m4d0eba3e270cde92;
      }
   }

   @Nullable
   public static String getStringOr(String arg0_m9068a99d3bb19ab0, JsonObject arg1_m9068a99d3bb19ab0, @Nullable String arg2_m9068a99d3bb19ab0) {
      JsonElement local3_1_m9068a99d3bb19ab0 = arg1_m9068a99d3bb19ab0.get(arg0_m9068a99d3bb19ab0);
      if (local3_1_m9068a99d3bb19ab0 != null) {
         return local3_1_m9068a99d3bb19ab0.isJsonNull() ? arg2_m9068a99d3bb19ab0 : local3_1_m9068a99d3bb19ab0.getAsString();
      } else {
         return arg2_m9068a99d3bb19ab0;
      }
   }
}
