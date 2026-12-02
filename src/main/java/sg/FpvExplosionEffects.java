package sg;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class FpvExplosionEffects {
   private static final Random random = sg.ExplosionParticleSystem.RANDOM;
   private static final double MIN_NORMAL_LENGTH_SQUARED = 1.0E-6;
   private static final double EXPLOSION_NORMAL_OFFSET = 0.35;
   private static final float FLASH_END_SIZE = 8.5F;
   private static final double SECONDARY_FLASH_Y_OFFSET = 0.4;
   private static final float SECONDARY_FLASH_START_SIZE = 3.0F;
   private static final float SECONDARY_FLASH_END_SIZE = 6.0F;
   private static final float SECONDARY_FLASH_ALPHA = 0.7F;
   private static final double FIREBALL_POSITION_SPREAD = 0.35;
   private static final float FIREBALL_START_SIZE = 0.7F;
   private static final float FIREBALL_END_SIZE = 4.3F;
   private static final float FIREBALL_SIZE_STEP = 0.6F;
   private static final double FIREBALL_NORMAL_VELOCITY = 0.03;
   private static final double FIREBALL_UPWARD_VELOCITY = 0.05;
   private static final float FIREBALL_FRAME_OFFSET_RANGE = 0.15F;
   private static final float FIREBALL_ROTATION_RANGE = 360.0F;
   private static final float FIREBALL_SPIN_CENTER = 0.5F;
   private static final float FIREBALL_SPIN_RANGE = 7.0F;
   private static final int FIREBALL_SEED_BOUND = 100000;
   private static final float SHOCK_START_SIZE = 0.5F;
   private static final float SHOCK_END_SIZE = 10.0F;
   private static final double RING_NORMAL_OFFSET = 0.1;
   private static final float RING_START_SIZE = 0.8F;
   private static final float RING_END_SIZE = 12.0F;
   private static final double GROUND_RING_NORMAL_Y_LIMIT = 0.5;
   private static final double GROUND_RING_TRACE_DISTANCE = 4.0;
   private static final double GROUND_RING_MAX_DISTANCE = 4.0;
   private static final double GROUND_RING_SURFACE_OFFSET = 0.05;
   private static final float GROUND_RING_END_SIZE = 10.0F;
   private static final float GROUND_RING_ALPHA = 0.7F;
   private static final float SPARK_COUNT_SCALE = 85.0F;
   private static final double SPARK_NORMAL_BIAS = 0.7;
   private static final double SPARK_UPWARD_BIAS = 0.55;
   private static final double SPARK_POSITION_SPREAD = 0.3;
   private static final double SPARK_MIN_SPEED = 0.35;
   private static final double SPARK_SPEED_RANGE = 1.15;
   private static final float SPARK_MIN_SIZE = 0.045F;
   private static final float SPARK_SIZE_RANGE = 0.05F;
   private static final float SPARK_GRAVITY = 0.055F;
   private static final float SPARK_DRAG = 0.045F;
   private static final int SPARK_SEED_BOUND = 100000;
   private static final float DEBRIS_COUNT_SCALE = 26.0F;
   private static final double DEBRIS_NORMAL_BIAS = 0.9;
   private static final double DEBRIS_UPWARD_BIAS = 0.7;
   private static final double DEBRIS_POSITION_SPREAD = 0.25;
   private static final double DEBRIS_MIN_SPEED = 0.18;
   private static final double DEBRIS_SPEED_RANGE = 0.55;
   private static final float DEBRIS_MIN_SIZE = 0.09F;
   private static final float DEBRIS_SIZE_RANGE = 0.14F;
   private static final float DEBRIS_GRAVITY = 0.075F;
   private static final float DEBRIS_DRAG = 0.02F;
   private static final float DEBRIS_ROTATION_RANGE = 360.0F;
   private static final float DEBRIS_SPIN_CENTER = 0.5F;
   private static final float DEBRIS_SPIN_RANGE = 40.0F;
   private static final int DEBRIS_SEED_BOUND = 100000;
   private static final float DEBRIS_FALLBACK_RED = 0.35F;
   private static final float DEBRIS_FALLBACK_GREEN = 0.32F;
   private static final float DEBRIS_FALLBACK_BLUE = 0.3F;
   private static final double SHARD_UPWARD_BIAS = 0.5;
   private static final double SHARD_POSITION_SPREAD = 0.2;
   private static final double SHARD_MIN_SPEED = 0.25;
   private static final double SHARD_SPEED_RANGE = 0.5;
   private static final float SHARD_MIN_SIZE = 0.05F;
   private static final float SHARD_SIZE_RANGE = 0.08F;
   private static final float SHARD_GRAVITY = 0.07F;
   private static final float SHARD_DRAG = 0.02F;
   private static final float SHARD_ROTATION_RANGE = 360.0F;
   private static final float SHARD_SPIN_CENTER = 0.5F;
   private static final float SHARD_SPIN_RANGE = 50.0F;
   private static final int SHARD_SEED_BOUND = 100000;
   private static final float CORE_SMOKE_COUNT_SCALE = 14.0F;
   private static final double CORE_SMOKE_POSITION_SPREAD = 0.5;
   private static final double CORE_SMOKE_X_VELOCITY_RANGE = 0.02;
   private static final double CORE_SMOKE_MIN_UPWARD_VELOCITY = 0.1;
   private static final double CORE_SMOKE_UPWARD_VELOCITY_RANGE = 0.06;
   private static final double CORE_SMOKE_Z_VELOCITY_RANGE = 0.02;
   private static final float CORE_SMOKE_RISE_ACCELERATION = 0.01F;
   private static final float CORE_SMOKE_START_SIZE = 0.9F;
   private static final float CORE_SMOKE_END_SIZE = 2.6F;
   private static final float CORE_SMOKE_MIN_GRAY = 0.26F;
   private static final float CORE_SMOKE_GRAY_RANGE = 0.14F;
   private static final float OUTER_SMOKE_COUNT_SCALE = 22.0F;
   private static final double OUTER_SMOKE_Y_OFFSET = 1.2;
   private static final double OUTER_SMOKE_POSITION_SPREAD = 0.8;
   private static final double OUTER_SMOKE_RADIAL_VELOCITY = 0.05;
   private static final double OUTER_SMOKE_MIN_UPWARD_VELOCITY = 0.055;
   private static final double OUTER_SMOKE_UPWARD_VELOCITY_RANGE = 0.04;
   private static final float OUTER_SMOKE_RISE_ACCELERATION = 0.006F;
   private static final float OUTER_SMOKE_START_SIZE = 1.1F;
   private static final float OUTER_SMOKE_END_SIZE = 3.6F;
   private static final float OUTER_SMOKE_MIN_GRAY = 0.34F;
   private static final float OUTER_SMOKE_GRAY_RANGE = 0.2F;
   private static final double GROUND_DUST_TRACE_DISTANCE = 5.0;
   private static final double GROUND_DUST_MAX_DISTANCE = 5.0;
   private static final double GROUND_DUST_SURFACE_OFFSET = 0.1;
   private static final double GROUND_DUST_ANGLE_DIVISOR = 18.0;
   private static final double GROUND_DUST_PI = Math.PI;
   private static final double GROUND_DUST_FULL_TURN_SCALE = 2.0;
   private static final double GROUND_DUST_RING_RADIUS = 0.8;
   private static final double GROUND_DUST_RADIAL_SPEED = 0.28;
   private static final double GROUND_DUST_UPWARD_SPEED = 0.02;
   private static final float GROUND_DUST_START_SIZE = 0.7F;
   private static final float GROUND_DUST_END_SIZE = 2.2F;
   private static final float GROUND_DUST_ALPHA = 0.5F;
   private static final float GROUND_DUST_RED = 0.52F;
   private static final float GROUND_DUST_GREEN = 0.47F;
   private static final float GROUND_DUST_BLUE = 0.4F;
   private static final float GROUND_DUST_DRAG = 0.09F;
   private static final int GROUND_DUST_SEED_BOUND = 100000;
   private static final double FLAME_TRACE_DISTANCE = 1.6;
   private static final double FLAME_SURFACE_OFFSET = 0.02;
   private static final float FLAME_MIN_SIZE = 0.28F;
   private static final float FLAME_SIZE_RANGE = 0.22F;
   private static final float FLAME_FRAME_OFFSET_RANGE = 8.0F;
   private static final int FLAME_SEED_BOUND = 100000;
   private static final double SECONDARY_FIREBALL_POSITION_SPREAD = 1.4;
   private static final float SECONDARY_FIREBALL_START_SIZE = 0.3F;
   private static final float SECONDARY_FIREBALL_END_SIZE = 1.3F;
   private static final float SECONDARY_FIREBALL_FRAME_OFFSET_RANGE = 0.2F;
   private static final int SECONDARY_FIREBALL_SEED_BOUND = 100000;
   private static final double SECONDARY_SPARK_MIN_SPEED = 0.3;
   private static final double SECONDARY_SPARK_SPEED_RANGE = 0.5;
   private static final float SECONDARY_SPARK_SIZE = 0.04F;
   private static final float SECONDARY_SPARK_GRAVITY = 0.05F;
   private static final float SECONDARY_SPARK_DRAG = 0.05F;
   private static final int SECONDARY_SPARK_SEED_BOUND = 100000;
   private static final float SMOKE_DRAG = 0.04F;
   private static final float SMOKE_ROTATION_RANGE = 360.0F;
   private static final float SMOKE_SPIN_CENTER = 0.5F;
   private static final float SMOKE_SPIN_RANGE = 3.5F;
   private static final int SMOKE_SEED_BOUND = 100000;
   private static final float SMOKE_ALPHA = 0.85F;
   private static final double SCORCH_DOWN_DIRECTION = -1.0;
   private static final double SCORCH_WEST_DIRECTION = -1.0;
   private static final double SCORCH_NORTH_DIRECTION = -1.0;
   private static final double SCORCH_TRACE_DISTANCE = 3.2;
   private static final double SCORCH_MIN_SIZE = 0.8;
   private static final double SCORCH_SIZE_SCALE = 2.6;
   private static final double SCORCH_DISTANCE_SIZE_DECAY = 0.5;
   private static final float SCORCH_ALPHA = 0.85F;
   private static final float SCORCH_ROTATION_RANGE = 360.0F;
   private static final double CRASH_DUST_POSITION_SPREAD = 0.2;
   private static final double CRASH_DUST_SPEED = 0.08;
   private static final double CRASH_DUST_UPWARD_SPEED = 0.03;
   private static final float CRASH_DUST_START_SIZE = 0.3F;
   private static final float CRASH_DUST_END_SIZE = 0.9F;
   private static final float CRASH_DUST_ALPHA = 0.4F;
   private static final float CRASH_DUST_RED = 0.5F;
   private static final float CRASH_DUST_GREEN = 0.47F;
   private static final float CRASH_DUST_BLUE = 0.42F;
   private static final float CRASH_DUST_DRAG = 0.08F;
   private static final int CRASH_DUST_SEED_BOUND = 100000;
   private static final double CRASH_SPARK_SPEED = 0.2;
   private static final float CRASH_SPARK_SIZE = 0.035F;
   private static final float CRASH_SPARK_GRAVITY = 0.05F;
   private static final float CRASH_SPARK_DRAG = 0.06F;
   private static final int CRASH_SPARK_SEED_BOUND = 100000;
   private static final double CRASH_STEAM_POSITION_SPREAD = 0.3;
   private static final double CRASH_STEAM_X_VELOCITY_RANGE = 0.02;
   private static final double CRASH_STEAM_MIN_UPWARD_VELOCITY = 0.09;
   private static final double CRASH_STEAM_UPWARD_VELOCITY_RANGE = 0.05;
   private static final double CRASH_STEAM_Z_VELOCITY_RANGE = 0.02;
   private static final float CRASH_STEAM_START_SIZE = 0.25F;
   private static final float CRASH_STEAM_END_SIZE = 1.1F;
   private static final float CRASH_STEAM_ALPHA = 0.5F;
   private static final float CRASH_STEAM_GRAY = 0.95F;
   private static final float CRASH_STEAM_RISE_ACCELERATION = 0.004F;
   private static final float CRASH_STEAM_DRAG = 0.05F;
   private static final int CRASH_STEAM_SEED_BOUND = 100000;
   private static final double STEAM_SPARK_SPEED = 0.25;
   private static final double STEAM_SPARK_UPWARD_SPEED = 0.1;
   private static final float STEAM_SPARK_SIZE = 0.03F;
   private static final float STEAM_SPARK_GRAVITY = 0.06F;
   private static final float STEAM_SPARK_DRAG = 0.04F;
   private static final int STEAM_SPARK_SEED_BOUND = 100000;
   private static final double SYMMETRIC_RANDOM_RANGE = 2.0;
   private static final double MIN_RANDOM_DIRECTION_LENGTH_SQUARED = 1.0E-6;

   private static Vec3 randomDirection() {
      Vec3 direction;
      do {
         direction = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
      } while (!(direction.lengthSqr() > MIN_RANDOM_DIRECTION_LENGTH_SQUARED));

      return direction.normalize();
   }

   private FpvExplosionEffects() {
   }

   private static double distanceToGround(Level level, Vec3 position, double maxDistance) {
      BlockHitResult hit = level.clip(
         new ClipContext(
            position,
            position.add(0.0, -maxDistance, 0.0),
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            Minecraft.getInstance().player
         )
      );
      return hit.getType() == HitResult.Type.BLOCK
         ? position.y - hit.getLocation().y
         : maxDistance;
   }

   public static void spawnExplosion(
      Level level,
      Vec3 position,
      Vec3 normal,
      Vec3 incomingVelocity,
      BlockHitResult hit
   ) {
      if (level != null) {
         float scale = (float)sg.FpvDroneSettings.get().explosionEffectScale;
         Vec3 up = new Vec3(0.0, 1.0, 0.0);
         Vec3 outward = normal.lengthSqr() > MIN_NORMAL_LENGTH_SQUARED ? normal.normalize() : up;
         Vec3 origin = position.add(outward.scale(EXPLOSION_NORMAL_OFFSET));
         sg.FpvSoundController.playExplosion(origin);
         sg.ExplosionParticleState flash = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.FLASH, origin, 5);
         flash.startSize = 2.0F * scale;
         flash.endSize = FLASH_END_SIZE * scale;
         flash.frameCount = 1;
         sg.ExplosionParticleSystem.addParticle(flash);
         sg.ExplosionParticleState secondaryFlash = new sg.ExplosionParticleState(
            sg.ExplosionParticleState.Type.FLASH, origin.add(0.0, SECONDARY_FLASH_Y_OFFSET * scale, 0.0), 9
         );
         secondaryFlash.delayTicks = 1;
         secondaryFlash.startSize = SECONDARY_FLASH_START_SIZE * scale;
         secondaryFlash.endSize = SECONDARY_FLASH_END_SIZE * scale;
         secondaryFlash.alpha = SECONDARY_FLASH_ALPHA;
         sg.ExplosionParticleSystem.addParticle(secondaryFlash);

         for (int fireballIndex = 0; fireballIndex < 3; fireballIndex++) {
            sg.ExplosionParticleState fireball = new sg.ExplosionParticleState(
               sg.ExplosionParticleState.Type.FIREBALL, origin.add(randomOffset(FIREBALL_POSITION_SPREAD * scale)), 15 + fireballIndex * 2
            );
            fireball.delayTicks = fireballIndex;
            fireball.startSize = FIREBALL_START_SIZE * scale;
            fireball.endSize = (FIREBALL_END_SIZE - fireballIndex * FIREBALL_SIZE_STEP) * scale;
            fireball.velocity = outward.scale(FIREBALL_NORMAL_VELOCITY).add(0.0, FIREBALL_UPWARD_VELOCITY, 0.0);
            fireball.frameCount = 16;
            fireball.frameOffset = random.nextFloat() * FIREBALL_FRAME_OFFSET_RANGE;
            fireball.rotationDegrees = random.nextFloat() * FIREBALL_ROTATION_RANGE;
            fireball.angularVelocityDegrees = (random.nextFloat() - FIREBALL_SPIN_CENTER) * FIREBALL_SPIN_RANGE;
            fireball.seed = random.nextInt(FIREBALL_SEED_BOUND);
            sg.ExplosionParticleSystem.addParticle(fireball);
         }

         sg.ExplosionParticleState shockSphere = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.SHOCK_SPHERE, origin, 8);
         shockSphere.startSize = SHOCK_START_SIZE * scale;
         shockSphere.endSize = SHOCK_END_SIZE * scale;
         sg.ExplosionParticleSystem.addParticle(shockSphere);
         sg.ExplosionParticleState ring = new sg.ExplosionParticleState(
            sg.ExplosionParticleState.Type.RING, position.add(outward.scale(RING_NORMAL_OFFSET)), 10
         );
         ring.surfaceNormal = outward;
         ring.startSize = RING_START_SIZE * scale;
         ring.endSize = RING_END_SIZE * scale;
         sg.ExplosionParticleSystem.addParticle(ring);
         if (Math.abs(outward.y) < GROUND_RING_NORMAL_Y_LIMIT) {
            double groundDistance = distanceToGround(level, origin, GROUND_RING_TRACE_DISTANCE);
            if (groundDistance < GROUND_RING_MAX_DISTANCE) {
               sg.ExplosionParticleState groundRing = new sg.ExplosionParticleState(
                  sg.ExplosionParticleState.Type.RING, origin.add(0.0, -groundDistance + GROUND_RING_SURFACE_OFFSET, 0.0), 12
               );
               groundRing.delayTicks = 1;
               groundRing.surfaceNormal = up;
               groundRing.startSize = 1.0F * scale;
               groundRing.endSize = GROUND_RING_END_SIZE * scale;
               groundRing.alpha = GROUND_RING_ALPHA;
               sg.ExplosionParticleSystem.addParticle(groundRing);
            }
         }

         int sparkCount = (int)(SPARK_COUNT_SCALE * scale);

         for (int sparkIndex = 0; sparkIndex < sparkCount; sparkIndex++) {
            Vec3 sparkDirection = randomDirection().add(outward.scale(SPARK_NORMAL_BIAS)).add(0.0, SPARK_UPWARD_BIAS, 0.0).normalize();
            sg.ExplosionParticleState spark = new sg.ExplosionParticleState(
               sg.ExplosionParticleState.Type.SPARK, origin.add(randomOffset(SPARK_POSITION_SPREAD)), 22 + random.nextInt(28)
            );
            spark.delayTicks = random.nextInt(3);
            spark.velocity = sparkDirection.scale(SPARK_MIN_SPEED + random.nextDouble() * SPARK_SPEED_RANGE * scale);
            spark.startSize = SPARK_MIN_SIZE + random.nextFloat() * SPARK_SIZE_RANGE;
            spark.gravity = SPARK_GRAVITY;
            spark.drag = SPARK_DRAG;
            spark.seed = random.nextInt(SPARK_SEED_BOUND);
            sg.ExplosionParticleSystem.addParticle(spark);
         }

         BlockState impactState = null;
         if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
            impactState = level.getBlockState(hit.getBlockPos());
         }

         TextureAtlasSprite impactSprite = impactState != null && !impactState.isAir()
            ? Minecraft.getInstance().getBlockRenderer().getBlockModel(impactState).getParticleIcon()
            : null;
         int debrisCount = (int)(DEBRIS_COUNT_SCALE * scale);

         for (int debrisIndex = 0; debrisIndex < debrisCount; debrisIndex++) {
            Vec3 debrisDirection = randomDirection().add(outward.scale(DEBRIS_NORMAL_BIAS)).add(0.0, DEBRIS_UPWARD_BIAS, 0.0).normalize();
            sg.ExplosionParticleState debris = new sg.ExplosionParticleState(
               sg.ExplosionParticleState.Type.DEBRIS, position.add(randomOffset(DEBRIS_POSITION_SPREAD)), 50 + random.nextInt(50)
            );
            debris.velocity = debrisDirection.scale(DEBRIS_MIN_SPEED + random.nextDouble() * DEBRIS_SPEED_RANGE * scale);
            debris.startSize = debris.endSize = DEBRIS_MIN_SIZE + random.nextFloat() * DEBRIS_SIZE_RANGE;
            debris.gravity = DEBRIS_GRAVITY;
            debris.drag = DEBRIS_DRAG;
            debris.rotationDegrees = random.nextFloat() * DEBRIS_ROTATION_RANGE;
            debris.angularVelocityDegrees = (random.nextFloat() - DEBRIS_SPIN_CENTER) * DEBRIS_SPIN_RANGE;
            debris.seed = random.nextInt(DEBRIS_SEED_BOUND);
            debris.sprite = impactSprite;
            if (impactSprite == null) {
               debris.red = DEBRIS_FALLBACK_RED;
               debris.green = DEBRIS_FALLBACK_GREEN;
               debris.blue = DEBRIS_FALLBACK_BLUE;
            }

            sg.ExplosionParticleSystem.addParticle(debris);
         }

         for (int shardIndex = 0; shardIndex < 13; shardIndex++) {
            Vec3 shardDirection = randomDirection().add(0.0, SHARD_UPWARD_BIAS, 0.0).normalize();
            sg.ExplosionParticleState shard = new sg.ExplosionParticleState(
               sg.ExplosionParticleState.Type.SHARD, origin.add(randomOffset(SHARD_POSITION_SPREAD)), 60 + random.nextInt(40)
            );
            shard.velocity = shardDirection.scale(SHARD_MIN_SPEED + random.nextDouble() * SHARD_SPEED_RANGE);
            shard.startSize = shard.endSize = SHARD_MIN_SIZE + random.nextFloat() * SHARD_SIZE_RANGE;
            shard.gravity = SHARD_GRAVITY;
            shard.drag = SHARD_DRAG;
            shard.rotationDegrees = random.nextFloat() * SHARD_ROTATION_RANGE;
            shard.angularVelocityDegrees = (random.nextFloat() - SHARD_SPIN_CENTER) * SHARD_SPIN_RANGE;
            shard.seed = random.nextInt(SHARD_SEED_BOUND);
            sg.ExplosionParticleSystem.addParticle(shard);
         }

         int coreSmokeCount = (int)(CORE_SMOKE_COUNT_SCALE * scale);

         for (int coreSmokeIndex = 0; coreSmokeIndex < coreSmokeCount; coreSmokeIndex++) {
            sg.ExplosionParticleState coreSmoke = createSmoke(origin.add(randomOffset(CORE_SMOKE_POSITION_SPREAD * scale)), 150 + random.nextInt(90));
            coreSmoke.delayTicks = 2 + random.nextInt(8);
            coreSmoke.velocity = new Vec3(randomSigned(CORE_SMOKE_X_VELOCITY_RANGE), CORE_SMOKE_MIN_UPWARD_VELOCITY + random.nextDouble() * CORE_SMOKE_UPWARD_VELOCITY_RANGE, randomSigned(CORE_SMOKE_Z_VELOCITY_RANGE));
            coreSmoke.gravity = CORE_SMOKE_RISE_ACCELERATION;
            coreSmoke.startSize = CORE_SMOKE_START_SIZE * scale;
            coreSmoke.endSize = CORE_SMOKE_END_SIZE * scale;
            float coreGray = CORE_SMOKE_MIN_GRAY + random.nextFloat() * CORE_SMOKE_GRAY_RANGE;
            coreSmoke.red = coreSmoke.green = coreSmoke.blue = coreGray;
            sg.ExplosionParticleSystem.addParticle(coreSmoke);
         }

         int outerSmokeCount = (int)(OUTER_SMOKE_COUNT_SCALE * scale);

         for (int outerSmokeIndex = 0; outerSmokeIndex < outerSmokeCount; outerSmokeIndex++) {
            Vec3 outerDirection = randomDirection();
            sg.ExplosionParticleState outerSmoke = createSmoke(
               origin.add(0.0, OUTER_SMOKE_Y_OFFSET * scale, 0.0)
                  .add(outerDirection.scale(OUTER_SMOKE_POSITION_SPREAD * scale)),
               170 + random.nextInt(120)
            );
            outerSmoke.delayTicks = 6 + random.nextInt(10);
            outerSmoke.velocity = outerDirection.scale(OUTER_SMOKE_RADIAL_VELOCITY).add(0.0, OUTER_SMOKE_MIN_UPWARD_VELOCITY + random.nextDouble() * OUTER_SMOKE_UPWARD_VELOCITY_RANGE, 0.0);
            outerSmoke.gravity = OUTER_SMOKE_RISE_ACCELERATION;
            outerSmoke.startSize = OUTER_SMOKE_START_SIZE * scale;
            outerSmoke.endSize = OUTER_SMOKE_END_SIZE * scale;
            float outerGray = OUTER_SMOKE_MIN_GRAY + random.nextFloat() * OUTER_SMOKE_GRAY_RANGE;
            outerSmoke.red = outerSmoke.green = outerSmoke.blue = outerGray;
            sg.ExplosionParticleSystem.addParticle(outerSmoke);
         }

         double groundDustDistance = distanceToGround(level, origin, GROUND_DUST_TRACE_DISTANCE);
         if (groundDustDistance < GROUND_DUST_MAX_DISTANCE) {
            Vec3 groundPosition = origin.add(0.0, -groundDustDistance + GROUND_DUST_SURFACE_OFFSET, 0.0);

            for (int dustIndex = 0; dustIndex < 18; dustIndex++) {
               double angle = dustIndex / GROUND_DUST_ANGLE_DIVISOR * GROUND_DUST_PI * GROUND_DUST_FULL_TURN_SCALE;
               Vec3 radialDirection = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
               sg.ExplosionParticleState groundDust = new sg.ExplosionParticleState(
                  sg.ExplosionParticleState.Type.DUST, groundPosition.add(radialDirection.scale(GROUND_DUST_RING_RADIUS)), 30 + random.nextInt(25)
               );
               groundDust.delayTicks = 1;
               groundDust.velocity = radialDirection.scale(GROUND_DUST_RADIAL_SPEED * scale).add(0.0, GROUND_DUST_UPWARD_SPEED, 0.0);
               groundDust.startSize = GROUND_DUST_START_SIZE;
               groundDust.endSize = GROUND_DUST_END_SIZE;
               groundDust.alpha = GROUND_DUST_ALPHA;
               groundDust.red = GROUND_DUST_RED;
               groundDust.green = GROUND_DUST_GREEN;
               groundDust.blue = GROUND_DUST_BLUE;
               groundDust.drag = GROUND_DUST_DRAG;
               groundDust.frameCount = 16;
               groundDust.frameOffset = random.nextFloat();
               groundDust.seed = random.nextInt(GROUND_DUST_SEED_BOUND);
               sg.ExplosionParticleSystem.addParticle(groundDust);
            }
         }

         spawnScorchMarks(level, origin, scale);
         int flameCount = 0;

         for (int flameAttempt = 0; flameAttempt < 14 && flameCount < 8; flameAttempt++) {
            Vec3 flameEndpoint = origin.add(randomDirection().scale(FLAME_TRACE_DISTANCE * scale));
            BlockHitResult flameHit = level.clip(
               new ClipContext(
                  origin, flameEndpoint, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, Minecraft.getInstance().player
               )
            );
            if (flameHit.getType() == HitResult.Type.BLOCK) {
               sg.ExplosionParticleState flame = new sg.ExplosionParticleState(
                  sg.ExplosionParticleState.Type.FLAME, flameHit.getLocation().add(0.0, FLAME_SURFACE_OFFSET, 0.0), 90 + random.nextInt(90)
               );
               flame.delayTicks = 4 + random.nextInt(12);
               flame.startSize = flame.endSize = FLAME_MIN_SIZE + random.nextFloat() * FLAME_SIZE_RANGE;
               flame.frameOffset = random.nextFloat() * FLAME_FRAME_OFFSET_RANGE;
               flame.seed = random.nextInt(FLAME_SEED_BOUND);
               sg.ExplosionParticleSystem.addParticle(flame);
               flameCount++;
            }
         }

         if (flameCount > 0) {
            sg.FpvSoundController.playCrackle(origin);
         }

         for (int secondaryIndex = 0; secondaryIndex < 3; secondaryIndex++) {
            Vec3 secondaryOrigin = origin.add(randomOffset(SECONDARY_FIREBALL_POSITION_SPREAD * scale));
            sg.ExplosionParticleState secondaryFireball = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.FIREBALL, secondaryOrigin, 9);
            secondaryFireball.delayTicks = 8 + secondaryIndex * 7 + random.nextInt(4);
            secondaryFireball.startSize = SECONDARY_FIREBALL_START_SIZE * scale;
            secondaryFireball.endSize = SECONDARY_FIREBALL_END_SIZE * scale;
            secondaryFireball.frameCount = 16;
            secondaryFireball.frameOffset = random.nextFloat() * SECONDARY_FIREBALL_FRAME_OFFSET_RANGE;
            secondaryFireball.seed = random.nextInt(SECONDARY_FIREBALL_SEED_BOUND);
            sg.ExplosionParticleSystem.addParticle(secondaryFireball);

            for (int secondarySparkIndex = 0; secondarySparkIndex < 10; secondarySparkIndex++) {
               sg.ExplosionParticleState secondarySpark = new sg.ExplosionParticleState(
                  sg.ExplosionParticleState.Type.SPARK, secondaryOrigin, 16 + random.nextInt(14)
               );
               secondarySpark.delayTicks = secondaryFireball.delayTicks;
               secondarySpark.velocity = randomDirection().scale(SECONDARY_SPARK_MIN_SPEED + random.nextDouble() * SECONDARY_SPARK_SPEED_RANGE);
               secondarySpark.startSize = SECONDARY_SPARK_SIZE;
               secondarySpark.gravity = SECONDARY_SPARK_GRAVITY;
               secondarySpark.drag = SECONDARY_SPARK_DRAG;
               secondarySpark.seed = random.nextInt(SECONDARY_SPARK_SEED_BOUND);
               sg.ExplosionParticleSystem.addParticle(secondarySpark);
            }
         }

         sg.FpvSoundController.queueFarExplosion(origin);
      }
   }

   public static void spawnCrashDust(Vec3 position) {
      for (int dustIndex = 0; dustIndex < 8; dustIndex++) {
         sg.ExplosionParticleState dust = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.DUST, position.add(randomOffset(CRASH_DUST_POSITION_SPREAD)), 16 + random.nextInt(12));
         dust.velocity = randomDirection().scale(CRASH_DUST_SPEED).add(0.0, CRASH_DUST_UPWARD_SPEED, 0.0);
         dust.startSize = CRASH_DUST_START_SIZE;
         dust.endSize = CRASH_DUST_END_SIZE;
         dust.alpha = CRASH_DUST_ALPHA;
         dust.red = CRASH_DUST_RED;
         dust.green = CRASH_DUST_GREEN;
         dust.blue = CRASH_DUST_BLUE;
         dust.drag = CRASH_DUST_DRAG;
         dust.frameCount = 16;
         dust.frameOffset = random.nextFloat();
         dust.seed = random.nextInt(CRASH_DUST_SEED_BOUND);
         sg.ExplosionParticleSystem.addParticle(dust);
      }

      for (int sparkIndex = 0; sparkIndex < 6; sparkIndex++) {
         sg.ExplosionParticleState spark = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.SPARK, position, 10 + random.nextInt(8));
         spark.velocity = randomDirection().scale(CRASH_SPARK_SPEED);
         spark.startSize = CRASH_SPARK_SIZE;
         spark.gravity = CRASH_SPARK_GRAVITY;
         spark.drag = CRASH_SPARK_DRAG;
         spark.seed = random.nextInt(CRASH_SPARK_SEED_BOUND);
         sg.ExplosionParticleSystem.addParticle(spark);
      }
   }

   private static Vec3 randomOffset(double radius) {
      return new Vec3(randomSigned(radius), randomSigned(radius), randomSigned(radius));
   }

   private static void spawnScorchMarks(Level level, Vec3 position, float scale) {
      Vec3[] directions = new Vec3[]{
         new Vec3(0.0, SCORCH_DOWN_DIRECTION, 0.0), new Vec3(0.0, 1.0, 0.0), new Vec3(1.0, 0.0, 0.0), new Vec3(SCORCH_WEST_DIRECTION, 0.0, 0.0), new Vec3(0.0, 0.0, 1.0), new Vec3(0.0, 0.0, SCORCH_NORTH_DIRECTION)
      };

      for (Vec3 direction : directions) {
         BlockHitResult hit = level.clip(
            new ClipContext(
               position,
               position.add(direction.scale(SCORCH_TRACE_DISTANCE * scale)),
               ClipContext.Block.COLLIDER,
               ClipContext.Fluid.NONE,
               Minecraft.getInstance().player
            )
         );
         if (hit.getType() == HitResult.Type.BLOCK) {
            sg.ExplosionParticleState scorch = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.SCORCH, hit.getLocation(), 600);
            scorch.surfaceNormal = Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i());
            double distance = hit.getLocation().distanceTo(position);
            scorch.startSize = scorch.endSize = (float)Math.max(
               SCORCH_MIN_SIZE, SCORCH_SIZE_SCALE * scale - distance * SCORCH_DISTANCE_SIZE_DECAY
            );
            scorch.alpha = SCORCH_ALPHA;
            scorch.rotationDegrees = random.nextFloat() * SCORCH_ROTATION_RANGE;
            sg.ExplosionParticleSystem.addParticle(scorch);
         }
      }
   }

   public static void spawnCrashSteam(Vec3 position) {
      for (int steamIndex = 0; steamIndex < 12; steamIndex++) {
         sg.ExplosionParticleState steam = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.STEAM, position.add(randomOffset(CRASH_STEAM_POSITION_SPREAD)), 24 + random.nextInt(20));
         steam.delayTicks = random.nextInt(6);
         steam.velocity = new Vec3(randomSigned(CRASH_STEAM_X_VELOCITY_RANGE), CRASH_STEAM_MIN_UPWARD_VELOCITY + random.nextDouble() * CRASH_STEAM_UPWARD_VELOCITY_RANGE, randomSigned(CRASH_STEAM_Z_VELOCITY_RANGE));
         steam.startSize = CRASH_STEAM_START_SIZE;
         steam.endSize = CRASH_STEAM_END_SIZE;
         steam.alpha = CRASH_STEAM_ALPHA;
         steam.red = steam.green = steam.blue = CRASH_STEAM_GRAY;
         steam.gravity = CRASH_STEAM_RISE_ACCELERATION;
         steam.drag = CRASH_STEAM_DRAG;
         steam.frameCount = 16;
         steam.frameOffset = random.nextFloat();
         steam.seed = random.nextInt(CRASH_STEAM_SEED_BOUND);
         sg.ExplosionParticleSystem.addParticle(steam);
      }

      for (int sparkIndex = 0; sparkIndex < 10; sparkIndex++) {
         sg.ExplosionParticleState spark = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.SPARK, position, 8 + random.nextInt(8));
         spark.velocity = randomDirection().scale(STEAM_SPARK_SPEED).add(0.0, STEAM_SPARK_UPWARD_SPEED, 0.0);
         spark.startSize = STEAM_SPARK_SIZE;
         spark.gravity = STEAM_SPARK_GRAVITY;
         spark.drag = STEAM_SPARK_DRAG;
         spark.seed = random.nextInt(STEAM_SPARK_SEED_BOUND);
         sg.ExplosionParticleSystem.addParticle(spark);
      }
   }

   private static double randomSigned(double radius) {
      return (random.nextDouble() * SYMMETRIC_RANDOM_RANGE - 1.0) * radius;
   }

   private static sg.ExplosionParticleState createSmoke(Vec3 position, int lifetime) {
      sg.ExplosionParticleState smoke = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.SMOKE, position, lifetime);
      smoke.drag = SMOKE_DRAG;
      smoke.frameCount = 16;
      smoke.frameOffset = random.nextFloat();
      smoke.rotationDegrees = random.nextFloat() * SMOKE_ROTATION_RANGE;
      smoke.angularVelocityDegrees = (random.nextFloat() - SMOKE_SPIN_CENTER) * SMOKE_SPIN_RANGE;
      smoke.seed = random.nextInt(SMOKE_SEED_BOUND);
      smoke.alpha = SMOKE_ALPHA;
      return smoke;
   }
}
