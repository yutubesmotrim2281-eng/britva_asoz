package sg;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class OfflineAccountScreen extends sg.MenuPageScreen {
   private static final float ча = 44.0F;
   private static final float чо = 66.0F;
   private static final float че = 28.0F;
   private static final float чи = 306.0F;
   private static final float ч诶 = 430.0F;
   private static final float ч6 = 14.0F;
   private static final long чБ = 3000L;
   private static final int чш = -13577896;
   private sg.UiEditBox nicknameInput;
   private int listY;
   private int rowHeight;
   private int visibleRowCapacity;
   private float animatedHighlightIndex;
   private float scrollbarOpacity;
   private long scrollbarLastShownMillis;
   private boolean draggingScrollbar;
   private float dragStartMouseY;
   private float dragStartScroll;
   private float scrollPosition;
   private long lastFrameMillis;
   private final sg.DeleteConfirmationControl rowDeleteOverlay;
   private float addOpacity;
   private float randomHoverProgress;
   private float clearHoverProgress;
   private final sg.UiMotion.Spring scrollSpring;
   private final sg.UiMotion.Spring highlightPositionSpring;
   private final sg.UiMotion.Spring highlightVisibilitySpring;
   private final sg.UiMotion.Spring scrollbarVisibilitySpring;
   private final sg.UiMotion.Spring addOpacitySpring;
   private final sg.UiMotion.Spring randomHoverSpring;
   private final sg.UiMotion.Spring clearHoverSpring;
   private long clearConfirmationStartedMillis;
   private final sg.TextWipeTransition currentNicknameTransition;
   private final sg.TextWipeTransition currentProfileTransition;
   private final Map<String, sg.UiMotion.Spring> activeNicknameSprings;
   private final Map<String, sg.UiMotion.Spring> rowPositionSprings;
   private static final String SCREEN_TITLE = "AltManager";
   private static final float INITIAL_HIGHLIGHT_ABSENT_INDEX = -1.0F;
   private static final String SECTION_LABEL = "АККАУНТЫ";
   private static final String HEADING_LABEL = "Сменить аккаунт";
   private static final String DESCRIPTION_LABEL = "Переключайся одним нажатием";
   private static final float NICKNAME_ROW_HEIGHT = 44.0F;
   private static final float NICKNAME_LIST_Y = 430.0F;
   private static final float NICKNAME_LIST_BOTTOM_MARGIN = 98.0F;
   private static final float NICKNAME_INPUT_LEFT_INSET = 12.0F;
   private static final float NICKNAME_INPUT_Y = 306.0F;
   private static final float NICKNAME_INPUT_WIDTH_INSET = 62.0F;
   private static final String USERNAME_INPUT_LABEL = "Username";
   private static final String USERNAME_INPUT_HINT = "Ник нового аккаунта";
   private static final float NICKNAME_INPUT_FONT_SIZE = 12.5F;
   private static final float CLEAR_PANEL_TOP_GAP = 24.0F;
   private static final String INITIAL_ADD_BUTTON_LABEL = "Добавить";
   private static final float ADD_BUTTON_WIDTH_FONT_SIZE = 12.5F;
   private static final float ADD_BUTTON_HORIZONTAL_PADDING = 28.0F;
   private static final float SEPARATOR_MIN_Y_OFFSET = 0.5F;
   private static final float SEPARATOR_SCALED_Y_OFFSET = 0.5F;
   private static final float SEPARATOR_MIN_THICKNESS = 0.5F;
   private static final float SEPARATOR_SCALED_THICKNESS = 0.5F;
   private static final int SEPARATOR_COLOR = 536870911;
   private static final float SCROLLBAR_VERTICAL_INSETS = 20.0F;
   private static final float SCROLLBAR_MIN_THUMB_HEIGHT = 22.0F;
   private static final float SCROLLBAR_MAX_THUMB_TRACK_RATIO = 0.45F;
   private static final float SCROLLBAR_WIDTH = 3.0F;
   private static final float SCROLLBAR_RIGHT_GAP = 6.0F;
   private static final float SCROLLBAR_TOP_INSET = 10.0F;
   private static final float FRAME_DELTA_MILLIS_SCALE = 1000.0F;
   private static final float MAX_FRAME_DELTA_SECONDS = 0.1F;
   private static final float CURRENT_PROFILE_PANEL_Y = 206.0F;
   private static final float CURRENT_PROFILE_PANEL_HEIGHT = 66.0F;
   private static final float CURRENT_PROFILE_PANEL_RADIUS = 14.0F;
   private static final float CURRENT_PROFILE_PANEL_FILL_OPACITY = 0.12F;
   private static final int CURRENT_PROFILE_PANEL_OUTLINE_COLOR = 318767103;
   private static final float CURRENT_PROFILE_HEAD_SIZE = 44.0F;
   private static final float CURRENT_HEAD_LEFT_INSET = 11.0F;
   private static final float CURRENT_HEAD_RADIUS_RATIO = 0.24F;
   private static final float PREVIOUS_HEAD_SHRINK_RANGE = 0.12F;
   private static final float CURRENT_HEAD_INITIAL_SCALE = 0.88F;
   private static final float CURRENT_HEAD_GROWTH_RANGE = 0.12F;
   private static final float CURRENT_HEAD_TEXT_GAP = 13.0F;
   private static final float CURRENT_NICKNAME_FONT_SIZE = 15.0F;
   private static final float CURRENT_PROFILE_LABEL_FONT_SIZE = 10.5F;
   private static final float CURRENT_PROFILE_TEXT_BLOCK_GAP = 4.0F;
   private static final float CURRENT_NICKNAME_ELLIPSIS_FONT_SIZE = 15.0F;
   private static final float CURRENT_NICKNAME_RIGHT_INSET = 16.0F;
   private static final int CURRENT_NICKNAME_COLOR = -788742;
   private static final String CURRENT_PROFILE_LABEL = "Текущий профиль";
   private static final float CURRENT_PROFILE_LABEL_TOP_GAP = 4.0F;
   private static final int CURRENT_PROFILE_LABEL_COLOR = -6116424;
   private static final float NEW_NICKNAME_PANEL_Y = 306.0F;
   private static final String NEW_ACCOUNT_PANEL_LABEL = "НОВЫЙ АККАУНТ";
   private static final float NEW_NICKNAME_HEADING_LEFT_INSET = 14.0F;
   private static final float NEW_NICKNAME_HEADING_TOP_GAP = 18.0F;
   private static final float NEW_NICKNAME_HEADING_FONT_SIZE = 9.5F;
   private static final int NEW_NICKNAME_HEADING_COLOR = -6116424;
   private static final float NEW_NICKNAME_PANEL_RADIUS = 14.0F;
   private static final float NEW_NICKNAME_PANEL_FILL_OPACITY = 0.12F;
   private static final int NEW_NICKNAME_PANEL_OUTLINE_COLOR = 318767103;
   private static final float NEW_NICKNAME_SEPARATOR_LEFT_INSET = 14.0F;
   private static final float NEW_NICKNAME_SEPARATOR_WIDTH_INSET = 14.0F;
   private static final float ADD_DISABLED_OPACITY = 0.3F;
   private static final float ADD_PRESSED_OPACITY = 0.45F;
   private static final float ADD_IDLE_OPACITY = 0.8F;
   private static final float ADD_BUTTON_FONT_SIZE = 12.5F;
   private static final String ADD_ACCOUNT_LABEL = "Добавить";
   private static final float ADD_TEXT_LEFT_INSET = 14.0F;
   private static final int ADD_BUTTON_TEXT_COLOR = -8210689;
   private static final float RANDOM_NICKNAME_HOVER_TARGET = 0.35F;
   private static final float RANDOM_NICKNAME_HOVER_VISIBILITY_EPSILON = 0.01F;
   private static final float RANDOM_NICKNAME_HOVER_BOTTOM_RADIUS = 14.0F;
   private static final int RANDOM_NICKNAME_HOVER_COLOR = 536870911;
   private static final float RANDOM_NICKNAME_FONT_SIZE = 12.5F;
   private static final float RANDOM_NICKNAME_ICON_SIZE = 16.0F;
   private static final float RANDOM_NICKNAME_ICON_LEFT_INSET = 14.0F;
   private static final int RANDOM_NICKNAME_ICON_COLOR = -8210689;
   private static final String RANDOM_NICKNAME_LABEL = "Случайный ник";
   private static final float RANDOM_NICKNAME_TEXT_ICON_LEFT_INSET = 14.0F;
   private static final float RANDOM_NICKNAME_ICON_TEXT_GAP = 10.0F;
   private static final int RANDOM_NICKNAME_TEXT_COLOR = -8210689;
   private static final float SAVED_NICKNAME_HEADING_LEFT_INSET = 14.0F;
   private static final float SAVED_NICKNAME_HEADING_TOP_GAP = 18.0F;
   private static final float SAVED_NICKNAME_HEADING_FONT_SIZE = 9.5F;
   private static final int SAVED_NICKNAME_HEADING_COLOR = -6116424;
   private static final float NICKNAME_LIST_PANEL_RADIUS = 14.0F;
   private static final float NICKNAME_LIST_PANEL_FILL_OPACITY = 0.12F;
   private static final int NICKNAME_LIST_PANEL_OUTLINE_COLOR = 318767103;
   private static final float EMPTY_NICKNAME_LIST_FONT_SIZE = 11.5F;
   private static final String EMPTY_NICKNAME_LIST_LABEL = "Пока пусто — впиши ник выше";
   private static final int EMPTY_NICKNAME_LIST_COLOR = -3551014;
   private static final float SCROLL_SNAP_EPSILON = 0.05F;
   private static final float LIST_SCROLL_FADE_HEIGHT = 18.0F;
   private static final float LIST_CLIP_LEFT_EXTENSION = 20.0F;
   private static final float LIST_CLIP_RIGHT_EXTENSION = 20.0F;
   private static final float TOP_SCROLL_FADE_EPSILON = 0.5F;
   private static final float BOTTOM_SCROLL_FADE_EPSILON = 0.5F;
   private static final float HIGHLIGHT_SPRING_RESET_OPACITY = 0.05F;
   private static final float HIGHLIGHT_VISIBILITY_EPSILON = 0.01F;
   private static final float HIGHLIGHT_TOP_EDGE_EPSILON = 0.5F;
   private static final float HIGHLIGHT_BOTTOM_EDGE_EPSILON = 0.5F;
   private static final int NICKNAME_HIGHLIGHT_COLOR = 352321535;
   private static final float NICKNAME_HEAD_SIZE = 28.0F;
   private static final float NICKNAME_HEAD_LEFT_INSET = 14.0F;
   private static final float NICKNAME_HEAD_RADIUS_RATIO = 0.24F;
   private static final float NICKNAME_TEXT_HEAD_LEFT_INSET = 14.0F;
   private static final float NICKNAME_HEAD_TEXT_GAP = 12.0F;
   private static final float NICKNAME_ROW_FONT_SIZE = 12.5F;
   private static final float NICKNAME_ROW_ELLIPSIS_FONT_SIZE = 12.5F;
   private static final float NICKNAME_ROW_RESERVED_WIDTH = 130.0F;
   private static final int NICKNAME_ROW_TEXT_COLOR = -788742;
   private static final float ACTIVE_PROFILE_STATUS_VISIBILITY_EPSILON = 0.01F;
   private static final float ACTIVE_PROFILE_STATUS_FONT_SIZE = 11.0F;
   private static final float ACTIVE_PROFILE_STATUS_RIGHT_INSET = 16.0F;
   private static final String CURRENT_ROW_STATUS_LABEL = "В игре";
   private static final float ACTIVE_PROFILE_CHECK_ICON_SIZE = 14.0F;
   private static final float ACTIVE_PROFILE_CHECK_TEXT_GAP = 6.0F;
   private static final int ACTIVE_PROFILE_CHECK_COLOR = -13577896;
   private static final String ACTIVE_PROFILE_STATUS_LABEL = "В игре";
   private static final int ACTIVE_PROFILE_STATUS_COLOR = -13577896;
   private static final float DELETE_OVERLAY_RIGHT_INSET = 12.0F;
   private static final long SCROLLBAR_HIDE_DELAY_MILLIS = 700L;
   private static final float SCROLLBAR_VISIBILITY_EPSILON = 0.01F;
   private static final int SCROLLBAR_COLOR = 1946157055;
   private static final long CLEAR_CONFIRM_DRAW_WINDOW_MILLIS = 3000L;
   private static final float CLEAR_LIST_HOVER_TARGET = 0.35F;
   private static final float CLEAR_LIST_PANEL_RADIUS = 14.0F;
   private static final float CLEAR_LIST_PANEL_FILL_OPACITY = 0.12F;
   private static final int CLEAR_LIST_PANEL_OUTLINE_COLOR = 318767103;
   private static final float CLEAR_CONFIRM_PROGRESS_DURATION_MILLIS = 3000.0F;
   private static final int CLEAR_CONFIRMATION_FILL_COLOR = 654263610;
   private static final float CLEAR_COUNTDOWN_LEFT_INSET = 14.0F;
   private static final float CLEAR_COUNTDOWN_BOTTOM_INSET = 3.0F;
   private static final float CLEAR_COUNTDOWN_HORIZONTAL_INSETS = 28.0F;
   private static final int CLEAR_COUNTDOWN_COLOR = -2130754246;
   private static final float CLEAR_LIST_HOVER_VISIBILITY_EPSILON = 0.01F;
   private static final int CLEAR_LIST_HOVER_COLOR = 536870911;
   private static final String CLEAR_LIST_CONFIRM_LABEL = "Нажми ещё раз, чтобы удалить все";
   private static final String CLEAR_LIST_LABEL = "Очистить список";
   private static final float CLEAR_LIST_FONT_SIZE = 12.5F;
   private static final int CLEAR_LIST_TEXT_COLOR = -47814;
   private static final float ADD_BUTTON_CLICK_Y = 306.0F;
   private static final float RANDOM_NICKNAME_CLICK_PANEL_Y = 306.0F;
   private static final long CLEAR_CONFIRM_INPUT_WINDOW_MILLIS = 3000L;
   private static final float SCROLLBAR_HITBOX_HORIZONTAL_PADDING = 4.0F;

   @Override
   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if ((key == 257 || key == 335) && this.nicknameInput.isFocused()) {
         this.addNickname();
         return true;
      } else {
         return super.keyPressed(key, scanCode, modifiers);
      }
   }

   @Override
   protected void buildContent() {
      this.rowHeight = this.scaledPixels(NICKNAME_ROW_HEIGHT);
      this.listY = this.scaledPixels(NICKNAME_LIST_Y);
      int bottomInset = this.scaledPixels(NICKNAME_LIST_BOTTOM_MARGIN);
      this.visibleRowCapacity = Math.max(1, (this.height - this.listY - bottomInset) / this.rowHeight);
      this.nicknameInput = new sg.UiEditBox(
            this.contentX + this.scaledPixels(NICKNAME_INPUT_LEFT_INSET),
            this.scaledPixels(NICKNAME_INPUT_Y),
            this.contentWidth - this.scaledPixels(NICKNAME_INPUT_WIDTH_INSET),
            this.rowHeight,
            Component.literal(USERNAME_INPUT_LABEL),
            null
         )
         .placeholder(USERNAME_INPUT_HINT)
         .backgroundless()
         .textSize(NICKNAME_INPUT_FONT_SIZE * this.scale);
      this.addRenderableWidget(this.nicknameInput);
   }

   private int clearButtonY() {
      return this.listY + this.visibleRowCount() * this.rowHeight + this.scaledPixels(CLEAR_PANEL_TOP_GAP);
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == 0 && this.draggingScrollbar) {
         this.draggingScrollbar = false;
         this.scrollbarLastShownMillis = Util.getMillis();
         return true;
      } else {
         return super.mouseReleased(mouseX, mouseY, button);
      }
   }

   private int hoveredNicknameIndex(int mouseX, int mouseY) {
      if (mouseX >= this.contentX && mouseX < this.contentX + this.contentWidth && mouseY >= this.listY) {
         int viewportRowIndex = (mouseY - this.listY) / this.rowHeight;
         if (viewportRowIndex >= this.visibleRowCount()) {
            return -1;
         }

         int nicknameIndex = (int)(((float)mouseY - this.listY + this.scrollPosition) / this.rowHeight);
         return nicknameIndex < sg.OfflineNicknames.count() ? nicknameIndex : -1;
      } else {
         return -1;
      }
   }

   @Override
   protected String description() {
      return DESCRIPTION_LABEL;
   }

   private float addButtonX() {
      return this.contentX + this.contentWidth - this.addButtonWidth();
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
      this.scrollByRows((double)verticalScroll, sg.OfflineNicknames.count() * this.rowHeight, this.visibleRowCapacity * this.rowHeight, this.rowHeight);
      this.scrollbarLastShownMillis = Util.getMillis();
      return true;
   }

   private int visibleRowCount() {
      return Math.min(this.visibleRowCapacity, Math.max(1, sg.OfflineNicknames.count()));
   }

   @Override
   protected String heading() {
      return HEADING_LABEL;
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         int deleteClickResult = this.rowDeleteOverlay.click(mouseX, mouseY);
         if (deleteClickResult == 2) {
            sg.OfflineNicknames.remove(this.rowDeleteOverlay.displayedItemId());
            this.scrollOffset = Mth.clamp(this.scrollOffset, 0, Math.max(0, (sg.OfflineNicknames.count() - this.visibleRowCapacity) * this.rowHeight));
            return true;
         }

         if (deleteClickResult == 1) {
            return true;
         }

         if (this.hitTest(mouseX, mouseY, this.addButtonX(), this.scaledPixels(ADD_BUTTON_CLICK_Y), this.addButtonWidth(), this.rowHeight)) {
            this.addNickname();
            return true;
         }

         if (this.hitTest(mouseX, mouseY, this.contentX, this.scaledPixels(RANDOM_NICKNAME_CLICK_PANEL_Y) + this.rowHeight, this.contentWidth, this.rowHeight)) {
            this.nicknameInput.setValue(sg.OfflineNicknames.generateUnused());
            this.setFocused(this.nicknameInput);
            return true;
         }

         if (sg.OfflineNicknames.count() > 0 && this.hitTest(mouseX, mouseY, this.contentX, this.clearButtonY(), this.contentWidth, this.rowHeight)) {
            long nowMillis = Util.getMillis();
            if (this.clearConfirmationStartedMillis != 0L && nowMillis - this.clearConfirmationStartedMillis < CLEAR_CONFIRM_INPUT_WINDOW_MILLIS) {
               sg.OfflineNicknames.reset();
               this.clearConfirmationStartedMillis = 0L;
               this.scrollOffset = 0;
            } else {
               this.clearConfirmationStartedMillis = nowMillis;
            }

            return true;
         }

         if (sg.OfflineNicknames.count() > this.visibleRowCount()) {
            sg.OfflineAccountScreen.ScrollThumb thumb = this.scrollThumb();
            float hitPadding = SCROLLBAR_HITBOX_HORIZONTAL_PADDING * this.scale;
            if (this.hitTest(
               mouseX,
               mouseY,
               thumb.x() - hitPadding,
               thumb.y(),
               thumb.width() + hitPadding * 2.0F,
               thumb.height()
            )) {
               this.draggingScrollbar = true;
               this.dragStartMouseY = (float)mouseY;
               this.dragStartScroll = this.scrollOffset;
               this.scrollbarLastShownMillis = Util.getMillis();
               return true;
            }
         }
      }

      if (super.mouseClicked(mouseX, mouseY, button)) {
         return true;
      }

      int integerMouseX = (int)mouseX;
      int integerMouseY = (int)mouseY;
      int clickedNicknameIndex = this.hoveredNicknameIndex(integerMouseX, integerMouseY);
      if (clickedNicknameIndex < 0) {
         return false;
      }

      sg.OfflineNicknames.select(sg.OfflineNicknames.list().get(clickedNicknameIndex));
      return true;
   }

   private void drawCurrentProfile(int index) {
      float reveal = this.revealProgress(index);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(reveal));
      float panelX = this.contentX + this.contentXOffset(reveal);
      float panelY = this.scaledPixels(CURRENT_PROFILE_PANEL_Y);
      float panelHeight = this.scaledPixels(CURRENT_PROFILE_PANEL_HEIGHT);
      sg.CornerRadii panelRadii = sg.CornerRadii.all(CURRENT_PROFILE_PANEL_RADIUS * this.scale);
      sg.UiRenderer.drawPanel(
         panelX,
         panelY,
         this.contentWidth,
         panelHeight,
         panelRadii,
         reveal,
         CURRENT_PROFILE_PANEL_FILL_OPACITY,
         CURRENT_PROFILE_PANEL_OUTLINE_COLOR
      );
      String currentNickname = sg.OfflineNicknames.getCurrent();
      float headSize = CURRENT_PROFILE_HEAD_SIZE * this.scale;
      float profileProgress = this.currentProfileTransition.updateText(currentNickname);
      float headX = panelX + CURRENT_HEAD_LEFT_INSET * this.scale;
      float headY = panelY + (panelHeight - headSize) / 2.0F;
      float headRadius = headSize * CURRENT_HEAD_RADIUS_RATIO;
      if (this.currentProfileTransition.isTransitioning()) {
         float previousHeadSize = headSize * (1.0F - PREVIOUS_HEAD_SHRINK_RANGE * profileProgress);
         sg.OfflinePlayerHeadRenderer.draw(
            this.currentProfileTransition.getPreviousText(),
            headX + (headSize - previousHeadSize) / 2.0F,
            headY + (headSize - previousHeadSize) / 2.0F,
            previousHeadSize,
            headRadius * previousHeadSize / headSize,
            reveal * (1.0F - profileProgress)
         );
      }

      float currentHeadSize = headSize * (CURRENT_HEAD_INITIAL_SCALE + CURRENT_HEAD_GROWTH_RANGE * profileProgress);
      sg.OfflinePlayerHeadRenderer.draw(
         currentNickname,
         headX + (headSize - currentHeadSize) / 2.0F,
         headY + (headSize - currentHeadSize) / 2.0F,
         currentHeadSize,
         headRadius * currentHeadSize / headSize,
         reveal * profileProgress
      );
      float textX = headX + headSize + CURRENT_HEAD_TEXT_GAP * this.scale;
      float nicknameFontSize = CURRENT_NICKNAME_FONT_SIZE * this.scale;
      float profileFontSize = CURRENT_PROFILE_LABEL_FONT_SIZE * this.scale;
      float textHeight = nicknameFontSize + CURRENT_PROFILE_TEXT_BLOCK_GAP * this.scale + profileFontSize;
      float textY = panelY + (panelHeight - textHeight) / 2.0F;
      this.currentNicknameTransition
         .render(
            this.ellipsize(
               currentNickname, CURRENT_NICKNAME_ELLIPSIS_FONT_SIZE, this.contentWidth - (textX - panelX) - CURRENT_NICKNAME_RIGHT_INSET * this.scale
            ),
            textX,
            textY,
            nicknameFontSize,
            sg.UiStyleMath.scaleAlpha(CURRENT_NICKNAME_COLOR, reveal),
            0
         );
      sg.UiRenderer.drawText(
         CURRENT_PROFILE_LABEL,
         textX,
         textY + nicknameFontSize + CURRENT_PROFILE_LABEL_TOP_GAP * this.scale,
         profileFontSize,
         sg.UiStyleMath.scaleAlpha(CURRENT_PROFILE_LABEL_COLOR, reveal)
      );
      sg.UiRenderer.setImageBlur(0.0F);
   }

   private void drawSeparator(float x, float y, float width, float alpha) {
      sg.UiRenderer.drawRoundedRect(
         x,
         y - Math.max(SEPARATOR_MIN_Y_OFFSET, this.scale * SEPARATOR_SCALED_Y_OFFSET),
         width,
         Math.max(SEPARATOR_MIN_THICKNESS, this.scale * SEPARATOR_SCALED_THICKNESS),
         sg.CornerRadii.zero(),
         sg.UiStyleMath.scaleAlpha(SEPARATOR_COLOR, alpha)
      );
   }

   @Override
   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double deltaX, double deltaY
   ) {
      if (this.draggingScrollbar) {
         sg.OfflineAccountScreen.ScrollThumb thumb = this.scrollThumb();
         int nicknameCount = sg.OfflineNicknames.count();
         int visibleRows = this.visibleRowCount();
         float maxScroll = Math.max(0.0F, (nicknameCount - visibleRows) * this.rowHeight);
         float thumbTravelHeight = Math.max(1.0F, thumb.track() - thumb.height());
         float dragScrollDelta = (float)(mouseY - this.dragStartMouseY) * (maxScroll / thumbTravelHeight);
         this.scrollOffset = Mth.clamp(Math.round(this.dragStartScroll + dragScrollDelta), 0, (int)maxScroll);
         this.scrollbarLastShownMillis = Util.getMillis();
         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
      }
   }

   private void drawNicknameList(int mouseX, int mouseY, float deltaSeconds, long nowMillis) {
      List<String> nicknames = sg.OfflineNicknames.list();
      float reveal = this.revealProgress(6);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(reveal));
      float panelX = this.contentX + this.contentXOffset(reveal);
      sg.UiRenderer.drawText(
         "СОХРАНЁННЫЕ  ·  " + nicknames.size(),
         panelX + SAVED_NICKNAME_HEADING_LEFT_INSET * this.scale,
         this.listY - SAVED_NICKNAME_HEADING_TOP_GAP * this.scale,
         SAVED_NICKNAME_HEADING_FONT_SIZE * this.scale,
         sg.UiStyleMath.scaleAlpha(SAVED_NICKNAME_HEADING_COLOR, reveal)
      );
      int visibleRows = this.visibleRowCount();
      float viewportHeight = visibleRows * this.rowHeight;
      float panelRadius = NICKNAME_LIST_PANEL_RADIUS * this.scale;
      sg.UiRenderer.drawPanel(
         panelX,
         this.listY,
         this.contentWidth,
         viewportHeight,
         sg.CornerRadii.all(panelRadius),
         reveal,
         NICKNAME_LIST_PANEL_FILL_OPACITY,
         NICKNAME_LIST_PANEL_OUTLINE_COLOR
      );
      if (nicknames.isEmpty()) {
         float emptyFontSize = EMPTY_NICKNAME_LIST_FONT_SIZE * this.scale;
         sg.UiRenderer.drawCenteredText(
            EMPTY_NICKNAME_LIST_LABEL,
            panelX + this.contentWidth / 2.0F,
            this.listY + (this.rowHeight - emptyFontSize) / 2.0F,
            emptyFontSize,
            sg.UiStyleMath.scaleAlpha(EMPTY_NICKNAME_LIST_COLOR, reveal)
         );
      } else {
         this.scrollPosition = this.scrollSpring.update(this.scrollOffset);
         if (Math.abs(this.scrollOffset - this.scrollPosition) < SCROLL_SNAP_EPSILON) {
            this.scrollPosition = this.scrollOffset;
         }

         if (this.draggingScrollbar) {
            this.scrollPosition = this.scrollOffset;
            this.scrollSpring.resetAndGet(this.scrollPosition);
         }

         int firstVisibleIndex = (int)(this.scrollPosition / this.rowHeight);
         int hoveredIndex = this.hoveredNicknameIndex(mouseX, mouseY);
         String deleteItemId = this.rowDeleteOverlay
            .updateHoveredItem(hoveredIndex >= 0 ? nicknames.get(hoveredIndex) : null);
         int currentIndex = nicknames.indexOf(sg.OfflineNicknames.getCurrent());
         float edgeFadeDistance = LIST_SCROLL_FADE_HEIGHT * this.scale;
         float maxScroll = (nicknames.size() - visibleRows) * this.rowHeight;
         sg.UiRenderer.setClip(
            super.graphics,
            panelX - this.scaledPixels(LIST_CLIP_LEFT_EXTENSION),
            this.listY,
            panelX + this.contentWidth + this.scaledPixels(LIST_CLIP_RIGHT_EXTENSION),
            this.listY + viewportHeight,
            this.scrollPosition > TOP_SCROLL_FADE_EPSILON ? edgeFadeDistance : 0.0F,
            this.scrollPosition < maxScroll - BOTTOM_SCROLL_FADE_EPSILON ? edgeFadeDistance : 0.0F
         );
         float hoverVisibility = Mth.clamp(this.highlightVisibilitySpring.update(hoveredIndex >= 0 ? 1.0F : 0.0F), 0.0F, 1.0F);
         if (hoveredIndex >= 0) {
            this.animatedHighlightIndex = !(this.animatedHighlightIndex < 0.0F) && !(hoverVisibility < HIGHLIGHT_SPRING_RESET_OPACITY)
               ? this.highlightPositionSpring.update(hoveredIndex)
               : this.highlightPositionSpring.resetAndGet(hoveredIndex);
         }

         if (hoverVisibility > HIGHLIGHT_VISIBILITY_EPSILON && this.animatedHighlightIndex >= 0.0F) {
            float highlightY = this.listY + this.animatedHighlightIndex * this.rowHeight - this.scrollPosition;
            float topRadius = highlightY < this.listY + HIGHLIGHT_TOP_EDGE_EPSILON ? panelRadius : 0.0F;
            float bottomRadius = highlightY + this.rowHeight > this.listY + viewportHeight - HIGHLIGHT_BOTTOM_EDGE_EPSILON
               ? panelRadius
               : 0.0F;
            sg.UiRenderer.drawRoundedRect(
               panelX,
               highlightY,
               this.contentWidth,
               this.rowHeight,
               sg.CornerRadii.of(
                  bottomRadius, topRadius, bottomRadius, topRadius
               ),
               sg.UiStyleMath.scaleAlpha(NICKNAME_HIGHLIGHT_COLOR, reveal * hoverVisibility)
            );
         }

         for (int visibleRowOffset = 0; visibleRowOffset <= visibleRows; visibleRowOffset++) {
            int nicknameIndex = firstVisibleIndex + visibleRowOffset;
            if (nicknameIndex >= nicknames.size()) {
               break;
            }

            String nickname = nicknames.get(nicknameIndex);
            float rowReveal = this.revealProgress(7 + Math.min(visibleRowOffset, 8)) * reveal;
            float rowX = this.contentX + this.contentXOffset(rowReveal);
            float animatedRowIndex = this.rowPositionSprings
               .computeIfAbsent(
                  nickname, nicknameKey -> new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE, nicknameIndex)
               )
               .update(nicknameIndex);
            float rowY = this.listY + animatedRowIndex * this.rowHeight - this.scrollPosition;
            float headSize = NICKNAME_HEAD_SIZE * this.scale;
            sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(rowReveal));
            sg.OfflinePlayerHeadRenderer.draw(
               nickname,
               rowX + NICKNAME_HEAD_LEFT_INSET * this.scale,
               rowY + (this.rowHeight - headSize) / 2.0F,
               headSize,
               headSize * NICKNAME_HEAD_RADIUS_RATIO,
               rowReveal
            );
            float textX = rowX + NICKNAME_TEXT_HEAD_LEFT_INSET * this.scale + headSize + NICKNAME_HEAD_TEXT_GAP * this.scale;
            float nameFontSize = NICKNAME_ROW_FONT_SIZE * this.scale;
            boolean current = nicknameIndex == currentIndex;
            sg.UiRenderer.drawText(
               this.ellipsize(nickname, NICKNAME_ROW_ELLIPSIS_FONT_SIZE, this.contentWidth - NICKNAME_ROW_RESERVED_WIDTH * this.scale),
               textX,
               rowY + (this.rowHeight - nameFontSize) / 2.0F,
               nameFontSize,
               sg.UiStyleMath.scaleAlpha(NICKNAME_ROW_TEXT_COLOR, rowReveal)
            );
            float activeProgress = Math.max(
               0.0F,
               Math.min(
                  1.0F,
                  this.activeNicknameSprings
                     .computeIfAbsent(
                        nickname,
                        nicknameKey -> new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, current ? 1.0F : 0.0F)
                     )
                     .update(current ? 1.0F : 0.0F)
               )
            );
            if (activeProgress > ACTIVE_PROFILE_STATUS_VISIBILITY_EPSILON) {
               float statusFontSize = ACTIVE_PROFILE_STATUS_FONT_SIZE * this.scale;
               float statusAlpha = (1.0F - this.rowDeleteOverlay.visibilityForItem(nickname)) * activeProgress;
               float statusX = rowX
                  + this.contentWidth
                  - ACTIVE_PROFILE_STATUS_RIGHT_INSET * this.scale
                  - sg.UiRenderer.textWidth(CURRENT_ROW_STATUS_LABEL, statusFontSize);
               float statusIconSize = ACTIVE_PROFILE_CHECK_ICON_SIZE * this.scale;
               sg.UiIcon.DONE
                  .drawGlyph(
                     statusX - statusIconSize - ACTIVE_PROFILE_CHECK_TEXT_GAP * this.scale,
                     rowY + (this.rowHeight - statusIconSize) / 2.0F,
                     statusIconSize,
                     sg.UiStyleMath.scaleAlpha(ACTIVE_PROFILE_CHECK_COLOR, rowReveal * statusAlpha)
                  );
               sg.UiRenderer.drawText(
                  ACTIVE_PROFILE_STATUS_LABEL,
                  statusX,
                  rowY + (this.rowHeight - statusFontSize) / 2.0F,
                  statusFontSize,
                  sg.UiStyleMath.scaleAlpha(ACTIVE_PROFILE_STATUS_COLOR, rowReveal * statusAlpha)
               );
            }

            sg.UiRenderer.setImageBlur(0.0F);
            if (nicknameIndex < nicknames.size() - 1) {
               this.drawSeparator(
                  textX,
                  rowY + this.rowHeight,
                  rowX + this.contentWidth - textX,
                  rowReveal
               );
            }
         }

         int deleteItemIndex = nicknames.indexOf(deleteItemId);
         if (deleteItemIndex >= 0) {
            this.rowDeleteOverlay
               .render(
                  panelX + this.contentWidth - DELETE_OVERLAY_RIGHT_INSET * this.scale,
                  this.listY + deleteItemIndex * this.rowHeight - this.scrollPosition,
                  this.rowHeight,
                  reveal,
                  mouseX,
                  mouseY
               );
         }

         sg.UiRenderer.clearClip(super.graphics);
         int nicknameCount = nicknames.size();
         if (nicknameCount > visibleRows) {
            boolean listHovered = this.hitTest(
                  mouseX, mouseY, this.contentX, this.listY, this.contentWidth, viewportHeight
               )
               || this.draggingScrollbar;
            long scrollbarIdleMillis = nowMillis - this.scrollbarLastShownMillis;
            float scrollbarVisibilityTarget = !listHovered && scrollbarIdleMillis >= SCROLLBAR_HIDE_DELAY_MILLIS ? 0.0F : 1.0F;
            this.scrollbarOpacity = this.scrollbarVisibilitySpring.update(scrollbarVisibilityTarget);
            if (this.scrollbarOpacity > SCROLLBAR_VISIBILITY_EPSILON) {
               sg.OfflineAccountScreen.ScrollThumb thumb = this.scrollThumb();
               sg.UiRenderer.drawRoundedRect(
                  thumb.x(),
                  thumb.y(),
                  thumb.width(),
                  thumb.height(),
                  sg.CornerRadii.all(thumb.width() / 2.0F),
                  sg.UiStyleMath.scaleAlpha(SCROLLBAR_COLOR, reveal * this.scrollbarOpacity)
               );
            }
         }
      }
   }

   private void drawNewNicknamePanel(int mouseX, int mouseY, float deltaSeconds, boolean leftButtonDown) {
      float reveal = this.revealProgress(5);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(reveal));
      float panelX = this.contentX + this.contentXOffset(reveal);
      float panelY = this.scaledPixels(NEW_NICKNAME_PANEL_Y);
      float rowHeight = this.rowHeight;
      sg.UiRenderer.drawText(
         NEW_ACCOUNT_PANEL_LABEL,
         panelX + NEW_NICKNAME_HEADING_LEFT_INSET * this.scale,
         panelY - NEW_NICKNAME_HEADING_TOP_GAP * this.scale,
         NEW_NICKNAME_HEADING_FONT_SIZE * this.scale,
         sg.UiStyleMath.scaleAlpha(NEW_NICKNAME_HEADING_COLOR, reveal)
      );
      sg.CornerRadii panelRadii = sg.CornerRadii.all(NEW_NICKNAME_PANEL_RADIUS * this.scale);
      sg.UiRenderer.drawPanel(
         panelX,
         panelY,
         this.contentWidth,
         rowHeight * 2.0F,
         panelRadii,
         reveal,
         NEW_NICKNAME_PANEL_FILL_OPACITY,
         NEW_NICKNAME_PANEL_OUTLINE_COLOR
      );
      this.drawSeparator(
         panelX + NEW_NICKNAME_SEPARATOR_LEFT_INSET * this.scale, panelY + rowHeight, this.contentWidth - NEW_NICKNAME_SEPARATOR_WIDTH_INSET * this.scale, reveal
      );
      float addWidth = this.addButtonWidth();
      boolean addHovered = this.hitTest(
         mouseX, mouseY, this.addButtonX(), panelY, addWidth, rowHeight
      );
      boolean nicknameValid = sg.OfflineNicknames.isValid(this.nicknameInput.getValue());
      float addOpacityTarget = !nicknameValid ? ADD_DISABLED_OPACITY : (addHovered ? (leftButtonDown ? ADD_PRESSED_OPACITY : 1.0F) : ADD_IDLE_OPACITY);
      this.addOpacity = this.addOpacitySpring.update(addOpacityTarget);
      float addFontSize = ADD_BUTTON_FONT_SIZE * this.scale;
      sg.UiRenderer.drawText(
         ADD_ACCOUNT_LABEL,
         panelX + this.contentWidth - addWidth + ADD_TEXT_LEFT_INSET * this.scale,
         panelY + (rowHeight - addFontSize) / 2.0F,
         addFontSize,
         sg.UiStyleMath.scaleAlpha(ADD_BUTTON_TEXT_COLOR, reveal * this.addOpacity)
      );
      float randomRowY = panelY + rowHeight;
      boolean randomHovered = this.hitTest(
         mouseX, mouseY, this.contentX, randomRowY, this.contentWidth, rowHeight
      );
      this.randomHoverProgress = this.randomHoverSpring.update(randomHovered ? (leftButtonDown ? 1.0F : RANDOM_NICKNAME_HOVER_TARGET) : 0.0F);
      if (this.randomHoverProgress > RANDOM_NICKNAME_HOVER_VISIBILITY_EPSILON) {
         float randomRadius = RANDOM_NICKNAME_HOVER_BOTTOM_RADIUS * this.scale;
         sg.UiRenderer.drawRoundedRect(
            panelX,
            randomRowY,
            this.contentWidth,
            rowHeight,
            sg.CornerRadii.of(randomRadius, 0.0F, randomRadius, 0.0F),
            sg.UiStyleMath.scaleAlpha(RANDOM_NICKNAME_HOVER_COLOR, reveal * this.randomHoverProgress)
         );
      }

      float randomFontSize = RANDOM_NICKNAME_FONT_SIZE * this.scale;
      float randomIconSize = RANDOM_NICKNAME_ICON_SIZE * this.scale;
      sg.UiIcon.SPARKLES
         .drawGlyph(
            panelX + RANDOM_NICKNAME_ICON_LEFT_INSET * this.scale,
            randomRowY + (rowHeight - randomIconSize) / 2.0F,
            randomIconSize,
            sg.UiStyleMath.scaleAlpha(RANDOM_NICKNAME_ICON_COLOR, reveal)
         );
      sg.UiRenderer.drawText(
         RANDOM_NICKNAME_LABEL,
         panelX + RANDOM_NICKNAME_TEXT_ICON_LEFT_INSET * this.scale + randomIconSize + RANDOM_NICKNAME_ICON_TEXT_GAP * this.scale,
         randomRowY + (rowHeight - randomFontSize) / 2.0F,
         randomFontSize,
         sg.UiStyleMath.scaleAlpha(RANDOM_NICKNAME_TEXT_COLOR, reveal)
      );
   }

   private void drawClearListPanel(
      int mouseX, int mouseY, float deltaSeconds, boolean leftButtonDown, long nowMillis
   ) {
      if (sg.OfflineNicknames.count() != 0) {
         float reveal = this.revealProgress(9);
         sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(reveal));
         float panelX = this.contentX + this.contentXOffset(reveal);
         float panelY = this.clearButtonY();
         float rowHeight = this.rowHeight;
         boolean confirmationActive = this.clearConfirmationStartedMillis != 0L && nowMillis - this.clearConfirmationStartedMillis < CLEAR_CONFIRM_DRAW_WINDOW_MILLIS;
         boolean hovered = this.hitTest(
            mouseX, mouseY, this.contentX, panelY, this.contentWidth, rowHeight
         );
         this.clearHoverProgress = this.clearHoverSpring.update(hovered ? (leftButtonDown ? 1.0F : CLEAR_LIST_HOVER_TARGET) : 0.0F);
         sg.CornerRadii panelRadii = sg.CornerRadii.all(CLEAR_LIST_PANEL_RADIUS * this.scale);
         sg.UiRenderer.drawPanel(
            panelX,
            panelY,
            this.contentWidth,
            rowHeight,
            panelRadii,
            reveal,
            CLEAR_LIST_PANEL_FILL_OPACITY,
            CLEAR_LIST_PANEL_OUTLINE_COLOR
         );
         if (confirmationActive) {
            float confirmationRemaining = 1.0F - (float)(nowMillis - this.clearConfirmationStartedMillis) / CLEAR_CONFIRM_PROGRESS_DURATION_MILLIS;
            sg.UiRenderer.drawRoundedRect(
               panelX,
               panelY,
               this.contentWidth,
               rowHeight,
               panelRadii,
               sg.UiStyleMath.scaleAlpha(CLEAR_CONFIRMATION_FILL_COLOR, reveal)
            );
            sg.UiRenderer.drawRoundedRect(
               panelX + CLEAR_COUNTDOWN_LEFT_INSET * this.scale,
               panelY + rowHeight - CLEAR_COUNTDOWN_BOTTOM_INSET * this.scale,
               (this.contentWidth - CLEAR_COUNTDOWN_HORIZONTAL_INSETS * this.scale) * confirmationRemaining,
               2.0F * this.scale,
               sg.CornerRadii.all(this.scale),
               sg.UiStyleMath.scaleAlpha(CLEAR_COUNTDOWN_COLOR, reveal)
            );
         }

         if (this.clearHoverProgress > CLEAR_LIST_HOVER_VISIBILITY_EPSILON) {
            sg.UiRenderer.drawRoundedRect(
               panelX,
               panelY,
               this.contentWidth,
               rowHeight,
               panelRadii,
               sg.UiStyleMath.scaleAlpha(CLEAR_LIST_HOVER_COLOR, reveal * this.clearHoverProgress)
            );
         }

         String label = confirmationActive ? CLEAR_LIST_CONFIRM_LABEL : CLEAR_LIST_LABEL;
         float fontSize = CLEAR_LIST_FONT_SIZE * this.scale;
         sg.UiRenderer.drawCenteredText(
            label,
            panelX + this.contentWidth / 2.0F,
            panelY + (rowHeight - fontSize) / 2.0F,
            fontSize,
            sg.UiStyleMath.scaleAlpha(CLEAR_LIST_TEXT_COLOR, reveal)
         );
      }
   }

   private sg.OfflineAccountScreen.ScrollThumb scrollThumb() {
      int nicknameCount = sg.OfflineNicknames.count();
      int visibleRows = this.visibleRowCount();
      float viewportHeight = visibleRows * this.rowHeight;
      float trackHeight = viewportHeight - SCROLLBAR_VERTICAL_INSETS * this.scale;
      float thumbHeight = Math.max(
         SCROLLBAR_MIN_THUMB_HEIGHT * this.scale,
         Math.min(trackHeight * SCROLLBAR_MAX_THUMB_TRACK_RATIO, trackHeight * visibleRows / nicknameCount)
      );
      float thumbOffset = (trackHeight - thumbHeight)
         * Mth.clamp(this.scrollPosition / Math.max(1, (nicknameCount - visibleRows) * this.rowHeight), 0.0F, 1.0F);
      float thumbWidth = SCROLLBAR_WIDTH * this.scale;
      float thumbX = this.contentX + this.contentWidth + SCROLLBAR_RIGHT_GAP * this.scale;
      float thumbY = this.listY + SCROLLBAR_TOP_INSET * this.scale + thumbOffset;
      return new sg.OfflineAccountScreen.ScrollThumb(
         thumbX, thumbY, thumbWidth, thumbHeight, trackHeight
      );
   }

   private float addButtonWidth() {
      return sg.UiRenderer.textWidth(INITIAL_ADD_BUTTON_LABEL, ADD_BUTTON_WIDTH_FONT_SIZE * this.scale) + ADD_BUTTON_HORIZONTAL_PADDING * this.scale;
   }

   private boolean hitTest(
      double mouseX,
      double mouseY,
      float x,
      float y,
      float width,
      float height
   ) {
      return mouseX >= x
         && mouseX < x + width
         && mouseY >= y
         && mouseY < y + height;
   }

   public OfflineAccountScreen(Screen parent) {
      super(parent, SCREEN_TITLE);
      this.animatedHighlightIndex = INITIAL_HIGHLIGHT_ABSENT_INDEX;
      this.rowDeleteOverlay = new sg.DeleteConfirmationControl();
      this.scrollSpring = new sg.UiMotion.Spring(sg.UiMotion.RESPONSIVE_CURVE, 0.0F);
      this.highlightPositionSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE, 0.0F);
      this.highlightVisibilitySpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
      this.scrollbarVisibilitySpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
      this.addOpacitySpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
      this.randomHoverSpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
      this.clearHoverSpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
      this.currentNicknameTransition = new sg.TextWipeTransition();
      this.currentProfileTransition = new sg.TextWipeTransition();
      this.activeNicknameSprings = new HashMap<>();
      this.rowPositionSprings = new HashMap<>();
   }

   @Override
   protected void drawContent(int mouseX, int mouseY) {
      long nowMillis = Util.getMillis();
      float deltaSeconds = this.lastFrameMillis == 0L ? 0.0F : Mth.clamp((float)(nowMillis - this.lastFrameMillis) / FRAME_DELTA_MILLIS_SCALE, 0.0F, MAX_FRAME_DELTA_SECONDS);
      this.lastFrameMillis = nowMillis;
      boolean leftButtonDown = GLFW.glfwGetMouseButton(this.minecraft.getWindow().getWindow(), 0) == 1;
      this.drawCurrentProfile(4);
      this.drawNewNicknamePanel(mouseX, mouseY, deltaSeconds, leftButtonDown);
      this.drawNicknameList(mouseX, mouseY, deltaSeconds, nowMillis);
      this.drawClearListPanel(mouseX, mouseY, deltaSeconds, leftButtonDown, nowMillis);
   }

   @Override
   protected String section() {
      return SECTION_LABEL;
   }

   private void addNickname() {
      if (sg.OfflineNicknames.addIfAbsent(this.nicknameInput.getValue())) {
         this.nicknameInput.setValue("");
      }
   }

   private record ScrollThumb(float x, float y, float width, float height, float track) {
   }
}
