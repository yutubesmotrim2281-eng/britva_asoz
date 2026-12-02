package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.gui.screens.RealmsConfigureWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.exception.RetryCallException;

@OnlyIn(Dist.CLIENT)
public class SwitchMinigameTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.minigame.world.starting.screen.title");
   private final long realmId;
   private final WorldTemplate worldTemplate;
   private final RealmsConfigureWorldScreen lastScreen;

   @Override
   public Component getTitle() {
      return TITLE;
   }

   @Override
   public void run() {
      RealmsClient local1_1_m9cac1ffc615f980d = RealmsClient.create();

      for (int local2_2_m9cac1ffc615f980d = 0; local2_2_m9cac1ffc615f980d < 25; local2_2_m9cac1ffc615f980d++) {
         try {
            if (this.aborted()) {
               return;
            }

            if (local1_1_m9cac1ffc615f980d.putIntoMinigameMode(this.realmId, this.worldTemplate.id)) {
               setScreen(this.lastScreen);
               break;
            }
         } catch (com.mojang.realmsclient.exception.RetryCallException local3_9_m9cac1ffc615f980d) {
            if (this.aborted()) {
               return;
            }

            pause(local3_9_m9cac1ffc615f980d.delaySeconds);
         } catch (Exception local3_13_m9cac1ffc615f980d) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Couldn't start mini game!");
            this.error(local3_13_m9cac1ffc615f980d);
         }
      }
   }

   public SwitchMinigameTask(long arg0_m4c9811c528d416ea, WorldTemplate arg1_m4c9811c528d416ea, RealmsConfigureWorldScreen arg2_m4c9811c528d416ea) {
      this.realmId = arg0_m4c9811c528d416ea;
      this.worldTemplate = arg1_m4c9811c528d416ea;
      this.lastScreen = arg2_m4c9811c528d416ea;
   }
}
