package sg;

import britva.client.util.rotation.Rotation;
import britva.client.util.rotation.SmoothRotationHandler;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class EventLootFlightRotation {
   private static final Minecraft minecraft = Minecraft.getInstance();
   private static final float аЕ = 4.0F;
   private static final float аю = 2.0F;
   private static final int гO = 5;
   private static final int гф = 10;
   private static final double нЪ = 0.35;
   private static final double нЧ = 3.0;
   private static final double нп = 0.6;
   private static final float аТ = 30.0F;
   private static final float аН = 2.5F;
   private static final float аИ = 5.0F;
   private static final float аА = 9.0F;
   private static final int гы = 140;
   private static final int гь = 8;
   private static final int г必 = 24;
   private static final int г0 = 34;
   public static final float аЯ = -40.0F;
   private static long lastTerrainLogMillis;
   public static final double нР = 1.46;
   private static final double SHORT_ROUTE_MAX_DISTANCE = 1000.0;
   private static final double SHORT_ROUTE_CRUISE_ALTITUDE = 180.0;
   private static final double MEDIUM_ROUTE_MAX_DISTANCE = 1200.0;
   private static final double MEDIUM_ROUTE_CRUISE_ALTITUDE = 220.0;
   private static final double LONG_ROUTE_MAX_DISTANCE = 2200.0;
   private static final double LONG_ROUTE_CRUISE_ALTITUDE = 320.0;
   private static final double VERY_LONG_ROUTE_MAX_DISTANCE = 3000.0;
   private static final double VERY_LONG_ROUTE_CRUISE_ALTITUDE = 400.0;
   private static final double MAX_ROUTE_CRUISE_ALTITUDE = 500.0;
   private static final String ROCKET_MODE_FOUR = "4";
   private static final String ROCKET_MODE_THREE = "3";
   private static final String ROCKET_MODE_TWO = "2";
   private static final long MODE_FOUR_ROCKET_DELAY_MILLIS = 3500L;
   private static final long MODE_THREE_ROCKET_DELAY_MILLIS = 2300L;
   private static final long MODE_TWO_ROCKET_DELAY_MILLIS = 1300L;
   private static final long DEFAULT_ROCKET_DELAY_MILLIS = 1000L;
   private static final double MAX_VERTICAL_YAW_HOLD_DISTANCE = 3.0;
   private static final double MIN_VERTICAL_YAW_HOLD_DISTANCE = 0.6;
   private static final double VERTICAL_YAW_HOLD_SPEED_SCALE = 2.0;
   private static final float DEFAULT_MAX_YAW_STEP = 30.0F;
   private static final float MIN_AIM_PITCH = -89.0F;
   private static final float MAX_AIM_PITCH = 89.0F;
   private static final float FAST_YAW_SMOOTHING = 4.0F;
   private static final float FAST_PITCH_SMOOTHING = 4.0F;
   private static final float MAX_CLIMB_PITCH_STEP = 9.0F;
   private static final float CLIMB_PITCH_STEP_LIMIT = 9.0F;
   private static final double DISTANCE_SMOOTHING_DENOMINATOR_BASE = 5.0;
   private static final double DISTANCE_SMOOTHING_DENOMINATOR_GAIN = 2.5;
   private static final double DISTANCE_SMOOTHING_NUMERATOR_GAIN = 3.0;
   private static final double DISTANCE_YAW_STEP_GAIN = 30.0;
   private static final double YAW_AXIS_OFFSET_DEGREES = 90.0;
   private static final float MIN_DIRECT_AIM_PITCH = -89.0F;
   private static final float MAX_DIRECT_AIM_PITCH = 89.0F;
   private static final float MISSING_PLAYER_AIM_ERROR = 999.0F;
   private static final double MAX_NEURAL_TARGET_DISTANCE = 16.0;
   private static final double MAX_NEURAL_HORIZONTAL_SPEED = 0.35;
   private static final float NEURAL_LOOK_SPEED = 20.0F;
   private static final String ROTATION_DEBUG_KEY = "rot";
   private static final String ROTATION_DEBUG_CATEGORY = "наводка";
   private static final long ROTATION_DEBUG_INTERVAL_MILLIS = 1000L;
   private static final String ROTATION_DEBUG_FORMAT = "навожусь: игрок %.0f/%.0f, хочу %.0f/%.0f, сглажено %.0f/%.0f, осталось %.0f";
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final long TERRAIN_LOG_INTERVAL_MILLIS = 2000L;
   private static final String TERRAIN_LOG_CATEGORY = "рельеф";
   private static final double MIN_TERRAIN_SCAN_DISTANCE = 0.001;
   private static final double MAX_TERRAIN_SCAN_DISTANCE = 140.0;
   private static final int INITIAL_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final int NO_LOADED_TERRAIN_HEIGHT = Integer.MIN_VALUE;
   private static final double MISSING_PLAYER_DISTANCE = Double.MAX_VALUE;

   private static double verticalYawHoldDistance() {
      return Math.min(MAX_VERTICAL_YAW_HOLD_DISTANCE, Math.max(MIN_VERTICAL_YAW_HOLD_DISTANCE, horizontalSpeed() * VERTICAL_YAW_HOLD_SPEED_SCALE));
   }

   public static double horizontalSpeed() {
      if (minecraft.player == null) {
         return 0.0;
      }

      double deltaX = minecraft.player.getX() - minecraft.player.xo;
      double deltaZ = minecraft.player.getZ() - minecraft.player.zo;
      return Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
   }

   private EventLootFlightRotation() {
   }

   public static void rotateWithPitchStep(float yaw, float pitch) {
      float currentPitch = minecraft.player == null ? pitch : minecraft.player.getXRot();
      float pitchDelta = pitch - currentPitch;
      float pitchStep = Math.abs(pitchDelta) <= MAX_CLIMB_PITCH_STEP
         ? pitchDelta
         : Math.signum(pitchDelta) * CLIMB_PITCH_STEP_LIMIT;
      SmoothRotationHandler.aim(
         new Rotation(clampDefaultYawStep(yaw), currentPitch + pitchStep), 1.0F, 1.0F, 2.0F, 2.0F, 5, 10, false, true
      );
   }

   public static void rotateFastToward(Vec3 target) {
      if (minecraft.player != null) {
         float[] rotation = rotationToward(target);
         rotateFast(rotation[0], rotation[1]);
      }
   }

   public static void rotateByDistance(
      float yaw, float pitch, double distance, double farDistance, double nearDistance
   ) {
      double distanceFraction;
      if (distance >= farDistance) {
         distanceFraction = 1.0;
      } else if (distance <= nearDistance) {
         distanceFraction = 0.0;
      } else {
         distanceFraction = (distance - nearDistance) / (farDistance - nearDistance);
      }

      double distanceFractionSquared = distanceFraction * distanceFraction;
      double denominator = DISTANCE_SMOOTHING_DENOMINATOR_BASE - distanceFractionSquared * DISTANCE_SMOOTHING_DENOMINATOR_GAIN;
      float smoothing = (float)Math.max(1.0, (1.0 + distanceFractionSquared * DISTANCE_SMOOTHING_NUMERATOR_GAIN) / denominator);
      float maxYawStep = (float)(DISTANCE_YAW_STEP_GAIN * denominator);
      SmoothRotationHandler.aim(
         new Rotation(clampYawStep(yaw, maxYawStep), pitch),
         smoothing,
         smoothing,
         2.0F,
         2.0F,
         5,
         10,
         false,
         true
      );
   }

   public static float rotateNeuralToward(sg.NeuralRotationSmoother smoother, Vec3 target, boolean directAim) {
      if (minecraft.player == null) {
         return MISSING_PLAYER_AIM_ERROR;
      }

      float[] rotation = directAim
         ? directRotationToward(target)
         : rotationToward(target);
      baritone.api.utils.Rotation currentRotation = sg.SessionBlockRaycast.getRotation(true);
      smoother.update(
         rotation[0],
         rotation[1],
         currentRotation.getYaw(),
         currentRotation.getPitch(),
         (float)Math.min(minecraft.player.position().distanceTo(target), MAX_NEURAL_TARGET_DISTANCE),
         (float)Math.min(horizontalSpeed(), MAX_NEURAL_HORIZONTAL_SPEED),
         NEURAL_LOOK_SPEED
      );
      SmoothRotationHandler.aim(new Rotation(smoother.getYaw(), smoother.getPitch()), 1.0F, 2.0F, 5, 10);
      float yawError = Math.abs(Mth.wrapDegrees(rotation[0] - smoother.getYaw()));
      float pitchError = Math.abs(rotation[1] - smoother.getPitch());
      sg.BotDebugLog.logThrottled(
         ROTATION_DEBUG_KEY,
         ROTATION_DEBUG_CATEGORY,
         ROTATION_DEBUG_INTERVAL_MILLIS,
         String.format(
            Locale.ROOT,
            ROTATION_DEBUG_FORMAT,
            minecraft.player.getYRot(),
            minecraft.player.getXRot(),
            rotation[0],
            rotation[1],
            smoother.getYaw(),
            smoother.getPitch(),
            Math.max(yawError, pitchError)
         )
      );
      return Math.max(yawError, pitchError);
   }

   public static void rotateFast(float yaw, float pitch) {
      SmoothRotationHandler.aim(new Rotation(clampDefaultYawStep(yaw), pitch), FAST_YAW_SMOOTHING, FAST_PITCH_SMOOTHING, 2.0F, 2.0F, 5, 10, false, true);
   }

   public static boolean shouldClimbOverTerrain(Vec3 target, boolean alreadyClimbing) {
      if (minecraft.player != null && minecraft.level != null) {
         double deltaX = target.x - minecraft.player.getX();
         double deltaZ = target.z - minecraft.player.getZ();
         double distance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         if (distance < MIN_TERRAIN_SCAN_DISTANCE) {
            return false;
         }

         double directionX = deltaX / distance;
         double directionZ = deltaZ / distance;
         int scanDistance = (int)Math.min(MAX_TERRAIN_SCAN_DISTANCE, distance);
         int highestTerrain = INITIAL_TERRAIN_HEIGHT;
         int loadedSamples = 0;
         int totalSamples = 0;

         for (int sampleDistance = 8; sampleDistance <= scanDistance; sampleDistance += 8) {
            int sampleX = (int)(minecraft.player.getX() + directionX * sampleDistance);
            int sampleZ = (int)(minecraft.player.getZ() + directionZ * sampleDistance);
            totalSamples++;
            if (minecraft.level.getChunkSource().hasChunk(sampleX >> 4, sampleZ >> 4)) {
               loadedSamples++;
               int terrainHeight = minecraft.level.getHeight(Heightmap.Types.WORLD_SURFACE, sampleX, sampleZ);
               if (terrainHeight > highestTerrain) {
                  highestTerrain = terrainHeight;
               }
            }
         }

         if (highestTerrain == NO_LOADED_TERRAIN_HEIGHT) {
            logTerrainThrottled("трасса по курсу не прогружена (" + totalSamples + " проб), решение о наборе высоты не меняю: " + alreadyClimbing);
            return alreadyClimbing;
         }

         if (loadedSamples * 2 < totalSamples) {
            logTerrainThrottled("видно только " + loadedSamples + " проб из " + totalSamples + " — гора впереди может быть не видна");
         }

         return minecraft.player.getY() < highestTerrain + (alreadyClimbing ? 34 : 24);
      } else {
         return false;
      }
   }

   public static double movementSpeed() {
      return minecraft.player == null ? 0.0 : minecraft.player.getDeltaMovement().length();
   }

   public static double cruiseAltitude(double distance) {
      if (distance <= SHORT_ROUTE_MAX_DISTANCE) {
         return SHORT_ROUTE_CRUISE_ALTITUDE;
      } else if (distance <= MEDIUM_ROUTE_MAX_DISTANCE) {
         return MEDIUM_ROUTE_CRUISE_ALTITUDE;
      } else if (distance <= LONG_ROUTE_MAX_DISTANCE) {
         return LONG_ROUTE_CRUISE_ALTITUDE;
      } else {
         return distance <= VERY_LONG_ROUTE_MAX_DISTANCE ? VERY_LONG_ROUTE_CRUISE_ALTITUDE : MAX_ROUTE_CRUISE_ALTITUDE;
      }
   }

   public static float[] rotationToward(Vec3 target) {
      Vec3 eyePosition = minecraft.player.getEyePosition(1.0F);
      Vec3 delta = target.subtract(eyePosition);
      double horizontalDistance = Math.sqrt(
         delta.x * delta.x + delta.z * delta.z
      );
      boolean preserveYaw = horizontalDistance < verticalYawHoldDistance() && Math.abs(delta.y) >= horizontalDistance;
      float yaw = preserveYaw
         ? minecraft.player.getYRot()
         : (float)Math.toDegrees(Math.atan2(-delta.x, delta.z));
      float pitch = (float)(-Math.toDegrees(Math.atan2(delta.y, horizontalDistance)));
      return new float[]{yaw, Math.max(MIN_AIM_PITCH, Math.min(MAX_AIM_PITCH, pitch))};
   }

   private static void logTerrainThrottled(String message) {
      long now = System.nanoTime() / NANOS_PER_MILLI;
      if (now - lastTerrainLogMillis >= TERRAIN_LOG_INTERVAL_MILLIS) {
         lastTerrainLogMillis = now;
         sg.ClientTraceLog.log(TERRAIN_LOG_CATEGORY, message);
      }
   }

   public static long rocketDelayMillis(String mode) {
      return switch (mode) {
         case ROCKET_MODE_FOUR -> MODE_FOUR_ROCKET_DELAY_MILLIS;
         case ROCKET_MODE_THREE -> MODE_THREE_ROCKET_DELAY_MILLIS;
         case ROCKET_MODE_TWO -> MODE_TWO_ROCKET_DELAY_MILLIS;
         default -> DEFAULT_ROCKET_DELAY_MILLIS;
      };
   }

   public static float rotateNeuralDirectToward(sg.NeuralRotationSmoother smoother, Vec3 target) {
      return rotateNeuralToward(smoother, target, true);
   }

   private static float clampYawStep(float yaw, float maxStep) {
      if (minecraft.player == null) {
         return yaw;
      }

      float currentYaw = minecraft.player.getYRot();
      float yawDelta = Mth.wrapDegrees(yaw - currentYaw);
      return Math.abs(yawDelta) <= maxStep
         ? yaw
         : currentYaw + Math.signum(yawDelta) * maxStep;
   }

   public static float pitchError(float pitch) {
      return minecraft.player == null ? 0.0F : Math.abs(minecraft.player.getXRot() - pitch);
   }

   public static void rotateToward(Vec3 target) {
      if (minecraft.player != null) {
         float[] rotation = rotationToward(target);
         rotate(rotation[0], rotation[1]);
      }
   }

   public static float[] directRotationToward(Vec3 target) {
      Vec3 eyePosition = minecraft.player.getEyePosition(1.0F);
      double deltaX = target.x - eyePosition.x;
      double deltaY = target.y - eyePosition.y;
      double deltaZ = target.z - eyePosition.z;
      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - YAW_AXIS_OFFSET_DEGREES);
      float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
      return new float[]{yaw, Math.max(MIN_DIRECT_AIM_PITCH, Math.min(MAX_DIRECT_AIM_PITCH, pitch))};
   }

   public static float rotateNeuralStableToward(sg.NeuralRotationSmoother smoother, Vec3 target) {
      return rotateNeuralToward(smoother, target, false);
   }

   public static double horizontalDistanceTo(Vec3 target) {
      if (minecraft.player == null) {
         return MISSING_PLAYER_DISTANCE;
      }

      double deltaX = target.x - minecraft.player.getX();
      double deltaZ = target.z - minecraft.player.getZ();
      return Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
   }

   public static void rotate(float yaw, float pitch) {
      SmoothRotationHandler.aim(new Rotation(clampDefaultYawStep(yaw), pitch), 1.0F, 1.0F, 2.0F, 2.0F, 5, 10, false, true);
   }

   private static float clampDefaultYawStep(float yaw) {
      return clampYawStep(yaw, DEFAULT_MAX_YAW_STEP);
   }
}
