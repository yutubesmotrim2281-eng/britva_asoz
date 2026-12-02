package com.mojang.realmsclient.client.worldupload;

import com.mojang.realmsclient.client.UploadStatus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface RealmsWorldUploadStatusTracker {
   void setUploading();

   UploadStatus getUploadStatus();

   static com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker noOp() {
      return new com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker() {
         private final UploadStatus uploadStatus = new UploadStatus();

         @Override
         public void setUploading() {
         }

         @Override
         public UploadStatus getUploadStatus() {
            return this.uploadStatus;
         }
      };
   }
}
