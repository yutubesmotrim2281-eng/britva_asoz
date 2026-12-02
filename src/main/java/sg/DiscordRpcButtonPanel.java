package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class DiscordRpcButtonPanel extends sg.ClickGuiPanel {
   private static final String UNUSED_ICON_GLYPH = "7";
   private static final int UNUSED_DISCORD_RED = 88;
   private static final int UNUSED_DISCORD_GREEN = 101;
   private static final int UNUSED_DISCORD_BLUE = 242;
   private final Animation hoverAnimation;
   private static final long HOVER_DURATION_MILLIS = 120L;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float HOVER_SCALE_BASE = 0.96F;
   private static final float HOVER_SCALE_FACTOR = 0.04F;
   private static final float CORNER_RADIUS = 8.0F;
   private static final float OUTLINE_WIDTH = 0.5F;
   private static final float ICON_SIZE = 8.0F;
   private static final String ICON_GLYPH = "7";

   @Override
   public boolean mouseClicked(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int button) {
      if (button == 0
         && this.layout
            .contains(
               mouseX,
               mouseY,
               box.x(),
               box.y(),
               box.w(),
               box.h()
            )) {
         Minecraft.getInstance().setScreen(new sg.DiscordPresenceSettingsScreen());
         return true;
      } else {
         return false;
      }
   }

   public DiscordRpcButtonPanel(sg.ClickGuiLayout layout) {
      super(layout);
      this.hoverAnimation = new Animation(Easing.SINE_IN_OUT, HOVER_DURATION_MILLIS);
   }

   @Override
   public void render(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      float scale = this.layout.getScale();
      int alphaByte = Math.round(ALPHA_SCALE * alpha);
      boolean hovered = this.layout
         .contains(
            mouseX,
            mouseY,
            box.x(),
            box.y(),
            box.w(),
            box.h()
         );
      this.hoverAnimation.animateTo(hovered ? 1.0F : 0.0F);
      float hoverProgress = this.hoverAnimation.getValue();
      int fillColor = this.layout.panelFill(alphaByte);
      int outlineColor = ColorUtils.lerp(
         this.layout.panelOutline(alphaByte), this.layout.getTheme().hoverSurface(alphaByte), hoverProgress
      );
      int iconColor = ColorUtils.lerp(
         ColorUtils.argb(120, 120, 120, alphaByte), ColorUtils.argb(88, 101, 242, alphaByte), hoverProgress
      );
      float hoverScale = HOVER_SCALE_BASE + hoverProgress * HOVER_SCALE_FACTOR;
      float drawWidth = box.w() * hoverScale;
      float drawHeight = box.h() * hoverScale;
      float left = box.cx() - drawWidth / 2.0F;
      float top = box.cy() - drawHeight / 2.0F;
      float cornerRadius = CORNER_RADIUS * scale * hoverScale;
      this.layout
         .getTheme()
         .drawMaterialPanel(
            left,
            top,
            drawWidth,
            drawHeight,
            cornerRadius,
            alpha
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         left,
         top,
         drawWidth,
         drawHeight,
         cornerRadius,
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         left,
         top,
         drawWidth,
         drawHeight,
         cornerRadius,
         outlineColor,
         OUTLINE_WIDTH * scale
      );
      Fonts.ICONS_NEW
         .get(ICON_SIZE * scale * hoverScale)
         .drawStringCenteredBoth(ICON_GLYPH, box.cx(), box.cy(), iconColor);
   }
}
