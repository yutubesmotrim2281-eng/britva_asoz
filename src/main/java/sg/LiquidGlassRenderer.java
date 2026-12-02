package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

public final class LiquidGlassRenderer {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_RECTANGLES = 160;
   private static final int RECTANGLE_STRIDE = 40;
   public static final int MAX_BATCH_RECTANGLES = 12;
   private static final float[] rectangleData = new float[6400];
   private static final int[] mergeParents = new int[160];
   private static final int[] mergedIndices = new int[160];
   private static final float[] boxRects = new float[48];
   private static final float[] boxShapes = new float[48];
   private static final float[] boxLens = new float[48];
   private static int rectangleCount;
   private static sg.UiShaderProgram shader;
   private static int vao;
   private static int sceneFbo;
   private static int sceneTexture;
   private static int sceneWidth;
   private static int sceneHeight;
   private static long capturedAtNanos;
   private static int captureGeneration;
   private static boolean disabled;
   private static String failureMessage;
   private static float lightDirX = sg.LiquidGlassRenderer.DEFAULT_LIGHT_DIRECTION_X;
   private static float lightDirY = sg.LiquidGlassRenderer.DEFAULT_LIGHT_DIRECTION_Y;
   private static int probeMode;
   private static int sceneDownsampleFactor = 2;
   private static boolean condense;
   private static final float LIGHT_DIRECTION_EPSILON = 1.0E-4F;
   private static final long UNCAPTURED_SCENE_AGE = Long.MAX_VALUE;
   private static final String SCENE_CAPTURE_PROFILE = "снимок под стекло";
   private static final int CAPTURE_READ_FRAMEBUFFER_BINDING = 36010;
   private static final int CAPTURE_DRAW_FRAMEBUFFER_BINDING = 36006;
   private static final int CAPTURE_READ_FRAMEBUFFER_TARGET = 36008;
   private static final int CAPTURE_DRAW_FRAMEBUFFER_TARGET = 36009;
   private static final int RESTORE_READ_FRAMEBUFFER_TARGET = 36008;
   private static final int RESTORE_DRAW_FRAMEBUFFER_TARGET = 36009;
   private static final String SCENE_MIPMAP_PROFILE = "снимок: мип-уровни";
   private static final String IDLE_PROFILE = "простой";
   private static final int SCENE_WRAP_S_MODE = 33071;
   private static final int SCENE_WRAP_T_MODE = 33071;
   private static final int SCENE_TEXTURE_MAX_LEVEL_PARAM = 33085;
   private static final int SCENE_TEXTURE_INTERNAL_FORMAT = 32856;
   private static final int ALLOCATE_DRAW_FRAMEBUFFER_BINDING = 36006;
   private static final int ALLOCATE_DRAW_FRAMEBUFFER_TARGET = 36009;
   private static final int SCENE_ATTACHMENT_FRAMEBUFFER_TARGET = 36009;
   private static final int SCENE_COLOR_ATTACHMENT = 36064;
   private static final int STATUS_DRAW_FRAMEBUFFER_TARGET = 36009;
   private static final int ALLOCATE_RESTORE_FRAMEBUFFER_TARGET = 36009;
   private static final int FRAMEBUFFER_COMPLETE_STATUS = 36053;
   private static final float MIN_VISIBLE_ALPHA = 0.002F;
   private static final float MIN_MATERIAL_SCALE = 1.0E-4F;
   private static final float BLUR_MIP_THRESHOLD_PIXELS = 0.5F;
   private static final float BLUR_MIP_RADIUS_SCALE = 0.44F;
   private static final double BLUR_MIP_LOG_BASE = 2.0;
   private static final float CORNER_RADIUS_SIZE_FRACTION = 0.5F;
   private static final float MIN_RIM_WIDTH = 0.001F;
   private static final float MAX_RIM_SIZE_FRACTION = 0.3F;
   private static final float RIM_CORNER_NORMALIZATION_SCALE = 1.5F;
   private static final float MAX_REFRACTION_RIM_RATIO = 0.45F;
   private static final float REFRACTION_CORNER_LIMIT_SCALE = 0.9F;
   private static final float OPTICS_DEPTH_SCALE = 14.0F;
   private static final float OPTICS_EDGE_SCALE = 0.55F;
   private static final double LENS_DIAGONAL_SQUARED = 2.0;
   private static final double LENS_EXPONENT_BASE = 2.0;
   private static final double LENS_EXPONENT_NUMERATOR = -1.0;
   private static final float RED_CHANNEL_DIVISOR = 255.0F;
   private static final float GREEN_CHANNEL_DIVISOR = 255.0F;
   private static final float BLUE_CHANNEL_DIVISOR = 255.0F;
   private static final float ALPHA_CHANNEL_DIVISOR = 255.0F;
   private static final String SHADER_FAILURE_LOG = "Стекло худа не собралось";
   private static final int ALLOCATE_VAO_BINDING_PARAM = 34229;
   private static final int RENDER_VAO_BINDING_PARAM = 34229;
   private static final int SCENE_TEXTURE_UNIT = 33984;
   private static final String SCENE_UNIFORM = "uScene";
   private static final String HAS_SCENE_UNIFORM = "uHasScene";
   private static final String SCREEN_SIZE_UNIFORM = "uScreenSize";
   private static final String LIGHT_DIRECTION_UNIFORM = "uLightDir";
   private static final String PROBE_UNIFORM = "uProbe";
   private static final String CONDENSE_UNIFORM = "uCondense";
   private static final float INITIAL_MIN_X = Float.MAX_VALUE;
   private static final float INITIAL_MIN_Y = Float.MAX_VALUE;
   private static final float INITIAL_MAX_X = -Float.MAX_VALUE;
   private static final float INITIAL_MAX_Y = -Float.MAX_VALUE;
   private static final String BOXES_UNIFORM = "uBoxes";
   private static final String BOX_SHAPE_UNIFORM = "uBoxShape";
   private static final String BOX_LENS_UNIFORM = "uBoxLens";
   private static final String COUNT_UNIFORM = "uCount";
   private static final String MERGE_UNIFORM = "uMerge";
   private static final String PADDING_UNIFORM = "uPad";
   private static final String RECT_UNIFORM = "uRect";
   private static final String SHAPE_UNIFORM = "uShape";
   private static final String TINT_UNIFORM = "uTint";
   private static final String LOOK_UNIFORM = "uLook";
   private static final String LIGHT_UNIFORM = "uLight";
   private static final String EDGE_UNIFORM = "uEdge";
   private static final String SHADOW_UNIFORM = "uShadow";
   private static final String SHADOW_SHAPE_UNIFORM = "uShadowShape";
   private static final String OPTICS_UNIFORM = "uOptics";
   private static final float DEFAULT_LIGHT_DIRECTION_X = -0.5145F;
   private static final float DEFAULT_LIGHT_DIRECTION_Y = -0.8575F;

