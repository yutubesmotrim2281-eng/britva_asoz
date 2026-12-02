package sg;

import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.network.chat.Component;

public final class TitleMenuLayout {
   public static final String CLIENT_NAME = "Britva";
   public static final String CLIENT_VERSION = "2.1";
   private static final long Ь7 = 560L;
   private static final long Ьщ = 760L;
   private static final long ЬЖ = 1100L;
   private static final float Ьд = 58.0F;
   private static final float Бч = 304.0F;
   private static final float БЬ = 38.0F;
   private static final float ББ = 42.0F;
   private static final float Б2 = 9.0F;
   private static final float Б西 = 10.0F;
   private static final float БЙ = 26.0F;
   private static final float Бн = 33.0F;
   private static final float Бк = 34.0F;
   private static long contentStartMillis;
   private static long panelStartMillis;
   private static final sg.TextWipeTransition accountNameTransition = new sg.TextWipeTransition();
   private static final sg.TextWipeTransition avatarNameTransition = new sg.TextWipeTransition();
   private static final sg.TextWipeTransition greetingTransition = new sg.TextWipeTransition();
   private static final sg.TextWipeTransition firstHeadlineTransition = new sg.TextWipeTransition();
   private static final sg.TextWipeTransition secondHeadlineTransition = new sg.TextWipeTransition();
   private static final sg.TextWipeTransition promptTransition = new sg.TextWipeTransition();
   private static final long CONTENT_FADE_DURATION_MILLIS = 560L;
   private static final float CONTENT_FADE_DURATION_FLOAT = 560.0F;
   private static final String FALLBACK_USERNAME = "Player";
   private static final float BUTTON_STACK_HEIGHT = 183.0F;
   private static final float BUTTON_STACK_TOP_OFFSET = 66.0F;
   private static final float BUTTON_LEFT = 58.0F;
   private static final float MAIN_BUTTON_WIDTH = 304.0F;
   private static final float MAIN_BUTTON_HEIGHT = 42.0F;
   private static final float SMALL_BUTTON_HEIGHT = 38.0F;
   private static final float BUTTON_GAP = 9.0F;
   private static final float HALF_BUTTON_WIDTH = 147.0F;
   private static final float BUTTON_FONT_SIZE = 12.5F;
   private static final String MULTIPLAYER_LABEL_KEY = "menu.multiplayer";
   private static final String SINGLEPLAYER_LABEL_KEY = "menu.singleplayer";
   private static final String CHANGE_ACCOUNT_LABEL = "Сменить аккаунт";
   private static final String OPTIONS_LABEL_KEY = "menu.options";
   private static final String QUIT_LABEL_KEY = "menu.quit";
   private static final int QUIT_HOVER_COLOR = -1673105;
   private static final float TOP_WIDGET_WIDTH = 264.0F;
   private static final float TOP_WIDGET_RIGHT_MARGIN = 42.0F;
   private static final float TOP_WIDGET_TOP = 46.0F;
   private static final float TOP_WIDGET_HEIGHT = 132.0F;
   private static final long PANEL_FADE_DURATION_MILLIS = 560L;
   private static final float PANEL_FADE_DURATION_FLOAT = 560.0F;
   private static final long PANEL_EXPAND_DURATION_MILLIS = 760L;
   private static final float PANEL_EXPAND_DURATION_FLOAT = 760.0F;
   private static final long PANEL_EFFECT_DURATION_MILLIS = 1100L;
   private static final float PANEL_EFFECT_DURATION_FLOAT = 1100.0F;
   private static final float PANEL_WIDTH_FRACTION = 0.52F;
   private static final float MAX_PANEL_WIDTH = 760.0F;
   private static final int PANEL_TINT = -1945498350;
   private static final float PANEL_BLUR_GAIN = 2.8F;
   private static final float PANEL_SCENE_SCALE = 2.2F;
   private static final float PANEL_SCENE_CENTER_FRACTION = 0.62F;
   private static final float PANEL_GRADIENT_WIDTH_FRACTION = 0.6F;
   private static final float PANEL_GRADIENT_TOP_ALPHA = 0.3F;
   private static final float PANEL_GRADIENT_BOTTOM_ALPHA = 0.3F;
   private static final float PANEL_SHADE = 0.92F;
   private static final float MAX_ALPHA = 255.0F;
   private static final int PANEL_GRADIENT_RGB = 329483;
   private static final float ACCOUNT_LEFT = 58.0F;
   private static final float ACCOUNT_TOP = 56.0F;
   private static final float AVATAR_SIZE = 34.0F;
   private static final float OLD_AVATAR_SHRINK_GAIN = 0.25F;
   private static final float OLD_AVATAR_CORNER_RADIUS = 10.0F;
   private static final float NEW_AVATAR_INITIAL_SCALE = 0.75F;
   private static final float NEW_AVATAR_EXPAND_GAIN = 0.25F;
   private static final float NEW_AVATAR_CORNER_RADIUS = 10.0F;
   private static final String ACCOUNT_LABEL = "Текущий аккаунт";
   private static final float ACCOUNT_LABEL_GAP = 12.0F;
   private static final float ACCOUNT_LABEL_TOP_OFFSET = 5.0F;
   private static final float ACCOUNT_LABEL_FONT_SIZE = 9.5F;
   private static final int ACCOUNT_LABEL_COLOR = -6116424;
   private static final float ACCOUNT_NAME_GAP = 12.0F;
   private static final float ACCOUNT_NAME_TOP_OFFSET = 18.0F;
   private static final float ACCOUNT_NAME_FONT_SIZE = 13.0F;
   private static final int ACCOUNT_NAME_COLOR = -788742;
   private static final float HEADLINE_LEFT = 58.0F;
   private static final float GREETING_TOP_OFFSET = 140.0F;
   private static final float GREETING_FONT_SIZE = 9.5F;
   private static final int GREETING_COLOR = -8210689;
   private static final String FIRST_HEADLINE_TEXT = "Сборка собрана и прогрета —";
   private static final float FIRST_HEADLINE_TOP_OFFSET = 118.0F;
   private static final float FIRST_HEADLINE_FONT_SIZE = 26.0F;
   private static final int FIRST_HEADLINE_COLOR = -788742;
   private static final String SECOND_HEADLINE_TEXT = "это Britva Client.";
   private static final float SECOND_HEADLINE_BASE_TOP_OFFSET = 118.0F;
   private static final float SECOND_HEADLINE_LINE_GAP = 33.0F;
   private static final float SECOND_HEADLINE_FONT_SIZE = 26.0F;
   private static final int SECOND_HEADLINE_COLOR = -788742;
   private static final String PROMPT_TEXT = "Куда сегодня — на сервер или в свой мир?";
   private static final float PROMPT_TOP_OFFSET = 36.0F;
   private static final float PROMPT_FONT_SIZE = 11.0F;
   private static final int PROMPT_COLOR = -3551014;
   private static final float FOOTER_LEFT = 58.0F;
   private static final float FOOTER_BOTTOM_MARGIN = 46.0F;
   private static final int DISCLAIMER_COLOR = -6116424;
   private static final float DISCLAIMER_ALPHA_GAIN = 0.8F;
   private static final String MOJANG_DISCLAIMER_TEXT = "Britva не связан с Mojang.";
   private static final float MOJANG_DISCLAIMER_TOP_OFFSET = 30.0F;
   private static final float MOJANG_DISCLAIMER_FONT_SIZE = 9.5F;
   private static final String MINECRAFT_DISCLAIMER_TEXT = "Не является официальным продуктом Minecraft.";
   private static final float MINECRAFT_DISCLAIMER_TOP_OFFSET = 17.0F;
   private static final float MINECRAFT_DISCLAIMER_FONT_SIZE = 9.5F;
   private static final float VERSION_TOP_OFFSET = 4.0F;
   private static final float VERSION_FONT_SIZE = 10.0F;
   private static final int VERSION_COLOR = -3551014;

