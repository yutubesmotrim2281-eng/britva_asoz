package sg;

import britva.client.api.MinecraftAccess;
import britva.client.module.impl.render.ClientStyle;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.function.Consumer;
import org.joml.Matrix3x2f;

public final class UiBlurRenderer implements MinecraftAccess {
   private static com.mojang.blaze3d.pipeline.TextureTarget firstBlurTarget;
   private static com.mojang.blaze3d.pipeline.TextureTarget secondBlurTarget;
   private static com.mojang.blaze3d.pipeline.TextureTarget outputTarget;
   private static final sg.RoundedTextureTintMaterial roundedTextureMaterial = new sg.RoundedTextureTintMaterial();
   private static final sg.FourTapBlurMaterial blurMaterial = new sg.FourTapBlurMaterial();
   private static int targetWidth;
   private static int targetHeight;
   private static boolean forceRefresh = true;
   private static boolean blurReady;
   private static boolean blurRequested;
   private static boolean updatedThisFrame;
   private static long lastBlurUpdateNanos;
   private static long lastRefreshRequestNanos;
   private static final float FULLSCREEN_OPACITY_SCALE = 255.0F;
   private static final float FULLSCREEN_ALPHA_SCALE = 255.0F;
   private static final float FULLSCREEN_ALPHA_CUTOFF = 0.01F;
   private static final float ROUNDED_OPACITY_SCALE = 255.0F;
   private static final float FRAMEBUFFER_MASK_AA = 1.1F;
   private static final float ROUNDED_ALPHA_SCALE = 255.0F;
   private static final float ROUNDED_ALPHA_CUTOFF = 0.01F;
   private static final float SMOOTH_SHAPE_ALPHA_SCALE = 255.0F;
   private static final float SMOOTH_SHAPE_ALPHA_CUTOFF = 0.01F;
   private static final float BLUR_REQUEST_ALPHA_CUTOFF = 0.01F;
   private static final float SECOND_PASS_SCALE = 1.5F;

   public sg.UiBlurRenderer.Batch newBatch(
      float defaultWidth,
      float defaultHeight,
      float topLeftRadius,
      float bottomLeftRadius,
      float topRightRadius,
      float bottomRightRadius
   ) {
      return new sg.UiBlurRenderer.Batch(
         defaultWidth, defaultHeight, topLeftRadius, bottomLeftRadius, topRightRadius, bottomRightRadius
      );
   }

   private static void ensureBlurTargetsAndUpdate() {
      if (!updatedThisFrame) {
         float resolutionScale = ClientStyle.getBlurResolutionScale();
         int scaledWidth = Math.max((int)Math.floor(mc.getWindow().getWidth() * resolutionScale), 1);
         int scaledHeight = Math.max((int)Math.floor(mc.getWindow().getHeight() * resolutionScale), 1);
         if (firstBlurTarget == null || targetWidth != scaledWidth || targetHeight != scaledHeight) {
            resizeBlurTargets(scaledWidth, scaledHeight);
         }

         refreshBlurIfDue();
      }
   }

   private static int constantThree() {
      return 3;
   }

   private static void runBlurPasses() {
      float blurOffset = ClientStyle.getBlurStrength();
      RenderTarget mainTarget = mc.getMainRenderTarget();
      mainTarget.bindRead();
      blurPass(mainTarget.getColorTextureId(), firstBlurTarget, mainTarget.width, mainTarget.height, blurOffset, 1.0F);
      mainTarget.unbindRead();
      com.mojang.blaze3d.pipeline.TextureTarget[] pingPongTargets = new com.mojang.blaze3d.pipeline.TextureTarget[]{firstBlurTarget, secondBlurTarget};
      int passCount = ClientStyle.getBlurPasses();

      for (int firstPassIndex = 1; firstPassIndex < passCount; firstPassIndex++) {
         int destinationIndex = firstPassIndex % 2;
         blurPass(
            pingPongTargets[(destinationIndex + 1) % 2],
            pingPongTargets[destinationIndex],
            blurOffset,
            1.0F
         );
      }

      for (int secondPassIndex = 0; secondPassIndex < passCount; secondPassIndex++) {
         int sourceIndex = secondPassIndex % 2;
         blurPass(
            pingPongTargets[sourceIndex],
            pingPongTargets[(sourceIndex + 1) % 2],
            blurOffset,
            SECOND_PASS_SCALE
         );
      }

      outputTarget = secondBlurTarget;
      mainTarget.bindWrite(true);
   }

