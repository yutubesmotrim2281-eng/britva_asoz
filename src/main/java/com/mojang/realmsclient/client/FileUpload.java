package com.mojang.realmsclient.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.UploadInfo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.User;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.Args;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException;
import com.mojang.realmsclient.gui.screens.UploadResult;

@OnlyIn(Dist.CLIENT)
public class FileUpload {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_RETRIES = 5;
   private static final String UPLOAD_PATH = "/upload";
   private final File file;
   private final long realmId;
   private final int slotId;
   private final UploadInfo uploadInfo;
   private final String sessionId;
   private final String username;
   private final String clientVersion;
   private final String worldVersion;
   private final UploadStatus uploadStatus;
   final AtomicBoolean cancelled = new AtomicBoolean(false);
   @Nullable
   private CompletableFuture<com.mojang.realmsclient.gui.screens.UploadResult> uploadTask;
   private final RequestConfig requestConfig = RequestConfig.custom()
      .setSocketTimeout((int)TimeUnit.MINUTES.toMillis(10L))
      .setConnectTimeout((int)TimeUnit.SECONDS.toMillis(15L))
      .build();

   private void cleanup(HttpPost arg0_m60078b0016a88d06, @Nullable CloseableHttpClient arg1_m60078b0016a88d06) {
      arg0_m60078b0016a88d06.releaseConnection();
      if (arg1_m60078b0016a88d06 != null) {
         try {
            arg1_m60078b0016a88d06.close();
         } catch (IOException local3_4_m60078b0016a88d06) {
            LOGGER.error("Failed to close Realms upload client");
         }
      }
   }

   public boolean isFinished() {
      return this.uploadTask.isDone() || this.uploadTask.isCancelled();
   }

   private boolean shouldRetry(long arg0_mff4e877f8604b1e5, int arg1_mff4e877f8604b1e5) {
      return arg0_mff4e877f8604b1e5 > 0L && arg1_mff4e877f8604b1e5 + 1 < 5;
   }

   private void setupRequest(HttpPost arg0_maff07c95c834b45f) throws FileNotFoundException {
      arg0_maff07c95c834b45f.setHeader(
         "Cookie",
         "sid="
            + this.sessionId
            + ";token="
            + this.uploadInfo.getToken()
            + ";user="
            + this.username
            + ";version="
            + this.clientVersion
            + ";worldVersion="
            + this.worldVersion
      );
      FileUpload.CustomInputStreamEntity local2_1_maff07c95c834b45f = new FileUpload.CustomInputStreamEntity(
         new FileInputStream(this.file), this.file.length(), this.uploadStatus
      );
      local2_1_maff07c95c834b45f.setContentType("application/octet-stream");
      arg0_maff07c95c834b45f.setEntity(local2_1_maff07c95c834b45f);
   }

   private void handleResponse(HttpResponse arg0_mb3e46870ce88a69a, com.mojang.realmsclient.gui.screens.UploadResult.Builder arg1_mb3e46870ce88a69a) throws IOException {
      int local3_1_mb3e46870ce88a69a = arg0_mb3e46870ce88a69a.getStatusLine().getStatusCode();
      if (local3_1_mb3e46870ce88a69a == 401) {
         LOGGER.debug("Realms server returned 401: {}", arg0_mb3e46870ce88a69a.getFirstHeader("WWW-Authenticate"));
      }

      arg1_mb3e46870ce88a69a.withStatusCode(local3_1_mb3e46870ce88a69a);
      if (arg0_mb3e46870ce88a69a.getEntity() != null) {
         String local4_3_mb3e46870ce88a69a = EntityUtils.toString(arg0_mb3e46870ce88a69a.getEntity(), "UTF-8");
         if (local4_3_mb3e46870ce88a69a != null) {
            try {
               JsonParser local5_5_mb3e46870ce88a69a = new JsonParser();
               JsonElement local6_6_mb3e46870ce88a69a = local5_5_mb3e46870ce88a69a.parse(local4_3_mb3e46870ce88a69a).getAsJsonObject().get("errorMsg");
               Optional<String> local7_7_mb3e46870ce88a69a = Optional.ofNullable(local6_6_mb3e46870ce88a69a).map(JsonElement::getAsString);
               arg1_mb3e46870ce88a69a.withErrorMessage(local7_7_mb3e46870ce88a69a.orElse(null));
            } catch (Exception var8) {
            }
         }
      }
   }

   public void cancel() {
      this.cancelled.set(true);
   }

   public FileUpload(
      File arg0_m1eabfb51a9365c37,
      long arg1_m1eabfb51a9365c37,
      int arg2_m1eabfb51a9365c37,
      UploadInfo arg3_m1eabfb51a9365c37,
      User arg4_m1eabfb51a9365c37,
      String arg5_m1eabfb51a9365c37,
      String arg6_m1eabfb51a9365c37,
      UploadStatus arg7_m1eabfb51a9365c37
   ) {
      this.file = arg0_m1eabfb51a9365c37;
      this.realmId = arg1_m1eabfb51a9365c37;
      this.slotId = arg2_m1eabfb51a9365c37;
      this.uploadInfo = arg3_m1eabfb51a9365c37;
      this.sessionId = arg4_m1eabfb51a9365c37.getSessionId();
      this.username = arg4_m1eabfb51a9365c37.getName();
      this.clientVersion = arg5_m1eabfb51a9365c37;
      this.worldVersion = arg6_m1eabfb51a9365c37;
      this.uploadStatus = arg7_m1eabfb51a9365c37;
   }

