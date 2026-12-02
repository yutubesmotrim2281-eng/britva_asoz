package com.mojang.realmsclient.client.worldupload;

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsUploadFailedException extends com.mojang.realmsclient.client.worldupload.RealmsUploadException {
   private final Component errorMessage;

   public RealmsUploadFailedException(Component errorMessage) {
      this.errorMessage = errorMessage;
   }

   @Override
   public Component getStatusMessage() {
      return Component.translatable("mco.upload.failed", this.errorMessage);
   }

   public RealmsUploadFailedException(String errorMessage) {
      this(Component.literal(errorMessage));
   }
}
