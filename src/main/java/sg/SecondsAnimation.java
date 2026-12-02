package sg;

import lombok.Generated;

public class SecondsAnimation {
   private long startedAtMillis;
   private double durationMillis;
   private double startValue;
   private double targetValue;
   private double value;
   private double previousValue;
   private sg.SecondsEasingFunction easing = sg.SecondsEasings.LINEAR;
   private boolean debug = false;
   private Runnable onComplete;
   private static final String MATCHING_VALUE_CANCEL_MESSAGE = "Animate cancelled due to target val equals from val";
   private static final double MILLIS_PER_SECOND = 1000.0;

   public sg.SecondsAnimation setStartValue(double startValue) {
      this.startValue = startValue;
      return this;
   }

   public sg.SecondsAnimation setPreviousValue(double previousValue) {
      this.previousValue = previousValue;
      return this;
   }

   public float floatValue() {
      return (float)this.getValue();
   }

   @Generated
   public double getTargetValue() {
      return this.targetValue;
   }

   @Generated
   public sg.SecondsEasingFunction getEasing() {
      return this.easing;
   }

   public boolean isRunning() {
      return !this.isFinished();
   }

   public boolean shouldKeepCurrentAnimation(boolean keepIfMatchingValue, double targetValue) {
      return keepIfMatchingValue
         && this.isRunning()
         && (targetValue == this.getStartValue() || targetValue == this.getTargetValue() || targetValue == this.getValue());
   }

   public sg.SecondsAnimation animate(double targetValue, double durationSeconds, sg.SecondsEasingFunction easing) {
      return this.animate(targetValue, durationSeconds, easing, false);
   }

   public double progress() {
      return (System.currentTimeMillis() - this.getStartedAtMillis()) / this.getDurationMillis();
   }

   public boolean update() {
      this.setPreviousValue(this.getValue());
      boolean running = this.isRunning();
      if (running) {
         this.setValue(this.lerp(this.getStartValue(), this.getTargetValue(), this.getEasing().apply(this.progress())));
      } else {
         this.setStartedAtMillis(0L);
         this.setValue(this.getTargetValue());
         if (this.onComplete != null) {
            this.onComplete.run();
            this.onComplete = null;
         }
      }

      return running;
   }

   public void reset(double value) {
      this.animate(value, 0.0);
      this.update();
      this.setValue(value);
   }

   @Generated
   public double getStartValue() {
      return this.startValue;
   }

   @Generated
   public boolean isDebug() {
      return this.debug;
   }

   public sg.SecondsAnimation animate(double targetValue, double durationSeconds, boolean keepIfMatchingValue) {
      return this.animate(targetValue, durationSeconds, sg.SecondsEasings.LINEAR, keepIfMatchingValue);
   }

   public double lerp(double startValue, double targetValue, double progress) {
      return startValue + (targetValue - startValue) * progress;
   }

   public boolean isFinished() {
      return this.progress() >= 1.0;
   }

   public sg.SecondsAnimation setDebug(boolean debug) {
      this.debug = debug;
      return this;
   }

   public sg.SecondsAnimation setValue(double value) {
      this.value = value;
      return this;
   }

   public sg.SecondsAnimation setOnComplete(Runnable onComplete) {
      this.onComplete = onComplete;
      return this;
   }

   public sg.SecondsAnimation animate(
      double targetValue, double durationSeconds, sg.SecondsEasingFunction easing, boolean keepIfMatchingValue
   ) {
      if (this.shouldKeepCurrentAnimation(keepIfMatchingValue, targetValue)) {
         if (this.isDebug()) {
            System.out.println(MATCHING_VALUE_CANCEL_MESSAGE);
         }
      } else {
         this.setEasing(easing)
            .setDurationMillis(durationSeconds * MILLIS_PER_SECOND)
            .setStartedAtMillis(System.currentTimeMillis())
            .setStartValue(this.getValue())
            .setTargetValue(targetValue);
         if (this.isDebug()) {
            System.out.println("#animate {\n    to value: " + this.getTargetValue() + "\n    from value: " + this.getValue() + "\n    duration: " + this.getDurationMillis() + "\n}");
         }
      }

      return this;
   }

   public sg.SecondsAnimation setDurationMillis(double durationMillis) {
      this.durationMillis = durationMillis;
      return this;
   }

   @Generated
   public long getStartedAtMillis() {
      return this.startedAtMillis;
   }

   @Generated
   public double getDurationMillis() {
      return this.durationMillis;
   }

   public float previousFloatValue() {
      return (float)this.getPreviousValue();
   }

   @Generated
   public double getPreviousValue() {
      return this.previousValue;
   }

   @Generated
   public Runnable getOnComplete() {
      return this.onComplete;
   }

   public sg.SecondsAnimation setTargetValue(double targetValue) {
      this.targetValue = targetValue;
      return this;
   }

   public sg.SecondsAnimation animate(double targetValue, double durationSeconds) {
      return this.animate(targetValue, durationSeconds, sg.SecondsEasings.LINEAR, false);
   }

   public sg.SecondsAnimation setStartedAtMillis(long startedAtMillis) {
      this.startedAtMillis = startedAtMillis;
      return this;
   }

   @Generated
   public double getValue() {
      return this.value;
   }

   public sg.SecondsAnimation setEasing(sg.SecondsEasingFunction easing) {
      this.easing = easing;
      return this;
   }
}
