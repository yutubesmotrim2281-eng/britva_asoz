package britva.client.ui.setting;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.setting.ActionSetting;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import sg.ShaderGuiDrawing;

public final class ActionSettingComponent extends SettingComponent<ActionSetting> {
   private final Animation hoverAnimation;
   private final Animation pressAnimation;
   private boolean pressed;
   private boolean hovered;
   private float buttonX;
   private float buttonY;
   private float buttonWidth;
   private float buttonHeight;
   private static final long HOVER_DURATION_MILLIS = 160L;
   private static final long PRESS_DURATION_MILLIS = 110L;
   private static final float INITIAL_FONT_SIZE = 6.0F;
   private static final float INITIAL_MIN_HEIGHT = 10.0F;
   private static final float LAYOUT_FONT_SIZE = 6.0F;
   private static final float LAYOUT_MIN_HEIGHT = 10.0F;
   private static final float BUTTON_FONT_SIZE = 6.0F;
   private static final float BUTTON_HORIZONTAL_PADDING = 5.0F;
   private static final float ICON_GAP = 3.0F;
   private static final float BUTTON_HEIGHT = 10.0F;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float MIN_PRESS_PROGRESS = 0.001F;
   private static final float PRESS_DARKEN_FACTOR = 0.2F;
   private static final float PRESS_SHRINK_FACTOR = 0.04F;
   private static final float FILL_CORNER_RADIUS = 3.0F;
   private static final float OUTLINE_CORNER_RADIUS = 3.0F;
   private static final float OUTLINE_THICKNESS = 0.5F;
   private static final float ICON_Y_OFFSET = 0.5F;

   @Override
   public boolean mouseReleased(int button) {
      if (button == 0 && this.pressed) {
         this.pressed = false;
         if (this.hovered) {
            this.setting.execute();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void clearInteraction() {
      this.pressed = false;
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
      float fontSize = this.scaleValue(BUTTON_FONT_SIZE);
      float horizontalPadding = this.scaleValue(BUTTON_HORIZONTAL_PADDING);
      float iconGap = this.scaleValue(ICON_GAP);
      float buttonHeight = this.scaleValue(BUTTON_HEIGHT);
      String buttonLabel = this.setting.getButtonLabel();
      String iconGlyph = this.setting.getIconGlyph();
      float iconWidthWithGap = iconGlyph.isEmpty()
         ? 0.0F
         : Fonts.ICONS_NEW.get(fontSize).stringWidth(iconGlyph) + iconGap;
      this.buttonWidth = Fonts.SIM.get(fontSize).stringWidth(buttonLabel)
         + iconWidthWithGap
         + horizontalPadding * 2.0F;
      this.buttonHeight = buttonHeight;
      this.buttonX = x + width - this.buttonWidth;
      this.buttonY = y + this.height / 2.0F - buttonHeight / 2.0F;
      this.hovered = this.contains(mouseX, mouseY, this.buttonX, this.buttonY, this.buttonWidth, this.buttonHeight);
      this.hoverAnimation.animateTo(this.hovered ? 1.0F : 0.0F);
      this.pressAnimation.animateTo(this.pressed && this.hovered ? 1.0F : 0.0F);
      float hoverProgress = this.hoverAnimation.getValue();
      float pressProgress = this.pressAnimation.getValue();
      int alphaByte = Math.round(ALPHA_SCALE * alpha);
      int fillColor = this.theme
         .blendColorsPremultiplied(
            this.theme.controlSurface(alphaByte),
            ColorUtils.argb(255, 255, 255, alphaByte),
            hoverProgress
         );
      int outlineColor = this.theme
         .blendColorsPremultiplied(
            this.theme.hoverSurface(alphaByte),
            ColorUtils.argb(255, 255, 255, alphaByte),
            hoverProgress
         );
      int textColor = ColorUtils.lerp(
         ColorUtils.argb(163, 163, 163, alphaByte), ColorUtils.argb(12, 12, 12, alphaByte), hoverProgress
      );
      if (pressProgress > MIN_PRESS_PROGRESS) {
         fillColor = ColorUtils.lerp(
            fillColor, ColorUtils.argb(0, 0, 0, alphaByte), PRESS_DARKEN_FACTOR * pressProgress
         );
      }

      float pressScale = 1.0F - PRESS_SHRINK_FACTOR * pressProgress;
      float drawWidth = this.buttonWidth * pressScale;
      float drawHeight = this.buttonHeight * pressScale;
      float drawX = this.buttonX + (this.buttonWidth - drawWidth) / 2.0F;
      float drawY = this.buttonY + (this.buttonHeight - drawHeight) / 2.0F;
      String settingName = this.setting.getName();
      Fonts.SIM
         .get(fontSize)
         .drawStringVerticallyCentered(
            settingName,
            x - Fonts.SIM.get(fontSize).firstGlyphOffsetX(settingName),
            y + this.height / 2.0F,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         drawX,
         drawY,
         drawWidth,
         drawHeight,
         this.scaleValue(FILL_CORNER_RADIUS),
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         drawX,
         drawY,
         drawWidth,
         drawHeight,
         this.scaleValue(OUTLINE_CORNER_RADIUS),
         outlineColor,
         this.scaleValue(OUTLINE_THICKNESS)
      );
      float contentX = drawX + horizontalPadding;
      float contentY = drawY + drawHeight / 2.0F;
      if (!iconGlyph.isEmpty()) {
         Fonts.ICONS_NEW
            .get(fontSize)
            .drawStringVerticallyCentered(iconGlyph, contentX, contentY - this.scaleValue(ICON_Y_OFFSET), textColor);
         contentX += Fonts.ICONS_NEW.get(fontSize).stringWidth(iconGlyph)
            + iconGap;
      }

      Fonts.SIM
         .get(fontSize)
         .drawStringVerticallyCentered(
            buttonLabel,
            contentX - Fonts.SIM.get(fontSize).firstGlyphOffsetX(buttonLabel),
            contentY,
            textColor
         );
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
      if (button != 0) {
         return false;
      }

      if (!this.contains(mouseX, mouseY, this.buttonX, this.buttonY, this.buttonWidth, this.buttonHeight)) {
         return false;
      }

      this.pressed = true;
      return true;
   }

   @Override
   public void onHidden() {
      this.pressed = false;
      this.hovered = false;
      this.hoverAnimation.snapTo(0.0F);
      this.pressAnimation.snapTo(0.0F);
   }

   @Override
   public void updateLayout(float width) {
      this.height = Math.max(Fonts.SIM.get(this.scaleValue(LAYOUT_FONT_SIZE)).fontSize(), this.scaleValue(LAYOUT_MIN_HEIGHT));
   }

   public ActionSettingComponent(ActionSetting setting) {
      super(setting, 0.0F);
      this.hoverAnimation = new Animation(Easing.SINE_IN_OUT, HOVER_DURATION_MILLIS);
      this.pressAnimation = new Animation(Easing.CUBIC_OUT, PRESS_DURATION_MILLIS);
      this.height = Math.max(Fonts.SIM.get(INITIAL_FONT_SIZE).fontSize(), INITIAL_MIN_HEIGHT);
   }
}
