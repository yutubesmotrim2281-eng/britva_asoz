package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.exception.RetryCallException;

@OnlyIn(Dist.CLIENT)
public class RestoreTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.backup.restoring");
   private final Backup backup;
   private final long realmId;
   private final RealmsConfigureWorldScreen lastScreen;

   public RestoreTask(Backup arg0_ma0b5ed98a5faff0f, long arg1_ma0b5ed98a5faff0f, RealmsConfigureWorldScreen arg2_ma0b5ed98a5faff0f) {
      this.backup = arg0_ma0b5ed98a5faff0f;
      this.realmId = arg1_ma0b5ed98a5faff0f;
      this.lastScreen = arg2_ma0b5ed98a5faff0f;
   }

   @Override
   public void run() {
      RealmsClient local1_1_m3054552a778111b3 = RealmsClient.create();
      int local2_2_m3054552a778111b3 = 0;

      while (local2_2_m3054552a778111b3 < 25) {
         try {
            if (this.aborted()) {
               return;
            }

            local1_1_m3054552a778111b3.restoreWorld(this.realmId, this.backup.backupId);
            pause(1L);
            if (this.aborted()) {
               return;
            }

            setScreen(this.lastScreen.getNewScreen());
            return;
         } catch (com.mojang.realmsclient.exception.RetryCallException local3_10_m3054552a778111b3) {
            if (this.aborted()) {
               return;
            }

            pause(local3_10_m3054552a778111b3.delaySeconds);
            local2_2_m3054552a778111b3++;
         } catch (RealmsServiceException local3_14_m3054552a778111b3) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Couldn't restore backup", local3_14_m3054552a778111b3);
            setScreen(new RealmsGenericErrorScreen(local3_14_m3054552a778111b3, this.lastScreen));
            return;
         } catch (Exception local3_17_m3054552a778111b3) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Couldn't restore backup", local3_17_m3054552a778111b3);
            this.error(local3_17_m3054552a778111b3);
            return;
         }
      }
   }

   @Override
   public Component getTitle() {
      return TITLE;
   }
}
