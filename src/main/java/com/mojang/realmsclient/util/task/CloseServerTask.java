package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.gui.screens.RealmsConfigureWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.exception.RetryCallException;

@OnlyIn(Dist.CLIENT)
public class CloseServerTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.configure.world.closing");
   private final RealmsServer serverData;
   private final RealmsConfigureWorldScreen configureScreen;

   public CloseServerTask(RealmsServer arg0_mdaae189ec3dde141, RealmsConfigureWorldScreen arg1_mdaae189ec3dde141) {
      this.serverData = arg0_mdaae189ec3dde141;
      this.configureScreen = arg1_mdaae189ec3dde141;
   }

   @Override
   public void run() {
      RealmsClient local1_1_me61061127913bb59 = RealmsClient.create();

      for (int local2_2_me61061127913bb59 = 0; local2_2_me61061127913bb59 < 25; local2_2_me61061127913bb59++) {
         if (this.aborted()) {
            return;
         }

         try {
            boolean local3_4_me61061127913bb59 = local1_1_me61061127913bb59.close(this.serverData.id);
            if (local3_4_me61061127913bb59) {
               this.configureScreen.stateChanged();
               this.serverData.state = RealmsServer.State.CLOSED;
               setScreen(this.configureScreen);
               break;
            }
         } catch (com.mojang.realmsclient.exception.RetryCallException local3_8_me61061127913bb59) {
            if (this.aborted()) {
               return;
            }

            pause(local3_8_me61061127913bb59.delaySeconds);
         } catch (Exception local3_12_me61061127913bb59) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Failed to close server", local3_12_me61061127913bb59);
            this.error(local3_12_me61061127913bb59);
         }
      }
   }

   @Override
   public Component getTitle() {
      return TITLE;
   }
}
