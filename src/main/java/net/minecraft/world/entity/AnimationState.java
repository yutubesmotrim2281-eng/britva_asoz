package net.minecraft.world.entity;

import java.util.function.Consumer;

public class AnimationState {
   private static final int STOPPED = Integer.MIN_VALUE;
   private int startTick = Integer.MIN_VALUE;

   public boolean isStarted() {
      return this.startTick != Integer.MIN_VALUE;
   }

   public void animateWhen(boolean arg0_m1f7568833ee51ffe, int arg1_m1f7568833ee51ffe) {
      if (arg0_m1f7568833ee51ffe) {
         this.startIfStopped(arg1_m1f7568833ee51ffe);
      } else {
         this.stop();
      }
   }

   public void ifStarted(Consumer<AnimationState> arg0_m94fd1400fc702a56) {
      if (this.isStarted()) {
         arg0_m94fd1400fc702a56.accept(this);
      }
   }

   public void start(int arg0_m1b75916d3aec981d) {
      this.startTick = arg0_m1b75916d3aec981d;
   }

   public void stop() {
      this.startTick = Integer.MIN_VALUE;
   }

   public void fastForward(int arg0_m556f2009a258278a, float arg1_m556f2009a258278a) {
      if (this.isStarted()) {
         this.startTick -= (int)(arg0_m556f2009a258278a * arg1_m556f2009a258278a);
      }
   }

   public void copyFrom(AnimationState arg0_m3b377bc5d82997b3) {
      this.startTick = arg0_m3b377bc5d82997b3.startTick;
   }

   public long getTimeInMillis(float arg0_m34b702037eb3e2e9) {
      float local2_1_m34b702037eb3e2e9 = arg0_m34b702037eb3e2e9 - this.startTick;
      return (long)(local2_1_m34b702037eb3e2e9 * 50.0F);
   }

   public void startIfStopped(int arg0_m1235fc75813c560f) {
      if (!this.isStarted()) {
         this.start(arg0_m1235fc75813c560f);
      }
   }
}
