package net.minecraft.commands.execution.tasks;

import java.util.List;
import net.minecraft.commands.execution.CommandQueueEntry;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.Frame;

public class ContinuationTask<T, P> implements EntryAction<T> {
   private final ContinuationTask.TaskProvider<T, P> taskFactory;
   private final List<P> arguments;
   private final CommandQueueEntry<T> selfEntry;
   private int index;

   public static <T, P> void schedule(
      ExecutionContext<T> arg0_mc32eb80624842341,
      Frame arg1_mc32eb80624842341,
      List<P> arg2_mc32eb80624842341,
      ContinuationTask.TaskProvider<T, P> arg3_mc32eb80624842341
   ) {
      int local4_1_mc32eb80624842341 = arg2_mc32eb80624842341.size();
      switch (local4_1_mc32eb80624842341) {
         case 0:
            break;
         case 1:
            arg0_mc32eb80624842341.queueNext(arg3_mc32eb80624842341.create(arg1_mc32eb80624842341, arg2_mc32eb80624842341.get(0)));
            break;
         case 2:
            arg0_mc32eb80624842341.queueNext(arg3_mc32eb80624842341.create(arg1_mc32eb80624842341, arg2_mc32eb80624842341.get(0)));
            arg0_mc32eb80624842341.queueNext(arg3_mc32eb80624842341.create(arg1_mc32eb80624842341, arg2_mc32eb80624842341.get(1)));
            break;
         default:
            arg0_mc32eb80624842341.queueNext((new ContinuationTask<>(arg3_mc32eb80624842341, arg2_mc32eb80624842341, arg1_mc32eb80624842341)).selfEntry);
      }
   }

   private ContinuationTask(ContinuationTask.TaskProvider<T, P> arg0_m07746a453a99f943, List<P> arg1_m07746a453a99f943, Frame arg2_m07746a453a99f943) {
      this.taskFactory = arg0_m07746a453a99f943;
      this.arguments = arg1_m07746a453a99f943;
      this.selfEntry = new CommandQueueEntry<>(arg2_m07746a453a99f943, this);
   }

   @Override
   public void execute(ExecutionContext<T> arg0_md3051191383c0962, Frame arg1_md3051191383c0962) {
      P local3_1_md3051191383c0962 = this.arguments.get(this.index);
      arg0_md3051191383c0962.queueNext(this.taskFactory.create(arg1_md3051191383c0962, local3_1_md3051191383c0962));
      if (++this.index < this.arguments.size()) {
         arg0_md3051191383c0962.queueNext(this.selfEntry);
      }
   }

   @FunctionalInterface
   public interface TaskProvider<T, P> {
      CommandQueueEntry<T> create(Frame var1, P var2);
   }
}
