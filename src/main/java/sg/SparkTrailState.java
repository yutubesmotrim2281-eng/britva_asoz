package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class SparkTrailState {
   static final double SPARK_SPACING = 0.1;
   static final double SPARK_SPACING_SQUARED = 0.010000000000000002;
   private static final double TELEPORT_DISTANCE_SQUARED = 64.0;
   private static final int MAX_SPARKS = 2048;
   private static final List<sg.SparkTrailState.Spark> sparks = new ArrayList<>(256);
   private static Vec3 previousPosition;
   private static double sampleX;
   private static double sampleY;
   private static double sampleZ;
   private static boolean sampleInitialized;
   private static final double RESET_DISTANCE_SQUARED = 64.0;
   private static final float PLAYER_HEIGHT_RATIO = 0.45F;
   private static final float MIN_HEIGHT_MULTIPLIER = 0.01F;
   private static final float MIN_LIFESPAN_SECONDS = 0.2F;
   private static final float MAX_LIFESPAN_SECONDS = 8.0F;
   private static final float MILLIS_PER_SECOND = 1000.0F;
   private static final double MIN_SAMPLE_DISTANCE_SQUARED = 0.010000000000000002;
   private static final double SAMPLE_STEP = 0.1;
   private static final double SPAWN_TRAIL_X_OFFSET = 1.5;
   private static final double SPAWN_TRAIL_Y_OFFSET = 1.5;
   private static final double SPAWN_TRAIL_Z_OFFSET = 1.5;
   private static final float MIN_REVEAL_START = 0.01F;
   private static final double SPAWN_Y_OFFSET = 0.4;

   private static void sampleMovement(Vec3 position, float size, sg.RenderEffectSettingsSnapshot settings) {
      double dx = position.x - sampleX;
      double dy = position.y - sampleY;
      double dz = position.z - sampleZ;

      for (double distanceSquared = dx * dx
            + dy * dy
            + dz * dz;
         distanceSquared >= MIN_SAMPLE_DISTANCE_SQUARED && sparks.size() < 2048;
         distanceSquared = dx * dx
            + dy * dy
            + dz * dz
      ) {
         double stepFactor = SAMPLE_STEP / Math.sqrt(distanceSquared);
         double stepX = dx * stepFactor;
         double stepY = dy * stepFactor;
         double stepZ = dz * stepFactor;
         spawn(
            sampleX - stepX * SPAWN_TRAIL_X_OFFSET,
            sampleY - stepY * SPAWN_TRAIL_Y_OFFSET,
            sampleZ - stepZ * SPAWN_TRAIL_Z_OFFSET,
            size,
            settings
         );
         sampleX += stepX;
         sampleY += stepY;
         sampleZ += stepZ;
         dx = position.x - sampleX;
         dy = position.y - sampleY;
         dz = position.z - sampleZ;
      }
   }

   public static long lifespanMillis(sg.RenderEffectSettingsSnapshot settings) {
      return (long)(Mth.clamp(settings.sparkLifespanSeconds, MIN_LIFESPAN_SECONDS, MAX_LIFESPAN_SECONDS) * MILLIS_PER_SECOND);
   }

   private SparkTrailState() {
   }

   private static void spawn(
      double x,
      double y,
      double z,
      float size,
      sg.RenderEffectSettingsSnapshot settings
   ) {
      ThreadLocalRandom random = ThreadLocalRandom.current();
      float revealStart = Mth.clamp(settings.sparkRevealStart, MIN_REVEAL_START, 1.0F);
      int spawnCount = Mth.clamp(settings.sparkDensity, 1, 32);

      for (int index = 0; index < spawnCount; index++) {
         sparks.add(
            new sg.SparkTrailState.Spark(
               x,
               y + SPAWN_Y_OFFSET,
               z,
               size,
               revealStart,
               random
            )
         );
      }
   }

   public static void clear() {
      sparks.clear();
      previousPosition = null;
      sampleInitialized = false;
   }

   private static void prune(long nowMillis, long lifespanMillis) {
      for (int index = sparks.size() - 1; index >= 0; index--) {
         sg.SparkTrailState.Spark spark = sparks.get(index);
         if (nowMillis - spark.createdAtMillis > lifespanMillis) {
            sparks.remove(index);
         }
      }

      int overflow = sparks.size() - 2048;
      if (overflow > 0) {
         sparks.subList(0, overflow).clear();
      }
   }

   public static List<sg.SparkTrailState.Spark> update(Minecraft minecraft, float partialTick) {
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      if (settings.sparkTrailsEnabled && minecraft.level != null && minecraft.player != null) {
         LocalPlayer player = minecraft.player;
         if (player.isFallFlying()) {
            clear();
            return sparks;
         }

         if (!settings.sparkFirstPerson && minecraft.options.getCameraType().isFirstPerson()) {
            clear();
            return sparks;
         }

         Vec3 position = player.getPosition(partialTick);
         if (previousPosition != null && position.distanceToSqr(previousPosition) > RESET_DISTANCE_SQUARED) {
            clear();
         }

         previousPosition = position;
         long nowMillis = System.currentTimeMillis();
         long lifespanMillis = lifespanMillis(settings);
         prune(nowMillis, lifespanMillis);
         if (!sampleInitialized) {
            sampleX = position.x;
            sampleY = position.y;
            sampleZ = position.z;
            sampleInitialized = true;
         }

         if (!minecraft.isPaused()) {
            sampleMovement(
               position,
               player.getBbHeight() * PLAYER_HEIGHT_RATIO * Math.max(MIN_HEIGHT_MULTIPLIER, settings.sparkSize),
               settings
            );
         }

         return sparks;
      } else {
         clear();
         return sparks;
      }
   }

   public static final class Spark {
      final long createdAtMillis = System.currentTimeMillis();
      final double x;
      final double y;
      final double z;
      final float baseSize;
      final float revealStart;
      final float sizeJitter;
      final float riseDistance;
      final float initialRotation;
      final float rotationSpeed;
      final float pulsePhase;
      final double driftX;
      final double driftZ;
      final float swayPhase;
      private static final double MIN_X_JITTER = -0.3;
      private static final double MAX_X_JITTER = 0.3;
      private static final double MIN_Y_JITTER = -1.0;
      private static final double MAX_Y_JITTER = 0.2;
      private static final double MIN_Z_JITTER = -0.3;
      private static final double MAX_Z_JITTER = 0.3;
      private static final double MIN_SIZE_JITTER = 0.88;
      private static final double MAX_SIZE_JITTER = 1.14;
      private static final double MIN_RISE_DISTANCE = 0.05;
      private static final double MAX_RISE_DISTANCE = 0.22;
      private static final double MIN_INITIAL_ROTATION = -45.0;
      private static final double MAX_INITIAL_ROTATION = 45.0;
      private static final double MIN_ROTATION_SPEED = -38.0;
      private static final double MAX_ROTATION_SPEED = 38.0;
      private static final float PULSE_PHASE_RANGE = (float) (Math.PI * 2);
      private static final double NEGATIVE_DRIFT_DIRECTION = -1.0;
      private static final double MIN_DRIFT_ANGLE = -Math.PI / 4;
      private static final double MAX_DRIFT_ANGLE = Math.PI / 4;
      private static final float SWAY_PHASE_RANGE = (float) (Math.PI * 2);

      Spark(
         double x,
         double y,
         double z,
         float size,
         float revealStart,
         ThreadLocalRandom random
      ) {
         this.x = x + random.nextDouble(MIN_X_JITTER, MAX_X_JITTER);
         this.y = y + random.nextDouble(MIN_Y_JITTER, MAX_Y_JITTER);
         this.z = z + random.nextDouble(MIN_Z_JITTER, MAX_Z_JITTER);
         this.baseSize = size;
         this.revealStart = revealStart;
         this.sizeJitter = (float)random.nextDouble(MIN_SIZE_JITTER, MAX_SIZE_JITTER);
         this.riseDistance = (float)random.nextDouble(MIN_RISE_DISTANCE, MAX_RISE_DISTANCE);
         this.initialRotation = (float)random.nextDouble(MIN_INITIAL_ROTATION, MAX_INITIAL_ROTATION);
         this.rotationSpeed = (float)random.nextDouble(MIN_ROTATION_SPEED, MAX_ROTATION_SPEED);
         this.pulsePhase = random.nextFloat() * PULSE_PHASE_RANGE;
         double driftDirection = random.nextBoolean() ? 1.0 : NEGATIVE_DRIFT_DIRECTION;
         double driftAngle = random.nextDouble(MIN_DRIFT_ANGLE, MAX_DRIFT_ANGLE);
         this.driftX = driftDirection * Math.cos(driftAngle);
         this.driftZ = driftDirection * Math.sin(driftAngle);
         this.swayPhase = random.nextFloat() * SWAY_PHASE_RANGE;
      }

      public long ageMillis(long nowMillis) {
         return nowMillis - this.createdAtMillis;
      }
   }
}
