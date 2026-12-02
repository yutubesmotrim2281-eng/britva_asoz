package sg;

public final class StochasticRotationFilter {
   private double previousYawDelta;
   private double olderYawDelta;
   private double oldestYawDelta;
   private double previousPitchDelta;
   private double olderPitchDelta;
   private double oldestPitchDelta;
   private int pauseTicks;
   private final double[] result = new double[2];
   private static final double NEAR_TARGET_NOISE_FACTOR = 0.4;
   private static final double NEAR_TARGET_MAX_YAW_GAIN = 0.75;
   private static final double NEAR_TARGET_YAW_GAIN_FACTOR = 2.5;
   private static final double NEAR_TARGET_MAX_PITCH_GAIN = 0.75;
   private static final double NEAR_TARGET_PITCH_GAIN_FACTOR = 2.5;
   private static final double MIN_YAW_DELTA = -170.0;
   private static final double MAX_YAW_DELTA = 170.0;
   private static final double MIN_PITCH_DELTA = -120.0;
   private static final double MAX_PITCH_DELTA = 120.0;

   private void clearCurrentStep() {
      this.pushHistory(0.0, 0.0);
      this.result[0] = 0.0;
      this.result[1] = 0.0;
   }

   private static double squaredErrorFactor(double error, double threshold) {
      double fraction = Math.abs(error) / threshold;
      return fraction >= 1.0 ? 1.0 : fraction * fraction;
   }

   private void pushHistory(double yawDelta, double pitchDelta) {
      this.oldestYawDelta = this.olderYawDelta;
      this.olderYawDelta = this.previousYawDelta;
      this.previousYawDelta = yawDelta;
      this.oldestPitchDelta = this.olderPitchDelta;
      this.olderPitchDelta = this.previousPitchDelta;
      this.previousPitchDelta = pitchDelta;
   }

   public boolean isPaused() {
      return this.pauseTicks > 0;
   }

   public double[] step(
      double yawError,
      double pitchError,
      boolean nearTarget,
      sg.StochasticRotationParameters settings,
      sg.RandomDistributions random
   ) {
      if (this.pauseTicks > 0 && !nearTarget) {
         this.pauseTicks--;
         this.clearCurrentStep();
         return this.result;
      }

      if (!nearTarget && settings.pauseStartProbability > 0.0 && random.chance(settings.pauseStartProbability)) {
         int pauseLength = 1;

         while (pauseLength < 8 && random.chance(settings.pauseContinueProbability)) {
            pauseLength++;
         }

         this.pauseTicks = pauseLength - 1;
         this.clearCurrentStep();
         return this.result;
      } else {
         double noiseSample = random.nextLognormal(settings.noiseLogSigma);
         double noiseAmplitude = nearTarget ? settings.noiseAmplitude * NEAR_TARGET_NOISE_FACTOR : settings.noiseAmplitude;
         if (random.chance(settings.noiseAttenuationProbability)) {
            noiseAmplitude *= settings.noiseAttenuationScale;
         }

         double yawGain = nearTarget ? Math.min(NEAR_TARGET_MAX_YAW_GAIN, settings.yawGain * NEAR_TARGET_YAW_GAIN_FACTOR) : settings.yawGain;
         double pitchGain = nearTarget ? Math.min(NEAR_TARGET_MAX_PITCH_GAIN, settings.pitchGain * NEAR_TARGET_PITCH_GAIN_FACTOR) : settings.pitchGain;
         if (!nearTarget && settings.smallDeltaThreshold > 0.0) {
            yawGain *= squaredErrorFactor(yawError, settings.smallDeltaThreshold);
            pitchGain *= squaredErrorFactor(pitchError, settings.smallDeltaThreshold);
         }

         double yawDelta = settings.yawHistoryCoefficientOne * this.previousYawDelta
            + settings.yawHistoryCoefficientTwo * this.olderYawDelta
            + settings.yawHistoryCoefficientThree * this.oldestYawDelta
            + yawGain * yawError
            + noiseSample * random.nextLognormal(settings.fineNoiseLogSigma) * noiseAmplitude * random.nextGaussian();
         double pitchDelta = settings.pitchHistoryCoefficientOne * this.previousPitchDelta
            + settings.pitchHistoryCoefficientTwo * this.olderPitchDelta
            + settings.pitchHistoryCoefficientThree * this.oldestPitchDelta
            + pitchGain * pitchError
            + noiseSample
               * random.nextLognormal(settings.fineNoiseLogSigma)
               * noiseAmplitude
               * settings.pitchNoiseScale
               * random.nextGaussian();
         yawDelta = sg.RandomDistributions.clamp(yawDelta, MIN_YAW_DELTA, MAX_YAW_DELTA);
         pitchDelta = sg.RandomDistributions.clamp(pitchDelta, MIN_PITCH_DELTA, MAX_PITCH_DELTA);
         this.pushHistory(yawDelta, pitchDelta);
         this.result[0] = yawDelta;
         this.result[1] = pitchDelta;
         return this.result;
      }
   }

   public void reset() {
      this.previousYawDelta = this.olderYawDelta = this.oldestYawDelta = this.previousPitchDelta = this.olderPitchDelta = this.oldestPitchDelta = 0.0;
      this.pauseTicks = 0;
   }
}
