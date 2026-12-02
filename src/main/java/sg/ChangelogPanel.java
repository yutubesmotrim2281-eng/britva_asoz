package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChangelogPanel {
   public static final float PANEL_WIDTH = 252.0F;
   public static final long ACKNOWLEDGEMENT_DELAY_MILLIS = 3000L;
   public static final String TITLE = "Что нового";
   public static final String ACKNOWLEDGEMENT_TEXT = "Понял";
   private static final float К_ = 7.0F;
   private static final float Км = 24.0F;
   private static final float КШ = 7.0F;
   private static final float Кд = 0.55F;
   private static final float floatValue33 = 8.0F;
   private static final float floatValue17 = 17.0F;
   private static final float floatValue7 = 5.6F;
   private static final float floatValue = 3.0F;
   private static final float floatValue39 = 7.0F;
   private static final float floatValue11 = 5.0F;
   private static final float floatValue28 = 5.0F;
   private static final float floatValue26 = 2.0F;
   private static final float floatValue30 = 12.0F;
   private static final float floatValue25 = 6.0F;
   private static final float floatValue20 = 17.0F;
   private static final float floatValue13 = 7.0F;
   private static final float floatValue34 = 6.2F;
   private static final float floatValue23 = 8.4F;
   private static final float floatValue5 = 7.0F;
   private static final float floatValue12 = 11.0F;
   private static final float floatValue2 = 6.0F;
   private static final float floatValue32 = 2.4F;
   private static final float floatValue19 = 2.4F;
   private static final float floatValue29 = 8.0F;
   private static final float floatValue22 = 4.0F;
   private static final float floatValue24 = 7.0F;
   private static final float floatValue40 = 40.0F;
   private static final float floatValue3 = 0.8F;
   private static final float floatValue21 = 0.95F;
   private static final float floatValue27 = 0.55F;
   private static final long йЙ = 420L;
   private static final long йн = 220L;
   private static final long йк = 700L;
   private static final long йр = 320L;
   private static final long йй = 280L;
   private static final float floatValue14 = 25.199999F;
   private final sg.ChangelogPanel.Notes notes;
   private final String versionSubtitle;
   private final List<sg.ChangelogPanel.Row> rows = new ArrayList<>();
   private boolean rowsPrepared;
   private float contentHeight;
   private String titleText;
   private String subtitleText;
   private long openedMillis;
   private long closingStartedMillis;
   private float closeStartProgress;
   private long buttonPulseMillis;
   private boolean buttonPressed;
   private final sg.SpringFloatAnimation scrollAnimation;
   private float targetScroll;
   private boolean draggingScrollbar;
   private float scrollbarGrabOffset;
   private final sg.SpringFloatAnimation closeHoverAnimation;
   private final sg.SpringFloatAnimation buttonHoverAnimation;
   private final sg.SpringFloatAnimation scrollbarHoverAnimation;
   private final sg.SpringFloatAnimation buttonPressAnimation;
   private final sg.SpringFloatAnimation buttonReadyAnimation;
   private float x;
   private float y;
   private float scale;
   private float height;
   private float listHeight;
   private boolean scrollbarVisible;
   private float scrollbarTrackY;
   private float scrollbarTrackHeight;
   private float scrollbarThumbY;
   private float scrollbarThumbHeight;
   private static final Pattern VERSION_HEADER_PATTERN = Pattern.compile(sg.ChangelogPanel.VERSION_HEADER_REGEX);
   private static final String[] BULLET_PREFIXES = new String[]{
      sg.ChangelogPanel.DASH_BULLET_PREFIX, sg.ChangelogPanel.ASTERISK_BULLET_PREFIX, sg.ChangelogPanel.DOT_BULLET_PREFIX, sg.ChangelogPanel.EM_DASH_BULLET_PREFIX, sg.ChangelogPanel.EN_DASH_BULLET_PREFIX
   };
   private static final String INITIAL_TITLE = "Что нового";
   private static final long INITIAL_OPENED_MILLIS = Long.MIN_VALUE;
   private static final long INITIAL_CLOSING_STARTED_MILLIS = Long.MIN_VALUE;
   private static final long INITIAL_BUTTON_PULSE_MILLIS = -4611686018427387904L;
   private static final float INITIAL_PANEL_HEIGHT = 100.0F;
   private static final float INITIAL_LIST_HEIGHT = 40.0F;
   private static final String LINE_SEPARATOR = "\n";
   private static final String BYTE_ORDER_MARK = "\ufeff";
   private static final String CARRIAGE_RETURN = "\r";
   private static final String TAB = "\t";
   private static final String TAB_EXPANSION = "    ";
   private static final String COMMENT_PREFIX = "//";
   private static final String GROUP_PREFIX = "#";
   private static final String GROUP_PREFIX_PATTERN = "^#+";
   private static final String DASH_BULLET = "-";
   private static final String ASTERISK_BULLET = "*";
   private static final String DOT_BULLET = "•";
   private static final String NEW_GROUP_PREFIX = "нов";
   private static final String ADDED_GROUP_PREFIX = "добав";
   private static final String FIXED_GROUP_PREFIX = "исправ";
   private static final String FIX_GROUP_PREFIX = "фикс";
   private static final String BUG_GROUP_PREFIX = "баг";
   private static final String IMPROVED_GROUP_PREFIX = "улучш";
   private static final String REFINED_GROUP_PREFIX = "доработ";
   private static final String CHANGED_GROUP_PREFIX = "измен";
   private static final String REWORKED_GROUP_PREFIX = "перераб";
   private static final String REDONE_GROUP_PREFIX = "переде";
   private static final String DELETED_GROUP_PREFIX = "удал";
   private static final String REMOVED_GROUP_PREFIX = "убра";
   private static final String HUD_RUSSIAN_GROUP_PREFIX = "худ";
   private static final String HUD_ENGLISH_GROUP_PREFIX = "hud";
   private static final String INTERFACE_GROUP_PREFIX = "интерфейс";
   private static final String NOTIFICATION_GROUP_PREFIX = "уведомл";
   private static final String BOT_GROUP_PREFIX = "бот";
   private static final String MULTIACCOUNT_GROUP_PREFIX = "мультиакк";
   private static final String COMBAT_GROUP_PREFIX = "бой";
   private static final String PVP_RUSSIAN_GROUP_PREFIX = "пвп";
   private static final String PVP_ENGLISH_GROUP_PREFIX = "pvp";
   private static final String AURA_GROUP_PREFIX = "аура";
   private static final String OPTIMIZATION_GROUP_PREFIX = "оптимиз";
   private static final String PERFORMANCE_GROUP_PREFIX = "производ";
   private static final String FPS_ENGLISH_GROUP_PREFIX = "fps";
   private static final String FPS_RUSSIAN_GROUP_PREFIX = "фпс";
   private static final String MODULE_GROUP_PREFIX = "модул";
   private static final String FUNCTION_GROUP_PREFIX = "функци";
   private static final long UNOPENED_MILLIS = Long.MIN_VALUE;
   private static final long NOT_CLOSING_MILLIS = Long.MIN_VALUE;
   private static final float REVEAL_DURATION_MILLIS = 420.0F;
   private static final float CLOSE_DURATION_MILLIS = 220.0F;
   private static final float MAXIMUM_DIM_ALPHA = 0.55F;
   private static final long UNSTARTED_ACKNOWLEDGEMENT_MILLIS = Long.MIN_VALUE;
   private static final float ACKNOWLEDGEMENT_PROGRESS_DURATION_MILLIS = 3000.0F;
   private static final long NOT_CLOSING_SENTINEL = Long.MIN_VALUE;
   private static final long CLOSE_COMPLETION_MILLIS = 220L;
   private static final double WHEEL_SCROLL_PIXELS = 25.199999F;
   private static final float LINE_SCROLL_HEIGHT = 8.4F;
   private static final float MINIMUM_PAGE_LINE_HEIGHT = 8.4F;
   private static final float PAGE_TOP_PADDING = 10.0F;
   private static final float MINIMUM_PAGE_SCROLL_AMOUNT = 8.4F;
   private static final float PAGE_BOTTOM_PADDING = 10.0F;
   private static final float REFERENCE_SCREEN_WIDTH = 960.0F;
   private static final float REFERENCE_SCREEN_HEIGHT = 540.0F;
   private static final float MINIMUM_REFERENCE_SCALE = 0.62F;
   private static final float MAXIMUM_REFERENCE_SCALE = 2.4F;
   private static final float SCREEN_SCALE_MULTIPLIER = 0.95F;
   private static final float MINIMUM_SCALE = 0.1F;
   private static final float SCREEN_HORIZONTAL_MARGIN = 16.0F;
   private static final float SCALED_PANEL_WIDTH = 252.0F;
   private static final float LIST_TOP = 38.0F;
   private static final float BOUNDS_PANEL_WIDTH = 252.0F;
   private static final float LIST_BOUNDS_X_INSET = 7.0F;
   private static final float LIST_BOUNDS_WIDTH = 238.0F;
   private static final float BUTTON_BOUNDS_X_INSET = 7.0F;
   private static final float BUTTON_BOUNDS_BOTTOM_INSET = 7.0F;
   private static final float BUTTON_BOUNDS_HEIGHT = 17.0F;
   private static final float BUTTON_BOUNDS_WIDTH = 238.0F;
   private static final float BUTTON_BOUNDS_RENDER_HEIGHT = 17.0F;
   private static final float BASE_ROW_TEXT_WIDTH = 221.0F;
   private static final float TEXT_SIZE = 6.2F;
   private static final float LIST_LAYOUT_BOTTOM_PADDING = 6.0F;
   private static final float LIST_LAYOUT_BUTTON_HEIGHT = 17.0F;
   private static final float LIST_LAYOUT_TOP_GAP = 7.0F;
   private static final float MINIMUM_AVAILABLE_LIST_HEIGHT = 40.0F;
   private static final float SCREEN_HEIGHT_OCCUPANCY = 0.8F;
   private static final float CONTENT_HEIGHT_BOTTOM_PADDING = 10.0F;
   private static final float SCROLLBAR_OVERFLOW_EPSILON = 0.5F;
   private static final float LAYOUT_PANEL_WIDTH = 252.0F;
   private static final float LAYOUT_ROW_WIDTH = 221.0F;
   private static final float HEADER_LAYOUT_WIDTH = 239.4F;
   private static final float HEADER_TEXT_RIGHT_PADDING = 4.0F;
   private static final float HEADER_CLOSE_RESERVED_WIDTH = 38.0F;
   private static final String TITLE_RENDER_TEXT = "Что нового";
   private static final float TITLE_LAYOUT_TEXT_SIZE = 6.4F;
   private static final float SUBTITLE_LAYOUT_TEXT_SIZE = 5.3F;
   private static final float GROUP_INTER_ROW_GAP = 6.0F;
   private static final float GROUP_LAYOUT_TEXT_SIZE = 6.2F;
   private static final float GROUP_LAYOUT_HORIZONTAL_INSET = 7.0F;
   private static final float GROUP_LAYOUT_TRAILING_INSET = 4.0F;
   private static final float GROUP_ROW_HEIGHT = 11.0F;
   private static final float SPACE_ROW_HEIGHT = 4.0F;
   private static final float TEXT_INTER_ROW_GAP = 2.4F;
   private static final float TEXT_LAYOUT_SIZE = 6.2F;
   private static final float TEXT_LINE_HEIGHT = 8.4F;
   private static final float ITEM_ROW_INDENT = 8.0F;
   private static final float SUB_ROW_INDENT = 16.0F;
   private static final String WORD_SPLIT_PATTERN = " +";
   private static final String EM_DASH = "—";
   private static final String EN_DASH = "–";
   private static final float HIT_TEST_PANEL_WIDTH = 252.0F;
   private static final float CLOSE_HIT_CENTER_X = 242.2F;
   private static final float CLOSE_HIT_CENTER_Y = 15.0F;
   private static final float CLOSE_HIT_HALF_WIDTH = 5.8F;
   private static final float CLOSE_HIT_HALF_HEIGHT = 5.8F;
   private static final float BUTTON_HIT_BOTTOM_INSET = 7.0F;
   private static final float BUTTON_HIT_HEIGHT = 17.0F;
   private static final float BUTTON_HIT_RENDER_HEIGHT = 17.0F;
   private static final float BUTTON_HIT_LEFT_X = 7.0F;
   private static final float BUTTON_HIT_RIGHT_X = 245.0F;
   private static final float LIST_HIT_LEFT_X = 7.0F;
   private static final float LIST_HIT_RIGHT_X = 245.0F;
   private static final float SCROLLBAR_HIT_LEFT_PADDING = 3.0F;
   private static final float PART_CENTER_X = 126.0F;
   private static final float CLOSE_PART_CENTER_X = 242.2F;
   private static final float CLOSE_PART_CENTER_Y = 15.0F;
   private static final float BUTTON_PART_BOTTOM_INSET = 7.0F;
   private static final float BUTTON_PART_HALF_HEIGHT = 8.5F;
   private static final float SCROLLBAR_LOCAL_X = 240.0F;
   private static final float RENDER_VISIBILITY_THRESHOLD = 0.004F;
   private static final float REVEAL_PANEL_WIDTH = 252.0F;
   private static final float BACKGROUND_PANEL_WIDTH = 252.0F;
   private static final float HEADER_ICON_Y_INSET = 7.0F;
   private static final float HEADER_ICON_X_INSET = 7.0F;
   private static final float HEADER_ICON_WIDTH = 24.0F;
   private static final float HEADER_ICON_HEIGHT = 24.0F;
   private static final float HEADER_ICON_RADIUS = 4.5F;
   private static final float HEADER_ICON_START_ALPHA = 0.38F;
   private static final float HEADER_ICON_END_ALPHA = 0.22F;
   private static final float HEADER_ICON_STROKE_WIDTH = 24.0F;
   private static final float HEADER_ICON_STROKE_HEIGHT = 24.0F;
   private static final float HEADER_ICON_STROKE_RADIUS = 4.5F;
   private static final float HEADER_ICON_STROKE_ALPHA = 0.55F;
   private static final float HEADER_SYMBOL_SIZE = 13.200001F;
   private static final float HEADER_SYMBOL_BOX_WIDTH = 24.0F;
   private static final float HEADER_SYMBOL_CENTER_Y = 12.0F;
   private static final float HEADER_SYMBOL_WHITE_TINT = 0.3F;
   private static final float HEADER_TEXT_ICON_WIDTH = 24.0F;
   private static final float HEADER_TEXT_GAP = 7.0F;
   private static final float HEADER_TITLE_SLANT = 0.012F;
   private static final float HEADER_TITLE_Y_INSET = 8.0F;
   private static final float HEADER_TITLE_TEXT_SIZE = 6.4F;
   private static final float HEADER_SUBTITLE_Y_INSET = 17.0F;
   private static final float HEADER_SUBTITLE_TEXT_SIZE = 5.3F;
   private static final int HEADER_SUBTITLE_COLOR = -4210752;
   private static final float HEADER_CLOSE_PANEL_WIDTH = 252.0F;
   private static final float HEADER_CLOSE_RIGHT_INSET = 7.0F;
   private static final float HEADER_CLOSE_ICON_SIZE = 5.6F;
   private static final float HEADER_CLOSE_ICON_CENTER_Y = 8.0F;
   private static final float HEADER_CLOSE_RENDER_SIZE = 5.6F;
   private static final int HEADER_CLOSE_COLOR = -7566191;
   private static final float LIST_X_INSET = 7.0F;
   private static final float LIST_RENDER_WIDTH = 238.0F;
   private static final float SCROLL_CLIP_TOP_RADIUS = 7.0F;
   private static final float SCROLL_CLIP_BOTTOM_RADIUS = 7.0F;
   private static final float LIST_TEXT_X_INSET = 6.0F;
   private static final float LIST_TEXT_Y_INSET = 5.0F;
   private static final float GROUP_TEXT_CENTER_Y = 5.5F;
   private static final float GROUP_ICON_SIZE = 7.0F;
   private static final float GROUP_TEXT_SLANT = 0.012F;
   private static final float GROUP_TEXT_ICON_WIDTH = 7.0F;
   private static final float GROUP_TEXT_ICON_GAP = 4.0F;
   private static final float GROUP_TEXT_RENDER_SIZE = 6.2F;
   private static final float ITEM_DOT_X_OFFSET = 2.2F;
   private static final float ITEM_DOT_Y_OFFSET = 4.2F;
   private static final float ITEM_DOT_SIZE = 2.4F;
   private static final float ITEM_TEXT_INDENT = 8.0F;
   private static final float SUB_DOT_X_BASE = 8.0F;
   private static final float SUB_DOT_Y_OFFSET = 4.2F;
   private static final float SUB_DOT_SIZE = 1.9200001F;
   private static final int SUB_DOT_COLOR = -7566191;
   private static final float SUB_TEXT_INDENT = 16.0F;
   private static final int SUB_TEXT_COLOR = -4210752;
   private static final int PLAIN_TEXT_COLOR = -4210752;
   private static final float SCROLLBAR_TRACK_Y_INSET = 5.0F;
   private static final float SCROLLBAR_TRACK_HEIGHT_PADDING = 10.0F;
   private static final float SCROLLBAR_VISIBLE_HEIGHT_PADDING = 10.0F;
   private static final float SCROLLBAR_MINIMUM_THUMB_HEIGHT = 12.0F;
   private static final float SCROLLBAR_HOVER_WIDTH_GAIN = 0.8F;
   private static final int SCROLLBAR_TRACK_COLOR = 536870911;
   private static final float SCROLLBAR_TRACK_BASE_ALPHA = 0.7F;
   private static final float SCROLLBAR_TRACK_HOVER_ALPHA = 0.3F;
   private static final int SCROLLBAR_THUMB_COLOR = 1509949439;
   private static final int SCROLLBAR_THUMB_HOVER_COLOR = -1493172225;
   private static final float ROW_LINE_CENTER_Y = 4.2F;
   private static final float ROW_LINE_HEIGHT = 8.4F;
   private static final float ROW_TEXT_SIZE = 6.2F;
   private static final float BUTTON_X_INSET = 7.0F;
   private static final float BUTTON_BOTTOM_INSET = 7.0F;
   private static final float BUTTON_HEIGHT = 17.0F;
   private static final float BUTTON_WIDTH = 238.0F;
   private static final long BUTTON_ENABLE_DELAY_MILLIS = 3000L;
   private static final float BUTTON_READY_FLASH_DURATION_MILLIS = 700.0F;
   private static final long BUTTON_READY_BOUNCE_DURATION_MILLIS = 320L;
   private static final double BUTTON_READY_BOUNCE_PI = Math.PI;
   private static final double BUTTON_READY_BOUNCE_DIVISOR = 320.0;
   private static final float BUTTON_PULSE_DURATION_MILLIS = 280.0F;
   private static final float BUTTON_CENTER_Y = 8.5F;
   private static final float BUTTON_READY_SCALE_GAIN = 0.03F;
   private static final float BUTTON_PRESSED_SCALE_LOSS = 0.03F;
   private static final float BUTTON_FILL_HEIGHT = 17.0F;
   private static final float BUTTON_FILL_RADIUS = 4.5F;
   private static final int BUTTON_FILL_COLOR = 184549375;
   private static final float BUTTON_HOVER_FILL_ALPHA = 0.2F;
   private static final float BUTTON_WAITING_VISIBILITY_THRESHOLD = 0.004F;
   private static final float BUTTON_PROGRESS_REVEAL_RANGE = 0.08F;
   private static final float BUTTON_PROGRESS_MINIMUM_WIDTH = 9.0F;
   private static final float BUTTON_PROGRESS_HEIGHT = 17.0F;
   private static final float BUTTON_PROGRESS_RADIUS = 4.5F;
   private static final float BUTTON_PROGRESS_BASE_ALPHA = 0.13F;
   private static final float BUTTON_PULSE_ALPHA_GAIN = 0.17F;
   private static final float BUTTON_STROKE_HEIGHT = 17.0F;
   private static final float BUTTON_STROKE_RADIUS = 4.5F;
   private static final int BUTTON_STROKE_COLOR = 234881023;
   private static final float BUTTON_STROKE_ACCENT_ALPHA = 0.6F;
   private static final String BUTTON_MEASURE_LABEL = "Понял";
   private static final float BUTTON_MEASURE_TEXT_SIZE = 6.2F;
   private static final float BUTTON_ICON_LABEL_GAP = 11.0F;
   private static final float BUTTON_LABEL_CENTER_Y = 8.5F;
   private static final float BUTTON_ICON_SIZE = 7.0F;
   private static final int BUTTON_ICON_DISABLED_COLOR = -7566191;
   private static final float BUTTON_LABEL_SLANT = 0.012F;
   private static final String BUTTON_RENDER_LABEL = "Понял";
   private static final float BUTTON_RENDER_TEXT_SIZE = 6.2F;
   private static final int BUTTON_DISABLED_TEXT_COLOR = -7566191;
   private static final float SMOOTHSTEP_THREE = 3.0F;
   private static final String VERSION_HEADER_REGEX = "^\\[(\\d[^\\]\\s]*)\\](.*)$";
   private static final String DASH_BULLET_PREFIX = "- ";
   private static final String ASTERISK_BULLET_PREFIX = "* ";
   private static final String DOT_BULLET_PREFIX = "• ";
   private static final String EM_DASH_BULLET_PREFIX = "— ";
   private static final String EN_DASH_BULLET_PREFIX = "– ";

   private void prepareRows(sg.UiRenderBackend backend) {
      float rowWidth = LAYOUT_ROW_WIDTH;
      float headerWidth = HEADER_LAYOUT_WIDTH;
      float headerTextWidth = headerWidth - HEADER_TEXT_RIGHT_PADDING - HEADER_CLOSE_RESERVED_WIDTH;
      this.titleText = sg.UiTextHelpers.ellipsize(backend, TITLE_RENDER_TEXT, TITLE_LAYOUT_TEXT_SIZE, headerTextWidth);
      this.subtitleText = sg.UiTextHelpers.ellipsize(backend, this.versionSubtitle, SUBTITLE_LAYOUT_TEXT_SIZE, headerTextWidth);
      float contentHeight = 0.0F;
      sg.ChangelogPanel.Row previousRow = null;

      for (sg.ChangelogPanel.Row row : this.rows) {
         switch (row.kind) {
            case GROUP:
               if (previousRow != null) {
                  contentHeight += GROUP_INTER_ROW_GAP;
               }

               row.wrappedLines = List.of(
                  sg.UiTextHelpers.ellipsize(backend, row.text, GROUP_LAYOUT_TEXT_SIZE, rowWidth - GROUP_LAYOUT_HORIZONTAL_INSET - GROUP_LAYOUT_TRAILING_INSET)
               );
               row.height = GROUP_ROW_HEIGHT;
               break;
            case SPACE:
               row.height = SPACE_ROW_HEIGHT;
               break;
            default:
               if (previousRow != null
                  && previousRow.kind != sg.ChangelogPanel.Kind.GROUP
                  && previousRow.kind != sg.ChangelogPanel.Kind.SPACE) {
                  contentHeight += TEXT_INTER_ROW_GAP;
               }

               row.wrappedLines = wrapText(
                  backend, row.text, TEXT_LAYOUT_SIZE, rowWidth - getRowIndent(row.kind)
               );
               row.height = row.wrappedLines.size() * TEXT_LINE_HEIGHT;
         }

         row.y = contentHeight;
         contentHeight += row.height;
         previousRow = row;
      }

      this.contentHeight = contentHeight;
   }

   private static String stripBulletPrefix(String text) {
      for (String prefix : BULLET_PREFIXES) {
         if (text.startsWith(prefix)) {
            return text.substring(prefix.length()).strip();
         }
      }

      return !text.equals(DASH_BULLET) && !text.equals(ASTERISK_BULLET) && !text.equals(DOT_BULLET) ? null : "";
   }

   public void scrollLines(int lineCount) {
      this.scrollBy(lineCount * LINE_SCROLL_HEIGHT * 2.0F);
   }

   public void scrollBy(float delta) {
      if (this.scrollbarVisible && !this.isClosing()) {
         this.targetScroll = this.clampScroll(this.targetScroll + delta);
      }
   }

   public float getScale() {
      return this.scale;
   }

   private static float getRowIndent(sg.ChangelogPanel.Kind kind) {
      return kind == sg.ChangelogPanel.Kind.ITEM ? ITEM_ROW_INDENT : (kind == sg.ChangelogPanel.Kind.SUB ? SUB_ROW_INDENT : 0.0F);
   }

   public boolean hasScrollbar() {
      return this.scrollbarVisible;
   }

   private static boolean isShortWord(String text) {
      if (text.length() > 2) {
         return false;
      }

      for (int index = 0; index < text.length(); index++) {
         if (!Character.isLetter(text.charAt(index))) {
            return false;
         }
      }

      return true;
   }

   public boolean isCloseFinished() {
      return this.isClosing() && sg.UiAnimationClock.millis() - this.closingStartedMillis >= CLOSE_COMPLETION_MILLIS;
   }

   private void renderHeader(sg.UiRenderBackend backend, float closeHover) {
      float iconY = this.y + HEADER_ICON_Y_INSET;
      float iconX = this.x + HEADER_ICON_X_INSET;
      int accent = sg.UiTheme.ensureMinimumLuminance(sg.UiTheme.accentColor);
      backend.drawTwoColorRoundedRect(
         iconX,
         iconY,
         HEADER_ICON_WIDTH,
         HEADER_ICON_HEIGHT,
         HEADER_ICON_RADIUS,
         sg.UiTheme.multiplyAlpha(accent, HEADER_ICON_START_ALPHA),
         sg.UiTheme.multiplyAlpha(accent, HEADER_ICON_END_ALPHA)
      );
      backend.drawRoundedStroke(iconX, iconY, HEADER_ICON_STROKE_WIDTH, HEADER_ICON_STROKE_HEIGHT, HEADER_ICON_STROKE_RADIUS, 1.0F, sg.UiTheme.multiplyAlpha(accent, HEADER_ICON_STROKE_ALPHA));
      float iconSize = HEADER_SYMBOL_SIZE;
      sg.HudWidgetPrimitives.renderIcon(
         backend,
         89,
         iconX + (HEADER_SYMBOL_BOX_WIDTH - iconSize) / 2.0F,
         iconY + HEADER_SYMBOL_CENTER_Y,
         iconSize,
         sg.UiTheme.tintTowardWhite(accent, HEADER_SYMBOL_WHITE_TINT)
      );
      float textX = iconX + HEADER_TEXT_ICON_WIDTH + HEADER_TEXT_GAP;
      float previousSlant = backend.textSlant();
      backend.setTextSlant(HEADER_TITLE_SLANT);
      sg.HudWidgetPrimitives.renderText(backend, this.titleText, textX, iconY + HEADER_TITLE_Y_INSET, HEADER_TITLE_TEXT_SIZE, -1);
      backend.setTextSlant(previousSlant);
      sg.HudWidgetPrimitives.renderText(backend, this.subtitleText, textX, iconY + HEADER_SUBTITLE_Y_INSET, HEADER_SUBTITLE_TEXT_SIZE, HEADER_SUBTITLE_COLOR);
      sg.HudWidgetPrimitives.renderIcon(
         backend,
         90,
         this.x + HEADER_CLOSE_PANEL_WIDTH - HEADER_CLOSE_RIGHT_INSET - HEADER_CLOSE_ICON_SIZE,
         iconY + HEADER_CLOSE_ICON_CENTER_Y,
         HEADER_CLOSE_RENDER_SIZE,
         sg.UiTheme.blendArgb(HEADER_CLOSE_COLOR, -1, closeHover)
      );
   }

   public void setButtonPressed(boolean pressed) {
      this.buttonPressed = pressed;
   }

   public float getScrollPosition() {
      return this.scrollAnimation.value();
   }

   public void scrollPages(int pageCount) {
      this.scrollBy(pageCount * this.getPageScrollAmount());
   }

   private static float getListTop() {
      return LIST_TOP;
   }

   public static float getScreenScale(float screenWidth, float screenHeight) {
      float scale = Math.min(screenWidth / REFERENCE_SCREEN_WIDTH, screenHeight / REFERENCE_SCREEN_HEIGHT);
      scale = Math.max(MINIMUM_REFERENCE_SCALE, Math.min(MAXIMUM_REFERENCE_SCALE, scale)) * SCREEN_SCALE_MULTIPLIER;
      return Math.max(MINIMUM_SCALE, Math.min(scale, (screenWidth - SCREEN_HORIZONTAL_MARGIN) / SCALED_PANEL_WIDTH));
   }

   private float getAcknowledgementProgress(long nowMillis) {
      return this.openedMillis == UNSTARTED_ACKNOWLEDGEMENT_MILLIS ? 0.0F : Math.max(0.0F, Math.min(1.0F, (float)(nowMillis - this.openedMillis) / ACKNOWLEDGEMENT_PROGRESS_DURATION_MILLIS));
   }

   public static float getTextSize() {
      return TEXT_SIZE;
   }

   public void beginClose() {
      if (!this.isClosing()) {
         long nowMillis = sg.UiAnimationClock.millis();
         this.closeStartProgress = this.getRevealProgress(nowMillis);
         this.closingStartedMillis = nowMillis;
         this.draggingScrollbar = false;
         this.buttonPressed = false;
      }
   }

   public void pulseButton() {
      this.buttonPulseMillis = sg.UiAnimationClock.millis();
   }

   public void dragScrollbarTo(float screenY) {
      if (this.draggingScrollbar && !this.isClosing()) {
         float availableTravel = this.scrollbarTrackHeight - this.scrollbarThumbHeight;
         float progress = availableTravel <= 0.0F
            ? 0.0F
            : (this.toLocalCoordinate(screenY, this.y) - this.scrollbarGrabOffset - this.scrollbarTrackY) / availableTravel;
         this.targetScroll = this.clampScroll(progress * this.getMaximumScroll());
         this.scrollAnimation.snapTo(this.targetScroll);
      }
   }

   private float getPageScrollAmount() {
      return Math.max(MINIMUM_PAGE_LINE_HEIGHT, this.listHeight - PAGE_TOP_PADDING - MINIMUM_PAGE_SCROLL_AMOUNT);
   }

   private static float smoothstep(float progress) {
      float clampedProgress = clampUnit(progress);
      return clampedProgress * clampedProgress * (SMOOTHSTEP_THREE - 2.0F * clampedProgress);
   }

   static int getGroupIcon(String text) {
      String lowercaseText = text.toLowerCase(Locale.ROOT);
      if (lowercaseText.startsWith(NEW_GROUP_PREFIX) || lowercaseText.startsWith(ADDED_GROUP_PREFIX)) {
         return 89;
      } else if (lowercaseText.startsWith(FIXED_GROUP_PREFIX) || lowercaseText.startsWith(FIX_GROUP_PREFIX) || lowercaseText.startsWith(BUG_GROUP_PREFIX)) {
         return 88;
      } else if (lowercaseText.startsWith(IMPROVED_GROUP_PREFIX) || lowercaseText.startsWith(REFINED_GROUP_PREFIX)) {
         return 83;
      } else if (lowercaseText.startsWith(CHANGED_GROUP_PREFIX) || lowercaseText.startsWith(REWORKED_GROUP_PREFIX) || lowercaseText.startsWith(REDONE_GROUP_PREFIX)) {
         return 114;
      } else if (lowercaseText.startsWith(DELETED_GROUP_PREFIX) || lowercaseText.startsWith(REMOVED_GROUP_PREFIX)) {
         return 86;
      } else if (lowercaseText.startsWith(HUD_RUSSIAN_GROUP_PREFIX) || lowercaseText.startsWith(HUD_ENGLISH_GROUP_PREFIX) || lowercaseText.startsWith(INTERFACE_GROUP_PREFIX)) {
         return 93;
      } else if (lowercaseText.startsWith(NOTIFICATION_GROUP_PREFIX)) {
         return 117;
      } else if (lowercaseText.startsWith(BOT_GROUP_PREFIX) || lowercaseText.startsWith(MULTIACCOUNT_GROUP_PREFIX)) {
         return 79;
      } else if (lowercaseText.startsWith(COMBAT_GROUP_PREFIX)
         || lowercaseText.startsWith(PVP_RUSSIAN_GROUP_PREFIX)
         || lowercaseText.startsWith(PVP_ENGLISH_GROUP_PREFIX)
         || lowercaseText.startsWith(AURA_GROUP_PREFIX)) {
         return 70;
      } else if (lowercaseText.startsWith(OPTIMIZATION_GROUP_PREFIX)
         || lowercaseText.startsWith(PERFORMANCE_GROUP_PREFIX)
         || lowercaseText.startsWith(FPS_ENGLISH_GROUP_PREFIX)
         || lowercaseText.startsWith(FPS_RUSSIAN_GROUP_PREFIX)) {
         return 97;
      } else {
         return !lowercaseText.startsWith(MODULE_GROUP_PREFIX) && !lowercaseText.startsWith(FUNCTION_GROUP_PREFIX) ? 74 : 66;
      }
   }

   private float clampScroll(float scroll) {
      return Math.max(0.0F, Math.min(this.getMaximumScroll(), scroll));
   }

   public float[] getPanelBounds() {
      return new float[]{this.x, this.y, BOUNDS_PANEL_WIDTH * this.scale, this.height * this.scale};
   }

   private static List<String> splitWrapTokens(String text) {
      List<String> tokens = new ArrayList<>();
      String pendingShortWords = null;

      for (String word : text.strip().split(WORD_SPLIT_PATTERN)) {
         if (!word.isEmpty()) {
            boolean dash = word.equals(EM_DASH) || word.equals(EN_DASH);
            if (dash && pendingShortWords != null) {
               pendingShortWords = pendingShortWords + " " + word;
            } else if (dash && !tokens.isEmpty()) {
               tokens.set(
                  tokens.size() - 1,
                  tokens.get(tokens.size() - 1) + " " + word
               );
            } else {
               String token = pendingShortWords == null
                  ? word
                  : pendingShortWords + " " + word;
               pendingShortWords = null;
               if (isShortWord(word)) {
                  pendingShortWords = token;
               } else {
                  tokens.add(token);
               }
            }
         }
      }

      if (pendingShortWords != null) {
         tokens.add(pendingShortWords);
      }

      return tokens;
   }

   private static float clampUnit(float progress) {
      return Math.max(0.0F, Math.min(1.0F, progress));
   }

   public sg.ChangelogPanel.Notes getNotes() {
      return this.notes;
   }

   public float[] getPartCenter(sg.ChangelogPanel.Part part) {
      float centerX = PART_CENTER_X;
      float centerY = this.height / 2.0F;
      switch (part) {
         case LIST:
            centerY = getListTop() + this.listHeight / 2.0F;
         case TRACK:
         default:
            break;
         case THUMB:
            centerX = getScrollbarX() + 1.0F;
            centerY = this.scrollbarThumbY + this.scrollbarThumbHeight / 2.0F;
            break;
         case CLOSE:
            centerX = CLOSE_PART_CENTER_X;
            centerY = CLOSE_PART_CENTER_Y;
            break;
         case BUTTON:
            centerY = this.height - BUTTON_PART_BOTTOM_INSET - BUTTON_PART_HALF_HEIGHT;
      }

      return new float[]{this.x + centerX * this.scale, this.y + centerY * this.scale};
   }

   private float getRevealProgress(long nowMillis) {
      if (this.openedMillis == UNOPENED_MILLIS) {
         this.openedMillis = nowMillis;
      }

      return this.closingStartedMillis == NOT_CLOSING_MILLIS
         ? sg.SpringFloatAnimation.criticalReveal((float)(nowMillis - this.openedMillis) / REVEAL_DURATION_MILLIS)
         : this.closeStartProgress * (1.0F - smoothstep((float)(nowMillis - this.closingStartedMillis) / CLOSE_DURATION_MILLIS));
   }

   public void scrollTrackAt(float screenY) {
      this.scrollPages(this.toLocalCoordinate(screenY, this.y) < this.scrollbarThumbY ? -1 : 1);
   }

   private static int countIndent(String text) {
      int indent = 0;

      while (indent < text.length() && text.charAt(indent) == ' ') {
         indent++;
      }

      return indent;
   }

   private static void renderRowText(
      sg.UiRenderBackend backend,
      sg.ChangelogPanel.Row row,
      float x,
      float y,
      int color
   ) {
      for (int lineIndex = 0; lineIndex < row.wrappedLines.size(); lineIndex++) {
         sg.HudWidgetPrimitives.renderText(
            backend,
            row.wrappedLines.get(lineIndex),
            x,
            y + ROW_LINE_CENTER_Y + lineIndex * ROW_LINE_HEIGHT,
            ROW_TEXT_SIZE,
            color
         );
      }
   }

   public sg.ChangelogPanel.Part hitTest(float screenX, float screenY) {
      if (!Float.isNaN(screenX) && !Float.isNaN(screenY) && !this.isClosing()) {
         float localX = this.toLocalCoordinate(screenX, this.x);
         float localY = this.toLocalCoordinate(screenY, this.y);
         if (!(localX < 0.0F)
            && !(localY < 0.0F)
            && !(localX > HIT_TEST_PANEL_WIDTH)
            && !(localY > this.height)) {
            float closeX = CLOSE_HIT_CENTER_X;
            float closeY = CLOSE_HIT_CENTER_Y;
            if (Math.abs(localX - closeX) <= CLOSE_HIT_HALF_WIDTH
               && Math.abs(localY - closeY) <= CLOSE_HIT_HALF_HEIGHT) {
               return sg.ChangelogPanel.Part.CLOSE;
            }

            float buttonY = this.height - BUTTON_HIT_BOTTOM_INSET - BUTTON_HIT_HEIGHT;
            if (localY >= buttonY
               && localY <= buttonY + BUTTON_HIT_RENDER_HEIGHT
               && localX >= BUTTON_HIT_LEFT_X
               && localX <= BUTTON_HIT_RIGHT_X) {
               return sg.ChangelogPanel.Part.BUTTON;
            }

            float listTop = getListTop();
            if (localY >= listTop
               && localY <= listTop + this.listHeight
               && localX >= LIST_HIT_LEFT_X
               && localX <= LIST_HIT_RIGHT_X) {
               if (this.scrollbarVisible
                  && localX >= getScrollbarX() - SCROLLBAR_HIT_LEFT_PADDING
                  && localY >= this.scrollbarTrackY
                  && localY <= this.scrollbarTrackY + this.scrollbarTrackHeight) {
                  return localY >= this.scrollbarThumbY && localY <= this.scrollbarThumbY + this.scrollbarThumbHeight
                     ? sg.ChangelogPanel.Part.THUMB
                     : sg.ChangelogPanel.Part.TRACK;
               } else {
                  return sg.ChangelogPanel.Part.LIST;
               }
            } else {
               return sg.ChangelogPanel.Part.BOX;
            }
         } else {
            return sg.ChangelogPanel.Part.NONE;
         }
      } else {
         return sg.ChangelogPanel.Part.NONE;
      }
   }

   public boolean canAcknowledge() {
      return !this.isClosing() && this.getAcknowledgementProgress(sg.UiAnimationClock.millis()) >= 1.0F;
   }

   public float[] getListBounds() {
      return new float[]{
         this.x + LIST_BOUNDS_X_INSET * this.scale,
         this.y + getListTop() * this.scale,
         LIST_BOUNDS_WIDTH * this.scale,
         this.listHeight * this.scale
      };
   }

   private void renderAcknowledgementButton(sg.UiRenderBackend backend, long nowMillis, float hoverProgress, boolean pointerOverButton) {
      float x = this.x + BUTTON_X_INSET;
      float y = this.y + this.height - BUTTON_BOTTOM_INSET - BUTTON_HEIGHT;
      float width = BUTTON_WIDTH;
      float delayProgress = this.getAcknowledgementProgress(nowMillis);
      float readyProgress = clampUnit(this.buttonReadyAnimation.update(delayProgress >= 1.0F ? 1.0F : 0.0F));
      float pressProgress = clampUnit(this.buttonPressAnimation.update(this.buttonPressed && pointerOverButton && this.canAcknowledge() ? 1.0F : 0.0F));
      long elapsedSinceReadyMillis = nowMillis - this.openedMillis - BUTTON_ENABLE_DELAY_MILLIS;
      float readyFlash = delayProgress >= 1.0F ? 1.0F - smoothstep((float)elapsedSinceReadyMillis / BUTTON_READY_FLASH_DURATION_MILLIS) : 0.0F;
      float readyBounce = delayProgress >= 1.0F && elapsedSinceReadyMillis < BUTTON_READY_BOUNCE_DURATION_MILLIS
         ? (float)Math.sin(BUTTON_READY_BOUNCE_PI * elapsedSinceReadyMillis / BUTTON_READY_BOUNCE_DIVISOR)
         : 0.0F;
      float pulseProgress = 1.0F - smoothstep((float)(nowMillis - this.buttonPulseMillis) / BUTTON_PULSE_DURATION_MILLIS);
      int accent = sg.UiTheme.ensureMinimumLuminance(sg.UiTheme.accentColor);
      backend.pushScale(
         x + width / 2.0F,
         y + BUTTON_CENTER_Y,
         (1.0F + BUTTON_READY_SCALE_GAIN * readyBounce) * (1.0F - BUTTON_PRESSED_SCALE_LOSS * pressProgress)
      );
      backend.drawRoundedRect(
         x,
         y,
         width,
         BUTTON_FILL_HEIGHT,
         BUTTON_FILL_RADIUS,
         sg.UiTheme.blendArgb(BUTTON_FILL_COLOR, sg.UiTheme.multiplyAlpha(accent, BUTTON_HOVER_FILL_ALPHA), hoverProgress)
      );
      float waitingVisibility = 1.0F - readyProgress;
      if (waitingVisibility > BUTTON_WAITING_VISIBILITY_THRESHOLD && delayProgress > 0.0F) {
         float fillProgress = smoothstep(delayProgress / BUTTON_PROGRESS_REVEAL_RANGE);
         backend.drawRoundedRect(
            x,
            y,
            Math.max(BUTTON_PROGRESS_MINIMUM_WIDTH, width * delayProgress),
            BUTTON_PROGRESS_HEIGHT,
            BUTTON_PROGRESS_RADIUS,
            sg.UiTheme.multiplyAlpha(
               accent, (BUTTON_PROGRESS_BASE_ALPHA + BUTTON_PULSE_ALPHA_GAIN * pulseProgress) * waitingVisibility * fillProgress
            )
         );
      }

      backend.drawRoundedStroke(
         x,
         y,
         width,
         BUTTON_STROKE_HEIGHT,
         BUTTON_STROKE_RADIUS,
         1.0F,
         sg.UiTheme.blendArgb(BUTTON_STROKE_COLOR, sg.UiTheme.multiplyAlpha(accent, BUTTON_STROKE_ACCENT_ALPHA), Math.max(hoverProgress, readyFlash))
      );
      float labelWidth = backend.textWidth(BUTTON_MEASURE_LABEL, BUTTON_MEASURE_TEXT_SIZE);
      float iconLabelGap = BUTTON_ICON_LABEL_GAP;
      float labelX = x
         + (width - iconLabelGap - labelWidth) / 2.0F;
      float labelY = y + BUTTON_LABEL_CENTER_Y;
      sg.HudWidgetPrimitives.renderIcon(
         backend,
         88,
         labelX,
         labelY,
         BUTTON_ICON_SIZE,
         sg.UiTheme.blendArgb(BUTTON_ICON_DISABLED_COLOR, accent, readyProgress)
      );
      float previousSlant = backend.textSlant();
      backend.setTextSlant(BUTTON_LABEL_SLANT);
      sg.HudWidgetPrimitives.renderText(
         backend,
         BUTTON_RENDER_LABEL,
         labelX + iconLabelGap,
         labelY,
         BUTTON_RENDER_TEXT_SIZE,
         sg.UiTheme.blendArgb(BUTTON_DISABLED_TEXT_COLOR, -1, readyProgress)
      );
      backend.setTextSlant(previousSlant);
      backend.popTransform();
   }

   public float getMaximumDimAlpha() {
      return MAXIMUM_DIM_ALPHA * this.getRevealProgress(sg.UiAnimationClock.millis());
   }

   public void beginScrollbarDrag(float screenY) {
      this.draggingScrollbar = true;
      this.scrollbarGrabOffset = this.toLocalCoordinate(screenY, this.y) - this.scrollbarThumbY;
   }

   private static float getScrollbarX() {
      return SCROLLBAR_LOCAL_X;
   }

   public float getMaximumScroll() {
      return this.scrollbarVisible ? Math.max(0.0F, this.contentHeight + PAGE_BOTTOM_PADDING - this.listHeight) : 0.0F;
   }

   public float[] getButtonBounds() {
      return new float[]{
         this.x + BUTTON_BOUNDS_X_INSET * this.scale,
         this.y + (this.height - BUTTON_BOUNDS_BOTTOM_INSET - BUTTON_BOUNDS_HEIGHT) * this.scale,
         BUTTON_BOUNDS_WIDTH * this.scale,
         BUTTON_BOUNDS_RENDER_HEIGHT * this.scale
      };
   }

   public void render(
      sg.UiRenderBackend backend,
      float screenWidth,
      float screenHeight,
      float mouseX,
      float mouseY
   ) {
      long nowMillis = sg.UiAnimationClock.millis();
      float revealProgress = this.getRevealProgress(nowMillis);
      this.layout(backend, screenWidth, screenHeight);
      if (!this.isClosing() || !(revealProgress <= RENDER_VISIBILITY_THRESHOLD)) {
         sg.ChangelogPanel.Part hoveredPart = this.hitTest(mouseX, mouseY);
         boolean interactive = !this.isClosing();
         float closeHover = clampUnit(
            this.closeHoverAnimation.update(interactive && hoveredPart == sg.ChangelogPanel.Part.CLOSE ? 1.0F : 0.0F)
         );
         float buttonHover = clampUnit(
            this.buttonHoverAnimation.update(interactive && hoveredPart == sg.ChangelogPanel.Part.BUTTON && this.canAcknowledge() ? 1.0F : 0.0F)
         );
         float scrollbarHover = clampUnit(
            this.scrollbarHoverAnimation.update(!interactive || hoveredPart != sg.ChangelogPanel.Part.THUMB && !this.draggingScrollbar ? 0.0F : 1.0F)
         );
         backend.pushScale(this.x, this.y, this.scale);
         int revealState = sg.UiRevealTransform.begin(
            backend, this.x, this.y, REVEAL_PANEL_WIDTH, this.height, revealProgress, 1.0F, interactive
         );

         try {
            sg.HudWidgetPrimitives.renderBackground(backend, this.x, this.y, BACKGROUND_PANEL_WIDTH, this.height);
            this.renderHeader(backend, closeHover);
            this.renderList(backend, scrollbarHover);
            this.renderAcknowledgementButton(
               backend, nowMillis, buttonHover, hoveredPart == sg.ChangelogPanel.Part.BUTTON
            );
         } finally {
            sg.UiRevealTransform.end(backend, revealState);
            backend.popTransform();
         }
      }
   }

   private void renderList(sg.UiRenderBackend backend, float scrollbarHover) {
      float x = this.x + LIST_X_INSET;
      float y = this.y + getListTop();
      float width = LIST_RENDER_WIDTH;
      sg.HudWidgetPrimitives.renderContent(backend, x, y, width, this.listHeight, 1.0F);
      float maximumScroll = this.getMaximumScroll();
      float scroll = this.scrollbarVisible ? Math.max(0.0F, Math.min(maximumScroll, this.scrollAnimation.update(this.targetScroll))) : 0.0F;
      if (this.scrollbarVisible) {
         backend.setRoundedClip(
            x,
            y,
            width,
            this.listHeight,
            Math.min(SCROLL_CLIP_TOP_RADIUS, scroll),
            Math.min(SCROLL_CLIP_BOTTOM_RADIUS, maximumScroll - scroll)
         );
      }

      float textX = x + LIST_TEXT_X_INSET;
      float textY = y + LIST_TEXT_Y_INSET - scroll;
      int accent = sg.UiTheme.ensureMinimumLuminance(sg.UiTheme.accentColor);

      for (sg.ChangelogPanel.Row row : this.rows) {
         float rowY = textY + row.y;
         if (!(rowY + row.height < y)
            && !(rowY > y + this.listHeight)) {
            switch (row.kind) {
               case TEXT:
                  renderRowText(backend, row, textX, rowY, PLAIN_TEXT_COLOR);
                  break;
               case GROUP:
                  float groupCenterY = rowY + GROUP_TEXT_CENTER_Y;
                  sg.HudWidgetPrimitives.renderIcon(
                     backend,
                     row.groupIcon,
                     textX,
                     groupCenterY,
                     GROUP_ICON_SIZE,
                     accent
                  );
                  float previousSlant = backend.textSlant();
                  backend.setTextSlant(GROUP_TEXT_SLANT);
                  sg.HudWidgetPrimitives.renderText(
                     backend,
                     row.wrappedLines.get(0),
                     textX + GROUP_TEXT_ICON_WIDTH + GROUP_TEXT_ICON_GAP,
                     groupCenterY,
                     GROUP_TEXT_RENDER_SIZE,
                     -1
                  );
                  backend.setTextSlant(previousSlant);
                  break;
               case ITEM:
                  sg.HudWidgetPrimitives.renderDot(
                     backend, textX + ITEM_DOT_X_OFFSET, rowY + ITEM_DOT_Y_OFFSET, ITEM_DOT_SIZE, accent
                  );
                  renderRowText(backend, row, textX + ITEM_TEXT_INDENT, rowY, -1);
                  break;
               case SUB:
                  sg.HudWidgetPrimitives.renderDot(backend, textX + SUB_DOT_X_BASE + 2.0F, rowY + SUB_DOT_Y_OFFSET, SUB_DOT_SIZE, SUB_DOT_COLOR);
                  renderRowText(backend, row, textX + SUB_TEXT_INDENT, rowY, SUB_TEXT_COLOR);
            }
         }
      }

      if (!this.scrollbarVisible) {
         this.scrollbarTrackHeight = 0.0F;
      } else {
         backend.clearClip();
         this.scrollbarTrackY = getListTop() + SCROLLBAR_TRACK_Y_INSET;
         this.scrollbarTrackHeight = this.listHeight - SCROLLBAR_TRACK_HEIGHT_PADDING;
         float visibleHeight = this.listHeight - SCROLLBAR_VISIBLE_HEIGHT_PADDING;
         this.scrollbarThumbHeight = Math.min(
            this.scrollbarTrackHeight, Math.max(SCROLLBAR_MINIMUM_THUMB_HEIGHT, this.scrollbarTrackHeight * visibleHeight / (visibleHeight + maximumScroll))
         );
         this.scrollbarThumbY = this.scrollbarTrackY
            + (this.scrollbarTrackHeight - this.scrollbarThumbHeight) * (maximumScroll <= 0.0F ? 0.0F : scroll / maximumScroll);
         float scrollbarWidth = 2.0F + SCROLLBAR_HOVER_WIDTH_GAIN * scrollbarHover;
         float scrollbarX = this.x + getScrollbarX() + 1.0F;
         backend.drawRoundedRect(
            scrollbarX - scrollbarWidth / 2.0F,
            this.y + this.scrollbarTrackY,
            scrollbarWidth,
            this.scrollbarTrackHeight,
            scrollbarWidth / 2.0F,
            sg.UiTheme.multiplyAlpha(SCROLLBAR_TRACK_COLOR, SCROLLBAR_TRACK_BASE_ALPHA + SCROLLBAR_TRACK_HOVER_ALPHA * scrollbarHover)
         );
         backend.drawRoundedRect(
            scrollbarX - scrollbarWidth / 2.0F,
            this.y + this.scrollbarThumbY,
            scrollbarWidth,
            this.scrollbarThumbHeight,
            scrollbarWidth / 2.0F,
            sg.UiTheme.blendArgb(SCROLLBAR_THUMB_COLOR, SCROLLBAR_THUMB_HOVER_COLOR, scrollbarHover)
         );
      }
   }

   public static float getRowTextWidth(sg.ChangelogPanel.Kind kind) {
      return BASE_ROW_TEXT_WIDTH - getRowIndent(kind);
   }

   public ChangelogPanel(sg.ChangelogPanel.Notes notes) {
      this.titleText = INITIAL_TITLE;
      this.openedMillis = INITIAL_OPENED_MILLIS;
      this.closingStartedMillis = INITIAL_CLOSING_STARTED_MILLIS;
      this.closeStartProgress = 1.0F;
      this.buttonPulseMillis = INITIAL_BUTTON_PULSE_MILLIS;
      this.scrollAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS, 0.0F);
      this.closeHoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      this.buttonHoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      this.scrollbarHoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      this.buttonPressAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      this.buttonReadyAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS, 0.0F);
      this.scale = 1.0F;
      this.height = INITIAL_PANEL_HEIGHT;
      this.listHeight = INITIAL_LIST_HEIGHT;
      this.notes = notes;
      this.versionSubtitle = "Версия " + notes.version() + (notes.note().isEmpty() ? "" : " · " + notes.note());
      this.subtitleText = this.versionSubtitle;

      for (sg.ChangelogPanel.Block block : notes.blocks()) {
         this.rows.add(new sg.ChangelogPanel.Row(block.kind(), block.text()));
      }
   }

   public boolean isClosing() {
      return this.closingStartedMillis != NOT_CLOSING_SENTINEL;
   }

   public void endScrollbarDrag() {
      this.draggingScrollbar = false;
   }

   private static List<sg.ChangelogPanel.Block> normalizeSpaces(List<sg.ChangelogPanel.Block> blocks) {
      List<sg.ChangelogPanel.Block> normalized = new ArrayList<>();

      for (int index = 0; index < blocks.size(); index++) {
         sg.ChangelogPanel.Block block = blocks.get(index);
         if (block.kind() == sg.ChangelogPanel.Kind.SPACE) {
            sg.ChangelogPanel.Kind previousKind = normalized.isEmpty()
               ? null
               : normalized.get(normalized.size() - 1).kind();
            if (previousKind == null
               || previousKind == sg.ChangelogPanel.Kind.SPACE
               || previousKind == sg.ChangelogPanel.Kind.GROUP) {
               continue;
            }

            sg.ChangelogPanel.Block nextBlock = null;

            for (int nextIndex = index + 1;
               nextIndex < blocks.size() && nextBlock == null;
               nextIndex++
            ) {
               if (blocks.get(nextIndex).kind() != sg.ChangelogPanel.Kind.SPACE) {
                  nextBlock = blocks.get(nextIndex);
               }
            }

            if (nextBlock == null || nextBlock.kind() == sg.ChangelogPanel.Kind.GROUP) {
               continue;
            }
         }

         normalized.add(block);
      }

      return List.copyOf(normalized);
   }

   public void onMouseWheel(double wheelDelta) {
      this.scrollBy((float)(-wheelDelta * WHEEL_SCROLL_PIXELS));
   }

   private float toLocalCoordinate(float screenCoordinate, float origin) {
      return (screenCoordinate - origin) / this.scale;
   }

   public static List<String> wrapText(
      sg.UiRenderBackend backend, String text, float textSize, float maximumWidth
   ) {
      List<String> lines = new ArrayList<>();
      StringBuilder line = new StringBuilder();

      label50:
      for (String token : splitWrapTokens(text)) {
         String candidate = line.length() == 0
            ? token
            : line + " " + token;
         if (!(backend.textWidth(candidate, textSize) <= maximumWidth)) {
            if (line.length() > 0) {
               lines.add(line.toString());
               line.setLength(0);
            }

            String remainingToken = token;

            while (
               remainingToken.length() > 1
                  && backend.textWidth(remainingToken, textSize) > maximumWidth
            ) {
               int splitIndex = remainingToken.length() - 1;

               while (
                  splitIndex > 1
                     && backend.textWidth(remainingToken.substring(0, splitIndex), textSize)
                        > maximumWidth
               ) {
                  splitIndex--;
               }

               lines.add(remainingToken.substring(0, splitIndex));
               remainingToken = remainingToken.substring(splitIndex);
            }

            line.append(remainingToken);
            continue label50;
         }

         line.setLength(0);
         line.append(candidate);
      }

      if (line.length() > 0) {
         lines.add(line.toString());
      }

      return lines;
   }

   private void layout(sg.UiRenderBackend backend, float screenWidth, float screenHeight) {
      if (!this.rowsPrepared) {
         this.prepareRows(backend);
         this.rowsPrepared = true;
      }

      this.scale = getScreenScale(screenWidth, screenHeight);
      float fixedHeight = getListTop() + LIST_LAYOUT_BOTTOM_PADDING + LIST_LAYOUT_BUTTON_HEIGHT + LIST_LAYOUT_TOP_GAP;
      float availableListHeight = Math.max(MINIMUM_AVAILABLE_LIST_HEIGHT, screenHeight * SCREEN_HEIGHT_OCCUPANCY / this.scale - fixedHeight);
      float totalContentHeight = this.contentHeight + CONTENT_HEIGHT_BOTTOM_PADDING;
      this.listHeight = Math.min(totalContentHeight, availableListHeight);
      this.scrollbarVisible = totalContentHeight > this.listHeight + SCROLLBAR_OVERFLOW_EPSILON;
      this.height = fixedHeight + this.listHeight;
      this.x = (screenWidth - LAYOUT_PANEL_WIDTH * this.scale) / 2.0F;
      this.y = (screenHeight - this.height * this.scale) / 2.0F;
      this.targetScroll = this.clampScroll(this.targetScroll);
   }

   public void scrollToEnd(boolean toBottom) {
      if (this.scrollbarVisible && !this.isClosing()) {
         this.targetScroll = toBottom ? this.getMaximumScroll() : 0.0F;
      }
   }

   public static sg.ChangelogPanel.Notes parseVersionNotes(String markdown, String requestedVersion) {
      if (markdown != null && requestedVersion != null) {
         String version = requestedVersion.strip();
         List<sg.ChangelogPanel.Block> blocks = null;
         String note = "";

         for (String rawLine : markdown.split(LINE_SEPARATOR, -1)) {
            String line = rawLine.replace(BYTE_ORDER_MARK, "").replace(CARRIAGE_RETURN, "").replace(TAB, TAB_EXPANSION);
            String strippedLine = line.strip();
            if (!strippedLine.startsWith(COMMENT_PREFIX)) {
               Matcher versionMatcher = VERSION_HEADER_PATTERN.matcher(strippedLine);
               if (versionMatcher.matches()) {
                  if (blocks != null) {
                     break;
                  }

                  if (versionMatcher.group(1).equals(version)) {
                     blocks = new ArrayList<>();
                     note = versionMatcher.group(2).strip();
                  }
               } else if (blocks != null) {
                  if (strippedLine.isEmpty()) {
                     blocks.add(new sg.ChangelogPanel.Block(sg.ChangelogPanel.Kind.SPACE, ""));
                  } else if (strippedLine.startsWith(GROUP_PREFIX)) {
                     String groupText = strippedLine.replaceFirst(GROUP_PREFIX_PATTERN, "").strip();
                     if (!groupText.isEmpty()) {
                        blocks.add(new sg.ChangelogPanel.Block(sg.ChangelogPanel.Kind.GROUP, groupText));
                     }
                  } else {
                     String bulletText = stripBulletPrefix(strippedLine);
                     if (bulletText != null) {
                        if (!bulletText.isEmpty()) {
                           blocks.add(
                              new sg.ChangelogPanel.Block(
                                 countIndent(line) >= 2 ? sg.ChangelogPanel.Kind.SUB : sg.ChangelogPanel.Kind.ITEM, bulletText
                              )
                           );
                        }
                     } else {
                        blocks.add(new sg.ChangelogPanel.Block(sg.ChangelogPanel.Kind.TEXT, strippedLine));
                     }
                  }
               }
            }
         }

         if (blocks == null) {
            return null;
         }

         List<sg.ChangelogPanel.Block> normalized = normalizeSpaces(blocks);
         boolean hasContent = false;

         for (sg.ChangelogPanel.Block block : normalized) {
            hasContent |= block.kind() != sg.ChangelogPanel.Kind.GROUP;
         }

         return hasContent
            ? new sg.ChangelogPanel.Notes(version, note, normalized)
            : null;
      } else {
         return null;
      }
   }

   public record Block(sg.ChangelogPanel.Kind kind, String text) {
   }

   public enum Kind {
      TEXT,
      GROUP,
      ITEM,
      SUB,
      SPACE;
   }

   public record Notes(String version, String note, List<sg.ChangelogPanel.Block> blocks) {
   }

   public enum Part {
      NONE,
      BOX,
      LIST,
      TRACK,
      THUMB,
      CLOSE,
      BUTTON;
   }

   private static final class Row {
      final sg.ChangelogPanel.Kind kind;
      final String text;
      final int groupIcon;
      List<String> wrappedLines = List.of();
      float y;
      float height;

      Row(sg.ChangelogPanel.Kind kind, String text) {
         this.kind = kind;
         this.text = text;
         this.groupIcon = kind == sg.ChangelogPanel.Kind.GROUP ? sg.ChangelogPanel.getGroupIcon(text) : 0;
      }
   }
}
