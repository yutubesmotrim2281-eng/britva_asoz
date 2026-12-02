package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

final class ShaderRenderTargets implements AutoCloseable {
   private final sg.ShaderPackDirectives directives;
   private final Map<Integer, sg.ShaderPackProperties.BufferSize> bufferSizes;
   private final int[] colorWidths = new int[16];
   private final int[] colorHeights = new int[16];
   private final int[] mainColorTextures = new int[16];
   private final int[] alternateColorTextures = new int[16];
   private final boolean[] colorFlipped = new boolean[16];
   private final boolean[] filterRestorePending = new boolean[16];
   private final Map<String, sg.ShaderFramebuffer> framebuffers = new HashMap<>();
   private int primaryDepthTexture;
   private final boolean ownsPrimaryDepth;
   private int firstDepthCopy;
   private int secondDepthCopy;
   private int width;
   private int height;
   private static final int RESIZE_PRIMARY_DEPTH_FORMAT = 36012;
   private static final int RESIZE_FIRST_DEPTH_COPY_FORMAT = 36012;
   private static final int RESIZE_SECOND_DEPTH_COPY_FORMAT = 36012;
   private static final int COLOR_COPY_READ_FRAMEBUFFER_TARGET = 36008;
   private static final int DEPTH_COPY_READ_FRAMEBUFFER_TARGET = 36008;
   private static final String DEPTH_FRAMEBUFFER_KEY_PREFIX = "d";
   private static final String COLOR_ONLY_FRAMEBUFFER_KEY_PREFIX = "n";
   private static final String CURRENT_COLOR_KEY_SUFFIX = "g";
   private static final String WRITE_COLOR_KEY_SUFFIX = "c";
   private static final int COLOR_TEXTURE_WRAP_S = 33071;
   private static final int COLOR_TEXTURE_WRAP_T = 33071;
   private static final int COLOR_TEXTURE_MAX_LEVEL_PARAMETER = 33085;
   private static final int COLOR_TEXTURE_LOD_BIAS_PARAMETER = 34049;
   private static final int DEPTH_TEXTURE_WRAP_S = 33071;
   private static final int DEPTH_TEXTURE_WRAP_T = 33071;
   private static final int CREATE_DEPTH_INTERNAL_FORMAT = 36012;
   private static final int DEPTH_EXTERNAL_FORMAT_TEST = 36012;
   private static final int DEPTH_DATA_TYPE_TEST = 36012;

   sg.ShaderFramebuffer framebuffer(int[] colorIndices, boolean includeDepth) {
      return this.framebuffer(colorIndices, includeDepth, false);
   }

   void resize(int width, int height, int externalDepthTexture) {
      if (width != this.width || height != this.height || !this.ownsPrimaryDepth && externalDepthTexture != this.primaryDepthTexture) {
         if (!this.ownsPrimaryDepth) {
            this.primaryDepthTexture = externalDepthTexture;
         }

         this.width = width;
         this.height = height;
         this.updateColorSizes();

         for (int colorIndex = 0; colorIndex < 16; colorIndex++) {
            this.allocateTexture(
               this.mainColorTextures[colorIndex],
               this.directives.colorTargets[colorIndex].internalFormat(),
               this.colorWidths[colorIndex],
               this.colorHeights[colorIndex]
            );
            this.allocateTexture(
               this.alternateColorTextures[colorIndex],
               this.directives.colorTargets[colorIndex].internalFormat(),
               this.colorWidths[colorIndex],
               this.colorHeights[colorIndex]
            );
         }

         if (this.ownsPrimaryDepth) {
            this.allocateTexture(this.primaryDepthTexture, RESIZE_PRIMARY_DEPTH_FORMAT, this.width, this.height);
         }

         this.allocateTexture(this.firstDepthCopy, RESIZE_FIRST_DEPTH_COPY_FORMAT, this.width, this.height);
         this.allocateTexture(this.secondDepthCopy, RESIZE_SECOND_DEPTH_COPY_FORMAT, this.width, this.height);
         Arrays.fill(this.filterRestorePending, true);
         this.restoreColorFilters();
         this.framebuffers.values().forEach(sg.ShaderFramebuffer::close);
         this.framebuffers.clear();
         this.clearAllColors();
      }
   }

