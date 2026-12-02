package sg;

import britva.client.api.MinecraftAccess;
import britva.client.util.movement.FallPrediction;
import britva.client.util.rotation.RotationController;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;

public final class AuraCombatHelpers implements MinecraftAccess {
   private static final double CLOSEST_POINT_YAW_OFFSET = 90.0;
   private static final double VISIBILITY_GRID_EIGHTH = 0.125;
   private static final double VISIBILITY_GRID_QUARTER = 0.25;
   private static final double VISIBILITY_GRID_THREE_EIGHTHS = 0.375;
   private static final double VISIBILITY_GRID_HALF = 0.5;
   private static final double VISIBILITY_GRID_FIVE_EIGHTHS = 0.625;
   private static final double VISIBILITY_GRID_THREE_QUARTERS = 0.75;
   private static final double VISIBILITY_GRID_SEVEN_EIGHTHS = 0.875;
   private static final double VISIBILITY_ENDPOINT_MARGIN = 0.05000000993895991;
   private static final double LANDING_ATTACK_RANGE = 3.0;
   private static final float ATTACK_STRENGTH_PARTIAL_TICK = 0.5F;
   private static final float LANDING_ATTACK_STRENGTH_THRESHOLD = 0.7F;
   private static final double PREDICTED_GRAVITY = 0.08000000049877275;
   private static final double PREDICTED_VERTICAL_DRAG = 0.9799995837206814;
   private static final double LANDING_COLLISION_EPSILON = 0.010000001417203743;
   private static final double BOX_X_CENTER_SCALE = 0.5;
   private static final double BOX_Z_CENTER_SCALE = 0.5;
   private static final double MACE_ORIGIN_DISTANCE = 3.0;
   private static final double MACE_POINT_DISTANCE_CAP = 3.0;
   private static final double MACE_EYE_DISTANCE = 3.0;
   private static final double AIM_HEIGHT_DISTANCE_RANGE = 3.0;
   private static final double AIM_GRID_EIGHTH = 0.125;
   private static final double AIM_GRID_QUARTER = 0.25;
   private static final double AIM_GRID_THREE_EIGHTHS = 0.375;
   private static final double AIM_GRID_HALF = 0.5;
   private static final double AIM_GRID_FIVE_EIGHTHS = 0.625;
   private static final double AIM_GRID_THREE_QUARTERS = 0.75;
   private static final double AIM_GRID_SEVEN_EIGHTHS = 0.875;
   private static final double AIM_RANGE_MARGIN = 0.20000001551382535;
   private static final double CANDIDATE_RAY_EPSILON = 0.010000001417203743;
   private static final double CANDIDATE_YAW_OFFSET = 90.0;
   private static final float ANGLE_SNAP_THRESHOLD = 0.5F;
   private static final float SENSITIVITY_SNAP_THRESHOLD = 0.5F;

   private AuraCombatHelpers() {
   }

   public static boolean rayHitsTarget(
      float yaw, float pitch, double range, Entity target, boolean ignoreWalls
   ) {
      return mc.player != null && mc.level != null
         ? rayHitsTarget(mc.player.getEyePosition(), yaw, pitch, range, target, ignoreWalls)
         : false;
   }

   public static boolean willLandNextTick() {
      if (mc.player != null && mc.level != null) {
         double nextVelocityY = (mc.player.getDeltaMovement().y - PREDICTED_GRAVITY) * PREDICTED_VERTICAL_DRAG;
         if (nextVelocityY >= 0.0) {
            return false;
         }

         AABB nextBounds = mc.player.getBoundingBox().move(0.0, nextVelocityY, 0.0);
         AABB landingProbe = new AABB(
            nextBounds.minX,
            nextBounds.minY - LANDING_COLLISION_EPSILON,
            nextBounds.minZ,
            nextBounds.maxX,
            nextBounds.minY,
            nextBounds.maxZ
         );
         return !mc.level.noCollision(mc.player, landingProbe);
      } else {
         return false;
      }
   }

