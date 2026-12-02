package net.minecraft.server.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.aad.msal4j.ClientCredentialFactory;
import com.microsoft.aad.msal4j.ClientCredentialParameters;
import com.microsoft.aad.msal4j.ConfidentialClientApplication;
import com.microsoft.aad.msal4j.IAuthenticationResult;
import com.microsoft.aad.msal4j.IClientCertificate;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import javax.annotation.Nullable;
import net.minecraft.util.GsonHelper;

public class PlayerSafetyServiceTextFilter extends ServerTextFilter {
   private final ConfidentialClientApplication client;
   private final ClientCredentialParameters clientParameters;
   private final Set<String> fullyFilteredEvents;
   private final int connectionReadTimeoutMs;

   private PlayerSafetyServiceTextFilter(
      URL arg0_md107cdcb5b9e3e86,
      ServerTextFilter.MessageEncoder arg1_md107cdcb5b9e3e86,
      ServerTextFilter.IgnoreStrategy arg2_md107cdcb5b9e3e86,
      ExecutorService arg3_md107cdcb5b9e3e86,
      ConfidentialClientApplication arg4_md107cdcb5b9e3e86,
      ClientCredentialParameters arg5_md107cdcb5b9e3e86,
      Set<String> arg6_md107cdcb5b9e3e86,
      int arg7_md107cdcb5b9e3e86
   ) {
      super(arg0_md107cdcb5b9e3e86, arg1_md107cdcb5b9e3e86, arg2_md107cdcb5b9e3e86, arg3_md107cdcb5b9e3e86);
      this.client = arg4_md107cdcb5b9e3e86;
      this.clientParameters = arg5_md107cdcb5b9e3e86;
      this.fullyFilteredEvents = arg6_md107cdcb5b9e3e86;
      this.connectionReadTimeoutMs = arg7_md107cdcb5b9e3e86;
   }

   @Override
   protected int connectionReadTimeout() {
      return this.connectionReadTimeoutMs;
   }

   @Override
   protected void setAuthorizationProperty(HttpURLConnection arg0_m7125d4d5084bc743) {
      IAuthenticationResult local2_1_m7125d4d5084bc743 = this.aquireIAuthenticationResult();
      arg0_m7125d4d5084bc743.setRequestProperty("Authorization", "Bearer " + local2_1_m7125d4d5084bc743.accessToken());
   }

