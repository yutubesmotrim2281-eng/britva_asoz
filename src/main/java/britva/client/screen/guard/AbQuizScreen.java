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
import sg.AutoTradeQuizGate;
import sg.ShaderGuiDrawing;

public final class AbQuizScreen extends Screen {
   private static final long longValue6 = 2000L;
   private static final long longValue4 = 260L;
   private static final long longValue2 = 220L;
   private static final long longValue3 = 260L;
   private static final long longValue = 950L;
   private static final int STATE_IDLE = 0;
   private static final int STATE_EXITING_QUESTION = 1;
   private static final int STATE_ENTERING_QUESTION = 2;
   private static final int STATE_WRONG_ANSWER = 3;
   private static final AbQuizScreen.Question[] QUESTIONS = new AbQuizScreen.Question[]{
      new AbQuizScreen.Question(
         new AbQuizScreen.Line(AbQuizScreen.ACCOUNT_QUESTION_HEAD, new String[]{AbQuizScreen.AUTO_BUY_CYCLE_TEXT, AbQuizScreen.AUTO_SELL_CYCLE_TEXT, AbQuizScreen.AUTO_SETUP_CYCLE_TEXT}, AbQuizScreen.ACCOUNT_QUESTION_TAIL),
         new AbQuizScreen.Line[]{
            AbQuizScreen.Line.of(AbQuizScreen.UNKNOWN_ACCOUNT_OPTION),
            AbQuizScreen.Line.of(AbQuizScreen.ONE_ACCOUNT_OPTION),
            AbQuizScreen.Line.of(AbQuizScreen.UNLIMITED_ACCOUNT_OPTION),
            AbQuizScreen.Line.of(AbQuizScreen.TWO_ACCOUNT_OPTION)
         },
         1
      ),
      new AbQuizScreen.Question(
         AbQuizScreen.Line.of(AbQuizScreen.TRANSFER_QUESTION),
         new AbQuizScreen.Line[]{
            AbQuizScreen.Line.of(AbQuizScreen.MANUAL_TRANSFER_OPTION),
            AbQuizScreen.Line.of(AbQuizScreen.ITEM_TRANSFER_OPTION),
            new AbQuizScreen.Line(AbQuizScreen.TRANSFER_OPTION_HEAD, new String[]{AbQuizScreen.CLAN_CYCLE_TEXT, AbQuizScreen.BARREL_CYCLE_TEXT}, "")
         },
         2
      ),
      new AbQuizScreen.Question(
         AbQuizScreen.Line.of(AbQuizScreen.ALT_QUESTION), new AbQuizScreen.Line[]{AbQuizScreen.Line.of(AbQuizScreen.ALT_DENIAL_OPTION), AbQuizScreen.Line.of(AbQuizScreen.ALT_PROXY_OPTION)}, 1
      )
   };
   private final Animation visibilityAnimation;
   private final Animation widthAnimation;
   private final Animation heightAnimation;
   private boolean dimensionsInitialized;
   private final Animation[] optionHoverAnimations;
   private int questionIndex;
   private int state;
   private long stateChangedAt;
   private int wrongOptionIndex;
   private int pressedOptionIndex;
   private boolean closing;
   private final float[] optionX;
   private final float[] optionY;
   private final float[] optionWidth;
   private final float[] optionHeight;
   private int optionCount;
   private static final String SCREEN_TITLE = "AutoBuy";
   private static final long VISIBILITY_DURATION_MILLIS = 300L;
   private static final long WIDTH_DURATION_MILLIS = 320L;
   private static final long HEIGHT_DURATION_MILLIS = 320L;
   private static final long HOVER_DURATION_MILLIS = 140L;
   private static final float CLOSED_ALPHA_THRESHOLD = 0.01F;
   private static final float BACKDROP_ALPHA = 185.0F;
   private static final long QUESTION_EXIT_MILLIS = 220L;
   private static final long QUESTION_ENTER_MILLIS = 260L;
   private static final long WRONG_ANSWER_MILLIS = 950L;
   private static final float REFERENCE_HEIGHT = 540.0F;
   private static final float MIN_UI_SCALE = 0.85F;
   private static final float MAX_UI_SCALE = 1.7F;
   private static final float BADGE_FONT_SIZE = 5.0F;
   private static final float TITLE_FONT_SIZE = 8.5F;
   private static final float OPTION_FONT_SIZE = 6.5F;
   private static final float PANEL_PADDING = 15.0F;
   private static final float BADGE_HEIGHT = 11.0F;
   private static final float OPTION_HEIGHT = 20.0F;
   private static final float OPTION_GAP = 7.0F;
   private static final float OPTION_WIDTH_PADDING = 26.0F;
   private static final float MIN_PANEL_WIDTH = 260.0F;
   private static final float TITLE_GAP = 10.0F;
   private static final float OPTIONS_GAP = 12.0F;
   private static final float ENTER_OFFSET_Y = 14.0F;
   private static final float SHAKE_DURATION_MILLIS = 950.0F;
   private static final float SHAKE_PHASE_SCALE = 46.0F;
   private static final float SHAKE_AMPLITUDE = 5.0F;
   private static final float PANEL_BASE_SCALE = 0.93F;
   private static final float PANEL_VISIBILITY_SCALE = 0.07F;
   private static final float PANEL_RADIUS = 9.0F;
   private static final float PANEL_ALPHA = 250.0F;
   private static final float PANEL_OUTLINE_RADIUS = 9.0F;
   private static final float WRONG_PANEL_OUTLINE_ALPHA = 150.0F;
   private static final float PANEL_OUTLINE_ALPHA = 85.0F;
   private static final float EXIT_PROGRESS_MILLIS = 220.0F;
   private static final float EXIT_CONTENT_OFFSET = 7.0F;
   private static final float ENTER_PROGRESS_MILLIS = 260.0F;
   private static final float ENTER_CONTENT_OFFSET = 7.0F;
   private static final float BADGE_WIDTH_PADDING = 12.0F;
   private static final float BADGE_RADIUS = 3.5F;
   private static final float BADGE_BACKGROUND_ALPHA = 48.0F;
   private static final float BADGE_TEXT_ALPHA = 235.0F;
   private static final float RENDERED_TITLE_GAP = 10.0F;
   private static final float TITLE_TEXT_ALPHA = 255.0F;
   private static final float RENDERED_OPTIONS_GAP = 12.0F;
   private static final float OPTION_FILL_BASE_ALPHA = 10.0F;
   private static final float OPTION_FILL_HOVER_ALPHA = 12.0F;
   private static final float OPTION_OUTLINE_BASE_ALPHA = 26.0F;
   private static final float OPTION_OUTLINE_HOVER_ALPHA = 40.0F;
   private static final float OPTION_TEXT_BASE_ALPHA = 205.0F;
   private static final float OPTION_TEXT_HOVER_ALPHA = 50.0F;
   private static final float WRONG_OPTION_FILL_ALPHA = 70.0F;
   private static final float WRONG_OPTION_OUTLINE_ALPHA = 190.0F;
   private static final float WRONG_OPTION_TEXT_ALPHA = 245.0F;
   private static final float PRESSED_OPTION_ALPHA = 90.0F;
   private static final float OPTION_RADIUS = 4.0F;
   private static final float OPTION_OUTLINE_RADIUS = 4.0F;
   private static final long CYCLE_STEP_MILLIS = 2000L;
   private static final long CYCLE_PERIOD_MILLIS = 2000L;
   private static final long CYCLE_FADE_IN_MILLIS = 260L;
   private static final float CYCLE_FADE_IN_DIVISOR = 260.0F;
   private static final long CYCLE_FADE_OUT_START_MILLIS = 1740L;
   private static final long CYCLE_FADE_OUT_END_MILLIS = 2000L;
   private static final float CYCLE_FADE_OUT_DIVISOR = 260.0F;
   private static final float CYCLE_TEXT_OFFSET = 2.5F;
   private static final String ACCOUNT_QUESTION_HEAD = "Сколько допустимо аккаунтов с ";
   private static final String AUTO_BUY_CYCLE_TEXT = "AutoBuy";
   private static final String AUTO_SELL_CYCLE_TEXT = "AutoSell";
   private static final String AUTO_SETUP_CYCLE_TEXT = "AutoSetup";
   private static final String ACCOUNT_QUESTION_TAIL = " на одном айпи?";
   private static final String UNKNOWN_ACCOUNT_OPTION = "хз";
   private static final String ONE_ACCOUNT_OPTION = "1";
   private static final String UNLIMITED_ACCOUNT_OPTION = "любое количество";
   private static final String TWO_ACCOUNT_OPTION = "2 - один на AutoBuy, второй на AutoSell";
   private static final String TRANSFER_QUESTION = "Как передавать ресурсы, полученные с AutoBuy?";
   private static final String MANUAL_TRANSFER_OPTION = "Руками";
   private static final String ITEM_TRANSFER_OPTION = "Вещами";
   private static final String TRANSFER_OPTION_HEAD = "Через ";
   private static final String CLAN_CYCLE_TEXT = "клан";
   private static final String BARREL_CYCLE_TEXT = "бочку";
   private static final String ALT_QUESTION = "Хочешь зайти с твинка. Это возможно?";
   private static final String ALT_DENIAL_OPTION = "Нет, отвечал же в первом вопросе";
   private static final String ALT_PROXY_OPTION = "Да, но твинк должен быть на другом айпи, нужен прокси";
   private static final String NOT_NULL_MESSAGE_FORMAT = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String NOT_NULL_PARAMETER_LABEL = "g";
   private static final String NOT_NULL_OWNER = "britva/client/screen/guard/AbQuizScreen";
   private static final String NOT_NULL_RENDER_METHOD = "render";
   private static final String NOT_NULL_BACKGROUND_METHOD = "renderBackground";

