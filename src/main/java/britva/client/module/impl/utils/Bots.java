package britva.client.module.impl.utils;

import baritone.api.IBaritone;
import baritone.api.pathing.goals.GoalBlock;
import britva.client.BritvaClient;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.CharTypedEvent;
import britva.client.event.impl.KeyPressEvent;
import britva.client.event.impl.MouseButtonEvent;
import britva.client.event.impl.MouseScrollEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.api.Modules;
import britva.client.module.impl.movement.InvWalk;
import britva.client.module.impl.player.AutoBuy;
import britva.client.module.impl.player.AutoLooter;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.screen.alpha.AlphaNoticeScreen;
import britva.client.screen.basefinder.BaseFinderGui;
import britva.client.screen.changelog.ChangelogScreen;
import britva.client.screen.equalizer.EqualizerGui;
import britva.client.screen.gui.ClickGui;
import britva.client.screen.loot.LootGui;
import britva.client.setting.BooleanSetting;
import britva.client.setting.KeybindSetting;
import britva.client.setting.SliderSetting;
import britva.client.ui.setting.TextSettingComponent;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.scores.Objective;
import sg.DiscordPresenceSettingsScreen;
import sg.ClientTraceLog;
import sg.BotConfigStore;
import sg.SlidingTextRenderer;
import sg.BotViewRenderer;
import sg.BotAccountConfig;
import sg.ContainerItemSearch;
import sg.ExpandablePanelRenderer;
import sg.BotDebugLog;
import sg.NicknameGenerator;
import sg.ShaderGuiDrawing;
import sg.BrewingSupplyPlanner;

