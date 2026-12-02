package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

public final class UiGlowRenderer {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int чЛ = 52;
   private static final float чь = 0.55F;
   private static final float ч必 = 1.1F;
   private static final float ч0 = 1.6F;
   static final int ч_ = 24;
   private static sg.InstancedGlyphBuffer glyphBuffer;
   private static sg.InstancedGlyphBuffer rotatedGlyphBuffer;
   private static sg.InstancedQuadBuffer shapeBuffer;
   private static float strength;
   private static int tintColor;
   private static float[] sourceRegions = new float[256];
   private static int sourceRegionCount;
   private static final float[] normalizedRegions = new float[96];
   private static final int[] pixelRegions = new int[96];
   private static sg.UiShaderProgram blurShader;
   private static sg.UiShaderProgram copyShader;
   private static sg.UiShaderProgram clearShader;
   private static sg.UiShaderProgram compositeShader;
   private static int targetFramebuffer;
   private static int targetWidth;
   private static int targetHeight;
   private static final int ЬБ = 8;
   private static int vertexArray;
   private static final int[] textures = new int[4];
   private static final int[] framebuffers = new int[4];
   private static int bufferWidth;
   private static int bufferHeight;
   private static boolean disabled;
   static final int Ьн = 2;
   private static final sg.UiGlowRenderer.FrameCache[] frameCaches = new sg.UiGlowRenderer.FrameCache[]{new sg.UiGlowRenderer.FrameCache(), new sg.UiGlowRenderer.FrameCache()};
   private static final int[] smallTextures = new int[2];
   private static final int[] smallFramebuffers = new int[2];
   private static final int[] wideTextures = new int[2];
   private static final int[] wideFramebuffers = new int[2];
   static long cacheMissCount;
   static long cacheHitCount;
   private static final float MAX_STRENGTH = 1.5F;
   private static final float MIN_ACTIVE_STRENGTH = 0.004F;
   private static final int TINT_RGB_MASK = 16777215;
   private static final int SOURCE_RGB_MASK = 16777215;
   private static final int SHAPE_RGB_MASK = 16777215;
   private static final long INITIAL_MERGE_COST = Long.MAX_VALUE;
   private static final int FRAMEBUFFER_BINDING = 36006;
   private static final int VERTEX_ARRAY_BINDING = 34229;
   private static final String CLEAR_PASS_LABEL = "свечение: очистка";
   private static final String SOURCE_PASS_LABEL = "свечение: источники";
   private static final String SMALL_BLUR_PASS_LABEL = "свечение: узкий ореол";
   private static final String WIDE_BLUR_PASS_LABEL = "свечение: широкое";
   private static final float WIDE_BLUR_FIRST_HORIZONTAL_STEP = 1.6F;
   private static final float WIDE_BLUR_FIRST_VERTICAL_STEP = 1.6F;
   private static final float WIDE_BLUR_SECOND_HORIZONTAL_STEP = 1.6F;
   private static final float WIDE_BLUR_SECOND_VERTICAL_STEP = 1.6F;
   private static final String COMPOSITE_PASS_LABEL = "свечение: сложение";
   private static final int COMPOSITE_FRAMEBUFFER_TARGET = 36160;
   private static final String COMPOSITE_REGIONS_UNIFORM = "uRegions";
   private static final String COMPOSITE_GROW_UNIFORM = "uGrow";
   private static final String SMALL_TEXTURE_UNIFORM = "uSmall";
   private static final String WIDE_TEXTURE_UNIFORM = "uWide";
   private static final String SMALL_GAIN_UNIFORM = "uSmallGain";
   private static final float SMALL_GAIN = 0.55F;
   private static final String WIDE_GAIN_UNIFORM = "uWideGain";
   private static final float WIDE_GAIN = 1.1F;
   private static final int COMPOSITE_WIDE_TEXTURE_UNIT = 33985;
   private static final int COMPOSITE_SMALL_TEXTURE_UNIT = 33984;
   private static final String IDLE_PASS_LABEL = "простой";
   private static final int SUCCESS_CLEANUP_TEXTURE_UNIT_ONE = 33985;
   private static final int SUCCESS_CLEANUP_TEXTURE_UNIT_ZERO = 33984;
   private static final int SUCCESS_CLEANUP_FRAMEBUFFER_TARGET = 36160;
   private static final String RENDER_FAILURE_MESSAGE = "Свечение интерфейса отключено";
   private static final int ERROR_CLEANUP_TEXTURE_UNIT_ONE = 33985;
   private static final int ERROR_CLEANUP_TEXTURE_UNIT_ZERO = 33984;
   private static final int ERROR_CLEANUP_FRAMEBUFFER_TARGET = 36160;
   private static final int FINALLY_CLEANUP_TEXTURE_UNIT_ONE = 33985;
   private static final int FINALLY_CLEANUP_TEXTURE_UNIT_ZERO = 33984;
   private static final int FINALLY_CLEANUP_FRAMEBUFFER_TARGET = 36160;
   private static final int CLEAR_FRAMEBUFFER_TARGET = 36160;
   private static final String CLEAR_REGIONS_UNIFORM = "uRegions";
   private static final String CLEAR_GROW_UNIFORM = "uGrow";
   private static final float CLEAR_PADDING_X = 8.0F;
   private static final float CLEAR_PADDING_Y = 8.0F;
   private static final int BLIT_FRAMEBUFFER_TARGET = 36160;
   private static final String BLIT_REGIONS_UNIFORM = "uRegions";
   private static final String BLIT_GROW_UNIFORM = "uGrow";
   private static final String SOURCE_TEXTURE_UNIFORM = "uSource";
   private static final String BLUR_STEP_UNIFORM = "uStep";
   private static final int SOURCE_TEXTURE_UNIT = 33984;
   private static final int INITIALIZATION_VERTEX_ARRAY_BINDING = 34229;
   private static final String INITIALIZATION_FAILURE_MESSAGE = "Свечение интерфейса отключено";
   private static final String PASS_BUFFER_FAILURE_MESSAGE = "Свечение интерфейса отключено";
   private static final int TEXTURE_WRAP_S = 33071;
   private static final int TEXTURE_WRAP_T = 33071;
   private static final int TEXTURE_INTERNAL_FORMAT = 34842;
   private static final int ALLOCATION_FRAMEBUFFER_TARGET = 36160;
   private static final int ATTACHMENT_FRAMEBUFFER_TARGET = 36160;
   private static final int COLOR_ATTACHMENT = 36064;
   private static final int STATUS_FRAMEBUFFER_TARGET = 36160;
   private static final int FRAMEBUFFER_COMPLETE_STATUS = 36053;
   private static final long MEMORY_COMPARE_STRIDE = 8L;

