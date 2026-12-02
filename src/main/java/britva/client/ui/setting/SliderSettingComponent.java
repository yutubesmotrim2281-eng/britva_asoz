package britva.client.ui.setting;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.setting.SliderSetting;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.Locale;
import sg.ShaderGuiDrawing;

public final class SliderSettingComponent extends SettingComponent<SliderSetting> {
   private final Animation valueAnimation;
   private final Animation defaultMarkerAnimation;
   private boolean dragging;
   private static final long DEFAULT_MARKER_DURATION_MILLIS = 260L;
   private static final float INITIAL_FONT_SIZE = 6.0F;
   private static final float INITIAL_LABEL_GAP = 4.0F;
   private static final float INITIAL_TRACK_HEIGHT = 4.0F;
   private static final float LAYOUT_FONT_SIZE = 6.0F;
   private static final float LAYOUT_LABEL_GAP = 4.0F;
   private static final float LAYOUT_TRACK_HEIGHT = 4.0F;
   private static final float RENDER_FONT_SIZE = 6.0F;
   private static final float TRACK_HEIGHT = 3.0F;
   private static final float THUMB_SIZE = 4.0F;
   private static final float LABEL_TRACK_GAP = 4.0F;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float THUMB_OUTLINE_THICKNESS = 0.5F;
   private static final float INPUT_THUMB_SIZE = 4.0F;
   private static final float MIN_DEFAULT_MARKER_ALPHA = 0.01F;
   private static final float ABOVE_DEFAULT_DISTANCE_SCALE = 8.0F;
   private static final float DEFAULT_MARKER_BASE_WIDTH = 1.5F;
   private static final float DEFAULT_MARKER_EXTRA_WIDTH = 0.9F;
   private static final float DEFAULT_MARKER_EXTRA_HEIGHT = 3.5F;
   private static final float DECIMAL_SCALE = 10.0F;
   private static final float STEP_INTEGER_TOLERANCE = 1.0E-4F;

   @Override
   public boolean mouseReleased(int button) {
      if (button != 0) {
         return false;
      }

      boolean wasDragging = this.dragging;
      this.dragging = false;
      return wasDragging;
   }

   @Override
   public void updateLayout(float width) {
      float layoutHeight = Fonts.SIM.get(this.scaleValue(LAYOUT_FONT_SIZE)).visualHeight(this.setting.getName()) + this.scaleValue(LAYOUT_LABEL_GAP) + this.scaleValue(LAYOUT_TRACK_HEIGHT);
      this.height = layoutHeight;
   }

   @Override
   public void render(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      if (this.dragging) {
         this.updateValueFromMouse(x, width, mouseX);
      }

      float fontSize = this.scaleValue(RENDER_FONT_SIZE);
      float trackHeight = this.scaleValue(TRACK_HEIGHT);
      float thumbSize = this.scaleValue(THUMB_SIZE);
      float labelTrackGap = this.scaleValue(LABEL_TRACK_GAP);
      float horizontalInset = thumbSize / 2.0F;
      float labelHeight = Fonts.SIM.get(fontSize).visualHeight(this.setting.getName());
      float labelY = y - Fonts.SIM.get(fontSize).visualTop(this.setting.getName());
      float trackX = x + horizontalInset;
      float trackY = labelY
         + labelHeight
         + labelTrackGap
         + thumbSize / 2.0F
         - trackHeight / 2.0F;
      float trackWidth = width - thumbSize;
      float normalizedValue = this.normalizedValue();
      int alphaByte = Math.round(ALPHA_SCALE * alpha);
      this.valueAnimation.animateTo(normalizedValue);
      String formattedValue = this.formatValue(this.setting.getValue());
      Fonts.SIM
         .get(fontSize)
         .drawString(
            this.setting.getName(),
            x + horizontalInset - Fonts.SIM.get(fontSize).firstGlyphOffsetX(this.setting.getName()),
            labelY,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
      Fonts.SIM
         .get(fontSize)
         .drawString(
            formattedValue,
            x
               + width
               - horizontalInset
               - Fonts.SIM.get(fontSize).visualRightEdge(formattedValue),
            y - Fonts.SIM.get(fontSize).visualTop(formattedValue),
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         trackX,
         trackY,
         trackWidth,
         trackHeight,
         this.scaleValue(2.0F),
         this.theme.hoverSurface(alphaByte)
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         trackX,
         trackY,
         trackWidth * this.valueAnimation.getValue(),
         trackHeight,
         this.scaleValue(2.0F),
         ColorUtils.argb(255, 255, 255, alphaByte)
      );
      this.renderDefaultMarker(trackX, trackY, trackWidth, trackHeight, alphaByte);
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         trackX + trackWidth * this.valueAnimation.getValue() - thumbSize / 2.0F,
         trackY + trackHeight / 2.0F - thumbSize / 2.0F,
         thumbSize,
         thumbSize,
         thumbSize / 2.0F,
         ColorUtils.argb(255, 255, 255, alphaByte),
         this.scaleValue(THUMB_OUTLINE_THICKNESS)
      );
   }

