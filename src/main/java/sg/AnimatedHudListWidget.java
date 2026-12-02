package sg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AnimatedHudListWidget {
   private final sg.SpringFloatAnimation widthSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
   private long openedAtMillis;
   private long lastRenderMillis;
   private boolean hasRendered;
   private static final long кф = 1200L;
   private final Map<String, sg.AnimatedHudListWidget.Row> rowsByKey;
   private final List<sg.AnimatedHudListWidget.Row> renderRows;
   private static final long кы = 1100L;
   private int frameRowCount;
   private long nextCreationOrder;
   private Object[] pendingItems;
   private float[] pendingItemGeometry;
   private int pendingItemCount;
   private static final float Iъ = 7.2F;
   private static final long INITIAL_OPEN_TIME = -4611686018427387904L;
   private static final long INITIAL_RENDER_TIME = -4611686018427387904L;
   private static final long REOPEN_GAP_MILLIS = 1000L;
   private static final float MIN_WIDTH = 100.0F;
   private static final float ROW_HORIZONTAL_PADDING = 20.0F;
   private static final float EMPTY_HEADER_HEIGHT = 18.0F;
   private static final float POPULATED_HEADER_HEIGHT_DELTA = -4.0F;
   private static final float ROW_STRIDE = 12.5F;
   private static final float LAST_ROW_GAP = 1.5F;
   private static final float ROW_CONTAINER_PADDING = 8.0F;
   private static final float TOP_PADDING = 8.0F;
   private static final float POPULATED_BODY_GAP = 4.0F;
   private static final float HEADER_Y_INSET = 4.0F;
   private static final float BODY_X_INSET = 4.0F;
   private static final float BODY_Y_INSET = 4.0F;
   private static final float BODY_POPULATED_INSET = 4.0F;
   private static final float BODY_WIDTH_PADDING = 8.0F;
   private static final float ROW_LEFT_INSET = 4.0F;
   private static final float ROW_LEFT_PADDING = 6.0F;
   private static final float ROW_RIGHT_INSET = 4.0F;
   private static final float ROW_RIGHT_PADDING = 6.0F;
   private static final float ROW_TOP_PADDING = 4.0F;
   private static final float ROW_HEIGHT = 11.0F;
   private static final float ROW_VISIBILITY_THRESHOLD = 0.004F;
   private static final float ENTER_FADE_OFFSET = 0.35F;
   private static final float ENTER_FADE_RANGE = 0.65F;
   private static final long ROW_FLASH_DURATION_MILLIS = 1100L;
   private static final long ROW_FLASH_RISE_MILLIS = 90L;
   private static final float ROW_FLASH_RISE_DIVISOR = 90.0F;
   private static final long ROW_FLASH_FADE_OFFSET_MILLIS = 90L;
   private static final float ROW_FLASH_FADE_DIVISOR = 1010.0F;
   private static final float ROW_FLASH_VISIBILITY_THRESHOLD = 0.004F;
   private static final float ROW_FLASH_Y_PADDING = 0.75F;
   private static final float ROW_FLASH_WIDTH_PADDING = 4.0F;
   private static final float ROW_FLASH_HEIGHT_PADDING = 1.5F;
   private static final float ROW_FLASH_FILL_RADIUS = 3.5F;
   private static final float ROW_FLASH_FILL_OPACITY = 0.14F;
   private static final float ROW_FLASH_STROKE_RADIUS = 3.5F;
   private static final float ROW_FLASH_STROKE_OPACITY = 0.6F;
   private static final float ROW_ENTER_TRANSLATION = -6.0F;
   private static final float ROW_SPACING = 1.5F;
   private static final float SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0F;
   private static final float HEADER_WIDTH_PADDING = 20.0F;
   private static final float HEADER_MEASURE_SIZE = 6.4F;
   private static final float HEADER_MEASURE_GAP = 4.0F;
   private static final float HEADER_ICON_MEASURE_SIZE = 7.2F;
   private static final float HEADER_TEXT_SLANT = 0.012F;
   private static final float HEADER_TEXT_INSET = 4.0F;
   private static final float HEADER_TEXT_PADDING = 6.0F;
   private static final float HEADER_TEXT_SIZE = 6.4F;
   private static final float HEADER_ICON_INSET = 4.0F;
   private static final float HEADER_ICON_PADDING = 6.0F;
   private static final float HEADER_ICON_WIDTH = 7.2F;
   private static final float HEADER_ICON_SIZE = 7.2F;
   private static final float REMOVAL_VISIBILITY_THRESHOLD = 0.004F;
   private static final float LEAD_VISIBILITY_THRESHOLD = 0.004F;
   private static final float LEAD_ENTER_OFFSET = 0.3F;
   private static final float LEAD_ENTER_RANGE = 0.7F;
   private static final float LEAD_Y_OFFSET = 4.0F;
   private static final float GLYPH_SIZE = 8.0F;
   private static final float EFFECT_SIZE = 8.0F;
   private static final float FACE_SIZE = 8.0F;
   private static final float FACE_RADIUS = 1.8F;
   private static final float ITEM_SIZE = 8.0F;
   private static final float LEAD_SEPARATOR_X_OFFSET = 8.0F;
   private static final float LEAD_SEPARATOR_X_GAP = 4.0F;
   private static final float LEAD_SEPARATOR_HEIGHT = 5.5F;
   private static final float LEAD_WIDTH = 17.5F;
   private static final float BAR_Y_OFFSET = 1.25F;
   private static final float BAR_HEIGHT = 2.5F;
   private static final float BAR_BACKGROUND_OPACITY = 0.45F;
   private static final float MIN_LABEL_WIDTH = 12.0F;
   private static final float TRAIL_GAP = 10.0F;
   private static final float CLIPPED_LABEL_TEXT_SIZE = 6.2F;
   private static final float LABEL_TEXT_SIZE = 6.2F;
   private static final float SUFFIX_OFFSET_MEASURE_SIZE = 6.2F;
   private static final float SUFFIX_GAP = 3.0F;
   private static final float SUFFIX_TEXT_SIZE = 6.2F;
   private static final int SUFFIX_COLOR = -4210752;
   private static final long VALUE_FLASH_OPEN_DELAY_MILLIS = 1200L;
   private static final float VALUE_PULSE_VISIBILITY_THRESHOLD = 0.004F;
   private static final float VALUE_PULSE_SCALE = 0.18F;
   private static final float VALUE_BASELINE_TEXT_SIZE = 6.2F;
   private static final float VALUE_TEXT_SIZE = 6.2F;
   private static final float STATUS_DOT_SIZE = 4.0F;

   private float headerWidth(sg.UiRenderBackend backend, String title) {
      return HEADER_WIDTH_PADDING + backend.textWidth(title, HEADER_MEASURE_SIZE) + HEADER_MEASURE_GAP + HEADER_ICON_MEASURE_SIZE;
   }

   private static float smoothStep(float progress) {
      float clamped = Math.max(0.0F, Math.min(1.0F, progress));
      return clamped * clamped * (SMOOTHSTEP_CUBIC_COEFFICIENT - 2.0F * clamped);
   }

   private void queueItem(
      Object item, float x, float y, float size, float alpha
   ) {
      if (item != null) {
         if (this.pendingItemCount == this.pendingItems.length) {
            this.pendingItems = Arrays.copyOf(this.pendingItems, this.pendingItemCount * 2);
            this.pendingItemGeometry = Arrays.copyOf(this.pendingItemGeometry, this.pendingItemCount * 8);
         }

         this.pendingItems[this.pendingItemCount] = item;
         this.pendingItemGeometry[this.pendingItemCount * 4] = x;
         this.pendingItemGeometry[this.pendingItemCount * 4 + 1] = y;
         this.pendingItemGeometry[this.pendingItemCount * 4 + 2] = size;
         this.pendingItemGeometry[this.pendingItemCount * 4 + 3] = alpha;
         this.pendingItemCount++;
      }
   }

   private void drawHeader(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height,
      String title,
      int glyph
   ) {
      float centerY = y + height / 2.0F;
      float previousSlant = backend.textSlant();
      backend.setTextSlant(HEADER_TEXT_SLANT);
      sg.HudWidgetPrimitives.renderText(backend, title, x + HEADER_TEXT_INSET + HEADER_TEXT_PADDING, centerY, HEADER_TEXT_SIZE, -1);
      backend.setTextSlant(previousSlant);
      float iconX = x + width - HEADER_ICON_INSET - HEADER_ICON_PADDING - HEADER_ICON_WIDTH;
      sg.HudWidgetPrimitives.renderIcon(backend, glyph, iconX, centerY, HEADER_ICON_SIZE, sg.UiTheme.accentColor);
   }

   public void render(
      sg.UiRenderBackend backend,
      float x,
      float y,
      String title,
      int glyph,
      float[] dimensions
   ) {
      long nowMillis = sg.UiAnimationClock.millis();
      if (!this.hasRendered || nowMillis - this.lastRenderMillis > REOPEN_GAP_MILLIS) {
         this.openedAtMillis = nowMillis;
      }

      this.hasRendered = true;
      this.lastRenderMillis = nowMillis;
      this.updateRows(nowMillis);
      this.pendingItemCount = 0;
      float bodyPresence = 0.0F;

      for (sg.AnimatedHudListWidget.Row row : this.renderRows) {
         bodyPresence += row.presence;
      }

      bodyPresence = Math.min(1.0F, bodyPresence);
      float targetWidth = Math.max(MIN_WIDTH, this.headerWidth(backend, title));

      for (sg.AnimatedHudListWidget.Row row : this.renderRows) {
         targetWidth = Math.max(targetWidth, ROW_HORIZONTAL_PADDING + row.width(backend));
      }

      float width = this.widthSpring.update(targetWidth);
      float headerHeight = EMPTY_HEADER_HEIGHT + POPULATED_HEADER_HEIGHT_DELTA * bodyPresence;
      float rowsHeight = 0.0F;

      for (sg.AnimatedHudListWidget.Row row : this.renderRows) {
         rowsHeight += ROW_STRIDE * row.presence;
      }

      rowsHeight = Math.max(0.0F, rowsHeight - LAST_ROW_GAP * bodyPresence);
      float bodyHeight = ROW_CONTAINER_PADDING * bodyPresence + rowsHeight;
      float height = TOP_PADDING + headerHeight + POPULATED_BODY_GAP * bodyPresence + bodyHeight;
      dimensions[0] = width;
      dimensions[1] = height;
      sg.HudWidgetPrimitives.renderBackground(backend, x, y, width, height);
      this.drawHeader(
         backend,
         x,
         y + HEADER_Y_INSET,
         width,
         headerHeight,
         title,
         glyph
      );
      float bodyX = x + BODY_X_INSET;
      float bodyY = y + BODY_Y_INSET + headerHeight + BODY_POPULATED_INSET * bodyPresence;
      float bodyWidth = width - BODY_WIDTH_PADDING;
      sg.HudWidgetPrimitives.renderContent(
         backend,
         bodyX,
         bodyY,
         bodyWidth,
         bodyHeight,
         bodyPresence
      );
      float rowLeft = x + ROW_LEFT_INSET + ROW_LEFT_PADDING;
      float rowRight = x + width - ROW_RIGHT_INSET - ROW_RIGHT_PADDING;
      float rowY = bodyY + ROW_TOP_PADDING * bodyPresence;
      float previousBlur = backend.blur();

      for (sg.AnimatedHudListWidget.Row row : this.renderRows) {
         float presence = row.presence;
         float rowHeight = ROW_HEIGHT * presence;
         if (presence > ROW_VISIBILITY_THRESHOLD) {
            float alpha = row.present
               ? smoothStep((presence - ENTER_FADE_OFFSET) / ENTER_FADE_RANGE)
               : presence * presence;
            float centerY = rowY + rowHeight / 2.0F;
            long flashAgeMillis = nowMillis - row.changedAtMillis;
            if (row.present && row.changeFlashColor != 0 && flashAgeMillis < ROW_FLASH_DURATION_MILLIS) {
               float flash = flashAgeMillis < ROW_FLASH_RISE_MILLIS
                  ? (float)flashAgeMillis / ROW_FLASH_RISE_DIVISOR
                  : Math.max(0.0F, 1.0F - (float)(flashAgeMillis - ROW_FLASH_FADE_OFFSET_MILLIS) / ROW_FLASH_FADE_DIVISOR);
               if (flash > ROW_FLASH_VISIBILITY_THRESHOLD) {
                  float flashX = bodyX + 2.0F;
                  float flashY = centerY - rowHeight / 2.0F - ROW_FLASH_Y_PADDING;
                  float flashWidth = bodyWidth - ROW_FLASH_WIDTH_PADDING;
                  float flashHeight = rowHeight + ROW_FLASH_HEIGHT_PADDING;
                  backend.drawRoundedRect(
                     flashX,
                     flashY,
                     flashWidth,
                     flashHeight,
                     ROW_FLASH_FILL_RADIUS,
                     sg.UiTheme.multiplyAlpha(row.changeFlashColor, ROW_FLASH_FILL_OPACITY * flash * presence)
                  );
                  backend.drawRoundedStroke(
                     flashX,
                     flashY,
                     flashWidth,
                     flashHeight,
                     ROW_FLASH_STROKE_RADIUS,
                     1.0F,
                     sg.UiTheme.multiplyAlpha(row.changeFlashColor, ROW_FLASH_STROKE_OPACITY * flash * presence)
                  );
               }
            }

            backend.setBlur(previousBlur + (1.0F - alpha) * 2.0F);
            backend.pushTranslation((1.0F - alpha) * ROW_ENTER_TRANSLATION, 0.0F);
            this.drawRow(
               backend,
               row,
               rowLeft,
               rowRight,
               centerY,
               alpha
            );
            backend.popTranslation();
         }

         rowY += rowHeight + ROW_SPACING * presence;
      }

      backend.setBlur(previousBlur);
      if (this.pendingItemCount > 0) {
         backend.submitItems(
            itemBackend -> {
               for (int index = 0; index < this.pendingItemCount; index++) {
                  itemBackend.drawItem(
                     this.pendingItems[index],
                     this.pendingItemGeometry[index * 4],
                     this.pendingItemGeometry[index * 4 + 1],
                     this.pendingItemGeometry[index * 4 + 2],
                     this.pendingItemGeometry[index * 4 + 3]
                  );
               }
            }
         );
      }
   }

   public void beginFrame() {
      this.frameRowCount = 0;

      for (sg.AnimatedHudListWidget.Row row : this.rowsByKey.values()) {
         row.present = false;
      }
   }

   public sg.AnimatedHudListWidget.Row row(String key) {
      sg.AnimatedHudListWidget.Row row = this.rowsByKey.get(key);
      if (row == null) {
         row = new sg.AnimatedHudListWidget.Row(this.nextCreationOrder++);
         this.rowsByKey.put(key, row);
      }

      row.resetContent();
      row.present = true;
      row.sortOrder = this.frameRowCount++ * 2;
      return row;
   }

   public boolean hasActiveRows() {
      for (sg.AnimatedHudListWidget.Row row : this.rowsByKey.values()) {
         if (row.present) {
            return true;
         }
      }

      return false;
   }

   private void drawRow(
      sg.UiRenderBackend backend,
      sg.AnimatedHudListWidget.Row row,
      float left,
      float right,
      float centerY,
      float alpha
   ) {
      float contentX = left;
      float leadPresence = row.leadPresence;
      if (leadPresence > LEAD_VISIBILITY_THRESHOLD && row.retainedLead != sg.AnimatedHudListWidget.Lead.NONE) {
         float leadAlpha = alpha * smoothStep((leadPresence - LEAD_ENTER_OFFSET) / LEAD_ENTER_RANGE);
         float leadY = centerY - LEAD_Y_OFFSET;
         switch (row.retainedLead) {
            case GLYPH:
               backend.drawIcon(
                  row.retainedGlyph,
                  contentX,
                  leadY,
                  GLYPH_SIZE,
                  sg.UiTheme.multiplyAlpha(row.retainedGlyphColor, leadAlpha)
               );
               break;
            case ITEM:
               this.queueItem(row.retainedLeadObject, contentX, leadY, ITEM_SIZE, leadAlpha);
               break;
            case EFFECT:
               backend.drawEffectIcon(row.retainedLeadObject, contentX, leadY, EFFECT_SIZE, leadAlpha);
               break;
            case FACE:
               backend.drawSkinFace(row.retainedLeadObject, contentX, leadY, FACE_SIZE, FACE_RADIUS, leadAlpha);
         }

         sg.HudWidgetPrimitives.renderSeparator(backend, contentX + LEAD_SEPARATOR_X_OFFSET + LEAD_SEPARATOR_X_GAP, centerY, LEAD_SEPARATOR_HEIGHT, leadAlpha);
      }

      contentX += LEAD_WIDTH * leadPresence;
      if (row.trail == sg.AnimatedHudListWidget.Trail.BAR) {
         sg.HudWidgetPrimitives.renderProgressBar(
            backend,
            contentX,
            centerY - BAR_Y_OFFSET,
            right - contentX,
            BAR_HEIGHT,
            row.barSpring.update(row.barValue),
            sg.UiTheme.accentColor,
            alpha,
            BAR_BACKGROUND_OPACITY
         );
      } else {
         float trailWidth = row.trailWidth(backend);
         float availableLabelWidth = Math.max(
            MIN_LABEL_WIDTH,
            right
               - contentX
               - (row.trail == sg.AnimatedHudListWidget.Trail.NONE ? 0.0F : trailWidth + TRAIL_GAP)
               - row.suffixWidth(backend)
               + 1.0F
         );
         String label = sg.UiTextHelpers.ellipsize(backend, row.label, CLIPPED_LABEL_TEXT_SIZE, availableLabelWidth);
         sg.HudWidgetPrimitives.renderText(
            backend,
            label,
            contentX,
            centerY,
            LABEL_TEXT_SIZE,
            sg.UiTheme.multiplyAlpha(row.labelColor, alpha)
         );
         if (!row.suffix.isEmpty()) {
            sg.HudWidgetPrimitives.renderText(
               backend,
               row.suffix,
               contentX + backend.textWidth(label, SUFFIX_OFFSET_MEASURE_SIZE) + SUFFIX_GAP,
               centerY,
               SUFFIX_TEXT_SIZE,
               sg.UiTheme.multiplyAlpha(SUFFIX_COLOR, alpha)
            );
         }

         switch (row.trail) {
            case VALUE:
               boolean valueChanged = row.previousValue != null
                  && !row.previousValue.equals(row.value);
               boolean pulseEnabled = row.pulseOnChange || row.changeFlashColor != 0;
               if (valueChanged && pulseEnabled) {
                  row.valuePulseSpring.setValue(1.0F);
               }

               if (valueChanged && row.changeFlashColor != 0 && sg.UiAnimationClock.millis() - this.openedAtMillis > VALUE_FLASH_OPEN_DELAY_MILLIS) {
                  row.changedAtMillis = sg.UiAnimationClock.millis();
               }

               row.previousValue = row.value;
               float pulse = pulseEnabled ? Math.max(0.0F, row.valuePulseSpring.update(0.0F)) : 0.0F;
               boolean scaling = pulse > VALUE_PULSE_VISIBILITY_THRESHOLD;
               if (scaling) {
                  backend.pushScale(
                     right - trailWidth / 2.0F, centerY, 1.0F + VALUE_PULSE_SCALE * pulse
                  );
               }

               (row.useSimpleValueText ? row.simpleValueText : row.slidingValueText)
                  .render(
                     backend,
                     row.value,
                     right,
                     sg.UiTextHelpers.centerToBaselineY(centerY, VALUE_BASELINE_TEXT_SIZE),
                     VALUE_TEXT_SIZE,
                     sg.UiTheme.multiplyAlpha(row.valueColor, alpha),
                     2
                  );
               if (scaling) {
                  backend.popTransform();
               }
               break;
            case KEY:
               sg.HudWidgetPrimitives.renderLabel(
                  backend, row.value, right, centerY, alpha
               );
               break;
            case DOT:
               sg.HudWidgetPrimitives.renderDot(
                  backend,
                  right - 2.0F,
                  centerY,
                  STATUS_DOT_SIZE,
                  sg.UiTheme.multiplyAlpha(row.valueColor, alpha)
               );
         }
      }
   }

   public AnimatedHudListWidget() {
      this.openedAtMillis = INITIAL_OPEN_TIME;
      this.lastRenderMillis = INITIAL_RENDER_TIME;
      this.rowsByKey = new LinkedHashMap<>();
      this.renderRows = new ArrayList<>();
      this.pendingItems = new Object[8];
      this.pendingItemGeometry = new float[32];
   }

   private void updateRows(long nowMillis) {
      this.renderRows.clear();
      boolean reopened = nowMillis == this.openedAtMillis;
      Iterator<sg.AnimatedHudListWidget.Row> iterator = this.rowsByKey.values().iterator();

      while (iterator.hasNext()) {
         sg.AnimatedHudListWidget.Row row = iterator.next();
         if (reopened && !row.present) {
            iterator.remove();
         } else {
            if (!row.present && row.wasPresent) {
               row.sortOrder--;
            }

            row.wasPresent = row.present;
            row.presence = Math.max(
               0.0F, Math.min(1.0F, row.presenceSpring.update(row.present ? 1.0F : 0.0F))
            );
            row.updateLead();
            if (!row.present && row.presence <= REMOVAL_VISIBILITY_THRESHOLD && !row.presenceSpring.isAnimating()) {
               iterator.remove();
            } else {
               this.renderRows.add(row);
            }
         }
      }

      this.renderRows
         .sort(
            (left, right) -> left.sortOrder != right.sortOrder
               ? Integer.compare(left.sortOrder, right.sortOrder)
               : Long.compare(left.creationOrder, right.creationOrder)
         );
   }

   public enum Lead {
      NONE,
      GLYPH,
      ITEM,
      EFFECT,
      FACE;
   }

   public static final class Row {
      final long creationOrder;
      boolean pulseOnChange;
      String previousValue;
      final sg.SpringFloatAnimation valuePulseSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, 0.0F);
      final sg.SpringFloatAnimation presenceSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
      final sg.SpringFloatAnimation barSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
      final sg.AnimatedTabularText slidingValueText = new sg.AnimatedTabularText();
      final sg.AnimatedTabularText simpleValueText = sg.AnimatedTabularText.withoutGlyphTransitions();
      boolean useSimpleValueText;
      boolean present;
      boolean wasPresent;
      int changeFlashColor;
      long changedAtMillis;
      int sortOrder;
      float presence;
      String label;
      int labelColor;
      String suffix;
      sg.AnimatedHudListWidget.Lead lead;
      int glyph;
      int glyphColor;
      Object leadObject;
      float barValue;
      sg.AnimatedHudListWidget.Trail trail;
      String value;
      int valueColor;
      private String cachedLabel;
      private String cachedSuffix;
      private float cachedLabelWidth;
      static final float рВ = 17.5F;
      private final sg.SpringFloatAnimation leadSpring;
      float leadPresence;
      sg.AnimatedHudListWidget.Lead retainedLead;
      int retainedGlyph;
      int retainedGlyphColor;
      Object retainedLeadObject;
      private static final long INITIAL_CHANGE_TIME = -4611686018427387904L;
      private static final float INITIAL_BAR_VALUE = -1.0F;
      private static final float RESET_BAR_VALUE = -1.0F;
      private static final float VALUE_MEASURE_SIZE = 6.2F;
      private static final float DOT_WIDTH = 4.0F;
      private static final float SUFFIX_MEASURE_GAP = 3.0F;
      private static final float SUFFIX_MEASURE_SIZE = 6.2F;
      private static final float MAX_LABEL_MEASURE_WIDTH = 150.0F;
      private static final float LABEL_MEASURE_SIZE = 6.2F;
      private static final float BAR_MIN_WIDTH = 70.0F;
      private static final float LEAD_MEASURE_WIDTH = 17.5F;
      private static final float TRAIL_MEASURE_GAP = 10.0F;

      void resetContent() {
         this.pulseOnChange = false;
         this.changeFlashColor = 0;
         this.label = "";
         this.labelColor = -1;
         this.suffix = "";
         this.lead = sg.AnimatedHudListWidget.Lead.NONE;
         this.leadObject = null;
         this.barValue = RESET_BAR_VALUE;
         this.trail = sg.AnimatedHudListWidget.Trail.NONE;
         this.value = "";
         this.valueColor = -1;
         this.useSimpleValueText = false;
      }

      public sg.AnimatedHudListWidget.Row flashOnChange(int color) {
         this.changeFlashColor = color;
         return this;
      }

      public sg.AnimatedHudListWidget.Row label(String text, int color) {
         this.labelColor = color;
         return this.label(text);
      }

      public sg.AnimatedHudListWidget.Row face(Object skin) {
         this.lead = sg.AnimatedHudListWidget.Lead.FACE;
         this.leadObject = skin;
         return this;
      }

      public sg.AnimatedHudListWidget.Row simpleValue() {
         this.useSimpleValueText = true;
         return this;
      }

      public sg.AnimatedHudListWidget.Row statusDot(int color) {
         this.trail = sg.AnimatedHudListWidget.Trail.DOT;
         this.valueColor = color;
         return this;
      }

      public sg.AnimatedHudListWidget.Row pulseOnChange(boolean enabled) {
         this.pulseOnChange = enabled;
         return this;
      }

      void updateLead() {
         if (this.lead != sg.AnimatedHudListWidget.Lead.NONE) {
            this.retainedLead = this.lead;
            this.retainedGlyph = this.glyph;
            this.retainedGlyphColor = this.glyphColor;
            this.retainedLeadObject = this.leadObject;
         }

         this.leadPresence = Math.max(0.0F, Math.min(1.0F, this.leadSpring.update(this.lead != sg.AnimatedHudListWidget.Lead.NONE ? 1.0F : 0.0F)));
      }

      public sg.AnimatedHudListWidget.Row glyph(int glyph) {
         return this.glyph(glyph, sg.UiTheme.accentColor);
      }

      Row(long creationOrder) {
         this.changedAtMillis = INITIAL_CHANGE_TIME;
         this.label = "";
         this.labelColor = -1;
         this.suffix = "";
         this.lead = sg.AnimatedHudListWidget.Lead.NONE;
         this.barValue = INITIAL_BAR_VALUE;
         this.trail = sg.AnimatedHudListWidget.Trail.NONE;
         this.value = "";
         this.valueColor = -1;
         this.leadSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
         this.retainedLead = sg.AnimatedHudListWidget.Lead.NONE;
         this.creationOrder = creationOrder;
      }

      float trailWidth(sg.UiRenderBackend backend) {
         return switch (this.trail) {
            case VALUE -> sg.AnimatedTabularText.measureText(backend, this.value, VALUE_MEASURE_SIZE);
            case KEY -> sg.HudWidgetPrimitives.measureLabelWidth(backend, this.value);
            case DOT -> DOT_WIDTH;
            default -> 0.0F;
         };
      }

      public sg.AnimatedHudListWidget.Row value(String text, int color) {
         this.trail = sg.AnimatedHudListWidget.Trail.VALUE;
         this.value = text == null ? "" : text;
         this.valueColor = color;
         return this;
      }

      public sg.AnimatedHudListWidget.Row effect(Object effect) {
         this.lead = sg.AnimatedHudListWidget.Lead.EFFECT;
         this.leadObject = effect;
         return this;
      }

      public sg.AnimatedHudListWidget.Row label(String text) {
         this.label = text == null ? "" : text;
         return this;
      }

      public sg.AnimatedHudListWidget.Row item(Object item) {
         this.lead = sg.AnimatedHudListWidget.Lead.ITEM;
         this.leadObject = item;
         return this;
      }

      public sg.AnimatedHudListWidget.Row key(String key) {
         this.trail = sg.AnimatedHudListWidget.Trail.KEY;
         this.value = key == null ? "" : key;
         return this;
      }

      float width(sg.UiRenderBackend backend) {
         return this.trail == sg.AnimatedHudListWidget.Trail.BAR
            ? BAR_MIN_WIDTH
            : LEAD_MEASURE_WIDTH * this.leadPresence + this.labelWidth(backend) + (this.trail == sg.AnimatedHudListWidget.Trail.NONE ? 0.0F : TRAIL_MEASURE_GAP + this.trailWidth(backend));
      }

      public sg.AnimatedHudListWidget.Row suffix(String text) {
         this.suffix = text == null ? "" : text;
         return this;
      }

      public sg.AnimatedHudListWidget.Row glyph(int glyph, int color) {
         this.lead = sg.AnimatedHudListWidget.Lead.GLYPH;
         this.glyph = glyph;
         this.glyphColor = color;
         return this;
      }

      private float labelWidth(sg.UiRenderBackend backend) {
         if (!this.label.equals(this.cachedLabel) || !this.suffix.equals(this.cachedSuffix)) {
            this.cachedLabel = this.label;
            this.cachedSuffix = this.suffix;
            this.cachedLabelWidth = Math.min(MAX_LABEL_MEASURE_WIDTH, backend.textWidth(this.label, LABEL_MEASURE_SIZE)) + this.suffixWidth(backend);
         }

         return this.cachedLabelWidth;
      }

      public sg.AnimatedHudListWidget.Row value(String text) {
         return this.value(text, -1);
      }

      public sg.AnimatedHudListWidget.Row bar(float progress) {
         this.trail = sg.AnimatedHudListWidget.Trail.BAR;
         this.barValue = Math.max(0.0F, Math.min(1.0F, progress));
         return this;
      }

      float suffixWidth(sg.UiRenderBackend backend) {
         return this.suffix.isEmpty() ? 0.0F : SUFFIX_MEASURE_GAP + backend.textWidth(this.suffix, SUFFIX_MEASURE_SIZE);
      }
   }

   public enum Trail {
      NONE,
      VALUE,
      KEY,
      DOT,
      BAR;
   }
}