   private static long unionArea(
      int regionIndex, int minX, int minY, int maxX, int maxY
   ) {
      long width = Math.max(pixelRegions[regionIndex * 4 + 2], maxX)
         - Math.min(pixelRegions[regionIndex * 4], minX);
      long height = Math.max(pixelRegions[regionIndex * 4 + 3], maxY)
         - Math.min(pixelRegions[regionIndex * 4 + 1], minY);
      return width * height;
   }

   private static void appendSourceRegion(float x, float y, float width, float height) {
      float minX = x;
      float minY = y + sg.UiRenderer.yOffset;
      float maxX = x + width;
      float maxY = y + height + sg.UiRenderer.yOffset;
      if (sourceRegionCount > 0) {
         int previousOffset = (sourceRegionCount - 1) * 4;
         if (minX <= sourceRegions[previousOffset + 2] + height
            && maxX >= sourceRegions[previousOffset] - height
            && minY <= sourceRegions[previousOffset + 3]
            && maxY >= sourceRegions[previousOffset + 1]) {
            sourceRegions[previousOffset] = Math.min(sourceRegions[previousOffset], minX);
            sourceRegions[previousOffset + 1] = Math.min(sourceRegions[previousOffset + 1], minY);
            sourceRegions[previousOffset + 2] = Math.max(sourceRegions[previousOffset + 2], maxX);
            sourceRegions[previousOffset + 3] = Math.max(sourceRegions[previousOffset + 3], maxY);
            return;
         }
      }

      if ((sourceRegionCount + 1) * 4 > sourceRegions.length) {
         sourceRegions = Arrays.copyOf(sourceRegions, sourceRegions.length * 2);
      }

      int offset = sourceRegionCount * 4;
      sourceRegions[offset] = minX;
      sourceRegions[offset + 1] = minY;
      sourceRegions[offset + 2] = maxX;
      sourceRegions[offset + 3] = maxY;
      sourceRegionCount++;
   }

   private static boolean ensureBuffers(int width, int height) {
      if (disabled) {
         return false;
      }

      try {
         if (blurShader == null) {
            blurShader = sg.UiShaderProgram.create(new sg.GlowPassShaders.Blur());
            copyShader = sg.UiShaderProgram.create(new sg.GlowPassShaders.Copy());
            clearShader = sg.UiShaderProgram.create(new sg.GlowPassShaders.Clear());
            compositeShader = sg.UiShaderProgram.create(new sg.GlowPassShaders.Composite());
            int previousVertexArray = GL11.glGetInteger(INITIALIZATION_VERTEX_ARRAY_BINDING);
            vertexArray = GL30.glGenVertexArrays();
            GL30.glBindVertexArray(vertexArray);
            GL30.glBindVertexArray(previousVertexArray);
         }

         if (textures[0] == 0 || bufferWidth != width || bufferHeight != height) {
            destroyBuffers();
            bufferWidth = width;
            bufferHeight = height;

            for (int bufferIndex = 0; bufferIndex < 4; bufferIndex++) {
               int downsample = bufferIndex < 2 ? 2 : 4;
               int[] textureAndFramebuffer = createFramebuffer(
                  divideCeiling(width, downsample), divideCeiling(height, downsample)
               );
               textures[bufferIndex] = textureAndFramebuffer[0];
               framebuffers[bufferIndex] = textureAndFramebuffer[1];
            }

            smallTextures[0] = textures[0];
            smallFramebuffers[0] = framebuffers[0];
            wideTextures[0] = textures[2];
            wideFramebuffers[0] = framebuffers[2];
         }

         return true;
      } catch (RuntimeException failure) {
         disabled = true;
         LOGGER.warn(INITIALIZATION_FAILURE_MESSAGE, failure);
         return false;
      }
   }

