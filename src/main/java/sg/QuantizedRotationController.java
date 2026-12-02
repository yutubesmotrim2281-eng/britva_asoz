package sg;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class QuantizedRotationController {
   private final sg.StochasticRotationFilter filter = new sg.StochasticRotationFilter();
   private final sg.StochasticRotationParameters settings = new sg.StochasticRotationParameters();
   private final sg.RandomDistributions random;
   private float yaw;
   private float pitch;
   private boolean initialized;
   private double yawStepResidual;
   private double pitchStepResidual;
   private float yawError;
   private float pitchError;
   private final double baseYawGain;
   private final double basePitchGain;
   private static final String PRESET = "Живой";
   private static final double MIN_RESPONSE_MULTIPLIER = 0.05;
   private static final float MIN_TARGET_PITCH = -90.0F;
   private static final float MAX_TARGET_PITCH = 90.0F;
   private static final float MIN_RESULT_PITCH = -90.0F;
   private static final float MAX_RESULT_PITCH = 90.0F;
   private static final double RESIDUAL_ZERO_THRESHOLD = 0.001;
   private static final float MIN_STEP_RESIDUAL = -0.5F;
   private static final float MAX_STEP_RESIDUAL = 0.5F;
   private static final double SENSITIVITY_FACTOR = 0.6;
   private static final double SENSITIVITY_OFFSET = 0.2;
   private static final float SENSITIVITY_CUBIC_FACTOR = 8.0F;
   private static final float ROTATION_STEP_FACTOR = 0.15F;

   public QuantizedRotationController(long seed) {
      this.random = new sg.RandomDistributions(seed);
      this.settings.setPreset(PRESET);
      this.baseYawGain = this.settings.yawGain;
      this.basePitchGain = this.settings.pitchGain;
   }

   public void setResponseMultiplier(double multiplier) {
      double clampedMultiplier = Math.max(MIN_RESPONSE_MULTIPLIER, multiplier);
      this.settings.yawGain = this.baseYawGain * clampedMultiplier;
      this.settings.pitchGain = this.basePitchGain * clampedMultiplier;
   }

   private double quantizeDelta(double delta, boolean yawAxis) {
      float step = rotationStep();
      if (step <= 0.0F) {
         return delta;
      }

      double stepCount = delta / step + (yawAxis ? this.yawStepResidual : this.pitchStepResidual);
      long roundedSteps = Math.round(stepCount);
      double residual = stepCount - roundedSteps;
      if (Math.abs(residual) < RESIDUAL_ZERO_THRESHOLD) {
         residual = 0.0;
      }

      residual = Mth.clamp((float)residual, MIN_STEP_RESIDUAL, MAX_STEP_RESIDUAL);
      if (yawAxis) {
         this.yawStepResidual = residual;
      } else {
         this.pitchStepResidual = residual;
      }

      return (float)roundedSteps * step;
   }

   public void update(
      float targetYaw, float targetPitch, float initialYaw, float initialPitch, boolean nearTarget
   ) {
      if (!this.initialized) {
         this.yaw = initialYaw;
         this.pitch = initialPitch;
         this.initialized = true;
      }

      float clampedPitch = Mth.clamp(targetPitch, MIN_TARGET_PITCH, MAX_TARGET_PITCH);
      double yawDelta = Mth.wrapDegrees(targetYaw - this.yaw);
      double pitchDelta = clampedPitch - this.pitch;
      double[] filteredDelta = this.filter
         .step(yawDelta, pitchDelta, nearTarget, this.settings, this.random);
      float nextYaw = this.yaw + (float)this.quantizeDelta(filteredDelta[0], true);
      float nextPitch = Mth.clamp(this.pitch + (float)this.quantizeDelta(filteredDelta[1], false), MIN_RESULT_PITCH, MAX_RESULT_PITCH);
      this.yaw = nextYaw;
      this.pitch = nextPitch;
      this.yawError = Mth.wrapDegrees(targetYaw - nextYaw);
      this.pitchError = clampedPitch - nextPitch;
   }

   public float getYaw() {
      return this.yaw;
   }

   public void reset() {
      this.initialized = false;
      this.filter.reset();
   }

   private static float rotationStep() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options != null) {
         double sensitivity = minecraft.options.sensitivity().get();
         float scaledSensitivity = (float)(sensitivity * SENSITIVITY_FACTOR + SENSITIVITY_OFFSET);
         return scaledSensitivity * scaledSensitivity * scaledSensitivity * SENSITIVITY_CUBIC_FACTOR * ROTATION_STEP_FACTOR;
      } else {
         return 0.0F;
      }
   }

   public float getPitch() {
      return this.pitch;
   }

   public boolean isYawAligned(float tolerance) {
      return !this.initialized || Math.abs(this.yawError) <= tolerance;
   }
}