public class Bots extends Module {
   private final KeybindSetting menuKeySetting;
   private final SliderSetting scaleSetting;
   private final BooleanSetting traceLogSetting;
   private final BooleanSetting detailedDebugSetting;
   private final SliderSetting botRenderDistanceSetting;
   private final SliderSetting panelXSetting;
   private final SliderSetting panelYSetting;
   private int lastBotRenderDistance;
   private static final float BASE_PANEL_WIDTH = 428.0F;
   private static final float BASE_HEADER_HEIGHT = 26.0F;
   private static final float BASE_PANEL_PADDING = 9.0F;
   private static final float BASE_COLUMN_GAP = 8.0F;
   private static final float BASE_ACCOUNT_COLUMN_WIDTH = 132.0F;
   private static final float BASE_ACCOUNT_ROW_HEIGHT = 30.0F;
   private static final float BASE_INACTIVE_ROW_HEIGHT = 22.0F;
   private static final float BASE_SUBPANEL_RADIUS = 6.0F;
   private static final float BASE_ACTION_BUTTON_HEIGHT = 15.0F;
   private static final float BASE_CHAT_BAR_HEIGHT = 22.0F;
   private static final int MAX_VISIBLE_ACCOUNT_ROWS = 6;
   private static final int INVENTORY_COLUMNS = 9;
   private static final int INVENTORY_SLOTS_COUNT = 28;
   private static final long PREVIEW_DURATION_MILLIS = 20000L;
   private boolean menuOpen;
   private boolean menuKeyWasPressed;
   private BotSession selectedSession;
   private float panelX;
   private float panelY;
   private float targetPanelX;
   private float targetPanelY;
   private float panelVelocityX;
   private float panelVelocityY;
   private float panelTilt;
   private long lastDragUpdateMillis;
   private boolean positionInitialized;
   private boolean dragging;
   private float dragOffsetX;
   private float dragOffsetY;
   private float scale;
   private final ThemeRenderer themeRenderer;
   private final sg.ExpandablePanelRenderer panelRenderer;
   private final Animation menuAnimation;
   private final Animation healthRatioAnimation;
   private final Animation chatPlaceholderAnimation;
   private final Animation previewAnimation;
   private final Animation broadcastAnimation;
   private final Animation dragScaleAnimation;
   private final Animation chatFocusAnimation;
   private final Animation chatCaretAnimation;
   private boolean itemDropPopupRequested;
   private final Animation itemDropPopupAnimation;
   private int itemDropSlot;
   private float itemDropPopupX;
   private float itemDropPopupY;
   private float itemDropPopupWidth;
   private float itemDropPopupHeight;
   private BotSession itemDropSession;
   private final Animation selectedSessionAnimation;
   private boolean selectionAnimationInitialized;
   private final sg.SlidingTextRenderer accountNameRenderer;
   private final sg.SlidingTextRenderer sessionStatusRenderer;
   private final sg.SlidingTextRenderer healthTextRenderer;
   private final sg.SlidingTextRenderer anarchyTextRenderer;
   private final sg.SlidingTextRenderer balanceTextRenderer;
   private final sg.SlidingTextRenderer stageTextRenderer;
   private final sg.SlidingTextRenderer chatSendTextRenderer;
   private float accountScrollTarget;
   private final Animation accountScrollAnimation;
   private float accountScroll;
   private float accountMaxScroll;
   private float moduleScrollTarget;
   private final Animation moduleScrollAnimation;
   private float moduleScroll;
   private float moduleMaxScroll;
   private float moduleViewportX;
   private float moduleViewportY;
   private float moduleViewportWidth;
   private float moduleViewportHeight;
   private boolean moduleScrollbarDragging;
   private float moduleScrollbarGrabY;
   private float moduleScrollbarThumbHeight;
   private float accountViewportX;
   private float accountViewportY;
   private float accountViewportWidth;
   private float accountViewportHeight;
   private final sg.BotViewRenderer botViewRenderer;
   private long previewUntilMillis;
   private int selectedInventorySlot;
   private static final int MIN_NICKNAME_LENGTH = 3;
   private static final int MAX_NICKNAME_LENGTH = 16;
   private final Bots.Field chatField;
   private final Bots.Field nicknameField;
   private final Bots.Field proxyAddressField;
   private final Bots.Field proxyLoginField;
   private final Bots.Field proxyPasswordField;
   private static Bots.Field focusedField;
   private boolean accountDeleteMode;
   private boolean addAccountOpen;
   private boolean proxyEnabled;
   private boolean socks4;
   private final Animation addAccountAnimation;
   private Bots.AnkaMode settingsModule;
   private boolean settingsOpen;
   private BotSession settingsSession;
   private final Animation settingsAnimation;
   private float settingsDialogX;
   private float settingsDialogY;
   private float settingsDialogWidth;
   private float settingsDialogHeight;
   private final Animation addAccountHeightAnimation;
   private final Animation accountDeleteAnimation;
   private float addAccountDialogX;
   private float addAccountDialogY;
   private float addAccountDialogWidth;
   private float addAccountDialogHeight;
   private final Map<String, Animation> keyedAnimations;
   private float chatX;
   private float chatY;
   private float chatWidth;
   private float chatHeight;
   private boolean broadcastChat;
   private Bots.Hit detailsControlHit;
   private long detailsLastClickMillis;
   private static final long DOUBLE_CLICK_INTERVAL_MILLIS = 300L;
   private long accountLastClickMillis;
   private final List<Bots.Hit> leftClickHits;
   private Bots.Hit popupHit;
   private final List<Bots.Hit> rightClickHits;
   private float panelWidth;
   private float panelHeight;
   private static boolean overlayVisible;
   private static final char DIGIT_GROUP_SEPARATOR = ',';
   private final ArrayDeque<float[]> clipStack;
   private final List<Bots.BotSetting> displayedSettings;
   private static final String[][] MODULE_LABEL_PAIRS = new String[][]{
      {Bots.AUTO_CAPTCHA_LABEL_MODULE, Bots.AUTO_CAPTCHA_LABEL},
      {Bots.AUTO_BUY_LABEL_MODULE, Bots.AUTO_BUY_LABEL},
      {Bots.AUTO_SELL_LABEL_MODULE, Bots.AUTO_SELL_LABEL},
      {Bots.AUTO_SETUP_LABEL_MODULE, Bots.AUTO_SETUP_LABEL},
      {Bots.XRAY_LABEL_MODULE, Bots.XRAY_LABEL},
      {Bots.MINE_LABEL_MODULE, Bots.MINE_LABEL},
      {Bots.BREW_LABEL_MODULE, Bots.BREW_LABEL},
      {Bots.POTION_LABEL_MODULE, Bots.POTION_LABEL},
      {Bots.CRAFT_LABEL_MODULE, Bots.CRAFT_LABEL},
      {Bots.EVENT_LOOT_LABEL_MODULE, Bots.EVENT_LOOT_LABEL},
      {Bots.LOOTER_LABEL_MODULE, Bots.LOOTER_LABEL}
   };
   private static final int MODULE_GRID_COLUMNS = 5;
   private static final int MODULE_GRID_ROWS = (MODULE_LABEL_PAIRS.length + 1 + 5 - 1) / 5;
   private static final int VISIBLE_MODULE_GRID_ROWS = Math.min(MODULE_GRID_ROWS, 2);
   private static final String DEFAULT_CAPTCHA_MODULE = "AutoCaptcha";
   private static final String[] MANAGED_MODULE_NAMES = Arrays.stream(MODULE_LABEL_PAIRS)
      .map(modulePair -> (String)modulePair[0])
      .filter(moduleName -> !moduleName.equals(Bots.MANAGED_MODULE_EXCLUDE_NAME))
      .toArray(String[]::new);
   private static final float BASE_PRESS_SCALE = 0.97F;
   private static final long PRESS_RELEASE_DURATION_MILLIS = 160L;
   private long interactionPressedMillis;
   private long interactionReleasedMillis;
   private float interactionX;
   private float interactionY;
   private static final float ACCENT_BRIGHT_LUMINANCE = 0.46F;
   private static final float ACCENT_DARK_LUMINANCE = 0.18F;
   private static final long SETTING_VISIBILITY_DURATION_MILLIS = 320L;
   private static final String MODULE_NAME = "Bots";
   private static final String MODULE_DESCRIPTION = "Панель управления ботами поверх игры";
   private static final String MENU_KEY_LABEL = "Кнопка меню";
   private static final String SCALE_LABEL = "Масштаб";
   private static final float MIN_SCALE = 0.95F;
   private static final float MAX_SCALE = 1.9F;
   private static final float SCALE_STEP = 0.05F;
   private static final String TRACE_LOG_LABEL = "Запись в лог";
   private static final String DETAILED_DEBUG_LABEL = "Подробная отладка";
   private static final String BOT_RENDER_DISTANCE_LABEL = "Прорисовка ботов";
   private static final float MAX_BOT_RENDER_DISTANCE = 12.0F;
   private static final String PANEL_X_LABEL = "Позиция X";
   private static final float DEFAULT_PANEL_X_SETTING = -1.0F;
   private static final float MIN_PANEL_X_SETTING = -1.0F;
   private static final float MAX_PANEL_X_SETTING = 4000.0F;
   private static final String PANEL_Y_LABEL = "Позиция Y";
   private static final float DEFAULT_PANEL_Y_SETTING = -1.0F;
   private static final float MIN_PANEL_Y_SETTING = -1.0F;
   private static final float MAX_PANEL_Y_SETTING = 4000.0F;
   private static final float INITIAL_PANEL_X = -1.0F;
   private static final float INITIAL_PANEL_Y = -1.0F;
   private static final float INITIAL_TARGET_PANEL_X = -1.0F;
   private static final float INITIAL_TARGET_PANEL_Y = -1.0F;
   private static final long MENU_ANIMATION_DURATION_MILLIS = 180L;
   private static final long HEALTH_ANIMATION_DURATION_MILLIS = 260L;
   private static final long CHAT_PLACEHOLDER_DURATION_MILLIS = 200L;
   private static final long PREVIEW_ANIMATION_DURATION_MILLIS = 320L;
   private static final long BROADCAST_ANIMATION_DURATION_MILLIS = 200L;
   private static final long DRAG_SCALE_DURATION_MILLIS = 180L;
   private static final long CHAT_FOCUS_DURATION_MILLIS = 120L;
   private static final long CHAT_CARET_DURATION_MILLIS = 75L;
   private static final long ITEM_DROP_DURATION_MILLIS = 160L;
   private static final long SELECTION_DURATION_MILLIS = 240L;
   private static final long ACCOUNT_NAME_DURATION_MILLIS = 240L;
   private static final float ACCOUNT_NAME_SLIDE_DISTANCE = 5.0F;
   private static final long SESSION_STATUS_DURATION_MILLIS = 240L;
   private static final float SESSION_STATUS_SLIDE_DISTANCE = 4.0F;
   private static final long HEALTH_TEXT_DURATION_MILLIS = 240L;
   private static final float HEALTH_TEXT_SLIDE_DISTANCE = 4.0F;
   private static final long ANARCHY_TEXT_DURATION_MILLIS = 240L;
   private static final float ANARCHY_TEXT_SLIDE_DISTANCE = 4.0F;
   private static final long BALANCE_TEXT_DURATION_MILLIS = 240L;
   private static final float BALANCE_TEXT_SLIDE_DISTANCE = 4.0F;
   private static final long STAGE_TEXT_DURATION_MILLIS = 240L;
   private static final float STAGE_TEXT_SLIDE_DISTANCE = 4.0F;
   private static final long SEND_TEXT_DURATION_MILLIS = 220L;
   private static final float SEND_TEXT_SLIDE_DISTANCE = 4.0F;
   private static final long ACCOUNT_SCROLL_DURATION_MILLIS = 220L;
   private static final long MODULE_SCROLL_DURATION_MILLIS = 220L;
   private static final long ADD_ACCOUNT_DURATION_MILLIS = 180L;
   private static final long SETTINGS_DURATION_MILLIS = 180L;
   private static final long ADD_ACCOUNT_HEIGHT_DURATION_MILLIS = 240L;
   private static final long DELETE_MODE_DURATION_MILLIS = 200L;
   private static final String BOTS_SEARCH_ALIAS = "боты";
   private static final String MULTIACCOUNT_SEARCH_ALIAS = "мультиаккаунт";
   private static final String BOT_MENU_SEARCH_ALIAS = "меню ботов";
   private static final double MOUSE_X_DIVISOR = 2.0;
   private static final double MOUSE_Y_DIVISOR = 2.0;
   private static final float MIN_MENU_VISIBILITY = 0.01F;
   private static final float DRAG_SCALE_AMOUNT = 0.045F;
   private static final float MIN_DRAG_TRANSFORM_PROGRESS = 0.001F;
   private static final float MIN_TILT_TRANSFORM_DEGREES = 0.05F;
   private static final float INITIAL_PANEL_MIN_X = 4.0F;
   private static final float INITIAL_PANEL_MIN_Y = 4.0F;
   private static final float MIN_DRAG_DELTA_SECONDS = 0.001F;
   private static final float MAX_DRAG_DELTA_SECONDS = 0.05F;
   private static final float MILLIS_PER_DRAG_SECOND = 1000.0F;
   private static final float DRAGGING_SPRING_STRENGTH = 48.0F;
   private static final float RELEASED_SPRING_STRENGTH = 34.0F;
   private static final float DRAGGING_SPRING_DAMPING = 11.0F;
   private static final float RELEASED_SPRING_DAMPING = 9.0F;
   private static final float DRAG_FOLLOW_STRENGTH = 1800.0F;
   private static final float MAX_PANEL_TILT_DEGREES = 8.0F;
   private static final float TILT_VELOCITY_SCALE = 0.018F;
   private static final float TILT_SMOOTHING_RATE = 14.0F;
   private static final float PANEL_RIGHT_MARGIN = 4.0F;
   private static final float PANEL_BOTTOM_MARGIN = 4.0F;
   private static final float TARGET_MIN_X = 4.0F;
   private static final float TARGET_MAX_X_FLOOR = 4.0F;
   private static final float TARGET_MIN_Y = 4.0F;
   private static final float TARGET_MAX_Y_FLOOR = 4.0F;
   private static final double MOUSE_BUTTON_X_DIVISOR = 2.0;
   private static final double MOUSE_BUTTON_Y_DIVISOR = 2.0;
   private static final float MODULE_SCROLLBAR_HIT_PADDING = 5.0F;
   private static final float TEXT_FIELD_CURSOR_PADDING = 6.0F;
   private static final long DETAILS_DOUBLE_CLICK_INTERVAL_MILLIS = 300L;
   private static final float SCALE_SCROLL_INCREMENT = 0.05F;
   private static final float SCALE_SCROLL_DECREMENT = -0.05F;
   private static final float ACCOUNT_SCROLL_STEP = 30.0F;
   private static final float MODULE_SCROLL_BUTTON_HEIGHT = 15.0F;
   private static final float MODULE_SCROLL_ROW_GAP = 6.0F;
   private static final String CLIPBOARD_LINE_BREAK = "\n";
   private static final String CLIPBOARD_SPACE = " ";
   private static final String FORMAT_NON_DIGIT_PATTERN = "[^0-9]";
   private static final String INSERT_NON_DIGIT_PATTERN = "[^0-9]";
   private static final float CURSOR_LOOKUP_FONT_SIZE = 5.5F;
   private static final String MISSING_NICKNAME_MESSAGE = "§c[Bot] Впиши ник";
   private static final String SHORT_NICKNAME_MESSAGE = "§c[Bot] Ник короче 3 символов — такого аккаунта не бывает";
   private static final String LONG_NICKNAME_MESSAGE = "§c[Bot] Ник длиннее 16 символов — это лимит Minecraft";
   private static final String PROXY_ADDRESS_SEPARATOR = ":";
   private static final String INVALID_PROXY_MESSAGE = "§c[Bot] Прокси нужен в виде адрес:порт";
   private static final String SOCKS4_DESCRIPTION = "SOCKS4 ";
   private static final String SOCKS5_DESCRIPTION = "SOCKS5 ";
   private static final String NO_PROXY_DESCRIPTION = "без прокси";
   private static final float BASE_VISIBLE_ACCOUNT_ROWS = 6.0F;
   private static final float BASE_VISIBLE_ACCOUNT_ROW_HEIGHT = 30.0F;
   private static final float ACCOUNT_CONTENT_ROW_HEIGHT = 30.0F;
   private static final float INACTIVE_ACCOUNT_HEADER_HEIGHT = 16.0F;
   private static final float INACTIVE_ACCOUNT_CONTENT_ROW_HEIGHT = 22.0F;
   private static final float ACCOUNT_LIST_HEIGHT_ROW_HEIGHT = 30.0F;
   private static final float ACCOUNT_LIST_HEIGHT_INACTIVE_HEADER = 16.0F;
   private static final float ACCOUNT_LIST_HEIGHT_INACTIVE_ROW = 22.0F;
   private static final float ACCOUNT_SCROLL_RESERVED_MARGIN = 6.0F;
   private static final float PANEL_WIDTH = 428.0F;
   private static final float PANEL_HEADER_HEIGHT = 26.0F;
   private static final float PANEL_TOP_PADDING = 9.0F;
   private static final float PANEL_CHAT_HEIGHT = 22.0F;
   private static final float PANEL_BOTTOM_PADDING = 9.0F;
   private static final float PANEL_RADIUS = 9.0F;
   private static final float PANEL_CONTENT_HEADER_HEIGHT = 26.0F;
   private static final float PANEL_CONTENT_TOP_GAP = 9.0F;
   private static final float ACCOUNT_COLUMN_X_OFFSET = 9.0F;
   private static final float ACCOUNT_COLUMN_WIDTH = 132.0F;
   private static final float DETAILS_COLUMN_X_OFFSET = 9.0F;
   private static final float DETAILS_ACCOUNT_COLUMN_WIDTH = 132.0F;
   private static final float DETAILS_COLUMN_GAP = 8.0F;
   private static final float CHAT_BAR_X_PADDING = 9.0F;
   private static final float CHAT_BAR_TOP_GAP = 4.0F;
   private static final float CHAT_BAR_SIDE_PADDING = 9.0F;
   private static final float CHAT_BAR_RADIUS = 9.0F;
   private static final float DETAILS_BASE_PANEL_WIDTH = 428.0F;
   private static final float DETAILS_BASE_ACCOUNT_WIDTH = 132.0F;
   private static final float DETAILS_SIDE_PADDING = 9.0F;
   private static final float DETAILS_COLUMN_WIDTH_GAP = 8.0F;
   private static final float PANEL_HEADER_RENDER_HEIGHT = 26.0F;
   private static final float PANEL_TITLE_FONT_SIZE = 8.0F;
   private static final String PANEL_TITLE = "Боты";
   private static final float PANEL_TITLE_X_PADDING = 9.0F;
   private static final float ACCOUNT_COUNT_FONT_SIZE = 7.0F;
   private static final float ACCOUNT_COUNT_RIGHT_PADDING = 9.0F;
   private static final float ACCOUNT_COUNT_WIDTH_FONT_SIZE = 7.0F;
   private static final float ACCOUNT_ROW_HEIGHT = 30.0F;
   private static final float INACTIVE_ACCOUNT_ROW_HEIGHT = 22.0F;
   private static final float ACCOUNT_LIST_RADIUS = 6.0F;
   private static final float EMPTY_ACCOUNT_FONT_SIZE = 6.0F;
   private static final String EMPTY_ACCOUNT_TEXT = "Нет аккаунтов";
   private static final float EMPTY_ACCOUNT_Y_OFFSET = 16.0F;
   private static final float ACCOUNT_CLIP_VERTICAL_INSET = 4.0F;
   private static final float ACCOUNT_START_Y_INSET = 3.0F;
   private static final float SELECTION_X_INSET = 3.0F;
   private static final float SELECTION_WIDTH_INSET = 6.0F;
   private static final float SELECTION_RADIUS = 4.0F;
   private static final float SELECTION_DRAW_X_INSET = 3.0F;
   private static final float SELECTION_DRAW_Y_INSET = 5.0F;
   private static final float SELECTION_HEIGHT_INSET = 10.0F;
   private static final float ACCOUNT_ROW_X_PADDING = 3.0F;
   private static final float ACCOUNT_ROW_WIDTH_INSET = 6.0F;
   private static final float INACTIVE_HEADER_FONT_SIZE = 5.0F;
   private static final String INACTIVE_ACCOUNTS_TEXT = "Не запущены";
   private static final float INACTIVE_HEADER_X_PADDING = 7.0F;
   private static final float INACTIVE_HEADER_Y_PADDING = 6.0F;
   private static final float INACTIVE_HEADER_HEIGHT = 16.0F;
   private static final float INACTIVE_NAME_FONT_SIZE = 6.0F;
   private static final float INACTIVE_NAME_X_PADDING = 7.0F;
   private static final float INACTIVE_ACTION_WIDTH = 48.0F;
   private static final float INACTIVE_ACTION_RIGHT_PADDING = 7.0F;
   private static final float INACTIVE_ACTION_HEIGHT = 13.0F;
   private static final String DELETE_ACCOUNT_ACTION_TEXT = "удалить";
   private static final String START_ACCOUNT_ACTION_TEXT = "запустить";
   private static final float ACCOUNT_SCROLLBAR_TRAVEL_INSET = 8.0F;
   private static final float ACCOUNT_SCROLLBAR_MIN_THUMB_HEIGHT = 12.0F;
   private static final float ACCOUNT_SCROLLBAR_RIGHT_INSET = 3.0F;
   private static final float ACCOUNT_SCROLLBAR_TOP_INSET = 4.0F;
   private static final float ACCOUNT_SCROLLBAR_WIDTH = 1.5F;
   private static final float ACCOUNT_SCROLLBAR_RADIUS = 0.75F;
   private static final float ACCOUNT_RENDER_ROW_HEIGHT = 30.0F;
   private static final float DELETE_MODE_MIN_PROGRESS = 0.01F;
   private static final float DELETE_ROW_RADIUS = 4.0F;
   private static final float DELETE_ROW_ALPHA_SCALE = 40.0F;
   private static final float DELETE_MARKER_RIGHT_OFFSET = 10.0F;
   private static final float DELETE_MARKER_BASE_SCALE = 0.6F;
   private static final float DELETE_MARKER_PROGRESS_SCALE = 0.4F;
   private static final float DELETE_MARKER_FONT_SIZE = 6.0F;
   private static final String DELETE_MARKER_TEXT = "L";
   private static final float DELETE_MARKER_X_OFFSET = 10.0F;
   private static final float DELETE_MARKER_ALPHA_SCALE = 255.0F;
   private static final float ACCOUNT_NAME_X_PADDING = 7.0F;
   private static final float ACCOUNT_NAME_Y_OFFSET = 5.0F;
   private static final float ACCOUNT_NAME_MARKER_WIDTH = 3.0F;
   private static final float ACCOUNT_NAME_MARKER_HEIGHT = 3.0F;
   private static final float ACCOUNT_NAME_MARKER_RADIUS = 1.5F;
   private static final float ACCOUNT_NAME_FONT_SIZE = 6.5F;
   private static final float ACCOUNT_NAME_TRUNCATE_FONT_SIZE = 6.5F;
   private static final float ACCOUNT_NAME_RESERVED_WIDTH = 28.0F;
   private static final float ACCOUNT_NAME_RENDER_X_PADDING = 14.0F;
   private static final float ACCOUNT_NAME_RENDER_Y_OFFSET = 4.0F;
   private static final String CONTROLLED_ACCOUNT_TEXT = "ты играешь";
   private static final String CONNECTING_ACCOUNT_TEXT = "подключение";
   private static final float ACCOUNT_STATUS_FONT_SIZE = 5.5F;
   private static final float ACCOUNT_STATUS_TRUNCATE_FONT_SIZE = 5.5F;
   private static final float ACCOUNT_STATUS_RESERVED_WIDTH = 18.0F;
   private static final float ACCOUNT_STATUS_X_PADDING = 14.0F;
   private static final float ACCOUNT_STATUS_Y_OFFSET = 5.0F;
   private static final float ACCOUNT_INDICATOR_RIGHT_PADDING = 8.0F;
   private static final float ACCOUNT_INDICATOR_Y_OFFSET = 1.5F;
   private static final float ACCOUNT_INDICATOR_WIDTH = 3.0F;
   private static final float ACCOUNT_INDICATOR_HEIGHT = 3.0F;
   private static final float ACCOUNT_INDICATOR_RADIUS = 1.5F;
   private static final float ACCOUNT_FOOTER_HEIGHT = 15.0F;
   private static final float ACCOUNT_FOOTER_EXTRA_HEIGHT = 8.0F;
   private static final float ACCOUNT_FOOTER_BUTTON_HEIGHT = 15.0F;
   private static final float ACCOUNT_FOOTER_BUTTON_GAP = 4.0F;
   private static final float ACCOUNT_FOOTER_SIDE_INSET = 6.0F;
   private static final float ACCOUNT_FOOTER_BUTTON_X_INSET = 3.0F;
   private static final String ADD_ACCOUNT_ACTION_TEXT = "+ добавить";
   private static final String DELETE_MODE_ACTIVE_TEXT = "готово";
   private static final String DELETE_MODE_INACTIVE_TEXT = "удалить";
   private static final String DELETE_MODE_ANIMATION_KEY = "delmode";
   private static final String PRIMARY_DELETE_FORBIDDEN_MESSAGE = "§c[Bot] Основной аккаунт удалить нельзя";
   private static final float MIN_ADD_ACCOUNT_VISIBILITY = 0.01F;
   private static final float ADD_ACCOUNT_OVERLAY_RADIUS = 9.0F;
   private static final float ADD_ACCOUNT_DIALOG_WIDTH = 236.0F;
   private static final float ADD_ACCOUNT_PROXY_HEIGHT = 190.0F;
   private static final float ADD_ACCOUNT_SIMPLE_HEIGHT = 104.0F;
   private static final float ADD_ACCOUNT_HEIGHT_INIT_THRESHOLD = 0.01F;
   private static final float ADD_ACCOUNT_DIALOG_SCALE_BASE = 0.94F;
   private static final float ADD_ACCOUNT_DIALOG_SCALE_PROGRESS = 0.06F;
   private static final float ADD_ACCOUNT_DIALOG_RADIUS = 7.0F;
   private static final float ADD_ACCOUNT_HEADER_Y_OFFSET = 7.0F;
   private static final float ADD_ACCOUNT_CONTENT_Y_OFFSET = 12.0F;
   private static final float ADD_ACCOUNT_HEADER_FONT_SIZE = 7.5F;
   private static final String ADD_ACCOUNT_TITLE = "Добавить бота";
   private static final float ADD_ACCOUNT_HEADER_X_PADDING = 12.0F;
   private static final float ADD_ACCOUNT_HEADER_HEIGHT = 14.0F;
   private static final float RANDOM_NICKNAME_BUTTON_WIDTH = 52.0F;
   private static final float NICKNAME_INPUT_HEIGHT = 16.0F;
   private static final float NICKNAME_INPUT_GAP = 4.0F;
   private static final float NICKNAME_RIGHT_PADDING = 12.0F;
   private static final float NICKNAME_INPUT_X_PADDING = 12.0F;
   private static final float NICKNAME_INPUT_RESERVED_WIDTH = 24.0F;
   private static final String NICKNAME_PLACEHOLDER = "Ник аккаунта";
   private static final String RANDOM_NICKNAME_GLYPH = "рандом";
   private static final float NICKNAME_ROW_HEIGHT = 22.0F;
   private static final float PROXY_LABEL_FONT_SIZE = 5.5F;
   private static final String PROXY_LABEL = "Прокси";
   private static final float PROXY_LABEL_X_PADDING = 12.0F;
   private static final float PROXY_LABEL_Y_OFFSET = 7.0F;
   private static final float PROXY_BUTTON_HEIGHT = 40.0F;
   private static final float PROXY_BUTTON_RIGHT_PADDING = 12.0F;
   private static final float PROXY_BUTTON_TOTAL_RIGHT_INSET = 4.0F;
   private static final float PROXY_PROTOCOL_BUTTON_Y_OFFSET = 14.0F;
   private static final String PROXY_ENABLED_ANIMATION_KEY = "нет";
   private static final float PROXY_PROTOCOL_GAP = 4.0F;
   private static final float PROXY_ENABLED_BUTTON_Y_OFFSET = 14.0F;
   private static final String PROXY_ENABLED_ANIMATION_LABEL = "да";
   private static final float PROXY_TOGGLE_ROW_HEIGHT = 22.0F;
   private static final float PROXY_PROTOCOL_RIGHT_PADDING = 12.0F;
   private static final float PROXY_PROTOCOL_TOTAL_RIGHT_INSET = 4.0F;
   private static final float PROXY_PROTOCOL_FONT_SIZE = 5.5F;
   private static final String PROXY_PROTOCOL_LABEL = "Тип";
   private static final float PROXY_PROTOCOL_X_PADDING = 12.0F;
   private static final float PROXY_PROTOCOL_Y_OFFSET = 7.0F;
   private static final float SOCKS5_BUTTON_Y_OFFSET = 14.0F;
   private static final String SOCKS5_BUTTON_TEXT = "SOCKS5";
   private static final float SOCKS_PROTOCOL_BUTTON_GAP = 4.0F;
   private static final float SOCKS4_BUTTON_Y_OFFSET = 14.0F;
   private static final String SOCKS4_BUTTON_TEXT = "SOCKS4";
   private static final float PROXY_ADDRESS_ROW_HEIGHT = 20.0F;
   private static final float PROXY_ADDRESS_X_PADDING = 12.0F;
   private static final float PROXY_ADDRESS_RESERVED_WIDTH = 24.0F;
   private static final float PROXY_ADDRESS_INPUT_HEIGHT = 16.0F;
   private static final String PROXY_ADDRESS_PLACEHOLDER = "Адрес:порт";
   private static final float PROXY_LOGIN_ROW_HEIGHT = 20.0F;
   private static final float PROXY_LOGIN_X_PADDING = 12.0F;
   private static final float PROXY_LOGIN_RESERVED_WIDTH = 24.0F;
   private static final float PROXY_LOGIN_INPUT_HEIGHT = 16.0F;
   private static final String PROXY_LOGIN_PLACEHOLDER = "Логин (необязательно)";
   private static final float PROXY_PASSWORD_ROW_HEIGHT = 20.0F;
   private static final float PROXY_PASSWORD_X_PADDING = 12.0F;
   private static final float PROXY_PASSWORD_RESERVED_WIDTH = 24.0F;
   private static final float PROXY_PASSWORD_INPUT_HEIGHT = 16.0F;
   private static final String PROXY_PASSWORD_PLACEHOLDER = "Пароль (необязательно)";
   private static final float ADD_ACCOUNT_PROXY_EXTRA_HEIGHT = 22.0F;
   private static final float ADD_ACCOUNT_FOOTER_BUTTON_HEIGHT = 16.0F;
   private static final float ADD_ACCOUNT_FOOTER_BUTTON_RESERVED_WIDTH = 28.0F;
   private static final float ADD_ACCOUNT_CANCEL_X_PADDING = 12.0F;
   private static final String ADD_ACCOUNT_CANCEL_TEXT = "отмена";
   private static final float ADD_ACCOUNT_CANCEL_HEIGHT = 16.0F;
   private static final String ADD_ACCOUNT_SAVE_TEXT = "готово";
   private static final float ADD_ACCOUNT_SAVE_X_PADDING = 12.0F;
   private static final float ADD_ACCOUNT_SAVE_HEIGHT = 16.0F;
   private static final String FALLBACK_LOOTER_MODE = "Warden";
   private static final String LOOTER_LOOKUP_FAILURE_MODE = "Warden";
   private static final String XRAY_ANARCHY_ONE_LABEL = "Анархия 1";
   private static final String XRAY_ANARCHY_ONE_PLACEHOLDER = "например 215";
   private static final String XRAY_ANARCHY_TWO_LABEL = "Анархия 2";
   private static final String XRAY_ANARCHY_TWO_PLACEHOLDER = "например 503";
   private static final String MINE_ANARCHY_ONE_LABEL = "Анархия 1";
   private static final String MINE_ANARCHY_ONE_PLACEHOLDER = "например 215";
   private static final String MINE_ANARCHY_TWO_LABEL = "Анархия 2";
   private static final String MINE_ANARCHY_TWO_PLACEHOLDER = "например 503";
   private static final String MINE_ANARCHY_THREE_LABEL = "Анархия 3";
   private static final String MINE_ANARCHY_THREE_PLACEHOLDER = "например 509";
   private static final String BREW_SELL_LABEL = "Продавать сваренное";
   private static final String BREW_POTION_LABEL = "Зелье";
   private static final String BREW_SELL_COUNT_LABEL = "Кол-во для продажи";
   private static final String BREW_SELL_COUNT_PLACEHOLDER = "от 1 до 64";
   private static final String BREW_SELL_PRICE_LABEL = "Цена за 1 шт";
   private static final String BREW_SELL_PRICE_PLACEHOLDER = "например 5000";
   private static final String CRAFT_ITEM_LABEL = "Крафт";
   private static final String CRAFT_FIREWORK_MODE = "Фейерверк";
   private static final String CRAFT_EXPERIENCE_MODE = "Опыт";
   private static final String CRAFT_GOLDEN_APPLE_MODE = "Золотое яблоко";
   private static final String CRAFT_ENCHANTED_APPLE_MODE = "Чарка";
   private static final String CRAFT_EMERALD_SWORD_MODE = "Изумрудный меч";
   private static final String CRAFT_TIER_WHITE_MODE = "Таер вайт";
   private static final String CRAFT_SELL_LABEL = "Продавать готовое";
   private static final String CRAFT_SELL_COUNT_LABEL = "Кол-во для продажи";
   private static final String CRAFT_SELL_COUNT_PLACEHOLDER = "от 1 до 64";
   private static final String CRAFT_SELL_PRICE_LABEL = "Цена за 1 шт";
   private static final String CRAFT_SELL_PRICE_PLACEHOLDER = "например 2499";
   private static final String LOOTER_MODE_LABEL = "Режим";
   private static final String LOOTER_WARDEN_MODE = "Warden";
   private static final String LOOTER_END_MODE = "End";
   private static final String LOOTER_FARM_ANARCHY_LABEL = "Анархия фарма";
   private static final String LOOTER_FARM_ANARCHY_PLACEHOLDER = "например 215";
   private static final String LOOTER_SAVE_ANARCHY_LABEL = "Анархия сейва";
   private static final String LOOTER_SAVE_ANARCHY_PLACEHOLDER = "например 503";
   private static final String POTION_SELL_LABEL = "Продавать скрещенное";
   private static final String POTION_MODE_LABEL = "Режим";
   private static final String POTION_SPEED_MODE = "Скорка 3";
   private static final String POTION_STRENGTH_MODE = "Силка 3";
   private static final String POTION_STRENGTH_SPEED_MODE = "Силка+Скорка";
   private static final String POTION_HEAL_REGEN_MODE = "Исцел+Реген";
   private static final String POTION_SELL_COUNT_LABEL = "Кол-во для продажи";
   private static final String POTION_SELL_COUNT_PLACEHOLDER = "от 1 до 64";
   private static final String POTION_SELL_PRICE_LABEL = "Цена за 1 шт";
   private static final String POTION_SELL_PRICE_PLACEHOLDER = "например 5000";
   private static final String ANARCHY_SETTING_LABEL_PREFIX = "Анархия";
   private static final String MISSING_ANARCHIES_MESSAGE = "§c[Bot] Заполни все анархии";
   private static final String DUPLICATE_ANARCHIES_MESSAGE = "§c[Bot] Анархии должны быть разными";
   private static final float MIN_SETTINGS_VISIBILITY = 0.01F;
   private static final float SETTINGS_OVERLAY_RADIUS = 9.0F;
   private static final float SETTINGS_DIALOG_WIDTH = 214.0F;
   private static final float SETTINGS_HEADER_HEIGHT = 56.0F;
   private static final float SETTINGS_ROW_STRIDE = 24.0F;
   private static final float SETTINGS_FOOTER_HEIGHT = 22.0F;
   private static final float SETTINGS_SCALE_BASE = 0.94F;
   private static final float SETTINGS_SCALE_PROGRESS = 0.06F;
   private static final float SETTINGS_PANEL_RADIUS = 7.0F;
   private static final float SETTINGS_OUTLINE_RADIUS = 7.0F;
   private static final float SETTINGS_HEADER_Y_OFFSET = 12.0F;
   private static final float SETTINGS_TITLE_FONT_SIZE = 7.5F;
   private static final float SETTINGS_TITLE_X_PADDING = 12.0F;
   private static final float SETTINGS_TITLE_HEIGHT = 13.0F;
   private static final float SETTINGS_SUBTITLE_FONT_SIZE = 5.0F;
   private static final String SETTINGS_SUBTITLE = "Настройки этого аккаунта, не общие";
   private static final float SETTINGS_SUBTITLE_X_PADDING = 12.0F;
   private static final float SETTINGS_SUBTITLE_HEIGHT = 10.0F;
   private static final float SETTINGS_ROW_RESERVED_WIDTH = 24.0F;
   private static final float SETTINGS_ROW_HEIGHT = 18.0F;
   private static final float MIN_SETTING_ROW_VISIBILITY = 0.01F;
   private static final float SETTING_ROW_INTERACTIVE_VISIBILITY = 0.9F;
   private static final float SETTING_ROW_SCALE_CENTER_X_PADDING = 12.0F;
   private static final float SETTING_ROW_SCALE_BASE = 0.9F;
   private static final float SETTING_ROW_SCALE_PROGRESS = 0.1F;
   private static final float MODE_SETTING_X_PADDING = 12.0F;
   private static final float MODE_SETTING_HIT_X_PADDING = 12.0F;
   private static final float STRING_SETTING_X_PADDING = 12.0F;
   private static final float BOOLEAN_SETTING_X_PADDING = 12.0F;
   private static final float BOOLEAN_SETTING_HIT_X_PADDING = 12.0F;
   private static final float SETTINGS_ROW_GAP = 6.0F;
   private static final float SETTINGS_FOOTER_BUTTON_HEIGHT = 16.0F;
   private static final float SETTINGS_FOOTER_RESERVED_WIDTH = 28.0F;
   private static final float SETTINGS_CANCEL_X_PADDING = 12.0F;
   private static final String SETTINGS_CANCEL_TEXT = "отмена";
   private static final float SETTINGS_SAVE_X_PADDING = 16.0F;
   private static final String SETTINGS_SAVE_TEXT = "готово";
   private static final float SETTINGS_CANCEL_HIT_X_PADDING = 12.0F;
   private static final float SETTINGS_SAVE_HIT_X_PADDING = 16.0F;
   private static final long TEXT_FIELD_FOCUS_DURATION_MILLIS = 220L;
   private static final float TEXT_FIELD_RADIUS = 4.0F;
   private static final float TEXT_FIELD_ALPHA_BASE = 8.0F;
   private static final float TEXT_FIELD_FOCUS_ALPHA = 8.0F;
   private static final float TEXT_FIELD_OUTLINE_RADIUS = 4.0F;
   private static final float TEXT_FIELD_FONT_SIZE = 5.5F;
   private static final float TEXT_FIELD_TEXT_X_PADDING = 6.0F;
   private static final String PASSWORD_MASK = "*";
   private static final float FIELD_SELECTION_Y_PADDING = 3.0F;
   private static final float FIELD_SELECTION_HEIGHT_INSET = 6.0F;
   private static final float FIELD_SELECTION_OUTLINE_Y_PADDING = 3.0F;
   private static final float FIELD_SELECTION_OUTLINE_HEIGHT_INSET = 6.0F;
   private static final float FIELD_SELECTION_OUTLINE_WIDTH = 0.5F;
   private static final long FIELD_CARET_BLINK_MILLIS = 520L;
   private static final long FIELD_CARET_BLINK_MODULUS = 2L;
   private static final float FIELD_CARET_Y_PADDING = 3.0F;
   private static final float FIELD_CARET_WIDTH = 0.8F;
   private static final float FIELD_CARET_HEIGHT_INSET = 6.0F;
   private static final float DETAILS_MODULE_BUTTON_HEIGHT = 15.0F;
   private static final float DETAILS_MODULE_ROW_GAP = 6.0F;
   private static final float DETAILS_ACTION_ROW_HEIGHT = 15.0F;
   private static final float DETAILS_HEADER_HEIGHT = 64.0F;
   private static final float DETAILS_FOOTER_HEIGHT = 8.0F;
   private static final float INVENTORY_SLOT_LEFT_RESERVED = 16.0F;
   private static final float INVENTORY_SLOT_RIGHT_RESERVED = 16.0F;
   private static final float INVENTORY_GRID_COLUMNS = 9.0F;
   private static final float INVENTORY_TITLE_HEIGHT = 8.0F;
   private static final float INVENTORY_ARMOR_GAP = 4.0F;
   private static final float INVENTORY_MAIN_ROWS = 3.0F;
   private static final float INVENTORY_HOTBAR_GAP = 6.0F;
   private static final float INVENTORY_BOTTOM_HEIGHT = 12.0F;
   private static final float DETAILS_PANEL_RADIUS = 6.0F;
   private static final float NO_SELECTED_ACCOUNT_FONT_SIZE = 6.0F;
   private static final String NO_SELECTED_ACCOUNT_TEXT = "Выбери аккаунт слева";
   private static final float DETAILS_CONTENT_TOP = 8.0F;
   private static final float DETAILS_ACCOUNT_NAME_FONT_SIZE = 8.0F;
   private static final float DETAILS_ACCOUNT_NAME_X_PADDING = 8.0F;
   private static final float DETAILS_ACCOUNT_NAME_Y_OFFSET = 4.0F;
   private static final String DETAILS_CONTROLLED_ACCOUNT_TEXT = "на экране";
   private static final String DETAILS_BACKGROUND_ACCOUNT_TEXT = "в фоне";
   private static final String DETAILS_DISCONNECTED_ACCOUNT_TEXT = "не в игре";
   private static final float DETAILS_STATUS_FONT_SIZE = 5.5F;
   private static final float DETAILS_STATUS_RIGHT_PADDING = 8.0F;
   private static final float DETAILS_STATUS_Y_OFFSET = 4.0F;
   private static final float DETAILS_HEADER_STRIDE = 18.0F;
   private static final float DETAILS_HEALTH_X_PADDING = 8.0F;
   private static final float DETAILS_HEALTH_WIDTH_INSET = 16.0F;
   private static final float DETAILS_HEALTH_HEIGHT = 12.0F;
   private static final float DETAILS_STAT_CARDS_X_PADDING = 8.0F;
   private static final float DETAILS_STAT_CARDS_WIDTH_INSET = 16.0F;
   private static final float DETAILS_STAT_CARDS_HEIGHT = 26.0F;
   private static final float DETAILS_INVENTORY_CLIP_X_PADDING = 8.0F;
   private static final float DETAILS_INVENTORY_CLIP_WIDTH_INSET = 16.0F;
   private static final float PREVIEW_HIDE_INVENTORY_THRESHOLD = 0.999F;
   private static final float DETAILS_INVENTORY_X_PADDING = 8.0F;
   private static final float DETAILS_INVENTORY_WIDTH_INSET = 16.0F;
   private static final float MIN_PREVIEW_VISIBILITY = 0.001F;
   private static final float DETAILS_PREVIEW_X_PADDING = 8.0F;
   private static final float DETAILS_PREVIEW_Y_OFFSET = 5.0F;
   private static final float DETAILS_PREVIEW_WIDTH_INSET = 16.0F;
   private static final float DETAILS_PREVIEW_HEIGHT_INSET = 15.0F;
   private static final float DETAILS_ACTIONS_X_PADDING = 8.0F;
   private static final float DETAILS_ACTIONS_WIDTH_INSET = 16.0F;
   private static final float DETAILS_ACTION_ROW_BUTTON_HEIGHT = 15.0F;
   private static final float DETAILS_ACTION_ROW_GAP = 6.0F;
   private static final float DETAILS_MODULE_GRID_X_PADDING = 8.0F;
   private static final float DETAILS_MODULE_GRID_WIDTH_INSET = 16.0F;
   private static final float DETAILS_MODULE_GRID_BUTTON_HEIGHT = 15.0F;
   private static final float DETAILS_MODULE_GRID_ROW_GAP = 6.0F;
   private static final float DETAILS_LITE_PREVIEW_X_PADDING = 8.0F;
   private static final float DETAILS_LITE_PREVIEW_WIDTH_INSET = 16.0F;
   private static final float DEFAULT_MAX_HEALTH = 20.0F;
   private static final String MISSING_HEALTH_TEXT = "—";
   private static final float HEALTH_LABEL_FONT_SIZE = 5.5F;
   private static final float HEALTH_LABEL_WIDTH_FONT_SIZE = 5.5F;
   private static final float HEALTH_LABEL_GAP = 6.0F;
   private static final float HEALTH_BAR_Y_OFFSET = 1.5F;
   private static final float HEALTH_BAR_HEIGHT = 3.0F;
   private static final float HEALTH_BAR_RADIUS = 1.5F;
   private static final float GREEN_HEALTH_THRESHOLD = 0.5F;
   private static final float YELLOW_HEALTH_THRESHOLD = 0.25F;
   private static final float MIN_HEALTH_FILL_VISIBILITY = 0.001F;
   private static final float HEALTH_FILL_Y_OFFSET = 1.5F;
   private static final float HEALTH_FILL_HEIGHT = 3.0F;
   private static final float HEALTH_FILL_RADIUS = 1.5F;
   private static final float STAT_CARD_GAP = 5.0F;
   private static final float STAT_CARD_COUNT = 3.0F;
   private static final String ANARCHY_STAT_LABEL = "анархия";
   private static final String BALANCE_STAT_LABEL = "баланс";
   private static final String STAGE_STAT_LABEL = "стадия";
   private static final float STAT_CARD_HEIGHT = 22.0F;
   private static final float STAT_CARD_RADIUS = 4.0F;
   private static final float STAT_CARD_LABEL_FONT_SIZE = 5.0F;
   private static final float STAT_CARD_LABEL_Y_OFFSET = 4.0F;
   private static final float STAT_CARD_VALUE_FONT_SIZE = 6.0F;
   private static final float STAT_CARD_TRUNCATE_FONT_SIZE = 6.0F;
   private static final float STAT_CARD_VALUE_RESERVED_WIDTH = 6.0F;
   private static final float STAT_CARD_VALUE_Y_OFFSET = 15.0F;
   private static final float INVENTORY_TITLE_FONT_SIZE = 5.0F;
   private static final String INVENTORY_TITLE = "Инвентарь";
   private static final float INVENTORY_RENDER_TITLE_HEIGHT = 8.0F;
   private static final float INVENTORY_ARMOR_MAIN_GAP = 4.0F;
   private static final float INVENTORY_SEPARATOR_SIZE = 0.5F;
   private static final float INVENTORY_MAIN_HOTBAR_GAP = 4.0F;
   private static final float SELECTED_HOTBAR_OUTLINE_RADIUS = 3.0F;
   private static final float INVENTORY_SLOT_RADIUS = 3.0F;
   private static final float ITEM_INSET_RATIO = 0.12F;
   private static final float DURABILITY_WIDTH_INSET = 4.0F;
   private static final float DURABILITY_Y_INSET = 3.5F;
   private static final float DURABILITY_BACKGROUND_HEIGHT = 1.5F;
   private static final float DURABILITY_BACKGROUND_RADIUS = 0.75F;
   private static final float DURABILITY_FILL_HEIGHT = 1.5F;
   private static final float DURABILITY_FILL_RADIUS = 0.75F;
   private static final float DURABILITY_RED_SCALE = 255.0F;
   private static final float DURABILITY_GREEN_SCALE = 230.0F;
   private static final float ITEM_COUNT_FONT_SIZE = 5.0F;
   private static final float ITEM_COUNT_WIDTH_FONT_SIZE = 5.0F;
   private static final float ITEM_COUNT_Y_INSET = 6.0F;
   private static final float SELECTED_SLOT_OUTLINE_RADIUS = 3.0F;
   private static final float ITEM_DROP_POPUP_WIDTH = 40.0F;
   private static final float ITEM_DROP_POPUP_HEIGHT = 12.0F;
   private static final float ITEM_DROP_POPUP_RIGHT_INSET = 9.0F;
   private static final float MIN_ITEM_DROP_POPUP_VISIBILITY = 0.01F;
   private static final float ITEM_DROP_POPUP_SCALE_BASE = 0.9F;
   private static final float ITEM_DROP_POPUP_SCALE_PROGRESS = 0.1F;
   private static final String ITEM_DROP_ACTION_TEXT = "выкинуть";
   private static final float PREVIEW_RADIUS = 4.0F;
   private static final float PREVIEW_MISSING_FONT_SIZE = 6.0F;
   private static final String PREVIEW_MISSING_TEXT = "Нет данных";
   private static final float PROJECTED_FRONT_DEPTH_THRESHOLD = 0.5F;
   private static final float MIN_PROJECTED_BOX_WIDTH = 1.5F;
   private static final float PROJECTED_WIDTH_HEIGHT_FACTOR = 0.42F;
   private static final float FIRST_PROJECTED_RADIUS_DIVISOR = 3.0F;
   private static final float SECOND_PROJECTED_RADIUS_DIVISOR = 3.0F;
   private static final float MIN_ENTITY_LABEL_BOX_HEIGHT = 6.0F;
   private static final float ENTITY_LABEL_FONT_SIZE = 4.5F;
   private static final float ENTITY_LABEL_TRUNCATE_FONT_SIZE = 4.5F;
   private static final float ENTITY_LABEL_MAX_WIDTH_DIVISOR = 3.0F;
   private static final float ENTITY_LABEL_Y_INSET = 5.0F;
   private static final long MILLIS_PER_PREVIEW_SECOND = 1000L;
   private static final float PREVIEW_POSITION_FONT_SIZE = 5.5F;
   private static final float PREVIEW_POSITION_X_PADDING = 5.0F;
   private static final float PREVIEW_POSITION_Y_INSET = 9.0F;
   private static final float ACTION_BUTTON_HEIGHT = 15.0F;
   private static final float ACTION_BUTTON_GAP = 5.0F;
   private static final float ACTION_BUTTON_COUNT = 3.0F;
   private static final String CONTROLLED_ACTION_TEXT = "на экране";
   private static final String PLAY_ACTION_TEXT = "играть";
   private static final String LOADING_ACTION_TEXT = "загрузка";
   private static final String HUB_ACTION_TEXT = "выйти в /hub";
   private static final String STOP_FOLLOW_ACTION_TEXT = "остановить";
   private static final String START_FOLLOW_ACTION_TEXT = "за мной";
   private static final String DISCONNECT_ACTION_TEXT = "отключить";
   private static final float MODULE_GRID_GAP = 5.0F;
   private static final float MODULE_BUTTON_HEIGHT = 15.0F;
   private static final float MODULE_ROW_GAP = 6.0F;
   private static final float MODULE_VIEWPORT_BOTTOM_INSET = 6.0F;
   private static final float MODULE_CONTENT_BOTTOM_INSET = 6.0F;
   private static final float MODULE_SCROLLBAR_RESERVED_WIDTH = 4.0F;
   private static final float MODULE_COLUMN_GAP_MULTIPLIER = 4.0F;
   private static final float MODULE_GRID_COLUMN_COUNT = 5.0F;
   private static final float MODULE_CULLING_TOP_MARGIN = 0.5F;
   private static final float MODULE_CULLING_BOTTOM_MARGIN = 0.5F;
   private static final float MODULE_INTERACTIVE_TOP_MARGIN = 0.5F;
   private static final float MODULE_INTERACTIVE_BOTTOM_MARGIN = 0.5F;
   private static final float AFK_CULLING_TOP_MARGIN = 0.5F;
   private static final float AFK_CULLING_BOTTOM_MARGIN = 0.5F;
   private static final String ANTI_AFK_LABEL = "антиафк";
   private static final float AFK_INTERACTIVE_TOP_MARGIN = 0.5F;
   private static final float AFK_INTERACTIVE_BOTTOM_MARGIN = 0.5F;
   private static final float MODULE_SCROLLBAR_RIGHT_INSET = 1.5F;
   private static final float MODULE_SCROLL_TRACK_WIDTH = 1.5F;
   private static final float MODULE_SCROLL_TRACK_RADIUS = 0.75F;
   private static final float MODULE_SCROLL_MIN_THUMB_HEIGHT = 8.0F;
   private static final float MODULE_SCROLL_THUMB_WIDTH = 1.5F;
   private static final float MODULE_SCROLL_THUMB_RADIUS = 0.75F;
   private static final float LITE_PREVIEW_GAP = 5.0F;
   private static final float LITE_PREVIEW_HEIGHT = 15.0F;
   private static final String LITE_ENABLED_TEXT = "экономия · вкл";
   private static final String LITE_DISABLED_TEXT = "экономия";
   private static final String INVENTORY_PREVIEW_TEXT = "инвентарь";
   private static final String BOT_SCREEN_PREVIEW_TEXT = "экран бота";
   private static final String PREVIEW_ANIMATION_KEY = "preview";
   private static final String HUB_COMMAND = "/hub";
   private static final long PENDING_FOLLOW_EXPIRY_MILLIS = 60000L;
   private static final float SESSION_MODULE_BUTTON_HEIGHT = 15.0F;
   private static final String XRAY_SETTINGS_MODULE = "XrayBaritone";
   private static final String MINE_SETTINGS_MODULE = "MineBaritone";
   private static final String BREW_SETTINGS_MODULE = "AutoBrewing";
   private static final String CRAFT_SETTINGS_MODULE = "ItemCrafter";
   private static final String POTION_SETTINGS_MODULE = "PotionCombiner";
   private static final String LOOTER_SETTINGS_MODULE = "AutoLooter";
   private static final float SETTINGS_MARKER_SIZE = 2.2F;
   private static final float SETTINGS_MARKER_RIGHT_PADDING = 3.0F;
   private static final float SETTINGS_MARKER_Y_PADDING = 3.0F;
   private static final float CHAT_INPUT_BASE_HEIGHT = 22.0F;
   private static final float CHAT_INPUT_HEIGHT_INSET = 4.0F;
   private static final float CHAT_SEND_WIDTH = 86.0F;
   private static final float CHAT_INPUT_RESERVED_GAP = 10.0F;
   private static final float CHAT_FOCUS_SCALE_BASE = 0.985F;
   private static final float CHAT_FOCUS_SCALE_PROGRESS = 0.015F;
   private static final float CHAT_INPUT_RADIUS = 4.0F;
   private static final float CHAT_INPUT_ALPHA_BASE = 8.0F;
   private static final float CHAT_INPUT_FOCUS_ALPHA = 6.0F;
   private static final float CHAT_INPUT_OUTLINE_RADIUS = 4.0F;
   private static final float CHAT_FONT_SIZE = 5.5F;
   private static final float CHAT_TEXT_PADDING = 6.0F;
   private static final float MIN_CHAT_PLACEHOLDER_VISIBILITY = 0.01F;
   private static final String CHAT_PLACEHOLDER = "Напиши сообщение";
   private static final float CHAT_PLACEHOLDER_ALPHA_SCALE = 150.0F;
   private static final float CHAT_SELECTION_Y_PADDING = 3.0F;
   private static final float CHAT_SELECTION_HEIGHT_INSET = 6.0F;
   private static final float CHAT_SELECTION_OUTLINE_Y_PADDING = 3.0F;
   private static final float CHAT_SELECTION_OUTLINE_HEIGHT_INSET = 6.0F;
   private static final float CHAT_SELECTION_OUTLINE_WIDTH = 0.5F;
   private static final float MIN_CHAT_CARET_VISIBILITY = 0.01F;
   private static final long CHAT_CARET_BLINK_MILLIS = 520L;
   private static final long CHAT_CARET_BLINK_MODULUS = 2L;
   private static final float INACTIVE_CHAT_CARET_BLINK_ALPHA = 0.45F;
   private static final float CHAT_CARET_Y_PADDING = 3.0F;
   private static final float CHAT_CARET_WIDTH = 0.8F;
   private static final float CHAT_CARET_HEIGHT_INSET = 6.0F;
   private static final float CHAT_CARET_ALPHA = 255.0F;
   private static final float CHAT_SEND_ACTION_WIDTH = 86.0F;
   private static final float COMBINED_CHAT_RESERVED_GAP = 10.0F;
   private static final float CHAT_BROADCAST_GAP = 4.0F;
   private static final float CHAT_BROADCAST_RADIUS = 3.5F;
   private static final float CHAT_BROADCAST_GLYPH_FONT_SIZE = 6.0F;
   private static final String CHAT_BROADCAST_GLYPH = "j";
   private static final float CHAT_SEND_BUTTON_RADIUS = 3.5F;
   private static final float CHAT_SEND_LABEL_FONT_SIZE = 5.5F;
   private static final String BROADCAST_SEND_TEXT = "от всех ботов";
   private static final String SESSION_SEND_TEXT = "от лица бота";
   private static final float MATERIAL_PANEL_ALPHA = 255.0F;
   private static final float MATERIAL_PANEL_STYLE_SUBTRACT = 66.0F;
   private static final long STATE_BUTTON_DURATION_MILLIS = 180L;
   private static final long PRESS_RELEASE_END_MILLIS = 160L;
   private static final float PRESS_RELEASE_DURATION_FLOAT = 160.0F;
   private static final double PRESS_RELEASE_PI = Math.PI;
   private static final double PRESS_RELEASE_FREQUENCY = 1.5;
   private static final float PRESS_SCALE_AMOUNT = 0.029999971F;
   private static final float PRESS_DARKEN_AMOUNT = 0.18F;
   private static final float BUTTON_RADIUS = 3.5F;
   private static final float BUTTON_FONT_SIZE = 5.5F;
   private static final float BUTTON_TRUNCATE_FONT_SIZE = 5.5F;
   private static final float BUTTON_TEXT_INSET = 4.0F;
   private static final float BRIGHT_LUMINANCE_THRESHOLD = 0.46F;
   private static final float BRIGHT_LUMINANCE_ORIGIN = 0.46F;
   private static final float BRIGHT_LUMINANCE_SPAN = 0.53999996F;
   private static final float MAX_ACCENT_DARKEN = 0.75F;
   private static final float DARK_LUMINANCE_THRESHOLD = 0.18F;
   private static final float DARK_LUMINANCE_ORIGIN = 0.18F;
   private static final float DARK_LUMINANCE_SPAN = 0.18F;
   private static final float MAX_ACCENT_BRIGHTEN = 0.4F;
   private static final float LUMINANCE_RED_WEIGHT = 0.299F;
   private static final float LUMINANCE_GREEN_WEIGHT = 0.587F;
   private static final float LUMINANCE_BLUE_WEIGHT = 0.114F;
   private static final float LUMINANCE_SCALE = 255.0F;
   private static final long ACCENT_CYCLE_MILLIS = 2000L;
   private static final float BUTTON_BRIGHT_THRESHOLD = 0.5F;
   private static final float ALPHA_DARKEN_WEIGHT_SCALE = 120.0F;
   private static final float BUTTON_BRIGHT_ORIGIN = 0.5F;
   private static final float BUTTON_BRIGHT_SPAN = 0.5F;
   private static final float MAX_BUTTON_DARKEN = 0.75F;
   private static final float MIN_DARKEN_PROGRESS = 0.001F;
   private static final String AUTO_SELL_MODULE = "AutoSell";
   private static final String ACTIVE_SELL_STAGE_TOKEN = "продаж";
   private static final String ACTIVE_SETUP_STAGE_TOKEN = "сетап";
   private static final String ANARCHY_OBJECTIVE_FIND_TOKEN = "Анархия-";
   private static final String ANARCHY_OBJECTIVE_SKIP_PREFIX = "Анархия-";
   private static final String DISCONNECTED_SESSION_STATUS = "не в игре";
   private static final String HUB_SESSION_STATUS = "хаб";
   private static final String NETHER_SESSION_STATUS = "незер";
   private static final String LIMBO_SESSION_STATUS = "лимбо";
   private static final String UNKNOWN_SESSION_STATUS = "неизвестно";
   private static final String DISCONNECTED_ANARCHY_TEXT = "не в игре";
   private static final String HUB_ANARCHY_TEXT = "хаб";
   private static final String NETHER_ANARCHY_TEXT = "незер";
   private static final String LIMBO_ANARCHY_TEXT = "лимбо";
   private static final String UNKNOWN_ANARCHY_TEXT = "неизвестно";
   private static final String UNKNOWN_BALANCE_TEXT = "неизвестно";
   private static final int MILLION_BALANCE_THRESHOLD = 1000000;
   private static final String MILLION_BALANCE_FORMAT = "%.1fM";
   private static final float MILLION_BALANCE_DIVISOR = 1000000.0F;
   private static final String THOUSAND_BALANCE_FORMAT = "%.1fk";
   private static final float THOUSAND_BALANCE_DIVISOR = 1000.0F;
   private static final String ACTIVE_STAGE_TEXT = "работает";
   private static final String INACTIVE_STAGE_TEXT = "выключен";
   private static final String MANAGED_MODULE_EXCLUDE_NAME = "AutoCaptcha";
   private static final long ACCOUNT_PREVIEW_DURATION_MILLIS = 20000L;
   private static final String LITE_ENABLED_FORMATTED_TEXT = "§aвкл";
   private static final String LITE_DISABLED_FORMATTED_TEXT = "§cвыкл";
   private static final String BOOLEAN_FALSE_ENCODED = "0";
   private static final String BOOLEAN_TRUE_ENCODED = "1";
   private static final String ENCHANTED_APPLE_SELL_COUNT_MODE = "Чарка";
   private static final String GOLDEN_APPLE_SELL_COUNT_MODE = "Золотое яблоко";
   private static final String TIER_CRAFT_MODE_PREFIX = "Таер";
   private static final String BOOLEAN_SETTER_TRUE_ENCODED = "1";
   private static final String BOOLEAN_GETTER_TRUE_ENCODED = "1";
   private static final String BOOLEAN_GETTER_FALSE_ENCODED = "0";
   private static final long ACCOUNT_DOUBLE_CLICK_INTERVAL_MILLIS = 300L;
   private static final String AUTO_CAPTCHA_LABEL_MODULE = "AutoCaptcha";
   private static final String AUTO_CAPTCHA_LABEL = "капча";
   private static final String AUTO_BUY_LABEL_MODULE = "AutoBuy";
   private static final String AUTO_BUY_LABEL = "автобай";
   private static final String AUTO_SELL_LABEL_MODULE = "AutoSell";
   private static final String AUTO_SELL_LABEL = "автоселл";
   private static final String AUTO_SETUP_LABEL_MODULE = "AutoSetup";
   private static final String AUTO_SETUP_LABEL = "автосетап";
   private static final String XRAY_LABEL_MODULE = "XrayBaritone";
   private static final String XRAY_LABEL = "хрей";
   private static final String MINE_LABEL_MODULE = "MineBaritone";
   private static final String MINE_LABEL = "шахта";
   private static final String BREW_LABEL_MODULE = "AutoBrewing";
   private static final String BREW_LABEL = "варка";
   private static final String POTION_LABEL_MODULE = "PotionCombiner";
   private static final String POTION_LABEL = "зелья";
   private static final String CRAFT_LABEL_MODULE = "ItemCrafter";
   private static final String CRAFT_LABEL = "крафт";
   private static final String EVENT_LOOT_LABEL_MODULE = "AutoEventLoot";
   private static final String EVENT_LOOT_LABEL = "ивенты";
   private static final String LOOTER_LABEL_MODULE = "AutoLooter";
   private static final String LOOTER_LABEL = "лутер";

