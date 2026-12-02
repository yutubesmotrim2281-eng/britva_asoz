package sg;

import britva.client.render.particle.HitParticleAtlas;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class HitParticleBursts {
   private static final int кЛ = 24;
   private static final double Ь诶 = 0.75;
   private static final long 西西 = 4L;
   private static final int к_ = 6;
   private static final int км = 5;
   private static final int кШ = 4;
   private static final double Ь6 = 0.03;
   private static final List<sg.HitParticleBursts.Burst> bursts = new ArrayList<>();
   private static final Random random = new Random();
   private static final float[] collisionTimes = new float[3];
   private static final float ENTITY_HEIGHT_FRACTION = 0.6F;
   private static final long DUPLICATE_WINDOW_TICKS = 4L;

   public static void spawnAt(double x, double y, double z, long tick) {
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      if (settings.hitParticlesEnabled) {
         for (sg.HitParticleBursts.Burst burst : bursts) {
            if (tick - burst.createdTick <= DUPLICATE_WINDOW_TICKS
               && burst.isNearOrigin(x, y, z)) {
               return;
            }
         }

         while (bursts.size() >= 24) {
            bursts.remove(0);
         }

         bursts.add(
            new sg.HitParticleBursts.Burst(
               x, y, z, tick, settings
            )
         );
      }
   }

   public static void spawnForEntity(Entity entity, long tick) {
      spawnAt(
         entity.getX(),
         entity.getY() + entity.getBbHeight() * ENTITY_HEIGHT_FRACTION,
         entity.getZ(),
         tick
      );
   }

   public static List<sg.HitParticleBursts.Burst> getActiveBursts(long tick) {
      for (int index = bursts.size() - 1; index >= 0; index--) {
         if (tick - bursts.get(index).createdTick >= bursts.get(index).lifetimeTicks) {
            bursts.remove(index);
         }
      }

      return bursts;
   }

   public static final class Burst {
      final double originX;
      final double originY;
      final double originZ;
      final long createdTick;
      final int lifetimeTicks;
      final float[] azimuths;
      final float[] verticalComponents;
      final float[] speeds;
      final float[] spinAnglesAndRates;
      final float[] sizes;
      final int[] spriteIndices;
      final sg.HitParticleMotion motion;
      final int color;
      final float gravity;
      final float[] firstCollisionTimes;
      final float[] bounceSegments;
      final byte[] bounceCounts;
      private static final float MIN_SPEED = 0.01F;
      private static final float MIN_SIZE_OPERAND = 0.05F;
      private static final float DEFAULT_SIZE_OPERAND = 0.2F;
      private static final float AZIMUTH_RANDOM_FRACTION = 0.8F;
      private static final float FULL_CIRCLE_RADIANS = (float) (Math.PI * 2);
      private static final float MIN_SPEED_FACTOR = 0.45F;
      private static final float SPEED_RANDOM_FACTOR = 0.55F;
      private static final float SPIN_ANGLE_RANGE_DEGREES = 360.0F;
      private static final float SPIN_RATE_RANGE_DEGREES = 180.0F;
      private static final float MIN_SIZE_FACTOR = 0.7F;
      private static final float SIZE_RANDOM_FACTOR = 0.6F;
      private static final float NO_FIRST_COLLISION = Float.MAX_VALUE;
      private static final double ORIGIN_AABB_MIN_X_MARGIN = 0.02;
      private static final double ORIGIN_AABB_MIN_Y_MARGIN = 0.02;
      private static final double ORIGIN_AABB_MIN_Z_MARGIN = 0.02;
      private static final double ORIGIN_AABB_MAX_X_MARGIN = 0.02;
      private static final double ORIGIN_AABB_MAX_Y_MARGIN = 0.02;
      private static final double ORIGIN_AABB_MAX_Z_MARGIN = 0.02;
      private static final float SECONDS_PER_TICK = 0.05F;
      private static final float BOUNCE_RADIUS_SIZE_FACTOR = 0.5F;
      private static final double MIN_TRACE_DISTANCE = 1.0E-6;
      private static final float VELOCITY_SAMPLE_DELTA_SECONDS = 0.005F;
      private static final float NO_BOUNCE_STOP_TIME = Float.MAX_VALUE;
      private static final float MOVING_BOUNCE_END_TIME = Float.MAX_VALUE;
      private static final double DUPLICATE_X_DISTANCE = 0.75;
      private static final double DUPLICATE_Y_DISTANCE = 0.75;
      private static final double DUPLICATE_Z_DISTANCE = 0.75;
      private static final double TRACE_MISS_FRACTION = -1.0;

      private void prepareCollisions(int particleCount) {
         Arrays.fill(this.firstCollisionTimes, NO_FIRST_COLLISION);
         Minecraft minecraft = Minecraft.getInstance();
         ClientLevel level = minecraft.level;
         if (level != null && minecraft.player != null) {
            AABB originBox = new AABB(
               this.originX - ORIGIN_AABB_MIN_X_MARGIN, this.originY - ORIGIN_AABB_MIN_Y_MARGIN, this.originZ - ORIGIN_AABB_MIN_Z_MARGIN, this.originX + ORIGIN_AABB_MAX_X_MARGIN, this.originY + ORIGIN_AABB_MAX_Y_MARGIN, this.originZ + ORIGIN_AABB_MAX_Z_MARGIN
            );
            if (level.noCollision(originBox)) {
               float durationSeconds = this.lifetimeTicks * SECONDS_PER_TICK;
               float scaledGravity = this.gravity * this.motion.getGravityScale();
               float[] normalOrOffset = new float[3];
               float[] velocity = new float[3];
               float[] segments = new float[28];
               sg.BounceTrajectorySampler.CollisionTrace collisionTrace = (fromX, fromY, fromZ, toX, toY, toZ, normal) -> {
                  Vec3 start = new Vec3(fromX, fromY, fromZ);
                  Vec3 end = new Vec3(toX, toY, toZ);
                  BlockHitResult hit = level.clip(
                     new ClipContext(
                        start,
                        end,
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,
                        minecraft.player
                     )
                  );
                  if (hit.getType() == HitResult.Type.MISS) {
                     return TRACE_MISS_FRACTION;
                  }

                  Direction face = hit.getDirection();
                  normal[0] = face.getStepX();
                  normal[1] = face.getStepY();
                  normal[2] = face.getStepZ();
                  return traceHitFraction(start, end, hit.getLocation());
               };

               for (int particleIndex = 0; particleIndex < particleCount; particleIndex++) {
                  BlockHitResult hit = this.traceMotionInterval(
                     level,
                     minecraft,
                     particleIndex,
                     0.0F,
                     durationSeconds,
                     6,
                     normalOrOffset,
                     sg.HitParticleBursts.collisionTimes
                  );
                  if (hit != null) {
                     BlockHitResult refinedHit = this.traceMotionInterval(
                        level,
                        minecraft,
                        particleIndex,
                        sg.HitParticleBursts.collisionTimes[0],
                        sg.HitParticleBursts.collisionTimes[1],
                        5,
                        normalOrOffset,
                        sg.HitParticleBursts.collisionTimes
                     );
                     if (refinedHit != null) {
                        hit = refinedHit;
                     }

                     float collisionSeconds = sg.HitParticleBursts.collisionTimes[2];
                     this.evaluateVelocity(velocity, particleIndex, collisionSeconds);
                     Vec3 hitLocation = hit.getLocation();
                     Direction face = hit.getDirection();
                     normalOrOffset[0] = face.getStepX();
                     normalOrOffset[1] = face.getStepY();
                     normalOrOffset[2] = face.getStepZ();
                     int bounceCount = sg.BounceTrajectorySampler.build(
                        collisionSeconds,
                        hitLocation.x,
                        hitLocation.y,
                        hitLocation.z,
                        velocity[0],
                        velocity[1],
                        velocity[2],
                        normalOrOffset,
                        scaledGravity,
                        durationSeconds,
                        this.sizes[particleIndex] * BOUNCE_RADIUS_SIZE_FACTOR,
                        collisionTrace,
                        segments,
                        4
                     );
                     if (bounceCount > 0) {
                        this.firstCollisionTimes[particleIndex] = collisionSeconds;
                        this.bounceCounts[particleIndex] = (byte)bounceCount;
                        int particleSegmentBase = particleIndex * 4 * 7;

                        for (int segmentIndex = 0; segmentIndex < bounceCount; segmentIndex++) {
                           int segmentOffset = segmentIndex * 7;
                           this.bounceSegments[particleSegmentBase + segmentOffset] = segments[segmentOffset];
                           this.bounceSegments[particleSegmentBase + segmentOffset + 1] = (float)(
                              segments[segmentOffset + 1] - this.originX
                           );
                           this.bounceSegments[particleSegmentBase + segmentOffset + 2] = (float)(
                              segments[segmentOffset + 2] - this.originY
                           );
                           this.bounceSegments[particleSegmentBase + segmentOffset + 3] = (float)(
                              segments[segmentOffset + 3] - this.originZ
                           );
                           this.bounceSegments[particleSegmentBase + segmentOffset + 4] = segments[segmentOffset
                              + 4];
                           this.bounceSegments[particleSegmentBase + segmentOffset + 5] = segments[segmentOffset
                              + 5];
                           this.bounceSegments[particleSegmentBase + segmentOffset + 6] = segments[segmentOffset
                              + 6];
                        }
                     }
                  }
               }
            }
         }
      }

      public int getParticleCount() {
         return this.spriteIndices.length;
      }

      public HitParticleAtlas.Sprite getSprite(int particleIndex) {
         return HitParticleAtlas.Sprite.byIndex(this.spriteIndices[particleIndex]);
      }

      boolean isNearOrigin(double x, double y, double z) {
         return Math.abs(this.originX - x) < DUPLICATE_X_DISTANCE
            && Math.abs(this.originY - y) < DUPLICATE_Y_DISTANCE
            && Math.abs(this.originZ - z) < DUPLICATE_Z_DISTANCE;
      }

      private float getStoppedAt(int particleIndex) {
         int bounceCount = this.bounceCounts[particleIndex];
         if (bounceCount <= 0) {
            return NO_BOUNCE_STOP_TIME;
         }

         int lastSegmentOffset = (particleIndex * 4 + bounceCount - 1) * 7;
         return this.bounceSegments[lastSegmentOffset + 4] == 0.0F
               && this.bounceSegments[lastSegmentOffset + 5] == 0.0F
               && this.bounceSegments[lastSegmentOffset + 6] == 0.0F
            ? this.bounceSegments[lastSegmentOffset]
            : MOVING_BOUNCE_END_TIME;
      }

      public float getProgress(long tick, float partialTick) {
         return Mth.clamp(((float)(tick - this.createdTick) + partialTick) / this.lifetimeTicks, 0.0F, 1.0F);
      }

      private void evaluateVelocity(float[] velocity, int particleIndex, float timeSeconds) {
         float sampleDelta = VELOCITY_SAMPLE_DELTA_SECONDS;
         float beforeSeconds = Math.max(0.0F, timeSeconds - sampleDelta);
         float afterSeconds = timeSeconds + sampleDelta;
         float[] beforeOffset = new float[3];
         float[] afterOffset = new float[3];
         this.motion
            .evaluateOffset(
               beforeOffset,
               this.azimuths[particleIndex],
               this.verticalComponents[particleIndex],
               this.speeds[particleIndex],
               beforeSeconds,
               this.gravity
            );
         this.motion
            .evaluateOffset(
               afterOffset,
               this.azimuths[particleIndex],
               this.verticalComponents[particleIndex],
               this.speeds[particleIndex],
               afterSeconds,
               this.gravity
            );
         float inverseTimeDelta = 1.0F / (afterSeconds - beforeSeconds);
         velocity[0] = (afterOffset[0] - beforeOffset[0]) * inverseTimeDelta;
         velocity[1] = (afterOffset[1] - beforeOffset[1]) * inverseTimeDelta;
         velocity[2] = (afterOffset[2] - beforeOffset[2]) * inverseTimeDelta;
      }

      private BlockHitResult traceMotionInterval(
         ClientLevel level,
         Minecraft minecraft,
         int particleIndex,
         float startSeconds,
         float endSeconds,
         int steps,
         float[] offset,
         float[] collisionTimes
      ) {
         double previousX;
         double previousY;
         double previousZ;
         if (startSeconds <= 0.0F) {
            previousX = this.originX;
            previousY = this.originY;
            previousZ = this.originZ;
         } else {
            this.motion
               .evaluateOffset(
                  offset,
                  this.azimuths[particleIndex],
                  this.verticalComponents[particleIndex],
                  this.speeds[particleIndex],
                  startSeconds,
                  this.gravity
               );
            previousX = this.originX + offset[0];
            previousY = this.originY + offset[1];
            previousZ = this.originZ + offset[2];
         }

         float previousSeconds = startSeconds;

         for (int step = 1; step <= steps; step++) {
            float sampleSeconds = startSeconds
               + (endSeconds - startSeconds) * step / steps;
            this.motion
               .evaluateOffset(
                  offset,
                  this.azimuths[particleIndex],
                  this.verticalComponents[particleIndex],
                  this.speeds[particleIndex],
                  sampleSeconds,
                  this.gravity
               );
            Vec3 start = new Vec3(previousX, previousY, previousZ);
            Vec3 end = new Vec3(
               this.originX + offset[0], this.originY + offset[1], this.originZ + offset[2]
            );
            BlockHitResult hit = level.clip(
               new ClipContext(
                  start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, minecraft.player
               )
            );
            if (hit.getType() != HitResult.Type.MISS) {
               collisionTimes[0] = previousSeconds;
               collisionTimes[1] = sampleSeconds;
               collisionTimes[2] = previousSeconds
                  + (sampleSeconds - previousSeconds)
                     * (float)traceHitFraction(start, end, hit.getLocation());
               return hit;
            }

            previousX = end.x;
            previousY = end.y;
            previousZ = end.z;
            previousSeconds = sampleSeconds;
         }

         return null;
      }

      Burst(
         double x,
         double y,
         double z,
         long tick,
         sg.RenderEffectSettings settings
      ) {
         this.originX = x;
         this.originY = y;
         this.originZ = z;
         this.createdTick = tick;
         this.lifetimeTicks = Math.max(2, settings.hitParticleLifetimeTicks);
         this.motion = settings.hitParticleMotion;
         this.color = settings.hitParticleColor;
         this.gravity = Math.max(0.0F, settings.hitParticleGravity);
         int particleCount = Mth.clamp(settings.hitParticleCount, 1, 64);
         this.azimuths = new float[particleCount];
         this.verticalComponents = new float[particleCount];
         this.speeds = new float[particleCount];
         this.spinAnglesAndRates = new float[particleCount * 2];
         this.sizes = new float[particleCount];
         this.spriteIndices = new int[particleCount];
         this.firstCollisionTimes = new float[particleCount];
         this.bounceSegments = new float[particleCount * 4 * 7];
         this.bounceCounts = new byte[particleCount];
         float baseSpeed = Math.max(MIN_SPEED, settings.hitParticleSpeed);
         float minimumSizeOperand = MIN_SIZE_OPERAND;
         Objects.requireNonNull(settings);
         float baseSize = Math.max(minimumSizeOperand, DEFAULT_SIZE_OPERAND);

         for (int particleIndex = 0; particleIndex < particleCount; particleIndex++) {
            this.azimuths[particleIndex] = (particleIndex + sg.HitParticleBursts.random.nextFloat() * AZIMUTH_RANDOM_FRACTION)
               / particleCount
               * FULL_CIRCLE_RADIANS;
            this.verticalComponents[particleIndex] = sg.HitParticleBursts.random.nextFloat() * 2.0F - 1.0F;
            this.speeds[particleIndex] = baseSpeed * (MIN_SPEED_FACTOR + sg.HitParticleBursts.random.nextFloat() * SPEED_RANDOM_FACTOR);
            this.spinAnglesAndRates[particleIndex * 2] = sg.HitParticleBursts.random.nextFloat() * SPIN_ANGLE_RANGE_DEGREES;
            this.spinAnglesAndRates[particleIndex * 2 + 1] = (sg.HitParticleBursts.random.nextFloat() * 2.0F - 1.0F) * SPIN_RATE_RANGE_DEGREES;
            this.sizes[particleIndex] = baseSize * (MIN_SIZE_FACTOR + sg.HitParticleBursts.random.nextFloat() * SIZE_RANDOM_FACTOR);
            this.spriteIndices[particleIndex] = settings.hitParticleSprite < 0
               ? sg.HitParticleBursts.random.nextInt(HitParticleAtlas.Sprite.count())
               : settings.hitParticleSprite;
         }

         this.prepareCollisions(particleCount);
      }

      public float getSize(int particleIndex) {
         return this.sizes[particleIndex];
      }

      private static double traceHitFraction(Vec3 start, Vec3 end, Vec3 hit) {
         double traceDistance = start.distanceTo(end);
         return traceDistance < MIN_TRACE_DISTANCE
            ? 0.0
            : Math.min(1.0, start.distanceTo(hit) / traceDistance);
      }

      public int getColor() {
         return this.color;
      }

      public void evaluateOffset(float[] offset, int particleIndex, float timeSeconds) {
         if (timeSeconds < this.firstCollisionTimes[particleIndex]) {
            this.motion
               .evaluateOffset(
                  offset,
                  this.azimuths[particleIndex],
                  this.verticalComponents[particleIndex],
                  this.speeds[particleIndex],
                  timeSeconds,
                  this.gravity
               );
         } else {
            sg.BounceTrajectorySampler.evaluate(
               this.bounceSegments,
               this.bounceCounts[particleIndex],
               timeSeconds,
               this.gravity * this.motion.getGravityScale(),
               offset,
               particleIndex * 4 * 7
            );
         }
      }

      public float getSpinDegrees(int particleIndex, float timeSeconds) {
         float spinSeconds = Math.min(timeSeconds, this.getStoppedAt(particleIndex));
         return this.spinAnglesAndRates[particleIndex * 2] + this.spinAnglesAndRates[particleIndex * 2 + 1] * spinSeconds;
      }
   }
}
