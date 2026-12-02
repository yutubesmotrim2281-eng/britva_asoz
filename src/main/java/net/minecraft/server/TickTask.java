package net.minecraft.server;

public class TickTask implements Runnable {
   private final int tick;
   private final Runnable runnable;

   @Override
   public void run() {
      this.runnable.run();
   }

   public int getTick() {
      return this.tick;
   }

   public TickTask(int arg0_m85160731baea536f, Runnable arg1_m85160731baea536f) {
      this.tick = arg0_m85160731baea536f;
      this.runnable = arg1_m85160731baea536f;
   }
}
