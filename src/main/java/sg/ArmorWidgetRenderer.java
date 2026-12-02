package sg;

public final class ArmorWidgetRenderer {
   private static final float IЖ = 20.0F;
   private static final float IЩ = 22.0F;
   private static final float Il = 3.0F;
   private static final float IВ = 8.0F;
   private static final float I9 = 2.0F;
   private static final String Йй = "∞";
   private static final float Iх = 5.0F;
   private static final float IЫ = 0.25F;
   private static final float IУ = 0.1F;
   private static final long рК = 700L;
   private static final long р4 = 900L;
   private final sg.SpringFloatAnimation orientationSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
   private final sg.SpringFloatAnimation[] presenceSprings = new sg.SpringFloatAnimation[4];
   private final sg.SpringFloatAnimation[] durabilitySprings = new sg.SpringFloatAnimation[4];
   private final Object[] lastItems = new Object[4];
   private final boolean[] wasLowDurability = new boolean[4];
   private final boolean[] wasPresent = new boolean[4];
   private final float[] lastDurability;
   private final long[] breakPulseAtMillis;
   private long lastRenderMillis;
   private final long[] warningPulseAtMillis;
   private static final float INITIAL_DURABILITY_0 = -1.0F;
   private static final float INITIAL_DURABILITY_1 = -1.0F;
   private static final float INITIAL_DURABILITY_2 = -1.0F;
   private static final float INITIAL_DURABILITY_3 = -1.0F;
   private static final long INITIAL_BREAK_TIME_0 = -4611686018427387904L;
   private static final long INITIAL_BREAK_TIME_1 = -4611686018427387904L;
   private static final long INITIAL_BREAK_TIME_2 = -4611686018427387904L;
   private static final long INITIAL_BREAK_TIME_3 = -4611686018427387904L;
   private static final long INITIAL_RENDER_TIME = -4611686018427387904L;
   private static final long INITIAL_WARNING_TIME_0 = -4611686018427387904L;
   private static final long INITIAL_WARNING_TIME_1 = -4611686018427387904L;
   private static final long INITIAL_WARNING_TIME_2 = -4611686018427387904L;
   private static final long INITIAL_WARNING_TIME_3 = -4611686018427387904L;
   private static final float HORIZONTAL_WIDTH = 97.0F;
   private static final float HORIZONTAL_HEIGHT = 30.0F;
   private static final float VERTICAL_WIDTH = 28.0F;
   private static final float VERTICAL_HEIGHT = 105.0F;
   private static final long HISTORY_RESET_MILLIS = 1000L;
   private static final float RESET_UNKNOWN_DURABILITY = -1.0F;
   private static final float RESET_LOW_DURABILITY_THRESHOLD = 0.25F;
   private static final float HORIZONTAL_X_INSET = 4.0F;
   private static final float HORIZONTAL_SLOT_STRIDE = 23.0F;
   private static final float HORIZONTAL_Y_INSET = 4.0F;
   private static final float VERTICAL_X_INSET = 4.0F;
   private static final float VERTICAL_Y_INSET = 4.0F;
   private static final float VERTICAL_SLOT_STRIDE = 25.0F;
   private static final float BREAK_PRESENCE_THRESHOLD = 0.9F;
   private static final float BREAK_DURABILITY_THRESHOLD = 0.1F;
   private static final float UNKNOWN_DURABILITY = -1.0F;
   private static final float SLOT_WIDTH = 20.0F;
   private static final float SLOT_HEIGHT = 22.0F;
   private static final float EMPTY_ICON_VISIBILITY_THRESHOLD = 0.02F;
   private static final float EMPTY_ICON_X_INSET = 6.5F;
   private static final float EMPTY_ICON_Y_INSET = 11.0F;
   private static final float EMPTY_ICON_SIZE = 7.0F;
   private static final int EMPTY_ICON_COLOR = -7566191;
   private static final float EMPTY_ICON_OPACITY = 0.55F;
   private static final float BREAK_PULSE_MILLIS = 700.0F;
   private static final float BREAK_PULSE_THRESHOLD = 0.01F;
   private static final float BREAK_STROKE_WIDTH = 20.0F;
   private static final float BREAK_STROKE_HEIGHT = 22.0F;
   private static final float BREAK_STROKE_RADIUS = 4.5F;
   private static final float BREAK_STROKE_THICKNESS = 1.2F;
   private static final int BREAK_STROKE_COLOR = -42414;
   private static final float BREAK_STROKE_OPACITY = 0.85F;
   private static final float BREAK_GLOW_WIDTH = 20.0F;
   private static final float BREAK_GLOW_HEIGHT = 22.0F;
   private static final float BREAK_GLOW_RADIUS = 4.5F;
   private static final int BREAK_GLOW_COLOR = -42414;
   private static final float BREAK_GLOW_OPACITY = 0.4F;
   private static final float ITEM_SIZE = 12.0F;
   private static final float ITEM_X_INSET = 6.0F;
   private static final float ITEM_CELL_HEIGHT = 22.0F;
   private static final float DISPLAY_UNKNOWN_DURABILITY = -1.0F;
   private static final float BAR_PRESENCE_THRESHOLD = 0.01F;
   private static final float LOW_DURABILITY_THRESHOLD = 0.25F;
   private static final float WARNING_PRESENCE_THRESHOLD = 0.99F;
   private static final float LOW_BAR_COLOR_THRESHOLD = 0.25F;
   private static final int LOW_DURABILITY_COLOR = -42414;
   private static final float BAR_X_INSET = 4.0F;
   private static final float BAR_Y_OFFSET = 8.0F;
   private static final float BAR_WIDTH = 12.0F;
   private static final float WARNING_PULSE_MILLIS = 900.0F;
   private static final float WARNING_PULSE_THRESHOLD = 0.01F;
   private static final float WARNING_STROKE_WIDTH = 20.0F;
   private static final float WARNING_STROKE_HEIGHT = 22.0F;
   private static final float WARNING_STROKE_RADIUS = 4.5F;
   private static final float WARNING_STROKE_THICKNESS = 1.2F;
   private static final int WARNING_STROKE_COLOR = -42414;
   private static final float WARNING_STROKE_OPACITY = 0.85F;
   private static final float WARNING_GLOW_WIDTH = 20.0F;
   private static final float WARNING_GLOW_HEIGHT = 22.0F;
   private static final float WARNING_GLOW_RADIUS = 4.5F;
   private static final int WARNING_GLOW_COLOR = -42414;
   private static final float WARNING_GLOW_OPACITY = 0.35F;
   private static final float INFINITY_PRESENCE_THRESHOLD = 0.01F;
   private static final String MEASURE_INFINITY_LABEL = "∞";
   private static final float INFINITY_MEASURE_SIZE = 5.0F;
   private static final String INFINITY_LABEL = "∞";
   private static final float INFINITY_CELL_WIDTH = 20.0F;
   private static final float INFINITY_Y_OFFSET = 8.0F;
   private static final float INFINITY_TEXT_SIZE = 5.0F;
   private static final int INFINITY_COLOR = -4210752;
   private static final float BACK_CUBIC_COEFFICIENT = 2.70158F;
   private static final float BACK_QUADRATIC_COEFFICIENT = 1.70158F;
   private static final float ITEM_PRESENCE_THRESHOLD = 0.01F;
   private static final float BASE_ITEM_HALF_SIZE = 8.0F;
   private static final float ITEM_MIN_SCALE = 0.75F;
   private static final float ITEM_SCALE_DELTA = 0.25F;
   private static final float ITEM_HALF_WIDTH = 8.0F;
   private static final float ITEM_HALF_HEIGHT = 8.0F;

