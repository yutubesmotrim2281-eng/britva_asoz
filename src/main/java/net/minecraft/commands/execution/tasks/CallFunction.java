package net.minecraft.commands.execution.tasks;

import java.util.List;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.CommandQueueEntry;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.TraceCallbacks;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.commands.functions.InstantiatedFunction;

public class CallFunction<T extends ExecutionCommandSource<T>> implements UnboundEntryAction<T> {
   private final InstantiatedFunction<T> function;
   private final CommandResultCallback resultCallback;
   private final boolean returnParentFrame;

   public CallFunction(InstantiatedFunction<T> arg0_m6b44831ffa3f8277, CommandResultCallback arg1_m6b44831ffa3f8277, boolean arg2_m6b44831ffa3f8277) {
      this.function = arg0_m6b44831ffa3f8277;
      this.resultCallback = arg1_m6b44831ffa3f8277;
      this.returnParentFrame = arg2_m6b44831ffa3f8277;
   }

   public void execute(T arg0_me6d6e90f0fc76a45, ExecutionContext<T> arg1_me6d6e90f0fc76a45, Frame arg2_me6d6e90f0fc76a45) {
      arg1_me6d6e90f0fc76a45.incrementCost();
      List<UnboundEntryAction<T>> local4_1_me6d6e90f0fc76a45 = this.function.entries();
      TraceCallbacks local5_2_me6d6e90f0fc76a45 = arg1_me6d6e90f0fc76a45.tracer();
      if (local5_2_me6d6e90f0fc76a45 != null) {
         local5_2_me6d6e90f0fc76a45.onCall(arg2_me6d6e90f0fc76a45.depth(), this.function.id(), this.function.entries().size());
      }

      int local6_4_me6d6e90f0fc76a45 = arg2_me6d6e90f0fc76a45.depth() + 1;
      Frame.FrameControl local7_7_me6d6e90f0fc76a45 = this.returnParentFrame
         ? arg2_me6d6e90f0fc76a45.frameControl()
         : arg1_me6d6e90f0fc76a45.frameControlForDepth(local6_4_me6d6e90f0fc76a45);
      Frame local8_8_me6d6e90f0fc76a45 = new Frame(local6_4_me6d6e90f0fc76a45, this.resultCallback, local7_7_me6d6e90f0fc76a45);
      ContinuationTask.schedule(
         arg1_me6d6e90f0fc76a45,
         local8_8_me6d6e90f0fc76a45,
         local4_1_me6d6e90f0fc76a45,
         (arg1_m04eb150273ae977d, arg2_m04eb150273ae977d) -> new CommandQueueEntry<>(
            arg1_m04eb150273ae977d, arg2_m04eb150273ae977d.bind(arg0_me6d6e90f0fc76a45)
         )
      );
   }
}