   private void saveNewAccount() {
      String nickname = this.nicknameField.text.trim();
      if (nickname.isEmpty()) {
         ClientChat.send(MISSING_NICKNAME_MESSAGE);
      } else if (nickname.length() < 3) {
         ClientChat.send(SHORT_NICKNAME_MESSAGE);
      } else if (nickname.length() > 16) {
         ClientChat.send(LONG_NICKNAME_MESSAGE);
      } else if (this.proxyEnabled && !this.proxyAddressField.text.contains(PROXY_ADDRESS_SEPARATOR)) {
         ClientChat.send(INVALID_PROXY_MESSAGE);
      } else {
         sg.BotConfigStore.getInstance()
            .addOrUpdateConnection(nickname, "", this.proxyEnabled, this.socks4, this.proxyAddressField.text, this.proxyLoginField.text, this.proxyPasswordField.text);
         ClientChat.send(
            "§a[Bot] Добавлен "
               + nickname
               + " §7("
               + (this.proxyEnabled ? (this.socks4 ? SOCKS4_DESCRIPTION : SOCKS5_DESCRIPTION) + this.proxyAddressField.text.trim() : NO_PROXY_DESCRIPTION)
               + ")"
         );
         this.addAccountOpen = false;
         this.focusField((Bots.Field)null);
      }
   }

   private void renderBotPreview(
      float x,
      float y,
      float width,
      float height,
      BotSession session,
      float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         PREVIEW_RADIUS * this.scale,
         ColorUtils.argb(8, 8, 9, scaleAlpha(235, alpha))
      );
      int textureId = this.botViewRenderer.textureId(session);
      if (textureId < 0) {
         Fonts.SUS_MEDIUM
            .get(PREVIEW_MISSING_FONT_SIZE * this.scale)
            .drawStringCenteredBoth(
               PREVIEW_MISSING_TEXT,
               x + width / 2.0F,
               y + height / 2.0F,
               this.themeRenderer.subduedTextColor(alphaByte)
            );
      } else {
         sg.ShaderGuiDrawing.Texture.draw(
            textureId,
            x,
            y,
            width,
            height,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
         ClientLevel level = session.getLevel();
         if (level != null) {
            for (Entity entity : level.entitiesForRendering()) {
               if (entity != session.getPlayer()) {
                  float[] projectedBounds = this.botViewRenderer.projectEntity(session, entity);
                  if (projectedBounds != null) {
                     boolean inFront = projectedBounds[2] > PROJECTED_FRONT_DEPTH_THRESHOLD;
                     float entityBoxHeight = Math.max(
                        2.0F * this.scale, Math.min(height, projectedBounds[3] * height)
                     );
                     float entityBoxWidth = Math.max(MIN_PROJECTED_BOX_WIDTH * this.scale, entityBoxHeight * PROJECTED_WIDTH_HEIGHT_FACTOR);
                     float entityBoxX = x
                        + projectedBounds[0] * width
                        - entityBoxWidth / 2.0F;
                     float entityBoxY = y
                        + projectedBounds[1] * height
                        - entityBoxHeight / 2.0F;
                     sg.ShaderGuiDrawing.Rounded.draw(
                        entityBoxX,
                        entityBoxY,
                        entityBoxWidth,
                        entityBoxHeight,
                        entityBoxWidth / FIRST_PROJECTED_RADIUS_DIVISOR,
                        inFront
                           ? ColorUtils.argb(255, 255, 255, scaleAlpha(190, alpha))
                           : ColorUtils.argb(220, 80, 80, scaleAlpha(170, alpha))
                     );
                     sg.ShaderGuiDrawing.RoundedOutline.draw(
                        entityBoxX,
                        entityBoxY,
                        entityBoxWidth,
                        entityBoxHeight,
                        entityBoxWidth / SECOND_PROJECTED_RADIUS_DIVISOR,
                        ColorUtils.argb(0, 0, 0, scaleAlpha(140, alpha)),
                        1.0F
                     );
                     if (inFront && entityBoxHeight > MIN_ENTITY_LABEL_BOX_HEIGHT * this.scale) {
                        Fonts.SUS_MEDIUM
                           .get(ENTITY_LABEL_FONT_SIZE * this.scale)
                           .drawStringHorizontallyCentered(
                              this.truncateText(entity.getName().getString(), ENTITY_LABEL_TRUNCATE_FONT_SIZE * this.scale, width / ENTITY_LABEL_MAX_WIDTH_DIVISOR),
                              x + projectedBounds[0] * width,
                              entityBoxY - ENTITY_LABEL_Y_INSET * this.scale,
                              this.themeRenderer.white(alphaByte)
                           );
                     }
                  }
               }
            }
         }

         LocalPlayer player = session.getPlayer();
         long previewSecondsRemaining = Math.max(0L, this.previewUntilMillis - System.currentTimeMillis()) / MILLIS_PER_PREVIEW_SECOND + 1L;
         String positionText = player == null
            ? ""
            : player.getBlockX()
               + " "
               + player.getBlockY()
               + " "
               + player.getBlockZ()
               + "   "
               + previewSecondsRemaining
               + "с";
         Fonts.SUS_MEDIUM
            .get(PREVIEW_POSITION_FONT_SIZE * this.scale)
            .drawString(
               positionText,
               x + PREVIEW_POSITION_X_PADDING * this.scale,
               y + height - PREVIEW_POSITION_Y_INSET * this.scale,
               this.themeRenderer.subduedTextColor(alphaByte)
            );
      }
   }

   private void grabMouseIfNoScreen() {
      if (mc.screen == null && !mc.mouseHandler.isMouseGrabbed() && mc.player != null) {
         mc.mouseHandler.grabMouse();
      }
   }

   private void renderSessionHealth(
      float x, float y, float width, BotSession session, float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      LocalPlayer player = session.getPlayer();
      float health = player == null ? 0.0F : player.getHealth();
      float maxHealth = player == null ? DEFAULT_MAX_HEALTH : Math.max(1.0F, player.getMaxHealth());
      this.healthRatioAnimation.animateTo(Math.max(0.0F, Math.min(1.0F, health / maxHealth)));
      float healthProgress = this.healthRatioAnimation.getValue();
      String healthText = player == null
         ? MISSING_HEALTH_TEXT
         : Math.round(health) + " / " + Math.round(maxHealth);
      this.healthTextRenderer
         .renderLeft(
            Fonts.SUS_MEDIUM,
            HEALTH_LABEL_FONT_SIZE * this.scale,
            healthText,
            x,
            y + 2.0F * this.scale,
            this.themeRenderer.subduedTextColor(alphaByte)
         );
      float labelWidth = Fonts.SUS_MEDIUM.get(HEALTH_LABEL_WIDTH_FONT_SIZE * this.scale).stringWidth(healthText) + HEALTH_LABEL_GAP * this.scale;
      float barX = x + labelWidth;
      float barWidth = width - labelWidth;
      sg.ShaderGuiDrawing.Rounded.draw(
         barX,
         y + HEALTH_BAR_Y_OFFSET * this.scale,
         barWidth,
         HEALTH_BAR_HEIGHT * this.scale,
         HEALTH_BAR_RADIUS * this.scale,
         ColorUtils.argb(255, 255, 255, scaleAlpha(18, alpha))
      );
      int barColor = healthProgress > GREEN_HEALTH_THRESHOLD
         ? ColorUtils.argb(90, 200, 120, alphaByte)
         : (
            healthProgress > YELLOW_HEALTH_THRESHOLD
               ? ColorUtils.argb(220, 180, 70, alphaByte)
               : ColorUtils.argb(215, 75, 75, alphaByte)
         );
      if (healthProgress > MIN_HEALTH_FILL_VISIBILITY) {
         sg.ShaderGuiDrawing.Rounded.draw(
            barX,
            y + HEALTH_FILL_Y_OFFSET * this.scale,
            barWidth * healthProgress,
            HEALTH_FILL_HEIGHT * this.scale,
            HEALTH_FILL_RADIUS * this.scale,
            barColor
         );
      }
   }

   private void renderSessionSettings(float alpha) {
      this.settingsAnimation.animateTo(this.settingsOpen ? 1.0F : 0.0F);
      float openProgress = this.settingsAnimation.getValue();
      if (!(openProgress <= MIN_SETTINGS_VISIBILITY) && this.settingsSession != null) {
         float dialogAlpha = alpha * openProgress;
         int alphaByte = scaleAlpha(255, dialogAlpha);
         sg.ShaderGuiDrawing.Rounded.draw(this.panelX, this.panelY, this.panelWidth, this.panelHeight, SETTINGS_OVERLAY_RADIUS * this.scale, ColorUtils.argb(0, 0, 0, scaleAlpha(150, dialogAlpha)));
         float dialogWidth = SETTINGS_DIALOG_WIDTH * this.scale;
         float visibleRows = 0.0F;

         for (Bots.BotSetting visibleSetting : this.displayedSettings) {
            visibleRows += this.settingVisibilityProgress(visibleSetting);
         }

         float dialogHeight = SETTINGS_HEADER_HEIGHT * this.scale + visibleRows * SETTINGS_ROW_STRIDE * this.scale + SETTINGS_FOOTER_HEIGHT * this.scale;
         float dialogX = this.panelX + (this.panelWidth - dialogWidth) / 2.0F;
         float dialogY = this.panelY + (this.panelHeight - dialogHeight) / 2.0F;
         this.settingsDialogX = dialogX;
         this.settingsDialogY = dialogY;
         this.settingsDialogWidth = dialogWidth;
         this.settingsDialogHeight = dialogHeight;
         if (this.settingsOpen) {
            this.leftClickHits.clear();
            this.popupHit = null;
            this.rightClickHits.clear();
         }

         GuiTransform.pushScale(
            dialogX + dialogWidth / 2.0F,
            dialogY + dialogHeight / 2.0F,
            SETTINGS_SCALE_BASE + SETTINGS_SCALE_PROGRESS * openProgress
         );

         try {
            sg.ShaderGuiDrawing.Rounded.draw(
               dialogX,
               dialogY,
               dialogWidth,
               dialogHeight,
               SETTINGS_PANEL_RADIUS * this.scale,
               ColorUtils.argb(18, 18, 20, scaleAlpha(250, dialogAlpha))
            );
            sg.ShaderGuiDrawing.RoundedOutline.draw(
               dialogX,
               dialogY,
               dialogWidth,
               dialogHeight,
               SETTINGS_OUTLINE_RADIUS * this.scale,
               this.getContrastAccentColor(scaleAlpha(90, dialogAlpha)),
               1.0F
            );

            String moduleLabel = switch (this.settingsModule) {
               case MINE -> "Шахта · " + this.settingsSession.getNickname();
               case BREW -> "Варка · " + this.settingsSession.getNickname();
               case CRAFT -> "Крафт · " + this.settingsSession.getNickname();
               case POTION -> "Зелья · " + this.settingsSession.getNickname();
               case LOOTER -> "Лутер · " + this.settingsSession.getNickname();
               default -> "Хрей · " + this.settingsSession.getNickname();
            };
            float rowY = dialogY + SETTINGS_HEADER_Y_OFFSET * this.scale;
            Fonts.SUS_MEDIUM
               .get(SETTINGS_TITLE_FONT_SIZE * this.scale)
               .drawStringVerticallyCentered(
                  moduleLabel,
                  dialogX + SETTINGS_TITLE_X_PADDING * this.scale,
                  rowY,
                  this.themeRenderer.white(alphaByte)
               );
            rowY += SETTINGS_TITLE_HEIGHT * this.scale;
            Fonts.SUS_MEDIUM
               .get(SETTINGS_SUBTITLE_FONT_SIZE * this.scale)
               .drawString(SETTINGS_SUBTITLE, dialogX + SETTINGS_SUBTITLE_X_PADDING * this.scale, rowY, this.themeRenderer.subduedTextColor(scaleAlpha(150, dialogAlpha)));
            rowY += SETTINGS_SUBTITLE_HEIGHT * this.scale;
            float rowWidth = dialogWidth - SETTINGS_ROW_RESERVED_WIDTH * this.scale;
            float rowHeight = SETTINGS_ROW_HEIGHT * this.scale;

            for (Bots.BotSetting setting : this.displayedSettings) {
               float visibilityProgress = this.settingVisibilityProgress(setting);
               if (!setting.visibility.get() && setting.textField != null && focusedField == setting.textField) {
                  this.focusField((Bots.Field)null);
               }

               if (!(visibilityProgress <= MIN_SETTING_ROW_VISIBILITY)) {
                  float rowAlpha = dialogAlpha * visibilityProgress;
                  boolean rowInteractive = this.settingsOpen && visibilityProgress > SETTING_ROW_INTERACTIVE_VISIBILITY;
                  GuiTransform.pushScale(
                     dialogX + SETTING_ROW_SCALE_CENTER_X_PADDING * this.scale + rowWidth / 2.0F,
                     rowY + rowHeight / 2.0F,
                     SETTING_ROW_SCALE_BASE + SETTING_ROW_SCALE_PROGRESS * visibilityProgress
                  );

                  try {
                     switch (setting.settingKind) {
                        case MODE:
                           String[] modes = setting.modes;
                           int selectedModeIndex = setting.getSelectedModeIndex();
                           this.renderButton(
                              dialogX + MODE_SETTING_X_PADDING * this.scale,
                              rowY,
                              rowWidth,
                              rowHeight,
                              setting.label + ": " + modes[selectedModeIndex],
                              this.getContrastAccentColor(scaleAlpha(160, rowAlpha)),
                              rowAlpha,
                              true
                           );
                           if (rowInteractive) {
                              this.registerClippedHit(
                                 new Bots.Hit(
                                    dialogX + MODE_SETTING_HIT_X_PADDING * this.scale,
                                    rowY,
                                    rowWidth,
                                    rowHeight,
                                    () -> setting.value = modes[(setting.getSelectedModeIndex() + 1)
                                       % modes.length]
                                 )
                              );
                              this.rightClickHits
                                 .add(
                                    new Bots.Hit(
                                       dialogX + STRING_SETTING_X_PADDING * this.scale,
                                       rowY,
                                       rowWidth,
                                       rowHeight,
                                       () -> setting.value = modes[(
                                             setting.getSelectedModeIndex() - 1 + modes.length
                                          )
                                          % modes.length]
                                    )
                                 );
                           }
                           break;
                        case BOOL:
                           this.renderInteractiveToggle(
                              dialogX + BOOLEAN_SETTING_X_PADDING * this.scale,
                              rowY,
                              rowWidth,
                              rowHeight,
                              setting.label,
                              setting.isBooleanEnabled(),
                              rowAlpha,
                              rowInteractive,
                              () -> setting.value = setting.isBooleanEnabled() ? BOOLEAN_FALSE_ENCODED : BOOLEAN_TRUE_ENCODED
                           );
                           break;
                        case STRING:
                           this.renderTextField(
                              setting.textField,
                              dialogX + BOOLEAN_SETTING_HIT_X_PADDING * this.scale,
                              rowY,
                              rowWidth,
                              rowHeight,
                              setting.label + " · " + setting.placeholder,
                              false,
                              rowAlpha
                           );
                     }
                  } finally {
                     GuiTransform.pop();
                  }

                  rowY += (rowHeight + SETTINGS_ROW_GAP * this.scale) * visibilityProgress;
               }
            }

            rowY += 2.0F * this.scale;
            float footerHeight = SETTINGS_FOOTER_BUTTON_HEIGHT * this.scale;
            float footerButtonWidth = (dialogWidth - SETTINGS_FOOTER_RESERVED_WIDTH * this.scale) / 2.0F;
            this.renderButton(
               dialogX + SETTINGS_CANCEL_X_PADDING * this.scale,
               rowY,
               footerButtonWidth,
               footerHeight,
               SETTINGS_CANCEL_TEXT,
               ColorUtils.argb(255, 255, 255, scaleAlpha(14, dialogAlpha)),
               dialogAlpha,
               true
            );
            this.renderButton(
               dialogX + SETTINGS_SAVE_X_PADDING * this.scale + footerButtonWidth,
               rowY,
               footerButtonWidth,
               footerHeight,
               SETTINGS_SAVE_TEXT,
               this.getContrastAccentColor(alphaByte),
               dialogAlpha,
               true
            );
            if (this.settingsOpen) {
               this.registerClippedHit(
                  new Bots.Hit(
                     dialogX + SETTINGS_CANCEL_HIT_X_PADDING * this.scale,
                     rowY,
                     footerButtonWidth,
                     footerHeight,
                     () -> {
                        this.settingsOpen = false;
                        this.focusField((Bots.Field)null);
                     }
                  )
               );
               this.registerClippedHit(
                  new Bots.Hit(
                     dialogX + SETTINGS_SAVE_HIT_X_PADDING * this.scale + footerButtonWidth,
                     rowY,
                     footerButtonWidth,
                     footerHeight,
                     this::saveSessionSettings
                  )
               );
               this.registerClippedHit(new Bots.Hit(dialogX, dialogY, dialogWidth, dialogHeight, () -> {}));
            }
         } finally {
            GuiTransform.pop();
         }
      }
   }

