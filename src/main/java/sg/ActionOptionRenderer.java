package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import net.minecraft.client.gui.GuiGraphics;

public final class ActionOptionRenderer extends sg.OptionRenderer<sg.ActionOption> {
   private final Animation hoverAnimation;
   private final Animation pressedAnimation;
   private final Animation labelHoverAnimation;
   private static final long HOVER_DURATION_MS = 180L;
   private static final long PRESS_DURATION_MS = 120L;
   private static final long LABEL_HOVER_DURATION_MS = 160L;
   private static final float PRESS_VISIBLE_THRESHOLD = 0.01F;
   private static final float TEXT_ALPHA_SCALE = 255.0F;
   private static final float BACKGROUND_ALPHA_SCALE = 200.0F;
   private static final float BACKGROUND_RADIUS = 4.0F;
   private static final float LABEL_FONT_SIZE = 6.0F;
   private static final float LABEL_HOVER_BLEND = 0.6F;

   public void render(
      GuiGraphics graphics,
      sg.ActionOption option,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      boolean rowHovered = this.contains(
         x, y, width, mouseX, mouseY
      );
      this.hoverAnimation.animateTo(rowHovered ? 1.0F : 0.0F);
      this.pressedAnimation.animateTo(this.pressedAnimation.getValue() > PRESS_VISIBLE_THRESHOLD ? 1.0F : 0.0F);
      float hoverProgress = this.hoverAnimation.getValue();
      float pressedProgress = this.pressedAnimation.getValue();
      float alphaSquared = alpha * alpha;
      float alphaCubed = alphaSquared * alpha;
      int textAlpha = Math.round(alphaCubed * TEXT_ALPHA_SCALE);
      int backgroundAlpha = Math.round(alphaCubed * BACKGROUND_ALPHA_SCALE);
      int baseSurfaceColor = this.getTheme() == null
         ? ColorUtils.argb(15, 15, 15, backgroundAlpha)
         : this.getTheme().baseSurface(backgroundAlpha);
      int hoverSurfaceColor = this.getTheme() == null
         ? ColorUtils.argb(18, 18, 18, backgroundAlpha)
         : this.getTheme().hoverSurface(backgroundAlpha);
      int subduedTextColor = this.getTheme() == null
         ? ColorUtils.argb(163, 163, 163, textAlpha)
         : this.getTheme().subduedTextColor(textAlpha);
      int whiteTextColor = this.getTheme() == null
         ? ColorUtils.argb(255, 255, 255, textAlpha)
         : this.getTheme().white(textAlpha);
      int backgroundColor = ColorUtils.lerp(
         baseSurfaceColor, hoverSurfaceColor, Math.max(hoverProgress, pressedProgress)
      );
      int rowLabelColor = ColorUtils.lerp(subduedTextColor, whiteTextColor, hoverProgress);
      sg.ShaderGuiDrawing.Rounded.draw(
         x, y, width, this.getScaledHeight(), BACKGROUND_RADIUS * this.scaleValue(1.0F), backgroundColor
      );
      float fontSize = this.scaleValue(LABEL_FONT_SIZE);
      float labelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(option.getName());
      float labelHeight = Fonts.SUS_MEDIUM.get(fontSize).fontSize();
      float labelX = x + width / 2.0F - labelWidth / 2.0F;
      float labelY = y + this.getScaledHeight() / 2.0F - labelHeight / 2.0F;
      boolean labelHovered = mouseX >= labelX
         && mouseX <= labelX + labelWidth
         && mouseY >= labelY
         && mouseY <= labelY + labelHeight;
      this.labelHoverAnimation.animateTo(labelHovered ? 1.0F : 0.0F);
      if (this.getOverlay() != null) {
         this.getOverlay()
            .trackLabelHover(
               option,
               labelX,
               labelY,
               labelWidth,
               labelHeight,
               mouseX,
               mouseY
            );
      }

      float labelHoverProgress = this.labelHoverAnimation.getValue();
      int labelColor = ColorUtils.lerp(rowLabelColor, whiteTextColor, labelHoverProgress * LABEL_HOVER_BLEND);
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(option.getName(), labelX, labelY, labelColor);
      if (this.getOverlay() != null) {
         this.getOverlay()
            .renderBindLabel(
               option,
               Fonts.SUS_MEDIUM,
               fontSize,
               option.getName(),
               labelX,
               labelY,
               ColorUtils.alpha(labelColor)
            );
      }
   }

   public boolean mouseClicked(
      sg.ActionOption option,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      if (button == 0
         && this.contains(x, y, width, mouseX, mouseY)) {
         this.pressedAnimation.snapTo(1.0F);
         option.runAction();
         return true;
      } else {
         return false;
      }
   }

   public ActionOptionRenderer() {
      this.hoverAnimation = new Animation(Easing.SINE_IN_OUT, HOVER_DURATION_MS);
      this.pressedAnimation = new Animation(Easing.SINE_IN_OUT, PRESS_DURATION_MS);
      this.labelHoverAnimation = new Animation(Easing.SINE_IN_OUT, LABEL_HOVER_DURATION_MS);
      this.withHeight(18);
   }
}
