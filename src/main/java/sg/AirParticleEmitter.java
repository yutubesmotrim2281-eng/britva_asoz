package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class AirParticleEmitter {
   private static final double 西и = 0.016666666666666666;
   private static final double 西诶 = 0.05;
   private static final double 西6 = 20.0;
   private static final double 西г = 1.0E-4;
   private static final List<sg.AirParticleEmitter.Mote> motes = new ArrayList<>(128);
   private static double emissionAccumulator;
   private static long lastNanos;
   private static final double MOVEMENT_STEPS_PER_SECOND = 60.0;
   private static final double MOVEMENT_THRESHOLD_SQUARED = 1.0E-4;
   private static final double EMISSION_TICKS_PER_SECOND = 20.0;
   private static final float MAX_SPAWN_RADIUS = 64.0F;
   private static final float MIN_MAXIMUM_SPEED = 0.02F;
   private static final float MIN_PARTICLE_SIZE = 0.02F;
   private static final double UP_SPAWN_HEIGHT = 0.35;
   private static final double UP_MIN_X_DRIFT = -0.02;
   private static final double UP_MAX_X_DRIFT = 0.02;
   private static final double UP_X_SPEED_SCALE = 0.01;
   private static final double UP_MIN_VERTICAL_SPEED = 0.02;
   private static final double UP_Y_SPEED_SCALE = 0.01;
   private static final double UP_MIN_Z_DRIFT = -0.02;
   private static final double UP_MAX_Z_DRIFT = 0.02;
   private static final double UP_Z_SPEED_SCALE = 0.01;
   private static final double DOWN_MIN_X_DRIFT = -0.02;
   private static final double DOWN_MAX_X_DRIFT = 0.02;
   private static final double DOWN_X_SPEED_SCALE = 0.01;
   private static final double DOWN_MIN_VERTICAL_SPEED = 0.02;
   private static final double DOWN_Y_SPEED_SCALE = 0.01;
   private static final double DOWN_MIN_Z_DRIFT = -0.02;
   private static final double DOWN_MAX_Z_DRIFT = 0.02;
   private static final double DOWN_Z_SPEED_SCALE = 0.01;
   private static final double CAMERA_MIN_HEIGHT_RADIUS_FACTOR = 0.5;
   private static final double CAMERA_MAX_HEIGHT_RADIUS_FACTOR = 0.5;
   private static final double DEFAULT_MIN_HEIGHT_RADIUS_FACTOR = 0.5;
   private static final double DEFAULT_MAX_HEIGHT_RADIUS_FACTOR = 0.5;
   private static final double DEFAULT_X_SPEED_SCALE = 0.01;
   private static final double DEFAULT_Y_SPEED_SCALE = 0.01;
   private static final double DEFAULT_Z_SPEED_SCALE = 0.01;
   private static final double FULL_ROTATION_DEGREES = 360.0;
   private static final double ROTATION_QUANTIZATION_DIVISOR = 15.0;
   private static final long ROTATION_QUANTIZATION_MULTIPLIER = 15L;
   private static final double CAMERA_MIN_SPEED = 0.02;
   private static final double CAMERA_SPEED_SCALE = 0.01;
   private static final double LEFT_DIRECTION_SCALE = -1.0;
   private static final double ORBIT_TANGENT_THRESHOLD_SQUARED = 1.0E-6;
   private static final double TOWARD_DIRECTION_SCALE = -1.0;
   private static final double INITIAL_FRAME_DELTA_SECONDS = 0.016666666666666666;
   private static final double NANOSECONDS_TO_SECONDS = 1.0E-9;
   private static final double INVALID_FRAME_DELTA_SECONDS = 0.016666666666666666;
   private static final double MAX_FRAME_DELTA_SECONDS = 0.05;

   private static Vec3 cameraVelocity(
      sg.AirParticleCameraDirection direction,
      Vec3 particlePosition,
      Vec3 origin,
      Vec3 forward,
      Vec3 right,
      double maximumSpeed,
      ThreadLocalRandom random
   ) {
      double speed = random.nextDouble(CAMERA_MIN_SPEED, maximumSpeed) * CAMERA_SPEED_SCALE;

      return (switch (direction) {
         case AWAY -> forward;
         case LEFT -> right.scale(LEFT_DIRECTION_SCALE);
         case RIGHT -> right;
         case ORBIT -> {
            Vec3 tangent = new Vec3(0.0, 1.0, 0.0).cross(particlePosition.subtract(origin));
            yield tangent.lengthSqr() > ORBIT_TANGENT_THRESHOLD_SQUARED ? tangent.normalize() : right;
         }
         default -> forward.scale(TOWARD_DIRECTION_SCALE);
      }).scale(speed);
   }

   private static double frameDeltaSeconds() {
      long nowNanos = System.nanoTime();
      long previousNanos = lastNanos;
      lastNanos = nowNanos;
      if (previousNanos == 0L) {
         return INITIAL_FRAME_DELTA_SECONDS;
      }

      double deltaSeconds = (nowNanos - previousNanos) * NANOSECONDS_TO_SECONDS;
      return Double.isFinite(deltaSeconds) && !(deltaSeconds < 0.0)
         ? Math.min(deltaSeconds, MAX_FRAME_DELTA_SECONDS)
         : INVALID_FRAME_DELTA_SECONDS;
   }

   public static long lifetimeMillis(sg.RenderEffectSettingsSnapshot settings) {
      return Mth.clamp(settings.airLifespanMillis, 200, 20000);
   }

   public static void clear() {
      motes.clear();
      emissionAccumulator = 0.0;
      lastNanos = 0L;
   }

   private static Vec3 rightDirection(float yawDegrees) {
      double yawRadians = Math.toRadians(yawDegrees);
      return new Vec3(Math.cos(yawRadians), 0.0, Math.sin(yawRadians));
   }

   private static void updateMotes(double stepScale, long lifetimeMillis, long nowMillis) {
      for (int moteIndex = motes.size() - 1; moteIndex >= 0; moteIndex--) {
         sg.AirParticleEmitter.Mote mote = motes.get(moteIndex);
         if (nowMillis - mote.createdMillis >= lifetimeMillis) {
            motes.remove(moteIndex);
         } else {
            mote.x = mote.x + mote.velocityX * stepScale;
            mote.y = mote.y + mote.velocityY * stepScale;
            mote.z = mote.z + mote.velocityZ * stepScale;
         }
      }
   }

   private static sg.AirParticleEmitter.Mote createMote(
      sg.RenderEffectSettingsSnapshot settings, Vec3 origin, Vec3 forward, Vec3 right
   ) {
      ThreadLocalRandom random = ThreadLocalRandom.current();
      double radius = Mth.clamp(settings.airSpawnRadius, 1.0F, MAX_SPAWN_RADIUS);
      double maximumSpeed = Math.max(MIN_MAXIMUM_SPEED, settings.airParticleSpeed);
      float size = Mth.clamp(settings.airParticleSize, MIN_PARTICLE_SIZE, 2.0F);
      double x = origin.x
         + random.nextDouble(-radius, radius);
      double z = origin.z
         + random.nextDouble(-radius, radius);
      sg.AirParticleSpawnDirection spawnDirection = settings.airSpawnDirection;
      double y;
      double velocityX;
      double velocityY;
      double velocityZ;
      switch (spawnDirection) {
         case UP:
            y = origin.y + random.nextDouble(0.0, UP_SPAWN_HEIGHT) + size;
            velocityX = random.nextDouble(UP_MIN_X_DRIFT, UP_MAX_X_DRIFT) * UP_X_SPEED_SCALE;
            velocityY = random.nextDouble(UP_MIN_VERTICAL_SPEED, maximumSpeed) * UP_Y_SPEED_SCALE;
            velocityZ = random.nextDouble(UP_MIN_Z_DRIFT, UP_MAX_Z_DRIFT) * UP_Z_SPEED_SCALE;
            break;
         case DOWN:
            y = origin.y
               + random.nextDouble(1.0, radius)
               + size;
            velocityX = random.nextDouble(DOWN_MIN_X_DRIFT, DOWN_MAX_X_DRIFT) * DOWN_X_SPEED_SCALE;
            velocityY = -random.nextDouble(DOWN_MIN_VERTICAL_SPEED, maximumSpeed) * DOWN_Y_SPEED_SCALE;
            velocityZ = random.nextDouble(DOWN_MIN_Z_DRIFT, DOWN_MAX_Z_DRIFT) * DOWN_Z_SPEED_SCALE;
            break;
         case CAMERA:
            y = origin.y
               + random.nextDouble(-radius * CAMERA_MIN_HEIGHT_RADIUS_FACTOR, radius * CAMERA_MAX_HEIGHT_RADIUS_FACTOR)
               + size;
            Vec3 velocity = cameraVelocity(
               settings.airCameraDirection,
               new Vec3(x, y, z),
               origin,
               forward,
               right,
               maximumSpeed,
               random
            );
            velocityX = velocity.x;
            velocityY = velocity.y;
            velocityZ = velocity.z;
            break;
         default:
            y = origin.y
               + random.nextDouble(-radius * DEFAULT_MIN_HEIGHT_RADIUS_FACTOR, radius * DEFAULT_MAX_HEIGHT_RADIUS_FACTOR)
               + size;
            velocityX = random.nextDouble(-maximumSpeed, maximumSpeed) * DEFAULT_X_SPEED_SCALE;
            velocityY = random.nextDouble(-maximumSpeed, maximumSpeed) * DEFAULT_Y_SPEED_SCALE;
            velocityZ = random.nextDouble(-maximumSpeed, maximumSpeed) * DEFAULT_Z_SPEED_SCALE;
      }

      float rotationDegrees = (float)(Math.round(random.nextDouble(0.0, FULL_ROTATION_DEGREES) / ROTATION_QUANTIZATION_DIVISOR) * ROTATION_QUANTIZATION_MULTIPLIER);
      return new sg.AirParticleEmitter.Mote(
         x,
         y,
         z,
         velocityX,
         velocityY,
         velocityZ,
         size,
         rotationDegrees,
         random.nextFloat()
      );
   }

   private static void trimToCapacity(sg.RenderEffectSettingsSnapshot settings) {
      int excessCount = motes.size() - Mth.clamp(settings.airMaxParticles, 1, 4000);
      if (excessCount > 0) {
         motes.subList(0, excessCount).clear();
      }
   }

   private AirParticleEmitter() {
   }

   private static Vec3 forwardDirection(float yawDegrees, float pitchDegrees) {
      double yawRadians = Math.toRadians(yawDegrees);
      double pitchRadians = Math.toRadians(pitchDegrees);
      double pitchCosine = Math.cos(pitchRadians);
      return new Vec3(
         -Math.sin(yawRadians) * pitchCosine,
         -Math.sin(pitchRadians),
         Math.cos(yawRadians) * pitchCosine
      );
   }

   private static void emit(
      sg.RenderEffectSettingsSnapshot settings,
      Vec3 origin,
      double deltaSeconds,
      boolean moving,
      float yawDegrees,
      float pitchDegrees
   ) {
      if (!settings.airMovementOnly || moving) {
         int capacity = Mth.clamp(settings.airMaxParticles, 1, 4000);
         int currentCount = motes.size();
         if (currentCount < capacity) {
            emissionAccumulator = emissionAccumulator + deltaSeconds * EMISSION_TICKS_PER_SECOND;
            int emissionTicks = (int)emissionAccumulator;
            if (emissionTicks > 0) {
               emissionAccumulator -= emissionTicks;
               int spawnCount = Math.min(
                  capacity - currentCount, emissionTicks * Mth.clamp(settings.airSpawnRate, 1, 64)
               );
               Vec3 forward = forwardDirection(yawDegrees, pitchDegrees);
               Vec3 right = rightDirection(yawDegrees);

               for (int spawnIndex = 0; spawnIndex < spawnCount; spawnIndex++) {
                  motes.add(createMote(settings, origin, forward, right));
               }
            }
         }
      }
   }

   public static List<sg.AirParticleEmitter.Mote> update(Minecraft minecraft, float partialTick) {
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      if (settings.airParticlesEnabled && minecraft.level != null && minecraft.player != null) {
         LocalPlayer player = minecraft.player;
         double deltaSeconds = frameDeltaSeconds();
         long nowMillis = System.currentTimeMillis();
         long lifetime = lifetimeMillis(settings);
         updateMotes(Math.max(deltaSeconds * MOVEMENT_STEPS_PER_SECOND, 1.0), lifetime, nowMillis);
         if (!minecraft.isPaused()) {
            boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > MOVEMENT_THRESHOLD_SQUARED;
            emit(
               settings,
               player.getPosition(partialTick),
               deltaSeconds,
               moving,
               player.getYRot(),
               player.getXRot()
            );
         }

         trimToCapacity(settings);
         return motes;
      } else {
         clear();
         return motes;
      }
   }

   public static final class Mote {
      final long createdMillis = System.currentTimeMillis();
      double x;
      double y;
      double z;
      final double velocityX;
      final double velocityY;
      final double velocityZ;
      final float size;
      final float rotationDegrees;
      final float colorBlend;

      public long ageMillis(long nowMillis) {
         return nowMillis - this.createdMillis;
      }

      Mote(
         double x,
         double y,
         double z,
         double velocityX,
         double velocityY,
         double velocityZ,
         float size,
         float rotationDegrees,
         float colorBlend
      ) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.velocityX = velocityX;
         this.velocityY = velocityY;
         this.velocityZ = velocityZ;
         this.size = size;
         this.rotationDegrees = rotationDegrees;
         this.colorBlend = colorBlend;
      }
   }
}
