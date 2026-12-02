package net.minecraft.util.thread;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

public interface TaskScheduler<R extends Runnable> extends AutoCloseable {
   @Override
   default void close() {
   }

   default <Source> CompletableFuture<Source> scheduleWithResult(Consumer<CompletableFuture<Source>> var1) {
      CompletableFuture var2 = new CompletableFuture();
      this.schedule(this.wrapRunnable(() -> var1.accept(var2)));
      return var2;
   }

   String name();

   R wrapRunnable(Runnable var1);

   static TaskScheduler<Runnable> wrapExecutor(final String var0, final Executor var1) {
      return new TaskScheduler<Runnable>() {
         @Override
         public String name() {
            return var0;
         }

         @Override
         public Runnable wrapRunnable(Runnable var1x) {
            return var1x;
         }

         @Override
         public void schedule(Runnable var1x) {
            var1.execute(var1x);
         }

         @Override
         public String toString() {
            return var0;
         }
      };
   }

   void schedule(R var1);
}
