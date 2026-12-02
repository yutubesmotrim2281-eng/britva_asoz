package sg;

import java.util.Arrays;
import java.util.IdentityHashMap;

public abstract class AbstractUiRenderBackend implements sg.UiRenderBackend {
   private boolean materialStyleEnabled = true;
   private float alpha = 1.0F;
   private float blur;
   private float textSlant;
   private float glowStrength;
   private float shadowStrength;
   private float glowMultiplier = 1.0F;
   private boolean clipActive;
   private int glowPassId;
   private float revealProgress = 1.0F;
   private float revealLeft;
   private float revealTop;
   private float revealRight;
   private float revealBottom;
   private boolean uniformReveal;
   private float revealOffsetY;
   private float detailRevealAlpha = 1.0F;
   private final float[] windowBounds = new float[64];
   private int windowBoundsFloatCount;
   protected static final int LAYER_MATERIAL = 0;
   protected static final int LAYER_TEXTURE = 1;
   protected static final int LAYER_SHAPE = 2;
   protected static final int LAYER_CONTOUR = 3;
   protected static final int LAYER_TEXT = 4;
   protected static final int LAYER_ICON = 5;
   private static final int IЗ = 6;
   private static final int IЮ = 48;
   private final float[] groupLayerBounds = new float[1152];
   private final int[] groupLayerMasks = new int[48];
   private int groupCount = 1;
   private int deferredGroupStart;
   private boolean deferredBoundaryActive;
   private final int[] capturedBatchPositions = new int[7];
   private static final int Iм = 16;
   private final float[] deferredItemBounds = new float[64];
   private int deferredItemGroupCount;
   private boolean itemsPending;
   private boolean flushBeforeItems;
   public static final long[] flushReasonCounts = new long[5];
   public static final String[] flushReasonLabels = new String[]{
      sg.AbstractUiRenderBackend.string5, sg.AbstractUiRenderBackend.string4, sg.AbstractUiRenderBackend.string3, sg.AbstractUiRenderBackend.string2, sg.AbstractUiRenderBackend.string
   };
   private static final int Iд = 0;
   private static final int Кч = 1;
   private static final int КЬ = 2;
   private static final int КБ = 3;
   private static final int К2 = 4;
   private final float[] cachedMergeValues = new float[4];
   private final sg.LiquidGlassRenderer.Material[] cachedBaseMaterials = new sg.LiquidGlassRenderer.Material[4];
   private final sg.LiquidGlassRenderer.Material[] cachedMergedMaterials = new sg.LiquidGlassRenderer.Material[4];
   private int mergeCacheSize;
   private static final float шк = 0.45F;
   private static final float шр = 0.2F;
   private static final float шй = 0.35F;
   private static final float шв = 0.45F;
   private static final float шФ = 2.5F;
   private static final float шш = 3.0F;
   private static final int КЙ = 16;
   private final IdentityHashMap<sg.LiquidGlassRenderer.Material, sg.LiquidGlassRenderer.Material[]> shadowMaterialVariants = new IdentityHashMap<>();
   private final float[] transformedPathSegments = new float[192];
   private final float[] pathMaskRectangles = new float[64];
   private int pathMaskRectangleCount;
   private float[] contourSegments = new float[480];
   private final float[] contourParameters = new float[24];
   private float[] contourSegmentCounts = new float[16];
   private static final float SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0F;
   private static final float UNIFORM_REVEAL_DURATION = 0.45F;
   private static final float DETAIL_REVEAL_START = 0.2F;
   private static final float DETAIL_REVEAL_POSITION_DELAY = 0.35F;
   private static final float DETAIL_REVEAL_VERTICAL_WEIGHT = 0.75F;
   private static final float DETAIL_REVEAL_HORIZONTAL_WEIGHT = 0.25F;
   private static final float DETAIL_REVEAL_DURATION = 0.45F;
   private static final float DETAIL_REVEAL_Y_OFFSET = 2.5F;
   private static final float DETAIL_REVEAL_BLUR = 3.0F;
   private static final float MAX_SHADOW_STRENGTH = 1.2F;
   private static final float SHADOW_VARIANT_QUANTIZATION = 16.0F;
   private static final float SHADOW_VARIANT_NORMALIZATION = 16.0F;
   private static final int SHADOW_RGB_MASK = 16777215;
   private static final float TARGET_SHADOW_BLUR = 24.0F;
   private static final float TARGET_SHADOW_DROP = 10.0F;
   private static final float MIN_ROUNDED_GLOW_STRENGTH = 0.004F;
   private static final float MIN_CONTOUR_STROKE_ALPHA = 0.004F;
   private static final float CONTOUR_GLOW_BOUNDS_MULTIPLIER = 2.6F;
   private static final float CONTOUR_BOUNDS_EXTRA_PADDING = 4.0F;
   private static final float EMPTY_CONTOUR_MIN_X = Float.MAX_VALUE;
   private static final float EMPTY_CONTOUR_MIN_Y = Float.MAX_VALUE;
   private static final float EMPTY_CONTOUR_MAX_X = -Float.MAX_VALUE;
   private static final float EMPTY_CONTOUR_MAX_Y = -Float.MAX_VALUE;
   private static final float MIN_PATH_STROKE_ALPHA = 0.004F;
   private static final float CORNER_RADIUS_FRACTION_THRESHOLD = 0.49F;
   private static final float SQUIRCLE_CORNER_EXPONENT = 4.0F;
   private static final float PANEL_MATERIAL_FALLBACK_OPACITY = 0.92F;
   private static final float MERGED_PANEL_MATERIAL_FALLBACK_OPACITY = 0.92F;
   private static final float SQUIRCLE_FILL_EXPONENT_THRESHOLD = 2.5F;
   private static final float SQUIRCLE_STROKE_EXPONENT_THRESHOLD = 2.5F;
   private static final float BLURRED_SQUIRCLE_EXPONENT_THRESHOLD = 2.5F;
   private static final float TEXT_REVEAL_CENTER_Y_FACTOR = 0.5F;
   private static final float ICON_BOUNDS_PADDING_FACTOR = 0.3F;
   private static final float EMPTY_DEFERRED_ITEM_MIN_X = Float.MAX_VALUE;
   private static final float EMPTY_DEFERRED_ITEM_MIN_Y = Float.MAX_VALUE;
   private static final float EMPTY_DEFERRED_ITEM_MAX_X = -Float.MAX_VALUE;
   private static final float EMPTY_DEFERRED_ITEM_MAX_Y = -Float.MAX_VALUE;
   private static final float BLUR_BOUNDS_PADDING_FACTOR = 1.5F;
   private static final float TEXT_BOUNDS_PADDING_FACTOR = 0.3F;
   private static final float MULTILINE_TEXT_BOUNDS_HEIGHT = 1000000.0F;
   private static final float SINGLE_LINE_TEXT_BOUNDS_HEIGHT_FACTOR = 1.4F;
   private static final float SHADOW_VARIANT_ARRAY_MAX_INDEX = 19.2F;
   private static final String string5 = "окна пересеклись";
   private static final String string4 = "деталь ниже того, что до границы";
   private static final String string3 = "деталь на отложенные предметы";
   private static final String string2 = "отсечение";
   private static final String string = "пунктир читает кадр";

