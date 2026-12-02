package net.minecraft.server.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import javax.annotation.Nullable;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.util.GsonHelper;

public class LegacyTextFilter extends ServerTextFilter {
   private static final String ENDPOINT = "v1/chat";
   final URL joinEndpoint;
   final LegacyTextFilter.JoinOrLeaveEncoder joinEncoder;
   final URL leaveEndpoint;
   final LegacyTextFilter.JoinOrLeaveEncoder leaveEncoder;
   private final String authKey;

   @Nullable
   public static ServerTextFilter createTextFilterFromConfig(String arg0_m7c859c936f8c6dcb) {
      try {
         JsonObject local1_1_m7c859c936f8c6dcb = GsonHelper.parse(arg0_m7c859c936f8c6dcb);
         URI local2_2_m7c859c936f8c6dcb = new URI(GsonHelper.getAsString(local1_1_m7c859c936f8c6dcb, "apiServer"));
         String local3_3_m7c859c936f8c6dcb = GsonHelper.getAsString(local1_1_m7c859c936f8c6dcb, "apiKey");
         if (local3_3_m7c859c936f8c6dcb.isEmpty()) {
            throw new IllegalArgumentException("Missing API key");
         }

         int local4_5_m7c859c936f8c6dcb = GsonHelper.getAsInt(local1_1_m7c859c936f8c6dcb, "ruleId", 1);
         String local5_6_m7c859c936f8c6dcb = GsonHelper.getAsString(local1_1_m7c859c936f8c6dcb, "serverId", "");
         String local6_7_m7c859c936f8c6dcb = GsonHelper.getAsString(local1_1_m7c859c936f8c6dcb, "roomId", "Java:Chat");
         int local7_8_m7c859c936f8c6dcb = GsonHelper.getAsInt(local1_1_m7c859c936f8c6dcb, "hashesToDrop", -1);
         int local8_9_m7c859c936f8c6dcb = GsonHelper.getAsInt(local1_1_m7c859c936f8c6dcb, "maxConcurrentRequests", 7);
         JsonObject local9_10_m7c859c936f8c6dcb = GsonHelper.getAsJsonObject(local1_1_m7c859c936f8c6dcb, "endpoints", null);
         String local10_11_m7c859c936f8c6dcb = getEndpointFromConfig(local9_10_m7c859c936f8c6dcb, "chat", "v1/chat");
         boolean local11_12_m7c859c936f8c6dcb = local10_11_m7c859c936f8c6dcb.equals("v1/chat");
         URL local12_13_m7c859c936f8c6dcb = local2_2_m7c859c936f8c6dcb.resolve("/" + local10_11_m7c859c936f8c6dcb).toURL();
         URL local13_14_m7c859c936f8c6dcb = getEndpoint(local2_2_m7c859c936f8c6dcb, local9_10_m7c859c936f8c6dcb, "join", "v1/join");
         URL local14_15_m7c859c936f8c6dcb = getEndpoint(local2_2_m7c859c936f8c6dcb, local9_10_m7c859c936f8c6dcb, "leave", "v1/leave");
         LegacyTextFilter.JoinOrLeaveEncoder local15_16_m7c859c936f8c6dcb = arg2_m50538f8cfe6c5ba9 -> {
            JsonObject local3_1_m50538f8cfe6c5ba9 = new JsonObject();
            local3_1_m50538f8cfe6c5ba9.addProperty("server", local5_6_m7c859c936f8c6dcb);
            local3_1_m50538f8cfe6c5ba9.addProperty("room", local6_7_m7c859c936f8c6dcb);
            local3_1_m50538f8cfe6c5ba9.addProperty("user_id", arg2_m50538f8cfe6c5ba9.getId().toString());
            local3_1_m50538f8cfe6c5ba9.addProperty("user_display_name", arg2_m50538f8cfe6c5ba9.getName());
            return local3_1_m50538f8cfe6c5ba9;
         };
         ServerTextFilter.MessageEncoder local16_17_m7c859c936f8c6dcb;
         if (local11_12_m7c859c936f8c6dcb) {
            local16_17_m7c859c936f8c6dcb = (arg3_m6dda737426e394c6, arg4_m6dda737426e394c6) -> {
               JsonObject local5_1_m6dda737426e394c6 = new JsonObject();
               local5_1_m6dda737426e394c6.addProperty("rule", local4_5_m7c859c936f8c6dcb);
               local5_1_m6dda737426e394c6.addProperty("server", local5_6_m7c859c936f8c6dcb);
               local5_1_m6dda737426e394c6.addProperty("room", local6_7_m7c859c936f8c6dcb);
               local5_1_m6dda737426e394c6.addProperty("player", arg3_m6dda737426e394c6.getId().toString());
               local5_1_m6dda737426e394c6.addProperty("player_display_name", arg3_m6dda737426e394c6.getName());
               local5_1_m6dda737426e394c6.addProperty("text", arg4_m6dda737426e394c6);
               local5_1_m6dda737426e394c6.addProperty("language", "*");
               return local5_1_m6dda737426e394c6;
            };
         } else {
            String local17_19_m7c859c936f8c6dcb = String.valueOf(local4_5_m7c859c936f8c6dcb);
            local16_17_m7c859c936f8c6dcb = (arg3_m8c1765456dd24379, arg4_m8c1765456dd24379) -> {
               JsonObject local5_1_m8c1765456dd24379 = new JsonObject();
               local5_1_m8c1765456dd24379.addProperty("rule_id", local17_19_m7c859c936f8c6dcb);
               local5_1_m8c1765456dd24379.addProperty("category", local5_6_m7c859c936f8c6dcb);
               local5_1_m8c1765456dd24379.addProperty("subcategory", local6_7_m7c859c936f8c6dcb);
               local5_1_m8c1765456dd24379.addProperty("user_id", arg3_m8c1765456dd24379.getId().toString());
               local5_1_m8c1765456dd24379.addProperty("user_display_name", arg3_m8c1765456dd24379.getName());
               local5_1_m8c1765456dd24379.addProperty("text", arg4_m8c1765456dd24379);
               local5_1_m8c1765456dd24379.addProperty("language", "*");
               return local5_1_m8c1765456dd24379;
            };
         }

         ServerTextFilter.IgnoreStrategy local17_21_m7c859c936f8c6dcb = ServerTextFilter.IgnoreStrategy.select(local7_8_m7c859c936f8c6dcb);
         ExecutorService local18_22_m7c859c936f8c6dcb = createWorkerPool(local8_9_m7c859c936f8c6dcb);
         String local19_23_m7c859c936f8c6dcb = Base64.getEncoder().encodeToString(local3_3_m7c859c936f8c6dcb.getBytes(StandardCharsets.US_ASCII));
         return new LegacyTextFilter(
            local12_13_m7c859c936f8c6dcb,
            local16_17_m7c859c936f8c6dcb,
            local13_14_m7c859c936f8c6dcb,
            local15_16_m7c859c936f8c6dcb,
            local14_15_m7c859c936f8c6dcb,
            local15_16_m7c859c936f8c6dcb,
            local19_23_m7c859c936f8c6dcb,
            local17_21_m7c859c936f8c6dcb,
            local18_22_m7c859c936f8c6dcb
         );
      } catch (Exception local1_26_m7c859c936f8c6dcb) {
         LOGGER.warn("Failed to parse chat filter config {}", arg0_m7c859c936f8c6dcb, local1_26_m7c859c936f8c6dcb);
         return null;
      }
   }