   static void appendGlyph(
      sg.MsdfFontAtlas atlas,
      float x,
      float y,
      float width,
      float height,
      float u0,
      float v0,
      float u1,
      float v1,
      int color,
      float glyphWeight
   ) {
      if (color >>> 24 != 0) {
         ensureGeometryBuffers();
         glyphBuffer.setBlur(0.0F);
         applyGlyphClip(glyphBuffer);
         glyphBuffer.appendGlyph(
            atlas,
            x,
            y,
            width,
            height,
            u0,
            v0,
            u1,
            v1,
            0.0F,
            0.0F,
            0.0F,
            glowColor(color),
            glyphWeight
         );
         appendSourceRegion(x, y, width, height);
      }
   }

   static boolean isActive() {
      return strength > MIN_ACTIVE_STRENGTH && canCollect();
   }

   static boolean hasPendingGeometry() {
      return glyphBuffer != null && (glyphBuffer.instanceCount() > 0 || rotatedGlyphBuffer.instanceCount() > 0 || shapeBuffer.instanceCount() > 0);
   }

   private static void clearRegions(int framebuffer, int width, int height, int regionCount) {
      GlStateManager._glBindFramebuffer(CLEAR_FRAMEBUFFER_TARGET, framebuffer);
      GlStateManager._viewport(0, 0, width, height);
      clearShader.bind();
      clearShader.setUniform4Array(CLEAR_REGIONS_UNIFORM, normalizedRegions, 0, regionCount);
      clearShader.setUniform(CLEAR_GROW_UNIFORM, CLEAR_PADDING_X / width, CLEAR_PADDING_Y / height);
      GL31.glDrawArraysInstanced(5, 0, 4, regionCount);
      clearShader.unbind();
   }

   static void setTintColor(int color) {
      tintColor = color;
   }

   private static void ensureGeometryBuffers() {
      if (glyphBuffer == null) {
         glyphBuffer = new sg.InstancedGlyphBuffer();
         rotatedGlyphBuffer = new sg.InstancedGlyphBuffer();
         shapeBuffer = new sg.InstancedQuadBuffer();
      }
   }

   private static void applyGlyphClip(sg.InstancedGlyphBuffer buffer) {
      if (sg.UiShaderClip.isEnabled()) {
         buffer.setClip(sg.UiShaderClip.left(), sg.UiShaderClip.top(), sg.UiShaderClip.right(), sg.UiShaderClip.bottom());
      } else {
         buffer.setClip(0.0F, 0.0F, 0.0F, 0.0F);
      }
   }

   static int targetHeight() {
      return targetHeight;
   }

   static int targetWidth() {
      return targetWidth;
   }

   static void appendShape(
      float minX,
      float minY,
      float maxX,
      float maxY,
      float radius,
      boolean ellipse,
      int color,
      float alpha
   ) {
      int effectiveAlpha = Math.min(255, Math.round((color >>> 24) * Math.max(0.0F, alpha)));
      if (effectiveAlpha != 0 && !(maxX <= minX) && !(maxY <= minY)) {
         ensureGeometryBuffers();
         int effectiveColor = effectiveAlpha << 24 | color & SHAPE_RGB_MASK;
         shapeBuffer.setBlurRadius(0.0F);
         shapeBuffer.append(
            minX,
            minY,
            maxX,
            maxY,
            radius,
            radius,
            radius,
            radius,
            0.0F,
            1.0F,
            ellipse ? sg.UiShapeType.ELLIPSE : sg.UiShapeType.RECTANGLE,
            effectiveColor,
            effectiveColor,
            effectiveColor,
            effectiveColor
         );
         appendSourceRegion(
            minX, minY, maxX - minX, maxY - minY
         );
      }
   }

   static float strength() {
      return strength;
   }

   static int targetFramebuffer() {
      return targetWidth > 0 && targetHeight > 0 ? targetFramebuffer : -1;
   }

   private static void mergeRegion(
      int regionIndex, int minX, int minY, int maxX, int maxY
   ) {
      pixelRegions[regionIndex * 4] = Math.min(pixelRegions[regionIndex * 4], minX);
      pixelRegions[regionIndex * 4 + 1] = Math.min(pixelRegions[regionIndex * 4 + 1], minY);
      pixelRegions[regionIndex * 4 + 2] = Math.max(pixelRegions[regionIndex * 4 + 2], maxX);
      pixelRegions[regionIndex * 4 + 3] = Math.max(pixelRegions[regionIndex * 4 + 3], maxY);
   }

   private static int[] createFramebuffer(int width, int height) {
      int texture = TextureUtil.generateTextureId();
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(texture);
      GlStateManager._texParameter(3553, 10241, 9729);
      GlStateManager._texParameter(3553, 10240, 9729);
      GlStateManager._texParameter(3553, 10242, TEXTURE_WRAP_S);
      GlStateManager._texParameter(3553, 10243, TEXTURE_WRAP_T);
      GL11.glTexImage2D(3553, 0, TEXTURE_INTERNAL_FORMAT, width, height, 0, 6408, 5126, (ByteBuffer)null);
      GlStateManager._bindTexture(0);
      int framebuffer = GlStateManager.glGenFramebuffers();
      GlStateManager._glBindFramebuffer(ALLOCATION_FRAMEBUFFER_TARGET, framebuffer);
      GlStateManager._glFramebufferTexture2D(ATTACHMENT_FRAMEBUFFER_TARGET, COLOR_ATTACHMENT, 3553, texture, 0);
      int status = GL30.glCheckFramebufferStatus(STATUS_FRAMEBUFFER_TARGET);
      if (status != FRAMEBUFFER_COMPLETE_STATUS) {
         throw new IllegalStateException("буфер свечения не собран: " + status);
      } else {
         return new int[]{texture, framebuffer};
      }
   }

