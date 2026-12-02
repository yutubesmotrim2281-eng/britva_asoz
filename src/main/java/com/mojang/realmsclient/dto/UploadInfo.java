package com.mojang.realmsclient.dto;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class UploadInfo extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String DEFAULT_SCHEMA = "http://";
   private static final int DEFAULT_PORT = 8080;
   private static final Pattern URI_SCHEMA_PATTERN = Pattern.compile("^[a-zA-Z][-a-zA-Z0-9+.]+:");
   private final boolean worldClosed;
   @Nullable
   private final String token;
   private final URI uploadEndpoint;

   private UploadInfo(boolean arg0_m95cc1e35c9ff873c, @Nullable String arg1_m95cc1e35c9ff873c, URI arg2_m95cc1e35c9ff873c) {
      this.worldClosed = arg0_m95cc1e35c9ff873c;
      this.token = arg1_m95cc1e35c9ff873c;
      this.uploadEndpoint = arg2_m95cc1e35c9ff873c;
   }

   public URI getUploadEndpoint() {
      return this.uploadEndpoint;
   }

   @Nullable
   public String getToken() {
      return this.token;
   }

   public static String createRequest(@Nullable String arg0_mbc41e42a062bce07) {
      JsonObject local1_1_mbc41e42a062bce07 = new JsonObject();
      if (arg0_mbc41e42a062bce07 != null) {
         local1_1_mbc41e42a062bce07.addProperty("token", arg0_mbc41e42a062bce07);
      }

      return local1_1_mbc41e42a062bce07.toString();
   }

   private static String ensureEndpointSchema(String arg0_m67347a9ae2a39334, Matcher arg1_m67347a9ae2a39334) {
      return arg1_m67347a9ae2a39334.find() ? arg0_m67347a9ae2a39334 : "http://" + arg0_m67347a9ae2a39334;
   }

   public boolean isWorldClosed() {
      return this.worldClosed;
   }

   @Nullable
   @VisibleForTesting
   public static URI assembleUri(String arg0_mcac5b2b22242dcc2, int arg1_mcac5b2b22242dcc2) {
      Matcher local2_1_mcac5b2b22242dcc2 = URI_SCHEMA_PATTERN.matcher(arg0_mcac5b2b22242dcc2);
      String local3_2_mcac5b2b22242dcc2 = ensureEndpointSchema(arg0_mcac5b2b22242dcc2, local2_1_mcac5b2b22242dcc2);

      try {
         URI local4_3_mcac5b2b22242dcc2 = new URI(local3_2_mcac5b2b22242dcc2);
         int local5_4_mcac5b2b22242dcc2 = selectPortOrDefault(arg1_mcac5b2b22242dcc2, local4_3_mcac5b2b22242dcc2.getPort());
         return local5_4_mcac5b2b22242dcc2 != local4_3_mcac5b2b22242dcc2.getPort()
            ? new URI(
               local4_3_mcac5b2b22242dcc2.getScheme(),
               local4_3_mcac5b2b22242dcc2.getUserInfo(),
               local4_3_mcac5b2b22242dcc2.getHost(),
               local5_4_mcac5b2b22242dcc2,
               local4_3_mcac5b2b22242dcc2.getPath(),
               local4_3_mcac5b2b22242dcc2.getQuery(),
               local4_3_mcac5b2b22242dcc2.getFragment()
            )
            : local4_3_mcac5b2b22242dcc2;
      } catch (URISyntaxException local4_8_mcac5b2b22242dcc2) {
         LOGGER.warn("Failed to parse URI {}", local3_2_mcac5b2b22242dcc2, local4_8_mcac5b2b22242dcc2);
         return null;
      }
   }

   private static int selectPortOrDefault(int arg0_m8ddab22fddcedfb2, int arg1_m8ddab22fddcedfb2) {
      if (arg0_m8ddab22fddcedfb2 != -1) {
         return arg0_m8ddab22fddcedfb2;
      } else {
         return arg1_m8ddab22fddcedfb2 != -1 ? arg1_m8ddab22fddcedfb2 : 8080;
      }
   }

   @Nullable
   public static UploadInfo parse(String arg0_mde7af07dedbb8e38) {
      try {
         JsonParser local1_1_mde7af07dedbb8e38 = new JsonParser();
         JsonObject local2_2_mde7af07dedbb8e38 = local1_1_mde7af07dedbb8e38.parse(arg0_mde7af07dedbb8e38).getAsJsonObject();
         String local3_3_mde7af07dedbb8e38 = JsonUtils.getStringOr("uploadEndpoint", local2_2_mde7af07dedbb8e38, null);
         if (local3_3_mde7af07dedbb8e38 != null) {
            int local4_4_mde7af07dedbb8e38 = JsonUtils.getIntOr("port", local2_2_mde7af07dedbb8e38, -1);
            URI local5_5_mde7af07dedbb8e38 = assembleUri(local3_3_mde7af07dedbb8e38, local4_4_mde7af07dedbb8e38);
            if (local5_5_mde7af07dedbb8e38 != null) {
               boolean local6_6_mde7af07dedbb8e38 = JsonUtils.getBooleanOr("worldClosed", local2_2_mde7af07dedbb8e38, false);
               String local7_7_mde7af07dedbb8e38 = JsonUtils.getStringOr("token", local2_2_mde7af07dedbb8e38, null);
               return new UploadInfo(local6_6_mde7af07dedbb8e38, local7_7_mde7af07dedbb8e38, local5_5_mde7af07dedbb8e38);
            }
         }
      } catch (Exception local1_11_mde7af07dedbb8e38) {
         LOGGER.error("Could not parse UploadInfo: {}", local1_11_mde7af07dedbb8e38.getMessage());
      }

      return null;
   }
}
