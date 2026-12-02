package sg;

import java.time.Duration;
import java.time.Instant;
import lombok.Generated;

public class DurationAnimation {
   private Instant startedAt;
   private Duration duration;
   private double startValue;
   private double targetValue;
   private double value;
   private sg.DurationEasingFunction easing = sg.DurationEasings.LINEAR;
   private Runnable onComplete;

   public sg.DurationAnimation animate(
      double targetValue, Duration duration, sg.DurationEasingFunction easing, boolean keepIfMatchingValue
   ) {
      if (!keepIfMatchingValue
         || !this.isRunning()
         || targetValue != this.startValue && targetValue != this.targetValue && targetValue != this.value) {
         this.easing = easing;
         this.duration = duration != null && !duration.isZero() ? duration : Duration.ofMillis(1L);
         this.startedAt = Instant.now();
         this.startValue = this.value;
         this.targetValue = targetValue;
      }

      return this;
   }

   @Generated
   public sg.DurationEasingFunction getEasing() {
      return this.easing;
   }

   @Generated
   public sg.DurationAnimation setDuration(Duration duration) {
      this.duration = duration;
      return this;
   }

   public sg.DurationAnimation reset(double value) {
      this.value = value;
      this.startValue = value;
      this.targetValue = value;
      this.startedAt = null;
      return this;
   }

   @Generated
   public sg.DurationAnimation setStartValue(double startValue) {
      this.startValue = startValue;
      return this;
   }

   @Generated
   public double getValue() {
      return this.value;
   }

   @Generated
   public sg.DurationAnimation setTargetValue(double targetValue) {
      this.targetValue = targetValue;
      return this;
   }

   public sg.DurationAnimation animate(double targetValue, sg.DurationEasingFunction easing, boolean keepIfMatchingValue) {
      return this.animate(targetValue, this.duration, easing, keepIfMatchingValue);
   }

   public sg.DurationAnimation animate(double targetValue, sg.DurationEasingFunction easing) {
      return this.animate(targetValue, this.duration, easing, false);
   }

   public sg.DurationAnimation animate(
      float targetValue, Duration duration, sg.DurationEasingFunction easing, boolean keepIfMatchingValue
   ) {
      if (!keepIfMatchingValue
         || !this.isRunning()
         || targetValue != this.startValue && targetValue != this.targetValue && targetValue != this.value) {
         this.easing = easing;
         this.duration = duration != null && !duration.isZero() ? duration : Duration.ofMillis(1L);
         this.startedAt = Instant.now();
         this.startValue = this.value;
         this.targetValue = targetValue;
      }

      return this;
   }

   @Generated
   public Instant getStartedAt() {
      return this.startedAt;
   }

   @Generated
   public Duration getDuration() {
      return this.duration;
   }

   private double progress() {
      Duration elapsed = Duration.between(this.startedAt, Instant.now());
      double progress = (double)elapsed.toMillis() / this.duration.toMillis();
      return Math.min(Math.max(progress, 0.0), 1.0);
   }

   @Generated
   public double getTargetValue() {
      return this.targetValue;
   }

   public float floatValue() {
      return (float)this.value;
   }

   public sg.DurationAnimation animate(double targetValue, boolean keepIfMatchingValue) {
      return this.animate(targetValue, this.duration, this.easing, keepIfMatchingValue);
   }

   private double lerp(double startValue, double targetValue, double progress) {
      return startValue + (targetValue - startValue) * progress;
   }

   public sg.DurationAnimation animate(double targetValue) {
      return this.animate(targetValue, this.duration, this.easing, false);
   }

   @Generated
   public double getStartValue() {
      return this.startValue;
   }

   @Generated
   public Runnable getOnComplete() {
      return this.onComplete;
   }

   public boolean isFinished() {
      if (this.startedAt != null && this.duration != null) {
         Duration elapsed = Duration.between(this.startedAt, Instant.now());
         return elapsed.compareTo(this.duration) >= 0;
      } else {
         return true;
      }
   }

   public sg.DurationAnimation animate(double targetValue, Duration duration, sg.DurationEasingFunction easing) {
      return this.animate(targetValue, duration, easing, false);
   }

   @Generated
   public sg.DurationAnimation setValue(double value) {
      this.value = value;
      return this;
   }

   public boolean update() {
      if (this.isFinished()) {
         this.value = this.targetValue;
         if (this.onComplete != null) {
            this.onComplete.run();
            this.onComplete = null;
         }

         return false;
      } else {
         double progress = this.progress();
         this.value = this.lerp(this.startValue, this.targetValue, this.easing.apply(progress));
         return true;
      }
   }

   public sg.DurationAnimation animate(double targetValue, Duration duration, boolean keepIfMatchingValue) {
      return this.animate(targetValue, duration, sg.DurationEasings.LINEAR, keepIfMatchingValue);
   }

   @Generated
   public sg.DurationAnimation setOnComplete(Runnable onComplete) {
      this.onComplete = onComplete;
      return this;
   }

   @Generated
   public sg.DurationAnimation setStartedAt(Instant startedAt) {
      this.startedAt = startedAt;
      return this;
   }

   @Generated
   public sg.DurationAnimation setEasing(sg.DurationEasingFunction easing) {
      this.easing = easing;
      return this;
   }

   public sg.DurationAnimation animate(double targetValue, Duration duration) {
      return this.animate(targetValue, duration, sg.DurationEasings.LINEAR, false);
   }

   public boolean isRunning() {
      return !this.isFinished();
   }
}
