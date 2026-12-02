package com.mojang.realmsclient.gui.screens;

import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UploadResult {
   public final int statusCode;
   @Nullable
   public final String errorMessage;

   UploadResult(int arg0_m4d6d7d848c2489f4, String arg1_m4d6d7d848c2489f4) {
      this.statusCode = arg0_m4d6d7d848c2489f4;
      this.errorMessage = arg1_m4d6d7d848c2489f4;
   }

   @Nullable
   public String getSimplifiedErrorMessage() {
      if (this.statusCode >= 200 && this.statusCode < 300) {
         return null;
      } else {
         return this.statusCode == 400 && this.errorMessage != null ? this.errorMessage : String.valueOf(this.statusCode);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private int statusCode = -1;
      private String errorMessage;

      public com.mojang.realmsclient.gui.screens.UploadResult.Builder withStatusCode(int arg0_m1aab12f99c4b11be) {
         this.statusCode = arg0_m1aab12f99c4b11be;
         return this;
      }

      public com.mojang.realmsclient.gui.screens.UploadResult build() {
         return new com.mojang.realmsclient.gui.screens.UploadResult(this.statusCode, this.errorMessage);
      }

      public com.mojang.realmsclient.gui.screens.UploadResult.Builder withErrorMessage(@Nullable String arg0_m0fa9843aa15cb443) {
         this.errorMessage = arg0_m0fa9843aa15cb443;
         return this;
      }
   }
}
