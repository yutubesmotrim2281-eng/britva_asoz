package com.mojang.realmsclient.exception;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsHttpException extends RuntimeException {
   public RealmsHttpException(String arg0_mced5c47678a51079, Exception arg1_mced5c47678a51079) {
      super(arg0_mced5c47678a51079, arg1_mced5c47678a51079);
   }
}
