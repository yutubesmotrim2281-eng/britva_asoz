package net.minecraft;

import com.mojang.jtracy.TracyClient;
import com.mojang.jtracy.Zone;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public record TracingExecutor(ExecutorService service) implements Executor {
   @Override
   public void execute(Runnable arg0_m4464d598301e99f5) {
      this.service.execute(wrapUnnamed(arg0_m4464d598301e99f5));
   }

   public void shutdownAndAwait(long arg0_mc01484300050a44f, TimeUnit arg1_mc01484300050a44f) {
      this.service.shutdown();

      boolean local4_2_mc01484300050a44f;
      try {
         local4_2_mc01484300050a44f = this.service.awaitTermination(arg0_mc01484300050a44f, arg1_mc01484300050a44f);
      } catch (InterruptedException local5_4_mc01484300050a44f) {
         local4_2_mc01484300050a44f = false;
      }

      if (!local4_2_mc01484300050a44f) {
         this.service.shutdownNow();
      }
   }

   public Executor forName(String arg0_mff986c1197d07866) {
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         return arg1_m0a24173db30c9f6f -> this.service.execute(() -> {
            Thread local2_1_mf3b47039ea2b10a8 = Thread.currentThread();
            String local3_2_mf3b47039ea2b10a8 = local2_1_mf3b47039ea2b10a8.getName();
            local2_1_mf3b47039ea2b10a8.setName(arg0_mff986c1197d07866);

            try (Zone local4_4_mf3b47039ea2b10a8 = TracyClient.beginZone(arg0_mff986c1197d07866, SharedConstants.IS_RUNNING_IN_IDE)) {
               arg1_m0a24173db30c9f6f.run();
            } finally {
               local2_1_mf3b47039ea2b10a8.setName(local3_2_mf3b47039ea2b10a8);
            }
         });
      } else {
         return TracyClient.isAvailable() ? arg1_mbaee1835f9bbea6b -> this.service.execute(() -> {
            try (Zone local2_1_m7ccf9ba830e7bc4a = TracyClient.beginZone(arg0_mff986c1197d07866, SharedConstants.IS_RUNNING_IN_IDE)) {
               arg1_mbaee1835f9bbea6b.run();
            }
         }) : this.service;
      }
   }

   private static Runnable wrapUnnamed(Runnable arg0_m953cf448902583a9) {
      return !TracyClient.isAvailable() ? arg0_m953cf448902583a9 : () -> {
         try (Zone local1_1_mbb340ec61f32bf52 = TracyClient.beginZone("task", SharedConstants.IS_RUNNING_IN_IDE)) {
            arg0_m953cf448902583a9.run();
         }
      };
   }
}
