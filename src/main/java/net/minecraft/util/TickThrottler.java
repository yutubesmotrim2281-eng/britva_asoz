package net.minecraft.util;

public class TickThrottler {
   private final int incrementStep;
   private final int threshold;
   private int count;

   public TickThrottler(int arg0_m743f214e34e0d6b0, int arg1_m743f214e34e0d6b0) {
      this.incrementStep = arg0_m743f214e34e0d6b0;
      this.threshold = arg1_m743f214e34e0d6b0;
   }

   public boolean isUnderThreshold() {
      return this.count < this.threshold;
   }

   public void tick() {
      if (this.count > 0) {
         this.count--;
      }
   }

   public void increment() {
      this.count = this.count + this.incrementStep;
   }
}
