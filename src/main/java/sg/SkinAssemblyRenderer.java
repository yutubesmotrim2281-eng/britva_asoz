package sg;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class SkinAssemblyRenderer {
   private static final float Фо = 0.05859375F;
   private static final float Фе = 0.5F;
   private static final float Фи = 0.42F;
   private static final float Ф诶 = 0.95F;
   private static final float Ф6 = 64.0F;
   private static final int Iг = 0;
   private static final int Iл = 1;
   private static final int IХ = 2;
   private static final int IЦ = 3;
   private static final int Iъ = 4;
   private static final int Iя = 5;
   private static final Map<ResourceLocation, NativeImage> skinImages = new HashMap<>();
   private final List<float[]> pixels = new ArrayList<>();
   private final ResourceLocation texture;
   private final Quaternionf rotation = new Quaternionf();
   private final Vector3f uAxis = new Vector3f();
   private final Vector3f vAxis = new Vector3f();
   private final Vector3f normal = new Vector3f();
   private static final float HEAD_OVERLAY_EXPANSION = 0.5F;
   private static final float TORSO_OVERLAY_EXPANSION = 0.25F;
   private static final float RIGHT_ARM_OVERLAY_EXPANSION = 0.25F;
   private static final float LEFT_ARM_OVERLAY_EXPANSION = 0.25F;
   private static final float RIGHT_LEG_OVERLAY_EXPANSION = 0.25F;
   private static final float LEFT_LEG_OVERLAY_EXPANSION = 0.25F;
   private static final float PIXEL_U_CENTER_OFFSET = 0.5F;
   private static final float PIXEL_V_CENTER_OFFSET = 0.5F;
   private static final double SPAWN_ANGLE_PI = Math.PI;
   private static final double SPAWN_ANGLE_REVOLUTION_MULTIPLIER = 2.0;
   private static final double SPAWN_MINIMUM_RADIUS = 1.3;
   private static final double SPAWN_RADIUS_RANGE = 1.5;
   private static final float MODEL_HEIGHT_NORMALIZATION = 32.0F;
   private static final float HEIGHT_STAGGER_WEIGHT = 0.75F;
   private static final float RANDOM_STAGGER_WEIGHT = 0.25F;
   private static final float MINIMUM_SPIN_AXIS_LENGTH_SQUARED = 1.0E-4F;
   private static final float PIXEL_U_HALF_EXTENT = 0.5F;
   private static final float PIXEL_V_HALF_EXTENT = 0.5F;
   private static final double SPAWN_MINIMUM_Y = 0.3;
   private static final double SPAWN_Y_RANGE = 2.3;
   private static final double SPIN_ANGLE_RANDOM_MULTIPLIER = 2.0;
   private static final double SPIN_ANGLE_PI = Math.PI;
   private static final float FACE_BACK_U_X = -1.0F;
   private static final float FACE_RIGHT_U_Z = -1.0F;
   private static final float SIDE_FACE_V_Y = -1.0F;
   private static final float BACK_FACE_NORMAL_Z = -1.0F;
   private static final float LEFT_FACE_NORMAL_X = -1.0F;
   private static final float BOTTOM_FACE_NORMAL_Y = -1.0F;
   private static final float ASSEMBLY_COMPLETE_PROGRESS = 0.95F;
   private static final float ASSEMBLY_FADE_START_PROGRESS = 0.95F;
   private static final float ASSEMBLY_FADE_DURATION = 0.050000012F;
   private static final float MAXIMUM_ASSEMBLY_ALPHA = 255.0F;
   private static final float PIXEL_STAGGER_DURATION = 0.42F;
   private static final float PIXEL_ASSEMBLY_DURATION = 0.5F;
   private static final float SMOOTHERSTEP_SIX = 6.0F;
   private static final float SMOOTHERSTEP_FIFTEEN = 15.0F;
   private static final float SMOOTHERSTEP_TEN = 10.0F;
   private static final float ASSEMBLY_X_MODEL_SCALE = 0.05859375F;
   private static final float ASSEMBLY_Y_MODEL_SCALE = 0.05859375F;
   private static final float ASSEMBLY_Z_MODEL_SCALE = 0.05859375F;
   private static final double ASSEMBLY_ARC_PI = Math.PI;
   private static final float ASSEMBLY_ARC_HEIGHT = 0.4F;
   private static final float ASSEMBLY_ARC_Y_MULTIPLIER = 0.5F;
   private static final float INITIAL_PIXEL_SCALE = 0.3F;
   private static final float PIXEL_SCALE_PROGRESS_WEIGHT = 0.7F;
   private static final float ASSEMBLY_U_AXIS_MODEL_SCALE = 0.05859375F;
   private static final float ASSEMBLY_V_AXIS_MODEL_SCALE = 0.05859375F;
   private static final float ASSEMBLY_MIN_U_TEXTURE_SIZE = 64.0F;
   private static final float ASSEMBLY_MIN_V_TEXTURE_SIZE = 64.0F;
   private static final float ASSEMBLY_MAX_U_TEXTURE_SIZE = 64.0F;
   private static final float ASSEMBLY_MAX_V_TEXTURE_SIZE = 64.0F;
   private static final float SLICE_X_MODEL_SCALE = 0.05859375F;
   private static final float SLICE_Y_MODEL_SCALE = 0.05859375F;
   private static final float SLICE_Z_MODEL_SCALE = 0.05859375F;
   private static final float SLICE_U_AXIS_MODEL_SCALE = 0.05859375F;
   private static final float SLICE_V_AXIS_MODEL_SCALE = 0.05859375F;
   private static final float SLICE_MIN_U_TEXTURE_SIZE = 64.0F;
   private static final float SLICE_MIN_V_TEXTURE_SIZE = 64.0F;
   private static final float SLICE_MAX_U_TEXTURE_SIZE = 64.0F;
   private static final float SLICE_MAX_V_TEXTURE_SIZE = 64.0F;
   private static final float BEAM_HEAD_HEIGHT_THRESHOLD = 24.0F;
   private static final float BEAM_HEAD_HALF_WIDTH = 4.6F;
   private static final float BEAM_TORSO_HEIGHT_THRESHOLD = 12.0F;
   private static final float BEAM_TORSO_HALF_WIDTH = 8.6F;
   private static final float BEAM_LEGS_HALF_WIDTH = 4.6F;
   private static final float BEAM_HEAD_DEPTH_THRESHOLD = 24.0F;
   private static final float BEAM_HEAD_HALF_DEPTH = 4.6F;
   private static final float BEAM_BODY_HALF_DEPTH = 2.6F;
   private static final float BEAM_HEIGHT_MODEL_SCALE = 0.05859375F;
   private static final float BEAM_RING_PADDING_STEP = 0.9F;
   private static final float BEAM_BASE_HALF_HEIGHT = 0.35F;
   private static final float BEAM_RING_HALF_HEIGHT_STEP = 0.9F;
   private static final float BEAM_HALF_HEIGHT_MODEL_SCALE = 0.05859375F;
   private static final float BEAM_INNER_ALPHA = 230.0F;
   private static final float BEAM_MIDDLE_ALPHA = 90.0F;
   private static final float BEAM_OUTER_ALPHA = 35.0F;
   private static final float BEAM_START_X_MODEL_SCALE = 0.05859375F;
   private static final float BEAM_START_Z_MODEL_SCALE = 0.05859375F;
   private static final float BEAM_END_X_MODEL_SCALE = 0.05859375F;
   private static final float BEAM_END_Z_MODEL_SCALE = 0.05859375F;

   static void renderAssemblyBeam(
      PoseStack poses,
      MultiBufferSource buffers,
      float modelHeight,
      float visibility,
      float yaw
   ) {
      if (!(visibility <= 0.0F)) {
         float halfWidth = modelHeight > BEAM_HEAD_HEIGHT_THRESHOLD ? BEAM_HEAD_HALF_WIDTH : (modelHeight > BEAM_TORSO_HEIGHT_THRESHOLD ? BEAM_TORSO_HALF_WIDTH : BEAM_LEGS_HALF_WIDTH);
         float halfDepth = modelHeight > BEAM_HEAD_DEPTH_THRESHOLD ? BEAM_HEAD_HALF_DEPTH : BEAM_BODY_HALF_DEPTH;
         double yawRadians = Math.toRadians(yaw);
         float yawSin = (float)(-Math.sin(yawRadians));
         float yawCos = (float)Math.cos(yawRadians);
         float rightX = -yawCos;
         float rightZ = yawSin;
         VertexConsumer vertices = buffers.getBuffer(RenderType.debugQuads());
         Matrix4f pose = poses.last().pose();
         float worldHeight = modelHeight * BEAM_HEIGHT_MODEL_SCALE;
         float[][] corners = new float[][]{
            {-halfWidth, -halfDepth},
            {halfWidth, -halfDepth},
            {halfWidth, halfDepth},
            {-halfWidth, halfDepth}
         };

         for (int ringIndex = 0; ringIndex < 3; ringIndex++) {
            float padding = ringIndex * BEAM_RING_PADDING_STEP;
            float halfHeight = (BEAM_BASE_HALF_HEIGHT + ringIndex * BEAM_RING_HALF_HEIGHT_STEP) * BEAM_HALF_HEIGHT_MODEL_SCALE;
            int alpha = Mth.clamp(
               (int)(visibility * (ringIndex == 0 ? BEAM_INNER_ALPHA : (ringIndex == 1 ? BEAM_MIDDLE_ALPHA : BEAM_OUTER_ALPHA))), 0, 255
            );

            for (int edgeIndex = 0; edgeIndex < 4; edgeIndex++) {
               float[] startCorner = corners[edgeIndex];
               float[] endCorner = corners[(edgeIndex + 1) % 4];
               float startX = (
                     startCorner[0] + Math.signum(startCorner[0]) * padding
                  )
                  * BEAM_START_X_MODEL_SCALE;
               float startZ = (
                     startCorner[1] + Math.signum(startCorner[1]) * padding
                  )
                  * BEAM_START_Z_MODEL_SCALE;
               float endX = (
                     endCorner[0] + Math.signum(endCorner[0]) * padding
                  )
                  * BEAM_END_X_MODEL_SCALE;
               float endZ = (
                     endCorner[1] + Math.signum(endCorner[1]) * padding
                  )
                  * BEAM_END_Z_MODEL_SCALE;
               float rotatedStartX = -startX * rightX
                  + startZ * yawSin;
               float rotatedStartZ = -startX * rightZ
                  + startZ * yawCos;
               float rotatedEndX = -endX * rightX
                  + endZ * yawSin;
               float rotatedEndZ = -endX * rightZ
                  + endZ * yawCos;
               vertices.addVertex(
                     pose,
                     rotatedStartX,
                     worldHeight - halfHeight,
                     rotatedStartZ
                  )
                  .setColor(140, 196, 255, alpha);
               vertices.addVertex(
                     pose,
                     rotatedEndX,
                     worldHeight - halfHeight,
                     rotatedEndZ
                  )
                  .setColor(140, 196, 255, alpha);
               vertices.addVertex(
                     pose,
                     rotatedEndX,
                     worldHeight + halfHeight,
                     rotatedEndZ
                  )
                  .setColor(230, 244, 255, alpha);
               vertices.addVertex(
                     pose,
                     rotatedStartX,
                     worldHeight + halfHeight,
                     rotatedStartZ
                  )
                  .setColor(230, 244, 255, alpha);
            }
         }
      }
   }

   void renderAssembly(
      PoseStack poses,
      MultiBufferSource buffers,
      float progress,
      float yaw,
      int packedLight
   ) {
      if (!(progress >= 1.0F) && !(progress <= 0.0F)) {
         float fade = 1.0F - Mth.clamp((progress - ASSEMBLY_FADE_START_PROGRESS) / ASSEMBLY_FADE_DURATION, 0.0F, 1.0F);
         if (!(fade <= 0.0F)) {
            double yawRadians = Math.toRadians(yaw);
            float yawSin = (float)(-Math.sin(yawRadians));
            float yawCos = (float)Math.cos(yawRadians);
            float rightX = -yawCos;
            float rightZ = yawSin;
            VertexConsumer vertices = buffers.getBuffer(RenderType.entityTranslucent(this.texture));
            Matrix4f pose = poses.last().pose();
            int alpha = Mth.clamp((int)(fade * MAXIMUM_ASSEMBLY_ALPHA), 0, 255);

            for (float[] pixel : this.pixels) {
               float pixelProgress = Mth.clamp((progress - pixel[19] * PIXEL_STAGGER_DURATION) / PIXEL_ASSEMBLY_DURATION, 0.0F, 1.0F);
               if (!(pixelProgress <= 0.0F)) {
                  float smoothProgress = pixelProgress
                     * pixelProgress
                     * pixelProgress
                     * (pixelProgress * (pixelProgress * SMOOTHERSTEP_SIX - SMOOTHERSTEP_FIFTEEN) + SMOOTHERSTEP_TEN);
                  float targetX = (
                        -pixel[0] * rightX + pixel[2] * yawSin
                     )
                     * ASSEMBLY_X_MODEL_SCALE;
                  float targetY = pixel[1] * ASSEMBLY_Y_MODEL_SCALE;
                  float targetZ = (
                        -pixel[0] * rightZ + pixel[2] * yawCos
                     )
                     * ASSEMBLY_Z_MODEL_SCALE;
                  float arc = (float)Math.sin(smoothProgress * ASSEMBLY_ARC_PI) * ASSEMBLY_ARC_HEIGHT;
                  float positionX = Mth.lerp(smoothProgress, pixel[16], targetX);
                  float positionY = Mth.lerp(smoothProgress, pixel[17], targetY)
                     + arc * ASSEMBLY_ARC_Y_MULTIPLIER;
                  float positionZ = Mth.lerp(smoothProgress, pixel[18], targetZ);
                  this.rotateModelVector(
                     pixel[3],
                     pixel[4],
                     pixel[5],
                     rightX,
                     rightZ,
                     yawSin,
                     yawCos,
                     this.uAxis
                  );
                  this.rotateModelVector(
                     pixel[6],
                     pixel[7],
                     pixel[8],
                     rightX,
                     rightZ,
                     yawSin,
                     yawCos,
                     this.vAxis
                  );
                  this.rotateModelVector(
                     pixel[9],
                     pixel[10],
                     pixel[11],
                     rightX,
                     rightZ,
                     yawSin,
                     yawCos,
                     this.normal
                  );
                  float remainingProgress = 1.0F - smoothProgress;
                  if (remainingProgress > 0.0F) {
                     this.rotation
                        .setAngleAxis(
                           pixel[23] * remainingProgress,
                           pixel[20],
                           pixel[21],
                           pixel[22]
                        );
                     this.rotation.transform(this.uAxis);
                     this.rotation.transform(this.vAxis);
                     this.rotation.transform(this.normal);
                  }

                  float pixelScale = INITIAL_PIXEL_SCALE + PIXEL_SCALE_PROGRESS_WEIGHT * smoothProgress;
                  this.uAxis.mul(pixel[12] * ASSEMBLY_U_AXIS_MODEL_SCALE * pixelScale);
                  this.vAxis.mul(pixel[13] * ASSEMBLY_V_AXIS_MODEL_SCALE * pixelScale);
                  float minU = pixel[14] / ASSEMBLY_MIN_U_TEXTURE_SIZE;
                  float minV = pixel[15] / ASSEMBLY_MIN_V_TEXTURE_SIZE;
                  float maxU = (pixel[14] + 1.0F) / ASSEMBLY_MAX_U_TEXTURE_SIZE;
                  float maxV = (pixel[15] + 1.0F) / ASSEMBLY_MAX_V_TEXTURE_SIZE;
                  this.emitVertex(
                     vertices,
                     pose,
                     positionX - this.uAxis.x - this.vAxis.x,
                     positionY - this.uAxis.y - this.vAxis.y,
                     positionZ - this.uAxis.z - this.vAxis.z,
                     minU,
                     minV,
                     alpha,
                     packedLight
                  );
                  this.emitVertex(
                     vertices,
                     pose,
                     positionX - this.uAxis.x + this.vAxis.x,
                     positionY - this.uAxis.y + this.vAxis.y,
                     positionZ - this.uAxis.z + this.vAxis.z,
                     minU,
                     maxV,
                     alpha,
                     packedLight
                  );
                  this.emitVertex(
                     vertices,
                     pose,
                     positionX + this.uAxis.x + this.vAxis.x,
                     positionY + this.uAxis.y + this.vAxis.y,
                     positionZ + this.uAxis.z + this.vAxis.z,
                     maxU,
                     maxV,
                     alpha,
                     packedLight
                  );
                  this.emitVertex(
                     vertices,
                     pose,
                     positionX + this.uAxis.x - this.vAxis.x,
                     positionY + this.uAxis.y - this.vAxis.y,
                     positionZ + this.uAxis.z - this.vAxis.z,
                     maxU,
                     minV,
                     alpha,
                     packedLight
                  );
               }
            }
         }
      }
   }

   private static float[] getFaceVAxis(int faceIndex) {
      return faceIndex != 4 && faceIndex != 5 ? new float[]{0.0F, SIDE_FACE_V_Y, 0.0F} : new float[]{0.0F, 0.0F, 1.0F};
   }

   private static float[] getFaceNormal(int faceIndex) {
      return switch (faceIndex) {
         case 0 -> new float[]{0.0F, 0.0F, 1.0F};
         case 1 -> new float[]{0.0F, 0.0F, BACK_FACE_NORMAL_Z};
         case 2 -> new float[]{LEFT_FACE_NORMAL_X, 0.0F, 0.0F};
         case 3 -> new float[]{1.0F, 0.0F, 0.0F};
         case 4 -> new float[]{0.0F, 1.0F, 0.0F};
         default -> new float[]{0.0F, BOTTOM_FACE_NORMAL_Y, 0.0F};
      };
   }

   private SkinAssemblyRenderer(ResourceLocation texture) {
      this.texture = texture;
   }

   static sg.SkinAssemblyRenderer create(PlayerSkin skin, RandomSource random) {
      sg.SkinAssemblyRenderer renderer = new sg.SkinAssemblyRenderer(skin.texture());
      NativeImage image = getSkinImage(skin.texture());
      int armWidth = skin.model() == PlayerSkin.Model.SLIM ? 3 : 4;
      renderer.addCuboidPixels(image, random, -4, 4, 24, 32, -4, 4, 0, 0, 0.0F);
      renderer.addCuboidPixels(image, random, -4, 4, 24, 32, -4, 4, 32, 0, HEAD_OVERLAY_EXPANSION);
      renderer.addCuboidPixels(image, random, -4, 4, 12, 24, -2, 2, 16, 16, 0.0F);
      renderer.addCuboidPixels(image, random, -4, 4, 12, 24, -2, 2, 16, 32, TORSO_OVERLAY_EXPANSION);
      renderer.addCuboidPixels(image, random, -4 - armWidth, -4, 12, 24, -2, 2, 40, 16, 0.0F);
      renderer.addCuboidPixels(image, random, -4 - armWidth, -4, 12, 24, -2, 2, 40, 32, RIGHT_ARM_OVERLAY_EXPANSION);
      renderer.addCuboidPixels(image, random, 4, 4 + armWidth, 12, 24, -2, 2, 32, 48, 0.0F);
      renderer.addCuboidPixels(image, random, 4, 4 + armWidth, 12, 24, -2, 2, 48, 48, LEFT_ARM_OVERLAY_EXPANSION);
      renderer.addCuboidPixels(image, random, -4, 0, 0, 12, -2, 2, 0, 16, 0.0F);
      renderer.addCuboidPixels(image, random, -4, 0, 0, 12, -2, 2, 0, 32, RIGHT_LEG_OVERLAY_EXPANSION);
      renderer.addCuboidPixels(image, random, 0, 4, 0, 12, -2, 2, 16, 48, 0.0F);
      renderer.addCuboidPixels(image, random, 0, 4, 0, 12, -2, 2, 0, 48, LEFT_LEG_OVERLAY_EXPANSION);
      return renderer;
   }

   private static float[] getFaceUAxis(int faceIndex) {
      return switch (faceIndex) {
         case 1 -> new float[]{FACE_BACK_U_X, 0.0F, 0.0F};
         case 2 -> new float[]{0.0F, 0.0F, 1.0F};
         case 3 -> new float[]{0.0F, 0.0F, FACE_RIGHT_U_Z};
         default -> new float[]{1.0F, 0.0F, 0.0F};
      };
   }

   private void addFacePixels(
      NativeImage image,
      RandomSource random,
      int faceIndex,
      int textureU,
      int textureV,
      int width,
      int height,
      float originX,
      float originY,
      float originZ,
      float pixelWidth,
      float pixelHeight,
      boolean overlay,
      int minimumBodyY,
      int maximumBodyY
   ) {
      float[] uAxis = getFaceUAxis(faceIndex);
      float[] vAxis = getFaceVAxis(faceIndex);
      float[] faceNormal = getFaceNormal(faceIndex);

      for (int pixelX = 0; pixelX < width; pixelX++) {
         for (int pixelY = 0; pixelY < height; pixelY++) {
            int u = textureU + pixelX;
            int v = textureV + pixelY;
            if (image != null) {
               if (u >= image.getWidth() || v >= image.getHeight()) {
                  continue;
               }

               int alpha = image.getPixel(u, v) >>> 24;
               if (alpha == 0) {
                  continue;
               }
            } else if (overlay) {
               continue;
            }

            float centerU = (pixelX + PIXEL_U_CENTER_OFFSET) * pixelWidth;
            float centerV = (pixelY + PIXEL_V_CENTER_OFFSET) * pixelHeight;
            float modelX = originX
               + uAxis[0] * centerU
               + vAxis[0] * centerV;
            float modelY = originY
               + uAxis[1] * centerU
               + vAxis[1] * centerV;
            float modelZ = originZ
               + uAxis[2] * centerU
               + vAxis[2] * centerV;
            double spawnAngle = random.nextDouble() * SPAWN_ANGLE_PI * SPAWN_ANGLE_REVOLUTION_MULTIPLIER;
            double spawnRadius = SPAWN_MINIMUM_RADIUS + random.nextDouble() * SPAWN_RADIUS_RANGE;
            float relativeHeight = Mth.clamp(modelY / MODEL_HEIGHT_NORMALIZATION, 0.0F, 1.0F);
            float startDelay = Mth.clamp(relativeHeight * HEIGHT_STAGGER_WEIGHT + random.nextFloat() * RANDOM_STAGGER_WEIGHT, 0.0F, 1.0F);
            Vector3f spinAxis = new Vector3f(
               random.nextFloat() * 2.0F - 1.0F,
               random.nextFloat() * 2.0F - 1.0F,
               random.nextFloat() * 2.0F - 1.0F
            );
            if (spinAxis.lengthSquared() < MINIMUM_SPIN_AXIS_LENGTH_SQUARED) {
               spinAxis.set(0.0F, 1.0F, 0.0F);
            }

            spinAxis.normalize();
            this.pixels
               .add(
                  new float[]{
                     modelX,
                     modelY,
                     modelZ,
                     uAxis[0],
                     uAxis[1],
                     uAxis[2],
                     vAxis[0],
                     vAxis[1],
                     vAxis[2],
                     faceNormal[0],
                     faceNormal[1],
                     faceNormal[2],
                     pixelWidth * PIXEL_U_HALF_EXTENT,
                     pixelHeight * PIXEL_V_HALF_EXTENT,
                     u,
                     v,
                     (float)(Math.cos(spawnAngle) * spawnRadius),
                     (float)(SPAWN_MINIMUM_Y + random.nextDouble() * SPAWN_Y_RANGE),
                     (float)(Math.sin(spawnAngle) * spawnRadius),
                     startDelay,
                     spinAxis.x,
                     spinAxis.y,
                     spinAxis.z,
                     (float)((1.0 + random.nextDouble() * SPIN_ANGLE_RANDOM_MULTIPLIER) * SPIN_ANGLE_PI)
                  }
               );
         }
      }
   }

   void renderHeightSlice(
      PoseStack poses,
      MultiBufferSource buffers,
      float modelHeight,
      boolean upperSlice,
      float yaw,
      int packedLight
   ) {
      double yawRadians = Math.toRadians(yaw);
      float yawSin = (float)(-Math.sin(yawRadians));
      float yawCos = (float)Math.cos(yawRadians);
      float rightX = -yawCos;
      float rightZ = yawSin;
      VertexConsumer vertices = buffers.getBuffer(RenderType.entityTranslucent(this.texture));
      Matrix4f pose = poses.last().pose();

      for (float[] pixel : this.pixels) {
         if (pixel[1] >= modelHeight == upperSlice) {
            float positionX = (
                  -pixel[0] * rightX + pixel[2] * yawSin
               )
               * SLICE_X_MODEL_SCALE;
            float positionY = pixel[1] * SLICE_Y_MODEL_SCALE;
            float positionZ = (
                  -pixel[0] * rightZ + pixel[2] * yawCos
               )
               * SLICE_Z_MODEL_SCALE;
            this.rotateModelVector(
               pixel[3],
               pixel[4],
               pixel[5],
               rightX,
               rightZ,
               yawSin,
               yawCos,
               this.uAxis
            );
            this.rotateModelVector(
               pixel[6],
               pixel[7],
               pixel[8],
               rightX,
               rightZ,
               yawSin,
               yawCos,
               this.vAxis
            );
            this.rotateModelVector(
               pixel[9],
               pixel[10],
               pixel[11],
               rightX,
               rightZ,
               yawSin,
               yawCos,
               this.normal
            );
            this.uAxis.mul(pixel[12] * SLICE_U_AXIS_MODEL_SCALE);
            this.vAxis.mul(pixel[13] * SLICE_V_AXIS_MODEL_SCALE);
            float minU = pixel[14] / SLICE_MIN_U_TEXTURE_SIZE;
            float minV = pixel[15] / SLICE_MIN_V_TEXTURE_SIZE;
            float maxU = (pixel[14] + 1.0F) / SLICE_MAX_U_TEXTURE_SIZE;
            float maxV = (pixel[15] + 1.0F) / SLICE_MAX_V_TEXTURE_SIZE;
            this.emitVertex(
               vertices,
               pose,
               positionX - this.uAxis.x - this.vAxis.x,
               positionY - this.uAxis.y - this.vAxis.y,
               positionZ - this.uAxis.z - this.vAxis.z,
               minU,
               minV,
               255,
               packedLight
            );
            this.emitVertex(
               vertices,
               pose,
               positionX - this.uAxis.x + this.vAxis.x,
               positionY - this.uAxis.y + this.vAxis.y,
               positionZ - this.uAxis.z + this.vAxis.z,
               minU,
               maxV,
               255,
               packedLight
            );
            this.emitVertex(
               vertices,
               pose,
               positionX + this.uAxis.x + this.vAxis.x,
               positionY + this.uAxis.y + this.vAxis.y,
               positionZ + this.uAxis.z + this.vAxis.z,
               maxU,
               maxV,
               255,
               packedLight
            );
            this.emitVertex(
               vertices,
               pose,
               positionX + this.uAxis.x - this.vAxis.x,
               positionY + this.uAxis.y - this.vAxis.y,
               positionZ + this.uAxis.z - this.vAxis.z,
               maxU,
               minV,
               255,
               packedLight
            );
         }
      }
   }

   private void rotateModelVector(
      float modelX,
      float modelY,
      float modelZ,
      float rightX,
      float rightZ,
      float forwardX,
      float forwardZ,
      Vector3f result
   ) {
      result.set(
         -modelX * rightX + modelZ * forwardX,
         modelY,
         -modelX * rightZ + modelZ * forwardZ
      );
   }

   private void emitVertex(
      VertexConsumer vertices,
      Matrix4f pose,
      float x,
      float y,
      float z,
      float u,
      float v,
      int alpha,
      int packedLight
   ) {
      vertices.addVertex(pose, x, y, z)
         .setColor(255, 255, 255, alpha)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(packedLight)
         .setNormal(this.normal.x, this.normal.y, this.normal.z);
   }

   private void addCuboidPixels(
      NativeImage image,
      RandomSource random,
      int minX,
      int maxX,
      int minY,
      int maxY,
      int minZ,
      int maxZ,
      int textureU,
      int textureV,
      float overlayExpansion
   ) {
      int width = maxX - minX;
      int height = maxY - minY;
      int depth = maxZ - minZ;
      float expandedMinX = minX - overlayExpansion;
      float expandedMaxX = maxX + overlayExpansion;
      float expandedMinY = minY - overlayExpansion;
      float expandedMaxY = maxY + overlayExpansion;
      float expandedMinZ = minZ - overlayExpansion;
      float expandedMaxZ = maxZ + overlayExpansion;
      boolean overlay = overlayExpansion > 0.0F;
      this.addFacePixels(
         image,
         random,
         0,
         textureU + depth,
         textureV + depth,
         width,
         height,
         expandedMinX,
         expandedMaxY,
         expandedMaxZ,
         (expandedMaxX - expandedMinX) / width,
         (expandedMaxY - expandedMinY) / height,
         overlay,
         minY,
         maxY
      );
      this.addFacePixels(
         image,
         random,
         1,
         textureU + depth + width + depth,
         textureV + depth,
         width,
         height,
         expandedMaxX,
         expandedMaxY,
         expandedMinZ,
         (expandedMaxX - expandedMinX) / width,
         (expandedMaxY - expandedMinY) / height,
         overlay,
         minY,
         maxY
      );
      this.addFacePixels(
         image,
         random,
         2,
         textureU,
         textureV + depth,
         depth,
         height,
         expandedMinX,
         expandedMaxY,
         expandedMinZ,
         (expandedMaxZ - expandedMinZ) / depth,
         (expandedMaxY - expandedMinY) / height,
         overlay,
         minY,
         maxY
      );
      this.addFacePixels(
         image,
         random,
         3,
         textureU + depth + width,
         textureV + depth,
         depth,
         height,
         expandedMaxX,
         expandedMaxY,
         expandedMaxZ,
         (expandedMaxZ - expandedMinZ) / depth,
         (expandedMaxY - expandedMinY) / height,
         overlay,
         minY,
         maxY
      );
      this.addFacePixels(
         image,
         random,
         4,
         textureU + depth,
         textureV,
         width,
         depth,
         expandedMinX,
         expandedMaxY,
         expandedMinZ,
         (expandedMaxX - expandedMinX) / width,
         (expandedMaxZ - expandedMinZ) / depth,
         overlay,
         maxY,
         maxY
      );
      this.addFacePixels(
         image,
         random,
         5,
         textureU + depth + width,
         textureV,
         width,
         depth,
         expandedMinX,
         expandedMinY,
         expandedMinZ,
         (expandedMaxX - expandedMinX) / width,
         (expandedMaxZ - expandedMinZ) / depth,
         overlay,
         minY,
         minY
      );
   }

   private static NativeImage getSkinImage(ResourceLocation texture) {
      if (skinImages.containsKey(texture)) {
         return skinImages.get(texture);
      }

      NativeImage image = null;
      Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
      if (resource.isPresent()) {
         try (InputStream input = resource.get().open()) {
            image = NativeImage.read(input);
         } catch (Exception imageReadFailure) {
            image = null;
         }
      }

      skinImages.put(texture, image);
      return image;
   }

   static boolean isAssemblyComplete(float progress) {
      return progress >= ASSEMBLY_COMPLETE_PROGRESS;
   }
}