   private sg.UiBlurRenderer.Area transformedBounds(float x, float y, float width, float height) {
      if (!GuiTransform.isActive()) {
         return new sg.UiBlurRenderer.Area(x, y, width, height);
      }

      Matrix3x2f transform = GuiTransform.getMatrix();
      float transformedTopLeftX = x * transform.m00()
         + y * transform.m10()
         + transform.m20();
      float transformedTopLeftY = x * transform.m01()
         + y * transform.m11()
         + transform.m21();
      float transformedTopRightX = (x + width) * transform.m00()
         + y * transform.m10()
         + transform.m20();
      float transformedTopRightY = (x + width) * transform.m01()
         + y * transform.m11()
         + transform.m21();
      float transformedBottomRightX = (x + width) * transform.m00()
         + (y + height) * transform.m10()
         + transform.m20();
      float transformedBottomRightY = (x + width) * transform.m01()
         + (y + height) * transform.m11()
         + transform.m21();
      float transformedBottomLeftX = x * transform.m00()
         + (y + height) * transform.m10()
         + transform.m20();
      float transformedBottomLeftY = x * transform.m01()
         + (y + height) * transform.m11()
         + transform.m21();
      float left = Math.min(
         Math.min(transformedTopLeftX, transformedTopRightX), Math.min(transformedBottomRightX, transformedBottomLeftX)
      );
      float top = Math.min(
         Math.min(transformedTopLeftY, transformedTopRightY), Math.min(transformedBottomRightY, transformedBottomLeftY)
      );
      float right = Math.max(
         Math.max(transformedTopLeftX, transformedTopRightX), Math.max(transformedBottomRightX, transformedBottomLeftX)
      );
      float bottom = Math.max(
         Math.max(transformedTopLeftY, transformedTopRightY), Math.max(transformedBottomRightY, transformedBottomLeftY)
      );
      return new sg.UiBlurRenderer.Area(
         left,
         top,
         right - left,
         bottom - top
      );
   }

   public void drawRoundedBlur(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      int color
   ) {
      this.drawRoundedBlur(
         x,
         y,
         width,
         height,
         cornerRadius,
         cornerRadius,
         cornerRadius,
         cornerRadius,
         color
      );
   }

   private static void blurPass(
      com.mojang.blaze3d.pipeline.TextureTarget sourceTarget, com.mojang.blaze3d.pipeline.TextureTarget destinationTarget, float blurOffset, float sampleScale
   ) {
      blurPass(
         sourceTarget.getColorTextureId(),
         destinationTarget,
         sourceTarget.width,
         sourceTarget.height,
         blurOffset,
         sampleScale
      );
   }

   private void drawRoundedBlurInternal(
      float x,
      float y,
      float width,
      float height,
      float topLeftRadius,
      float bottomLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      int color,
      float textureColorPower
   ) {
      blurRequested = true;
      if (blurReady && blurTextureId() != 0) {
         sg.UiBlurRenderer.Area bounds = this.transformedBounds(
            x, y, width, height
         );
         int guiWidth = mc.getWindow().getGuiScaledWidth();
         int guiHeight = mc.getWindow().getGuiScaledHeight();
         float uLeft = bounds.x / guiWidth;
         float vBottom = (guiHeight - bounds.y - bounds.h)
            / guiHeight;
         float uRight = uLeft + bounds.w / guiWidth;
         float vTop = vBottom + bounds.h / guiHeight;
         sg.ShaderRenderers.getInstance()
            .getRoundedTextureTintRenderer()
            .draw(
               roundedTextureMaterial.configure(topLeftRadius, bottomLeftRadius, topRightRadius, bottomRightRadius, textureColorPower),
               x,
               y,
               width,
               height,
               color,
               blurTextureId(),
               uLeft,
               vTop,
               uRight,
               vBottom
            );
      }
   }