   public static void queueRectangle(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      float shapeExponent,
      float materialScale,
      float alpha,
      sg.LiquidGlassRenderer.Material material
   ) {
      if (!disabled && rectangleCount < 160 && !(width <= 0.0F) && !(height <= 0.0F)) {
         float effectiveAlpha = Math.max(0.0F, Math.min(1.0F, alpha)) * sg.UiRenderer.globalAlpha();
         if (!(effectiveAlpha <= MIN_VISIBLE_ALPHA)) {
            float scale = Math.max(MIN_MATERIAL_SCALE, materialScale);
            float blurRadius = Math.max(0.0F, material.blur() * scale);
            float blurRadiusPixels = blurRadius * sg.UiRenderer.pixelScale();
            float mipLevel = blurRadiusPixels > BLUR_MIP_THRESHOLD_PIXELS
               ? Math.max(0.0F, (float)(Math.log(Math.max(1.0F, BLUR_MIP_RADIUS_SCALE * blurRadiusPixels)) / Math.log(BLUR_MIP_LOG_BASE)) - (sceneDownsampleFactor > 1 ? 1.0F : 0.0F))
               : 0.0F;
            int offset = rectangleCount * 40;
            float[] data = rectangleData;
            data[offset] = x;
            data[offset + 1] = y + sg.UiRenderer.yOffset;
            data[offset + 2] = x + width;
            data[offset + 3] = y + height + sg.UiRenderer.yOffset;
            float radius = Math.max(
               0.0F, Math.min(cornerRadius, CORNER_RADIUS_SIZE_FRACTION * Math.min(width, height))
            );
            data[offset + 4] = radius;
            data[offset + 5] = Math.max(1.0F, shapeExponent);
            float rimWidth = Math.max(
               MIN_RIM_WIDTH,
               Math.min(
                  Math.min(material.rim() * scale, MAX_RIM_SIZE_FRACTION * Math.min(width, height)),
                  radius * Math.min(1.0F, RIM_CORNER_NORMALIZATION_SCALE * shapeLensNormalization(shapeExponent))
               )
            );
            data[offset + 6] = rimWidth;
            data[offset + 7] = effectiveAlpha;
            writeColorRgba(data, offset + 8, material.tint());
            data[offset + 12] = material.shade();
            data[offset + 13] = material.saturation();
            data[offset + 14] = material.ceiling();
            data[offset + 15] = mipLevel;
            data[offset + 16] = material.specular();
            float refractionRimRatio = material.rim() > 0.0F
               ? Math.max(0.0F, Math.min(MAX_REFRACTION_RIM_RATIO, material.refract() / material.rim()))
               : 0.0F;
            data[offset + 17] = Math.min(
               refractionRimRatio, REFRACTION_CORNER_LIMIT_SCALE * shapeLensNormalization(shapeExponent) * radius / rimWidth
            );
            data[offset + 18] = material.innerShadow();
            data[offset + 19] = blurRadius;
            writeColorRgba(data, offset + 20, material.edge());
            writeColorRgba(data, offset + 24, material.shadow());
            data[offset + 28] = Math.max(0.0F, material.shadowBlur() * scale);
            data[offset + 29] = material.shadowDrop() * scale;
            data[offset + 30] = material.sheen();
            data[offset + 31] = material.reach() * scale + 1.0F;
            data[offset + 32] = material.chroma();
            data[offset + 33] = material.lens();
            data[offset + 34] = Math.max(0.0F, material.merge() * scale);
            data[offset + 35] = material.glare();
            data[offset + 36] = OPTICS_DEPTH_SCALE * scale;
            data[offset + 37] = OPTICS_EDGE_SCALE * scale;
            rectangleCount++;
         }
      }
   }

