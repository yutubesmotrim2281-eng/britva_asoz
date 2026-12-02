package com.mojang.realmsclient.gui.task;

import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public interface RepeatedDelayStrategy {
   com.mojang.realmsclient.gui.task.RepeatedDelayStrategy CONSTANT = new com.mojang.realmsclient.gui.task.RepeatedDelayStrategy() {
      @Override
      public long delayCyclesAfterFailure() {
         return 1L;
      }

      @Override
      public long delayCyclesAfterSuccess() {
         return 1L;
      }
   };

   long delayCyclesAfterFailure();

   static com.mojang.realmsclient.gui.task.RepeatedDelayStrategy exponentialBackoff(final int maxBackoff) {
      return new com.mojang.realmsclient.gui.task.RepeatedDelayStrategy() {
         private static final Logger LOGGER = LogUtils.getLogger();
         private int failureCount;

         @Override
         public long delayCyclesAfterFailure() {
            this.failureCount++;
            long delayCycles = Math.min(1L << this.failureCount, maxBackoff);
            LOGGER.debug("Skipping for {} extra cycles", delayCycles);
            return delayCycles;
         }

         @Override
         public long delayCyclesAfterSuccess() {
            this.failureCount = 0;
            return 1L;
         }
      };
   }

   long delayCyclesAfterSuccess();
}
