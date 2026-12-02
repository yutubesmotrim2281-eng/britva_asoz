package britva.client.audio.equalizer;

import java.util.Arrays;

public final class EqualizerProfile {
   public static final float MIN_GAIN = -12.0F;
   public static final float MAX_GAIN = 12.0F;
   public static final float GAIN_STEP = 0.5F;
   public final float[] gains = new float[EqualizerBand.COUNT];
   public float preamp = 1.0F;
   private static final float FLAT_GAIN_TOLERANCE = 0.01F;
   private static final float FLAT_PREAMP_THRESHOLD = 0.999F;
   private static final float CLAMP_MIN_GAIN = -12.0F;
   private static final float CLAMP_MAX_GAIN = 12.0F;
   private static final float GAIN_SLIDER_OFFSET = -12.0F;
   private static final float GAIN_SLIDER_RANGE = 24.0F;
   private static final float SLIDER_MIN_GAIN = -12.0F;
   private static final float SLIDER_GAIN_RANGE = 24.0F;
   private static final float GAIN_QUANTIZATION_DIVISOR = 0.5F;
   private static final float GAIN_QUANTIZATION_MULTIPLIER = 0.5F;
   private static final float MATCH_GAIN_TOLERANCE = 0.01F;
   private static final float MATCH_PREAMP_TOLERANCE = 0.005F;

   public void copyFrom(EqualizerProfile profile) {
      if (profile != null) {
         System.arraycopy(profile.gains, 0, this.gains, 0, EqualizerBand.COUNT);
         this.preamp = profile.preamp;
         this.normalize();
      }
   }

   public static float sliderToGain(float sliderValue) {
      float gain = SLIDER_MIN_GAIN + SLIDER_GAIN_RANGE * Math.max(0.0F, Math.min(1.0F, sliderValue));
      return clampGain(Math.round(gain / GAIN_QUANTIZATION_DIVISOR) * GAIN_QUANTIZATION_MULTIPLIER);
   }

   public float getGain(EqualizerBand band) {
      return this.gains[band.ordinal()];
   }

   public static EqualizerProfile createDefault() {
      return new EqualizerProfile();
   }

   public void normalize() {
      for (int bandIndex = 0; bandIndex < this.gains.length; bandIndex++) {
         this.gains[bandIndex] = clampGain(this.gains[bandIndex]);
      }

      if (!Float.isFinite(this.preamp)) {
         this.preamp = 1.0F;
      }

      this.preamp = Math.max(0.0F, Math.min(1.0F, this.preamp));
   }

   public EqualizerProfile copy() {
      EqualizerProfile copy = new EqualizerProfile();
      copy.copyFrom(this);
      return copy;
   }

   public void setGain(EqualizerBand band, float gain) {
      this.gains[band.ordinal()] = clampGain(gain);
   }

   public static float clampGain(float gain) {
      return !Float.isFinite(gain) ? 0.0F : Math.max(CLAMP_MIN_GAIN, Math.min(CLAMP_MAX_GAIN, gain));
   }

   public static float gainToSlider(float gain) {
      return (clampGain(gain) - GAIN_SLIDER_OFFSET) / GAIN_SLIDER_RANGE;
   }

   public void reset() {
      Arrays.fill(this.gains, 0.0F);
      this.preamp = 1.0F;
   }

   public boolean isFlat() {
      for (float gain : this.gains) {
         if (Math.abs(gain) > FLAT_GAIN_TOLERANCE) {
            return false;
         }
      }

      return this.preamp >= FLAT_PREAMP_THRESHOLD;
   }

   public boolean matches(EqualizerProfile profile) {
      if (profile == null) {
         return false;
      }

      for (int bandIndex = 0; bandIndex < EqualizerBand.COUNT; bandIndex++) {
         if (Math.abs(this.gains[bandIndex] - profile.gains[bandIndex]) > MATCH_GAIN_TOLERANCE) {
            return false;
         }
      }

      return Math.abs(this.preamp - profile.preamp) <= MATCH_PREAMP_TOLERANCE;
   }
}
