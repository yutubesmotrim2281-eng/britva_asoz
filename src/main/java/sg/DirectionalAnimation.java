package sg;

import britva.client.util.time.Stopwatch;
import lombok.Generated;

public class DirectionalAnimation {
   private final Stopwatch stopwatch = new Stopwatch();
   private int durationMillis;
   private double amplitude = 1.0;
   private boolean forward;
   private sg.EasingCurve easing;

   public float inverseValue() {
      return 1.0F - this.value();
   }

   public boolean isForwardFinished() {
      return this.stopwatch.hasElapsed(this.durationMillis) && this.forward;
   }

   public sg.DirectionalAnimation setDurationMillis(int durationMillis) {
      this.durationMillis = durationMillis;
      return this;
   }

   @Generated
   public Stopwatch getStopwatch() {
      return this.stopwatch;
   }

   public float linearValue() {
      if (this.forward) {
         return this.stopwatch.hasElapsed(this.durationMillis) ? (float)this.amplitude : (float)((double)this.stopwatch.elapsedMillis() / this.durationMillis * this.amplitude);
      } else {
         return this.stopwatch.hasElapsed(this.durationMillis) ? 0.0F : (float)((1.0 - (double)this.stopwatch.elapsedMillis() / this.durationMillis) * this.amplitude);
      }
   }

   @Generated
   public sg.EasingCurve getEasing() {
      return this.easing;
   }

   public sg.DirectionalAnimation setEasing(sg.EasingCurve easing) {
      this.easing = easing;
      return this;
   }

   public boolean isDirectionFinished(boolean forward) {
      return this.stopwatch.hasElapsed(this.durationMillis) && (forward ? this.forward : !this.forward);
   }

   @Generated
   public double getAmplitude() {
      return this.amplitude;
   }

   public void pingPong() {
      if (this.isForwardFinished()) {
         this.setForward(false);
      } else if (this.isDirectionFinished(false)) {
         this.setForward(true);
      }
   }

   @Generated
   public boolean isForward() {
      return this.forward;
   }

   public float value() {
      if (this.forward) {
         return this.stopwatch.hasElapsed(this.durationMillis) ? (float)this.amplitude : (float)(this.easing.apply((double)this.stopwatch.elapsedMillis() / this.durationMillis) * this.amplitude);
      } else {
         return this.stopwatch.hasElapsed(this.durationMillis) ? 0.0F : (float)((1.0 - this.easing.apply((double)this.stopwatch.elapsedMillis() / this.durationMillis)) * this.amplitude);
      }
   }

   public sg.DirectionalAnimation setAmplitude(float amplitude) {
      this.amplitude = amplitude;
      return this;
   }

   public sg.DirectionalAnimation setForward(boolean forward) {
      if (this.forward != forward) {
         this.forward = forward;
         this.stopwatch.setLastReset((long)(System.currentTimeMillis() - (this.amplitude - Math.min(this.amplitude, this.stopwatch.elapsedMillis()))));
      }

      return this;
   }

   public void reset() {
      this.stopwatch.reset();
   }

   public sg.DirectionalAnimation finish() {
      this.stopwatch.setLastReset(System.currentTimeMillis() - this.durationMillis);
      return this;
   }

   @Generated
   public int getDurationMillis() {
      return this.durationMillis;
   }
}
