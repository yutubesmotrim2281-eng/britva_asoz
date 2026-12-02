package sg;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class JumpRingSystem {
   public static final int цб = 128;
   private static final int цГ = 32;
   private static final float жф = 0.6F;
   private static final float жы = 3.0F;
   private static final float жь = 6.0F;
   private static final float ж必 = 0.61F;
   private static final int цЕ = 8;
   private static final float ж0 = 8.0F;
   private static final int цю = 8;
   public static final float жс = 0.05F;
   private static final int цТ = 3;
   private static final float[] transitionRadiiScratch = new float[8];
   private static final float[] transitionHeightsScratch = new float[8];
   private static final float жу = 0.45F;
   private static final int цН = 24;
   private static final float ж3 = 0.25F;
   private static final float жП = 2.0F;
   private static final float жэ = 0.3F;
   private static final long ке = 120L;
   private static final float ж1 = 0.6F;
   private static final List<sg.JumpRingSystem.Ring> rings = new ArrayList<>();
   private static boolean wasOnGround = true;
   private static double previousY;
   private static float previousFallDistance;
   private static long lastJumpRingAtMillis;
   private static long lastLandingRingAtMillis;
   private static boolean pendingJump;
   private static WeakReference<LocalPlayer> trackedPlayer = new WeakReference<>(null);
   private static double lastGroundX;
   private static double lastGroundY;
   private static double lastGroundZ;
   private static boolean hasGroundPosition;
   private static final double JUMP_VELOCITY_THRESHOLD = 0.02;
   private static final double JUMP_Y_THRESHOLD = 0.02;
   private static final float MIN_LANDING_FALL_DISTANCE = 0.6F;
   private static final float LANDING_INTENSITY_DISTANCE_SCALE = 6.0F;
   private static final float MIN_LANDING_INTENSITY = 0.4F;
   private static final float MAX_LANDING_INTENSITY = 1.8F;
   private static final long RING_EMISSION_INTERVAL_MILLIS = 120L;
   private static final float MIN_RING_RADIUS = 0.5F;
   private static final float MAX_LANDING_RADIUS_FACTOR = 1.6F;
   private static final float LANDING_RADIUS_BASE = 0.85F;
   private static final float LANDING_RADIUS_INTENSITY_FACTOR = 0.45F;
   private static final float RADIAL_SAMPLE_SPACING = 0.25F;
   private static final float CLIFF_SPILL_TRACE_DEPTH = 6.0F;
   private static final float NORMAL_TRACE_DEPTH = 3.0F;
   private static final double ANGULAR_SAMPLE_DIVISOR = 128.0;
   private static final double FULL_TURN_RADIANS = Math.PI * 2;
   private static final double RAISED_WALL_TRACE_Y_OFFSET = 0.61F;
   private static final float RAISED_WALL_RETRY_THRESHOLD = 1.0E-4F;
   private static final double WALL_TRACE_Y_OFFSET = 0.61F;
   private static final float CLIFF_SEARCH_MIDPOINT_FACTOR = 0.5F;
   private static final float STEP_CHANGE_THRESHOLD = 0.3F;
   private static final float STEP_SEARCH_MIDPOINT_FACTOR = 0.5F;
   private static final float STEP_SEARCH_HEIGHT_THRESHOLD = 0.3F;
   private static final float MIN_COLLISION_RADIUS = 0.05F;
   private static final float WALL_WEIGHT_HEIGHT_THRESHOLD = 0.05F;
   private static final float SMOOTH_CENTER_WEIGHT = 0.375F;
   private static final float SMOOTH_NEIGHBOR_WEIGHT = 0.25F;
   private static final float SMOOTH_OUTER_WEIGHT = 0.0625F;
   private static final float STEP_RADIUS_MIN_CLAMP_FACTOR = 0.5F;
   private static final float STEP_RADIUS_MAX_CLAMP_FACTOR = 0.5F;
   private static final float DOWNWARD_DISTANCE_FULL_WEIGHT_LIMIT = 0.6F;
   private static final float DOWNWARD_DISTANCE_BASE = 0.6F;
   private static final float DOWNWARD_DISTANCE_ORIGIN = 0.6F;
   private static final float DOWNWARD_DISTANCE_SCALE = 0.45F;
   private static final float PATH_INITIAL_HEIGHT = 0.05F;
   private static final float CLIFF_FINAL_POINT_EPSILON = 1.0E-4F;
   private static final float CLIFF_ARC_EPSILON = 1.0E-4F;
   private static final float CLIFF_PRE_ARC_Y_OFFSET = 0.05F;
   private static final float CLIFF_PRE_ARC_HEIGHT = 0.05F;
   private static final double CLIFF_ARC_QUARTER_TURN = Math.PI / 2;
   private static final double CLIFF_ARC_POINT_DIVISOR = 3.0;
   private static final float CLIFF_ARC_RADIUS = 0.05F;
   private static final float CLIFF_ARC_HEIGHT = 0.05F;
   private static final float CLIFF_DROP_DEPTH = 8.0F;
   private static final float CLIFF_DROP_STEP_DIVISOR = 8.0F;
   private static final float PATH_STEP_THRESHOLD = 0.3F;
   private static final float STEP_DEFAULT_RADIUS_FACTOR = 0.5F;
   private static final float STEP_PRE_ARC_EPSILON = 1.0E-4F;
   private static final float STEP_PRE_ARC_Y_OFFSET = 0.05F;
   private static final double DESCENDING_STEP_ARC_QUARTER_TURN = Math.PI / 2;
   private static final double DESCENDING_STEP_ARC_POINT_DIVISOR = 3.0;
   private static final float DESCENDING_STEP_ARC_RADIUS = 0.05F;
   private static final float DESCENDING_STEP_ARC_HEIGHT = 0.05F;
   private static final float DESCENDING_STEP_END_RADIUS_OFFSET = 0.05F;
   private static final float DESCENDING_STEP_END_HEIGHT_OFFSET = 0.05F;
   private static final float ASCENDING_STEP_START_RADIUS_OFFSET = 0.05F;
   private static final float ASCENDING_STEP_START_HEIGHT_OFFSET = 0.05F;
   private static final float ASCENDING_STEP_CORNER_RADIUS = 0.05F;
   private static final double ASCENDING_STEP_ARC_HALF_TURN = Math.PI;
   private static final double ASCENDING_STEP_ARC_TURN_FACTOR = 0.5;
   private static final double ASCENDING_STEP_ARC_POINT_DIVISOR = 3.0;
   private static final float ASCENDING_STEP_ARC_RADIUS = 0.05F;
   private static final float ASCENDING_STEP_ARC_HEIGHT = 0.05F;
   private static final float PATH_END_RADIUS_EPSILON = 1.0E-4F;
   private static final float PATH_SURFACE_Y_OFFSET = 0.05F;
   private static final float PATH_INTERPOLATION_EPSILON = 1.0E-5F;
   private static final double SURFACE_SEARCH_Y_ALLOWANCE = 0.61F;
   private static final double FLUID_SURFACE_Y_ALLOWANCE = 0.61F;
   private static final double BLOCK_SURFACE_Y_ALLOWANCE = 0.61F;
   private static final float INITIAL_NEAREST_WALL_DISTANCE = Float.MAX_VALUE;
   private static final float MIN_WALL_HEIGHT = 0.35F;
   private static final float MIN_NEIGHBOR_PATH_DELTA = 0.05F;
   private static final float NEIGHBOR_PATH_DELTA_RADIUS_FACTOR = 0.039F;
   private static final float ANGULAR_SMOOTH_OUTER_LEFT_WEIGHT = 0.0625F;
   private static final float ANGULAR_SMOOTH_LEFT_WEIGHT = 0.25F;
   private static final float ANGULAR_SMOOTH_CENTER_WEIGHT = 0.375F;
   private static final float ANGULAR_SMOOTH_RIGHT_WEIGHT = 0.25F;
   private static final float ANGULAR_SMOOTH_OUTER_RIGHT_WEIGHT = 0.0625F;
   private static final float HEIGHT_SMOOTH_LEFT_LIMIT = 0.3F;
   private static final float HEIGHT_SMOOTH_RIGHT_LIMIT = 0.3F;
   private static final float HEIGHT_SMOOTH_LEFT_WEIGHT = 0.25F;
   private static final float HEIGHT_SMOOTH_CENTER_WEIGHT = 0.5F;
   private static final float HEIGHT_SMOOTH_RIGHT_WEIGHT = 0.25F;
   private static final double MAX_WORLD_COORDINATE = 3.0E7;

   private static float pathDistanceAtRadius(
      float radius,
      int angularIndex,
      int pointCount,
      int pathStride,
      float[] pathRadii,
      float[] pathDistances
   ) {
      int pathOffset = angularIndex * pathStride;

      for (int pointIndex = 1; pointIndex < pointCount; pointIndex++) {
         float upperRadius = pathRadii[pathOffset + pointIndex];
         if (upperRadius >= radius) {
            float lowerRadius = pathRadii[pathOffset + pointIndex - 1];
            float radiusSpan = upperRadius - lowerRadius;
            if (radiusSpan <= PATH_INTERPOLATION_EPSILON) {
               return pathDistances[pathOffset + pointIndex - 1];
            }

            return Mth.lerp(
               (radius - lowerRadius) / radiusSpan,
               pathDistances[pathOffset + pointIndex - 1],
               pathDistances[pathOffset + pointIndex]
            );
         }
      }

      return pathDistances[pathOffset + pointCount - 1]
         + (radius - pathRadii[pathOffset + pointCount - 1]);
   }

   private static float surfacePathSegmentLength(float startRadius, float startHeight, float endRadius, float endHeight) {
      float radiusDelta = endRadius - startRadius;
      float weightedHeightDelta = weightedVerticalDistance(endHeight - startHeight);
      return (float)Math.sqrt(radiusDelta * radiusDelta + weightedHeightDelta * weightedHeightDelta);
   }

   public static void tick(Minecraft minecraft) {
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      LocalPlayer player = minecraft.player;
      if (settings.jumpRingsEnabled && player != null) {
         if (trackedPlayer.get() != player) {
            reset();
            trackedPlayer = new WeakReference<>(player);
            wasOnGround = player.onGround();
            previousY = player.getY();
            previousFallDistance = player.fallDistance;
         }

         boolean onGround = player.onGround();
         double y = player.getY();
         if (onGround) {
            lastGroundX = player.getX();
            lastGroundY = y;
            lastGroundZ = player.getZ();
            hasGroundPosition = true;
         }

         boolean detectedJump = !onGround
            && wasOnGround
            && (player.getDeltaMovement().y > JUMP_VELOCITY_THRESHOLD || y > previousY + JUMP_Y_THRESHOLD);
         if ((pendingJump || detectedJump) && hasGroundPosition) {
            emitRing(player.level(), lastGroundX, lastGroundY, lastGroundZ, settings, 1.0F, false);
         }

         pendingJump = false;
         if (settings.jumpRingOnLanding && onGround && !wasOnGround && previousFallDistance >= MIN_LANDING_FALL_DISTANCE) {
            emitRing(
               player.level(),
               player.getX(),
               y,
               player.getZ(),
               settings,
               Mth.clamp(previousFallDistance / LANDING_INTENSITY_DISTANCE_SCALE, MIN_LANDING_INTENSITY, MAX_LANDING_INTENSITY),
               true
            );
         }

         wasOnGround = onGround;
         previousY = y;
         previousFallDistance = player.fallDistance;
      } else {
         rings.clear();
         wasOnGround = true;
         hasGroundPosition = false;
         pendingJump = false;
         trackedPlayer = new WeakReference<>(null);
      }
   }

   private static sg.JumpRingSystem.Ring buildRing(
      Level level,
      double x,
      double y,
      double z,
      float radius,
      boolean cliffSpill,
      float impactIntensity,
      boolean landing
   ) {
      int radialSampleCount = Mth.clamp(Mth.ceil(radius / RADIAL_SAMPLE_SPACING), 4, 24);
      float radialStep = radius / radialSampleCount;
      float traceDepth = cliffSpill ? CLIFF_SPILL_TRACE_DEPTH : NORMAL_TRACE_DEPTH;
      float[] collisionRadii = new float[128];
      float[] wallHeights = new float[128];
      float[] sampledHeights = new float[128 * radialSampleCount];
      float[] stepRadii = new float[128 * radialSampleCount];
      float[] cliffRadii = new float[128];
      float[] firstStepRadii = new float[128];
      int[] firstStepIndices = new int[128];
      Arrays.fill(firstStepIndices, -1);
      BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
      float[] hitRadiusOut = new float[1];

      for (int angularIndex = 0; angularIndex < 128; angularIndex++) {
         double angle = angularIndex / ANGULAR_SAMPLE_DIVISOR * FULL_TURN_RADIANS;
         double directionX = Math.cos(angle);
         double directionZ = Math.sin(angle);
         float currentHeight = 0.0F;
         float collisionRadius = radius;
         float wallHeight = 0.0F;
         int sampleOffset = angularIndex * radialSampleCount;

         int radialIndex;
         for (radialIndex = 0; radialIndex < radialSampleCount; radialIndex++) {
            float sampleRadius = (radialIndex + 1) * radialStep;
            double segmentStartX = x
               + directionX * (sampleRadius - radialStep);
            double segmentStartZ = z
               + directionZ * (sampleRadius - radialStep);
            double segmentEndX = x + directionX * sampleRadius;
            double segmentEndZ = z + directionZ * sampleRadius;
            float surfaceHeight = sampleSurfaceHeight(
               level,
               mutablePos,
               segmentEndX,
               y + currentHeight,
               segmentEndZ,
               (float)y,
               traceDepth
            );
            boolean noSurface = Float.isNaN(surfaceHeight);
            double baseTraceY = y + currentHeight;
            float stepRise = noSurface
               ? 0.0F
               : Math.max(0.0F, surfaceHeight - currentHeight);
            float hitWallHeight = traceWall(
               level,
               mutablePos,
               x,
               z,
               segmentStartX,
               segmentStartZ,
               segmentEndX,
               segmentEndZ,
               baseTraceY + stepRise + RAISED_WALL_TRACE_Y_OFFSET,
               baseTraceY,
               hitRadiusOut
            );
            if (hitWallHeight <= 0.0F && stepRise > RAISED_WALL_RETRY_THRESHOLD) {
               hitWallHeight = traceWall(
                  level,
                  mutablePos,
                  x,
                  z,
                  segmentStartX,
                  segmentStartZ,
                  segmentEndX,
                  segmentEndZ,
                  baseTraceY + WALL_TRACE_Y_OFFSET,
                  baseTraceY,
                  hitRadiusOut
               );
            }

            if (hitWallHeight > 0.0F) {
               collisionRadius = Math.max(sampleRadius - radialStep, hitRadiusOut[0]);
               wallHeight = hitWallHeight;
               break;
            }

            if (Float.isNaN(hitWallHeight)) {
               float cliffLowerRadius = sampleRadius - radialStep;
               float cliffUpperRadius = sampleRadius;

               for (int cliffSearchIteration = 0; cliffSearchIteration < 8; cliffSearchIteration++) {
                  float cliffMidRadius = (cliffLowerRadius + cliffUpperRadius) * CLIFF_SEARCH_MIDPOINT_FACTOR;
                  float cliffMidHeight = sampleSurfaceHeight(
                     level,
                     mutablePos,
                     x + directionX * cliffMidRadius,
                     y + currentHeight,
                     z + directionZ * cliffMidRadius,
                     (float)y,
                     traceDepth
                  );
                  if (Float.isNaN(cliffMidHeight)) {
                     cliffUpperRadius = cliffMidRadius;
                  } else {
                     cliffLowerRadius = cliffMidRadius;
                  }
               }

               collisionRadius = cliffLowerRadius;
               cliffRadii[angularIndex] = cliffLowerRadius;
               break;
            }

            if (Math.abs(surfaceHeight - currentHeight) > STEP_CHANGE_THRESHOLD) {
               float stepLowerRadius = sampleRadius - radialStep;
               float stepUpperRadius = sampleRadius;

               for (int stepSearchIteration = 0; stepSearchIteration < 8; stepSearchIteration++) {
                  float stepMidRadius = (stepLowerRadius + stepUpperRadius) * STEP_SEARCH_MIDPOINT_FACTOR;
                  float stepMidHeight = sampleSurfaceHeight(
                     level,
                     mutablePos,
                     x + directionX * stepMidRadius,
                     y + currentHeight,
                     z + directionZ * stepMidRadius,
                     (float)y,
                     traceDepth
                  );
                  if (!Float.isNaN(stepMidHeight) && !(Math.abs(stepMidHeight - currentHeight) > STEP_SEARCH_HEIGHT_THRESHOLD)) {
                     stepLowerRadius = stepMidRadius;
                  } else {
                     stepUpperRadius = stepMidRadius;
                  }
               }

               stepRadii[sampleOffset + radialIndex] = stepLowerRadius;
               if (firstStepIndices[angularIndex] < 0) {
                  firstStepRadii[angularIndex] = stepLowerRadius;
                  firstStepIndices[angularIndex] = radialIndex;
               }
            }

            currentHeight = surfaceHeight;
            sampledHeights[sampleOffset + radialIndex] = currentHeight;
         }

         for (int remainingSampleIndex = radialIndex;
            remainingSampleIndex < radialSampleCount;
            remainingSampleIndex++
         ) {
            sampledHeights[sampleOffset + remainingSampleIndex] = currentHeight;
         }

         collisionRadii[angularIndex] = Math.max(MIN_COLLISION_RADIUS, collisionRadius);
         wallHeights[angularIndex] = wallHeight;
      }

      float[] wallCollisionWeights = new float[128];

      for (int weightIndex = 0; weightIndex < 128; weightIndex++) {
         wallCollisionWeights[weightIndex] = wallHeights[weightIndex] > WALL_WEIGHT_HEIGHT_THRESHOLD ? 1.0F : 0.0F;
      }

      float[] smoothedStepRadii = (float[])firstStepRadii.clone();

      for (int smoothPass = 0; smoothPass < 2; smoothPass++) {
         float[] passStepRadii = (float[])smoothedStepRadii.clone();

         for (int smoothAngularIndex = 0; smoothAngularIndex < 128; smoothAngularIndex++) {
            if (!(smoothedStepRadii[smoothAngularIndex] <= 0.0F)) {
               float weightedRadiusSum = 0.0F;
               float weightSum = 0.0F;

               for (int neighborOffset = -2; neighborOffset <= 2; neighborOffset++) {
                  float neighborWeight = neighborOffset == 0 ? SMOOTH_CENTER_WEIGHT : (Math.abs(neighborOffset) == 1 ? SMOOTH_NEIGHBOR_WEIGHT : SMOOTH_OUTER_WEIGHT);
                  float neighborStepRadius = smoothedStepRadii[Math.floorMod(
                     smoothAngularIndex + neighborOffset, 128
                  )];
                  if (neighborStepRadius > 0.0F) {
                     weightedRadiusSum += neighborStepRadius * neighborWeight;
                     weightSum += neighborWeight;
                  }
               }

               passStepRadii[smoothAngularIndex] = weightSum > 0.0F
                  ? weightedRadiusSum / weightSum
                  : smoothedStepRadii[smoothAngularIndex];
            }
         }

         smoothedStepRadii = passStepRadii;
      }

      for (int stepAngularIndex = 0; stepAngularIndex < 128; stepAngularIndex++) {
         if (firstStepIndices[stepAngularIndex] >= 0) {
            float clampedStepRadius = Math.max(
               firstStepRadii[stepAngularIndex], smoothedStepRadii[stepAngularIndex]
            );
            stepRadii[stepAngularIndex * radialSampleCount + firstStepIndices[stepAngularIndex]] = Mth.clamp(
               clampedStepRadius,
               firstStepRadii[stepAngularIndex] - radialStep * STEP_RADIUS_MIN_CLAMP_FACTOR,
               firstStepRadii[stepAngularIndex] + radialStep * STEP_RADIUS_MAX_CLAMP_FACTOR
            );
         }
      }

      smoothAngularSamples(wallCollisionWeights);
      smoothRadialHeights(sampledHeights, radialSampleCount);
      int pathStride = radialSampleCount * 8 + 2;
      float[] pathRadii = new float[128 * pathStride];
      float[] pathHeights = new float[128 * pathStride];
      float[] pathDistances = new float[128 * pathStride];
      int[] pathPointCounts = new int[128];
      float[] maxPathDistances = new float[128];

      for (int pathAngularIndex = 0; pathAngularIndex < 128; pathAngularIndex++) {
         pathPointCounts[pathAngularIndex] = buildSurfacePath(
            sampledHeights,
            stepRadii,
            pathAngularIndex,
            radialSampleCount,
            radialStep,
            pathStride,
            cliffRadii[pathAngularIndex],
            pathRadii,
            pathHeights,
            pathDistances
         );
         maxPathDistances[pathAngularIndex] = cliffRadii[pathAngularIndex] > 0.0F
            ? pathDistances[pathAngularIndex * pathStride
               + pathPointCounts[pathAngularIndex]
               - 1]
            : pathDistanceAtRadius(
               collisionRadii[pathAngularIndex],
               pathAngularIndex,
               pathPointCounts[pathAngularIndex],
               pathStride,
               pathRadii,
               pathDistances
            );
      }

      limitNeighborPathDeltas(maxPathDistances, maxNeighborPathDelta(radius));
      return new sg.JumpRingSystem.Ring(
         x,
         y,
         z,
         maxPathDistances,
         wallHeights,
         wallCollisionWeights,
         pathRadii,
         pathHeights,
         pathDistances,
         pathPointCounts,
         pathStride,
         radialStep,
         radius,
         impactIntensity,
         landing
      );
   }

   private static boolean isValidWorldCoordinate(double coordinate) {
      return Double.isFinite(coordinate) && Math.abs(coordinate) <= MAX_WORLD_COORDINATE;
   }

   private static float weightedVerticalDistance(float heightDelta) {
      float absoluteHeightDelta = Math.abs(heightDelta);
      return !(heightDelta >= 0.0F) && !(absoluteHeightDelta <= DOWNWARD_DISTANCE_FULL_WEIGHT_LIMIT)
         ? DOWNWARD_DISTANCE_BASE + (absoluteHeightDelta - DOWNWARD_DISTANCE_ORIGIN) * DOWNWARD_DISTANCE_SCALE
         : absoluteHeightDelta;
   }

   private static float clipWallBlock(
      Level level,
      BlockPos.MutableBlockPos mutablePos,
      int blockX,
      int blockY,
      int blockZ,
      Vec3 traceStart,
      Vec3 traceEnd,
      double baseY,
      double originX,
      double originZ,
      float[] hitRadiusOut
   ) {
      mutablePos.set(blockX, blockY, blockZ);
      VoxelShape collisionShape = level.getBlockState(mutablePos)
         .getCollisionShape(level, mutablePos);
      if (collisionShape.isEmpty()) {
         return 0.0F;
      }

      BlockHitResult hit = collisionShape.clip(traceStart, traceEnd, mutablePos);
      if (hit == null) {
         return 0.0F;
      }

      Vec3 hitPosition = hit.getLocation();
      double deltaX = hitPosition.x - originX;
      double deltaZ = hitPosition.z - originZ;
      hitRadiusOut[0] = (float)Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      double shapeTop = collisionShape.max(Direction.Axis.Y);
      return Mth.clamp((float)(blockY + shapeTop - baseY), MIN_WALL_HEIGHT, 2.0F);
   }

   private static void smoothRadialHeights(float[] heights, int radialSampleCount) {
      float[] originalHeights = new float[radialSampleCount];

      for (int angularIndex = 0; angularIndex < 128; angularIndex++) {
         int sampleOffset = angularIndex * radialSampleCount;
         System.arraycopy(heights, sampleOffset, originalHeights, 0, radialSampleCount);

         for (int radialIndex = 0; radialIndex < radialSampleCount; radialIndex++) {
            float height = originalHeights[radialIndex];
            float leftHeight = originalHeights[Math.max(0, radialIndex - 1)];
            float rightHeight = originalHeights[Math.min(radialSampleCount - 1, radialIndex + 1)];
            if (Math.abs(leftHeight - height) > HEIGHT_SMOOTH_LEFT_LIMIT) {
               leftHeight = height;
            }

            if (Math.abs(rightHeight - height) > HEIGHT_SMOOTH_RIGHT_LIMIT) {
               rightHeight = height;
            }

            heights[sampleOffset + radialIndex] = leftHeight * HEIGHT_SMOOTH_LEFT_WEIGHT
               + height * HEIGHT_SMOOTH_CENTER_WEIGHT
               + rightHeight * HEIGHT_SMOOTH_RIGHT_WEIGHT;
         }
      }
   }

   public static void onPlayerJump(LocalPlayer player) {
      if (player != null) {
         lastGroundX = player.getX();
         lastGroundY = player.getY();
         lastGroundZ = player.getZ();
         hasGroundPosition = true;
         pendingJump = true;
      }
   }

   private static float[] limitNeighborPathDeltas(float[] pathDistances, float maxDelta) {
      int sampleCount = pathDistances.length;

      for (int pass = 0; pass < 2; pass++) {
         for (int forwardIndex = 0; forwardIndex < sampleCount; forwardIndex++) {
            int nextIndex = (forwardIndex + 1) % sampleCount;
            pathDistances[nextIndex] = Math.min(
               pathDistances[nextIndex], pathDistances[forwardIndex] + maxDelta
            );
         }

         for (int reverseIndex = sampleCount - 1; reverseIndex >= 0; reverseIndex--) {
            int previousIndex = Math.floorMod(reverseIndex - 1, sampleCount);
            pathDistances[previousIndex] = Math.min(
               pathDistances[previousIndex], pathDistances[reverseIndex] + maxDelta
            );
         }
      }

      smoothAngularSamples(pathDistances);
      return pathDistances;
   }

   private static float sampleSurfaceHeight(
      Level level,
      BlockPos.MutableBlockPos mutablePos,
      double x,
      double searchY,
      double z,
      float baseY,
      float traceDepth
   ) {
      int blockX = Mth.floor(x);
      int blockZ = Mth.floor(z);
      double localX = x - blockX;
      double localZ = z - blockZ;
      int topY = Mth.floor(searchY + SURFACE_SEARCH_Y_ALLOWANCE);
      int bottomY = Mth.floor(searchY - traceDepth);

      for (int blockY = topY;
         blockY >= bottomY;
         blockY--
      ) {
         mutablePos.set(blockX, blockY, blockZ);
         BlockState state = level.getBlockState(mutablePos);
         VoxelShape collisionShape = state.getCollisionShape(level, mutablePos);
         if (collisionShape.isEmpty()) {
            FluidState fluid = state.getFluidState();
            if (!fluid.isEmpty()) {
               double fluidY = (double)blockY
                  + fluid.getHeight(level, mutablePos);
               if (fluidY <= searchY + FLUID_SURFACE_Y_ALLOWANCE) {
                  return (float)(fluidY - baseY);
               }
            }
         } else {
            double shapeHeight = collisionShape.max(Direction.Axis.Y, localZ, localX);
            if (shapeHeight != Double.NEGATIVE_INFINITY) {
               double surfaceY = blockY + shapeHeight;
               if (surfaceY < searchY - traceDepth) {
                  return Float.NaN;
               }

               if (surfaceY <= searchY + BLOCK_SURFACE_Y_ALLOWANCE) {
                  return (float)(surfaceY - baseY);
               }
            }
         }
      }

      return Float.NaN;
   }

   private static int buildSurfacePath(
      float[] sampledHeights,
      float[] stepRadii,
      int angularIndex,
      int radialSampleCount,
      float radialStep,
      int pathStride,
      float cliffRadius,
      float[] pathRadiiOut,
      float[] pathHeightsOut,
      float[] pathDistancesOut
   ) {
      int pathOffset = angularIndex * pathStride;
      int sampleOffset = angularIndex * radialSampleCount;
      int pointCount = 0;
      float currentRadius = 0.0F;
      float currentHeight = PATH_INITIAL_HEIGHT;
      float pathDistance = 0.0F;
      float previousSurfaceHeight = 0.0F;
      pathRadiiOut[pathOffset] = currentRadius;
      pathHeightsOut[pathOffset] = currentHeight;
      pathDistancesOut[pathOffset] = pathDistance;
      pointCount++;

      for (int radialIndex = 0; radialIndex < radialSampleCount; radialIndex++) {
         float sampleRadius = (radialIndex + 1) * radialStep;
         if (cliffRadius > 0.0F && sampleRadius > cliffRadius - CLIFF_FINAL_POINT_EPSILON) {
            if (cliffRadius - currentRadius > CLIFF_ARC_EPSILON && pointCount < pathStride) {
               pathDistance += surfacePathSegmentLength(
                  currentRadius, currentHeight, cliffRadius, previousSurfaceHeight + CLIFF_PRE_ARC_Y_OFFSET
               );
               currentRadius = cliffRadius;
               currentHeight = previousSurfaceHeight + CLIFF_PRE_ARC_HEIGHT;
               pathRadiiOut[pathOffset + pointCount] = currentRadius;
               pathHeightsOut[pathOffset + pointCount] = currentHeight;
               pathDistancesOut[pathOffset + pointCount] = pathDistance;
               pointCount++;
            }

            for (int cliffArcIndex = 1;
               cliffArcIndex <= 3 && pointCount < pathStride;
               cliffArcIndex++
            ) {
               double cliffArcAngle = CLIFF_ARC_QUARTER_TURN * (1.0 - cliffArcIndex / CLIFF_ARC_POINT_DIVISOR);
               float cliffArcRadius = cliffRadius + CLIFF_ARC_RADIUS * (float)Math.cos(cliffArcAngle);
               float cliffArcHeight = previousSurfaceHeight + CLIFF_ARC_HEIGHT * (float)Math.sin(cliffArcAngle);
               pathDistance += surfacePathSegmentLength(
                  currentRadius, currentHeight, cliffArcRadius, cliffArcHeight
               );
               currentRadius = cliffArcRadius;
               currentHeight = cliffArcHeight;
               pathRadiiOut[pathOffset + pointCount] = currentRadius;
               pathHeightsOut[pathOffset + pointCount] = currentHeight;
               pathDistancesOut[pathOffset + pointCount] = pathDistance;
               pointCount++;
            }

            for (int cliffDropIndex = 1;
               cliffDropIndex <= 8 && pointCount < pathStride;
               cliffDropIndex++
            ) {
               float cliffDropHeight = previousSurfaceHeight - CLIFF_DROP_DEPTH * cliffDropIndex / CLIFF_DROP_STEP_DIVISOR;
               pathDistance += surfacePathSegmentLength(
                  currentRadius, currentHeight, currentRadius, cliffDropHeight
               );
               currentHeight = cliffDropHeight;
               pathRadiiOut[pathOffset + pointCount] = currentRadius;
               pathHeightsOut[pathOffset + pointCount] = currentHeight;
               pathDistancesOut[pathOffset + pointCount] = pathDistance;
               pointCount++;
            }

            return pointCount;
         }

         float surfaceHeight = sampledHeights[sampleOffset + radialIndex];
         float heightDelta = surfaceHeight - previousSurfaceHeight;
         int transitionPointCount = 0;
         if (Math.abs(heightDelta) > PATH_STEP_THRESHOLD) {
            float stepRadius = stepRadii[sampleOffset + radialIndex];
            float transitionRadius = Math.max(
               currentRadius,
               stepRadius > 0.0F ? stepRadius : sampleRadius - radialStep * STEP_DEFAULT_RADIUS_FACTOR
            );
            if (!(heightDelta < 0.0F)) {
               if (transitionPointCount < 8) {
                  transitionRadiiScratch[transitionPointCount] = transitionRadius - ASCENDING_STEP_START_RADIUS_OFFSET;
                  transitionHeightsScratch[transitionPointCount] = previousSurfaceHeight + ASCENDING_STEP_START_HEIGHT_OFFSET;
                  transitionPointCount++;
               }

               if (transitionPointCount < 8) {
                  transitionRadiiScratch[transitionPointCount] = transitionRadius - ASCENDING_STEP_CORNER_RADIUS;
                  transitionHeightsScratch[transitionPointCount] = surfaceHeight;
                  transitionPointCount++;
               }

               for (int ascendingArcIndex = 1; ascendingArcIndex <= 3 && transitionPointCount < 8; ascendingArcIndex++) {
                  double ascendingArcAngle = ASCENDING_STEP_ARC_HALF_TURN * (1.0 - ASCENDING_STEP_ARC_TURN_FACTOR * (ascendingArcIndex / ASCENDING_STEP_ARC_POINT_DIVISOR));
                  transitionRadiiScratch[transitionPointCount] = transitionRadius + ASCENDING_STEP_ARC_RADIUS * (float)Math.cos(ascendingArcAngle);
                  transitionHeightsScratch[transitionPointCount] = surfaceHeight + ASCENDING_STEP_ARC_HEIGHT * (float)Math.sin(ascendingArcAngle);
                  transitionPointCount++;
               }
            } else {
               if (transitionRadius - currentRadius > STEP_PRE_ARC_EPSILON) {
                  transitionRadiiScratch[transitionPointCount] = transitionRadius;
                  transitionHeightsScratch[transitionPointCount] = previousSurfaceHeight + STEP_PRE_ARC_Y_OFFSET;
                  transitionPointCount++;
               }

               for (int descendingArcIndex = 1; descendingArcIndex <= 3 && transitionPointCount < 8; descendingArcIndex++) {
                  double descendingArcAngle = DESCENDING_STEP_ARC_QUARTER_TURN * (1.0 - descendingArcIndex / DESCENDING_STEP_ARC_POINT_DIVISOR);
                  transitionRadiiScratch[transitionPointCount] = transitionRadius + DESCENDING_STEP_ARC_RADIUS * (float)Math.cos(descendingArcAngle);
                  transitionHeightsScratch[transitionPointCount] = previousSurfaceHeight + DESCENDING_STEP_ARC_HEIGHT * (float)Math.sin(descendingArcAngle);
                  transitionPointCount++;
               }

               if (transitionPointCount < 8) {
                  transitionRadiiScratch[transitionPointCount] = transitionRadius + DESCENDING_STEP_END_RADIUS_OFFSET;
                  transitionHeightsScratch[transitionPointCount] = surfaceHeight + DESCENDING_STEP_END_HEIGHT_OFFSET;
                  transitionPointCount++;
               }
            }
         }

         previousSurfaceHeight = surfaceHeight;
         float lastTransitionRadius = transitionPointCount > 0 ? transitionRadiiScratch[transitionPointCount - 1] : currentRadius;
         if (sampleRadius - lastTransitionRadius > PATH_END_RADIUS_EPSILON && transitionPointCount < 8) {
            transitionRadiiScratch[transitionPointCount] = sampleRadius;
            transitionHeightsScratch[transitionPointCount] = surfaceHeight + PATH_SURFACE_Y_OFFSET;
            transitionPointCount++;
         }

         for (int transitionPointIndex = 0;
            transitionPointIndex < transitionPointCount && pointCount < pathStride;
            transitionPointIndex++
         ) {
            pathDistance += surfacePathSegmentLength(
               currentRadius, currentHeight, transitionRadiiScratch[transitionPointIndex], transitionHeightsScratch[transitionPointIndex]
            );
            currentRadius = transitionRadiiScratch[transitionPointIndex];
            currentHeight = transitionHeightsScratch[transitionPointIndex];
            pathRadiiOut[pathOffset + pointCount] = currentRadius;
            pathHeightsOut[pathOffset + pointCount] = currentHeight;
            pathDistancesOut[pathOffset + pointCount] = pathDistance;
            pointCount++;
         }
      }

      return pointCount;
   }

   public static List<sg.JumpRingSystem.Ring> getRings() {
      return rings;
   }

   private static void smoothAngularSamples(float[] samples) {
      int sampleCount = samples.length;
      float[] smoothed = new float[sampleCount];

      for (int angularIndex = 0; angularIndex < sampleCount; angularIndex++) {
         smoothed[angularIndex] = samples[Math.floorMod(
                  angularIndex - 2, sampleCount
               )]
               * ANGULAR_SMOOTH_OUTER_LEFT_WEIGHT
            + samples[Math.floorMod(angularIndex - 1, sampleCount)] * ANGULAR_SMOOTH_LEFT_WEIGHT
            + samples[angularIndex] * ANGULAR_SMOOTH_CENTER_WEIGHT
            + samples[(angularIndex + 1) % sampleCount] * ANGULAR_SMOOTH_RIGHT_WEIGHT
            + samples[(angularIndex + 2) % sampleCount] * ANGULAR_SMOOTH_OUTER_RIGHT_WEIGHT;
      }

      System.arraycopy(smoothed, 0, samples, 0, sampleCount);
   }

   private static float traceWall(
      Level level,
      BlockPos.MutableBlockPos mutablePos,
      double originX,
      double originZ,
      double startX,
      double startZ,
      double endX,
      double endZ,
      double traceY,
      double baseY,
      float[] hitRadiusOut
   ) {
      Vec3 traceStart = new Vec3(startX, traceY, startZ);
      Vec3 traceEnd = new Vec3(endX, traceY, endZ);
      int minBlockX = Mth.floor(Math.min(startX, endX));
      int maxBlockX = Mth.floor(Math.max(startX, endX));
      int minBlockZ = Mth.floor(Math.min(startZ, endZ));
      int maxBlockZ = Mth.floor(Math.max(startZ, endZ));
      int traceBlockY = Mth.floor(traceY);
      float wallHeight = 0.0F;
      float nearestHitRadius = INITIAL_NEAREST_WALL_DISTANCE;

      for (int blockX = minBlockX;
         blockX <= maxBlockX;
         blockX++
      ) {
         for (int blockZ = minBlockZ;
            blockZ <= maxBlockZ;
            blockZ++
         ) {
            for (int blockY = traceBlockY;
               blockY >= traceBlockY - 1;
               blockY--
            ) {
               float hitHeight = clipWallBlock(
                  level,
                  mutablePos,
                  blockX,
                  blockY,
                  blockZ,
                  traceStart,
                  traceEnd,
                  baseY,
                  originX,
                  originZ,
                  hitRadiusOut
               );
               if (hitHeight > 0.0F && hitRadiusOut[0] < nearestHitRadius) {
                  nearestHitRadius = hitRadiusOut[0];
                  wallHeight = hitHeight;
               }
            }
         }
      }

      hitRadiusOut[0] = wallHeight > 0.0F ? nearestHitRadius : 0.0F;
      return wallHeight;
   }

   private static float maxNeighborPathDelta(float radius) {
      return Math.max(MIN_NEIGHBOR_PATH_DELTA, radius * NEIGHBOR_PATH_DELTA_RADIUS_FACTOR);
   }

   private JumpRingSystem() {
   }

   public static void reset() {
      rings.clear();
      wasOnGround = true;
      previousY = 0.0;
      hasGroundPosition = false;
      previousFallDistance = 0.0F;
      pendingJump = false;
      lastJumpRingAtMillis = 0L;
      lastLandingRingAtMillis = 0L;
      trackedPlayer = new WeakReference<>(null);
   }

   private static void emitRing(
      Level level,
      double x,
      double y,
      double z,
      sg.RenderEffectSettingsSnapshot settings,
      float impactIntensity,
      boolean landing
   ) {
      long nowMillis = System.currentTimeMillis();
      long lastEmissionAtMillis = landing ? lastLandingRingAtMillis : lastJumpRingAtMillis;
      if (nowMillis - lastEmissionAtMillis >= RING_EMISSION_INTERVAL_MILLIS
         && isValidWorldCoordinate(x)
         && isValidWorldCoordinate(y)
         && isValidWorldCoordinate(z)) {
         if (landing) {
            lastLandingRingAtMillis = nowMillis;
         } else {
            lastJumpRingAtMillis = nowMillis;
         }

         while (rings.size() >= 32) {
            rings.remove(0);
         }

         float radius = Math.max(
            MIN_RING_RADIUS, settings.jumpRingRadius * (landing ? Math.min(MAX_LANDING_RADIUS_FACTOR, LANDING_RADIUS_BASE + impactIntensity * LANDING_RADIUS_INTENSITY_FACTOR) : 1.0F)
         );
         rings.add(
            buildRing(
               level,
               x,
               y,
               z,
               radius,
               settings.jumpRingCliffSpill,
               impactIntensity,
               landing
            )
         );
      }
   }

   public static final class Ring {
      final long createdAtMillis = System.currentTimeMillis();
      final double x;
      final double y;
      final double z;
      final float[] maxPathDistances;
      final float[] wallHeights;
      final float[] wallCollisionWeights;
      final float[] pathRadii;
      final float[] pathHeights;
      final float[] pathDistances;
      final int[] pathPointCounts;
      final int pathStride;
      final float radialStep;
      final float radius;
      final float impactIntensity;
      final boolean landing;
      final float wavePhase;
      private static final long WAVE_PHASE_MODULUS_MILLIS = 6283L;
      private static final double WAVE_PHASE_TIME_SCALE = 1000.0;
      private static final float RADIAL_INTERPOLATION_EPSILON = 1.0E-5F;
      private static final float NORMAL_LENGTH_EPSILON = 1.0E-5F;
      private static final float INITIAL_SURFACE_HEIGHT = 0.05F;
      private static final float HEIGHT_INTERPOLATION_EPSILON = 1.0E-5F;

      public float progress(float lifespanMillis) {
         return (float)(System.currentTimeMillis() - this.createdAtMillis) / lifespanMillis;
      }

      private int findPathSegment(int angularIndex, float pathDistance) {
         int wrappedIndex = Math.floorMod(angularIndex, 128);
         int pathOffset = wrappedIndex * this.pathStride;
         int pointCount = this.pathPointCounts[wrappedIndex];
         int lowerIndex = 0;
         int upperIndex = pointCount - 1;

         while (lowerIndex < upperIndex) {
            int middleIndex = lowerIndex + upperIndex + 1 >> 1;
            if (this.pathDistances[pathOffset + middleIndex] <= pathDistance) {
               lowerIndex = middleIndex;
            } else {
               upperIndex = middleIndex - 1;
            }
         }

         return lowerIndex;
      }

      public double getZ() {
         return this.z;
      }

      public boolean isLanding() {
         return this.landing;
      }

      public float getRadialDistance(int angularIndex, float pathDistance) {
         if (pathDistance <= 0.0F) {
            return 0.0F;
         }

         int wrappedIndex = Math.floorMod(angularIndex, 128);
         int pathOffset = wrappedIndex * this.pathStride;
         int lastPointIndex = this.pathPointCounts[wrappedIndex] - 1;
         int segmentIndex = this.findPathSegment(angularIndex, pathDistance);
         if (segmentIndex >= lastPointIndex) {
            return this.pathRadii[pathOffset + lastPointIndex]
               + (pathDistance - this.pathDistances[pathOffset + lastPointIndex]);
         }

         float distanceSpan = this.pathDistances[pathOffset + segmentIndex + 1]
            - this.pathDistances[pathOffset + segmentIndex];
         float interpolation = distanceSpan <= RADIAL_INTERPOLATION_EPSILON
            ? 0.0F
            : (pathDistance - this.pathDistances[pathOffset + segmentIndex]) / distanceSpan;
         return Mth.lerp(
            interpolation,
            this.pathRadii[pathOffset + segmentIndex],
            this.pathRadii[pathOffset + segmentIndex + 1]
         );
      }

      public float getWallHeight(int angularIndex) {
         return this.wallHeights[Math.floorMod(angularIndex, this.wallHeights.length)];
      }

      public float getWallCollisionWeight(int angularIndex) {
         return this.wallCollisionWeights[Math.floorMod(angularIndex, this.wallCollisionWeights.length)];
      }

      public void sampleSurfaceNormal(int angularIndex, float pathDistance, float[] normalOut) {
         int wrappedIndex = Math.floorMod(angularIndex, 128);
         int pathOffset = wrappedIndex * this.pathStride;
         int lastPointIndex = this.pathPointCounts[wrappedIndex] - 1;
         int segmentIndex = Math.min(
            this.findPathSegment(angularIndex, pathDistance), Math.max(0, lastPointIndex - 1)
         );
         float radiusDelta = lastPointIndex <= 0
            ? 1.0F
            : this.pathRadii[pathOffset + segmentIndex + 1] - this.pathRadii[pathOffset + segmentIndex];
         float heightDelta = lastPointIndex <= 0
            ? 0.0F
            : this.pathHeights[pathOffset + segmentIndex + 1] - this.pathHeights[pathOffset + segmentIndex];
         float length = (float)Math.sqrt(
            radiusDelta * radiusDelta + heightDelta * heightDelta
         );
         if (length <= NORMAL_LENGTH_EPSILON) {
            normalOut[0] = 0.0F;
            normalOut[1] = 1.0F;
         } else {
            normalOut[0] = -heightDelta / length;
            normalOut[1] = radiusDelta / length;
         }
      }

      Ring(
         double x,
         double y,
         double z,
         float[] maxPathDistances,
         float[] wallHeights,
         float[] wallCollisionWeights,
         float[] pathRadii,
         float[] pathHeights,
         float[] pathDistances,
         int[] pathPointCounts,
         int pathStride,
         float radialStep,
         float radius,
         float impactIntensity,
         boolean landing
      ) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.maxPathDistances = maxPathDistances;
         this.wallHeights = wallHeights;
         this.wallCollisionWeights = wallCollisionWeights;
         this.pathRadii = pathRadii;
         this.pathHeights = pathHeights;
         this.pathDistances = pathDistances;
         this.pathPointCounts = pathPointCounts;
         this.pathStride = pathStride;
         this.radialStep = radialStep;
         this.radius = radius;
         this.impactIntensity = impactIntensity;
         this.landing = landing;
         this.wavePhase = (float)(this.createdAtMillis % WAVE_PHASE_MODULUS_MILLIS / WAVE_PHASE_TIME_SCALE);
      }

      public double getY() {
         return this.y;
      }

      public double getX() {
         return this.x;
      }

      public float getHeight(int angularIndex, float pathDistance) {
         if (pathDistance <= 0.0F) {
            return INITIAL_SURFACE_HEIGHT;
         }

         int wrappedIndex = Math.floorMod(angularIndex, 128);
         int pathOffset = wrappedIndex * this.pathStride;
         int lastPointIndex = this.pathPointCounts[wrappedIndex] - 1;
         int segmentIndex = this.findPathSegment(angularIndex, pathDistance);
         if (segmentIndex >= lastPointIndex) {
            return this.pathHeights[pathOffset + lastPointIndex];
         }

         float distanceSpan = this.pathDistances[pathOffset + segmentIndex + 1]
            - this.pathDistances[pathOffset + segmentIndex];
         float interpolation = distanceSpan <= HEIGHT_INTERPOLATION_EPSILON
            ? 0.0F
            : (pathDistance - this.pathDistances[pathOffset + segmentIndex]) / distanceSpan;
         return Mth.lerp(
            interpolation,
            this.pathHeights[pathOffset + segmentIndex],
            this.pathHeights[pathOffset + segmentIndex + 1]
         );
      }

      public float getImpactIntensity() {
         return this.impactIntensity;
      }

      public float getMaxPathDistance(int angularIndex) {
         return this.maxPathDistances[Math.floorMod(angularIndex, this.maxPathDistances.length)];
      }
   }
}
