package net.minecraft.commands.execution;

import com.google.common.collect.Queues;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public class ExecutionContext<T> implements AutoCloseable {
   private static final int MAX_QUEUE_DEPTH = 10000000;
   private static final Logger LOGGER = LogUtils.getLogger();
   private final int commandLimit;
   private final int forkLimit;
   private final ProfilerFiller profiler;
   @Nullable
   private TraceCallbacks tracer;
   private int commandQuota;
   private boolean queueOverflow;
   private final Deque<CommandQueueEntry<T>> commandQueue = Queues.newArrayDeque();
   private final List<CommandQueueEntry<T>> newTopCommands = new ObjectArrayList<>();
   private int currentFrameDepth;

   public int forkLimit() {
      return this.forkLimit;
   }

   public static <T extends ExecutionCommandSource<T>> void queueInitialFunctionCall(
      ExecutionContext<T> arg0_mdbddfe315091d3a1,
      InstantiatedFunction<T> arg1_mdbddfe315091d3a1,
      T arg2_mdbddfe315091d3a1,
      CommandResultCallback arg3_mdbddfe315091d3a1
   ) {
      arg0_mdbddfe315091d3a1.queueNext(
         new CommandQueueEntry<>(
            createTopFrame(arg0_mdbddfe315091d3a1, arg3_mdbddfe315091d3a1),
            new CallFunction<>(arg1_mdbddfe315091d3a1, arg2_mdbddfe315091d3a1.callback(), false).bind(arg2_mdbddfe315091d3a1)
         )
      );
   }

   private void handleQueueOverflow() {
      this.queueOverflow = true;
      this.newTopCommands.clear();
      this.commandQueue.clear();
   }

   public void incrementCost() {
      this.commandQuota--;
   }

   public ProfilerFiller profiler() {
      return this.profiler;
   }

   public void runCommandQueue() {
      this.pushNewCommands();

      while (true) {
         if (this.commandQuota <= 0) {
            LOGGER.info("Command execution stopped due to limit (executed {} commands)", this.commandLimit);
            break;
         }

         CommandQueueEntry<T> local1_3_m7129e9a8c8bc83e1 = this.commandQueue.pollFirst();
         if (local1_3_m7129e9a8c8bc83e1 == null) {
            return;
         }

         this.currentFrameDepth = local1_3_m7129e9a8c8bc83e1.frame().depth();
         local1_3_m7129e9a8c8bc83e1.execute(this);
         if (this.queueOverflow) {
            LOGGER.error("Command execution stopped due to command queue overflow (max {})", 10000000);
            break;
         }

         this.pushNewCommands();
      }

      this.currentFrameDepth = 0;
   }

   private void pushNewCommands() {
      for (int local1_1_m6ddaadc130301e7d = this.newTopCommands.size() - 1; local1_1_m6ddaadc130301e7d >= 0; local1_1_m6ddaadc130301e7d--) {
         this.commandQueue.addFirst(this.newTopCommands.get(local1_1_m6ddaadc130301e7d));
      }

      this.newTopCommands.clear();
   }

   public Frame.FrameControl frameControlForDepth(int arg0_m9d24c6bbc40e48b2) {
      return () -> this.discardAtDepthOrHigher(arg0_m9d24c6bbc40e48b2);
   }

   public void discardAtDepthOrHigher(int arg0_mf86c766cc6778741) {
      while (!this.commandQueue.isEmpty() && this.commandQueue.peek().frame().depth() >= arg0_mf86c766cc6778741) {
         this.commandQueue.removeFirst();
      }
   }

   public void tracer(@Nullable TraceCallbacks arg0_m3dc08049dee0cf02) {
      this.tracer = arg0_m3dc08049dee0cf02;
   }

   private static <T extends ExecutionCommandSource<T>> Frame createTopFrame(
      ExecutionContext<T> arg0_mb0c14c175652a9a0, CommandResultCallback arg1_mb0c14c175652a9a0
   ) {
      if (arg0_mb0c14c175652a9a0.currentFrameDepth == 0) {
         return new Frame(0, arg1_mb0c14c175652a9a0, arg0_mb0c14c175652a9a0.commandQueue::clear);
      }

      int local2_2_mb0c14c175652a9a0 = arg0_mb0c14c175652a9a0.currentFrameDepth + 1;
      return new Frame(local2_2_mb0c14c175652a9a0, arg1_mb0c14c175652a9a0, arg0_mb0c14c175652a9a0.frameControlForDepth(local2_2_mb0c14c175652a9a0));
   }

   public ExecutionContext(int arg0_m38619535eddf4740, int arg1_m38619535eddf4740, ProfilerFiller arg2_m38619535eddf4740) {
      this.commandLimit = arg0_m38619535eddf4740;
      this.forkLimit = arg1_m38619535eddf4740;
      this.profiler = arg2_m38619535eddf4740;
      this.commandQuota = arg0_m38619535eddf4740;
   }

   @Nullable
   public TraceCallbacks tracer() {
      return this.tracer;
   }

   @Override
   public void close() {
      if (this.tracer != null) {
         this.tracer.close();
      }
   }

   public static <T extends ExecutionCommandSource<T>> void queueInitialCommandExecution(
      ExecutionContext<T> arg0_m4bb5f0906d448c79,
      String arg1_m4bb5f0906d448c79,
      ContextChain<T> arg2_m4bb5f0906d448c79,
      T arg3_m4bb5f0906d448c79,
      CommandResultCallback arg4_m4bb5f0906d448c79
   ) {
      arg0_m4bb5f0906d448c79.queueNext(
         new CommandQueueEntry<>(
            createTopFrame(arg0_m4bb5f0906d448c79, arg4_m4bb5f0906d448c79),
            new BuildContexts.TopLevel<>(arg1_m4bb5f0906d448c79, arg2_m4bb5f0906d448c79, arg3_m4bb5f0906d448c79)
         )
      );
   }

   public void queueNext(CommandQueueEntry<T> arg0_ma7d752c575074df4) {
      if (this.newTopCommands.size() + this.commandQueue.size() > 10000000) {
         this.handleQueueOverflow();
      }

      if (!this.queueOverflow) {
         this.newTopCommands.add(arg0_ma7d752c575074df4);
      }
   }
}