   private static float entranceFraction(int index) {
      if (contentStartMillis == 0L) {
         contentStartMillis = Util.getMillis();
      }

      return sg.UiStyleMath.staggeredProgress(Util.getMillis() - contentStartMillis, index);
   }

   private static float buttonStackTop(int height) {
      float scale = sg.UiRenderer.resolutionScale();
      float stackHeight = BUTTON_STACK_HEIGHT;
      return height / 2.0F - stackHeight * scale / 2.0F + BUTTON_STACK_TOP_OFFSET * scale;
   }

   private static String username() {
      String name = Minecraft.getInstance().getUser().getName();
      return name != null && !name.isEmpty() ? name : FALLBACK_USERNAME;
   }

   private TitleMenuLayout() {
   }

   public static void renderContent(
      GuiGraphics graphics, int width, int height, int mouseX, int mouseY
   ) {
      float scale = sg.UiRenderer.resolutionScale();
      renderAccount(scale, entranceFraction(0), scale);
      renderHeadlines(height, scale);
      renderFooter(height, scale, entranceFraction(6), scale);
      sg.SeasonTransitionOverlay.render(width, height);
   }

   private static void renderHeadlines(int height, float scale) {
      float buttonTop = buttonStackTop(height);
      float greetingAlpha = entranceFraction(1);
      float firstHeadlineAlpha = entranceFraction(2);
      float secondHeadlineAlpha = entranceFraction(3);
      float promptAlpha = entranceFraction(4);
      float left = HEADLINE_LEFT * scale;
      greetingTransition.render(
         ("Рад видеть, " + username()).toUpperCase(Locale.ROOT),
         left,
         buttonTop - GREETING_TOP_OFFSET * scale,
         GREETING_FONT_SIZE * scale,
         GREETING_COLOR,
         0,
         greetingAlpha
      );
      firstHeadlineTransition.render(
         FIRST_HEADLINE_TEXT,
         left,
         buttonTop - FIRST_HEADLINE_TOP_OFFSET * scale,
         FIRST_HEADLINE_FONT_SIZE * scale,
         FIRST_HEADLINE_COLOR,
         0,
         firstHeadlineAlpha
      );
      secondHeadlineTransition.render(
         SECOND_HEADLINE_TEXT,
         left,
         buttonTop - SECOND_HEADLINE_BASE_TOP_OFFSET * scale + SECOND_HEADLINE_LINE_GAP * scale,
         SECOND_HEADLINE_FONT_SIZE * scale,
         SECOND_HEADLINE_COLOR,
         0,
         secondHeadlineAlpha
      );
      promptTransition.render(
         PROMPT_TEXT,
         left,
         buttonTop - PROMPT_TOP_OFFSET * scale,
         PROMPT_FONT_SIZE * scale,
         PROMPT_COLOR,
         0,
         promptAlpha
      );
      sg.UiRenderer.setImageBlur(0.0F);
   }

