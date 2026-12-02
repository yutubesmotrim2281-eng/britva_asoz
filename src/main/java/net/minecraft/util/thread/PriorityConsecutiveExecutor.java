package net.minecraft.util.thread;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import net.minecraft.util.profiling.metrics.MetricsRegistry;

public class PriorityConsecutiveExecutor extends AbstractConsecutiveExecutor<StrictQueue.RunnableWithPriority> {
   public StrictQueue.RunnableWithPriority wrapRunnable(Runnable arg0_meb2c977c56f0d05a) {
      return new StrictQueue.RunnableWithPriority(0, arg0_meb2c977c56f0d05a);
   }

   public <Source> CompletableFuture<Source> scheduleWithResult(int arg0_m87d006e07242012a, Consumer<CompletableFuture<Source>> arg1_m87d006e07242012a) {
      CompletableFuture<Source> local3_1_m87d006e07242012a = new CompletableFuture<>();
      this.schedule(new StrictQueue.RunnableWithPriority(arg0_m87d006e07242012a, () -> arg1_m87d006e07242012a.accept(local3_1_m87d006e07242012a)));
      return local3_1_m87d006e07242012a;
   }

   public PriorityConsecutiveExecutor(int arg0_m68d53d315e36e87c, Executor arg1_m68d53d315e36e87c, String arg2_m68d53d315e36e87c) {
      super(new StrictQueue.FixedPriorityQueue(arg0_m68d53d315e36e87c), arg1_m68d53d315e36e87c, arg2_m68d53d315e36e87c);
      MetricsRegistry.INSTANCE.add(this);
   }
}
