package net.minecraft.client.renderer;

import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class SectionBufferBuilderPool {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Queue<SectionBufferBuilderPack> freeBuffers;
   private volatile int freeBufferCount;

   @Nullable
   public SectionBufferBuilderPack acquire() {
      SectionBufferBuilderPack local1_1_m4d60cf8d66c783cc = this.freeBuffers.poll();
      if (local1_1_m4d60cf8d66c783cc != null) {
         this.freeBufferCount = this.freeBuffers.size();
         return local1_1_m4d60cf8d66c783cc;
      } else {
         return null;
      }
   }

   public void release(SectionBufferBuilderPack arg0_m1328c7d2ed06bafa) {
      this.freeBuffers.add(arg0_m1328c7d2ed06bafa);
      this.freeBufferCount = this.freeBuffers.size();
   }

   private SectionBufferBuilderPool(List<SectionBufferBuilderPack> arg0_m4eee6816476dae38) {
      this.freeBuffers = Queues.newArrayDeque(arg0_m4eee6816476dae38);
      this.freeBufferCount = this.freeBuffers.size();
   }

   public int getFreeBufferCount() {
      return this.freeBufferCount;
   }

   public static SectionBufferBuilderPool allocate(int arg0_mee2c208d5d31861a) {
      int local1_1_mee2c208d5d31861a = Math.max(1, (int)(Runtime.getRuntime().maxMemory() * 0.3) / SectionBufferBuilderPack.TOTAL_BUFFERS_SIZE);
      int local2_2_mee2c208d5d31861a = Math.max(1, Math.min(arg0_mee2c208d5d31861a, local1_1_mee2c208d5d31861a));
      List<SectionBufferBuilderPack> local3_3_mee2c208d5d31861a = new ArrayList<>(local2_2_mee2c208d5d31861a);

      try {
         for (int local4_4_mee2c208d5d31861a = 0; local4_4_mee2c208d5d31861a < local2_2_mee2c208d5d31861a; local4_4_mee2c208d5d31861a++) {
            local3_3_mee2c208d5d31861a.add(new SectionBufferBuilderPack());
         }
      } catch (OutOfMemoryError local4_7_mee2c208d5d31861a) {
         LOGGER.warn("Allocated only {}/{} buffers", local3_3_mee2c208d5d31861a.size(), local2_2_mee2c208d5d31861a);
         int local5_8_mee2c208d5d31861a = Math.min(local3_3_mee2c208d5d31861a.size() * 2 / 3, local3_3_mee2c208d5d31861a.size() - 1);

         for (int local6_9_mee2c208d5d31861a = 0; local6_9_mee2c208d5d31861a < local5_8_mee2c208d5d31861a; local6_9_mee2c208d5d31861a++) {
            local3_3_mee2c208d5d31861a.remove(local3_3_mee2c208d5d31861a.size() - 1).close();
         }
      }

      return new SectionBufferBuilderPool(local3_3_mee2c208d5d31861a);
   }

   public boolean isEmpty() {
      return this.freeBuffers.isEmpty();
   }
}
