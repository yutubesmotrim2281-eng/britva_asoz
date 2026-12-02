package sg;

import britva.client.render.particle.HitParticleAtlas;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public final class HitParticleBillboards {
   public static final float FADE_START_DISTANCE = 16.0F;
   public static final float MAX_DISTANCE = 64.0F;
   private static final float FADE_START = 16.0F;
   private static final float FADE_END = 64.0F;
   private static final float FADE_DISTANCE_RANGE = 48.0F;
   private static final float DEGREES_TO_RADIANS = (float) (Math.PI / 180.0);

   public static float distanceAlpha(float distance) {
      return distance <= FADE_START ? 1.0F : Mth.clamp((FADE_END - distance) / FADE_DISTANCE_RANGE, 0.0F, 1.0F);
   }

   public static void draw(BufferBuilder buffer, boolean glow) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         (glow ? RenderType.hitParticleGlow() : RenderType.hitParticle()).draw(mesh);
      }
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

   public static void emitQuad(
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
      float cosSize = Mth.cos(rotationRadians) * halfSize;
      float sinSize = Mth.sin(rotationRadians) * halfSize;
      float rightX = cameraRight.x() * cosSize - cameraUp.x() * sinSize;
      float rightY = cameraRight.y() * cosSize - cameraUp.y() * sinSize;
      float rightZ = cameraRight.z() * cosSize - cameraUp.z() * sinSize;
      float upX = cameraRight.x() * sinSize + cameraUp.x() * cosSize;
      float upY = cameraRight.y() * sinSize + cameraUp.y() * cosSize;
      float upZ = cameraRight.z() * sinSize + cameraUp.z() * cosSize;
      vertex(
         buffer,
         x - rightX - upX,
         y - rightY - upY,
         z - rightZ - upZ,
         uv[0],
         uv[3],
         color
      );
      vertex(
         buffer,
         x - rightX + upX,
         y - rightY + upY,
         z - rightZ + upZ,
         uv[0],
         uv[1],
         color
      );
      vertex(
         buffer,
         x + rightX + upX,
         y + rightY + upY,
         z + rightZ + upZ,
         uv[2],
         uv[1],
         color
      );
      vertex(
         buffer,
         x + rightX - upX,
         y + rightY - upY,
         z + rightZ - upZ,
         uv[2],
         uv[3],
         color
      );
   }

   public static BufferBuilder begin() {
      HitParticleAtlas.registerTexture();
      return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
   }

   private HitParticleBillboards() {
   }
}