   private void updateValueFromMouse(float x, float width, float mouseX) {
      float thumbSize = this.scaleValue(INPUT_THUMB_SIZE);
      float trackX = x + thumbSize / 2.0F;
      float trackWidth = width - thumbSize;
      float progress = Math.clamp((mouseX - trackX) / trackWidth, 0.0F, 1.0F);
      float value = this.setting.getMinimum() + (this.setting.getMaximum() - this.setting.getMinimum()) * progress;
      float step = this.setting.getStep();
      if (step > 0.0F) {
         value = Math.round(value / step) * step;
      }

      this.setting.setValue(value);
   }

   public SliderSettingComponent(SliderSetting setting) {
      super(setting, 0.0F);
      this.defaultMarkerAnimation = new Animation(Easing.CUBIC_OUT, DEFAULT_MARKER_DURATION_MILLIS);
      float fontSize = INITIAL_FONT_SIZE;
      float labelGap = INITIAL_LABEL_GAP;
      float trackHeight = INITIAL_TRACK_HEIGHT;
      float initialHeight = Fonts.SIM.get(fontSize).visualHeight(setting.getName())
         + labelGap
         + trackHeight;
      int valueDurationMillis = 100;
      this.height = initialHeight;
      this.valueAnimation = new Animation(Easing.LINEAR, valueDurationMillis);
      this.valueAnimation.snapTo(this.normalizedValue());
      this.defaultMarkerAnimation.snapTo(setting.isDefault() ? 0.0F : 1.0F);
   }

   private String formatValue(float value) {
      String formattedValue = String.format(Locale.US, "%." + this.decimalPlaces() + "f", value);
      if (formattedValue.indexOf(46) < 0) {
         return formattedValue;
      }

      int endIndex = formattedValue.length();

      while (endIndex > 0 && formattedValue.charAt(endIndex - 1) == '0') {
         endIndex--;
      }

      if (endIndex > 0 && formattedValue.charAt(endIndex - 1) == '.') {
         endIndex--;
      }

      return formattedValue.substring(0, endIndex);
   }

   @Override
   public void clearInteraction() {
      this.dragging = false;
   }

   private float normalizedDefaultValue() {
      float defaultValue = this.setting.getDefaultValue();
      return Math.clamp((defaultValue - this.setting.getMinimum()) / (this.setting.getMaximum() - this.setting.getMinimum()), 0.0F, 1.0F);
   }

   private void renderDefaultMarker(
      float x, float y, float width, float height, int alphaByte
   ) {
      if (!this.setting.isIntegerMode()) {
         this.defaultMarkerAnimation.animateTo(this.setting.isDefault() ? 0.0F : 1.0F);
         float markerProgress = this.defaultMarkerAnimation.getValue();
         if (!(markerProgress <= MIN_DEFAULT_MARKER_ALPHA)) {
            float aboveDefaultProgress = Math.clamp((this.valueAnimation.getValue() - this.normalizedDefaultValue()) * ABOVE_DEFAULT_DISTANCE_SCALE, 0.0F, 1.0F);
            float markerWidth = this.scaleValue(DEFAULT_MARKER_BASE_WIDTH) + this.scaleValue(DEFAULT_MARKER_EXTRA_WIDTH) * aboveDefaultProgress;
            float markerHeight = height + this.scaleValue(DEFAULT_MARKER_EXTRA_HEIGHT) * markerProgress;
            float markerX = Math.clamp(
               x + width * this.normalizedDefaultValue() - markerWidth / 2.0F,
               x,
               x + width - markerWidth
            );
            int markerColor = ColorUtils.lerp(
               ColorUtils.argb(255, 255, 255, 255), ColorUtils.argb(235, 60, 60, 255), aboveDefaultProgress
            );
            sg.ShaderGuiDrawing.Rounded.draw(
               markerX,
               y + height / 2.0F - markerHeight / 2.0F,
               markerWidth,
               markerHeight,
               markerWidth / 2.0F,
               ColorUtils.withAlpha(markerColor, Math.round(alphaByte * markerProgress))
            );
         }
      }
   }

   private float normalizedValue() {
      return (this.setting.getValue() - this.setting.getMinimum()) / (this.setting.getMaximum() - this.setting.getMinimum());
   }

   @Override
   public boolean mouseDragged(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button,
      float dragDeltaX,
      float dragDeltaY
   ) {
      if (this.dragging && button == 0) {
         this.updateValueFromMouse(x, width, mouseX);
         return true;
      } else {
         return false;
      }
   }

   private int decimalPlaces() {
      float step = this.setting.getStep();
      if (step <= 0.0F) {
         return 1;
      }

      float scaledStep = step;

      for (int decimalPlaces = 1; decimalPlaces <= 3; decimalPlaces++) {
         scaledStep *= DECIMAL_SCALE;
         if (Math.abs(scaledStep - Math.round(scaledStep)) < STEP_INTEGER_TOLERANCE) {
            return decimalPlaces;
         }
      }

      return 3;
   }

   @Override
   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      if (!this.contains(mouseX, mouseY, x, y, width, this.height)) {
         return false;
      }

      if (button == 2) {
         if (this.setting.isIntegerMode()) {
            return false;
         }

         this.setting.reset();
         return true;
      } else {
         if (button != 0) {
            return false;
         }

         this.dragging = true;
         this.updateValueFromMouse(x, width, mouseX);
         return true;
      }
   }
}
