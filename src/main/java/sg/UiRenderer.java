package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.slf4j.Logger;

public final class UiRenderer {
   public static final String DEFAULT_FONT_NAME = "inter_18pt_semibold";
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final sg.MsdfFontAtlas defaultFont = new sg.MsdfFontAtlas(sg.UiRenderer.DEFAULT_FONT_RESOURCE);
   private static final sg.MsdfFontAtlas iconAtlas = new sg.MsdfFontAtlas(sg.UiRenderer.ICON_ATLAS_RESOURCE);
   private static sg.InstancedQuadBuffer shapeBatch;
   private static sg.InstancedGlyphBuffer textBatch;
   private static sg.InstancedGlyphBuffer iconBatch;
   private static sg.UiShaderProgram shapeShader;
   private static sg.UiShaderProgram extendedShapeShader;
   private static sg.UiShaderProgram glyphShader;
   private static boolean initializationFailed;
   private static float guiWidth;
   private static float guiHeight;
   private static float textOutlineWidth;
   private static int textOutlineColor;
   private static float pixelScale = 1.0F;
   private static final float UNUSED_TWO_POINT_TWO = 2.2F;
   private static final float UNUSED_ZERO_POINT_SEVEN_FOUR = 0.74F;
   private static final float UNUSED_ZERO_POINT_ZERO_SIX = 0.06F;
   private static final float UNUSED_NINETEEN_TWENTY = 1920.0F;
   private static final float UNUSED_TEN_EIGHTY = 1080.0F;
   private static final float UNUSED_ZERO_POINT_SIX_TWO = 0.62F;
   private static final float UNUSED_TWO_POINT_FOUR = 2.4F;
   private static float panelShade = sg.UiRenderer.INITIAL_PANEL_SHADE;
   private static GuiGraphics currentGui;
   private static boolean vanillaDrawPending;
   private static boolean flushing;
   private static float globalAlpha = 1.0F;
   private static float imageBlur;
   static float yOffset;
   private static float defaultBlur;
   public static int renderSkipFlags;
   public static final int UNUSED_FLAG_ONE = 1;
   public static final int UNUSED_FLAG_TWO = 2;
   public static final int SKIP_GLASS = 4;
   public static final int SKIP_IMAGES = 8;
   public static final int SKIP_SHAPES = 16;
   public static final int SKIP_TEXT = 32;
   public static final int SKIP_ICONS = 64;
   public static final int SKIP_GLOW = 128;
   public static final int SKIP_PANELS = 256;
   public static final int SKIP_CONTOURS = 512;
   public static final int PASS_COUNT = 7;
   private static final int[] isolatedPassLimits = new int[7];
   private static final float SHAPE_GLOW_CUTOFF = 0.004F;
   private static final int GLOBAL_ALPHA_RGB_MASK = 16777215;
   private static final float REFERENCE_WIDTH = 1920.0F;
   private static final float REFERENCE_HEIGHT = 1080.0F;
   private static final float MIN_RESOLUTION_SCALE = 0.62F;
   private static final float MAX_RESOLUTION_SCALE = 2.4F;
   private static final String SHADER_INITIALIZATION_ERROR_LOG = "Интерфейсные шейдеры не собрались";
   private static final float GUI_PANEL_SHADE_DEFAULT = 0.5F;
   private static final float BATCH_PANEL_SHADE_DEFAULT = 0.5F;
   private static final String FULL_PANEL_PROFILE = "подложка меню";
   private static final String FULL_GLASS_PROFILE = "стекло";
   private static final String FULL_IMAGE_PROFILE = "картинки";
   private static final String FULL_SHAPE_PROFILE = "фигуры";
   private static final String FULL_CONTOUR_PROFILE = "линза";
   private static final String FULL_TEXT_PROFILE = "текст";
   private static final String FULL_ICON_PROFILE = "значки";
   private static final String FULL_SIMPLE_PROFILE = "простой";
   private static final String PARTIAL_PANEL_PROFILE = "подложка меню";
   private static final String PARTIAL_GLASS_PROFILE = "стекло";
   private static final String PARTIAL_IMAGE_PROFILE = "картинки";
   private static final String PARTIAL_SHAPE_PROFILE = "фигуры";
   private static final String PARTIAL_CONTOUR_PROFILE = "линза";
   private static final String PARTIAL_TEXT_PROFILE = "текст";
   private static final String PARTIAL_ICON_PROFILE = "значки";
   private static final String PARTIAL_SIMPLE_PROFILE = "простой";
   private static final float TAU = (float) (Math.PI * 2);
   private static final float FIXED_SHADE_OPACITY_BIAS = 0.06F;
   private static final float FIXED_PANEL_SHADE = 0.74F;
   private static final float PANEL_ALPHA_SCALE = 255.0F;
   private static final int PANEL_WHITE_RGB = 16777215;
   private static final float PANEL_BLUR_LOD = 2.2F;
   private static final float PANEL_BLUR_SPREAD = 2.2F;
   private static final int PANEL_OUTLINE_RGB_MASK = 16777215;
   private static final float DRAW_MISSING_GLYPH_ADVANCE_FACTOR = 0.5F;
   private static final float TEXT_GLOW_CUTOFF = 0.004F;
   private static final float ICON_GLOW_CUTOFF = 0.004F;
   private static final float MEASURE_MISSING_GLYPH_ADVANCE_FACTOR = 0.5F;
   private static final String DEFAULT_FONT_RESOURCE = "inter_18pt_semibold";
   private static final String ICON_ATLAS_RESOURCE = "atlas";
   private static final float INITIAL_PANEL_SHADE = 0.5F;

