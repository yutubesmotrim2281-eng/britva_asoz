package net.minecraft.commands.execution.tasks;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.context.ContextChain.Stage;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CommandQueueEntry;
import net.minecraft.commands.execution.CustomCommandExecutor;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.TraceCallbacks;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.network.chat.Component;

public class BuildContexts<T extends ExecutionCommandSource<T>> {
   @VisibleForTesting
   public static final DynamicCommandExceptionType ERROR_FORK_LIMIT_REACHED = new DynamicCommandExceptionType(
      arg0_m0464c70f1b6cd592 -> Component.translatableEscape("command.forkLimit", arg0_m0464c70f1b6cd592)
   );
   private final String commandInput;
   private final ContextChain<T> command;

   protected void execute(
      T arg0_m51b6006abb33dd8a,
      List<T> arg1_m51b6006abb33dd8a,
      ExecutionContext<T> arg2_m51b6006abb33dd8a,
      Frame arg3_m51b6006abb33dd8a,
      ChainModifiers arg4_m51b6006abb33dd8a
   ) {
      ContextChain<T> local6_1_m51b6006abb33dd8a = this.command;
      ChainModifiers local7_2_m51b6006abb33dd8a = arg4_m51b6006abb33dd8a;
      List<T> local8_3_m51b6006abb33dd8a = arg1_m51b6006abb33dd8a;
      if (local6_1_m51b6006abb33dd8a.getStage() != Stage.EXECUTE) {
         arg2_m51b6006abb33dd8a.profiler().push(() -> "prepare " + this.commandInput);

         try {
            int local9_5_m51b6006abb33dd8a = arg2_m51b6006abb33dd8a.forkLimit();

            while (local6_1_m51b6006abb33dd8a.getStage() != Stage.EXECUTE) {
               CommandContext<T> local10_6_m51b6006abb33dd8a = local6_1_m51b6006abb33dd8a.getTopContext();
               if (local10_6_m51b6006abb33dd8a.isForked()) {
                  local7_2_m51b6006abb33dd8a = local7_2_m51b6006abb33dd8a.setForked();
               }

               RedirectModifier<T> local11_8_m51b6006abb33dd8a = local10_6_m51b6006abb33dd8a.getRedirectModifier();
               if (local11_8_m51b6006abb33dd8a instanceof CustomModifierExecutor local12_9_m51b6006abb33dd8a) {
                  local12_9_m51b6006abb33dd8a.apply(
                     arg0_m51b6006abb33dd8a,
                     local8_3_m51b6006abb33dd8a,
                     local6_1_m51b6006abb33dd8a,
                     local7_2_m51b6006abb33dd8a,
                     ExecutionControl.create(arg2_m51b6006abb33dd8a, arg3_m51b6006abb33dd8a)
                  );
                  return;
               }

               if (local11_8_m51b6006abb33dd8a != null) {
                  arg2_m51b6006abb33dd8a.incrementCost();
                  boolean local12_12_m51b6006abb33dd8a = local7_2_m51b6006abb33dd8a.isForked();
                  List<T> local13_13_m51b6006abb33dd8a = new ObjectArrayList<>();

                  for (T local15_15_m51b6006abb33dd8a : local8_3_m51b6006abb33dd8a) {
                     try {
                        Collection<T> local16_16_m51b6006abb33dd8a = ContextChain.runModifier(
                           local10_6_m51b6006abb33dd8a,
                           local15_15_m51b6006abb33dd8a,
                           (arg0_ma79ad2dea7a7aabb, arg1_ma79ad2dea7a7aabb, arg2_ma79ad2dea7a7aabb) -> {},
                           local12_12_m51b6006abb33dd8a
                        );
                        if (local13_13_m51b6006abb33dd8a.size() + local16_16_m51b6006abb33dd8a.size() >= local9_5_m51b6006abb33dd8a) {
                           arg0_m51b6006abb33dd8a.handleError(
                              ERROR_FORK_LIMIT_REACHED.create(local9_5_m51b6006abb33dd8a), local12_12_m51b6006abb33dd8a, arg2_m51b6006abb33dd8a.tracer()
                           );
                           return;
                        }

                        local13_13_m51b6006abb33dd8a.addAll(local16_16_m51b6006abb33dd8a);
                     } catch (CommandSyntaxException local16_21_m51b6006abb33dd8a) {
                        local15_15_m51b6006abb33dd8a.handleError(local16_21_m51b6006abb33dd8a, local12_12_m51b6006abb33dd8a, arg2_m51b6006abb33dd8a.tracer());
                        if (!local12_12_m51b6006abb33dd8a) {
                           return;
                        }
                     }
                  }

                  local8_3_m51b6006abb33dd8a = local13_13_m51b6006abb33dd8a;
               }

               local6_1_m51b6006abb33dd8a = local6_1_m51b6006abb33dd8a.nextStage();
            }
         } finally {
            arg2_m51b6006abb33dd8a.profiler().pop();
         }
      }

      if (local8_3_m51b6006abb33dd8a.isEmpty()) {
         if (local7_2_m51b6006abb33dd8a.isReturn()) {
            arg2_m51b6006abb33dd8a.queueNext(new CommandQueueEntry<T>(arg3_m51b6006abb33dd8a, FallthroughTask.<T>instance()));
         }
      } else {
         CommandContext<T> local9_31_m51b6006abb33dd8a = local6_1_m51b6006abb33dd8a.getTopContext();
         if (local9_31_m51b6006abb33dd8a.getCommand() instanceof CustomCommandExecutor local10_32_m51b6006abb33dd8a) {
            ExecutionControl<T> local11_33_m51b6006abb33dd8a = ExecutionControl.create(arg2_m51b6006abb33dd8a, arg3_m51b6006abb33dd8a);

            for (T local13_35_m51b6006abb33dd8a : local8_3_m51b6006abb33dd8a) {
               local10_32_m51b6006abb33dd8a.run(
                  local13_35_m51b6006abb33dd8a, local6_1_m51b6006abb33dd8a, local7_2_m51b6006abb33dd8a, local11_33_m51b6006abb33dd8a
               );
            }
         } else {
            if (local7_2_m51b6006abb33dd8a.isReturn()) {
               T local11_39_m51b6006abb33dd8a = local8_3_m51b6006abb33dd8a.get(0);
               local11_39_m51b6006abb33dd8a = local11_39_m51b6006abb33dd8a.withCallback(
                  CommandResultCallback.chain(local11_39_m51b6006abb33dd8a.callback(), arg3_m51b6006abb33dd8a.returnValueConsumer())
               );
               local8_3_m51b6006abb33dd8a = List.of(local11_39_m51b6006abb33dd8a);
            }

            ExecuteCommand<T> local11_41_m51b6006abb33dd8a = new ExecuteCommand<>(this.commandInput, local7_2_m51b6006abb33dd8a, local9_31_m51b6006abb33dd8a);
            ContinuationTask.schedule(
               arg2_m51b6006abb33dd8a,
               arg3_m51b6006abb33dd8a,
               local8_3_m51b6006abb33dd8a,
               (arg1_mcabd5cb51c4093fa, arg2_mcabd5cb51c4093fa) -> new CommandQueueEntry<>(
                  arg1_mcabd5cb51c4093fa, local11_41_m51b6006abb33dd8a.bind(arg2_mcabd5cb51c4093fa)
               )
            );
         }
      }
   }

