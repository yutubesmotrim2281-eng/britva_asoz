package net.minecraft.commands.execution.tasks;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.TraceCallbacks;
import net.minecraft.commands.execution.UnboundEntryAction;

public class ExecuteCommand<T extends ExecutionCommandSource<T>> implements UnboundEntryAction<T> {
   private final String commandInput;
   private final ChainModifiers modifiers;
   private final CommandContext<T> executionContext;

   public void execute(T arg0_mb865d5d6039d2b67, ExecutionContext<T> arg1_mb865d5d6039d2b67, Frame arg2_mb865d5d6039d2b67) {
      arg1_mb865d5d6039d2b67.profiler().push(() -> "execute " + this.commandInput);

      try {
         arg1_mb865d5d6039d2b67.incrementCost();
         int local4_2_mb865d5d6039d2b67 = ContextChain.runExecutable(
            this.executionContext, arg0_mb865d5d6039d2b67, ExecutionCommandSource.resultConsumer(), this.modifiers.isForked()
         );
         TraceCallbacks local5_3_mb865d5d6039d2b67 = arg1_mb865d5d6039d2b67.tracer();
         if (local5_3_mb865d5d6039d2b67 != null) {
            local5_3_mb865d5d6039d2b67.onReturn(arg2_mb865d5d6039d2b67.depth(), this.commandInput, local4_2_mb865d5d6039d2b67);
         }
      } catch (CommandSyntaxException local4_6_mb865d5d6039d2b67) {
         arg0_mb865d5d6039d2b67.handleError(local4_6_mb865d5d6039d2b67, this.modifiers.isForked(), arg1_mb865d5d6039d2b67.tracer());
      } finally {
         arg1_mb865d5d6039d2b67.profiler().pop();
      }
   }

   public ExecuteCommand(String arg0_m8c642a434f02f6a2, ChainModifiers arg1_m8c642a434f02f6a2, CommandContext<T> arg2_m8c642a434f02f6a2) {
      this.commandInput = arg0_m8c642a434f02f6a2;
      this.modifiers = arg1_m8c642a434f02f6a2;
      this.executionContext = arg2_m8c642a434f02f6a2;
   }
}
