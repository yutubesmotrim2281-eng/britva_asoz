package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.gui.screens.RealmsConfigureWorldScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.exception.RetryCallException;

@OnlyIn(Dist.CLIENT)
public class OpenServerTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.configure.world.opening");
   private final RealmsServer serverData;
   private final Screen returnScreen;
   private final boolean join;
   private final Minecraft minecraft;

   @Override
   public Component getTitle() {
      return TITLE;
   }

   @Override
   public void run() {
      RealmsClient local1_1_m10026ea51ad7a0a0 = RealmsClient.create();

      for (int local2_2_m10026ea51ad7a0a0 = 0; local2_2_m10026ea51ad7a0a0 < 25; local2_2_m10026ea51ad7a0a0++) {
         if (this.aborted()) {
            return;
         }

         try {
            boolean local3_4_m10026ea51ad7a0a0 = local1_1_m10026ea51ad7a0a0.open(this.serverData.id);
            if (local3_4_m10026ea51ad7a0a0) {
               this.minecraft.execute(() -> {
                  if (this.returnScreen instanceof RealmsConfigureWorldScreen) {
                     ((RealmsConfigureWorldScreen)this.returnScreen).stateChanged();
                  }

                  this.serverData.state = RealmsServer.State.OPEN;
                  if (this.join) {
                     RealmsMainScreen.play(this.serverData, this.returnScreen);
                  } else {
                     this.minecraft.setScreen(this.returnScreen);
                  }
               });
               break;
            }
         } catch (com.mojang.realmsclient.exception.RetryCallException local3_8_m10026ea51ad7a0a0) {
            if (this.aborted()) {
               return;
            }

            pause(local3_8_m10026ea51ad7a0a0.delaySeconds);
         } catch (Exception local3_12_m10026ea51ad7a0a0) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Failed to open server", local3_12_m10026ea51ad7a0a0);
            this.error(local3_12_m10026ea51ad7a0a0);
         }
      }
   }

   public OpenServerTask(RealmsServer arg0_m2b9f8473a9c4b935, Screen arg1_m2b9f8473a9c4b935, boolean arg2_m2b9f8473a9c4b935, Minecraft arg3_m2b9f8473a9c4b935) {
      this.serverData = arg0_m2b9f8473a9c4b935;
      this.returnScreen = arg1_m2b9f8473a9c4b935;
      this.join = arg2_m2b9f8473a9c4b935;
      this.minecraft = arg3_m2b9f8473a9c4b935;
   }
}