   public static boolean shouldWaitForLanding(int attackTicks, LivingEntity target, boolean falling) {
      return !falling
            && attackTicks >= 7
            && canReachClosestPoint(target, LANDING_ATTACK_RANGE)
            && mc.player != null
            && mc.player.getAttackStrengthScale(ATTACK_STRENGTH_PARTIAL_TICK) > LANDING_ATTACK_STRENGTH_THRESHOLD
         ? willLandNextTick()
         : false;
   }

   public static boolean canCriticalHit() {
      return mc.player != null && mc.level != null
         ? !mc.player.hasEffect(MobEffects.LEVITATION)
            && !mc.player.hasEffect(MobEffects.BLINDNESS)
            && !mc.player.isInWater()
            && !mc.player.isInLava()
            && !mc.player.getAbilities().flying
            && !mc.player.isFallFlying()
            && !mc.player.onClimbable()
            && !mc.player.isPassenger()
         : false;
   }

   public static float interpolateAngle(float current, float target, float factor) {
      float clampedFactor = Mth.clamp(factor, 0.0F, 1.0F);
      float delta = Mth.wrapDegrees(target - current);
      if (Math.abs(delta) < ANGLE_SNAP_THRESHOLD) {
         return target;
      }

      float interpolated = Mth.wrapDegrees(current + delta * clampedFactor);
      float snapped = RotationController.snapToSensitivity(current, interpolated);
      float remaining = Mth.wrapDegrees(target - snapped);
      return Math.abs(remaining) < SENSITIVITY_SNAP_THRESHOLD ? target : snapped;
   }

   public static boolean rayHitsTarget(
      Vec3 origin,
      float yaw,
      float pitch,
      double range,
      Entity target,
      boolean ignoreWalls
   ) {
      if (mc.player != null && mc.level != null) {
         Vec3 ray = Vec3.directionFromRotation(pitch, yaw).scale(range);
         AABB bounds = target.getBoundingBox();
         Optional<Vec3> hit = bounds.contains(origin)
            ? Optional.of(origin)
            : bounds.clip(origin, origin.add(ray));
         return hit.filter(
               hitPosition -> ignoreWalls
                  || mc.level
                        .clip(new ClipContext(origin, hitPosition, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player))
                        .getType()
                     == HitResult.Type.MISS
            )
            .isPresent();
      } else {
         return false;
      }
   }

   public static float effectiveHealth(LivingEntity target) {
      if (mc.level != null) {
         Scoreboard scoreboard = mc.level.getScoreboard();

         for (Objective objective : scoreboard.getObjectives()) {
            ReadOnlyScoreInfo score = scoreboard.getPlayerScoreInfo(target, objective);
            if (score != null) {
               return score.value();
            }
         }
      }

      return target.getHealth() + target.getAbsorptionAmount();
   }

   public static double distanceToBoxSquared(Vec3 origin, Entity target) {
      AABB bounds = target.getBoundingBox();
      double closestX = Mth.clamp(origin.x, bounds.minX, bounds.maxX);
      double closestY = Mth.clamp(origin.y, bounds.minY, bounds.maxY);
      double closestZ = Mth.clamp(origin.z, bounds.minZ, bounds.maxZ);
      double dx = closestX - origin.x;
      double dy = closestY - origin.y;
      double dz = closestZ - origin.z;
      return dx * dx
         + dy * dy
         + dz * dz;
   }

   public static boolean isFallingForCritical(double fallDistance) {
      return mc.player != null && canCriticalHit() && fallDistance > 0.0 && !mc.player.onGround();
   }

