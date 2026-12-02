package sg;

public final class KeystrokesHudRenderer {
   private static final float ръ = 25.0F;
   private static final float ря = 3.0F;
   private static final float рЭ = 4.0F;
   private static final float рД = 4.0F;
   private static final float р弟 = 8.0F;
   private static final float рт = 20.0F;
   private static final float р7 = 11.0F;
   private static final String[] MOVEMENT_LABELS = new String[]{sg.KeystrokesHudRenderer.FORWARD_LABEL, sg.KeystrokesHudRenderer.LEFT_LABEL, sg.KeystrokesHudRenderer.BACK_LABEL, sg.KeystrokesHudRenderer.RIGHT_LABEL};
   private final sg.SpringFloatAnimation[] keyPressSprings = new sg.SpringFloatAnimation[7];
   private final sg.SpringFloatAnimation[] keyFadeSprings = new sg.SpringFloatAnimation[7];
   private final sg.SpringFloatAnimation mouseVisibilitySpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
   private final sg.SpringFloatAnimation spaceVisibilitySpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
   private final sg.AnimatedTabularText leftCpsText = sg.AnimatedTabularText.withoutGlyphTransitions();
   private final sg.AnimatedTabularText rightCpsText = sg.AnimatedTabularText.withoutGlyphTransitions();
   private float lastHeight;
   private static final float INITIAL_HEIGHT = 61.0F;
   private static final float WIDTH = 89.0F;
   private static final float MOVEMENT_ROW_Y = 32.0F;
   private static final float MOVEMENT_KEY_HEIGHT_FOR_MOUSE_Y = 25.0F;
   private static final float MOUSE_ROW_GAP = 3.0F;
   private static final float MOUSE_ROW_HEIGHT_FOR_SPACE_Y = 23.0F;
   private static final float MOVEMENT_ROW_HEIGHT = 25.0F;
   private static final float MOUSE_ROW_HEIGHT_FOR_TOTAL = 23.0F;
   private static final float SPACE_ROW_HEIGHT_FOR_TOTAL = 14.0F;
   private static final float TOTAL_BOTTOM_PADDING = 4.0F;
   private static final float TOP_KEY_BASE_X = 25.0F;
   private static final float TOP_KEY_EXTRA_X = 3.0F;
   private static final float TOP_PANEL_WIDTH = 33.0F;
   private static final float TOP_PANEL_HEIGHT = 34.0F;
   private static final float TOP_PANEL_CORNER_RADIUS = 8.0F;
   private static final float TOP_PANEL_BLUR_RADIUS = 8.0F;
   private static final float BOTTOM_PANEL_INSET_Y = 4.0F;
   private static final float BOTTOM_PANEL_HEIGHT_PADDING = 4.0F;
   private static final float BOTTOM_PANEL_CORNER_RADIUS = 8.0F;
   private static final float BOTTOM_PANEL_BLUR_RADIUS = 8.0F;
   private static final float LABEL_TEXT_SLANT = 0.012F;
   private static final float FORWARD_KEY_PADDING_X = 4.0F;
   private static final float FORWARD_KEY_OFFSET_X = 25.0F;
   private static final float FORWARD_KEY_GAP_X = 3.0F;
   private static final float FORWARD_KEY_PADDING_Y = 4.0F;
   private static final float FORWARD_KEY_WIDTH = 25.0F;
   private static final float FORWARD_KEY_HEIGHT = 25.0F;
   private static final float LOWER_KEY_PADDING_X = 4.0F;
   private static final float LOWER_KEY_STEP_X = 28.0F;
   private static final float LOWER_KEY_WIDTH = 25.0F;
   private static final float LOWER_KEY_HEIGHT = 25.0F;
   private static final float MOUSE_CLIP_MIN_VISIBILITY = 0.004F;
   private static final float MOUSE_CLIP_MAX_VISIBILITY = 0.999F;
   private static final float SPACE_CLIP_MIN_VISIBILITY = 0.004F;
   private static final float SPACE_CLIP_MAX_VISIBILITY = 0.999F;
   private static final float MOUSE_KEY_WIDTH = 39.0F;
   private static final float LEFT_GLOW_PADDING_X = 4.0F;
   private static final float LEFT_GLOW_HEIGHT = 20.0F;
   private static final float RIGHT_GLOW_PADDING_X = 4.0F;
   private static final float RIGHT_GLOW_KEY_GAP = 3.0F;
   private static final float RIGHT_GLOW_HEIGHT = 20.0F;
   private static final float SPACE_GLOW_PADDING_X = 4.0F;
   private static final float SPACE_GLOW_WIDTH = 81.0F;
   private static final float SPACE_GLOW_HEIGHT = 11.0F;
   private static final float OPTIONAL_CLIP_START_OFFSET = 25.0F;
   private static final float OPTIONAL_CLIP_HEIGHT_OFFSET = 25.0F;
   private static final float MOUSE_DRAW_THRESHOLD = 0.004F;
   private static final float LEFT_MOUSE_PADDING_X = 4.0F;
   private static final String LEFT_MOUSE_LABEL = "ЛКМ";
   private static final float RIGHT_MOUSE_PADDING_X = 4.0F;
   private static final float MOUSE_KEY_GAP = 3.0F;
   private static final String RIGHT_MOUSE_LABEL = "ПКМ";
   private static final float SPACE_DRAW_THRESHOLD = 0.004F;
   private static final float SPACE_PADDING_X = 4.0F;
   private static final float SPACE_KEY_WIDTH = 81.0F;
   private static final float SPACE_KEY_HEIGHT = 11.0F;
   private static final float SPACE_LINE_WIDTH = 18.0F;
   private static final float SPACE_LINE_CENTER_Y = 5.5F;
   private static final float SPACE_LINE_HALF_HEIGHT = 0.75F;
   private static final float SPACE_LINE_HEIGHT = 1.5F;
   private static final float SPACE_LINE_CORNER_RADIUS = 0.75F;
   private static final int SPACE_LINE_IDLE_COLOR = -7566191;
   private static final int SPACE_LINE_PRESSED_COLOR = -15987698;
   private static final float CONTOUR_GROUP_PADDING = 8.0F;
   private static final float CONTOUR_MOVEMENT_ROW_Y = 32.0F;
   private static final float CONTOUR_TOP_KEY_X = 28.0F;
   private static final float CONTOUR_TOP_KEY_WIDTH = 25.0F;
   private static final float CONTOUR_TOP_KEY_EXTRA_WIDTH = 8.0F;
   private static final float CONTOUR_TOP_PANEL_HEIGHT = 34.0F;
   private static final float CONTOUR_TOP_CORNER_RADIUS = 8.0F;
   private static final float CONTOUR_BOTTOM_INSET_Y = 4.0F;
   private static final float CONTOUR_BOTTOM_CORNER_RADIUS = 8.0F;
   private static final float HIT_TEST_MIN_SCALE = 1.0E-4F;
   private static final float HIT_TEST_MOVEMENT_ROW_Y = 32.0F;
   private static final float HIT_TEST_BOTTOM_INSET_Y = 4.0F;
   private static final float HIT_TEST_TOP_KEY_X = 28.0F;
   private static final float HIT_TEST_TOP_KEY_WIDTH = 25.0F;
   private static final float HIT_TEST_TOP_KEY_EXTRA_WIDTH = 8.0F;
   private static final float HIT_TEST_TOP_HEIGHT_REDUCTION = 4.0F;
   private static final float KEY_GLOW_PRESS_THRESHOLD = 0.01F;
   private static final float KEY_GLOW_ALPHA_THRESHOLD = 0.004F;
   private static final float KEY_GLOW_SHRINK_FACTOR = 0.07F;
   private static final float KEY_GLOW_CORNER_RADIUS = 4.0F;
   private static final float KEY_GLOW_OPACITY = 0.32F;
   private static final float KEY_DRAW_ALPHA_THRESHOLD = 0.004F;
   private static final float KEY_SHRINK_FACTOR = 0.07F;
   private static final float KEY_BLUR_PRESS_THRESHOLD = 0.01F;
   private static final float KEY_BLUR_CORNER_RADIUS = 4.0F;
   private static final float KEY_BLUR_RADIUS = 5.0F;
   private static final int KEY_BLUR_COLOR = 1509949439;
   private static final float KEY_BACKGROUND_CORNER_RADIUS = 4.0F;
   private static final int KEY_IDLE_BACKGROUND_COLOR = 184549375;
   private static final float KEY_DRAW_GLOW_THRESHOLD = 0.01F;
   private static final float KEY_DRAW_GLOW_CORNER_RADIUS = 4.0F;
   private static final float KEY_DRAW_GLOW_OPACITY = 0.32F;
   private static final float KEY_STROKE_CORNER_RADIUS = 4.0F;
   private static final int KEY_IDLE_STROKE_COLOR = 318767103;
   private static final int KEY_PRESSED_STROKE_COLOR = 872415231;
   private static final float KEY_LABEL_FONT_SIZE = 6.6F;
   private static final int KEY_IDLE_LABEL_COLOR = -4210752;
   private static final int KEY_PRESSED_LABEL_COLOR = -15987698;
   private static final float MOUSE_KEY_HEIGHT = 20.0F;
   private static final float MOUSE_TEXT_CENTER_Y = 10.0F;
   private static final float MOUSE_TEXT_SHRINK_FACTOR = 0.07F;
   private static final float CPS_FONT_SIZE = 6.6F;
   private static final float MOUSE_LABEL_FONT_SIZE = 4.6F;
   private static final int CPS_PRESSED_COLOR = -15987698;
   private static final int MOUSE_LABEL_IDLE_COLOR = -7566191;
   private static final int MOUSE_LABEL_PRESSED_COLOR = -15987698;
   private static final String CPS_MEASURE_SUFFIX = " CPS";
   private static final float CPS_NUMBER_BASELINE_OFFSET = 2.6F;
   private static final String CPS_DRAW_SUFFIX = " CPS";
   private static final float CPS_SUFFIX_BASELINE_OFFSET = 2.2F;
   private static final float MOUSE_LABEL_Y_OFFSET = 4.6F;
   private static final String FORWARD_LABEL = "W";
   private static final String LEFT_LABEL = "A";
   private static final String BACK_LABEL = "S";
   private static final String RIGHT_LABEL = "D";

