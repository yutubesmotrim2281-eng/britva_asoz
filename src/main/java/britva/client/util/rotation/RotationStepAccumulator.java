package britva.client.util.rotation;

public final class RotationStepAccumulator {
   private double residual;
   private static final double MIN_STEP = 1.0E-6;

   public float quantize(float rotationDelta, double step) {
      if (step <= MIN_STEP) {
         return rotationDelta;
      }

      double deltaWithResidual = rotationDelta + this.residual;
      double quantizedDelta = Math.round(deltaWithResidual / step) * step;
      this.residual = deltaWithResidual - quantizedDelta;
      if (Math.abs(this.residual) > step) {
         this.residual = 0.0;
      }

      return (float)quantizedDelta;
   }

   public void reset() {
      this.residual = 0.0;
   }
}