   public static void addButtons(Screen screen, int width, int height, Consumer<AbstractWidget> addWidget) {
      Minecraft minecraft = Minecraft.getInstance();
      float scale = sg.UiRenderer.resolutionScale();
      int left = Math.round(BUTTON_LEFT * scale);
      int mainWidth = Math.round(MAIN_BUTTON_WIDTH * scale);
      int mainHeight = Math.round(MAIN_BUTTON_HEIGHT * scale);
      int smallHeight = Math.round(SMALL_BUTTON_HEIGHT * scale);
      int gap = Math.round(BUTTON_GAP * scale);
      int top = Math.round(buttonStackTop(height));
      int halfWidth = Math.round(HALF_BUTTON_WIDTH * scale);
      float fontSize = BUTTON_FONT_SIZE * scale;
      addWidget.accept(
         new sg.AnimatedIconButton(
               left,
               top,
               mainWidth,
               mainHeight,
               Component.translatable(MULTIPLAYER_LABEL_KEY),
               sg.UiIcon.GLOBE,
               4,
               () -> minecraft.setScreen(
                  minecraft.options.skipMultiplayerWarning
                     ? new sg.ServerBrowserScreen(screen)
                     : new SafetyScreen(screen)
               )
            )
            .fontSize(fontSize)
            .entranceIndex(0)
      );
      int nextY = top + mainHeight + gap;
      addWidget.accept(
         new sg.AnimatedIconButton(
               left,
               nextY,
               mainWidth,
               smallHeight,
               Component.translatable(SINGLEPLAYER_LABEL_KEY),
               sg.UiIcon.GAMEPAD,
               0,
               () -> minecraft.setScreen(new sg.WorldCarouselScreen(screen))
            )
            .fontSize(fontSize)
            .entranceIndex(1)
      );
      nextY += smallHeight + gap;
      addWidget.accept(
         new sg.AnimatedIconButton(
               left,
               nextY,
               mainWidth,
               smallHeight,
               Component.literal(CHANGE_ACCOUNT_LABEL),
               sg.UiIcon.ACCOUNT,
               0,
               () -> minecraft.setScreen(new sg.OfflineAccountScreen(screen))
            )
            .fontSize(fontSize)
            .entranceIndex(2)
      );
      nextY += smallHeight + gap;
      addWidget.accept(
         new sg.AnimatedIconButton(
               left,
               nextY,
               halfWidth,
               smallHeight,
               Component.translatable(OPTIONS_LABEL_KEY),
               sg.UiIcon.COMPUTER,
               0,
               () -> minecraft.setScreen(new sg.GameOptionsScreen(screen))
            )
            .fontSize(fontSize)
            .entranceIndex(3)
      );
      addWidget.accept(
         new sg.AnimatedIconButton(
               left + mainWidth - halfWidth,
               nextY,
               halfWidth,
               smallHeight,
               Component.translatable(QUIT_LABEL_KEY),
               sg.UiIcon.CLOSE,
               0,
               minecraft::stop
            )
            .fontSize(fontSize)
            .focusColor(QUIT_HOVER_COLOR)
            .entranceIndex(4)
      );
      int topWidgetWidth = Math.round(TOP_WIDGET_WIDTH * scale);
      addWidget.accept(
         new sg.MenuSceneControlsWidget(
            width - Math.round(TOP_WIDGET_RIGHT_MARGIN * scale) - topWidgetWidth,
            Math.round(TOP_WIDGET_TOP * scale),
            topWidgetWidth,
            Math.round(TOP_WIDGET_HEIGHT * scale),
            1
         )
      );
   }