   public static long sceneAgeNanos() {
      return capturedAtNanos == 0L ? UNCAPTURED_SCENE_AGE : System.nanoTime() - capturedAtNanos;
   }

   private static void allocateSceneSnapshot(int width, int height) {
      deleteSceneSnapshot();
      sceneWidth = width;
      sceneHeight = height;
      sceneTexture = TextureUtil.generateTextureId();
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(sceneTexture);
      GlStateManager._texParameter(3553, 10241, 9987);
      GlStateManager._texParameter(3553, 10240, 9729);
      GlStateManager._texParameter(3553, 10242, SCENE_WRAP_S_MODE);
      GlStateManager._texParameter(3553, 10243, SCENE_WRAP_T_MODE);
      GlStateManager._texParameter(3553, SCENE_TEXTURE_MAX_LEVEL_PARAM, 7);
      GL11.glTexImage2D(3553, 0, SCENE_TEXTURE_INTERNAL_FORMAT, sceneWidth, sceneHeight, 0, 6408, 5121, (ByteBuffer)null);
      GL30.glGenerateMipmap(3553);
      GlStateManager._bindTexture(0);
      int previousDrawFbo = GL11.glGetInteger(ALLOCATE_DRAW_FRAMEBUFFER_BINDING);
      sceneFbo = GL30.glGenFramebuffers();
      GlStateManager._glBindFramebuffer(ALLOCATE_DRAW_FRAMEBUFFER_TARGET, sceneFbo);
      GL30.glFramebufferTexture2D(SCENE_ATTACHMENT_FRAMEBUFFER_TARGET, SCENE_COLOR_ATTACHMENT, 3553, sceneTexture, 0);
      int framebufferStatus = GL30.glCheckFramebufferStatus(STATUS_DRAW_FRAMEBUFFER_TARGET);
      GlStateManager._glBindFramebuffer(ALLOCATE_RESTORE_FRAMEBUFFER_TARGET, previousDrawFbo);
      if (framebufferStatus != FRAMEBUFFER_COMPLETE_STATUS) {
         deleteSceneSnapshot();
         disabled = true;
         failureMessage = "кадровый буфер снимка неполон: " + framebufferStatus;
      }
   }

