package britva.client.screen.alpha;

import britva.client.BritvaClient;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;
import sg.ShaderGuiDrawing;

public final class AlphaNoticeScreen extends Screen {
   private static final String чИ = "ALPHA";
   private static final String чА = "Ты играешь в Alpha версию";
   private static final String[] BODY_LINES = new String[]{AlphaNoticeScreen.FIRST_BODY_LINE, AlphaNoticeScreen.SECOND_BODY_LINE, AlphaNoticeScreen.THIRD_BODY_LINE};
   private static final String чЯ = "Окей";
   private static final long ЬР = 7000L;
   private static boolean shownOnce = false;
   private final Animation visibilityAnimation;
   private final Animation buttonEnableAnimation;
   private final Animation hoverAnimation;
   private final Animation pressAnimation;
   private final long openedAtMillis;
   private boolean closing;
   private boolean buttonPressed;
   private float buttonX;
   private float buttonY;
   private float buttonWidth;
   private float buttonHeight;
   private static final float БI = 0.46F;
   private static final float БК = 0.18F;
   private static final String SCREEN_TITLE = "Alpha";
   private static final long FADE_DURATION_MILLIS = 300L;
   private static final long BUTTON_ENABLE_DURATION_MILLIS = 420L;
   private static final long HOVER_DURATION_MILLIS = 140L;
   private static final long PRESS_DURATION_MILLIS = 110L;
   private static final float CLOSE_ALPHA_THRESHOLD = 0.01F;
   private static final float COUNTDOWN_MILLIS_FLOAT = 7000.0F;
   private static final float OVERLAY_ALPHA = 175.0F;
   private static final float REFERENCE_SCREEN_HEIGHT = 540.0F;
   private static final float MIN_UI_SCALE = 0.85F;
   private static final float MAX_UI_SCALE = 1.7F;
   private static final float BADGE_FONT_SIZE = 5.0F;
   private static final float HEADING_FONT_SIZE = 9.5F;
   private static final float BODY_FONT_SIZE = 6.0F;
   private static final float BUTTON_FONT_SIZE = 6.5F;
   private static final float PANEL_PADDING = 15.0F;
   private static final float BADGE_HEIGHT = 11.0F;
   private static final float BODY_LINE_GAP = 4.0F;
   private static final float BUTTON_HEIGHT = 21.0F;
   private static final String MEASURED_HEADING_TEXT = "Ты играешь в Alpha версию";
   private static final float MIN_PANEL_WIDTH = 240.0F;
   private static final float MEASURED_HEADING_TOP_GAP = 10.0F;
   private static final float MEASURED_BODY_TOP_GAP = 9.0F;
   private static final float MEASURED_BUTTON_TOP_GAP = 13.0F;
   private static final float HIDDEN_PANEL_OFFSET = 14.0F;
   private static final float PANEL_CONTENT_ALPHA = 255.0F;
   private static final float PANEL_MIN_SCALE = 0.93F;
   private static final float PANEL_VISIBILITY_SCALE = 0.07F;
   private static final float PANEL_FILL_RADIUS = 9.0F;
   private static final float PANEL_FILL_ALPHA = 250.0F;
   private static final float PANEL_OUTLINE_RADIUS = 9.0F;
   private static final float PANEL_OUTLINE_ALPHA = 85.0F;
   private static final String MEASURED_BADGE_TEXT = "ALPHA";
   private static final float BADGE_EXTRA_WIDTH = 12.0F;
   private static final float BADGE_RADIUS = 3.5F;
   private static final float BADGE_FILL_ALPHA = 48.0F;
   private static final String BADGE_TEXT = "ALPHA";
   private static final float BADGE_TEXT_ALPHA = 235.0F;
   private static final float HEADING_TOP_GAP = 10.0F;
   private static final String HEADING_TEXT = "Ты играешь в Alpha версию";
   private static final float BODY_TOP_GAP = 9.0F;
   private static final float BODY_TEXT_ALPHA = 232.0F;
   private static final float BUTTON_TOP_GAP = 13.0F;
   private static final float MAX_ENABLE_ANIMATION = 1.2F;
   private static final float ENABLE_BOUNCE_SCALE = 0.05F;
   private static final float ENABLE_BOUNCE_MULTIPLIER = 5.0F;
   private static final float PRESS_SCALE = 0.03F;
   private static final float DISABLED_BUTTON_ALPHA = 14.0F;
   private static final float ENABLED_BUTTON_ALPHA = 200.0F;
   private static final float HOVER_BUTTON_ALPHA = 55.0F;
   private static final float MIN_PRESS_PROGRESS = 0.001F;
   private static final float PRESSED_BLACK_ALPHA = 255.0F;
   private static final float PRESS_DARKEN_AMOUNT = 0.18F;
   private static final float BUTTON_FILL_RADIUS = 4.0F;
   private static final float COUNTDOWN_FILL_RADIUS = 4.0F;
   private static final float COUNTDOWN_FILL_ALPHA = 16.0F;
   private static final float BUTTON_OUTLINE_RADIUS = 4.0F;
   private static final float BUTTON_OUTLINE_ALPHA = 110.0F;
   private static final float DISABLED_LABEL_ALPHA = 105.0F;
   private static final float ENABLED_LABEL_ALPHA = 255.0F;
   private static final String BUTTON_TEXT = "Окей";
   private static final float ACCENT_BRIGHT_THRESHOLD = 0.46F;
   private static final float ACCENT_BRIGHT_BASE = 0.46F;
   private static final float ACCENT_BRIGHT_NORMALIZER = 0.53999996F;
   private static final float ACCENT_DARKEN_AMOUNT = 0.75F;
   private static final float ACCENT_DARK_THRESHOLD = 0.18F;
   private static final float ACCENT_DARK_BASE = 0.18F;
   private static final float ACCENT_DARK_NORMALIZER = 0.18F;
   private static final float ACCENT_LIGHTEN_AMOUNT = 0.4F;
   private static final float FILL_LUMINANCE_THRESHOLD = 0.5F;
   private static final float FILL_ALPHA_NORMALIZER = 120.0F;
   private static final float FILL_LUMINANCE_BASE = 0.5F;
   private static final float FILL_LUMINANCE_NORMALIZER = 0.5F;
   private static final float FILL_DARKEN_AMOUNT = 0.75F;
   private static final float MIN_FILL_DARKEN_PROGRESS = 0.001F;
   private static final float RED_LUMINANCE_WEIGHT = 0.299F;
   private static final float GREEN_LUMINANCE_WEIGHT = 0.587F;
   private static final float BLUE_LUMINANCE_WEIGHT = 0.114F;
   private static final float CHANNEL_NORMALIZER = 255.0F;
   private static final long COUNTDOWN_MILLIS = 7000L;
   private static final String FIRST_BODY_LINE = "Клиент ещё в разработке, что-то может работать не так.";
   private static final String SECOND_BODY_LINE = "Если найдёшь баги, напиши их менеджеру";
   private static final String THIRD_BODY_LINE = "или создай тикет в нашем Discord.";
   private static final String NULL_PARAMETER_MESSAGE = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String GUI_GRAPHICS_PARAMETER_NAME = "g";
   private static final String NULL_PARAMETER_CLASS_NAME = "britva/client/screen/alpha/AlphaNoticeScreen";
   private static final String RENDER_METHOD_NAME = "render";
   private static final String BACKGROUND_METHOD_NAME = "renderBackground";