   public BuildContexts(String arg0_mf2afb3ee231bcb5d, ContextChain<T> arg1_mf2afb3ee231bcb5d) {
      this.commandInput = arg0_mf2afb3ee231bcb5d;
      this.command = arg1_mf2afb3ee231bcb5d;
   }

   protected void traceCommandStart(ExecutionContext<T> arg0_me38dad06a6725913, Frame arg1_me38dad06a6725913) {
      TraceCallbacks local3_1_me38dad06a6725913 = arg0_me38dad06a6725913.tracer();
      if (local3_1_me38dad06a6725913 != null) {
         local3_1_me38dad06a6725913.onCommand(arg1_me38dad06a6725913.depth(), this.commandInput);
      }
   }

   @Override
   public String toString() {
      return this.commandInput;
   }

   public static class Continuation<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements EntryAction<T> {
      private final ChainModifiers modifiers;
      private final T originalSource;
      private final List<T> sources;

      public Continuation(String var1, ContextChain<T> var2, ChainModifiers var3, T var4, List<T> var5) {
         super(var1, var2);
         this.originalSource = (T)var4;
         this.sources = var5;
         this.modifiers = var3;
      }

      @Override
      public void execute(ExecutionContext<T> var1, Frame var2) {
         this.execute(this.originalSource, this.sources, var1, var2, this.modifiers);
      }
   }

   public static class TopLevel<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements EntryAction<T> {
      private final T source;

      public TopLevel(String var1, ContextChain<T> var2, T var3) {
         super(var1, var2);
         this.source = (T)var3;
      }

      @Override
      public void execute(ExecutionContext<T> var1, Frame var2) {
         this.traceCommandStart(var1, var2);
         this.execute(this.source, List.of(this.source), var1, var2, ChainModifiers.DEFAULT);
      }
   }

   public static class Unbound<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements UnboundEntryAction<T> {
      public void execute(T var1, ExecutionContext<T> var2, Frame var3) {
         this.traceCommandStart(var2, var3);
         this.execute((T)var1, List.of((T)var1), var2, var3, ChainModifiers.DEFAULT);
      }

      public Unbound(String var1, ContextChain<T> var2) {
         super(var1, var2);
      }
   }
}
