package britva.client.screen.basefinder;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.chat.ClientChat;
import britva.client.config.ModuleConfigSerializer;
import britva.client.module.impl.player.BaseFinder;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;
import sg.BaseFinderBaseStore;
import sg.BaseFinderTarget;
import sg.UiOpacityLayer;
import sg.GameInputPassthroughScreen;
import sg.ShaderGuiDrawing;
import sg.ClickGuiLayout;

public final class BaseFinderGui extends Screen implements sg.GameInputPassthroughScreen, MinecraftAccess {
   private static final float е = 360.0F;
   private static final float и = 244.0F;
   private static final float 诶 = 25.0F;
   private static final float floatValue2 = 10.0F;
   private static final float г = 24.0F;
   private static final float л = 15.0F;
   private static final float Х = 8.0F;
   private static final float Ц = 5.0F;
   private static final float ъ = 6.0F;
   private static final float я = 5.0F;
   private static final float Э = 6.5F;
   private static final float Д = 108.0F;
   private static final float 弟 = 26.0F;
   private static final float т = 5.0F;
   private static final float floatValue3 = 34.0F;
   private static final float щ = 2.0F;
   private static final float Ж = 0.8F;
   private static final float Щ = 3.0F;
   private static final float l = 3.0F;
   private static final float В = 14.0F;
   private static final float floatValue5 = 34.0F;
   private final sg.ClickGuiLayout layout = new sg.ClickGuiLayout();
   private final sg.UiOpacityLayer opacityLayer = new sg.UiOpacityLayer();
   private final Animation visibilityAnimation;
   private final Animation tabVisibilityAnimation;
   private final Animation closeHoverAnimation;
   private final Map<String, Animation> hoverAnimations;
   private final Map<String, Animation> stateAnimations;
   private static BaseFinderGui.Tab rememberedTab = BaseFinderGui.Tab.BASES;
   private BaseFinderGui.Tab currentTab;
   private BaseFinderGui.Tab targetTab;
   private boolean switchingTab;
   private boolean closing;
   private boolean resizing;
   private float uiScale;
   private float targetScrollOffset;
   private float scrollOffset;
   private float maxScrollOffset;
   private long previousFrameAtNanos;
   private final List<BaseFinderGui.Icon> icons;
   private float[] activeClip;
   private final Map<String, float[]> hitboxes;
   private static final float floatValue = 0.9F;
   private static final float 衣 = 1.6F;
   private static final float Ъ = 0.1F;
   private float[] baseFilterPanelBounds;
   private List<sg.BaseFinderBaseStore.Base> allBasesSnapshot;
   private static final float Ч = 15.0F;
   private final List<sg.BaseFinderBaseStore.Base> displayedBases;
   private static final Set<sg.BaseFinderTarget> selectedBaseTargets = new LinkedHashSet<>();
   private static BaseFinderGui.Sort baseSort = BaseFinderGui.Sort.SCORE;
   private static boolean showAllBases = true;
   private static final Map<BaseFinderGui.Tab, Float> tabScrollOffsets = new HashMap<>();
   private boolean filterMenuOpen;
   private float filterScrollOffset;
   private float targetFilterScrollOffset;
   private float maxFilterScrollOffset;
   private static final float б = 20.0F;
   private static final float Г = 168.0F;
   private static final float Е = 16.0F;
   private static final long э = 2500L;
   private long wipeConfirmUntilMillis;
   private long routeConfirmUntilMillis;
   private static final long з = 22L;
   private final Map<String, String> animatedControlLabels;
   private final Map<String, Long> labelUpdatedAtMillis;
   private static final long С = 240L;
   private final Map<String, Long> controlPressedAtMillis;
   private float controlScale;
   private float controlCenterX;
   private float controlCenterY;
   private final Map<String, List<sg.BaseFinderTarget>> targetGroups;
   private List<sg.BaseFinderTarget> filterTargets;
   private String searchText;
   private boolean searchSelectedAll;
   private boolean searchFocused;
   private static final int intValue2 = 120;
   private final List<sg.BaseFinderTarget> cachedGroupTargets;
   private sg.BaseFinderTarget heightPopupTarget;
   private String heightPopupGroup;
   private int minHeight;
   private int maxHeight;
   private boolean heightPopupOpen;
   private static final int intValue4 = -64;
   private static final int intValue3 = 320;
   private static final int intValue = 8;
   private static final float И = 176.0F;
   private static final float А = 92.0F;
   private String focusedHeightControl;
   private String heightInputText;
   private int heightCaret;
   private int heightSelectionAnchor;
   private float[] scrollbarTrackBounds;
   private float[] scrollbarThumbBounds;
   private boolean draggingScrollbar;
   private float scrollbarDragOffset;
   private float[] filterMenuBounds;
   private final List<BaseFinderGui.Icon> popupIcons;
   private boolean collectingPopupIcons;
   private static final String SCREEN_TITLE = "BaseFinder";
   private static final long VISIBILITY_ANIMATION_MILLIS = 360L;
   private static final long TAB_ANIMATION_MILLIS = 240L;
   private static final long CLOSE_HOVER_ANIMATION_MILLIS = 160L;
   private static final String SCALE_CONFIG_FILENAME = "basefinder_gui.txt";
   private static final String SCALE_CONFIG_FORMAT = "%.2f";
   private static final String SCALE_TOKEN_SEPARATOR = "\\s+";
   private static final float MIN_UI_SCALE = 0.9F;
   private static final float MAX_UI_SCALE = 1.6F;
   private static final float BACKDROP_MAX_ALPHA = 120.0F;
   private static final float BACKDROP_X_INSET = -1.0F;
   private static final float BACKDROP_Y_INSET = -1.0F;
   private static final float CLOSE_VISIBILITY_THRESHOLD = 0.01F;
   private static final float PANEL_WIDTH = 360.0F;
   private static final float PANEL_HEIGHT = 244.0F;
   private static final float CENTER_WIDTH_DIVISOR = 4.0F;
   private static final float CENTER_HEIGHT_DIVISOR = 4.0F;
   private static final String FILTER_MENU_VISIBILITY_KEY = "filterMenu";
   private static final float FILTER_MENU_VISIBILITY_THRESHOLD = 0.01F;
   private static final String HEIGHT_POPUP_VISIBILITY_KEY = "heightPopup";
   private static final float HEIGHT_POPUP_VISIBILITY_THRESHOLD = 0.01F;
   private static final float PANEL_HEADER_HEIGHT = 25.0F;
   private static final float CONTENT_HEADER_HEIGHT = 25.0F;
   private static final float CONTENT_TOP_PADDING = 10.0F;
   private static final float TABS_RESERVED_HEIGHT = 24.0F;
   private static final float CONTENT_BOTTOM_PADDING = 10.0F;
   private static final float CONTENT_FOOTER_PADDING = 10.0F;
   private static final float FOOTER_HEIGHT = 15.0F;
   private static final float CONTENT_LEFT_PADDING = 10.0F;
   private static final float CONTENT_SIDE_PADDING = 10.0F;
   private static final float TAB_Y_TRANSITION_OFFSET = 10.0F;
   private static final float SCROLLBAR_BOTTOM_PADDING = 10.0F;
   private static final float SCROLLBAR_FOOTER_HEIGHT = 15.0F;
   private static final float HEADER_FONT_SIZE = 6.5F;
   private static final float HEADER_CENTERING_HEIGHT = 25.0F;
   private static final String HEADER_ICON = "g";
   private static final float HEADER_ICON_X_PADDING = 10.0F;
   private static final float HEADER_TITLE_X_PADDING = 10.0F;
   private static final String HEADER_MEASURED_ICON = "g";
   private static final float HEADER_ICON_TITLE_GAP = 5.0F;
   private static final String HEADER_TITLE = "BaseFinder";
   private static final String SEARCH_PLACEHOLDER = "Напишите название предмета";
   private static final float SEARCH_BOX_HEIGHT = 13.0F;
   private static final float SEARCH_LEFT_PADDING = 10.0F;
   private static final float SEARCH_LEFT_OFFSET = 74.0F;
   private static final float SEARCH_RIGHT_PADDING = 10.0F;
   private static final float SEARCH_RESERVED_CLOSE_WIDTH = 12.0F;
   private static final float SEARCH_CLOSE_GAP = 6.0F;
   private static final float SEARCH_MIN_WIDTH = 40.0F;
   private static final float SEARCH_HEADER_HEIGHT = 25.0F;
   private static final String SEARCH_FOCUS_ANIMATION_KEY = "searchBox";
   private static final float SEARCH_OUTLINE_THICKNESS = 0.5F;
   private static final String SEARCH_HITBOX_KEY = "searchBox";
   private static final float SEARCH_CONTENT_X_PADDING = 5.0F;
   private static final float SEARCH_ICON_FONT_SIZE = 5.0F;
   private static final String SEARCH_ICON = "g";
   private static final float SEARCH_ICON_UNFOCUSED_ALPHA = 0.55F;
   private static final float SEARCH_ICON_MEASURE_FONT_SIZE = 5.0F;
   private static final String SEARCH_MEASURED_ICON = "g";
   private static final float SEARCH_ICON_TEXT_GAP = 4.0F;
   private static final float SEARCH_TEXT_UNFOCUSED_ALPHA = 0.55F;
   private static final float SEARCH_FONT_SIZE = 5.0F;
   private static final float SEARCH_SELECTION_MEASURE_FONT_SIZE = 5.0F;
   private static final float SEARCH_SELECTION_Y_PADDING = 2.5F;
   private static final float SEARCH_SELECTION_HEIGHT_INSET = 5.0F;
   private static final long SEARCH_CARET_BLINK_MILLIS = 500L;
   private static final long SEARCH_CARET_BLINK_PERIOD = 2L;
   private static final float SEARCH_CARET_MEASURE_FONT_SIZE = 5.0F;
   private static final float SEARCH_CARET_Y_PADDING = 3.0F;
   private static final float SEARCH_CARET_WIDTH = 0.8F;
   private static final float SEARCH_CARET_HEIGHT_INSET = 6.0F;
   private static final float SELECTED_COUNT_MEASURE_FONT_SIZE = 4.5F;
   private static final float SELECTED_COUNT_FONT_SIZE = 4.5F;
   private static final float SELECTED_COUNT_RIGHT_PADDING = 6.0F;
   private static final float SELECTED_COUNT_UNFOCUSED_ALPHA = 0.55F;
   private static final float CLOSE_BUTTON_SIZE = 12.0F;
   private static final float CLOSE_BUTTON_RIGHT_PADDING = 10.0F;
   private static final float CLOSE_BUTTON_HEADER_HEIGHT = 25.0F;
   private static final float CLOSE_BUTTON_RADIUS = 4.0F;
   private static final float CLOSE_HOVER_SURFACE_ALPHA = 10.0F;
   private static final float CLOSE_ICON_FONT_SIZE = 6.0F;
   private static final String CLOSE_ICON = "L";
   private static final String CLOSE_HITBOX_KEY = "close";
   private static final float TABS_HEADER_OFFSET = 25.0F;
   private static final float TABS_TOP_PADDING = 10.0F;
   private static final float TABS_LEFT_PADDING = 10.0F;
   private static final float TABS_SIDE_PADDING = 10.0F;
   private static final float TAB_GAP = 5.0F;
   private static final float TAB_HEIGHT = 24.0F;
   private static final float TAB_HOVER_TINT_WEIGHT = 0.6F;
   private static final float TAB_RADIUS = 5.0F;
   private static final float TAB_OUTLINE_RADIUS = 5.0F;
   private static final float TAB_OUTLINE_THICKNESS = 0.5F;
   private static final float TAB_FONT_SIZE = 6.0F;
   private static final float TAB_MEASURED_ICON_TEXT_GAP = 5.0F;
   private static final float TAB_ICON_TEXT_GAP = 5.0F;
   private static final float DEFAULT_FRAME_SECONDS = 0.016666668F;
   private static final float MAX_FRAME_SECONDS = 0.1F;
   private static final float NANOS_PER_SECOND = 1.0E9F;
   private static final float SCROLL_SMOOTHING_RATE = -14.0F;
   private static final float SCROLL_SNAP_THRESHOLD = 0.05F;
   private static final String CLEARED_ROUTE_CONFIRM_KEY = "fRoute";
   private static final String CLEARED_WIPE_CONFIRM_KEY = "fWipe";
   private static final float TAB_TRANSITION_FINISH_THRESHOLD = 0.01F;
   private static final float BASES_ALPHA_SCALE = 255.0F;
   private static final float BASES_HEADER_HEIGHT = 20.0F;
   private static final float BASES_CONTENT_GAP = 5.0F;
   private static final float BASES_ROW_GAP = 5.0F;
   private static final float BASE_ROW_HEIGHT = 34.0F;
   private static final float BASE_ROW_GAP = 4.0F;
   private static final float ANARCHY_HEADER_HEIGHT = 15.0F;
   private static final float BASE_ROWS_SCROLLBAR_RESERVATION = 3.0F;
   private static final float BASE_ROWS_SCROLLBAR_GAP = 3.0F;
   private static final float BASE_ROWS_RIGHT_PADDING = 4.0F;
   private static final float ANARCHY_LINE_RIGHT_PADDING = 3.0F;
   private static final float ANARCHY_LINE_LEFT_PADDING = 3.0F;
   private static final String UNKNOWN_ANARCHY_LABEL = "Анархия не определена";
   private static final float ANARCHY_FONT_SIZE = 6.0F;
   private static final float ANARCHY_LABEL_LEFT_PADDING = 6.0F;
   private static final float ANARCHY_LABEL_LINE_GAP = 6.0F;
   private static final float ANARCHY_LINE_ALPHA = 0.25F;
   private static final float ANARCHY_LINE_THICKNESS = 0.5F;
   private static final float NO_FILTER_RESULTS_ICON_FONT_SIZE = 11.0F;
   private static final String NO_FILTER_RESULTS_ICON = "g";
   private static final float NO_FILTER_RESULTS_ICON_Y_OFFSET = 14.0F;
   private static final float NO_FILTER_RESULTS_TITLE_FONT_SIZE = 6.5F;
   private static final String NO_FILTER_RESULTS_TITLE = "Под фильтр ничего не подошло";
   private static final float NO_FILTER_RESULTS_HINT_FONT_SIZE = 6.0F;
   private static final String NO_FILTER_RESULTS_HINT = "Снимите лишние галочки или включите «Показывать все»";
   private static final float NO_FILTER_RESULTS_HINT_Y_OFFSET = 11.0F;
   private static final float BASE_HEADER_COUNT_FONT_SIZE = 6.0F;
   private static final float FILTER_BUTTON_WIDTH = 76.0F;
   private static final String FILTER_BUTTON_ANIMATION_KEY = "filterBtn";
   private static final float FILTER_BUTTON_RADIUS = 5.0F;
   private static final float FILTER_BUTTON_OUTLINE_RADIUS = 5.0F;
   private static final float FILTER_BUTTON_OUTLINE_THICKNESS = 0.5F;
   private static final String ALL_FILTER_LABEL = "Все";
   private static final float FILTER_BUTTON_FONT_SIZE = 5.0F;
   private static final float FILTER_BUTTON_TEXT_X_PADDING = 8.0F;
   private static final float FILTER_BUTTON_ICON_FONT_SIZE = 5.0F;
   private static final String FILTER_OPEN_ICON = "L";
   private static final String FILTER_CLOSED_ICON = "c";
   private static final float FILTER_BUTTON_ICON_RIGHT_PADDING = 9.0F;
   private static final String FILTER_BUTTON_HITBOX_KEY = "filterBtn";
   private static final float FILTER_SORT_GAP = 6.0F;
   private static final float SORT_MEASURE_FONT_SIZE = 5.0F;
   private static final float SORT_HORIZONTAL_PADDING = 12.0F;
   private static final float SORT_RADIUS = 5.0F;
   private static final float SORT_FONT_SIZE = 5.0F;
   private static final float SORT_HOVER_TINT_WEIGHT = 0.6F;
   private static final String FILTER_MENU_ANIMATION_KEY = "filterMenu";
   private static final float FILTER_MENU_DRAW_THRESHOLD = 0.01F;
   private static final float FILTER_MENU_MAX_WIDTH = 168.0F;
   private static final float FILTER_MENU_ROW_HEIGHT = 16.0F;
   private static final float FILTER_MENU_CONTENT_PADDING = 15.0F;
   private static final float FILTER_MENU_HEIGHT_INSET = 4.0F;
   private static final float FILTER_MENU_Y_OFFSET = 3.0F;
   private static final float FILTER_MENU_RADIUS = 5.0F;
   private static final String FILTER_MENU_HITBOX_KEY = "filterMenu";
   private static final float FILTER_MENU_MIN_HEIGHT = 12.0F;
   private static final float FILTER_MENU_SCROLL_SMOOTHING = 0.25F;
   private static final float FILTER_MENU_TOP_PADDING = 4.0F;
   private static final String SHOW_ALL_LABEL = "Показывать все";
   private static final float SHOW_ALL_X_PADDING = 4.0F;
   private static final float SHOW_ALL_SIDE_INSET = 8.0F;
   private static final float SHOW_ALL_HEIGHT = 16.0F;
   private static final String SHOW_ALL_KEY = "fAll";
   private static final float SHOW_ALL_ROW_ADVANCE = 16.0F;
   private static final float TARGET_FILTER_X_PADDING = 4.0F;
   private static final float TARGET_FILTER_SIDE_INSET = 8.0F;
   private static final float TARGET_FILTER_HEIGHT = 16.0F;
   private static final float TARGET_FILTER_ROW_ADVANCE = 16.0F;
   private static final float FILTER_ACTION_GAP = 3.0F;
   private static final float FILTER_SEPARATOR_X_PADDING = 6.0F;
   private static final float FILTER_SEPARATOR_SIDE_INSET = 12.0F;
   private static final float FILTER_SEPARATOR_THICKNESS = 0.5F;
   private static final float ROUTE_ACTION_GAP = 4.0F;
   private static final String ROUTE_LABEL_ANIMATION_KEY = "fRoute";
   private static final String ROUTE_CONFIRM_LABEL = "Точно сбросить?";
   private static final String ROUTE_RESET_LABEL = "Сбросить путь";
   private static final float ROUTE_SIDE_INSET = 8.0F;
   private static final float ROUTE_X_PADDING = 4.0F;
   private static final float ROUTE_HEIGHT = 16.0F;
   private static final String ROUTE_HOVER_ANIMATION_KEY = "fRoute";
   private static final float ROUTE_HOVER_DRAW_THRESHOLD = 0.01F;
   private static final float ROUTE_SURFACE_X_PADDING = 4.0F;
   private static final float ROUTE_SURFACE_HEIGHT = 16.0F;
   private static final float ROUTE_SURFACE_RADIUS = 4.0F;
   private static final float ROUTE_CONFIRM_SURFACE_ALPHA = 0.2F;
   private static final float ROUTE_HOVER_SURFACE_ALPHA = 0.1F;
   private static final float ROUTE_OUTLINE_X_PADDING = 4.0F;
   private static final float ROUTE_OUTLINE_HEIGHT = 16.0F;
   private static final float ROUTE_OUTLINE_RADIUS = 4.0F;
   private static final float ROUTE_CONFIRM_OUTLINE_ALPHA = 0.9F;
   private static final float ROUTE_HOVER_OUTLINE_ALPHA = 0.7F;
   private static final float ROUTE_OUTLINE_THICKNESS = 0.5F;
   private static final float ROUTE_FONT_SIZE = 5.0F;
   private static final float ROUTE_TEXT_X_PADDING = 10.0F;
   private static final float ROUTE_TEXT_CENTER_HEIGHT = 16.0F;
   private static final String ROUTE_HITBOX_KEY = "fRoute";
   private static final String ROUTE_REMOVED_HITBOX_KEY = "fRoute";
   private static final float ROUTE_ROW_ADVANCE = 16.0F;
   private static final String WIPE_LABEL_ANIMATION_KEY = "fWipe";
   private static final String WIPE_CONFIRM_LABEL = "Точно удалить?";
   private static final String WIPE_ALL_LABEL = "Удалить все базы";
   private static final float WIPE_SIDE_INSET = 8.0F;
   private static final float WIPE_X_PADDING = 4.0F;
   private static final float WIPE_HEIGHT = 16.0F;
   private static final String WIPE_HOVER_ANIMATION_KEY = "fWipe";
   private static final float WIPE_HOVER_DRAW_THRESHOLD = 0.01F;
   private static final float WIPE_SURFACE_X_PADDING = 4.0F;
   private static final float WIPE_SURFACE_HEIGHT = 16.0F;
   private static final float WIPE_SURFACE_RADIUS = 4.0F;
   private static final float WIPE_CONFIRM_SURFACE_ALPHA = 0.2F;
   private static final float WIPE_HOVER_SURFACE_ALPHA = 0.1F;
   private static final float WIPE_OUTLINE_X_PADDING = 4.0F;
   private static final float WIPE_OUTLINE_HEIGHT = 16.0F;
   private static final float WIPE_OUTLINE_RADIUS = 4.0F;
   private static final float WIPE_CONFIRM_OUTLINE_ALPHA = 0.9F;
   private static final float WIPE_HOVER_OUTLINE_ALPHA = 0.7F;
   private static final float WIPE_OUTLINE_THICKNESS = 0.5F;
   private static final float WIPE_FONT_SIZE = 5.0F;
   private static final float WIPE_TEXT_X_PADDING = 10.0F;
   private static final float WIPE_TEXT_CENTER_HEIGHT = 16.0F;
   private static final String WIPE_HITBOX_KEY = "fWipe";
   private static final String WIPE_REMOVED_HITBOX_KEY = "fWipe";
   private static final long LABEL_ANIMATION_STEP_MILLIS = 22L;
   private static final float FILTER_ROW_HOVER_DRAW_THRESHOLD = 0.01F;
   private static final float FILTER_ROW_RADIUS = 4.0F;
   private static final float FILTER_ROW_HOVER_SURFACE_ALPHA = 0.06F;
   private static final float FILTER_TOGGLE_SIZE = 8.0F;
   private static final float FILTER_TOGGLE_Y_PADDING = 3.0F;
   private static final float FILTER_TOGGLE_KNOB_INSET = 2.5F;
   private static final float FILTER_ROW_ENABLED_ICON_THRESHOLD = 0.02F;
   private static final float FILTER_CHECK_ICON_FONT_SIZE = 4.0F;
   private static final String FILTER_CHECK_ICON = "M";
   private static final float FILTER_TEXT_GAP = 5.0F;
   private static final float FILTER_ICON_FONT_SIZE = 5.0F;
   private static final float FILTER_ICON_Y_OFFSET = 10.0F;
   private static final float FILTER_ITEM_ICON_TEXT_ADVANCE = 13.0F;
   private static final float FILTER_ROW_FONT_SIZE = 5.0F;
   private static final float MIN_BASE_ROW_VISIBLE_HEIGHT = 3.0F;
   private static final float BASE_ROW_RADIUS = 5.0F;
   private static final float BASE_ROW_OUTLINE_RADIUS = 5.0F;
   private static final float BASE_ROW_HOVER_OUTLINE_WEIGHT = 0.6F;
   private static final float BASE_ROW_OUTLINE_THICKNESS = 0.5F;
   private static final float BASE_RANK_SIZE = 16.0F;
   private static final float BASE_RANK_X_PADDING = 6.0F;
   private static final float BASE_RANK_RADIUS = 4.0F;
   private static final float TOP_BASE_RANK_ALPHA = 0.22F;
   private static final float BASE_RANK_FONT_SIZE = 5.0F;
   private static final float BASE_ICON_TEXT_GAP = 7.0F;
   private static final float BASE_COORDINATES_FONT_SIZE = 6.0F;
   private static final float BASE_SUMMARY_Y_OFFSET = 7.0F;
   private static final String BASE_BLOCK_COUNT_SUFFIX = " признаков";
   private static final double BASE_DISTANCE_CENTER_X = 0.5;
   private static final double BASE_DISTANCE_CENTER_Z = 0.5;
   private static final String BASE_SUMMARY_DISTANCE_SEPARATOR = "  ·  ";
   private static final String BASE_DISTANCE_UNIT = " бл";
   private static final String BASE_SUMMARY_FINDER_SEPARATOR = "  ·  ";
   private static final float BASE_SUMMARY_FONT_SIZE = 5.0F;
   private static final float DELETE_RIGHT_PADDING = 12.0F;
   private static final float DELETE_BUTTON_SIZE = 12.0F;
   private static final float DELETE_Y_PADDING = 6.0F;
   private static final float DELETE_CLIP_TOP_TOLERANCE = 0.5F;
   private static final float DELETE_CLIP_BOTTOM_TOLERANCE = 0.5F;
   private static final float DELETE_HOVER_SHOW_THRESHOLD = 0.01F;
   private static final float DELETE_MIN_SIZE_FACTOR = 0.6F;
   private static final float DELETE_HOVER_SIZE_FACTOR = 0.4F;
   private static final float DELETE_HIDDEN_Y_OFFSET = 4.0F;
   private static final float DELETE_DEFAULT_ALPHA = 0.55F;
   private static final float DELETE_HOVER_ALPHA = 0.45F;
   private static final float DELETE_HOVER_RADIUS = 4.0F;
   private static final float DELETE_HOVER_SURFACE_ALPHA = 0.16F;
   private static final float DELETE_ICON_FONT_SIZE = 5.0F;
   private static final float DELETE_MIN_ICON_SIZE_FACTOR = 0.6F;
   private static final float DELETE_HOVER_ICON_SIZE_FACTOR = 0.4F;
   private static final String DELETE_ICON = "L";
   private static final float DELETE_HIDE_COUNTS_THRESHOLD = 0.5F;
   private static final float BASE_COUNTS_RIGHT_PADDING = 8.0F;
   private static final float BASE_COUNT_MEASURE_FONT_SIZE = 5.0F;
   private static final float BASE_TOP_COUNT_FONT_SIZE = 5.0F;
   private static final float BASE_COUNT_ITEM_ADVANCE = 14.0F;
   private static final float BASE_COUNT_ITEM_Y_OFFSET = 7.0F;
   private static final float BASE_COUNT_ITEM_ICON_SIZE = 14.0F;
   private static final float BASE_COUNT_TEXT_GAP = 6.0F;
   private static final float EMPTY_BASE_ICON_SIZE = 46.0F;
   private static final float EMPTY_BASE_ICON_Y_OFFSET = 16.0F;
   private static final String EMPTY_BASE_ANIMATION_KEY = "empty";
   private static final String EMPTY_BASE_HITBOX_KEY = "empty";
   private static final String EMPTY_BASE_TRANSFORM_KEY = "empty";
   private static final float EMPTY_BASE_TITLE_FONT_SIZE = 6.5F;
   private static final String EMPTY_BASE_TITLE = "Пока что не найдено ни одной базы";
   private static final float EMPTY_BASE_TITLE_Y_GAP = 14.0F;
   private static final float EMPTY_BASE_HINT_FONT_SIZE = 6.0F;
   private static final String EMPTY_BASE_HINT = "Настройте цели поиска и включите функцию";
   private static final float EMPTY_BASE_HINT_Y_GAP = 25.0F;
   private static final long PRESS_PULSE_DURATION_MILLIS = 240L;
   private static final double PRESS_PULSE_PI = Math.PI;
   private static final double PRESS_PULSE_DURATION_DIVISOR = 240.0;
   private static final float CONTROL_HOVER_PIXEL_DELTA = 0.8F;
   private static final float CONTROL_HOVER_SCALE_DELTA = 0.018F;
   private static final float CONTROL_PRESS_SCALE_DELTA = 0.05F;
   private static final float EMPTY_ICON_RADIUS = 14.0F;
   private static final float EMPTY_ICON_HOVER_TINT_WEIGHT = 0.6F;
   private static final float EMPTY_ICON_OUTLINE_RADIUS = 14.0F;
   private static final float EMPTY_ICON_OUTLINE_BASE_ALPHA = 0.28F;
   private static final float EMPTY_ICON_OUTLINE_HOVER_ALPHA = 0.14F;
   private static final float EMPTY_ICON_DASH_LENGTH = 0.8F;
   private static final float EMPTY_ICON_FONT_SIZE_FACTOR = 0.42F;
   private static final String EMPTY_ICON = "1";
   private static final float TARGETS_ALPHA_SCALE = 255.0F;
   private static final float TARGET_ENTRY_HEIGHT = 26.0F;
   private static final float TARGET_ENTRY_GAP = 5.0F;
   private static final float TARGET_GRID_SCROLLBAR_RESERVATION = 3.0F;
   private static final float TARGET_GRID_SCROLLBAR_GAP = 3.0F;
   private static final float TARGET_GRID_RIGHT_PADDING = 4.0F;
   private static final float TARGET_MIN_COLUMN_WIDTH = 108.0F;
   private static final String PICKED_GROUP_KEY = "picked";
   private static final String ALL_GROUP_KEY = "all";
   private static final String FOUND_GROUP_KEY = "found";
   private static final float TARGET_SCROLLBAR_RIGHT_PADDING = 3.0F;
   private static final float TARGET_SCROLLBAR_GAP = 3.0F;
   private static final String PICKED_GROUP_LABEL_KEY = "picked";
   private static final String FOUND_GROUP_LABEL_KEY = "found";
   private static final String PICKED_GROUP_LABEL = "Включённые цели";
   private static final String EMPTY_FOUND_GROUP_LABEL = "Ничего не найдено";
   private static final String FOUND_GROUP_LABEL = "Найдено";
   private static final String ALL_GROUP_LABEL = "Все цели";
   private static final float TARGET_GROUP_HEADER_HEIGHT = 12.0F;
   private static final float TARGET_GROUP_HEADER_MEASURE_FONT_SIZE = 6.0F;
   private static final float TARGET_GROUP_HEADER_FONT_SIZE = 6.0F;
   private static final String SELECTED_TARGET_GROUP_KEY = "picked";
   private static final float TARGET_GROUP_COUNT_FONT_SIZE = 5.0F;
   private static final float TARGET_GROUP_LABEL_MEASURE_FONT_SIZE = 6.0F;
   private static final float TARGET_GROUP_COUNT_GAP = 6.0F;
   private static final float TARGET_GROUP_ACTION_Y_OFFSET = 6.0F;
   private static final String DESELECT_GROUP_LABEL = "Снять всё";
   private static final String SELECT_GROUP_LABEL = "Выбрать всё";
   private static final float SELECT_GROUP_MEASURE_FONT_SIZE = 5.0F;
   private static final float SELECT_GROUP_HIT_LEFT_PADDING = 4.0F;
   private static final float SELECT_GROUP_HIT_HORIZONTAL_INSET = 8.0F;
   private static final float SELECT_GROUP_HIT_HEIGHT = 12.0F;
   private static final float SELECT_GROUP_FONT_SIZE = 5.0F;
   private static final float SELECT_GROUP_RECORDED_LEFT_PADDING = 4.0F;
   private static final float SELECT_GROUP_RECORDED_HORIZONTAL_INSET = 8.0F;
   private static final float SELECT_GROUP_RECORDED_HEIGHT = 12.0F;
   private static final String GROUP_HEIGHT_LABEL = "Высота всем";
   private static final float GROUP_HEIGHT_MEASURE_FONT_SIZE = 5.0F;
   private static final float GROUP_HEIGHT_ACTION_GAP = 10.0F;
   private static final float GROUP_HEIGHT_HIT_LEFT_PADDING = 4.0F;
   private static final float GROUP_HEIGHT_HIT_HORIZONTAL_INSET = 8.0F;
   private static final float GROUP_HEIGHT_HIT_HEIGHT = 12.0F;
   private static final float GROUP_HEIGHT_FONT_SIZE = 5.0F;
   private static final float GROUP_HEIGHT_RECORDED_LEFT_PADDING = 4.0F;
   private static final float GROUP_HEIGHT_RECORDED_HORIZONTAL_INSET = 8.0F;
   private static final float GROUP_HEIGHT_RECORDED_HEIGHT = 12.0F;
   private static final float TARGET_GROUP_GRID_Y_OFFSET = 14.0F;
   private static final float EMPTY_TARGET_GROUP_HEIGHT = 4.0F;
   private static final float TARGET_GROUP_BOTTOM_GAP = 12.0F;
   private static final float TARGET_ROW_ENABLED_SURFACE_ALPHA = 0.18F;
   private static final float TARGET_ROW_ENABLED_OUTLINE_WEIGHT = 0.85F;
   private static final float TARGET_ROW_RADIUS = 5.0F;
   private static final float TARGET_ROW_OUTLINE_RADIUS = 5.0F;
   private static final float TARGET_ROW_OUTLINE_THICKNESS = 0.5F;
   private static final float TARGET_ROW_ICON_SIZE = 14.0F;
   private static final float TARGET_ROW_ICON_X_PADDING = 6.0F;
   private static final float TARGET_ICON_BASE_ALPHA = 0.55F;
   private static final float TARGET_ICON_INTERACTIVE_ALPHA = 0.45F;
   private static final float TARGET_TEXT_ICON_X_PADDING = 6.0F;
   private static final float TARGET_TEXT_ICON_GAP = 6.0F;
   private static final float TARGET_MEASURE_FONT_SIZE = 5.0F;
   private static final float TARGET_FONT_SIZE = 5.0F;
   private static final float TARGET_LABEL_Y_PADDING = 5.0F;
   private static final float TARGET_HEIGHT_FONT_SIZE = 4.5F;
   private static final float TARGET_HEIGHT_Y_PADDING = 9.0F;
   private static final float TARGET_TOGGLE_SIZE = 10.0F;
   private static final float TARGET_TOGGLE_RIGHT_PADDING = 6.0F;
   private static final float TARGET_TOGGLE_KNOB_INSET = 3.0F;
   private static final float TARGET_ENABLED_ICON_THRESHOLD = 0.02F;
   private static final float TARGET_CHECK_ICON_FONT_SIZE = 5.0F;
   private static final String TARGET_CHECK_ICON = "M";
   private static final String HEIGHT_POPUP_ANIMATION_KEY = "heightPopup";
   private static final float HEIGHT_POPUP_DRAW_THRESHOLD = 0.01F;
   private static final float HEIGHT_POPUP_BACKDROP_ALPHA = 0.45F;
   private static final float HEIGHT_POPUP_MAX_WIDTH = 176.0F;
   private static final float HEIGHT_POPUP_SIDE_INSET = 8.0F;
   private static final float HEIGHT_POPUP_HEIGHT = 92.0F;
   private static final float HEIGHT_POPUP_RADIUS = 5.0F;
   private static final String HEIGHT_POPUP_RECORDED_HITBOX_KEY = "hPopup";
   private static final float HEIGHT_POPUP_TITLE_FONT_SIZE = 6.0F;
   private static final String HEIGHT_POPUP_TITLE = "Высота поиска";
   private static final float HEIGHT_POPUP_TITLE_Y_OFFSET = 8.0F;
   private static final float HEIGHT_POPUP_TARGET_FONT_SIZE = 5.0F;
   private static final float HEIGHT_POPUP_TARGET_ICON_SIZE = 10.0F;
   private static final float HEIGHT_POPUP_TARGET_ICON_GAP = 4.0F;
   private static final float HEIGHT_POPUP_TARGET_Y_OFFSET = 18.0F;
   private static final String MIN_HEIGHT_LABEL = "от";
   private static final float MIN_HEIGHT_LEFT_PADDING = 8.0F;
   private static final float MIN_HEIGHT_Y_OFFSET = 30.0F;
   private static final float MIN_HEIGHT_SIDE_INSET = 16.0F;
   private static final String MIN_HEIGHT_CONTROL_KEY = "hMin";
   private static final String MAX_HEIGHT_LABEL = "до";
   private static final float MAX_HEIGHT_LEFT_PADDING = 8.0F;
   private static final float MAX_HEIGHT_Y_OFFSET = 48.0F;
   private static final float MAX_HEIGHT_SIDE_INSET = 16.0F;
   private static final String MAX_HEIGHT_CONTROL_KEY = "hMax";
   private static final float HEIGHT_ACTION_BOTTOM_PADDING = 20.0F;
   private static final String RESET_HEIGHT_LABEL = "Сбросить";
   private static final float RESET_HEIGHT_X_PADDING = 8.0F;
   private static final float RESET_HEIGHT_CENTER_GAP = 20.0F;
   private static final String RESET_HEIGHT_CONTROL_KEY = "hReset";
   private static final String DONE_HEIGHT_LABEL = "Готово";
   private static final float DONE_HEIGHT_CENTER_GAP = 20.0F;
   private static final String DONE_HEIGHT_CONTROL_KEY = "hDone";
   private static final float HEIGHT_INPUT_HEIGHT = 14.0F;
   private static final float HEIGHT_INPUT_LABEL_FONT_SIZE = 5.0F;
   private static final float HEIGHT_STEP_BUTTON_WIDTH = 14.0F;
   private static final float HEIGHT_STEP_LEFT_OFFSET = 22.0F;
   private static final String HEIGHT_DECREMENT_LABEL = "-";
   private static final String HEIGHT_INCREMENT_LABEL = "+";
   private static final float HEIGHT_TEXTBOX_LEFT_GAP = 3.0F;
   private static final float HEIGHT_TEXTBOX_RIGHT_GAP = 3.0F;
   private static final float HEIGHT_INPUT_RADIUS = 4.0F;
   private static final float HEIGHT_INPUT_OUTLINE_RADIUS = 4.0F;
   private static final float HEIGHT_INPUT_OUTLINE_THICKNESS = 0.5F;
   private static final float HEIGHT_INPUT_FONT_SIZE = 5.0F;
   private static final float HEIGHT_SELECTION_HEIGHT_INSET = 4.0F;
   private static final float HEIGHT_SELECTION_ALPHA = 0.35F;
   private static final float HEIGHT_FOCUS_OUTLINE_HEIGHT_INSET = 4.0F;
   private static final float HEIGHT_FOCUS_OUTLINE_ALPHA = 0.63F;
   private static final float HEIGHT_FOCUS_OUTLINE_THICKNESS = 0.5F;
   private static final long HEIGHT_CARET_BLINK_MILLIS = 500L;
   private static final long HEIGHT_CARET_BLINK_PERIOD = 2L;
   private static final float HEIGHT_CARET_Y_PADDING = 3.0F;
   private static final float HEIGHT_CARET_WIDTH = 0.8F;
   private static final float HEIGHT_CARET_HEIGHT_INSET = 6.0F;
   private static final String COMMIT_MIN_HEIGHT_KEY = "hMin";
   private static final float HEIGHT_ACTION_RADIUS = 4.0F;
   private static final float HEIGHT_ACTION_OUTLINE_RADIUS = 4.0F;
   private static final float HEIGHT_ACTION_OUTLINE_THICKNESS = 0.5F;
   private static final float HEIGHT_ACTION_FONT_SIZE = 5.0F;
   private static final float POPUP_ACTION_HEIGHT = 14.0F;
   private static final float POPUP_ACTION_RADIUS = 4.0F;
   private static final float POPUP_ACTION_OUTLINE_RADIUS = 4.0F;
   private static final float POPUP_ACTION_OUTLINE_THICKNESS = 0.5F;
   private static final float POPUP_ACTION_FONT_SIZE = 5.0F;
   private static final String CLICK_MIN_HEIGHT_KEY = "hMin";
   private static final String FOCUS_MIN_HEIGHT_KEY = "hMin";
   private static final String CLICK_MAX_HEIGHT_KEY = "hMax";
   private static final String FOCUS_MAX_HEIGHT_KEY = "hMax";
   private static final String DECREMENT_MIN_HEIGHT_KEY = "hMin-";
   private static final String INCREMENT_MIN_HEIGHT_KEY = "hMin+";
   private static final String DECREMENT_MAX_HEIGHT_KEY = "hMax-";
   private static final String INCREMENT_MAX_HEIGHT_KEY = "hMax+";
   private static final String RESET_HEIGHT_KEY = "hReset";
   private static final String FINISH_HEIGHT_KEY = "hDone";
   private static final String HEIGHT_POPUP_CLICK_HITBOX_KEY = "hPopup";
   private static final float FOOTER_LINE_X_PADDING = 10.0F;
   private static final float FOOTER_LINE_SIDE_INSET = 10.0F;
   private static final float FOOTER_LINE_THICKNESS = 0.5F;
   private static final float FOOTER_CONTENT_HEIGHT = 15.0F;
   private static final float FOOTER_SCANNED_FONT_SIZE = 5.0F;
   private static final float FOOTER_SCANNED_X_PADDING = 10.0F;
   private static final float FOOTER_FOUND_MEASURE_FONT_SIZE = 5.0F;
   private static final float FOOTER_FOUND_FONT_SIZE = 5.0F;
   private static final float FOOTER_FOUND_RIGHT_PADDING = 10.0F;
   private static final float SCROLLBAR_MIN_SCROLL_RANGE = 0.5F;
   private static final float SCROLLBAR_WIDTH = 3.0F;
   private static final float SCROLLBAR_MIN_THUMB_HEIGHT = 14.0F;
   private static final float SCROLLBAR_HIT_LEFT_PADDING = 5.0F;
   private static final float SCROLLBAR_HIT_SIDE_INSET = 8.0F;
   private static final String SCROLLBAR_ANIMATION_KEY = "scroll";
   private static final float SCROLLBAR_HOVER_WIDTH_FACTOR = 0.5F;
   private static final float SCROLLBAR_BASE_ALPHA = 0.7F;
   private static final float SCROLLBAR_HOVER_ALPHA = 0.3F;
   private static final float SCROLLBAR_DRAG_MIN_SCROLL_RANGE = 0.5F;
   private static final float SCROLLBAR_MIN_THUMB_TRAVEL = 0.001F;
   private static final String CLICK_CLOSE_KEY = "close";
   private static final String CLICK_SEARCH_KEY = "searchBox";
   private static final String CLICK_RESET_ROUTE_KEY = "fRoute";
   private static final long ROUTE_CONFIRM_MILLIS = 2500L;
   private static final String CLICK_WIPE_KEY = "fWipe";
   private static final String BASES_WIPED_MESSAGE = "§7[BaseFinder] Список баз очищен";
   private static final long WIPE_CONFIRM_MILLIS = 2500L;
   private static final String CLICK_SHOW_ALL_KEY = "fAll";
   private static final String CLICK_FILTER_MENU_KEY = "filterMenu";
   private static final String FILTER_DISMISS_BUTTON_KEY = "filterBtn";
   private static final String CLICK_FILTER_BUTTON_KEY = "filterBtn";
   private static final String CLICK_EMPTY_KEY = "empty";
   private static final String PRESS_EMPTY_KEY = "empty";
   private static final float UI_SCALE_WHEEL_STEP_UP = 0.1F;
   private static final float UI_SCALE_WHEEL_STEP_DOWN = -0.1F;
   private static final String WHEEL_MIN_HEIGHT_KEY = "hMin";
   private static final String WHEEL_MAX_HEIGHT_KEY = "hMax";
   private static final float FILTER_WHEEL_MIN_SCROLL_RANGE = 0.5F;
   private static final float FILTER_WHEEL_SCROLL_PIXELS = 34.0F;
   private static final float CONTENT_WHEEL_MIN_SCROLL_RANGE = 0.5F;
   private static final float CONTENT_WHEEL_SCROLL_PIXELS = 34.0F;
   private static final float MOUSE_CENTER_WIDTH_DIVISOR = 4.0F;
   private static final float MOUSE_CENTER_HEIGHT_DIVISOR = 4.0F;
   private static final float HITBOX_MIN_VISIBLE_HEIGHT = 3.0F;
   private static final float VISIBILITY_SCALE_EXPANSION = 0.11F;
   private static final float BASES_POPUP_ALPHA_SCALE = 255.0F;
   private static final float TARGETS_POPUP_ALPHA_SCALE = 255.0F;
   private static final String NOT_NULL_MESSAGE_FORMAT = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String NOT_NULL_CLIENT_NAME = "client";
   private static final String NOT_NULL_GRAPHICS_NAME = "g";
   private static final String NOT_NULL_OWNER_NAME = "britva/client/screen/basefinder/BaseFinderGui";
   private static final String NOT_NULL_RESIZE_METHOD = "resize";
   private static final String NOT_NULL_BACKGROUND_METHOD = "renderMenuBackground";
   private static final String NOT_NULL_RENDER_METHOD = "render";

