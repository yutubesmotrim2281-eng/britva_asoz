package britva.client.ui.setting;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.setting.MultiSelectSetting;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.LinkedHashMap;
import java.util.Map;
import org.joml.Vector2f;
import sg.ShaderGuiDrawing;

public final class MultiSelectSettingComponent extends SettingComponent<MultiSelectSetting> {
   private final Map<String, Animation> selectionAnimations = new LinkedHashMap<>();
   private static final float LAYOUT_OPTION_PADDING = 2.5F;
   private static final float LAYOUT_LABEL_GAP = 4.0F;
   private static final float LAYOUT_FONT_SIZE = 6.0F;
   private static final float RENDER_OPTION_PADDING = 2.5F;
   private static final float RENDER_LABEL_GAP = 4.0F;
   private static final float RENDER_FONT_SIZE = 6.0F;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float CLICK_OPTION_PADDING = 2.5F;
   private static final float CLICK_LABEL_GAP = 4.0F;
   private static final float CLICK_FONT_SIZE = 6.0F;
   private static final float OPTION_TEXT_SIZE = 5.0F;
   private static final float FILL_CORNER_RADIUS = 3.0F;
   private static final float OUTLINE_CORNER_RADIUS = 3.0F;
   private static final float OUTLINE_THICKNESS = 0.5F;

