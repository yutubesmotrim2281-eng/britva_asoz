package com.mojang.realmsclient.exception;

import com.mojang.realmsclient.client.RealmsError;
import com.mojang.realmsclient.exception.RealmsServiceException;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RetryCallException extends RealmsServiceException {
   public static final int DEFAULT_DELAY = 5;
   public final int delaySeconds;

   public RetryCallException(int arg0_m3e0ea4fdec2e8bf9, int arg1_m3e0ea4fdec2e8bf9) {
      super(RealmsError.CustomError.retry(arg1_m3e0ea4fdec2e8bf9));
      if (arg0_m3e0ea4fdec2e8bf9 >= 0 && arg0_m3e0ea4fdec2e8bf9 <= 120) {
         this.delaySeconds = arg0_m3e0ea4fdec2e8bf9;
      } else {
         this.delaySeconds = 5;
      }
   }
}
