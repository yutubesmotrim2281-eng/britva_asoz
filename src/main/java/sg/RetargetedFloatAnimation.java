package sg;

import lombok.Generated;

public class RetargetedFloatAnimation {
   private float value;
   private float targetValue;
   private sg.EasingCurve easing = sg.EasingCurve.LINEAR;
   private sg.DirectionalAnimation transition = new sg.DirectionalAnimation().setAmplitude(0.0F).setDurationMillis(0).setForward(false).setEasing(this.easing);

   public float update() {
      this.value = this.targetValue - this.transition.value();
      return this.value;
   }

   public sg.RetargetedFloatAnimation setEasing(sg.EasingCurve easing) {
      this.easing = easing;
      return this;
   }

   public boolean isSettled() {
      return this.value == this.targetValue || this.transition.isForwardFinished() || this.transition.isDirectionFinished(false);
   }

   @Generated
   public sg.DirectionalAnimation getTransition() {
      return this.transition;
   }

   public float retarget(float targetValue, int durationMillis) {
      durationMillis = Math.max(1, durationMillis);
      this.value = this.targetValue - this.transition.value();
      this.targetValue = targetValue;
      if (this.value != this.targetValue - targetValue) {
         this.transition = new sg.DirectionalAnimation().setAmplitude(this.targetValue - this.value).setDurationMillis(durationMillis).setForward(false).setEasing(this.easing);
      }

      return this.value;
   }
}