   public void render(
      sg.UiRenderBackend backend,
      float x,
      float y,
      sg.KeystrokesHudRenderer.Data data,
      float[] dimensions
   ) {
      float mouseVisibility = this.mouseVisibilitySpring.update(data.mouse() ? 1.0F : 0.0F);
      float spaceVisibility = this.spaceVisibilitySpring.update(data.spaceBar() ? 1.0F : 0.0F);
      float width = width();
      float movementRowY = MOVEMENT_ROW_Y;
      float mouseRowY = movementRowY + MOVEMENT_KEY_HEIGHT_FOR_MOUSE_Y + MOUSE_ROW_GAP;
      float spaceRowY = mouseRowY + MOUSE_ROW_HEIGHT_FOR_SPACE_Y * mouseVisibility;
      float height = movementRowY + MOVEMENT_ROW_HEIGHT + MOUSE_ROW_HEIGHT_FOR_TOTAL * mouseVisibility + SPACE_ROW_HEIGHT_FOR_TOTAL * spaceVisibility + TOTAL_BOTTOM_PADDING;
      dimensions[0] = width;
      dimensions[1] = height;
      this.lastHeight = height;
      float topPanelX = x + TOP_KEY_BASE_X + TOP_KEY_EXTRA_X;
      backend.drawMergedMaterialPanel(topPanelX, y, TOP_PANEL_WIDTH, TOP_PANEL_HEIGHT, TOP_PANEL_CORNER_RADIUS, TOP_PANEL_BLUR_RADIUS);
      backend.drawMergedMaterialPanel(
         x,
         y + movementRowY - BOTTOM_PANEL_INSET_Y,
         width,
         height - movementRowY + BOTTOM_PANEL_HEIGHT_PADDING,
         BOTTOM_PANEL_CORNER_RADIUS,
         BOTTOM_PANEL_BLUR_RADIUS
      );
      float[] pressAlphas = new float[7];
      float[] pressProgress = new float[7];

      for (int keyIndex = 0; keyIndex < 7; keyIndex++) {
         boolean pressed = keyIndex < data.down().length
            && data.down()[keyIndex];
         if (pressed) {
            this.keyFadeSprings[keyIndex].snapTo(1.0F);
            pressAlphas[keyIndex] = 1.0F;
         } else {
            pressAlphas[keyIndex] = Math.max(
               0.0F, Math.min(1.0F, this.keyFadeSprings[keyIndex].update(0.0F))
            );
         }

         pressProgress[keyIndex] = this.keyPressSprings[keyIndex].update(pressed ? 1.0F : 0.0F);
      }

      float savedTextSlant = backend.textSlant();
      backend.setTextSlant(LABEL_TEXT_SLANT);
      drawKey(
         backend,
         x + FORWARD_KEY_PADDING_X + FORWARD_KEY_OFFSET_X + FORWARD_KEY_GAP_X,
         y + FORWARD_KEY_PADDING_Y,
         FORWARD_KEY_WIDTH,
         FORWARD_KEY_HEIGHT,
         pressAlphas[0],
         pressProgress[0],
         MOVEMENT_LABELS[0],
         1.0F
      );

      for (int keyIndex = 1; keyIndex < 4; keyIndex++) {
         drawKey(
            backend,
            x + LOWER_KEY_PADDING_X + LOWER_KEY_STEP_X * (keyIndex - 1),
            y + movementRowY,
            LOWER_KEY_WIDTH,
            LOWER_KEY_HEIGHT,
            pressAlphas[keyIndex],
            pressProgress[keyIndex],
            MOVEMENT_LABELS[keyIndex],
            1.0F
         );
      }

      boolean clipOptionalRows = mouseVisibility > MOUSE_CLIP_MIN_VISIBILITY && mouseVisibility < MOUSE_CLIP_MAX_VISIBILITY
         || spaceVisibility > SPACE_CLIP_MIN_VISIBILITY && spaceVisibility < SPACE_CLIP_MAX_VISIBILITY;
      float mouseKeyWidth = MOUSE_KEY_WIDTH;
      if (clipOptionalRows) {
         drawKeyGlow(
            backend,
            x + LEFT_GLOW_PADDING_X,
            y + mouseRowY,
            mouseKeyWidth,
            LEFT_GLOW_HEIGHT,
            pressAlphas[4],
            pressProgress[4],
            mouseVisibility * mouseVisibility
         );
         drawKeyGlow(
            backend,
            x + RIGHT_GLOW_PADDING_X + mouseKeyWidth + RIGHT_GLOW_KEY_GAP,
            y + mouseRowY,
            mouseKeyWidth,
            RIGHT_GLOW_HEIGHT,
            pressAlphas[5],
            pressProgress[5],
            mouseVisibility * mouseVisibility
         );
         drawKeyGlow(
            backend,
            x + SPACE_GLOW_PADDING_X,
            y + spaceRowY,
            SPACE_GLOW_WIDTH,
            SPACE_GLOW_HEIGHT,
            pressAlphas[6],
            pressProgress[6],
            spaceVisibility * spaceVisibility
         );
         backend.setClip(
            x,
            y + movementRowY + OPTIONAL_CLIP_START_OFFSET,
            width,
            Math.max(0.0F, height - movementRowY - OPTIONAL_CLIP_HEIGHT_OFFSET - 2.0F),
            0.0F
         );
      }

      if (mouseVisibility > MOUSE_DRAW_THRESHOLD) {
         float mouseAlpha = mouseVisibility * mouseVisibility;
         drawMouseKey(
            backend,
            x + LEFT_MOUSE_PADDING_X,
            y + mouseRowY,
            mouseKeyWidth,
            pressAlphas[4],
            pressProgress[4],
            LEFT_MOUSE_LABEL,
            data.cpsLeft(),
            this.leftCpsText,
            mouseAlpha
         );
         drawMouseKey(
            backend,
            x + RIGHT_MOUSE_PADDING_X + mouseKeyWidth + MOUSE_KEY_GAP,
            y + mouseRowY,
            mouseKeyWidth,
            pressAlphas[5],
            pressProgress[5],
            RIGHT_MOUSE_LABEL,
            data.cpsRight(),
            this.rightCpsText,
            mouseAlpha
         );
      }

      if (spaceVisibility > SPACE_DRAW_THRESHOLD) {
         float spaceAlpha = spaceVisibility * spaceVisibility;
         drawKey(
            backend,
            x + SPACE_PADDING_X,
            y + spaceRowY,
            SPACE_KEY_WIDTH,
            SPACE_KEY_HEIGHT,
            pressAlphas[6],
            pressProgress[6],
            "",
            spaceAlpha
         );
         float spaceLineWidth = SPACE_LINE_WIDTH;
         float spaceLineX = x + width / 2.0F - spaceLineWidth / 2.0F;
         float spaceLineY = y + spaceRowY + SPACE_LINE_CENTER_Y;
         backend.drawRoundedRect(
            spaceLineX,
            spaceLineY - SPACE_LINE_HALF_HEIGHT,
            spaceLineWidth,
            SPACE_LINE_HEIGHT,
            SPACE_LINE_CORNER_RADIUS,
            sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(SPACE_LINE_IDLE_COLOR, SPACE_LINE_PRESSED_COLOR, pressAlphas[6]), spaceAlpha)
         );
      }

