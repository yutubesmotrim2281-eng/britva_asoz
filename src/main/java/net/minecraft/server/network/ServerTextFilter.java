package net.minecraft.server.network;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StringUtil;
import net.minecraft.util.thread.ConsecutiveExecutor;
import org.slf4j.Logger;

public abstract class ServerTextFilter implements AutoCloseable {
   protected static final Logger LOGGER = LogUtils.getLogger();
   private static final AtomicInteger WORKER_COUNT = new AtomicInteger(1);
   private static final ThreadFactory THREAD_FACTORY = arg0_m9d83c33ee8097153 -> {
      Thread local1_1_m9d83c33ee8097153 = new Thread(arg0_m9d83c33ee8097153);
      local1_1_m9d83c33ee8097153.setName("Chat-Filter-Worker-" + WORKER_COUNT.getAndIncrement());
      return local1_1_m9d83c33ee8097153;
   };
   private final URL chatEndpoint;
   private final ServerTextFilter.MessageEncoder chatEncoder;
   final ServerTextFilter.IgnoreStrategy chatIgnoreStrategy;
   final ExecutorService workerPool;

   protected static ExecutorService createWorkerPool(int arg0_m1e12d118b0e108bc) {
      return Executors.newFixedThreadPool(arg0_m1e12d118b0e108bc, THREAD_FACTORY);
   }

   protected FilterMask parseMask(String arg0_m2e07f4153df344e0, JsonArray arg1_m2e07f4153df344e0, ServerTextFilter.IgnoreStrategy arg2_m2e07f4153df344e0) {
      if (arg1_m2e07f4153df344e0.isEmpty()) {
         return FilterMask.PASS_THROUGH;
      }

      if (arg2_m2e07f4153df344e0.shouldIgnore(arg0_m2e07f4153df344e0, arg1_m2e07f4153df344e0.size())) {
         return FilterMask.FULLY_FILTERED;
      }

      FilterMask local4_3_m2e07f4153df344e0 = new FilterMask(arg0_m2e07f4153df344e0.length());

      for (int local5_4_m2e07f4153df344e0 = 0; local5_4_m2e07f4153df344e0 < arg1_m2e07f4153df344e0.size(); local5_4_m2e07f4153df344e0++) {
         local4_3_m2e07f4153df344e0.setFiltered(arg1_m2e07f4153df344e0.get(local5_4_m2e07f4153df344e0).getAsInt());
      }

      return local4_3_m2e07f4153df344e0;
   }

   protected HttpURLConnection makeRequest(JsonObject arg0_m08010cc909caa915, URL arg1_m08010cc909caa915) throws IOException {
      HttpURLConnection local3_1_m08010cc909caa915 = this.getURLConnection(arg1_m08010cc909caa915);
      this.setAuthorizationProperty(local3_1_m08010cc909caa915);
      OutputStreamWriter local4_2_m08010cc909caa915 = new OutputStreamWriter(local3_1_m08010cc909caa915.getOutputStream(), StandardCharsets.UTF_8);

      try (JsonWriter local5_3_m08010cc909caa915 = new JsonWriter(local4_2_m08010cc909caa915)) {
         Streams.write(arg0_m08010cc909caa915, local5_3_m08010cc909caa915);
      } catch (Throwable local5_12_m08010cc909caa915) {
         try {
            local4_2_m08010cc909caa915.close();
         } catch (Throwable local6_15_m08010cc909caa915) {
            local5_12_m08010cc909caa915.addSuppressed(local6_15_m08010cc909caa915);
         }

         throw local5_12_m08010cc909caa915;
      }

      local4_2_m08010cc909caa915.close();
      int local5_18_m08010cc909caa915 = local3_1_m08010cc909caa915.getResponseCode();
      if (local5_18_m08010cc909caa915 >= 200 && local5_18_m08010cc909caa915 < 300) {
         return local3_1_m08010cc909caa915;
      } else {
         throw new ServerTextFilter.RequestFailedException(local5_18_m08010cc909caa915 + " " + local3_1_m08010cc909caa915.getResponseMessage());
      }
   }

   protected int connectionReadTimeout() {
      return 2000;
   }

   protected static String getEndpointFromConfig(@Nullable JsonObject arg0_mef9a309f7fbb3441, String arg1_mef9a309f7fbb3441, String arg2_mef9a309f7fbb3441) {
      return arg0_mef9a309f7fbb3441 != null
         ? GsonHelper.getAsString(arg0_mef9a309f7fbb3441, arg1_mef9a309f7fbb3441, arg2_mef9a309f7fbb3441)
         : arg2_mef9a309f7fbb3441;
   }

