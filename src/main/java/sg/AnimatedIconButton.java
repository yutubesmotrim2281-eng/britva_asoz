package sg;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class AnimatedIconButton extends AbstractWidget {
   public static final int STYLE_FROSTED = 0;
   public static final int STYLE_LIGHT = 1;
   public static final int STYLE_TRANSLUCENT = 2;
   public static final int STYLE_TRANSLUCENT_SECONDARY = 3;
   public static final int STYLE_ACCENT = 4;
   private static final float CONTENT_PADDING = 16.0F;
   private sg.UiIcon icon;
   private final Runnable onPress;
   private final int style;
   private float fontSize;
   private long openedAtMillis;
   private int entranceIndex;
   private boolean centerContent;
   private int iconColorOverride;
   private int focusColor;
   private int textColorOverride;
   private boolean hideBackground;
   private final sg.UiMotion.Spring hoverSpring;
   private final sg.UiMotion.Spring pressSpring;
   private boolean pressed;
   private final sg.TextWipeTransition textTransition;
   private static final float DEFAULT_FONT_SIZE = 11.0F;
   private static final int DEFAULT_FOCUS_COLOR = -8210689;
   private static final float MIN_PRESS_FEEDBACK = 0.6F;
   private static final float PRESS_INSET_RATIO = 0.045F;
   private static final float BASE_RADIUS = 9.0F;
   private static final int ACCENT_IDLE_BACKGROUND = -12619816;
   private static final int ACCENT_HOVER_BACKGROUND = -8210689;
   private static final int LIGHT_IDLE_BACKGROUND = -788742;
   private static final int LIGHT_TEXT_COLOR = -16052717;
   private static final int TRANSLUCENT_BACKGROUND = 788529151;
   private static final float TRANSLUCENT_HOVER_ALPHA = 0.85F;
   private static final int TRANSLUCENT_IDLE_TEXT_COLOR = -6116424;
   private static final int DEFAULT_IDLE_BACKGROUND = 788529151;
   private static final int DEFAULT_HOVER_BACKGROUND = 1509949439;
   private static final float DEFAULT_HOVER_BACKGROUND_PROGRESS = 0.55F;
   private static final int DEFAULT_TEXT_BLEND_START = -3551014;
   private static final int DEFAULT_TEXT_BLEND_END = -788742;
   private static final float DEFAULT_TEXT_BLEND_PROGRESS = 0.55F;
   private static final int DEFAULT_HOVER_TEXT_COLOR = -788742;
   private static final float DISABLED_BACKGROUND_ALPHA = 0.5F;
   private static final int DISABLED_TEXT_COLOR = -6116424;
   private static final float FROSTED_IDLE_SHADE = 0.12F;
   private static final float FROSTED_HOVER_SHADE = 0.2F;
   private static final float FROSTED_PRESS_SHADE_REDUCTION = 0.05F;
   private static final float DISABLED_PANEL_ALPHA = 0.5F;
   private static final int FROSTED_IDLE_TINT = 318767103;
   private static final int FROSTED_HOVER_TINT = 738197503;
   private static final float FOCUS_STROKE_ALPHA = 0.55F;
   private static final int OVERRIDE_HOVER_TEXT_COLOR = -788742;
   private static final float OVERRIDE_HOVER_BLEND_PROGRESS = 0.25F;
   private static final float TEXT_LEFT_PADDING = 16.0F;
   private static final float CENTERED_ICON_TEXT_GAP = 13.0F;
   private static final float ICON_TEXT_GAP = 11.0F;

   public sg.AnimatedIconButton fontSize(float fontSize) {
      this.fontSize = fontSize;
      return this;
   }

   public sg.AnimatedIconButton textColor(int color) {
      this.textColorOverride = color;
      return this;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput output) {
      this.defaultButtonNarrationText(output);
   }

   public sg.AnimatedIconButton withoutBackground() {
      this.hideBackground = true;
      return this;
   }

   public sg.AnimatedIconButton iconColor(int color) {
      this.iconColorOverride = color;
      return this;
   }

   public AnimatedIconButton(
      int x,
      int y,
      int width,
      int height,
      Component message,
      sg.UiIcon icon,
      int style,
      Runnable onPress
   ) {
      super(x, y, width, height, message);
      this.fontSize = DEFAULT_FONT_SIZE;
      this.focusColor = DEFAULT_FOCUS_COLOR;
      this.hoverSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
      this.pressSpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
      this.textTransition = new sg.TextWipeTransition();
      this.icon = icon;
      this.style = style;
      this.onPress = onPress;
   }

   public sg.AnimatedIconButton entranceIndex(int index) {
      this.entranceIndex = index;
      return this;
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      this.pressed = true;
      this.pressSpring.setPosition(Math.max(this.pressSpring.value(), MIN_PRESS_FEEDBACK));
      this.onPress.run();
   }

   @Override
   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      float scale = sg.UiRenderer.resolutionScale();
      if (this.openedAtMillis == 0L) {
         this.openedAtMillis = Util.getMillis();
      }

      float entranceAlpha = sg.UiStyleMath.staggeredProgress(Util.getMillis() - this.openedAtMillis, this.entranceIndex);
      if (!(entranceAlpha <= 0.0F)) {
         boolean hovered = this.active && (this.isHovered() || this.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard());
         this.pressed = this.pressed && sg.UiMotion.isLeftMouseDown();
         float hoverProgress = Mth.clamp(this.hoverSpring.update(hovered ? 1.0F : 0.0F), 0.0F, 1.0F);
         float pressProgress = Mth.clamp(this.pressSpring.update(this.pressed && this.isHovered() ? 1.0F : 0.0F), 0.0F, 1.0F);
         float pressInset = pressProgress * Math.min(this.width, this.height) * PRESS_INSET_RATIO;
         float radius = Math.min(BASE_RADIUS * scale, this.height / 2.0F);
         sg.CornerRadii radii = sg.CornerRadii.all(
            Math.max(1.0F, radius - pressInset)
         );
         float x = this.getX() + pressInset;
         float y = this.getY() + pressInset;
         float width = this.width - pressInset * 2.0F;
         float height = this.height - pressInset * 2.0F;
         int backgroundColor;
         int textColor;
         if (this.style == 4) {
            backgroundColor = sg.UiStyleMath.lerpColor(ACCENT_IDLE_BACKGROUND, ACCENT_HOVER_BACKGROUND, hoverProgress);
            textColor = -1;
         } else if (this.style == 1) {
            backgroundColor = sg.UiStyleMath.lerpColor(LIGHT_IDLE_BACKGROUND, -1, hoverProgress);
            textColor = LIGHT_TEXT_COLOR;
         } else if (this.style != 2 && this.style != 3) {
            backgroundColor = sg.UiStyleMath.lerpColor(DEFAULT_IDLE_BACKGROUND, DEFAULT_HOVER_BACKGROUND, hoverProgress * DEFAULT_HOVER_BACKGROUND_PROGRESS);
            textColor = sg.UiStyleMath.lerpColor(
               sg.UiStyleMath.lerpColor(DEFAULT_TEXT_BLEND_START, DEFAULT_TEXT_BLEND_END, DEFAULT_TEXT_BLEND_PROGRESS), DEFAULT_HOVER_TEXT_COLOR, hoverProgress
            );
         } else {
            backgroundColor = sg.UiStyleMath.scaleAlpha(TRANSLUCENT_BACKGROUND, hoverProgress * TRANSLUCENT_HOVER_ALPHA);
            textColor = sg.UiStyleMath.lerpColor(TRANSLUCENT_IDLE_TEXT_COLOR, this.focusColor, hoverProgress);
         }

         if (!this.active) {
            backgroundColor = sg.UiStyleMath.scaleAlpha(backgroundColor, DISABLED_BACKGROUND_ALPHA);
            textColor = DISABLED_TEXT_COLOR;
         }

         textColor = sg.UiStyleMath.scaleAlpha(textColor, entranceAlpha);
         if (this.style == 0) {
            float shade = Mth.lerp(hoverProgress, FROSTED_IDLE_SHADE, FROSTED_HOVER_SHADE) - pressProgress * FROSTED_PRESS_SHADE_REDUCTION;
            sg.UiRenderer.drawPanel(
               x,
               y,
               width,
               height,
               radii,
               entranceAlpha * (this.active ? 1.0F : DISABLED_PANEL_ALPHA),
               shade,
               sg.UiStyleMath.lerpColor(FROSTED_IDLE_TINT, FROSTED_HOVER_TINT, hoverProgress)
            );
         } else if (!this.hideBackground) {
            sg.UiRenderer.drawRoundedRect(
               x,
               y,
               width,
               height,
               radii,
               sg.UiStyleMath.scaleAlpha(backgroundColor, entranceAlpha)
            );
         }

         if (this.isFocused() && !this.hideBackground && Minecraft.getInstance().getLastInputType().isKeyboard()) {
            sg.UiRenderer.drawInsetStroke(
               x,
               y,
               width,
               height,
               radii,
               Math.max(1.0F, scale),
               sg.UiStyleMath.scaleAlpha(this.focusColor, FOCUS_STROKE_ALPHA)
            );
         }

         if (this.textColorOverride != 0) {
            textColor = sg.UiStyleMath.scaleAlpha(
               sg.UiStyleMath.lerpColor(this.textColorOverride, OVERRIDE_HOVER_TEXT_COLOR, hoverProgress * OVERRIDE_HOVER_BLEND_PROGRESS), entranceAlpha
            );
         }

         int iconColor = this.iconColorOverride == 0 ? textColor : this.iconColorOverride;
         float iconSize = this.fontSize + 2.0F * scale;
         String text = this.getMessage().getString();
         float contentX = x + TEXT_LEFT_PADDING * scale;
         if (this.centerContent) {
            float contentWidth = sg.UiRenderer.textWidth(this.getMessage().getString(), this.fontSize)
               + (this.icon == null ? 0.0F : this.fontSize + CENTERED_ICON_TEXT_GAP * scale);
            contentX = x + (width - contentWidth) / 2.0F;
         }

         float textY = y + (height - this.fontSize) / 2.0F;
         if (this.icon != null) {
            this.icon
               .drawGlyph(
                  contentX,
                  textY - 1.0F * scale,
                  iconSize,
                  iconColor
               );
         }

         if (!text.isEmpty()) {
            this.textTransition
               .render(
                  text,
                  contentX + (this.icon == null ? 0.0F : iconSize + ICON_TEXT_GAP * scale),
                  textY,
                  this.fontSize,
                  textColor,
                  0
               );
         }
      }
   }

   public sg.AnimatedIconButton centered() {
      this.centerContent = true;
      return this;
   }

   public sg.AnimatedIconButton openedAtMillis(long openedAtMillis) {
      this.openedAtMillis = openedAtMillis;
      return this;
   }

   public sg.AnimatedIconButton focusColor(int color) {
      this.focusColor = color;
      return this;
   }

   public sg.AnimatedIconButton icon(sg.UiIcon icon) {
      this.icon = icon;
      return this;
   }
}