   private static Vec3 selectAimCandidate(
      List<Vec3> points,
      Vec3 origin,
      LivingEntity target,
      double range,
      double rangeMargin,
      boolean mace,
      boolean ignoreWalls
   ) {
      List<Vec3> candidates = new ArrayList<>();

      for (Vec3 point : points) {
         Vec3 direction = point.subtract(origin);
         double distance = direction.length();
         double effectiveRange = range + rangeMargin;
         if (mace || !(distance > effectiveRange)) {
            float rayRange = (float)(
               mace ? distance + rangeMargin + CANDIDATE_RAY_EPSILON : effectiveRange
            );
            float yaw = (float)Mth.wrapDegrees(
               Math.toDegrees(Math.atan2(direction.z, direction.x)) - CANDIDATE_YAW_OFFSET
            );
            float pitch = (float)(
               -Math.toDegrees(Math.atan2(direction.y, Math.hypot(direction.x, direction.z)))
            );
            if (rayHitsTarget(
               origin,
               yaw,
               pitch,
               rayRange,
               target,
               ignoreWalls
            )) {
               candidates.add(point);
            }
         }
      }

      if (candidates.isEmpty()) {
         return null;
      }

      Vec3 center = candidates.stream().reduce(Vec3.ZERO, Vec3::add).scale(1.0 / candidates.size());
      return candidates.stream()
         .min(Comparator.comparingDouble(point -> point.distanceToSqr(center)))
         .orElseThrow()
         .subtract(origin);
   }

   public static double distanceToBoxSquared(Entity target) {
      return mc.player == null ? Double.POSITIVE_INFINITY : distanceToBoxSquared(mc.player.getEyePosition(), target);
   }

   public static Vec3 aimDirection(Vec3 origin, LivingEntity target, double range, boolean allowThroughWalls) {
      if (mc.player == null) {
         return Vec3.ZERO;
      }

      AABB bounds = target.getBoundingBox();
      boolean mace = FallPrediction.isHoldingMace();
      Vec3 predictedOrigin = mace ? origin.add(mc.player.getDeltaMovement()) : origin;
      double centerX = (bounds.minX + bounds.maxX) * BOX_X_CENTER_SCALE;
      double centerZ = (bounds.minZ + bounds.maxZ) * BOX_Z_CENTER_SCALE;
      Vec3 targetEyes = target.position().add(0.0, target.getEyeHeight(), 0.0);
      double eyeDistance = predictedOrigin.distanceTo(targetEyes);
      Vec3 selectionOrigin = predictedOrigin;
      if (mace && eyeDistance > MACE_ORIGIN_DISTANCE) {
         selectionOrigin = new Vec3(predictedOrigin.x, targetEyes.y, predictedOrigin.z);
      }

      double heightDistance = mace ? Math.min(eyeDistance, MACE_POINT_DISTANCE_CAP) : eyeDistance;
      double referenceY = mace && eyeDistance > MACE_EYE_DISTANCE
         ? targetEyes.y
         : predictedOrigin.y;
      double aimY = Mth.lerp(
         Mth.clamp(heightDistance / AIM_HEIGHT_DISTANCE_RANGE, 0.0, 1.0),
         bounds.minY,
         Mth.clamp(referenceY, bounds.minY, bounds.maxY)
      );
      List<Vec3> points = new ArrayList<>();
      points.add(new Vec3(centerX, aimY, centerZ));
      double[] fractions = new double[]{0.0, AIM_GRID_EIGHTH, AIM_GRID_QUARTER, AIM_GRID_THREE_EIGHTHS, AIM_GRID_HALF, AIM_GRID_FIVE_EIGHTHS, AIM_GRID_THREE_QUARTERS, AIM_GRID_SEVEN_EIGHTHS, 1.0};
      int lastIndex = fractions.length - 1;

      for (int xIndex = 0; xIndex < fractions.length; xIndex++) {
         for (int yIndex = 0; yIndex < fractions.length; yIndex++) {
            for (int zIndex = 0; zIndex < fractions.length; zIndex++) {
               if (xIndex == 0
                  || xIndex == lastIndex
                  || yIndex == 0
                  || yIndex == lastIndex
                  || zIndex == 0
                  || zIndex == lastIndex) {
                  points.add(
                     new Vec3(
                        Mth.lerp(fractions[xIndex], bounds.minX, bounds.maxX),
                        Mth.lerp(fractions[yIndex], bounds.minY, bounds.maxY),
                        Mth.lerp(fractions[zIndex], bounds.minZ, bounds.maxZ)
                     )
                  );
               }
            }
         }
      }

      for (double rangeMargin : new double[]{0.0, AIM_RANGE_MARGIN}) {
         Vec3 visibleDirection = selectAimCandidate(
            points,
            selectionOrigin,
            target,
            range,
            rangeMargin,
            mace,
            false
         );
         if (visibleDirection != null) {
            return visibleDirection;
         }

         if (allowThroughWalls) {
            Vec3 throughWallDirection = selectAimCandidate(
               points,
               selectionOrigin,
               target,
               range,
               rangeMargin,
               mace,
               true
            );
            if (throughWallDirection != null) {
               return throughWallDirection;
            }
         }
      }

      return Vec3.ZERO;
   }

