package sg;

import java.util.Random;

public final class RandomDistributions {
   private final Random random;
   private double correlatedGaussianState;
   private static final double LOGNORMAL_MEAN_CORRECTION_FACTOR = 0.5;
   private static final double MAX_AUTOCORRELATION = 0.95;
   private static final double CORRELATED_LOGNORMAL_MEAN_CORRECTION_FACTOR = 0.5;
   private static final double MIN_PAIR_CORRELATION = -0.95;
   private static final double MAX_PAIR_CORRELATION = 0.95;

   public RandomDistributions(long seed) {
      this.random = new Random(seed);
   }

   public double nextGaussian() {
      return this.random.nextGaussian();
   }

   public static double clamp(double value, double minimum, double maximum) {
      return value < minimum ? minimum : Math.min(value, maximum);
   }

   public double nextCorrelatedLognormal(double sigma, double correlation) {
      if (sigma <= 0.0) {
         return 1.0;
      }

      double clampedCorrelation = clamp(correlation, 0.0, MAX_AUTOCORRELATION);
      this.correlatedGaussianState = clampedCorrelation * this.correlatedGaussianState + Math.sqrt(1.0 - clampedCorrelation * clampedCorrelation) * this.random.nextGaussian();
      return Math.exp(this.correlatedGaussianState * sigma - sigma * sigma * CORRELATED_LOGNORMAL_MEAN_CORRECTION_FACTOR);
   }

   public double nextUniform(double minimum, double maximum) {
      return maximum > minimum
         ? minimum + this.random.nextDouble() * (maximum - minimum)
         : minimum;
   }

   public double nextLognormal(double sigma) {
      return sigma <= 0.0
         ? 1.0
         : Math.exp(this.random.nextGaussian() * sigma - sigma * sigma * LOGNORMAL_MEAN_CORRECTION_FACTOR);
   }

   public void nextCorrelatedGaussians(double correlation, double[] samples) {
      double clampedCorrelation = clamp(correlation, MIN_PAIR_CORRELATION, MAX_PAIR_CORRELATION);
      double firstGaussian = this.random.nextGaussian();
      double independentGaussian = this.random.nextGaussian();
      samples[0] = firstGaussian;
      samples[1] = clampedCorrelation * firstGaussian
         + Math.sqrt(1.0 - clampedCorrelation * clampedCorrelation) * independentGaussian;
   }

   public int nextIntInclusive(int minimum, int maximum) {
      return maximum > minimum
         ? minimum + this.random.nextInt(maximum - minimum + 1)
         : minimum;
   }

   public boolean chance(double probability) {
      return probability > 0.0 && (probability >= 1.0 || this.random.nextDouble() < probability);
   }

   public void resetCorrelation() {
      this.correlatedGaussianState = 0.0;
   }

   public Random getRandom() {
      return this.random;
   }

   public double nextGaussianExponential(double mean, double gaussianSigma, double exponentialScale) {
      double sample = mean;
      if (gaussianSigma > 0.0) {
         sample += this.random.nextGaussian() * gaussianSigma;
      }

      if (exponentialScale > 0.0) {
         sample += -Math.log(1.0 - this.random.nextDouble()) * exponentialScale;
      }

      return sample;
   }
}