   ShaderRenderTargets(
      sg.ShaderPackDirectives directives,
      Map<Integer, sg.ShaderPackProperties.BufferSize> bufferSizes,
      int width,
      int height,
      int externalDepthTexture
   ) {
      this.directives = directives;
      this.bufferSizes = bufferSizes;
      this.width = width;
      this.height = height;
      this.ownsPrimaryDepth = externalDepthTexture == 0;
      this.updateColorSizes();
      this.primaryDepthTexture = this.ownsPrimaryDepth ? this.createDepthTexture() : externalDepthTexture;

      for (int colorIndex = 0; colorIndex < 16; colorIndex++) {
         this.mainColorTextures[colorIndex] = this.createColorTexture(colorIndex);
         this.alternateColorTextures[colorIndex] = this.createColorTexture(colorIndex);
      }

      this.firstDepthCopy = this.createDepthTexture();
      this.secondDepthCopy = this.createDepthTexture();
      this.clearAllColors();
   }

   int depthTexture(int copyIndex) {
      switch (copyIndex) {
         case 1:
            return this.firstDepthCopy;
         case 2:
            return this.secondDepthCopy;
         default:
            return this.primaryDepthTexture;
      }
   }

   void copyPersistentColorsToMain() {
      for (int colorIndex = 0; colorIndex < 16; colorIndex++) {
         if (this.colorFlipped[colorIndex] && !this.directives.colorTargets[colorIndex].clear) {
            sg.ShaderFramebuffer sourceFramebuffer = this.framebuffer(new int[]{colorIndex}, false, true);
            sg.ShaderFramebuffer.bindFramebuffer(COLOR_COPY_READ_FRAMEBUFFER_TARGET, sourceFramebuffer.getId());
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(this.mainColorTextures[colorIndex]);
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, this.colorWidths[colorIndex], this.colorHeights[colorIndex]);
            GlStateManager._bindTexture(0);
         }
      }
   }

   void markFilterRestore(int colorIndex) {
      this.filterRestorePending[colorIndex] = true;
   }

   int height() {
      return this.height;
   }

   private int createDepthTexture() {
      int textureId = TextureUtil.generateTextureId();
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(textureId);
      GlStateManager._texParameter(3553, 10241, 9728);
      GlStateManager._texParameter(3553, 10240, 9728);
      GlStateManager._texParameter(3553, 10242, DEPTH_TEXTURE_WRAP_S);
      GlStateManager._texParameter(3553, 10243, DEPTH_TEXTURE_WRAP_T);
      this.allocateTexture(textureId, CREATE_DEPTH_INTERNAL_FORMAT, this.width, this.height);
      GlStateManager._bindTexture(0);
      return textureId;
   }

   int colorWidth(int colorIndex) {
      return this.colorWidths[colorIndex];
   }

   private int createColorTexture(int colorIndex) {
      int textureId = TextureUtil.generateTextureId();
      int filter = this.colorFilter(colorIndex);
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(textureId);
      GlStateManager._texParameter(3553, 10241, filter);
      GlStateManager._texParameter(3553, 10240, filter);
      GlStateManager._texParameter(3553, 10242, COLOR_TEXTURE_WRAP_S);
      GlStateManager._texParameter(3553, 10243, COLOR_TEXTURE_WRAP_T);
      GlStateManager._texParameter(3553, COLOR_TEXTURE_MAX_LEVEL_PARAMETER, 1000);
      GlStateManager._texParameter(3553, COLOR_TEXTURE_LOD_BIAS_PARAMETER, 0.0F);
      this.allocateTexture(textureId, this.directives.colorTargets[colorIndex].internalFormat(), this.colorWidths[colorIndex], this.colorHeights[colorIndex]);
      GlStateManager._bindTexture(0);
      return textureId;
   }

   sg.ShaderFramebuffer depthOnlyFramebuffer() {
      return this.framebuffer(null, true, true);
   }

   void flipColor(int colorIndex) {
      this.colorFlipped[colorIndex] = !this.colorFlipped[colorIndex];
   }

   void clearOwnedDepth() {
      if (this.ownsPrimaryDepth) {
         this.depthOnlyFramebuffer().bind();
         GlStateManager._depthMask(true);
         GlStateManager._clearDepth(1.0);
         GlStateManager._clear(256);
      }
   }

   int colorHeight(int colorIndex) {
      return this.colorHeights[colorIndex];
   }

   private void allocateTexture(int textureId, int internalFormat, int width, int height) {
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(textureId);
      GlStateManager._texImage2D(
         3553,
         0,
         internalFormat,
         width,
         height,
         0,
         internalFormat == DEPTH_EXTERNAL_FORMAT_TEST ? 6402 : sg.ShaderTextureFormats.pixelFormatForInternalFormat(internalFormat),
         internalFormat == DEPTH_DATA_TYPE_TEST ? 5126 : sg.ShaderTextureFormats.pixelTypeForInternalFormat(internalFormat),
         (IntBuffer)null
      );
      GlStateManager._bindTexture(0);
   }

   void resetColorFlips() {
      for (int colorIndex = 0; colorIndex < this.colorFlipped.length; colorIndex++) {
         this.colorFlipped[colorIndex] = false;
      }
   }

   void invalidateSize() {
      this.width = -1;
      this.height = -1;
   }

   int currentColorTexture(int colorIndex) {
      return this.colorFlipped[colorIndex] ? this.alternateColorTextures[colorIndex] : this.mainColorTextures[colorIndex];
   }

   private sg.ShaderFramebuffer framebuffer(int[] colorIndices, boolean includeDepth, boolean useCurrentColor) {
      StringBuilder cacheKey = new StringBuilder(includeDepth ? DEPTH_FRAMEBUFFER_KEY_PREFIX : COLOR_ONLY_FRAMEBUFFER_KEY_PREFIX).append(useCurrentColor ? CURRENT_COLOR_KEY_SUFFIX : WRITE_COLOR_KEY_SUFFIX);
      if (colorIndices == null) {
         cacheKey.append('-');
      } else {
         for (int colorIndex : colorIndices) {
            cacheKey.append(colorIndex)
               .append((char)(colorIndex >= 0 && this.colorFlipped[colorIndex] ? 'a' : 'm'))
               .append(',');
         }
      }

      return this.framebuffers
         .computeIfAbsent(
            cacheKey.toString(),
            framebufferKey -> {
               sg.ShaderFramebuffer framebuffer = new sg.ShaderFramebuffer();
               int[] drawAttachments = colorIndices == null ? new int[0] : new int[colorIndices.length];

               for (int attachmentIndex = 0; attachmentIndex < drawAttachments.length; attachmentIndex++) {
                  if (colorIndices[attachmentIndex] < 0) {
                     drawAttachments[attachmentIndex] = -1;
                  } else {
                     framebuffer.attachColorTexture(
                        attachmentIndex,
                        useCurrentColor
                           ? this.currentColorTexture(colorIndices[attachmentIndex])
                           : this.writeColorTexture(colorIndices[attachmentIndex])
                     );
                     drawAttachments[attachmentIndex] = attachmentIndex;
                  }
               }

               if (includeDepth) {
                  framebuffer.attachDepthTexture(this.primaryDepthTexture);
               }

               framebuffer.setDrawBuffers(drawAttachments);
               return framebuffer;
            }
         );
   }

   void clearFrameColors(float[] fallbackClearColor) {
      for (int colorIndex = 0; colorIndex < 16; colorIndex++) {
         sg.ShaderPackDirectives.RenderTargetDirective directive = this.directives.colorTargets[colorIndex];
         if (directive.clear) {
            float[] clearColor = this.directives.clearColor(colorIndex, fallbackClearColor);

            for (boolean useCurrentColor : new boolean[]{true, false}) {
               this.framebuffer(new int[]{colorIndex}, false, useCurrentColor).bind();
               clearBoundColor(this.isIntegerColor(colorIndex), clearColor);
            }
         }
      }
   }

   private static void clearBoundColor(boolean integerFormat, float[] color) {
      if (integerFormat) {
         GL30.glClearBufferiv(
            6144, 0, new int[]{(int)color[0], (int)color[1], (int)color[2], (int)color[3]}
         );
      } else {
         GlStateManager._clearColor(color[0], color[1], color[2], color[3]);
         GlStateManager._clear(16384);
      }
   }

   sg.ShaderFramebuffer framebuffer(int[] colorIndices) {
      return this.framebuffer(colorIndices, true, true);
   }

   @Override
   public void close() {
      this.framebuffers.values().forEach(sg.ShaderFramebuffer::close);
      this.framebuffers.clear();

      for (int colorIndex = 0; colorIndex < 16; colorIndex++) {
         TextureUtil.releaseTextureId(this.mainColorTextures[colorIndex]);
         TextureUtil.releaseTextureId(this.alternateColorTextures[colorIndex]);
      }

      if (this.ownsPrimaryDepth) {
         TextureUtil.releaseTextureId(this.primaryDepthTexture);
      }

      TextureUtil.releaseTextureId(this.firstDepthCopy);
      TextureUtil.releaseTextureId(this.secondDepthCopy);
   }

   int width() {
      return this.width;
   }

   private void updateColorSizes() {
      for (int colorIndex = 0; colorIndex < 16; colorIndex++) {
         sg.ShaderPackProperties.BufferSize size = this.bufferSizes.get(colorIndex);
         this.colorWidths[colorIndex] = size == null ? this.width : size.width(this.width);
         this.colorHeights[colorIndex] = size == null ? this.height : size.height(this.height);
      }
   }

   void restoreColorFilters() {
      for (int colorIndex = 0; colorIndex < 16; colorIndex++) {
         if (this.filterRestorePending[colorIndex]) {
            this.filterRestorePending[colorIndex] = false;

            for (int textureId : new int[]{this.mainColorTextures[colorIndex], this.alternateColorTextures[colorIndex]}) {
               GlStateManager._bindTexture(0);
               GlStateManager._bindTexture(textureId);
               GlStateManager._texParameter(3553, 10241, this.colorFilter(colorIndex));
            }

            GlStateManager._bindTexture(0);
         }
      }
   }

   void applyColorFlips(Map<Integer, Boolean> flips) {
      if (flips != null) {
         flips.forEach((colorIndex, flip) -> {
            if (flip && colorIndex < 16) {
               this.flipColor(colorIndex);
            }
         });
      }
   }

   int writeColorTexture(int colorIndex) {
      return this.colorFlipped[colorIndex] ? this.mainColorTextures[colorIndex] : this.alternateColorTextures[colorIndex];
   }

   private void clearAllColors() {
      sg.ShaderFramebuffer framebuffer = new sg.ShaderFramebuffer();
      framebuffer.setDrawBuffers(new int[]{0});

      for (int colorIndex = 0; colorIndex < 16; colorIndex++) {
         float[] clearColor = this.directives.clearColor(colorIndex, new float[]{0.0F, 0.0F, 0.0F, 0.0F});
         framebuffer.attachColorTexture(0, this.mainColorTextures[colorIndex]);
         framebuffer.bind();
         clearBoundColor(this.isIntegerColor(colorIndex), clearColor);
         framebuffer.attachColorTexture(0, this.alternateColorTextures[colorIndex]);
         framebuffer.bind();
         clearBoundColor(this.isIntegerColor(colorIndex), clearColor);
      }

      framebuffer.close();
   }

   int colorFilter(int colorIndex) {
      return sg.ShaderTextureFormats.isIntegerFormat(this.directives.colorTargets[colorIndex].internalFormat()) ? 9728 : 9729;
   }

   void copyDepth(int copyIndex, int externalFramebuffer) {
      sg.ShaderFramebuffer.bindFramebuffer(DEPTH_COPY_READ_FRAMEBUFFER_TARGET, this.ownsPrimaryDepth ? this.depthOnlyFramebuffer().getId() : externalFramebuffer);
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(this.depthTexture(copyIndex));
      GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, this.width, this.height);
      GlStateManager._bindTexture(0);
   }

   boolean isIntegerColor(int colorIndex) {
      return sg.ShaderTextureFormats.isIntegerFormat(this.directives.colorTargets[colorIndex].internalFormat());
   }
}