   public static void restartContentEntrance() {
      contentStartMillis = Util.getMillis();
   }

   public static void renderScenePanel(GuiGraphics graphics, int width, int height) {
      if (panelStartMillis == 0L) {
         panelStartMillis = Util.getMillis();
      }

      long elapsedMillis = Util.getMillis() - panelStartMillis;
      float fadeFraction = elapsedMillis >= PANEL_FADE_DURATION_MILLIS ? 1.0F : sg.UiStyleMath.easeTransition((float)elapsedMillis / PANEL_FADE_DURATION_FLOAT);
      float expansionFraction = elapsedMillis >= PANEL_EXPAND_DURATION_MILLIS ? 1.0F : sg.UiStyleMath.easeProgress((float)elapsedMillis / PANEL_EXPAND_DURATION_FLOAT);
      float effectFraction = elapsedMillis >= PANEL_EFFECT_DURATION_MILLIS ? 0.0F : (float)elapsedMillis / PANEL_EFFECT_DURATION_FLOAT;
      float panelWidth = Math.min(width * PANEL_WIDTH_FRACTION, MAX_PANEL_WIDTH);
      sg.UiRenderer.drawScenePanel(
         0.0F,
         0.0F,
         panelWidth,
         height,
         sg.CornerRadii.zero(),
         sg.UiStyleMath.scaleAlpha(PANEL_TINT, fadeFraction),
         PANEL_BLUR_GAIN * expansionFraction,
         PANEL_SCENE_SCALE,
         panelWidth * PANEL_SCENE_CENTER_FRACTION,
         expansionFraction,
         effectFraction
      );
      sg.UiRenderer.drawRoundedRect(
         0.0F,
         0.0F,
         panelWidth * PANEL_GRADIENT_WIDTH_FRACTION,
         height,
         sg.CornerRadii.zero(),
         panelGradientColor(PANEL_GRADIENT_TOP_ALPHA, fadeFraction),
         panelGradientColor(PANEL_GRADIENT_BOTTOM_ALPHA, fadeFraction),
         panelGradientColor(0.0F, fadeFraction),
         panelGradientColor(0.0F, fadeFraction)
      );
      sg.UiRenderer.flushGui(graphics);
      sg.UiRenderer.setPanelShade(PANEL_SHADE);
   }

   public static int panelGradientColor(float alpha, float strength) {
      int packedAlpha = (int)(MAX_ALPHA * Math.max(0.0F, Math.min(1.0F, alpha)) * strength);
      return packedAlpha << 24 | PANEL_GRADIENT_RGB;
   }