   private static float easeOutBack(float progress) {
      float shiftedProgress = Math.max(0.0F, Math.min(1.0F, progress)) - 1.0F;
      return 1.0F
         + BACK_CUBIC_COEFFICIENT * shiftedProgress * shiftedProgress * shiftedProgress
         + BACK_QUADRATIC_COEFFICIENT * shiftedProgress * shiftedProgress;
   }

   public void render(
      sg.UiRenderBackend backend,
      float x,
      float y,
      Object[] items,
      float[] durability,
      boolean vertical,
      float[] dimensions
   ) {
      float orientation = Math.max(0.0F, Math.min(1.0F, this.orientationSpring.update(vertical ? 1.0F : 0.0F)));
      float horizontalWidth = HORIZONTAL_WIDTH;
      float horizontalHeight = HORIZONTAL_HEIGHT;
      float verticalWidth = VERTICAL_WIDTH;
      float verticalHeight = VERTICAL_HEIGHT;
      float width = horizontalWidth + (verticalWidth - horizontalWidth) * orientation;
      float height = horizontalHeight
         + (verticalHeight - horizontalHeight) * orientation;
      dimensions[0] = width;
      dimensions[1] = height;
      sg.HudWidgetPrimitives.renderBackground(backend, x, y, width, height);
      float[] presence = new float[4];
      float[] itemX = new float[4];
      float[] itemY = new float[4];
      long nowMillis = sg.UiAnimationClock.millis();
      boolean resetHistory = nowMillis - this.lastRenderMillis > HISTORY_RESET_MILLIS;
      this.lastRenderMillis = nowMillis;
      if (resetHistory) {
         for (int resetSlot = 0; resetSlot < 4; resetSlot++) {
            this.wasPresent[resetSlot] = items[resetSlot] != null;
            float resetDurability = resetSlot < durability.length
               ? durability[resetSlot]
               : RESET_UNKNOWN_DURABILITY;
            this.wasLowDurability[resetSlot] = resetDurability >= 0.0F && resetDurability < RESET_LOW_DURABILITY_THRESHOLD;
         }
      }

      for (int slot = 0; slot < 4; slot++) {
         Object item = items[slot];
         if (item != null) {
            this.lastItems[slot] = item;
         }

         float horizontalX = x + HORIZONTAL_X_INSET + HORIZONTAL_SLOT_STRIDE * slot;
         float horizontalY = y + HORIZONTAL_Y_INSET;
         float verticalX = x + VERTICAL_X_INSET;
         float verticalY = y + VERTICAL_Y_INSET + VERTICAL_SLOT_STRIDE * slot;
         float slotX = horizontalX
            + (verticalX - horizontalX) * orientation;
         float slotY = horizontalY
            + (verticalY - horizontalY) * orientation;
         if (item == null
            && this.wasPresent[slot]
            && this.presenceSprings[slot].value() > BREAK_PRESENCE_THRESHOLD
            && this.lastDurability[slot] >= 0.0F
            && this.lastDurability[slot] < BREAK_DURABILITY_THRESHOLD) {
            this.breakPulseAtMillis[slot] = nowMillis;
         }

         long breakAgeMillis = nowMillis - this.breakPulseAtMillis[slot];
         this.wasPresent[slot] = item != null;
         if (item != null) {
            this.lastDurability[slot] = slot < durability.length
               ? durability[slot]
               : UNKNOWN_DURABILITY;
         }

         presence[slot] = Math.max(
            0.0F, Math.min(1.0F, this.presenceSprings[slot].update(item != null ? 1.0F : 0.0F))
         );
         sg.HudWidgetPrimitives.renderContent(backend, slotX, slotY, SLOT_WIDTH, SLOT_HEIGHT, 1.0F);
         float emptyOpacity = 1.0F - presence[slot];
         if (emptyOpacity > EMPTY_ICON_VISIBILITY_THRESHOLD) {
            sg.HudWidgetPrimitives.renderIcon(
               backend,
               99,
               slotX + EMPTY_ICON_X_INSET,
               slotY + EMPTY_ICON_Y_INSET,
               EMPTY_ICON_SIZE,
               sg.UiTheme.multiplyAlpha(EMPTY_ICON_COLOR, EMPTY_ICON_OPACITY * emptyOpacity)
            );
         }

         float breakPulse = 1.0F - (float)breakAgeMillis / BREAK_PULSE_MILLIS;
         if (breakPulse > BREAK_PULSE_THRESHOLD) {
            backend.drawRoundedStroke(
               slotX,
               slotY,
               BREAK_STROKE_WIDTH,
               BREAK_STROKE_HEIGHT,
               BREAK_STROKE_RADIUS,
               BREAK_STROKE_THICKNESS,
               sg.UiTheme.multiplyAlpha(BREAK_STROKE_COLOR, BREAK_STROKE_OPACITY * breakPulse * breakPulse)
            );
            backend.drawRoundedGlow(
               slotX, slotY, BREAK_GLOW_WIDTH, BREAK_GLOW_HEIGHT, BREAK_GLOW_RADIUS, BREAK_GLOW_COLOR, BREAK_GLOW_OPACITY * breakPulse * breakPulse
            );
         }

         float itemSize = ITEM_SIZE;
         itemX[slot] = slotX + ITEM_X_INSET;
         itemY[slot] = slotY + (ITEM_CELL_HEIGHT - itemSize) / 2.0F;
         float remainingDurability = slot < durability.length
            ? durability[slot]
            : DISPLAY_UNKNOWN_DURABILITY;
         if (remainingDurability >= 0.0F && presence[slot] > BAR_PRESENCE_THRESHOLD) {
            float smoothedDurability = Math.max(0.0F, Math.min(1.0F, this.durabilitySprings[slot].update(remainingDurability)));
            boolean lowDurability = remainingDurability < LOW_DURABILITY_THRESHOLD;
            if (lowDurability && !this.wasLowDurability[slot] && presence[slot] > WARNING_PRESENCE_THRESHOLD) {
               this.warningPulseAtMillis[slot] = nowMillis;
            }

            this.wasLowDurability[slot] = lowDurability;
            int barColor = smoothedDurability < LOW_BAR_COLOR_THRESHOLD ? LOW_DURABILITY_COLOR : sg.UiTheme.accentColor;
            sg.HudWidgetPrimitives.renderProgressBar(
               backend,
               slotX + BAR_X_INSET,
               itemY[slot] + BAR_Y_OFFSET + 2.0F,
               BAR_WIDTH,
               2.0F,
               smoothedDurability,
               barColor,
               presence[slot]
            );
            float warningPulse = Math.max(
               0.0F, 1.0F - (float)(nowMillis - this.warningPulseAtMillis[slot]) / WARNING_PULSE_MILLIS
            );
            if (warningPulse > WARNING_PULSE_THRESHOLD) {
               backend.drawRoundedStroke(
                  slotX,
                  slotY,
                  WARNING_STROKE_WIDTH,
                  WARNING_STROKE_HEIGHT,
                  WARNING_STROKE_RADIUS,
                  WARNING_STROKE_THICKNESS,
                  sg.UiTheme.multiplyAlpha(WARNING_STROKE_COLOR, WARNING_STROKE_OPACITY * warningPulse * warningPulse)
               );
               backend.drawRoundedGlow(
                  slotX, slotY, WARNING_GLOW_WIDTH, WARNING_GLOW_HEIGHT, WARNING_GLOW_RADIUS, WARNING_GLOW_COLOR, WARNING_GLOW_OPACITY * warningPulse * warningPulse
               );
            }
         } else {
            this.wasLowDurability[slot] = false;
            if (presence[slot] > INFINITY_PRESENCE_THRESHOLD && this.lastItems[slot] != null) {
               float infinityWidth = backend.textWidth(MEASURE_INFINITY_LABEL, INFINITY_MEASURE_SIZE);
               sg.HudWidgetPrimitives.renderText(
                  backend,
                  INFINITY_LABEL,
                  slotX + (INFINITY_CELL_WIDTH - infinityWidth) / 2.0F,
                  itemY[slot] + INFINITY_Y_OFFSET + 2.0F + 1.0F,
                  INFINITY_TEXT_SIZE,
                  sg.UiTheme.multiplyAlpha(INFINITY_COLOR, presence[slot])
               );
            }
         }
      }

      backend.submitItems(
         itemBackend -> {
            for (int slot = 0; slot < 4; slot++) {
               if (presence[slot] > ITEM_PRESENCE_THRESHOLD && this.lastItems[slot] != null) {
                  float halfSize = BASE_ITEM_HALF_SIZE * (ITEM_MIN_SCALE + ITEM_SCALE_DELTA * easeOutBack(presence[slot]));
                  itemBackend.drawItem(
                     this.lastItems[slot],
                     itemX[slot] - (halfSize - ITEM_HALF_WIDTH) / 2.0F,
                     itemY[slot] - (halfSize - ITEM_HALF_HEIGHT) / 2.0F,
                     halfSize,
                     presence[slot]
                  );
               }
            }
         }
      );
   }

   public ArmorWidgetRenderer() {
      this.lastDurability = new float[]{INITIAL_DURABILITY_0, INITIAL_DURABILITY_1, INITIAL_DURABILITY_2, INITIAL_DURABILITY_3};
      this.breakPulseAtMillis = new long[]{INITIAL_BREAK_TIME_0, INITIAL_BREAK_TIME_1, INITIAL_BREAK_TIME_2, INITIAL_BREAK_TIME_3};
      this.lastRenderMillis = INITIAL_RENDER_TIME;
      this.warningPulseAtMillis = new long[]{INITIAL_WARNING_TIME_0, INITIAL_WARNING_TIME_1, INITIAL_WARNING_TIME_2, INITIAL_WARNING_TIME_3};

      for (int slot = 0; slot < 4; slot++) {
         this.presenceSprings[slot] = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
         this.durabilitySprings[slot] = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 1.0F);
      }
   }
}
