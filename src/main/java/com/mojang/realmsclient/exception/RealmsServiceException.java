package com.mojang.realmsclient.exception;

import com.mojang.realmsclient.client.RealmsError;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsServiceException extends Exception {
   public final RealmsError realmsError;

   @Override
   public String getMessage() {
      return this.realmsError.logMessage();
   }

   public RealmsServiceException(RealmsError arg0_meab997b6941a02f9) {
      this.realmsError = arg0_meab997b6941a02f9;
   }
}