      if (clipOptionalRows) {
         backend.clearClip();
      }

      backend.setTextSlant(savedTextSlant);
   }

   public boolean containsPoint(
      float x, float y, float scale, float pointX, float pointY
   ) {
      float safeScale = Math.max(HIT_TEST_MIN_SCALE, scale);
      float localX = (pointX - x) / safeScale;
      float localY = (pointY - y) / safeScale;
      float padding = 1.0F;
      float movementRowY = HIT_TEST_MOVEMENT_ROW_Y;
      boolean insideBottomPanel = localX >= -padding
         && localX <= width() + padding
         && localY >= movementRowY - HIT_TEST_BOTTOM_INSET_Y - padding
         && localY <= this.lastHeight + padding;
      float topKeyX = HIT_TEST_TOP_KEY_X;
      boolean insideTopPanel = localX >= topKeyX - padding
         && localX <= topKeyX + HIT_TEST_TOP_KEY_WIDTH + HIT_TEST_TOP_KEY_EXTRA_WIDTH + padding
         && localY >= -padding
         && localY <= movementRowY - HIT_TEST_TOP_HEIGHT_REDUCTION;
      return insideBottomPanel || insideTopPanel;
   }

   public KeystrokesHudRenderer() {
      this.lastHeight = INITIAL_HEIGHT;

      for (int keyIndex = 0; keyIndex < this.keyPressSprings.length; keyIndex++) {
         this.keyPressSprings[keyIndex] = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, 0.0F);
         this.keyFadeSprings[keyIndex] = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      }
   }

   private static void drawKeyGlow(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height,
      float pressAlpha,
      float pressProgress,
      float alpha
   ) {
      if (!(pressAlpha <= KEY_GLOW_PRESS_THRESHOLD) && !(alpha <= KEY_GLOW_ALPHA_THRESHOLD)) {
         backend.pushScale(
            x + width / 2.0F, y + height / 2.0F, 1.0F - KEY_GLOW_SHRINK_FACTOR * pressProgress
         );
         backend.drawRoundedGlow(
            x,
            y,
            width,
            height,
            KEY_GLOW_CORNER_RADIUS,
            -1,
            KEY_GLOW_OPACITY * pressAlpha * alpha
         );
         backend.popTransform();
      }
   }

   public static float width() {
      return WIDTH;
   }

   public void appendContour(sg.UiContourGeometry contour, float x, float y, float scale) {
      contour.beginGroup(CONTOUR_GROUP_PADDING * scale);
      float movementRowY = CONTOUR_MOVEMENT_ROW_Y;
      float topKeyX = CONTOUR_TOP_KEY_X;
      contour.addRoundedRectangle(
         x + topKeyX * scale,
         y,
         x + (topKeyX + CONTOUR_TOP_KEY_WIDTH + CONTOUR_TOP_KEY_EXTRA_WIDTH) * scale,
         y + CONTOUR_TOP_PANEL_HEIGHT * scale,
         CONTOUR_TOP_CORNER_RADIUS * scale
      );
      contour.addRoundedRectangle(
         x,
         y + (movementRowY - CONTOUR_BOTTOM_INSET_Y) * scale,
         x + width() * scale,
         y + this.lastHeight * scale,
         CONTOUR_BOTTOM_CORNER_RADIUS * scale
      );
   }

   private static void drawKey(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height,
      float pressAlpha,
      float pressProgress,
      String label,
      float alpha
   ) {
      if (!(alpha <= KEY_DRAW_ALPHA_THRESHOLD)) {
         float centerX = x + width / 2.0F;
         float centerY = y + height / 2.0F;
         backend.pushScale(centerX, centerY, 1.0F - KEY_SHRINK_FACTOR * pressProgress);
         if (pressAlpha > KEY_BLUR_PRESS_THRESHOLD) {
            backend.drawBlurredRoundedRect(
               x,
               y,
               width,
               height,
               KEY_BLUR_CORNER_RADIUS,
               KEY_BLUR_RADIUS,
               sg.UiTheme.multiplyAlpha(KEY_BLUR_COLOR, pressAlpha * alpha)
            );
         }

         backend.drawRoundedRect(
            x,
            y,
            width,
            height,
            KEY_BACKGROUND_CORNER_RADIUS,
            sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(KEY_IDLE_BACKGROUND_COLOR, -1, pressAlpha), alpha)
         );
         if (pressAlpha > KEY_DRAW_GLOW_THRESHOLD) {
            backend.drawRoundedGlow(
               x,
               y,
               width,
               height,
               KEY_DRAW_GLOW_CORNER_RADIUS,
               -1,
               KEY_DRAW_GLOW_OPACITY * pressAlpha * alpha
            );
         }

         backend.drawRoundedStroke(
            x,
            y,
            width,
            height,
            KEY_STROKE_CORNER_RADIUS,
            1.0F,
            sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(KEY_IDLE_STROKE_COLOR, KEY_PRESSED_STROKE_COLOR, pressAlpha), alpha)
         );
         if (!label.isEmpty()) {
            float fontSize = KEY_LABEL_FONT_SIZE;
            sg.HudWidgetPrimitives.renderText(
               backend,
               label,
               centerX - backend.textWidth(label, fontSize) / 2.0F,
               centerY,
               fontSize,
               sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(KEY_IDLE_LABEL_COLOR, KEY_PRESSED_LABEL_COLOR, pressAlpha), alpha)
            );
         }

         backend.popTransform();
      }
   }

   private static void drawMouseKey(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float pressAlpha,
      float pressProgress,
      String label,
      int cps,
      sg.AnimatedTabularText animatedText,
      float alpha
   ) {
      drawKey(
         backend,
         x,
         y,
         width,
         MOUSE_KEY_HEIGHT,
         pressAlpha,
         pressProgress,
         "",
         alpha
      );
      float centerX = x + width / 2.0F;
      float centerY = y + MOUSE_TEXT_CENTER_Y;
      backend.pushScale(centerX, centerY, 1.0F - MOUSE_TEXT_SHRINK_FACTOR * pressProgress);
      String cpsText = String.valueOf(Math.max(0, cps));
      float cpsFontSize = CPS_FONT_SIZE;
      float labelFontSize = MOUSE_LABEL_FONT_SIZE;
      int cpsColor = sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(-1, CPS_PRESSED_COLOR, pressAlpha), alpha);
      int labelColor = sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(MOUSE_LABEL_IDLE_COLOR, MOUSE_LABEL_PRESSED_COLOR, pressAlpha), alpha);
      float cpsWidth = animatedText.measureAnimatedWidth(backend, cpsText, cpsFontSize);
      float suffixWidth = backend.textWidth(CPS_MEASURE_SUFFIX, labelFontSize);
      animatedText.render(
         backend,
         cpsText,
         centerX - (cpsWidth + suffixWidth) / 2.0F,
         sg.UiTextHelpers.centerToBaselineY(centerY - CPS_NUMBER_BASELINE_OFFSET, cpsFontSize),
         cpsFontSize,
         cpsColor,
         0
      );
      backend.drawText(
         CPS_DRAW_SUFFIX,
         centerX - (cpsWidth + suffixWidth) / 2.0F + cpsWidth,
         sg.UiTextHelpers.centerToBaselineY(centerY - CPS_SUFFIX_BASELINE_OFFSET, labelFontSize),
         labelFontSize,
         labelColor
      );
      sg.HudWidgetPrimitives.renderText(
         backend,
         label,
         centerX - backend.textWidth(label, labelFontSize) / 2.0F,
         centerY + MOUSE_LABEL_Y_OFFSET,
         labelFontSize,
         labelColor
      );
      backend.popTransform();
   }

   public record Data(boolean[] down, boolean mouse, boolean spaceBar, int cpsLeft, int cpsRight) {
   }
}
