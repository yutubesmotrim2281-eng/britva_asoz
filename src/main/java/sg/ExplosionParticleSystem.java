package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class ExplosionParticleSystem {
   private static final List<sg.ExplosionParticleState> particles = new ArrayList<>(1024);
   public static final Random RANDOM = new Random();
   private static final String Йя = "fpv/fireball.png";
   private static final String ЙЭ = "fpv/smoke.png";
   private static final String ЙД = "fpv/flame.png";
   private static final String Й弟 = "fpv/flash.png";
   private static final String Йт = "fpv/shockwave.png";
   private static final String Й7 = "fpv/spark.png";
   private static final String Йщ = "fpv/scorch.png";
   private static final String ЙЖ = "fpv/drone.png";
   private static float partialTick;
   private static Vec3 cameraPosition = Vec3.ZERO;
   private static Vector3f cameraLeft = new Vector3f();
   private static Vector3f cameraUp = new Vector3f();
   private static Vector3f cameraLook = new Vector3f();
   private static Level level;
   private static final float SMOKE_NOISE_TIME_SCALE = 0.06F;
   private static final double SMOKE_NOISE_X_AMPLITUDE = 0.002;
   private static final double SMOKE_NOISE_Z_AMPLITUDE = 0.002;
   private static final double SPARK_RESTITUTION = 0.35;
   private static final float SPARK_SMOKE_PROBABILITY = 0.4F;
   private static final float SPARK_SMOKE_START_SIZE = 0.1F;
   private static final float SPARK_SMOKE_END_SIZE = 0.3F;
   private static final float SPARK_SMOKE_ALPHA = 0.25F;
   private static final float SPARK_SMOKE_GRAY = 0.35F;
   private static final double SPARK_SMOKE_UPWARD_SPEED = 0.01;
   private static final float SPARK_SMOKE_DRAG = 0.05F;
   private static final double DEBRIS_RESTITUTION = 0.4;
   private static final double BUOYANCY_BASE_FACTOR = 0.4;
   private static final double BUOYANCY_LIFETIME_FACTOR = 0.6;
   private static final double COLLISION_MIN_X_EXTENT = 0.02;
   private static final double COLLISION_MIN_Y_EXTENT = 0.02;
   private static final double COLLISION_MIN_Z_EXTENT = 0.02;
   private static final double COLLISION_MAX_X_EXTENT = 0.02;
   private static final double COLLISION_MAX_Y_EXTENT = 0.02;
   private static final double COLLISION_MAX_Z_EXTENT = 0.02;
   private static final double BOUNCE_X_DRAG = 0.6;
   private static final double BOUNCE_Z_DRAG = 0.6;
   private static final double GROUND_VERTICAL_SPEED_LIMIT = 0.02;
   private static final double GROUND_X_DRAG = 0.5;
   private static final double GROUND_Z_DRAG = 0.5;
   private static final float BOUNCE_SPIN_DRAG = 0.5F;
   private static final String FLASH_BATCH_TEXTURE = "fpv/flash.png";
   private static final String FIREBALL_BATCH_TEXTURE = "fpv/fireball.png";
   private static final float FLASH_GREEN = 0.95F;
   private static final float FLASH_BLUE = 0.85F;
   private static final String SHOCKWAVE_TEXTURE = "fpv/shockwave.png";
   private static final double SHOCK_SPHERE_FADE_POWER = 1.6;
   private static final float SHOCK_SPHERE_ALPHA = 0.55F;
   private static final double RING_FADE_POWER = 1.7;
   private static final float RING_ALPHA = 0.8F;
   private static final float RING_ALPHA_CUTOFF = 0.01F;
   private static final double RING_SURFACE_OFFSET = 0.03;
   private static final String SPARK_TEXTURE = "fpv/spark.png";
   private static final double SPARK_FADE_POWER = 0.7;
   private static final float SPARK_ALPHA_CUTOFF = 0.02F;
   private static final double SPARK_MIN_SPEED = 1.0E-4;
   private static final double SPARK_FALLBACK_Y_VELOCITY = -0.01;
   private static final double SPARK_SPEED_LENGTH_SCALE = 3.0;
   private static final double SPARK_MIN_LENGTH_FACTOR = 0.12;
   private static final double SPARK_MAX_LENGTH_FACTOR = 1.4;
   private static final double SPARK_SIZE_LENGTH_SCALE = 6.0;
   private static final double SPARK_SIDE_EPSILON_SQUARED = 1.0E-6;
   private static final double SPARK_BACK_HALF_LENGTH = 0.5;
   private static final double SPARK_FRONT_HALF_LENGTH = 0.5;
   private static final float SPARK_GREEN_BASE = 0.55F;
   private static final float SPARK_GREEN_LIFETIME_SCALE = 0.45F;
   private static final float SPARK_BLUE_BASE = 0.15F;
   private static final float SPARK_BLUE_LIFETIME_SCALE = 0.35F;
   private static final String FLAME_TEXTURE = "fpv/flame.png";
   private static final float FLAME_FADE_IN_END = 0.15F;
   private static final float FLAME_FADE_IN_DURATION = 0.15F;
   private static final float FLAME_FADE_OUT_START = 0.6F;
   private static final float FLAME_ALPHA_CUTOFF = 0.02F;
   private static final double FLAME_HORIZONTAL_EPSILON = 1.0E-4;
   private static final float FLAME_HALF_WIDTH_FACTOR = 0.5F;
   private static final float FLAME_HEIGHT_FACTOR = 1.35F;
   private static final String SMOKE_TEXTURE = "fpv/smoke.png";
   private static final float SMOKE_ALPHA_CUTOFF = 0.01F;
   private static final float SMOKE_HOT_GLOW_DURATION_TICKS = 18.0F;
   private static final float SMOKE_FULLBRIGHT_GLOW_THRESHOLD = 0.05F;
   private static final float SMOKE_RED_GLOW_BLEND = 0.8F;
   private static final float SMOKE_HOT_GREEN = 0.55F;
   private static final float SMOKE_GREEN_GLOW_BLEND = 0.8F;
   private static final float SMOKE_HOT_BLUE = 0.25F;
   private static final float SMOKE_BLUE_GLOW_BLEND = 0.8F;
   private static final String SCORCH_TEXTURE = "fpv/scorch.png";
   private static final float SCORCH_FADE_OUT_START = 0.7F;
   private static final float SCORCH_FADE_OUT_ORIGIN = 0.7F;
   private static final float SCORCH_FADE_OUT_DURATION = 0.3F;
   private static final float SCORCH_ALPHA_CUTOFF = 0.01F;
   private static final double SCORCH_SURFACE_OFFSET = 0.02;
   private static final String SHARD_TEXTURE = "fpv/drone.png";
   private static final float FIREBALL_FADE_IN_END = 0.12F;
   private static final float FIREBALL_FADE_IN_DURATION = 0.12F;
   private static final float FIREBALL_FADE_OUT_ORIGIN = 0.12F;
   private static final float FIREBALL_FADE_OUT_DURATION = 0.88F;
   private static final double FIREBALL_FADE_OUT_POWER = 1.35;
   private static final float SMOKE_FADE_IN_END = 0.08F;
   private static final float SMOKE_FADE_IN_DURATION = 0.08F;
   private static final float SMOKE_FADE_OUT_ORIGIN = 0.08F;
   private static final float SMOKE_FADE_OUT_DURATION = 0.92F;
   private static final double SMOKE_FADE_OUT_POWER = 0.9;
   private static final int BLOCK_LIGHT_MASK = 65535;
   private static final int SKY_LIGHT_MASK = 65535;
   private static final float FULL_LIGHT_VALUE = 240.0F;
   private static final float MIN_WORLD_BRIGHTNESS = 0.25F;
   private static final float WORLD_BRIGHTNESS_RANGE = 0.75F;
   private static final float BILLBOARD_ALPHA_CUTOFF = 0.01F;
   private static final double SURFACE_NORMAL_AXIS_THRESHOLD = 0.9;
   private static final float DEBRIS_FADE_OUT_START = 0.85F;
   private static final float DEBRIS_FADE_OUT_ORIGIN = 0.85F;
   private static final float DEBRIS_FADE_OUT_DURATION = 0.15F;
   private static final float DEBRIS_ALPHA_CUTOFF = 0.02F;
   private static final float DEBRIS_U_SEED_DIVISOR = 100.0F;
   private static final float DEBRIS_U_CROP_SCALE = 0.5F;
   private static final float DEBRIS_V_SEED_DIVISOR = 100.0F;
   private static final float DEBRIS_V_CROP_SCALE = 0.5F;
   private static final float DEBRIS_U_CROP_WIDTH = 0.5F;
   private static final float DEBRIS_V_CROP_HEIGHT = 0.5F;
   private static final float SHARD_V0 = 0.625F;
   private static final float SHARD_U1 = 0.125F;
   private static final float SHARD_V1 = 0.75F;
   private static final float CUBE_HALF_SIZE_FACTOR = 0.5F;
   private static final float CUBE_SECOND_ROTATION_SCALE = 0.63F;
   private static final float CUBE_POSITIVE_X_SHADE = 0.75F;
   private static final float CUBE_NEGATIVE_X_SHADE = 0.75F;
   private static final float CUBE_NEGATIVE_Z_SHADE = 0.62F;
   private static final float CUBE_POSITIVE_Z_SHADE = 0.62F;
   private static final float CUBE_NEGATIVE_Y_SHADE = 0.5F;
   private static final float DRONE_DUST_EMISSION_PROBABILITY = 0.65F;
   private static final double DRONE_DUST_ANGLE_PI = Math.PI;
   private static final double DRONE_DUST_FULL_TURN_FACTOR = 2.0;
   private static final double DRONE_DUST_RADIAL_OFFSET = 0.3;
   private static final double DRONE_DUST_BASE_SPEED = 0.1;
   private static final double DRONE_DUST_THROTTLE_SPEED_FACTOR = 0.12;
   private static final double DRONE_DUST_UPWARD_SPEED = 0.015;
   private static final float DRONE_DUST_START_SIZE = 0.25F;
   private static final float DRONE_DUST_END_SIZE = 0.8F;
   private static final float DRONE_DUST_ALPHA_FACTOR = 0.3F;
   private static final float DRONE_DUST_RED = 0.65F;
   private static final float DRONE_DUST_GREEN = 0.55F;
   private static final float DRONE_DUST_BLUE = 0.42F;
   private static final float DRONE_DUST_DRAG = 0.1F;
   private static final float DRONE_DUST_BUOYANCY = 0.001F;
   private static final float DRONE_DUST_ROTATION_RANGE = 360.0F;
   private static final float DRONE_DUST_SPIN_CENTER = 0.5F;
   private static final float DRONE_DUST_SPIN_RANGE = 6.0F;
   private static final int DRONE_DUST_SEED_BOUND = 100000;

   private static float fireballAlpha(float progress) {
      return progress < FIREBALL_FADE_IN_END ? progress / FIREBALL_FADE_IN_DURATION : (float)Math.pow(1.0F - (progress - FIREBALL_FADE_OUT_ORIGIN) / FIREBALL_FADE_OUT_DURATION, FIREBALL_FADE_OUT_POWER);
   }

   private static float sizeProgress(sg.ExplosionParticleState particle, float progress) {
      return switch (particle.type) {
         case FIREBALL, FLASH, SHOCK_SPHERE, RING -> sg.AnimationMath.easeOutCubic(progress);
         default -> progress;
      };
   }

   private static boolean bindTexture(String texturePath) {
      DynamicTexture texture = sg.ClientTextureCache.get(texturePath);
      if (texture == null) {
         return false;
      }

      RenderSystem.setShaderTexture(0, texture.getId());
      return true;
   }

   private static void drawMesh(BufferBuilder buffer) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
      }
   }

   public static boolean isEmpty() {
      return particles.isEmpty();
   }

   public static int getParticleCount() {
      return particles.size();
   }

   public static void clear() {
      particles.clear();
   }

   private static BufferBuilder beginTexturedQuads() {
      return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
   }

   private static void renderFlames() {
      if (bindTexture(FLAME_TEXTURE)) {
         BufferBuilder buffer = beginTexturedQuads();

         for (sg.ExplosionParticleState particle : particles) {
            if (particle.type == sg.ExplosionParticleState.Type.FLAME && particle.hasStarted() && particle.ageTicks > 0) {
               float progress = particle.progress(partialTick);
               float alpha = (
                     progress < FLAME_FADE_IN_END ? progress / FLAME_FADE_IN_DURATION : 1.0F - sg.AnimationMath.smoothstep(FLAME_FADE_OUT_START, 1.0F, progress)
                  )
                  * particle.alpha;
               if (!(alpha <= FLAME_ALPHA_CUTOFF)) {
                  float leftX = cameraLeft.x;
                  float leftZ = cameraLeft.z;
                  float horizontalLeftLength = (float)Math.sqrt(
                     leftX * leftX + leftZ * leftZ
                  );
                  if (!(horizontalLeftLength < FLAME_HORIZONTAL_EPSILON)) {
                     leftX /= horizontalLeftLength;
                     leftZ /= horizontalLeftLength;
                     int atlasColumns = 4;
                     int atlasRows = 2;
                     int frameCount = 8;
                     int frameIndex = (int)(
                        (particle.ageTicks / 2.0F + particle.frameOffset * frameCount) % frameCount
                     );
                     float u0 = (float)(frameIndex % atlasColumns) / atlasColumns;
                     float v0 = (float)(frameIndex / atlasColumns) / atlasRows;
                     float u1 = u0 + 1.0F / atlasColumns;
                     float v1 = v0 + 1.0F / atlasRows;
                     Vec3 cameraRelativePosition = particle.interpolatedPosition(partialTick).subtract(cameraPosition);
                     float size = sg.AnimationMath.lerp(
                        particle.startSize, particle.endSize, progress
                     );
                     float halfWidth = size * FLAME_HALF_WIDTH_FACTOR;
                     float height = size * FLAME_HEIGHT_FACTOR;
                     emitTexturedQuad(
                        buffer,
                        cameraRelativePosition.x + leftX * halfWidth,
                        cameraRelativePosition.y + height,
                        cameraRelativePosition.z + leftZ * halfWidth,
                        u1,
                        v0,
                        cameraRelativePosition.x - leftX * halfWidth,
                        cameraRelativePosition.y + height,
                        cameraRelativePosition.z - leftZ * halfWidth,
                        u0,
                        v0,
                        cameraRelativePosition.x - leftX * halfWidth,
                        cameraRelativePosition.y,
                        cameraRelativePosition.z - leftZ * halfWidth,
                        u0,
                        v1,
                        cameraRelativePosition.x + leftX * halfWidth,
                        cameraRelativePosition.y,
                        cameraRelativePosition.z + leftZ * halfWidth,
                        u1,
                        v1,
                        1.0F,
                        1.0F,
                        1.0F,
                        alpha
                     );
                  }
               }
            }
         }

         drawMesh(buffer);
      }
   }

   public static void render(float renderPartialTick, Vec3 renderCameraPosition, Camera camera) {
      if (!particles.isEmpty()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null) {
            partialTick = renderPartialTick;
            cameraPosition = renderCameraPosition;
            level = minecraft.level;
            cameraLeft = new Vector3f(camera.getLeftVector());
            cameraUp = new Vector3f(camera.getUpVector());
            cameraLook = new Vector3f(camera.getLookVector());
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);

            try {
               useAdditiveBlend();
               renderFlashOrFireballBatch(FLASH_BATCH_TEXTURE, sg.ExplosionParticleState.Type.FLASH);
               renderFlashOrFireballBatch(FIREBALL_BATCH_TEXTURE, sg.ExplosionParticleState.Type.FIREBALL);
               renderShockwaves();
               renderSparkTrails();
               renderFlames();
               useAlphaBlend();
               renderSmokeDustSteam();
               renderScorch();
               renderDebrisAndShards();
            } finally {
               RenderSystem.blendFuncSeparate(
                  GlStateManager.SourceFactor.SRC_ALPHA,
                  GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                  GlStateManager.SourceFactor.ONE,
                  GlStateManager.DestFactor.ZERO
               );
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   private static void moveWithBounce(Level level, sg.ExplosionParticleState particle, double restitution) {
      Vec3 nextPosition = particle.position.add(particle.velocity);
      if (isParticlePositionColliding(level, particle.position)) {
         particle.position = nextPosition;
         particle.onGround = false;
      } else {
         if (isParticlePositionColliding(level, nextPosition)) {
            Vec3 velocity = particle.velocity;
            double absoluteX = Math.abs(velocity.x);
            double absoluteY = Math.abs(velocity.y);
            double absoluteZ = Math.abs(velocity.z);
            if (absoluteY >= absoluteX && absoluteY >= absoluteZ) {
               particle.velocity = new Vec3(
                  velocity.x * BOUNCE_X_DRAG, -velocity.y * restitution, velocity.z * BOUNCE_Z_DRAG
               );
               if (Math.abs(particle.velocity.y) < GROUND_VERTICAL_SPEED_LIMIT) {
                  particle.onGround = true;
                  particle.velocity = new Vec3(velocity.x * GROUND_X_DRAG, 0.0, velocity.z * GROUND_Z_DRAG);
               }
            } else if (absoluteX >= absoluteZ) {
               particle.velocity = new Vec3(
                  -velocity.x * restitution, velocity.y, velocity.z
               );
            } else {
               particle.velocity = new Vec3(
                  velocity.x, velocity.y, -velocity.z * restitution
               );
            }

            particle.angularVelocityDegrees = particle.angularVelocityDegrees * BOUNCE_SPIN_DRAG;
         } else {
            particle.position = nextPosition;
            particle.onGround = false;
         }
      }
   }

   private static void renderShockwaves() {
      if (bindTexture(SHOCKWAVE_TEXTURE)) {
         BufferBuilder buffer = beginTexturedQuads();

         for (sg.ExplosionParticleState particle : particles) {
            if (particle.hasStarted() && particle.ageTicks > 0) {
               float progress = particle.progress(partialTick);
               float size = sg.AnimationMath.lerp(
                  particle.startSize, particle.endSize, sizeProgress(particle, progress)
               );
               Vec3 cameraRelativePosition = particle.interpolatedPosition(partialTick).subtract(cameraPosition);
               if (particle.type == sg.ExplosionParticleState.Type.SHOCK_SPHERE) {
                  float shockAlpha = (float)Math.pow(1.0F - progress, SHOCK_SPHERE_FADE_POWER) * SHOCK_SPHERE_ALPHA * particle.alpha;
                  emitBillboardQuad(
                     buffer,
                     particle,
                     cameraRelativePosition,
                     size,
                     progress,
                     1.0F,
                     1.0F,
                     1.0F,
                     shockAlpha,
                     1,
                     1
                  );
               } else if (particle.type == sg.ExplosionParticleState.Type.RING) {
                  float ringAlpha = (float)Math.pow(1.0F - progress, RING_FADE_POWER) * RING_ALPHA * particle.alpha;
                  if (ringAlpha > RING_ALPHA_CUTOFF) {
                     emitSurfaceQuad(
                        buffer,
                        particle.surfaceNormal,
                        cameraRelativePosition,
                        size,
                        RING_SURFACE_OFFSET,
                        1.0F,
                        1.0F,
                        1.0F,
                        ringAlpha
                     );
                  }
               }
            }
         }

         drawMesh(buffer);
      }
   }

   private static void tickParticlePhysics(Level level, sg.ExplosionParticleState particle) {
      switch (particle.type) {
         case SMOKE:
         case DUST:
         case STEAM:
            particle.velocity = particle.velocity.scale(1.0F - particle.drag).add(0.0, buoyancy(particle), 0.0);
            float noiseTime = (particle.ageTicks + particle.seed) * SMOKE_NOISE_TIME_SCALE;
            particle.velocity = particle.velocity
               .add(
                  sg.AnimationMath.valueNoise(noiseTime, particle.seed) * SMOKE_NOISE_X_AMPLITUDE,
                  0.0,
                  sg.AnimationMath.valueNoise(noiseTime, particle.seed + 7) * SMOKE_NOISE_Z_AMPLITUDE
               );
            advancePosition(particle);
            particle.rotationDegrees = particle.rotationDegrees + particle.angularVelocityDegrees;
            break;
         case FIREBALL:
         case FLASH:
         case SHOCK_SPHERE:
         case RING:
            particle.velocity = particle.velocity.scale(1.0F - particle.drag);
            advancePosition(particle);
            particle.rotationDegrees = particle.rotationDegrees + particle.angularVelocityDegrees;
            break;
         case SPARK:
            particle.velocity = particle.velocity.scale(1.0F - particle.drag).add(0.0, -particle.gravity, 0.0);
            moveWithBounce(level, particle, SPARK_RESTITUTION);
            if (particle.ageTicks % 5 == 0 && RANDOM.nextFloat() < SPARK_SMOKE_PROBABILITY) {
               sg.ExplosionParticleState smokeTrail = new sg.ExplosionParticleState(sg.ExplosionParticleState.Type.SMOKE, particle.position, 14 + RANDOM.nextInt(10));
               smokeTrail.startSize = SPARK_SMOKE_START_SIZE;
               smokeTrail.endSize = SPARK_SMOKE_END_SIZE;
               smokeTrail.alpha = SPARK_SMOKE_ALPHA;
               smokeTrail.red = smokeTrail.green = smokeTrail.blue = SPARK_SMOKE_GRAY;
               smokeTrail.velocity = new Vec3(0.0, SPARK_SMOKE_UPWARD_SPEED, 0.0);
               smokeTrail.drag = SPARK_SMOKE_DRAG;
               smokeTrail.seed = RANDOM.nextInt(10000);
               smokeTrail.frameCount = 16;
               smokeTrail.frameOffset = RANDOM.nextFloat();
               addParticle(smokeTrail);
            }
            break;
         case DEBRIS:
         case SHARD:
            particle.velocity = particle.velocity.scale(1.0F - particle.drag).add(0.0, -particle.gravity, 0.0);
            moveWithBounce(level, particle, DEBRIS_RESTITUTION);
            if (!particle.onGround) {
               particle.rotationDegrees = particle.rotationDegrees + particle.angularVelocityDegrees;
            }
            break;
         case FLAME:
            advancePosition(particle);
         case SCORCH:
      }
   }

   private static void emitBillboardQuad(
      BufferBuilder buffer,
      sg.ExplosionParticleState particle,
      Vec3 cameraRelativePosition,
      float size,
      float progress,
      float red,
      float green,
      float blue,
      float alpha,
      int atlasColumns,
      int atlasRows
   ) {
      if (!(alpha <= BILLBOARD_ALPHA_CUTOFF)) {
         int atlasFrameCount = atlasColumns * atlasRows;
         int frameIndex = particle.frameCount <= 1
            ? 0
            : Math.min(
               atlasFrameCount - 1,
               (int)((progress + particle.frameOffset) * atlasFrameCount) % atlasFrameCount
            );
         float u0 = (float)(frameIndex % atlasColumns) / atlasColumns;
         float v0 = (float)(frameIndex / atlasColumns) / atlasRows;
         float u1 = u0 + 1.0F / atlasColumns;
         float v1 = v0 + 1.0F / atlasRows;
         float rotationCos = (float)Math.cos(Math.toRadians(particle.rotationDegrees));
         float rotationSin = (float)Math.sin(Math.toRadians(particle.rotationDegrees));
         float leftX = cameraLeft.x * rotationCos + cameraUp.x * rotationSin;
         float leftY = cameraLeft.y * rotationCos + cameraUp.y * rotationSin;
         float leftZ = cameraLeft.z * rotationCos + cameraUp.z * rotationSin;
         float upX = -cameraLeft.x * rotationSin + cameraUp.x * rotationCos;
         float upY = -cameraLeft.y * rotationSin + cameraUp.y * rotationCos;
         float upZ = -cameraLeft.z * rotationSin + cameraUp.z * rotationCos;
         emitTexturedQuad(
            buffer,
            cameraRelativePosition.x + (leftX + upX) * size,
            cameraRelativePosition.y + (leftY + upY) * size,
            cameraRelativePosition.z + (leftZ + upZ) * size,
            u1,
            v0,
            cameraRelativePosition.x + (-leftX + upX) * size,
            cameraRelativePosition.y + (-leftY + upY) * size,
            cameraRelativePosition.z + (-leftZ + upZ) * size,
            u0,
            v0,
            cameraRelativePosition.x + (-leftX - upX) * size,
            cameraRelativePosition.y + (-leftY - upY) * size,
            cameraRelativePosition.z + (-leftZ - upZ) * size,
            u0,
            v1,
            cameraRelativePosition.x + (leftX - upX) * size,
            cameraRelativePosition.y + (leftY - upY) * size,
            cameraRelativePosition.z + (leftZ - upZ) * size,
            u1,
            v1,
            red,
            green,
            blue,
            alpha
         );
      }
   }

   private static void renderFlashOrFireballBatch(String texturePath, sg.ExplosionParticleState.Type type) {
      if (bindTexture(texturePath)) {
         BufferBuilder buffer = beginTexturedQuads();

         for (sg.ExplosionParticleState particle : particles) {
            if (particle.type == type && particle.hasStarted() && particle.ageTicks > 0) {
               float progress = particle.progress(partialTick);
               float size = sg.AnimationMath.lerp(
                  particle.startSize, particle.endSize, sizeProgress(particle, progress)
               );
               Vec3 cameraRelativePosition = particle.interpolatedPosition(partialTick).subtract(cameraPosition);
               if (type == sg.ExplosionParticleState.Type.FIREBALL) {
                  emitBillboardQuad(
                     buffer,
                     particle,
                     cameraRelativePosition,
                     size,
                     progress,
                     1.0F,
                     1.0F,
                     1.0F,
                     fireballAlpha(progress),
                     4,
                     4
                  );
               } else {
                  emitBillboardQuad(
                     buffer,
                     particle,
                     cameraRelativePosition,
                     size,
                     progress,
                     1.0F,
                     FLASH_GREEN,
                     FLASH_BLUE,
                     (1.0F - progress) * particle.alpha,
                     1,
                     1
                  );
               }
            }
         }

         drawMesh(buffer);
      }
   }

   public static void emitDroneDust(Vec3 position, float throttle, float intensity) {
      if (!(RANDOM.nextFloat() > DRONE_DUST_EMISSION_PROBABILITY * intensity)) {
         double angle = RANDOM.nextDouble() * DRONE_DUST_ANGLE_PI * DRONE_DUST_FULL_TURN_FACTOR;
         Vec3 radialDirection = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
         sg.ExplosionParticleState dust = new sg.ExplosionParticleState(
            sg.ExplosionParticleState.Type.DUST, position.add(radialDirection.scale(DRONE_DUST_RADIAL_OFFSET)), 10 + RANDOM.nextInt(10)
         );
         dust.velocity = radialDirection.scale(DRONE_DUST_BASE_SPEED + DRONE_DUST_THROTTLE_SPEED_FACTOR * throttle).add(0.0, DRONE_DUST_UPWARD_SPEED, 0.0);
         dust.startSize = DRONE_DUST_START_SIZE;
         dust.endSize = DRONE_DUST_END_SIZE;
         dust.alpha = DRONE_DUST_ALPHA_FACTOR * intensity;
         dust.red = DRONE_DUST_RED;
         dust.green = DRONE_DUST_GREEN;
         dust.blue = DRONE_DUST_BLUE;
         dust.drag = DRONE_DUST_DRAG;
         dust.gravity = DRONE_DUST_BUOYANCY;
         dust.frameCount = 16;
         dust.frameOffset = RANDOM.nextFloat();
         dust.rotationDegrees = RANDOM.nextFloat() * DRONE_DUST_ROTATION_RANGE;
         dust.angularVelocityDegrees = (RANDOM.nextFloat() - DRONE_DUST_SPIN_CENTER) * DRONE_DUST_SPIN_RANGE;
         dust.seed = RANDOM.nextInt(DRONE_DUST_SEED_BOUND);
         addParticle(dust);
      }
   }

   private ExplosionParticleSystem() {
   }

   private static void renderSmokeDustSteam() {
      if (bindTexture(SMOKE_TEXTURE)) {
         List<sg.ExplosionParticleState> sortedParticles = new ArrayList<>();

         for (sg.ExplosionParticleState particle : particles) {
            if (particle.hasStarted()
               && particle.ageTicks > 0
               && (
                  particle.type == sg.ExplosionParticleState.Type.SMOKE
                     || particle.type == sg.ExplosionParticleState.Type.DUST
                     || particle.type == sg.ExplosionParticleState.Type.STEAM
               )) {
               sortedParticles.add(particle);
            }
         }

         if (!sortedParticles.isEmpty()) {
            sortedParticles.sort(Comparator.comparingDouble(particle -> -particle.position.distanceToSqr(cameraPosition)));
            BufferBuilder buffer = beginTexturedQuads();

            for (sg.ExplosionParticleState renderParticle : sortedParticles) {
               float progress = renderParticle.progress(partialTick);
               float alpha = renderParticle.alpha * smokeAlpha(progress);
               if (!(alpha <= SMOKE_ALPHA_CUTOFF)) {
                  float hotGlow = Math.max(0.0F, 1.0F - renderParticle.ageTicks / SMOKE_HOT_GLOW_DURATION_TICKS);
                  float brightness = hotGlow > SMOKE_FULLBRIGHT_GLOW_THRESHOLD ? 1.0F : sampleWorldBrightness(renderParticle.position);
                  float red = sg.AnimationMath.lerp(renderParticle.red, 1.0F, hotGlow * SMOKE_RED_GLOW_BLEND)
                     * brightness;
                  float green = sg.AnimationMath.lerp(renderParticle.green, SMOKE_HOT_GREEN, hotGlow * SMOKE_GREEN_GLOW_BLEND)
                     * brightness;
                  float blue = sg.AnimationMath.lerp(renderParticle.blue, SMOKE_HOT_BLUE, hotGlow * SMOKE_BLUE_GLOW_BLEND)
                     * brightness;
                  float size = sg.AnimationMath.lerp(
                     renderParticle.startSize, renderParticle.endSize, progress
                  );
                  emitBillboardQuad(
                     buffer,
                     renderParticle,
                     renderParticle.interpolatedPosition(partialTick).subtract(cameraPosition),
                     size,
                     progress,
                     red,
                     green,
                     blue,
                     alpha,
                     4,
                     4
                  );
               }
            }

            drawMesh(buffer);
         }
      }
   }

   private static void emitDebrisCube(BufferBuilder buffer, sg.ExplosionParticleState particle, boolean useBlockSprite) {
      float progress = particle.progress(partialTick);
      float alpha = 1.0F;
      if (progress > DEBRIS_FADE_OUT_START) {
         alpha = 1.0F - (progress - DEBRIS_FADE_OUT_ORIGIN) / DEBRIS_FADE_OUT_DURATION;
      }

      if (!(alpha <= DEBRIS_ALPHA_CUTOFF)) {
         float u0;
         float v0;
         float u1;
         float v1;
         if (useBlockSprite && particle.sprite != null) {
            float spriteU0 = particle.sprite.getU0();
            float spriteU1 = particle.sprite.getU1();
            float spriteV0 = particle.sprite.getV0();
            float spriteV1 = particle.sprite.getV1();
            float cropU = particle.seed % 100 / DEBRIS_U_SEED_DIVISOR * DEBRIS_U_CROP_SCALE;
            float cropV = particle.seed / 100 % 100 / DEBRIS_V_SEED_DIVISOR * DEBRIS_V_CROP_SCALE;
            u0 = spriteU0 + (spriteU1 - spriteU0) * cropU;
            u1 = spriteU0
               + (spriteU1 - spriteU0) * (cropU + DEBRIS_U_CROP_WIDTH);
            v0 = spriteV0
               + (spriteV1 - spriteV0) * cropV;
            v1 = spriteV0
               + (spriteV1 - spriteV0) * (cropV + DEBRIS_V_CROP_HEIGHT);
         } else {
            u0 = 0.0F;
            v0 = SHARD_V0;
            u1 = SHARD_U1;
            v1 = SHARD_V1;
         }

         float brightness = sampleWorldBrightness(particle.position);
         Vec3 cameraRelativePosition = particle.interpolatedPosition(partialTick).subtract(cameraPosition);
         float halfSize = sg.AnimationMath.lerp(particle.startSize, particle.endSize, progress) * CUBE_HALF_SIZE_FACTOR;
         double rotationY = Math.toRadians(particle.rotationDegrees);
         double rotationX = Math.toRadians(particle.rotationDegrees * CUBE_SECOND_ROTATION_SCALE + particle.seed % 90);
         float cosY = (float)Math.cos(rotationY);
         float sinY = (float)Math.sin(rotationY);
         float cosX = (float)Math.cos(rotationX);
         float sinX = (float)Math.sin(rotationX);
         double[][] vertices = new double[8][3];
         int vertexIndex = 0;

         for (int xSign = -1; xSign <= 1; xSign += 2) {
            for (int ySign = -1; ySign <= 1; ySign += 2) {
               for (int zSign = -1; zSign <= 1; zSign += 2) {
                  float x = xSign * halfSize;
                  float y = ySign * halfSize;
                  float z = zSign * halfSize;
                  float rotatedY = y * cosX
                     - z * sinX;
                  float rotatedZ = y * sinX
                     + z * cosX;
                  float finalX = x * cosY
                     + rotatedZ * sinY;
                  float finalZ = -x * sinY
                     + rotatedZ * cosY;
                  vertices[vertexIndex][0] = cameraRelativePosition.x + finalX;
                  vertices[vertexIndex][1] = cameraRelativePosition.y + rotatedY;
                  vertices[vertexIndex][2] = cameraRelativePosition.z + finalZ;
                  vertexIndex++;
               }
            }
         }

         int[][] faces = new int[][]{{6, 7, 5, 4}, {2, 3, 1, 0}, {2, 6, 4, 0}, {7, 3, 1, 5}, {3, 7, 6, 2}, {0, 4, 5, 1}};
         float[] faceShades = new float[]{CUBE_POSITIVE_X_SHADE, CUBE_NEGATIVE_X_SHADE, CUBE_NEGATIVE_Z_SHADE, CUBE_POSITIVE_Z_SHADE, 1.0F, CUBE_NEGATIVE_Y_SHADE};

         for (int faceIndex = 0; faceIndex < 6; faceIndex++) {
            float faceBrightness = faceShades[faceIndex] * brightness;
            int[] faceVertices = faces[faceIndex];
            emitTexturedQuad(
               buffer,
               vertices[faceVertices[0]][0],
               vertices[faceVertices[0]][1],
               vertices[faceVertices[0]][2],
               u1,
               v0,
               vertices[faceVertices[1]][0],
               vertices[faceVertices[1]][1],
               vertices[faceVertices[1]][2],
               u0,
               v0,
               vertices[faceVertices[2]][0],
               vertices[faceVertices[2]][1],
               vertices[faceVertices[2]][2],
               u0,
               v1,
               vertices[faceVertices[3]][0],
               vertices[faceVertices[3]][1],
               vertices[faceVertices[3]][2],
               u1,
               v1,
               particle.red * faceBrightness,
               particle.green * faceBrightness,
               particle.blue * faceBrightness,
               alpha
            );
         }
      }
   }

   private static void renderSparkTrails() {
      if (bindTexture(SPARK_TEXTURE)) {
         BufferBuilder buffer = beginTexturedQuads();

         for (sg.ExplosionParticleState particle : particles) {
            if (particle.type == sg.ExplosionParticleState.Type.SPARK && particle.hasStarted() && particle.ageTicks > 0) {
               float progress = particle.progress(partialTick);
               float alpha = (float)Math.pow(1.0F - progress, SPARK_FADE_POWER);
               if (!(alpha <= SPARK_ALPHA_CUTOFF)) {
                  Vec3 cameraRelativePosition = particle.interpolatedPosition(partialTick).subtract(cameraPosition);
                  Vec3 velocity = particle.velocity;
                  double speed = velocity.length();
                  if (speed < SPARK_MIN_SPEED) {
                     velocity = new Vec3(0.0, SPARK_FALLBACK_Y_VELOCITY, 0.0);
                  }

                  Vec3 direction = velocity.normalize();
                  double length = sg.AnimationMath.clamp(speed * SPARK_SPEED_LENGTH_SCALE, SPARK_MIN_LENGTH_FACTOR, SPARK_MAX_LENGTH_FACTOR) * particle.startSize * SPARK_SIZE_LENGTH_SCALE;
                  Vec3 cameraDirection = new Vec3(cameraLook.x, cameraLook.y, cameraLook.z);
                  Vec3 sideVector = direction.cross(cameraDirection);
                  if (sideVector.lengthSqr() < SPARK_SIDE_EPSILON_SQUARED) {
                     sideVector = direction.cross(new Vec3(0.0, 1.0, 0.0));
                  }

                  sideVector = sideVector.normalize().scale(particle.startSize);
                  Vec3 backPosition = cameraRelativePosition.subtract(direction.scale(length * SPARK_BACK_HALF_LENGTH));
                  Vec3 frontPosition = cameraRelativePosition.add(direction.scale(length * SPARK_FRONT_HALF_LENGTH));
                  float remainingLifetime = 1.0F - progress;
                  emitTexturedQuad(
                     buffer,
                     frontPosition.x + sideVector.x,
                     frontPosition.y + sideVector.y,
                     frontPosition.z + sideVector.z,
                     1.0F,
                     0.0F,
                     frontPosition.x - sideVector.x,
                     frontPosition.y - sideVector.y,
                     frontPosition.z - sideVector.z,
                     0.0F,
                     0.0F,
                     backPosition.x - sideVector.x,
                     backPosition.y - sideVector.y,
                     backPosition.z - sideVector.z,
                     0.0F,
                     1.0F,
                     backPosition.x + sideVector.x,
                     backPosition.y + sideVector.y,
                     backPosition.z + sideVector.z,
                     1.0F,
                     1.0F,
                     1.0F,
                     SPARK_GREEN_BASE + SPARK_GREEN_LIFETIME_SCALE * remainingLifetime,
                     SPARK_BLUE_BASE + SPARK_BLUE_LIFETIME_SCALE * remainingLifetime,
                     alpha
                  );
               }
            }
         }

         drawMesh(buffer);
      }
   }

   private static void renderDebrisAndShards() {
      AbstractTexture blockAtlas = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
      if (blockAtlas != null) {
         RenderSystem.setShaderTexture(0, blockAtlas.getId());
         BufferBuilder debrisBuffer = beginTexturedQuads();

         for (sg.ExplosionParticleState debris : particles) {
            if (debris.type == sg.ExplosionParticleState.Type.DEBRIS && debris.hasStarted() && debris.ageTicks > 0) {
               emitDebrisCube(debrisBuffer, debris, true);
            }
         }

         drawMesh(debrisBuffer);
      }

      if (bindTexture(SHARD_TEXTURE)) {
         BufferBuilder shardBuffer = beginTexturedQuads();

         for (sg.ExplosionParticleState shard : particles) {
            if (shard.type == sg.ExplosionParticleState.Type.SHARD && shard.hasStarted() && shard.ageTicks > 0) {
               emitDebrisCube(shardBuffer, shard, false);
            }
         }

         drawMesh(shardBuffer);
      }
   }

   private static void renderScorch() {
      if (bindTexture(SCORCH_TEXTURE)) {
         BufferBuilder buffer = beginTexturedQuads();

         for (sg.ExplosionParticleState particle : particles) {
            if (particle.type == sg.ExplosionParticleState.Type.SCORCH && particle.hasStarted() && particle.ageTicks > 0) {
               float progress = particle.progress(partialTick);
               float alpha = particle.alpha
                  * (progress < SCORCH_FADE_OUT_START ? 1.0F : 1.0F - (progress - SCORCH_FADE_OUT_ORIGIN) / SCORCH_FADE_OUT_DURATION);
               if (!(alpha <= SCORCH_ALPHA_CUTOFF)) {
                  float brightness = sampleWorldBrightness(particle.position);
                  emitSurfaceQuad(
                     buffer,
                     particle.surfaceNormal,
                     particle.interpolatedPosition(partialTick).subtract(cameraPosition),
                     particle.startSize,
                     SCORCH_SURFACE_OFFSET,
                     brightness,
                     brightness,
                     brightness,
                     alpha
                  );
               }
            }
         }

         drawMesh(buffer);
      }
   }

   public static void tick(Level level) {
      for (int index = particles.size() - 1; index >= 0; index--) {
         sg.ExplosionParticleState particle = particles.get(index);
         if (particle.delayTicks > 0) {
            particle.delayTicks--;
         } else {
            particle.previousPosition = particle.position;
            particle.ageTicks++;
            if (particle.ageTicks > particle.lifetimeTicks) {
               removeParticleBySwap(index);
            } else {
               tickParticlePhysics(level, particle);
            }
         }
      }
   }

   public static void addParticle(sg.ExplosionParticleState particle) {
      if (particles.size() < 4000) {
         particles.add(particle);
      }
   }

   private static void advancePosition(sg.ExplosionParticleState particle) {
      particle.position = particle.position.add(particle.velocity);
   }

   private static void useAlphaBlend() {
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
      );
   }

   private static double buoyancy(sg.ExplosionParticleState particle) {
      float remainingLifetime = 1.0F - (float)particle.ageTicks / particle.lifetimeTicks;
      return particle.gravity * (BUOYANCY_BASE_FACTOR + BUOYANCY_LIFETIME_FACTOR * remainingLifetime);
   }

   private static void removeParticleBySwap(int index) {
      int lastIndex = particles.size() - 1;
      particles.set(index, particles.get(lastIndex));
      particles.remove(lastIndex);
   }

   private static float sampleWorldBrightness(Vec3 position) {
      if (level == null) {
         return 1.0F;
      }

      int packedLight = LevelRenderer.getLightColor(level, BlockPos.containing(position));
      int blockLight = packedLight & BLOCK_LIGHT_MASK;
      int skyLight = packedLight >> 16 & SKY_LIGHT_MASK;
      float brightness = Math.max(blockLight, skyLight) / FULL_LIGHT_VALUE;
      return MIN_WORLD_BRIGHTNESS + WORLD_BRIGHTNESS_RANGE * sg.AnimationMath.clampUnit(brightness);
   }

   private static void emitTexturedQuad(
      BufferBuilder buffer,
      double x0,
      double y0,
      double z0,
      float u0,
      float v0,
      double x1,
      double y1,
      double z1,
      float u1,
      float v1,
      double x2,
      double y2,
      double z2,
      float u2,
      float v2,
      double x3,
      double y3,
      double z3,
      float u3,
      float v3,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      float clampedRed = sg.AnimationMath.clampUnit(red);
      float clampedGreen = sg.AnimationMath.clampUnit(green);
      float clampedBlue = sg.AnimationMath.clampUnit(blue);
      float clampedAlpha = sg.AnimationMath.clampUnit(alpha);
      buffer.addVertex((float)x0, (float)y0, (float)z0)
         .setUv(u0, v0)
         .setColor(clampedRed, clampedGreen, clampedBlue, clampedAlpha);
      buffer.addVertex((float)x1, (float)y1, (float)z1)
         .setUv(u1, v1)
         .setColor(clampedRed, clampedGreen, clampedBlue, clampedAlpha);
      buffer.addVertex((float)x2, (float)y2, (float)z2)
         .setUv(u2, v2)
         .setColor(clampedRed, clampedGreen, clampedBlue, clampedAlpha);
      buffer.addVertex((float)x3, (float)y3, (float)z3)
         .setUv(u3, v3)
         .setColor(clampedRed, clampedGreen, clampedBlue, clampedAlpha);
   }

   private static void useAdditiveBlend() {
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
      );
   }

   private static boolean isParticlePositionColliding(Level level, Vec3 position) {
      return !level.noCollision(
         new AABB(
            position.x - COLLISION_MIN_X_EXTENT,
            position.y - COLLISION_MIN_Y_EXTENT,
            position.z - COLLISION_MIN_Z_EXTENT,
            position.x + COLLISION_MAX_X_EXTENT,
            position.y + COLLISION_MAX_Y_EXTENT,
            position.z + COLLISION_MAX_Z_EXTENT
         )
      );
   }

   private static float smokeAlpha(float progress) {
      return progress < SMOKE_FADE_IN_END ? progress / SMOKE_FADE_IN_DURATION : (float)Math.pow(1.0F - (progress - SMOKE_FADE_OUT_ORIGIN) / SMOKE_FADE_OUT_DURATION, SMOKE_FADE_OUT_POWER);
   }

   private static void emitSurfaceQuad(
      BufferBuilder buffer,
      Vec3 surfaceNormal,
      Vec3 cameraRelativePosition,
      float size,
      double surfaceOffset,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Vec3 fallbackAxis = Math.abs(surfaceNormal.y) > SURFACE_NORMAL_AXIS_THRESHOLD ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
      Vec3 tangent = surfaceNormal.cross(fallbackAxis).normalize().scale(size);
      Vec3 bitangent = surfaceNormal.cross(tangent).normalize().scale(size);
      Vec3 normalOffset = surfaceNormal.scale(surfaceOffset);
      double centerX = cameraRelativePosition.x + normalOffset.x;
      double centerY = cameraRelativePosition.y + normalOffset.y;
      double centerZ = cameraRelativePosition.z + normalOffset.z;
      emitTexturedQuad(
         buffer,
         centerX + tangent.x + bitangent.x,
         centerY + tangent.y + bitangent.y,
         centerZ + tangent.z + bitangent.z,
         1.0F,
         0.0F,
         centerX - tangent.x + bitangent.x,
         centerY - tangent.y + bitangent.y,
         centerZ - tangent.z + bitangent.z,
         0.0F,
         0.0F,
         centerX - tangent.x - bitangent.x,
         centerY - tangent.y - bitangent.y,
         centerZ - tangent.z - bitangent.z,
         0.0F,
         1.0F,
         centerX + tangent.x - bitangent.x,
         centerY + tangent.y - bitangent.y,
         centerZ + tangent.z - bitangent.z,
         1.0F,
         1.0F,
         red,
         green,
         blue,
         alpha
      );
   }
}
