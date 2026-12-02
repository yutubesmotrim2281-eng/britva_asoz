package com.mojang.realmsclient.client;

import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UploadStatus {
   private volatile long bytesWritten;
   private volatile long totalBytes;
   private long previousTimeSnapshot = Util.getMillis();
   private long previousBytesWritten;
   private long bytesPerSecond;

   public void setTotalBytes(long arg0_m128715b66f4e58ba) {
      this.totalBytes = arg0_m128715b66f4e58ba;
   }

   public long getBytesPerSecond() {
      return this.bytesPerSecond;
   }

   public boolean uploadStarted() {
      return this.bytesWritten != 0L;
   }

   public boolean uploadCompleted() {
      return this.bytesWritten == this.getTotalBytes();
   }

   public void onWrite(long arg0_m1769bb813e248b64) {
      this.bytesWritten += arg0_m1769bb813e248b64;
   }

   public double getPercentage() {
      return Math.min((double)this.getBytesWritten() / this.getTotalBytes(), 1.0);
   }

   public void refreshBytesPerSecond() {
      long local1_1_md9583c7a9fd4dfef = Util.getMillis();
      long local3_2_md9583c7a9fd4dfef = local1_1_md9583c7a9fd4dfef - this.previousTimeSnapshot;
      if (local3_2_md9583c7a9fd4dfef >= 1000L) {
         long local5_3_md9583c7a9fd4dfef = this.bytesWritten;
         this.bytesPerSecond = 1000L * (local5_3_md9583c7a9fd4dfef - this.previousBytesWritten) / local3_2_md9583c7a9fd4dfef;
         this.previousBytesWritten = local5_3_md9583c7a9fd4dfef;
         this.previousTimeSnapshot = local1_1_md9583c7a9fd4dfef;
      }
   }

   public long getBytesWritten() {
      return this.bytesWritten;
   }

   public long getTotalBytes() {
      return this.totalBytes;
   }
}