   public static void flush() {
      if (ensureInitialized()) {
         flushAllPasses();
      }
   }

   public static void drawRoundedRect(
      float x,
      float y,
      float width,
      float height,
      float radius,
      int color
   ) {
      drawRoundedRect(
         x,
         y,
         width,
         height,
         radius,
         radius,
         radius,
         radius,
         color,
         color,
         color,
         color
      );
   }

   private static int passLimit(int[] passLimits, int passIndex, int pendingCount) {
      return passLimits == null ? pendingCount : Math.min(passLimits[passIndex], pendingCount);
   }

   public static void clearClip(GuiGraphics gui) {
      if (sg.UiShaderClip.isEnabled()) {
         setClip(gui, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      }
   }

   public static void setContourMasks(float[] masks, int count) {
      sg.ContourDashRenderQueue.setMasks(masks, count);
   }

   public static boolean hasScenePanelTexture() {
      return sg.SceneBlurPanelBatch.sceneTextureId() != 0;
   }

   public static void drawScenePanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      int tintArgb,
      float lod,
      float spread
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         sg.SceneBlurPanelBatch.enqueue(
            x,
            y,
            x + width,
            y + height,
            radius,
            radius,
            radius,
            radius,
            tintArgb,
            lod,
            spread,
            0.0F,
            1.0F,
            0.0F
         );
      }
   }

   public static boolean hasPendingDraws() {
      return shapeBatch != null
         && (
            shapeBatch.instanceCount() > 0
               || textBatch.instanceCount() > 0
               || iconBatch.instanceCount() > 0
               || sg.SceneBlurPanelBatch.hasPending()
               || sg.LiquidGlassRenderer.hasQueuedRectangles()
               || sg.RoundedImageBatch.hasPending()
               || sg.ContourDashRenderQueue.hasEntries()
         );
   }

   public static void flushGuiPasses(GuiGraphics gui, int[] passLimits) {
      if (ensureInitialized()) {
         flushing = true;
         gui.flush();
         vanillaDrawPending = false;
         flushPasses(passLimits);
         flushing = false;
      }
   }

   public static float resolutionScale() {
      Window window = Minecraft.getInstance().getWindow();
      double guiScale = window.getGuiScale();
      if (!(guiScale <= 0.0) && window.getWidth() > 0 && window.getHeight() > 0) {
         float resolutionScale = Math.min(window.getWidth() / REFERENCE_WIDTH, window.getHeight() / REFERENCE_HEIGHT);
         return Math.max(MIN_RESOLUTION_SCALE, Math.min(MAX_RESOLUTION_SCALE, resolutionScale)) / (float)guiScale;
      } else {
         return guiScale <= 0.0 ? 1.0F : 1.0F / (float)guiScale;
      }
   }

   public static void configureGlow(int framebuffer, int width, int height) {
      sg.UiGlowRenderer.setTarget(framebuffer, width, height);
   }

   public static void drawContour(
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
      flushPendingVanilla();
      if (ensureInitialized()) {
         sg.ContourDashRenderQueue.appendContour(
            sourceSegments,
            count,
            lineWidth,
            dashLength,
            gapLength,
            phase,
            color,
            mode,
            lensStrength,
            chromaticSplit,
            edgeBend,
            extraRadius,
            shadowStrength,
            tintOrGlowStrength,
            highlightStrength,
            alpha
         );
      }
   }

   public static void drawBlurredRoundedRect(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float blurRadius,
      int color
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         float scaledRadius = radius * pixelScale;
         int effectiveColor = applyGlobalAlpha(color);
         shapeBatch.setBlurRadius(Math.max(defaultBlur, blurRadius));
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            0.0F,
            1.0F,
            sg.UiShapeType.RECTANGLE,
            effectiveColor,
            effectiveColor,
            effectiveColor,
            effectiveColor
         );
         shapeBatch.setBlurRadius(defaultBlur);
      }
   }

   public static void afterVanillaFlush(GuiGraphics gui) {
      if (currentGui != null && currentGui == gui && !flushing) {
         vanillaDrawPending = false;
         if (hasPendingDraws()) {
            flushGui(gui);
         }
      }
   }

   public static void setGlowStrength(float strength) {
      sg.UiGlowRenderer.setStrength(strength);
   }

   public static void drawRoundedStroke(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      float thickness,
      int color
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            scaledRadii(radii),
            thickness,
            1.0F,
            sg.UiShapeType.STROKE,
            applyGlobalAlpha(color),
            applyGlobalAlpha(color),
            applyGlobalAlpha(color),
            applyGlobalAlpha(color)
         );
      }
   }

   public static void drawFixedShadePanel(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      float opacity,
      float whiteTintOpacity,
      int outlineColor
   ) {
      float previousImageBlur = imageBlur;
      setImageBlur(0.0F);
      drawPanelWithShade(
         x,
         y,
         width,
         height,
         radii,
         opacity,
         whiteTintOpacity + FIXED_SHADE_OPACITY_BIAS,
         outlineColor,
         FIXED_PANEL_SHADE
      );
      setImageBlur(previousImageBlur);
   }

   public static void drawText(
      String text,
      float x,
      float y,
      float fontSize,
      int color,
      float fontWeight,
      float letterSpacing
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && text != null && !text.isEmpty()) {
         float fontScale = fontSize / defaultFont.fontSize();
         float glyphWeight = fontWeight * defaultFont.fontSize() / Math.max(1.0F, defaultFont.distanceRange());
         float penX = x;
         float penY = y;
         int charIndex = 0;

         while (charIndex < text.length()) {
            int codePoint = text.codePointAt(charIndex);
            int charCount = Character.charCount(codePoint);
            if (codePoint == 10) {
               penX = x;
               penY += defaultFont.lineHeight() * fontScale;
               charIndex += charCount;
            } else {
               sg.MsdfGlyphMetrics glyph = defaultFont.glyph(codePoint);
               if (glyph == null) {
                  sg.MsdfGlyphMetrics fallbackGlyph = defaultFont.glyph(63);
                  penX += fallbackGlyph == null
                     ? fontSize * DRAW_MISSING_GLYPH_ADVANCE_FACTOR
                     : fallbackGlyph.advance * fontScale;
                  charIndex += charCount;
               } else {
                  if (glyph.width > 0.0F && glyph.height > 0.0F) {
                     textBatch.appendGlyph(
                        defaultFont,
                        penX + glyph.offsetX * fontScale,
                        penY + glyph.offsetY * fontScale,
                        glyph.width * fontScale,
                        glyph.height * fontScale,
                        glyph.u0,
                        glyph.v0,
                        glyph.u1,
                        glyph.v1,
                        0.0F,
                        0.0F,
                        0.0F,
                        applyGlobalAlpha(color),
                        glyphWeight
                     );
                     if (sg.UiGlowRenderer.strength() > TEXT_GLOW_CUTOFF && sg.UiGlowRenderer.isAvailable()) {
                        sg.UiGlowRenderer.appendGlyph(
                           defaultFont,
                           penX + glyph.offsetX * fontScale,
                           penY + glyph.offsetY * fontScale,
                           glyph.width * fontScale,
                           glyph.height * fontScale,
                           glyph.u0,
                           glyph.v0,
                           glyph.u1,
                           glyph.v1,
                           applyGlobalAlpha(color),
                           glyphWeight
                        );
                     }
                  }

                  penX += glyph.advance * fontScale + letterSpacing;
                  charIndex += charCount;
               }
            }
         }
      }
   }

   public static boolean beginFrame(float width, float height) {
      if (!beginOffscreenBatches(width, height)) {
         return false;
      }

      sg.RoundedImageBatch.clear();
      sg.UiShaderClip.set(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      setImageBlur(0.0F);
      yOffset = 0.0F;
      return true;
   }

   public static void drawImageRegion(
      int textureId,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha,
      float minU,
      float minV,
      float maxU,
      float maxV,
      boolean nearestFilter
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         sg.RoundedImageBatch.enqueue(
            textureId,
            x,
            y,
            x + width,
            y + height,
            radius,
            alpha * globalAlpha,
            width / height,
            minU,
            minV,
            maxU,
            maxV,
            nearestFilter
         );
      }
   }

   private static void flushPasses(int[] passLimits) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      GlStateManager._disableCull();
      sg.UiShaderProgram.beginBatch();

      try {
         sg.GpuPassProfiler.mark(PARTIAL_PANEL_PROFILE);
         int panelCount = passLimit(passLimits, 0, sg.SceneBlurPanelBatch.pendingCount());
         if ((renderSkipFlags & 256) == 0) {
            sg.SceneBlurPanelBatch.renderPrefix(guiWidth, guiHeight, panelCount);
         } else {
            sg.SceneBlurPanelBatch.discardPrefix(panelCount);
         }

         sg.GpuPassProfiler.mark(PARTIAL_GLASS_PROFILE);
         int glassCount = passLimit(passLimits, 1, sg.LiquidGlassRenderer.queuedRectangleCount());
         if ((renderSkipFlags & 4) == 0) {
            sg.LiquidGlassRenderer.flushCount(guiWidth, guiHeight, glassCount);
         } else {
            sg.LiquidGlassRenderer.removeQueuedPrefix(glassCount);
         }

         sg.GpuPassProfiler.mark(PARTIAL_IMAGE_PROFILE);
         int imageCount = passLimit(passLimits, 2, sg.RoundedImageBatch.pendingCount());
         if ((renderSkipFlags & 8) == 0) {
            sg.RoundedImageBatch.renderPrefix(guiWidth, guiHeight, imageCount);
         } else {
            sg.RoundedImageBatch.discardPrefix(imageCount);
         }

         sg.GpuPassProfiler.mark(PARTIAL_SHAPE_PROFILE);
         int shapeCount = passLimit(passLimits, 3, shapeBatch.instanceCount());
         if ((renderSkipFlags & 16) == 0) {
            shapeBatch.draw(shapeShader, extendedShapeShader, guiWidth, guiHeight, shapeCount);
         } else {
            shapeBatch.consume(shapeCount);
         }

         sg.GpuPassProfiler.mark(PARTIAL_CONTOUR_PROFILE);
         int contourCount = passLimit(passLimits, 4, sg.ContourDashRenderQueue.entryCount());
         if ((renderSkipFlags & 512) == 0) {
            sg.ContourDashRenderQueue.render(guiWidth, guiHeight, contourCount);
         } else {
            sg.ContourDashRenderQueue.discard(contourCount);
         }

         sg.GpuPassProfiler.mark(PARTIAL_TEXT_PROFILE);
         int textCount = passLimit(passLimits, 5, textBatch.instanceCount());
         if ((renderSkipFlags & 32) == 0) {
            textBatch.render(glyphShader, guiWidth, guiHeight, textOutlineWidth, textOutlineColor, textCount);
         } else {
            textBatch.consume(textCount);
         }

         sg.GpuPassProfiler.mark(PARTIAL_ICON_PROFILE);
         int iconCount = passLimit(passLimits, 6, iconBatch.instanceCount());
         if ((renderSkipFlags & 64) == 0) {
            iconBatch.render(glyphShader, guiWidth, guiHeight, 0.0F, 0, iconCount);
         } else {
            iconBatch.consume(iconCount);
         }

         sg.GpuPassProfiler.mark(PARTIAL_SIMPLE_PROFILE);
      } finally {
         sg.UiShaderProgram.endBatch();
      }

      GlStateManager._enableCull();
      RenderSystem.enableDepthTest();
      GlStateManager._depthFunc(515);
   }

   public static void drawContour(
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
      flushPendingVanilla();
      if (ensureInitialized()) {
         sg.ContourDashRenderQueue.appendLoops(
            sourceSegments,
            count,
            sourceLoops,
            loopCount,
            lineWidth,
            dashFraction,
            glowAlpha,
            glowRadius,
            darkAlpha,
            distortionBand,
            lensStrength,
            chromaticSplit,
            color,
            alpha
         );
      }
   }

   public static void drawImage(
      int textureId,
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      float alpha,
      float imageAspect
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         sg.RoundedImageBatch.enqueue(
            textureId,
            x,
            y,
            x + width,
            y + height,
            radii,
            alpha * globalAlpha,
            imageAspect
         );
      }
   }

   public static void drawCenteredText(
      String text, float centerX, float y, float fontSize, int color
   ) {
      drawText(
         text,
         centerX - textWidth(text, fontSize) / 2.0F,
         y,
         fontSize,
         color
      );
   }

   public static void setGlowColor(int color) {
      sg.UiGlowRenderer.setTintColor(color);
   }

   public static void drawRoundedRect(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      int color
   ) {
      drawRoundedRect(
         x,
         y,
         width,
         height,
         radii,
         color,
         color,
         color,
         color
      );
   }

   public static void setClip(
      GuiGraphics gui,
      float left,
      float top,
      float right,
      float bottom,
      float topFeather,
      float bottomFeather
   ) {
      if (ensureInitialized()) {
         if (hasPendingDraws()) {
            flushGui(gui);
         }

         sg.UiShaderClip.set(
            left, top, right, bottom, topFeather, bottomFeather
         );
      }
   }

   public static void renderGuiBatches(GuiGraphics gui) {
      if (ensureInitialized()) {
         gui.flush();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         GlStateManager._disableCull();
         sg.UiShaderProgram.beginBatch();

         try {
            sg.GpuPassProfiler.mark(FULL_PANEL_PROFILE);
            if ((renderSkipFlags & 256) == 0) {
               sg.SceneBlurPanelBatch.render(guiWidth, guiHeight);
            }

            sg.GpuPassProfiler.mark(FULL_GLASS_PROFILE);
            if ((renderSkipFlags & 4) == 0) {
               sg.LiquidGlassRenderer.flush(guiWidth, guiHeight);
            }

            sg.GpuPassProfiler.mark(FULL_IMAGE_PROFILE);
            if ((renderSkipFlags & 8) == 0) {
               sg.RoundedImageBatch.render(guiWidth, guiHeight);
            }

            sg.GpuPassProfiler.mark(FULL_SHAPE_PROFILE);
            if ((renderSkipFlags & 16) == 0) {
               shapeBatch.draw(shapeShader, extendedShapeShader, guiWidth, guiHeight);
            }

            sg.GpuPassProfiler.mark(FULL_CONTOUR_PROFILE);
            if ((renderSkipFlags & 512) == 0) {
               sg.ContourDashRenderQueue.renderAll(guiWidth, guiHeight);
            }

            sg.GpuPassProfiler.mark(FULL_TEXT_PROFILE);
            if ((renderSkipFlags & 32) == 0) {
               textBatch.render(glyphShader, guiWidth, guiHeight, textOutlineWidth, textOutlineColor);
            }

            sg.GpuPassProfiler.mark(FULL_ICON_PROFILE);
            if ((renderSkipFlags & 64) == 0) {
               iconBatch.render(glyphShader, guiWidth, guiHeight, 0.0F, 0);
            }

            sg.GpuPassProfiler.mark(FULL_SIMPLE_PROFILE);
         } finally {
            sg.UiShaderProgram.endBatch();
         }

         GlStateManager._enableCull();
         RenderSystem.enableDepthTest();
         GlStateManager._depthFunc(515);
         textOutlineWidth = 0.0F;
         textOutlineColor = 0;
      }
   }

   public static float textWidth(String text, float fontSize, float letterSpacing) {
      return text != null && !text.isEmpty()
         ? textWidth(text, fontSize)
            + letterSpacing * (text.codePointCount(0, text.length()) - 1)
         : 0.0F;
   }

   public static void drawSquircle(
      float x,
      float y,
      float width,
      float height,
      float radius,
      int topLeftColor,
      int bottomLeftColor,
      int topRightColor,
      int bottomRightColor
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         float scaledRadius = radius * pixelScale;
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            0.0F,
            1.0F,
            sg.UiShapeType.SQUIRCLE,
            applyGlobalAlpha(topLeftColor),
            applyGlobalAlpha(bottomLeftColor),
            applyGlobalAlpha(topRightColor),
            applyGlobalAlpha(bottomRightColor)
         );
      }
   }

   public static void resetGuiBatches(GuiGraphics gui) {
      if (ensureInitialized()) {
         gui.flush();
         guiWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
         guiHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
         pixelScale = (float)Minecraft.getInstance().getWindow().getGuiScale();
         panelShade = BATCH_PANEL_SHADE_DEFAULT;
         shapeBatch.clear();
         textBatch.clear();
         iconBatch.clear();
         sg.RoundedImageBatch.clear();
         sg.SceneBlurPanelBatch.beginReuseFrame();
         sg.LiquidGlassRenderer.clearQueue();
         setDefaultBlur(0.0F);
         sg.UiGlowRenderer.clear();
         sg.UiGlowRenderer.setStrength(0.0F);
         sg.ContourDashRenderQueue.reset();
      }
   }

   private static int applyGlobalAlpha(int color) {
      return globalAlpha >= 1.0F ? color : (int)((color >>> 24) * globalAlpha) << 24 | color & GLOBAL_ALPHA_RGB_MASK;
   }

   public static void beforeVanillaDraw(GuiGraphics gui) {
      if (currentGui != null && currentGui == gui && !flushing) {
         if (hasPendingDraws()) {
            flushGui(gui);
         }

         vanillaDrawPending = true;
      }
   }

   private static void flushPendingVanilla() {
      if (currentGui != null && vanillaDrawPending && !flushing) {
         flushing = true;
         currentGui.flush();
         flushing = false;
         vanillaDrawPending = false;
      }
   }

   public static void setImageBlur(float blur) {
      imageBlur = Math.max(0.0F, blur);
   }

   public static void drawInsetStroke(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float thickness,
      int color
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         float scaledRadius = radius * pixelScale;
         int effectiveColor = applyGlobalAlpha(color);
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            thickness,
            1.0F,
            sg.UiShapeType.INSET_STROKE,
            effectiveColor,
            effectiveColor,
            effectiveColor,
            effectiveColor
         );
      }
   }

   public static boolean hasGuiContext() {
      return currentGui != null;
   }

   private static void drawPanelWithShade(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      float opacity,
      float whiteTintOpacity,
      int outlineColor,
      float shade
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && !(width <= 0.0F) && !(height <= 0.0F) && !(opacity <= 0.0F)) {
         sg.SceneBlurPanelBatch.setNextShade(shade);
         sg.SceneBlurPanelBatch.setNextOpacity(opacity);
         int panelTintColor = (int)(PANEL_ALPHA_SCALE * Math.max(0.0F, Math.min(1.0F, whiteTintOpacity))) << 24 | PANEL_WHITE_RGB;
         sg.SceneBlurPanelBatch.enqueue(
            x,
            y,
            x + width,
            y + height,
            radii,
            panelTintColor,
            PANEL_BLUR_LOD,
            PANEL_BLUR_SPREAD,
            0.0F,
            1.0F,
            0.0F
         );
         int outlineAlpha = (int)((outlineColor >>> 24) * Math.max(0.0F, Math.min(1.0F, opacity)));
         drawInsetStroke(
            x,
            y,
            width,
            height,
            radii,
            1.0F,
            outlineAlpha << 24 | outlineColor & PANEL_OUTLINE_RGB_MASK
         );
      }
   }

   public static float glowStrength() {
      return sg.UiGlowRenderer.strength();
   }

   public static float lineHeight(float fontSize) {
      return ensureInitialized() ? defaultFont.lineHeight() / defaultFont.fontSize() * fontSize : fontSize;
   }

   public static void drawScenePanel(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      int tintArgb,
      float lod,
      float spread,
      float feather
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         sg.SceneBlurPanelBatch.enqueue(
            x,
            y,
            x + width,
            y + height,
            radii,
            tintArgb,
            lod,
            spread,
            feather,
            1.0F,
            0.0F
         );
      }
   }

   public static void ensureIconAtlasLoaded() {
      if (ensureInitialized()) {
         iconAtlas.ensureLoaded();
      }
   }

   public static void drawPanel(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      float opacity,
      float whiteTintOpacity,
      int outlineColor
   ) {
      float previousImageBlur = imageBlur;
      setImageBlur(0.0F);
      drawPanelWithShade(
         x,
         y,
         width,
         height,
         radii,
         opacity,
         whiteTintOpacity,
         outlineColor,
         panelShade
      );
      setImageBlur(previousImageBlur);
   }

   public static void drawEllipse(
      float x,
      float y,
      float width,
      float height,
      int fillColor,
      int outlineColor,
      float thickness
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            sg.CornerRadii.zero(),
            thickness,
            1.0F,
            sg.UiShapeType.ELLIPSE,
            applyGlobalAlpha(fillColor),
            applyGlobalAlpha(outlineColor),
            applyGlobalAlpha(fillColor),
            applyGlobalAlpha(fillColor)
         );
      }
   }

   public static boolean ensureInitialized() {
      if (initializationFailed) {
         return false;
      }

      if (shapeBatch != null) {
         return defaultFont.ensureLoaded();
      }

      try {
         shapeShader = sg.UiShaderProgram.create(new sg.InstancedShapeFragmentSource(false));
         extendedShapeShader = sg.UiShaderProgram.create(new sg.InstancedShapeFragmentSource(true));
         glyphShader = sg.UiShaderProgram.create(new sg.MsdfGlyphFragmentSource(false));
         shapeBatch = new sg.InstancedQuadBuffer();
         textBatch = new sg.InstancedGlyphBuffer();
         iconBatch = new sg.InstancedGlyphBuffer();
      } catch (RuntimeException shaderInitializationFailure) {
         initializationFailed = true;
         LOGGER.warn(SHADER_INITIALIZATION_ERROR_LOG, shaderInitializationFailure);
         return false;
      }

      return defaultFont.ensureLoaded();
   }

   public static void flushGui(GuiGraphics gui) {
      if (ensureInitialized()) {
         flushing = true;
         gui.flush();
         vanillaDrawPending = false;
         flushAllPasses();
         flushing = false;
      }
   }

   public static void flushLimitedPasses(int[] passLimits) {
      if (ensureInitialized()) {
         flushPasses(passLimits);
      }
   }

   public static void setPanelShade(float shade) {
      if (ensureInitialized()) {
         sg.SceneBlurPanelBatch.captureScene();
         panelShade = shade;
      }
   }

   public static void attachGui(GuiGraphics gui) {
      currentGui = gui;
      vanillaDrawPending = false;
   }

   public static void renderIsolatedImages(Runnable drawImages) {
      sg.RoundedImageBatch.swapQueues();

      try {
         drawImages.run();
         if (ensureInitialized() && sg.RoundedImageBatch.pendingCount() > 0) {
            isolatedPassLimits[2] = sg.RoundedImageBatch.pendingCount();
            flushPasses(isolatedPassLimits);
         }
      } finally {
         sg.RoundedImageBatch.clear();
         sg.RoundedImageBatch.swapQueues();
      }
   }

   public static void drawRoundedRect(
      float x,
      float y,
      float width,
      float height,
      float bottomLeftRadius,
      float topLeftRadius,
      float bottomRightRadius,
      float topRightRadius,
      int topLeftColor,
      int bottomLeftColor,
      int topRightColor,
      int bottomRightColor
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            bottomLeftRadius * pixelScale,
            topLeftRadius * pixelScale,
            bottomRightRadius * pixelScale,
            topRightRadius * pixelScale,
            0.0F,
            1.0F,
            sg.UiShapeType.RECTANGLE,
            applyGlobalAlpha(topLeftColor),
            applyGlobalAlpha(bottomLeftColor),
            applyGlobalAlpha(topRightColor),
            applyGlobalAlpha(bottomRightColor)
         );
      }
   }

   public static void drawText(
      String text, float x, float y, float fontSize, int color
   ) {
      drawText(text, x, y, fontSize, color, 0.0F, 0.0F);
   }

   private UiRenderer() {
   }

   static float pixelScale() {
      return pixelScale;
   }

   public static long[] glowCacheCounts() {
      return new long[]{sg.UiGlowRenderer.cacheMissCount, sg.UiGlowRenderer.cacheHitCount};
   }

   public static void setDefaultBlur(float blur) {
      defaultBlur = Math.max(0.0F, blur);
      if (shapeBatch != null) {
         shapeBatch.setBlurRadius(defaultBlur);
         textBatch.setBlur(defaultBlur);
         iconBatch.setBlur(defaultBlur);
      }
   }

   public static float globalAlpha() {
      return globalAlpha;
   }

   public static void renderGlow() {
      renderGlow(0);
   }

   public static void setGlobalAlpha(float alpha) {
      globalAlpha = Math.max(0.0F, Math.min(1.0F, alpha));
      sg.SceneBlurPanelBatch.setGlobalOpacity(globalAlpha);
   }

   public static void renderShapeAndGlyphBatches() {
      if (ensureInitialized()) {
         GlStateManager._disableBlend();
         GlStateManager._enableBlend();
         GlStateManager._blendFuncSeparate(770, 771, 1, 771);
         GlStateManager._disableDepthTest();
         GlStateManager._disableCull();
         shapeBatch.draw(shapeShader, extendedShapeShader, guiWidth, guiHeight);
         textBatch.render(glyphShader, guiWidth, guiHeight, textOutlineWidth, textOutlineColor);
         iconBatch.render(glyphShader, guiWidth, guiHeight, 0.0F, 0);
         GlStateManager._enableCull();
         RenderSystem.defaultBlendFunc();
         textOutlineWidth = 0.0F;
         textOutlineColor = 0;
      }
   }

   public static void setTextOutline(float width, int color) {
      textOutlineWidth = width;
      textOutlineColor = color;
   }

   public static float imageBlur() {
      return imageBlur;
   }

   public static void drawBlurredSquircle(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float blurRadius,
      int color
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         float scaledRadius = radius * pixelScale;
         int effectiveColor = applyGlobalAlpha(color);
         shapeBatch.setBlurRadius(Math.max(defaultBlur, blurRadius));
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            0.0F,
            1.0F,
            sg.UiShapeType.SQUIRCLE,
            effectiveColor,
            effectiveColor,
            effectiveColor,
            effectiveColor
         );
         shapeBatch.setBlurRadius(defaultBlur);
      }
   }

   public static void capturePassCounts(int[] passCounts) {
      passCounts[0] = sg.SceneBlurPanelBatch.pendingCount();
      passCounts[1] = sg.LiquidGlassRenderer.queuedRectangleCount();
      passCounts[2] = sg.RoundedImageBatch.pendingCount();
      passCounts[3] = shapeBatch == null ? 0 : shapeBatch.instanceCount();
      passCounts[4] = sg.ContourDashRenderQueue.entryCount();
      passCounts[5] = textBatch == null ? 0 : textBatch.instanceCount();
      passCounts[6] = iconBatch == null ? 0 : iconBatch.instanceCount();
   }

   public static boolean beginOffscreenBatches(float width, float height) {
      if (!ensureInitialized()) {
         return false;
      }

      guiWidth = width;
      guiHeight = height;
      pixelScale = 1.0F;
      shapeBatch.clear();
      textBatch.clear();
      iconBatch.clear();
      sg.SceneBlurPanelBatch.beginFrame();
      sg.LiquidGlassRenderer.clearQueue();
      setDefaultBlur(0.0F);
      sg.UiGlowRenderer.clear();
      sg.UiGlowRenderer.setStrength(0.0F);
      sg.ContourDashRenderQueue.reset();
      return true;
   }

   private static sg.CornerRadii scaledRadii(sg.CornerRadii radii) {
      return radii == null ? sg.CornerRadii.zero() : (pixelScale == 1.0F ? radii : radii.scale(pixelScale));
   }

   public static void drawScenePanel(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      int tintArgb,
      float lod,
      float spread
   ) {
      drawScenePanel(
         x,
         y,
         width,
         height,
         radii,
         tintArgb,
         lod,
         spread,
         0.0F
      );
   }

   public static void drawScenePanel(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      int tintArgb,
      float lod,
      float spread,
      float feather,
      float reveal,
      float sweep
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         sg.SceneBlurPanelBatch.enqueue(
            x,
            y,
            x + width,
            y + height,
            radii,
            tintArgb,
            lod,
            spread,
            feather,
            reveal,
            sweep
         );
      }
   }

   public static void appendGlowShape(
      float x,
      float y,
      float width,
      float height,
      float radius,
      int color,
      float alpha,
      boolean ellipse
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F && alpha > SHAPE_GLOW_CUTOFF && sg.UiGlowRenderer.canCollect()) {
         sg.UiGlowRenderer.appendShape(
            x,
            y,
            x + width,
            y + height,
            radius * pixelScale,
            ellipse,
            applyGlobalAlpha(color),
            alpha
         );
      }
   }

   public static void drawRoundedRect(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      int topLeftColor,
      int bottomLeftColor,
      int topRightColor,
      int bottomRightColor
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            scaledRadii(radii),
            0.0F,
            1.0F,
            sg.UiShapeType.RECTANGLE,
            applyGlobalAlpha(topLeftColor),
            applyGlobalAlpha(bottomLeftColor),
            applyGlobalAlpha(topRightColor),
            applyGlobalAlpha(bottomRightColor)
         );
      }
   }

   public static void drawSquircleStroke(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float thickness,
      int color
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         float scaledRadius = radius * pixelScale;
         int effectiveColor = applyGlobalAlpha(color);
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            scaledRadius,
            thickness,
            1.0F,
            sg.UiShapeType.SQUIRCLE_STROKE,
            effectiveColor,
            effectiveColor,
            effectiveColor,
            effectiveColor
         );
      }
   }

   public static float textWidth(String text, float fontSize) {
      if (ensureInitialized() && text != null && !text.isEmpty()) {
         float fontScale = fontSize / defaultFont.fontSize();
         float lineWidth = 0.0F;
         float maxLineWidth = 0.0F;
         int charIndex = 0;

         while (charIndex < text.length()) {
            int codePoint = text.codePointAt(charIndex);
            int charCount = Character.charCount(codePoint);
            if (codePoint == 10) {
               maxLineWidth = Math.max(maxLineWidth, lineWidth);
               lineWidth = 0.0F;
               charIndex += charCount;
            } else {
               sg.MsdfGlyphMetrics glyph = defaultFont.glyph(codePoint);
               if (glyph == null) {
                  sg.MsdfGlyphMetrics fallbackGlyph = defaultFont.glyph(63);
                  lineWidth += fallbackGlyph == null
                     ? fontSize * MEASURE_MISSING_GLYPH_ADVANCE_FACTOR
                     : fallbackGlyph.advance * fontScale;
               } else {
                  lineWidth += glyph.advance * fontScale;
               }

               charIndex += charCount;
            }
         }

         return Math.max(maxLineWidth, lineWidth);
      } else {
         return 0.0F;
      }
   }

   public static void drawIcon(
      int codePoint,
      float x,
      float y,
      float size,
      float rotation,
      int color
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && iconAtlas.ensureLoaded() && !(size <= 0.0F)) {
         sg.MsdfGlyphMetrics glyph = iconAtlas.glyph(codePoint);
         if (glyph != null && !(glyph.width <= 0.0F) && !(glyph.height <= 0.0F)) {
            float fontScale = size / iconAtlas.fontSize();
            float glyphWidth = glyph.width * fontScale;
            float glyphHeight = glyph.height * fontScale;
            float centerX = x + size / 2.0F;
            float centerY = y + size / 2.0F;
            iconBatch.appendGlyph(
               iconAtlas,
               centerX - glyphWidth / 2.0F,
               centerY - glyphHeight / 2.0F,
               glyphWidth,
               glyphHeight,
               glyph.u0,
               glyph.v0,
               glyph.u1,
               glyph.v1,
               rotation,
               centerX,
               centerY,
               applyGlobalAlpha(color)
            );
            if (sg.UiGlowRenderer.strength() > ICON_GLOW_CUTOFF && sg.UiGlowRenderer.isAvailable()) {
               sg.UiGlowRenderer.appendRotatedGlyph(
                  iconAtlas,
                  centerX - glyphWidth / 2.0F,
                  centerY - glyphHeight / 2.0F,
                  glyphWidth,
                  glyphHeight,
                  glyph.u0,
                  glyph.v0,
                  glyph.u1,
                  glyph.v1,
                  rotation,
                  centerX,
                  centerY,
                  applyGlobalAlpha(color)
               );
            }
         }
      }
   }

   private static void flushAllPasses() {
      flushPasses(null);
   }

   public static void setYOffset(float offset) {
      yOffset = offset;
   }

   public static void drawInsetStroke(
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      float thickness,
      int color
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         shapeBatch.append(
            x,
            y,
            x + width,
            y + height,
            scaledRadii(radii),
            thickness,
            1.0F,
            sg.UiShapeType.INSET_STROKE,
            applyGlobalAlpha(color),
            applyGlobalAlpha(color),
            applyGlobalAlpha(color),
            applyGlobalAlpha(color)
         );
      }
   }

   public static void drawIcon(
      int codePoint, float x, float y, float size, int color
   ) {
      drawIcon(codePoint, x, y, size, 0.0F, color);
   }

   public static void setClipDirect(
      float left,
      float top,
      float right,
      float bottom,
      float topFeather,
      float bottomFeather
   ) {
      sg.UiShaderClip.set(
         left, top, right, bottom, topFeather, bottomFeather
      );
   }

   public static float defaultBlur() {
      return defaultBlur;
   }

   public static void renderGlow(int passIndex) {
      if ((renderSkipFlags & 128) != 0) {
         sg.UiGlowRenderer.clear();
      } else {
         if (ensureInitialized()) {
            sg.UiGlowRenderer.render(glyphShader, shapeShader, extendedShapeShader, guiWidth, guiHeight, passIndex);
         }
      }
   }

   public static void beginGuiFrame(GuiGraphics gui) {
      if (ensureInitialized()) {
         gui.flush();
         guiWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
         guiHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
         pixelScale = (float)Minecraft.getInstance().getWindow().getGuiScale();
         panelShade = GUI_PANEL_SHADE_DEFAULT;
         shapeBatch.clear();
         textBatch.clear();
         iconBatch.clear();
         sg.SceneBlurPanelBatch.beginFrame();
         sg.LiquidGlassRenderer.clearQueue();
         sg.RoundedImageBatch.clear();
         sg.SceneBlurPanelBatch.captureScene();
         sg.UiShaderClip.set(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
         setImageBlur(0.0F);
         setDefaultBlur(0.0F);
         sg.UiGlowRenderer.clear();
         sg.UiGlowRenderer.setStrength(0.0F);
         sg.ContourDashRenderQueue.reset();
         yOffset = 0.0F;
      }
   }

   public static void drawArc(
      float x,
      float y,
      float size,
      float thickness,
      float startAngle,
      float sweepAngle,
      int color
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && size > 0.0F && sweepAngle > 0.0F) {
         int effectiveColor = applyGlobalAlpha(color);
         float clampedSweepAngle = Math.min(sweepAngle, TAU);
         shapeBatch.append(
            x,
            y,
            x + size,
            y + size,
            startAngle,
            clampedSweepAngle,
            0.0F,
            0.0F,
            thickness * pixelScale,
            1.0F,
            sg.UiShapeType.ARC,
            effectiveColor,
            effectiveColor,
            effectiveColor,
            effectiveColor
         );
      }
   }

   public static void drawImageRegion(
      int textureId,
      float x,
      float y,
      float width,
      float height,
      sg.CornerRadii radii,
      float alpha,
      float minU,
      float minV,
      float maxU,
      float maxV,
      boolean nearestFilter
   ) {
      flushPendingVanilla();
      if (ensureInitialized() && width > 0.0F && height > 0.0F) {
         sg.RoundedImageBatch.enqueue(
            textureId,
            x,
            y,
            x + width,
            y + height,
            radii,
            alpha * globalAlpha,
            width / height,
            minU,
            minV,
            maxU,
            maxV,
            nearestFilter
         );
      }
   }
}
