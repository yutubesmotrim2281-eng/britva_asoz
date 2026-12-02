package com.mojang.realmsclient.client.worldupload;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.FileUpload;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.UploadInfo;
import com.mojang.realmsclient.exception.RealmsServiceException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.User;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsWorldUpload {
   private static final Logger logger = LogUtils.getLogger();
   public static final int UPLOAD_RETRIES = 20;
   private final RealmsClient realmsClient = RealmsClient.create();
   private final Path worldFolder;
   private final RealmsWorldOptions realmsWorldOptions;
   private final User user;
   private final long realmId;
   private final int slotId;
   private final com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker c_0IdSLQCgJYKZQ7Em;
   private volatile boolean cancelled;
   @Nullable
   private FileUpload fileUpload;

   public CompletableFuture<?> packAndUpload() {
      return CompletableFuture.runAsync(
         () -> {
            File local1_1_me7f74782a64a550f = null;

            try {
               UploadInfo local2_2_me7f74782a64a550f = this.requestUploadInfoWithRetries();
               local1_1_me7f74782a64a550f = com.mojang.realmsclient.client.worldupload.RealmsUploadWorldPacker.pack(this.worldFolder, () -> this.cancelled);
               this.c_0IdSLQCgJYKZQ7Em.setUploading();
               FileUpload local3_3_me7f74782a64a550f = new FileUpload(
                  local1_1_me7f74782a64a550f,
                  this.realmId,
                  this.slotId,
                  local2_2_me7f74782a64a550f,
                  this.user,
                  SharedConstants.getCurrentVersion().getName(),
                  this.realmsWorldOptions.version,
                  this.c_0IdSLQCgJYKZQ7Em.getUploadStatus()
               );
               this.fileUpload = local3_3_me7f74782a64a550f;
               com.mojang.realmsclient.gui.screens.UploadResult local4_4_me7f74782a64a550f = local3_3_me7f74782a64a550f.upload();
               String local5_5_me7f74782a64a550f = local4_4_me7f74782a64a550f.getSimplifiedErrorMessage();
               if (local5_5_me7f74782a64a550f != null) {
                  throw new com.mojang.realmsclient.client.worldupload.RealmsUploadFailedException(local5_5_me7f74782a64a550f);
               }

               com.mojang.realmsclient.util.UploadTokenCache.invalidate(this.realmId);
               this.realmsClient.updateSlot(this.realmId, this.slotId, this.realmsWorldOptions);
            } catch (IOException local2_9_me7f74782a64a550f) {
               throw new com.mojang.realmsclient.client.worldupload.RealmsUploadFailedException(local2_9_me7f74782a64a550f.getMessage());
            } catch (RealmsServiceException local2_11_me7f74782a64a550f) {
               throw new com.mojang.realmsclient.client.worldupload.RealmsUploadFailedException(local2_11_me7f74782a64a550f.realmsError.errorMessage());
            } catch (CancellationException | InterruptedException local2_13_me7f74782a64a550f) {
               throw new com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException();
            } finally {
               if (local1_1_me7f74782a64a550f != null) {
                  logger.debug("Deleting file {}", local1_1_me7f74782a64a550f.getAbsolutePath());
                  local1_1_me7f74782a64a550f.delete();
               }
            }
         },
         Util.backgroundExecutor()
      );
   }

   private UploadInfo requestUploadInfoWithRetries() throws InterruptedException, RealmsServiceException {
      for (int local1_1_m79c706f1a0aa5cb7 = 0; local1_1_m79c706f1a0aa5cb7 < 20; local1_1_m79c706f1a0aa5cb7++) {
         try {
            UploadInfo local2_3_m79c706f1a0aa5cb7 = this.realmsClient.requestUploadInfo(this.realmId);
            if (this.cancelled) {
               throw new com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException();
            }

            if (local2_3_m79c706f1a0aa5cb7 != null) {
               if (!local2_3_m79c706f1a0aa5cb7.isWorldClosed()) {
                  throw new com.mojang.realmsclient.client.worldupload.RealmsUploadWorldNotClosedException();
               }

               return local2_3_m79c706f1a0aa5cb7;
            }
         } catch (com.mojang.realmsclient.exception.RetryCallException local2_9_m79c706f1a0aa5cb7) {
            Thread.sleep(local2_9_m79c706f1a0aa5cb7.delaySeconds * 1000L);
         }
      }

      throw new com.mojang.realmsclient.client.worldupload.RealmsUploadWorldNotClosedException();
   }

   public RealmsWorldUpload(
      Path arg0_mb907abe17d88d9bf,
      RealmsWorldOptions arg1_mb907abe17d88d9bf,
      User arg2_mb907abe17d88d9bf,
      long arg3_mb907abe17d88d9bf,
      int arg4_mb907abe17d88d9bf,
      com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker arg5_mb907abe17d88d9bf
   ) {
      this.worldFolder = arg0_mb907abe17d88d9bf;
      this.realmsWorldOptions = arg1_mb907abe17d88d9bf;
      this.user = arg2_mb907abe17d88d9bf;
      this.realmId = arg3_mb907abe17d88d9bf;
      this.slotId = arg4_mb907abe17d88d9bf;
      this.c_0IdSLQCgJYKZQ7Em = arg5_mb907abe17d88d9bf;
   }

   public void cancel() {
      this.cancelled = true;
      if (this.fileUpload != null) {
         this.fileUpload.cancel();
         this.fileUpload = null;
      }
   }
}
