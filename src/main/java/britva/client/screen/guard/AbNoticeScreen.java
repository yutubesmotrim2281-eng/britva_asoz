package britva.client.screen.guard;

import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;
import sg.ShaderGuiDrawing;

public final class AbNoticeScreen extends Screen {
   private static final String Йх = "ВАЖНО";
   private static final String ЙЫ = "Прочитай, прежде чем включать";
   private static final String[] RULE_LINES = new String[]{
      AbNoticeScreen.SINGLE_ACCOUNT_RULE, AbNoticeScreen.ALT_LOGIN_RULE, AbNoticeScreen.ALT_PROXY_RULE, AbNoticeScreen.BAN_TIMING_RULE, AbNoticeScreen.BAN_ADDRESS_RULE, AbNoticeScreen.BAN_DELAY_RULE
   };
   private static final String[] TRANSFER_LINES = new String[]{AbNoticeScreen.TRANSFER_RULE, AbNoticeScreen.CHANGE_ADDRESS_RULE, AbNoticeScreen.RETIRED_ALT_RULE};
   private static final String ЙУ = "Понял";
   private static final long рМ = 10000L;
   private final Animation visibilityAnimation;
   private final Animation unlockAnimation;
   private final Animation hoverAnimation;
   private final Animation pressAnimation;
   private final long openedAt;
   private boolean closing;
   private boolean buttonPressed;
   private float buttonX;
   private float buttonY;
   private float buttonWidth;
   private float buttonHeight;
   private static final String SCREEN_TITLE = "AutoBuy";
   private static final long VISIBILITY_DURATION_MILLIS = 300L;
   private static final long UNLOCK_DURATION_MILLIS = 420L;
   private static final long HOVER_DURATION_MILLIS = 140L;
   private static final long PRESS_DURATION_MILLIS = 110L;
   private static final float CLOSED_ALPHA_THRESHOLD = 0.01F;
   private static final float UNLOCK_PROGRESS_MILLIS = 10000.0F;
   private static final float BACKDROP_ALPHA = 185.0F;
   private static final float REFERENCE_HEIGHT = 540.0F;
   private static final float MIN_UI_SCALE = 0.85F;
   private static final float MAX_UI_SCALE = 1.7F;
   private static final float BADGE_FONT_SIZE = 5.0F;
   private static final float TITLE_FONT_SIZE = 9.5F;
   private static final float BODY_FONT_SIZE = 6.0F;
   private static final float BUTTON_FONT_SIZE = 6.5F;
   private static final float PANEL_PADDING = 15.0F;
   private static final float BADGE_HEIGHT = 11.0F;
   private static final float BODY_LINE_EXTRA_HEIGHT = 4.0F;
   private static final float BUTTON_HEIGHT = 21.0F;
   private static final String MEASURED_TITLE_TEXT = "Прочитай, прежде чем включать";
   private static final float MIN_PANEL_WIDTH = 240.0F;
   private static final float TITLE_GAP = 10.0F;
   private static final float MAIN_RULES_GAP = 9.0F;
   private static final float TRANSFER_RULES_GAP = 9.0F;
   private static final float BUTTON_GAP = 13.0F;
   private static final float ENTER_OFFSET_Y = 14.0F;
   private static final float CONTENT_ALPHA = 255.0F;
   private static final float PANEL_BASE_SCALE = 0.93F;
   private static final float PANEL_VISIBILITY_SCALE = 0.07F;
   private static final float PANEL_RADIUS = 9.0F;
   private static final float PANEL_ALPHA = 250.0F;
   private static final float PANEL_OUTLINE_RADIUS = 9.0F;
   private static final float PANEL_OUTLINE_ALPHA = 85.0F;
   private static final String MEASURED_BADGE_TEXT = "ВАЖНО";
   private static final float BADGE_WIDTH_PADDING = 12.0F;
   private static final float BADGE_RADIUS = 3.5F;
   private static final float BADGE_BACKGROUND_ALPHA = 48.0F;
   private static final String RENDERED_BADGE_TEXT = "ВАЖНО";
   private static final float BADGE_TEXT_ALPHA = 235.0F;
   private static final float RENDERED_TITLE_GAP = 10.0F;
   private static final String RENDERED_TITLE_TEXT = "Прочитай, прежде чем включать";
   private static final float RENDERED_RULES_GAP = 9.0F;
   private static final float RULE_TEXT_ALPHA = 232.0F;
   private static final float RENDERED_TRANSFER_GAP = 9.0F;
   private static final float TRANSFER_TEXT_ALPHA = 240.0F;
   private static final float RENDERED_BUTTON_GAP = 13.0F;
   private static final float MAX_UNLOCK_PROGRESS = 1.2F;
   private static final float UNLOCK_OVERSHOOT_SCALE = 0.05F;
   private static final float UNLOCK_OVERSHOOT_MULTIPLIER = 5.0F;
   private static final float PRESS_SCALE_REDUCTION = 0.03F;
   private static final float LOCKED_BUTTON_ALPHA = 14.0F;
   private static final float UNLOCKED_BUTTON_BASE_ALPHA = 200.0F;
   private static final float HOVER_BUTTON_ALPHA_INCREMENT = 55.0F;
   private static final float MIN_PRESS_TINT_PROGRESS = 0.001F;
   private static final float PRESS_TINT_ALPHA = 255.0F;
   private static final float PRESS_TINT_WEIGHT = 0.18F;
   private static final float BUTTON_RADIUS = 4.0F;
   private static final float PROGRESS_FILL_RADIUS = 4.0F;
   private static final float PROGRESS_FILL_ALPHA = 16.0F;
   private static final float BUTTON_OUTLINE_RADIUS = 4.0F;
   private static final float BUTTON_OUTLINE_ALPHA = 110.0F;
   private static final float LOCKED_TEXT_ALPHA = 105.0F;
   private static final float UNLOCKED_TEXT_ALPHA = 255.0F;
   private static final String BUTTON_TEXT = "Понял";
   private static final long MIN_READ_DURATION_MILLIS = 10000L;
   private static final String SINGLE_ACCOUNT_RULE = "1. AutoBuy, AutoSetup и AutoSell работают только на 1 аккаунте.";
   private static final String ALT_LOGIN_RULE = "    Заходить на сервер с твинков нельзя.";
   private static final String ALT_PROXY_RULE = "2. Нужен твинк - у него должен быть другой айпи, ставь прокси.";
   private static final String BAN_TIMING_RULE = "3. Бан прилетит и с выключенным AutoBuy. Хватит того, что два";
   private static final String BAN_ADDRESS_RULE = "    твоих аккаунта побывали в сети с одного айпи - неважно,";
   private static final String BAN_DELAY_RULE = "    сколько времени прошло. Хоть 10 часов спустя.";
   private static final String TRANSFER_RULE = "Ресурсы передавай через клан или через бочки на спавне.";
   private static final String CHANGE_ADDRESS_RULE = "Потом перезагрузи роутер, чтобы сменить айпи, и заходи с основы.";
   private static final String RETIRED_ALT_RULE = "На твинк, с которого автобаил, больше не заходи вообще.";
   private static final String NOT_NULL_MESSAGE_FORMAT = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String NOT_NULL_PARAMETER_LABEL = "g";
   private static final String NOT_NULL_OWNER = "britva/client/screen/guard/AbNoticeScreen";
   private static final String NOT_NULL_RENDER_METHOD = "render";
   private static final String NOT_NULL_BACKGROUND_METHOD = "renderBackground";

