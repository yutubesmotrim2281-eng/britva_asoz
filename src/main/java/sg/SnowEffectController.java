package sg;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

public final class SnowEffectController {
   private static final RandomSource random = RandomSource.create();
   public static float intensity = 0.0F;
   public static float targetIntensity = 0.0F;
   public static float yawJitter = 0.0F;
   public static float pitchJitter = 0.0F;
   private static final float FADE_IN_STEP = 0.03F;
   private static final float FADE_OUT_STEP = 0.03F;
   private static final float PARTICLE_INTENSITY_THRESHOLD = 0.01F;
   private static final float YAW_RANDOM_CENTER = 0.5F;
   private static final float PITCH_RANDOM_CENTER = 0.5F;
   private static final float PARTICLE_INTENSITY_MULTIPLIER = 12.0F;
   private static final float PARTICLE_COUNT_MULTIPLIER = 11.0F;
   private static final double PARTICLE_COUNT_DIVISOR = 3.5;
   private static final double X_RANDOM_CENTER = 0.5;
   private static final double X_SPAWN_RANGE = 20.0;
   private static final double Y_RANDOM_OFFSET = 0.2;
   private static final double Y_SPAWN_RANGE = 5.0;
   private static final double Z_RANDOM_CENTER = 0.5;
   private static final double Z_SPAWN_RANGE = 20.0;
   private static final double X_VELOCITY_RANDOM_CENTER = 0.5;
   private static final double X_VELOCITY_RANGE = 0.05;
   private static final double BASE_FALL_VELOCITY = -0.06;
   private static final double FALL_VELOCITY_RANGE = 0.04;
   private static final double Z_VELOCITY_RANDOM_CENTER = 0.5;
   private static final double Z_VELOCITY_RANGE = 0.05;
   private static final float ACTIVE_INTENSITY_THRESHOLD = 0.01F;

   public static void fadeOut() {
      targetIntensity = 0.0F;
   }

   private static void spawnParticles() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         int particleCount = (int)((intensity * PARTICLE_INTENSITY_MULTIPLIER + 2.0F) * PARTICLE_COUNT_MULTIPLIER / PARTICLE_COUNT_DIVISOR);

         for (int particleIndex = 0; particleIndex < particleCount; particleIndex++) {
            double offsetX = (random.nextDouble() - X_RANDOM_CENTER) * X_SPAWN_RANGE;
            double offsetY = (random.nextDouble() - Y_RANDOM_OFFSET) * Y_SPAWN_RANGE;
            double offsetZ = (random.nextDouble() - Z_RANDOM_CENTER) * Z_SPAWN_RANGE;
            double particleX = minecraft.player.getX() + offsetX;
            double particleY = minecraft.player.getEyeY() + offsetY;
            double particleZ = minecraft.player.getZ() + offsetZ;
            double velocityX = (random.nextDouble() - X_VELOCITY_RANDOM_CENTER) * X_VELOCITY_RANGE;
            double velocityY = BASE_FALL_VELOCITY - random.nextDouble() * FALL_VELOCITY_RANGE;
            double velocityZ = (random.nextDouble() - Z_VELOCITY_RANDOM_CENTER) * Z_VELOCITY_RANGE;
            minecraft.level
               .addAlwaysVisibleParticle(
                  ParticleTypes.SNOWFLAKE,
                  particleX,
                  particleY,
                  particleZ,
                  velocityX,
                  velocityY,
                  velocityZ
               );
         }
      }
   }

   public static void tick() {
      if (intensity < targetIntensity) {
         intensity = Math.min(targetIntensity, intensity + FADE_IN_STEP);
      } else if (intensity > targetIntensity) {
         intensity = Math.max(targetIntensity, intensity - FADE_OUT_STEP);
      }

      if (intensity > PARTICLE_INTENSITY_THRESHOLD) {
         float jitterAmplitude = intensity * 1.0F;
         yawJitter = (random.nextFloat() - YAW_RANDOM_CENTER) * jitterAmplitude;
         pitchJitter = (random.nextFloat() - PITCH_RANDOM_CENTER) * jitterAmplitude;
         spawnParticles();
      } else {
         yawJitter = 0.0F;
         pitchJitter = 0.0F;
      }
   }

   public static void setIntensity(float intensity) {
      targetIntensity = Math.max(0.0F, Math.min(1.0F, intensity));
   }

   public static boolean isActive() {
      return intensity > ACTIVE_INTENSITY_THRESHOLD;
   }
}