   public static boolean hasVisiblePoint(Vec3 origin, LivingEntity target, double range) {
      if (mc.level != null && mc.player != null) {
         AABB bounds = target.getBoundingBox();
         double[] fractions = new double[]{0.0, VISIBILITY_GRID_EIGHTH, VISIBILITY_GRID_QUARTER, VISIBILITY_GRID_THREE_EIGHTHS, VISIBILITY_GRID_HALF, VISIBILITY_GRID_FIVE_EIGHTHS, VISIBILITY_GRID_THREE_QUARTERS, VISIBILITY_GRID_SEVEN_EIGHTHS, 1.0};
         int lastIndex = fractions.length - 1;
         double rangeSquared = range * range;

         for (int xIndex = 0; xIndex <= lastIndex; xIndex++) {
            for (int yIndex = 0; yIndex <= lastIndex; yIndex++) {
               for (int zIndex = 0; zIndex <= lastIndex; zIndex++) {
                  if (xIndex <= 0
                     || xIndex >= lastIndex
                     || yIndex <= 0
                     || yIndex >= lastIndex
                     || zIndex <= 0
                     || zIndex >= lastIndex) {
                     Vec3 point = new Vec3(
                        Mth.lerp(fractions[xIndex], bounds.minX, bounds.maxX),
                        Mth.lerp(fractions[yIndex], bounds.minY, bounds.maxY),
                        Mth.lerp(fractions[zIndex], bounds.minZ, bounds.maxZ)
                     );
                     double distanceSquared = origin.distanceToSqr(point);
                     if (!(distanceSquared > rangeSquared)) {
                        Vec3 rayEnd = point.add(
                           origin.subtract(point).scale(VISIBILITY_ENDPOINT_MARGIN / Math.sqrt(distanceSquared))
                        );
                        if (mc.level
                              .clip(
                                 new ClipContext(
                                    origin, rayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player
                                 )
                              )
                              .getType()
                           == HitResult.Type.MISS) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isWithinRange(Entity target, double range) {
      return distanceToBoxSquared(target) <= range * range;
   }

   public static boolean canReachClosestPoint(LivingEntity target, double range) {
      if (mc.player == null) {
         return false;
      }

      Vec3 origin = mc.player.getEyePosition();
      AABB bounds = target.getBoundingBox();
      double closestX = Mth.clamp(origin.x, bounds.minX, bounds.maxX);
      double closestY = Mth.clamp(origin.y, bounds.minY, bounds.maxY);
      double closestZ = Mth.clamp(origin.z, bounds.minZ, bounds.maxZ);
      Vec3 direction = new Vec3(
         closestX - origin.x,
         closestY - origin.y,
         closestZ - origin.z
      );
      float yaw = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(direction.z, direction.x)) - CLOSEST_POINT_YAW_OFFSET);
      float pitch = (float)(
         -Math.toDegrees(Math.atan2(direction.y, Math.hypot(direction.x, direction.z)))
      );
      return rayHitsTarget(yaw, pitch, range, target, true);
   }
}
