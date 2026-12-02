package net.minecraft.commands.execution;

public record CommandQueueEntry<T>(Frame frame, EntryAction<T> action) {
   public void execute(ExecutionContext<T> var1) {
      this.action.execute(var1, this.frame);
   }
}