   public void requestPeriodicRefresh() {
      long nowNanos = System.nanoTime();
      long refreshIntervalNanos = ClientStyle.getBlurRefreshNanos();
      if (nowNanos - lastRefreshRequestNanos >= refreshIntervalNanos) {
         lastRefreshRequestNanos = nowNanos;
         blurRequested = true;
         forceRefresh = true;
      }
   }

   private static void destroyBlurTargets() {
      if (firstBlurTarget != null) {
         firstBlurTarget.destroyBuffers();
      }

      if (secondBlurTarget != null) {
         secondBlurTarget.destroyBuffers();
      }

      firstBlurTarget = null;
      secondBlurTarget = null;
      outputTarget = null;
      blurReady = false;
      updatedThisFrame = false;
      forceRefresh = true;
   }

   public static void beginFrame() {
      updatedThisFrame = false;
      if (blurRequested || !blurReady) {
         ensureBlurTargetsAndUpdate();
         blurRequested = false;
      }
   }

   public void drawRoundedBlur(
      float x,
      float y,
      float width,
      float height,
      float topLeftRadius,
      float bottomLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      int color,
      float textureColorPower
   ) {
      float alpha = (color >> 24 & 0xFF) / ROUNDED_ALPHA_SCALE;
      if (!(alpha <= ROUNDED_ALPHA_CUTOFF)) {
         this.drawRoundedBlurInternal(
            x,
            y,
            width,
            height,
            topLeftRadius,
            bottomLeftRadius,
            topRightRadius,
            bottomRightRadius,
            color,
            textureColorPower
         );
      }
   }

   public boolean isBlurReady() {
      return blurReady;
   }

   private static void refreshBlurIfDue() {
      long nowNanos = System.nanoTime();
      long refreshIntervalNanos = ClientStyle.getBlurRefreshNanos();
      if (forceRefresh || !blurReady || nowNanos - lastBlurUpdateNanos >= refreshIntervalNanos) {
         updatedThisFrame = true;
         forceRefresh = false;
         blurReady = false;
         lastBlurUpdateNanos = nowNanos;
         runBlurPasses();
         blurReady = blurTextureId() != 0;
      }
   }

   public void requestBlur(float alpha) {
      this.requestBlurIfVisible(alpha);
   }

   public void requestBlurIfVisible(float alpha) {
      if (!(alpha <= BLUR_REQUEST_ALPHA_CUTOFF)) {
         blurRequested = true;
      }
   }

   public sg.UiBlurRenderer.Batch newBatch(float defaultWidth, float defaultHeight, float cornerRadius) {
      return this.newBatch(
         defaultWidth, defaultHeight, cornerRadius, cornerRadius, cornerRadius, cornerRadius
      );
   }

