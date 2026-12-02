package sg;

import britva.client.api.MinecraftAccess;
import java.util.Random;
import net.minecraft.util.Mth;

public final class RotationNoise implements MinecraftAccess {
   private static final float floatValue2 = 0.4F;
   private static final float floatValue = 0.82F;
   private final Random random = new Random();
   private final float[] phases = new float[4];
   private float yawVelocity;
   private float pitchVelocity;
   private static final float FULL_PHASE = (float) (Math.PI * 2);
   private static final float YAW_IDLE_DAMPING = 0.9F;
   private static final float PITCH_IDLE_DAMPING = 0.9F;
   private static final float ATTACK_ENVELOPE_THRESHOLD = 0.8F;
   private static final float YAW_PRIMARY_FREQUENCY = 0.041F;
   private static final double YAW_PRIMARY_WEIGHT = 0.7;
   private static final float YAW_SECONDARY_FREQUENCY = 0.017F;
   private static final double YAW_SECONDARY_WEIGHT = 0.3;
   private static final float PITCH_OSCILLATION_DIVISOR = 3.0F;
   private static final float PITCH_PRIMARY_FREQUENCY = 0.033F;
   private static final double PITCH_PRIMARY_WEIGHT = 0.7;
   private static final float PITCH_SECONDARY_FREQUENCY = 0.013F;
   private static final double PITCH_SECONDARY_WEIGHT = 0.3;
   private static final float PURSUIT_PRIMARY_FREQUENCY = 0.05F;
   private static final double PURSUIT_PRIMARY_WEIGHT = 0.1;
   private static final float PURSUIT_SECONDARY_FREQUENCY = 0.15F;
   private static final double PURSUIT_SECONDARY_WEIGHT = 0.05;
   private static final double PITCH_GAUSSIAN_SCALE = 0.3;
   private static final float PITCH_JITTER_CENTER = 0.5F;
   private static final float PITCH_JITTER_SCALE = 0.6F;
   private static final double PITCH_SPIKE_PROBABILITY = 0.05;
   private static final float PITCH_SPIKE_CENTER = 0.5F;
   private static final float PITCH_SPIKE_SCALE = 2.5F;
   private static final float PURSUIT_PITCH_DIVISOR = 3.0F;
   private static final float MIN_PURSUIT_PITCH = -90.0F;
   private static final float MAX_PURSUIT_PITCH = 90.0F;
   private static final float MAX_YAW_RATE_BONUS = 8.0F;
   private static final float YAW_ERROR_RATE_SCALE = 0.2F;
   private static final float YAW_RATE_RANDOM_BASE = 0.9F;
   private static final float YAW_RATE_RANDOM_SCALE = 0.2F;
   private static final float MAX_PITCH_RATE_BONUS = 7.0F;
   private static final float PITCH_ERROR_RATE_SCALE = 0.15F;
   private static final float PITCH_RATE_RANDOM_BASE = 0.9F;
   private static final float PITCH_RATE_RANDOM_SCALE = 0.2F;
   private static final float YAW_ACCELERATION = 0.4F;
   private static final float YAW_DAMPING = 0.82F;
   private static final float PITCH_ACCELERATION = 0.4F;
   private static final float PITCH_DAMPING = 0.82F;
   private static final float MIN_OUTPUT_PITCH = -90.0F;
   private static final float MAX_OUTPUT_PITCH = 90.0F;

   public void randomizePhases() {
      for (int phaseIndex = 0; phaseIndex < this.phases.length; phaseIndex++) {
         this.phases[phaseIndex] = this.random.nextFloat() * FULL_PHASE;
      }

      this.resetVelocity();
   }

   public float sampleYaw(float ticks, float amplitude) {
      return amplitude
         * (float)(Math.sin(ticks * YAW_PRIMARY_FREQUENCY + this.phases[0]) * YAW_PRIMARY_WEIGHT + Math.sin(ticks * YAW_SECONDARY_FREQUENCY + this.phases[1]) * YAW_SECONDARY_WEIGHT);
   }

   public float[] stepToward(
      float yaw, float pitch, float targetYaw, float targetPitch, float ticks
   ) {
      float yawNoise = (float)(
         Math.sin(ticks * PURSUIT_PRIMARY_FREQUENCY + this.phases[0]) * PURSUIT_PRIMARY_WEIGHT + Math.sin(ticks * PURSUIT_SECONDARY_FREQUENCY + this.phases[1]) * PURSUIT_SECONDARY_WEIGHT
      );
      float pitchNoise = (float)(this.random.nextGaussian() * PITCH_GAUSSIAN_SCALE) + (this.random.nextFloat() - PITCH_JITTER_CENTER) * PITCH_JITTER_SCALE;
      if (this.random.nextDouble() < PITCH_SPIKE_PROBABILITY) {
         pitchNoise += (this.random.nextFloat() - PITCH_SPIKE_CENTER) * PITCH_SPIKE_SCALE;
      }

      float yawError = Mth.wrapDegrees(targetYaw + yawNoise - yaw);
      float pitchError = Mth.clamp(targetPitch + pitchNoise / PURSUIT_PITCH_DIVISOR, MIN_PURSUIT_PITCH, MAX_PURSUIT_PITCH) - pitch;
      float yawRate = (2.0F + Math.min(MAX_YAW_RATE_BONUS, Math.abs(yawError) * YAW_ERROR_RATE_SCALE)) * (YAW_RATE_RANDOM_BASE + this.random.nextFloat() * YAW_RATE_RANDOM_SCALE);
      float pitchRate = (2.0F + Math.min(MAX_PITCH_RATE_BONUS, Math.abs(pitchError) * PITCH_ERROR_RATE_SCALE)) * (PITCH_RATE_RANDOM_BASE + this.random.nextFloat() * PITCH_RATE_RANDOM_SCALE);
      this.yawVelocity = (this.yawVelocity + Mth.clamp(yawError, -yawRate, yawRate) * YAW_ACCELERATION) * YAW_DAMPING;
      this.pitchVelocity = (this.pitchVelocity + Mth.clamp(pitchError, -pitchRate, pitchRate) * PITCH_ACCELERATION) * PITCH_DAMPING;
      return new float[]{yaw + this.yawVelocity, Mth.clamp(pitch + this.pitchVelocity, MIN_OUTPUT_PITCH, MAX_OUTPUT_PITCH)};
   }

   public static float getAttackEnvelope(float attackStrength) {
      float threshold = ATTACK_ENVELOPE_THRESHOLD;
      return attackStrength >= threshold ? 0.0F : (threshold - attackStrength) / threshold;
   }

   public void resetVelocity() {
      this.yawVelocity = 0.0F;
      this.pitchVelocity = 0.0F;
   }

   public void dampVelocity() {
      this.yawVelocity = this.yawVelocity * YAW_IDLE_DAMPING;
      this.pitchVelocity = this.pitchVelocity * PITCH_IDLE_DAMPING;
   }

   public float samplePitch(float ticks, float amplitude) {
      return amplitude
         / PITCH_OSCILLATION_DIVISOR
         * (float)(Math.cos(ticks * PITCH_PRIMARY_FREQUENCY + this.phases[2]) * PITCH_PRIMARY_WEIGHT + Math.cos(ticks * PITCH_SECONDARY_FREQUENCY + this.phases[3]) * PITCH_SECONDARY_WEIGHT);
   }

   public RotationNoise() {
      this.randomizePhases();
   }
}
