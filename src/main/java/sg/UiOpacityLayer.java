package sg;

import britva.client.api.MinecraftAccess;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.Deque;
import org.joml.Matrix3x2f;
import org.lwjgl.opengl.GL11;

public final class UiOpacityLayer implements MinecraftAccess {
   private com.mojang.blaze3d.pipeline.TextureTarget target;
   private final Deque<Integer> framebuffers = new ArrayDeque<>();
   private final Deque<Float> opacities = new ArrayDeque<>();
   private final Deque<float[]> bounds = new ArrayDeque<>();
   private static final float[] UNBOUNDED = new float[0];
   private int targetWidth;
   private int targetHeight;
   private static final float MIN_VISIBLE_OPACITY = 0.01F;
   private static final float OPAQUE_THRESHOLD = 0.999F;
   private static final int FRAMEBUFFER_BINDING = 36006;
   private static final int FRAMEBUFFER_TARGET = 36160;
   private static final float ALPHA_CHANNEL_MAX = 255.0F;
   private static final float INITIAL_MIN_X = Float.MAX_VALUE;
   private static final float INITIAL_MIN_Y = Float.MAX_VALUE;
   private static final float INITIAL_MAX_X = -Float.MAX_VALUE;
   private static final float INITIAL_MAX_Y = -Float.MAX_VALUE;

   public boolean begin(
      float opacity, float x, float y, float width, float height
   ) {
      if (opacity <= MIN_VISIBLE_OPACITY) {
         return false;
      }

      if (opacity >= OPAQUE_THRESHOLD) {
         this.opacities.push(opacity);
         this.framebuffers.push(-1);
         this.bounds.push(UNBOUNDED);
         return true;
      }

      int framebuffer = GL11.glGetInteger(FRAMEBUFFER_BINDING);
      RenderTarget mainTarget = mc.getMainRenderTarget();
      this.ensureTargetSize(mainTarget.width, mainTarget.height);
      this.opacities.push(opacity);
      this.framebuffers.push(framebuffer);
      boolean hasBounds = width > 0.0F && height > 0.0F;
      float[] transformedBounds = hasBounds
         ? transformedBounds(x, y, width, height)
         : UNBOUNDED;
      this.bounds.push(transformedBounds);
      this.target.bindWrite(true);
      if (hasBounds) {
         this.applyScissor(transformedBounds);
         GlStateManager._clearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GlStateManager._clear(16384);
         RenderSystem.disableScissor();
      } else {
         this.target.clear();
      }

      this.target.bindWrite(true);
      return true;
   }

   public void end() {
      if (!this.opacities.isEmpty() && !this.framebuffers.isEmpty()) {
         float opacity = this.opacities.pop();
         int framebuffer = this.framebuffers.pop();
         float[] layerBounds = this.bounds.isEmpty() ? UNBOUNDED : this.bounds.pop();
         if (framebuffer != -1) {
            GlStateManager._glBindFramebuffer(FRAMEBUFFER_TARGET, framebuffer);
            int tintAlpha = Math.round(ALPHA_CHANNEL_MAX * opacity);
            float guiWidth = mc.getWindow().getGuiScaledWidth();
            float guiHeight = mc.getWindow().getGuiScaledHeight();
            float left = layerBounds == UNBOUNDED ? 0.0F : Math.max(0.0F, layerBounds[0]);
            float top = layerBounds == UNBOUNDED ? 0.0F : Math.max(0.0F, layerBounds[1]);
            float right = layerBounds == UNBOUNDED
               ? guiWidth
               : Math.min(guiWidth, layerBounds[2]);
            float bottom = layerBounds == UNBOUNDED
               ? guiHeight
               : Math.min(guiHeight, layerBounds[3]);
            if (!(right <= left) && !(bottom <= top)) {
               float minU = left / guiWidth;
               float maxU = right / guiWidth;
               float topV = 1.0F - top / guiHeight;
               float bottomV = 1.0F - bottom / guiHeight;
               float drawX = left;
               float drawY = top;
               float drawWidth = right - left;
               float drawHeight = bottom - top;
               GuiTransform.withoutTransform(
                  () -> sg.ShaderGuiDrawing.Texture.drawPremultiplied(
                     this.target.getColorTextureId(),
                     drawX,
                     drawY,
                     drawWidth,
                     drawHeight,
                     ColorUtils.argb(tintAlpha, tintAlpha, tintAlpha, tintAlpha),
                     minU,
                     topV,
                     maxU,
                     bottomV
                  )
               );
               RenderSystem.disableDepthTest();
            }
         }
      }
   }

   private void ensureTargetSize(int width, int height) {
      if (this.target == null || this.targetWidth != width || this.targetHeight != height) {
         this.release();
         this.target = new com.mojang.blaze3d.pipeline.TextureTarget(width, height, false);
         this.target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         this.target.setFilterMode(9729);
         this.targetWidth = width;
         this.targetHeight = height;
      }
   }

   private static float[] transformedBounds(float x, float y, float width, float height) {
      if (!GuiTransform.isActive()) {
         return new float[]{
            x, y, x + width, y + height
         };
      }

      Matrix3x2f matrix = GuiTransform.getMatrix();
      float minX = INITIAL_MIN_X;
      float minY = INITIAL_MIN_Y;
      float maxX = INITIAL_MAX_X;
      float maxY = INITIAL_MAX_Y;

      for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
         float cornerX = (cornerIndex & 1) == 0 ? x : x + width;
         float cornerY = (cornerIndex & 2) == 0 ? y : y + height;
         float transformedX = cornerX * matrix.m00()
            + cornerY * matrix.m10()
            + matrix.m20();
         float transformedY = cornerX * matrix.m01()
            + cornerY * matrix.m11()
            + matrix.m21();
         minX = Math.min(minX, transformedX);
         minY = Math.min(minY, transformedY);
         maxX = Math.max(maxX, transformedX);
         maxY = Math.max(maxY, transformedY);
      }

      return new float[]{minX, minY, maxX, maxY};
   }

   private void applyScissor(float[] bounds) {
      float pixelScaleX = (float)mc.getWindow().getWidth() / mc.getWindow().getGuiScaledWidth();
      float pixelScaleY = (float)mc.getWindow().getHeight() / mc.getWindow().getGuiScaledHeight();
      int leftPixel = (int)Math.floor(bounds[0] * pixelScaleX);
      int rightPixel = (int)Math.ceil(bounds[2] * pixelScaleX);
      int topPixel = (int)Math.floor(bounds[1] * pixelScaleY);
      int bottomPixel = (int)Math.ceil(bounds[3] * pixelScaleY);
      RenderSystem.enableScissor(
         leftPixel,
         mc.getWindow().getHeight() - bottomPixel,
         Math.max(0, rightPixel - leftPixel),
         Math.max(0, bottomPixel - topPixel)
      );
   }

   public void release() {
      boolean hadTarget = this.target != null;
      if (hadTarget) {
         this.target.destroyBuffers();
      }

      this.target = null;
      this.framebuffers.clear();
      this.opacities.clear();
      this.bounds.clear();
      this.targetWidth = 0;
      this.targetHeight = 0;
      if (hadTarget && mc.getMainRenderTarget() != null) {
         mc.getMainRenderTarget().bindWrite(true);
      }
   }

   public boolean begin(float opacity) {
      return this.begin(opacity, 0.0F, 0.0F, 0.0F, 0.0F);
   }
}
