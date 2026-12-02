package sg;

import java.util.List;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class FpvDroneController {
   public static final sg.FpvDroneState STATE = new sg.FpvDroneState();
   private static Level ownerLevel;
   private static ResourceKey<Level> ownerDimension;
   private static float pendingYawDelta;
   private static float pendingPitchDelta;
   private static final float еЬ = 0.21F;
   private static UUID ownerUuid;
   private static int trickCooldownTicks;
   private static final float REMOTE_BASE_ROTOR_SPEED = 40.0F;
   private static final float REMOTE_THROTTLE_ROTOR_SPEED = 105.0F;
   private static final float KEYBOARD_ROLL_ANGULAR_SPEED = 26.0F;
   private static final float KEYBOARD_FLIP_ANGULAR_SPEED = 24.0F;
   private static final float TRICK_START_CAMERA_PULSE = 0.22F;
   private static final float MINIMUM_TRICK_ANGULAR_SPEED = 13.0F;
   private static final float TRICK_ANGULAR_SPEED_DECAY = 0.975F;
   private static final float FULL_TRICK_ROTATION_DEGREES = 360.0F;
   private static final float TRICK_SLOWDOWN_ANGLE = 85.0F;
   private static final float MINIMUM_TRICK_FINAL_SPEED = 9.0F;
   private static final float TRICK_FINAL_SPEED_BASE = 7.0F;
   private static final float TRICK_FINAL_SPEED_ANGLE_WEIGHT = 0.3F;
   private static final float MAXIMUM_TRICK_ROTATION_DEGREES = 360.0F;
   private static final double FLIP_MOTION_RADIUS = 0.85;
   private static final double FLIP_FORWARD_MOTION_SCALE = 0.5;
   private static final double ROLL_MOTION_RADIUS = 0.55;
   private static final double ROLL_STRAFE_MOTION_SCALE = 0.5;
   private static final float MINIMUM_TRICK_THROTTLE = 0.95F;
   private static final float COMPLETED_TRICK_ROTATION_DEGREES = 360.0F;
   private static final float TRICK_END_CAMERA_PULSE = 0.16F;
   private static final float TRICK_END_CAMERA_TRAUMA = 0.12F;
   private static final double MOUSE_SENSITIVITY_BASE_SCALE = 0.6;
   private static final double MOUSE_SENSITIVITY_OFFSET = 0.2;
   private static final double MOUSE_SENSITIVITY_CUBIC_SCALE = 8.0;
   private static final double MOUSE_ROTATION_GAIN = 0.15;
   private static final float INVERTED_PITCH_MULTIPLIER = -1.0F;
   private static final double LAUNCH_EYE_FORWARD_OFFSET = 0.45;
   private static final double LAUNCH_FORWARD_VELOCITY = 0.12;
   private static final float LAUNCH_PITCH_SCALE = 0.4F;
   private static final float MINIMUM_LAUNCH_PITCH = -30.0F;
   private static final float MAXIMUM_LAUNCH_PITCH = 30.0F;
   private static final double STATISTICS_TICKS_PER_SECOND = 20.0;
   private static final double STATISTICS_METERS_PER_SECOND_TO_KMH = 3.6;
   private static final String FLIGHT_STATISTICS_FORMAT = "Полёт %d:%02d  ·  %d м  ·  макс %d км/ч";
   private static final double VOID_DIRECTION_MINIMUM_SPEED_SQUARED = 1.0E-4;
   private static final double VOID_FALLBACK_DIRECTION_Y = -1.0;
   private static final double LAUNCH_VERTICAL_ACCELERATION = 0.052;
   private static final float LAUNCH_TARGET_THROTTLE = 0.65F;
   private static final float LAUNCH_THROTTLE_LERP = 0.2F;
   private static final double BATTERY_MINIMUM_ACCELERATION_SCALE = 0.55;
   private static final double BATTERY_ACCELERATION_RANGE_SCALE = 0.45;
   private static final float BATTERY_ACCELERATION_CHARGE_SCALE = 5.0F;
   private static final double BOOST_RAMP_TICKS_PER_SECOND = 20.0;
   private static final float BOOST_RELEASE_RATE = 1.7F;
   private static final double BOOST_KMH_PER_BLOCK_PER_TICK = 72.0;
   private static final double BOOST_BASE_DRAG = 0.045;
   private static final double BOOST_SPEED_DRAG = 0.02;
   private static final float IDLE_TARGET_THROTTLE = 0.42F;
   private static final float REVERSE_TARGET_THROTTLE = 0.7F;
   private static final float STRAFE_TARGET_THROTTLE = 0.75F;
   private static final double DESCENT_ACCELERATION_SCALE = 0.8;
   private static final float DESCENT_TARGET_THROTTLE = 0.6F;
   private static final float BOOST_THROTTLE_INCREMENT = 0.3F;
   private static final float FLIGHT_THROTTLE_LERP = 0.18F;
   private static final double BODY_ANGLE_VERTICAL_REFERENCE = 0.04;
   private static final float BASE_MAXIMUM_BODY_PITCH = 30.0F;
   private static final float BOOST_MAXIMUM_BODY_PITCH = 18.0F;
   private static final float FORWARD_BODY_PITCH_SCALE = 0.62F;
   private static final float STRAFE_BODY_ROLL_SCALE = 0.62F;
   private static final float NEGATIVE_STRAFE_ROLL_LIMIT_SCALE = 0.8F;
   private static final float POSITIVE_STRAFE_ROLL_LIMIT_SCALE = 0.8F;
   private static final float YAW_RATE_LERP = 0.35F;
   private static final float BOOST_BANK_ANGLE_INCREMENT = 14.0F;
   private static final float YAW_RATE_BANK_MULTIPLIER = 2.4F;
   private static final float ROLL_VELOCITY_DAMPING = 0.78F;
   private static final float ROLL_RESPONSE_SCALE = 0.16F;
   private static final float CAMERA_PITCH_BODY_WEIGHT = 0.18F;
   private static final double VERTICAL_VELOCITY_PITCH_SCALE = -8.0;
   private static final double MINIMUM_VERTICAL_BODY_PITCH = -5.0;
   private static final double MAXIMUM_VERTICAL_BODY_PITCH = 5.0;
   private static final float BODY_PITCH_VELOCITY_DAMPING = 0.75F;
   private static final float BODY_PITCH_RESPONSE_SCALE = 0.18F;
   private static final float NOISE_BASE_STRENGTH = 0.5F;
   private static final float ROLL_NOISE_TIME_SCALE = 0.55F;
   private static final float ROLL_NOISE_AMPLITUDE = 0.6F;
   private static final float BODY_PITCH_NOISE_TIME_SCALE = 0.5F;
   private static final float BODY_PITCH_NOISE_AMPLITUDE = 0.5F;
   private static final float FLIGHT_BASE_ROTOR_SPEED = 40.0F;
   private static final float FLIGHT_THROTTLE_ROTOR_SPEED = 105.0F;
   private static final float FLIGHT_BOOST_ROTOR_SPEED = 45.0F;
   private static final double SIGNAL_FADE_START_DISTANCE_RATIO = 0.65;
   private static final float SIGNAL_WARNING_THRESHOLD = 0.35F;
   private static final double BATTERY_DRAIN_TICKS_PER_SECOND = 20.0;
   private static final float BATTERY_DRAIN_BASE_THROTTLE = 0.5F;
   private static final float BATTERY_WARNING_THRESHOLD = 0.2F;
   private static final float FAILSAFE_THROTTLE_LERP = 0.12F;
   private static final double FAILSAFE_VERTICAL_ACCELERATION = -0.042;
   private static final float FAILSAFE_ROLL_SPEED = 7.0F;
   private static final float FAILSAFE_ROLL_NOISE_TIME_SCALE = 0.4F;
   private static final float FAILSAFE_ROLL_NOISE_AMPLITUDE = 5.0F;
   private static final float FAILSAFE_TARGET_BODY_PITCH = 35.0F;
   private static final float FAILSAFE_BODY_PITCH_LERP = 0.06F;
   private static final float FAILSAFE_ROTOR_SPEED = 60.0F;
   private static final float CRASHED_THROTTLE_LERP = 0.3F;
   private static final double CRASHED_X_VELOCITY_DAMPING = 0.6;
   private static final double CRASHED_Z_VELOCITY_DAMPING = 0.6;
   private static final double CRASHED_VERTICAL_ACCELERATION = -0.06;
   private static final float MOUSE_FLIP_DOMINANCE_RATIO = 1.2F;
   private static final float MOUSE_FLIP_REMAINING_DELTA_SCALE = 0.35F;
   private static final float MOUSE_ROLL_DOMINANCE_RATIO = 1.2F;
   private static final float MOUSE_ROLL_REMAINING_DELTA_SCALE = 0.35F;
   private static final float MINIMUM_DRONE_PITCH = -89.0F;
   private static final float MAXIMUM_DRONE_PITCH = 89.0F;
   private static final float MAXIMUM_MOUSE_TRICK_SPEED = 42.0F;
   private static final float BASE_MOUSE_TRICK_SPEED = 19.0F;
   private static final float MOUSE_TRICK_SPEED_SCALE = 0.5F;
   private static final double MOTION_BASE_DRAG = 0.045;
   private static final double MOTION_SPEED_DRAG = 0.02;
   private static final double VERTICAL_VELOCITY_DAMPING = 0.9;
   private static final double MINIMUM_MOVEMENT_LENGTH = 1.0E-6;
   private static final double MAXIMUM_COLLISION_STEP_LENGTH = 0.22;
   private static final double ENTITY_COLLISION_BOUNDS_EXPANSION = 0.1;
   private static final double COLLISION_MIN_X_HALF_EXTENT = 0.21F;
   private static final double COLLISION_MIN_Y_HALF_EXTENT = 0.21F;
   private static final double COLLISION_MIN_Z_HALF_EXTENT = 0.21F;
   private static final double COLLISION_MAX_X_HALF_EXTENT = 0.21F;
   private static final double COLLISION_MAX_Y_HALF_EXTENT = 0.21F;
   private static final double COLLISION_MAX_Z_HALF_EXTENT = 0.21F;
   private static final double IMPACT_RAY_BACKWARD_DISTANCE = 1.5;
   private static final double IMPACT_RAY_FORWARD_DISTANCE = 2.5;
   private static final double IMPACT_FALLBACK_NORMAL_SCALE = -1.0;
   private static final double BLOCK_IMPACT_MINIMUM_DIRECTION_SPEED_SQUARED = 1.0E-4;
   private static final double BLOCK_IMPACT_FALLBACK_DIRECTION_Y = -1.0;
   private static final double BOUNCE_VELOCITY_SCALE = -0.2;
   private static final double BOUNCE_NORMAL_SCALE = 0.1;
   private static final double FLUID_CRASH_VELOCITY_SCALE = 0.15;
   private static final double ENTITY_IMPACT_MINIMUM_DIRECTION_SPEED_SQUARED = 1.0E-4;
   private static final double ENTITY_IMPACT_FALLBACK_DIRECTION_Y = -1.0;
   private static final double ENTITY_IMPACT_NORMAL_SCALE = -1.0;
   private static final double ENTITY_BOUNCE_NORMAL_SCALE = -1.0;
   private static final float GROUND_DUST_MINIMUM_THROTTLE = 0.3F;
   private static final double GROUND_DUST_PROBE_DISTANCE = 2.4;
   private static final double GROUND_DUST_MAXIMUM_HEIGHT = 2.2;
   private static final double GROUND_DUST_Y_OFFSET = 0.05;
   private static final double GROUND_DUST_HEIGHT_NORMALIZATION = 2.4;

   public static void toggleArmed() {
      if (STATE.phase == sg.FpvDroneState.Phase.FLY || STATE.phase == sg.FpvDroneState.Phase.LAUNCH) {
         STATE.armed = !STATE.armed;
         sg.FpvSoundController.playArmChange(STATE.armed);
      }
   }

   private static void onEntityCollision(Minecraft minecraft, Entity entity) {
      if (!STATE.armed && STATE.phase != sg.FpvDroneState.Phase.FAILSAFE) {
         bounceAndCrash(STATE.position, STATE.velocity.normalize().scale(ENTITY_BOUNCE_NORMAL_SCALE));
      } else {
         Vec3 impactPosition = entity.getBoundingBox().getCenter();
         STATE.explosionPosition = impactPosition;
         STATE.explosionDirection = STATE.velocity.lengthSqr() > ENTITY_IMPACT_MINIMUM_DIRECTION_SPEED_SQUARED ? STATE.velocity.normalize() : new Vec3(0.0, ENTITY_IMPACT_FALLBACK_DIRECTION_Y, 0.0);
         Vec3 incomingVelocity = STATE.velocity;
         STATE.velocity = Vec3.ZERO;
         STATE.setPhase(sg.FpvDroneState.Phase.EXPLODING);
         sg.FpvSoundController.requestFadeOut();
         sg.FpvDroneCameraController.beginExplosion(impactPosition, STATE.explosionDirection);
         sg.FpvExplosionEffects.spawnExplosion(minecraft.level, impactPosition, STATE.explosionDirection.scale(ENTITY_IMPACT_NORMAL_SCALE), incomingVelocity, null);
      }
   }

   public static void performFlip() {
      startTrick(sg.FpvDroneState.Trick.FLIP, isControlKeyDown(83) ? -1 : 1, KEYBOARD_FLIP_ANGULAR_SPEED);
   }

   private static void crashInFluid(Minecraft minecraft) {
      STATE.velocity = STATE.velocity.scale(FLUID_CRASH_VELOCITY_SCALE);
      sg.FpvSoundController.requestFadeOut();
      sg.FpvSoundController.playFizzle(STATE.position);
      sg.FpvExplosionEffects.spawnCrashSteam(STATE.position);
      STATE.setPhase(sg.FpvDroneState.Phase.CRASHED);
   }

   private static void onBlockCollision(Minecraft minecraft, Level level, Vec3 attemptedPosition) {
      Vec3 travelDirection = STATE.velocity.normalize();
      Vec3 rayStart = STATE.position.subtract(travelDirection.scale(IMPACT_RAY_BACKWARD_DISTANCE));
      Vec3 rayEnd = STATE.position.add(travelDirection.scale(IMPACT_RAY_FORWARD_DISTANCE));
      BlockHitResult hit = level.clip(
         new ClipContext(
            rayStart, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, minecraft.player
         )
      );
      Vec3 impactPosition = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : STATE.position;
      Vec3 impactNormal = hit.getType() == HitResult.Type.BLOCK
         ? Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i())
         : travelDirection.scale(IMPACT_FALLBACK_NORMAL_SCALE);
      if (!STATE.armed && STATE.phase != sg.FpvDroneState.Phase.FAILSAFE) {
         bounceAndCrash(impactPosition, impactNormal);
      } else {
         explodeAtBlock(minecraft, level, impactPosition, impactNormal, hit);
      }
   }

   public static double getHeightAboveGround(Level level, double maximumDistance) {
      Vec3 position = STATE.position;
      Vec3 rayEnd = position.add(0.0, -maximumDistance, 0.0);
      BlockHitResult hit = level.clip(
         new ClipContext(
            position, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, Minecraft.getInstance().player
         )
      );
      return hit.getType() == HitResult.Type.BLOCK
         ? position.y - hit.getLocation().y
         : maximumDistance;
   }

   public static boolean isPhysicalDroneInCurrentDimension() {
      if (isPhysicalPhase() && ownerDimension != null) {
         Minecraft minecraft = Minecraft.getInstance();
         return minecraft.level != null && ownerDimension.equals(minecraft.level.dimension());
      } else {
         return false;
      }
   }

   private static AABB getCollisionBounds(Vec3 position) {
      return new AABB(
         position.x - COLLISION_MIN_X_HALF_EXTENT,
         position.y - COLLISION_MIN_Y_HALF_EXTENT,
         position.z - COLLISION_MIN_Z_HALF_EXTENT,
         position.x + COLLISION_MAX_X_HALF_EXTENT,
         position.y + COLLISION_MAX_Y_HALF_EXTENT,
         position.z + COLLISION_MAX_Z_HALF_EXTENT
      );
   }

   private static void bounceAndCrash(Vec3 impactPosition, Vec3 impactNormal) {
      STATE.velocity = STATE.velocity.scale(BOUNCE_VELOCITY_SCALE).add(impactNormal.scale(BOUNCE_NORMAL_SCALE));
      STATE.throttle = 0.0F;
      STATE.setPhase(sg.FpvDroneState.Phase.CRASHED);
      sg.FpvSoundController.requestFadeOut();
      sg.FpvExplosionEffects.spawnCrashDust(STATE.position);
   }

   private static void tickFailsafe(Minecraft minecraft, LocalPlayer player) {
      tickTrick();
      STATE.throttle = sg.AnimationMath.clampedLerp(STATE.throttle, 0.0F, FAILSAFE_THROTTLE_LERP);
      STATE.velocity = STATE.velocity.add(0.0, FAILSAFE_VERTICAL_ACCELERATION, 0.0);
      STATE.roll = STATE.roll + (FAILSAFE_ROLL_SPEED + sg.AnimationMath.valueNoise(STATE.ageTicks * FAILSAFE_ROLL_NOISE_TIME_SCALE, 31) * FAILSAFE_ROLL_NOISE_AMPLITUDE);
      STATE.bodyPitch = sg.AnimationMath.clampedLerp(STATE.bodyPitch, FAILSAFE_TARGET_BODY_PITCH, FAILSAFE_BODY_PITCH_LERP);
      STATE.rotorPhase = STATE.rotorPhase + STATE.throttle * FAILSAFE_ROTOR_SPEED;
      moveAndCollide(minecraft, true);
   }

   private static void launch(Minecraft minecraft, LocalPlayer player) {
      if (!player.isSleeping() && !player.isSpectator() && !player.isDeadOrDying()) {
         STATE.reset();
         ownerUuid = player.getUUID();
         trickCooldownTicks = 0;
         pendingPitchDelta = 0.0F;
         pendingYawDelta = 0.0F;
         ownerLevel = minecraft.level;
         ownerDimension = minecraft.level.dimension();
         Vec3 eyePosition = player.getEyePosition();
         Vec3 lookDirection = player.getLookAngle();
         STATE.position = eyePosition.add(lookDirection.scale(LAUNCH_EYE_FORWARD_OFFSET));
         STATE.previousPosition = STATE.position;
         STATE.velocity = lookDirection.scale(LAUNCH_FORWARD_VELOCITY);
         STATE.yaw = player.getYRot();
         STATE.previousYaw = STATE.yaw;
         STATE.pitch = sg.AnimationMath.clamp(player.getXRot() * LAUNCH_PITCH_SCALE, MINIMUM_LAUNCH_PITCH, MAXIMUM_LAUNCH_PITCH);
         STATE.previousPitch = STATE.pitch;
         STATE.armed = sg.FpvDroneSettings.get().armedByDefault;
         STATE.previousCameraType = minecraft.options.getCameraType();
         minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
         minecraft.gameRenderer.resetFirstPersonEntry();
         STATE.setPhase(sg.FpvDroneState.Phase.LAUNCH);
         sg.FpvDroneCameraController.onLaunch(player);
         sg.FpvSoundController.start();
         if (STATE.armed) {
            sg.FpvSoundController.playArmChange(true);
         }
      }
   }

   private static void moveAndCollide(Minecraft minecraft, boolean detectImpact) {
      Level level = minecraft.level;
      double speed = STATE.velocity.length();
      double drag = MOTION_BASE_DRAG + MOTION_SPEED_DRAG * speed;
      STATE.velocity = STATE.velocity.scale(Math.max(0.0, 1.0 - drag));
      if (STATE.phase == sg.FpvDroneState.Phase.LAUNCH || STATE.phase == sg.FpvDroneState.Phase.FLY) {
         STATE.velocity = STATE.velocity.add(0.0, 0.0, 0.0);
         STATE.velocity = new Vec3(STATE.velocity.x, STATE.velocity.y * VERTICAL_VELOCITY_DAMPING, STATE.velocity.z);
      }

      Vec3 movement = STATE.velocity.add(STATE.trickMotionOffset);
      double movementLength = movement.length();
      if (!(movementLength < MINIMUM_MOVEMENT_LENGTH)) {
         if (!detectImpact) {
            Vec3 nextPosition = STATE.position.add(movement);
            if (!level.noCollision(getCollisionBounds(nextPosition))) {
               STATE.velocity = Vec3.ZERO;
            } else {
               STATE.position = nextPosition;
            }
         } else {
            int stepCount = Math.max(1, (int)Math.ceil(movementLength / MAXIMUM_COLLISION_STEP_LENGTH));
            Vec3 step = movement.scale(1.0 / stepCount);

            for (int stepIndex = 0; stepIndex < stepCount; stepIndex++) {
               Vec3 candidatePosition = STATE.position.add(step);
               if (!level.noCollision(getCollisionBounds(candidatePosition))) {
                  onBlockCollision(minecraft, level, candidatePosition);
                  return;
               }

               STATE.position = candidatePosition;
               BlockPos blockPosition = BlockPos.containing(STATE.position);
               if (!level.getFluidState(blockPosition).isEmpty()) {
                  crashInFluid(minecraft);
                  return;
               }

               if (isPhysicalForCurrentPlayer() && STATE.phase != sg.FpvDroneState.Phase.CRASHED) {
                  List<Entity> entities = level.getEntities(
                     minecraft.player,
                     getCollisionBounds(STATE.position).inflate(ENTITY_COLLISION_BOUNDS_EXPANSION),
                     candidateEntity -> candidateEntity.isAlive() && !candidateEntity.isSpectator() && candidateEntity.isPickable()
                  );
                  if (!entities.isEmpty()) {
                     onEntityCollision(minecraft, entities.get(0));
                     return;
                  }
               }
            }
         }
      }
   }

   private static void tickDetachedTransitions() {
      if (STATE.phase == sg.FpvDroneState.Phase.EXPLODING || STATE.phase == sg.FpvDroneState.Phase.RETURNING) {
         STATE.capturePreviousState();
         STATE.ageTicks++;
         STATE.phaseTicks++;
         if (STATE.phase == sg.FpvDroneState.Phase.EXPLODING) {
            tickExplosion();
         } else {
            tickReturn();
         }

         sg.FpvSoundController.update(STATE);
      }
   }

   private static void restoreCameraType(Minecraft minecraft) {
      if (STATE.previousCameraType != null) {
         minecraft.options.setCameraType(STATE.previousCameraType);
         minecraft.gameRenderer.resetFirstPersonEntry();
         STATE.previousCameraType = null;
      }
   }

   public static void tick(Minecraft minecraft) {
      if (STATE.phase != sg.FpvDroneState.Phase.OFF) {
         if (!isOwnedByCurrentPlayer()) {
            tickDetachedTransitions();
         } else {
            LocalPlayer player = minecraft.player;
            if (player != null
               && minecraft.level != null
               && minecraft.level == ownerLevel
               && !player.isDeadOrDying()
               && !player.isRemoved()) {
               STATE.capturePreviousState();
               STATE.ageTicks++;
               STATE.phaseTicks++;
               suppressPlayerActions(minecraft);
               switch (STATE.phase) {
                  case FLY:
                     tickFlight(minecraft, player);
                     break;
                  case FAILSAFE:
                     tickFailsafe(minecraft, player);
                     break;
                  case CRASHED:
                     tickCrashed(minecraft);
                     break;
                  case LAUNCH:
                     tickLaunch(minecraft, player);
                     break;
                  case EXPLODING:
                     tickExplosion();
                     break;
                  case RETURNING:
                     tickReturn();
               }

               checkVoidImpact(minecraft);
               sg.FpvSoundController.update(STATE);
            } else {
               stopImmediately();
            }
         }
      }
   }

   public static boolean isOwnedByCurrentPlayer() {
      if (STATE.phase != sg.FpvDroneState.Phase.OFF && ownerUuid != null) {
         LocalPlayer player = Minecraft.getInstance().player;
         return player != null && ownerUuid.equals(player.getUUID());
      } else {
         return false;
      }
   }

   private static void showFlightStatistics(Minecraft minecraft) {
      if (isOwnedByCurrentPlayer() && minecraft.gui != null && STATE.ageTicks >= 40) {
         int flightSeconds = STATE.ageTicks / 20;
         int maximumSpeedKmh = (int)Math.round(STATE.maximumSpeed * STATISTICS_TICKS_PER_SECOND * STATISTICS_METERS_PER_SECOND_TO_KMH);
         minecraft.gui
            .setOverlayMessage(
               Component.literal(String.format(FLIGHT_STATISTICS_FORMAT, flightSeconds / 60, flightSeconds % 60, (int)STATE.travelledDistance, maximumSpeedKmh)),
               false
            );
      }
   }

   private static void explodeAtBlock(
      Minecraft minecraft,
      Level level,
      Vec3 impactPosition,
      Vec3 impactNormal,
      BlockHitResult hit
   ) {
      STATE.explosionPosition = impactPosition;
      STATE.explosionDirection = STATE.velocity.lengthSqr() > BLOCK_IMPACT_MINIMUM_DIRECTION_SPEED_SQUARED ? STATE.velocity.normalize() : new Vec3(0.0, BLOCK_IMPACT_FALLBACK_DIRECTION_Y, 0.0);
      Vec3 incomingVelocity = STATE.velocity;
      STATE.velocity = Vec3.ZERO;
      STATE.setPhase(sg.FpvDroneState.Phase.EXPLODING);
      sg.FpvSoundController.requestFadeOut();
      sg.FpvDroneCameraController.beginExplosion(impactPosition, STATE.explosionDirection);
      sg.FpvExplosionEffects.spawnExplosion(level, impactPosition, impactNormal, incomingVelocity, hit);
   }

   private static void applyMouseInput(Minecraft minecraft) {
      float yawDelta = pendingYawDelta;
      float pitchDelta = pendingPitchDelta;
      pendingYawDelta = 0.0F;
      pendingPitchDelta = 0.0F;
      if (minecraft.screen == null) {
         sg.FpvDroneSettings settings = sg.FpvDroneSettings.get();
         float threshold = (float)settings.mouseTrickThreshold;
         if (settings.mouseTricksEnabled && STATE.phase == sg.FpvDroneState.Phase.FLY && STATE.trick == sg.FpvDroneState.Trick.NONE && trickCooldownTicks == 0) {
            float absoluteYawDelta = Math.abs(yawDelta);
            float absolutePitchDelta = Math.abs(pitchDelta);
            if (absolutePitchDelta >= threshold && absolutePitchDelta >= absoluteYawDelta * MOUSE_FLIP_DOMINANCE_RATIO) {
               startTrick(
                  sg.FpvDroneState.Trick.FLIP, pitchDelta > 0.0F ? 1 : -1, getMouseTrickSpeed(absolutePitchDelta, threshold)
               );
               pitchDelta = Math.signum(pitchDelta) * Math.min(absolutePitchDelta, threshold * MOUSE_FLIP_REMAINING_DELTA_SCALE);
            } else if (absoluteYawDelta >= threshold && absoluteYawDelta >= absolutePitchDelta * MOUSE_ROLL_DOMINANCE_RATIO) {
               startTrick(
                  sg.FpvDroneState.Trick.ROLL, yawDelta > 0.0F ? 1 : -1, getMouseTrickSpeed(absoluteYawDelta, threshold)
               );
               yawDelta = Math.signum(yawDelta) * Math.min(absoluteYawDelta, threshold * MOUSE_ROLL_REMAINING_DELTA_SCALE);
            }
         }

         STATE.yaw += yawDelta;
         STATE.pitch = sg.AnimationMath.clamp(STATE.pitch + pitchDelta, MINIMUM_DRONE_PITCH, MAXIMUM_DRONE_PITCH);
      }
   }

   private static void tickExplosion() {
      if (STATE.phaseTicks >= 56) {
         beginReturn();
      }
   }

   public static boolean isOwnedByAnotherPlayer() {
      return STATE.phase != sg.FpvDroneState.Phase.OFF && !isOwnedByCurrentPlayer();
   }

   private static void tickReturn() {
      if (STATE.phaseTicks >= 14) {
         finishReturn();
      }
   }

   private static boolean isControlKeyDown(int keyCode) {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.screen == null && GLFW.glfwGetKey(minecraft.getWindow().getWindow(), keyCode) == 1;
   }

   public static boolean isCameraOwner() {
      return isOwnedByCurrentPlayer();
   }

   public static void spawnGroundDust(Minecraft minecraft) {
      if (STATE.phase == sg.FpvDroneState.Phase.FLY || STATE.phase == sg.FpvDroneState.Phase.LAUNCH) {
         if (!(STATE.throttle < GROUND_DUST_MINIMUM_THROTTLE)) {
            double heightAboveGround = getHeightAboveGround(minecraft.level, GROUND_DUST_PROBE_DISTANCE);
            if (!(heightAboveGround >= GROUND_DUST_MAXIMUM_HEIGHT)) {
               sg.ExplosionParticleSystem.emitDroneDust(STATE.position.add(0.0, -heightAboveGround + GROUND_DUST_Y_OFFSET, 0.0), STATE.throttle, (float)(1.0 - heightAboveGround / GROUND_DUST_HEIGHT_NORMALIZATION));
            }
         }
      }
   }

   private static void beginReturn() {
      STATE.setPhase(sg.FpvDroneState.Phase.RETURNING);
      sg.FpvDroneCameraController.resetReturnTransition();
   }

   public static void finishReturn() {
      Minecraft minecraft = Minecraft.getInstance();
      sg.FpvSoundController.stop();
      restoreCameraType(minecraft);
      showFlightStatistics(minecraft);
      STATE.reset();
      ownerUuid = null;
      ownerDimension = null;
      sg.FpvDroneCameraController.reset();
   }

   public static void tickRemoteVisuals() {
      if (!isOwnedByCurrentPlayer() && isPhysicalPhase()) {
         STATE.capturePreviousState();
         STATE.ageTicks++;
         STATE.rotorPhase = STATE.rotorPhase + (REMOTE_BASE_ROTOR_SPEED + STATE.throttle * REMOTE_THROTTLE_ROTOR_SPEED);
      }
   }

   public static void stopImmediately() {
      if (STATE.phase != sg.FpvDroneState.Phase.OFF) {
         Minecraft minecraft = Minecraft.getInstance();
         restoreCameraType(minecraft);
         sg.FpvSoundController.stop();
         STATE.reset();
         ownerUuid = null;
         ownerDimension = null;
         sg.FpvDroneCameraController.reset();
      }
   }

   private static float getMouseTrickSpeed(float gestureMagnitude, float threshold) {
      return Math.min(MAXIMUM_MOUSE_TRICK_SPEED, BASE_MOUSE_TRICK_SPEED + (gestureMagnitude - threshold) * MOUSE_TRICK_SPEED_SCALE);
   }

   private static boolean isPhysicalPhase() {
      return STATE.phase == sg.FpvDroneState.Phase.LAUNCH
         || STATE.phase == sg.FpvDroneState.Phase.FLY
         || STATE.phase == sg.FpvDroneState.Phase.FAILSAFE
         || STATE.phase == sg.FpvDroneState.Phase.CRASHED;
   }

   public static void toggleFlight() {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && minecraft.level != null) {
         if (!isOwnedByAnotherPlayer()) {
            switch (STATE.phase) {
               case OFF:
                  launch(minecraft, player);
                  break;
               case FLY:
               case FAILSAFE:
               case CRASHED:
                  requestRecall();
            }
         }
      }
   }

   private static boolean isKeyDown(long window, int keyCode) {
      return GLFW.glfwGetKey(window, keyCode) == 1;
   }

   private static void tickLaunch(Minecraft minecraft, LocalPlayer player) {
      applyMouseInput(minecraft);
      if (STATE.phaseTicks <= 8) {
         STATE.velocity = STATE.velocity.add(0.0, LAUNCH_VERTICAL_ACCELERATION, 0.0);
      }

      STATE.throttle = sg.AnimationMath.clampedLerp(STATE.throttle, LAUNCH_TARGET_THROTTLE, LAUNCH_THROTTLE_LERP);
      moveAndCollide(minecraft, true);
      if (STATE.phaseTicks >= 10) {
         STATE.setPhase(sg.FpvDroneState.Phase.FLY);
      }
   }

   private static void tickTrick() {
      STATE.trickMotionOffset = Vec3.ZERO;
      if (STATE.trick == sg.FpvDroneState.Trick.NONE) {
         STATE.trickRoll = 0.0F;
         STATE.trickPitch = 0.0F;
         if (trickCooldownTicks > 0) {
            trickCooldownTicks--;
         }
      } else {
         STATE.trickTicks++;
         float angle = Math.abs(STATE.trick == sg.FpvDroneState.Trick.ROLL ? STATE.trickRoll : STATE.trickPitch);
         STATE.trickAngularSpeed = Math.max(MINIMUM_TRICK_ANGULAR_SPEED, STATE.trickAngularSpeed * TRICK_ANGULAR_SPEED_DECAY);
         float remainingAngle = FULL_TRICK_ROTATION_DEGREES - angle;
         if (remainingAngle < TRICK_SLOWDOWN_ANGLE) {
            STATE.trickAngularSpeed = Math.min(STATE.trickAngularSpeed, Math.max(MINIMUM_TRICK_FINAL_SPEED, TRICK_FINAL_SPEED_BASE + remainingAngle * TRICK_FINAL_SPEED_ANGLE_WEIGHT));
         }

         float nextAngle = Math.min(MAXIMUM_TRICK_ROTATION_DEGREES, angle + STATE.trickAngularSpeed);
         double previousRadians = Math.toRadians(angle);
         double nextRadians = Math.toRadians(nextAngle);
         if (STATE.trick == sg.FpvDroneState.Trick.FLIP) {
            double flipRadius = FLIP_MOTION_RADIUS;
            double flipVerticalOffset = flipRadius * (Math.sin(nextRadians) - Math.sin(previousRadians));
            double flipForwardOffset = flipRadius
               * FLIP_FORWARD_MOTION_SCALE
               * (Math.cos(previousRadians) - Math.cos(nextRadians))
               * STATE.trickDirection;
            STATE.trickMotionOffset = new Vec3(0.0, flipVerticalOffset, 0.0).add(STATE.horizontalForward().scale(flipForwardOffset));
         } else {
            double rollRadius = ROLL_MOTION_RADIUS;
            double rollVerticalOffset = rollRadius * (Math.sin(nextRadians) - Math.sin(previousRadians));
            double rollStrafeOffset = rollRadius
               * ROLL_STRAFE_MOTION_SCALE
               * (Math.cos(previousRadians) - Math.cos(nextRadians))
               * STATE.trickDirection;
            STATE.trickMotionOffset = new Vec3(0.0, rollVerticalOffset, 0.0).add(STATE.horizontalRight().scale(rollStrafeOffset));
         }

         STATE.throttle = Math.max(STATE.throttle, MINIMUM_TRICK_THROTTLE);
         boolean completed = nextAngle >= COMPLETED_TRICK_ROTATION_DEGREES || STATE.trickTicks > 45;
         float visualAngle = completed ? 0.0F : nextAngle * STATE.trickDirection;
         if (STATE.trick == sg.FpvDroneState.Trick.ROLL) {
            STATE.trickRoll = visualAngle;
         } else {
            STATE.trickPitch = visualAngle;
         }

         if (completed) {
            STATE.trick = sg.FpvDroneState.Trick.NONE;
            trickCooldownTicks = 8;
            sg.FpvDroneCameraController.addImpactPulse(TRICK_END_CAMERA_PULSE);
            sg.CameraShake.addTrauma(TRICK_END_CAMERA_TRAUMA);
         }
      }
   }

   private FpvDroneController() {
   }

   private static void tickFlight(Minecraft minecraft, LocalPlayer player) {
      sg.FpvDroneSettings settings = sg.FpvDroneSettings.get();
      applyMouseInput(minecraft);
      boolean screenOpen = minecraft.screen != null;
      long window = minecraft.getWindow().getWindow();
      boolean forward = !screenOpen && isKeyDown(window, 87);
      boolean backward = !screenOpen && isKeyDown(window, 83);
      boolean left = !screenOpen && isKeyDown(window, 65);
      boolean right = !screenOpen && isKeyDown(window, 68);
      boolean up = !screenOpen && isKeyDown(window, 32);
      boolean down = !screenOpen && isKeyDown(window, 340);
      boolean boostPressed = !screenOpen && settings.boostEnabled && isKeyDown(window, 341);
      double batteryMultiplier = settings.batteryEnabled ? BATTERY_MINIMUM_ACCELERATION_SCALE + BATTERY_ACCELERATION_RANGE_SCALE * sg.AnimationMath.clampUnit(STATE.batteryCharge * BATTERY_ACCELERATION_CHARGE_SCALE) : 1.0;
      float boostRampStep = (float)(1.0 / Math.max(1.0, settings.boostRampSeconds * BOOST_RAMP_TICKS_PER_SECOND));
      STATE.boost = sg.AnimationMath.clampUnit(
         STATE.boost + (boostPressed && forward ? boostRampStep : -boostRampStep * BOOST_RELEASE_RATE)
      );
      double boostSpeed = settings.boostSpeedKmh / BOOST_KMH_PER_BLOCK_PER_TICK;
      double boostAcceleration = boostSpeed * (BOOST_BASE_DRAG + BOOST_SPEED_DRAG * boostSpeed);
      double boostMultiplier = 1.0 + Math.max(0.0, boostAcceleration / settings.forwardAcceleration - 1.0) * STATE.boost;
      Vec3 acceleration = Vec3.ZERO;
      float targetThrottle = IDLE_TARGET_THROTTLE;
      if (forward) {
         acceleration = acceleration.add(
            STATE.forward().scale(settings.forwardAcceleration * batteryMultiplier * boostMultiplier)
         );
         targetThrottle = 1.0F;
      }

      if (backward) {
         acceleration = acceleration.add(
            STATE.forward().scale(-settings.forwardAcceleration * settings.backwardAccelerationMultiplier * batteryMultiplier)
         );
         targetThrottle = Math.max(targetThrottle, REVERSE_TARGET_THROTTLE);
      }

      float strafeInput = 0.0F;
      if (left) {
         strafeInput--;
      }

      if (right) {
         strafeInput++;
      }

      if (strafeInput != 0.0F) {
         acceleration = acceleration.add(
            STATE.horizontalRight().scale(strafeInput * settings.strafeAcceleration * batteryMultiplier)
         );
         targetThrottle = Math.max(targetThrottle, STRAFE_TARGET_THROTTLE);
      }

      if (up) {
         acceleration = acceleration.add(0.0, settings.verticalAcceleration * batteryMultiplier, 0.0);
         targetThrottle = 1.0F;
      }

      if (down) {
         acceleration = acceleration.add(0.0, -settings.verticalAcceleration * DESCENT_ACCELERATION_SCALE, 0.0);
         targetThrottle = Math.max(targetThrottle, DESCENT_TARGET_THROTTLE);
      }

      STATE.throttle = sg.AnimationMath.clampedLerp(STATE.throttle, sg.AnimationMath.clampUnit(targetThrottle + STATE.boost * BOOST_THROTTLE_INCREMENT), FLIGHT_THROTTLE_LERP);
      STATE.velocity = STATE.velocity.add(acceleration);
      Vec3 horizontalAcceleration = new Vec3(acceleration.x, 0.0, acceleration.z);
      Vec3 forwardDirection = STATE.horizontalForward();
      Vec3 rightDirection = STATE.horizontalRight();
      double verticalAngleReference = BODY_ANGLE_VERTICAL_REFERENCE;
      float maximumPitch = BASE_MAXIMUM_BODY_PITCH + STATE.boost * BOOST_MAXIMUM_BODY_PITCH;
      float targetPitch = sg.AnimationMath.clamp(
         (float)Math.toDegrees(Math.atan2(horizontalAcceleration.dot(forwardDirection), verticalAngleReference)) * FORWARD_BODY_PITCH_SCALE,
         -maximumPitch,
         maximumPitch
      );
      float strafeRoll = sg.AnimationMath.clamp(
         (float)Math.toDegrees(Math.atan2(horizontalAcceleration.dot(rightDirection), verticalAngleReference)) * STRAFE_BODY_ROLL_SCALE,
         -maximumPitch * NEGATIVE_STRAFE_ROLL_LIMIT_SCALE,
         maximumPitch * POSITIVE_STRAFE_ROLL_LIMIT_SCALE
      );
      float yawDelta = sg.AnimationMath.wrapDegrees(STATE.yaw - STATE.previousYaw);
      STATE.smoothedYawRate = sg.AnimationMath.clampedLerp(STATE.smoothedYawRate, yawDelta, YAW_RATE_LERP);
      float maximumBank = (float)settings.maxBankAngle + STATE.boost * BOOST_BANK_ANGLE_INCREMENT;
      float targetRoll = sg.AnimationMath.clamp(
         STATE.smoothedYawRate * YAW_RATE_BANK_MULTIPLIER + strafeRoll, -maximumBank, maximumBank
      );
      STATE.rollVelocity = STATE.rollVelocity * ROLL_VELOCITY_DAMPING + sg.AnimationMath.wrapDegrees(targetRoll - STATE.roll) * ROLL_RESPONSE_SCALE;
      STATE.roll = STATE.roll + STATE.rollVelocity;
      tickTrick();
      float targetBodyPitch = targetPitch + STATE.pitch * CAMERA_PITCH_BODY_WEIGHT + (float)sg.AnimationMath.clamp(STATE.velocity.y * VERTICAL_VELOCITY_PITCH_SCALE, MINIMUM_VERTICAL_BODY_PITCH, MAXIMUM_VERTICAL_BODY_PITCH);
      STATE.bodyPitchVelocity = STATE.bodyPitchVelocity * BODY_PITCH_VELOCITY_DAMPING + (targetBodyPitch - STATE.bodyPitch) * BODY_PITCH_RESPONSE_SCALE;
      STATE.bodyPitch = STATE.bodyPitch + STATE.bodyPitchVelocity;
      float noiseStrength = NOISE_BASE_STRENGTH + STATE.throttle;
      STATE.roll = STATE.roll + sg.AnimationMath.fractalNoise(STATE.ageTicks * ROLL_NOISE_TIME_SCALE, 11) * ROLL_NOISE_AMPLITUDE * noiseStrength;
      STATE.bodyPitch = STATE.bodyPitch + sg.AnimationMath.fractalNoise(STATE.ageTicks * BODY_PITCH_NOISE_TIME_SCALE, 23) * BODY_PITCH_NOISE_AMPLITUDE * noiseStrength;
      moveAndCollide(minecraft, true);
      STATE.rotorPhase = STATE.rotorPhase + (FLIGHT_BASE_ROTOR_SPEED + STATE.throttle * FLIGHT_THROTTLE_ROTOR_SPEED + STATE.boost * FLIGHT_BOOST_ROTOR_SPEED);
      double speed = STATE.speed();
      STATE.travelledDistance += speed;
      if (speed > STATE.maximumSpeed) {
         STATE.maximumSpeed = speed;
      }

      double distanceFromPlayer = player.getEyePosition().distanceTo(STATE.position);
      double maximumSignalDistance = settings.maxSignalDistance;
      STATE.signalStrength = 1.0F - sg.AnimationMath.smoothstep((float)(maximumSignalDistance * SIGNAL_FADE_START_DISTANCE_RATIO), (float)maximumSignalDistance, (float)distanceFromPlayer);
      if (distanceFromPlayer > maximumSignalDistance) {
         enterFailsafe();
      } else {
         if (STATE.signalStrength < SIGNAL_WARNING_THRESHOLD && STATE.ageTicks % 20 == 0) {
            sg.FpvSoundController.playWarning();
         }

         if (settings.batteryEnabled) {
            STATE.batteryCharge = STATE.batteryCharge - (float)(1.0 / (settings.batterySeconds * BATTERY_DRAIN_TICKS_PER_SECOND)) * (BATTERY_DRAIN_BASE_THROTTLE + STATE.throttle);
            if (STATE.batteryCharge <= 0.0F) {
               enterFailsafe();
               return;
            }

            if (STATE.batteryCharge < BATTERY_WARNING_THRESHOLD && STATE.ageTicks % 30 == 0) {
               sg.FpvSoundController.playWarning();
            }
         }
      }
   }

   private static void startTrick(sg.FpvDroneState.Trick trick, int direction, float angularSpeed) {
      if (STATE.phase == sg.FpvDroneState.Phase.FLY && STATE.trick == sg.FpvDroneState.Trick.NONE && trickCooldownTicks <= 0) {
         STATE.trick = trick;
         STATE.trickDirection = direction;
         STATE.trickTicks = 0;
         STATE.trickAngularSpeed = angularSpeed;
         sg.FpvDroneCameraController.addImpactPulse(TRICK_START_CAMERA_PULSE);
      }
   }

   private static void suppressPlayerActions(Minecraft minecraft) {
      KeyMapping[] actionKeys = new KeyMapping[]{
         minecraft.options.keyAttack,
         minecraft.options.keyUse,
         minecraft.options.keyDrop,
         minecraft.options.keyPickItem,
         minecraft.options.keySwapOffhand
      };

      for (KeyMapping key : actionKeys) {
         key.setDown(false);

         while (key.consumeClick()) {
         }
      }
   }

   public static void addMouseInput(double deltaX, double deltaY) {
      Minecraft minecraft = Minecraft.getInstance();
      if (STATE.phase == sg.FpvDroneState.Phase.FLY || STATE.phase == sg.FpvDroneState.Phase.LAUNCH) {
         double sensitivity = minecraft.options.sensitivity().get() * MOUSE_SENSITIVITY_BASE_SCALE + MOUSE_SENSITIVITY_OFFSET;
         double sensitivityScale = sensitivity
            * sensitivity
            * sensitivity
            * MOUSE_SENSITIVITY_CUBIC_SCALE
            * MOUSE_ROTATION_GAIN
            * sg.FpvDroneSettings.get().mouseSensitivityMultiplier;
         pendingYawDelta += (float)(deltaX * sensitivityScale);
         pendingPitchDelta = pendingPitchDelta + (float)(deltaY * sensitivityScale) * (sg.FpvDroneSettings.get().invertPitch ? INVERTED_PITCH_MULTIPLIER : 1.0F);
      }
   }

   public static boolean isPhysicalForCurrentPlayer() {
      return isOwnedByCurrentPlayer() && isPhysicalPhase();
   }

   private static void checkVoidImpact(Minecraft minecraft) {
      if (isPhysicalForCurrentPlayer() && minecraft.level != null) {
         if (!(STATE.position.y >= minecraft.level.getMinY())) {
            STATE.explosionPosition = STATE.position;
            STATE.explosionDirection = STATE.velocity.lengthSqr() > VOID_DIRECTION_MINIMUM_SPEED_SQUARED ? STATE.velocity.normalize() : new Vec3(0.0, VOID_FALLBACK_DIRECTION_Y, 0.0);
            Vec3 incomingVelocity = STATE.velocity;
            STATE.velocity = Vec3.ZERO;
            STATE.setPhase(sg.FpvDroneState.Phase.EXPLODING);
            sg.FpvSoundController.requestFadeOut();
            sg.FpvDroneCameraController.beginExplosion(STATE.explosionPosition, STATE.explosionDirection);
            sg.FpvExplosionEffects.spawnExplosion(minecraft.level, STATE.explosionPosition, new Vec3(0.0, 1.0, 0.0), incomingVelocity, null);
         }
      }
   }

   public static void requestRecall() {
      if (STATE.phase != sg.FpvDroneState.Phase.OFF) {
         sg.FpvSoundController.requestFadeOut();
         sg.FpvSoundController.playRecall();
         beginReturn();
      }
   }

   public static boolean isInputOwner() {
      return isOwnedByCurrentPlayer();
   }

   private static void enterFailsafe() {
      STATE.setPhase(sg.FpvDroneState.Phase.FAILSAFE);
      STATE.signalStrength = 0.0F;
      sg.FpvSoundController.playFailsafeWarning();
   }

   public static void performRoll() {
      startTrick(sg.FpvDroneState.Trick.ROLL, isControlKeyDown(65) ? -1 : 1, KEYBOARD_ROLL_ANGULAR_SPEED);
   }

   private static void tickCrashed(Minecraft minecraft) {
      STATE.throttle = sg.AnimationMath.clampedLerp(STATE.throttle, 0.0F, CRASHED_THROTTLE_LERP);
      STATE.velocity = STATE.velocity.multiply(CRASHED_X_VELOCITY_DAMPING, 1.0, CRASHED_Z_VELOCITY_DAMPING).add(0.0, CRASHED_VERTICAL_ACCELERATION, 0.0);
      moveAndCollide(minecraft, false);
      if (STATE.phaseTicks > 30) {
         requestRecall();
      }
   }
}
