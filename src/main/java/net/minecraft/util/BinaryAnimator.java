package net.minecraft.util;

public class BinaryAnimator {
   private final int animationLength;
   private final BinaryAnimator.EasingFunction easingFunction;
   private int ticks;
   private int ticksOld;

   public BinaryAnimator(int arg0_m84e06e4999969e95) {
      this(arg0_m84e06e4999969e95, arg0_m8f0a99eb7c9ef889 -> arg0_m8f0a99eb7c9ef889);
   }

   public BinaryAnimator(int arg0_me7c976d5c4559b22, BinaryAnimator.EasingFunction arg1_me7c976d5c4559b22) {
      this.animationLength = arg0_me7c976d5c4559b22;
      this.easingFunction = arg1_me7c976d5c4559b22;
   }

   public void tick(boolean arg0_m8c012d6084280a9e) {
      this.ticksOld = this.ticks;
      if (arg0_m8c012d6084280a9e) {
         if (this.ticks < this.animationLength) {
            this.ticks++;
         }
      } else if (this.ticks > 0) {
         this.ticks--;
      }
   }

   public float getFactor(float arg0_m63dd043df5da5f22) {
      float local2_1_m63dd043df5da5f22 = Mth.lerp(arg0_m63dd043df5da5f22, this.ticksOld, this.ticks) / this.animationLength;
      return this.easingFunction.apply(local2_1_m63dd043df5da5f22);
   }

   public interface EasingFunction {
      float apply(float var1);
   }
}