   @Nullable
   public static ServerTextFilter createTextFilterFromConfig(String arg0_m5977daa047e79983) {
      JsonObject local1_1_m5977daa047e79983 = GsonHelper.parse(arg0_m5977daa047e79983);
      URI local2_2_m5977daa047e79983 = URI.create(GsonHelper.getAsString(local1_1_m5977daa047e79983, "apiServer"));
      String local3_3_m5977daa047e79983 = GsonHelper.getAsString(local1_1_m5977daa047e79983, "apiPath");
      String local4_4_m5977daa047e79983 = GsonHelper.getAsString(local1_1_m5977daa047e79983, "scope");
      String local5_5_m5977daa047e79983 = GsonHelper.getAsString(local1_1_m5977daa047e79983, "serverId", "");
      String local6_6_m5977daa047e79983 = GsonHelper.getAsString(local1_1_m5977daa047e79983, "applicationId");
      String local7_7_m5977daa047e79983 = GsonHelper.getAsString(local1_1_m5977daa047e79983, "tenantId");
      String local8_8_m5977daa047e79983 = GsonHelper.getAsString(local1_1_m5977daa047e79983, "roomId", "Java:Chat");
      String local9_9_m5977daa047e79983 = GsonHelper.getAsString(local1_1_m5977daa047e79983, "certificatePath");
      String local10_10_m5977daa047e79983 = GsonHelper.getAsString(local1_1_m5977daa047e79983, "certificatePassword", "");
      int local11_11_m5977daa047e79983 = GsonHelper.getAsInt(local1_1_m5977daa047e79983, "hashesToDrop", -1);
      int local12_12_m5977daa047e79983 = GsonHelper.getAsInt(local1_1_m5977daa047e79983, "maxConcurrentRequests", 7);
      JsonArray local13_13_m5977daa047e79983 = GsonHelper.getAsJsonArray(local1_1_m5977daa047e79983, "fullyFilteredEvents");
      Set<String> local14_14_m5977daa047e79983 = new HashSet<>();
      local13_13_m5977daa047e79983.forEach(
         arg1_md8aced4f57ab5d41 -> local14_14_m5977daa047e79983.add(GsonHelper.convertToString(arg1_md8aced4f57ab5d41, "filteredEvent"))
      );
      int local15_15_m5977daa047e79983 = GsonHelper.getAsInt(local1_1_m5977daa047e79983, "connectionReadTimeoutMs", 2000);

      URL local16_16_m5977daa047e79983;
      try {
         local16_16_m5977daa047e79983 = local2_2_m5977daa047e79983.resolve(local3_3_m5977daa047e79983).toURL();
      } catch (MalformedURLException local17_18_m5977daa047e79983) {
         throw new RuntimeException(local17_18_m5977daa047e79983);
      }

      ServerTextFilter.MessageEncoder local17_20_m5977daa047e79983 = (arg2_m85a5a773f4c642ea, arg3_m85a5a773f4c642ea) -> {
         JsonObject local4_1_m85a5a773f4c642ea = new JsonObject();
         local4_1_m85a5a773f4c642ea.addProperty("userId", arg2_m85a5a773f4c642ea.getId().toString());
         local4_1_m85a5a773f4c642ea.addProperty("userDisplayName", arg2_m85a5a773f4c642ea.getName());
         local4_1_m85a5a773f4c642ea.addProperty("server", local5_5_m5977daa047e79983);
         local4_1_m85a5a773f4c642ea.addProperty("room", local8_8_m5977daa047e79983);
         local4_1_m85a5a773f4c642ea.addProperty("area", "JavaChatRealms");
         local4_1_m85a5a773f4c642ea.addProperty("data", arg3_m85a5a773f4c642ea);
         local4_1_m85a5a773f4c642ea.addProperty("language", "*");
         return local4_1_m85a5a773f4c642ea;
      };
      ServerTextFilter.IgnoreStrategy local18_21_m5977daa047e79983 = ServerTextFilter.IgnoreStrategy.select(local11_11_m5977daa047e79983);
      ExecutorService local19_22_m5977daa047e79983 = createWorkerPool(local12_12_m5977daa047e79983);

      IClientCertificate local20_24_m5977daa047e79983;
      try (InputStream local21_23_m5977daa047e79983 = Files.newInputStream(Path.of(local9_9_m5977daa047e79983))) {
         local20_24_m5977daa047e79983 = ClientCredentialFactory.createFromCertificate(local21_23_m5977daa047e79983, local10_10_m5977daa047e79983);
      } catch (Exception local21_32_m5977daa047e79983) {
         LOGGER.warn("Failed to open certificate file");
         return null;
      }

      ConfidentialClientApplication local21_34_m5977daa047e79983;
      try {
         local21_34_m5977daa047e79983 = ConfidentialClientApplication.builder(local6_6_m5977daa047e79983, local20_24_m5977daa047e79983)
            .sendX5c(true)
            .executorService(local19_22_m5977daa047e79983)
            .authority(String.format(Locale.ROOT, "https://login.microsoftonline.com/%s/", local7_7_m5977daa047e79983))
            .build();
      } catch (Exception local22_36_m5977daa047e79983) {
         LOGGER.warn("Failed to create confidential client application");
         return null;
      }

      ClientCredentialParameters local22_38_m5977daa047e79983 = ClientCredentialParameters.builder(Set.of(local4_4_m5977daa047e79983)).build();
      return new PlayerSafetyServiceTextFilter(
         local16_16_m5977daa047e79983,
         local17_20_m5977daa047e79983,
         local18_21_m5977daa047e79983,
         local19_22_m5977daa047e79983,
         local21_34_m5977daa047e79983,
         local22_38_m5977daa047e79983,
         local14_14_m5977daa047e79983,
         local15_15_m5977daa047e79983
      );
   }

   @Override
   protected FilteredText filterText(String arg0_m04ab9871d74c9c18, ServerTextFilter.IgnoreStrategy arg1_m04ab9871d74c9c18, JsonObject arg2_m04ab9871d74c9c18) {
      JsonObject local4_1_m04ab9871d74c9c18 = GsonHelper.getAsJsonObject(arg2_m04ab9871d74c9c18, "result", null);
      if (local4_1_m04ab9871d74c9c18 == null) {
         return FilteredText.fullyFiltered(arg0_m04ab9871d74c9c18);
      }

      boolean local5_3_m04ab9871d74c9c18 = GsonHelper.getAsBoolean(local4_1_m04ab9871d74c9c18, "filtered", true);
      if (!local5_3_m04ab9871d74c9c18) {
         return FilteredText.passThrough(arg0_m04ab9871d74c9c18);
      }

      for (JsonElement local7_6_m04ab9871d74c9c18 : GsonHelper.getAsJsonArray(local4_1_m04ab9871d74c9c18, "events", new JsonArray())) {
         JsonObject local8_7_m04ab9871d74c9c18 = local7_6_m04ab9871d74c9c18.getAsJsonObject();
         String local9_8_m04ab9871d74c9c18 = GsonHelper.getAsString(local8_7_m04ab9871d74c9c18, "id", "");
         if (this.fullyFilteredEvents.contains(local9_8_m04ab9871d74c9c18)) {
            return FilteredText.fullyFiltered(arg0_m04ab9871d74c9c18);
         }
      }

      JsonArray local6_11_m04ab9871d74c9c18 = GsonHelper.getAsJsonArray(local4_1_m04ab9871d74c9c18, "redactedTextIndex", new JsonArray());
      return new FilteredText(arg0_m04ab9871d74c9c18, this.parseMask(arg0_m04ab9871d74c9c18, local6_11_m04ab9871d74c9c18, arg1_m04ab9871d74c9c18));
   }

   private IAuthenticationResult aquireIAuthenticationResult() {
      return this.client.acquireToken(this.clientParameters).join();
   }
}
