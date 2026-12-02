package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.logging.LogUtils;
import java.util.Arrays;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

public final class ContourDashRenderQueue {
   private static final Logger LOGGER = LogUtils.getLogger();
   static final int MAX_SEGMENTS = 96;
   static final int MAX_LOOPS = 8;
   static final int MAX_MASKS = 16;
   private static final int MAX_ENTRIES = 24;
   private static final int PARAMETER_STRIDE = 36;
   private static final float[][] segmentData = new float[24][768];
   private static final int[] segmentCounts = new int[24];
   private static final float[] parameters = new float[864];
   private static final float[] bounds = new float[96];
   private static final float[][] maskData = new float[24][64];
   private static final float[][] loopData = new float[24][32];
   private static final int[] loopCounts = new int[24];
   private static final int[] maskCounts = new int[24];
   private static final float[] pendingMasks = new float[64];
   private static int pendingMaskCount;
   private static int entryCount;
   private static sg.UiShaderProgram shader;
   private static int vertexArray;
   private static int sceneTexture;
   private static int sceneWidth;
   private static int sceneHeight;
   private static boolean disabled;
   private static final float MIN_CONTOUR_ALPHA = 0.004F;
   private static final float INITIAL_MIN_X = Float.MAX_VALUE;
   private static final float INITIAL_MIN_Y = Float.MAX_VALUE;
   private static final float INITIAL_MAX_X = -Float.MAX_VALUE;
   private static final float INITIAL_MAX_Y = -Float.MAX_VALUE;
   private static final float ARC_TYPE_THRESHOLD = 0.5F;
   private static final float RED_CHANNEL_MAX = 255.0F;
   private static final float GREEN_CHANNEL_MAX = 255.0F;
   private static final float BLUE_CHANNEL_MAX = 255.0F;
   private static final float ALPHA_CHANNEL_MAX = 255.0F;
   private static final float LENS_PADDING_HALF_WIDTH = 0.5F;
   private static final float GLOW_PADDING_SCALE = 2.6F;
   private static final float CONTOUR_PADDING = 4.0F;
   private static final float MIN_LOOP_ALPHA = 0.004F;
   private static final float INITIAL_LOOP_MIN_X = Float.MAX_VALUE;
   private static final float INITIAL_LOOP_MIN_Y = Float.MAX_VALUE;
   private static final float INITIAL_LOOP_MAX_X = -Float.MAX_VALUE;
   private static final float INITIAL_LOOP_MAX_Y = -Float.MAX_VALUE;
   private static final float MIN_LOOP_DASH_COUNT = 3.0F;
   private static final float MIN_BLENDED_LOOP_DASH_COUNT = 3.0F;
   private static final float LOOP_RED_CHANNEL_MAX = 255.0F;
   private static final float LOOP_GREEN_CHANNEL_MAX = 255.0F;
   private static final float LOOP_BLUE_CHANNEL_MAX = 255.0F;
   private static final float LOOP_ALPHA_CHANNEL_MAX = 255.0F;
   private static final float LOOP_MODE = 5.0F;
   private static final float MIN_DASH_FRACTION = 0.05F;
   private static final float MAX_DASH_FRACTION = 0.95F;
   private static final float MIN_LOOP_GLOW_RADIUS = 0.5F;
   private static final float LOOP_GLOW_PADDING_SCALE = 2.6F;
   private static final float LOOP_PADDING = 4.0F;
   private static final int WRAP_S_CLAMP_TO_EDGE = 33071;
   private static final int WRAP_T_CLAMP_TO_EDGE = 33071;
   private static final int SCENE_INTERNAL_FORMAT_RGBA8 = 32856;
   private static final int INITIAL_VERTEX_ARRAY_BINDING = 34229;
   private static final String SHADER_FAILURE_MESSAGE = "Стеклянный пунктир отключён";
   private static final int VERTEX_ARRAY_BINDING = 34229;
   private static final int READ_FRAMEBUFFER_BINDING = 36010;
   private static final int READ_FRAMEBUFFER_TARGET = 36008;
   private static final int SCENE_TEXTURE_UNIT = 33984;
   private static final String SCENE_UNIFORM = "uScene";
   private static final String HAS_SCENE_UNIFORM = "uHasScene";
   private static final String SCREEN_SIZE_UNIFORM = "uScreenSize";
   private static final String PIXEL_SCALE_UNIFORM = "uPixel";
   private static final float MIN_PIXEL_SCALE = 0.25F;
   private static final float PURE_DASH_MODE_THRESHOLD = 2.5F;
   private static final float LOOP_MODE_THRESHOLD = 4.5F;
   private static final String RECT_UNIFORM = "uRect";
   private static final String PAD_UNIFORM = "uPad";
   private static final String SEGMENTS_UNIFORM = "uSegments";
   private static final String COUNT_UNIFORM = "uCount";
   private static final String DASH_UNIFORM = "uDash";
   private static final String COLOR_UNIFORM = "uColor";
   private static final String LENS_UNIFORM = "uLens";
   private static final String LOOK_UNIFORM = "uLook";
   private static final String EXTRA_UNIFORM = "uExtra";
   private static final String RIM_UNIFORM = "uRim";
   private static final String LOOPS_UNIFORM = "uLoops";
   private static final String MASK_COUNT_UNIFORM = "uMaskCount";
   private static final String MASK_UNIFORM = "uMask";
   private static final int RESTORE_READ_FRAMEBUFFER_TARGET = 36008;