   private void renderHeightAction(
      String label,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      String key
   ) {
      float uiScale = this.uiScale;
      float hoverProgress = this.animateControl(
         this.hoverAnimations,
         key,
         this.layout
               .contains(
                  mouseX,
                  mouseY,
                  x,
                  y,
                  width,
                  height
               )
            ? 1.0F
            : 0.0F,
         130
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         HEIGHT_ACTION_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.baseSurface(alphaByte), this.layout.getTheme().hoverSurface(alphaByte), hoverProgress
         )
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         HEIGHT_ACTION_OUTLINE_RADIUS * uiScale,
         this.layout.panelOutline(alphaByte),
         HEIGHT_ACTION_OUTLINE_THICKNESS * uiScale
      );
      Fonts.SUS_MEDIUM
         .get(HEIGHT_ACTION_FONT_SIZE * uiScale)
         .drawStringCenteredBoth(
            label,
            x + width / 2.0F,
            y + height / 2.0F,
            ColorUtils.lerp(this.layout.subduedTextColor(alphaByte), this.layout.white(alphaByte), hoverProgress)
         );
      this.hitboxes.put(key, new float[]{x, y, width, height});
   }

   private boolean handleHeightPopupClick(Vector2f mouse, int button) {
      if (!this.heightPopupOpen) {
         return false;
      }

      if (button != 0) {
         return true;
      }

      if (this.isHitboxHovered(CLICK_MIN_HEIGHT_KEY, mouse)) {
         this.commitHeightInput();
         this.focusHeightInput(FOCUS_MIN_HEIGHT_KEY, this.minHeight);
         return true;
      }

      if (this.isHitboxHovered(CLICK_MAX_HEIGHT_KEY, mouse)) {
         this.commitHeightInput();
         this.focusHeightInput(FOCUS_MAX_HEIGHT_KEY, this.maxHeight);
         return true;
      }

      this.commitHeightInput();
      if (this.isHitboxHovered(DECREMENT_MIN_HEIGHT_KEY, mouse)) {
         this.minHeight = clampHeight(this.minHeight - 8);
         this.applyHeightRange();
         return true;
      }

      if (this.isHitboxHovered(INCREMENT_MIN_HEIGHT_KEY, mouse)) {
         this.minHeight = clampHeight(this.minHeight + 8);
         this.applyHeightRange();
         return true;
      }

      if (this.isHitboxHovered(DECREMENT_MAX_HEIGHT_KEY, mouse)) {
         this.maxHeight = clampHeight(this.maxHeight - 8);
         this.applyHeightRange();
         return true;
      }

      if (this.isHitboxHovered(INCREMENT_MAX_HEIGHT_KEY, mouse)) {
         this.maxHeight = clampHeight(this.maxHeight + 8);
         this.applyHeightRange();
         return true;
      }

      if (this.isHitboxHovered(RESET_HEIGHT_KEY, mouse)) {
         this.resetHeightRange();
         return true;
      }

      if (this.isHitboxHovered(FINISH_HEIGHT_KEY, mouse)) {
         this.heightPopupOpen = false;
         return true;
      }

      if (!this.isHitboxHovered(HEIGHT_POPUP_CLICK_HITBOX_KEY, mouse)) {
         this.heightPopupOpen = false;
      }

      return true;
   }

   private void renderBaseRow(
      sg.BaseFinderBaseStore.Base base,
      int index,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      float clipTop,
      float clipBottom
   ) {
      String key = "base" + index;
      float visibleTop = Math.max(y, clipTop);
      float visibleHeight = Math.min(y + height, clipBottom) - visibleTop;
      boolean visible = visibleHeight > MIN_BASE_ROW_VISIBLE_HEIGHT;
      boolean hovered = visible
         && this.isInteractivePointInside(
            mouseX,
            mouseY,
            x,
            visibleTop,
            width,
            visibleHeight
         );
      float hoverProgress = this.animateControl(this.hoverAnimations, key, hovered ? 1.0F : 0.0F, 190);
      this.beginControlTransform(
         x + width / 2.0F,
         y + height / 2.0F,
         hoverProgress,
         key,
         width
      );

      try {
         this.renderBaseContents(
            base,
            key,
            index,
            x,
            y,
            width,
            height,
            mouseX,
            mouseY,
            alphaByte,
            hoverProgress,
            visible,
            visibleTop,
            visibleHeight
         );
      } finally {
         this.endControlTransform();
      }
   }

   private void closeFilterMenu() {
      this.filterMenuOpen = false;
      this.wipeConfirmUntilMillis = 0L;
      this.routeConfirmUntilMillis = 0L;
      this.clearAnimatedLabels(CLEARED_ROUTE_CONFIRM_KEY, CLEARED_WIPE_CONFIRM_KEY);
   }

   private float renderTargetGroup(
      String label,
      String key,
      List<sg.BaseFinderTarget> targets,
      BaseFinder module,
      float x,
      float y,
      float width,
      float entryWidth,
      float entryHeight,
      float gap,
      int columns,
      float clipY,
      float clipHeight,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float uiScale = this.uiScale;
      boolean canOfferGroupActions = targets.size() <= 120;
      int enabledCount = 0;
      if (canOfferGroupActions) {
         for (sg.BaseFinderTarget target : targets) {
            if (module.isTargetSelected(target.id())) {
               enabledCount++;
            }
         }
      }

      if (y + TARGET_GROUP_HEADER_HEIGHT * uiScale >= clipY
         && y <= clipY + clipHeight) {
         float headerCenterY = y + Fonts.SUS_MEDIUM.get(TARGET_GROUP_HEADER_MEASURE_FONT_SIZE * uiScale).fontSize() / 2.0F;
         Fonts.SUS_MEDIUM
            .get(TARGET_GROUP_HEADER_FONT_SIZE * uiScale)
            .drawStringVerticallyCentered(label, x, headerCenterY, this.layout.white(alphaByte));
         if (!targets.isEmpty() && canOfferGroupActions) {
            if (!SELECTED_TARGET_GROUP_KEY.equals(key)) {
               String enabledCountText = enabledCount + "/" + targets.size();
               Fonts.SUS_MEDIUM
                  .get(TARGET_GROUP_COUNT_FONT_SIZE * uiScale)
                  .drawStringVerticallyCentered(
                     enabledCountText,
                     x
                        + Fonts.SUS_MEDIUM.get(TARGET_GROUP_LABEL_MEASURE_FONT_SIZE * uiScale).stringWidth(label)
                        + TARGET_GROUP_COUNT_GAP * uiScale,
                     headerCenterY,
                     this.layout.subduedTextColor(alphaByte)
                  );
            }

            float actionY = headerCenterY - TARGET_GROUP_ACTION_Y_OFFSET * uiScale;
            String selectAllLabel = enabledCount == targets.size() ? DESELECT_GROUP_LABEL : SELECT_GROUP_LABEL;
            float selectAllWidth = Fonts.SUS_MEDIUM.get(SELECT_GROUP_MEASURE_FONT_SIZE * uiScale).stringWidth(selectAllLabel);
            float selectAllX = x + width - selectAllWidth;
            boolean selectAllHovered = this.isInteractivePointInside(
               mouseX,
               mouseY,
               selectAllX - SELECT_GROUP_HIT_LEFT_PADDING * uiScale,
               actionY,
               selectAllWidth + SELECT_GROUP_HIT_HORIZONTAL_INSET * uiScale,
               SELECT_GROUP_HIT_HEIGHT * uiScale
            );
            float selectAllHover = this.animateControl(this.hoverAnimations, "all" + key, selectAllHovered ? 1.0F : 0.0F, 140);
            Fonts.SUS_MEDIUM
               .get(SELECT_GROUP_FONT_SIZE * uiScale)
               .drawStringVerticallyCentered(
                  selectAllLabel,
                  selectAllX,
                  headerCenterY,
                  ColorUtils.lerp(
                     this.layout.subduedTextColor(alphaByte),
                     this.layout.getTheme().animatedPaletteColor(alphaByte),
                     selectAllHover
                  )
               );
            this.hitboxes
               .put(
                  "all" + key,
                  new float[]{
                     selectAllX - SELECT_GROUP_RECORDED_LEFT_PADDING * uiScale,
                     actionY,
                     selectAllWidth + SELECT_GROUP_RECORDED_HORIZONTAL_INSET * uiScale,
                     SELECT_GROUP_RECORDED_HEIGHT * uiScale
                  }
               );
            String groupHeightLabel = GROUP_HEIGHT_LABEL;
            float groupHeightWidth = Fonts.SUS_MEDIUM.get(GROUP_HEIGHT_MEASURE_FONT_SIZE * uiScale).stringWidth(groupHeightLabel);
            float groupHeightX = selectAllX - GROUP_HEIGHT_ACTION_GAP * uiScale - groupHeightWidth;
            boolean groupHeightHovered = this.isInteractivePointInside(
               mouseX,
               mouseY,
               groupHeightX - GROUP_HEIGHT_HIT_LEFT_PADDING * uiScale,
               actionY,
               groupHeightWidth + GROUP_HEIGHT_HIT_HORIZONTAL_INSET * uiScale,
               GROUP_HEIGHT_HIT_HEIGHT * uiScale
            );
            float groupHeightHover = this.animateControl(this.hoverAnimations, "h" + key, groupHeightHovered ? 1.0F : 0.0F, 140);
            Fonts.SUS_MEDIUM
               .get(GROUP_HEIGHT_FONT_SIZE * uiScale)
               .drawStringVerticallyCentered(
                  groupHeightLabel,
                  groupHeightX,
                  headerCenterY,
                  ColorUtils.lerp(
                     this.layout.subduedTextColor(alphaByte),
                     this.layout.getTheme().animatedPaletteColor(alphaByte),
                     groupHeightHover
                  )
               );
            this.hitboxes
               .put(
                  "h" + key,
                  new float[]{
                     groupHeightX - GROUP_HEIGHT_RECORDED_LEFT_PADDING * uiScale,
                     actionY,
                     groupHeightWidth + GROUP_HEIGHT_RECORDED_HORIZONTAL_INSET * uiScale,
                     GROUP_HEIGHT_RECORDED_HEIGHT * uiScale
                  }
               );
         }
      }

      y += TARGET_GROUP_GRID_Y_OFFSET * uiScale;
      if (targets.isEmpty()) {
         return y + EMPTY_TARGET_GROUP_HEIGHT * uiScale;
      }

      for (int targetIndex = 0; targetIndex < targets.size(); targetIndex++) {
         int column = targetIndex % columns;
         if (column == 0 && targetIndex > 0) {
            y += entryHeight + gap;
         }

         float entryX = x + column * (entryWidth + gap);
         if (y + entryHeight >= clipY
            && y <= clipY + clipHeight) {
            this.renderTargetEntry(
               targets.get(targetIndex),
               module,
               entryX,
               y,
               entryWidth,
               entryHeight,
               mouseX,
               mouseY,
               alphaByte,
               key + ":" + targets.get(targetIndex).id()
            );
         }
      }

      return y + (entryHeight + TARGET_GROUP_BOTTOM_GAP * uiScale);
   }

   private void renderEmptyBases(
      float x,
      float y,
      float width,
      float height,
      int alphaByte,
      float mouseX,
      float mouseY
   ) {
      float uiScale = this.uiScale;
      float centerX = x + width / 2.0F;
      float centerY = y + height / 2.0F;
      float iconSize = EMPTY_BASE_ICON_SIZE * uiScale;
      float iconX = centerX - iconSize / 2.0F;
      float iconY = centerY - iconSize / 2.0F - EMPTY_BASE_ICON_Y_OFFSET * uiScale;
      boolean hovered = this.isInteractivePointInside(
         mouseX,
         mouseY,
         iconX,
         iconY,
         iconSize,
         iconSize
      );
      float hoverProgress = this.animateControl(this.hoverAnimations, EMPTY_BASE_ANIMATION_KEY, hovered ? 1.0F : 0.0F, 160);
      this.hitboxes.put(EMPTY_BASE_HITBOX_KEY, new float[]{iconX, iconY, iconSize, iconSize});
      this.beginControlTransform(centerX, iconY + iconSize / 2.0F, hoverProgress, EMPTY_BASE_TRANSFORM_KEY);

      try {
         this.renderEmptyIcon(
            iconX,
            iconY,
            iconSize,
            centerX,
            uiScale,
            alphaByte,
            hoverProgress
         );
      } finally {
         this.endControlTransform();
      }

      Fonts.SUS_MEDIUM
         .get(EMPTY_BASE_TITLE_FONT_SIZE * uiScale)
         .drawStringHorizontallyCentered(
            EMPTY_BASE_TITLE,
            centerX,
            iconY + iconSize + EMPTY_BASE_TITLE_Y_GAP * uiScale,
            this.layout.white(alphaByte)
         );
      Fonts.SUS_MEDIUM
         .get(EMPTY_BASE_HINT_FONT_SIZE * uiScale)
         .drawStringHorizontallyCentered(
            EMPTY_BASE_HINT,
            centerX,
            iconY + iconSize + EMPTY_BASE_HINT_Y_GAP * uiScale,
            this.layout.subduedTextColor(alphaByte)
         );
   }

   private void resetHeightRange() {
      BaseFinder module = this.getModule();
      if (module != null) {
         if (this.heightPopupTarget != null) {
            module.clearCustomHeightRange(this.heightPopupTarget);
         } else if (this.heightPopupGroup != null) {
            for (sg.BaseFinderTarget target : this.targetGroups.getOrDefault(this.heightPopupGroup, List.of())) {
               module.clearCustomHeightRange(target);
            }
         }

         this.minHeight = -64;
         this.maxHeight = 320;
      }
   }

   private void beginControlTransform(float centerX, float centerY, float hoverProgress, String key) {
      this.beginControlTransform(centerX, centerY, hoverProgress, key, 0.0F);
   }

   private void renderTab(
      BaseFinderGui.Tab tab,
      float x,
      float y,
      float width,
      float height,
      int alphaByte,
      float hoverProgress,
      float selectedProgress
   ) {
      float uiScale = this.uiScale;
      int fillColor = ColorUtils.lerp(
         this.layout.baseSurface(alphaByte), this.layout.getTheme().hoverSurface(alphaByte), hoverProgress * TAB_HOVER_TINT_WEIGHT
      );
      fillColor = ColorUtils.lerp(
         fillColor, this.layout.getTheme().highlightSurface(alphaByte), selectedProgress
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         TAB_RADIUS * uiScale,
         fillColor
      );
      int outlineColor = ColorUtils.lerp(
         this.layout.panelOutline(alphaByte), this.layout.getTheme().animatedPaletteColor(alphaByte), selectedProgress
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         TAB_OUTLINE_RADIUS * uiScale,
         outlineColor,
         TAB_OUTLINE_THICKNESS * uiScale
      );
      float fontSize = TAB_FONT_SIZE * uiScale;
      int textColor = ColorUtils.lerp(
         this.layout.subduedTextColor(alphaByte),
         this.layout.white(alphaByte),
         Math.max(hoverProgress, selectedProgress)
      );
      int iconColor = ColorUtils.lerp(
         this.layout.subduedTextColor(alphaByte), this.layout.getTheme().animatedPaletteColor(alphaByte), selectedProgress
      );
      float iconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(tab.icon);
      float labelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(tab.label);
      float contentX = x
         + width / 2.0F
         - (iconWidth + TAB_MEASURED_ICON_TEXT_GAP * uiScale + labelWidth) / 2.0F;
      float centerY = y + height / 2.0F;
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawStringVerticallyCentered(tab.icon, contentX, centerY, iconColor);
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            tab.label,
            contentX + iconWidth + TAB_ICON_TEXT_GAP * uiScale,
            centerY,
            textColor
         );
   }

   private void copySelectedHeightText() {
      if (this.heightCaret != this.heightSelectionAnchor && this.minecraft != null) {
         int selectionStart = Math.min(this.heightCaret, this.heightSelectionAnchor);
         int selectionEnd = Math.max(this.heightCaret, this.heightSelectionAnchor);
         this.minecraft.keyboardHandler.setClipboard(this.heightInputText.substring(selectionStart, selectionEnd));
      }
   }

   private boolean isInteractivePointInside(
      float mouseX,
      float mouseY,
      float x,
      float y,
      float width,
      float height
   ) {
      return !this.isHeightPopupOpen()
         && !this.isInsideFilterMenu(mouseX, mouseY)
         && this.layout
            .contains(mouseX, mouseY, x, y, width, height);
   }

   private static float clampUiScale(float scale) {
      return Math.max(MIN_UI_SCALE, Math.min(MAX_UI_SCALE, scale));
   }

   private void renderFooter(float x, float y, float width) {
      float uiScale = this.uiScale;
      int alphaByte = 255;
      BaseFinder module = this.getModule();
      sg.ShaderGuiDrawing.Rounded.draw(
         x + FOOTER_LINE_X_PADDING * uiScale,
         y,
         width - FOOTER_LINE_SIDE_INSET * uiScale * 2.0F,
         FOOTER_LINE_THICKNESS * uiScale,
         0.0F,
         this.layout.panelOutline(alphaByte)
      );
      int scannedChunks = module == null ? 0 : module.visitedChunkCountForCurrentSession();
      String scannedText = "Осмотрено чанков: " + scannedChunks;
      String foundText = "Баз найдено: " + sg.BaseFinderBaseStore.size();
      float centerY = y + FOOTER_CONTENT_HEIGHT * uiScale / 2.0F + 1.0F * uiScale;
      Fonts.SUS_MEDIUM
         .get(FOOTER_SCANNED_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            scannedText,
            x + FOOTER_SCANNED_X_PADDING * uiScale,
            centerY,
            this.layout.subduedTextColor(alphaByte)
         );
      float foundTextWidth = Fonts.SUS_MEDIUM.get(FOOTER_FOUND_MEASURE_FONT_SIZE * uiScale).stringWidth(foundText);
      Fonts.SUS_MEDIUM
         .get(FOOTER_FOUND_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            foundText,
            x + width - FOOTER_FOUND_RIGHT_PADDING * uiScale - foundTextWidth,
            centerY,
            sg.BaseFinderBaseStore.size() > 0
               ? this.layout.getTheme().animatedPaletteColor(alphaByte)
               : this.layout.subduedTextColor(alphaByte)
         );
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private void renderTabs(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY
   ) {
      float uiScale = this.uiScale;
      float tabsY = y + TABS_HEADER_OFFSET * uiScale + TABS_TOP_PADDING * uiScale;
      float tabsX = x + TABS_LEFT_PADDING * uiScale;
      float tabsWidth = width - TABS_SIDE_PADDING * uiScale * 2.0F;
      float gap = TAB_GAP * uiScale;
      float tabWidth = (tabsWidth - gap) / 2.0F;
      float tabHeight = TAB_HEIGHT * uiScale;
      int alphaByte = 255;
      BaseFinderGui.Tab selectedTab = this.switchingTab ? this.targetTab : this.currentTab;

      for (int tabIndex = 0; tabIndex < BaseFinderGui.Tab.values().length; tabIndex++) {
         BaseFinderGui.Tab tab = BaseFinderGui.Tab.values()[tabIndex];
         float tabX = tabsX
            + tabIndex * (tabWidth + gap);
         boolean hovered = this.isInteractivePointInside(
            mouseX,
            mouseY,
            tabX,
            tabsY,
            tabWidth,
            tabHeight
         );
         float hoverProgress = this.animateControl(this.hoverAnimations, "tab" + tab.name(), hovered ? 1.0F : 0.0F, 190);
         float selectedProgress = this.animateControl(
            this.stateAnimations, "tab" + tab.name(), selectedTab == tab ? 1.0F : 0.0F, 240
         );
         this.hitboxes
            .put(
               "tab" + tab.name(),
               new float[]{tabX, tabsY, tabWidth, tabHeight}
            );
         this.beginControlTransform(
            tabX + tabWidth / 2.0F,
            tabsY + tabHeight / 2.0F,
            hoverProgress,
            "tab" + tab.name(),
            tabWidth
         );

         try {
            this.renderTab(
               tab,
               tabX,
               tabsY,
               tabWidth,
               tabHeight,
               alphaByte,
               hoverProgress,
               selectedProgress
            );
         } finally {
            this.endControlTransform();
         }
      }
   }

   private void clampScroll() {
      this.targetScrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, this.targetScrollOffset));
      this.scrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, this.scrollOffset));
   }

   private void renderIcons(
      GuiGraphics graphics,
      List<BaseFinderGui.Icon> icons,
      float visibility,
      float centerX,
      float centerY,
      float visibilityScale
   ) {
      if (!icons.isEmpty()) {
         GuiTransform.pushScale(centerX, centerY, visibilityScale);
         float[] previousClip = null;

         try {
            for (BaseFinderGui.Icon icon : icons) {
               if (!Arrays.equals(previousClip, icon.clip())) {
                  if (previousClip != null) {
                     this.layout.disableScissor(graphics);
                  }

                  previousClip = icon.clip();
                  if (previousClip != null) {
                     this.layout
                        .enableScissor(
                           graphics,
                           previousClip[0],
                           previousClip[1],
                           previousClip[2],
                           previousClip[3]
                        );
                  }
               }

               sg.ShaderGuiDrawing.ItemTexture.draw(
                  graphics,
                  icon.stack(),
                  icon.x(),
                  icon.y(),
                  icon.size(),
                  ColorUtils.withAlpha(
                     icon.color(), Math.round(ColorUtils.alpha(icon.color()) * visibility)
                  )
               );
            }
         } finally {
            if (previousClip != null) {
               this.layout.disableScissor(graphics);
            }

            GuiTransform.pop();
         }
      }
   }

   private static Path getScalePath() {
      return Path.of(clientDirectory.getPath(), SCALE_CONFIG_FILENAME);
   }

   private void renderHeightPopup(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float popupVisibility = this.animateControl(this.stateAnimations, HEIGHT_POPUP_ANIMATION_KEY, this.heightPopupOpen ? 1.0F : 0.0F, 200);
      if (!(popupVisibility <= HEIGHT_POPUP_DRAW_THRESHOLD)) {
         float uiScale = this.uiScale;
         int popupAlphaByte = Math.round(alphaByte * popupVisibility);
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            0.0F,
            ColorUtils.argb(0, 0, 0, Math.round(popupAlphaByte * HEIGHT_POPUP_BACKDROP_ALPHA))
         );
         float popupWidth = Math.min(HEIGHT_POPUP_MAX_WIDTH * uiScale, width - HEIGHT_POPUP_SIDE_INSET * uiScale);
         float popupHeight = HEIGHT_POPUP_HEIGHT * uiScale;
         float popupX = x + width / 2.0F - popupWidth / 2.0F;
         float popupY = y + height / 2.0F - popupHeight / 2.0F;
         this.layout
            .getTheme()
            .drawPanel(
               popupX,
               popupY,
               popupWidth,
               popupHeight,
               HEIGHT_POPUP_RADIUS * uiScale,
               popupVisibility
            );
         this.hitboxes.put(HEIGHT_POPUP_RECORDED_HITBOX_KEY, new float[]{popupX, popupY, popupWidth, popupHeight});
         String targetLabel = this.heightPopupTarget != null
            ? this.heightPopupTarget.displayName()
            : (this.heightPopupGroup != null ? this.getTargetGroupLabel(this.heightPopupGroup, 0) : "");
         Fonts.SUS_MEDIUM
            .get(HEIGHT_POPUP_TITLE_FONT_SIZE * uiScale)
            .drawStringHorizontallyCentered(
               HEIGHT_POPUP_TITLE,
               popupX + popupWidth / 2.0F,
               popupY + HEIGHT_POPUP_TITLE_Y_OFFSET * uiScale,
               this.layout.white(popupAlphaByte)
            );
         float fontSize = HEIGHT_POPUP_TARGET_FONT_SIZE * uiScale;
         float labelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(targetLabel);
         float iconSize = this.heightPopupTarget != null ? HEIGHT_POPUP_TARGET_ICON_SIZE * uiScale : 0.0F;
         float iconGap = this.heightPopupTarget != null ? HEIGHT_POPUP_TARGET_ICON_GAP * uiScale : 0.0F;
         float contentX = popupX
            + popupWidth / 2.0F
            - (iconSize + iconGap + labelWidth) / 2.0F;
         float contentCenterY = popupY
            + HEIGHT_POPUP_TARGET_Y_OFFSET * uiScale
            + Fonts.SUS_MEDIUM.get(fontSize).fontSize() / 2.0F;
         if (this.heightPopupTarget != null) {
            this.queueIcon(
               this.heightPopupTarget.iconStack(),
               contentX,
               contentCenterY - iconSize / 2.0F,
               iconSize,
               ColorUtils.argb(255, 255, 255, popupAlphaByte)
            );
         }

         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               targetLabel,
               contentX + iconSize + iconGap,
               contentCenterY,
               this.layout.subduedTextColor(popupAlphaByte)
            );
         this.renderHeightInput(
            MIN_HEIGHT_LABEL,
            this.minHeight,
            popupX + MIN_HEIGHT_LEFT_PADDING * uiScale,
            popupY + MIN_HEIGHT_Y_OFFSET * uiScale,
            popupWidth - MIN_HEIGHT_SIDE_INSET * uiScale,
            mouseX,
            mouseY,
            popupAlphaByte,
            MIN_HEIGHT_CONTROL_KEY
         );
         this.renderHeightInput(
            MAX_HEIGHT_LABEL,
            this.maxHeight,
            popupX + MAX_HEIGHT_LEFT_PADDING * uiScale,
            popupY + MAX_HEIGHT_Y_OFFSET * uiScale,
            popupWidth - MAX_HEIGHT_SIDE_INSET * uiScale,
            mouseX,
            mouseY,
            popupAlphaByte,
            MAX_HEIGHT_CONTROL_KEY
         );
         float actionsY = popupY + popupHeight - HEIGHT_ACTION_BOTTOM_PADDING * uiScale;
         this.renderPopupAction(
            RESET_HEIGHT_LABEL,
            popupX + RESET_HEIGHT_X_PADDING * uiScale,
            actionsY,
            (popupWidth - RESET_HEIGHT_CENTER_GAP * uiScale) / 2.0F,
            mouseX,
            mouseY,
            popupAlphaByte,
            RESET_HEIGHT_CONTROL_KEY
         );
         this.renderPopupAction(
            DONE_HEIGHT_LABEL,
            popupX + popupWidth / 2.0F + 2.0F * uiScale,
            actionsY,
            (popupWidth - DONE_HEIGHT_CENTER_GAP * uiScale) / 2.0F,
            mouseX,
            mouseY,
            popupAlphaByte,
            DONE_HEIGHT_CONTROL_KEY
         );
      }
   }

   private void focusHeightInput(String key, int value) {
      this.focusedHeightControl = key;
      this.heightInputText = String.valueOf(value);
      this.heightSelectionAnchor = 0;
      this.heightCaret = this.heightInputText.length();
   }

   private float getVisibilityScale(float visibility) {
      return 1.0F + (1.0F - visibility) * VISIBILITY_SCALE_EXPANSION;
   }

   private float animateControl(Map<String, Animation> animations, String key, float target, int durationMillis) {
      Animation animation = animations.computeIfAbsent(
         key, animationCacheKey -> new Animation(Easing.SINE_IN_OUT, durationMillis)
      );
      animation.animateTo(target);
      return animation.getValue();
   }

   private void renderTargetEntry(
      sg.BaseFinderTarget target,
      BaseFinder module,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      String key
   ) {
      boolean enabled = module.isTargetSelected(target.id());
      boolean hovered = this.isInteractivePointInside(
         mouseX, mouseY, x, y, width, height
      );
      float hoverProgress = this.animateControl(this.hoverAnimations, key, hovered ? 1.0F : 0.0F, 190);
      float enabledProgress = this.animateControl(this.stateAnimations, key, enabled ? 1.0F : 0.0F, 240);
      this.hitboxes.put(key, new float[]{x, y, width, height});
      this.beginControlTransform(
         x + width / 2.0F,
         y + height / 2.0F,
         hoverProgress,
         key,
         width
      );

      try {
         this.renderTargetContents(
            target,
            x,
            y,
            width,
            height,
            mouseX,
            mouseY,
            alphaByte,
            hoverProgress,
            enabledProgress
         );
      } finally {
         this.endControlTransform();
      }
   }

   private void releaseMouse() {
      if (this.minecraft != null) {
         if (this.minecraft.mouseHandler.isMouseGrabbed()) {
            this.minecraft.mouseHandler.releaseMouse();
            KeyMapping.releaseAll();
         }
      }
   }

   private boolean isHitboxHovered(String key, Vector2f mouse) {
      float[] bounds = this.hitboxes.get(key);
      return bounds != null
         && this.layout
            .contains(
               mouse.x,
               mouse.y,
               bounds[0],
               bounds[1],
               bounds[2],
               bounds[3]
            );
   }

   private float[] clipHitbox(
      float x,
      float y,
      float width,
      float height,
      float clipTop,
      float clipBottom
   ) {
      float visibleTop = Math.max(y, clipTop);
      float visibleHeight = Math.min(y + height, clipBottom) - visibleTop;
      return visibleHeight > HITBOX_MIN_VISIBLE_HEIGHT
         ? new float[]{x, visibleTop, width, visibleHeight}
         : null;
   }

   public static Screen toggleScreen() {
      Minecraft client = Minecraft.getInstance();
      if (client.screen instanceof BaseFinderGui screen) {
         screen.onClose();
         return null;
      } else {
         return new BaseFinderGui();
      }
   }

   private void pressControl(String key) {
      this.controlPressedAtMillis.put(key, System.currentTimeMillis());
   }

   private BaseFinder getModule() {
      try {
         return BritvaClient.getInstance().getModules().get(BaseFinder.class);
      } catch (Throwable moduleFailure) {
         return null;
      }
   }

   private void updateScrollbarDrag(float mouseY, float trackY, float trackHeight, float thumbHeight) {
      float travel = trackHeight - thumbHeight;
      if (!(travel <= SCROLLBAR_MIN_THUMB_TRAVEL)) {
         float thumbOffset = Math.max(0.0F, Math.min(travel, mouseY - trackY - this.scrollbarDragOffset));
         this.targetScrollOffset = thumbOffset / travel * this.maxScrollOffset;
         this.scrollOffset = this.targetScrollOffset;
         this.saveScroll();
      }
   }

   private void renderTargets(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      float visibility
   ) {
      int alphaByte = Math.round(TARGETS_ALPHA_SCALE * visibility);
      if (alphaByte > 2) {
         BaseFinder module = this.getModule();
         if (module != null) {
            float uiScale = this.uiScale;
            float entryHeight = TARGET_ENTRY_HEIGHT * uiScale;
            float gap = TARGET_ENTRY_GAP * uiScale;
            float leftInset = 2.0F * uiScale;
            x += leftInset;
            float gridWidth = width
               - leftInset * 2.0F
               - (TARGET_GRID_SCROLLBAR_RESERVATION * uiScale + TARGET_GRID_SCROLLBAR_GAP * uiScale + TARGET_GRID_RIGHT_PADDING * uiScale);
            int columns = Math.max(
               1, (int)((gridWidth + gap) / (TARGET_MIN_COLUMN_WIDTH * uiScale + gap))
            );
            float entryWidth = (gridWidth - gap * (columns - 1))
               / columns;
            this.targetGroups.clear();
            this.cachedGroupTargets.clear();
            String query = this.searchText.trim();
            if (query.isEmpty()) {
               List<sg.BaseFinderTarget> selectedTargets = new ArrayList<>();

               for (String targetId : module.selectedTargetIds()) {
                  sg.BaseFinderTarget target = sg.BaseFinderTarget.byId(targetId);
                  if (target != null) {
                     selectedTargets.add(target);
                  }
               }

               if (!selectedTargets.isEmpty()) {
                  this.targetGroups.put(PICKED_GROUP_KEY, selectedTargets);
               }

               this.targetGroups.put(ALL_GROUP_KEY, sg.BaseFinderTarget.all());
            } else {
               this.targetGroups.put(FOUND_GROUP_KEY, sg.BaseFinderTarget.search(query, 120));
            }

            for (List<sg.BaseFinderTarget> groupTargets : this.targetGroups.values()) {
               this.cachedGroupTargets.addAll(groupTargets);
            }

            float contentY = y - this.scrollOffset;

            for (Entry<String, List<sg.BaseFinderTarget>> group : this.targetGroups.entrySet()) {
               contentY = this.renderTargetGroup(
                  this.getTargetGroupLabel(group.getKey(), group.getValue().size()),
                  group.getKey(),
                  group.getValue(),
                  module,
                  x,
                  contentY,
                  gridWidth,
                  entryWidth,
                  entryHeight,
                  gap,
                  columns,
                  y,
                  height,
                  mouseX,
                  mouseY,
                  alphaByte
               );
            }

            this.maxScrollOffset = Math.max(0.0F, contentY + this.scrollOffset - y - height);
            this.clampScroll();
            this.renderScrollbar(
               x + width - TARGET_SCROLLBAR_RIGHT_PADDING * uiScale - TARGET_SCROLLBAR_GAP * uiScale,
               y,
               height,
               alphaByte,
               mouseX,
               mouseY
            );
         }
      }
   }

   private boolean isInsideFilterMenu(float mouseX, float mouseY) {
      return this.filterMenuOpen
         && this.filterMenuBounds != null
         && this.layout
            .contains(
               mouseX,
               mouseY,
               this.filterMenuBounds[0],
               this.filterMenuBounds[1],
               this.filterMenuBounds[2],
               this.filterMenuBounds[3]
            );
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         failNotNullParameter(2);
      }

      this.layout.setScale(this.uiScale);
      this.visibilityAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      float visibility = this.visibilityAnimation.getValue();
      if (this.closing && visibility <= CLOSE_VISIBILITY_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(null);
         }
      } else {
         this.releaseMouse();
         this.updateTabTransition();
         this.updateScroll();
         this.layout.getTheme().updateMaterialStyle(visibility);
         float uiScale = this.uiScale;
         float panelWidth = PANEL_WIDTH * uiScale;
         float panelHeight = PANEL_HEIGHT * uiScale;
         float centerX = mc.getWindow().getScreenWidth() / CENTER_WIDTH_DIVISOR;
         float centerY = mc.getWindow().getScreenHeight() / CENTER_HEIGHT_DIVISOR;
         float panelX = Math.round(centerX - panelWidth / 2.0F);
         float panelY = Math.round(centerY - panelHeight / 2.0F);
         float visibilityScale = this.getVisibilityScale(visibility);
         Vector2f mouse = GuiTransform.scaleMouseAround(
            mouseX, mouseY, centerX, centerY, visibilityScale
         );
         this.icons.clear();
         this.popupIcons.clear();
         this.hitboxes.clear();
         if (this.opacityLayer.begin(visibility)) {
            GuiTransform.pushScale(centerX, centerY, visibilityScale);

            try {
               this.renderPanel(
                  graphics,
                  panelX,
                  panelY,
                  panelWidth,
                  panelHeight,
                  mouse.x,
                  mouse.y
               );
            } finally {
               GuiTransform.pop();
               this.opacityLayer.end();
            }
         }

         this.renderIcons(
            graphics, this.icons, visibility, centerX, centerY, visibilityScale
         );
         if (this.currentTab == BaseFinderGui.Tab.BASES && this.isFilterMenuVisible()) {
            this.renderPopup(
               graphics,
               visibility,
               centerX,
               centerY,
               visibilityScale,
               () -> this.renderFilterMenu(
                  graphics,
                  this.baseFilterPanelBounds[0],
                  this.baseFilterPanelBounds[1],
                  this.baseFilterPanelBounds[2],
                  this.baseFilterPanelBounds[3],
                  this.allBasesSnapshot,
                  mouse.x,
                  mouse.y,
                  Math.round(TARGETS_POPUP_ALPHA_SCALE * visibility)
               )
            );
         }

         if (this.isHeightPopupVisible()) {
            this.renderPopup(
               graphics,
               visibility,
               centerX,
               centerY,
               visibilityScale,
               () -> this.renderHeightPopup(
                  panelX,
                  panelY,
                  panelWidth,
                  panelHeight,
                  mouse.x,
                  mouse.y,
                  Math.round(BASES_POPUP_ALPHA_SCALE * visibility)
               )
            );
         }
      }
   }

   private void renderScrollbar(
      float x,
      float y,
      float height,
      int alphaByte,
      float mouseX,
      float mouseY
   ) {
      if (this.maxScrollOffset <= SCROLLBAR_MIN_SCROLL_RANGE) {
         this.scrollbarTrackBounds = null;
      } else {
         float uiScale = this.uiScale;
         float barWidth = SCROLLBAR_WIDTH * uiScale;
         float visibleFraction = height / (height + this.maxScrollOffset);
         float thumbHeight = Math.max(SCROLLBAR_MIN_THUMB_HEIGHT * uiScale, height * visibleFraction);
         float thumbY = y
            + (height - thumbHeight) * Math.min(1.0F, this.scrollOffset / this.maxScrollOffset);
         float hitX = x - SCROLLBAR_HIT_LEFT_PADDING * uiScale;
         float hitWidth = barWidth + SCROLLBAR_HIT_SIDE_INSET * uiScale;
         this.scrollbarTrackBounds = new float[]{hitX, y, hitWidth, height};
         this.scrollbarThumbBounds = new float[]{x, thumbY, barWidth, thumbHeight};
         boolean hovered = this.draggingScrollbar
            || this.layout
               .contains(
                  mouseX,
                  mouseY,
                  x - 1.0F * uiScale,
                  y,
                  barWidth + 2.0F * uiScale,
                  height
               );
         float hoverProgress = this.animateControl(this.hoverAnimations, SCROLLBAR_ANIMATION_KEY, hovered ? 1.0F : 0.0F, 140);
         float drawWidth = barWidth * (1.0F + SCROLLBAR_HOVER_WIDTH_FACTOR * hoverProgress);
         float drawX = x - (drawWidth - barWidth) / 2.0F;
         sg.ShaderGuiDrawing.Rounded.draw(
            drawX,
            y,
            drawWidth,
            height,
            drawWidth / 2.0F,
            ColorUtils.withAlpha(
               this.layout.getTheme().highlightSurface(alphaByte),
               Math.round(alphaByte * (SCROLLBAR_BASE_ALPHA + SCROLLBAR_HOVER_ALPHA * hoverProgress))
            )
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            drawX,
            thumbY,
            drawWidth,
            thumbHeight,
            drawWidth / 2.0F,
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), alphaByte)
         );
      }
   }

   @Override
   public void resize(@NotNull Minecraft client, int width, int height) {
      if (client == null) {
         failNotNullParameter(0);
      }

      this.resizing = true;
      super.resize(client, width, height);
      this.resizing = false;
      this.visibilityAnimation.snapTo(this.closing ? 0.0F : 1.0F);
   }

   private void endControlTransform() {
      GuiTransform.pop();
      this.controlScale = 1.0F;
   }

   private void renderHeightInput(
      String label,
      int value,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int alphaByte,
      String key
   ) {
      float uiScale = this.uiScale;
      float inputHeight = HEIGHT_INPUT_HEIGHT * uiScale;
      Fonts.SUS_MEDIUM
         .get(HEIGHT_INPUT_LABEL_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            label,
            x,
            y + inputHeight / 2.0F,
            this.layout.subduedTextColor(alphaByte)
         );
      float stepButtonWidth = HEIGHT_STEP_BUTTON_WIDTH * uiScale;
      float decrementX = x + HEIGHT_STEP_LEFT_OFFSET * uiScale;
      float incrementX = x + width - stepButtonWidth;
      this.renderHeightAction(
         HEIGHT_DECREMENT_LABEL,
         decrementX,
         y,
         stepButtonWidth,
         inputHeight,
         mouseX,
         mouseY,
         alphaByte,
         key + "-"
      );
      this.renderHeightAction(
         HEIGHT_INCREMENT_LABEL,
         incrementX,
         y,
         stepButtonWidth,
         inputHeight,
         mouseX,
         mouseY,
         alphaByte,
         key + "+"
      );
      float textBoxX = decrementX + stepButtonWidth + HEIGHT_TEXTBOX_LEFT_GAP * uiScale;
      float textBoxWidth = incrementX - HEIGHT_TEXTBOX_RIGHT_GAP * uiScale - textBoxX;
      boolean focused = this.focusedHeightControl.equals(key);
      sg.ShaderGuiDrawing.Rounded.draw(
         textBoxX,
         y,
         textBoxWidth,
         inputHeight,
         HEIGHT_INPUT_RADIUS * uiScale,
         this.layout.baseSurface(alphaByte)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         textBoxX,
         y,
         textBoxWidth,
         inputHeight,
         HEIGHT_INPUT_OUTLINE_RADIUS * uiScale,
         focused ? this.layout.getTheme().animatedPaletteColor(alphaByte) : this.layout.panelOutline(alphaByte),
         HEIGHT_INPUT_OUTLINE_THICKNESS * uiScale
      );
      float fontSize = HEIGHT_INPUT_FONT_SIZE * uiScale;
      String displayText = focused ? this.heightInputText : String.valueOf(value);
      float textWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(displayText);
      float textX = textBoxX + textBoxWidth / 2.0F - textWidth / 2.0F;
      float centerY = y + inputHeight / 2.0F;
      if (focused && this.heightCaret != this.heightSelectionAnchor) {
         int selectionStart = Math.min(this.heightCaret, this.heightSelectionAnchor);
         int selectionEnd = Math.max(this.heightCaret, this.heightSelectionAnchor);
         float selectionX = textX
            + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(displayText.substring(0, selectionStart));
         float selectionWidth = Fonts.SUS_MEDIUM
            .get(fontSize)
            .stringWidth(displayText.substring(selectionStart, selectionEnd));
         sg.ShaderGuiDrawing.Rounded.draw(
            selectionX - 1.0F * uiScale,
            y + 2.0F * uiScale,
            selectionWidth + 2.0F * uiScale,
            inputHeight - HEIGHT_SELECTION_HEIGHT_INSET * uiScale,
            1.0F * uiScale,
            ColorUtils.argb(65, 135, 245, Math.round(alphaByte * HEIGHT_SELECTION_ALPHA))
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            selectionX - 1.0F * uiScale,
            y + 2.0F * uiScale,
            selectionWidth + 2.0F * uiScale,
            inputHeight - HEIGHT_FOCUS_OUTLINE_HEIGHT_INSET * uiScale,
            1.0F * uiScale,
            ColorUtils.argb(65, 135, 245, Math.round(alphaByte * HEIGHT_FOCUS_OUTLINE_ALPHA)),
            HEIGHT_FOCUS_OUTLINE_THICKNESS * uiScale
         );
      }

      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(displayText, textX, centerY, this.layout.white(alphaByte));
      if (focused && System.currentTimeMillis() / HEIGHT_CARET_BLINK_MILLIS % HEIGHT_CARET_BLINK_PERIOD == 0L) {
         float caretX = textX
            + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(displayText.substring(0, this.heightCaret));
         sg.ShaderGuiDrawing.Rounded.draw(
            caretX,
            y + HEIGHT_CARET_Y_PADDING * uiScale,
            HEIGHT_CARET_WIDTH * uiScale,
            inputHeight - HEIGHT_CARET_HEIGHT_INSET * uiScale,
            0.0F,
            this.layout.white(alphaByte)
         );
      }

      this.hitboxes
         .put(
            key, new float[]{textBoxX, y, textBoxWidth, inputHeight}
         );
   }

   @Override
   public void renderMenuBackground(@NotNull GuiGraphics graphics) {
      if (graphics == null) {
         failNotNullParameter(1);
      }

      int alphaByte = Math.round(BACKDROP_MAX_ALPHA * this.visibilityAnimation.getValue());
      sg.ShaderGuiDrawing.Rounded.draw(BACKDROP_X_INSET, BACKDROP_Y_INSET, this.width + 2, this.height + 2, 0.0F, ColorUtils.argb(0, 0, 0, alphaByte));
   }

   private String animateLabel(String key, String label) {
      String currentLabel = this.animatedControlLabels.get(key);
      if (currentLabel == null) {
         this.animatedControlLabels.put(key, label);
         return label;
      }

      if (currentLabel.equals(label)) {
         return currentLabel;
      }

      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.labelUpdatedAtMillis.getOrDefault(key, 0L) < LABEL_ANIMATION_STEP_MILLIS) {
         return currentLabel;
      }

      this.labelUpdatedAtMillis.put(key, nowMillis);
      currentLabel = label.startsWith(currentLabel)
         ? label.substring(0, currentLabel.length() + 1)
         : currentLabel.substring(0, currentLabel.length() - 1);
      this.animatedControlLabels.put(key, currentLabel);
      return currentLabel;
   }

   private void updateTabTransition() {
      this.tabVisibilityAnimation.animateTo(this.switchingTab ? 0.0F : 1.0F);
      if (this.switchingTab && !(this.tabVisibilityAnimation.getValue() > TAB_TRANSITION_FINISH_THRESHOLD)) {
         this.saveScroll();
         this.currentTab = this.targetTab;
         rememberedTab = this.currentTab;
         this.switchingTab = false;
         this.tabVisibilityAnimation.snapTo(0.0F);
         this.closeFilterMenu();
         this.restoreScroll();
      }
   }

   private void renderHeader(
      float x, float y, float width, float mouseX, float mouseY
   ) {
      float uiScale = this.uiScale;
      float fontSize = HEADER_FONT_SIZE * uiScale;
      int alphaByte = 255;
      float titleY = y
         + HEADER_CENTERING_HEIGHT * uiScale / 2.0F
         - Fonts.SUS_MEDIUM.get(fontSize).fontSize() / 2.0F;
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawString(
            HEADER_ICON,
            x + HEADER_ICON_X_PADDING * uiScale,
            titleY,
            this.layout.getTheme().animatedPaletteColor(alphaByte)
         );
      float titleX = x
         + HEADER_TITLE_X_PADDING * uiScale
         + Fonts.ICONS_NEW.get(fontSize).stringWidth(HEADER_MEASURED_ICON)
         + HEADER_ICON_TITLE_GAP * uiScale;
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(HEADER_TITLE, titleX, titleY, this.layout.white(alphaByte));
      BaseFinder module = this.getModule();
      String displayText = this.searchText.isEmpty() ? SEARCH_PLACEHOLDER : this.searchText;
      float searchHeight = SEARCH_BOX_HEIGHT * uiScale;
      float searchX = x + SEARCH_LEFT_PADDING * uiScale + SEARCH_LEFT_OFFSET * uiScale;
      float searchRight = x
         + width
         - SEARCH_RIGHT_PADDING * uiScale
         - SEARCH_RESERVED_CLOSE_WIDTH * uiScale
         - SEARCH_CLOSE_GAP * uiScale;
      float searchWidth = Math.max(SEARCH_MIN_WIDTH * uiScale, searchRight - searchX);
      float searchY = y + SEARCH_HEADER_HEIGHT * uiScale / 2.0F - searchHeight / 2.0F;
      float focusProgress = this.animateControl(this.hoverAnimations, SEARCH_FOCUS_ANIMATION_KEY, this.isSearchFocused() ? 1.0F : 0.0F, 180);
      sg.ShaderGuiDrawing.Rounded.draw(
         searchX,
         searchY,
         searchWidth,
         searchHeight,
         searchHeight / 2.0F,
         this.layout.baseSurface(alphaByte)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         searchX,
         searchY,
         searchWidth,
         searchHeight,
         searchHeight / 2.0F,
         ColorUtils.lerp(
            this.layout.panelOutline(alphaByte),
            this.layout.getTheme().animatedPaletteColor(alphaByte),
            focusProgress
         ),
         SEARCH_OUTLINE_THICKNESS * uiScale
      );
      this.hitboxes.put(SEARCH_HITBOX_KEY, new float[]{searchX, searchY, searchWidth, searchHeight});
      boolean focused = this.isSearchFocused();
      float textX = searchX + SEARCH_CONTENT_X_PADDING * uiScale;
      Fonts.ICONS_NEW
         .get(SEARCH_ICON_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            SEARCH_ICON,
            textX,
            searchY + searchHeight / 2.0F,
            focused
               ? this.layout.getTheme().animatedPaletteColor(alphaByte)
               : this.layout.subduedTextColor(Math.round(alphaByte * SEARCH_ICON_UNFOCUSED_ALPHA))
         );
      textX += Fonts.ICONS_NEW.get(SEARCH_ICON_MEASURE_FONT_SIZE * uiScale).stringWidth(SEARCH_MEASURED_ICON) + SEARCH_ICON_TEXT_GAP * uiScale;
      int textColor = !focused
         ? this.layout.subduedTextColor(Math.round(alphaByte * SEARCH_TEXT_UNFOCUSED_ALPHA))
         : (this.searchText.isEmpty() ? this.layout.subduedTextColor(alphaByte) : this.layout.white(alphaByte));
      Fonts.SUS_MEDIUM
         .get(SEARCH_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            displayText,
            textX,
            searchY + searchHeight / 2.0F,
            textColor
         );
      if (this.searchSelectedAll && !this.searchText.isEmpty()) {
         float selectionWidth = Fonts.SUS_MEDIUM.get(SEARCH_SELECTION_MEASURE_FONT_SIZE * uiScale).stringWidth(this.searchText);
         sg.ShaderGuiDrawing.Rounded.draw(
            textX - 1.0F * uiScale,
            searchY + SEARCH_SELECTION_Y_PADDING * uiScale,
            selectionWidth + 2.0F * uiScale,
            searchHeight - SEARCH_SELECTION_HEIGHT_INSET * uiScale,
            2.0F * uiScale,
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), 60)
         );
      }

      if (this.isSearchFocused() && System.currentTimeMillis() / SEARCH_CARET_BLINK_MILLIS % SEARCH_CARET_BLINK_PERIOD == 0L) {
         float caretTextWidth = this.searchText.isEmpty()
            ? 0.0F
            : Fonts.SUS_MEDIUM.get(SEARCH_CARET_MEASURE_FONT_SIZE * uiScale).stringWidth(this.searchText);
         sg.ShaderGuiDrawing.Rounded.draw(
            textX + caretTextWidth + 1.0F * uiScale,
            searchY + SEARCH_CARET_Y_PADDING * uiScale,
            SEARCH_CARET_WIDTH * uiScale,
            searchHeight - SEARCH_CARET_HEIGHT_INSET * uiScale,
            0.0F,
            this.layout.getTheme().animatedPaletteColor(alphaByte)
         );
      }

      if (module != null) {
         String selectedText = module.selectedTargetCount() + " выбрано";
         float selectedTextWidth = Fonts.SUS_MEDIUM.get(SELECTED_COUNT_MEASURE_FONT_SIZE * uiScale).stringWidth(selectedText);
         Fonts.SUS_MEDIUM
            .get(SELECTED_COUNT_FONT_SIZE * uiScale)
            .drawStringVerticallyCentered(
               selectedText,
               searchX + searchWidth - SELECTED_COUNT_RIGHT_PADDING * uiScale - selectedTextWidth,
               searchY + searchHeight / 2.0F,
               this.layout.subduedTextColor(Math.round(alphaByte * (focused ? 1.0F : SELECTED_COUNT_UNFOCUSED_ALPHA)))
            );
      }

      float closeSize = CLOSE_BUTTON_SIZE * uiScale;
      float closeX = x + width - CLOSE_BUTTON_RIGHT_PADDING * uiScale - closeSize;
      float closeY = y + CLOSE_BUTTON_HEADER_HEIGHT * uiScale / 2.0F - closeSize / 2.0F;
      boolean closeHovered = this.isInteractivePointInside(
         mouseX,
         mouseY,
         closeX,
         closeY,
         closeSize,
         closeSize
      );
      this.closeHoverAnimation.animateTo(closeHovered ? 1.0F : 0.0F);
      int closeColor = ColorUtils.lerp(
         this.layout.subduedTextColor(alphaByte), this.layout.white(alphaByte), this.closeHoverAnimation.getValue()
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         closeX,
         closeY,
         closeSize,
         closeSize,
         CLOSE_BUTTON_RADIUS * uiScale,
         ColorUtils.argb(255, 255, 255, Math.round(CLOSE_HOVER_SURFACE_ALPHA * this.closeHoverAnimation.getValue()))
      );
      Fonts.ICONS_NEW
         .get(CLOSE_ICON_FONT_SIZE * uiScale)
         .drawStringCenteredBoth(
            CLOSE_ICON,
            closeX + closeSize / 2.0F,
            closeY + closeSize / 2.0F,
            closeColor
         );
      this.hitboxes.put(CLOSE_HITBOX_KEY, new float[]{closeX, closeY, closeSize, closeSize});
   }

   private void renderAnarchyHeader(
      String anarchy,
      int baseCount,
      float x,
      float y,
      float width,
      float height,
      int alphaByte
   ) {
      float uiScale = this.uiScale;
      String label = anarchy != null && !anarchy.isEmpty() ? "Анархия " + anarchy : UNKNOWN_ANARCHY_LABEL;
      float centerY = y + height / 2.0F;
      Fonts.SUS_MEDIUM
         .get(ANARCHY_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            label,
            x + 2.0F * uiScale,
            centerY,
            this.layout.getTheme().animatedPaletteColor(alphaByte)
         );
      float labelWidth = Fonts.SUS_MEDIUM.get(ANARCHY_LABEL_LEFT_PADDING * uiScale).stringWidth(label);
      float lineX = x
         + 2.0F * uiScale
         + labelWidth
         + ANARCHY_LABEL_LINE_GAP * uiScale;
      if (lineX < x + width) {
         sg.ShaderGuiDrawing.Rounded.draw(
            lineX,
            centerY - ANARCHY_LINE_ALPHA * uiScale,
            x + width - lineX,
            ANARCHY_LINE_THICKNESS * uiScale,
            0.0F,
            this.layout.panelOutline(alphaByte)
         );
      }
   }

   private static int clampHeight(int height) {
      return Math.max(-64, Math.min(320, height));
   }

   private void renderCenteredText(
      FontRenderer font,
      String text,
      float centerX,
      float centerY,
      int color
   ) {
      float ascent = font.visualTop(text);
      float descent = font.visualBottom(text);
      font.drawString(
         text,
         centerX - font.stringWidth(text) / 2.0F,
         centerY - (ascent + descent) / 2.0F,
         color
      );
   }

   @Override
   public boolean passesGameInput() {
      return false;
   }

   private void applyHeightRange() {
      BaseFinder module = this.getModule();
      if (module != null) {
         if (this.heightPopupTarget != null) {
            module.setHeightRange(this.heightPopupTarget, this.minHeight, this.maxHeight);
         } else if (this.heightPopupGroup != null) {
            for (sg.BaseFinderTarget target : this.targetGroups.getOrDefault(this.heightPopupGroup, List.of())) {
               module.setHeightRange(target, this.minHeight, this.maxHeight);
            }
         }
      }
   }

   private void saveScroll() {
      tabScrollOffsets.put(this.currentTab, this.targetScrollOffset);
   }

   private Vector2f toMenuMouse(double mouseX, double mouseY) {
      float centerX = mc.getWindow().getScreenWidth() / MOUSE_CENTER_WIDTH_DIVISOR;
      float centerY = mc.getWindow().getScreenHeight() / MOUSE_CENTER_HEIGHT_DIVISOR;
      return GuiTransform.scaleMouseAround(
         mouseX, mouseY, centerX, centerY, this.getVisibilityScale(this.visibilityAnimation.getValue())
      );
   }

   private boolean handleHeightKey(int keyCode, int modifiers) {
      if (this.focusedHeightControl.isEmpty()) {
         return false;
      }

      boolean controlDown = Screen.hasControlDown();
      boolean shiftDown = Screen.hasShiftDown();
      switch (keyCode) {
         case 256:
            this.focusedHeightControl = "";
            return true;
         case 257:
         case 335:
            this.commitHeightInput();
            return true;
         case 259:
            if (this.heightCaret != this.heightSelectionAnchor) {
               this.deleteSelectedHeightText();
            } else if (this.heightCaret > 0) {
               this.heightInputText = this.heightInputText.substring(0, this.heightCaret - 1) + this.heightInputText.substring(this.heightCaret);
               this.heightCaret--;
               this.heightSelectionAnchor = this.heightCaret;
            }

            return true;
         case 261:
            if (this.heightCaret != this.heightSelectionAnchor) {
               this.deleteSelectedHeightText();
            } else if (this.heightCaret < this.heightInputText.length()) {
               this.heightInputText = this.heightInputText.substring(0, this.heightCaret) + this.heightInputText.substring(this.heightCaret + 1);
            }

            return true;
         case 262:
            this.heightCaret = Math.min(this.heightInputText.length(), this.heightCaret + 1);
            if (!shiftDown) {
               this.heightSelectionAnchor = this.heightCaret;
            }

            return true;
         case 263:
            this.heightCaret = Math.max(0, this.heightCaret - 1);
            if (!shiftDown) {
               this.heightSelectionAnchor = this.heightCaret;
            }

            return true;
         case 268:
            this.heightCaret = 0;
            if (!shiftDown) {
               this.heightSelectionAnchor = 0;
            }

            return true;
         case 269:
            this.heightCaret = this.heightInputText.length();
            if (!shiftDown) {
               this.heightSelectionAnchor = this.heightCaret;
            }

            return true;
         default:
            if (!controlDown) {
               return true;
            } else {
               switch (keyCode) {
                  case 65:
                     this.heightSelectionAnchor = 0;
                     this.heightCaret = this.heightInputText.length();
                     break;
                  case 67:
                     this.copySelectedHeightText();
                     break;
                  case 86:
                     if (this.minecraft != null) {
                        this.insertHeightText(this.minecraft.keyboardHandler.getClipboard());
                     }
                     break;
                  case 88:
                     this.copySelectedHeightText();
                     this.deleteSelectedHeightText();
               }

               return true;
            }
      }
   }

   private void sortBases(List<sg.BaseFinderBaseStore.Base> bases) {
      switch (baseSort) {
         case SCORE:
            bases.sort(Comparator.comparingInt(sg.BaseFinderBaseStore.Base::score).reversed());
            break;
         case DISTANCE:
            if (mc.player == null) {
               return;
            }

            double playerX = mc.player.getX();
            double playerZ = mc.player.getZ();
            bases.sort(Comparator.comparingDouble(base -> {
               BlockPos position = base.center();
               double deltaX = position.getX() - playerX;
               double deltaZ = position.getZ() - playerZ;
               return deltaX * deltaX + deltaZ * deltaZ;
            }));
            break;
         case RECENT:
            bases.sort(Comparator.comparingLong(sg.BaseFinderBaseStore.Base::updatedAtMillis).reversed());
      }
   }

   private void switchTab(BaseFinderGui.Tab tab) {
      if (this.currentTab != tab && !this.switchingTab) {
         this.targetTab = tab;
         this.switchingTab = true;
      }
   }

   private void insertHeightText(String text) {
      if (text != null && !text.isEmpty()) {
         StringBuilder filtered = new StringBuilder();

         for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character >= '0' && character <= '9') {
               filtered.append(character);
            } else if (character == '-' && filtered.length() == 0 && Math.min(this.heightCaret, this.heightSelectionAnchor) == 0) {
               filtered.append(character);
            }
         }

         if (filtered.length() != 0) {
            this.deleteSelectedHeightText();
            this.heightInputText = this.heightInputText.substring(0, this.heightCaret) + filtered + this.heightInputText.substring(this.heightCaret);
            if (this.heightInputText.length() > 5) {
               this.heightInputText = this.heightInputText.substring(0, 5);
            }

            this.heightCaret = Math.min(this.heightInputText.length(), this.heightCaret + filtered.length());
            this.heightSelectionAnchor = this.heightCaret;
         }
      }
   }

   @Override
   protected void init() {
      super.init();
      if (this.resizing) {
         this.visibilityAnimation.snapTo(this.closing ? 0.0F : 1.0F);
      } else {
         this.closing = false;
         this.visibilityAnimation.snapTo(0.0F);
      }
   }

   public static float loadScale() {
      try {
         Path path = getScalePath();
         return !Files.exists(path)
            ? 1.0F
            : clampUiScale(Float.parseFloat(Files.readString(path).trim().split(SCALE_TOKEN_SEPARATOR)[0]));
      } catch (Exception loadFailure) {
         return 1.0F;
      }
   }

   public static boolean isCurrentInputFocused() {
      Minecraft client = Minecraft.getInstance();
      return client.screen instanceof BaseFinderGui screen
         && (!screen.focusedHeightControl.isEmpty() || screen.isSearchFocused());
   }

   private boolean handleHeightChar(char character) {
      if (this.focusedHeightControl.isEmpty()) {
         return false;
      }

      boolean digit = character >= '0' && character <= '9';
      boolean leadingMinus = character == '-' && Math.min(this.heightCaret, this.heightSelectionAnchor) == 0;
      if (!digit && !leadingMinus) {
         return true;
      }

      this.insertHeightText(String.valueOf(character));
      return true;
   }

   private void openHeightPopup(sg.BaseFinderTarget target, String groupKey) {
      BaseFinder module = this.getModule();
      if (module != null) {
         this.heightPopupTarget = target;
         this.heightPopupGroup = groupKey;
         this.heightPopupOpen = true;
         this.focusedHeightControl = "";
         int[] heightRange = null;
         if (target != null && module.hasCustomHeightRange(target)) {
            heightRange = module.heightRangeForTarget(target);
         } else if (groupKey != null) {
            for (sg.BaseFinderTarget groupTarget : this.targetGroups.getOrDefault(groupKey, List.of())) {
               if (module.hasCustomHeightRange(groupTarget)) {
                  heightRange = module.heightRangeForTarget(groupTarget);
                  break;
               }
            }
         }

         if (heightRange == null) {
            heightRange = BaseFinder.defaultHeightRange();
         }

         this.minHeight = heightRange[0];
         this.maxHeight = heightRange[1];
      }
   }

   private void renderNoFilterResults(
      float x, float y, float width, float height, int alphaByte
   ) {
      float uiScale = this.uiScale;
      float centerX = x + width / 2.0F;
      float centerY = y + height / 2.0F;
      Fonts.ICONS_NEW
         .get(NO_FILTER_RESULTS_ICON_FONT_SIZE * uiScale)
         .drawStringCenteredBoth(NO_FILTER_RESULTS_ICON, centerX, centerY - NO_FILTER_RESULTS_ICON_Y_OFFSET * uiScale, this.layout.subduedTextColor(alphaByte));
      Fonts.SUS_MEDIUM
         .get(NO_FILTER_RESULTS_TITLE_FONT_SIZE * uiScale)
         .drawStringHorizontallyCentered(NO_FILTER_RESULTS_TITLE, centerX, centerY, this.layout.white(alphaByte));
      Fonts.SUS_MEDIUM
         .get(NO_FILTER_RESULTS_HINT_FONT_SIZE * uiScale)
         .drawStringHorizontallyCentered(
            NO_FILTER_RESULTS_HINT, centerX, centerY + NO_FILTER_RESULTS_HINT_Y_OFFSET * uiScale, this.layout.subduedTextColor(alphaByte)
         );
   }

   private void renderFilterMenu(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      List<sg.BaseFinderBaseStore.Base> bases,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float visibility = this.animateControl(this.stateAnimations, FILTER_MENU_ANIMATION_KEY, this.filterMenuOpen ? 1.0F : 0.0F, 200);
      if (!(visibility <= FILTER_MENU_DRAW_THRESHOLD)) {
         float uiScale = this.uiScale;
         List<sg.BaseFinderTarget> targets = new ArrayList<>();
         Set<sg.BaseFinderTarget> distinctTargets = new LinkedHashSet<>();

         for (sg.BaseFinderBaseStore.Base base : bases) {
            distinctTargets.addAll(base.blockCounts().keySet());
         }

         targets.addAll(distinctTargets);
         targets.sort(Comparator.comparing(sg.BaseFinderTarget::displayName));
         this.filterTargets = targets;
         float panelWidth = Math.min(FILTER_MENU_MAX_WIDTH * uiScale, width);
         float rowCount = targets.size() + 3;
         float contentHeight = rowCount * FILTER_MENU_ROW_HEIGHT * uiScale + FILTER_MENU_CONTENT_PADDING * uiScale;
         float panelHeight = Math.min(contentHeight, height - FILTER_MENU_HEIGHT_INSET * uiScale)
            * visibility;
         float panelX = x + width - panelWidth;
         float panelY = y + FILTER_MENU_Y_OFFSET * uiScale;
         int panelAlphaByte = Math.round(alphaByte * visibility);
         this.layout
            .getTheme()
            .drawPanel(
               panelX,
               panelY,
               panelWidth,
               panelHeight,
               FILTER_MENU_RADIUS * uiScale,
               visibility
            );
         this.hitboxes
            .put(FILTER_MENU_HITBOX_KEY, new float[]{panelX, panelY, panelWidth, panelHeight});
         this.filterMenuBounds = new float[]{
            panelX, panelY, panelWidth, panelHeight
         };
         if (!(panelHeight < FILTER_MENU_MIN_HEIGHT * uiScale)) {
            this.maxFilterScrollOffset = Math.max(0.0F, contentHeight - panelHeight);
            this.targetFilterScrollOffset = Math.max(0.0F, Math.min(this.maxFilterScrollOffset, this.targetFilterScrollOffset));
            this.filterScrollOffset = Math.max(0.0F, Math.min(this.maxFilterScrollOffset, this.filterScrollOffset));
            this.filterScrollOffset = this.filterScrollOffset + (this.targetFilterScrollOffset - this.filterScrollOffset) * FILTER_MENU_SCROLL_SMOOTHING;
            float[] previousClip = this.activeClip;
            this.activeClip = new float[]{
               panelX, panelY, panelWidth, panelHeight
            };
            this.layout
               .enableScissor(
                  graphics,
                  panelX,
                  panelY,
                  panelWidth,
                  panelHeight
               );

            try {
               float entryY = panelY + FILTER_MENU_TOP_PADDING * uiScale - this.filterScrollOffset;
               float clipTop = panelY;
               float clipBottom = panelY + panelHeight;
               this.renderFilterEntry(
                  SHOW_ALL_LABEL,
                  null,
                  showAllBases,
                  panelX + SHOW_ALL_X_PADDING * uiScale,
                  entryY,
                  panelWidth - SHOW_ALL_SIDE_INSET * uiScale,
                  SHOW_ALL_HEIGHT * uiScale,
                  mouseX,
                  mouseY,
                  panelAlphaByte,
                  SHOW_ALL_KEY,
                  clipTop,
                  clipBottom
               );
               entryY += SHOW_ALL_ROW_ADVANCE * uiScale;

               for (sg.BaseFinderTarget target : targets) {
                  this.renderFilterEntry(
                     target.displayName(),
                     target,
                     !showAllBases && selectedBaseTargets.contains(target),
                     panelX + TARGET_FILTER_X_PADDING * uiScale,
                     entryY,
                     panelWidth - TARGET_FILTER_SIDE_INSET * uiScale,
                     TARGET_FILTER_HEIGHT * uiScale,
                     mouseX,
                     mouseY,
                     panelAlphaByte,
                     "f" + target.id(),
                     clipTop,
                     clipBottom
                  );
                  entryY += TARGET_FILTER_ROW_ADVANCE * uiScale;
               }

               entryY += FILTER_ACTION_GAP * uiScale;
               sg.ShaderGuiDrawing.Rounded.draw(
                  panelX + FILTER_SEPARATOR_X_PADDING * uiScale,
                  entryY,
                  panelWidth - FILTER_SEPARATOR_SIDE_INSET * uiScale,
                  FILTER_SEPARATOR_THICKNESS * uiScale,
                  0.0F,
                  this.layout.panelOutline(panelAlphaByte)
               );
               entryY += ROUTE_ACTION_GAP * uiScale;
               boolean routeConfirming = System.currentTimeMillis() < this.routeConfirmUntilMillis;
               String routeLabel = this.animateLabel(ROUTE_LABEL_ANIMATION_KEY, routeConfirming ? ROUTE_CONFIRM_LABEL : ROUTE_RESET_LABEL);
               float routeWidth = panelWidth - ROUTE_SIDE_INSET * uiScale;
               float[] routeBounds = this.clipHitbox(
                  panelX + ROUTE_X_PADDING * uiScale,
                  entryY,
                  routeWidth,
                  ROUTE_HEIGHT * uiScale,
                  clipTop,
                  clipBottom
               );
               boolean routeHovered = routeBounds != null
                  && this.isInteractivePointInside(
                     mouseX,
                     mouseY,
                     routeBounds[0],
                     routeBounds[1],
                     routeBounds[2],
                     routeBounds[3]
                  );
               float routeHover = this.animateControl(this.hoverAnimations, ROUTE_HOVER_ANIMATION_KEY, routeHovered ? 1.0F : 0.0F, 140);
               int routeColor = this.layout.getTheme().animatedPaletteColor(panelAlphaByte);
               if (routeConfirming || routeHover > ROUTE_HOVER_DRAW_THRESHOLD) {
                  sg.ShaderGuiDrawing.Rounded.draw(
                     panelX + ROUTE_SURFACE_X_PADDING * uiScale,
                     entryY,
                     routeWidth,
                     ROUTE_SURFACE_HEIGHT * uiScale,
                     ROUTE_SURFACE_RADIUS * uiScale,
                     ColorUtils.withAlpha(
                        routeColor,
                        Math.round(panelAlphaByte * (routeConfirming ? ROUTE_CONFIRM_SURFACE_ALPHA : ROUTE_HOVER_SURFACE_ALPHA * routeHover))
                     )
                  );
                  sg.ShaderGuiDrawing.RoundedOutline.draw(
                     panelX + ROUTE_OUTLINE_X_PADDING * uiScale,
                     entryY,
                     routeWidth,
                     ROUTE_OUTLINE_HEIGHT * uiScale,
                     ROUTE_OUTLINE_RADIUS * uiScale,
                     ColorUtils.withAlpha(
                        routeColor,
                        Math.round(panelAlphaByte * (routeConfirming ? ROUTE_CONFIRM_OUTLINE_ALPHA : ROUTE_HOVER_OUTLINE_ALPHA * routeHover))
                     ),
                     ROUTE_OUTLINE_THICKNESS * uiScale
                  );
               }

               Fonts.SUS_MEDIUM
                  .get(ROUTE_FONT_SIZE * uiScale)
                  .drawStringVerticallyCentered(
                     routeLabel,
                     panelX + ROUTE_TEXT_X_PADDING * uiScale,
                     entryY + ROUTE_TEXT_CENTER_HEIGHT * uiScale / 2.0F,
                     routeConfirming
                        ? routeColor
                        : ColorUtils.lerp(this.layout.subduedTextColor(panelAlphaByte), routeColor, routeHover)
                  );
               if (routeBounds != null) {
                  this.hitboxes.put(ROUTE_HITBOX_KEY, routeBounds);
               } else {
                  this.hitboxes.remove(ROUTE_REMOVED_HITBOX_KEY);
               }

               entryY += ROUTE_ROW_ADVANCE * uiScale;
               boolean wipeConfirming = System.currentTimeMillis() < this.wipeConfirmUntilMillis;
               String wipeLabel = this.animateLabel(WIPE_LABEL_ANIMATION_KEY, wipeConfirming ? WIPE_CONFIRM_LABEL : WIPE_ALL_LABEL);
               float wipeWidth = panelWidth - WIPE_SIDE_INSET * uiScale;
               float[] wipeBounds = this.clipHitbox(
                  panelX + WIPE_X_PADDING * uiScale,
                  entryY,
                  wipeWidth,
                  WIPE_HEIGHT * uiScale,
                  clipTop,
                  clipBottom
               );
               boolean wipeHovered = wipeBounds != null
                  && this.isInteractivePointInside(
                     mouseX,
                     mouseY,
                     wipeBounds[0],
                     wipeBounds[1],
                     wipeBounds[2],
                     wipeBounds[3]
                  );
               float wipeHover = this.animateControl(this.hoverAnimations, WIPE_HOVER_ANIMATION_KEY, wipeHovered ? 1.0F : 0.0F, 140);
               int wipeColor = ColorUtils.argb(235, 80, 80, panelAlphaByte);
               if (wipeConfirming || wipeHover > WIPE_HOVER_DRAW_THRESHOLD) {
                  sg.ShaderGuiDrawing.Rounded.draw(
                     panelX + WIPE_SURFACE_X_PADDING * uiScale,
                     entryY,
                     wipeWidth,
                     WIPE_SURFACE_HEIGHT * uiScale,
                     WIPE_SURFACE_RADIUS * uiScale,
                     ColorUtils.argb(
                        235, 80, 80, Math.round(panelAlphaByte * (wipeConfirming ? WIPE_CONFIRM_SURFACE_ALPHA : WIPE_HOVER_SURFACE_ALPHA * wipeHover))
                     )
                  );
                  sg.ShaderGuiDrawing.RoundedOutline.draw(
                     panelX + WIPE_OUTLINE_X_PADDING * uiScale,
                     entryY,
                     wipeWidth,
                     WIPE_OUTLINE_HEIGHT * uiScale,
                     WIPE_OUTLINE_RADIUS * uiScale,
                     ColorUtils.argb(
                        235, 80, 80, Math.round(panelAlphaByte * (wipeConfirming ? WIPE_CONFIRM_OUTLINE_ALPHA : WIPE_HOVER_OUTLINE_ALPHA * wipeHover))
                     ),
                     WIPE_OUTLINE_THICKNESS * uiScale
                  );
               }

               Fonts.SUS_MEDIUM
                  .get(WIPE_FONT_SIZE * uiScale)
                  .drawStringVerticallyCentered(
                     wipeLabel,
                     panelX + WIPE_TEXT_X_PADDING * uiScale,
                     entryY + WIPE_TEXT_CENTER_HEIGHT * uiScale / 2.0F,
                     wipeConfirming
                        ? wipeColor
                        : ColorUtils.lerp(this.layout.subduedTextColor(panelAlphaByte), wipeColor, wipeHover)
                  );
               if (wipeBounds != null) {
                  this.hitboxes.put(WIPE_HITBOX_KEY, wipeBounds);
               } else {
                  this.hitboxes.remove(WIPE_REMOVED_HITBOX_KEY);
               }
            } finally {
               this.layout.disableScissor(graphics);
               this.activeClip = previousClip;
            }
         }
      }
   }

   private String getTargetGroupLabel(String key, int targetCount) {
      return switch (key) {
         case PICKED_GROUP_LABEL_KEY -> PICKED_GROUP_LABEL;
         case FOUND_GROUP_LABEL_KEY -> targetCount == 0 ? EMPTY_FOUND_GROUP_LABEL : FOUND_GROUP_LABEL;
         default -> ALL_GROUP_LABEL;
      };
   }

   private void renderTargetContents(
      sg.BaseFinderTarget target,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      float hoverProgress,
      float enabledProgress
   ) {
      float uiScale = this.uiScale;
      int themeColor = this.layout.getTheme().animatedPaletteColor(alphaByte);
      int fillColor = ColorUtils.lerp(
         this.layout.baseSurface(alphaByte), this.layout.getTheme().hoverSurface(alphaByte), hoverProgress
      );
      fillColor = ColorUtils.lerp(
         fillColor, ColorUtils.withAlpha(themeColor, Math.round(alphaByte * TARGET_ROW_ENABLED_SURFACE_ALPHA)), enabledProgress
      );
      int outlineColor = ColorUtils.lerp(
         this.layout.panelOutline(alphaByte), themeColor, enabledProgress * TARGET_ROW_ENABLED_OUTLINE_WEIGHT
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         TARGET_ROW_RADIUS * uiScale,
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         TARGET_ROW_OUTLINE_RADIUS * uiScale,
         outlineColor,
         TARGET_ROW_OUTLINE_THICKNESS * uiScale
      );
      float iconSize = TARGET_ROW_ICON_SIZE * uiScale;
      this.queueIcon(
         target.iconStack(),
         x + TARGET_ROW_ICON_X_PADDING * uiScale,
         y + height / 2.0F - iconSize / 2.0F,
         iconSize,
         ColorUtils.argb(255, 255, 255, Math.round(alphaByte * (TARGET_ICON_BASE_ALPHA + TARGET_ICON_INTERACTIVE_ALPHA * Math.max(enabledProgress, hoverProgress))))
      );
      int textColor = ColorUtils.lerp(
         this.layout.subduedTextColor(alphaByte),
         this.layout.white(alphaByte),
         Math.max(enabledProgress, hoverProgress)
      );
      float textX = x
         + TARGET_TEXT_ICON_X_PADDING * uiScale
         + iconSize
         + TARGET_TEXT_ICON_GAP * uiScale;
      BaseFinder module = this.getModule();
      if (module == null) {
         Fonts.SUS_MEDIUM
            .get(TARGET_MEASURE_FONT_SIZE * uiScale)
            .drawStringVerticallyCentered(
               target.displayName(),
               textX,
               y + height / 2.0F,
               textColor
            );
      } else {
         int[] heightRange = module.heightRangeForTarget(target);
         boolean customHeight = module.hasCustomHeightRange(target);
         Fonts.SUS_MEDIUM
            .get(TARGET_FONT_SIZE * uiScale)
            .drawString(
               target.displayName(),
               textX,
               y + TARGET_LABEL_Y_PADDING * uiScale,
               textColor
            );
         Fonts.SUS_MEDIUM
            .get(TARGET_HEIGHT_FONT_SIZE * uiScale)
            .drawString(
               "от " + heightRange[0] + " до " + heightRange[1],
               textX,
               y + height - TARGET_HEIGHT_Y_PADDING * uiScale,
               customHeight
                  ? this.layout.getTheme().animatedPaletteColor(alphaByte)
                  : this.layout.subduedTextColor(alphaByte)
            );
      }

      float toggleSize = TARGET_TOGGLE_SIZE * uiScale;
      float toggleX = x + width - TARGET_TOGGLE_RIGHT_PADDING * uiScale - toggleSize;
      float toggleY = y + height / 2.0F - toggleSize / 2.0F;
      sg.ShaderGuiDrawing.Rounded.draw(
         toggleX,
         toggleY,
         toggleSize,
         toggleSize,
         TARGET_TOGGLE_KNOB_INSET * uiScale,
         ColorUtils.lerp(this.layout.getTheme().highlightSurface(alphaByte), themeColor, enabledProgress)
      );
      if (enabledProgress > TARGET_ENABLED_ICON_THRESHOLD) {
         Fonts.ICONS_NEW
            .get(TARGET_CHECK_ICON_FONT_SIZE * uiScale)
            .drawStringCenteredBoth(
               TARGET_CHECK_ICON,
               toggleX + toggleSize / 2.0F,
               toggleY + toggleSize / 2.0F,
               ColorUtils.argb(12, 12, 12, Math.round(alphaByte * enabledProgress))
            );
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      this.layout.setScale(this.uiScale);
      if (this.closing) {
         return false;
      }

      Vector2f mouse = this.toMenuMouse(mouseX, mouseY);
      if (this.handleHeightPopupClick(mouse, button)) {
         return true;
      }

      if (button == 0 && this.isHitboxHovered(CLICK_CLOSE_KEY, mouse)) {
         this.onClose();
         return true;
      }

      if (button == 0 && this.isHitboxHovered(CLICK_SEARCH_KEY, mouse)) {
         this.searchFocused = true;
         this.searchSelectedAll = false;
         if (this.currentTab != BaseFinderGui.Tab.SETTINGS) {
            this.switchTab(BaseFinderGui.Tab.SETTINGS);
         }

         return true;
      } else {
         if (button == 0) {
            this.searchFocused = false;
            this.searchSelectedAll = false;
         }

         if (button == 0 && this.startScrollbarDrag(mouse.x, mouse.y)) {
            return true;
         }

         for (BaseFinderGui.Tab tab : BaseFinderGui.Tab.values()) {
            if (button == 0 && this.isHitboxHovered("tab" + tab.name(), mouse)) {
               this.pressControl("tab" + tab.name());
               this.switchTab(tab);
               return true;
            }
         }

         if (button == 0 && this.filterMenuOpen) {
            if (this.isHitboxHovered(CLICK_RESET_ROUTE_KEY, mouse)) {
               if (System.currentTimeMillis() < this.routeConfirmUntilMillis) {
                  this.routeConfirmUntilMillis = 0L;
                  BaseFinder module = this.getModule();
                  if (module != null) {
                     module.resetRoute();
                  }
               } else {
                  this.routeConfirmUntilMillis = System.currentTimeMillis() + ROUTE_CONFIRM_MILLIS;
               }

               return true;
            }

            if (this.isHitboxHovered(CLICK_WIPE_KEY, mouse)) {
               if (System.currentTimeMillis() < this.wipeConfirmUntilMillis) {
                  sg.BaseFinderBaseStore.clear();
                  this.wipeConfirmUntilMillis = 0L;
                  ClientChat.send(BASES_WIPED_MESSAGE);
               } else {
                  this.wipeConfirmUntilMillis = System.currentTimeMillis() + WIPE_CONFIRM_MILLIS;
               }

               return true;
            }

            if (this.isHitboxHovered(CLICK_SHOW_ALL_KEY, mouse)) {
               showAllBases = true;
               selectedBaseTargets.clear();
               return true;
            }

            for (sg.BaseFinderTarget target : this.filterTargets) {
               if (this.isHitboxHovered("f" + target.id(), mouse)) {
                  showAllBases = false;
                  if (!selectedBaseTargets.remove(target)) {
                     selectedBaseTargets.add(target);
                  }

                  if (selectedBaseTargets.isEmpty()) {
                     showAllBases = true;
                  }

                  return true;
               }
            }

            if (!this.isHitboxHovered(CLICK_FILTER_MENU_KEY, mouse) && !this.isHitboxHovered(FILTER_DISMISS_BUTTON_KEY, mouse)) {
               this.closeFilterMenu();
               return true;
            }
         }

         if (this.currentTab == BaseFinderGui.Tab.BASES && button == 0) {
            if (this.isHitboxHovered(CLICK_FILTER_BUTTON_KEY, mouse)) {
               if (this.filterMenuOpen) {
                  this.closeFilterMenu();
               } else {
                  this.filterMenuOpen = true;
               }

               this.filterScrollOffset = 0.0F;
               this.targetFilterScrollOffset = 0.0F;
               return true;
            }

            for (BaseFinderGui.Sort clickedSortChoice : BaseFinderGui.Sort.values()) {
               if (this.isHitboxHovered("sort" + clickedSortChoice.name(), mouse)) {
                  baseSort = clickedSortChoice;
                  return true;
               }
            }
         }

         if (this.currentTab == BaseFinderGui.Tab.BASES && button == 0) {
            if (this.isHitboxHovered(CLICK_EMPTY_KEY, mouse)) {
               this.pressControl(PRESS_EMPTY_KEY);
               return true;
            }

            List<sg.BaseFinderBaseStore.Base> bases = this.displayedBases;

            for (int baseIndex = 0; baseIndex < bases.size(); baseIndex++) {
               if (this.isHitboxHovered("base" + baseIndex + "del", mouse)) {
                  sg.BaseFinderBaseStore.remove(bases.get(baseIndex));
                  return true;
               }

               if (this.isHitboxHovered("base" + baseIndex, mouse)) {
                  this.pressControl("base" + baseIndex);
                  BlockPos position = bases.get(baseIndex).center();
                  String coordinates = position.getX()
                     + " "
                     + position.getY()
                     + " "
                     + position.getZ();
                  if (this.minecraft != null) {
                     this.minecraft.keyboardHandler.setClipboard(coordinates);
                  }

                  ClientChat.send("§7[BaseFinder] Координаты скопированы: §f" + coordinates);
                  return true;
               }
            }
         }

         if (this.currentTab == BaseFinderGui.Tab.SETTINGS && button == 1) {
            for (Entry<String, List<sg.BaseFinderTarget>> group : this.targetGroups.entrySet()) {
               for (sg.BaseFinderTarget target : group.getValue()) {
                  if (this.isHitboxHovered(group.getKey() + ":" + target.id(), mouse)) {
                     this.openHeightPopup(target, null);
                     return true;
                  }
               }
            }
         }

         if (this.currentTab == BaseFinderGui.Tab.SETTINGS && button == 0) {
            BaseFinder module = this.getModule();
            if (module != null) {
               for (Entry<String, List<sg.BaseFinderTarget>> group : this.targetGroups.entrySet()) {
                  if (this.isHitboxHovered("h" + group.getKey(), mouse)) {
                     this.openHeightPopup(null, group.getKey());
                     return true;
                  }

                  if (this.isHitboxHovered("all" + group.getKey(), mouse)) {
                     boolean allEnabled = true;

                     for (sg.BaseFinderTarget target : group.getValue()) {
                        if (!module.isTargetSelected(target.id())) {
                           allEnabled = false;
                        }
                     }

                     for (sg.BaseFinderTarget target : group.getValue()) {
                        if (module.isTargetSelected(target.id()) == allEnabled) {
                           module.toggleTarget(target.id());
                        }
                     }

                     return true;
                  }
               }

               for (Entry<String, List<sg.BaseFinderTarget>> group : this.targetGroups.entrySet()) {
                  for (sg.BaseFinderTarget target : group.getValue()) {
                     String key = group.getKey() + ":" + target.id();
                     if (this.isHitboxHovered(key, mouse)) {
                        this.pressControl(key);
                        module.toggleTarget(target.id());
                        return true;
                     }
                  }
               }
            }
         }

         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   private void restoreScroll() {
      float scrollOffset = tabScrollOffsets.getOrDefault(this.currentTab, 0.0F);
      this.scrollOffset = scrollOffset;
      this.targetScrollOffset = scrollOffset;
   }

   private void clearAnimatedLabels(String... keys) {
      for (String key : keys) {
         this.animatedControlLabels.remove(key);
         this.labelUpdatedAtMillis.remove(key);
      }
   }

   private boolean startScrollbarDrag(float mouseX, float mouseY) {
      if (this.scrollbarTrackBounds != null && !(this.maxScrollOffset <= SCROLLBAR_DRAG_MIN_SCROLL_RANGE)) {
         if (!this.layout
            .contains(
               mouseX,
               mouseY,
               this.scrollbarTrackBounds[0],
               this.scrollbarTrackBounds[1],
               this.scrollbarTrackBounds[2],
               this.scrollbarTrackBounds[3]
            )) {
            return false;
         }

         float trackY = this.scrollbarTrackBounds[1];
         float trackHeight = this.scrollbarTrackBounds[3];
         float thumbY = this.scrollbarThumbBounds[1];
         float thumbHeight = this.scrollbarThumbBounds[3];
         if (mouseY >= thumbY && mouseY <= thumbY + thumbHeight) {
            this.scrollbarDragOffset = mouseY - thumbY;
         } else {
            this.scrollbarDragOffset = thumbHeight / 2.0F;
            this.updateScrollbarDrag(mouseY, trackY, trackHeight, thumbHeight);
         }

         this.draggingScrollbar = true;
         return true;
      } else {
         return false;
      }
   }

   private void renderPanel(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY
   ) {
      float uiScale = this.uiScale;
      this.layout.getTheme().drawPanel(x, y, width, height, 1.0F);
      this.layout.getTheme().drawSecondaryPanel(x, y, width, PANEL_HEADER_HEIGHT * uiScale, 1.0F);
      this.renderHeader(x, y, width, mouseX, mouseY);
      this.renderTabs(graphics, x, y, width, mouseX, mouseY);
      float contentTop = y
         + CONTENT_HEADER_HEIGHT * uiScale
         + CONTENT_TOP_PADDING * uiScale
         + TABS_RESERVED_HEIGHT * uiScale
         + CONTENT_BOTTOM_PADDING * uiScale;
      float contentBottom = y + height - CONTENT_FOOTER_PADDING * uiScale - FOOTER_HEIGHT * uiScale;
      float contentX = x + CONTENT_LEFT_PADDING * uiScale;
      float contentWidth = width - CONTENT_SIDE_PADDING * uiScale * 2.0F;
      float contentHeight = contentBottom - contentTop;
      float tabVisibility = this.tabVisibilityAnimation.getValue();
      float tabYOffset = (1.0F - tabVisibility) * TAB_Y_TRANSITION_OFFSET * uiScale;
      this.activeClip = new float[]{contentX, contentTop, contentWidth, contentHeight};
      this.layout
         .enableScissor(graphics, contentX, contentTop, contentWidth, contentHeight);

      try {
         if (this.currentTab == BaseFinderGui.Tab.BASES) {
            this.renderBases(
               graphics,
               contentX,
               contentTop + tabYOffset,
               contentWidth,
               contentHeight,
               mouseX,
               mouseY,
               tabVisibility
            );
         } else {
            this.renderTargets(
               graphics,
               contentX,
               contentTop + tabYOffset,
               contentWidth,
               contentHeight,
               mouseX,
               mouseY,
               tabVisibility
            );
         }
      } finally {
         this.layout.disableScissor(graphics);
         this.activeClip = null;
      }

      this.renderFooter(
         x,
         y + height - SCROLLBAR_BOTTOM_PADDING * uiScale - SCROLLBAR_FOOTER_HEIGHT * uiScale,
         width
      );
   }

   private boolean isFilterMenuVisible() {
      Animation animation = this.stateAnimations.get(FILTER_MENU_VISIBILITY_KEY);
      return this.filterMenuOpen || animation != null && animation.getValue() > FILTER_MENU_VISIBILITY_THRESHOLD;
   }

   private boolean isSearchFocused() {
      return this.searchFocused && this.currentTab == BaseFinderGui.Tab.SETTINGS && !this.switchingTab && !this.heightPopupOpen;
   }

   @Override
   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double deltaX, double deltaY
   ) {
      if (this.draggingScrollbar && this.scrollbarTrackBounds != null && this.scrollbarThumbBounds != null) {
         Vector2f mouse = this.toMenuMouse(mouseX, mouseY);
         this.updateScrollbarDrag(mouse.y, this.scrollbarTrackBounds[1], this.scrollbarTrackBounds[3], this.scrollbarThumbBounds[3]);
         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
      }
   }

   private boolean isHeightPopupOpen() {
      return this.heightPopupOpen;
   }

   private void renderBaseHeader(
      float x,
      float y,
      float width,
      float height,
      int totalBases,
      int visibleBases,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float uiScale = this.uiScale;
      String countLabel = !showAllBases && !selectedBaseTargets.isEmpty()
         ? "Показано " + visibleBases + " из " + totalBases
         : "Найдено баз: " + totalBases;
      Fonts.SUS_MEDIUM
         .get(BASE_HEADER_COUNT_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            countLabel,
            x,
            y + height / 2.0F,
            this.layout.subduedTextColor(alphaByte)
         );
      float filterWidth = FILTER_BUTTON_WIDTH * uiScale;
      float filterX = x + width - filterWidth;
      boolean filterHovered = this.isInteractivePointInside(
         mouseX,
         mouseY,
         filterX,
         y,
         filterWidth,
         height
      );
      float filterHover = this.animateControl(this.hoverAnimations, FILTER_BUTTON_ANIMATION_KEY, !filterHovered && !this.filterMenuOpen ? 0.0F : 1.0F, 150);
      sg.ShaderGuiDrawing.Rounded.draw(
         filterX,
         y,
         filterWidth,
         height,
         FILTER_BUTTON_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.baseSurface(alphaByte), this.layout.getTheme().hoverSurface(alphaByte), filterHover
         )
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         filterX,
         y,
         filterWidth,
         height,
         FILTER_BUTTON_OUTLINE_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.panelOutline(alphaByte),
            this.layout.getTheme().animatedPaletteColor(alphaByte),
            this.filterMenuOpen ? 1.0F : 0.0F
         ),
         FILTER_BUTTON_OUTLINE_THICKNESS * uiScale
      );
      int selectedTargetCount = showAllBases ? 0 : selectedBaseTargets.size();
      String filterLabel = selectedTargetCount == 0 ? ALL_FILTER_LABEL : selectedTargetCount + " выбр.";
      Fonts.SUS_MEDIUM
         .get(FILTER_BUTTON_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            filterLabel,
            filterX + FILTER_BUTTON_TEXT_X_PADDING * uiScale,
            y + height / 2.0F,
            ColorUtils.lerp(this.layout.subduedTextColor(alphaByte), this.layout.white(alphaByte), filterHover)
         );
      Fonts.ICONS_NEW
         .get(FILTER_BUTTON_ICON_FONT_SIZE * uiScale)
         .drawStringCenteredBoth(
            this.filterMenuOpen ? FILTER_OPEN_ICON : FILTER_CLOSED_ICON,
            filterX + filterWidth - FILTER_BUTTON_ICON_RIGHT_PADDING * uiScale,
            y + height / 2.0F,
            this.layout.subduedTextColor(alphaByte)
         );
      this.hitboxes.put(FILTER_BUTTON_HITBOX_KEY, new float[]{filterX, y, filterWidth, height});
      float sortRight = filterX - FILTER_SORT_GAP * uiScale;

      for (int sortIndex = BaseFinderGui.Sort.values().length - 1; sortIndex >= 0; sortIndex--) {
         BaseFinderGui.Sort renderedSortChoice = BaseFinderGui.Sort.values()[sortIndex];
         float sortWidth = Fonts.SUS_MEDIUM.get(SORT_MEASURE_FONT_SIZE * uiScale).stringWidth(renderedSortChoice.label)
            + SORT_HORIZONTAL_PADDING * uiScale;
         sortRight -= sortWidth;
         boolean selected = baseSort == renderedSortChoice;
         float hoverProgress = this.animateControl(
            this.hoverAnimations,
            "sort" + renderedSortChoice.name(),
            this.isInteractivePointInside(
                  mouseX,
                  mouseY,
                  sortRight,
                  y,
                  sortWidth,
                  height
               )
               ? 1.0F
               : 0.0F,
            140
         );
         float selectedProgress = this.animateControl(this.stateAnimations, "sort" + renderedSortChoice.name(), selected ? 1.0F : 0.0F, 200);
         sg.ShaderGuiDrawing.Rounded.draw(
            sortRight,
            y,
            sortWidth,
            height,
            SORT_RADIUS * uiScale,
            ColorUtils.lerp(
               ColorUtils.argb(0, 0, 0, 0),
               this.layout.baseSurface(alphaByte),
               Math.max(selectedProgress, hoverProgress)
            )
         );
         Fonts.SUS_MEDIUM
            .get(SORT_FONT_SIZE * uiScale)
            .drawStringCenteredBoth(
               renderedSortChoice.label,
               sortRight + sortWidth / 2.0F,
               y + height / 2.0F,
               ColorUtils.lerp(
                  this.layout.subduedTextColor(alphaByte),
                  this.layout.white(alphaByte),
                  Math.max(selectedProgress, hoverProgress * SORT_HOVER_TINT_WEIGHT)
               )
            );
         this.hitboxes
            .put(
               "sort" + renderedSortChoice.name(),
               new float[]{sortRight, y, sortWidth, height}
            );
         sortRight -= 2.0F * uiScale;
      }
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (this.draggingScrollbar) {
         this.draggingScrollbar = false;
         return true;
      } else {
         return super.mouseReleased(mouseX, mouseY, button);
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      if (this.isControlDown()) {
         float previousScale = this.uiScale;
         this.uiScale = clampUiScale(this.uiScale + (vertical > 0.0 ? UI_SCALE_WHEEL_STEP_UP : UI_SCALE_WHEEL_STEP_DOWN));
         if (this.uiScale != previousScale) {
            this.saveScale();
         }

         return true;
      } else if (this.heightPopupOpen) {
         Vector2f mouse = this.toMenuMouse(mouseX, mouseY);
         int heightDelta = vertical > 0.0 ? 1 : -1;
         if (this.isHitboxHovered(WHEEL_MIN_HEIGHT_KEY, mouse)) {
            this.minHeight = clampHeight(this.minHeight + heightDelta);
            this.applyHeightRange();
         } else if (this.isHitboxHovered(WHEEL_MAX_HEIGHT_KEY, mouse)) {
            this.maxHeight = clampHeight(this.maxHeight + heightDelta);
            this.applyHeightRange();
         }

         return true;
      } else if (this.filterMenuOpen && this.maxFilterScrollOffset > FILTER_WHEEL_MIN_SCROLL_RANGE) {
         this.targetFilterScrollOffset = Math.max(0.0F, Math.min(this.maxFilterScrollOffset, this.targetFilterScrollOffset - (float)vertical * FILTER_WHEEL_SCROLL_PIXELS * this.uiScale));
         return true;
      } else if (this.maxScrollOffset > CONTENT_WHEEL_MIN_SCROLL_RANGE) {
         this.targetScrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, this.targetScrollOffset - (float)vertical * CONTENT_WHEEL_SCROLL_PIXELS * this.uiScale));
         this.saveScroll();
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
      }
   }

   private boolean isControlDown() {
      long windowHandle = mc.getWindow().getWindow();
      return GLFW.glfwGetKey(windowHandle, 341) == 1 || GLFW.glfwGetKey(windowHandle, 345) == 1;
   }

   private void updateScroll() {
      long nowNanos = System.nanoTime();
      float frameSeconds = this.previousFrameAtNanos == 0L ? DEFAULT_FRAME_SECONDS : Math.min(MAX_FRAME_SECONDS, (float)(nowNanos - this.previousFrameAtNanos) / NANOS_PER_SECOND);
      this.previousFrameAtNanos = nowNanos;
      if (this.draggingScrollbar) {
         this.scrollOffset = this.targetScrollOffset;
      } else {
         this.scrollOffset = this.scrollOffset + (this.targetScrollOffset - this.scrollOffset) * (1.0F - (float)Math.exp(SCROLL_SMOOTHING_RATE * frameSeconds));
         if (Math.abs(this.targetScrollOffset - this.scrollOffset) < SCROLL_SNAP_THRESHOLD) {
            this.scrollOffset = this.targetScrollOffset;
         }
      }
   }

   private float getPressPulse(String key) {
      Long pressedAtMillis = this.controlPressedAtMillis.get(key);
      if (pressedAtMillis == null) {
         return 0.0F;
      }

      long elapsedMillis = System.currentTimeMillis() - pressedAtMillis;
      return elapsedMillis >= PRESS_PULSE_DURATION_MILLIS ? 0.0F : (float)Math.sin(PRESS_PULSE_PI * elapsedMillis / PRESS_PULSE_DURATION_DIVISOR);
   }

   private void commitHeightInput() {
      if (!this.focusedHeightControl.isEmpty()) {
         try {
            int height = clampHeight(Integer.parseInt(this.heightInputText.trim()));
            if (this.focusedHeightControl.equals(COMMIT_MIN_HEIGHT_KEY)) {
               this.minHeight = height;
            } else {
               this.maxHeight = height;
            }

            this.applyHeightRange();
         } catch (NumberFormatException heightParseFailure) {
         }

         this.focusedHeightControl = "";
      }
   }

   private void renderFilterEntry(
      String label,
      sg.BaseFinderTarget target,
      boolean enabled,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      String key,
      float clipTop,
      float clipBottom
   ) {
      float[] bounds = this.clipHitbox(
         x, y, width, height, clipTop, clipBottom
      );
      float uiScale = this.uiScale;
      boolean hovered = bounds != null
         && this.isInteractivePointInside(
            mouseX,
            mouseY,
            bounds[0],
            bounds[1],
            bounds[2],
            bounds[3]
         );
      float hoverProgress = this.animateControl(this.hoverAnimations, key, hovered ? 1.0F : 0.0F, 180);
      float enabledProgress = this.animateControl(this.stateAnimations, key, enabled ? 1.0F : 0.0F, 220);
      if (bounds != null) {
         this.hitboxes.put(key, bounds);
      } else {
         this.hitboxes.remove(key);
      }

      this.beginControlTransform(
         x + width / 2.0F,
         y + height / 2.0F,
         hoverProgress,
         key,
         width
      );

      try {
         this.renderFilterContents(
            label,
            target,
            x,
            y,
            width,
            height,
            alphaByte,
            hoverProgress,
            enabledProgress
         );
      } finally {
         this.endControlTransform();
      }
   }

   private void deleteSelectedHeightText() {
      if (this.heightCaret != this.heightSelectionAnchor) {
         int selectionStart = Math.min(this.heightCaret, this.heightSelectionAnchor);
         int selectionEnd = Math.max(this.heightCaret, this.heightSelectionAnchor);
         this.heightInputText = this.heightInputText.substring(0, selectionStart) + this.heightInputText.substring(selectionEnd);
         this.heightCaret = selectionStart;
         this.heightSelectionAnchor = selectionStart;
      }
   }

   private List<sg.BaseFinderBaseStore.Base> filterBases(List<sg.BaseFinderBaseStore.Base> bases) {
      if (!showAllBases && !selectedBaseTargets.isEmpty()) {
         List<sg.BaseFinderBaseStore.Base> filtered = new ArrayList<>();

         for (sg.BaseFinderBaseStore.Base base : bases) {
            for (sg.BaseFinderTarget target : base.blockCounts().keySet()) {
               if (selectedBaseTargets.contains(target)) {
                  filtered.add(base);
                  break;
               }
            }
         }

         return filtered;
      } else {
         return new ArrayList<>(bases);
      }
   }

   private void queueIcon(
      ItemStack stack, float x, float y, float size, int color
   ) {
      if (this.controlScale != 1.0F) {
         x = this.controlCenterX + (x - this.controlCenterX) * this.controlScale;
         y = this.controlCenterY + (y - this.controlCenterY) * this.controlScale;
         size *= this.controlScale;
      }

      (this.collectingPopupIcons ? this.popupIcons : this.icons)
         .add(
            new BaseFinderGui.Icon(
               stack, x, y, size, color, this.activeClip
            )
         );
   }

   private void renderEmptyIcon(
      float x,
      float y,
      float size,
      float centerX,
      float uiScale,
      int alphaByte,
      float hoverProgress
   ) {
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         size,
         size,
         EMPTY_ICON_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.baseSurface(alphaByte), this.layout.getTheme().hoverSurface(alphaByte), hoverProgress * EMPTY_ICON_HOVER_TINT_WEIGHT
         )
      );
      sg.ShaderGuiDrawing.DashOutline.draw(
         x,
         y,
         size,
         size,
         EMPTY_ICON_OUTLINE_RADIUS * uiScale,
         ColorUtils.argb(255, 255, 255, Math.round(alphaByte * (EMPTY_ICON_OUTLINE_BASE_ALPHA + EMPTY_ICON_OUTLINE_HOVER_ALPHA * hoverProgress))),
         EMPTY_ICON_DASH_LENGTH * uiScale,
         1.0F
      );
      this.renderCenteredText(
         Fonts.ICONS_NEW.get(size * EMPTY_ICON_FONT_SIZE_FACTOR),
         EMPTY_ICON,
         centerX,
         y + size / 2.0F,
         ColorUtils.argb(255, 255, 255, alphaByte)
      );
   }

   public BaseFinderGui() {
      super(Component.literal(SCREEN_TITLE));
      this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, VISIBILITY_ANIMATION_MILLIS);
      this.tabVisibilityAnimation = new Animation(Easing.SINE_IN_OUT, TAB_ANIMATION_MILLIS);
      this.closeHoverAnimation = new Animation(Easing.SINE_IN_OUT, CLOSE_HOVER_ANIMATION_MILLIS);
      this.hoverAnimations = new HashMap<>();
      this.stateAnimations = new HashMap<>();
      this.currentTab = rememberedTab;
      this.targetTab = rememberedTab;
      this.uiScale = 1.0F;
      this.icons = new ArrayList<>();
      this.hitboxes = new HashMap<>();
      this.baseFilterPanelBounds = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
      this.allBasesSnapshot = new ArrayList<>();
      this.displayedBases = new ArrayList<>();
      this.animatedControlLabels = new HashMap<>();
      this.labelUpdatedAtMillis = new HashMap<>();
      this.controlPressedAtMillis = new HashMap<>();
      this.controlScale = 1.0F;
      this.targetGroups = new LinkedHashMap<>();
      this.filterTargets = new ArrayList<>();
      this.searchText = "";
      this.cachedGroupTargets = new ArrayList<>();
      this.focusedHeightControl = "";
      this.heightInputText = "";
      this.popupIcons = new ArrayList<>();
      this.visibilityAnimation.snapTo(0.0F);
      this.tabVisibilityAnimation.snapTo(1.0F);
      this.loadScaleIntoState();
      this.restoreScroll();
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      if (this.handleHeightChar(character)) {
         return true;
      }

      if (this.isSearchFocused() && character >= ' ') {
         if (this.searchSelectedAll) {
            this.searchText = "";
            this.searchSelectedAll = false;
         }

         this.searchText = this.searchText + character;
         this.targetScrollOffset = 0.0F;
         this.scrollOffset = 0.0F;
         return true;
      } else {
         return super.charTyped(character, modifiers);
      }
   }

   private void renderFilterContents(
      String label,
      sg.BaseFinderTarget target,
      float x,
      float y,
      float width,
      float height,
      int alphaByte,
      float hoverProgress,
      float enabledProgress
   ) {
      float uiScale = this.uiScale;
      if (hoverProgress > FILTER_ROW_HOVER_DRAW_THRESHOLD) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            FILTER_ROW_RADIUS * uiScale,
            ColorUtils.argb(255, 255, 255, Math.round(alphaByte * FILTER_ROW_HOVER_SURFACE_ALPHA * hoverProgress))
         );
      }

      float toggleSize = FILTER_TOGGLE_SIZE * uiScale;
      float toggleX = x + FILTER_TOGGLE_Y_PADDING * uiScale;
      float toggleY = y + height / 2.0F - toggleSize / 2.0F;
      sg.ShaderGuiDrawing.Rounded.draw(
         toggleX,
         toggleY,
         toggleSize,
         toggleSize,
         FILTER_TOGGLE_KNOB_INSET * uiScale,
         ColorUtils.lerp(
            this.layout.getTheme().highlightSurface(alphaByte),
            this.layout.getTheme().animatedPaletteColor(alphaByte),
            enabledProgress
         )
      );
      if (enabledProgress > FILTER_ROW_ENABLED_ICON_THRESHOLD) {
         Fonts.ICONS_NEW
            .get(FILTER_CHECK_ICON_FONT_SIZE * uiScale)
            .drawStringCenteredBoth(
               FILTER_CHECK_ICON,
               toggleX + toggleSize / 2.0F,
               toggleY + toggleSize / 2.0F,
               ColorUtils.argb(12, 12, 12, Math.round(alphaByte * enabledProgress))
            );
      }

      float textX = toggleX + toggleSize + FILTER_TEXT_GAP * uiScale;
      if (target != null) {
         this.queueIcon(
            target.iconStack(),
            textX,
            y + height / 2.0F - FILTER_ICON_FONT_SIZE * uiScale,
            FILTER_ICON_Y_OFFSET * uiScale,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
         textX += FILTER_ITEM_ICON_TEXT_ADVANCE * uiScale;
      }

      Fonts.SUS_MEDIUM
         .get(FILTER_ROW_FONT_SIZE * uiScale)
         .drawStringVerticallyCentered(
            label,
            textX,
            y + height / 2.0F,
            ColorUtils.lerp(
               this.layout.subduedTextColor(alphaByte),
               this.layout.white(alphaByte),
               Math.max(enabledProgress, hoverProgress)
            )
         );
   }

   @Override
   public void removed() {
      this.opacityLayer.release();
      super.removed();
   }

   private void beginControlTransform(
      float centerX, float centerY, float hoverProgress, String key, float width
   ) {
      float pressPulse = key == null ? 0.0F : this.getPressPulse(key);
      float hoverScaleIncrement = width > 1.0F ? CONTROL_HOVER_PIXEL_DELTA * this.uiScale * 2.0F / width : CONTROL_HOVER_SCALE_DELTA;
      this.controlScale = 1.0F + hoverProgress * hoverScaleIncrement - pressPulse * CONTROL_PRESS_SCALE_DELTA;
      this.controlCenterX = centerX;
      this.controlCenterY = centerY;
      GuiTransform.pushScale(centerX, centerY, this.controlScale);
   }

   private void renderPopup(
      GuiGraphics graphics,
      float visibility,
      float centerX,
      float centerY,
      float visibilityScale,
      Runnable renderContent
   ) {
      this.popupIcons.clear();
      GuiTransform.pushScale(centerX, centerY, visibilityScale);

      try {
         this.collectingPopupIcons = true;
         renderContent.run();
      } finally {
         this.collectingPopupIcons = false;
         GuiTransform.pop();
      }

      this.renderIcons(graphics, this.popupIcons, visibility, centerX, centerY, visibilityScale);
   }

   private boolean isHeightPopupVisible() {
      Animation animation = this.stateAnimations.get(HEIGHT_POPUP_VISIBILITY_KEY);
      return this.heightPopupOpen || animation != null && animation.getValue() > HEIGHT_POPUP_VISIBILITY_THRESHOLD;
   }

   private void renderBaseContents(
      sg.BaseFinderBaseStore.Base base,
      String key,
      int index,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      float hoverProgress,
      boolean visible,
      float visibleTop,
      float visibleHeight
   ) {
      float uiScale = this.uiScale;
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         BASE_ROW_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.baseSurface(alphaByte), this.layout.getTheme().hoverSurface(alphaByte), hoverProgress
         )
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         BASE_ROW_OUTLINE_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.panelOutline(alphaByte), this.layout.getTheme().animatedPaletteColor(alphaByte), hoverProgress * BASE_ROW_HOVER_OUTLINE_WEIGHT
         ),
         BASE_ROW_OUTLINE_THICKNESS * uiScale
      );
      if (visible) {
         this.hitboxes.put(key, new float[]{x, visibleTop, width, visibleHeight});
      }

      float rankSize = BASE_RANK_SIZE * uiScale;
      float rankX = x + BASE_RANK_X_PADDING * uiScale;
      float rankY = y + height / 2.0F - rankSize / 2.0F;
      int rankColor = index < 3
         ? this.layout.getTheme().animatedPaletteColor(alphaByte)
         : this.layout.getTheme().highlightSurface(alphaByte);
      sg.ShaderGuiDrawing.Rounded.draw(
         rankX,
         rankY,
         rankSize,
         rankSize,
         BASE_RANK_RADIUS * uiScale,
         index < 3 ? ColorUtils.withAlpha(rankColor, Math.round(alphaByte * TOP_BASE_RANK_ALPHA)) : rankColor
      );
      Fonts.SUS_MEDIUM
         .get(BASE_RANK_FONT_SIZE * uiScale)
         .drawStringCenteredBoth(
            String.valueOf(index + 1),
            rankX + rankSize / 2.0F,
            rankY + rankSize / 2.0F,
            index < 3 ? rankColor : this.layout.subduedTextColor(alphaByte)
         );
      BlockPos position = base.center();
      float textX = rankX + rankSize + BASE_ICON_TEXT_GAP * uiScale;
      String coordinates = position.getX()
         + ", "
         + position.getY()
         + ", "
         + position.getZ();
      Fonts.SUS_MEDIUM
         .get(BASE_COORDINATES_FONT_SIZE * uiScale)
         .drawString(
            coordinates,
            textX,
            y + BASE_SUMMARY_Y_OFFSET * uiScale,
            this.layout.white(alphaByte)
         );
      StringBuilder summary = new StringBuilder();
      summary.append(base.blockCount()).append(BASE_BLOCK_COUNT_SUFFIX);
      if (mc.player != null) {
         double distance = Math.sqrt(
            mc.player.distanceToSqr(position.getX() + BASE_DISTANCE_CENTER_X, mc.player.getY(), position.getZ() + BASE_DISTANCE_CENTER_Z)
         );
         summary.append(BASE_SUMMARY_DISTANCE_SEPARATOR).append(Math.round(distance)).append(BASE_DISTANCE_UNIT);
      }

      if (!base.finder().isEmpty()) {
         summary.append(BASE_SUMMARY_FINDER_SEPARATOR).append(base.finder());
      }

      Fonts.SUS_MEDIUM
         .get(BASE_SUMMARY_FONT_SIZE * uiScale)
         .drawString(
            summary.toString(),
            textX,
            y + height - DELETE_RIGHT_PADDING * uiScale,
            this.layout.subduedTextColor(alphaByte)
         );
      float deleteSize = DELETE_BUTTON_SIZE * uiScale;
      float deleteX = x + width - DELETE_Y_PADDING * uiScale - deleteSize;
      float deleteY = y + height / 2.0F - deleteSize / 2.0F;
      boolean deleteVisible = deleteY >= visibleTop - DELETE_CLIP_TOP_TOLERANCE
         && deleteY + deleteSize <= visibleTop + visibleHeight + DELETE_CLIP_BOTTOM_TOLERANCE;
      boolean deleteHovered = deleteVisible
         && this.isInteractivePointInside(
            mouseX,
            mouseY,
            deleteX,
            deleteY,
            deleteSize,
            deleteSize
         );
      float deleteHover = this.animateControl(this.hoverAnimations, key + "del", deleteHovered ? 1.0F : 0.0F, 140);
      if (hoverProgress > DELETE_HOVER_SHOW_THRESHOLD) {
         float drawDeleteSize = deleteSize * (DELETE_MIN_SIZE_FACTOR + DELETE_HOVER_SIZE_FACTOR * hoverProgress);
         float drawDeleteX = deleteX
            + (deleteSize - drawDeleteSize) / 2.0F
            + (1.0F - hoverProgress) * DELETE_HIDDEN_Y_OFFSET * uiScale;
         float drawDeleteY = deleteY + (deleteSize - drawDeleteSize) / 2.0F;
         int deleteColor = ColorUtils.argb(
            235, 80, 80, Math.round(alphaByte * (DELETE_DEFAULT_ALPHA + DELETE_HOVER_ALPHA * deleteHover) * hoverProgress)
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            drawDeleteX,
            drawDeleteY,
            drawDeleteSize,
            drawDeleteSize,
            DELETE_HOVER_RADIUS * uiScale,
            ColorUtils.argb(235, 80, 80, Math.round(alphaByte * DELETE_HOVER_SURFACE_ALPHA * deleteHover * hoverProgress))
         );
         this.renderCenteredText(
            Fonts.ICONS_NEW.get(DELETE_ICON_FONT_SIZE * uiScale * (DELETE_MIN_ICON_SIZE_FACTOR + DELETE_HOVER_ICON_SIZE_FACTOR * hoverProgress)),
            DELETE_ICON,
            drawDeleteX + drawDeleteSize / 2.0F,
            drawDeleteY + drawDeleteSize / 2.0F,
            deleteColor
         );
         if (visible && deleteVisible && hoverProgress > DELETE_HIDE_COUNTS_THRESHOLD) {
            this.hitboxes
               .put(
                  key + "del",
                  new float[]{deleteX, deleteY, deleteSize, deleteSize}
               );
         }
      }

      List<Entry<sg.BaseFinderTarget, Integer>> topCounts = base.topBlockCounts(3);
      float countX = x
         + width
         - (BASE_COUNTS_RIGHT_PADDING * uiScale + hoverProgress * (deleteSize + 2.0F * uiScale));

      for (int countIndex = topCounts.size() - 1; countIndex >= 0; countIndex--) {
         Entry<sg.BaseFinderTarget, Integer> count = topCounts.get(countIndex);
         String countLabel = "x" + count.getValue();
         float countWidth = Fonts.SUS_MEDIUM.get(BASE_COUNT_MEASURE_FONT_SIZE * uiScale).stringWidth(countLabel);
         countX -= countWidth;
         Fonts.SUS_MEDIUM
            .get(BASE_TOP_COUNT_FONT_SIZE * uiScale)
            .drawStringVerticallyCentered(
               countLabel,
               countX,
               y + height / 2.0F,
               this.layout.subduedTextColor(alphaByte)
            );
         countX -= 2.0F * uiScale + BASE_COUNT_ITEM_ADVANCE * uiScale;
         this.queueIcon(
            count.getKey().iconStack(),
            countX,
            y + height / 2.0F - BASE_COUNT_ITEM_Y_OFFSET * uiScale,
            BASE_COUNT_ITEM_ICON_SIZE * uiScale,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
         countX -= BASE_COUNT_TEXT_GAP * uiScale;
      }
   }

   private void loadScaleIntoState() {
      this.uiScale = loadScale();
   }

   private void saveScale() {
      try {
         Path path = getScalePath();
         Files.createDirectories(path.getParent());
         Files.writeString(path, String.format(Locale.US, SCALE_CONFIG_FORMAT, this.uiScale));
      } catch (Exception saveFailure) {
      }
   }

   private void renderPopupAction(
      String label,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int alphaByte,
      String key
   ) {
      float uiScale = this.uiScale;
      float height = POPUP_ACTION_HEIGHT * uiScale;
      float hoverProgress = this.animateControl(
         this.hoverAnimations,
         key,
         this.layout
               .contains(
                  mouseX,
                  mouseY,
                  x,
                  y,
                  width,
                  height
               )
            ? 1.0F
            : 0.0F,
         130
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         POPUP_ACTION_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.baseSurface(alphaByte), this.layout.getTheme().hoverSurface(alphaByte), hoverProgress
         )
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         POPUP_ACTION_OUTLINE_RADIUS * uiScale,
         this.layout.panelOutline(alphaByte),
         POPUP_ACTION_OUTLINE_THICKNESS * uiScale
      );
      Fonts.SUS_MEDIUM
         .get(POPUP_ACTION_FONT_SIZE * uiScale)
         .drawStringCenteredBoth(
            label,
            x + width / 2.0F,
            y + height / 2.0F,
            ColorUtils.lerp(this.layout.subduedTextColor(alphaByte), this.layout.white(alphaByte), hoverProgress)
         );
      this.hitboxes.put(key, new float[]{x, y, width, height});
   }

   private void renderBases(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      float visibility
   ) {
      int alphaByte = Math.round(BASES_ALPHA_SCALE * visibility);
      if (alphaByte > 2) {
         float uiScale = this.uiScale;
         this.displayedBases.clear();
         List<sg.BaseFinderBaseStore.Base> allBases = sg.BaseFinderBaseStore.listByScore();
         List<sg.BaseFinderBaseStore.Base> filteredBases = this.filterBases(allBases);
         this.sortBases(filteredBases);
         float headerHeight = BASES_HEADER_HEIGHT * uiScale;
         this.renderBaseHeader(
            x,
            y,
            width,
            headerHeight,
            allBases.size(),
            filteredBases.size(),
            mouseX,
            mouseY,
            alphaByte
         );
         this.baseFilterPanelBounds = new float[]{
            x,
            y + headerHeight,
            width,
            height - headerHeight
         };
         this.allBasesSnapshot = allBases;
         float contentY = y + headerHeight + BASES_CONTENT_GAP * uiScale;
         float contentHeight = height - headerHeight - BASES_ROW_GAP * uiScale;
         if (filteredBases.isEmpty()) {
            this.maxScrollOffset = 0.0F;
            if (allBases.isEmpty()) {
               this.renderEmptyBases(
                  x,
                  contentY,
                  width,
                  contentHeight,
                  alphaByte,
                  mouseX,
                  mouseY
               );
            } else {
               this.renderNoFilterResults(x, contentY, width, contentHeight, alphaByte);
            }
         } else {
            float rowHeight = BASE_ROW_HEIGHT * uiScale;
            float rowGap = BASE_ROW_GAP * uiScale;
            float anarchyHeaderHeight = ANARCHY_HEADER_HEIGHT * uiScale;
            Map<String, List<sg.BaseFinderBaseStore.Base>> anarchyGroups = sg.BaseFinderBaseStore.groupByAnarchy(filteredBases);
            this.maxScrollOffset = Math.max(
               0.0F,
               anarchyGroups.size() * (anarchyHeaderHeight + rowGap)
                  + filteredBases.size() * (rowHeight + rowGap)
                  - rowGap
                  - contentHeight
            );
            this.clampScroll();
            float[] previousClip = this.activeClip;
            this.activeClip = new float[]{x, contentY, width, contentHeight};
            this.layout
               .enableScissor(graphics, x, contentY, width, contentHeight);

            try {
               float leftInset = 2.0F * uiScale;
               float rowsX = x + leftInset;
               float rowsWidth = width
                  - leftInset * 2.0F
                  - (this.maxScrollOffset > 0.0F ? BASE_ROWS_SCROLLBAR_RESERVATION * uiScale + BASE_ROWS_SCROLLBAR_GAP * uiScale + BASE_ROWS_RIGHT_PADDING * uiScale : 0.0F);
               float rowY = contentY - this.scrollOffset;

               for (Entry<String, List<sg.BaseFinderBaseStore.Base>> group : anarchyGroups.entrySet()) {
                  if (rowY + anarchyHeaderHeight >= contentY
                     && rowY <= contentY + contentHeight) {
                     this.renderAnarchyHeader(
                        group.getKey(),
                        group.getValue().size(),
                        rowsX,
                        rowY,
                        rowsWidth,
                        anarchyHeaderHeight,
                        alphaByte
                     );
                  }

                  rowY += anarchyHeaderHeight + rowGap;

                  for (sg.BaseFinderBaseStore.Base base : group.getValue()) {
                     int index = this.displayedBases.size();
                     this.displayedBases.add(base);
                     if (rowY + rowHeight >= contentY
                        && rowY <= contentY + contentHeight) {
                        this.renderBaseRow(
                           base,
                           index,
                           rowsX,
                           rowY,
                           rowsWidth,
                           rowHeight,
                           mouseX,
                           mouseY,
                           alphaByte,
                           contentY,
                           contentY + contentHeight
                        );
                     }

                     rowY += rowHeight + rowGap;
                  }
               }
            } finally {
               this.layout.disableScissor(graphics);
               if (previousClip != null) {
                  this.layout
                     .enableScissor(
                        graphics,
                        previousClip[0],
                        previousClip[1],
                        previousClip[2],
                        previousClip[3]
                     );
               }

               this.activeClip = previousClip;
            }

            this.renderScrollbar(
               x + width - ANARCHY_LINE_RIGHT_PADDING * uiScale - ANARCHY_LINE_LEFT_PADDING * uiScale,
               contentY,
               contentHeight,
               alphaByte,
               mouseX,
               mouseY
            );
         }
      }
   }

   @Override
   public void onClose() {
      if (!this.closing) {
         this.closing = true;
         this.closeFilterMenu();
         this.saveScroll();

         try {
            ModuleConfigSerializer.getInstance().saveCurrent();
         } catch (Throwable configSaveFailure) {
         }

         if (this.minecraft != null) {
            this.minecraft.mouseHandler.grabMouseForScreen();
         }
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.handleHeightKey(keyCode, modifiers)) {
         return true;
      }

      if (this.isSearchFocused()) {
         if (Screen.isSelectAll(keyCode)) {
            this.searchSelectedAll = !this.searchText.isEmpty();
            return true;
         }

         if (Screen.isCopy(keyCode) || Screen.isCut(keyCode)) {
            if (this.searchSelectedAll && !this.searchText.isEmpty()) {
               this.minecraft.keyboardHandler.setClipboard(this.searchText);
               if (Screen.isCut(keyCode)) {
                  this.searchText = "";
                  this.searchSelectedAll = false;
               }
            }

            return true;
         }

         if (Screen.isPaste(keyCode)) {
            if (this.searchSelectedAll) {
               this.searchText = "";
               this.searchSelectedAll = false;
            }

            String clipboard = this.minecraft.keyboardHandler.getClipboard();
            if (clipboard != null) {
               this.searchText = this.searchText + clipboard.replace('\n', ' ').trim();
            }

            return true;
         }

         if (keyCode == 259 || keyCode == 261) {
            if (this.searchSelectedAll) {
               this.searchText = "";
               this.searchSelectedAll = false;
            } else if (keyCode == 259 && !this.searchText.isEmpty()) {
               this.searchText = this.searchText.substring(0, this.searchText.length() - 1);
            }

            return true;
         }

         if (keyCode == 256 && !this.searchText.isEmpty()) {
            this.searchText = "";
            this.searchSelectedAll = false;
            return true;
         }

         if (keyCode != 258 && keyCode != 256) {
            return true;
         }
      }

      if (keyCode == 256) {
         if (this.heightPopupOpen) {
            this.heightPopupOpen = false;
            return true;
         } else if (this.filterMenuOpen) {
            this.closeFilterMenu();
            return true;
         } else {
            this.onClose();
            return true;
         }
      } else if (keyCode == 258) {
         this.switchTab(this.currentTab == BaseFinderGui.Tab.BASES ? BaseFinderGui.Tab.SETTINGS : BaseFinderGui.Tab.BASES);
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   private record Icon(ItemStack stack, float x, float y, float size, int color, float[] clip) {
   }

   private enum Sort {
      SCORE("Вес"),
      DISTANCE("Ближе"),
      RECENT("Новее");

      private final String label;

      Sort(String label) {
         this.label = label;
      }
   }

   private enum Tab {
      BASES("Базы", "g"),
      SETTINGS("Настройки", "c");

      private final String label;
      private final String icon;

      Tab(String label, String icon) {
         this.label = label;
         this.icon = icon;
      }
   }

   private static void failNotNullParameter(int parameterIndex) {
      String messageFormat = NOT_NULL_MESSAGE_FORMAT;
      Object[] arguments = new Object[3];
      switch (parameterIndex) {
         case 0:
         default:
            arguments[0] = NOT_NULL_CLIENT_NAME;
            break;
         case 1:
         case 2:
            arguments[0] = NOT_NULL_GRAPHICS_NAME;
      }

      arguments[1] = NOT_NULL_OWNER_NAME;
      switch (parameterIndex) {
         case 0:
         default:
            arguments[2] = NOT_NULL_RESIZE_METHOD;
            break;
         case 1:
            arguments[2] = NOT_NULL_BACKGROUND_METHOD;
            break;
         case 2:
            arguments[2] = NOT_NULL_RENDER_METHOD;
      }

      throw new IllegalArgumentException(String.format(messageFormat, arguments));
   }
}
