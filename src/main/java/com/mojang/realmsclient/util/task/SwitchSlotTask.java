package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.exception.RetryCallException;

@OnlyIn(Dist.CLIENT)
public class SwitchSlotTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.minigame.world.slot.screen.title");
   private final long realmId;
   private final int slot;
   private final Runnable callback;

   public SwitchSlotTask(long arg0_m3e3e0b9683b86aaf, int arg1_m3e3e0b9683b86aaf, Runnable arg2_m3e3e0b9683b86aaf) {
      this.realmId = arg0_m3e3e0b9683b86aaf;
      this.slot = arg1_m3e3e0b9683b86aaf;
      this.callback = arg2_m3e3e0b9683b86aaf;
   }

   @Override
   public void run() {
      RealmsClient local1_1_m7776da129a395622 = RealmsClient.create();

      for (int local2_2_m7776da129a395622 = 0; local2_2_m7776da129a395622 < 25; local2_2_m7776da129a395622++) {
         try {
            if (this.aborted()) {
               return;
            }

            if (local1_1_m7776da129a395622.switchSlot(this.realmId, this.slot)) {
               this.callback.run();
               break;
            }
         } catch (com.mojang.realmsclient.exception.RetryCallException local3_9_m7776da129a395622) {
            if (this.aborted()) {
               return;
            }

            pause(local3_9_m7776da129a395622.delaySeconds);
         } catch (Exception local3_13_m7776da129a395622) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Couldn't switch world!");
            this.error(local3_13_m7776da129a395622);
         }
      }
   }

   @Override
   public Component getTitle() {
      return TITLE;
   }
}