   static void reset() {
      entryCount = 0;
      pendingMaskCount = 0;
   }

   static void renderAll(float width, float height) {
      render(width, height, entryCount);
   }

   private static boolean ensureSceneTexture(int width, int height) {
      if (sceneTexture != 0 && sceneWidth == width && sceneHeight == height) {
         return true;
      }

      if (sceneTexture != 0) {
         GlStateManager._deleteTexture(sceneTexture);
         sceneTexture = 0;
      }

      sceneTexture = GlStateManager._genTexture();
      GlStateManager._bindTexture(sceneTexture);
      GlStateManager._texParameter(3553, 10241, 9729);
      GlStateManager._texParameter(3553, 10240, 9729);
      GlStateManager._texParameter(3553, 10242, WRAP_S_CLAMP_TO_EDGE);
      GlStateManager._texParameter(3553, 10243, WRAP_T_CLAMP_TO_EDGE);
      GlStateManager._texImage2D(3553, 0, SCENE_INTERNAL_FORMAT_RGBA8, width, height, 0, 6408, 5121, null);
      sceneWidth = width;
      sceneHeight = height;
      return true;
   }

   private ContourDashRenderQueue() {
   }

   static void appendContour(
      float[] sourceSegments,
      int count,
      float lineWidth,
      float dashLength,
      float gapLength,
      float phase,
      int color,
      int mode,
      float lensStrength,
      float chromaticSplit,
      float edgeBend,
      float extraRadius,
      float shadowStrength,
      float tintOrGlowStrength,
      float highlightStrength,
      float alpha
   ) {
      if (!disabled && entryCount < 24 && count > 0 && !(alpha <= MIN_CONTOUR_ALPHA)) {
         int segmentCount = Math.min(count, 96);
         float[] packedSegments = segmentData[entryCount];
         float totalLength = 0.0F;
         float minX = INITIAL_MIN_X;
         float minY = INITIAL_MIN_Y;
         float maxX = INITIAL_MAX_X;
         float maxY = INITIAL_MAX_Y;

         for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
            int sourceOffset = segmentIndex * 6;
            int targetOffset = segmentIndex * 8;
            float type = sourceSegments[sourceOffset];
            float segmentLength;
            if (type < ARC_TYPE_THRESHOLD) {
               float startX = sourceSegments[sourceOffset + 1];
               float startY = sourceSegments[sourceOffset + 2] + sg.UiRenderer.yOffset;
               float endX = sourceSegments[sourceOffset + 3];
               float endY = sourceSegments[sourceOffset + 4] + sg.UiRenderer.yOffset;
               segmentLength = (float)Math.hypot(
                  endX - startX, endY - startY
               );
               packedSegments[targetOffset] = 0.0F;
               packedSegments[targetOffset + 1] = startX;
               packedSegments[targetOffset + 2] = startY;
               packedSegments[targetOffset + 3] = endX;
               packedSegments[targetOffset + 4] = endY;
               packedSegments[targetOffset + 5] = 0.0F;
               minX = Math.min(minX, Math.min(startX, endX));
               minY = Math.min(minY, Math.min(startY, endY));
               maxX = Math.max(maxX, Math.max(startX, endX));
               maxY = Math.max(maxY, Math.max(startY, endY));
            } else {
               float centerX = sourceSegments[sourceOffset + 1];
               float centerY = sourceSegments[sourceOffset + 2] + sg.UiRenderer.yOffset;
               float radius = sourceSegments[sourceOffset + 3];
               segmentLength = Math.abs(sourceSegments[sourceOffset + 5]) * radius;
               packedSegments[targetOffset] = 1.0F;
               packedSegments[targetOffset + 1] = centerX;
               packedSegments[targetOffset + 2] = centerY;
               packedSegments[targetOffset + 3] = radius;
               packedSegments[targetOffset + 4] = sourceSegments[sourceOffset + 4];
               packedSegments[targetOffset + 5] = sourceSegments[sourceOffset + 5];
               minX = Math.min(minX, centerX - radius);
               minY = Math.min(minY, centerY - radius);
               maxX = Math.max(maxX, centerX + radius);
               maxY = Math.max(maxY, centerY + radius);
            }

            packedSegments[targetOffset + 6] = totalLength;
            packedSegments[targetOffset + 7] = segmentLength;
            totalLength += segmentLength;
         }

         if (totalLength <= 1.0F) {
            pendingMaskCount = 0;
         } else {
            float requestedPeriod = Math.max(1.0F, dashLength + gapLength);
            int dashCount = Math.max(4, Math.round(totalLength / requestedPeriod));
            float period = totalLength / dashCount;
            float scaledDashLength = period * dashLength / requestedPeriod;
            int parameterOffset = entryCount * 36;
            parameters[parameterOffset] = lineWidth;
            parameters[parameterOffset + 1] = scaledDashLength;
            parameters[parameterOffset + 2] = period;
            parameters[parameterOffset + 3] = (phase % period + period)
               % period;
            parameters[parameterOffset + 4] = (color >>> 16 & 0xFF) / RED_CHANNEL_MAX;
            parameters[parameterOffset + 5] = (color >>> 8 & 0xFF) / GREEN_CHANNEL_MAX;
            parameters[parameterOffset + 6] = (color & 0xFF) / BLUE_CHANNEL_MAX;
            parameters[parameterOffset + 7] = (color >>> 24 & 0xFF)
               / ALPHA_CHANNEL_MAX
               * Math.max(0.0F, Math.min(1.0F, alpha))
               * sg.UiRenderer.globalAlpha();
            parameters[parameterOffset + 8] = lensStrength;
            parameters[parameterOffset + 9] = chromaticSplit;
            parameters[parameterOffset + 10] = totalLength;
            parameters[parameterOffset + 11] = edgeBend;
            parameters[parameterOffset + 12] = shadowStrength;
            parameters[parameterOffset + 13] = tintOrGlowStrength;
            parameters[parameterOffset + 14] = highlightStrength;
            parameters[parameterOffset + 15] = mode;
            parameters[parameterOffset + 16] = Math.max(0.0F, extraRadius);
            float padding = lineWidth
               + (
                  mode == 2
                     ? Math.max(0.0F, extraRadius) + lensStrength * lineWidth * LENS_PADDING_HALF_WIDTH
                     : (mode >= 3 ? Math.max(0.0F, extraRadius) * GLOW_PADDING_SCALE : 0.0F)
               )
               + CONTOUR_PADDING;
            bounds[entryCount * 4] = minX - padding;
            bounds[entryCount * 4 + 1] = minY - padding;
            bounds[entryCount * 4 + 2] = maxX + padding;
            bounds[entryCount * 4 + 3] = maxY + padding;
            segmentCounts[entryCount] = segmentCount;
            loopCounts[entryCount] = 0;
            maskCounts[entryCount] = pendingMaskCount;

            for (int maskOffset = 0; maskOffset < pendingMaskCount * 4; maskOffset += 2) {
               maskData[entryCount][maskOffset] = pendingMasks[maskOffset];
               maskData[entryCount][maskOffset + 1] = pendingMasks[maskOffset + 1] + sg.UiRenderer.yOffset;
            }

            pendingMaskCount = 0;
            entryCount++;
         }
      } else {
         pendingMaskCount = 0;
      }
   }

   static void render(float width, float height, int requestedCount) {
      int drawCount = Math.max(0, Math.min(requestedCount, entryCount));
      if (drawCount != 0) {
         if (disabled) {
            discard(drawCount);
         } else {
            if (shader == null) {
               try {
                  shader = sg.UiShaderProgram.create(new sg.ContourDashFragmentSource());
                  int initialVertexArray = GL11.glGetInteger(INITIAL_VERTEX_ARRAY_BINDING);
                  vertexArray = GL30.glGenVertexArrays();
                  GL30.glBindVertexArray(vertexArray);
                  GL30.glBindVertexArray(initialVertexArray);
               } catch (RuntimeException shaderFailure) {
                  disabled = true;
                  discard(drawCount);
                  LOGGER.warn(SHADER_FAILURE_MESSAGE, shaderFailure);
                  return;
               }
            }

            int pixelWidth = sg.UiGlowRenderer.targetWidth() > 0 ? sg.UiGlowRenderer.targetWidth() : Math.round(width * sg.UiRenderer.pixelScale());
            int pixelHeight = sg.UiGlowRenderer.targetHeight() > 0 ? sg.UiGlowRenderer.targetHeight() : Math.round(height * sg.UiRenderer.pixelScale());
            boolean hasScene = pixelWidth > 0
               && pixelHeight > 0
               && ensureSceneTexture(pixelWidth, pixelHeight);
            float pixelScaleX = pixelWidth / Math.max(1.0F, width);
            float pixelScaleY = pixelHeight / Math.max(1.0F, height);
            int previousVertexArray = GL11.glGetInteger(VERTEX_ARRAY_BINDING);
            int sceneFramebuffer = sg.UiGlowRenderer.targetFramebuffer();
            int previousReadFramebuffer = hasScene && sceneFramebuffer >= 0 ? GL11.glGetInteger(READ_FRAMEBUFFER_BINDING) : -1;
            if (previousReadFramebuffer >= 0) {
               GlStateManager._glBindFramebuffer(READ_FRAMEBUFFER_TARGET, sceneFramebuffer);
            }

            GlStateManager._activeTexture(SCENE_TEXTURE_UNIT);
            GlStateManager._bindTexture(hasScene ? sceneTexture : 0);
            shader.bind();
            shader.setUniformInt(SCENE_UNIFORM, 0);
            shader.setUniform(HAS_SCENE_UNIFORM, hasScene ? 1.0F : 0.0F);
            shader.setUniform(SCREEN_SIZE_UNIFORM, width, height);
            shader.setUniform(PIXEL_SCALE_UNIFORM, Math.max(MIN_PIXEL_SCALE, sg.UiRenderer.pixelScale()));
            sg.UiShaderClip.upload(shader);
            GL30.glBindVertexArray(vertexArray);

            for (int entryIndex = 0; entryIndex < drawCount; entryIndex++) {
               int parameterOffset = entryIndex * 36;
               float minX = bounds[entryIndex * 4];
               float minY = bounds[entryIndex * 4 + 1];
               float maxX = bounds[entryIndex * 4 + 2];
               float maxY = bounds[entryIndex * 4 + 3];
               float mode = parameters[parameterOffset + 15];
               if (hasScene
                  && (mode < PURE_DASH_MODE_THRESHOLD || mode > LOOP_MODE_THRESHOLD && parameters[parameterOffset + 8] > 0.0F)) {
                  int copyMinX = Math.max(0, (int)Math.floor(minX * pixelScaleX));
                  int copyMaxX = Math.min(
                     pixelWidth, (int)Math.ceil(maxX * pixelScaleX)
                  );
                  int copyMinY = Math.max(0, (int)Math.floor(minY * pixelScaleY));
                  int copyMaxY = Math.min(
                     pixelHeight, (int)Math.ceil(maxY * pixelScaleY)
                  );
                  if (copyMaxX > copyMinX && copyMaxY > copyMinY) {
                     GL11.glCopyTexSubImage2D(
                        3553,
                        0,
                        copyMinX,
                        pixelHeight - copyMaxY,
                        copyMinX,
                        pixelHeight - copyMaxY,
                        copyMaxX - copyMinX,
                        copyMaxY - copyMinY
                     );
                  }
               }

               shader.setUniform(RECT_UNIFORM, minX, minY, maxX, maxY);
               shader.setUniform(PAD_UNIFORM, 0.0F);
               shader.setUniform4Array(SEGMENTS_UNIFORM, segmentData[entryIndex], 0, segmentCounts[entryIndex] * 2);
               shader.setUniform(COUNT_UNIFORM, segmentCounts[entryIndex]);
               shader.setUniform(
                  DASH_UNIFORM,
                  parameters[parameterOffset],
                  parameters[parameterOffset + 1],
                  parameters[parameterOffset + 2],
                  parameters[parameterOffset + 3]
               );
               shader.setUniform(
                  COLOR_UNIFORM,
                  parameters[parameterOffset + 4],
                  parameters[parameterOffset + 5],
                  parameters[parameterOffset + 6],
                  parameters[parameterOffset + 7]
               );
               shader.setUniform(
                  LENS_UNIFORM,
                  parameters[parameterOffset + 8],
                  parameters[parameterOffset + 9],
                  parameters[parameterOffset + 10],
                  parameters[parameterOffset + 11]
               );
               shader.setUniform(
                  LOOK_UNIFORM,
                  parameters[parameterOffset + 12],
                  parameters[parameterOffset + 13],
                  parameters[parameterOffset + 14],
                  parameters[parameterOffset + 15]
               );
               shader.setUniform(EXTRA_UNIFORM, parameters[parameterOffset + 16], parameters[parameterOffset + 33], 0.0F, 0.0F);
               shader.setUniform(
                  RIM_UNIFORM,
                  parameters[parameterOffset + 17],
                  parameters[parameterOffset + 18],
                  parameters[parameterOffset + 19],
                  parameters[parameterOffset + 20]
               );
               if (loopCounts[entryIndex] > 0) {
                  shader.setUniform4Array(LOOPS_UNIFORM, loopData[entryIndex], 0, loopCounts[entryIndex]);
               }

               shader.setUniform(MASK_COUNT_UNIFORM, maskCounts[entryIndex]);
               if (maskCounts[entryIndex] > 0) {
                  shader.setUniform4Array(MASK_UNIFORM, maskData[entryIndex], 0, maskCounts[entryIndex]);
               }

               GL11.glDrawArrays(5, 0, 4);
            }

            GL30.glBindVertexArray(previousVertexArray);
            shader.unbind();
            GlStateManager._bindTexture(0);
            if (previousReadFramebuffer >= 0) {
               GlStateManager._glBindFramebuffer(RESTORE_READ_FRAMEBUFFER_TARGET, previousReadFramebuffer);
            }

            discard(drawCount);
         }
      }
   }

   static void discard(int requestedCount) {
      int discardCount = Math.max(0, Math.min(requestedCount, entryCount));
      if (discardCount != 0) {
         int remainingCount = entryCount - discardCount;

         for (int index = 0; index < remainingCount; index++) {
            float[] previousSegments = segmentData[index];
            segmentData[index] = segmentData[index + discardCount];
            segmentData[index + discardCount] = previousSegments;
            float[] previousMasks = maskData[index];
            maskData[index] = maskData[index + discardCount];
            maskData[index + discardCount] = previousMasks;
            float[] previousLoops = loopData[index];
            loopData[index] = loopData[index + discardCount];
            loopData[index + discardCount] = previousLoops;
         }

         if (remainingCount > 0) {
            System.arraycopy(parameters, discardCount * 36, parameters, 0, remainingCount * 36);
            System.arraycopy(bounds, discardCount * 4, bounds, 0, remainingCount * 4);
            System.arraycopy(segmentCounts, discardCount, segmentCounts, 0, remainingCount);
            System.arraycopy(loopCounts, discardCount, loopCounts, 0, remainingCount);
            System.arraycopy(maskCounts, discardCount, maskCounts, 0, remainingCount);
         }

         entryCount = remainingCount;
      }
   }

   static void setMasks(float[] masks, int count) {
      pendingMaskCount = Math.max(0, Math.min(16, count));
      System.arraycopy(masks, 0, pendingMasks, 0, pendingMaskCount * 4);
   }

   static void appendLoops(
      float[] sourceSegments,
      int count,
      float[] sourceLoops,
      int loopCount,
      float lineWidth,
      float dashFraction,
      float glowAlpha,
      float glowRadius,
      float darkAlpha,
      float distortionBand,
      float lensStrength,
      float chromaticSplit,
      int color,
      float alpha
   ) {
      if (!disabled && entryCount < 24 && count > 0 && loopCount > 0 && !(alpha <= MIN_LOOP_ALPHA)) {
         int segmentCount = Math.min(count, 96);
         int clampedLoopCount = Math.min(loopCount, 8);
         float[] packedSegments = segmentData[entryCount];
         float[] packedLoops = loopData[entryCount];
         Arrays.fill(packedLoops, 0.0F);
         float minX = INITIAL_LOOP_MIN_X;
         float minY = INITIAL_LOOP_MIN_Y;
         float maxX = INITIAL_LOOP_MAX_X;
         float maxY = INITIAL_LOOP_MAX_Y;
         int previousLoop = -1;
         float totalLength = 0.0F;

         for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
            int sourceOffset = segmentIndex * 5;
            int targetOffset = segmentIndex * 8;
            int loopIndex = Math.max(
               0, Math.min(clampedLoopCount - 1, Math.round(sourceSegments[sourceOffset + 4]))
            );
            if (loopIndex != previousLoop) {
               previousLoop = loopIndex;
               totalLength = 0.0F;
            }

            float startX = sourceSegments[sourceOffset];
            float startY = sourceSegments[sourceOffset + 1] + sg.UiRenderer.yOffset;
            float endX = sourceSegments[sourceOffset + 2];
            float endY = sourceSegments[sourceOffset + 3] + sg.UiRenderer.yOffset;
            float segmentLength = (float)Math.hypot(
               endX - startX, endY - startY
            );
            packedSegments[targetOffset] = 0.0F;
            packedSegments[targetOffset + 1] = startX;
            packedSegments[targetOffset + 2] = startY;
            packedSegments[targetOffset + 3] = endX;
            packedSegments[targetOffset + 4] = endY;
            packedSegments[targetOffset + 5] = loopIndex;
            packedSegments[targetOffset + 6] = totalLength;
            packedSegments[targetOffset + 7] = segmentLength;
            totalLength += segmentLength;
            packedLoops[loopIndex * 4] = packedLoops[loopIndex * 4]
               + segmentLength;
            minX = Math.min(minX, Math.min(startX, endX));
            minY = Math.min(minY, Math.min(startY, endY));
            maxX = Math.max(maxX, Math.max(startX, endX));
            maxY = Math.max(maxY, Math.max(startY, endY));
         }

         for (int loopIndex = 0; loopIndex < clampedLoopCount; loopIndex++) {
            packedLoops[loopIndex * 4 + 1] = Math.max(MIN_LOOP_DASH_COUNT, sourceLoops[loopIndex * 3]);
            float phase = sourceLoops[loopIndex * 3 + 1];
            packedLoops[loopIndex * 4 + 2] = phase - (float)Math.floor(phase);
            float blendedCount = sourceLoops[loopIndex * 3 + 2];
            packedLoops[loopIndex * 4 + 3] = blendedCount >= MIN_BLENDED_LOOP_DASH_COUNT
               ? blendedCount
               : packedLoops[loopIndex * 4 + 1];
         }

         int parameterOffset = entryCount * 36;
         Arrays.fill(parameters, parameterOffset, parameterOffset + 36, 0.0F);
         parameters[parameterOffset] = lineWidth;
         parameters[parameterOffset + 4] = (color >>> 16 & 0xFF) / LOOP_RED_CHANNEL_MAX;
         parameters[parameterOffset + 5] = (color >>> 8 & 0xFF) / LOOP_GREEN_CHANNEL_MAX;
         parameters[parameterOffset + 6] = (color & 0xFF) / LOOP_BLUE_CHANNEL_MAX;
         parameters[parameterOffset + 7] = (color >>> 24 & 0xFF)
            / LOOP_ALPHA_CHANNEL_MAX
            * Math.max(0.0F, Math.min(1.0F, alpha))
            * sg.UiRenderer.globalAlpha();
         parameters[parameterOffset + 8] = Math.max(0.0F, lensStrength);
         parameters[parameterOffset + 9] = Math.max(0.0F, chromaticSplit);
         parameters[parameterOffset + 15] = LOOP_MODE;
         parameters[parameterOffset + 16] = Math.max(0.0F, distortionBand);
         parameters[parameterOffset + 18] = Math.max(MIN_DASH_FRACTION, Math.min(MAX_DASH_FRACTION, dashFraction));
         parameters[parameterOffset + 19] = Math.max(0.0F, Math.min(1.0F, darkAlpha));
         parameters[parameterOffset + 20] = Math.max(0.0F, glowAlpha);
         parameters[parameterOffset + 33] = Math.max(MIN_LOOP_GLOW_RADIUS, glowRadius);
         float padding = lineWidth
            + Math.max(Math.max(0.0F, distortionBand), glowRadius * LOOP_GLOW_PADDING_SCALE)
            + Math.max(0.0F, lensStrength)
            + LOOP_PADDING;
         bounds[entryCount * 4] = minX - padding;
         bounds[entryCount * 4 + 1] = minY - padding;
         bounds[entryCount * 4 + 2] = maxX + padding;
         bounds[entryCount * 4 + 3] = maxY + padding;
         segmentCounts[entryCount] = segmentCount;
         loopCounts[entryCount] = clampedLoopCount;
         maskCounts[entryCount] = 0;
         pendingMaskCount = 0;
         entryCount++;
      } else {
         pendingMaskCount = 0;
      }
   }

   static boolean hasEntries() {
      return entryCount > 0;
   }

   static int entryCount() {
      return entryCount;
   }
}
