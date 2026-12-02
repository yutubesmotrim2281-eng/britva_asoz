package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import java.nio.IntBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

final class ShaderShadowTargets implements AutoCloseable {
   private final sg.ShaderPackDirectives directives;
   private final int resolution;
   private final int[] depthTextures = new int[2];
   private final int[] colorTextures = new int[2];
   private final sg.ShaderFramebuffer framebuffer;
   private static final String DISABLE_SHADOW_CULL_FACE_PROPERTY = "britva.shaders.noshadowcullface";
   private static final int GL_READ_FRAMEBUFFER = 36008;
   private static final int DEPTH_WRAP_S_MODE = 33071;
   private static final int DEPTH_WRAP_T_MODE = 33071;
   private static final int GL_TEXTURE_COMPARE_MODE = 34892;
   private static final int GL_COMPARE_REF_TO_TEXTURE = 34894;
   private static final int GL_TEXTURE_COMPARE_FUNCTION = 34893;
   private static final int GL_DEPTH_COMPONENT32F = 36012;
   private static final int COLOR_WRAP_S_MODE = 33071;
   private static final int COLOR_WRAP_T_MODE = 33071;

   private int createDepthTexture(int index) {
      int textureId = TextureUtil.generateTextureId();
      boolean nearest = this.directives.shadowNearest[index];
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(textureId);
      GlStateManager._texParameter(3553, 10241, nearest ? 9728 : 9729);
      GlStateManager._texParameter(3553, 10240, nearest ? 9728 : 9729);
      GlStateManager._texParameter(3553, 10242, DEPTH_WRAP_S_MODE);
      GlStateManager._texParameter(3553, 10243, DEPTH_WRAP_T_MODE);
      if (this.directives.shadowHardwareFiltering[index]) {
         GlStateManager._texParameter(3553, GL_TEXTURE_COMPARE_MODE, GL_COMPARE_REF_TO_TEXTURE);
         GlStateManager._texParameter(3553, GL_TEXTURE_COMPARE_FUNCTION, 515);
      }

      GlStateManager._texImage2D(3553, 0, GL_DEPTH_COMPONENT32F, this.resolution, this.resolution, 0, 6402, 5126, (IntBuffer)null);
      GlStateManager._bindTexture(0);
      return textureId;
   }

   int resolution() {
      return this.resolution;
   }

   int colorTexture(int index, boolean unusedFlag) {
      return this.colorTextures[Math.min(index, this.colorTextures.length - 1)];
   }

   void begin() {
      this.framebuffer.bind();
      GlStateManager._enableDepthTest();
      GlStateManager._depthFunc(515);
      GlStateManager._depthMask(true);
      GlStateManager._colorMask(true, true, true, true);
      GlStateManager._disableBlend();
      GlStateManager.setCullDisabledAndLocked(!Boolean.getBoolean(DISABLE_SHADOW_CULL_FACE_PROPERTY));
      GlStateManager._viewport(0, 0, this.resolution, this.resolution);
      GlStateManager._clearDepth(1.0);
      GlStateManager._clear(256);

      for (int index = 0; index < this.colorTextures.length; index++) {
         sg.ShaderPackDirectives.RenderTargetDirective target = this.directives.shadowColorTargets[index];
         if (target.clear) {
            float[] clearColor = target.clearColor == null ? new float[]{1.0F, 1.0F, 1.0F, 1.0F} : target.clearColor;
            GL30.glClearBufferfv(6144, index, clearColor);
         }
      }
   }

   ShaderShadowTargets(sg.ShaderPackDirectives directives) {
      this.directives = directives;
      this.resolution = Math.max(16, Math.round(directives.shadowMapResolution * sg.ShaderVideoSettings.shadowResolutionMultiplier()));

      for (int depthIndex = 0; depthIndex < this.depthTextures.length; depthIndex++) {
         this.depthTextures[depthIndex] = this.createDepthTexture(depthIndex);
      }

      for (int colorIndex = 0; colorIndex < this.colorTextures.length; colorIndex++) {
         this.colorTextures[colorIndex] = this.createColorTexture(colorIndex);
      }

      this.framebuffer = new sg.ShaderFramebuffer();
      this.framebuffer.attachDepthTexture(this.depthTextures[0]);
      int[] drawBuffers = new int[this.colorTextures.length];

      for (int attachmentIndex = 0;
         attachmentIndex < this.colorTextures.length;
         drawBuffers[attachmentIndex] = attachmentIndex++
      ) {
         this.framebuffer.attachColorTexture(attachmentIndex, this.colorTextures[attachmentIndex]);
      }

      this.framebuffer.setDrawBuffers(drawBuffers);
   }

   private int createColorTexture(int index) {
      int textureId = TextureUtil.generateTextureId();
      int internalFormat = this.directives.shadowColorTargets[index].internalFormat();
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(textureId);
      GlStateManager._texParameter(3553, 10241, 9729);
      GlStateManager._texParameter(3553, 10240, 9729);
      GlStateManager._texParameter(3553, 10242, COLOR_WRAP_S_MODE);
      GlStateManager._texParameter(3553, 10243, COLOR_WRAP_T_MODE);
      GlStateManager._texImage2D(
         3553,
         0,
         internalFormat,
         this.resolution,
         this.resolution,
         0,
         sg.ShaderTextureFormats.pixelFormatForInternalFormat(internalFormat),
         sg.ShaderTextureFormats.pixelTypeForInternalFormat(internalFormat),
         (IntBuffer)null
      );
      GlStateManager._bindTexture(0);
      return textureId;
   }

   @Override
   public void close() {
      this.framebuffer.close();

      for (int depthTextureId : this.depthTextures) {
         TextureUtil.releaseTextureId(depthTextureId);
      }

      for (int colorTextureId : this.colorTextures) {
         TextureUtil.releaseTextureId(colorTextureId);
      }
   }

   sg.ShaderFramebuffer framebuffer() {
      return this.framebuffer;
   }

   void copyDepth() {
      sg.ShaderFramebuffer.bindFramebuffer(GL_READ_FRAMEBUFFER, this.framebuffer.getId());
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(this.depthTextures[1]);
      GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, this.resolution, this.resolution);
      GlStateManager._bindTexture(0);
   }

   int depthTexture(int index, boolean unusedFlag) {
      return this.depthTextures[Math.min(index, this.depthTextures.length - 1)];
   }
}
