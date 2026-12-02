package sg;

public enum EasingCurve {
   LINEAR(progress -> progress),
   BOTH_SINE(progress -> -(Math.cos(Math.PI * progress) - 1.0) / 2.0),
   BOTH_CIRC(
      progress -> progress < 0.5
         ? (1.0 - Math.sqrt(1.0 - Math.pow(2.0 * progress, 2.0))) / 2.0
         : (Math.sqrt(1.0 - Math.pow(-2.0 * progress + 2.0, 2.0)) + 1.0) / 2.0
   ),
   BOTH_CUBIC(
      progress -> progress < 0.5
         ? 4.0 * progress * progress * progress
         : 1.0 - Math.pow(-2.0 * progress + 2.0, 3.0) / 2.0
   ),
   EASE_IN_OUT_QUART(
      progress -> progress < 0.5
         ? 8.0 * progress * progress * progress * progress
         : 1.0 - Math.pow(-2.0 * progress + 2.0, 4.0) / 2.0
   ),
   EASE_OUT_BACK(progress -> 1.0 + 2.70158 * Math.pow(progress - 1.0, 3.0) + 1.70158 * Math.pow(progress - 1.0, 2.0)),
   TARGETESP_EASE_OUT_BACK(
      progress -> 1.0 + 3.70158 * Math.pow(progress - 1.0, 3.0) + 2.70158 * Math.pow(progress - 1.0, 2.0)
   ),
   EASE_OUT_CIRC(progress -> Math.sqrt(1.0 - Math.pow(progress - 1.0, 2.0))),
   EASE_OUT_BOUNCE(progress -> bounceOut(progress)),
   SMOOTH_STEP(progress -> -2.0 * Math.pow(progress, 3.0) + 3.0 * Math.pow(progress, 2.0));

   private final sg.EasingFunction function;

   private static double bounceOut(double progress) {
      return 0.0;
   }

   EasingCurve(sg.EasingFunction function) {
      this.function = function;
   }

   public double apply(double progress) {
      return this.function.apply(progress);
   }
}