   public static boolean captureScene(int sourceFbo, int sourceWidth, int sourceHeight) {
      if (disabled || sourceWidth <= 0 || sourceHeight <= 0) {
         return false;
      }

      if ((sg.UiRenderer.renderSkipFlags & 1) != 0 && sceneTexture != 0) {
         return true;
      }

      int captureWidth = Math.max(1, sourceWidth / sceneDownsampleFactor);
      int captureHeight = Math.max(1, sourceHeight / sceneDownsampleFactor);
      if (sceneTexture == 0 || captureWidth != sceneWidth || captureHeight != sceneHeight) {
         allocateSceneSnapshot(captureWidth, captureHeight);
      }

      if (sceneFbo == 0) {
         return false;
      }

      sg.GpuPassProfiler.mark(SCENE_CAPTURE_PROFILE);
      int previousReadFbo = GL11.glGetInteger(CAPTURE_READ_FRAMEBUFFER_BINDING);
      int previousDrawFbo = GL11.glGetInteger(CAPTURE_DRAW_FRAMEBUFFER_BINDING);
      GlStateManager._glBindFramebuffer(CAPTURE_READ_FRAMEBUFFER_TARGET, sourceFbo);
      GlStateManager._glBindFramebuffer(CAPTURE_DRAW_FRAMEBUFFER_TARGET, sceneFbo);
      GL30.glBlitFramebuffer(0, 0, sourceWidth, sourceHeight, 0, 0, captureWidth, captureHeight, 16384, 9729);
      GlStateManager._glBindFramebuffer(RESTORE_READ_FRAMEBUFFER_TARGET, previousReadFbo);
      GlStateManager._glBindFramebuffer(RESTORE_DRAW_FRAMEBUFFER_TARGET, previousDrawFbo);
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(sceneTexture);
      sg.GpuPassProfiler.mark(SCENE_MIPMAP_PROFILE);
      if ((sg.UiRenderer.renderSkipFlags & 2) == 0) {
         GL30.glGenerateMipmap(3553);
      }

      GlStateManager._bindTexture(0);
      sg.GpuPassProfiler.mark(IDLE_PROFILE);
      capturedAtNanos = System.nanoTime();
      captureGeneration++;
      return true;
   }

   public static boolean hasQueuedRectangles() {
      return rectangleCount > 0;
   }

   public static void setFullResolutionCapture(boolean fullResolution) {
      sceneDownsampleFactor = fullResolution ? 1 : 2;
   }

   private LiquidGlassRenderer() {
   }