   private int findOptionAt(double mouseX, double mouseY) {
      Vector2f scaledMouse = GuiTransform.scaleMouse(mouseX, mouseY);

      for (int optionIndex = 0; optionIndex < this.optionCount; optionIndex++) {
         if (scaledMouse.x >= this.optionX[optionIndex]
            && scaledMouse.x <= this.optionX[optionIndex] + this.optionWidth[optionIndex]
            && scaledMouse.y >= this.optionY[optionIndex]
            && scaledMouse.y <= this.optionY[optionIndex] + this.optionHeight[optionIndex]) {
            return optionIndex;
         }
      }

      return -1;
   }

   private static float measureCycleWidth(FontRenderer font, AbQuizScreen.Line line) {
      if (line.cycle() == null) {
         return 0.0F;
      }

      float cycleWidth = 0.0F;

      for (String cycleText : line.cycle()) {
         cycleWidth = Math.max(cycleWidth, font.stringWidth(cycleText));
      }

      return cycleWidth;
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0 && this.state == 0) {
         this.pressedOptionIndex = this.findOptionAt(mouseX, mouseY);
      }

      return true;
   }

   private static float measureLineWidth(FontRenderer font, AbQuizScreen.Line line) {
      float fixedWidth = font.stringWidth(line.head())
         + font.stringWidth(line.tail());
      return fixedWidth + measureCycleWidth(font, line);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   public AbQuizScreen() {
      super(Component.literal(SCREEN_TITLE));
      this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, VISIBILITY_DURATION_MILLIS);
      this.widthAnimation = new Animation(Easing.CUBIC_OUT, WIDTH_DURATION_MILLIS);
      this.heightAnimation = new Animation(Easing.CUBIC_OUT, HEIGHT_DURATION_MILLIS);
      this.optionHoverAnimations = new Animation[8];
      this.state = 2;
      this.stateChangedAt = System.currentTimeMillis();
      this.wrongOptionIndex = -1;
      this.pressedOptionIndex = -1;
      this.optionX = new float[8];
      this.optionY = new float[8];
      this.optionWidth = new float[8];
      this.optionHeight = new float[8];
      this.visibilityAnimation.snapTo(0.0F);

      for (int optionIndex = 0; optionIndex < this.optionHoverAnimations.length; optionIndex++) {
         this.optionHoverAnimations[optionIndex] = new Animation(Easing.CUBIC_OUT, HOVER_DURATION_MILLIS);
      }
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         failNotNullParameter(0);
      }

      long nowMillis = System.currentTimeMillis();
      this.updateState(nowMillis);
      this.visibilityAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      float alpha = this.visibilityAnimation.getValue();
      if (this.closing && alpha <= CLOSED_ALPHA_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(null);
         }
      } else {
         float screenWidth = GuiTransform.getScreenWidth();
         float screenHeight = GuiTransform.getScreenHeight();
         Vector2f scaledMouse = GuiTransform.scaleMouse(mouseX, mouseY);
         GuiTransform.pushScale(0.0F, 0.0F, 1.0F);

         try {
            sg.ShaderGuiDrawing.Rounded.draw(
               0.0F, 0.0F, screenWidth, screenHeight, 0.0F, ColorUtils.argb(0, 0, 0, (int)(BACKDROP_ALPHA * alpha))
            );
            this.renderQuestionPanel(
               screenWidth,
               screenHeight,
               scaledMouse.x,
               scaledMouse.y,
               alpha,
               nowMillis
            );
         } finally {
            GuiTransform.pop();
         }
      }
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == 0 && this.state == 0) {
         int releasedOption = this.findOptionAt(mouseX, mouseY);
         int pressedOption = this.pressedOptionIndex;
         this.pressedOptionIndex = -1;
         if (releasedOption >= 0 && releasedOption == pressedOption) {
            if (releasedOption == QUESTIONS[this.questionIndex].correct()) {
               this.state = 1;
            } else {
               this.wrongOptionIndex = releasedOption;
               this.state = 3;
            }

            this.stateChangedAt = System.currentTimeMillis();
            return true;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private void renderQuestionPanel(
      float screenWidth,
      float screenHeight,
      float mouseX,
      float mouseY,
      float alpha,
      long nowMillis
   ) {
      float uiScale = Mth.clamp(screenHeight / REFERENCE_HEIGHT, MIN_UI_SCALE, MAX_UI_SCALE);
      FontRenderer badgeFont = Fonts.SUS_MEDIUM.get(BADGE_FONT_SIZE * uiScale);
      FontRenderer titleFont = Fonts.SUS_MEDIUM.get(TITLE_FONT_SIZE * uiScale);
      FontRenderer optionFont = Fonts.SUS_MEDIUM.get(OPTION_FONT_SIZE * uiScale);
      float padding = PANEL_PADDING * uiScale;
      float badgeHeight = BADGE_HEIGHT * uiScale;
      float optionHeight = OPTION_HEIGHT * uiScale;
      float optionGap = OPTION_GAP * uiScale;
      AbQuizScreen.Question question = QUESTIONS[Math.min(this.questionIndex, QUESTIONS.length - 1)];
      float contentWidth = titleFont.stringWidth(question.title().head())
         + measureCycleWidth(titleFont, question.title())
         + titleFont.stringWidth(question.title().tail());

      for (AbQuizScreen.Line optionLine : question.options()) {
         contentWidth = Math.max(
            contentWidth, measureLineWidth(optionFont, optionLine) + OPTION_WIDTH_PADDING * uiScale
         );
      }

      float targetWidth = Math.max(contentWidth + padding * 2.0F, MIN_PANEL_WIDTH * uiScale);
      float targetHeight = padding
         + badgeHeight
         + TITLE_GAP * uiScale
         + titleFont.fontHeight()
         + OPTIONS_GAP * uiScale
         + question.options().length * optionHeight
         + (question.options().length - 1) * optionGap
         + padding;
      if (!this.dimensionsInitialized) {
         this.widthAnimation.snapTo(targetWidth);
         this.heightAnimation.snapTo(targetHeight);
         this.dimensionsInitialized = true;
      }

      this.widthAnimation.animateTo(targetWidth);
      this.heightAnimation.animateTo(targetHeight);
      float panelWidth = this.widthAnimation.getValue();
      float panelHeight = this.heightAnimation.getValue();
      float panelX = screenWidth / 2.0F - panelWidth / 2.0F;
      float panelY = screenHeight / 2.0F
         - panelHeight / 2.0F
         + (1.0F - alpha) * ENTER_OFFSET_Y * uiScale;
      float shakeOffset = 0.0F;
      if (this.state == 3) {
         float wrongProgress = Mth.clamp((float)(nowMillis - this.stateChangedAt) / SHAKE_DURATION_MILLIS, 0.0F, 1.0F);
         shakeOffset = (float)Math.sin(wrongProgress * SHAKE_PHASE_SCALE)
            * SHAKE_AMPLITUDE
            * uiScale
            * (1.0F - wrongProgress);
      }

      GuiTransform.pushScale(
         panelX + panelWidth / 2.0F,
         panelY + panelHeight / 2.0F,
         PANEL_BASE_SCALE + PANEL_VISIBILITY_SCALE * alpha
      );

      try {
         sg.ShaderGuiDrawing.Rounded.draw(
            panelX + shakeOffset,
            panelY,
            panelWidth,
            panelHeight,
            PANEL_RADIUS * uiScale,
            ColorUtils.argb(18, 18, 20, (int)(PANEL_ALPHA * alpha))
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            panelX + shakeOffset,
            panelY,
            panelWidth,
            panelHeight,
            PANEL_OUTLINE_RADIUS * uiScale,
            this.state == 3 ? GuardGuiColors.errorColor((int)(WRONG_PANEL_OUTLINE_ALPHA * alpha)) : GuardGuiColors.themeAccent((int)(PANEL_OUTLINE_ALPHA * alpha)),
            1.0F
         );
         float contentOffset = 0.0F;
         float contentAlpha = 1.0F;
         if (this.state == 1) {
            float exitProgress = Mth.clamp((float)(nowMillis - this.stateChangedAt) / EXIT_PROGRESS_MILLIS, 0.0F, 1.0F);
            contentOffset = -exitProgress * EXIT_CONTENT_OFFSET * uiScale;
            contentAlpha = 1.0F - exitProgress;
         } else if (this.state == 2) {
            float enterProgress = Mth.clamp((float)(nowMillis - this.stateChangedAt) / ENTER_PROGRESS_MILLIS, 0.0F, 1.0F);
            contentOffset = (1.0F - enterProgress) * ENTER_CONTENT_OFFSET * uiScale;
            contentAlpha = enterProgress;
         }

         float contentX = panelX + shakeOffset;
         float contentY = panelY + padding + contentOffset;
         String badgeText = "ВОПРОС " + (Math.min(this.questionIndex, QUESTIONS.length - 1) + 1) + " / " + QUESTIONS.length;
         float badgeWidth = badgeFont.stringWidth(badgeText) + BADGE_WIDTH_PADDING * uiScale;
         sg.ShaderGuiDrawing.Rounded.draw(
            contentX + padding,
            contentY,
            badgeWidth,
            badgeHeight,
            BADGE_RADIUS * uiScale,
            GuardGuiColors.darkenBrightText(GuardGuiColors.themeAccent((int)(BADGE_BACKGROUND_ALPHA * alpha * contentAlpha)))
         );
         badgeFont.drawStringCenteredBoth(
            badgeText,
            contentX + padding + badgeWidth / 2.0F,
            contentY + badgeHeight / 2.0F,
            ColorUtils.argb(255, 255, 255, (int)(BADGE_TEXT_ALPHA * alpha * contentAlpha))
         );
         contentY += badgeHeight + RENDERED_TITLE_GAP * uiScale;
         this.renderLine(
            titleFont,
            question.title(),
            contentX + padding,
            contentY,
            ColorUtils.argb(255, 255, 255, (int)(TITLE_TEXT_ALPHA * alpha * contentAlpha)),
            alpha * contentAlpha,
            nowMillis
         );
         contentY += titleFont.fontHeight() + RENDERED_OPTIONS_GAP * uiScale;
         this.optionCount = question.options().length;

         for (int optionIndex = 0; optionIndex < question.options().length; optionIndex++) {
            this.renderOption(
               optionFont,
               question.options()[optionIndex],
               optionIndex,
               contentX + padding,
               contentY,
               panelWidth - padding * 2.0F,
               optionHeight,
               uiScale,
               mouseX,
               mouseY,
               alpha * contentAlpha,
               nowMillis
            );
            contentY += optionHeight + optionGap;
         }
      } finally {
         GuiTransform.pop();
      }
   }

   private void renderLine(
      FontRenderer font,
      AbQuizScreen.Line line,
      float x,
      float y,
      int color,
      float alpha,
      long nowMillis
   ) {
      font.drawString(line.head(), x, y, color);
      float cursorX = x + font.stringWidth(line.head());
      if (line.cycle() != null) {
         String[] cycleTexts = line.cycle();
         String cycleText = cycleTexts[(int)(nowMillis / CYCLE_STEP_MILLIS % cycleTexts.length)];
         long cyclePhase = nowMillis % CYCLE_PERIOD_MILLIS;
         float cycleAlpha = 1.0F;
         if (cyclePhase < CYCLE_FADE_IN_MILLIS) {
            cycleAlpha = (float)cyclePhase / CYCLE_FADE_IN_DIVISOR;
         } else if (cyclePhase > CYCLE_FADE_OUT_START_MILLIS) {
            cycleAlpha = (float)(CYCLE_FADE_OUT_END_MILLIS - cyclePhase) / CYCLE_FADE_OUT_DIVISOR;
         }

         float cycleWidth = measureCycleWidth(font, line);
         float cycleX = cursorX
            + (cycleWidth - font.stringWidth(cycleText)) / 2.0F;
         float cycleY = y + (1.0F - cycleAlpha) * CYCLE_TEXT_OFFSET;
         font.drawString(
            cycleText,
            cycleX,
            cycleY,
            ColorUtils.withAlpha(color, (int)(ColorUtils.alpha(color) * cycleAlpha))
         );
         cursorX += cycleWidth;
      }

      if (!line.tail().isEmpty()) {
         font.drawString(line.tail(), cursorX, y, color);
      }
   }

   private void updateState(long nowMillis) {
      long elapsedMillis = nowMillis - this.stateChangedAt;
      switch (this.state) {
         case 1:
            if (elapsedMillis < QUESTION_EXIT_MILLIS) {
               return;
            }

            this.questionIndex++;
            if (this.questionIndex >= QUESTIONS.length) {
               sg.AutoTradeQuizGate.onQuizPassed();
               this.closing = true;
               this.state = 0;
               return;
            }

            this.state = 2;
            this.stateChangedAt = nowMillis;
            break;
         case 2:
            if (elapsedMillis >= QUESTION_ENTER_MILLIS) {
               this.state = 0;
            }
            break;
         case 3:
            if (elapsedMillis < WRONG_ANSWER_MILLIS) {
               return;
            }

            sg.AutoTradeQuizGate.onWrongAnswer();
            this.closing = true;
            this.state = 0;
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

   private void renderOption(
      FontRenderer font,
      AbQuizScreen.Line line,
      int optionIndex,
      float x,
      float y,
      float width,
      float height,
      float uiScale,
      float mouseX,
      float mouseY,
      float alpha,
      long nowMillis
   ) {
      this.optionX[optionIndex] = x;
      this.optionY[optionIndex] = y;
      this.optionWidth[optionIndex] = width;
      this.optionHeight[optionIndex] = height;
      boolean interactive = this.state == 0;
      boolean hovered = interactive
         && mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + height;
      this.optionHoverAnimations[optionIndex].animateTo(hovered ? 1.0F : 0.0F);
      float hoverProgress = this.optionHoverAnimations[optionIndex].getValue();
      int fillColor = ColorUtils.argb(255, 255, 255, (int)((OPTION_FILL_BASE_ALPHA + OPTION_FILL_HOVER_ALPHA * hoverProgress) * alpha));
      int outlineColor = ColorUtils.argb(255, 255, 255, (int)((OPTION_OUTLINE_BASE_ALPHA + OPTION_OUTLINE_HOVER_ALPHA * hoverProgress) * alpha));
      int textColor = ColorUtils.argb(232, 232, 238, (int)((OPTION_TEXT_BASE_ALPHA + OPTION_TEXT_HOVER_ALPHA * hoverProgress) * alpha));
      if (this.state == 3 && optionIndex == this.wrongOptionIndex) {
         fillColor = GuardGuiColors.errorColor((int)(WRONG_OPTION_FILL_ALPHA * alpha));
         outlineColor = GuardGuiColors.errorColor((int)(WRONG_OPTION_OUTLINE_ALPHA * alpha));
         textColor = ColorUtils.argb(255, 226, 226, (int)(WRONG_OPTION_TEXT_ALPHA * alpha));
      } else if (this.pressedOptionIndex == optionIndex && hovered) {
         fillColor = ColorUtils.argb(0, 0, 0, (int)(PRESSED_OPTION_ALPHA * alpha));
      }

      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         OPTION_RADIUS * uiScale,
         GuardGuiColors.darkenBrightText(fillColor)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         OPTION_OUTLINE_RADIUS * uiScale,
         outlineColor,
         1.0F
      );
      float lineWidth = measureLineWidth(font, line);
      this.renderLine(
         font,
         line,
         x + (width - lineWidth) / 2.0F,
         y + (height - font.fontHeight()) / 2.0F,
         textColor,
         alpha,
         nowMillis
      );
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private record Line(String head, String[] cycle, String tail) {
      static AbQuizScreen.Line of(String text) {
         return new AbQuizScreen.Line(text, null, "");
      }
   }

   private record Question(AbQuizScreen.Line title, AbQuizScreen.Line[] options, int correct) {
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