   private void renderPanel(
      float screenWidth,
      float screenHeight,
      float mouseX,
      float mouseY,
      float alpha,
      float countdownProgress
   ) {
      float uiScale = Mth.clamp(screenHeight / REFERENCE_SCREEN_HEIGHT, MIN_UI_SCALE, MAX_UI_SCALE);
      FontRenderer badgeFont = Fonts.SUS_MEDIUM.get(BADGE_FONT_SIZE * uiScale);
      FontRenderer headingFont = Fonts.SUS_MEDIUM.get(HEADING_FONT_SIZE * uiScale);
      FontRenderer bodyFont = Fonts.SUS_MEDIUM.get(BODY_FONT_SIZE * uiScale);
      FontRenderer buttonFont = Fonts.SUS_MEDIUM.get(BUTTON_FONT_SIZE * uiScale);
      float padding = PANEL_PADDING * uiScale;
      float badgeHeight = BADGE_HEIGHT * uiScale;
      float lineHeight = bodyFont.fontHeight() + BODY_LINE_GAP * uiScale;
      float buttonHeight = BUTTON_HEIGHT * uiScale;
      float panelWidth = headingFont.stringWidth(MEASURED_HEADING_TEXT);

      for (String measuredLine : BODY_LINES) {
         panelWidth = Math.max(panelWidth, bodyFont.stringWidth(measuredLine));
      }

      panelWidth = Math.max(panelWidth + padding * 2.0F, MIN_PANEL_WIDTH * uiScale);
      float panelHeight = padding
         + badgeHeight
         + MEASURED_HEADING_TOP_GAP * uiScale
         + headingFont.fontHeight()
         + MEASURED_BODY_TOP_GAP * uiScale
         + BODY_LINES.length * lineHeight
         + MEASURED_BUTTON_TOP_GAP * uiScale
         + buttonHeight
         + padding;
      float panelX = screenWidth / 2.0F - panelWidth / 2.0F;
      float panelY = screenHeight / 2.0F
         - panelHeight / 2.0F
         + (1.0F - alpha) * HIDDEN_PANEL_OFFSET * uiScale;
      int alphaByte = (int)(PANEL_CONTENT_ALPHA * alpha);
      GuiTransform.pushScale(
         panelX + panelWidth / 2.0F,
         panelY + panelHeight / 2.0F,
         PANEL_MIN_SCALE + PANEL_VISIBILITY_SCALE * alpha
      );

      try {
         sg.ShaderGuiDrawing.Rounded.draw(
            panelX,
            panelY,
            panelWidth,
            panelHeight,
            PANEL_FILL_RADIUS * uiScale,
            ColorUtils.argb(18, 18, 20, (int)(PANEL_FILL_ALPHA * alpha))
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            panelX,
            panelY,
            panelWidth,
            panelHeight,
            PANEL_OUTLINE_RADIUS * uiScale,
            themeAccent((int)(PANEL_OUTLINE_ALPHA * alpha)),
            1.0F
         );
         float contentY = panelY + padding;
         float badgeWidth = badgeFont.stringWidth(MEASURED_BADGE_TEXT) + BADGE_EXTRA_WIDTH * uiScale;
         sg.ShaderGuiDrawing.Rounded.draw(
            panelX + padding,
            contentY,
            badgeWidth,
            badgeHeight,
            BADGE_RADIUS * uiScale,
            darkenBrightFill(themeAccent((int)(BADGE_FILL_ALPHA * alpha)))
         );
         badgeFont.drawStringCenteredBoth(
            BADGE_TEXT,
            panelX + padding + badgeWidth / 2.0F,
            contentY + badgeHeight / 2.0F,
            ColorUtils.argb(255, 255, 255, (int)(BADGE_TEXT_ALPHA * alpha))
         );
         contentY += badgeHeight + HEADING_TOP_GAP * uiScale;
         headingFont.drawString(
            HEADING_TEXT,
            panelX + padding,
            contentY,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
         contentY += headingFont.fontHeight() + BODY_TOP_GAP * uiScale;

         for (String bodyLine : BODY_LINES) {
            bodyFont.drawString(
               bodyLine,
               panelX + padding,
               contentY,
               ColorUtils.argb(178, 178, 186, (int)(BODY_TEXT_ALPHA * alpha))
            );
            contentY += lineHeight;
         }

         contentY += BUTTON_TOP_GAP * uiScale;
         this.renderButton(
            buttonFont,
            panelX + padding,
            contentY,
            panelWidth - padding * 2.0F,
            buttonHeight,
            uiScale,
            mouseX,
            mouseY,
            alpha,
            countdownProgress
         );
      } finally {
         GuiTransform.pop();
      }
   }

   @Override
   public void renderBackground(
      @NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick
   ) {
      if (graphics == null) {
         reportNullParameter(1);
      }
   }

   public AlphaNoticeScreen() {
      super(Component.literal(SCREEN_TITLE));
      this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, FADE_DURATION_MILLIS);
      this.buttonEnableAnimation = new Animation(Easing.BACK_OUT, BUTTON_ENABLE_DURATION_MILLIS);
      this.hoverAnimation = new Animation(Easing.CUBIC_OUT, HOVER_DURATION_MILLIS);
      this.pressAnimation = new Animation(Easing.CUBIC_OUT, PRESS_DURATION_MILLIS);
      this.openedAtMillis = System.currentTimeMillis();
      this.visibilityAnimation.snapTo(0.0F);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0 && this.hitTestButton(mouseX, mouseY)) {
         this.buttonPressed = true;
      }