   private boolean isButtonHit(double mouseX, double mouseY) {
      if (System.currentTimeMillis() - this.openedAt < MIN_READ_DURATION_MILLIS) {
         return false;
      }

      Vector2f scaledMouse = GuiTransform.scaleMouse(mouseX, mouseY);
      return scaledMouse.x >= this.buttonX
         && scaledMouse.x <= this.buttonX + this.buttonWidth
         && scaledMouse.y >= this.buttonY
         && scaledMouse.y <= this.buttonY + this.buttonHeight;
   }

   private void renderConfirmButton(
      FontRenderer font,
      float x,
      float y,
      float width,
      float height,
      float uiScale,
      float mouseX,
      float mouseY,
      float alpha,
      float readProgress
   ) {
      this.buttonX = x;
      this.buttonY = y;
      this.buttonWidth = width;
      this.buttonHeight = height;
      boolean unlocked = readProgress >= 1.0F;
      boolean hovered = unlocked
         && mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + height;
      this.hoverAnimation.animateTo(hovered ? 1.0F : 0.0F);
      this.pressAnimation.animateTo(this.buttonPressed && hovered ? 1.0F : 0.0F);
      float unlockProgress = Mth.clamp(this.unlockAnimation.getValue(), 0.0F, MAX_UNLOCK_PROGRESS);
      float hoverProgress = this.hoverAnimation.getValue();
      float pressProgress = this.pressAnimation.getValue();
      float unlockScale = 1.0F + UNLOCK_OVERSHOOT_SCALE * Math.max(0.0F, unlockProgress - 1.0F) * UNLOCK_OVERSHOOT_MULTIPLIER;
      float buttonScale = unlockScale * (1.0F - PRESS_SCALE_REDUCTION * pressProgress);
      float scaledWidth = width * buttonScale;
      float scaledHeight = height * buttonScale;
      float scaledX = x + (width - scaledWidth) / 2.0F;
      float scaledY = y + (height - scaledHeight) / 2.0F;
      float colorProgress = Mth.clamp(unlockProgress, 0.0F, 1.0F);
      int lockedColor = ColorUtils.argb(255, 255, 255, (int)(LOCKED_BUTTON_ALPHA * alpha));
      int unlockedColor = GuardGuiColors.themeAccent((int)((UNLOCKED_BUTTON_BASE_ALPHA + HOVER_BUTTON_ALPHA_INCREMENT * hoverProgress) * alpha));
      int fillColor = ColorUtils.lerp(lockedColor, unlockedColor, colorProgress);
      if (pressProgress > MIN_PRESS_TINT_PROGRESS) {
         fillColor = ColorUtils.lerp(
            fillColor, ColorUtils.argb(0, 0, 0, (int)(PRESS_TINT_ALPHA * alpha)), PRESS_TINT_WEIGHT * pressProgress
         );
      }

      sg.ShaderGuiDrawing.Rounded.draw(
         scaledX,
         scaledY,
         scaledWidth,
         scaledHeight,
         BUTTON_RADIUS * uiScale,
         GuardGuiColors.darkenBrightText(fillColor)
      );
      if (!unlocked) {
         sg.ShaderGuiDrawing.Rounded.draw(
            scaledX,
            scaledY,
            scaledWidth * readProgress,
            scaledHeight,
            PROGRESS_FILL_RADIUS * uiScale,
            ColorUtils.argb(255, 255, 255, (int)(PROGRESS_FILL_ALPHA * alpha))
         );
      } else {
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            scaledX,
            scaledY,
            scaledWidth,
            scaledHeight,
            BUTTON_OUTLINE_RADIUS * uiScale,
            GuardGuiColors.themeAccent((int)(BUTTON_OUTLINE_ALPHA * colorProgress * alpha)),
            1.0F
         );
      }

