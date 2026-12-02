package net.minecraft.commands.execution;

import javax.annotation.Nullable;
import net.minecraft.commands.ExecutionCommandSource;

public interface ExecutionControl<T> {
   void tracer(@Nullable TraceCallbacks var1);

   @Nullable
   TraceCallbacks tracer();

   static <T extends ExecutionCommandSource<T>> ExecutionControl<T> create(final ExecutionContext<T> var0, final Frame var1) {
      return new ExecutionControl<T>() {
         @Override
         public void tracer(@Nullable TraceCallbacks var1x) {
            var0.tracer(var1x);
         }

         @Override
         public Frame currentFrame() {
            return var1;
         }

         @Nullable
         @Override
         public TraceCallbacks tracer() {
            return var0.tracer();
         }

         @Override
         public void queueNext(EntryAction<T> var1x) {
            var0.queueNext(new CommandQueueEntry<>(var1, var1x));
         }
      };
   }

   Frame currentFrame();

   void queueNext(EntryAction<T> var1);
}
