package net.minecraft.commands.execution.tasks;

import java.util.function.Consumer;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.Frame;

public class IsolatedCall<T extends ExecutionCommandSource<T>> implements EntryAction<T> {
   private final Consumer<ExecutionControl<T>> taskProducer;
   private final CommandResultCallback output;

   public IsolatedCall(Consumer<ExecutionControl<T>> arg0_m61f61788290ba766, CommandResultCallback arg1_m61f61788290ba766) {
      this.taskProducer = arg0_m61f61788290ba766;
      this.output = arg1_m61f61788290ba766;
   }

   @Override
   public void execute(ExecutionContext<T> arg0_m77030271dffdd0ee, Frame arg1_m77030271dffdd0ee) {
      int local3_1_m77030271dffdd0ee = arg1_m77030271dffdd0ee.depth() + 1;
      Frame local4_2_m77030271dffdd0ee = new Frame(
         local3_1_m77030271dffdd0ee, this.output, arg0_m77030271dffdd0ee.frameControlForDepth(local3_1_m77030271dffdd0ee)
      );
      this.taskProducer.accept(ExecutionControl.create(arg0_m77030271dffdd0ee, local4_2_m77030271dffdd0ee));
   }
}