      int textColor = ColorUtils.lerp(
         ColorUtils.argb(255, 255, 255, (int)(LOCKED_TEXT_ALPHA * alpha)),
         ColorUtils.argb(255, 255, 255, (int)(UNLOCKED_TEXT_ALPHA * alpha)),
         colorProgress
      );
      font.drawStringCenteredBoth(
         BUTTON_TEXT,
         scaledX + scaledWidth / 2.0F,
         scaledY + scaledHeight / 2.0F,
         textColor
      );
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0 && this.isButtonHit(mouseX, mouseY)) {
         this.buttonPressed = true;
      }

      return true;
   }

   private void renderNoticePanel(
      float screenWidth,
      float screenHeight,
      float mouseX,
      float mouseY,
      float alpha,
      float readProgress
   ) {
      float uiScale = Mth.clamp(screenHeight / REFERENCE_HEIGHT, MIN_UI_SCALE, MAX_UI_SCALE);
      FontRenderer badgeFont = Fonts.SUS_MEDIUM.get(BADGE_FONT_SIZE * uiScale);
      FontRenderer titleFont = Fonts.SUS_MEDIUM.get(TITLE_FONT_SIZE * uiScale);
      FontRenderer bodyFont = Fonts.SUS_MEDIUM.get(BODY_FONT_SIZE * uiScale);
      FontRenderer buttonFont = Fonts.SUS_MEDIUM.get(BUTTON_FONT_SIZE * uiScale);
      float padding = PANEL_PADDING * uiScale;
      float badgeHeight = BADGE_HEIGHT * uiScale;
      float lineHeight = bodyFont.fontHeight() + BODY_LINE_EXTRA_HEIGHT * uiScale;
      float buttonHeight = BUTTON_HEIGHT * uiScale;
      float panelWidth = titleFont.stringWidth(MEASURED_TITLE_TEXT);

      for (String ruleLine : RULE_LINES) {
         panelWidth = Math.max(panelWidth, bodyFont.stringWidth(ruleLine));
      }

      for (String transferLine : TRANSFER_LINES) {
         panelWidth = Math.max(panelWidth, bodyFont.stringWidth(transferLine));
      }

      panelWidth = Math.max(panelWidth + padding * 2.0F, MIN_PANEL_WIDTH * uiScale);
      float panelHeight = padding
         + badgeHeight
         + TITLE_GAP * uiScale
         + titleFont.fontHeight()
         + MAIN_RULES_GAP * uiScale
         + RULE_LINES.length * lineHeight
         + TRANSFER_RULES_GAP * uiScale
         + TRANSFER_LINES.length * lineHeight
         + BUTTON_GAP * uiScale
         + buttonHeight
         + padding;
      float panelX = screenWidth / 2.0F - panelWidth / 2.0F;
      float panelY = screenHeight / 2.0F
         - panelHeight / 2.0F
         + (1.0F - alpha) * ENTER_OFFSET_Y * uiScale;
      int alphaByte = (int)(CONTENT_ALPHA * alpha);
      GuiTransform.pushScale(
         panelX + panelWidth / 2.0F,
         panelY + panelHeight / 2.0F,
         PANEL_BASE_SCALE + PANEL_VISIBILITY_SCALE * alpha
      );

      try {
         sg.ShaderGuiDrawing.Rounded.draw(
            panelX,
            panelY,
            panelWidth,
            panelHeight,
            PANEL_RADIUS * uiScale,
            ColorUtils.argb(18, 18, 20, (int)(PANEL_ALPHA * alpha))
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            panelX,
            panelY,
            panelWidth,
            panelHeight,
            PANEL_OUTLINE_RADIUS * uiScale,
            GuardGuiColors.themeAccent((int)(PANEL_OUTLINE_ALPHA * alpha)),
            1.0F
         );
         float contentY = panelY + padding;
         float badgeWidth = badgeFont.stringWidth(MEASURED_BADGE_TEXT) + BADGE_WIDTH_PADDING * uiScale;
         sg.ShaderGuiDrawing.Rounded.draw(
            panelX + padding,
            contentY,
            badgeWidth,
            badgeHeight,
            BADGE_RADIUS * uiScale,
            GuardGuiColors.darkenBrightText(GuardGuiColors.themeAccent((int)(BADGE_BACKGROUND_ALPHA * alpha)))
         );
         badgeFont.drawStringCenteredBoth(
            RENDERED_BADGE_TEXT,
            panelX + padding + badgeWidth / 2.0F,
            contentY + badgeHeight / 2.0F,
            ColorUtils.argb(255, 255, 255, (int)(BADGE_TEXT_ALPHA * alpha))
         );
         contentY += badgeHeight + RENDERED_TITLE_GAP * uiScale;
         titleFont.drawString(
            RENDERED_TITLE_TEXT,
            panelX + padding,
            contentY,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
         contentY += titleFont.fontHeight() + RENDERED_RULES_GAP * uiScale;

         for (String ruleLine : RULE_LINES) {
            bodyFont.drawString(
               ruleLine,
               panelX + padding,
               contentY,
               ColorUtils.argb(178, 178, 186, (int)(RULE_TEXT_ALPHA * alpha))
            );
            contentY += lineHeight;
         }

         contentY += RENDERED_TRANSFER_GAP * uiScale;

         for (String transferLine : TRANSFER_LINES) {
            bodyFont.drawString(
               transferLine,
               panelX + padding,
               contentY,
               ColorUtils.argb(226, 226, 232, (int)(TRANSFER_TEXT_ALPHA * alpha))
            );
            contentY += lineHeight;
         }

         contentY += RENDERED_BUTTON_GAP * uiScale;
         this.renderConfirmButton(
            buttonFont,
            panelX + padding,
            contentY,
            panelWidth - padding * 2.0F,
            buttonHeight,
            uiScale,
            mouseX,
            mouseY,
            alpha,
            readProgress
         );
      } finally {
         GuiTransform.pop();
      }
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == 0 && this.buttonPressed) {
         this.buttonPressed = false;
         if (this.isButtonHit(mouseX, mouseY)) {
            this.closing = true;
         }
      }

      return true;
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         failNotNullParameter(0);
      }

      this.visibilityAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      float alpha = this.visibilityAnimation.getValue();
      if (this.closing && alpha <= CLOSED_ALPHA_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(new AbQuizScreen());
         }
      } else {
         float readProgress = Mth.clamp((float)(System.currentTimeMillis() - this.openedAt) / UNLOCK_PROGRESS_MILLIS, 0.0F, 1.0F);
         this.unlockAnimation.animateTo(readProgress >= 1.0F ? 1.0F : 0.0F);
         float screenWidth = GuiTransform.getScreenWidth();
         float screenHeight = GuiTransform.getScreenHeight();
         Vector2f scaledMouse = GuiTransform.scaleMouse(mouseX, mouseY);
         GuiTransform.pushScale(0.0F, 0.0F, 1.0F);

         try {
            sg.ShaderGuiDrawing.Rounded.draw(
               0.0F,
               0.0F,
               screenWidth,
               screenHeight,
               0.0F,
               ColorUtils.argb(0, 0, 0, (int)(BACKDROP_ALPHA * alpha))
            );
            this.renderNoticePanel(
               screenWidth,
               screenHeight,
               scaledMouse.x,
               scaledMouse.y,
               alpha,
               readProgress
            );
         } finally {
            GuiTransform.pop();
         }
      }
   }

   @Override
   public void renderBackground(
      @NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick
   ) {
      if (graphics == null) {
         failNotNullParameter(1);
      }
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   public AbNoticeScreen() {
      super(Component.literal(SCREEN_TITLE));
      this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, VISIBILITY_DURATION_MILLIS);
      this.unlockAnimation = new Animation(Easing.BACK_OUT, UNLOCK_DURATION_MILLIS);
      this.hoverAnimation = new Animation(Easing.CUBIC_OUT, HOVER_DURATION_MILLIS);
      this.pressAnimation = new Animation(Easing.CUBIC_OUT, PRESS_DURATION_MILLIS);
      this.openedAt = System.currentTimeMillis();
      this.visibilityAnimation.snapTo(0.0F);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private static void failNotNullParameter(int parameterIndex) {
      String messageFormat = NOT_NULL_MESSAGE_FORMAT;
      Object[] arguments = new Object[]{NOT_NULL_PARAMETER_LABEL, NOT_NULL_OWNER, null};
      switch (parameterIndex) {
         case 0:
         default:
            arguments[2] = NOT_NULL_RENDER_METHOD;
            break;
         case 1:
            arguments[2] = NOT_NULL_BACKGROUND_METHOD;
      }

      throw new IllegalArgumentException(String.format(messageFormat, arguments));
   }
}
