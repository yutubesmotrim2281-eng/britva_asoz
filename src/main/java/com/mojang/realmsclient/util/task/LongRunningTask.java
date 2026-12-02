package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public abstract class LongRunningTask implements Runnable {
   protected static final int NUMBER_OF_RETRIES = 25;
   private static final Logger LOGGER = LogUtils.getLogger();
   private boolean aborted = false;

   public void abortTask() {
      this.aborted = true;
   }

   protected void error(Component arg0_mfdae29d7fc6d9daa) {
      this.abortTask();
      Minecraft local2_1_mfdae29d7fc6d9daa = Minecraft.getInstance();
      local2_1_mfdae29d7fc6d9daa.execute(
         () -> local2_1_mfdae29d7fc6d9daa.setScreen(new RealmsGenericErrorScreen(arg0_mfdae29d7fc6d9daa, new RealmsMainScreen(new TitleScreen())))
      );
   }

   protected void error(Exception arg0_m9204a8ef31ac307d) {
      if (arg0_m9204a8ef31ac307d instanceof RealmsServiceException local2_1_m9204a8ef31ac307d) {
         this.error(local2_1_m9204a8ef31ac307d.realmsError.errorMessage());
      } else {
         this.error(Component.literal(arg0_m9204a8ef31ac307d.getMessage()));
      }
   }

   public void init() {
   }

   public static void setScreen(Screen arg0_m23023dbdd759a41a) {
      Minecraft local1_1_m23023dbdd759a41a = Minecraft.getInstance();
      local1_1_m23023dbdd759a41a.execute(() -> local1_1_m23023dbdd759a41a.setScreen(arg0_m23023dbdd759a41a));
   }

   protected static void pause(long arg0_mb396330167218d61) {
      try {
         Thread.sleep(arg0_mb396330167218d61 * 1000L);
      } catch (InterruptedException local2_3_mb396330167218d61) {
         Thread.currentThread().interrupt();
         LOGGER.error("", local2_3_mb396330167218d61);
      }
   }

   public abstract Component getTitle();

   protected void error(RealmsServiceException arg0_m3fa930561a6161c7) {
      this.error(arg0_m3fa930561a6161c7.realmsError.errorMessage());
   }

   public boolean aborted() {
      return this.aborted;
   }

   public void tick() {
   }
}