   private static void renderFooter(int height, float scale, float alpha, float unusedScale) {
      float left = FOOTER_LEFT * scale;
      float bottom = height - FOOTER_BOTTOM_MARGIN * scale;
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(alpha));
      int disclaimerColor = sg.UiStyleMath.scaleAlpha(DISCLAIMER_COLOR, alpha * DISCLAIMER_ALPHA_GAIN);
      sg.UiRenderer.drawText(
         MOJANG_DISCLAIMER_TEXT, left, bottom - MOJANG_DISCLAIMER_TOP_OFFSET * scale, MOJANG_DISCLAIMER_FONT_SIZE * scale, disclaimerColor
      );
      sg.UiRenderer.drawText(
         MINECRAFT_DISCLAIMER_TEXT, left, bottom - MINECRAFT_DISCLAIMER_TOP_OFFSET * scale, MINECRAFT_DISCLAIMER_FONT_SIZE * scale, disclaimerColor
      );
      sg.UiRenderer.drawText(
         "Britva 2.1   ·   Minecraft " + SharedConstants.getCurrentVersion().getName(),
         left,
         bottom + VERSION_TOP_OFFSET * scale,
         VERSION_FONT_SIZE * scale,
         sg.UiStyleMath.scaleAlpha(VERSION_COLOR, alpha)
      );
      sg.UiRenderer.setImageBlur(0.0F);
   }

   private static float contentAlpha() {
      if (contentStartMillis == 0L) {
         contentStartMillis = Util.getMillis();
      }

      long elapsedMillis = Util.getMillis() - contentStartMillis;
      return elapsedMillis >= CONTENT_FADE_DURATION_MILLIS ? 1.0F : sg.UiStyleMath.easeTransition((float)elapsedMillis / CONTENT_FADE_DURATION_FLOAT);
   }

   private static void renderAccount(float scale, float alpha, float unusedScale) {
      float left = ACCOUNT_LEFT * scale;
      float top = ACCOUNT_TOP * scale;
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(alpha));
      float avatarSize = AVATAR_SIZE * scale;
      float transitionFraction = avatarNameTransition.updateText(username());
      if (avatarNameTransition.isTransitioning()) {
         float oldAvatarSize = avatarSize * (1.0F - OLD_AVATAR_SHRINK_GAIN * transitionFraction);
         sg.OfflinePlayerHeadRenderer.draw(
            avatarNameTransition.getPreviousText(),
            left + (avatarSize - oldAvatarSize) / 2.0F,
            top + (avatarSize - oldAvatarSize) / 2.0F,
            oldAvatarSize,
            OLD_AVATAR_CORNER_RADIUS * scale * oldAvatarSize / avatarSize,
            alpha * (1.0F - transitionFraction)
         );
      }

      float newAvatarSize = avatarSize * (NEW_AVATAR_INITIAL_SCALE + NEW_AVATAR_EXPAND_GAIN * transitionFraction);
      sg.OfflinePlayerHeadRenderer.draw(
         username(),
         left + (avatarSize - newAvatarSize) / 2.0F,
         top + (avatarSize - newAvatarSize) / 2.0F,
         newAvatarSize,
         NEW_AVATAR_CORNER_RADIUS * scale * newAvatarSize / avatarSize,
         alpha * transitionFraction
      );
      sg.UiRenderer.drawText(
         ACCOUNT_LABEL,
         left + avatarSize + ACCOUNT_LABEL_GAP * scale,
         top + ACCOUNT_LABEL_TOP_OFFSET * scale,
         ACCOUNT_LABEL_FONT_SIZE * scale,
         sg.UiStyleMath.scaleAlpha(ACCOUNT_LABEL_COLOR, alpha)
      );
      accountNameTransition.render(
         username(),
         left + avatarSize + ACCOUNT_NAME_GAP * scale,
         top + ACCOUNT_NAME_TOP_OFFSET * scale,
         ACCOUNT_NAME_FONT_SIZE * scale,
         sg.UiStyleMath.scaleAlpha(ACCOUNT_NAME_COLOR, alpha),
         0
      );
      sg.UiRenderer.setImageBlur(0.0F);
   }

   public static void renderBackdrop(GuiGraphics graphics, int width, int height) {
      renderScenePanel(graphics, width, height);
   }

   public static void restartScreenEntrance(Screen screen) {
      long now = Util.getMillis();
      contentStartMillis = now;
      panelStartMillis = now;
      sg.MenuSceneControlsWidget.setAppearanceStart(now);

      for (GuiEventListener child : screen.children()) {
         if (child instanceof sg.AnimatedIconButton button) {
            button.openedAtMillis(now);
         }
      }
   }
}