      return true;
   }

   public static boolean isOpen() {
      return Minecraft.getInstance().screen instanceof AlphaNoticeScreen;
   }

   private static int themeAccent(int alphaByte) {
      int color = ColorUtils.withAlpha(ColorUtils.getThemeColor(), alphaByte);
      float brightness = luminance(color);
      if (brightness > ACCENT_BRIGHT_THRESHOLD) {
         float darkenProgress = Math.min(1.0F, (brightness - ACCENT_BRIGHT_BASE) / ACCENT_BRIGHT_NORMALIZER);
         return ColorUtils.lerp(color, ColorUtils.argb(0, 0, 0, alphaByte), darkenProgress * ACCENT_DARKEN_AMOUNT);
      } else if (brightness < ACCENT_DARK_THRESHOLD) {
         float lightenProgress = Math.min(1.0F, (ACCENT_DARK_BASE - brightness) / ACCENT_DARK_NORMALIZER);
         return ColorUtils.lerp(color, ColorUtils.argb(255, 255, 255, alphaByte), lightenProgress * ACCENT_LIGHTEN_AMOUNT);
      } else {
         return color;
      }
   }

   private boolean hitTestButton(double mouseX, double mouseY) {
      if (System.currentTimeMillis() - this.openedAtMillis < COUNTDOWN_MILLIS) {
         return false;
      }

      Vector2f mouse = GuiTransform.scaleMouse(mouseX, mouseY);
      return mouse.x >= this.buttonX
         && mouse.x <= this.buttonX + this.buttonWidth
         && mouse.y >= this.buttonY
         && mouse.y <= this.buttonY + this.buttonHeight;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private static float luminance(int color) {
      return (RED_LUMINANCE_WEIGHT * ColorUtils.red(color) + GREEN_LUMINANCE_WEIGHT * ColorUtils.green(color) + BLUE_LUMINANCE_WEIGHT * ColorUtils.blue(color))
         / CHANNEL_NORMALIZER;
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         reportNullParameter(0);
      }

      this.visibilityAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      float alpha = this.visibilityAnimation.getValue();
      if (this.closing && alpha <= CLOSE_ALPHA_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(null);
         }
      } else {
         float countdownProgress = Mth.clamp((float)(System.currentTimeMillis() - this.openedAtMillis) / COUNTDOWN_MILLIS_FLOAT, 0.0F, 1.0F);
         this.buttonEnableAnimation.animateTo(countdownProgress >= 1.0F ? 1.0F : 0.0F);
         float screenWidth = GuiTransform.getScreenWidth();
         float screenHeight = GuiTransform.getScreenHeight();
         Vector2f mouse = GuiTransform.scaleMouse(mouseX, mouseY);
         GuiTransform.pushScale(0.0F, 0.0F, 1.0F);

         try {
            sg.ShaderGuiDrawing.Rounded.draw(
               0.0F, 0.0F, screenWidth, screenHeight, 0.0F, ColorUtils.argb(0, 0, 0, (int)(OVERLAY_ALPHA * alpha))
            );
            this.renderPanel(
               screenWidth,
               screenHeight,
               mouse.x,
               mouse.y,
               alpha,
               countdownProgress
            );
         } finally {
            GuiTransform.pop();
         }
      }
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == 0 && this.buttonPressed) {
         this.buttonPressed = false;
         if (this.hitTestButton(mouseX, mouseY)) {
            this.closing = true;
         }
      }

      return true;
   }

   public static void showIfNeeded() {
      if (!shownOnce && BritvaClient.alphaNoticeEnabled) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null && minecraft.player != null) {
            if (minecraft.screen == null) {
               shownOnce = true;
               minecraft.setScreen(new AlphaNoticeScreen());
            }
         }
      }
   }

   private void renderButton(
      FontRenderer font,
      float x,
      float y,
      float width,
      float height,
      float uiScale,
      float mouseX,
      float mouseY,
      float alpha,
      float countdownProgress
   ) {
      this.buttonX = x;
      this.buttonY = y;
      this.buttonWidth = width;
      this.buttonHeight = height;
      boolean enabled = countdownProgress >= 1.0F;
      boolean hovered = enabled
         && mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + height;
      this.hoverAnimation.animateTo(hovered ? 1.0F : 0.0F);
      this.pressAnimation.animateTo(this.buttonPressed && hovered ? 1.0F : 0.0F);
      float enableProgress = Mth.clamp(this.buttonEnableAnimation.getValue(), 0.0F, MAX_ENABLE_ANIMATION);
      float hoverProgress = this.hoverAnimation.getValue();
      float pressProgress = this.pressAnimation.getValue();
      float bounceScale = 1.0F + ENABLE_BOUNCE_SCALE * Math.max(0.0F, enableProgress - 1.0F) * ENABLE_BOUNCE_MULTIPLIER;
      float buttonScale = bounceScale * (1.0F - PRESS_SCALE * pressProgress);
      float scaledWidth = width * buttonScale;
      float scaledHeight = height * buttonScale;
      float scaledX = x + (width - scaledWidth) / 2.0F;
      float scaledY = y + (height - scaledHeight) / 2.0F;
      float enabledFade = Mth.clamp(enableProgress, 0.0F, 1.0F);
      int disabledFill = ColorUtils.argb(255, 255, 255, (int)(DISABLED_BUTTON_ALPHA * alpha));
      int enabledFill = themeAccent((int)((ENABLED_BUTTON_ALPHA + HOVER_BUTTON_ALPHA * hoverProgress) * alpha));
      int fill = ColorUtils.lerp(disabledFill, enabledFill, enabledFade);
      if (pressProgress > MIN_PRESS_PROGRESS) {
         fill = ColorUtils.lerp(
            fill, ColorUtils.argb(0, 0, 0, (int)(PRESSED_BLACK_ALPHA * alpha)), PRESS_DARKEN_AMOUNT * pressProgress
         );
      }

      sg.ShaderGuiDrawing.Rounded.draw(
         scaledX,
         scaledY,
         scaledWidth,
         scaledHeight,
         BUTTON_FILL_RADIUS * uiScale,
         darkenBrightFill(fill)
      );
      if (!enabled) {
         sg.ShaderGuiDrawing.Rounded.draw(
            scaledX,
            scaledY,
            scaledWidth * countdownProgress,
            scaledHeight,
            COUNTDOWN_FILL_RADIUS * uiScale,
            ColorUtils.argb(255, 255, 255, (int)(COUNTDOWN_FILL_ALPHA * alpha))
         );
      } else {
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            scaledX,
            scaledY,
            scaledWidth,
            scaledHeight,
            BUTTON_OUTLINE_RADIUS * uiScale,
            themeAccent((int)(BUTTON_OUTLINE_ALPHA * enabledFade * alpha)),
            1.0F
         );
      }

      int labelColor = ColorUtils.lerp(
         ColorUtils.argb(255, 255, 255, (int)(DISABLED_LABEL_ALPHA * alpha)),
         ColorUtils.argb(255, 255, 255, (int)(ENABLED_LABEL_ALPHA * alpha)),
         enabledFade
      );
      font.drawStringCenteredBoth(
         BUTTON_TEXT,
         scaledX + scaledWidth / 2.0F,
         scaledY + scaledHeight / 2.0F,
         labelColor
      );
   }

   private static int darkenBrightFill(int color) {
      float brightness = luminance(color);
      if (brightness <= FILL_LUMINANCE_THRESHOLD) {
         return color;
      }

      float alphaProgress = Math.min(1.0F, ColorUtils.alpha(color) / FILL_ALPHA_NORMALIZER);
      float darkenProgress = Math.min(1.0F, (brightness - FILL_LUMINANCE_BASE) / FILL_LUMINANCE_NORMALIZER) * FILL_DARKEN_AMOUNT * alphaProgress;
      return darkenProgress <= MIN_FILL_DARKEN_PROGRESS
         ? color
         : ColorUtils.lerp(color, ColorUtils.argb(0, 0, 0, ColorUtils.alpha(color)), darkenProgress);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   private static void reportNullParameter(int parameterIndex) {
      String messageFormat = NULL_PARAMETER_MESSAGE;
      Object[] arguments = new Object[]{GUI_GRAPHICS_PARAMETER_NAME, NULL_PARAMETER_CLASS_NAME, null};
      switch (parameterIndex) {
         case 0:
         default:
            arguments[2] = RENDER_METHOD_NAME;
            break;
         case 1:
            arguments[2] = BACKGROUND_METHOD_NAME;
      }

      throw new IllegalArgumentException(String.format(messageFormat, arguments));
   }
}