   private com.mojang.realmsclient.gui.screens.UploadResult requestUpload(int arg0_m57e1b89264e9989a) {
      com.mojang.realmsclient.gui.screens.UploadResult.Builder local2_1_m57e1b89264e9989a = new com.mojang.realmsclient.gui.screens.UploadResult.Builder();
      if (this.cancelled.get()) {
         return local2_1_m57e1b89264e9989a.build();
      }

      this.uploadStatus.setTotalBytes(this.file.length());
      HttpPost local3_3_m57e1b89264e9989a = new HttpPost(this.uploadInfo.getUploadEndpoint().resolve("/upload/" + this.realmId + "/" + this.slotId));
      CloseableHttpClient local4_4_m57e1b89264e9989a = HttpClientBuilder.create().setDefaultRequestConfig(this.requestConfig).build();

      com.mojang.realmsclient.gui.screens.UploadResult local5_9_m57e1b89264e9989a;
      try {
         this.setupRequest(local3_3_m57e1b89264e9989a);
         HttpResponse local6_5_m57e1b89264e9989a = local4_4_m57e1b89264e9989a.execute(local3_3_m57e1b89264e9989a);
         long local7_6_m57e1b89264e9989a = this.getRetryDelaySeconds(local6_5_m57e1b89264e9989a);
         if (!this.shouldRetry(local7_6_m57e1b89264e9989a, arg0_m57e1b89264e9989a)) {
            this.handleResponse(local6_5_m57e1b89264e9989a, local2_1_m57e1b89264e9989a);
            return local2_1_m57e1b89264e9989a.build();
         }

         local5_9_m57e1b89264e9989a = this.retryUploadAfter(local7_6_m57e1b89264e9989a, arg0_m57e1b89264e9989a);
      } catch (Exception local6_11_m57e1b89264e9989a) {
         if (!this.cancelled.get()) {
            LOGGER.error("Caught exception while uploading: ", local6_11_m57e1b89264e9989a);
            return local2_1_m57e1b89264e9989a.build();
         }

         throw new com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException();
      } finally {
         this.cleanup(local3_3_m57e1b89264e9989a, local4_4_m57e1b89264e9989a);
      }

      return local5_9_m57e1b89264e9989a;
   }

   public com.mojang.realmsclient.gui.screens.UploadResult upload() {
      if (this.uploadTask != null) {
         return new com.mojang.realmsclient.gui.screens.UploadResult.Builder().build();
      } else {
         this.uploadTask = CompletableFuture.supplyAsync(() -> this.requestUpload(0), Util.backgroundExecutor());
         if (this.cancelled.get()) {
            this.cancel();
            return new com.mojang.realmsclient.gui.screens.UploadResult.Builder().build();
         } else {
            return this.uploadTask.join();
         }
      }
   }

   private com.mojang.realmsclient.gui.screens.UploadResult retryUploadAfter(long arg0_m7943c7dd4643ec25, int arg1_m7943c7dd4643ec25) throws InterruptedException {
      Thread.sleep(Duration.ofSeconds(arg0_m7943c7dd4643ec25).toMillis());
      return this.requestUpload(arg1_m7943c7dd4643ec25 + 1);
   }

   private long getRetryDelaySeconds(HttpResponse arg0_mfb18506c322be044) {
      return Optional.ofNullable(arg0_mfb18506c322be044.getFirstHeader("Retry-After")).map(NameValuePair::getValue).map(Long::valueOf).orElse(0L);
   }

   @OnlyIn(Dist.CLIENT)
   class CustomInputStreamEntity extends InputStreamEntity {
      private final long length;
      private final InputStream content;
      private final UploadStatus uploadStatus;

      public CustomInputStreamEntity(InputStream arg1_m6784f38e4a14f506, long arg2_m6784f38e4a14f506, UploadStatus arg3_m6784f38e4a14f506) {
         super(arg1_m6784f38e4a14f506);
         this.content = arg1_m6784f38e4a14f506;
         this.length = arg2_m6784f38e4a14f506;
         this.uploadStatus = arg3_m6784f38e4a14f506;
      }

      @Override
      public void writeTo(OutputStream arg0_m561f554183889005) throws IOException {
         Args.notNull(arg0_m561f554183889005, "Output stream");

         try (InputStream local2_1_m561f554183889005 = this.content) {
            byte[] local3_2_m561f554183889005 = new byte[4096];
            int local4_4_m561f554183889005;
            if (this.length < 0L) {
               while ((local4_4_m561f554183889005 = local2_1_m561f554183889005.read(local3_2_m561f554183889005)) != -1) {
                  if (FileUpload.this.cancelled.get()) {
                     throw new com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException();
                  }

                  arg0_m561f554183889005.write(local3_2_m561f554183889005, 0, local4_4_m561f554183889005);
                  this.uploadStatus.onWrite(local4_4_m561f554183889005);
               }
            } else {
               long local5_7_m561f554183889005 = this.length;

               while (local5_7_m561f554183889005 > 0L) {
                  local4_4_m561f554183889005 = local2_1_m561f554183889005.read(local3_2_m561f554183889005, 0, (int)Math.min(4096L, local5_7_m561f554183889005));
                  if (local4_4_m561f554183889005 == -1) {
                     break;
                  }

                  if (FileUpload.this.cancelled.get()) {
                     throw new com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException();
                  }

                  arg0_m561f554183889005.write(local3_2_m561f554183889005, 0, local4_4_m561f554183889005);
                  this.uploadStatus.onWrite(local4_4_m561f554183889005);
                  local5_7_m561f554183889005 -= local4_4_m561f554183889005;
                  arg0_m561f554183889005.flush();
               }
            }
         }
      }
   }
}