   private static void drawMergedBatch(int start, int count) {
      float[] data = rectangleData;
      int firstOffset = mergedIndices[start] * 40;
      float minX = INITIAL_MIN_X;
      float minY = INITIAL_MIN_Y;
      float maxX = INITIAL_MAX_X;
      float maxY = INITIAL_MAX_Y;

      for (int boxIndex = 0; boxIndex < count; boxIndex++) {
         int offset = mergedIndices[start + boxIndex] * 40;
         boxLens[boxIndex * 4] = data[offset + 17];
         boxLens[boxIndex * 4 + 1] = 0.0F;
         boxLens[boxIndex * 4 + 2] = 0.0F;
         boxLens[boxIndex * 4 + 3] = 0.0F;
         boxRects[boxIndex * 4] = data[offset];
         boxRects[boxIndex * 4 + 1] = data[offset + 1];
         boxRects[boxIndex * 4 + 2] = data[offset + 2];
         boxRects[boxIndex * 4 + 3] = data[offset + 3];
         boxShapes[boxIndex * 4] = data[offset + 4];
         boxShapes[boxIndex * 4 + 1] = data[offset + 5];
         boxShapes[boxIndex * 4 + 2] = data[offset + 7];
         boxShapes[boxIndex * 4 + 3] = data[offset + 6];
         minX = Math.min(minX, data[offset]);
         minY = Math.min(minY, data[offset + 1]);
         maxX = Math.max(maxX, data[offset + 2]);
         maxY = Math.max(maxY, data[offset + 3]);
      }

      shader.setUniform4Array(BOXES_UNIFORM, boxRects, 0, count);
      shader.setUniform4Array(BOX_SHAPE_UNIFORM, boxShapes, 0, count);
      shader.setUniform4Array(BOX_LENS_UNIFORM, boxLens, 0, count);
      shader.setUniformInt(COUNT_UNIFORM, count);
      shader.setUniform(MERGE_UNIFORM, count > 1 ? data[firstOffset + 34] : 0.0F);
      shader.setUniform(PADDING_UNIFORM, data[firstOffset + 31] + data[firstOffset + 34]);
      shader.setUniform(RECT_UNIFORM, minX, minY, maxX, maxY);
      shader.setUniform(SHAPE_UNIFORM, 0.0F, 0.0F, 0.0F, 1.0F);
      shader.setUniform(
         TINT_UNIFORM,
         data[firstOffset + 8],
         data[firstOffset + 9],
         data[firstOffset + 10],
         data[firstOffset + 11]
      );
      shader.setUniform(
         LOOK_UNIFORM,
         data[firstOffset + 12],
         data[firstOffset + 13],
         data[firstOffset + 14],
         data[firstOffset + 15]
      );
      shader.setUniform(
         LIGHT_UNIFORM,
         data[firstOffset + 16],
         0.0F,
         data[firstOffset + 18],
         data[firstOffset + 19]
      );
      shader.setUniform(
         EDGE_UNIFORM,
         data[firstOffset + 20],
         data[firstOffset + 21],
         data[firstOffset + 22],
         data[firstOffset + 23]
      );
      shader.setUniform(
         SHADOW_UNIFORM,
         data[firstOffset + 24],
         data[firstOffset + 25],
         data[firstOffset + 26],
         data[firstOffset + 27]
      );
      shader.setUniform(
         SHADOW_SHAPE_UNIFORM,
         data[firstOffset + 28],
         data[firstOffset + 29],
         data[firstOffset + 30],
         data[firstOffset + 35]
      );
      shader.setUniform(
         OPTICS_UNIFORM,
         data[firstOffset + 32],
         data[firstOffset + 33],
         data[firstOffset + 36],
         data[firstOffset + 37]
      );
      GL11.glDrawArrays(5, 0, 4);
   }

   public static void setProbeMode(int mode) {
      probeMode = mode;
   }

   private static int findMergeRoot(int index) {
      while (mergeParents[index] != index) {
         mergeParents[index] = mergeParents[mergeParents[index]];
         index = mergeParents[index];
      }

      return index;
   }

   public static String failureMessage() {
      return failureMessage;
   }

   public static boolean hasSceneSnapshot() {
      return sceneTexture != 0 && capturedAtNanos != 0L;
   }