   private static float cornerExponent(float width, float height, float cornerRadius) {
      return cornerRadius < Math.min(width, height) * CORNER_RADIUS_FRACTION_THRESHOLD ? SQUIRCLE_CORNER_EXPONENT : 2.0F;
   }

   @Override
   public float textWidth(String text, float fontSize) {
      return sg.UiRenderer.textWidth(text, fontSize);
   }

   protected final float applyDetailReveal(float screenX, float screenY) {
      if (this.revealProgress >= 1.0F) {
         return 1.0F;
      }

      float revealAlpha;
      if (this.uniformReveal) {
         revealAlpha = this.uniformRevealAlpha();
         this.revealOffsetY = 0.0F;
         sg.UiRenderer.setDefaultBlur(this.blur * this.transformScale());
      } else {
         float verticalFraction = Math.max(0.0F, Math.min(1.0F, (screenY - this.revealTop) / Math.max(1.0F, this.revealBottom - this.revealTop)));
         float horizontalFraction = Math.max(0.0F, Math.min(1.0F, (screenX - this.revealLeft) / Math.max(1.0F, this.revealRight - this.revealLeft)));
         revealAlpha = smoothstep(
            (this.revealProgress - DETAIL_REVEAL_START - DETAIL_REVEAL_POSITION_DELAY * (DETAIL_REVEAL_VERTICAL_WEIGHT * verticalFraction + DETAIL_REVEAL_HORIZONTAL_WEIGHT * horizontalFraction)) / DETAIL_REVEAL_DURATION
         );
         float unrevealedSquared = (1.0F - revealAlpha) * (1.0F - revealAlpha);
         this.revealOffsetY = DETAIL_REVEAL_Y_OFFSET * unrevealedSquared * this.transformScale();
         sg.UiRenderer.setDefaultBlur(Math.max(this.blur, DETAIL_REVEAL_BLUR * unrevealedSquared) * this.transformScale());
      }

      this.detailRevealAlpha = revealAlpha;
      sg.UiRenderer.setGlobalAlpha(this.alpha * revealAlpha);
      return revealAlpha;
   }

   @Override
   public void drawMergedMaterialPanel(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      float mergeDistance
   ) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         float transformScale = this.transformScale();
         float clampedRadius = clampCornerRadius(width, height, cornerRadius);
         sg.LiquidGlassRenderer.Material material = this.mergedMaterial(mergeDistance);
         this.includeMaterialBounds(
            x,
            y,
            width,
            height,
            transformScale,
            material
         );
         if (this.revealProgress < 1.0F) {
            sg.UiRenderer.setGlobalAlpha(this.alpha * this.uniformRevealAlpha());
         }