   private void renderOption(
      String option,
      float x,
      float y,
      float width,
      float height,
      int alphaByte
   ) {
      float selectionProgress = this.selectionProgress(option);
      int fillColor = this.theme
         .blendColorsPremultiplied(this.theme.controlSurface(alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), selectionProgress);
      int outlineColor = this.theme
         .blendColorsPremultiplied(this.theme.hoverSurface(alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), selectionProgress);
      int textColor = ColorUtils.lerp(
         ColorUtils.argb(163, 163, 163, alphaByte), ColorUtils.argb(12, 12, 12, alphaByte), selectionProgress
      );
      float fontSize = this.scaleValue(OPTION_TEXT_SIZE);
      float textWidth = Fonts.SIM.get(fontSize).stringWidth(option);
      float textHeight = Fonts.SIM.get(fontSize).fontSize();
      sg.ShaderGuiDrawing.Rounded.draw(
         x, y, width, height, this.scaleValue(FILL_CORNER_RADIUS), fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         this.scaleValue(OUTLINE_CORNER_RADIUS),
         outlineColor,
         this.scaleValue(OUTLINE_THICKNESS)
      );
      Fonts.SIM
         .get(fontSize)
         .drawString(
            option,
            x + width / 2.0F - textWidth / 2.0F,
            y + height / 2.0F - textHeight / 2.0F,
            textColor
         );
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
      float optionPadding = this.scaleValue(RENDER_OPTION_PADDING);
      float labelGap = this.scaleValue(RENDER_LABEL_GAP);
      float optionGap = this.scaleValue(2.0F);
      float verticalPadding = 0.0F;
      float horizontalPadding = 0.0F;
      float labelXOffset = this.scaleValue(2.0F);
      float fontSize = this.scaleValue(RENDER_FONT_SIZE);
      float optionHeight = Fonts.SIM.get(fontSize).fontSize() + optionPadding * 2.0F;
      float labelHeight = Fonts.SIM.get(fontSize).visualHeight(this.setting.getName());
      float optionsHeight = this.height - verticalPadding * 2.0F - labelHeight - labelGap;
      float contentHeight = labelHeight + labelGap + optionsHeight;
      float contentY = y + (this.height - contentHeight) / 2.0F;
      Vector2f cursor = new Vector2f(
         x + horizontalPadding, contentY + labelHeight + labelGap
      );
      int alphaByte = Math.round(ALPHA_SCALE * alpha);
      Fonts.SIM
         .get(fontSize)
         .drawString(
            this.setting.getName(),
            x + labelXOffset - Fonts.SIM.get(fontSize).firstGlyphOffsetX(this.setting.getName()),
            contentY - Fonts.SIM.get(fontSize).visualTop(this.setting.getName()),
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
      this.setting
         .getOptions()
         .forEach(
            option -> {
               float optionWidth = Fonts.SIM.get(fontSize).stringWidth(option)
                  + optionPadding * 2.0F;
               if (cursor.x + optionWidth > x + width - horizontalPadding
                  && cursor.x > x + horizontalPadding) {
                  cursor.x = x + horizontalPadding;
                  cursor.y += optionHeight + optionGap;
               }

               this.renderOption(
                  option,
                  cursor.x,
                  cursor.y,
                  optionWidth,
                  optionHeight,
                  alphaByte
               );
               cursor.x += optionWidth + optionGap;
            }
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
      if (button == 0
         && this.contains(mouseX, mouseY, x, y, width, this.height)) {
         float optionPadding = this.scaleValue(CLICK_OPTION_PADDING);
         float labelGap = this.scaleValue(CLICK_LABEL_GAP);
         float optionGap = this.scaleValue(2.0F);
         float verticalPadding = 0.0F;
         float horizontalPadding = 0.0F;
         float fontSize = this.scaleValue(CLICK_FONT_SIZE);
         float optionHeight = Fonts.SIM.get(fontSize).fontSize() + optionPadding * 2.0F;
         float labelHeight = Fonts.SIM.get(fontSize).visualHeight(this.setting.getName());
         float optionsHeight = this.height - verticalPadding * 2.0F - labelHeight - labelGap;
         float contentHeight = labelHeight + labelGap + optionsHeight;
         float optionX = x + horizontalPadding;
         float optionY = y
            + (this.height - contentHeight) / 2.0F
            + labelHeight
            + labelGap;

         for (String option : this.setting.getOptions()) {
            float optionWidth = Fonts.SIM.get(fontSize).stringWidth(option)
               + optionPadding * 2.0F;
            if (optionX + optionWidth > x + width - horizontalPadding
               && optionX > x + horizontalPadding) {
               optionX = x + horizontalPadding;
               optionY += optionHeight + optionGap;
            }

            if (this.contains(
               mouseX,
               mouseY,
               optionX,
               optionY,
               optionWidth,
               optionHeight
            )) {
               this.setting.toggle(option);
               return true;
            }

            optionX += optionWidth + optionGap;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void updateLayout(float width) {
      float optionPadding = this.scaleValue(LAYOUT_OPTION_PADDING);
      float labelGap = this.scaleValue(LAYOUT_LABEL_GAP);
      float optionGap = this.scaleValue(2.0F);
      float verticalPadding = 0.0F;
      float horizontalPadding = 0.0F;
      float fontSize = this.scaleValue(LAYOUT_FONT_SIZE);
      float optionHeight = Fonts.SIM.get(fontSize).fontSize() + optionPadding * 2.0F;
      float rowCount = this.setting.getOptions().isEmpty() ? 0.0F : 1.0F;
      float rowWidth = 0.0F;

      for (String option : this.setting.getOptions()) {
         float optionWidth = Fonts.SIM.get(fontSize).stringWidth(option)
            + optionPadding * 2.0F;
         if (rowWidth + optionWidth > width - horizontalPadding * 2.0F
            && rowWidth > 0.0F) {
            rowCount++;
            rowWidth = 0.0F;
         }

         rowWidth += optionWidth + optionGap;
      }

      this.height = verticalPadding * 2.0F
         + Fonts.SIM.get(fontSize).visualHeight(this.setting.getName())
         + labelGap
         + rowCount * optionHeight
         + Math.max(0.0F, rowCount - 1.0F) * optionGap;
   }

   public MultiSelectSettingComponent(MultiSelectSetting setting) {
      super(setting, 0.0F);
   }

   private float selectionProgress(String option) {
      int durationMillis = 180;
      Animation animation = this.selectionAnimations.computeIfAbsent(option, initializedOption -> {
         Animation initialSelectionAnimation = new Animation(Easing.SINE_IN_OUT, durationMillis);
         initialSelectionAnimation.snapTo(this.setting.isSelected(initializedOption) ? 1.0F : 0.0F);
         return initialSelectionAnimation;
      });
      animation.animateTo(this.setting.isSelected(option) ? 1.0F : 0.0F);
      return animation.getValue();
   }
}
