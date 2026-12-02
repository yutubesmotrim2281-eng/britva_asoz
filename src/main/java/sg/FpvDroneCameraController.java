package sg;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class FpvDroneCameraController {
   public static final int чО = 56;
   public static final int чз = 14;
   private static Vec3 followPosition = null;
   private static float roll;
   private static float flip;
   private static float fovScale = 1.0F;
   private static float impactPulse;
   private static long lastNanos = sg.FpvDroneCameraController.INITIAL_LAST_NANOS;
   private static Vec3 explosionCameraPosition;
   private static Vec3 explosionOrigin;
   private static Vec3 explosionDirection;
   private static Vec3 returnStartPosition;
   private static float returnStartYaw;
   private static float returnStartPitch;
   private static float returnStartRoll;
   private static boolean returnInitialized;
   private static final long RESET_LAST_NANOS = -1L;
   private static final float LAUNCH_TRAUMA = 0.25F;
   private static final double REVERSE_FORWARD_SCALE = -1.0;
   private static final double EXPLOSION_HORIZONTAL_THRESHOLD_SQUARED = 0.04;
   private static final double CAMERA_HORIZONTAL_THRESHOLD_SQUARED = 0.04;
   private static final double EXPLOSION_BASE_DIRECTION_Y = 0.36;
   private static final double EXPLOSION_DOWNWARD_DIRECTION_Y_FACTOR = 0.3;
   private static final double EXPLOSION_CAMERA_DISTANCE = 10.5;
   private static final double EXPLOSION_CAMERA_HEIGHT = 1.2;
   private static final double EXPLOSION_CLIP_ORIGIN_DISTANCE = 0.6;
   private static final double EXPLOSION_CLIP_PADDING = 0.4;
   private static final double MIN_EXPLOSION_CAMERA_DISTANCE = 4.0;
   private static final double FALLBACK_EXPLOSION_HORIZONTAL_DISTANCE = 4.0;
   private static final double FALLBACK_EXPLOSION_HEIGHT = 7.0;
   private static final double FALLBACK_EXPLOSION_CLIP_PADDING = 0.4;
   private static final float INITIAL_DELTA_SECONDS = 0.016666668F;
   private static final float NANOSECONDS_PER_SECOND = 1.0E9F;
   private static final float MAX_DELTA_SECONDS = 0.1F;
   private static final float IMPACT_DECAY_PER_SECOND = 1.3F;
   private static final float LAUNCH_TRANSITION_TICKS = 10.0F;
   private static final float FLIGHT_NOISE_AMPLITUDE = 0.35F;
   private static final float FLIGHT_NOISE_FREQUENCY = 1.35F;
   private static final float PITCH_NOISE_SCALE = 0.8F;
   private static final float ROLL_SHAKE_SCALE = 0.8F;
   private static final float ROLL_NOISE_SCALE = 0.7F;
   private static final double BASE_FOV_SPEED_REFERENCE = 1.55;
   private static final double FOV_SPEED_SETTING_DIVISOR = 72.0;
   private static final double FOV_SPEED_REFERENCE_OFFSET = 1.55;
   private static final float EXPLOSION_RETURN_IMPACT_FOV_SCALE = 0.22F;
   private static final float THROTTLE_FOV_SCALE = 0.055F;
   private static final float FLIGHT_IMPACT_FOV_SCALE = 0.2F;
   private static final float FOV_RESPONSE_RATE = 9.0F;
   private static final float BASE_FOLLOW_RESPONSE_RATE = 10.0F;
   private static final float FOLLOW_SETTING_RESPONSE_SCALE = 16.0F;
   private static final float SPEED_FOLLOW_RESPONSE_SCALE = 4.0F;
   private static final float DEFAULT_ROLL_RESPONSE_RATE = 15.0F;
   private static final float DEFAULT_FLIP_RESPONSE_RATE = 15.0F;
   private static final float TRICK_ANGLE_THRESHOLD = 40.0F;
   private static final double FLIGHT_LOOK_AHEAD_DISTANCE = 2.2;
   private static final double MIN_FLIGHT_LOOK_DIRECTION_Y = -1.0;
   private static final float MIN_FLIP_DEGREES = 0.01F;
   private static final double FLIGHT_CLIP_PADDING = 0.25;
   private static final float EXPLOSION_TRANSITION_TICKS = 5.0F;
   private static final double REVERSE_EXPLOSION_FORWARD_SCALE = -1.0;
   private static final double INITIAL_EXPLOSION_CAMERA_DISTANCE = 1.4;
   private static final double INITIAL_EXPLOSION_CAMERA_HEIGHT = 0.5;
   private static final float EXPLOSION_ORBIT_DEGREES_PER_TICK = 0.35F;
   private static final double EXPLOSION_ORBIT_HEIGHT_PER_TICK = 0.01;
   private static final double MIN_EXPLOSION_LOOK_DIRECTION_Y = -1.0;
   private static final float EXPLOSION_ROLL_RESPONSE_RATE = 8.0F;
   private static final float EXPLOSION_FLIP_RESPONSE_RATE = 8.0F;
   private static final float RETURN_TRANSITION_TICKS = 14.0F;
   private static final float RETURN_FLIP_RESPONSE_RATE = 12.0F;
   private static final long INITIAL_LAST_NANOS = -1L;

   private static Vec3 rotateAroundAxis(Vec3 vector, Vec3 axis, double angleRadians) {
      double cosine = Math.cos(angleRadians);
      double sine = Math.sin(angleRadians);
      Vec3 axisCrossVector = axis.cross(vector);
      double axisDotVector = axis.dot(vector);
      return vector.scale(cosine)
         .add(axisCrossVector.scale(sine))
         .add(axis.scale(axisDotVector * (1.0 - cosine)));
   }

   public static boolean isActive() {
      return sg.FpvDroneController.isCameraOwner();
   }

   private static sg.FpvDroneCameraController.CamPose explosionPose(sg.FpvDroneState state, float partialTick, float deltaSeconds) {
      float phaseTicks = state.phaseTicks - 1 + partialTick;
      float transitionProgress = sg.AnimationMath.easeOutCubic(sg.AnimationMath.clampUnit(phaseTicks / EXPLOSION_TRANSITION_TICKS));
      Vec3 cameraDirection = explosionDirection != null ? explosionDirection : state.explosionDirection.scale(REVERSE_EXPLOSION_FORWARD_SCALE);
      Vec3 initialCameraPosition = state.explosionPosition.add(cameraDirection.scale(INITIAL_EXPLOSION_CAMERA_DISTANCE)).add(0.0, INITIAL_EXPLOSION_CAMERA_HEIGHT, 0.0);
      Vec3 transitionPosition = explosionCameraPosition == null ? initialCameraPosition : initialCameraPosition.lerp(explosionCameraPosition, transitionProgress);
      Vec3 orbitOrigin = explosionOrigin == null ? state.explosionPosition : explosionOrigin;
      float orbitDegrees = phaseTicks * EXPLOSION_ORBIT_DEGREES_PER_TICK;
      Vec3 orbitOffset = transitionPosition.subtract(orbitOrigin);
      double orbitRadians = Math.toRadians(orbitDegrees);
      Vec3 rotatedOrbitOffset = new Vec3(
         orbitOffset.x * Math.cos(orbitRadians) - orbitOffset.z * Math.sin(orbitRadians),
         orbitOffset.y + phaseTicks * EXPLOSION_ORBIT_HEIGHT_PER_TICK,
         orbitOffset.x * Math.sin(orbitRadians) + orbitOffset.z * Math.cos(orbitRadians)
      );
      Vec3 cameraPosition = orbitOrigin.add(rotatedOrbitOffset);
      Vec3 lookDirection = orbitOrigin.add(0.0, 1.0, 0.0).subtract(cameraPosition).normalize();
      float yaw = (float)Math.toDegrees(Math.atan2(-lookDirection.x, lookDirection.z));
      float pitch = (float)Math.toDegrees(-Math.asin(sg.AnimationMath.clamp(lookDirection.y, MIN_EXPLOSION_LOOK_DIRECTION_Y, 1.0)));
      roll = sg.AnimationMath.clampedAngleLerp(roll, 0.0F, sg.AnimationMath.exponentialResponse(deltaSeconds, EXPLOSION_ROLL_RESPONSE_RATE));
      flip = sg.AnimationMath.clampedAngleLerp(flip, 0.0F, sg.AnimationMath.exponentialResponse(deltaSeconds, EXPLOSION_FLIP_RESPONSE_RATE));
      return new sg.FpvDroneCameraController.CamPose(cameraPosition, yaw, pitch, roll, flip);
   }

   public static void addImpactPulse(float amount) {
      impactPulse = Math.max(impactPulse, amount);
   }

   public static void beginExplosion(Vec3 origin, Vec3 forward) {
      Minecraft minecraft = Minecraft.getInstance();
      Level level = minecraft.level;
      sg.CameraShake.addTrauma(1.0F);
      impactPulse = 1.0F;
      Vec3 reversedForward = forward.scale(REVERSE_FORWARD_SCALE);
      Vec3 horizontalDirection = new Vec3(reversedForward.x, 0.0, reversedForward.z);
      if (horizontalDirection.lengthSqr() < EXPLOSION_HORIZONTAL_THRESHOLD_SQUARED) {
         Vec3 cameraOffset = minecraft.gameRenderer.getMainCamera().getPosition().subtract(origin);
         horizontalDirection = new Vec3(cameraOffset.x, 0.0, cameraOffset.z);
         if (horizontalDirection.lengthSqr() < CAMERA_HORIZONTAL_THRESHOLD_SQUARED) {
            horizontalDirection = new Vec3(1.0, 0.0, 0.0);
         }
      }

      horizontalDirection = horizontalDirection.normalize();
      double downwardFactor = sg.AnimationMath.clamp(-forward.y, 0.0, 1.0);
      Vec3 cameraDirection = horizontalDirection.add(0.0, EXPLOSION_BASE_DIRECTION_Y + EXPLOSION_DOWNWARD_DIRECTION_Y_FACTOR * downwardFactor, 0.0).normalize();
      explosionDirection = cameraDirection;
      Vec3 desiredPosition = origin.add(cameraDirection.scale(EXPLOSION_CAMERA_DISTANCE)).add(0.0, EXPLOSION_CAMERA_HEIGHT, 0.0);
      explosionCameraPosition = clipCameraPosition(level, origin.add(cameraDirection.scale(EXPLOSION_CLIP_ORIGIN_DISTANCE)), desiredPosition, EXPLOSION_CLIP_PADDING);
      if (explosionCameraPosition.distanceTo(origin) < MIN_EXPLOSION_CAMERA_DISTANCE) {
         Vec3 fallbackDesiredPosition = origin.add(horizontalDirection.scale(FALLBACK_EXPLOSION_HORIZONTAL_DISTANCE)).add(0.0, FALLBACK_EXPLOSION_HEIGHT, 0.0);
         Vec3 fallbackClippedPosition = clipCameraPosition(level, origin, fallbackDesiredPosition, FALLBACK_EXPLOSION_CLIP_PADDING);
         if (fallbackClippedPosition.distanceTo(origin) > explosionCameraPosition.distanceTo(origin)) {
            explosionCameraPosition = fallbackClippedPosition;
         }
      }

      explosionOrigin = origin;
      returnInitialized = false;
   }

   public static float fovScale() {
      return fovScale;
   }

   public static float flip() {
      return flip;
   }

   public static void reset() {
      followPosition = null;
      roll = 0.0F;
      flip = 0.0F;
      fovScale = 1.0F;
      impactPulse = 0.0F;
      lastNanos = RESET_LAST_NANOS;
      returnInitialized = false;
      sg.CameraShake.reset();
   }

   public static sg.FpvDroneCameraController.CamPose updatePose(float partialTick, Level level) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      sg.FpvDroneState state = sg.FpvDroneController.STATE;
      sg.FpvDroneSettings settings = sg.FpvDroneSettings.get();
      if (player == null) {
         return null;
      }

      long nowNanos = System.nanoTime();
      float deltaSeconds = lastNanos < 0L ? INITIAL_DELTA_SECONDS : (float)(nowNanos - lastNanos) / NANOSECONDS_PER_SECOND;
      lastNanos = nowNanos;
      deltaSeconds = sg.AnimationMath.clamp(deltaSeconds, 0.0F, MAX_DELTA_SECONDS);
      Vec3 playerEyePosition = player.getEyePosition(partialTick);
      float[] rotationShake = sg.CameraShake.sampleRotation((float)settings.cameraShakeMultiplier);
      impactPulse = Math.max(0.0F, impactPulse - deltaSeconds * IMPACT_DECAY_PER_SECOND);
      sg.FpvDroneCameraController.CamPose phasePose;
      switch (state.phase) {
         case LAUNCH:
            sg.FpvDroneCameraController.CamPose launchFlightPose = flightPose(
               level, state, partialTick, settings, deltaSeconds
            );
            float launchProgress = sg.AnimationMath.easeInOutCubic((state.phaseTicks - 1 + partialTick) / LAUNCH_TRANSITION_TICKS);
            Vec3 launchPosition = playerEyePosition.lerp(launchFlightPose.pos(), launchProgress);
            float launchYaw = sg.AnimationMath.angleLerp(
               player.getYRot(), launchFlightPose.yaw(), launchProgress
            );
            float launchPitch = sg.AnimationMath.lerp(
               player.getXRot(), launchFlightPose.pitch(), launchProgress
            );
            phasePose = new sg.FpvDroneCameraController.CamPose(
               launchPosition,
               launchYaw,
               launchPitch,
               launchFlightPose.roll() * launchProgress,
               0.0F
            );
            break;
         case FLY:
         case FAILSAFE:
         case CRASHED:
            phasePose = flightPose(
               level, state, partialTick, settings, deltaSeconds
            );
            break;
         case EXPLODING:
            phasePose = explosionPose(state, partialTick, deltaSeconds);
            break;
         case RETURNING:
            phasePose = returnPose(
               minecraft,
               state,
               partialTick,
               playerEyePosition,
               player,
               deltaSeconds
            );
            break;
         default:
            return null;
      }

      float flightNoiseAmplitude = state.phase != sg.FpvDroneState.Phase.FLY
            && state.phase != sg.FpvDroneState.Phase.LAUNCH
         ? 0.0F
         : state.throttle * FLIGHT_NOISE_AMPLITUDE;
      float noiseTime = (state.ageTicks + partialTick) * FLIGHT_NOISE_FREQUENCY;
      float yaw = phasePose.yaw()
         + rotationShake[0]
         + sg.AnimationMath.fractalNoise(noiseTime, 71) * flightNoiseAmplitude;
      float pitch = phasePose.pitch()
         + rotationShake[1]
         + sg.AnimationMath.fractalNoise(noiseTime, 72) * flightNoiseAmplitude * PITCH_NOISE_SCALE;
      float roll = phasePose.roll()
         + rotationShake[2] * ROLL_SHAKE_SCALE
         + sg.AnimationMath.fractalNoise(noiseTime, 73) * flightNoiseAmplitude * ROLL_NOISE_SCALE;
      double speedReference = BASE_FOV_SPEED_REFERENCE + Math.max(0.0, settings.boostSpeedKmh / FOV_SPEED_SETTING_DIVISOR - FOV_SPEED_REFERENCE_OFFSET) * state.boost;
      float speedFraction = (float)sg.AnimationMath.clamp(state.speed() / speedReference, 0.0, 1.0);
      float targetFovScale = state.phase != sg.FpvDroneState.Phase.EXPLODING
            && state.phase != sg.FpvDroneState.Phase.RETURNING
         ? 1.0F
            + (float)settings.speedFovMultiplier * speedFraction * speedFraction
            + state.boost * THROTTLE_FOV_SCALE
            + impactPulse * FLIGHT_IMPACT_FOV_SCALE
         : 1.0F + impactPulse * EXPLOSION_RETURN_IMPACT_FOV_SCALE;
      fovScale = sg.AnimationMath.clampedLerp(fovScale, targetFovScale, sg.AnimationMath.exponentialResponse(deltaSeconds, FOV_RESPONSE_RATE));
      return new sg.FpvDroneCameraController.CamPose(
         phasePose.pos(),
         yaw,
         pitch,
         roll,
         phasePose.flip()
      );
   }

   public static void resetReturnTransition() {
      returnInitialized = false;
   }

   private static Vec3 clipCameraPosition(Level level, Vec3 origin, Vec3 desiredPosition, double padding) {
      if (level == null) {
         return desiredPosition;
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         BlockHitResult hit = level.clip(
            new ClipContext(
               origin, desiredPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, minecraft.player
            )
         );
         if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 hitPosition = hit.getLocation();
            Vec3 cameraDirection = desiredPosition.subtract(origin).normalize();
            return hitPosition.subtract(cameraDirection.scale(padding));
         } else {
            return desiredPosition;
         }
      }
   }

   private static sg.FpvDroneCameraController.CamPose flightPose(
      Level level,
      sg.FpvDroneState state,
      float partialTick,
      sg.FpvDroneSettings settings,
      float deltaSeconds
   ) {
      Vec3 dronePosition = state.interpolatedPosition(partialTick);
      float droneRoll = sg.AnimationMath.wrapDegrees(state.interpolatedRoll(partialTick));
      Vec3 forward = state.interpolatedForward(partialTick);
      Vec3 desiredFollowPosition = dronePosition.subtract(forward.scale(settings.cameraFollowDistance))
         .add(0.0, settings.cameraFollowHeight, 0.0);
      if (followPosition == null) {
         followPosition = desiredFollowPosition;
      }

      float followResponseRate = BASE_FOLLOW_RESPONSE_RATE + (float)sg.AnimationMath.clamp(settings.cameraFollowSmoothing, 0.0, 1.0) * FOLLOW_SETTING_RESPONSE_SCALE + (float)state.speed() * SPEED_FOLLOW_RESPONSE_SCALE;
      followPosition = followPosition.lerp(desiredFollowPosition, sg.AnimationMath.exponentialResponse(deltaSeconds, followResponseRate));
      float trickRoll = state.interpolatedTrickRoll(partialTick);
      float trickFlip = state.interpolatedTrickPitch(partialTick);
      float rollResponseRate = trickRoll != 0.0F ? (float)settings.trickCameraResponse : DEFAULT_ROLL_RESPONSE_RATE;
      float flipResponseRate = trickFlip != 0.0F ? (float)settings.trickCameraResponse : DEFAULT_FLIP_RESPONSE_RATE;
      float targetRoll = droneRoll * (float)settings.cameraBankMultiplier + trickRoll;
      roll = sg.AnimationMath.clampedAngleLerp(roll, targetRoll, sg.AnimationMath.exponentialResponse(deltaSeconds, rollResponseRate));
      flip = sg.AnimationMath.clampedAngleLerp(flip, trickFlip, sg.AnimationMath.exponentialResponse(deltaSeconds, flipResponseRate));
      float trickAmount = sg.AnimationMath.clampUnit(
         Math.max(
               Math.abs(sg.AnimationMath.wrapDegrees(flip)),
               Math.abs(sg.AnimationMath.wrapDegrees(roll - droneRoll * (float)settings.cameraBankMultiplier))
            )
            / TRICK_ANGLE_THRESHOLD
      );
      Vec3 lookTarget = dronePosition.add(forward.scale(FLIGHT_LOOK_AHEAD_DISTANCE * (1.0 - trickAmount)));
      Vec3 lookDirection = lookTarget.subtract(followPosition).normalize();
      float yaw = (float)Math.toDegrees(Math.atan2(-lookDirection.x, lookDirection.z));
      float pitch = (float)Math.toDegrees(-Math.asin(sg.AnimationMath.clamp(lookDirection.y, MIN_FLIGHT_LOOK_DIRECTION_Y, 1.0)));
      Vec3 cameraPosition = followPosition;
      float flipDegrees = flip;
      if (Math.abs(flipDegrees) > MIN_FLIP_DEGREES) {
         Quaternionf cameraRotation = new Quaternionf()
            .rotationYXZ(sg.AnimationMath.toRadians(-yaw), sg.AnimationMath.toRadians(pitch), 0.0F);
         Vector3f rightAxis = cameraRotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
         Vec3 flipAxis = new Vec3(rightAxis.x, rightAxis.y, rightAxis.z);
         cameraPosition = dronePosition.add(
            rotateAroundAxis(followPosition.subtract(dronePosition), flipAxis, Math.toRadians(flipDegrees))
         );
      }

      Vec3 clippedPosition = clipCameraPosition(level, dronePosition, cameraPosition, FLIGHT_CLIP_PADDING);
      return new sg.FpvDroneCameraController.CamPose(clippedPosition, yaw, pitch, roll, flip);
   }

   public static float roll() {
      return roll;
   }

   private static sg.FpvDroneCameraController.CamPose returnPose(
      Minecraft minecraft,
      sg.FpvDroneState state,
      float partialTick,
      Vec3 playerEyePosition,
      LocalPlayer player,
      float deltaSeconds
   ) {
      if (!returnInitialized) {
         Camera camera = minecraft.gameRenderer.getMainCamera();
         returnStartPosition = camera.getPosition();
         returnStartYaw = camera.getYRot();
         returnStartPitch = camera.getXRot();
         returnStartRoll = roll;
         returnInitialized = true;
      }

      float returnProgress = sg.AnimationMath.easeInOutCubic((state.phaseTicks - 1 + partialTick) / RETURN_TRANSITION_TICKS);
      Vec3 cameraPosition = returnStartPosition.lerp(playerEyePosition, returnProgress);
      float yaw = sg.AnimationMath.angleLerp(returnStartYaw, player.getYRot(), returnProgress);
      float pitch = sg.AnimationMath.lerp(returnStartPitch, player.getXRot(), returnProgress);
      float returnRoll = sg.AnimationMath.lerp(sg.AnimationMath.wrapDegrees(returnStartRoll), 0.0F, returnProgress);
      roll = returnRoll;
      flip = sg.AnimationMath.clampedAngleLerp(flip, 0.0F, sg.AnimationMath.exponentialResponse(deltaSeconds, RETURN_FLIP_RESPONSE_RATE));
      return new sg.FpvDroneCameraController.CamPose(cameraPosition, yaw, pitch, returnRoll, flip);
   }

   private FpvDroneCameraController() {
   }

   public static void onLaunch(LocalPlayer player) {
      reset();
      sg.CameraShake.addTrauma(LAUNCH_TRAUMA);
   }

   public record CamPose(Vec3 pos, float yaw, float pitch, float roll, float flip) {
   }
}