   private static boolean ensurePassBuffers(int passIndex) {
      if (passIndex != 0 && smallTextures[passIndex] == 0) {
         try {
            int[] smallBuffer = createFramebuffer(divideCeiling(bufferWidth, 2), divideCeiling(bufferHeight, 2));
            smallTextures[passIndex] = smallBuffer[0];
            smallFramebuffers[passIndex] = smallBuffer[1];
            int[] wideBuffer = createFramebuffer(divideCeiling(bufferWidth, 4), divideCeiling(bufferHeight, 4));
            wideTextures[passIndex] = wideBuffer[0];
            wideFramebuffers[passIndex] = wideBuffer[1];
            frameCaches[passIndex].valid = false;
            return true;
         } catch (RuntimeException failure) {
            disabled = true;
            LOGGER.warn(PASS_BUFFER_FAILURE_MESSAGE, failure);
            return false;
         }
      } else {
         return true;
      }
   }

   private static void blitRegions(
      sg.UiShaderProgram shader,
      int sourceTexture,
      int targetFramebuffer,
      int width,
      int height,
      float stepX,
      float stepY,
      int regionCount
   ) {
      GlStateManager._glBindFramebuffer(BLIT_FRAMEBUFFER_TARGET, targetFramebuffer);
      GlStateManager._viewport(0, 0, width, height);
      shader.bind();
      shader.setUniform4Array(BLIT_REGIONS_UNIFORM, normalizedRegions, 0, regionCount);
      shader.setUniform(BLIT_GROW_UNIFORM, 0.0F, 0.0F);
      shader.setUniformInt(SOURCE_TEXTURE_UNIFORM, 0);
      shader.setUniform(BLUR_STEP_UNIFORM, stepX, stepY);
      GlStateManager._activeTexture(SOURCE_TEXTURE_UNIT);
      GlStateManager._bindTexture(sourceTexture);
      GL31.glDrawArraysInstanced(5, 0, 4, regionCount);
      shader.unbind();
   }

   static void setTarget(int framebuffer, int width, int height) {
      targetFramebuffer = framebuffer;
      targetWidth = width;
      targetHeight = height;
   }

   private static boolean memoryEquals(long leftAddress, long rightAddress, long size) {
      for (long offset = 0L; offset < size; offset += MEMORY_COMPARE_STRIDE) {
         if (MemoryUtil.memGetLong(leftAddress + offset)
            != MemoryUtil.memGetLong(rightAddress + offset)) {
            return false;
         }
      }

      return true;
   }