   @Override
   protected FilteredText filterText(String arg0_mf1696e5d79455b48, ServerTextFilter.IgnoreStrategy arg1_mf1696e5d79455b48, JsonObject arg2_mf1696e5d79455b48) {
      boolean local4_1_mf1696e5d79455b48 = GsonHelper.getAsBoolean(arg2_mf1696e5d79455b48, "response", false);
      if (local4_1_mf1696e5d79455b48) {
         return FilteredText.passThrough(arg0_mf1696e5d79455b48);
      }

      String local5_3_mf1696e5d79455b48 = GsonHelper.getAsString(arg2_mf1696e5d79455b48, "hashed", null);
      if (local5_3_mf1696e5d79455b48 == null) {
         return FilteredText.fullyFiltered(arg0_mf1696e5d79455b48);
      }

      JsonArray local6_5_mf1696e5d79455b48 = GsonHelper.getAsJsonArray(arg2_mf1696e5d79455b48, "hashes");
      FilterMask local7_6_mf1696e5d79455b48 = this.parseMask(arg0_mf1696e5d79455b48, local6_5_mf1696e5d79455b48, arg1_mf1696e5d79455b48);
      return new FilteredText(arg0_mf1696e5d79455b48, local7_6_mf1696e5d79455b48);
   }

   private void processRequest(JsonObject arg0_ma79dd5686cd12370, URL arg1_ma79dd5686cd12370) throws IOException {
      HttpURLConnection local3_1_ma79dd5686cd12370 = this.makeRequest(arg0_ma79dd5686cd12370, arg1_ma79dd5686cd12370);

      try (InputStream local4_2_ma79dd5686cd12370 = local3_1_ma79dd5686cd12370.getInputStream()) {
         this.drainStream(local4_2_ma79dd5686cd12370);
      }
   }