         sg.LiquidGlassRenderer.queueRectangle(
            this.transformX(x, y),
            this.transformY(x, y),
            width * transformScale,
            height * transformScale,
            clampedRadius * transformScale,
            cornerExponent(width, height, clampedRadius),
            transformScale,
            this.materialStyleEnabled ? 1.0F : MERGED_PANEL_MATERIAL_FALLBACK_OPACITY,
            material
         );
         if (this.revealProgress < 1.0F) {
            sg.UiRenderer.setGlobalAlpha(this.alpha);
         }
      }
   }

   protected final void beginDeferredItemGroup() {
      if (this.flushBeforeItems || this.groupCount >= 48 || this.deferredItemGroupCount >= 16) {
         this.flush();
      }

      sg.UiRenderer.capturePassCounts(this.capturedBatchPositions);
      this.deferredBoundaryActive = true;
      this.deferredGroupStart = this.groupCount;
      this.groupLayerMasks[this.groupCount] = 0;
      this.groupCount++;
      this.windowBoundsFloatCount = 0;
      int boundsOffset = this.deferredItemGroupCount * 4;
      this.deferredItemBounds[boundsOffset] = EMPTY_DEFERRED_ITEM_MIN_X;
      this.deferredItemBounds[boundsOffset + 1] = EMPTY_DEFERRED_ITEM_MIN_Y;
      this.deferredItemBounds[boundsOffset + 2] = EMPTY_DEFERRED_ITEM_MAX_X;
      this.deferredItemBounds[boundsOffset + 3] = EMPTY_DEFERRED_ITEM_MAX_Y;
      this.deferredItemGroupCount++;
   }

   protected boolean acceptsTextColor(int color) {
      return true;
   }

   @Override
   public void setAlpha(float alpha) {
      this.alpha = Math.max(0.0F, Math.min(1.0F, alpha));
      sg.UiRenderer.setGlobalAlpha(this.alpha);
   }

   protected final void includeDeferredItemBounds(float left, float top, float right, float bottom) {
      this.itemsPending = true;
      int boundsOffset = (this.deferredItemGroupCount - 1) * 4;
      this.deferredItemBounds[boundsOffset] = Math.min(this.deferredItemBounds[boundsOffset], left);
      this.deferredItemBounds[boundsOffset + 1] = Math.min(this.deferredItemBounds[boundsOffset + 1], top);
      this.deferredItemBounds[boundsOffset + 2] = Math.max(this.deferredItemBounds[boundsOffset + 2], right);
      this.deferredItemBounds[boundsOffset + 3] = Math.max(this.deferredItemBounds[boundsOffset + 3], bottom);
   }

   protected abstract float transformScale();

   protected final float revealOffsetY() {
      return this.revealProgress >= 1.0F ? 0.0F : this.revealOffsetY;
   }

   @Override
   public void setGlowTint(int color) {
      sg.UiRenderer.setGlowColor(color);
   }

   protected void discardDeferredItems() {
   }

   private static float blurBoundsPadding(float blurRadius) {
      return blurRadius * BLUR_BOUNDS_PADDING_FACTOR + 1.0F;
   }

   private sg.LiquidGlassRenderer.Material materialWithShadow(sg.LiquidGlassRenderer.Material baseMaterial) {
      int shadowStep = Math.round(this.shadowStrength * SHADOW_VARIANT_QUANTIZATION);
      if (shadowStep <= 0) {
         return baseMaterial;
      }

      sg.LiquidGlassRenderer.Material[] shadowVariants = this.shadowMaterialVariants
         .computeIfAbsent(baseMaterial, materialKey -> new sg.LiquidGlassRenderer.Material[Math.round(SHADOW_VARIANT_ARRAY_MAX_INDEX) + 1]);
      shadowStep = Math.min(shadowStep, shadowVariants.length - 1);
      sg.LiquidGlassRenderer.Material shadowMaterial = shadowVariants[shadowStep];
      if (shadowMaterial == null) {
         float shadowFraction = shadowStep / SHADOW_VARIANT_NORMALIZATION;
         int shadowAlpha = Math.min(
            255, Math.round((baseMaterial.shadow() >>> 24) + (140 - (baseMaterial.shadow() >>> 24)) * shadowFraction)
         );
         shadowMaterial = new sg.LiquidGlassRenderer.Material(
            baseMaterial.tint(),
            baseMaterial.shade(),
            baseMaterial.saturation(),
            baseMaterial.ceiling(),
            baseMaterial.blur(),
            baseMaterial.specular(),
            baseMaterial.innerShadow(),
            baseMaterial.rim(),
            baseMaterial.refract(),
            baseMaterial.edge(),
            baseMaterial.sheen(),
            shadowAlpha << 24 | baseMaterial.shadow() & SHADOW_RGB_MASK,
            baseMaterial.shadowBlur() + (TARGET_SHADOW_BLUR - baseMaterial.shadowBlur()) * shadowFraction,
            baseMaterial.shadowDrop() + (TARGET_SHADOW_DROP - baseMaterial.shadowDrop()) * shadowFraction,
            baseMaterial.chroma(),
            baseMaterial.lens(),
            baseMaterial.merge(),
            baseMaterial.glare()
         );
         shadowVariants[shadowStep] = shadowMaterial;
      }

      return shadowMaterial;
   }

   private static float clampCornerRadius(float width, float height, float cornerRadius) {
      return Math.max(0.0F, Math.min(cornerRadius, Math.min(width, height) / 2.0F));
   }

   @Override
   public void setClip(
      float x, float y, float width, float height, float bottomFeather
   ) {
      this.setRoundedClip(x, y, width, height, 0.0F, bottomFeather);
   }

   @Override
   public float blur() {
      return this.blur;
   }

   private void flushDeferredBoundary(int reasonIndex) {
      if (this.deferredBoundaryActive) {
         flushReasonCounts[reasonIndex]++;
         this.flushThroughBatchPositions(this.capturedBatchPositions);
         this.deferredBoundaryActive = false;
         this.flushPendingItems();
         this.deferredItemGroupCount = 0;
         int retainedGroupCount = this.groupCount - this.deferredGroupStart;
         System.arraycopy(this.groupLayerBounds, this.deferredGroupStart * 6 * 4, this.groupLayerBounds, 0, retainedGroupCount * 6 * 4);
         System.arraycopy(this.groupLayerMasks, this.deferredGroupStart, this.groupLayerMasks, 0, retainedGroupCount);
         this.groupCount = retainedGroupCount;
         this.deferredGroupStart = 0;
      }
   }

   public void setShadowStrength(float shadowStrength) {
      this.shadowStrength = Math.max(0.0F, Math.min(MAX_SHADOW_STRENGTH, shadowStrength));
   }

   @Override
   public void drawRoundedRect(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      int color
   ) {
      if (color >>> 24 != 0) {
         this.drawRoundedRectGradient(
            x,
            y,
            width,
            height,
            cornerRadius,
            color,
            color
         );
      }
   }

   @Override
   public void flush() {
      this.windowBoundsFloatCount = 0;
      if (sg.UiRenderer.hasPendingDraws()) {
         this.flushRenderBatches();
      }

      this.flushPendingItems();
      this.deferredBoundaryActive = false;
      this.deferredItemGroupCount = 0;
      this.resetLayerGroups();
      this.flushBeforeItems = false;
   }

   @Override
   public void setUniformReveal(boolean uniformReveal) {
      this.uniformReveal = uniformReveal;
   }

   private void includeMaterialBounds(
      float x,
      float y,
      float width,
      float height,
      float transformScale,
      sg.LiquidGlassRenderer.Material material
   ) {
      float reachPadding = material.reach() * transformScale
         + 1.0F
         + Math.max(0.0F, material.merge() * transformScale)
         + 1.0F;
      float screenX = this.transformX(x, y);
      float screenY = this.transformY(x, y);
      this.includeLayerBounds(
         0,
         screenX - reachPadding,
         screenY - reachPadding,
         screenX + width * transformScale + reachPadding,
         screenY + height * transformScale + reachPadding
      );
   }

   private void resetLayerGroups() {
      this.groupCount = 1;
      this.groupLayerMasks[0] = 0;
      this.deferredGroupStart = 0;
   }

   @Override
   public void drawText(
      String text,
      float x,
      float y,
      float fontSize,
      int color,
      float letterSpacing
   ) {
      if (text != null && !text.isEmpty() && color >>> 24 != 0 && this.acceptsTextColor(color)) {
         float transformScale = this.transformScale();
         float screenX = this.transformX(x, y);
         float screenY = this.transformY(x, y);
         this.applyDetailReveal(screenX, screenY + fontSize * transformScale * TEXT_REVEAL_CENTER_Y_FACTOR);
         this.includeTextBounds(
            text,
            screenX,
            screenY + this.revealOffsetY(),
            fontSize * transformScale,
            letterSpacing * transformScale
         );
         sg.UiRenderer.drawText(
            text,
            screenX,
            screenY + this.revealOffsetY(),
            fontSize * transformScale,
            color,
            this.textSlant,
            letterSpacing * transformScale
         );
      }
   }

   public void beginWindow(float x, float y, float width, float height) {
      float left = this.transformX(x, y);
      float top = this.transformY(x, y);
      float right = this.transformX(x + width, y + height);
      float bottom = this.transformY(x + width, y + height);

      for (int boundsOffset = 0; boundsOffset < this.windowBoundsFloatCount; boundsOffset += 4) {
         if (left < this.windowBounds[boundsOffset + 2]
            && right > this.windowBounds[boundsOffset]
            && top < this.windowBounds[boundsOffset + 3]
            && bottom > this.windowBounds[boundsOffset + 1]) {
            flushReasonCounts[0]++;
            this.flush();
            break;
         }
      }

      if (this.windowBoundsFloatCount + 4 > this.windowBounds.length) {
         this.flush();
      }

      this.windowBounds[this.windowBoundsFloatCount] = left;
      this.windowBounds[this.windowBoundsFloatCount + 1] = top;
      this.windowBounds[this.windowBoundsFloatCount + 2] = right;
      this.windowBounds[this.windowBoundsFloatCount + 3] = bottom;
      this.windowBoundsFloatCount += 4;
      if (this.groupCount < 48) {
         this.groupLayerMasks[this.groupCount] = 0;
         this.groupCount++;
      }
   }

   protected void beginRenderState(boolean materialStyleEnabled) {
      this.materialStyleEnabled = materialStyleEnabled;
      this.alpha = 1.0F;
      this.blur = 0.0F;
      this.revealProgress = 1.0F;
      this.uniformReveal = false;
      this.revealOffsetY = 0.0F;
      this.detailRevealAlpha = 1.0F;
      this.textSlant = 0.0F;
      this.glowStrength = 0.0F;
      this.glowMultiplier = 1.0F;
      this.windowBoundsFloatCount = 0;
      this.resetLayerGroups();
      this.deferredBoundaryActive = false;
      this.deferredItemGroupCount = 0;
      this.flushBeforeItems = false;
      if (this.itemsPending) {
         this.itemsPending = false;
         this.discardDeferredItems();
      }

      sg.UiRenderer.setGlobalAlpha(1.0F);
      sg.UiRenderer.setDefaultBlur(0.0F);
      sg.UiRenderer.setGlowStrength(0.0F);
      sg.UiRenderer.setGlowColor(0);
      if (this.clipActive) {
         sg.UiRenderer.setClipDirect(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
         this.clipActive = false;
      }
   }

   @Override
   public float revealProgress() {
      return this.revealProgress;
   }

   @Override
   public void drawTwoColorRoundedRect(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      int topColor,
      int bottomColor
   ) {
      if (topColor >>> 24 != 0 || bottomColor >>> 24 != 0) {
         this.drawRoundedRectGradient(
            x,
            y,
            width,
            height,
            cornerRadius,
            topColor,
            bottomColor
         );
      }
   }

   protected abstract float transformY(float x, float y);

   protected abstract void flushRenderBatches();

   @Override
   public void setReveal(
      float progress, float x, float y, float width, float height
   ) {
      this.revealProgress = Math.max(0.0F, Math.min(1.0F, progress));
      this.revealOffsetY = 0.0F;
      this.detailRevealAlpha = 1.0F;
      if (this.revealProgress < 1.0F) {
         this.revealLeft = this.transformX(x, y);
         this.revealTop = this.transformY(x, y);
         this.revealRight = this.transformX(x + width, y + height);
         this.revealBottom = this.transformY(x + width, y + height);
      } else {
         sg.UiRenderer.setGlobalAlpha(this.alpha);
         sg.UiRenderer.setDefaultBlur(this.blur * this.transformScale());
      }
   }

   public void setGlowMultiplier(float glowMultiplier) {
      this.glowMultiplier = Math.max(0.0F, glowMultiplier);
      sg.UiRenderer.setGlowStrength(this.glowStrength * sg.UiTheme.glowMultiplier() * this.glowMultiplier);
   }

   private void includeTextBounds(
      String text, float screenX, float screenY, float fontSize, float letterSpacing
   ) {
      float padding = blurBoundsPadding(sg.UiRenderer.defaultBlur()) + fontSize * TEXT_BOUNDS_PADDING_FACTOR + Math.abs(this.textSlant) * fontSize;
      float textWidth = sg.UiRenderer.textWidth(text, fontSize)
         + Math.abs(letterSpacing) * text.length();
      float estimatedTextHeight = text.indexOf(10) >= 0 ? MULTILINE_TEXT_BOUNDS_HEIGHT : fontSize * SINGLE_LINE_TEXT_BOUNDS_HEIGHT_FACTOR;
      this.includeLayerBounds(
         4,
         screenX - padding,
         screenY - padding,
         screenX + textWidth + padding,
         screenY + estimatedTextHeight + padding
      );
   }

   @Override
   public void drawPathStroke(
      sg.UiStrokePath path,
      sg.PathStrokeParameters parameters,
      float scale,
      float phase,
      float alpha
   ) {
      if (path != null && path.segmentCount() != 0 && !(alpha <= MIN_PATH_STROKE_ALPHA)) {
         this.requireFramebufferReadBarrier();
         float transformScale = this.transformScale();
         float[] sourceSegments = path.segments();

         for (int segmentIndex = 0; segmentIndex < path.segmentCount(); segmentIndex++) {
            int segmentOffset = segmentIndex * 6;
            this.transformedPathSegments[segmentOffset] = sourceSegments[segmentOffset];
            if (sourceSegments[segmentOffset] == 0.0F) {
               this.transformedPathSegments[segmentOffset + 1] = this.transformX(
                  sourceSegments[segmentOffset + 1], sourceSegments[segmentOffset + 2]
               );
               this.transformedPathSegments[segmentOffset + 2] = this.transformY(
                  sourceSegments[segmentOffset + 1], sourceSegments[segmentOffset + 2]
               );
               this.transformedPathSegments[segmentOffset + 3] = this.transformX(
                  sourceSegments[segmentOffset + 3], sourceSegments[segmentOffset + 4]
               );
               this.transformedPathSegments[segmentOffset + 4] = this.transformY(
                  sourceSegments[segmentOffset + 3], sourceSegments[segmentOffset + 4]
               );
               this.transformedPathSegments[segmentOffset + 5] = 0.0F;
            } else {
               this.transformedPathSegments[segmentOffset + 1] = this.transformX(
                  sourceSegments[segmentOffset + 1], sourceSegments[segmentOffset + 2]
               );
               this.transformedPathSegments[segmentOffset + 2] = this.transformY(
                  sourceSegments[segmentOffset + 1], sourceSegments[segmentOffset + 2]
               );
               this.transformedPathSegments[segmentOffset + 3] = sourceSegments[segmentOffset + 3] * transformScale;
               this.transformedPathSegments[segmentOffset + 4] = sourceSegments[segmentOffset + 4];
               this.transformedPathSegments[segmentOffset + 5] = sourceSegments[segmentOffset + 5];
            }
         }

         sg.UiRenderer.setContourMasks(this.pathMaskRectangles, this.pathMaskRectangleCount);
         this.pathMaskRectangleCount = 0;
         sg.UiRenderer.setGlobalAlpha(this.alpha * this.uniformRevealAlpha());
         sg.UiRenderer.drawContour(
            this.transformedPathSegments,
            path.segmentCount(),
            parameters.width() * scale * transformScale,
            parameters.dash() * scale * transformScale,
            parameters.gap() * scale * transformScale,
            phase * transformScale,
            parameters.color(),
            parameters.mode(),
            parameters.zoom(),
            parameters.chroma(),
            parameters.edge(),
            parameters.band() * scale * transformScale,
            parameters.shadow(),
            parameters.sheen(),
            parameters.highlight(),
            alpha
         );
         sg.UiRenderer.setGlobalAlpha(this.alpha);
      }
   }

   @Override
   public void drawRoundedGlow(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      int color,
      float strength
   ) {
      float effectiveStrength = strength * sg.UiTheme.glowMultiplier() * this.glowMultiplier;
      if (!(effectiveStrength <= MIN_ROUNDED_GLOW_STRENGTH)
         && color >>> 24 != 0
         && !(width <= 0.0F)
         && !(height <= 0.0F)) {
         float transformScale = this.transformScale();
         float clampedRadius = clampCornerRadius(width, height, cornerRadius);
         float screenX = this.transformX(x, y);
         float screenY = this.transformY(x, y);
         float scaledWidth = width * transformScale;
         float scaledHeight = height * transformScale;
         this.applyDetailReveal(screenX + scaledWidth / 2.0F, screenY + scaledHeight / 2.0F);
         sg.UiRenderer.appendGlowShape(
            screenX,
            screenY + this.revealOffsetY(),
            scaledWidth,
            scaledHeight,
            clampedRadius * transformScale,
            color,
            effectiveStrength,
            false
         );
      }
   }

   protected abstract float transformX(float x, float y);

   @Override
   public void setBlur(float blurRadius) {
      this.blur = Math.max(0.0F, blurRadius);
      sg.UiRenderer.setDefaultBlur(this.blur * this.transformScale());
   }

   protected void endRenderState() {
      this.flush();
      if (this.clipActive) {
         sg.UiRenderer.setClipDirect(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
         this.clipActive = false;
      }

      sg.UiRenderer.renderGlow(this.glowPassId);
      this.windowBoundsFloatCount = 0;
      this.alpha = 1.0F;
      this.blur = 0.0F;
      this.glowStrength = 0.0F;
      this.revealProgress = 1.0F;
      this.uniformReveal = false;
      this.revealOffsetY = 0.0F;
      this.detailRevealAlpha = 1.0F;
      sg.UiRenderer.setGlobalAlpha(1.0F);
      sg.UiRenderer.setDefaultBlur(0.0F);
      sg.UiRenderer.setGlowStrength(0.0F);
   }

   @Override
   public float textSlant() {
      return this.textSlant;
   }

   private void flushPendingItems() {
      if (this.itemsPending) {
         this.itemsPending = false;
         this.renderDeferredItems();
      }
   }

   @Override
   public void drawIcon(
      int glyphId, float x, float y, float size, int color
   ) {
      if (color >>> 24 != 0) {
         float scaledSize = size * this.transformScale();
         float screenX = this.transformX(x, y);
         float screenY = this.transformY(x, y);
         this.applyDetailReveal(screenX + scaledSize / 2.0F, screenY + scaledSize / 2.0F);
         float padding = blurBoundsPadding(sg.UiRenderer.defaultBlur()) + scaledSize * ICON_BOUNDS_PADDING_FACTOR;
         this.includeLayerBounds(
            5,
            screenX - padding,
            screenY + this.revealOffsetY() - padding,
            screenX + scaledSize + padding,
            screenY + this.revealOffsetY() + scaledSize + padding
         );
         sg.UiRenderer.setGlowStrength(Math.max(this.glowStrength, 1.0F) * sg.UiTheme.glowMultiplier() * this.glowMultiplier);
         sg.UiRenderer.drawIcon(
            glyphId, screenX, screenY + this.revealOffsetY(), scaledSize, color
         );
         sg.UiRenderer.setGlowStrength(this.glowStrength * sg.UiTheme.glowMultiplier() * this.glowMultiplier);
      }
   }

   protected final void includeLayerBounds(
      int layerIndex, float left, float top, float right, float bottom
   ) {
      if (this.deferredBoundaryActive) {
         int conflictReason = this.findDeferredConflict(
            layerIndex, left, top, right, bottom
         );
         if (conflictReason >= 0) {
            this.flushDeferredBoundary(conflictReason);
         }
      }

      int groupIndex = this.groupCount - 1;
      int boundsOffset = (groupIndex * 6 + layerIndex) * 4;
      if ((this.groupLayerMasks[groupIndex] & 1 << layerIndex) == 0) {
         this.groupLayerBounds[boundsOffset] = left;
         this.groupLayerBounds[boundsOffset + 1] = top;
         this.groupLayerBounds[boundsOffset + 2] = right;
         this.groupLayerBounds[boundsOffset + 3] = bottom;
         this.groupLayerMasks[groupIndex] = this.groupLayerMasks[groupIndex] | 1 << layerIndex;
      } else {
         if (left < this.groupLayerBounds[boundsOffset]) {
            this.groupLayerBounds[boundsOffset] = left;
         }

         if (top < this.groupLayerBounds[boundsOffset + 1]) {
            this.groupLayerBounds[boundsOffset + 1] = top;
         }

         if (right > this.groupLayerBounds[boundsOffset + 2]) {
            this.groupLayerBounds[boundsOffset + 2] = right;
         }

         if (bottom > this.groupLayerBounds[boundsOffset + 3]) {
            this.groupLayerBounds[boundsOffset + 3] = bottom;
         }
      }
   }

   @Override
   public void setGlowStrength(float glowStrength) {
      this.glowStrength = Math.max(0.0F, glowStrength);
      sg.UiRenderer.setGlowStrength(this.glowStrength * sg.UiTheme.glowMultiplier() * this.glowMultiplier);
   }

   private float uniformRevealAlpha() {
      return this.revealProgress >= 1.0F ? 1.0F : smoothstep(this.revealProgress / UNIFORM_REVEAL_DURATION);
   }

   protected float clampSquareRadius(float size, float cornerRadius) {
      return Math.min(cornerRadius, size / 2.0F);
   }

   @Override
   public float alpha() {
      return this.alpha;
   }

   @Override
   public void clearClip() {
      if (this.clipActive) {
         if (sg.UiRenderer.hasPendingDraws() || this.itemsPending) {
            flushReasonCounts[3]++;
         }

         this.flush();
         sg.UiRenderer.setClipDirect(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
         this.clipActive = false;
      }
   }

   @Override
   public void drawRoundedStroke(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      float thickness,
      int color
   ) {
      if (color >>> 24 != 0 && !(width <= 0.0F) && !(height <= 0.0F)) {
         float transformScale = this.transformScale();
         float clampedRadius = clampCornerRadius(width, height, cornerRadius);
         float screenX = this.transformX(x, y);
         float screenY = this.transformY(x, y);
         this.applyDetailReveal(
            screenX + width * transformScale / 2.0F,
            screenY + height * transformScale / 2.0F
         );
         screenY += this.revealOffsetY();
         float padding = blurBoundsPadding(sg.UiRenderer.defaultBlur()) + thickness;
         this.includeLayerBounds(
            2,
            screenX - padding,
            screenY - padding,
            screenX + width * transformScale + padding,
            screenY + height * transformScale + padding
         );
         if (cornerExponent(width, height, clampedRadius) > SQUIRCLE_STROKE_EXPONENT_THRESHOLD) {
            sg.UiRenderer.drawSquircleStroke(
               screenX,
               screenY,
               width * transformScale,
               height * transformScale,
               clampedRadius * transformScale,
               thickness,
               color
            );
         } else {
            sg.UiRenderer.drawInsetStroke(
               screenX,
               screenY,
               width * transformScale,
               height * transformScale,
               clampedRadius * transformScale,
               thickness,
               color
            );
         }
      }
   }

   public static boolean usesMaterialRenderer(boolean materialStyleEnabled) {
      return materialStyleEnabled;
   }

   @Override
   public void drawAnimatedContour(
      sg.UiContourGeometry geometry,
      sg.ContourAnimationParameters parameters,
      float scale,
      float alpha,
      float bendFraction,
      float phase
   ) {
      if (geometry != null && geometry.contourCount() != 0 && !(alpha <= MIN_CONTOUR_STROKE_ALPHA)) {
         float transformScale = this.transformScale();
         int contourCount = Math.min(8, geometry.contourCount());
         int segmentCount = 0;
         if (this.contourSegmentCounts.length < geometry.contourCount() * 2) {
            this.contourSegmentCounts = new float[geometry.contourCount() * 2];
         }

         geometry.writeAnimatedSegmentCounts(Math.max(1.0F, parameters.period() * scale), this.contourSegmentCounts);

         for (int contourIndex = 0; contourIndex < contourCount; contourIndex++) {
            this.contourParameters[contourIndex * 3] = this.contourSegmentCounts[contourIndex * 2];
            this.contourParameters[contourIndex * 3 + 1] = phase;
            this.contourParameters[contourIndex * 3 + 2] = this.contourSegmentCounts[contourIndex * 2 + 1];
            int vertexCount = geometry.contourVertexCount(contourIndex);

            for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
               if (segmentCount * 5 + 5 > this.contourSegments.length) {
                  this.contourSegments = Arrays.copyOf(this.contourSegments, this.contourSegments.length * 2);
               }

               float startX = geometry.vertexX(contourIndex, vertexIndex);
               float startY = geometry.vertexY(contourIndex, vertexIndex);
               float endX = geometry.vertexX(
                  contourIndex, (vertexIndex + 1) % vertexCount
               );
               float endY = geometry.vertexY(
                  contourIndex, (vertexIndex + 1) % vertexCount
               );
               this.contourSegments[segmentCount * 5] = this.transformX(startX, startY);
               this.contourSegments[segmentCount * 5 + 1] = this.transformY(startX, startY);
               this.contourSegments[segmentCount * 5 + 2] = this.transformX(endX, endY);
               this.contourSegments[segmentCount * 5 + 3] = this.transformY(endX, endY);
               this.contourSegments[segmentCount * 5 + 4] = contourIndex;
               segmentCount++;
            }
         }

         float bendDistance = parameters.bend()
            * scale
            * transformScale
            * Math.max(0.0F, Math.min(1.0F, bendFraction));
         if (bendDistance > 0.0F) {
            this.requireFramebufferReadBarrier();
         } else if (segmentCount > 0) {
            float padding = parameters.width() * scale * transformScale
               + Math.max(
                  parameters.band() * scale * transformScale,
                  parameters.glowRadius() * scale * transformScale * CONTOUR_GLOW_BOUNDS_MULTIPLIER
               )
               + CONTOUR_BOUNDS_EXTRA_PADDING;
            float left = EMPTY_CONTOUR_MIN_X;
            float top = EMPTY_CONTOUR_MIN_Y;
            float right = EMPTY_CONTOUR_MAX_X;
            float bottom = EMPTY_CONTOUR_MAX_Y;

            for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
               left = Math.min(
                  left, Math.min(this.contourSegments[segmentIndex * 5], this.contourSegments[segmentIndex * 5 + 2])
               );
               top = Math.min(
                  top, Math.min(this.contourSegments[segmentIndex * 5 + 1], this.contourSegments[segmentIndex * 5 + 3])
               );
               right = Math.max(
                  right, Math.max(this.contourSegments[segmentIndex * 5], this.contourSegments[segmentIndex * 5 + 2])
               );
               bottom = Math.max(
                  bottom, Math.max(this.contourSegments[segmentIndex * 5 + 1], this.contourSegments[segmentIndex * 5 + 3])
               );
            }

            this.includeLayerBounds(
               3,
               left - padding,
               top - padding,
               right + padding,
               bottom + padding
            );
         }

         sg.UiRenderer.setGlobalAlpha(this.alpha * this.uniformRevealAlpha());
         sg.UiRenderer.drawContour(
            this.contourSegments,
            segmentCount,
            this.contourParameters,
            contourCount,
            parameters.width() * scale * transformScale,
            parameters.fill(),
            parameters.glow(),
            parameters.glowRadius() * scale * transformScale,
            parameters.under(),
            parameters.band() * scale * transformScale,
            bendDistance,
            parameters.chroma(),
            -1,
            alpha
         );
         sg.UiRenderer.setGlobalAlpha(this.alpha);
      }
   }

   protected final void setGlowPassId(int glowPassId) {
      this.glowPassId = glowPassId;
   }

   private void requireFramebufferReadBarrier() {
      this.flushDeferredBoundary(4);
      this.flushBeforeItems = true;
   }

   @Override
   public void drawMaterialPanel(
      float x, float y, float width, float height, float cornerRadius
   ) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         float transformScale = this.transformScale();
         float clampedRadius = clampCornerRadius(width, height, cornerRadius);
         sg.LiquidGlassRenderer.Material material = this.materialWithShadow(this.materialStyleEnabled ? sg.UiTheme.material() : sg.UiTheme.FLAT_MATERIAL);
         this.includeMaterialBounds(
            x,
            y,
            width,
            height,
            transformScale,
            material
         );
         if (this.revealProgress < 1.0F) {
            sg.UiRenderer.setGlobalAlpha(this.alpha * this.uniformRevealAlpha());
         }

         sg.LiquidGlassRenderer.queueRectangle(
            this.transformX(x, y),
            this.transformY(x, y),
            width * transformScale,
            height * transformScale,
            clampedRadius * transformScale,
            cornerExponent(width, height, clampedRadius),
            transformScale,
            this.materialStyleEnabled ? 1.0F : PANEL_MATERIAL_FALLBACK_OPACITY,
            material
         );
         if (this.revealProgress < 1.0F) {
            sg.UiRenderer.setGlobalAlpha(this.alpha);
         }
      }
   }

   protected final float effectiveDetailAlpha() {
      return this.revealProgress >= 1.0F ? this.alpha : this.alpha * this.detailRevealAlpha;
   }

   @Override
   public void drawBlurredRoundedRect(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      float blurRadius,
      int color
   ) {
      if (color >>> 24 != 0 && !(width <= 0.0F) && !(height <= 0.0F)) {
         float transformScale = this.transformScale();
         float clampedRadius = clampCornerRadius(width, height, cornerRadius);
         float screenX = this.transformX(x, y);
         float screenY = this.transformY(x, y);
         this.applyDetailReveal(
            screenX + width * transformScale / 2.0F,
            screenY + height * transformScale / 2.0F
         );
         screenY += this.revealOffsetY();
         float padding = blurBoundsPadding(Math.max(sg.UiRenderer.defaultBlur(), blurRadius * transformScale));
         this.includeLayerBounds(
            2,
            screenX - padding,
            screenY - padding,
            screenX + width * transformScale + padding,
            screenY + height * transformScale + padding
         );
         if (cornerExponent(width, height, clampedRadius) > BLURRED_SQUIRCLE_EXPONENT_THRESHOLD) {
            sg.UiRenderer.drawBlurredSquircle(
               screenX,
               screenY,
               width * transformScale,
               height * transformScale,
               clampedRadius * transformScale,
               blurRadius * transformScale,
               color
            );
         } else {
            sg.UiRenderer.drawBlurredRoundedRect(
               screenX,
               screenY,
               width * transformScale,
               height * transformScale,
               clampedRadius * transformScale,
               blurRadius * transformScale,
               color
            );
         }
      }
   }

   protected abstract void flushThroughBatchPositions(int[] batchPositions);

   @Override
   public void setPathMaskRectangles(float[] rectangles, int rectangleCount) {
      this.pathMaskRectangleCount = Math.max(0, Math.min(16, rectangleCount));

      for (int rectangleIndex = 0; rectangleIndex < this.pathMaskRectangleCount; rectangleIndex++) {
         float x = rectangles[rectangleIndex * 4];
         float y = rectangles[rectangleIndex * 4 + 1];
         float width = rectangles[rectangleIndex * 4 + 2];
         float height = rectangles[rectangleIndex * 4 + 3];
         this.pathMaskRectangles[rectangleIndex * 4] = this.transformX(x, y);
         this.pathMaskRectangles[rectangleIndex * 4 + 1] = this.transformY(x, y);
         this.pathMaskRectangles[rectangleIndex * 4 + 2] = this.transformX(
            x + width, y + height
         );
         this.pathMaskRectangles[rectangleIndex * 4 + 3] = this.transformY(
            x + width, y + height
         );
      }
   }

   @Override
   public void setRoundedClip(
      float x,
      float y,
      float width,
      float height,
      float topFeather,
      float bottomFeather
   ) {
      if (sg.UiRenderer.hasPendingDraws() || this.itemsPending) {
         flushReasonCounts[3]++;
      }

      this.flush();
      float transformScale = this.transformScale();
      sg.UiRenderer.setClipDirect(
         this.transformX(x, y),
         this.transformY(x, y),
         this.transformX(x + width, y + height),
         this.transformY(x + width, y + height),
         Math.max(0.0F, topFeather * transformScale),
         Math.max(0.0F, bottomFeather * transformScale)
      );
      this.clipActive = true;
   }

   @Override
   public float glowStrength() {
      return this.glowStrength;
   }

   public float materialReach() {
      return sg.UiTheme.material().reach();
   }

   private int findDeferredConflict(
      int layerIndex, float left, float top, float right, float bottom
   ) {
      for (int itemGroupIndex = 0; itemGroupIndex < this.deferredItemGroupCount; itemGroupIndex++) {
         int itemBoundsOffset = itemGroupIndex * 4;
         if (left < this.deferredItemBounds[itemBoundsOffset + 2]
            && right > this.deferredItemBounds[itemBoundsOffset]
            && top < this.deferredItemBounds[itemBoundsOffset + 3]
            && bottom > this.deferredItemBounds[itemBoundsOffset + 1]) {
            return 2;
         }
      }

      int upperLayerMask = 64 - (1 << layerIndex + 1);

      for (int groupIndex = 0; groupIndex < this.deferredGroupStart; groupIndex++) {
         int occupiedUpperLayerMask = this.groupLayerMasks[groupIndex] & upperLayerMask;
         if (occupiedUpperLayerMask != 0) {
            for (int upperLayerIndex = layerIndex + 1; upperLayerIndex < 6; upperLayerIndex++) {
               if ((occupiedUpperLayerMask & 1 << upperLayerIndex) != 0) {
                  int layerBoundsOffset = (groupIndex * 6 + upperLayerIndex) * 4;
                  if (left < this.groupLayerBounds[layerBoundsOffset + 2]
                     && right > this.groupLayerBounds[layerBoundsOffset]
                     && top < this.groupLayerBounds[layerBoundsOffset + 3]
                     && bottom > this.groupLayerBounds[layerBoundsOffset + 1]) {
                     return 1;
                  }
               }
            }
         }
      }

      return -1;
   }

   @Override
   public void drawCenteredCircle(float centerX, float centerY, float diameter, int color) {
      if (color >>> 24 != 0) {
         float scaledDiameter = diameter * this.transformScale();
         float screenCenterX = this.transformX(centerX, centerY);
         float screenCenterY = this.transformY(centerX, centerY);
         this.applyDetailReveal(screenCenterX, screenCenterY);
         float padding = blurBoundsPadding(sg.UiRenderer.defaultBlur()) + scaledDiameter / 2.0F;
         this.includeLayerBounds(
            2,
            screenCenterX - padding,
            screenCenterY + this.revealOffsetY() - padding,
            screenCenterX + padding,
            screenCenterY + this.revealOffsetY() + padding
         );
         sg.UiRenderer.drawEllipse(
            screenCenterX - scaledDiameter / 2.0F,
            screenCenterY + this.revealOffsetY() - scaledDiameter / 2.0F,
            scaledDiameter,
            scaledDiameter,
            color,
            color,
            0.0F
         );
      }
   }

   private static sg.LiquidGlassRenderer.Material materialWithMerge(sg.LiquidGlassRenderer.Material baseMaterial, float mergeDistance) {
      return new sg.LiquidGlassRenderer.Material(
         baseMaterial.tint(),
         baseMaterial.shade(),
         baseMaterial.saturation(),
         baseMaterial.ceiling(),
         baseMaterial.blur(),
         baseMaterial.specular(),
         baseMaterial.innerShadow(),
         baseMaterial.rim(),
         baseMaterial.refract(),
         baseMaterial.edge(),
         baseMaterial.sheen(),
         baseMaterial.shadow(),
         baseMaterial.shadowBlur(),
         baseMaterial.shadowDrop(),
         baseMaterial.chroma(),
         baseMaterial.lens(),
         mergeDistance,
         baseMaterial.glare()
      );
   }

   private void drawRoundedRectGradient(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      int topColor,
      int bottomColor
   ) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         float transformScale = this.transformScale();
         float clampedRadius = clampCornerRadius(width, height, cornerRadius);
         float screenX = this.transformX(x, y);
         float screenY = this.transformY(x, y);
         float scaledWidth = width * transformScale;
         float scaledHeight = height * transformScale;
         float scaledRadius = clampedRadius * transformScale;
         this.applyDetailReveal(screenX + scaledWidth / 2.0F, screenY + scaledHeight / 2.0F);
         screenY += this.revealOffsetY();
         float padding = blurBoundsPadding(sg.UiRenderer.defaultBlur());
         this.includeLayerBounds(
            2,
            screenX - padding,
            screenY - padding,
            screenX + scaledWidth + padding,
            screenY + scaledHeight + padding
         );
         if (cornerExponent(width, height, clampedRadius) > SQUIRCLE_FILL_EXPONENT_THRESHOLD) {
            sg.UiRenderer.drawSquircle(
               screenX,
               screenY,
               scaledWidth,
               scaledHeight,
               scaledRadius,
               topColor,
               bottomColor,
               topColor,
               bottomColor
            );
         } else {
            sg.UiRenderer.drawRoundedRect(
               screenX,
               screenY,
               scaledWidth,
               scaledHeight,
               scaledRadius,
               scaledRadius,
               scaledRadius,
               scaledRadius,
               topColor,
               bottomColor,
               topColor,
               bottomColor
            );
         }
      }
   }

   protected abstract void renderDeferredItems();

   private static float smoothstep(float progress) {
      float clampedProgress = Math.max(0.0F, Math.min(1.0F, progress));
      return clampedProgress * clampedProgress * (SMOOTHSTEP_CUBIC_COEFFICIENT - 2.0F * clampedProgress);
   }

   @Override
   public void setTextSlant(float textSlant) {
      this.textSlant = textSlant;
   }

   private sg.LiquidGlassRenderer.Material mergedMaterial(float mergeDistance) {
      sg.LiquidGlassRenderer.Material baseMaterial = this.materialWithShadow(this.materialStyleEnabled ? sg.UiTheme.material() : sg.UiTheme.FLAT_MATERIAL);

      for (int cacheIndex = 0; cacheIndex < this.mergeCacheSize; cacheIndex++) {
         if (this.cachedMergeValues[cacheIndex] == mergeDistance && this.cachedBaseMaterials[cacheIndex] == baseMaterial) {
            return this.cachedMergedMaterials[cacheIndex];
         }
      }

      sg.LiquidGlassRenderer.Material mergedMaterial = materialWithMerge(baseMaterial, mergeDistance);
      int cacheSlot = this.mergeCacheSize < this.cachedMergeValues.length ? this.mergeCacheSize++ : 0;
      this.cachedMergeValues[cacheSlot] = mergeDistance;
      this.cachedBaseMaterials[cacheSlot] = baseMaterial;
      this.cachedMergedMaterials[cacheSlot] = mergedMaterial;
      return mergedMaterial;
   }
}