   private JsonObject processRequestResponse(JsonObject arg0_mb7d4916c39c5228f, URL arg1_mb7d4916c39c5228f) throws IOException {
      HttpURLConnection local3_1_mb7d4916c39c5228f = this.makeRequest(arg0_mb7d4916c39c5228f, arg1_mb7d4916c39c5228f);

      try (InputStream local5_2_mb7d4916c39c5228f = local3_1_mb7d4916c39c5228f.getInputStream()) {
         if (local3_1_mb7d4916c39c5228f.getResponseCode() == 204) {
            return new JsonObject();
         }

         try {
            return Streams.parse(new JsonReader(new InputStreamReader(local5_2_mb7d4916c39c5228f, StandardCharsets.UTF_8))).getAsJsonObject();
         } finally {
            this.drainStream(local5_2_mb7d4916c39c5228f);
         }
      }
   }

   protected HttpURLConnection getURLConnection(URL arg0_m61ea7503a0a78ca7) throws IOException {
      HttpURLConnection local2_1_m61ea7503a0a78ca7 = (HttpURLConnection)arg0_m61ea7503a0a78ca7.openConnection();
      local2_1_m61ea7503a0a78ca7.setConnectTimeout(15000);
      local2_1_m61ea7503a0a78ca7.setReadTimeout(this.connectionReadTimeout());
      local2_1_m61ea7503a0a78ca7.setUseCaches(false);
      local2_1_m61ea7503a0a78ca7.setDoOutput(true);
      local2_1_m61ea7503a0a78ca7.setDoInput(true);
      local2_1_m61ea7503a0a78ca7.setRequestMethod("POST");
      local2_1_m61ea7503a0a78ca7.setRequestProperty("Content-Type", "application/json; charset=utf-8");
      local2_1_m61ea7503a0a78ca7.setRequestProperty("Accept", "application/json");
      local2_1_m61ea7503a0a78ca7.setRequestProperty("User-Agent", "Minecraft server" + SharedConstants.getCurrentVersion().getName());
      return local2_1_m61ea7503a0a78ca7;
   }

   public TextFilter createContext(GameProfile arg0_m7abbcbf02f0b7405) {
      return new ServerTextFilter.PlayerContext(arg0_m7abbcbf02f0b7405);
   }

   protected void drainStream(InputStream arg0_m6322564d0847a3df) throws IOException {
      byte[] local2_1_m6322564d0847a3df = new byte[1024];

      while (arg0_m6322564d0847a3df.read(local2_1_m6322564d0847a3df) != -1) {
      }
   }

   protected abstract void setAuthorizationProperty(HttpURLConnection var1);

   protected CompletableFuture<FilteredText> requestMessageProcessing(
      GameProfile arg0_meff63058e0961168,
      String arg1_meff63058e0961168,
      ServerTextFilter.IgnoreStrategy arg2_meff63058e0961168,
      Executor arg3_meff63058e0961168
   ) {
      return arg1_meff63058e0961168.isEmpty() ? CompletableFuture.completedFuture(FilteredText.EMPTY) : CompletableFuture.supplyAsync(() -> {
         JsonObject local4_1_m915ad3f16b3c6dd5 = this.chatEncoder.encode(arg0_meff63058e0961168, arg1_meff63058e0961168);

         try {
            JsonObject local5_2_m915ad3f16b3c6dd5 = this.processRequestResponse(local4_1_m915ad3f16b3c6dd5, this.chatEndpoint);
            return this.filterText(arg1_meff63058e0961168, arg2_meff63058e0961168, local5_2_m915ad3f16b3c6dd5);
         } catch (Exception local5_5_m915ad3f16b3c6dd5) {
            LOGGER.warn("Failed to validate message '{}'", arg1_meff63058e0961168, local5_5_m915ad3f16b3c6dd5);
            return FilteredText.fullyFiltered(arg1_meff63058e0961168);
         }
      }, arg3_meff63058e0961168);
   }

   protected static URL getEndpoint(
      URI arg0_m8023d0c863f9abbf, @Nullable JsonObject arg1_m8023d0c863f9abbf, String arg2_m8023d0c863f9abbf, String arg3_m8023d0c863f9abbf
   ) throws MalformedURLException {
      String local4_1_m8023d0c863f9abbf = getEndpointFromConfig(arg1_m8023d0c863f9abbf, arg2_m8023d0c863f9abbf, arg3_m8023d0c863f9abbf);
      return arg0_m8023d0c863f9abbf.resolve("/" + local4_1_m8023d0c863f9abbf).toURL();
   }

