package com.mojang.realmsclient.exception;

import java.lang.Thread.UncaughtExceptionHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsDefaultUncaughtExceptionHandler implements UncaughtExceptionHandler {
   private final Logger logger;

   public RealmsDefaultUncaughtExceptionHandler(Logger arg0_m11f3718e1f8bf8b8) {
      this.logger = arg0_m11f3718e1f8bf8b8;
   }

   @Override
   public void uncaughtException(Thread arg0_mff935e55827dea5b, Throwable arg1_mff935e55827dea5b) {
      this.logger.error("Caught previously unhandled exception", arg1_mff935e55827dea5b);
   }
}