   private void drawMaterialPanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha
   ) {
      this.themeRenderer.drawMaterialPanel(x, y, width, height, radius, alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(12, 12, 12, scaleAlpha(Math.round(MATERIAL_PANEL_ALPHA - MATERIAL_PANEL_STYLE_SUBTRACT * this.themeRenderer.materialStyleProgress()), alpha))
      );
   }

   private float getAccountFooterHeight() {
      return ACCOUNT_FOOTER_HEIGHT * this.scale + ACCOUNT_FOOTER_EXTRA_HEIGHT * this.scale;
   }

   private void openAddAccountDialog() {
      this.addAccountOpen = true;
      this.accountDeleteMode = false;
      this.nicknameField.setText("");
      this.proxyAddressField.setText("");
      this.proxyLoginField.setText("");
      this.proxyPasswordField.setText("");
      this.proxyEnabled = false;
      this.socks4 = false;
      this.focusField(this.nicknameField);
   }

   private boolean ownsManagedModule(BotSession session) {
      for (String moduleName : MANAGED_MODULE_NAMES) {
         Module module = this.findModule(moduleName);
         if (module != null && BotSessionManager.getInstance().isModuleActiveForSession(session, module)) {
            return true;
         }
      }

      return false;
   }

   private void renderToggleButton(
      float x,
      float y,
      float width,
      float height,
      String label,
      boolean enabled,
      float alpha,
      Runnable action
   ) {
      this.renderInteractiveToggle(
         x,
         y,
         width,
         height,
         label,
         enabled,
         alpha,
         this.addAccountOpen || this.settingsOpen,
         action
      );
   }

   private void renderLiteAndPreviewButtons(
      float x, float y, float width, BotSession session, float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      float gap = LITE_PREVIEW_GAP * this.scale;
      float buttonWidth = (width - gap) / 2.0F;
      float buttonHeight = LITE_PREVIEW_HEIGHT * this.scale;
      boolean controlled = session == BotSessionManager.getInstance().getControlledSession();
      boolean lite = session.isLiteMode();
      boolean liteInteractive = controlled;
      this.renderAnimatedStateButton(
         x,
         y,
         buttonWidth,
         buttonHeight,
         lite ? LITE_ENABLED_TEXT : LITE_DISABLED_TEXT,
         "lite:" + session.getNickname(),
         lite,
         ColorUtils.argb(220, 180, 70, alphaByte),
         ColorUtils.argb(255, 255, 255, scaleAlpha(liteInteractive ? 14 : 8, alpha)),
         alpha,
         liteInteractive
      );
      if (liteInteractive) {
         this.registerClippedHit(new Bots.Hit(x, y, buttonWidth, buttonHeight, () -> {
            session.setLiteMode(!session.isLiteMode());
            session.sendClientInformation();
            ClientChat.send("§7[Bot] " + session.getNickname() + " экономия: " + (session.isLiteMode() ? LITE_ENABLED_FORMATTED_TEXT : LITE_DISABLED_FORMATTED_TEXT));
         }));
      }

      float previewButtonX = x + buttonWidth + gap;
      boolean previewActive = this.previewUntilMillis > System.currentTimeMillis();
      boolean previewReady = session.getPlayer() != null
         && session.getLevel() != null;
      this.renderAnimatedStateButton(
         previewButtonX,
         y,
         buttonWidth,
         buttonHeight,
         previewActive ? INVENTORY_PREVIEW_TEXT : BOT_SCREEN_PREVIEW_TEXT,
         PREVIEW_ANIMATION_KEY,
         previewActive,
         this.getContrastAccentColor(alphaByte),
         ColorUtils.argb(255, 255, 255, scaleAlpha(previewReady ? 14 : 8, alpha)),
         alpha,
         previewReady
      );
      if (previewReady) {
         this.registerClippedHit(
            new Bots.Hit(
               previewButtonX,
               y,
               buttonWidth,
               buttonHeight,
               () -> this.previewUntilMillis = previewActive ? 0L : System.currentTimeMillis() + ACCOUNT_PREVIEW_DURATION_MILLIS
            )
         );
      }
   }

   private void endInteractionPress() {
      if (this.interactionPressedMillis != 0L) {
         this.interactionReleasedMillis = System.currentTimeMillis();
      }

      this.interactionPressedMillis = 0L;
   }

   private BotSession selectVisibleSession(List<BotSession> sessions) {
      if (this.selectedSession != null && sessions.contains(this.selectedSession)) {
         return this.selectedSession;
      }

      for (BotSession session : sessions) {
         if (session != BotSessionManager.getInstance().getControlledSession()) {
            return session;
         }
      }

      return sessions.isEmpty() ? null : sessions.get(0);
   }

   private boolean hasVisibleTextFocus() {
      if (focusedField != null) {
         return true;
      } else if (mc.screen instanceof ChatScreen) {
         return true;
      } else if (TextSettingComponent.isAnyInputFocused()) {
         return true;
      } else if (sg.DiscordPresenceSettingsScreen.isEditingText()) {
         return true;
      } else if (BaseFinderGui.isCurrentInputFocused()) {
         return true;
      } else if (sg.ContainerItemSearch.isCurrentSearchFocused()) {
         return true;
      } else if (EqualizerGui.isNameFocused()) {
         return true;
      } else {
         return LootGui.isSearchFocused() ? true : ClickGui.isSearchFocused();
      }
   }

   private void updateMouseGrab() {
      if (mc.screen == null) {
         if (this.menuOpen && mc.mouseHandler.isMouseGrabbed()) {
            mc.mouseHandler.releaseMouse();
         } else if (!this.menuOpen) {
            this.grabMouseIfNoScreen();
         }
      }
   }

   private boolean isSessionInLimbo(BotSession session) {
      LocalPlayer player = session.getPlayer();
      ClientLevel level = session.getLevel();
      if (player != null && level != null) {
         BlockPos belowPosition = player.blockPosition().below();
         Block belowBlock = level.getBlockState(belowPosition).getBlock();
         return belowBlock == Blocks.BLACK_WOOL || belowBlock == Blocks.BLACK_CONCRETE;
      } else {
         return false;
      }
   }

   private static String groupDigits(String digits) {
      if (digits != null && digits.length() > 3) {
         StringBuilder result = new StringBuilder();
         int firstGroupLength = digits.length() % 3;
         if (firstGroupLength > 0) {
            result.append(digits, 0, firstGroupLength);
         }

         for (int groupStart = firstGroupLength;
            groupStart < digits.length();
            groupStart += 3
         ) {
            if (result.length() > 0) {
               result.append(',');
            }

            result.append(digits, groupStart, groupStart + 3);
         }

         return result.toString();
      } else {
         return digits == null ? "" : digits;
      }
   }

   private void generateNickname() {
      this.nicknameField.setText(sg.NicknameGenerator.generate(nickname -> sg.BotConfigStore.getInstance().find(nickname) == null));
      this.focusField(this.nicknameField);
   }

   private void renderTextField(
      Bots.Field field,
      float x,
      float y,
      float width,
      float height,
      String placeholder,
      boolean masked,
      float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      field.x = x;
      field.y = y;
      field.width = width;
      field.height = height;
      boolean focused = focusedField == field;
      float focusProgress = this.animateState("fld:" + placeholder, focused, Easing.SINE_IN_OUT, TEXT_FIELD_FOCUS_DURATION_MILLIS);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         TEXT_FIELD_RADIUS * this.scale,
         ColorUtils.argb(255, 255, 255, scaleAlpha(Math.round(TEXT_FIELD_ALPHA_BASE + TEXT_FIELD_FOCUS_ALPHA * focusProgress), alpha))
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         TEXT_FIELD_OUTLINE_RADIUS * this.scale,
         ColorUtils.lerp(ColorUtils.argb(255, 255, 255, scaleAlpha(10, alpha)), this.getContrastAccentColor(scaleAlpha(150, alpha)), focusProgress),
         1.0F
      );
      float fontSize = TEXT_FIELD_FONT_SIZE * this.scale;
      float textX = x + TEXT_FIELD_TEXT_X_PADDING * this.scale;
      float textY = y + height / 2.0F;
      String displayText = masked ? PASSWORD_MASK.repeat(field.text.length()) : field.text;
      this.pushClip(x, y, width, height);

      try {
         if (displayText.isEmpty()) {
            Fonts.SUS_MEDIUM
               .get(fontSize)
               .drawStringVerticallyCentered(placeholder, textX, textY, this.themeRenderer.subduedTextColor(scaleAlpha(130, alpha)));
         } else {
            int selectionStart = Math.min(field.cursor, field.selectionAnchor);
            int selectionEnd = Math.max(field.cursor, field.selectionAnchor);
            if (selectionStart != selectionEnd) {
               float selectionX = textX
                  + Fonts.SUS_MEDIUM
                     .get(fontSize)
                     .stringWidth(displayText.substring(0, selectionStart));
               float selectionWidth = Fonts.SUS_MEDIUM
                  .get(fontSize)
                  .stringWidth(displayText.substring(selectionStart, selectionEnd));
               sg.ShaderGuiDrawing.Rounded.draw(
                  selectionX - 1.0F * this.scale,
                  y + FIELD_SELECTION_Y_PADDING * this.scale,
                  selectionWidth + 2.0F * this.scale,
                  height - FIELD_SELECTION_HEIGHT_INSET * this.scale,
                  1.0F * this.scale,
                  ColorUtils.argb(65, 135, 245, scaleAlpha(90, alpha))
               );
               sg.ShaderGuiDrawing.RoundedOutline.draw(
                  selectionX - 1.0F * this.scale,
                  y + FIELD_SELECTION_OUTLINE_Y_PADDING * this.scale,
                  selectionWidth + 2.0F * this.scale,
                  height - FIELD_SELECTION_OUTLINE_HEIGHT_INSET * this.scale,
                  1.0F * this.scale,
                  ColorUtils.argb(65, 135, 245, scaleAlpha(160, alpha)),
                  FIELD_SELECTION_OUTLINE_WIDTH * this.scale
               );
            }

            Fonts.SUS_MEDIUM
               .get(fontSize)
               .drawStringVerticallyCentered(displayText, textX, textY, this.themeRenderer.white(alphaByte));
         }

         if (focused && System.currentTimeMillis() / FIELD_CARET_BLINK_MILLIS % FIELD_CARET_BLINK_MODULUS == 0L) {
            float caretX = textX
               + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(displayText.substring(0, field.cursor));
            sg.ShaderGuiDrawing.Rounded.draw(
               caretX,
               y + FIELD_CARET_Y_PADDING * this.scale,
               FIELD_CARET_WIDTH * this.scale,
               height - FIELD_CARET_HEIGHT_INSET * this.scale,
               0.0F,
               this.themeRenderer.white(alphaByte)
            );
         }
      } finally {
         this.popClip();
      }
   }

   @Subscribe
   public void onOverlayRender(RenderEvent.HudRenderEvent.GuiOverlayRenderEvent event) {
      this.tickMenuKey();
      this.updateMouseGrab();
      this.scale = this.scaleSetting.getValue();
      this.applyBotRenderDistance();
      sg.ClientTraceLog.setEnabled(this.traceLogSetting.getValue());
      if (sg.BotDebugLog.isEnabled() != this.detailedDebugSetting.getValue()) {
         sg.BotDebugLog.setEnabled(this.detailedDebugSetting.getValue());
      }

      this.initializePanelPosition();
      if (this.dragging) {
         this.targetPanelX = this.mouseX() - this.dragOffsetX;
         this.targetPanelY = this.mouseY() - this.dragOffsetY;
         this.clampTargetPanelPosition();
         this.panelXSetting.setValue(this.targetPanelX);
         this.panelYSetting.setValue(this.targetPanelY);
      }

      this.updateDragSpring();
      if (this.moduleScrollbarDragging) {
         float scrollbarTravel = this.moduleViewportHeight - this.moduleScrollbarThumbHeight;
         if (scrollbarTravel > 1.0F && this.moduleMaxScroll > 0.0F) {
            float scrollbarProgress = (this.mouseY() - this.moduleScrollbarGrabY - this.moduleViewportY) / scrollbarTravel;
            this.moduleScrollTarget = Math.max(0.0F, Math.min(1.0F, scrollbarProgress)) * this.moduleMaxScroll;
         }
      }

      if (focusedField != null) {
         InvWalk.releaseMovementKeys();
      }

      if (this.menuOpen && (AlphaNoticeScreen.isOpen() || ChangelogScreen.isOpen())) {
         this.closeMenu();
      }

      overlayVisible = this.menuOpen;
      this.menuAnimation.animateTo(this.menuOpen ? 1.0F : 0.0F);
      float menuProgress = this.menuAnimation.getValue();
      if (menuProgress <= MIN_MENU_VISIBILITY) {
         this.leftClickHits.clear();
      } else {
         this.dragScaleAnimation.animateTo(this.dragging ? 1.0F : 0.0F);
         float dragScale = 1.0F + this.dragScaleAnimation.getValue() * DRAG_SCALE_AMOUNT;
         GuiTransform.push();
         boolean transformActive = this.dragScaleAnimation.getValue() > MIN_DRAG_TRANSFORM_PROGRESS || Math.abs(this.panelTilt) > MIN_TILT_TRANSFORM_DEGREES;
         if (transformActive) {
            GuiTransform.pushTransform(this.panelX + this.panelWidth / 2.0F, this.panelY + this.panelHeight / 2.0F, dragScale, this.panelTilt);
         }

         try {
            this.panelRenderer.setScale(1.0F);
            this.themeRenderer.updateMaterialStyle(menuProgress);
            this.renderPanel(event.getGraphics(), menuProgress);
         } finally {
            if (transformActive) {
               GuiTransform.pop();
            }

            GuiTransform.pop();
         }
      }
   }

   private boolean deleteFocusedSelection() {
      Bots.Field field = focusedField;
      if (field == null) {
         return false;
      }

      int selectionStart = Math.min(field.cursor, field.selectionAnchor);
      int selectionEnd = Math.max(field.cursor, field.selectionAnchor);
      if (selectionStart == selectionEnd) {
         return false;
      }

      field.text = field.text.substring(0, selectionStart)
         + field.text.substring(selectionEnd);
      field.cursor = field.selectionAnchor = selectionStart;
      return true;
   }

   private List<Bots.BotSetting> buildSessionSettings(Bots.AnkaMode moduleKind) {
      List<Bots.BotSetting> settings = new ArrayList<>();
      switch (moduleKind) {
         case XRAY:
            settings.add(
               stringSetting(
                  XRAY_ANARCHY_ONE_LABEL,
                  XRAY_ANARCHY_ONE_PLACEHOLDER,
                  account -> account.anarchy1,
                  (account, newValue) -> account.anarchy1 = newValue
               )
            );
            settings.add(
               stringSetting(
                  XRAY_ANARCHY_TWO_LABEL,
                  XRAY_ANARCHY_TWO_PLACEHOLDER,
                  account -> account.anarchy2,
                  (account, newValue) -> account.anarchy2 = newValue
               )
            );
            break;
         case MINE:
            settings.add(
               stringSetting(
                  MINE_ANARCHY_ONE_LABEL,
                  MINE_ANARCHY_ONE_PLACEHOLDER,
                  account -> account.mineAnarchy1,
                  (account, newValue) -> account.mineAnarchy1 = newValue
               )
            );
            settings.add(
               stringSetting(
                  MINE_ANARCHY_TWO_LABEL,
                  MINE_ANARCHY_TWO_PLACEHOLDER,
                  account -> account.mineAnarchy2,
                  (account, newValue) -> account.mineAnarchy2 = newValue
               )
            );
            settings.add(
               stringSetting(
                  MINE_ANARCHY_THREE_LABEL,
                  MINE_ANARCHY_THREE_PLACEHOLDER,
                  account -> account.mineAnarchy3,
                  (account, newValue) -> account.mineAnarchy3 = newValue
               )
            );
            break;
         case BREW:
            Bots.BotSetting brewSellSetting = booleanSetting(
               BREW_SELL_LABEL,
               account -> account.brewSell,
               (account, newValue) -> account.brewSell = newValue
            );
            settings.add(
               modeSetting(
                  BREW_POTION_LABEL,
                  sg.BrewingSupplyPlanner.PotionRecipe.labels(),
                  account -> account.brewPotion,
                  (account, newValue) -> account.brewPotion = newValue
               )
            );
            settings.add(brewSellSetting);
            settings.add(
               stringSetting(
                     BREW_SELL_COUNT_LABEL,
                     BREW_SELL_COUNT_PLACEHOLDER,
                     account -> account.brewSellCount,
                     (account, newValue) -> account.brewSellCount = newValue
                  )
                  .range(1, 64)
                  .visibleWhen(brewSellSetting::isBooleanEnabled)
            );
            settings.add(
               stringSetting(
                     BREW_SELL_PRICE_LABEL,
                     BREW_SELL_PRICE_PLACEHOLDER,
                     account -> account.brewSellPrice,
                     (account, newValue) -> account.brewSellPrice = newValue
                  )
                  .digitsOnly()
                  .visibleWhen(brewSellSetting::isBooleanEnabled)
            );
            break;
         case CRAFT:
            Bots.BotSetting craftItemSetting = modeSetting(
               CRAFT_ITEM_LABEL,
               new String[]{CRAFT_FIREWORK_MODE, CRAFT_EXPERIENCE_MODE, CRAFT_GOLDEN_APPLE_MODE, CRAFT_ENCHANTED_APPLE_MODE, CRAFT_EMERALD_SWORD_MODE, CRAFT_TIER_WHITE_MODE},
               account -> account.craftItem,
               (account, newValue) -> account.craftItem = newValue
            );
            Bots.BotSetting craftSellSetting = booleanSetting(
               CRAFT_SELL_LABEL,
               account -> account.craftSell,
               (account, newValue) -> account.craftSell = newValue
            );
            Supplier<Boolean> tierItemSelected = () -> craftItemSetting.value != null && craftItemSetting.value.startsWith(TIER_CRAFT_MODE_PREFIX);
            Supplier<Boolean> sellRowsVisible = () -> !tierItemSelected.get() || craftSellSetting.isBooleanEnabled();
            Supplier<Boolean> sellCountVisible = () -> sellRowsVisible.get()
               && (ENCHANTED_APPLE_SELL_COUNT_MODE.equals(craftItemSetting.value) || GOLDEN_APPLE_SELL_COUNT_MODE.equals(craftItemSetting.value));
            settings.add(craftItemSetting);
            settings.add(craftSellSetting.visibleWhen(tierItemSelected));
            settings.add(
               stringSetting(
                     CRAFT_SELL_COUNT_LABEL,
                     CRAFT_SELL_COUNT_PLACEHOLDER,
                     account -> account.craftSellCount,
                     (account, newValue) -> account.craftSellCount = newValue
                  )
                  .range(1, 64)
                  .visibleWhen(sellCountVisible)
            );
            settings.add(
               stringSetting(
                     CRAFT_SELL_PRICE_LABEL,
                     CRAFT_SELL_PRICE_PLACEHOLDER,
                     account -> account.craftSellPrice,
                     (account, newValue) -> account.craftSellPrice = newValue
                  )
                  .digitsOnly()
                  .visibleWhen(sellRowsVisible)
            );
            break;
         case POTION:
            Bots.BotSetting potionSellSetting = booleanSetting(
               POTION_SELL_LABEL,
               account -> account.potionSell,
               (account, newValue) -> account.potionSell = newValue
            );
            settings.add(
               modeSetting(
                  POTION_MODE_LABEL,
                  new String[]{POTION_SPEED_MODE, POTION_STRENGTH_MODE, POTION_STRENGTH_SPEED_MODE, POTION_HEAL_REGEN_MODE},
                  account -> account.potionMode,
                  (account, newValue) -> account.potionMode = newValue
               )
            );
            settings.add(potionSellSetting);
            settings.add(
               stringSetting(
                     POTION_SELL_COUNT_LABEL,
                     POTION_SELL_COUNT_PLACEHOLDER,
                     account -> account.potionSellCount,
                     (account, newValue) -> account.potionSellCount = newValue
                  )
                  .range(1, 64)
                  .visibleWhen(potionSellSetting::isBooleanEnabled)
            );
            settings.add(
               stringSetting(
                     POTION_SELL_PRICE_LABEL,
                     POTION_SELL_PRICE_PLACEHOLDER,
                     account -> account.potionSellPrice,
                     (account, newValue) -> account.potionSellPrice = newValue
                  )
                  .digitsOnly()
                  .visibleWhen(potionSellSetting::isBooleanEnabled)
            );
            break;
         case LOOTER:
            settings.add(
               modeSetting(
                  LOOTER_MODE_LABEL,
                  new String[]{LOOTER_WARDEN_MODE, LOOTER_END_MODE},
                  account -> account.looterMode != null && !account.looterMode.isEmpty() ? account.looterMode : getDefaultLooterMode(),
                  (account, newValue) -> account.looterMode = newValue
               )
            );
            settings.add(
               stringSetting(
                  LOOTER_FARM_ANARCHY_LABEL,
                  LOOTER_FARM_ANARCHY_PLACEHOLDER,
                  account -> account.looterFarmAnka,
                  (account, newValue) -> account.looterFarmAnka = newValue
               )
            );
            settings.add(
               stringSetting(
                  LOOTER_SAVE_ANARCHY_LABEL,
                  LOOTER_SAVE_ANARCHY_PLACEHOLDER,
                  account -> account.looterSaveAnka,
                  (account, newValue) -> account.looterSaveAnka = newValue
               )
            );
      }

      return settings;
   }

   private void beginInteractionPress(float mouseX, float mouseY) {
      this.interactionX = mouseX;
      this.interactionY = mouseY;
      this.interactionPressedMillis = System.currentTimeMillis();
      this.interactionReleasedMillis = 0L;
   }

   private void focusField(Bots.Field field) {
      if (focusedField != field) {
         focusedField = field;
         if (field != null) {
            KeyMapping.releaseAll();
         }
      }
   }

   private void updateDragSpring() {
      long nowMillis = System.currentTimeMillis();
      float deltaSeconds = Math.max(MIN_DRAG_DELTA_SECONDS, Math.min(MAX_DRAG_DELTA_SECONDS, (float)(nowMillis - this.lastDragUpdateMillis) / MILLIS_PER_DRAG_SECOND));
      this.lastDragUpdateMillis = nowMillis;
      if (this.positionInitialized) {
         float springStrength = this.dragging ? DRAGGING_SPRING_STRENGTH : RELEASED_SPRING_STRENGTH;
         float damping = this.dragging ? DRAGGING_SPRING_DAMPING : RELEASED_SPRING_DAMPING;
         float followStrength = DRAG_FOLLOW_STRENGTH;
         float maxTilt = MAX_PANEL_TILT_DEGREES;
         float tiltVelocityScale = TILT_VELOCITY_SCALE;
         float tiltProgress = Math.min(1.0F, deltaSeconds * TILT_SMOOTHING_RATE);
         this.panelVelocityX = this.panelVelocityX + ((this.targetPanelX - this.panelX) * springStrength - this.panelVelocityX * damping) * deltaSeconds;
         this.panelVelocityY = this.panelVelocityY + ((this.targetPanelY - this.panelY) * springStrength - this.panelVelocityY * damping) * deltaSeconds;
         this.panelVelocityX = Math.max(-followStrength, Math.min(followStrength, this.panelVelocityX));
         this.panelVelocityY = Math.max(-followStrength, Math.min(followStrength, this.panelVelocityY));
         this.panelX = this.panelX + this.panelVelocityX * deltaSeconds;
         this.panelY = this.panelY + this.panelVelocityY * deltaSeconds;
         float targetTilt = Math.max(
            -maxTilt, Math.min(maxTilt, this.panelVelocityX * tiltVelocityScale)
         );
         this.panelTilt = this.panelTilt + (targetTilt - this.panelTilt) * tiltProgress;
      }
   }

   private String formatSessionAnarchy(BotSession session) {
      if (session.getPlayer() == null) {
         return DISCONNECTED_ANARCHY_TEXT;
      } else if (session.isHub()) {
         return HUB_ANARCHY_TEXT;
      } else {
         String anarchy = this.readSessionAnarchy(session);
         if (anarchy != null) {
            return anarchy;
         } else {
            ClientLevel level = session.getLevel();
            if (level != null && level.dimension() == Level.NETHER) {
               return NETHER_ANARCHY_TEXT;
            } else {
               return this.isSessionInLimbo(session) ? LIMBO_ANARCHY_TEXT : UNKNOWN_ANARCHY_TEXT;
            }
         }
      }
   }

   private int getContrastAccentColor(int alphaByte) {
      int color = this.themeRenderer.accentColor(alphaByte);
      float luminance = luminance(color);
      if (luminance > BRIGHT_LUMINANCE_THRESHOLD) {
         float brightProgress = Math.min(1.0F, (luminance - BRIGHT_LUMINANCE_ORIGIN) / BRIGHT_LUMINANCE_SPAN);
         return ColorUtils.lerp(color, ColorUtils.argb(0, 0, 0, alphaByte), brightProgress * MAX_ACCENT_DARKEN);
      } else if (luminance < DARK_LUMINANCE_THRESHOLD) {
         float darkProgress = Math.min(1.0F, (DARK_LUMINANCE_ORIGIN - luminance) / DARK_LUMINANCE_SPAN);
         return ColorUtils.lerp(color, ColorUtils.argb(255, 255, 255, alphaByte), darkProgress * MAX_ACCENT_BRIGHTEN);
      } else {
         return color;
      }
   }

   private List<Bots.Field> getVisibleEditableFields() {
      List<Bots.Field> fields = new ArrayList<>();
      if (this.settingsOpen) {
         for (Bots.BotSetting setting : this.displayedSettings) {
            if (setting.settingKind == Bots.SettingKind.STRING && setting.textField != null && setting.visibility.get()
               )
             {
               fields.add(setting.textField);
            }
         }

         return fields;
      } else if (this.addAccountOpen) {
         fields.add(this.nicknameField);
         if (this.proxyEnabled) {
            fields.add(this.proxyAddressField);
            fields.add(this.proxyLoginField);
            fields.add(this.proxyPasswordField);
         }

         return fields;
      } else {
         fields.add(this.chatField);
         return fields;
      }
   }

   @Subscribe
   public void onKeyPress(KeyPressEvent event) {
      if (this.menuOpen) {
         if (event.getKey() != 256
            || event.getAction() == 0
            || focusedField != null
            || !this.addAccountOpen && !this.accountDeleteMode && !this.settingsOpen) {
            if (focusedField != null) {
               if (event.getAction() != 0) {
                  boolean controlDown = (event.getModifiers() & 2) != 0;
                  boolean shiftDown = (event.getModifiers() & 1) != 0;
                  Bots.Field field = focusedField;
                  switch (event.getKey()) {
                     case 65:
                        if (!controlDown) {
                           return;
                        }

                        field.selectionAnchor = 0;
                        field.cursor = field.text.length();
                        break;
                     case 67:
                        if (!controlDown) {
                           return;
                        }

                        String selectedCopyText = this.getFocusedSelection();
                        if (!selectedCopyText.isEmpty()) {
                           mc.keyboardHandler.setClipboard(selectedCopyText);
                        }
                        break;
                     case 86:
                        if (!controlDown) {
                           return;
                        }

                        String clipboardText = mc.keyboardHandler.getClipboard();
                        if (clipboardText != null && !clipboardText.isEmpty()) {
                           this.insertFocusedText(clipboardText.replace(CLIPBOARD_LINE_BREAK, CLIPBOARD_SPACE));
                        }
                        break;
                     case 88:
                        if (!controlDown) {
                           return;
                        }

                        String selectedCutText = this.getFocusedSelection();
                        if (!selectedCutText.isEmpty()) {
                           mc.keyboardHandler.setClipboard(selectedCutText);
                           this.deleteFocusedSelection();
                           formatDigitGroupedField(field);
                        }
                        break;
                     case 256:
                        this.focusField((Bots.Field)null);
                        break;
                     case 257:
                     case 335:
                        if (this.settingsOpen) {
                           this.saveSessionSettings();
                        } else if (this.addAccountOpen) {
                           this.saveNewAccount();
                        } else {
                           this.sendChatInput();
                           this.focusField((Bots.Field)null);
                        }
                        break;
                     case 258:
                        this.cycleAddAccountFocus();
                        break;
                     case 259:
                        if (!this.deleteFocusedSelection() && field.cursor > 0) {
                           int backspaceIndex = field.cursor - 1;
                           if (field.digitGrouped
                              && backspaceIndex > 0
                              && !Character.isDigit(field.text.charAt(backspaceIndex))) {
                              backspaceIndex--;
                           }

                           field.text = field.text.substring(0, backspaceIndex)
                              + field.text.substring(backspaceIndex + 1);
                           field.cursor = field.selectionAnchor = backspaceIndex;
                        }

                        formatDigitGroupedField(field);
                        break;
                     case 261:
                        if (!this.deleteFocusedSelection() && field.cursor < field.text.length()) {
                           int deleteIndex = field.cursor;
                           if (field.digitGrouped
                              && deleteIndex < field.text.length() - 1
                              && !Character.isDigit(field.text.charAt(deleteIndex))) {
                              deleteIndex++;
                           }

                           field.text = field.text.substring(0, deleteIndex)
                              + field.text.substring(deleteIndex + 1);
                           field.cursor = field.selectionAnchor = deleteIndex;
                        }

                        formatDigitGroupedField(field);
                        break;
                     case 262:
                        field.cursor = Math.min(field.text.length(), field.cursor + 1);
                        if (!shiftDown) {
                           field.selectionAnchor = field.cursor;
                        }
                        break;
                     case 263:
                        field.cursor = Math.max(0, field.cursor - 1);
                        if (!shiftDown) {
                           field.selectionAnchor = field.cursor;
                        }
                        break;
                     case 268:
                        field.cursor = 0;
                        if (!shiftDown) {
                           field.selectionAnchor = field.cursor;
                        }
                        break;
                     case 269:
                        field.cursor = field.text.length();
                        if (!shiftDown) {
                           field.selectionAnchor = field.cursor;
                        }
                  }

                  event.setCancelled(true);
               }
            }
         } else {
            this.addAccountOpen = false;
            this.accountDeleteMode = false;
            this.settingsOpen = false;
            event.setCancelled(true);
         }
      }
   }

   private void saveSessionSettings() {
      if (this.settingsSession != null) {
         String nickname = this.settingsSession.getNickname();
         List<String> anarchies = new ArrayList<>();

         for (Bots.BotSetting setting : this.displayedSettings) {
            if (setting.settingKind == Bots.SettingKind.STRING) {
               setting.value = setting.textField == null ? setting.value : setting.textField.text;
               if (setting.minValue >= 0 && setting.visibility.get()) {
                  String digits = sg.BotAccountConfig.digitsOnly(setting.value);
                  if (digits.isEmpty()) {
                     setting.value = "";
                  } else {
                     int parsedValue;
                     try {
                        parsedValue = Integer.parseInt(digits);
                     } catch (NumberFormatException parseFailure) {
                        parsedValue = setting.maxValue + 1;
                     }

                     int clampedValue = Math.max(
                        setting.minValue, Math.min(setting.maxValue, parsedValue)
                     );
                     if (clampedValue != parsedValue) {
                        ClientChat.send(
                           "§e[Bot] "
                              + setting.label
                              + ": "
                              + digits
                              + " вне диапазона "
                              + setting.minValue
                              + "-"
                              + setting.maxValue
                              + ", поставил "
                              + clampedValue
                        );
                     }

                     setting.value = String.valueOf(clampedValue);
                  }
               } else if (setting.numeric) {
                  setting.value = sg.BotAccountConfig.digitsOnly(setting.value);
               } else if (setting.label.startsWith(ANARCHY_SETTING_LABEL_PREFIX)) {
                  String anarchy = sg.BotAccountConfig.digitsOnly(setting.value);
                  if (anarchy.isEmpty()) {
                     ClientChat.send(MISSING_ANARCHIES_MESSAGE);
                     return;
                  }

                  if (anarchies.contains(anarchy)) {
                     ClientChat.send(DUPLICATE_ANARCHIES_MESSAGE);
                     return;
                  }

                  anarchies.add(anarchy);
                  setting.value = "/an" + anarchy;
               }
            }
         }

         sg.BotConfigStore.getInstance().update(nickname, account -> {
            for (Bots.BotSetting persistedSetting : this.displayedSettings) {
               persistedSetting.setter.accept(account, persistedSetting.value);
            }
         });
         ClientChat.send("§a[Bot] " + nickname + ": настройки сохранены");
         this.settingsOpen = false;
         this.focusField((Bots.Field)null);
      }
   }

   private void renderAccountRow(
      BotSession session, float x, float y, float width, float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      float rowHeight = ACCOUNT_RENDER_ROW_HEIGHT * this.scale;
      boolean controlled = session == BotSessionManager.getInstance().getControlledSession();
      boolean connected = session.getPlayer() != null;
      float deleteProgress = this.accountDeleteAnimation.getValue();
      if (deleteProgress > DELETE_MODE_MIN_PROGRESS && !session.isPrimaryAccount()) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y + 1.0F * this.scale,
            width,
            rowHeight - 2.0F * this.scale,
            DELETE_ROW_RADIUS * this.scale,
            ColorUtils.argb(200, 75, 75, scaleAlpha(Math.round(DELETE_ROW_ALPHA_SCALE * deleteProgress), alpha))
         );
         GuiTransform.pushScale(
            x + width - DELETE_MARKER_RIGHT_OFFSET * this.scale,
            y + rowHeight / 2.0F,
            DELETE_MARKER_BASE_SCALE + DELETE_MARKER_PROGRESS_SCALE * deleteProgress
         );

         try {
            Fonts.ICONS_NEW
               .get(DELETE_MARKER_FONT_SIZE * this.scale)
               .drawStringCenteredBoth(
                  DELETE_MARKER_TEXT,
                  x + width - DELETE_MARKER_X_OFFSET * this.scale,
                  y + rowHeight / 2.0F,
                  ColorUtils.argb(255, 160, 160, scaleAlpha(Math.round(DELETE_MARKER_ALPHA_SCALE * deleteProgress), alpha))
               );
         } finally {
            GuiTransform.pop();
         }
      }

      if (this.accountDeleteMode && !session.isPrimaryAccount()) {
         this.registerClippedHit(
            new Bots.Hit(
               x, y, width, rowHeight, () -> this.deleteAccount(session.getNickname())
            )
         );
      } else {
         this.registerClippedHit(new Bots.Hit(x, y, width, rowHeight, () -> {
            long nowMillis = System.currentTimeMillis();
            boolean doubleClick = this.selectedSession == session && nowMillis - this.accountLastClickMillis <= ACCOUNT_DOUBLE_CLICK_INTERVAL_MILLIS;
            this.selectedSession = session;
            this.selectedInventorySlot = -1;
            this.previewUntilMillis = 0L;
            if (doubleClick && session != BotSessionManager.getInstance().getControlledSession()) {
               this.accountLastClickMillis = 0L;
               BotSessionManager.getInstance().switchControlTo(session);
            } else {
               this.accountLastClickMillis = nowMillis;
            }
         }));
      }

      int textColor = controlled
         ? this.getContrastAccentColor(alphaByte)
         : (connected ? ColorUtils.argb(90, 200, 120, alphaByte) : ColorUtils.argb(120, 120, 125, alphaByte));
      sg.ShaderGuiDrawing.Rounded.draw(
         x + ACCOUNT_NAME_X_PADDING * this.scale,
         y + rowHeight / 2.0F - ACCOUNT_NAME_Y_OFFSET * this.scale,
         ACCOUNT_NAME_MARKER_WIDTH * this.scale,
         ACCOUNT_NAME_MARKER_HEIGHT * this.scale,
         ACCOUNT_NAME_MARKER_RADIUS * this.scale,
         textColor
      );
      Fonts.SUS_MEDIUM
         .get(ACCOUNT_NAME_FONT_SIZE * this.scale)
         .drawStringVerticallyCentered(
            this.truncateText(session.getNickname(), ACCOUNT_NAME_TRUNCATE_FONT_SIZE * this.scale, width - ACCOUNT_NAME_RESERVED_WIDTH * this.scale),
            x + ACCOUNT_NAME_RENDER_X_PADDING * this.scale,
            y + rowHeight / 2.0F - ACCOUNT_NAME_RENDER_Y_OFFSET * this.scale,
            this.themeRenderer.white(alphaByte)
         );
      String statusText = controlled ? CONTROLLED_ACCOUNT_TEXT : (connected ? this.formatSessionStatus(session) : CONNECTING_ACCOUNT_TEXT);
      Fonts.SUS_MEDIUM
         .get(ACCOUNT_STATUS_FONT_SIZE * this.scale)
         .drawStringVerticallyCentered(
            this.truncateText(capitalize(statusText), ACCOUNT_STATUS_TRUNCATE_FONT_SIZE * this.scale, width - ACCOUNT_STATUS_RESERVED_WIDTH * this.scale),
            x + ACCOUNT_STATUS_X_PADDING * this.scale,
            y + rowHeight / 2.0F + ACCOUNT_STATUS_Y_OFFSET * this.scale,
            controlled ? this.getContrastAccentColor(alphaByte) : this.themeRenderer.subduedTextColor(alphaByte)
         );
      if (session.isLiteMode()) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x + width - ACCOUNT_INDICATOR_RIGHT_PADDING * this.scale,
            y + rowHeight / 2.0F - ACCOUNT_INDICATOR_Y_OFFSET * this.scale,
            ACCOUNT_INDICATOR_WIDTH * this.scale,
            ACCOUNT_INDICATOR_HEIGHT * this.scale,
            ACCOUNT_INDICATOR_RADIUS * this.scale,
            ColorUtils.argb(220, 180, 70, alphaByte)
         );
      }
   }

   private void insertFocusedText(String text) {
      Bots.Field field = focusedField;
      if (field != null) {
         if (field.numeric) {
            text = text.replaceAll(INSERT_NON_DIGIT_PATTERN, "");
            if (text.isEmpty()) {
               return;
            }
         }

         this.deleteFocusedSelection();
         if (field.text.length() + text.length() > field.maxLength) {
            text = text.substring(0, Math.max(0, field.maxLength - field.text.length()));
         }

         if (!text.isEmpty()) {
            field.text = field.text.substring(0, field.cursor)
               + text
               + field.text.substring(field.cursor);
            field.cursor = field.selectionAnchor = field.cursor + text.length();
            formatDigitGroupedField(field);
         }
      }
   }

   private void renderChatInput(float height, float alpha, float placeholderProgress) {
      int alphaByte = scaleAlpha(255, alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         this.chatX,
         this.chatY,
         this.chatWidth,
         height,
         CHAT_INPUT_RADIUS * this.scale,
         ColorUtils.argb(255, 255, 255, scaleAlpha(Math.round(CHAT_INPUT_ALPHA_BASE + CHAT_INPUT_FOCUS_ALPHA * placeholderProgress), alpha))
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         this.chatX,
         this.chatY,
         this.chatWidth,
         height,
         CHAT_INPUT_OUTLINE_RADIUS * this.scale,
         ColorUtils.lerp(ColorUtils.argb(255, 255, 255, scaleAlpha(10, alpha)), this.getContrastAccentColor(scaleAlpha(150, alpha)), placeholderProgress),
         1.0F
      );
      float fontSize = CHAT_FONT_SIZE * this.scale;
      float textX = this.chatX + CHAT_TEXT_PADDING * this.scale;
      float textY = this.chatY + height / 2.0F;
      this.chatPlaceholderAnimation.animateTo(this.chatField.text.isEmpty() ? 1.0F : 0.0F);
      if (this.chatPlaceholderAnimation.getValue() > MIN_CHAT_PLACEHOLDER_VISIBILITY) {
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               CHAT_PLACEHOLDER,
               textX,
               textY,
               this.themeRenderer.subduedTextColor(scaleAlpha(Math.round(CHAT_PLACEHOLDER_ALPHA_SCALE * this.chatPlaceholderAnimation.getValue()), alpha))
            );
      }

      this.pushClip(this.chatX, this.chatY, this.chatWidth, height);

      try {
         if (!this.chatField.text.isEmpty()) {
            int selectionStart = Math.min(this.chatField.cursor, this.chatField.selectionAnchor);
            int selectionEnd = Math.max(this.chatField.cursor, this.chatField.selectionAnchor);
            if (selectionStart != selectionEnd) {
               float selectionX = textX
                  + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(this.chatField.text.substring(0, selectionStart));
               float selectionWidth = Fonts.SUS_MEDIUM
                  .get(fontSize)
                  .stringWidth(this.chatField.text.substring(selectionStart, selectionEnd));
               sg.ShaderGuiDrawing.Rounded.draw(
                  selectionX - 1.0F * this.scale,
                  this.chatY + CHAT_SELECTION_Y_PADDING * this.scale,
                  selectionWidth + 2.0F * this.scale,
                  height - CHAT_SELECTION_HEIGHT_INSET * this.scale,
                  1.0F * this.scale,
                  ColorUtils.argb(65, 135, 245, scaleAlpha(90, alpha))
               );
               sg.ShaderGuiDrawing.RoundedOutline.draw(
                  selectionX - 1.0F * this.scale,
                  this.chatY + CHAT_SELECTION_OUTLINE_Y_PADDING * this.scale,
                  selectionWidth + 2.0F * this.scale,
                  height - CHAT_SELECTION_OUTLINE_HEIGHT_INSET * this.scale,
                  1.0F * this.scale,
                  ColorUtils.argb(65, 135, 245, scaleAlpha(160, alpha)),
                  CHAT_SELECTION_OUTLINE_WIDTH * this.scale
               );
            }

            Fonts.SUS_MEDIUM
               .get(fontSize)
               .drawStringVerticallyCentered(this.chatField.text, textX, textY, this.themeRenderer.white(alphaByte));
         }

         float caretX = textX
            + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(this.chatField.text.substring(0, this.chatField.cursor));
         if (!this.itemDropPopupRequested) {
            this.chatCaretAnimation.snapTo(caretX);
            this.itemDropPopupRequested = true;
         }

         this.chatCaretAnimation.animateTo(caretX);
         if (placeholderProgress > MIN_CHAT_CARET_VISIBILITY) {
            float caretBlink = System.currentTimeMillis() / CHAT_CARET_BLINK_MILLIS % CHAT_CARET_BLINK_MODULUS == 0L ? 1.0F : INACTIVE_CHAT_CARET_BLINK_ALPHA;
            sg.ShaderGuiDrawing.Rounded.draw(
               this.chatCaretAnimation.getValue(),
               this.chatY + CHAT_CARET_Y_PADDING * this.scale,
               CHAT_CARET_WIDTH * this.scale,
               height - CHAT_CARET_HEIGHT_INSET * this.scale,
               0.0F,
               ColorUtils.argb(255, 255, 255, scaleAlpha(Math.round(CHAT_CARET_ALPHA * caretBlink * placeholderProgress), alpha))
            );
         }
      } finally {
         this.popClip();
      }

      this.renderChatActions(height, alpha);
   }

   private void renderSessionModuleGrid(
      float x, float y, float width, BotSession session, float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      float gap = MODULE_GRID_GAP * this.scale;
      float buttonHeight = MODULE_BUTTON_HEIGHT * this.scale;
      float rowStride = buttonHeight + MODULE_ROW_GAP * this.scale;
      float viewportHeight = rowStride * VISIBLE_MODULE_GRID_ROWS - MODULE_VIEWPORT_BOTTOM_INSET * this.scale;
      float contentHeight = rowStride * MODULE_GRID_ROWS - MODULE_CONTENT_BOTTOM_INSET * this.scale;
      this.moduleMaxScroll = Math.max(0.0F, contentHeight - viewportHeight);
      boolean scrollable = this.moduleMaxScroll > 0.0F;
      float scrollbarReservedWidth = scrollable ? MODULE_SCROLLBAR_RESERVED_WIDTH * this.scale : 0.0F;
      float columnWidth = (width - scrollbarReservedWidth - gap * MODULE_COLUMN_GAP_MULTIPLIER) / MODULE_GRID_COLUMN_COUNT;
      this.moduleScrollTarget = Math.max(0.0F, Math.min(this.moduleScrollTarget, this.moduleMaxScroll));
      this.moduleScrollAnimation.animateTo(this.moduleScrollTarget);
      this.moduleScroll = this.moduleScrollAnimation.getValue();
      this.moduleViewportX = x;
      this.moduleViewportY = y;
      this.moduleViewportWidth = width;
      this.moduleViewportHeight = viewportHeight;
      this.pushClip(x, y, width - scrollbarReservedWidth, viewportHeight);

      try {
         for (int moduleIndex = 0; moduleIndex < MODULE_LABEL_PAIRS.length; moduleIndex++) {
            float moduleX = x
               + (columnWidth + gap) * (moduleIndex % 5);
            float moduleY = y + rowStride * (moduleIndex / 5) - this.moduleScroll;
            if (!(moduleY + buttonHeight < y - MODULE_CULLING_TOP_MARGIN)
               && !(moduleY > y + viewportHeight + MODULE_CULLING_BOTTOM_MARGIN)) {
               boolean moduleVisible = moduleY >= y - MODULE_INTERACTIVE_TOP_MARGIN
                  && moduleY + buttonHeight <= y + viewportHeight + MODULE_INTERACTIVE_BOTTOM_MARGIN;
               this.renderSessionModuleButton(
                  session,
                  MODULE_LABEL_PAIRS[moduleIndex][0],
                  MODULE_LABEL_PAIRS[moduleIndex][1],
                  moduleX,
                  moduleY,
                  columnWidth,
                  alpha,
                  moduleVisible
               );
            }
         }

         int afkIndex = MODULE_LABEL_PAIRS.length;
         float afkX = x
            + (columnWidth + gap) * (afkIndex % 5);
         float afkY = y + rowStride * (afkIndex / 5) - this.moduleScroll;
         if (!(afkY + buttonHeight < y - AFK_CULLING_TOP_MARGIN)
            && !(afkY > y + viewportHeight + AFK_CULLING_BOTTOM_MARGIN)) {
            boolean afkEnabled = session.isIdleLookEnabled();
            this.renderAnimatedStateButton(
               afkX,
               afkY,
               columnWidth,
               buttonHeight,
               ANTI_AFK_LABEL,
               "afk:" + session.getNickname(),
               afkEnabled,
               ColorUtils.argb(90, 200, 120, alphaByte),
               ColorUtils.argb(255, 255, 255, scaleAlpha(14, alpha)),
               alpha,
               true
            );
            if (afkY >= y - AFK_INTERACTIVE_TOP_MARGIN
               && afkY + buttonHeight <= y + viewportHeight + AFK_INTERACTIVE_BOTTOM_MARGIN) {
               this.registerClippedHit(
                  new Bots.Hit(
                     afkX,
                     afkY,
                     columnWidth,
                     buttonHeight,
                     () -> session.setIdleLookEnabled(!session.isIdleLookEnabled())
                  )
               );
            }
         }
      } finally {
         this.popClip();
      }

      if (scrollable) {
         float scrollbarX = x + width - MODULE_SCROLLBAR_RIGHT_INSET * this.scale;
         sg.ShaderGuiDrawing.Rounded.draw(
            scrollbarX,
            y,
            MODULE_SCROLL_TRACK_WIDTH * this.scale,
            viewportHeight,
            MODULE_SCROLL_TRACK_RADIUS * this.scale,
            ColorUtils.argb(255, 255, 255, scaleAlpha(16, alpha))
         );
         this.moduleScrollbarThumbHeight = Math.max(MODULE_SCROLL_MIN_THUMB_HEIGHT * this.scale, viewportHeight * (viewportHeight / contentHeight));
         float scrollProgress = this.moduleScroll / this.moduleMaxScroll;
         sg.ShaderGuiDrawing.Rounded.draw(
            scrollbarX,
            y + (viewportHeight - this.moduleScrollbarThumbHeight) * scrollProgress,
            MODULE_SCROLL_THUMB_WIDTH * this.scale,
            this.moduleScrollbarThumbHeight,
            MODULE_SCROLL_THUMB_RADIUS * this.scale,
            ColorUtils.argb(255, 255, 255, scaleAlpha(this.moduleScrollbarDragging ? 110 : 60, alpha))
         );
      }
   }

   private void renderSessionDetails(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      BotSession session,
      float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      this.drawSubpanel(x, y, width, height, DETAILS_PANEL_RADIUS * this.scale, alpha);
      if (session == null) {
         this.moduleMaxScroll = 0.0F;
         this.moduleScrollbarDragging = false;
         Fonts.SUS_MEDIUM
            .get(NO_SELECTED_ACCOUNT_FONT_SIZE * this.scale)
            .drawStringCenteredBoth(
               NO_SELECTED_ACCOUNT_TEXT,
               x + width / 2.0F,
               y + height / 2.0F,
               this.themeRenderer.subduedTextColor(alphaByte)
            );
      } else {
         boolean controlled = session == BotSessionManager.getInstance().getControlledSession();
         this.detailsControlHit = controlled
            ? null
            : new Bots.Hit(
               x,
               y,
               width,
               height,
               () -> BotSessionManager.getInstance().switchControlTo(session)
            );
         LocalPlayer player = session.getPlayer();
         float contentY = y + DETAILS_CONTENT_TOP * this.scale;
         this.accountNameRenderer
            .renderLeft(
               Fonts.SUS_MEDIUM,
               DETAILS_ACCOUNT_NAME_FONT_SIZE * this.scale,
               session.getNickname(),
               x + DETAILS_ACCOUNT_NAME_X_PADDING * this.scale,
               contentY + DETAILS_ACCOUNT_NAME_Y_OFFSET * this.scale,
               this.themeRenderer.white(alphaByte)
            );
         String statusText = controlled ? DETAILS_CONTROLLED_ACCOUNT_TEXT : (player != null ? DETAILS_BACKGROUND_ACCOUNT_TEXT : DETAILS_DISCONNECTED_ACCOUNT_TEXT);
         this.sessionStatusRenderer
            .renderRight(
               Fonts.SUS_MEDIUM,
               DETAILS_STATUS_FONT_SIZE * this.scale,
               capitalize(statusText),
               x + width - DETAILS_STATUS_RIGHT_PADDING * this.scale,
               contentY + DETAILS_STATUS_Y_OFFSET * this.scale,
               controlled ? this.getContrastAccentColor(alphaByte) : this.themeRenderer.subduedTextColor(alphaByte)
            );
         contentY += DETAILS_HEADER_STRIDE * this.scale;
         this.renderSessionHealth(
            x + DETAILS_HEALTH_X_PADDING * this.scale,
            contentY,
            width - DETAILS_HEALTH_WIDTH_INSET * this.scale,
            session,
            alpha
         );
         contentY += DETAILS_HEALTH_HEIGHT * this.scale;
         this.renderSessionStatCards(
            x + DETAILS_STAT_CARDS_X_PADDING * this.scale,
            contentY,
            width - DETAILS_STAT_CARDS_WIDTH_INSET * this.scale,
            session,
            alpha
         );
         contentY += DETAILS_STAT_CARDS_HEIGHT * this.scale;
         Inventory inventory = session.getInventory();
         if (inventory != null) {
            float inventoryHeight = this.getInventoryPanelHeight();
            this.previewAnimation.animateTo(this.previewUntilMillis > System.currentTimeMillis() ? 1.0F : 0.0F);
            float previewProgress = this.previewAnimation.getValue();
            this.pushClip(x + DETAILS_INVENTORY_CLIP_X_PADDING * this.scale, contentY, width - DETAILS_INVENTORY_CLIP_WIDTH_INSET * this.scale, inventoryHeight);

            try {
               if (previewProgress < PREVIEW_HIDE_INVENTORY_THRESHOLD) {
                  this.renderSessionInventory(
                     graphics,
                     x + DETAILS_INVENTORY_X_PADDING * this.scale,
                     contentY - inventoryHeight * previewProgress,
                     width - DETAILS_INVENTORY_WIDTH_INSET * this.scale,
                     session,
                     inventory,
                     alpha * (1.0F - previewProgress)
                  );
               }

               if (previewProgress > MIN_PREVIEW_VISIBILITY && player != null) {
                  this.renderBotPreview(
                     x + DETAILS_PREVIEW_X_PADDING * this.scale,
                     contentY + DETAILS_PREVIEW_Y_OFFSET * this.scale + inventoryHeight * (1.0F - previewProgress),
                     width - DETAILS_PREVIEW_WIDTH_INSET * this.scale,
                     inventoryHeight - DETAILS_PREVIEW_HEIGHT_INSET * this.scale,
                     session,
                     alpha * previewProgress
                  );
               }
            } finally {
               this.popClip();
            }

            contentY += inventoryHeight;
         }

         this.renderSessionActions(
            x + DETAILS_ACTIONS_X_PADDING * this.scale,
            contentY,
            width - DETAILS_ACTIONS_WIDTH_INSET * this.scale,
            session,
            alpha
         );
         contentY += DETAILS_ACTION_ROW_BUTTON_HEIGHT * this.scale + DETAILS_ACTION_ROW_GAP * this.scale;
         this.renderSessionModuleGrid(
            x + DETAILS_MODULE_GRID_X_PADDING * this.scale,
            contentY,
            width - DETAILS_MODULE_GRID_WIDTH_INSET * this.scale,
            session,
            alpha
         );
         contentY += (DETAILS_MODULE_GRID_BUTTON_HEIGHT * this.scale + DETAILS_MODULE_GRID_ROW_GAP * this.scale) * VISIBLE_MODULE_GRID_ROWS;
         this.renderLiteAndPreviewButtons(
            x + DETAILS_LITE_PREVIEW_X_PADDING * this.scale,
            contentY,
            width - DETAILS_LITE_PREVIEW_WIDTH_INSET * this.scale,
            session,
            alpha
         );
      }
   }

   private boolean isSessionModuleStageActive(BotSession session, String moduleName) {
      AutoBuy autoBuy = AutoBuy.INSTANCE.get();
      if (autoBuy != null && BotSessionManager.getInstance().isModuleActiveForSession(session, autoBuy)) {
         String stageText = autoBuy.getSessionStatus(session);
         return moduleName.equals(AUTO_SELL_MODULE) ? stageText.contains(ACTIVE_SELL_STAGE_TOKEN) : stageText.contains(ACTIVE_SETUP_STAGE_TOKEN);
      } else {
         return false;
      }
   }

   private static float luminance(int color) {
      return (LUMINANCE_RED_WEIGHT * ColorUtils.red(color) + LUMINANCE_GREEN_WEIGHT * ColorUtils.green(color) + LUMINANCE_BLUE_WEIGHT * ColorUtils.blue(color))
         / LUMINANCE_SCALE;
   }

   private void openSessionSettings(BotSession session, Bots.AnkaMode moduleKind) {
      this.settingsOpen = true;
      this.addAccountOpen = false;
      this.settingsSession = session;
      this.settingsModule = moduleKind;
      sg.BotAccountConfig account = sg.BotConfigStore.getInstance().find(session.getNickname());
      this.displayedSettings.clear();
      this.displayedSettings.addAll(this.buildSessionSettings(moduleKind));

      for (Bots.BotSetting setting : this.displayedSettings) {
         setting.value = account == null ? "" : setting.getter.apply(account);
         if (setting.value == null) {
            setting.value = "";
         }

         if (setting.settingKind == Bots.SettingKind.STRING) {
            setting.textField = new Bots.Field(setting.getMaxTextLength());
            setting.textField.numeric = setting.numeric;
            setting.textField.digitGrouped = setting.digitGrouped;
            setting.textField
               .setText(setting.digitGrouped ? groupDigits(sg.BotAccountConfig.digitsOnly(setting.value)) : setting.value);
         }
      }

      this.focusField((Bots.Field)null);
   }

   private void renderItemDropPopup(float alpha) {
      this.itemDropPopupAnimation.animateTo(this.selectedInventorySlot >= 0 ? 1.0F : 0.0F);
      float openProgress = this.itemDropPopupAnimation.getValue();
      if (!(openProgress <= MIN_ITEM_DROP_POPUP_VISIBILITY) && this.itemDropSlot >= 0 && this.itemDropSession != null) {
         float popupAlpha = alpha * openProgress;
         GuiTransform.pushScale(this.itemDropPopupX + this.itemDropPopupWidth / 2.0F, this.itemDropPopupY + this.itemDropPopupHeight / 2.0F, ITEM_DROP_POPUP_SCALE_BASE + ITEM_DROP_POPUP_SCALE_PROGRESS * openProgress);

         try {
            this.renderButton(this.itemDropPopupX, this.itemDropPopupY, this.itemDropPopupWidth, this.itemDropPopupHeight, ITEM_DROP_ACTION_TEXT, ColorUtils.argb(200, 75, 75, scaleAlpha(255, popupAlpha)), popupAlpha, true);
         } finally {
            GuiTransform.pop();
         }

         if (this.selectedInventorySlot >= 0) {
            int slotIndex = this.itemDropSlot;
            BotSession session = this.itemDropSession;
            this.popupHit = new Bots.Hit(this.itemDropPopupX, this.itemDropPopupY, this.itemDropPopupWidth, this.itemDropPopupHeight, () -> {
               BotSessionManager.getInstance().dropSessionInventoryItem(session, slotIndex);
               this.selectedInventorySlot = -1;
            });
         }
      }
   }

   private void renderAnimatedStateButton(
      float x,
      float y,
      float width,
      float height,
      String label,
      String animationKey,
      boolean enabled,
      int enabledColor,
      int disabledColor,
      float alpha,
      boolean interactive
   ) {
      float stateProgress = this.animateState(animationKey, enabled, STATE_BUTTON_DURATION_MILLIS);
      this.renderButton(
         x,
         y,
         width,
         height,
         label,
         ColorUtils.lerp(disabledColor, enabledColor, stateProgress),
         alpha,
         interactive
      );
   }

   @Subscribe
   public void onCharTyped(CharTypedEvent event) {
      if (this.menuOpen && focusedField != null) {
         char character = event.getCharacter();
         if (character >= ' ' && character != 127) {
            this.insertFocusedText(String.valueOf(character));
            event.setCancelled(true);
         }
      }
   }

   private void pushClip(float x, float y, float width, float height) {
      float[] parentClip = this.clipStack.peek();
      if (parentClip != null) {
         float left = Math.max(x, parentClip[0]);
         float top = Math.max(y, parentClip[1]);
         float right = Math.min(
            x + width, parentClip[0] + parentClip[2]
         );
         float bottom = Math.min(
            y + height, parentClip[1] + parentClip[3]
         );
         x = left;
         y = top;
         width = Math.max(0.0F, right - left);
         height = Math.max(0.0F, bottom - top);
      }

      this.clipStack.push(new float[]{x, y, width, height});
      this.panelRenderer.clipTransformedRect(x, y, width, height);
   }

   private void sendChatInput() {
      String text = this.chatField.text.trim();
      if (!text.isEmpty()) {
         if (this.broadcastChat) {
            BotSessionManager.getInstance().queueChatForAllSessions(text);
         } else {
            BotSession session = this.selectVisibleSession(BotSessionManager.getInstance().getSessions());
            if (session == null) {
               return;
            }

            BotSessionManager.getInstance().sendSessionChat(session, text);
         }

         this.chatField.setText("");
      }
   }

   private void renderSessionModuleButton(
      BotSession session,
      String moduleName,
      String label,
      float x,
      float y,
      float width,
      float alpha,
      boolean interactive
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      float height = SESSION_MODULE_BUTTON_HEIGHT * this.scale;
      Module module = this.findModule(moduleName);
      boolean owned = module != null
         && BotSessionManager.getInstance().isModuleActiveForSession(session, module);
      boolean activeStage = owned && this.isSessionModuleStageActive(session, moduleName);
      boolean available = module != null
         && (owned || BotSessionManager.getInstance().getModuleConfigurationIssue(session, module) == null);
      int fillColor = activeStage
         ? this.getContrastAccentColor(alphaByte)
         : ColorUtils.argb(90, 200, 120, alphaByte);
      this.renderAnimatedStateButton(
         x,
         y,
         width,
         height,
         activeStage ? label + " · авто" : label,
         "mod:" + moduleName + ":" + session.getNickname(),
         owned,
         fillColor,
         ColorUtils.argb(255, 255, 255, scaleAlpha(14, alpha)),
         alpha,
         available
      );

      Bots.AnkaMode settingsKind = switch (moduleName) {
         case XRAY_SETTINGS_MODULE -> Bots.AnkaMode.XRAY;
         case MINE_SETTINGS_MODULE -> Bots.AnkaMode.MINE;
         case BREW_SETTINGS_MODULE -> Bots.AnkaMode.BREW;
         case CRAFT_SETTINGS_MODULE -> Bots.AnkaMode.CRAFT;
         case POTION_SETTINGS_MODULE -> Bots.AnkaMode.POTION;
         case LOOTER_SETTINGS_MODULE -> Bots.AnkaMode.LOOTER;
         default -> null;
      };
      boolean hasSettings = settingsKind != null;
      if (hasSettings) {
         float settingsMarkerSize = SETTINGS_MARKER_SIZE * this.scale;
         sg.ShaderGuiDrawing.Rounded.draw(
            x + width - settingsMarkerSize - SETTINGS_MARKER_RIGHT_PADDING * this.scale,
            y + SETTINGS_MARKER_Y_PADDING * this.scale,
            settingsMarkerSize,
            settingsMarkerSize,
            settingsMarkerSize / 2.0F,
            ColorUtils.argb(255, 255, 255, scaleAlpha(owned ? 200 : 110, alpha))
         );
         if (interactive) {
            this.rightClickHits
               .add(
                  new Bots.Hit(
                     x,
                     y,
                     width,
                     height,
                     () -> this.openSessionSettings(session, settingsKind)
                  )
               );
         }
      }

      if (module != null && interactive) {
         this.registerClippedHit(
            new Bots.Hit(
               x,
               y,
               width,
               height,
               () -> {
                  if (!session.ownsModule(moduleName)
                     && BotSessionManager.getInstance().getModuleConfigurationIssue(session, module) != null
                     && settingsKind != null) {
                     this.openSessionSettings(session, settingsKind);
                  }

                  BotSessionManager.getInstance().toggleSessionModuleFromMenu(session, module);
               }
            )
         );
      }
   }

   private int darkenBrightColor(int color) {
      float luminance = luminance(color);
      if (luminance <= BUTTON_BRIGHT_THRESHOLD) {
         return color;
      }

      float alphaWeight = Math.min(1.0F, ColorUtils.alpha(color) / ALPHA_DARKEN_WEIGHT_SCALE);
      float darkProgress = Math.min(1.0F, (luminance - BUTTON_BRIGHT_ORIGIN) / BUTTON_BRIGHT_SPAN) * MAX_BUTTON_DARKEN * alphaWeight;
      return darkProgress <= MIN_DARKEN_PROGRESS
         ? color
         : ColorUtils.lerp(color, ColorUtils.argb(0, 0, 0, ColorUtils.alpha(color)), darkProgress);
   }

   private void cycleAddAccountFocus() {
      if (this.addAccountOpen) {
         List<Bots.Field> fields = new ArrayList<>();
         fields.add(this.nicknameField);
         if (this.proxyEnabled) {
            fields.add(this.proxyAddressField);
            fields.add(this.proxyLoginField);
            fields.add(this.proxyPasswordField);
         }

         int focusedIndex = fields.indexOf(focusedField);
         this.focusField(fields.get(focusedIndex < 0 ? 0 : (focusedIndex + 1) % fields.size()));
      }
   }

   public static boolean isAnyFieldFocused() {
      return focusedField != null;
   }

   private Module findModule(String moduleName) {
      for (Module module : Modules.getInstance().getModules()) {
         if (module.getName().equalsIgnoreCase(moduleName)) {
            return module;
         }
      }

      return null;
   }

   private void renderInteractiveToggle(
      float x,
      float y,
      float width,
      float height,
      String label,
      boolean enabled,
      float alpha,
      boolean interactive,
      Runnable action
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      this.renderAnimatedStateButton(
         x,
         y,
         width,
         height,
         label,
         "tgl:" + label,
         enabled,
         this.getContrastAccentColor(alphaByte),
         ColorUtils.argb(255, 255, 255, scaleAlpha(14, alpha)),
         alpha,
         true
      );
      if (interactive) {
         this.registerClippedHit(new Bots.Hit(x, y, width, height, action));
      }
   }

   private void applyBotRenderDistance() {
      int viewDistance = Math.round(this.botRenderDistanceSetting.getValue());
      if (viewDistance != this.lastBotRenderDistance) {
         this.lastBotRenderDistance = viewDistance;
         BotSession.defaultBackgroundViewDistance = viewDistance;

         for (BotSession session : BotSessionManager.getInstance().getSessions()) {
            if (session != BotSessionManager.getInstance().getControlledSession()) {
               session.sendClientInformation();
            }
         }
      }
   }

   private void closeMenu() {
      this.menuOpen = false;
      overlayVisible = false;
      this.dragging = false;
      this.moduleScrollbarDragging = false;
      focusedField = null;
      this.addAccountOpen = false;
      this.settingsOpen = false;
      this.accountDeleteMode = false;
      this.selectedInventorySlot = -1;
      this.previewUntilMillis = 0L;
      this.botViewRenderer.release();
   }

   private String truncateText(String text, float fontSize, float maxWidth) {
      if (Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text) <= maxWidth) {
         return text;
      }

      StringBuilder result = new StringBuilder();

      for (int characterIndex = 0;
         characterIndex < text.length()
            && !(
               Fonts.SUS_MEDIUM
                     .get(fontSize)
                     .stringWidth(result.toString() + text.charAt(characterIndex) + "..")
                  > maxWidth
            );
         characterIndex++
      ) {
         result.append(text.charAt(characterIndex));
      }

      return result + "..";
   }

   private static void formatDigitGroupedField(Bots.Field field) {
      if (field != null && field.digitGrouped) {
         int digitCursorIndex = 0;

         for (int oldCharacterIndex = 0;
            oldCharacterIndex < field.cursor && oldCharacterIndex < field.text.length();
            oldCharacterIndex++
         ) {
            if (Character.isDigit(field.text.charAt(oldCharacterIndex))) {
               digitCursorIndex++;
            }
         }

         String digits = field.text.replaceAll(FORMAT_NON_DIGIT_PATTERN, "");
         field.text = groupDigits(digits);
         int newCursorIndex = 0;

         for (int newCharacterIndex = 0;
            newCursorIndex < field.text.length() && newCharacterIndex < digitCursorIndex;
            newCursorIndex++
         ) {
            if (Character.isDigit(field.text.charAt(newCursorIndex))) {
               newCharacterIndex++;
            }
         }

         field.cursor = field.selectionAnchor = newCursorIndex;
      }
   }

   private float getInventoryPanelHeight() {
      float slotSize = this.getInventorySlotSize();
      return INVENTORY_TITLE_HEIGHT * this.scale
         + slotSize
         + INVENTORY_ARMOR_GAP * this.scale
         + (slotSize + 2.0F * this.scale) * INVENTORY_MAIN_ROWS
         + INVENTORY_HOTBAR_GAP * this.scale
         + slotSize
         + INVENTORY_BOTTOM_HEIGHT * this.scale;
   }

   private static Bots.BotSetting booleanSetting(
      String label, Function<sg.BotAccountConfig, Boolean> booleanGetter, BiConsumer<sg.BotAccountConfig, Boolean> booleanSetter
   ) {
      return new Bots.BotSetting(
         Bots.SettingKind.BOOL,
         label,
         null,
         null,
         getterAccount -> booleanGetter.apply(getterAccount) ? BOOLEAN_GETTER_TRUE_ENCODED : BOOLEAN_GETTER_FALSE_ENCODED,
         (setterAccount, encodedValue) -> booleanSetter.accept(setterAccount, BOOLEAN_SETTER_TRUE_ENCODED.equals(encodedValue))
      );
   }

   private void tickMenuKey() {
      if (this.menuKeySetting.isBound()) {
         if (!AlphaNoticeScreen.isOpen() && !ChangelogScreen.isOpen()) {
            boolean pressed = FTHelper.isKeybindDown(this.menuKeySetting);
            if (pressed && !this.menuKeyWasPressed && !this.hasVisibleTextFocus()) {
               if (this.menuOpen) {
                  this.closeMenu();
               } else {
                  this.menuOpen = true;
               }
            }

            this.menuKeyWasPressed = pressed;
         }
      }
   }

   private float getInventorySlotSize() {
      return (this.getDetailsWidth() - INVENTORY_SLOT_LEFT_RESERVED * this.scale - INVENTORY_SLOT_RIGHT_RESERVED * this.scale) / INVENTORY_GRID_COLUMNS;
   }

   public static void closeActiveMenu() {
      try {
         Bots module = Module.getModule(Bots.class);
         if (module != null) {
            module.closeMenu();
         }
      } catch (Throwable closeFailure) {
      }
   }

   private void renderStatCard(
      float x,
      float y,
      float width,
      String label,
      String value,
      sg.SlidingTextRenderer valueRenderer,
      float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         STAT_CARD_HEIGHT * this.scale,
         STAT_CARD_RADIUS * this.scale,
         ColorUtils.argb(255, 255, 255, scaleAlpha(8, alpha))
      );
      Fonts.SUS_MEDIUM
         .get(STAT_CARD_LABEL_FONT_SIZE * this.scale)
         .drawStringHorizontallyCentered(
            capitalize(label),
            x + width / 2.0F,
            y + STAT_CARD_LABEL_Y_OFFSET * this.scale,
            this.themeRenderer.subduedTextColor(scaleAlpha(190, alpha))
         );
      valueRenderer.renderCenteredChangedPart(
         Fonts.SUS_MEDIUM,
         STAT_CARD_VALUE_FONT_SIZE * this.scale,
         this.truncateText(capitalize(value), STAT_CARD_TRUNCATE_FONT_SIZE * this.scale, width - STAT_CARD_VALUE_RESERVED_WIDTH * this.scale),
         x + width / 2.0F,
         y + STAT_CARD_VALUE_Y_OFFSET * this.scale,
         this.themeRenderer.white(alphaByte)
      );
   }

   private float animateState(String key, boolean target, Easing easing, long durationMillis) {
      Animation animation = this.keyedAnimations.computeIfAbsent(key, animationKey -> {
         Animation createdAnimation = new Animation(easing, durationMillis);
         createdAnimation.snapTo(target ? 1.0F : 0.0F);
         return createdAnimation;
      });
      animation.animateTo(target ? 1.0F : 0.0F);
      return animation.getValue();
   }

   private static String getDefaultLooterMode() {
      try {
         AutoLooter module = BritvaClient.getInstance().getModules().get(AutoLooter.class);
         return module == null ? FALLBACK_LOOTER_MODE : module.getConfiguredMode();
      } catch (Throwable lookupFailure) {
         return LOOTER_LOOKUP_FAILURE_MODE;
      }
   }

   private String readSessionAnarchy(BotSession session) {
      ClientLevel level = session.getLevel();
      if (level == null) {
         return null;
      }

      for (Objective objective : level.getScoreboard().getObjectives()) {
         String displayName = objective.getDisplayName().getString();
         int anarchyStart = displayName.indexOf(ANARCHY_OBJECTIVE_FIND_TOKEN);
         if (anarchyStart >= 0) {
            StringBuilder digits = new StringBuilder();

            for (int characterIndex = anarchyStart + ANARCHY_OBJECTIVE_SKIP_PREFIX.length();
               characterIndex < displayName.length();
               characterIndex++
            ) {
               char character = displayName.charAt(characterIndex);
               if (character < '0' || character > '9') {
                  break;
               }

               digits.append(character);
            }

            if (digits.length() > 0) {
               return digits.toString();
            }
         }
      }

      return null;
   }

   private void renderChatBar(float x, float y, float width, float alpha) {
      int alphaByte = scaleAlpha(255, alpha);
      float inputHeight = CHAT_INPUT_BASE_HEIGHT * this.scale - CHAT_INPUT_HEIGHT_INSET * this.scale;
      float sendWidth = CHAT_SEND_WIDTH * this.scale;
      float inputPadding = inputHeight;
      this.chatX = x;
      this.chatY = y;
      this.chatWidth = width - sendWidth - inputPadding - CHAT_INPUT_RESERVED_GAP * this.scale;
      this.chatHeight = inputHeight;
      this.chatField.x = this.chatX;
      this.chatField.y = this.chatY;
      this.chatField.width = this.chatWidth;
      this.chatField.height = this.chatHeight;
      this.chatFocusAnimation.animateTo(focusedField == this.chatField ? 1.0F : 0.0F);
      float focusProgress = this.chatFocusAnimation.getValue();
      GuiTransform.pushScale(this.chatX + this.chatWidth / 2.0F, this.chatY + inputHeight / 2.0F, CHAT_FOCUS_SCALE_BASE + focusProgress * CHAT_FOCUS_SCALE_PROGRESS);

      try {
         this.renderChatInput(inputHeight, alpha, focusProgress);
      } finally {
         GuiTransform.pop();
      }
   }

   private static Bots.BotSetting stringSetting(
      String label,
      String placeholder,
      Function<sg.BotAccountConfig, String> getter,
      BiConsumer<sg.BotAccountConfig, String> setter
   ) {
      return new Bots.BotSetting(Bots.SettingKind.STRING, label, placeholder, null, getter, setter);
   }

   private void initializePanelPosition() {
      if (!this.positionInitialized) {
         if (this.panelXSetting.getValue() >= 0.0F && this.panelYSetting.getValue() >= 0.0F) {
            this.panelX = this.targetPanelX = this.panelXSetting.getValue();
            this.panelY = this.targetPanelY = this.panelYSetting.getValue();
            this.positionInitialized = true;
         } else if (!(this.panelHeight <= 0.0F)) {
            this.panelX = this.targetPanelX = Math.max(INITIAL_PANEL_MIN_X, (GuiTransform.getScreenWidth() - this.panelWidth) / 2.0F);
            this.panelY = this.targetPanelY = Math.max(INITIAL_PANEL_MIN_Y, (GuiTransform.getScreenHeight() - this.panelHeight) / 2.0F);
            this.positionInitialized = true;
         }
      }
   }

   private String getFocusedSelection() {
      Bots.Field field = focusedField;
      if (field == null) {
         return "";
      }

      int selectionStart = Math.min(field.cursor, field.selectionAnchor);
      int selectionEnd = Math.max(field.cursor, field.selectionAnchor);
      return selectionStart == selectionEnd
         ? ""
         : field.text.substring(selectionStart, selectionEnd);
   }

   private boolean isSessionPathing(BotSession session) {
      IBaritone baritone = session.getBaritone();
      return baritone != null && baritone.getPathingBehavior().isPathing();
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      this.closeMenu();
      this.leftClickHits.clear();
      this.grabMouseIfNoScreen();
   }

   private String formatSessionModuleStage(BotSession session) {
      boolean anyOwned = false;

      for (String[] modulePair : MODULE_LABEL_PAIRS) {
         Module module = this.findModule(modulePair[0]);
         if (module != null && BotSessionManager.getInstance().isModuleActiveForSession(session, module)) {
            anyOwned = true;
            String stageText = module.getSessionStatus(session);
            if (stageText != null) {
               return modulePair[1] + ": " + stageText;
            }
         }
      }

      return anyOwned ? ACTIVE_STAGE_TEXT : INACTIVE_STAGE_TEXT;
   }

   private boolean containsPanel(float mouseX, float mouseY) {
      return mouseX >= this.panelX
         && mouseX <= this.panelX + this.panelWidth
         && mouseY >= this.panelY
         && mouseY <= this.panelY + this.panelHeight;
   }

   private static String capitalize(String text) {
      if (text != null && !text.isEmpty()) {
         char firstCharacter = text.charAt(0);
         char uppercaseCharacter = Character.toUpperCase(firstCharacter);
         return uppercaseCharacter == firstCharacter
            ? text
            : uppercaseCharacter + text.substring(1);
      } else {
         return text;
      }
   }

   private float mouseY() {
      return (float)(mc.mouseHandler.ypos() / MOUSE_Y_DIVISOR);
   }

   private static int scaleAlpha(int alphaByte, float alpha) {
      return Math.max(0, Math.min(255, Math.round(alphaByte * alpha)));
   }

   private void toggleSessionFollow(BotSession session) {
      IBaritone baritone = session.getBaritone();
      if (baritone == null) {
         ClientChat.send("§c[Bot] У " + session.getNickname() + " нет Baritone");
      } else if (baritone.getPathingBehavior().isPathing()) {
         baritone.getPathingBehavior().cancelEverything();
         ClientChat.send("§7[Bot] " + session.getNickname() + " остановлен");
      } else {
         LocalPlayer controlledPlayer = BotSessionManager.getInstance().getForegroundPlayer();
         BotSession controlledSession = BotSessionManager.getInstance().getControlledSession();
         if (controlledPlayer != null && controlledSession != null) {
            int goalX = controlledPlayer.getBlockX();
            int goalY = controlledPlayer.getBlockY();
            int goalZ = controlledPlayer.getBlockZ();
            String sessionAnarchy = this.readSessionAnarchy(session);
            String controlledAnarchy = this.readSessionAnarchy(controlledSession);
            if (controlledAnarchy != null && !controlledAnarchy.equals(sessionAnarchy)) {
               ClientPacketListener listener = session.getRawPacketListener();
               if (listener == null) {
                  ClientChat.send("§c[Bot] " + session.getNickname() + " ещё не в игре");
               } else {
                  session.setLevelTransitionTarget(
                     goalX,
                     goalY,
                     goalZ,
                     session.getRawLevel(),
                     System.currentTimeMillis() + PENDING_FOLLOW_EXPIRY_MILLIS
                  );
                  BotSessionManager.getInstance().runInSessionContext(session, () -> listener.sendCommand("an" + controlledAnarchy));
                  ClientChat.send("§7[Bot] " + session.getNickname() + " переходит на анархию " + controlledAnarchy);
               }
            } else if (session.getLevel() != null
               && controlledPlayer.level() != null
               && !session.getLevel().dimension().equals(controlledPlayer.level().dimension())) {
               ClientChat.send("§c[Bot] " + session.getNickname() + " в другом измерении");
            } else {
               BotSessionManager.configureSmoothLook();
               baritone.getCustomGoalProcess()
                  .setGoalAndPath(new GoalBlock(goalX, goalY, goalZ));
               ClientChat.send(
                  "§7[Bot] "
                     + session.getNickname()
                     + " идёт к "
                     + goalX
                     + " "
                     + goalY
                     + " "
                     + goalZ
               );
            }
         }
      }
   }

   private float getSessionDetailsHeight(BotSession session) {
      float moduleHeight = (DETAILS_MODULE_BUTTON_HEIGHT * this.scale + DETAILS_MODULE_ROW_GAP * this.scale) * (1 + VISIBLE_MODULE_GRID_ROWS) + DETAILS_ACTION_ROW_HEIGHT * this.scale;
      float detailsHeight = DETAILS_HEADER_HEIGHT * this.scale + moduleHeight + DETAILS_FOOTER_HEIGHT * this.scale;
      return session != null && session.getInventory() != null
         ? detailsHeight + this.getInventoryPanelHeight()
         : detailsHeight;
   }

   private void renderSessionInventory(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      BotSession session,
      Inventory inventory,
      float alpha
   ) {
      float slotSize = this.getInventorySlotSize();
      float gap = 2.0F * this.scale;
      Fonts.SUS_MEDIUM.get(INVENTORY_TITLE_FONT_SIZE * this.scale).drawString(INVENTORY_TITLE, x, y, this.themeRenderer.subduedTextColor(scaleAlpha(160, alpha)));
      y += INVENTORY_RENDER_TITLE_HEIGHT * this.scale;

      for (int armorIndex = 0; armorIndex < 4; armorIndex++) {
         this.renderInventorySlot(
            graphics,
            x + armorIndex * (slotSize + gap),
            y,
            slotSize,
            session,
            inventory,
            39 - armorIndex,
            alpha
         );
      }

      this.renderInventorySlot(
         graphics,
         x + width - slotSize,
         y,
         slotSize,
         session,
         inventory,
         40,
         alpha
      );
      y += slotSize + INVENTORY_ARMOR_MAIN_GAP * this.scale;

      for (int mainRow = 0; mainRow < 3; mainRow++) {
         for (int mainColumn = 0; mainColumn < 9; mainColumn++) {
            this.renderInventorySlot(
               graphics,
               x + mainColumn * (slotSize + gap),
               y,
               slotSize,
               session,
               inventory,
               9 + mainRow * 9 + mainColumn,
               alpha
            );
         }

         y += slotSize + gap;
      }

      y += 2.0F * this.scale;
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         INVENTORY_SEPARATOR_SIZE * this.scale,
         0.0F,
         ColorUtils.argb(255, 255, 255, scaleAlpha(14, alpha))
      );
      y += INVENTORY_MAIN_HOTBAR_GAP * this.scale;
      int selectedHotbarIndex = inventory.selected;

      for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
         float slotX = x + hotbarIndex * (slotSize + gap);
         this.renderInventorySlot(
            graphics,
            slotX,
            y,
            slotSize,
            session,
            inventory,
            hotbarIndex,
            alpha
         );
         if (hotbarIndex == selectedHotbarIndex) {
            sg.ShaderGuiDrawing.RoundedOutline.draw(
               slotX,
               y,
               slotSize,
               slotSize,
               SELECTED_HOTBAR_OUTLINE_RADIUS * this.scale,
               this.getContrastAccentColor(scaleAlpha(255, alpha)),
               1.0F
            );
         }
      }

      this.renderItemDropPopup(alpha);
   }

   public static float getOverlayScale() {
      try {
         Bots module = Module.getModule(Bots.class);
         return module == null ? 1.0F : module.scaleSetting.getValue();
      } catch (Throwable lookupFailure) {
         return 1.0F;
      }
   }

   @Subscribe
   public void onMouseScroll(MouseScrollEvent event) {
      if (this.menuOpen && event.getScrollAmount() != 0.0) {
         float mouseX = this.mouseX();
         float mouseY = this.mouseY();
         if (this.containsPanel(mouseX, mouseY)) {
            if (Screen.hasControlDown()) {
               this.scaleSetting.setValue(this.scaleSetting.getValue() + (event.getScrollAmount() > 0.0 ? SCALE_SCROLL_INCREMENT : SCALE_SCROLL_DECREMENT));
               event.setCancelled(true);
            } else if (this.accountMaxScroll > 0.0F
               && mouseX >= this.accountViewportX
               && mouseX <= this.accountViewportX + this.accountViewportWidth
               && mouseY >= this.accountViewportY
               && mouseY <= this.accountViewportY + this.accountViewportHeight) {
               this.accountScrollTarget = Math.max(0.0F, Math.min(this.accountMaxScroll, this.accountScrollTarget - (float)event.getScrollAmount() * ACCOUNT_SCROLL_STEP * this.scale));
               event.setCancelled(true);
            } else {
               if (this.moduleMaxScroll > 0.0F
                  && mouseX >= this.moduleViewportX
                  && mouseX <= this.moduleViewportX + this.moduleViewportWidth
                  && mouseY >= this.moduleViewportY
                  && mouseY <= this.moduleViewportY + this.moduleViewportHeight) {
                  this.moduleScrollTarget = Math.max(0.0F, Math.min(this.moduleMaxScroll, this.moduleScrollTarget - (float)event.getScrollAmount() * (MODULE_SCROLL_BUTTON_HEIGHT * this.scale + MODULE_SCROLL_ROW_GAP * this.scale)));
                  event.setCancelled(true);
               }
            }
         }
      }
   }

   private void renderPanel(GuiGraphics graphics, float alpha) {
      this.leftClickHits.clear();
      this.popupHit = null;
      this.rightClickHits.clear();
      this.clipStack.clear();
      BotSessionManager.getInstance().ensureControlledSession();
      List<BotSession> sessions = BotSessionManager.getInstance().getSessions();
      List<sg.BotAccountConfig> inactiveAccounts = this.getInactiveAccounts();
      BotSession session = this.selectVisibleSession(sessions);
      float maxAccountHeight = BASE_VISIBLE_ACCOUNT_ROWS * (BASE_VISIBLE_ACCOUNT_ROW_HEIGHT * this.scale);
      int visibleSessionCount = Math.min(Math.max(sessions.size(), 1), 6);
      float accountContentHeight = sessions.size() * (ACCOUNT_CONTENT_ROW_HEIGHT * this.scale)
         + (inactiveAccounts.isEmpty() ? 0.0F : INACTIVE_ACCOUNT_HEADER_HEIGHT * this.scale + inactiveAccounts.size() * (INACTIVE_ACCOUNT_CONTENT_ROW_HEIGHT * this.scale));
      float accountListHeight = Math.min(
         maxAccountHeight,
         visibleSessionCount * (ACCOUNT_LIST_HEIGHT_ROW_HEIGHT * this.scale)
            + (inactiveAccounts.isEmpty() ? 0.0F : ACCOUNT_LIST_HEIGHT_INACTIVE_HEADER * this.scale + inactiveAccounts.size() * (ACCOUNT_LIST_HEIGHT_INACTIVE_ROW * this.scale))
      );
      float detailsHeight = Math.max(accountListHeight, this.getSessionDetailsHeight(session));
      this.accountMaxScroll = Math.max(0.0F, accountContentHeight - (detailsHeight - this.getAccountFooterHeight() - ACCOUNT_SCROLL_RESERVED_MARGIN * this.scale));
      this.accountScrollTarget = Math.min(this.accountScrollTarget, this.accountMaxScroll);
      this.accountScrollAnimation.animateTo(this.accountScrollTarget);
      this.accountScroll = this.accountScrollAnimation.getValue();
      this.panelWidth = PANEL_WIDTH * this.scale;
      this.panelHeight = PANEL_HEADER_HEIGHT * this.scale + PANEL_TOP_PADDING * this.scale + detailsHeight + PANEL_CHAT_HEIGHT * this.scale + PANEL_BOTTOM_PADDING * this.scale;
      this.clampInitializedPanelPosition();
      float panelX = this.panelX;
      float panelY = this.panelY;
      this.drawMaterialPanel(panelX, panelY, this.panelWidth, this.panelHeight, PANEL_RADIUS * this.scale, alpha);
      this.renderPanelHeader(panelX, panelY, alpha, sessions, inactiveAccounts);
      float contentY = panelY + PANEL_CONTENT_HEADER_HEIGHT * this.scale + PANEL_CONTENT_TOP_GAP * this.scale / 2.0F;
      this.renderAccountList(
         panelX + ACCOUNT_COLUMN_X_OFFSET * this.scale,
         contentY,
         ACCOUNT_COLUMN_WIDTH * this.scale,
         detailsHeight,
         sessions,
         inactiveAccounts,
         session,
         alpha
      );
      this.renderSessionDetails(
         graphics,
         panelX + DETAILS_COLUMN_X_OFFSET * this.scale + DETAILS_ACCOUNT_COLUMN_WIDTH * this.scale + DETAILS_COLUMN_GAP * this.scale,
         contentY,
         this.getDetailsWidth(),
         detailsHeight,
         session,
         alpha
      );
      this.renderChatBar(
         panelX + CHAT_BAR_X_PADDING * this.scale,
         contentY + detailsHeight + CHAT_BAR_TOP_GAP * this.scale,
         this.panelWidth - CHAT_BAR_SIDE_PADDING * this.scale * 2.0F,
         alpha
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         panelX,
         panelY,
         this.panelWidth,
         this.panelHeight,
         CHAT_BAR_RADIUS * this.scale,
         ColorUtils.argb(255, 255, 255, scaleAlpha(10, alpha)),
         1.0F
      );
      this.renderAddAccountDialog(alpha);
      this.renderSessionSettings(alpha);
   }

   private void drawSubpanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha
   ) {
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, scaleAlpha(4, alpha))
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, scaleAlpha(6, alpha)),
         1.0F
      );
   }

   private void stopSessionAutomationAndHub(BotSession session) {
      BotSessionManager manager = BotSessionManager.getInstance();

      for (String moduleName : MANAGED_MODULE_NAMES) {
         Module module = this.findModule(moduleName);
         if (module != null && session.ownsModule(moduleName)) {
            manager.toggleSessionModule(session, module);
         }
      }

      IBaritone baritone = session.getBaritone();
      if (baritone != null) {
         baritone.getPathingBehavior().cancelEverything();
      }

      manager.sendSessionChat(session, HUB_COMMAND);
      ClientChat.send("§7[Bot] " + session.getNickname() + ": функции сняты, уходит в хаб");
   }

   private float getDetailsWidth() {
      return DETAILS_BASE_PANEL_WIDTH * this.scale - DETAILS_BASE_ACCOUNT_WIDTH * this.scale - DETAILS_SIDE_PADDING * this.scale * 2.0F - DETAILS_COLUMN_WIDTH_GAP * this.scale;
   }

   private float animateState(String key, boolean target, long durationMillis) {
      return this.animateState(key, target, Easing.CUBIC_OUT, durationMillis);
   }

   private int findFieldCursorIndex(Bots.Field field, float textOffsetX) {
      float fontSize = CURSOR_LOOKUP_FONT_SIZE * this.scale;

      for (int characterIndex = 1; characterIndex <= field.text.length(); characterIndex++) {
         if (Fonts.SUS_MEDIUM.get(fontSize).stringWidth(field.text.substring(0, characterIndex))
            > textOffsetX) {
            return characterIndex - 1;
         }
      }

      return field.text.length();
   }

   private void renderSessionStatCards(
      float x, float y, float width, BotSession session, float alpha
   ) {
      float gap = STAT_CARD_GAP * this.scale;
      float cardWidth = (width - gap * 2.0F) / STAT_CARD_COUNT;
      AutoBuy autoBuy = AutoBuy.INSTANCE.get();
      this.renderStatCard(x, y, cardWidth, ANARCHY_STAT_LABEL, this.formatSessionAnarchy(session), this.anarchyTextRenderer, alpha);
      this.renderStatCard(
         x + cardWidth + gap,
         y,
         cardWidth,
         BALANCE_STAT_LABEL,
         this.formatSessionBalance(session),
         this.balanceTextRenderer,
         alpha
      );
      this.renderStatCard(
         x + (cardWidth + gap) * 2.0F,
         y,
         cardWidth,
         STAGE_STAT_LABEL,
         this.formatSessionModuleStage(session),
         this.stageTextRenderer,
         alpha
      );
   }

   private void renderAddAccountDialog(float alpha) {
      this.addAccountAnimation.animateTo(this.addAccountOpen ? 1.0F : 0.0F);
      float openProgress = this.addAccountAnimation.getValue();
      if (!(openProgress <= MIN_ADD_ACCOUNT_VISIBILITY)) {
         float dialogAlpha = alpha * openProgress;
         int alphaByte = scaleAlpha(255, dialogAlpha);
         sg.ShaderGuiDrawing.Rounded.draw(this.panelX, this.panelY, this.panelWidth, this.panelHeight, ADD_ACCOUNT_OVERLAY_RADIUS * this.scale, ColorUtils.argb(0, 0, 0, scaleAlpha(150, dialogAlpha)));
         float dialogWidth = ADD_ACCOUNT_DIALOG_WIDTH * this.scale;
         float targetHeight = (this.proxyEnabled ? ADD_ACCOUNT_PROXY_HEIGHT : ADD_ACCOUNT_SIMPLE_HEIGHT) * this.scale;
         if (this.addAccountHeightAnimation.getValue() <= ADD_ACCOUNT_HEIGHT_INIT_THRESHOLD) {
            this.addAccountHeightAnimation.snapTo(targetHeight);
         }

         this.addAccountHeightAnimation.animateTo(targetHeight);
         float dialogHeight = this.addAccountHeightAnimation.getValue();
         float dialogX = this.panelX + (this.panelWidth - dialogWidth) / 2.0F;
         float dialogY = this.panelY + (this.panelHeight - dialogHeight) / 2.0F;
         this.addAccountDialogX = dialogX;
         this.addAccountDialogY = dialogY;
         this.addAccountDialogWidth = dialogWidth;
         this.addAccountDialogHeight = dialogHeight;
         if (this.addAccountOpen) {
            this.leftClickHits.clear();
            this.popupHit = null;
         }

         GuiTransform.pushScale(
            dialogX + dialogWidth / 2.0F,
            dialogY + dialogHeight / 2.0F,
            ADD_ACCOUNT_DIALOG_SCALE_BASE + ADD_ACCOUNT_DIALOG_SCALE_PROGRESS * openProgress
         );

         try {
            sg.ShaderGuiDrawing.Rounded.draw(
               dialogX,
               dialogY,
               dialogWidth,
               dialogHeight,
               ADD_ACCOUNT_DIALOG_RADIUS * this.scale,
               ColorUtils.argb(18, 18, 20, scaleAlpha(250, dialogAlpha))
            );
            sg.ShaderGuiDrawing.RoundedOutline.draw(
               dialogX,
               dialogY,
               dialogWidth,
               dialogHeight,
               ADD_ACCOUNT_HEADER_Y_OFFSET * this.scale,
               this.getContrastAccentColor(scaleAlpha(90, dialogAlpha)),
               1.0F
            );
            this.pushClip(dialogX, dialogY, dialogWidth, dialogHeight);
            float rowY = dialogY + ADD_ACCOUNT_CONTENT_Y_OFFSET * this.scale;
            Fonts.SUS_MEDIUM
               .get(ADD_ACCOUNT_HEADER_FONT_SIZE * this.scale)
               .drawStringVerticallyCentered(ADD_ACCOUNT_TITLE, dialogX + ADD_ACCOUNT_HEADER_X_PADDING * this.scale, rowY, this.themeRenderer.white(alphaByte));
            rowY += ADD_ACCOUNT_HEADER_HEIGHT * this.scale;
            float randomButtonWidth = RANDOM_NICKNAME_BUTTON_WIDTH * this.scale;
            float inputHeight = NICKNAME_INPUT_HEIGHT * this.scale;
            float inputGap = NICKNAME_INPUT_GAP * this.scale;
            float randomButtonX = dialogX + dialogWidth - NICKNAME_RIGHT_PADDING * this.scale - randomButtonWidth;
            this.renderTextField(
               this.nicknameField,
               dialogX + NICKNAME_INPUT_X_PADDING * this.scale,
               rowY,
               dialogWidth - NICKNAME_INPUT_RESERVED_WIDTH * this.scale - randomButtonWidth - inputGap,
               inputHeight,
               NICKNAME_PLACEHOLDER,
               false,
               dialogAlpha
            );
            this.renderButton(
               randomButtonX,
               rowY,
               randomButtonWidth,
               inputHeight,
               RANDOM_NICKNAME_GLYPH,
               this.getContrastAccentColor(alphaByte),
               dialogAlpha,
               true
            );
            if (this.addAccountOpen) {
               this.registerClippedHit(
                  new Bots.Hit(randomButtonX, rowY, randomButtonWidth, inputHeight, this::generateNickname)
               );
            }

            rowY += NICKNAME_ROW_HEIGHT * this.scale;
            Fonts.SUS_MEDIUM
               .get(PROXY_LABEL_FONT_SIZE * this.scale)
               .drawStringVerticallyCentered(
                  PROXY_LABEL,
                  dialogX + PROXY_LABEL_X_PADDING * this.scale,
                  rowY + PROXY_LABEL_Y_OFFSET * this.scale,
                  this.themeRenderer.subduedTextColor(alphaByte)
               );
            float proxyButtonHeight = PROXY_BUTTON_HEIGHT * this.scale;
            float proxyButtonWidth = dialogX
               + dialogWidth
               - PROXY_BUTTON_RIGHT_PADDING * this.scale
               - proxyButtonHeight * 2.0F
               - PROXY_BUTTON_TOTAL_RIGHT_INSET * this.scale;
            this.renderToggleButton(
               proxyButtonWidth,
               rowY,
               proxyButtonHeight,
               PROXY_PROTOCOL_BUTTON_Y_OFFSET * this.scale,
               PROXY_ENABLED_ANIMATION_KEY,
               !this.proxyEnabled,
               dialogAlpha,
               () -> this.proxyEnabled = false
            );
            this.renderToggleButton(
               proxyButtonWidth + proxyButtonHeight + PROXY_PROTOCOL_GAP * this.scale,
               rowY,
               proxyButtonHeight,
               PROXY_ENABLED_BUTTON_Y_OFFSET * this.scale,
               PROXY_ENABLED_ANIMATION_LABEL,
               this.proxyEnabled,
               dialogAlpha,
               () -> this.proxyEnabled = true
            );
            rowY += PROXY_TOGGLE_ROW_HEIGHT * this.scale;
            if (this.proxyEnabled) {
               float proxyProtocolX = dialogX
                  + dialogWidth
                  - PROXY_PROTOCOL_RIGHT_PADDING * this.scale
                  - proxyButtonHeight * 2.0F
                  - PROXY_PROTOCOL_TOTAL_RIGHT_INSET * this.scale;
               Fonts.SUS_MEDIUM
                  .get(PROXY_PROTOCOL_FONT_SIZE * this.scale)
                  .drawStringVerticallyCentered(
                     PROXY_PROTOCOL_LABEL,
                     dialogX + PROXY_PROTOCOL_X_PADDING * this.scale,
                     rowY + PROXY_PROTOCOL_Y_OFFSET * this.scale,
                     this.themeRenderer.subduedTextColor(alphaByte)
                  );
               this.renderToggleButton(
                  proxyProtocolX,
                  rowY,
                  proxyButtonHeight,
                  SOCKS5_BUTTON_Y_OFFSET * this.scale,
                  SOCKS5_BUTTON_TEXT,
                  !this.socks4,
                  dialogAlpha,
                  () -> this.socks4 = false
               );
               this.renderToggleButton(
                  proxyProtocolX + proxyButtonHeight + SOCKS_PROTOCOL_BUTTON_GAP * this.scale,
                  rowY,
                  proxyButtonHeight,
                  SOCKS4_BUTTON_Y_OFFSET * this.scale,
                  SOCKS4_BUTTON_TEXT,
                  this.socks4,
                  dialogAlpha,
                  () -> this.socks4 = true
               );
               rowY += PROXY_ADDRESS_ROW_HEIGHT * this.scale;
               this.renderTextField(
                  this.proxyAddressField,
                  dialogX + PROXY_ADDRESS_X_PADDING * this.scale,
                  rowY,
                  dialogWidth - PROXY_ADDRESS_RESERVED_WIDTH * this.scale,
                  PROXY_ADDRESS_INPUT_HEIGHT * this.scale,
                  PROXY_ADDRESS_PLACEHOLDER,
                  false,
                  dialogAlpha
               );
               rowY += PROXY_LOGIN_ROW_HEIGHT * this.scale;
               this.renderTextField(
                  this.proxyLoginField,
                  dialogX + PROXY_LOGIN_X_PADDING * this.scale,
                  rowY,
                  dialogWidth - PROXY_LOGIN_RESERVED_WIDTH * this.scale,
                  PROXY_LOGIN_INPUT_HEIGHT * this.scale,
                  PROXY_LOGIN_PLACEHOLDER,
                  false,
                  dialogAlpha
               );
               rowY += PROXY_PASSWORD_ROW_HEIGHT * this.scale;
               this.renderTextField(
                  this.proxyPasswordField,
                  dialogX + PROXY_PASSWORD_X_PADDING * this.scale,
                  rowY,
                  dialogWidth - PROXY_PASSWORD_RESERVED_WIDTH * this.scale,
                  PROXY_PASSWORD_INPUT_HEIGHT * this.scale,
                  PROXY_PASSWORD_PLACEHOLDER,
                  true,
                  dialogAlpha
               );
               rowY += ADD_ACCOUNT_PROXY_EXTRA_HEIGHT * this.scale;
            }

            float footerHeight = ADD_ACCOUNT_FOOTER_BUTTON_HEIGHT * this.scale;
            float footerButtonWidth = (dialogWidth - ADD_ACCOUNT_FOOTER_BUTTON_RESERVED_WIDTH * this.scale) / 2.0F;
            this.renderButton(
               dialogX + ADD_ACCOUNT_CANCEL_X_PADDING * this.scale,
               rowY,
               footerButtonWidth,
               footerHeight,
               ADD_ACCOUNT_CANCEL_TEXT,
               ColorUtils.argb(255, 255, 255, scaleAlpha(14, dialogAlpha)),
               dialogAlpha,
               true
            );
            this.renderButton(
               dialogX + ADD_ACCOUNT_CANCEL_HEIGHT * this.scale + footerButtonWidth,
               rowY,
               footerButtonWidth,
               footerHeight,
               ADD_ACCOUNT_SAVE_TEXT,
               this.getContrastAccentColor(alphaByte),
               dialogAlpha,
               true
            );
            if (this.addAccountOpen) {
               this.registerClippedHit(
                  new Bots.Hit(
                     dialogX + ADD_ACCOUNT_SAVE_X_PADDING * this.scale,
                     rowY,
                     footerButtonWidth,
                     footerHeight,
                     () -> {
                        this.addAccountOpen = false;
                        this.focusField((Bots.Field)null);
                     }
                  )
               );
               this.registerClippedHit(
                  new Bots.Hit(
                     dialogX + ADD_ACCOUNT_SAVE_HEIGHT * this.scale + footerButtonWidth,
                     rowY,
                     footerButtonWidth,
                     footerHeight,
                     this::saveNewAccount
                  )
               );
               this.registerClippedHit(new Bots.Hit(dialogX, dialogY, dialogWidth, dialogHeight, () -> {}));
            }
         } finally {
            this.popClip();
            GuiTransform.pop();
         }
      }
   }

   private void renderAccountList(
      float x,
      float y,
      float width,
      float height,
      List<BotSession> sessions,
      List<sg.BotAccountConfig> inactiveAccounts,
      BotSession selectedSession,
      float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      float rowHeight = ACCOUNT_ROW_HEIGHT * this.scale;
      float inactiveRowHeight = INACTIVE_ACCOUNT_ROW_HEIGHT * this.scale;
      this.accountDeleteAnimation.animateTo(this.accountDeleteMode ? 1.0F : 0.0F);
      this.drawSubpanel(x, y, width, height, ACCOUNT_LIST_RADIUS * this.scale, alpha);
      float viewportHeight = height - this.getAccountFooterHeight();
      this.accountViewportX = x;
      this.accountViewportY = y;
      this.accountViewportWidth = width;
      this.accountViewportHeight = viewportHeight;
      if (sessions.isEmpty()) {
         Fonts.SUS_MEDIUM
            .get(EMPTY_ACCOUNT_FONT_SIZE * this.scale)
            .drawStringCenteredBoth(
               EMPTY_ACCOUNT_TEXT,
               x + width / 2.0F,
               y + EMPTY_ACCOUNT_Y_OFFSET * this.scale,
               this.themeRenderer.subduedTextColor(alphaByte)
            );
      }

      this.pushClip(x, y + 2.0F * this.scale, width, viewportHeight - ACCOUNT_CLIP_VERTICAL_INSET * this.scale);

      try {
         float startY = y + ACCOUNT_START_Y_INSET * this.scale - this.accountScroll;
         float selectedOffset = 0.0F;

         for (BotSession session : sessions) {
            if (session == selectedSession) {
               break;
            }

            selectedOffset += rowHeight;
         }

         if (!this.selectionAnimationInitialized) {
            this.selectedSessionAnimation.snapTo(selectedOffset);
            this.selectionAnimationInitialized = true;
         }

         this.selectedSessionAnimation.animateTo(selectedOffset);
         if (selectedSession != null) {
            float selectedHighlightY = startY + this.selectedSessionAnimation.getValue();
            sg.ShaderGuiDrawing.Rounded.draw(
               x + SELECTION_X_INSET * this.scale,
               selectedHighlightY + 1.0F * this.scale,
               width - SELECTION_WIDTH_INSET * this.scale,
               rowHeight - 2.0F * this.scale,
               SELECTION_RADIUS * this.scale,
               ColorUtils.argb(255, 255, 255, scaleAlpha(12, alpha))
            );
            sg.ShaderGuiDrawing.Rounded.draw(
               x + SELECTION_DRAW_X_INSET * this.scale,
               selectedHighlightY + SELECTION_DRAW_Y_INSET * this.scale,
               2.0F * this.scale,
               rowHeight - SELECTION_HEIGHT_INSET * this.scale,
               1.0F * this.scale,
               this.getContrastAccentColor(alphaByte)
            );
         }

         float rowY = startY;

         for (BotSession rowSession : sessions) {
            if (rowY + rowHeight >= y
               && rowY <= y + viewportHeight) {
               this.renderAccountRow(
                  rowSession,
                  x + ACCOUNT_ROW_X_PADDING * this.scale,
                  rowY,
                  width - ACCOUNT_ROW_WIDTH_INSET * this.scale,
                  alpha
               );
            }

            rowY += rowHeight;
         }

         if (!inactiveAccounts.isEmpty()) {
            Fonts.SUS_MEDIUM
               .get(INACTIVE_HEADER_FONT_SIZE * this.scale)
               .drawString(
                  INACTIVE_ACCOUNTS_TEXT,
                  x + INACTIVE_HEADER_X_PADDING * this.scale,
                  rowY + INACTIVE_HEADER_Y_PADDING * this.scale,
                  this.themeRenderer.subduedTextColor(scaleAlpha(160, alpha))
               );
            rowY += INACTIVE_HEADER_HEIGHT * this.scale;

            for (sg.BotAccountConfig account : inactiveAccounts) {
               if (rowY + inactiveRowHeight >= y
                  && rowY <= y + viewportHeight) {
                  Fonts.SUS_MEDIUM
                     .get(INACTIVE_NAME_FONT_SIZE * this.scale)
                     .drawStringVerticallyCentered(
                        account.nickname,
                        x + INACTIVE_NAME_X_PADDING * this.scale,
                        rowY + inactiveRowHeight / 2.0F,
                        this.themeRenderer.subduedTextColor(alphaByte)
                     );
                  float actionWidth = INACTIVE_ACTION_WIDTH * this.scale;
                  float actionX = x + width - INACTIVE_ACTION_RIGHT_PADDING * this.scale - actionWidth;
                  float actionHeight = INACTIVE_ACTION_HEIGHT * this.scale;
                  float actionY = rowY + (inactiveRowHeight - actionHeight) / 2.0F;
                  String actionLabel = this.accountDeleteMode ? DELETE_ACCOUNT_ACTION_TEXT : START_ACCOUNT_ACTION_TEXT;
                  this.renderAnimatedStateButton(
                     actionX,
                     actionY,
                     actionWidth,
                     actionHeight,
                     actionLabel,
                     "idle:" + account.nickname,
                     this.accountDeleteMode,
                     ColorUtils.argb(200, 75, 75, alphaByte),
                     this.getContrastAccentColor(alphaByte),
                     alpha,
                     true
                  );
                  String nickname = account.nickname;
                  this.registerClippedHit(
                     new Bots.Hit(
                        actionX, actionY, actionWidth, actionHeight, () -> {
                           if (this.accountDeleteMode) {
                              this.deleteAccount(nickname);
                           } else {
                              BotSessionManager.getInstance().startSession(account);
                           }
                        }
                     )
                  );
               }

               rowY += inactiveRowHeight;
            }
         }
      } finally {
         this.popClip();
      }

      this.renderAccountFooter(
         x, y + height - this.getAccountFooterHeight() + 2.0F * this.scale, width, alpha
      );
      if (this.accountMaxScroll > 0.0F) {
         float scrollbarTravel = viewportHeight - ACCOUNT_SCROLLBAR_TRAVEL_INSET * this.scale;
         float scrollbarThumbHeight = Math.max(
            ACCOUNT_SCROLLBAR_MIN_THUMB_HEIGHT * this.scale, scrollbarTravel * (scrollbarTravel / (scrollbarTravel + this.accountMaxScroll))
         );
         float scrollProgress = this.accountScroll / this.accountMaxScroll;
         sg.ShaderGuiDrawing.Rounded.draw(
            x + width - ACCOUNT_SCROLLBAR_RIGHT_INSET * this.scale,
            y + ACCOUNT_SCROLLBAR_TOP_INSET * this.scale + (scrollbarTravel - scrollbarThumbHeight) * scrollProgress,
            ACCOUNT_SCROLLBAR_WIDTH * this.scale,
            scrollbarThumbHeight,
            ACCOUNT_SCROLLBAR_RADIUS * this.scale,
            ColorUtils.argb(255, 255, 255, scaleAlpha(45, alpha))
         );
      }
   }

   private void clampInitializedPanelPosition() {
      if (this.positionInitialized) {
         this.clampTargetPanelPosition();
      }
   }

   public static boolean isOverlayVisible() {
      return overlayVisible;
   }

   private void renderChatActions(float height, float alpha) {
      int alphaByte = scaleAlpha(255, alpha);
      float sendWidth = CHAT_SEND_ACTION_WIDTH * this.scale;
      float chatHeight = height;
      float chatX = this.chatX;
      float totalWidth = this.chatWidth + sendWidth + chatHeight + COMBINED_CHAT_RESERVED_GAP * this.scale;
      float chatY = this.chatY;
      float broadcastX = this.chatX + this.chatWidth + CHAT_BROADCAST_GAP * this.scale;
      this.broadcastAnimation.animateTo(this.broadcastChat ? 1.0F : 0.0F);
      sg.ShaderGuiDrawing.Rounded.draw(
         broadcastX,
         chatY,
         chatHeight,
         height,
         CHAT_BROADCAST_RADIUS * this.scale,
         ColorUtils.argb(255, 255, 255, scaleAlpha(14, alpha))
      );
      Fonts.ICONS_NEW
         .get(CHAT_BROADCAST_GLYPH_FONT_SIZE * this.scale)
         .drawStringCenteredBoth(
            CHAT_BROADCAST_GLYPH,
            broadcastX + chatHeight / 2.0F,
            chatY + height / 2.0F,
            ColorUtils.lerp(this.themeRenderer.subduedTextColor(alphaByte), this.getContrastAccentColor(alphaByte), this.broadcastAnimation.getValue())
         );
      this.registerClippedHit(
         new Bots.Hit(
            broadcastX,
            chatY,
            chatHeight,
            height,
            () -> this.broadcastChat = !this.broadcastChat
         )
      );
      float sendX = chatX + totalWidth - sendWidth;
      boolean emptyInput = this.chatField.text.isBlank();
      sg.ShaderGuiDrawing.Rounded.draw(
         sendX,
         chatY,
         sendWidth,
         height,
         CHAT_SEND_BUTTON_RADIUS * this.scale,
         emptyInput ? ColorUtils.argb(255, 255, 255, scaleAlpha(8, alpha)) : this.getContrastAccentColor(alphaByte)
      );
      this.chatSendTextRenderer
         .renderCentered(
            Fonts.SUS_MEDIUM,
            CHAT_SEND_LABEL_FONT_SIZE * this.scale,
            this.broadcastChat ? BROADCAST_SEND_TEXT : SESSION_SEND_TEXT,
            sendX + sendWidth / 2.0F,
            chatY + height / 2.0F,
            emptyInput ? this.themeRenderer.subduedTextColor(scaleAlpha(120, alpha)) : this.themeRenderer.white(scaleAlpha(245, alpha))
         );
      if (!emptyInput) {
         this.registerClippedHit(new Bots.Hit(sendX, chatY, sendWidth, height, this::sendChatInput));
      }
   }

   private float settingVisibilityProgress(Bots.BotSetting setting) {
      return this.animateState("row:" + this.settingsModule + ":" + setting.label, setting.visibility.get(), Easing.SINE_IN_OUT, SETTING_VISIBILITY_DURATION_MILLIS);
   }

   private void registerClippedHit(Bots.Hit hit) {
      float[] clip = this.clipStack.peek();
      if (clip == null) {
         this.leftClickHits.add(hit);
      } else {
         float left = Math.max(hit.x(), clip[0]);
         float top = Math.max(hit.y(), clip[1]);
         float right = Math.min(
            hit.x() + hit.w(), clip[0] + clip[2]
         );
         float bottom = Math.min(
            hit.y() + hit.h(), clip[1] + clip[3]
         );
         if (!(right <= left) && !(bottom <= top)) {
            this.leftClickHits
               .add(
                  new Bots.Hit(
                     left,
                     top,
                     right - left,
                     bottom - top,
                     hit.action()
                  )
               );
         }
      }
   }

   public Bots() {
      super(MODULE_NAME, Category.Utils, -1, MODULE_DESCRIPTION);
      this.menuKeySetting = new KeybindSetting(MENU_KEY_LABEL, "", -1);
      this.scaleSetting = new SliderSetting(SCALE_LABEL, 1.0F, MIN_SCALE, MAX_SCALE, SCALE_STEP);
      this.traceLogSetting = new BooleanSetting(TRACE_LOG_LABEL, true);
      this.detailedDebugSetting = new BooleanSetting(DETAILED_DEBUG_LABEL, false);
      this.botRenderDistanceSetting = new SliderSetting(BOT_RENDER_DISTANCE_LABEL, 0.0F, 0.0F, MAX_BOT_RENDER_DISTANCE, 1.0F);
      this.panelXSetting = new SliderSetting(PANEL_X_LABEL, DEFAULT_PANEL_X_SETTING, MIN_PANEL_X_SETTING, MAX_PANEL_X_SETTING, 1.0F, true).visibleWhen(() -> false);
      this.panelYSetting = new SliderSetting(PANEL_Y_LABEL, DEFAULT_PANEL_Y_SETTING, MIN_PANEL_Y_SETTING, MAX_PANEL_Y_SETTING, 1.0F, true).visibleWhen(() -> false);
      this.lastBotRenderDistance = -1;
      this.panelX = INITIAL_PANEL_X;
      this.panelY = INITIAL_PANEL_Y;
      this.targetPanelX = INITIAL_TARGET_PANEL_X;
      this.targetPanelY = INITIAL_TARGET_PANEL_Y;
      this.lastDragUpdateMillis = System.currentTimeMillis();
      this.scale = 1.0F;
      this.themeRenderer = new ThemeRenderer();
      this.panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
      this.menuAnimation = new Animation(Easing.CUBIC_OUT, MENU_ANIMATION_DURATION_MILLIS);
      this.healthRatioAnimation = new Animation(Easing.CUBIC_OUT, HEALTH_ANIMATION_DURATION_MILLIS);
      this.chatPlaceholderAnimation = new Animation(Easing.CUBIC_OUT, CHAT_PLACEHOLDER_DURATION_MILLIS);
      this.previewAnimation = new Animation(Easing.CUBIC_OUT, PREVIEW_ANIMATION_DURATION_MILLIS);
      this.broadcastAnimation = new Animation(Easing.SINE_IN_OUT, BROADCAST_ANIMATION_DURATION_MILLIS);
      this.dragScaleAnimation = new Animation(Easing.CUBIC_OUT, DRAG_SCALE_DURATION_MILLIS);
      this.chatFocusAnimation = new Animation(Easing.SINE_IN_OUT, CHAT_FOCUS_DURATION_MILLIS);
      this.chatCaretAnimation = new Animation(Easing.SINE_IN_OUT, CHAT_CARET_DURATION_MILLIS);
      this.itemDropPopupAnimation = new Animation(Easing.CUBIC_OUT, ITEM_DROP_DURATION_MILLIS);
      this.itemDropSlot = -1;
      this.selectedSessionAnimation = new Animation(Easing.CUBIC_OUT, SELECTION_DURATION_MILLIS);
      this.accountNameRenderer = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, ACCOUNT_NAME_DURATION_MILLIS, ACCOUNT_NAME_SLIDE_DISTANCE);
      this.sessionStatusRenderer = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, SESSION_STATUS_DURATION_MILLIS, SESSION_STATUS_SLIDE_DISTANCE);
      this.healthTextRenderer = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, HEALTH_TEXT_DURATION_MILLIS, HEALTH_TEXT_SLIDE_DISTANCE);
      this.anarchyTextRenderer = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, ANARCHY_TEXT_DURATION_MILLIS, ANARCHY_TEXT_SLIDE_DISTANCE);
      this.balanceTextRenderer = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, BALANCE_TEXT_DURATION_MILLIS, BALANCE_TEXT_SLIDE_DISTANCE);
      this.stageTextRenderer = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, STAGE_TEXT_DURATION_MILLIS, STAGE_TEXT_SLIDE_DISTANCE);
      this.chatSendTextRenderer = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, SEND_TEXT_DURATION_MILLIS, SEND_TEXT_SLIDE_DISTANCE);
      this.accountScrollAnimation = new Animation(Easing.CUBIC_OUT, ACCOUNT_SCROLL_DURATION_MILLIS);
      this.moduleScrollAnimation = new Animation(Easing.CUBIC_OUT, MODULE_SCROLL_DURATION_MILLIS);
      this.botViewRenderer = new sg.BotViewRenderer();
      this.selectedInventorySlot = -1;
      this.chatField = new Bots.Field();
      this.nicknameField = new Bots.Field(16);
      this.proxyAddressField = new Bots.Field();
      this.proxyLoginField = new Bots.Field();
      this.proxyPasswordField = new Bots.Field();
      this.addAccountAnimation = new Animation(Easing.CUBIC_OUT, ADD_ACCOUNT_DURATION_MILLIS);
      this.settingsModule = Bots.AnkaMode.XRAY;
      this.settingsAnimation = new Animation(Easing.CUBIC_OUT, SETTINGS_DURATION_MILLIS);
      this.addAccountHeightAnimation = new Animation(Easing.CUBIC_OUT, ADD_ACCOUNT_HEIGHT_DURATION_MILLIS);
      this.accountDeleteAnimation = new Animation(Easing.CUBIC_OUT, DELETE_MODE_DURATION_MILLIS);
      this.keyedAnimations = new HashMap<>();
      this.broadcastChat = true;
      this.leftClickHits = new ArrayList<>();
      this.rightClickHits = new ArrayList<>();
      this.clipStack = new ArrayDeque<>();
      this.displayedSettings = new ArrayList<>();
      this.interactionX = Float.NaN;
      this.addSettings(this.menuKeySetting, this.scaleSetting, this.botRenderDistanceSetting, this.traceLogSetting, this.detailedDebugSetting, this.panelXSetting, this.panelYSetting);
      this.addSearchAliases(BOTS_SEARCH_ALIAS, MULTIACCOUNT_SEARCH_ALIAS, BOT_MENU_SEARCH_ALIAS);
   }

   private void renderAccountFooter(float x, float y, float width, float alpha) {
      int alphaByte = scaleAlpha(255, alpha);
      float height = ACCOUNT_FOOTER_BUTTON_HEIGHT * this.scale;
      float gap = ACCOUNT_FOOTER_BUTTON_GAP * this.scale;
      float buttonWidth = (width - ACCOUNT_FOOTER_SIDE_INSET * this.scale - gap) / 2.0F;
      float buttonX = x + ACCOUNT_FOOTER_BUTTON_X_INSET * this.scale;
      this.renderButton(
         buttonX,
         y,
         buttonWidth,
         height,
         ADD_ACCOUNT_ACTION_TEXT,
         this.getContrastAccentColor(alphaByte),
         alpha,
         true
      );
      this.registerClippedHit(new Bots.Hit(buttonX, y, buttonWidth, height, this::openAddAccountDialog));
      buttonX += buttonWidth + gap;
      this.renderAnimatedStateButton(
         buttonX,
         y,
         buttonWidth,
         height,
         this.accountDeleteMode ? DELETE_MODE_ACTIVE_TEXT : DELETE_MODE_INACTIVE_TEXT,
         DELETE_MODE_ANIMATION_KEY,
         this.accountDeleteMode,
         ColorUtils.argb(200, 75, 75, alphaByte),
         ColorUtils.argb(255, 255, 255, scaleAlpha(14, alpha)),
         alpha,
         true
      );
      this.registerClippedHit(
         new Bots.Hit(
            buttonX,
            y,
            buttonWidth,
            height,
            () -> this.accountDeleteMode = !this.accountDeleteMode
         )
      );
   }

   private void popClip() {
      if (!this.clipStack.isEmpty()) {
         this.clipStack.pop();
         float[] clip = this.clipStack.peek();
         if (clip == null) {
            this.panelRenderer.clearScissor();
         } else {
            this.panelRenderer.clipTransformedRect(clip[0], clip[1], clip[2], clip[3]);
         }
      }
   }

   private String formatSessionStatus(BotSession session) {
      if (session.getPlayer() == null) {
         return DISCONNECTED_SESSION_STATUS;
      } else if (session.isHub()) {
         return HUB_SESSION_STATUS;
      } else {
         String anarchy = this.readSessionAnarchy(session);
         if (anarchy != null) {
            return "анархия " + anarchy;
         } else {
            ClientLevel level = session.getLevel();
            if (level != null && level.dimension() == Level.NETHER) {
               return NETHER_SESSION_STATUS;
            } else {
               return this.isSessionInLimbo(session) ? LIMBO_SESSION_STATUS : UNKNOWN_SESSION_STATUS;
            }
         }
      }
   }

   private int getCyclingAccent(long offsetMillis) {
      int[] colors = this.themeRenderer.getThemeManager().getColors();
      if (colors.length == 0) {
         return ColorUtils.argb(255, 255, 255, 255);
      }

      if (colors.length == 1) {
         return ColorUtils.withAlpha(colors[0], 255);
      }

      long cycleMillis = ACCENT_CYCLE_MILLIS;
      float phase = (float)(
            (System.currentTimeMillis() + offsetMillis) % (cycleMillis * colors.length)
         )
         / (float)cycleMillis;
      int colorIndex = (int)phase;
      int nextColorIndex = (colorIndex + 1) % colors.length;
      return ColorUtils.withAlpha(
         ColorUtils.lerp(
            colors[colorIndex],
            colors[nextColorIndex],
            phase - colorIndex
         ),
         255
      );
   }

   private void clampTargetPanelPosition() {
      float maxX = GuiTransform.getScreenWidth() - this.panelWidth - PANEL_RIGHT_MARGIN;
      float maxY = GuiTransform.getScreenHeight() - this.panelHeight - PANEL_BOTTOM_MARGIN;
      this.targetPanelX = Math.max(TARGET_MIN_X, Math.min(this.targetPanelX, Math.max(TARGET_MAX_X_FLOOR, maxX)));
      this.targetPanelY = Math.max(TARGET_MIN_Y, Math.min(this.targetPanelY, Math.max(TARGET_MAX_Y_FLOOR, maxY)));
   }

   private void renderButton(
      float x,
      float y,
      float width,
      float height,
      String label,
      int fillColor,
      float alpha,
      boolean interactive
   ) {
      float pressProgress = interactive
         ? this.getInteractionProgress(x, y, width, height)
         : 0.0F;
      if (pressProgress != 0.0F) {
         float pressScale = 1.0F - PRESS_SCALE_AMOUNT * pressProgress;
         float scaledWidth = width * pressScale;
         float scaledHeight = height * pressScale;
         x += (width - scaledWidth) / 2.0F;
         y += (height - scaledHeight) / 2.0F;
         width = scaledWidth;
         height = scaledHeight;
         fillColor = ColorUtils.lerp(fillColor, ColorUtils.argb(0, 0, 0, 255), PRESS_DARKEN_AMOUNT * Math.max(0.0F, pressProgress));
      }

      sg.ShaderGuiDrawing.Rounded.draw(
         x, y, width, height, BUTTON_RADIUS * this.scale, this.darkenBrightColor(fillColor)
      );
      int textColor = interactive
         ? this.themeRenderer.white(scaleAlpha(245, alpha))
         : this.themeRenderer.subduedTextColor(scaleAlpha(120, alpha));
      Fonts.SUS_MEDIUM
         .get(BUTTON_FONT_SIZE * this.scale)
         .drawStringCenteredBoth(
            this.truncateText(capitalize(label), BUTTON_TRUNCATE_FONT_SIZE * this.scale, width - BUTTON_TEXT_INSET * this.scale),
            x + width / 2.0F,
            y + height / 2.0F,
            textColor
         );
   }

   private void renderPanelHeader(
      float x,
      float y,
      float alpha,
      List<BotSession> sessions,
      List<sg.BotAccountConfig> inactiveAccounts
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      float height = PANEL_HEADER_RENDER_HEIGHT * this.scale;
      Fonts.SUS_MEDIUM
         .get(PANEL_TITLE_FONT_SIZE * this.scale)
         .drawStringVerticallyCentered(
            PANEL_TITLE,
            x + PANEL_TITLE_X_PADDING * this.scale,
            y + height / 2.0F,
            this.themeRenderer.white(alphaByte)
         );
      int connectedCount = 0;

      for (BotSession session : sessions) {
         if (session.getPlayer() != null) {
            connectedCount++;
         }
      }

      String countText = connectedCount + " / " + (sessions.size() + inactiveAccounts.size());
      Fonts.SUS_MEDIUM
         .get(ACCOUNT_COUNT_FONT_SIZE * this.scale)
         .drawStringVerticallyCentered(
            countText,
            x + this.panelWidth - ACCOUNT_COUNT_RIGHT_PADDING * this.scale - Fonts.SUS_MEDIUM.get(ACCOUNT_COUNT_WIDTH_FONT_SIZE * this.scale).stringWidth(countText),
            y + height / 2.0F,
            this.themeRenderer.subduedTextColor(alphaByte)
         );
      this.registerClippedHit(new Bots.Hit(x, y, this.panelWidth, height, () -> {
         this.dragging = true;
         this.dragOffsetX = this.mouseX() - this.panelX;
         this.dragOffsetY = this.mouseY() - this.panelY;
      }));
   }

   private void renderSessionActions(
      float x, float y, float width, BotSession session, float alpha
   ) {
      int alphaByte = scaleAlpha(255, alpha);
      float height = ACTION_BUTTON_HEIGHT * this.scale;
      float gap = ACTION_BUTTON_GAP * this.scale;
      float buttonWidth = (width - gap * 2.0F) / ACTION_BUTTON_COUNT;
      boolean controlled = session == BotSessionManager.getInstance().getControlledSession();
      boolean ready = session.getPlayer() != null
         && session.getLevel() != null
         && session.getGameMode() != null;
      boolean switchInteractive = !controlled && ready;
      this.renderButton(
         x,
         y,
         buttonWidth,
         height,
         controlled ? CONTROLLED_ACTION_TEXT : (ready ? PLAY_ACTION_TEXT : LOADING_ACTION_TEXT),
         switchInteractive ? this.getContrastAccentColor(alphaByte) : ColorUtils.argb(255, 255, 255, scaleAlpha(10, alpha)),
         alpha,
         switchInteractive
      );
      if (switchInteractive) {
         this.registerClippedHit(
            new Bots.Hit(
               x,
               y,
               buttonWidth,
               height,
               () -> BotSessionManager.getInstance().switchControlTo(session)
            )
         );
      }

      float actionX = x + buttonWidth + gap;
      if (this.ownsManagedModule(session)) {
         this.renderAnimatedStateButton(
            actionX,
            y,
            buttonWidth,
            height,
            HUB_ACTION_TEXT,
            "hub:" + session.getNickname(),
            true,
            ColorUtils.argb(200, 140, 60, alphaByte),
            ColorUtils.argb(255, 255, 255, scaleAlpha(14, alpha)),
            alpha,
            true
         );
         this.registerClippedHit(
            new Bots.Hit(
               actionX,
               y,
               buttonWidth,
               height,
               () -> this.stopSessionAutomationAndHub(session)
            )
         );
      } else {
         boolean pathing = this.isSessionPathing(session);
         boolean followAvailable = !controlled && ready && session.getBaritone() != null;
         this.renderAnimatedStateButton(
            actionX,
            y,
            buttonWidth,
            height,
            pathing ? STOP_FOLLOW_ACTION_TEXT : START_FOLLOW_ACTION_TEXT,
            "walk:" + session.getNickname(),
            pathing,
            ColorUtils.argb(90, 200, 120, alphaByte),
            ColorUtils.argb(255, 255, 255, scaleAlpha(followAvailable ? 14 : 8, alpha)),
            alpha,
            followAvailable || pathing
         );
         if (followAvailable || pathing) {
            this.registerClippedHit(
               new Bots.Hit(
                  actionX,
                  y,
                  buttonWidth,
                  height,
                  () -> this.toggleSessionFollow(session)
               )
            );
         }
      }

      actionX += buttonWidth + gap;
      boolean stopAvailable = !session.isPrimaryAccount();
      this.renderButton(
         actionX,
         y,
         buttonWidth,
         height,
         DISCONNECT_ACTION_TEXT,
         stopAvailable ? ColorUtils.argb(200, 75, 75, alphaByte) : ColorUtils.argb(255, 255, 255, scaleAlpha(8, alpha)),
         alpha,
         stopAvailable
      );
      if (stopAvailable) {
         this.registerClippedHit(new Bots.Hit(actionX, y, buttonWidth, height, () -> {
            BotSessionManager.getInstance().stopSession(session);
            if (this.selectedSession == session) {
               this.selectedSession = null;
            }
         }));
      }
   }

   private List<sg.BotAccountConfig> getInactiveAccounts() {
      List<sg.BotAccountConfig> accounts = new ArrayList<>();

      for (sg.BotAccountConfig account : sg.BotConfigStore.getInstance().getAccounts()) {
         if (BotSessionManager.getInstance().findSession(account.nickname) == null) {
            accounts.add(account);
         }
      }

      return accounts;
   }

   private float getInteractionProgress(float x, float y, float width, float height) {
      if (Float.isNaN(this.interactionX)) {
         return 0.0F;
      }

      boolean containsPress = this.interactionX >= x
         && this.interactionX <= x + width
         && this.interactionY >= y
         && this.interactionY <= y + height;
      if (!containsPress) {
         return 0.0F;
      }

      if (this.interactionPressedMillis != 0L) {
         return 1.0F;
      }

      if (this.interactionReleasedMillis == 0L) {
         return 0.0F;
      }

      long elapsedMillis = System.currentTimeMillis() - this.interactionReleasedMillis;
      if (elapsedMillis >= PRESS_RELEASE_END_MILLIS) {
         return 0.0F;
      }

      float progress = (float)elapsedMillis / PRESS_RELEASE_DURATION_FLOAT;
      return (float)(Math.cos(progress * PRESS_RELEASE_PI * PRESS_RELEASE_FREQUENCY) * (1.0F - progress));
   }

   private void renderInventorySlot(
      GuiGraphics graphics,
      float x,
      float y,
      float size,
      BotSession session,
      Inventory inventory,
      int slotIndex,
      float alpha
   ) {
      ItemStack stack = inventory.getItem(slotIndex);
      boolean selected = this.selectedInventorySlot == slotIndex;
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         size,
         size,
         INVENTORY_SLOT_RADIUS * this.scale,
         ColorUtils.argb(255, 255, 255, scaleAlpha(selected ? 22 : 10, alpha))
      );
      if (stack != null && !stack.isEmpty()) {
         int alphaByte = scaleAlpha(255, alpha);
         float itemInset = size * ITEM_INSET_RATIO;
         sg.ShaderGuiDrawing.ItemTexture.draw(
            graphics,
            stack,
            x + itemInset,
            y + itemInset,
            size - itemInset * 2.0F,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
         if (stack.isDamaged()) {
            float durabilityRatio = 1.0F - (float)stack.getDamageValue() / stack.getMaxDamage();
            float durabilityBarWidth = size - DURABILITY_WIDTH_INSET * this.scale;
            float durabilityBarX = x + 2.0F * this.scale;
            float durabilityBarY = y + size - DURABILITY_Y_INSET * this.scale;
            sg.ShaderGuiDrawing.Rounded.draw(
               durabilityBarX,
               durabilityBarY,
               durabilityBarWidth,
               DURABILITY_BACKGROUND_HEIGHT * this.scale,
               DURABILITY_BACKGROUND_RADIUS * this.scale,
               ColorUtils.argb(0, 0, 0, scaleAlpha(180, alpha))
            );
            sg.ShaderGuiDrawing.Rounded.draw(
               durabilityBarX,
               durabilityBarY,
               durabilityBarWidth * durabilityRatio,
               DURABILITY_FILL_HEIGHT * this.scale,
               DURABILITY_FILL_RADIUS * this.scale,
               ColorUtils.argb(
                  Math.round(DURABILITY_RED_SCALE * (1.0F - durabilityRatio)), Math.round(DURABILITY_GREEN_SCALE * durabilityRatio), 60, alphaByte
               )
            );
         }

         if (stack.getCount() > 1) {
            String countText = String.valueOf(stack.getCount());
            Fonts.SUS_MEDIUM
               .get(ITEM_COUNT_FONT_SIZE * this.scale)
               .drawString(
                  countText,
                  x
                     + size
                     - Fonts.SUS_MEDIUM.get(ITEM_COUNT_WIDTH_FONT_SIZE * this.scale).stringWidth(countText)
                     - 1.0F * this.scale,
                  y + size - ITEM_COUNT_Y_INSET * this.scale,
                  this.themeRenderer.white(alphaByte)
               );
         }

         this.registerClippedHit(
            new Bots.Hit(
               x,
               y,
               size,
               size,
               () -> this.selectedInventorySlot = selected ? -1 : slotIndex
            )
         );
      }

      if (selected && stack != null && !stack.isEmpty()) {
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            x,
            y,
            size,
            size,
            SELECTED_SLOT_OUTLINE_RADIUS * this.scale,
            this.getContrastAccentColor(scaleAlpha(255, alpha)),
            1.0F
         );
         this.itemDropSlot = slotIndex;
         this.itemDropSession = session;
         this.itemDropPopupWidth = ITEM_DROP_POPUP_WIDTH * this.scale;
         this.itemDropPopupHeight = ITEM_DROP_POPUP_HEIGHT * this.scale;
         this.itemDropPopupX = x + size + 2.0F * this.scale;
         if (this.itemDropPopupX + this.itemDropPopupWidth > this.panelX + this.panelWidth - ITEM_DROP_POPUP_RIGHT_INSET * this.scale) {
            this.itemDropPopupX = x - this.itemDropPopupWidth - 2.0F * this.scale;
         }

         this.itemDropPopupY = y + (size - this.itemDropPopupHeight) / 2.0F;
      }
   }

   private void deleteAccount(String nickname) {
      BotSession session = BotSessionManager.getInstance().findSession(nickname);
      if (session != null) {
         if (session.isPrimaryAccount()) {
            ClientChat.send(PRIMARY_DELETE_FORBIDDEN_MESSAGE);
            return;
         }

         BotSessionManager.getInstance().stopSession(session);
         if (this.selectedSession == session) {
            this.selectedSession = null;
         }
      }

      if (sg.BotConfigStore.getInstance().remove(nickname)) {
         ClientChat.send("§7[Bot] Удалён " + nickname);
      }
   }

   @Subscribe
   public void onMouseButton(MouseButtonEvent event) {
      if (this.menuOpen) {
         float mouseX = (float)(event.getMouseX() / MOUSE_BUTTON_X_DIVISOR);
         float mouseY = (float)(event.getMouseY() / MOUSE_BUTTON_Y_DIVISOR);
         if (event.getButton() == 2 && event.getAction() == 1) {
            if (Screen.hasControlDown() && this.containsPanel(mouseX, mouseY)) {
               this.scaleSetting.setValue(1.0F);
               event.cancel();
            }
         } else if (event.getButton() == 1 && event.getAction() == 1) {
            for (Bots.Hit rightClickHit : this.rightClickHits) {
               if (rightClickHit.contains(mouseX, mouseY)) {
                  rightClickHit.action().run();
                  event.cancel();
                  break;
               }
            }
         } else if (event.getButton() == 0) {
            if (event.getAction() == 0) {
               this.endInteractionPress();
               if (this.moduleScrollbarDragging) {
                  this.moduleScrollbarDragging = false;
                  event.cancel();
               }

               if (this.dragging) {
                  this.dragging = false;
                  event.cancel();
               }
            } else if (event.getAction() == 1) {
               this.beginInteractionPress(mouseX, mouseY);
               if (!this.addAccountOpen
                  || mouseX >= this.addAccountDialogX
                     && mouseX <= this.addAccountDialogX + this.addAccountDialogWidth
                     && mouseY >= this.addAccountDialogY
                     && mouseY <= this.addAccountDialogY + this.addAccountDialogHeight) {
                  if (!this.settingsOpen
                     || mouseX >= this.settingsDialogX
                        && mouseX <= this.settingsDialogX + this.settingsDialogWidth
                        && mouseY >= this.settingsDialogY
                        && mouseY <= this.settingsDialogY + this.settingsDialogHeight) {
                     if (this.moduleMaxScroll > 0.0F
                        && !this.addAccountOpen
                        && !this.settingsOpen
                        && mouseX >= this.moduleViewportX + this.moduleViewportWidth - MODULE_SCROLLBAR_HIT_PADDING * this.scale
                        && mouseX <= this.moduleViewportX + this.moduleViewportWidth + 2.0F * this.scale
                        && mouseY >= this.moduleViewportY
                        && mouseY <= this.moduleViewportY + this.moduleViewportHeight) {
                        float scrollbarThumbY = this.moduleViewportY + (this.moduleViewportHeight - this.moduleScrollbarThumbHeight) * (this.moduleScroll / this.moduleMaxScroll);
                        this.moduleScrollbarGrabY = mouseY >= scrollbarThumbY
                              && mouseY <= scrollbarThumbY + this.moduleScrollbarThumbHeight
                           ? mouseY - scrollbarThumbY
                           : this.moduleScrollbarThumbHeight / 2.0F;
                        this.moduleScrollbarDragging = true;
                        event.cancel();
                     } else {
                        for (Bots.Field field : this.getVisibleEditableFields()) {
                           if (field.contains(mouseX, mouseY)) {
                              this.focusField(field);
                              field.cursor = field.selectionAnchor = this.findFieldCursorIndex(
                                 field, mouseX - (field.x + TEXT_FIELD_CURSOR_PADDING * this.scale)
                              );
                              event.cancel();
                              return;
                           }
                        }

                        this.focusField((Bots.Field)null);
                        if (this.popupHit != null && this.popupHit.contains(mouseX, mouseY)) {
                           this.popupHit.action().run();
                           event.cancel();
                        } else {
                           for (Bots.Hit leftClickHit : this.leftClickHits) {
                              if (leftClickHit.contains(mouseX, mouseY)) {
                                 leftClickHit.action().run();
                                 event.cancel();
                                 return;
                              }
                           }

                           if (this.detailsControlHit != null && this.detailsControlHit.contains(mouseX, mouseY)) {
                              long nowMillis = System.currentTimeMillis();
                              if (nowMillis - this.detailsLastClickMillis <= DETAILS_DOUBLE_CLICK_INTERVAL_MILLIS) {
                                 this.detailsLastClickMillis = 0L;
                                 this.detailsControlHit.action().run();
                              } else {
                                 this.detailsLastClickMillis = nowMillis;
                              }

                              event.cancel();
                           } else {
                              if (mc.screen == null || this.containsPanel(mouseX, mouseY)) {
                                 event.cancel();
                              }
                           }
                        }
                     }
                  } else {
                     this.settingsOpen = false;
                     this.focusField((Bots.Field)null);
                     event.cancel();
                  }
               } else {
                  this.addAccountOpen = false;
                  this.focusField((Bots.Field)null);
                  event.cancel();
               }
            }
         }
      }
   }

   private float mouseX() {
      return (float)(mc.mouseHandler.xpos() / MOUSE_X_DIVISOR);
   }

   private String formatSessionBalance(BotSession session) {
      int balance = AutoBuy.readBalance(session.getLevel());
      if (balance < 0) {
         return UNKNOWN_BALANCE_TEXT;
      } else if (balance >= MILLION_BALANCE_THRESHOLD) {
         return String.format(MILLION_BALANCE_FORMAT, balance / MILLION_BALANCE_DIVISOR);
      } else {
         return balance >= 1000 ? String.format(THOUSAND_BALANCE_FORMAT, balance / THOUSAND_BALANCE_DIVISOR) : String.valueOf(balance);
      }
   }

   private static Bots.BotSetting modeSetting(
      String label,
      String[] modes,
      Function<sg.BotAccountConfig, String> getter,
      BiConsumer<sg.BotAccountConfig, String> setter
   ) {
      return new Bots.BotSetting(Bots.SettingKind.MODE, label, null, modes, getter, setter);
   }

   private enum AnkaMode {
      XRAY,
      MINE,
      BREW,
      CRAFT,
      POTION,
      LOOTER;
   }

   private static final class BotSetting {
      final Bots.SettingKind settingKind;
      final String label;
      final String placeholder;
      final String[] modes;
      final Function<sg.BotAccountConfig, String> getter;
      final BiConsumer<sg.BotAccountConfig, String> setter;
      Supplier<Boolean> visibility = () -> true;
      int minValue = -1;
      int maxValue = -1;
      boolean numeric;
      boolean digitGrouped;
      String value = "";
      Bots.Field textField;
      private static final String TRUE_VALUE = "1";

      BotSetting(
         Bots.SettingKind kind,
         String label,
         String placeholder,
         String[] modes,
         Function<sg.BotAccountConfig, String> getter,
         BiConsumer<sg.BotAccountConfig, String> setter
      ) {
         this.settingKind = kind;
         this.label = label;
         this.placeholder = placeholder;
         this.modes = modes;
         this.getter = getter;
         this.setter = setter;
      }

      int getMaxTextLength() {
         return this.maxValue > 0 ? String.valueOf(this.maxValue).length() : 256;
      }

      boolean isBooleanEnabled() {
         return TRUE_VALUE.equals(this.value);
      }

      Bots.BotSetting range(int min, int max) {
         this.minValue = min;
         this.maxValue = max;
         this.numeric = true;
         return this;
      }

      int getSelectedModeIndex() {
         for (int modeIndex = 0; modeIndex < this.modes.length; modeIndex++) {
            if (this.modes[modeIndex].equalsIgnoreCase(this.value)) {
               return modeIndex;
            }
         }

         return 0;
      }

      Bots.BotSetting visibleWhen(Supplier<Boolean> visibility) {
         this.visibility = visibility;
         return this;
      }

      Bots.BotSetting digitsOnly() {
         this.numeric = true;
         this.digitGrouped = true;
         return this;
      }
   }

   private static final class Field {
      String text = "";
      int cursor;
      int selectionAnchor;
      float x;
      float y;
      float width;
      float height;
      final int maxLength;
      boolean numeric;
      boolean digitGrouped;

      Field() {
         this(256);
      }

      void setText(String text) {
         this.text = text == null ? "" : text;
         if (this.text.length() > this.maxLength) {
            this.text = this.text.substring(0, this.maxLength);
         }

         this.cursor = this.selectionAnchor = this.text.length();
      }

      boolean contains(float mouseX, float mouseY) {
         return mouseX >= this.x
            && mouseX <= this.x + this.width
            && mouseY >= this.y
            && mouseY <= this.y + this.height;
      }

      Field(int maxLength) {
         this.maxLength = maxLength;
      }
   }

   private record Hit(float x, float y, float w, float h, Runnable action) {
      boolean contains(float mouseX, float mouseY) {
         return mouseX >= this.x
            && mouseX <= this.x + this.w
            && mouseY >= this.y
            && mouseY <= this.y + this.h;
      }
   }

   private enum SettingKind {
      MODE,
      BOOL,
      STRING;
   }
}
