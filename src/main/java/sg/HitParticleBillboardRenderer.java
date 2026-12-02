package sg;

import britva.client.render.particle.HitParticleAtlas;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class HitParticleBillboardRenderer {
   private static final float[] offsetScratch = new float[3];
   private static final Vector3f cameraRight = new Vector3f();
   private static final Vector3f cameraUp = new Vector3f();
   private static final float ж4 = 0.12F;
   private static final float жц = 16.0F;
   private static final float жа = 64.0F;
   private static final float BURST_TRAVEL_SCALE = 0.05F;
   private static final float OPACITY_FADE_IN_PROGRESS = 0.12F;
   private static final float MIN_PARTICLE_OPACITY = 0.004F;
   private static final float MAX_RENDER_DISTANCE = 64.0F;
   private static final float HALF_DENSITY_DISTANCE = 16.0F;
   private static final float QUARTER_DENSITY_DISTANCE = 40.0F;
   private static final float INITIAL_SIZE_FACTOR = 0.35F;
   private static final float SIZE_GROWTH_FACTOR = 0.65F;
   private static final float SIZE_FADE_IN_PROGRESS = 0.12F;
   private static final float HALF_SIZE_FACTOR = 0.5F;
   private static final float DISTANCE_FADE_START = 16.0F;
   private static final float DISTANCE_FADE_END = 64.0F;
   private static final float DISTANCE_FADE_SPAN = 48.0F;
   private static final float DEGREES_TO_RADIANS = (float) (Math.PI / 180.0);
   private static final float ALPHA_BYTE_SCALE = 255.0F;
   private static final int RGB_MASK = 16777215;

   private static float distanceOpacity(float distance) {
      return distance <= DISTANCE_FADE_START ? 1.0F : Mth.clamp((DISTANCE_FADE_END - distance) / DISTANCE_FADE_SPAN, 0.0F, 1.0F);
   }

   private static void vertex(
      BufferBuilder buffer,
      float x,
      float y,
      float z,
      float u,
      float v,
      int color
   ) {
      buffer.addVertex(x, y, z)
         .setUv(u, v)
         .setColor(color);
   }

   private static int withAlpha(int rgb, float alpha) {
      return Mth.clamp((int)(alpha * ALPHA_BYTE_SCALE), 0, 255) << 24 | rgb & RGB_MASK;
   }

   public static void render(Camera camera, long gameTime, float partialTick) {
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      if (settings.hitParticlesEnabled) {
         List<sg.HitParticleBursts.Burst> bursts = sg.HitParticleBursts.getActiveBursts(gameTime);
         if (!bursts.isEmpty()) {
            HitParticleAtlas.registerTexture();
            Vec3 cameraPosition = camera.getPosition();
            cameraRight.set(1.0F, 0.0F, 0.0F).rotate(camera.rotation());
            cameraUp.set(0.0F, 1.0F, 0.0F).rotate(camera.rotation());
            Vector3f right = cameraRight;
            Vector3f up = cameraUp;
            java.util.Objects.requireNonNull(settings);
            float particleOpacity = Mth.clamp(1.0F, 0.0F, 1.0F);
            java.util.Objects.requireNonNull(settings);
            boolean particleGlow = false;
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);

            for (sg.HitParticleBursts.Burst burst : bursts) {
               float progress = burst.getProgress(gameTime, partialTick);
               float travelSeconds = progress * burst.lifetimeTicks * BURST_TRAVEL_SCALE;
               float burstOpacity = particleOpacity
                  * Mth.clamp(progress / OPACITY_FADE_IN_PROGRESS, 0.0F, 1.0F)
                  * (1.0F - progress)
                  * (1.0F - progress);
               if (!(burstOpacity <= MIN_PARTICLE_OPACITY)) {
                  for (int particleIndex = 0; particleIndex < burst.getParticleCount(); particleIndex++) {
                     burst.evaluateOffset(offsetScratch, particleIndex, travelSeconds);
                     double x = burst.originX + offsetScratch[0] - cameraPosition.x();
                     double y = burst.originY + offsetScratch[1] - cameraPosition.y();
                     double z = burst.originZ + offsetScratch[2] - cameraPosition.z();
                     float distance = (float)Math.sqrt(
                        x * x
                           + y * y
                           + z * z
                     );
                     if (!(distance > MAX_RENDER_DISTANCE)
                        && (!(distance > HALF_DENSITY_DISTANCE) || (particleIndex & (distance > QUARTER_DENSITY_DISTANCE ? 3 : 1)) == 0)) {
                        float halfSize = burst.getSize(particleIndex)
                           * (INITIAL_SIZE_FACTOR + SIZE_GROWTH_FACTOR * Mth.clamp(progress / SIZE_FADE_IN_PROGRESS, 0.0F, 1.0F))
                           * HALF_SIZE_FACTOR;
                        int color = withAlpha(burst.getColor(), burstOpacity * distanceOpacity(distance));
                        if (color >>> 24 != 0) {
                           billboard(
                              buffer,
                              right,
                              up,
                              (float)x,
                              (float)y,
                              (float)z,
                              halfSize,
                              burst.getSpinDegrees(particleIndex, travelSeconds),
                              burst.getSprite(particleIndex).getUv(particleGlow),
                              color
                           );
                        }
                     }
                  }
               }
            }

            MeshData mesh = buffer.build();
            if (mesh != null) {
               (particleGlow ? RenderType.hitParticleGlow() : RenderType.hitParticle()).draw(mesh);
            }
         }
      }
   }

   private static void billboard(
      BufferBuilder buffer,
      Vector3f cameraRight,
      Vector3f cameraUp,
      float x,
      float y,
      float z,
      float halfSize,
      float rotationDegrees,
      float[] uv,
      int color
   ) {
      float rotationRadians = rotationDegrees * DEGREES_TO_RADIANS;
      float cosineHalfSize = Mth.cos(rotationRadians) * halfSize;
      float sineHalfSize = Mth.sin(rotationRadians) * halfSize;
      float rightOffsetX = cameraRight.x() * cosineHalfSize - cameraUp.x() * sineHalfSize;
      float rightOffsetY = cameraRight.y() * cosineHalfSize - cameraUp.y() * sineHalfSize;
      float rightOffsetZ = cameraRight.z() * cosineHalfSize - cameraUp.z() * sineHalfSize;
      float upOffsetX = cameraRight.x() * sineHalfSize + cameraUp.x() * cosineHalfSize;
      float upOffsetY = cameraRight.y() * sineHalfSize + cameraUp.y() * cosineHalfSize;
      float upOffsetZ = cameraRight.z() * sineHalfSize + cameraUp.z() * cosineHalfSize;
      vertex(
         buffer,
         x - rightOffsetX - upOffsetX,
         y - rightOffsetY - upOffsetY,
         z - rightOffsetZ - upOffsetZ,
         uv[0],
         uv[3],
         color
      );
      vertex(
         buffer,
         x - rightOffsetX + upOffsetX,
         y - rightOffsetY + upOffsetY,
         z - rightOffsetZ + upOffsetZ,
         uv[0],
         uv[1],
         color
      );
      vertex(
         buffer,
         x + rightOffsetX + upOffsetX,
         y + rightOffsetY + upOffsetY,
         z + rightOffsetZ + upOffsetZ,
         uv[2],
         uv[1],
         color
      );
      vertex(
         buffer,
         x + rightOffsetX - upOffsetX,
         y + rightOffsetY - upOffsetY,
         z + rightOffsetZ - upOffsetZ,
         uv[2],
         uv[3],
         color
      );
   }
}