   private static void clearTarget(com.mojang.blaze3d.pipeline.TextureTarget target) {
      target.bindWrite(true);
      GlStateManager._clearColor(0.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager._clear(16384);
   }

   private static void resizeBlurTargets(int width, int height) {
      destroyBlurTargets();
      firstBlurTarget = createBlurTarget(width, height);
      secondBlurTarget = createBlurTarget(width, height);
      outputTarget = secondBlurTarget;
      targetWidth = width;
      targetHeight = height;
   }

   private static com.mojang.blaze3d.pipeline.TextureTarget createBlurTarget(int width, int height) {
      com.mojang.blaze3d.pipeline.TextureTarget target = new com.mojang.blaze3d.pipeline.TextureTarget(width, height, false);
      target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
      target.setFilterMode(9729);
      return target;
   }

   public void drawRoundedBlurOpacity(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      float opacity
   ) {
      this.drawRoundedBlurOpacity(
         x,
         y,
         width,
         height,
         cornerRadius,
         cornerRadius,
         cornerRadius,
         cornerRadius,
         opacity
      );
   }

   public void drawRoundedRectangles(float cornerRadius, Consumer<sg.RoundedRectBatch.Rects> drawRectangles) {
      blurRequested = true;
      if (blurReady && blurTextureId() != 0 && drawRectangles != null) {
         float framebufferWidth = mc.getWindow().getWidth();
         float framebufferHeight = mc.getWindow().getHeight();
         sg.ShaderRenderers.getInstance()
            .getRoundedFramebufferRenderer()
            .drawBatch(
               new sg.RoundedFramebufferMaterial(cornerRadius, FRAMEBUFFER_MASK_AA, framebufferWidth, framebufferHeight),
               -1,
               blurTextureId(),
               quads -> drawRectangles.accept(
                  (x, y, width, height, color) -> sg.RoundedRectBatch.emitEdgeDistanceRect(
                     quads,
                     x,
                     y,
                     width,
                     height,
                     color
                  )
               )
            );
      }
   }

   public void drawRoundedBlurOpacity(
      float x,
      float y,
      float width,
      float height,
      float topLeftRadius,
      float bottomLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      float opacity
   ) {
      this.drawRoundedBlur(
         x,
         y,
         width,
         height,
         topLeftRadius,
         bottomLeftRadius,
         topRightRadius,
         bottomRightRadius,
         ColorUtils.argb(255, 255, 255, Math.round(ROUNDED_OPACITY_SCALE * opacity))
      );
   }

   public void drawFullscreenBlur(int color) {
      float alpha = (color >> 24 & 0xFF) / FULLSCREEN_ALPHA_SCALE;
      if (!(alpha <= FULLSCREEN_ALPHA_CUTOFF)) {
         blurRequested = true;
         if (blurReady) {
            int guiWidth = mc.getWindow().getGuiScaledWidth();
            int guiHeight = mc.getWindow().getGuiScaledHeight();
            sg.ShaderGuiDrawing.Texture.draw(blurTextureId(), 0.0F, 0.0F, guiWidth, guiHeight, color, 0.0F, 1.0F, 1.0F, 0.0F);
         }
      }
   }

   public void drawRoundedBlur(
      float x,
      float y,
      float width,
      float height,
      float topLeftRadius,
      float bottomLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      int color
   ) {
      this.drawRoundedBlur(
         x,
         y,
         width,
         height,
         topLeftRadius,
         bottomLeftRadius,
         topRightRadius,
         bottomRightRadius,
         color,
         1.0F
      );
   }

   private static void blurPass(
      int sourceTextureId,
      com.mojang.blaze3d.pipeline.TextureTarget destinationTarget,
      int sourceWidth,
      int sourceHeight,
      float blurOffset,
      float sampleScale
   ) {
      float texelX = sourceWidth > 0 ? 1.0F / sourceWidth : 0.0F;
      float texelY = sourceHeight > 0 ? 1.0F / sourceHeight : 0.0F;
      clearTarget(destinationTarget);
      sg.ShaderRenderers.getInstance()
         .getFourTapBlurRenderer()
         .drawFullscreen(
            blurMaterial.configure(texelX, texelY, blurOffset, sampleScale),
            -1,
            sourceTextureId,
            destinationTarget.width,
            destinationTarget.height,
            0.0F,
            1.0F,
            1.0F,
            0.0F
         );
   }

   private static int blurTextureId() {
      return outputTarget == null ? 0 : outputTarget.getColorTextureId();
   }

   public void drawSmoothShapeBlur(
      float x,
      float y,
      float width,
      float height,
      float joinRadius,
      int color,
      float textureColorPower,
      sg.ShaderGuiDrawing.SmoothShape.Part... parts
   ) {
      float alpha = (color >> 24 & 0xFF) / SMOOTH_SHAPE_ALPHA_SCALE;
      if (!(alpha <= SMOOTH_SHAPE_ALPHA_CUTOFF)) {
         blurRequested = true;
         if (blurReady && blurTextureId() != 0) {
            sg.UiBlurRenderer.Area bounds = this.transformedBounds(
               x, y, width, height
            );
            int guiWidth = mc.getWindow().getGuiScaledWidth();
            int guiHeight = mc.getWindow().getGuiScaledHeight();
            float uLeft = bounds.x / guiWidth;
            float vBottom = (guiHeight - bounds.y - bounds.h)
               / guiHeight;
            sg.ShaderGuiDrawing.SmoothShape.drawTextured(
               blurTextureId(),
               x,
               y,
               width,
               height,
               joinRadius,
               color,
               textureColorPower,
               uLeft,
               vBottom + bounds.h / guiHeight,
               uLeft + bounds.w / guiWidth,
               vBottom,
               parts
            );
         }
      }
   }

   public void drawRoundedBlur(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      int color,
      float textureColorPower
   ) {
      this.drawRoundedBlur(
         x,
         y,
         width,
         height,
         cornerRadius,
         cornerRadius,
         cornerRadius,
         cornerRadius,
         color,
         textureColorPower
      );
   }

   public void close() {
      destroyBlurTargets();
   }

   public void drawFullscreenBlurOpacity(float opacity) {
      this.drawFullscreenBlur(ColorUtils.argb(255, 255, 255, Math.round(FULLSCREEN_OPACITY_SCALE * opacity)));
   }

   private record Area(float x, float y, float w, float h) {
   }

   public final class Batch {
      private final float defaultWidth;
      private final float defaultHeight;
      private final float defaultTopLeftRadius;
      private final float defaultBottomLeftRadius;
      private final float defaultTopRightRadius;
      private final float defaultBottomRightRadius;
      private float[] rectangles = new float[128];
      private int[] colors = new int[32];
      private int rectangleCount;
      private static final float OPACITY_SCALE = 255.0F;

      public void addOpacityRect(float x, float y, float opacity) {
         this.addRect(x, y, ColorUtils.argb(255, 255, 255, Math.round(OPACITY_SCALE * opacity)));
      }

      public void render() {
         if (this.rectangleCount != 0) {
            sg.UiBlurRenderer.blurRequested = true;
            if (sg.UiBlurRenderer.blurReady) {
               if (this.usesDefaultGeometry()) {
                  this.renderUniformGeometry();
               } else {
                  this.renderIndividualRectangles();
               }
            }
         }
      }

      private void renderUniformGeometry() {
         int guiWidth = MinecraftAccess.mc.getWindow().getGuiScaledWidth();
         int guiHeight = MinecraftAccess.mc.getWindow().getGuiScaledHeight();
         int rectangleStride = 8;
         sg.ShaderRenderers.getInstance()
            .getRoundedTextureTintRenderer()
            .drawBatch(
               sg.UiBlurRenderer.roundedTextureMaterial.configure(this.defaultTopLeftRadius, this.defaultBottomLeftRadius, this.defaultTopRightRadius, this.defaultBottomRightRadius, 1.0F),
               -1,
               sg.UiBlurRenderer.blurTextureId(),
               this.defaultWidth,
               this.defaultHeight,
               quads -> {
                  for (int rectangleIndex = 0; rectangleIndex < this.rectangleCount; rectangleIndex++) {
                     int rectangleOffset = rectangleIndex * rectangleStride;
                     sg.UiBlurRenderer.Area bounds = sg.UiBlurRenderer.this.transformedBounds(
                        this.rectangles[rectangleOffset], this.rectangles[rectangleOffset + 1], this.defaultWidth, this.defaultHeight
                     );
                     float uLeft = bounds.x / guiWidth;
                     float vBottom = (guiHeight - bounds.y - bounds.h)
                        / guiHeight;
                     quads.emitUnsnappedRect(
                        this.rectangles[rectangleOffset],
                        this.rectangles[rectangleOffset + 1],
                        this.defaultWidth,
                        this.defaultHeight,
                        uLeft,
                        vBottom + bounds.h / guiHeight,
                        uLeft + bounds.w / guiWidth,
                        vBottom,
                        this.colors[rectangleIndex]
                     );
                  }
               }
            );
      }

      public void addWhiteRect(float x, float y) {
         this.addRect(x, y, -1);
      }

      private Batch(
         float defaultWidth,
         float defaultHeight,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius
      ) {
         this.defaultWidth = defaultWidth;
         this.defaultHeight = defaultHeight;
         this.defaultTopLeftRadius = topLeftRadius;
         this.defaultBottomLeftRadius = bottomLeftRadius;
         this.defaultTopRightRadius = topRightRadius;
         this.defaultBottomRightRadius = bottomRightRadius;
      }

      public void addRoundedRect(
         float x,
         float y,
         float width,
         float height,
         float cornerRadius,
         int color
      ) {
         this.addRoundedRect(
            x,
            y,
            width,
            height,
            cornerRadius,
            cornerRadius,
            cornerRadius,
            cornerRadius,
            color
         );
      }

      public void addRect(float x, float y, int color) {
         this.addRoundedRect(x, y, this.defaultWidth, this.defaultHeight, this.defaultTopLeftRadius, this.defaultBottomLeftRadius, this.defaultTopRightRadius, this.defaultBottomRightRadius, color);
      }

      private void grow() {
         float[] grownRectangles = new float[this.rectangles.length * 2];
         int[] grownColors = new int[this.colors.length * 2];
         System.arraycopy(this.rectangles, 0, grownRectangles, 0, this.rectangles.length);
         System.arraycopy(this.colors, 0, grownColors, 0, this.colors.length);
         this.rectangles = grownRectangles;
         this.colors = grownColors;
      }

      public void addRoundedRect(
         float x,
         float y,
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         int color
      ) {
         int rectangleStride = 8;
         if (this.rectangleCount * rectangleStride + rectangleStride > this.rectangles.length) {
            this.grow();
         }

         int rectangleOffset = this.rectangleCount * rectangleStride;
         this.rectangles[rectangleOffset] = x;
         this.rectangles[rectangleOffset + 1] = y;
         this.rectangles[rectangleOffset + 2] = width;
         this.rectangles[rectangleOffset + 3] = height;
         this.rectangles[rectangleOffset + 4] = topLeftRadius;
         this.rectangles[rectangleOffset + 5] = bottomLeftRadius;
         this.rectangles[rectangleOffset + 6] = topRightRadius;
         this.rectangles[rectangleOffset + 7] = bottomRightRadius;
         this.colors[this.rectangleCount++] = color;
      }

      private boolean usesDefaultGeometry() {
         int rectangleStride = 8;

         for (int rectangleIndex = 0; rectangleIndex < this.rectangleCount; rectangleIndex++) {
            int rectangleOffset = rectangleIndex * rectangleStride;
            if (this.rectangles[rectangleOffset + 2] != this.defaultWidth
               || this.rectangles[rectangleOffset + 3] != this.defaultHeight
               || this.rectangles[rectangleOffset + 4] != this.defaultTopLeftRadius
               || this.rectangles[rectangleOffset + 5] != this.defaultBottomLeftRadius
               || this.rectangles[rectangleOffset + 6] != this.defaultTopRightRadius
               || this.rectangles[rectangleOffset + 7] != this.defaultBottomRightRadius) {
               return false;
            }
         }

         return true;
      }

      private void renderIndividualRectangles() {
         int rectangleStride = 8;

         for (int rectangleIndex = 0; rectangleIndex < this.rectangleCount; rectangleIndex++) {
            int rectangleOffset = rectangleIndex * rectangleStride;
            sg.UiBlurRenderer.this.drawRoundedBlurInternal(
               this.rectangles[rectangleOffset],
               this.rectangles[rectangleOffset + 1],
               this.rectangles[rectangleOffset + 2],
               this.rectangles[rectangleOffset + 3],
               this.rectangles[rectangleOffset + 4],
               this.rectangles[rectangleOffset + 5],
               this.rectangles[rectangleOffset + 6],
               this.rectangles[rectangleOffset + 7],
               this.colors[rectangleIndex],
               1.0F
            );
         }
      }
   }
}
