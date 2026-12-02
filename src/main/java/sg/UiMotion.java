package sg;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class UiMotion {
   public static final sg.UiMotion.Curve FAST_CURVE = new sg.UiMotion.Curve(sg.UiMotion.FAST_RESPONSE, 1.0F);
   public static final sg.UiMotion.Curve BOUNCY_CURVE = new sg.UiMotion.Curve(sg.UiMotion.BOUNCY_RESPONSE, sg.UiMotion.BOUNCY_DAMPING);
   public static final sg.UiMotion.Curve STANDARD_CURVE = new sg.UiMotion.Curve(sg.UiMotion.STANDARD_RESPONSE, 1.0F);
   public static final sg.UiMotion.Curve RESPONSIVE_CURVE = new sg.UiMotion.Curve(sg.UiMotion.RESPONSIVE_RESPONSE, 1.0F);
   public static final sg.UiMotion.Curve ELASTIC_CURVE = new sg.UiMotion.Curve(sg.UiMotion.ELASTIC_RESPONSE, sg.UiMotion.ELASTIC_DAMPING);
   public static final sg.UiMotion.Curve SLOW_CURVE = new sg.UiMotion.Curve(sg.UiMotion.SLOW_RESPONSE, 1.0F);
   private static final float иЧ = 0.004166667F;
   private static final float ип = 6.4F;
   private static final float EASING_NORMALIZATION = 1.0F - sg.UiMotion.NORMALIZATION_EXPONENTIAL_FACTOR * (float)Math.exp(sg.UiMotion.NORMALIZATION_EXPONENT);
   private static final float EASING_RESPONSE_FACTOR = 6.4F;
   private static final float REVEAL_BLUR_SCALE = 9.0F;
   private static final float FAST_RESPONSE = 0.18F;
   private static final float BOUNCY_RESPONSE = 0.3F;
   private static final float BOUNCY_DAMPING = 0.88F;
   private static final float STANDARD_RESPONSE = 0.4F;
   private static final float RESPONSIVE_RESPONSE = 0.26F;
   private static final float ELASTIC_RESPONSE = 0.38F;
   private static final float ELASTIC_DAMPING = 0.7F;
   private static final float SLOW_RESPONSE = 0.6F;
   private static final float NORMALIZATION_EXPONENTIAL_FACTOR = 7.4F;
   private static final double NORMALIZATION_EXPONENT = -6.4F;

   public static float criticallyDampedEase(float progress) {
      if (progress <= 0.0F) {
         return 0.0F;
      }

      if (progress >= 1.0F) {
         return 1.0F;
      }

      float scaledProgress = EASING_RESPONSE_FACTOR * progress;
      return (1.0F - (1.0F + scaledProgress) * (float)Math.exp(-scaledProgress)) / EASING_NORMALIZATION;
   }

   public static float revealBlur(float progress) {
      float remainingProgress = 1.0F - Math.max(0.0F, Math.min(1.0F, progress));
      return remainingProgress * remainingProgress * REVEAL_BLUR_SCALE * sg.UiRenderer.resolutionScale();
   }

   private UiMotion() {
   }

   public static boolean isLeftMouseDown() {
      Minecraft minecraft = Minecraft.getInstance();
      return GLFW.glfwGetMouseButton(minecraft.getWindow().getWindow(), 0) == 1;
   }

   public record Curve(float response, float damping) {
      float stiffness() {
         float angularFrequency = (float) (Math.PI * 2) / this.response;
         return angularFrequency * angularFrequency;
      }

      float friction() {
         return (float) (Math.PI * 4) * this.damping / this.response;
      }
   }

   public static final class Spring {
      private final float stiffness;
      private final float friction;
      private float position;
      private float velocity;
      private float target;
      private long updatedAtNanos;
      private boolean initialized;
      private static final float MAX_ELAPSED_SECONDS = 0.1F;
      private static final float NANOS_PER_SECOND = 1.0E9F;
      private static final float MAX_INTEGRATION_STEP_SECONDS = 0.004166667F;
      private static final float POSITION_EPSILON = 5.0E-4F;
      private static final float VELOCITY_EPSILON = 0.001F;

      private boolean isSettled() {
         return Math.abs(this.position - this.target) < POSITION_EPSILON && Math.abs(this.velocity) < VELOCITY_EPSILON;
      }

      public boolean isAnimating() {
         return !this.isSettled();
      }

      public float value() {
         return this.position;
      }

      public float resetAndGet(float value) {
         this.reset(value);
         return this.position;
      }

      public Spring(sg.UiMotion.Curve curve, float initialValue) {
         this(curve);
         this.reset(initialValue);
      }

      public void setPosition(float value) {
         if (!this.initialized) {
            this.reset(value);
         }

         this.position = value;
         this.updatedAtNanos = Util.getNanos();
      }

      public Spring(sg.UiMotion.Curve curve) {
         this.stiffness = curve.stiffness();
         this.friction = curve.friction();
      }

      public void reset(float value) {
         this.position = value;
         this.target = value;
         this.velocity = 0.0F;
         this.initialized = true;
         this.updatedAtNanos = Util.getNanos();
      }

      public float clampedValue() {
         return Math.max(0.0F, Math.min(1.0F, this.position));
      }

      public float update(float target) {
         long nowNanos = Util.getNanos();
         if (!this.initialized) {
            this.reset(target);
            this.updatedAtNanos = nowNanos;
            return this.position;
         }

         this.target = target;
         float remainingSeconds = Math.min(MAX_ELAPSED_SECONDS, Math.max(0.0F, (float)(nowNanos - this.updatedAtNanos) / NANOS_PER_SECOND));
         this.updatedAtNanos = nowNanos;
         if (this.isSettled()) {
            this.position = this.target;
            this.velocity = 0.0F;
            return this.position;
         }

         while (remainingSeconds > 0.0F) {
            float stepSeconds = Math.min(MAX_INTEGRATION_STEP_SECONDS, remainingSeconds);
            float acceleration = -this.stiffness * (this.position - this.target) - this.friction * this.velocity;
            this.velocity += acceleration * stepSeconds;
            this.position = this.position + this.velocity * stepSeconds;
            remainingSeconds -= stepSeconds;
         }

         return this.position;
      }
   }
}
