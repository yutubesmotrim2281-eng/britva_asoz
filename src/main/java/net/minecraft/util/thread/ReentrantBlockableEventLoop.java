package net.minecraft.util.thread;

public abstract class ReentrantBlockableEventLoop<R extends Runnable> extends BlockableEventLoop<R> {
   private int reentrantCount;

   protected boolean runningTask() {
      return this.reentrantCount != 0;
   }

   @Override
   public boolean scheduleExecutables() {
      return this.runningTask() || super.scheduleExecutables();
   }

   public ReentrantBlockableEventLoop(String var1) {
      super(var1);
   }

   @Override
   public void doRunTask(R var1) {
      this.reentrantCount++;

      try {
         super.doRunTask((R)var1);
      } finally {
         this.reentrantCount--;
      }
   }
}
