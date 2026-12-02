package sg;

public final class SpringFloatAnimation {
   public static final sg.SpringFloatAnimation.Curve CRITICAL_180MS = new sg.SpringFloatAnimation.Curve(sg.SpringFloatAnimation.CRITICAL_180MS_RESPONSE, 1.0F);
   public static final sg.SpringFloatAnimation.Curve UNDERDAMPED_300MS = new sg.SpringFloatAnimation.Curve(sg.SpringFloatAnimation.UNDERDAMPED_300MS_RESPONSE, sg.SpringFloatAnimation.UNDERDAMPED_300MS_DAMPING);
   public static final sg.SpringFloatAnimation.Curve CRITICAL_400MS = new sg.SpringFloatAnimation.Curve(sg.SpringFloatAnimation.CRITICAL_400MS_RESPONSE, 1.0F);
   public static final sg.SpringFloatAnimation.Curve CRITICAL_260MS = new sg.SpringFloatAnimation.Curve(sg.SpringFloatAnimation.CRITICAL_260MS_RESPONSE, 1.0F);
   public static final sg.SpringFloatAnimation.Curve UNDERDAMPED_380MS = new sg.SpringFloatAnimation.Curve(sg.SpringFloatAnimation.UNDERDAMPED_380MS_RESPONSE, sg.SpringFloatAnimation.UNDERDAMPED_380MS_DAMPING);
   public static final sg.SpringFloatAnimation.Curve CRITICAL_600MS = new sg.SpringFloatAnimation.Curve(sg.SpringFloatAnimation.CRITICAL_600MS_RESPONSE, 1.0F);
   private static final float INTEGRATION_STEP_SECONDS = 0.004166667F;
   private final float stiffness;
   private final float friction;
   private float value;
   private float velocity;
   private float target;
   private long lastUpdateNanos;
   private boolean initialized;
   private static final float CRITICAL_REVEAL_RATE = 6.4F;
   private static final float REVEAL_NORMALIZATION = 1.0F - sg.SpringFloatAnimation.REVEAL_NORMALIZATION_LINEAR_FACTOR * (float)Math.exp(sg.SpringFloatAnimation.REVEAL_NORMALIZATION_EXPONENT);
   private static final float MAX_ELAPSED_SECONDS = 0.1F;
   private static final float NANOS_PER_SECOND = 1.0E9F;
   private static final float MAX_STEP_SECONDS = 0.004166667F;
   private static final float SETTLED_POSITION_EPSILON = 5.0E-4F;
   private static final float SETTLED_VELOCITY_EPSILON = 0.001F;
   private static final float REVEAL_TIME_SCALE = 6.4F;
   private static final float CRITICAL_180MS_RESPONSE = 0.18F;
   private static final float UNDERDAMPED_300MS_RESPONSE = 0.3F;
   private static final float UNDERDAMPED_300MS_DAMPING = 0.88F;
   private static final float CRITICAL_400MS_RESPONSE = 0.4F;
   private static final float CRITICAL_260MS_RESPONSE = 0.26F;
   private static final float UNDERDAMPED_380MS_RESPONSE = 0.38F;
   private static final float UNDERDAMPED_380MS_DAMPING = 0.7F;
   private static final float CRITICAL_600MS_RESPONSE = 0.6F;
   private static final float REVEAL_NORMALIZATION_LINEAR_FACTOR = 7.4F;
   private static final double REVEAL_NORMALIZATION_EXPONENT = -6.4F;

   public SpringFloatAnimation(sg.SpringFloatAnimation.Curve curve) {
      this.stiffness = curve.stiffness();
      this.friction = curve.friction();
   }

   public static float criticalReveal(float progress) {
      if (progress <= 0.0F) {
         return 0.0F;
      }

      if (progress >= 1.0F) {
         return 1.0F;
      }

      float scaledProgress = REVEAL_TIME_SCALE * progress;
      return (1.0F - (1.0F + scaledProgress) * (float)Math.exp(-scaledProgress)) / REVEAL_NORMALIZATION;
   }

   public float update(float target) {
      long nowNanos = sg.UiAnimationClock.nanoTime();
      if (!this.initialized) {
         this.snapTo(target);
         return this.value;
      }

      this.target = target;
      float remainingSeconds = Math.min(MAX_ELAPSED_SECONDS, Math.max(0.0F, (float)(nowNanos - this.lastUpdateNanos) / NANOS_PER_SECOND));
      this.lastUpdateNanos = nowNanos;
      if (this.isSettled()) {
         this.value = this.target;
         this.velocity = 0.0F;
         return this.value;
      }

      while (remainingSeconds > 0.0F) {
         float stepSeconds = Math.min(MAX_STEP_SECONDS, remainingSeconds);
         float acceleration = -this.stiffness * (this.value - this.target) - this.friction * this.velocity;
         this.velocity += acceleration * stepSeconds;
         this.value = this.value + this.velocity * stepSeconds;
         remainingSeconds -= stepSeconds;
      }

      return this.value;
   }

   public float clampedValue() {
      return Math.max(0.0F, Math.min(1.0F, this.value));
   }

   public static float staggeredReveal(long elapsedTime, int itemIndex, long revealDuration, long staggerDelay) {
      long itemElapsedTime = elapsedTime - itemIndex * staggerDelay;
      return itemElapsedTime <= 0L ? 0.0F : criticalReveal((float)itemElapsedTime / (float)revealDuration);
   }

   public SpringFloatAnimation(sg.SpringFloatAnimation.Curve curve, float initialValue) {
      this(curve);
      this.snapTo(initialValue);
   }

   public boolean isAnimating() {
      return !this.isSettled();
   }

   public void snapTo(float value) {
      this.value = value;
      this.target = value;
      this.velocity = 0.0F;
      this.initialized = true;
      this.lastUpdateNanos = sg.UiAnimationClock.nanoTime();
   }

   public void setValue(float value) {
      if (!this.initialized) {
         this.snapTo(value);
      }

      this.value = value;
      this.lastUpdateNanos = sg.UiAnimationClock.nanoTime();
   }

   public float value() {
      return this.value;
   }

   private boolean isSettled() {
      return Math.abs(this.value - this.target) < SETTLED_POSITION_EPSILON && Math.abs(this.velocity) < SETTLED_VELOCITY_EPSILON;
   }

   public float target() {
      return this.target;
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
}