   private LegacyTextFilter(
      URL arg0_m330a2efd9b61e2b2,
      ServerTextFilter.MessageEncoder arg1_m330a2efd9b61e2b2,
      URL arg2_m330a2efd9b61e2b2,
      LegacyTextFilter.JoinOrLeaveEncoder arg3_m330a2efd9b61e2b2,
      URL arg4_m330a2efd9b61e2b2,
      LegacyTextFilter.JoinOrLeaveEncoder arg5_m330a2efd9b61e2b2,
      String arg6_m330a2efd9b61e2b2,
      ServerTextFilter.IgnoreStrategy arg7_m330a2efd9b61e2b2,
      ExecutorService arg8_m330a2efd9b61e2b2
   ) {
      super(arg0_m330a2efd9b61e2b2, arg1_m330a2efd9b61e2b2, arg7_m330a2efd9b61e2b2, arg8_m330a2efd9b61e2b2);
      this.joinEndpoint = arg2_m330a2efd9b61e2b2;
      this.joinEncoder = arg3_m330a2efd9b61e2b2;
      this.leaveEndpoint = arg4_m330a2efd9b61e2b2;
      this.leaveEncoder = arg5_m330a2efd9b61e2b2;
      this.authKey = arg6_m330a2efd9b61e2b2;
   }

   @Override
   public TextFilter createContext(GameProfile arg0_mdb46e16598516e4e) {
      return new ServerTextFilter.PlayerContext(arg0_mdb46e16598516e4e) {
         @Override
         public void leave() {
            LegacyTextFilter.this.processJoinOrLeave(this.profile, LegacyTextFilter.this.leaveEndpoint, LegacyTextFilter.this.leaveEncoder, this.streamExecutor);
         }

         @Override
         public void join() {
            LegacyTextFilter.this.processJoinOrLeave(this.profile, LegacyTextFilter.this.joinEndpoint, LegacyTextFilter.this.joinEncoder, this.streamExecutor);
         }
      };
   }

   void processJoinOrLeave(
      GameProfile arg0_m23867e780dec7d7e,
      URL arg1_m23867e780dec7d7e,
      LegacyTextFilter.JoinOrLeaveEncoder arg2_m23867e780dec7d7e,
      Executor arg3_m23867e780dec7d7e
   ) {
      arg3_m23867e780dec7d7e.execute(() -> {
         JsonObject local4_1_me624fedd546d936c = arg2_m23867e780dec7d7e.encode(arg0_m23867e780dec7d7e);

         try {
            this.processRequest(local4_1_me624fedd546d936c, arg1_m23867e780dec7d7e);
         } catch (Exception local5_4_me624fedd546d936c) {
            LOGGER.warn("Failed to send join/leave packet to {} for player {}", arg1_m23867e780dec7d7e, arg0_m23867e780dec7d7e, local5_4_me624fedd546d936c);
         }
      });
   }

   @Override
   protected void setAuthorizationProperty(HttpURLConnection arg0_m765d3fb2b25583dd) {
      arg0_m765d3fb2b25583dd.setRequestProperty("Authorization", "Basic " + this.authKey);
   }

   @FunctionalInterface
   interface JoinOrLeaveEncoder {
      JsonObject encode(GameProfile var1);
   }
}
