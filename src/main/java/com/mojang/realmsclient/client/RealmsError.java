package com.mojang.realmsclient.client;

import com.google.common.base.Strings;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.exception.RealmsHttpException;

@OnlyIn(Dist.CLIENT)
public interface RealmsError {
   Component NO_MESSAGE = Component.translatable("mco.errorMessage.noDetails");
   Logger LOGGER = LogUtils.getLogger();

   String logMessage();

   Component errorMessage();

   static RealmsError parse(int arg0_mf25e359d1ebfa8dd, String arg1_mf25e359d1ebfa8dd) {
      if (arg0_mf25e359d1ebfa8dd == 429) {
         return RealmsError.CustomError.SERVICE_BUSY;
      }

      if (Strings.isNullOrEmpty(arg1_mf25e359d1ebfa8dd)) {
         return RealmsError.CustomError.noPayload(arg0_mf25e359d1ebfa8dd);
      }

      try {
         JsonObject local2_3_mf25e359d1ebfa8dd = JsonParser.parseString(arg1_mf25e359d1ebfa8dd).getAsJsonObject();
         String local3_4_mf25e359d1ebfa8dd = GsonHelper.getAsString(local2_3_mf25e359d1ebfa8dd, "reason", null);
         String local4_5_mf25e359d1ebfa8dd = GsonHelper.getAsString(local2_3_mf25e359d1ebfa8dd, "errorMsg", null);
         int local5_6_mf25e359d1ebfa8dd = GsonHelper.getAsInt(local2_3_mf25e359d1ebfa8dd, "errorCode", -1);
         if (local4_5_mf25e359d1ebfa8dd != null || local3_4_mf25e359d1ebfa8dd != null || local5_6_mf25e359d1ebfa8dd != -1) {
            return new RealmsError.ErrorWithJsonPayload(
               arg0_mf25e359d1ebfa8dd,
               local5_6_mf25e359d1ebfa8dd != -1 ? local5_6_mf25e359d1ebfa8dd : arg0_mf25e359d1ebfa8dd,
               local3_4_mf25e359d1ebfa8dd,
               local4_5_mf25e359d1ebfa8dd
            );
         }
      } catch (Exception local2_13_mf25e359d1ebfa8dd) {
         LOGGER.error("Could not parse RealmsError", local2_13_mf25e359d1ebfa8dd);
      }

      return new RealmsError.ErrorWithRawPayload(arg0_mf25e359d1ebfa8dd, arg1_mf25e359d1ebfa8dd);
   }

   int errorCode();

   @OnlyIn(Dist.CLIENT)
   record AuthenticationError(String message) implements RealmsError {
      public static final int ERROR_CODE = 401;

      @Override
      public int errorCode() {
         return 401;
      }

      @Override
      public String logMessage() {
         return String.format(Locale.ROOT, "Realms authentication error with message '%s'", this.message);
      }

      @Override
      public Component errorMessage() {
         return Component.literal(this.message);
      }
   }

   @OnlyIn(Dist.CLIENT)
   record CustomError(int httpCode, @Nullable Component payload) implements RealmsError {
      public static final RealmsError.CustomError SERVICE_BUSY = new RealmsError.CustomError(429, Component.translatable("mco.errorMessage.serviceBusy"));
      public static final Component RETRY_MESSAGE = Component.translatable("mco.errorMessage.retry");

      @Override
      public int errorCode() {
         return this.httpCode;
      }

      public static RealmsError.CustomError unknownCompatibilityResponse(String arg0_m0970ef933ab37b0b) {
         return new RealmsError.CustomError(500, Component.translatable("mco.errorMessage.realmsService.unknownCompatibility", arg0_m0970ef933ab37b0b));
      }

      public static RealmsError.CustomError retry(int arg0_m6a660aaceb061aaf) {
         return new RealmsError.CustomError(arg0_m6a660aaceb061aaf, RETRY_MESSAGE);
      }

      public static RealmsError.CustomError connectivityError(com.mojang.realmsclient.exception.RealmsHttpException arg0_m7ff7bfcc4562ee14) {
         return new RealmsError.CustomError(500, Component.translatable("mco.errorMessage.realmsService.connectivity", arg0_m7ff7bfcc4562ee14.getMessage()));
      }

      public static RealmsError.CustomError noPayload(int arg0_m8540c2e83c37bb9b) {
         return new RealmsError.CustomError(arg0_m8540c2e83c37bb9b, null);
      }

      @Override
      public String logMessage() {
         return this.payload != null
            ? String.format(Locale.ROOT, "Realms service error (%d) with message '%s'", this.httpCode, this.payload.getString())
            : String.format(Locale.ROOT, "Realms service error (%d) with no payload", this.httpCode);
      }

      @Override
      public Component errorMessage() {
         return this.payload != null ? this.payload : NO_MESSAGE;
      }
   }

   @OnlyIn(Dist.CLIENT)
   record ErrorWithJsonPayload(int httpCode, int code, @Nullable String reason, @Nullable String message) implements RealmsError {
      @Override
      public String logMessage() {
         return String.format(Locale.ROOT, "Realms service error (%d/%d/%s) with message '%s'", this.httpCode, this.code, this.reason, this.message);
      }

      @Override
      public int errorCode() {
         return this.code;
      }

      @Override
      public Component errorMessage() {
         String local1_1_m648873c946fe8f5b = "mco.errorMessage." + this.code;
         if (I18n.exists(local1_1_m648873c946fe8f5b)) {
            return Component.translatable(local1_1_m648873c946fe8f5b);
         }

         if (this.reason != null) {
            String local2_3_m648873c946fe8f5b = "mco.errorReason." + this.reason;
            if (I18n.exists(local2_3_m648873c946fe8f5b)) {
               return Component.translatable(local2_3_m648873c946fe8f5b);
            }
         }

         return this.message != null ? Component.literal(this.message) : NO_MESSAGE;
      }
   }

   @OnlyIn(Dist.CLIENT)
   record ErrorWithRawPayload(int httpCode, String payload) implements RealmsError {
      @Override
      public String logMessage() {
         return String.format(Locale.ROOT, "Realms service error (%d) with raw payload '%s'", this.httpCode, this.payload);
      }

      @Override
      public int errorCode() {
         return this.httpCode;
      }

      @Override
      public Component errorMessage() {
         return Component.literal(this.payload);
      }
   }
}
