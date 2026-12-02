package com.mojang.blaze3d.platform;

import java.io.File;
import java.time.Duration;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.server.dedicated.ServerWatchdog;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientShutdownWatchdog {
   private static final Duration CRASH_REPORT_PRELOAD_LOAD = Duration.ofSeconds(15L);

   public static void startShutdownWatchdog(File arg0_m63b109339667cf9e, long arg1_m63b109339667cf9e) {
      Thread local3_1_m63b109339667cf9e = new Thread(() -> {
         try {
            Thread.sleep(CRASH_REPORT_PRELOAD_LOAD);
         } catch (InterruptedException local3_3_me66e2a3356225432) {
            return;
         }

         CrashReport local3_5_me66e2a3356225432 = ServerWatchdog.createWatchdogCrashReport("Client shutdown", arg1_m63b109339667cf9e);
         Minecraft.saveReport(arg0_m63b109339667cf9e, local3_5_me66e2a3356225432);
      });
      local3_1_m63b109339667cf9e.setDaemon(true);
      local3_1_m63b109339667cf9e.setName("Client shutdown watchdog");
      local3_1_m63b109339667cf9e.start();
   }
}
