package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.task.LongRunningTask;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public abstract class ResettingWorldTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final long serverId;
   private final Component title;
   private final Runnable callback;

   @Override
   public Component getTitle() {
      return this.title;
   }

   protected abstract void sendResetRequest(RealmsClient client, long serverId) throws RealmsServiceException;

   @Override
   public void run() {
      RealmsClient client = RealmsClient.create();
      int retries = 0;

      while (retries < 25) {
         try {
            if (this.aborted()) {
               return;
            }

            this.sendResetRequest(client, this.serverId);
            if (this.aborted()) {
               return;
            }

            this.callback.run();
            return;
         } catch (com.mojang.realmsclient.exception.RetryCallException local3_10_mdea6ef5a3511a425) {
            if (this.aborted()) {
               return;
            }

            pause(local3_10_mdea6ef5a3511a425.delaySeconds);
            retries++;
         } catch (Exception local3_14_mdea6ef5a3511a425) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Couldn't reset world");
            this.error(local3_14_mdea6ef5a3511a425);
            return;
         }
      }
   }

   public ResettingWorldTask(long serverId, Component title, Runnable callback) {
      this.serverId = serverId;
      this.title = title;
      this.callback = callback;
   }
}