   static float shapeLensNormalization(float shapeExponent) {
      float exponent = Math.max(2.0F, shapeExponent);
      return (float)(Math.sqrt(LENS_DIAGONAL_SQUARED) * Math.pow(LENS_EXPONENT_BASE, LENS_EXPONENT_NUMERATOR / exponent) / (exponent - 1.0));
   }

   private static void mergeRectangles(int count) {
      float[] data = rectangleData;
      int initializeIndex = 0;

      while (initializeIndex < count) {
         mergeParents[initializeIndex] = initializeIndex++;
      }

      for (int rectangleIndex = 0; rectangleIndex < count; rectangleIndex++) {
         float mergeRadius = data[rectangleIndex * 40 + 34];
         if (!(mergeRadius <= 0.0F)) {
            for (int otherIndex = rectangleIndex + 1;
               otherIndex < count;
               otherIndex++
            ) {
               float otherMergeRadius = data[otherIndex * 40 + 34];
               if (!(otherMergeRadius <= 0.0F)) {
                  float reach = Math.max(mergeRadius, otherMergeRadius);
                  int offset = rectangleIndex * 40;
                  int otherOffset = otherIndex * 40;
                  boolean overlaps = data[offset] - reach
                        < data[otherOffset + 2]
                     && data[offset + 2] + reach
                        > data[otherOffset]
                     && data[offset + 1] - reach
                        < data[otherOffset + 3]
                     && data[offset + 3] + reach
                        > data[otherOffset + 1];
                  if (overlaps) {
                     int root = findMergeRoot(rectangleIndex);
                     int otherRoot = findMergeRoot(otherIndex);
                     if (root != otherRoot) {
                        mergeParents[Math.max(root, otherRoot)] = Math.min(
                           root, otherRoot
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public static void clearQueue() {
      rectangleCount = 0;
   }

   public static void setCondense(boolean enabled) {
      condense = enabled;
   }

   static int queuedRectangleCount() {
      return rectangleCount;
   }

   static void flushCount(float screenWidth, float screenHeight, int requestedCount) {
      int count = Math.max(0, Math.min(requestedCount, rectangleCount));
      if (count != 0) {
         if (disabled) {
            removeQueuedPrefix(count);
         } else {
            if (shader == null) {
               try {
                  shader = sg.UiShaderProgram.create(new sg.LiquidGlassFragmentSource());
               } catch (RuntimeException failure) {
                  disabled = true;
                  failureMessage = failure.getMessage();
                  removeQueuedPrefix(count);
                  LOGGER.warn(SHADER_FAILURE_LOG, failure);
                  return;
               }
            }

            if (vao == 0) {
               int previousVaoForAllocation = GL11.glGetInteger(ALLOCATE_VAO_BINDING_PARAM);
               vao = GL30.glGenVertexArrays();
               GL30.glBindVertexArray(vao);
               GL30.glBindVertexArray(previousVaoForAllocation);
            }

            mergeRectangles(count);
            int previousVao = GL11.glGetInteger(RENDER_VAO_BINDING_PARAM);
            GlStateManager._activeTexture(SCENE_TEXTURE_UNIT);
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(sceneTexture);
            shader.bind();
            shader.setUniformInt(SCENE_UNIFORM, 0);
            shader.setUniform(HAS_SCENE_UNIFORM, sceneTexture != 0 && capturedAtNanos != 0L ? 1.0F : 0.0F);
            sg.UiShaderClip.upload(shader);
            shader.setUniform(SCREEN_SIZE_UNIFORM, screenWidth, screenHeight);
            shader.setUniform(LIGHT_DIRECTION_UNIFORM, lightDirX, lightDirY);
            shader.setUniformInt(PROBE_UNIFORM, probeMode);
            shader.setUniform(CONDENSE_UNIFORM, condense ? 1.0F : 0.0F);
            GL30.glBindVertexArray(vao);
            if (probeMode != 0) {
               GlStateManager._disableBlend();
            }

            for (int rootIndex = 0; rootIndex < count; rootIndex++) {
               if (findMergeRoot(rootIndex) == rootIndex) {
                  int mergedCount = 0;

                  for (int rectangleIndex = rootIndex;
                     rectangleIndex < count;
                     rectangleIndex++
                  ) {
                     if (findMergeRoot(rectangleIndex) == rootIndex) {
                        mergedIndices[mergedCount++] = rectangleIndex;
                     }
                  }

                  for (int batchStart = 0; batchStart < mergedCount; batchStart += 12) {
                     drawMergedBatch(batchStart, Math.min(12, mergedCount - batchStart));
                  }
               }
            }

            if (probeMode != 0) {
               GlStateManager._enableBlend();
            }

            GL30.glBindVertexArray(previousVao);
            shader.unbind();
            GlStateManager._bindTexture(0);
            removeQueuedPrefix(count);
         }
      }
   }

   static int sceneTextureId() {
      return sceneTexture;
   }

   public static void deleteSceneSnapshot() {
      if (sceneFbo != 0) {
         GL30.glDeleteFramebuffers(sceneFbo);
         sceneFbo = 0;
      }

      if (sceneTexture != 0) {
         TextureUtil.releaseTextureId(sceneTexture);
         sceneTexture = 0;
      }

      sceneWidth = 0;
      sceneHeight = 0;
      capturedAtNanos = 0L;
   }

   public static int sceneCaptureGeneration() {
      return captureGeneration;
   }

   static void removeQueuedPrefix(int requestedCount) {
      int count = Math.max(0, Math.min(requestedCount, rectangleCount));
      if (count != 0) {
         int remainingCount = rectangleCount - count;
         if (remainingCount > 0) {
            System.arraycopy(rectangleData, count * 40, rectangleData, 0, remainingCount * 40);
         }

         rectangleCount = remainingCount;
      }
   }

   public static void setLightDirection(float x, float y) {
      float length = (float)Math.sqrt(x * x + y * y);
      if (length > LIGHT_DIRECTION_EPSILON) {
         lightDirX = x / length;
         lightDirY = y / length;
      }
   }

   public static void flush(float screenWidth, float screenHeight) {
      flushCount(screenWidth, screenHeight, rectangleCount);
   }

   private static void writeColorRgba(float[] data, int offset, int argb) {
      data[offset] = (argb >>> 16 & 0xFF) / RED_CHANNEL_DIVISOR;
      data[offset + 1] = (argb >>> 8 & 0xFF) / GREEN_CHANNEL_DIVISOR;
      data[offset + 2] = (argb & 0xFF) / BLUE_CHANNEL_DIVISOR;
      data[offset + 3] = (argb >>> 24 & 0xFF) / ALPHA_CHANNEL_DIVISOR;
   }

   public record Material(
      int tint,
      float shade,
      float saturation,
      float ceiling,
      float blur,
      float specular,
      float innerShadow,
      float rim,
      float refract,
      int edge,
      float sheen,
      int shadow,
      float shadowBlur,
      float shadowDrop,
      float chroma,
      float lens,
      float merge,
      float glare
   ) {
      public boolean readsScene() {
         return this.tint >>> 24 < 255;
      }

      public float reach() {
         return this.shadow >>> 24 == 0 ? 0.0F : this.shadowBlur * 1.6F + Math.abs(this.shadowDrop) + 1.0F;
      }

      public sg.LiquidGlassRenderer.Material tinted(int tint) {
         return new sg.LiquidGlassRenderer.Material(
            tint,
            this.shade,
            this.saturation,
            this.ceiling,
            this.blur,
            this.specular,
            this.innerShadow,
            this.rim,
            this.refract,
            this.edge,
            this.sheen,
            this.shadow,
            this.shadowBlur,
            this.shadowDrop,
            this.chroma,
            this.lens,
            this.merge,
            this.glare
         );
      }
   }
}
