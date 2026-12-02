package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsDownloadLatestWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.util.task.LongRunningTask;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class DownloadTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.download.preparing");
   private final long realmId;
   private final int slot;
   private final Screen lastScreen;
   private final String downloadName;

   @Override
   public void run() {
      RealmsClient local1_1_m70b1202786ca3681 = RealmsClient.create();
      int local2_2_m70b1202786ca3681 = 0;

      while (local2_2_m70b1202786ca3681 < 25) {
         try {
            if (this.aborted()) {
               return;
            }

            WorldDownload local3_6_m70b1202786ca3681 = local1_1_m70b1202786ca3681.requestDownloadInfo(this.realmId, this.slot);
            pause(1L);
            if (this.aborted()) {
               return;
            }

            setScreen(new RealmsDownloadLatestWorldScreen(this.lastScreen, local3_6_m70b1202786ca3681, this.downloadName, arg0_mceea9ad03cecbe3f -> {}));
            return;
         } catch (com.mojang.realmsclient.exception.RetryCallException local3_11_m70b1202786ca3681) {
            if (this.aborted()) {
               return;
            }

            pause(local3_11_m70b1202786ca3681.delaySeconds);
            local2_2_m70b1202786ca3681++;
         } catch (RealmsServiceException local3_15_m70b1202786ca3681) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Couldn't download world data", local3_15_m70b1202786ca3681);
            setScreen(new RealmsGenericErrorScreen(local3_15_m70b1202786ca3681, this.lastScreen));
            return;
         } catch (Exception local3_18_m70b1202786ca3681) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Couldn't download world data", local3_18_m70b1202786ca3681);
            this.error(local3_18_m70b1202786ca3681);
            return;
         }
      }
   }

   @Override
   public Component getTitle() {
      return TITLE;
   }

   public DownloadTask(long arg0_mda130528f609e01d, int arg1_mda130528f609e01d, String arg2_mda130528f609e01d, Screen arg3_mda130528f609e01d) {
      this.realmId = arg0_mda130528f609e01d;
      this.slot = arg1_mda130528f609e01d;
      this.lastScreen = arg3_mda130528f609e01d;
      this.downloadName = arg2_mda130528f609e01d;
   }
}