   protected abstract FilteredText filterText(String var1, ServerTextFilter.IgnoreStrategy var2, JsonObject var3);

   @Override
   public void close() {
      this.workerPool.shutdownNow();
   }

   protected ServerTextFilter(
      URL arg0_ma195a4da7ee78260,
      ServerTextFilter.MessageEncoder arg1_ma195a4da7ee78260,
      ServerTextFilter.IgnoreStrategy arg2_ma195a4da7ee78260,
      ExecutorService arg3_ma195a4da7ee78260
   ) {
      this.chatIgnoreStrategy = arg2_ma195a4da7ee78260;
      this.workerPool = arg3_ma195a4da7ee78260;
      this.chatEndpoint = arg0_ma195a4da7ee78260;
      this.chatEncoder = arg1_ma195a4da7ee78260;
   }

   @Nullable
   public static ServerTextFilter createFromConfig(DedicatedServerProperties arg0_mc5a63af88266d41c) {
      String local1_1_mc5a63af88266d41c = arg0_mc5a63af88266d41c.textFilteringConfig;
      if (StringUtil.isBlank(local1_1_mc5a63af88266d41c)) {
         return null;
      }

      return switch (arg0_mc5a63af88266d41c.textFilteringVersion) {
         case 0 -> LegacyTextFilter.createTextFilterFromConfig(local1_1_mc5a63af88266d41c);
         case 1 -> PlayerSafetyServiceTextFilter.createTextFilterFromConfig(local1_1_mc5a63af88266d41c);
         default -> {
            LOGGER.warn("Could not create text filter - unsupported text filtering version used");
            yield null;
         }
      };
   }

   @FunctionalInterface
   public interface IgnoreStrategy {
      ServerTextFilter.IgnoreStrategy NEVER_IGNORE = (arg0_mdf2babe098c8d044, arg1_mdf2babe098c8d044) -> false;
      ServerTextFilter.IgnoreStrategy IGNORE_FULLY_FILTERED = (arg0_m44fbeac67a98a0e6, arg1_m44fbeac67a98a0e6) -> arg0_m44fbeac67a98a0e6.length()
         == arg1_m44fbeac67a98a0e6;

      static ServerTextFilter.IgnoreStrategy ignoreOverThreshold(int arg0_m9ba04354cbeaa455) {
         return (arg1_m2d595c327e399849, arg2_m2d595c327e399849) -> arg2_m2d595c327e399849 >= arg0_m9ba04354cbeaa455;
      }

      boolean shouldIgnore(String var1, int var2);

      static ServerTextFilter.IgnoreStrategy select(int arg0_m6fa929a3133dadaf) {
         return switch (arg0_m6fa929a3133dadaf) {
            case -1 -> NEVER_IGNORE;
            case 0 -> IGNORE_FULLY_FILTERED;
            default -> ignoreOverThreshold(arg0_m6fa929a3133dadaf);
         };
      }
   }

   @FunctionalInterface
   protected interface MessageEncoder {
      JsonObject encode(GameProfile var1, String var2);
   }

   protected class PlayerContext implements TextFilter {
      protected final GameProfile profile;
      protected final Executor streamExecutor;

      protected PlayerContext(GameProfile var2) {
         this.profile = var2;
         ConsecutiveExecutor var3 = new ConsecutiveExecutor(ServerTextFilter.this.workerPool, "chat stream for " + var2.getName());
         this.streamExecutor = var3::schedule;
      }

      @Override
      public CompletableFuture<List<FilteredText>> processMessageBundle(List<String> var1) {
         java.util.List<java.util.concurrent.CompletableFuture<net.minecraft.server.network.FilteredText>> var2 = var1.stream()
            .map(var1x -> ServerTextFilter.this.requestMessageProcessing(this.profile, var1x, ServerTextFilter.this.chatIgnoreStrategy, this.streamExecutor))
            .collect(ImmutableList.toImmutableList());
         return Util.<FilteredText>sequenceFailFast(var2).exceptionally(var0 -> ImmutableList.of());
      }

      @Override
      public CompletableFuture<FilteredText> processStreamMessage(String var1) {
         return ServerTextFilter.this.requestMessageProcessing(this.profile, var1, ServerTextFilter.this.chatIgnoreStrategy, this.streamExecutor);
      }
   }

   protected static class RequestFailedException extends RuntimeException {
      protected RequestFailedException(String var1) {
         super(var1);
      }
   }
}
