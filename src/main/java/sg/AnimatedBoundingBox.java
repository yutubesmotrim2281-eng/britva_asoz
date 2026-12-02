package sg;

public final class AnimatedBoundingBox {
   private static final double ъ = 3.0;
   private final double[] fromBounds = new double[6];
   private final double[] targetBounds = new double[6];
   private final double[] animatedBounds = new double[6];
   private float startTime;
   private boolean initialized;
   private static final double EASE_OUT_EXPONENT = 3.0;

   public double[] update(
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ,
      float time,
      float duration
   ) {
      if (!this.initialized) {
         this.writeBounds(
            this.targetBounds,
            minX,
            minY,
            minZ,
            maxX,
            maxY,
            maxZ
         );
         this.writeBounds(
            this.fromBounds,
            minX,
            minY,
            minZ,
            maxX,
            maxY,
            maxZ
         );
         this.writeBounds(
            this.animatedBounds,
            minX,
            minY,
            minZ,
            maxX,
            maxY,
            maxZ
         );
         this.startTime = time;
         this.initialized = true;
         return this.animatedBounds;
      }

      if (time < this.startTime) {
         this.startTime = time;
      }

      if (this.targetBounds[0] != minX
         || this.targetBounds[1] != minY
         || this.targetBounds[2] != minZ
         || this.targetBounds[3] != maxX
         || this.targetBounds[4] != maxY
         || this.targetBounds[5] != maxZ) {
         System.arraycopy(this.animatedBounds, 0, this.fromBounds, 0, 6);
         this.writeBounds(
            this.targetBounds,
            minX,
            minY,
            minZ,
            maxX,
            maxY,
            maxZ
         );
         this.startTime = time;
      }

      double progress = duration <= 0.0F ? 1.0 : Math.min(1.0, (time - this.startTime) / duration);
      double easedProgress = 1.0 - Math.pow(1.0 - progress, EASE_OUT_EXPONENT);

      for (int boundIndex = 0; boundIndex < 6; boundIndex++) {
         this.animatedBounds[boundIndex] = this.fromBounds[boundIndex]
            + (this.targetBounds[boundIndex] - this.fromBounds[boundIndex]) * easedProgress;
      }

      return this.animatedBounds;
   }

   public void reset() {
      this.initialized = false;
   }

   private void writeBounds(
      double[] bounds,
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ
   ) {
      bounds[0] = minX;
      bounds[1] = minY;
      bounds[2] = minZ;
      bounds[3] = maxX;
      bounds[4] = maxY;
      bounds[5] = maxZ;
   }
}
