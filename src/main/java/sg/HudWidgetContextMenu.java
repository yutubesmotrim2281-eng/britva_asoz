package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class HudWidgetContextMenu {
   public static final float MIN_SCALE = 0.5F;
   public static final float MAX_SCALE = 2.0F;
   private static final float цх = 0.05F;
   private static final float цЫ = 150.0F;
   private static final float цУ = 13.0F;
   private static final float ц8 = 26.0F;
   private static final float ц5 = 18.0F;
   private static final long ФШ = 160L;
   private static final long Фд = 90L;
   private static final long шч = 50L;
   private static final long шЬ = 170L;
   private static final sg.SpringFloatAnimation.Curve POSITION_CURVE = new sg.SpringFloatAnimation.Curve(sg.HudWidgetContextMenu.POSITION_RESPONSE, sg.HudWidgetContextMenu.POSITION_DAMPING);
   private sg.HudWidgetContextMenu.Page page;
   private sg.HudWidgetContextMenu.Page outgoingPage;
   private long pageSwitchedAt;
   private final sg.SpringFloatAnimation openAnimation;
   private final sg.SpringFloatAnimation xAnimation;
   private final sg.SpringFloatAnimation yAnimation;
   private final sg.SpringFloatAnimation heightAnimation;
   private final sg.SpringFloatAnimation resetHoverAnimation;
   private final sg.SpringFloatAnimation visibilityHoverAnimation;
   private final sg.SpringFloatAnimation sliderHoverAnimation;
   private float targetX;
   private float targetY;
   private float uiScale;
   private boolean sliderDragging;
   private boolean closeRequested;
   private int pressedControl;
   private long pressedAt;
   private boolean attachedToAnchor;
   private float anchorOffsetY;
   private static final long NO_PAGE_SWITCH_TIME = -4611686018427387904L;
   private static final long NO_CONTROL_PRESS_TIME = -4611686018427387904L;
   private static final long NO_INITIAL_SWITCH_TIME = -4611686018427387904L;
   private static final float OPEN_POPUP_WIDTH = 150.0F;
   private static final float OPEN_MIN_X = 4.0F;
   private static final float OPEN_RIGHT_MARGIN = 4.0F;
   private static final float OPEN_X_OFFSET = 4.0F;
   private static final float OPEN_MIN_Y = 4.0F;
   private static final float OPEN_BOTTOM_MARGIN = 4.0F;
   private static final float OPEN_Y_OFFSET = 4.0F;
   private static final float ATTACHED_POPUP_WIDTH = 150.0F;
   private static final float ANCHOR_GAP = 6.0F;
   private static final float ANCHOR_RIGHT_MARGIN = 4.0F;
   private static final float ANCHOR_LEFT_MARGIN = 4.0F;
   private static final float REPOSITION_MIN_Y = 4.0F;
   private static final float REPOSITION_BOTTOM_MARGIN = 4.0F;
   private static final float MIN_OPEN_ALPHA = 0.004F;
   private static final float HITBOX_WIDTH = 150.0F;
   private static final float SCALE_ROW_TOP = 22.0F;
   private static final float SCALE_ROW_HEIGHT = 26.0F;
   private static final float OPTIONS_TOP_GAP = 4.0F;
   private static final float BUTTONS_BOTTOM_MARGIN = 4.0F;
   private static final float BUTTONS_HEIGHT = 18.0F;
   private static final float SLIDER_LEFT = 10.0F;
   private static final float SLIDER_CENTER_Y = 13.0F;
   private static final float SLIDER_WIDTH = 130.0F;
   private static final float MIDDLE_CLICK_SCALE_ROW_HEIGHT = 26.0F;
   private static final float SLIDER_HITBOX_TOP = 12.0F;
   private static final float SLIDER_HITBOX_BOTTOM = 26.0F;
   private static final float OPTION_HITBOX_TOP = 4.0F;
   private static final float OPTION_HITBOX_STRIDE = 13.0F;
   private static final float OPTION_HITBOX_HEIGHT = 13.0F;
   private static final float BUTTON_HITBOX_HEIGHT = 18.0F;
   private static final float VISIBILITY_BUTTON_LEFT = 75.0F;
   private static final float SCROLL_UP_SCALE_STEP = 0.05F;
   private static final float SCROLL_DOWN_SCALE_STEP = -0.05F;
   private static final float SLIDER_MIN_SCALE = 0.5F;
   private static final float SLIDER_SCALE_RANGE = 1.5F;
   private static final float DEFAULT_SCALE_SNAP_DISTANCE = 0.04F;
   private static final float SCALE_QUANTIZATION_DIVISOR = 0.05F;
   private static final float SCALE_QUANTIZATION_STEP = 0.05F;
   private static final float CLAMP_MIN_SCALE = 0.5F;
   private static final float CONTROL_FLASH_MILLIS = 160.0F;
   private static final float SMOOTHSTEP_COEFFICIENT = 3.0F;
   private static final float MIN_CLOSE_ALPHA = 0.004F;
   private static final float OUTGOING_PAGE_FADE_MILLIS = 90.0F;
   private static final float MIN_OUTGOING_PAGE_ALPHA = 0.004F;
   private static final long PAGE_SWITCH_TOTAL_MILLIS = 220L;
   private static final long INCOMING_PAGE_DELAY_MILLIS = 50L;
   private static final float INCOMING_PAGE_FADE_MILLIS = 170.0F;
   private static final float RENDER_POPUP_WIDTH = 150.0F;
   private static final float CLIP_HEIGHT_EPSILON = 0.05F;
   private static final float CLIP_WIDTH = 150.0F;
   private static final float MIN_PAGE_ALPHA = 0.004F;
   private static final float TITLE_TOP_PADDING = 4.0F;
   private static final float TITLE_CENTER_OFFSET = 7.0F;
   private static final float TITLE_SLANT = 0.012F;
   private static final float ICON_LEFT_PADDING = 4.0F;
   private static final float ICON_LEFT_OFFSET = 6.0F;
   private static final float TITLE_ICON_SIZE = 7.2F;
   private static final float TITLE_TRUNCATE_FONT_SIZE = 6.4F;
   private static final float TITLE_MAX_WIDTH = 110.0F;
   private static final float TITLE_LEFT_PADDING = 4.0F;
   private static final float TITLE_ICON_OFFSET = 6.0F;
   private static final float TITLE_ICON_ADVANCE = 7.2F;
   private static final float TITLE_ICON_GAP = 4.0F;
   private static final float TITLE_FONT_SIZE = 6.4F;
   private static final float SCALE_PANEL_LEFT = 4.0F;
   private static final float SCALE_PANEL_WIDTH = 142.0F;
   private static final float SCALE_PANEL_HEIGHT = 26.0F;
   private static final String SCALE_ROW_LABEL = "Размер окна";
   private static final float SCALE_LABEL_Y_OFFSET = 7.5F;
   private static final float SCALE_LABEL_FONT_SIZE = 6.2F;
   private static final float PERCENT_MULTIPLIER = 100.0F;
   private static final float SCALE_TEXT_Y_OFFSET = 7.5F;
   private static final float SCALE_TEXT_BASELINE_SIZE = 6.2F;
   private static final float SCALE_TEXT_FONT_SIZE = 6.2F;
   private static final float DEFAULT_SCALE_COLOR_EPSILON = 0.001F;
   private static final int DEFAULT_SCALE_TEXT_COLOR = -4210752;
   private static final float SLIDER_HOVER_TOP = 12.0F;
   private static final float SLIDER_HOVER_BOTTOM = 26.0F;
   private static final float SLIDER_Y_OFFSET = 18.0F;
   private static final float SLIDER_RENDER_MIN_SCALE = 0.5F;
   private static final float SLIDER_RENDER_SCALE_RANGE = 1.5F;
   private static final float TRACK_Y_OFFSET = 1.25F;
   private static final float TRACK_HEIGHT = 2.5F;
   private static final float TRACK_RADIUS = 1.25F;
   private static final int TRACK_BACKGROUND = 536870911;
   private static final float FILL_Y_OFFSET = 1.25F;
   private static final float MIN_FILL_WIDTH = 2.5F;
   private static final float FILL_HEIGHT = 2.5F;
   private static final float FILL_RADIUS = 1.25F;
   private static final float FILL_WHITE_TINT = 0.2F;
   private static final float DEFAULT_SCALE_PROGRESS_NUMERATOR = 0.5F;
   private static final float DEFAULT_SCALE_PROGRESS_DENOMINATOR = 1.5F;
   private static final float DEFAULT_TICK_X_OFFSET = 0.5F;
   private static final float DEFAULT_TICK_Y_OFFSET = 3.0F;
   private static final float DEFAULT_TICK_HEIGHT = 6.0F;
   private static final float DEFAULT_TICK_RADIUS = 0.5F;
   private static final int DEFAULT_TICK_COLOR = 1509949439;
   private static final float THUMB_SIZE = 7.0F;
   private static final float THUMB_HOVER_SIZE_GAIN = 1.2F;
   private static final float THUMB_SHADOW_Y_OFFSET = 0.6F;
   private static final float THUMB_SHADOW_RADIUS = 2.2F;
   private static final int THUMB_SHADOW_COLOR = 1711276032;
   private static final float THUMB_RADIUS = 2.2F;
   private static final float OPTIONS_PANEL_PADDING = 8.0F;
   private static final float OPTIONS_PANEL_ROW_HEIGHT = 13.0F;
   private static final float OPTIONS_PANEL_LEFT = 4.0F;
   private static final float OPTIONS_PANEL_WIDTH = 142.0F;
   private static final float OPTIONS_CONTENT_TOP = 4.0F;
   private static final float OPTION_HOVER_HEIGHT = 13.0F;
   private static final float MIN_OPTION_HOVER = 0.01F;
   private static final float MIN_OPTION_FLASH = 0.01F;
   private static final int OPTION_BACKGROUND = 268435455;
   private static final float OPTION_FLASH_ACCENT_ALPHA = 0.3F;
   private static final float OPTION_BACKGROUND_LEFT = 4.0F;
   private static final float OPTION_BACKGROUND_WIDTH = 138.0F;
   private static final float OPTION_BACKGROUND_HEIGHT = 13.0F;
   private static final float OPTION_BACKGROUND_RADIUS = 3.0F;
   private static final float OPTION_CENTER_Y_OFFSET = 6.5F;
   private static final float OPTION_TRUNCATE_FONT_SIZE = 6.2F;
   private static final float OPTION_MAX_TEXT_WIDTH = 100.0F;
   private static final float OPTION_FONT_SIZE = 6.2F;
   private static final float TOGGLE_WIDTH = 16.0F;
   private static final float OPTION_ROW_STRIDE = 13.0F;
   private static final float ACTION_BUTTON_WIDTH = 70.0F;
   private static final float ACTION_HOVER_HEIGHT = 18.0F;
   private static final float RESET_HOVER_RIGHT = 75.0F;
   private static final float VISIBILITY_HOVER_LEFT = 75.0F;
   private static final float RESET_BUTTON_LEFT = 4.0F;
   private static final String RESET_BUTTON_LABEL = "Сбросить";
   private static final float SHOW_BUTTON_LEFT = 4.0F;
   private static final String SHOW_BUTTON_LABEL = "Показать";
   private static final int SHOW_ICON_COLOR = -11740828;
   private static final float HIDE_BUTTON_LEFT = 4.0F;
   private static final String HIDE_BUTTON_LABEL = "Скрыть";
   private static final int HIDE_ICON_COLOR = -42414;
   private static final float RESET_ONLY_BUTTON_LEFT = 4.0F;
   private static final String RESET_ONLY_LABEL = "Сбросить";
   private static final int BUTTON_BACKGROUND = 184549375;
   private static final int BUTTON_HOVER_BACKGROUND = 402653183;
   private static final float MIN_BUTTON_FLASH = 0.01F;
   private static final float BUTTON_FLASH_ACCENT_ALPHA = 0.45F;
   private static final float BUTTON_HEIGHT = 18.0F;
   private static final float BUTTON_RADIUS = 4.5F;
   private static final float BUTTON_STROKE_HEIGHT = 18.0F;
   private static final float BUTTON_STROKE_RADIUS = 4.5F;
   private static final int BUTTON_STROKE_COLOR = 234881023;
   private static final float BUTTON_ICON_SIZE = 7.0F;
   private static final float BUTTON_MEASURE_FONT_SIZE = 6.2F;
   private static final float BUTTON_ICON_GAP = 4.0F;
   private static final float BUTTON_CENTER_Y = 9.0F;
   private static final float BUTTON_ICON_BASE_ALPHA = 0.85F;
   private static final float BUTTON_ICON_HOVER_ALPHA_GAIN = 0.15F;
   private static final float BUTTON_TEXT_GAP = 4.0F;
   private static final float BUTTON_FONT_SIZE = 6.2F;
   private static final int BUTTON_TEXT_COLOR = -4210752;
   private static final float POSITION_RESPONSE = 0.28F;
   private static final float POSITION_DAMPING = 0.9F;

   private float localY(float mouseY) {
      return (mouseY - this.targetY) / this.uiScale;
   }

   public void stopDragging() {
      this.sliderDragging = false;
   }

   private void dragScaleTo(float localMouseX) {
      float fraction = Math.max(0.0F, Math.min(1.0F, (localMouseX - sliderLeft()) / sliderWidth()));
      float scale = SLIDER_MIN_SCALE + SLIDER_SCALE_RANGE * fraction;
      if (Math.abs(scale - 1.0F) < DEFAULT_SCALE_SNAP_DISTANCE) {
         scale = 1.0F;
      }

      this.setTargetScale(Math.round(scale / SCALE_QUANTIZATION_DIVISOR) * SCALE_QUANTIZATION_STEP);
   }

   private static float sliderLeft() {
      return SLIDER_LEFT;
   }

   public boolean mouseScrolled(float mouseX, float mouseY, double scrollDelta) {
      if (this.contains(mouseX, mouseY) && scrollDelta != 0.0) {
         this.setTargetScale(this.page.target.scale() + (scrollDelta > 0.0 ? SCROLL_UP_SCALE_STEP : SCROLL_DOWN_SCALE_STEP));
         return true;
      } else {
         return false;
      }
   }

   private boolean placeBeside(float[] anchorBounds, float screenWidth) {
      float popupWidth = ATTACHED_POPUP_WIDTH * this.uiScale;
      float gap = ANCHOR_GAP * this.uiScale;
      float rightSpace = screenWidth - ANCHOR_RIGHT_MARGIN - anchorBounds[2] - gap;
      float leftSpace = anchorBounds[0] - gap - ANCHOR_LEFT_MARGIN;
      if (!(rightSpace >= popupWidth)
         || !(rightSpace >= leftSpace) && !(leftSpace < popupWidth)) {
         if (leftSpace >= popupWidth) {
            this.targetX = anchorBounds[0] - gap - popupWidth;
            return true;
         } else {
            return false;
         }
      } else {
         this.targetX = anchorBounds[2] + gap;
         return true;
      }
   }

   private void flashControl(int controlId) {
      this.pressedControl = controlId;
      this.pressedAt = sg.UiAnimationClock.millis();
   }

   private static float sliderWidth() {
      return SLIDER_WIDTH;
   }

   public boolean isDragging() {
      return this.sliderDragging && this.isInteractive();
   }

   public void mouseDragged(float mouseX, float mouseY) {
      if (this.sliderDragging && this.isInteractive()) {
         this.dragScaleTo(this.localX(mouseX));
      }
   }

   public HudWidgetContextMenu() {
      this.pageSwitchedAt = NO_PAGE_SWITCH_TIME;
      this.openAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      this.xAnimation = new sg.SpringFloatAnimation(POSITION_CURVE, 0.0F);
      this.yAnimation = new sg.SpringFloatAnimation(POSITION_CURVE, 0.0F);
      this.heightAnimation = new sg.SpringFloatAnimation(POSITION_CURVE, 0.0F);
      this.resetHoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      this.visibilityHoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      this.sliderHoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      this.uiScale = 1.0F;
      this.pressedControl = -1;
      this.pressedAt = NO_CONTROL_PRESS_TIME;
   }

   private void setTargetScale(float scale) {
      float clampedScale = Math.max(CLAMP_MIN_SCALE, Math.min(2.0F, scale));
      this.page.target.setScale(clampedScale);
   }

   public void render(sg.UiRenderBackend renderer, float mouseX, float mouseY) {
      if (this.page != null) {
         float openAlpha = Math.max(0.0F, Math.min(1.0F, this.openAnimation.update(this.closeRequested ? 0.0F : 1.0F)));
         if (this.closeRequested && openAlpha <= MIN_CLOSE_ALPHA) {
            this.page = null;
            this.outgoingPage = null;
         } else {
            float x = this.xAnimation.update(this.targetX);
            float y = this.yAnimation.update(this.targetY);
            float height = this.heightAnimation.update(this.height());
            long elapsed = sg.UiAnimationClock.millis() - this.pageSwitchedAt;
            float outgoingAlpha = this.outgoingPage == null ? 0.0F : 1.0F - smoothstep((float)elapsed / OUTGOING_PAGE_FADE_MILLIS);
            if (this.outgoingPage != null && outgoingAlpha <= MIN_OUTGOING_PAGE_ALPHA) {
               this.outgoingPage = null;
            }

            float incomingAlpha = this.outgoingPage == null && elapsed > PAGE_SWITCH_TOTAL_MILLIS
               ? 1.0F
               : smoothstep((float)(elapsed - INCOMING_PAGE_DELAY_MILLIS) / INCOMING_PAGE_FADE_MILLIS);
            boolean hovered = !this.closeRequested && this.contains(mouseX, mouseY);
            float localMouseX = this.localX(mouseX);
            float localMouseY = this.localY(mouseY);
            float initialAlpha = renderer.alpha();
            renderer.setAlpha(initialAlpha * openAlpha);
            renderer.pushScale(x, y, this.uiScale);
            sg.HudWidgetPrimitives.renderBackground(renderer, x, y, RENDER_POPUP_WIDTH, height);
            boolean needsClip = this.outgoingPage != null || Math.abs(height - this.height()) > CLIP_HEIGHT_EPSILON;
            if (needsClip) {
               renderer.setClip(x, y, CLIP_WIDTH, height, 0.0F);
            }

            if (this.outgoingPage != null) {
               this.renderPage(
                  renderer,
                  this.outgoingPage,
                  x,
                  y,
                  height,
                  initialAlpha * openAlpha * outgoingAlpha,
                  false,
                  localMouseX,
                  localMouseY
               );
            }

            this.renderPage(
               renderer,
               this.page,
               x,
               y,
               height,
               initialAlpha * openAlpha * incomingAlpha,
               hovered,
               localMouseX,
               localMouseY
            );
            if (needsClip) {
               renderer.clearClip();
            }

            renderer.popTransform();
            renderer.setAlpha(initialAlpha);
         }
      }
   }

   private static float buttonsTop(float pageHeight) {
      return pageHeight - BUTTONS_BOTTOM_MARGIN - BUTTONS_HEIGHT;
   }

   public float[] sliderCenter() {
      return new float[]{this.targetX + (sliderLeft() + sliderWidth() / 2.0F) * this.uiScale, this.targetY + (scaleRowTop() + SLIDER_CENTER_Y) * this.uiScale};
   }

   private float localX(float mouseX) {
      return (mouseX - this.targetX) / this.uiScale;
   }

   private void renderPage(
      sg.UiRenderBackend renderer,
      sg.HudWidgetContextMenu.Page page,
      float x,
      float y,
      float height,
      float alpha,
      boolean interactive,
      float localMouseX,
      float localMouseY
   ) {
      if (!(alpha <= MIN_PAGE_ALPHA)) {
         float initialAlpha = renderer.alpha();
         renderer.setAlpha(alpha);
         float titleY = y + TITLE_TOP_PADDING + TITLE_CENTER_OFFSET;
         float initialSlant = renderer.textSlant();
         renderer.setTextSlant(TITLE_SLANT);
         sg.HudWidgetPrimitives.renderIcon(
            renderer, page.icon, x + ICON_LEFT_PADDING + ICON_LEFT_OFFSET, titleY, TITLE_ICON_SIZE, sg.UiTheme.accentColor
         );
         sg.HudWidgetPrimitives.renderText(
            renderer,
            sg.UiTextHelpers.ellipsize(renderer, page.title, TITLE_TRUNCATE_FONT_SIZE, TITLE_MAX_WIDTH),
            x + TITLE_LEFT_PADDING + TITLE_ICON_OFFSET + TITLE_ICON_ADVANCE + TITLE_ICON_GAP,
            titleY,
            TITLE_FONT_SIZE,
            -1
         );
         renderer.setTextSlant(initialSlant);
         float scaleRowY = y + scaleRowTop();
         sg.HudWidgetPrimitives.renderContent(renderer, x + SCALE_PANEL_LEFT, scaleRowY, SCALE_PANEL_WIDTH, SCALE_PANEL_HEIGHT, 1.0F);
         float scale = page.target.scale();
         float animatedScale = page.scaleSpring.update(scale);
         sg.HudWidgetPrimitives.renderText(renderer, SCALE_ROW_LABEL, x + sliderLeft(), scaleRowY + SCALE_LABEL_Y_OFFSET, SCALE_LABEL_FONT_SIZE, -1);
         String scaleLabel = Math.round(scale * PERCENT_MULTIPLIER) + "%";
         page.scaleText
            .render(
               renderer,
               scaleLabel,
               x + sliderLeft() + sliderWidth(),
               sg.UiTextHelpers.centerToBaselineY(scaleRowY + SCALE_TEXT_Y_OFFSET, SCALE_TEXT_BASELINE_SIZE),
               SCALE_TEXT_FONT_SIZE,
               Math.abs(scale - 1.0F) < DEFAULT_SCALE_COLOR_EPSILON ? DEFAULT_SCALE_TEXT_COLOR : sg.UiTheme.accentColor,
               2
            );
         boolean sliderHovered = interactive && localMouseY >= scaleRowTop() + SLIDER_HOVER_TOP && localMouseY <= scaleRowTop() + SLIDER_HOVER_BOTTOM;
         float sliderHover = interactive ? this.sliderHoverAnimation.update(!sliderHovered && !this.sliderDragging ? 0.0F : 1.0F) : 0.0F;
         float sliderX = x + sliderLeft();
         float sliderWidth = sliderWidth();
         float sliderY = scaleRowY + SLIDER_Y_OFFSET;
         float scaleFraction = (animatedScale - SLIDER_RENDER_MIN_SCALE) / SLIDER_RENDER_SCALE_RANGE;
         renderer.drawRoundedRect(sliderX, sliderY - TRACK_Y_OFFSET, sliderWidth, TRACK_HEIGHT, TRACK_RADIUS, TRACK_BACKGROUND);
         renderer.drawTwoColorRoundedRect(
            sliderX,
            sliderY - FILL_Y_OFFSET,
            Math.max(MIN_FILL_WIDTH, sliderWidth * scaleFraction),
            FILL_HEIGHT,
            FILL_RADIUS,
            sg.UiTheme.tintTowardWhite(sg.UiTheme.accentColor, FILL_WHITE_TINT),
            sg.UiTheme.accentColor
         );
         float defaultScaleX = sliderX + sliderWidth * DEFAULT_SCALE_PROGRESS_NUMERATOR / DEFAULT_SCALE_PROGRESS_DENOMINATOR;
         renderer.drawRoundedRect(defaultScaleX - DEFAULT_TICK_X_OFFSET, sliderY - DEFAULT_TICK_Y_OFFSET, 1.0F, DEFAULT_TICK_HEIGHT, DEFAULT_TICK_RADIUS, DEFAULT_TICK_COLOR);
         float thumbSize = THUMB_SIZE + THUMB_HOVER_SIZE_GAIN * sliderHover;
         float thumbX = sliderX
            + sliderWidth * scaleFraction
            - thumbSize / 2.0F;
         renderer.drawBlurredRoundedRect(
            thumbX,
            sliderY - thumbSize / 2.0F + THUMB_SHADOW_Y_OFFSET,
            thumbSize,
            thumbSize,
            THUMB_SHADOW_RADIUS,
            2.0F,
            THUMB_SHADOW_COLOR
         );
         renderer.drawRoundedRect(
            thumbX,
            sliderY - thumbSize / 2.0F,
            thumbSize,
            thumbSize,
            THUMB_RADIUS,
            -1
         );
         if (!page.options.isEmpty()) {
            float optionsY = y + optionsTop();
            float optionsHeight = OPTIONS_PANEL_PADDING + page.options.size() * OPTIONS_PANEL_ROW_HEIGHT;
            sg.HudWidgetPrimitives.renderContent(renderer, x + OPTIONS_PANEL_LEFT, optionsY, OPTIONS_PANEL_WIDTH, optionsHeight, 1.0F);
            float optionY = optionsY + OPTIONS_CONTENT_TOP;

            for (int optionIndex = 0; optionIndex < page.options.size(); optionIndex++) {
               sg.HudWidgetContextMenu.Option option = page.options.get(optionIndex);
               boolean optionHovered = interactive
                  && localMouseY >= optionY - y
                  && localMouseY < optionY - y + OPTION_HOVER_HEIGHT;
               float optionHover = page.optionHoverAnimations.get(optionIndex).update(optionHovered ? 1.0F : 0.0F);
               float optionFlash = interactive ? this.controlFlash(optionIndex) : 0.0F;
               if (optionHover > MIN_OPTION_HOVER || optionFlash > MIN_OPTION_FLASH) {
                  int optionBackground = sg.UiTheme.blendArgb(OPTION_BACKGROUND, sg.UiTheme.multiplyAlpha(sg.UiTheme.accentColor, OPTION_FLASH_ACCENT_ALPHA), optionFlash);
                  renderer.drawRoundedRect(
                     x + OPTION_BACKGROUND_LEFT + 2.0F,
                     optionY,
                     OPTION_BACKGROUND_WIDTH,
                     OPTION_BACKGROUND_HEIGHT,
                     OPTION_BACKGROUND_RADIUS,
                     sg.UiTheme.multiplyAlpha(optionBackground, Math.max(optionHover, optionFlash))
                  );
               }

               float optionCenterY = optionY + OPTION_CENTER_Y_OFFSET;
               sg.HudWidgetPrimitives.renderText(
                  renderer,
                  sg.UiTextHelpers.ellipsize(renderer, option.label(), OPTION_TRUNCATE_FONT_SIZE, OPTION_MAX_TEXT_WIDTH),
                  x + sliderLeft(),
                  optionCenterY,
                  OPTION_FONT_SIZE,
                  -1
               );
               float optionState = page.optionStateAnimations
                  .get(optionIndex)
                  .update(option.get().getAsBoolean() ? 1.0F : 0.0F);
               sg.WatermarkHudRenderer.drawSwitch(
                  renderer, x + sliderLeft() + sliderWidth() - TOGGLE_WIDTH, optionCenterY, optionState, 1.0F
               );
               optionY += OPTION_ROW_STRIDE;
            }
         }

         float buttonsY = y + buttonsTop(height);
         float buttonWidth = ACTION_BUTTON_WIDTH;
         boolean buttonsHovered = interactive
            && localMouseY >= buttonsTop(this.height())
            && localMouseY <= buttonsTop(this.height()) + ACTION_HOVER_HEIGHT;
         boolean canToggleVisibility = page.target.canToggleVisibility();
         float resetHover = interactive
            ? this.resetHoverAnimation.update(!buttonsHovered || !(localMouseX < RESET_HOVER_RIGHT) && canToggleVisibility ? 0.0F : 1.0F)
            : 0.0F;
         float visibilityHover = interactive
            ? this.visibilityHoverAnimation.update(buttonsHovered && localMouseX >= VISIBILITY_HOVER_LEFT && canToggleVisibility ? 1.0F : 0.0F)
            : 0.0F;
         if (canToggleVisibility) {
            drawButton(
               renderer,
               x + RESET_BUTTON_LEFT,
               buttonsY,
               buttonWidth,
               113,
               RESET_BUTTON_LABEL,
               resetHover,
               interactive ? this.controlFlash(100) : 0.0F,
               -1
            );
            if (page.target.isHidden()) {
               drawButton(
                  renderer,
                  x + SHOW_BUTTON_LEFT + buttonWidth + 2.0F,
                  buttonsY,
                  buttonWidth,
                  67,
                  SHOW_BUTTON_LABEL,
                  visibilityHover,
                  interactive ? this.controlFlash(101) : 0.0F,
                  SHOW_ICON_COLOR
               );
            } else {
               drawButton(
                  renderer,
                  x + HIDE_BUTTON_LEFT + buttonWidth + 2.0F,
                  buttonsY,
                  buttonWidth,
                  115,
                  HIDE_BUTTON_LABEL,
                  visibilityHover,
                  interactive ? this.controlFlash(101) : 0.0F,
                  HIDE_ICON_COLOR
               );
            }
         } else {
            drawButton(
               renderer,
               x + RESET_ONLY_BUTTON_LEFT,
               buttonsY,
               buttonWidth * 2.0F + 2.0F,
               113,
               RESET_ONLY_LABEL,
               resetHover,
               interactive ? this.controlFlash(100) : 0.0F,
               -1
            );
         }

         renderer.setAlpha(initialAlpha);
      }
   }

   public boolean contains(float mouseX, float mouseY) {
      return this.isInteractive()
         && mouseX >= this.targetX
         && mouseY >= this.targetY
         && mouseX <= this.targetX + HITBOX_WIDTH * this.uiScale
         && mouseY <= this.targetY + this.height() * this.uiScale;
   }

   private float controlFlash(int controlId) {
      if (this.pressedControl != controlId) {
         return 0.0F;
      }

      float fraction = (float)(sg.UiAnimationClock.millis() - this.pressedAt) / CONTROL_FLASH_MILLIS;
      return fraction >= 1.0F ? 0.0F : 1.0F - fraction;
   }

   public void repositionBeside(float[] anchorBounds, float screenWidth, float screenHeight) {
      if (this.attachedToAnchor && this.page != null && !this.closeRequested) {
         if (this.placeBeside(anchorBounds, screenWidth)) {
            float popupHeight = this.page.height() * this.uiScale;
            this.targetY = Math.max(REPOSITION_MIN_Y, Math.min(screenHeight - popupHeight - REPOSITION_BOTTOM_MARGIN, anchorBounds[1] + this.anchorOffsetY));
         }
      }
   }

   public void open(
      sg.HudWidgetContextMenu.Target target,
      float x,
      float y,
      float screenWidth,
      float screenHeight,
      float uiScale
   ) {
      this.open(
         target, x, y, screenWidth, screenHeight, uiScale, null
      );
   }

   public boolean isAnimating() {
      return this.page != null && (this.xAnimation.isAnimating() || this.yAnimation.isAnimating() || this.heightAnimation.isAnimating() || this.openAnimation.isAnimating());
   }

   public boolean isOpen() {
      return this.page != null && (this.openAnimation.value() > MIN_OPEN_ALPHA || !this.closeRequested);
   }

   private static float smoothstep(float value) {
      float fraction = Math.max(0.0F, Math.min(1.0F, value));
      return fraction * fraction * (SMOOTHSTEP_COEFFICIENT - 2.0F * fraction);
   }

   public void open(
      sg.HudWidgetContextMenu.Target target,
      float x,
      float y,
      float screenWidth,
      float screenHeight,
      float uiScale,
      float[] anchorBounds
   ) {
      boolean wasOpen = this.isOpen();
      sg.HudWidgetContextMenu.Page page = new sg.HudWidgetContextMenu.Page(target);
      if (wasOpen && this.page != null) {
         this.outgoingPage = this.page;
         this.pageSwitchedAt = sg.UiAnimationClock.millis();
      } else {
         this.outgoingPage = null;
         this.pageSwitchedAt = NO_INITIAL_SWITCH_TIME;
      }

      this.page = page;
      this.closeRequested = false;
      this.sliderDragging = false;
      this.uiScale = uiScale;
      this.pressedControl = -1;
      float popupWidth = OPEN_POPUP_WIDTH * this.uiScale;
      float popupHeight = page.height() * this.uiScale;
      this.targetX = Math.max(OPEN_MIN_X, Math.min(screenWidth - popupWidth - OPEN_RIGHT_MARGIN, x + OPEN_X_OFFSET));
      this.targetY = Math.max(OPEN_MIN_Y, Math.min(screenHeight - popupHeight - OPEN_BOTTOM_MARGIN, y + OPEN_Y_OFFSET));
      this.attachedToAnchor = anchorBounds != null && this.placeBeside(anchorBounds, screenWidth);
      if (this.attachedToAnchor) {
         this.anchorOffsetY = this.targetY - anchorBounds[1];
      }

      if (!wasOpen) {
         this.openAnimation.snapTo(1.0F);
         this.xAnimation.snapTo(this.targetX);
         this.yAnimation.snapTo(this.targetY);
         this.heightAnimation.snapTo(page.height());
      }
   }

   private static float scaleRowTop() {
      return SCALE_ROW_TOP;
   }

   public boolean isInteractive() {
      return this.page != null && !this.closeRequested;
   }

   public void close() {
      if (this.page != null) {
         this.closeRequested = true;
         this.sliderDragging = false;
      }
   }

   private static void drawButton(
      sg.UiRenderBackend renderer,
      float x,
      float y,
      float width,
      int icon,
      String label,
      float hover,
      float flash,
      int iconColor
   ) {
      int background = sg.UiTheme.blendArgb(BUTTON_BACKGROUND, BUTTON_HOVER_BACKGROUND, hover);
      if (flash > MIN_BUTTON_FLASH) {
         background = sg.UiTheme.blendArgb(background, sg.UiTheme.multiplyAlpha(sg.UiTheme.accentColor, BUTTON_FLASH_ACCENT_ALPHA), flash);
      }

      renderer.drawRoundedRect(x, y, width, BUTTON_HEIGHT, BUTTON_RADIUS, background);
      renderer.drawRoundedStroke(x, y, width, BUTTON_STROKE_HEIGHT, BUTTON_STROKE_RADIUS, 1.0F, BUTTON_STROKE_COLOR);
      float iconSize = BUTTON_ICON_SIZE;
      float labelWidth = renderer.textWidth(label, BUTTON_MEASURE_FONT_SIZE);
      float contentX = x
         + (width - iconSize - BUTTON_ICON_GAP - labelWidth) / 2.0F;
      float centerY = y + BUTTON_CENTER_Y;
      sg.HudWidgetPrimitives.renderIcon(
         renderer,
         icon,
         contentX,
         centerY,
         iconSize,
         sg.UiTheme.multiplyAlpha(iconColor, BUTTON_ICON_BASE_ALPHA + BUTTON_ICON_HOVER_ALPHA_GAIN * hover)
      );
      sg.HudWidgetPrimitives.renderText(
         renderer,
         label,
         contentX + iconSize + BUTTON_TEXT_GAP,
         centerY,
         BUTTON_FONT_SIZE,
         sg.UiTheme.blendArgb(BUTTON_TEXT_COLOR, -1, hover)
      );
   }

   private float height() {
      return this.page == null ? 0.0F : this.page.height();
   }

   private static float optionsTop() {
      return scaleRowTop() + SCALE_ROW_HEIGHT + OPTIONS_TOP_GAP;
   }

   public boolean mouseClicked(float mouseX, float mouseY, int button) {
      if (!this.isInteractive()) {
         return false;
      }

      if (!this.contains(mouseX, mouseY)) {
         this.close();
         return false;
      }

      if (button != 0) {
         if (button == 2 && this.localY(mouseY) >= scaleRowTop() && this.localY(mouseY) <= scaleRowTop() + MIDDLE_CLICK_SCALE_ROW_HEIGHT) {
            this.setTargetScale(1.0F);
            this.flashControl(102);
         }

         return true;
      } else {
         float localMouseX = this.localX(mouseX);
         float localMouseY = this.localY(mouseY);
         float scaleRowY = scaleRowTop();
         if (localMouseY >= scaleRowY + SLIDER_HITBOX_TOP && localMouseY <= scaleRowY + SLIDER_HITBOX_BOTTOM) {
            this.sliderDragging = true;
            this.dragScaleTo(localMouseX);
            return true;
         }

         float optionsY = optionsTop() + OPTION_HITBOX_TOP;

         for (int optionIndex = 0; optionIndex < this.page.options.size(); optionIndex++) {
            float optionY = optionsY + optionIndex * OPTION_HITBOX_STRIDE;
            if (localMouseY >= optionY && localMouseY < optionY + OPTION_HITBOX_HEIGHT) {
               sg.HudWidgetContextMenu.Option option = this.page.options.get(optionIndex);
               option.set().accept(!option.get().getAsBoolean());
               this.flashControl(optionIndex);
               return true;
            }
         }

         float buttonsY = buttonsTop(this.height());
         if (localMouseY >= buttonsY && localMouseY <= buttonsY + BUTTON_HITBOX_HEIGHT) {
            if (!(localMouseX < VISIBILITY_BUTTON_LEFT) && this.page.target.canToggleVisibility()) {
               this.flashControl(101);
               if (this.page.target.isHidden()) {
                  this.page.target.show();
               } else {
                  this.page.target.hide();
               }

               this.close();
            } else {
               this.page.target.reset();
               this.page.scaleSpring.snapTo(this.page.target.scale());
               this.flashControl(100);
            }
         }

         return true;
      }
   }

   public record Option(String label, BooleanSupplier get, Consumer<Boolean> set) {
   }

   private static final class Page {
      final sg.HudWidgetContextMenu.Target target;
      final String title;
      final int icon;
      final List<sg.HudWidgetContextMenu.Option> options = new ArrayList<>();
      final List<sg.SpringFloatAnimation> optionStateAnimations = new ArrayList<>();
      final List<sg.SpringFloatAnimation> optionHoverAnimations = new ArrayList<>();
      final sg.SpringFloatAnimation scaleSpring;
      final sg.AnimatedTabularText scaleText = sg.AnimatedTabularText.withoutGlyphTransitions();
      private static final float OPTIONS_PADDING_HEIGHT = 12.0F;
      private static final float OPTION_ROW_HEIGHT = 13.0F;
      private static final float HEADER_AND_SCALE_HEIGHT = 52.0F;
      private static final float BUTTONS_GAP = 4.0F;
      private static final float BUTTONS_HEIGHT = 18.0F;

      float height() {
         float optionsHeight = this.options.isEmpty() ? 0.0F : OPTIONS_PADDING_HEIGHT + this.options.size() * OPTION_ROW_HEIGHT;
         return HEADER_AND_SCALE_HEIGHT + optionsHeight + BUTTONS_GAP + BUTTONS_HEIGHT;
      }

      Page(sg.HudWidgetContextMenu.Target target) {
         this.target = target;
         this.title = target.title();
         this.icon = target.icon();
         this.options.addAll(target.options());

         for (sg.HudWidgetContextMenu.Option option : this.options) {
            this.optionStateAnimations.add(new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, option.get().getAsBoolean() ? 1.0F : 0.0F));
            this.optionHoverAnimations.add(new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F));
         }

         this.scaleSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS, target.scale());
      }
   }

   public interface Target {
      default boolean isHidden() {
         return false;
      }

      List<sg.HudWidgetContextMenu.Option> options();

      default boolean canToggleVisibility() {
         return true;
      }

      default void show() {
      }

      int icon();

      void hide();

      void reset();

      String title();

      float scale();

      void setScale(float scale);
   }
}
