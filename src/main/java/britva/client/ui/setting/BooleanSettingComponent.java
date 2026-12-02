package britva.client.ui.setting;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.setting.BooleanSetting;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import sg.ShaderGuiDrawing;

public final class BooleanSettingComponent extends SettingComponent<BooleanSetting> {
   private final Animation toggleAnimation;
   private static final float INITIAL_FONT_SIZE = 6.0F;
   private static final float INITIAL_MIN_HEIGHT = 7.0F;
   private static final float LAYOUT_FONT_SIZE = 6.0F;
   private static final float LAYOUT_MIN_HEIGHT = 7.0F;
   private static final float RENDER_FONT_SIZE = 6.0F;
   private static final float TOGGLE_WIDTH = 12.0F;
   private static final float TOGGLE_HEIGHT = 7.0F;
   private static final float THUMB_SIZE = 5.0F;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float THUMB_END_PADDING = 3.0F;
   private static final float LABEL_X_OFFSET = 1.5F;
   private static final float THUMB_OUTLINE_X_OFFSET = 0.5F;
   private static final float THUMB_OUTLINE_Y_OFFSET = 0.5F;
   private static final float THUMB_OUTLINE_RADIUS_OFFSET = 0.5F;
   private static final float THUMB_OUTLINE_WIDTH = 1.5F;

   @Override
   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      if (button == 0
         && this.contains(mouseX, mouseY, x, y, width, this.height)) {
         this.setting.setValue(!this.setting.getValue());
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void updateLayout(float width) {
      this.height = Math.max(Fonts.SIM.get(this.scaleValue(LAYOUT_FONT_SIZE)).fontSize(), this.scaleValue(LAYOUT_MIN_HEIGHT));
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
      float fontSize = this.scaleValue(RENDER_FONT_SIZE);
      float toggleWidth = this.scaleValue(TOGGLE_WIDTH);
      float toggleHeight = this.scaleValue(TOGGLE_HEIGHT);
      float thumbSize = this.scaleValue(THUMB_SIZE);
      float toggleX = x + width - toggleWidth;
      float toggleY = y + this.height / 2.0F - toggleHeight / 2.0F;
      int opacity = Math.round(ALPHA_SCALE * alpha);
      this.toggleAnimation.animateTo(this.setting.getValue() ? 1.0F : 0.0F);
      int thumbColor = ColorUtils.lerp(
         ColorUtils.argb(92, 92, 92, opacity), ColorUtils.argb(12, 12, 12, opacity), this.toggleAnimation.getValue()
      );
      int trackColor = ColorUtils.lerp(
         ColorUtils.argb(38, 38, 38, opacity), ColorUtils.argb(255, 255, 255, opacity), this.toggleAnimation.getValue()
      );
      float thumbX = toggleX
         + this.scaleValue(1.0F)
         + (toggleWidth - thumbSize - this.scaleValue(THUMB_END_PADDING) + this.scaleValue(1.0F)) * this.toggleAnimation.getValue();
      float thumbY = toggleY + toggleHeight / 2.0F - thumbSize / 2.0F;
      Fonts.SIM
         .get(fontSize)
         .drawStringVerticallyCentered(
            this.setting.getName(),
            x - Fonts.SIM.get(fontSize).firstGlyphOffsetX(this.setting.getName()) + this.scaleValue(LABEL_X_OFFSET),
            y + this.height / 2.0F,
            ColorUtils.argb(255, 255, 255, opacity)
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         toggleX,
         toggleY,
         toggleWidth,
         toggleHeight,
         toggleHeight / 2.0F,
         trackColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         thumbX - this.scaleValue(THUMB_OUTLINE_X_OFFSET),
         thumbY - this.scaleValue(THUMB_OUTLINE_Y_OFFSET),
         thumbSize + this.scaleValue(1.0F),
         thumbSize + this.scaleValue(1.0F),
         thumbSize / 2.0F + this.scaleValue(THUMB_OUTLINE_RADIUS_OFFSET),
         thumbColor,
         this.scaleValue(THUMB_OUTLINE_WIDTH)
      );
   }

   public BooleanSettingComponent(BooleanSetting setting) {
      super(setting, 0.0F);
      float fontSize = INITIAL_FONT_SIZE;
      float minimumHeight = INITIAL_MIN_HEIGHT;
      float initialHeight = Math.max(Fonts.SIM.get(fontSize).fontSize(), minimumHeight);
      int animationDuration = 180;
      this.height = initialHeight;
      this.toggleAnimation = new Animation(Easing.SINE_IN_OUT, animationDuration);
      this.toggleAnimation.snapTo(setting.getValue() ? 1.0F : 0.0F);
   }
}