   static boolean isAvailable() {
      return !disabled;
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static void render(
      sg.UiShaderProgram glyphShader,
      sg.UiShaderProgram shapeShader,
      sg.UiShaderProgram extendedShapeShader,
      float guiWidth,
      float guiHeight,
      int passIndex
   ) {
      int clampedPassIndex = Math.max(0, Math.min(1, passIndex));
      if (!disabled && hasPendingGeometry() && !(guiWidth <= 0.0F) && !(guiHeight <= 0.0F)) {
         int[] viewport = new int[4];
         int originalFramebuffer;
         if (targetWidth > 0 && targetHeight > 0) {
            viewport[2] = targetWidth;
            viewport[3] = targetHeight;
            originalFramebuffer = targetFramebuffer;
         } else {
            try (MemoryStack stack = MemoryStack.stackPush()) {
               IntBuffer viewportBuffer = stack.mallocInt(4);
               GL11.glGetIntegerv(2978, viewportBuffer);
               viewportBuffer.get(viewport);
            }

            originalFramebuffer = GL11.glGetInteger(FRAMEBUFFER_BINDING);
         }

         int width = viewport[2];
         int height = viewport[3];
         if (width >= 8
            && height >= 8
            && ensureBuffers(width, height)
            && ensurePassBuffers(clampedPassIndex)) {
            int regionCount = prepareRegions(
               width / guiWidth,
               height / guiHeight,
               width,
               height
            );
            if (regionCount == 0) {
               clear();
            } else {
               for (int regionValueIndex = 0; regionValueIndex < regionCount * 4; regionValueIndex += 2) {
                  normalizedRegions[regionValueIndex] = (float)pixelRegions[regionValueIndex] / width;
                  normalizedRegions[regionValueIndex + 1] = (float)pixelRegions[regionValueIndex + 1] / height;
               }

               float[] clipSnapshot = sg.UiShaderClip.snapshot();
               sg.UiShaderClip.set(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
               int previousVertexArray = GL11.glGetInteger(VERTEX_ARRAY_BINDING);
               GlStateManager._disableCull();
               GlStateManager._disableDepthTest();
               GlStateManager._disableScissorTest();
               int smallWidth = divideCeiling(width, 2);
               int smallHeight = divideCeiling(height, 2);
               int wideWidth = divideCeiling(width, 4);
               int wideHeight = divideCeiling(height, 4);
               sg.UiGlowRenderer.FrameCache frameCache = frameCaches[clampedPassIndex];
               boolean cacheHit = frameCache.matches(
                  width, height, guiWidth, guiHeight
               );
               int smallTexture = smallTextures[clampedPassIndex];
               int smallFramebuffer = smallFramebuffers[clampedPassIndex];
               int wideTexture = wideTextures[clampedPassIndex];
               int wideFramebuffer = wideFramebuffers[clampedPassIndex];
               sg.UiShaderProgram.beginBatch();
               boolean restoreStateInFinally = false /* VF: Semaphore variable */;

               label155: {
                  try {
                     restoreStateInFinally = true;
                     GL30.glBindVertexArray(vertexArray);
                     if (cacheHit) {
                        cacheHitCount++;
                     } else {
                        cacheMissCount++;
                        frameCache.capture(
                           width, height, guiWidth, guiHeight
                        );
                        sg.GpuPassProfiler.mark(CLEAR_PASS_LABEL);
                        GlStateManager._disableBlend();
                        clearRegions(smallFramebuffer, smallWidth, smallHeight, regionCount);
                        GlStateManager._enableBlend();
                        GlStateManager._blendFuncSeparate(770, 1, 1, 1);
                        sg.GpuPassProfiler.mark(SOURCE_PASS_LABEL);
                        shapeBuffer.draw(shapeShader, extendedShapeShader, guiWidth, guiHeight);
                        glyphBuffer.render(glyphShader, guiWidth, guiHeight, 0.0F, 0);
                        rotatedGlyphBuffer.render(glyphShader, guiWidth, guiHeight, 0.0F, 0);
                        GlStateManager._disableBlend();
                        GL30.glBindVertexArray(vertexArray);
                        sg.GpuPassProfiler.mark(SMALL_BLUR_PASS_LABEL);
                        clearRegions(framebuffers[1], smallWidth, smallHeight, regionCount);
                        blitRegions(
                           blurShader,
                           smallTexture,
                           framebuffers[1],
                           smallWidth,
                           smallHeight,
                           1.0F / smallWidth,
                           0.0F,
                           regionCount
                        );
                        blitRegions(
                           blurShader,
                           textures[1],
                           smallFramebuffer,
                           smallWidth,
                           smallHeight,
                           0.0F,
                           1.0F / smallHeight,
                           regionCount
                        );
                        sg.GpuPassProfiler.mark(WIDE_BLUR_PASS_LABEL);
                        clearRegions(wideFramebuffer, wideWidth, wideHeight, regionCount);
                        blitRegions(
                           copyShader,
                           smallTexture,
                           wideFramebuffer,
                           wideWidth,
                           wideHeight,
                           0.0F,
                           0.0F,
                           regionCount
                        );
                        clearRegions(framebuffers[3], wideWidth, wideHeight, regionCount);
                        blitRegions(
                           blurShader,
                           wideTexture,
                           framebuffers[3],
                           wideWidth,
                           wideHeight,
                           WIDE_BLUR_FIRST_HORIZONTAL_STEP / wideWidth,
                           0.0F,
                           regionCount
                        );
                        blitRegions(
                           blurShader,
                           textures[3],
                           wideFramebuffer,
                           wideWidth,
                           wideHeight,
                           0.0F,
                           WIDE_BLUR_FIRST_VERTICAL_STEP / wideHeight,
                           regionCount
                        );
                        blitRegions(
                           blurShader,
                           wideTexture,
                           framebuffers[3],
                           wideWidth,
                           wideHeight,
                           WIDE_BLUR_SECOND_HORIZONTAL_STEP / wideWidth,
                           0.0F,
                           regionCount
                        );
                        blitRegions(
                           blurShader,
                           textures[3],
                           wideFramebuffer,
                           wideWidth,
                           wideHeight,
                           0.0F,
                           WIDE_BLUR_SECOND_VERTICAL_STEP / wideHeight,
                           regionCount
                        );
                     }

                     sg.GpuPassProfiler.mark(COMPOSITE_PASS_LABEL);
                     GlStateManager._glBindFramebuffer(COMPOSITE_FRAMEBUFFER_TARGET, originalFramebuffer);
                     GlStateManager._viewport(
                        viewport[0], viewport[1], viewport[2], viewport[3]
                     );
                     GlStateManager._enableBlend();
                     GlStateManager._blendFuncSeparate(1, 1, 0, 1);
                     compositeShader.bind();
                     compositeShader.setUniform4Array(COMPOSITE_REGIONS_UNIFORM, normalizedRegions, 0, regionCount);
                     compositeShader.setUniform(COMPOSITE_GROW_UNIFORM, 0.0F, 0.0F);
                     compositeShader.setUniformInt(SMALL_TEXTURE_UNIFORM, 0);
                     compositeShader.setUniformInt(WIDE_TEXTURE_UNIFORM, 1);
                     compositeShader.setUniform(SMALL_GAIN_UNIFORM, SMALL_GAIN);
                     compositeShader.setUniform(WIDE_GAIN_UNIFORM, WIDE_GAIN);
                     GlStateManager._activeTexture(COMPOSITE_WIDE_TEXTURE_UNIT);
                     GlStateManager._bindTexture(wideTexture);
                     GlStateManager._activeTexture(COMPOSITE_SMALL_TEXTURE_UNIT);
                     GlStateManager._bindTexture(smallTexture);
                     GL31.glDrawArraysInstanced(5, 0, 4, regionCount);
                     compositeShader.unbind();
                     sg.GpuPassProfiler.mark(IDLE_PASS_LABEL);
                     restoreStateInFinally = false;
                     break label155;
                  } catch (RuntimeException failure) {
                     disabled = true;
                     frameCache.valid = false;
                     LOGGER.warn(RENDER_FAILURE_MESSAGE, failure);
                     restoreStateInFinally = false;
                  } finally {
                     if (restoreStateInFinally) {
                        sg.UiShaderProgram.endBatch();
                        GlStateManager._activeTexture(FINALLY_CLEANUP_TEXTURE_UNIT_ONE);
                        GlStateManager._bindTexture(0);
                        GlStateManager._activeTexture(FINALLY_CLEANUP_TEXTURE_UNIT_ZERO);
                        GlStateManager._bindTexture(0);
                        GL30.glBindVertexArray(previousVertexArray);
                        GlStateManager._glBindFramebuffer(FINALLY_CLEANUP_FRAMEBUFFER_TARGET, originalFramebuffer);
                        GlStateManager._viewport(
                           viewport[0], viewport[1], viewport[2], viewport[3]
                        );
                        GlStateManager._enableBlend();
                        GlStateManager._blendFuncSeparate(770, 771, 1, 771);
                        GlStateManager._enableCull();
                        GlStateManager._enableDepthTest();
                        sg.UiShaderClip.restore(clipSnapshot);
                        clear();
                     }
                  }

                  sg.UiShaderProgram.endBatch();
                  GlStateManager._activeTexture(ERROR_CLEANUP_TEXTURE_UNIT_ONE);
                  GlStateManager._bindTexture(0);
                  GlStateManager._activeTexture(ERROR_CLEANUP_TEXTURE_UNIT_ZERO);
                  GlStateManager._bindTexture(0);
                  GL30.glBindVertexArray(previousVertexArray);
                  GlStateManager._glBindFramebuffer(ERROR_CLEANUP_FRAMEBUFFER_TARGET, originalFramebuffer);
                  GlStateManager._viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
                  GlStateManager._enableBlend();
                  GlStateManager._blendFuncSeparate(770, 771, 1, 771);
                  GlStateManager._enableCull();
                  GlStateManager._enableDepthTest();
                  sg.UiShaderClip.restore(clipSnapshot);
                  clear();
                  return;
               }

               sg.UiShaderProgram.endBatch();
               GlStateManager._activeTexture(SUCCESS_CLEANUP_TEXTURE_UNIT_ONE);
               GlStateManager._bindTexture(0);
               GlStateManager._activeTexture(SUCCESS_CLEANUP_TEXTURE_UNIT_ZERO);
               GlStateManager._bindTexture(0);
               GL30.glBindVertexArray(previousVertexArray);
               GlStateManager._glBindFramebuffer(SUCCESS_CLEANUP_FRAMEBUFFER_TARGET, originalFramebuffer);
               GlStateManager._viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
               GlStateManager._enableBlend();
               GlStateManager._blendFuncSeparate(770, 771, 1, 771);
               GlStateManager._enableCull();
               GlStateManager._enableDepthTest();
               sg.UiShaderClip.restore(clipSnapshot);
               clear();
            }
         } else {
            clear();
         }
      } else {
         clear();
      }
   }

   private UiGlowRenderer() {
   }

   static void clear() {
      if (glyphBuffer != null) {
         glyphBuffer.clear();
         rotatedGlyphBuffer.clear();
         shapeBuffer.clear();
      }

      sourceRegionCount = 0;
   }

   private static int prepareRegions(float scaleX, float scaleY, int width, int height) {
      int regionCount = 0;

      for (int sourceIndex = 0; sourceIndex < sourceRegionCount; sourceIndex++) {
         int sourceOffset = sourceIndex * 4;
         int minX = Math.max(0, (int)Math.floor(sourceRegions[sourceOffset] * scaleX) - 52);
         int maxX = Math.min(width, (int)Math.ceil(sourceRegions[sourceOffset + 2] * scaleX) + 52);
         int minY = Math.max(0, height - (int)Math.ceil(sourceRegions[sourceOffset + 3] * scaleY) - 52);
         int maxY = Math.min(
            height, height - (int)Math.floor(sourceRegions[sourceOffset + 1] * scaleY) + 52
         );
         if (maxX > minX && maxY > minY) {
            if (regionCount != 24) {
               pixelRegions[regionCount * 4] = minX;
               pixelRegions[regionCount * 4 + 1] = minY;
               pixelRegions[regionCount * 4 + 2] = maxX;
               pixelRegions[regionCount * 4 + 3] = maxY;
               regionCount++;
            } else {
               int bestRegion = 0;
               long bestMergeCost = INITIAL_MERGE_COST;

               for (int regionIndex = 0; regionIndex < regionCount; regionIndex++) {
                  long mergeCost = unionArea(
                        regionIndex,
                        minX,
                        minY,
                        maxX,
                        maxY
                     )
                     - regionArea(regionIndex);
                  if (mergeCost < bestMergeCost) {
                     bestMergeCost = mergeCost;
                     bestRegion = regionIndex;
                  }
               }

               mergeRegion(
                  bestRegion, minX, minY, maxX, maxY
               );
            }
         }
      }

      boolean merged = true;

      while (merged) {
         merged = false;

         for (int firstRegion = 0;
            firstRegion < regionCount && !merged;
            firstRegion++
         ) {
            for (int secondRegion = firstRegion + 1;
               secondRegion < regionCount;
               secondRegion++
            ) {
               if (pixelRegions[firstRegion * 4] < pixelRegions[secondRegion * 4 + 2]
                  && pixelRegions[secondRegion * 4] < pixelRegions[firstRegion * 4 + 2]
                  && pixelRegions[firstRegion * 4 + 1] < pixelRegions[secondRegion * 4 + 3]
                  && pixelRegions[secondRegion * 4 + 1] < pixelRegions[firstRegion * 4 + 3]) {
                  mergeRegion(
                     firstRegion,
                     pixelRegions[secondRegion * 4],
                     pixelRegions[secondRegion * 4 + 1],
                     pixelRegions[secondRegion * 4 + 2],
                     pixelRegions[secondRegion * 4 + 3]
                  );
                  System.arraycopy(pixelRegions, --regionCount * 4, pixelRegions, secondRegion * 4, 4);
                  merged = true;
                  break;
               }
            }
         }
      }

      return regionCount;
   }

   static boolean canCollect() {
      return !disabled && !sg.UiShaderClip.isEnabled();
   }

   static void appendRotatedGlyph(
      sg.MsdfFontAtlas atlas,
      float x,
      float y,
      float width,
      float height,
      float u0,
      float v0,
      float u1,
      float v1,
      float rotation,
      float pivotX,
      float pivotY,
      int color
   ) {
      if (color >>> 24 != 0) {
         ensureGeometryBuffers();
         rotatedGlyphBuffer.setBlur(0.0F);
         applyGlyphClip(rotatedGlyphBuffer);
         rotatedGlyphBuffer.appendGlyph(
            atlas,
            x,
            y,
            width,
            height,
            u0,
            v0,
            u1,
            v1,
            rotation,
            pivotX,
            pivotY,
            glowColor(color),
            0.0F
         );
         appendSourceRegion(x, y, width, height);
      }
   }

   private static long regionArea(int regionIndex) {
      return (long)(pixelRegions[regionIndex * 4 + 2] - pixelRegions[regionIndex * 4])
         * (pixelRegions[regionIndex * 4 + 3] - pixelRegions[regionIndex * 4 + 1]);
   }

   public static void destroyBuffers() {
      for (int bufferIndex = 0; bufferIndex < 4; bufferIndex++) {
         if (framebuffers[bufferIndex] != 0) {
            GlStateManager._glDeleteFramebuffers(framebuffers[bufferIndex]);
            framebuffers[bufferIndex] = 0;
         }

         if (textures[bufferIndex] != 0) {
            TextureUtil.releaseTextureId(textures[bufferIndex]);
            textures[bufferIndex] = 0;
         }
      }

      for (int passIndex = 0; passIndex < 2; passIndex++) {
         if (passIndex > 0) {
            if (smallFramebuffers[passIndex] != 0) {
               GlStateManager._glDeleteFramebuffers(smallFramebuffers[passIndex]);
            }

            if (smallTextures[passIndex] != 0) {
               TextureUtil.releaseTextureId(smallTextures[passIndex]);
            }

            if (wideFramebuffers[passIndex] != 0) {
               GlStateManager._glDeleteFramebuffers(wideFramebuffers[passIndex]);
            }

            if (wideTextures[passIndex] != 0) {
               TextureUtil.releaseTextureId(wideTextures[passIndex]);
            }
         }

         smallTextures[passIndex] = 0;
         smallFramebuffers[passIndex] = 0;
         wideTextures[passIndex] = 0;
         wideFramebuffers[passIndex] = 0;
         frameCaches[passIndex].valid = false;
      }

      bufferWidth = 0;
      bufferHeight = 0;
   }

   private static int glowColor(int color) {
      int alpha = Math.round((color >>> 24) * Math.min(1.0F, strength));
      int rgb = tintColor != 0 ? tintColor & TINT_RGB_MASK : color & SOURCE_RGB_MASK;
      return alpha << 24 | rgb;
   }

   private static int divideCeiling(int value, int divisor) {
      return Math.max(1, (value + divisor - 1) / divisor);
   }

   static void setStrength(float requestedStrength) {
      strength = Math.max(0.0F, Math.min(MAX_STRENGTH, requestedStrength));
   }

   private static final class FrameCache {
      boolean valid;
      int width;
      int height;
      float guiWidth;
      float guiHeight;
      float pixelScale;
      long shapeBytes;
      long glyphBytes;
      long rotatedGlyphBytes;
      int regionValueCount;
      sg.MsdfFontAtlas glyphAtlas;
      sg.MsdfFontAtlas rotatedGlyphAtlas;
      int glyphTexture;
      int rotatedGlyphTexture;
      ByteBuffer snapshotBuffer;
      long snapshotAddress;
      private static final long REGION_COMPARE_STRIDE = 4L;
      private static final long REGION_SNAPSHOT_STRIDE = 4L;
      private static final long MIN_SNAPSHOT_CAPACITY = 4096L;
      private static final long REGION_COPY_STRIDE = 4L;

      private static int atlasTexture(sg.MsdfFontAtlas atlas) {
         return atlas == null ? 0 : atlas.textureId();
      }

      boolean matches(int width, int height, float guiWidth, float guiHeight) {
         if (!this.valid
            || this.width != width
            || this.height != height
            || this.guiWidth != guiWidth
            || this.guiHeight != guiHeight
            || this.pixelScale != sg.UiRenderer.pixelScale()) {
            return false;
         }

         if (this.shapeBytes == sg.UiGlowRenderer.shapeBuffer.usedBytes()
            && this.glyphBytes == sg.UiGlowRenderer.glyphBuffer.dataSizeBytes()
            && this.rotatedGlyphBytes == sg.UiGlowRenderer.rotatedGlyphBuffer.dataSizeBytes()
            && this.regionValueCount == sg.UiGlowRenderer.sourceRegionCount * 4) {
            if (this.glyphAtlas == sg.UiGlowRenderer.glyphBuffer.atlas()
               && this.rotatedGlyphAtlas == sg.UiGlowRenderer.rotatedGlyphBuffer.atlas()
               && this.glyphTexture == atlasTexture(sg.UiGlowRenderer.glyphBuffer.atlas())
               && this.rotatedGlyphTexture == atlasTexture(sg.UiGlowRenderer.rotatedGlyphBuffer.atlas())) {
               long address = this.snapshotAddress;
               if (!sg.UiGlowRenderer.memoryEquals(sg.UiGlowRenderer.shapeBuffer.address(), address, this.shapeBytes)) {
                  return false;
               }

               address += this.shapeBytes;
               if (!sg.UiGlowRenderer.memoryEquals(sg.UiGlowRenderer.glyphBuffer.dataAddress(), address, this.glyphBytes)) {
                  return false;
               }

               address += this.glyphBytes;
               if (!sg.UiGlowRenderer.memoryEquals(sg.UiGlowRenderer.rotatedGlyphBuffer.dataAddress(), address, this.rotatedGlyphBytes)) {
                  return false;
               }

               address += this.rotatedGlyphBytes;

               for (int regionValueIndex = 0; regionValueIndex < this.regionValueCount; regionValueIndex++) {
                  if (Float.floatToRawIntBits(sg.UiGlowRenderer.sourceRegions[regionValueIndex])
                     != MemoryUtil.memGetInt(address + regionValueIndex * REGION_COMPARE_STRIDE)) {
                     return false;
                  }
               }

               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      void capture(int width, int height, float guiWidth, float guiHeight) {
         this.width = width;
         this.height = height;
         this.guiWidth = guiWidth;
         this.guiHeight = guiHeight;
         this.pixelScale = sg.UiRenderer.pixelScale();
         this.shapeBytes = sg.UiGlowRenderer.shapeBuffer.usedBytes();
         this.glyphBytes = sg.UiGlowRenderer.glyphBuffer.dataSizeBytes();
         this.rotatedGlyphBytes = sg.UiGlowRenderer.rotatedGlyphBuffer.dataSizeBytes();
         this.regionValueCount = sg.UiGlowRenderer.sourceRegionCount * 4;
         this.glyphAtlas = sg.UiGlowRenderer.glyphBuffer.atlas();
         this.rotatedGlyphAtlas = sg.UiGlowRenderer.rotatedGlyphBuffer.atlas();
         this.glyphTexture = atlasTexture(this.glyphAtlas);
         this.rotatedGlyphTexture = atlasTexture(this.rotatedGlyphAtlas);
         long requiredBytes = this.shapeBytes + this.glyphBytes + this.rotatedGlyphBytes + this.regionValueCount * REGION_SNAPSHOT_STRIDE;
         if (this.snapshotBuffer == null || this.snapshotBuffer.capacity() < requiredBytes) {
            if (this.snapshotBuffer != null) {
               MemoryUtil.memFree(this.snapshotBuffer);
            }

            this.snapshotBuffer = MemoryUtil.memAlloc((int)Math.max(MIN_SNAPSHOT_CAPACITY, Long.highestOneBit(Math.max(1L, requiredBytes)) << 1));
            this.snapshotAddress = MemoryUtil.memAddress(this.snapshotBuffer);
         }

         long address = this.snapshotAddress;
         MemoryUtil.memCopy(sg.UiGlowRenderer.shapeBuffer.address(), address, this.shapeBytes);
         address += this.shapeBytes;
         MemoryUtil.memCopy(sg.UiGlowRenderer.glyphBuffer.dataAddress(), address, this.glyphBytes);
         address += this.glyphBytes;
         MemoryUtil.memCopy(sg.UiGlowRenderer.rotatedGlyphBuffer.dataAddress(), address, this.rotatedGlyphBytes);
         address += this.rotatedGlyphBytes;

         for (int regionValueIndex = 0; regionValueIndex < this.regionValueCount; regionValueIndex++) {
            MemoryUtil.memPutInt(
               address + regionValueIndex * REGION_COPY_STRIDE, Float.floatToRawIntBits(sg.UiGlowRenderer.sourceRegions[regionValueIndex])
            );
         }

         this.valid = true;
      }
   }
}
