package britva.client.screen.equalizer;

import britva.client.api.MinecraftAccess;
import britva.client.audio.equalizer.EqualizerBand;
import britva.client.audio.equalizer.EqualizerConfigManager;
import britva.client.audio.equalizer.EqualizerPreset;
import britva.client.audio.equalizer.EqualizerProfile;
import britva.client.module.api.Modules;
import britva.client.module.impl.utils.Equalizer;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;
import sg.UiOpacityLayer;
import sg.GameInputPassthroughScreen;
import sg.OpenAlEqualizer;
import sg.ShaderGuiDrawing;
import sg.ClickGuiLayout;

public final class EqualizerGui extends Screen implements MinecraftAccess, sg.GameInputPassthroughScreen {
   private static final float INITIAL_PANEL_WIDTH = 386.0F;
   private static final float INITIAL_PANEL_HEIGHT = 220.0F;
   private static final float INITIAL_HEADER_HEIGHT = 25.0F;
   private static final float INITIAL_PANEL_PADDING = 10.0F;
   private static final float INITIAL_PANEL_RADIUS = 8.0F;
   private static final float INITIAL_FADERS_WIDTH = 256.0F;
   private static final float INITIAL_FADER_GAP = 8.0F;
   private static final float INITIAL_FADER_HEIGHT = 100.0F;
   private static final float INITIAL_TRACK_WIDTH = 4.0F;
   private static final float INITIAL_THUMB_WIDTH = 14.0F;
   private static final float INITIAL_THUMB_HEIGHT = 6.0F;
   private static final float INITIAL_PRESET_ROW_HEIGHT = 17.0F;
   private static final float INITIAL_PRESET_ROW_GAP = 3.0F;
   private static final float INITIAL_DESCRIPTION_SIZE = 6.0F;
   private static final float INITIAL_CONTROL_FONT_SIZE = 5.0F;
   private static final float INITIAL_ERROR_FONT_SIZE = 4.5F;
   private static final float INITIAL_HEADER_FONT_SIZE = 6.5F;
   private static final int INITIAL_MAX_NAME_LENGTH = 22;
   private final sg.ClickGuiLayout layout = new sg.ClickGuiLayout();
   private final sg.UiOpacityLayer opacityLayer = new sg.UiOpacityLayer();
   private final Animation openAnimation;
   private final Map<String, Animation> controlAnimations;
   private final EqualizerConfigManager equalizerConfigManager;
   private final Screen previousScreen;
   private boolean closing;
   private boolean resizing;
   private float scale;
   private final Map<String, float[]> hitBoxes;
   private final Animation[] gainAnimations;
   private final Animation preampAnimation;
   private final List<EqualizerGui.Row> presetRows;
   private EqualizerGui.Drag dragMode;
   private int draggedBandIndex;
   private String pressedButton;
   private float scrollOffset;
   private float targetScrollOffset;
   private float maxScrollOffset;
   private String presetName;
   private int cursorIndex;
   private int selectionAnchor;
   private boolean nameFocused;
   private final Animation caretAnimation;
   private boolean caretInitialized;
   private long lastNameClickMillis;
   private float nameTextX;
   private float nameTextCenterY;
   private long lastInvalidNameMillis;
   private static final float INITIAL_MIN_SCALE = 0.9F;
   private static final float INITIAL_MAX_SCALE = 1.6F;
   private static final float INITIAL_SCALE_STEP = 0.1F;
   private static final String SCREEN_TITLE = "Equalizer";
   private static final long OPEN_DURATION_MILLIS = 320L;
   private static final long PREAMP_DURATION_MILLIS = 260L;
   private static final long CARET_DURATION_MILLIS = 90L;
   private static final long GAIN_DURATION_MILLIS = 260L;
   private static final String SCALE_FILENAME = "equalizer_gui.txt";
   private static final String SCALE_WHITESPACE_REGEX = "\\s+";
   private static final String SCALE_FORMAT = "%.2f";
   private static final float MIN_SCALE = 0.9F;
   private static final float MAX_SCALE = 1.6F;
   private static final float BACKGROUND_ALPHA_SCALE = 120.0F;
   private static final float BACKGROUND_X = -1.0F;
   private static final float BACKGROUND_Y = -1.0F;
   private static final float CLOSE_THRESHOLD = 0.01F;
   private static final float PANEL_WIDTH = 386.0F;
   private static final float PANEL_HEIGHT = 220.0F;
   private static final float CENTER_X_DIVISOR = 4.0F;
   private static final float CENTER_Y_DIVISOR = 4.0F;
   private static final float SCROLL_SMOOTHING = 0.25F;
   private static final float SCROLL_SNAP_DISTANCE = 0.05F;
   private static final float OPEN_SCALE_EXPANSION = 0.11F;
   private static final float PANEL_RADIUS = 8.0F;
   private static final float HEADER_HEIGHT = 25.0F;
   private static final float HEADER_RADIUS = 8.0F;
   private static final float CONTENT_HEADER_HEIGHT = 25.0F;
   private static final float CONTENT_TOP_PADDING = 10.0F;
   private static final float FADERS_LEFT_PADDING = 10.0F;
   private static final float FADERS_WIDTH = 256.0F;
   private static final float PRESETS_LEFT_PADDING = 10.0F;
   private static final float PRESETS_FADERS_WIDTH = 256.0F;
   private static final float PRESETS_GAP = 8.0F;
   private static final float PRESETS_RIGHT_PADDING = 10.0F;
   private static final float PRESETS_RESERVED_FADERS_WIDTH = 256.0F;
   private static final float PRESETS_WIDTH_GAP = 8.0F;
   private static final float PRESETS_BOTTOM_PADDING = 10.0F;
   private static final float HEADER_FONT_SIZE = 6.5F;
   private static final float HEADER_CENTER_HEIGHT = 25.0F;
   private static final String HEADER_ICON = "E";
   private static final float HEADER_ICON_PADDING = 10.0F;
   private static final float HEADER_ICON_Y_OFFSET = 0.5F;
   private static final float HEADER_TEXT_PADDING = 10.0F;
   private static final String HEADER_MEASURE_ICON = "E";
   private static final float HEADER_TEXT_GAP = 5.0F;
   private static final String HEADER_TEXT = "Эквалайзер";
   private static final float CLOSE_SIZE = 14.0F;
   private static final float CLOSE_RIGHT_PADDING = 10.0F;
   private static final String CLOSE_HIT_KEY = "close";
   private static final String CLOSE_ANIMATION_KEY = "close";
   private static final long CLOSE_HOVER_DURATION_MILLIS = 150L;
   private static final float MIN_CLOSE_HOVER = 0.01F;
   private static final float CLOSE_HOVER_RADIUS = 4.0F;
   private static final float CLOSE_HOVER_ALPHA = 0.16F;
   private static final float CLOSE_ICON_SIZE = 6.0F;
   private static final String CLOSE_GLYPH = "L";
   private static final String POWER_OFF_TEXT = "Выключить";
   private static final String POWER_ON_TEXT = "Включить";
   private static final float POWER_HEIGHT = 13.0F;
   private static final float POWER_MEASURE_FONT_SIZE = 5.0F;
   private static final String POWER_MEASURE_TEXT = "Выключить";
   private static final float POWER_TEXT_WIDTH_PADDING = 16.0F;
   private static final float POWER_CLOSE_GAP = 6.0F;
   private static final String POWER_HIT_KEY = "power";
   private static final String POWER_STATE_ANIMATION_KEY = "power";
   private static final long POWER_STATE_DURATION_MILLIS = 240L;
   private static final String POWER_HOVER_ANIMATION_KEY = "powerHover";
   private static final long POWER_HOVER_DURATION_MILLIS = 150L;
   private static final String POWER_PRESS_ANIMATION_KEY = "powerPress";
   private static final String POWER_PRESS_BUTTON_KEY = "power";
   private static final long POWER_PRESS_DURATION_MILLIS = 90L;
   private static final float POWER_TINT_BASE_ALPHA = 45.0F;
   private static final float POWER_TINT_HOVER_ALPHA = 25.0F;
   private static final float POWER_PRESS_DARKEN = 0.18F;
   private static final float POWER_PRESS_SCALE = 0.03F;
   private static final float POWER_OUTLINE_HOVER_WEIGHT = 0.6F;
   private static final float POWER_OUTLINE_WIDTH = 0.5F;
   private static final float POWER_TEXT_SIZE = 5.0F;
   private static final float FADER_COLUMN_GAP = 4.0F;
   private static final float FADER_TOP_PADDING = 12.0F;
   private static final float FADER_HEIGHT = 100.0F;
   private static final float ERROR_FONT_SIZE = 4.5F;
   private static final float ERROR_Y_OFFSET = 16.0F;
   private static final float PREAMP_Y_OFFSET = 26.0F;
   private static final float ACTION_Y_OFFSET = 20.0F;
   private static final float TRACK_WIDTH = 4.0F;
   private static final float THUMB_WIDTH = 14.0F;
   private static final float THUMB_HEIGHT = 6.0F;
   private static final float FADER_HIT_PADDING = 8.0F;
   private static final long FADER_HOVER_DURATION_MILLIS = 150L;
   private static final float MIN_FADER_HOVER = 0.01F;
   private static final float FADER_HOVER_EXTRA_HEIGHT = 24.0F;
   private static final float FADER_HOVER_RADIUS = 4.0F;
   private static final float FADER_HOVER_ALPHA = 10.0F;
   private static final float GAIN_DB_MIN = -12.0F;
   private static final float GAIN_DB_RANGE = 24.0F;
   private static final float GAIN_COLOR_NORMALIZER = 3.0F;
   private static final float GAIN_FONT_SIZE = 5.0F;
   private static final float GAIN_LABEL_Y_OFFSET = 4.0F;
   private static final float FADER_TRACK_WIDTH = 4.0F;
   private static final float FADER_TRACK_RADIUS_SCALE = 4.0F;
   private static final float MIN_GAIN_FILL_HEIGHT = 0.6F;
   private static final float GAIN_FILL_WIDTH = 4.0F;
   private static final float GAIN_FILL_RADIUS_SCALE = 4.0F;
   private static final float GAIN_FILL_ALPHA = 0.85F;
   private static final float ZERO_LINE_HALF_WIDTH = 5.0F;
   private static final float ZERO_LINE_Y_OFFSET = 0.5F;
   private static final float ZERO_LINE_WIDTH = 10.0F;
   private static final float ZERO_LINE_RADIUS = 0.5F;
   private static final float ZERO_LINE_ALPHA = 0.22F;
   private static final float THUMB_HOVER_SCALE = 0.12F;
   private static final float THUMB_OUTLINE_BASE_ALPHA = 0.35F;
   private static final float THUMB_OUTLINE_HOVER_ALPHA = 0.45F;
   private static final float THUMB_OUTLINE_WIDTH = 0.5F;
   private static final float FREQUENCY_Y_OFFSET = 8.0F;
   private static final float FREQUENCY_FONT_SIZE = 5.0F;
   private static final float FREQUENCY_MIN_HIGHLIGHT = 0.35F;
   private static final String PREAMP_LABEL = "Громкость";
   private static final float PREAMP_MEASURE_FONT_SIZE = 5.0F;
   private static final float PREAMP_LABEL_GAP = 8.0F;
   private static final float PREAMP_PERCENT_RESERVED_WIDTH = 26.0F;
   private static final float PREAMP_PERCENT_GAP = 8.0F;
   private static final float PREAMP_TRACK_Y_OFFSET = 4.0F;
   private static final String PREAMP_HIT_KEY = "preamp";
   private static final float PREAMP_HIT_WIDTH_PADDING = 4.0F;
   private static final float PREAMP_HIT_HEIGHT = 12.0F;
   private static final float PREAMP_HOVER_WIDTH_PADDING = 4.0F;
   private static final float PREAMP_HOVER_HEIGHT = 12.0F;
   private static final String PREAMP_ANIMATION_KEY = "preamp";
   private static final long PREAMP_HOVER_DURATION_MILLIS = 150L;
   private static final float PREAMP_LABEL_FONT_SIZE = 5.0F;
   private static final float PREAMP_LABEL_Y_OFFSET = 5.0F;
   private static final float PREAMP_TRACK_HEIGHT = 2.5F;
   private static final float PREAMP_TRACK_RADIUS = 1.25F;
   private static final float PREAMP_FILL_HEIGHT = 2.5F;
   private static final float PREAMP_FILL_RADIUS = 1.25F;
   private static final float PREAMP_THUMB_BASE_HEIGHT = 6.0F;
   private static final float PREAMP_THUMB_HOVER_HEIGHT = 1.5F;
   private static final float PREAMP_THUMB_X_OFFSET = 1.5F;
   private static final float PREAMP_THUMB_Y_OFFSET = 1.25F;
   private static final float PREAMP_THUMB_WIDTH = 3.0F;
   private static final float PREAMP_THUMB_RADIUS = 1.5F;
   private static final float PREAMP_PERCENT_SCALE = 100.0F;
   private static final float PREAMP_PERCENT_FONT_SIZE = 5.0F;
   private static final float PREAMP_PERCENT_MEASURE_SIZE = 5.0F;
   private static final float PREAMP_PERCENT_Y_OFFSET = 5.0F;
   private static final float ACTION_HEIGHT = 16.0F;
   private static final float ACTION_GAP = 6.0F;
   private static final String RESET_HIT_KEY = "reset";
   private static final String RESET_GLYPH = "t";
   private static final String RESET_TEXT = "Сбросить";
   private static final String TEST_HIT_KEY = "test";
   private static final String TEST_GLYPH = "r";
   private static final String TEST_TEXT = "Проверить";
   private static final float PRESETS_HEADING_SIZE = 5.0F;
   private static final String PRESETS_HEADING_TEXT = "Пресеты";
   private static final float PRESETS_NAME_RESERVED_HEIGHT = 16.0F;
   private static final float PRESETS_FOOTER_GAP = 5.0F;
   private static final float PRESETS_SAVE_RESERVED_HEIGHT = 15.0F;
   private static final float PRESETS_LIST_Y_OFFSET = 12.0F;
   private static final float PRESETS_LIST_TOP_PADDING = 12.0F;
   private static final float PRESETS_LIST_BOTTOM_PADDING = 5.0F;
   private static final String PRESETS_LIST_HIT_KEY = "list";
   private static final float PRESET_ROW_HEIGHT = 17.0F;
   private static final float PRESET_ROW_GAP = 3.0F;
   private static final String SCROLLBAR_ANIMATION_KEY = "bar";
   private static final float MIN_SCROLL_RANGE = 0.5F;
   private static final long SCROLLBAR_DURATION_MILLIS = 200L;
   private static final float SCROLLBAR_WIDTH = 2.5F;
   private static final float SCROLLBAR_GAP = 4.0F;
   private static final float MIN_VISIBLE_ROW_HEIGHT = 0.5F;
   private static final float MIN_SCROLLBAR_OPACITY = 0.01F;
   private static final float MIN_SCROLLBAR_THUMB_HEIGHT = 14.0F;
   private static final float SCROLLBAR_ZERO_RANGE_THRESHOLD = 0.5F;
   private static final String SCROLLBAR_HIT_KEY = "bar";
   private static final float SCROLLBAR_HIT_WIDTH_PADDING = 4.0F;
   private static final float NAME_FIELD_HEIGHT = 16.0F;
   private static final String SAVE_HIT_KEY = "save";
   private static final String SAVE_GLYPH = "S";
   private static final String SAVE_TEXT = "Сохранить";
   private static final float SAVE_Y_OFFSET = 21.0F;
   private static final float SAVE_HEIGHT = 15.0F;
   private static final long PRESET_SELECTED_DURATION_MILLIS = 220L;
   private static final long PRESET_HOVER_DURATION_MILLIS = 160L;
   private static final float PRESET_EXIT_SHIFT = 8.0F;
   private static final float PRESET_FILL_RADIUS = 5.0F;
   private static final float MIN_PRESET_HOVER = 0.01F;
   private static final float PRESET_HOVER_RADIUS = 5.0F;
   private static final float PRESET_HOVER_ALPHA = 10.0F;
   private static final float MIN_PRESET_SELECTED_OUTLINE = 0.01F;
   private static final float PRESET_OUTLINE_RADIUS = 5.0F;
   private static final float PRESET_OUTLINE_ALPHA = 255.0F;
   private static final float PRESET_OUTLINE_WIDTH = 0.5F;
   private static final float MIN_PRESET_SELECTED_BAR = 0.01F;
   private static final float PRESET_SELECTED_BAR_HEIGHT_SCALE = 0.55F;
   private static final float PRESET_TEXT_LEFT_PADDING = 7.0F;
   private static final float PRESET_SELECTED_TEXT_SHIFT = 3.0F;
   private static final float PRESET_TEXT_RIGHT_PADDING = 6.0F;
   private static final float PRESET_DELETE_SIZE = 11.0F;
   private static final long PRESET_DELETE_DURATION_MILLIS = 150L;
   private static final float MIN_PRESET_DELETE_HOVER = 0.01F;
   private static final float PRESET_DELETE_RADIUS = 3.0F;
   private static final float PRESET_DELETE_ALPHA = 0.18F;
   private static final float PRESET_DELETE_FONT_SIZE = 4.5F;
   private static final String PRESET_DELETE_GLYPH = "s";
   private static final float PRESET_DELETE_ROW_HOVER_WEIGHT = 0.35F;
   private static final float PRESET_DELETE_TEXT_GAP = 4.0F;
   private static final float PRESET_NAME_TRUNCATE_SIZE = 5.0F;
   private static final float PRESET_NAME_FONT_SIZE = 5.0F;
   private static final float NAME_FONT_SIZE = 5.0F;
   private static final String NAME_HIT_KEY = "field";
   private static final String NAME_FOCUS_ANIMATION_KEY = "field";
   private static final long NAME_FOCUS_DURATION_MILLIS = 150L;
   private static final String NAME_HOVER_ANIMATION_KEY = "fieldHover";
   private static final long NAME_HOVER_DURATION_MILLIS = 150L;
   private static final String INVALID_NAME_ANIMATION_KEY = "badName";
   private static final long INVALID_NAME_FLASH_MILLIS = 700L;
   private static final long INVALID_NAME_DURATION_MILLIS = 260L;
   private static final String NAME_SELECTION_ANIMATION_KEY = "fieldSel";
   private static final long NAME_SELECTION_DURATION_MILLIS = 120L;
   private static final float NAME_FILL_RADIUS = 4.0F;
   private static final float NAME_OUTLINE_HOVER_WEIGHT = 0.5F;
   private static final float NAME_OUTLINE_RADIUS = 4.0F;
   private static final float NAME_OUTLINE_WIDTH = 0.5F;
   private static final float NAME_TEXT_LEFT_PADDING = 6.0F;
   private static final String NAME_PLACEHOLDER = "Название";
   private static final float NAME_PLACEHOLDER_ALPHA = 0.7F;
   private static final float MIN_SELECTION_OPACITY = 0.01F;
   private static final float SELECTION_TOP_PADDING = 3.0F;
   private static final float SELECTION_VERTICAL_PADDING = 6.0F;
   private static final float SELECTION_ALPHA_SCALE = 90.0F;
   private static final long CARET_BLINK_MILLIS = 500L;
   private static final long CARET_BLINK_PERIODS = 2L;
   private static final float CARET_DIM_ALPHA = 0.25F;
   private static final float CARET_MOVING_THRESHOLD = 0.5F;
   private static final float CARET_X_OFFSET = 0.5F;
   private static final float CARET_TOP_PADDING = 3.5F;
   private static final float CARET_WIDTH = 0.8F;
   private static final float CARET_VERTICAL_PADDING = 7.0F;
   private static final float CARET_ALPHA_SCALE = 255.0F;
   private static final long BUTTON_HOVER_DURATION_MILLIS = 150L;
   private static final long BUTTON_PRESS_DURATION_MILLIS = 90L;
   private static final float BUTTON_HOVER_ALPHA = 0.1F;
   private static final float MIN_BUTTON_PRESS = 0.001F;
   private static final float BUTTON_PRESS_DARKEN = 0.22F;
   private static final float BUTTON_ACCENT_OUTLINE_BASE_ALPHA = 0.55F;
   private static final float BUTTON_ACCENT_OUTLINE_HOVER_ALPHA = 0.45F;
   private static final float BUTTON_PRESS_SCALE = 0.03F;
   private static final float BUTTON_FILL_RADIUS = 4.0F;
   private static final float BUTTON_OUTLINE_RADIUS = 4.0F;
   private static final float BUTTON_OUTLINE_WIDTH = 0.5F;
   private static final float BUTTON_FONT_SIZE = 5.0F;
   private static final float BUTTON_ICON_TEXT_GAP = 4.0F;
   private static final float BUTTON_ACCENT_MIN_TEXT_HIGHLIGHT = 0.6F;
   private static final float BUTTON_ICON_Y_OFFSET = 0.5F;
   private static final float BUTTON_TEXT_X_GAP = 4.0F;
   private static final String CLICK_CLOSE_KEY = "close";
   private static final String CLICK_POWER_KEY = "power";
   private static final String CLICK_RESET_KEY = "reset";
   private static final String CLICK_TEST_KEY = "test";
   private static final String CLICK_SAVE_KEY = "save";
   private static final String CLICK_NAME_KEY = "field";
   private static final long NAME_DOUBLE_CLICK_MILLIS = 300L;
   private static final String CLICK_PREAMP_KEY = "preamp";
   private static final String CLICK_SCROLLBAR_KEY = "bar";
   private static final String RELEASE_CLOSE_KEY = "close";
   private static final String RELEASE_POWER_KEY = "power";
   private static final String RELEASE_RESET_KEY = "reset";
   private static final String RELEASE_TEST_KEY = "test";
   private static final String RELEASE_SAVE_KEY = "save";
   private static final float SCALE_INCREMENT = 0.1F;
   private static final float SCALE_DECREMENT = -0.1F;
   private static final float GAIN_SCROLL_STEP = 0.5F;
   private static final float MIN_LIST_SCROLL_RANGE = 0.5F;
   private static final float LIST_SCROLL_PIXELS = 24.0F;
   private static final float CURSOR_MEASURE_FONT_SIZE = 5.0F;
   private static final float GAIN_DRAG_THUMB_HEIGHT = 6.0F;
   private static final String PREAMP_DRAG_KEY = "preamp";
   private static final float PREAMP_ROUND_SCALE = 100.0F;
   private static final float PREAMP_ROUND_DIVISOR = 100.0F;
   private static final String SCROLL_DRAG_LIST_KEY = "list";
   private static final float MIN_SCROLL_DRAG_RANGE = 0.5F;
   private static final float MOUSE_CENTER_X_DIVISOR = 4.0F;
   private static final float MOUSE_CENTER_Y_DIVISOR = 4.0F;
   private static final String LIST_CONTAINS_KEY = "list";
   private static final float ZERO_GAIN_THRESHOLD = 0.05F;
   private static final String ZERO_GAIN_TEXT = "0";
   private static final String GAIN_FORMAT = "%.1f";
   private static final String GAIN_INTEGER_SUFFIX = ".0";
   private static final float MIN_DELETED_ROW_VISIBILITY = 0.01F;
   private static final String NULL_ARGUMENT_MESSAGE = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String NULL_CLIENT_ARGUMENT = "client";
   private static final String NULL_GRAPHICS_ARGUMENT = "g";
   private static final String NULL_OWNER_NAME = "britva/client/screen/equalizer/EqualizerGui";
   private static final String NULL_RESIZE_METHOD = "resize";
   private static final String NULL_BACKGROUND_METHOD = "renderMenuBackground";
   private static final String NULL_RENDER_METHOD = "render";

   private Vector2f transformMouse(double mouseX, double mouseY) {
      float centerX = mc.getWindow().getScreenWidth() / MOUSE_CENTER_X_DIVISOR;
      float centerY = mc.getWindow().getScreenHeight() / MOUSE_CENTER_Y_DIVISOR;
      return GuiTransform.scaleMouseAround(
         mouseX, mouseY, centerX, centerY, this.getOpenScale(this.openAnimation.getValue())
      );
   }

   private boolean isInsidePresetList(Vector2f mouse) {
      float[] listBox = this.hitBoxes.get(LIST_CONTAINS_KEY);
      return listBox != null
         && this.contains(
            mouse.x,
            mouse.y,
            listBox[0],
            listBox[1],
            listBox[2],
            listBox[3]
         );
   }

   @Override
   public boolean passesGameInput() {
      return false;
   }

   private boolean hasNameSelection() {
      return this.cursorIndex != this.selectionAnchor;
   }

   private void releaseMouse() {
      if (this.minecraft != null) {
         if (this.minecraft.mouseHandler.isMouseGrabbed()) {
            this.minecraft.mouseHandler.releaseMouse();
            KeyMapping.releaseAll();
         }
      }
   }

   public static boolean isNameFocused() {
      return Minecraft.getInstance().screen instanceof EqualizerGui screen && screen.nameFocused;
   }

   private boolean isControlDown() {
      long windowHandle = mc.getWindow().getWindow();
      return GLFW.glfwGetKey(windowHandle, 341) == 1 || GLFW.glfwGetKey(windowHandle, 345) == 1;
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
      float scale = this.scale;
      int alphaByte = 255;
      this.layout
         .getTheme()
         .drawPanel(x, y, width, height, PANEL_RADIUS * scale, 1.0F);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         HEADER_HEIGHT * scale,
         HEADER_RADIUS * scale,
         this.layout.secondarySurface(alphaByte)
      );
      this.renderHeader(
         x, y, width, mouseX, mouseY, alphaByte
      );
      float contentY = y + CONTENT_HEADER_HEIGHT * scale + CONTENT_TOP_PADDING * scale;
      this.renderFaders(
         x + FADERS_LEFT_PADDING * scale,
         contentY,
         FADERS_WIDTH * scale,
         mouseX,
         mouseY,
         alphaByte
      );
      this.renderPresets(
         graphics,
         x + PRESETS_LEFT_PADDING * scale + PRESETS_FADERS_WIDTH * scale + PRESETS_GAP * scale,
         contentY,
         width - PRESETS_RIGHT_PADDING * scale * 2.0F - PRESETS_RESERVED_FADERS_WIDTH * scale - PRESETS_WIDTH_GAP * scale,
         y + height - PRESETS_BOTTOM_PADDING * scale - contentY,
         mouseX,
         mouseY,
         alphaByte
      );
   }

   private void renderNameField(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float scale = this.scale;
      float fontSize = NAME_FONT_SIZE * scale;
      this.hitBoxes.put(NAME_HIT_KEY, new float[]{x, y, width, height});
      float focusProgress = this.animateControl(NAME_FOCUS_ANIMATION_KEY, this.nameFocused ? 1.0F : 0.0F, NAME_FOCUS_DURATION_MILLIS);
      float hoverProgress = this.animateControl(
         NAME_HOVER_ANIMATION_KEY,
         this.contains(mouseX, mouseY, x, y, width, height)
            ? 1.0F
            : 0.0F,
         NAME_HOVER_DURATION_MILLIS
      );
      float invalidProgress = this.animateControl(INVALID_NAME_ANIMATION_KEY, System.currentTimeMillis() - this.lastInvalidNameMillis < INVALID_NAME_FLASH_MILLIS ? 1.0F : 0.0F, INVALID_NAME_DURATION_MILLIS);
      float selectionProgress = this.animateControl(NAME_SELECTION_ANIMATION_KEY, this.hasNameSelection() ? 1.0F : 0.0F, NAME_SELECTION_DURATION_MILLIS);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         NAME_FILL_RADIUS * scale,
         this.layout.getTheme().controlSurface(alphaByte)
      );
      int outlineColor = ColorUtils.lerp(
         this.layout.panelOutline(alphaByte),
         this.layout.getTheme().animatedPaletteColor(alphaByte),
         Math.max(focusProgress, hoverProgress * NAME_OUTLINE_HOVER_WEIGHT)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         NAME_OUTLINE_RADIUS * scale,
         ColorUtils.lerp(outlineColor, ColorUtils.argb(215, 70, 70, alphaByte), invalidProgress),
         NAME_OUTLINE_WIDTH * scale
      );
      this.nameTextX = x + NAME_TEXT_LEFT_PADDING * scale;
      this.nameTextCenterY = y + height / 2.0F;
      boolean empty = this.presetName.isEmpty();
      String text = empty ? NAME_PLACEHOLDER : this.presetName;
      int textColor = ColorUtils.lerp(
         empty ? this.layout.subduedTextColor(Math.round(alphaByte * NAME_PLACEHOLDER_ALPHA)) : this.layout.white(alphaByte),
         ColorUtils.argb(235, 90, 90, alphaByte),
         invalidProgress
      );
      if (selectionProgress > MIN_SELECTION_OPACITY && !empty) {
         float selectionX = this.nameTextX + this.measureTextWidth(this.presetName.substring(0, this.getSelectionStart()), fontSize);
         float selectionWidth = this.measureTextWidth(this.presetName.substring(this.getSelectionStart(), this.getSelectionEnd()), fontSize);
         sg.ShaderGuiDrawing.Rounded.draw(
            selectionX - 1.0F * scale,
            y + SELECTION_TOP_PADDING * scale,
            selectionWidth + 2.0F * scale,
            height - SELECTION_VERTICAL_PADDING * scale,
            2.0F * scale,
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(SELECTION_ALPHA_SCALE * selectionProgress))
         );
      }

      Fonts.SUS_MEDIUM.get(fontSize).drawStringVerticallyCentered(text, this.nameTextX, this.nameTextCenterY, textColor);
      if (this.nameFocused && !this.hasNameSelection()) {
         float caretTargetX = this.nameTextX + this.measureTextWidth(this.presetName.substring(0, Math.min(this.cursorIndex, this.presetName.length())), fontSize);
         if (!this.caretInitialized) {
            this.caretAnimation.snapTo(caretTargetX);
            this.caretInitialized = true;
         }

         this.caretAnimation.animateTo(caretTargetX);
         float blinkAlpha = System.currentTimeMillis() / CARET_BLINK_MILLIS % CARET_BLINK_PERIODS == 0L ? 1.0F : CARET_DIM_ALPHA;
         float caretAlpha = Math.abs(caretTargetX - this.caretAnimation.getValue()) > CARET_MOVING_THRESHOLD ? 1.0F : blinkAlpha;
         sg.ShaderGuiDrawing.Rounded.draw(
            this.caretAnimation.getValue() + CARET_X_OFFSET * scale,
            y + CARET_TOP_PADDING * scale,
            CARET_WIDTH * scale,
            height - CARET_VERTICAL_PADDING * scale,
            0.0F,
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(CARET_ALPHA_SCALE * caretAlpha))
         );
      }
   }

   private String formatGain(float gain) {
      if (Math.abs(gain) < ZERO_GAIN_THRESHOLD) {
         return ZERO_GAIN_TEXT;
      }

      String formatted = String.format(Locale.US, GAIN_FORMAT, gain);
      if (formatted.endsWith(GAIN_INTEGER_SUFFIX)) {
         formatted = formatted.substring(0, formatted.length() - 2);
      }

      return gain > 0.0F ? "+" + formatted : formatted;
   }

   private static Path getScalePath() {
      return Path.of(clientDirectory.getPath(), SCALE_FILENAME);
   }

   public static void toggleScreen() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.screen instanceof EqualizerGui screen) {
         screen.onClose();
      } else {
         minecraft.setScreen(new EqualizerGui(minecraft.screen));
      }
   }

   private int getSelectionStart() {
      return Math.min(this.cursorIndex, this.selectionAnchor);
   }

   private boolean contains(
      float mouseX,
      float mouseY,
      float x,
      float y,
      float width,
      float height
   ) {
      return mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + height;
   }

   private void playTestSound() {
      if (mc.getSoundManager() != null) {
         mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 1.0F));
      }
   }

   @Override
   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double dragX, double dragY
   ) {
      if (this.dragMode == EqualizerGui.Drag.NONE) {
         return false;
      }

      Vector2f mouse = this.transformMouse(mouseX, mouseY);
      switch (this.dragMode) {
         case GAIN:
            this.dragGain(mouse.y);
            break;
         case PREAMP:
            this.dragPreamp(mouse.x);
            break;
         case SCROLL:
            this.dragScrollbar(mouse.y);
            break;
         case FIELD:
            this.cursorIndex = this.hitNameCharacter(mouse.x);
      }

      return true;
   }

   private int getSelectionEnd() {
      return Math.max(this.cursorIndex, this.selectionAnchor);
   }

   private void renderHeader(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float scale = this.scale;
      float fontSize = HEADER_FONT_SIZE * scale;
      float centerY = y + HEADER_CENTER_HEIGHT * scale / 2.0F;
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawStringVerticallyCentered(
            HEADER_ICON,
            x + HEADER_ICON_PADDING * scale,
            centerY - HEADER_ICON_Y_OFFSET * scale,
            this.layout.getTheme().animatedPaletteColor(alphaByte)
         );
      float titleX = x
         + HEADER_TEXT_PADDING * scale
         + Fonts.ICONS_NEW.get(fontSize).stringWidth(HEADER_MEASURE_ICON)
         + HEADER_TEXT_GAP * scale;
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(HEADER_TEXT, titleX, centerY, this.layout.white(alphaByte));
      float closeSize = CLOSE_SIZE * scale;
      float closeX = x + width - CLOSE_RIGHT_PADDING * scale - closeSize;
      float closeY = centerY - closeSize / 2.0F;
      this.hitBoxes.put(CLOSE_HIT_KEY, new float[]{closeX, closeY, closeSize, closeSize});
      float closeHover = this.animateControl(
         CLOSE_ANIMATION_KEY,
         this.contains(
               mouseX,
               mouseY,
               closeX,
               closeY,
               closeSize,
               closeSize
            )
            ? 1.0F
            : 0.0F,
         CLOSE_HOVER_DURATION_MILLIS
      );
      if (closeHover > MIN_CLOSE_HOVER) {
         sg.ShaderGuiDrawing.Rounded.draw(
            closeX,
            closeY,
            closeSize,
            closeSize,
            CLOSE_HOVER_RADIUS * scale,
            ColorUtils.argb(235, 90, 90, Math.round(alphaByte * CLOSE_HOVER_ALPHA * closeHover))
         );
      }

      Fonts.ICONS_NEW
         .get(CLOSE_ICON_SIZE * scale)
         .drawStringCenteredBoth(
            CLOSE_GLYPH,
            closeX + closeSize / 2.0F,
            closeY + closeSize / 2.0F,
            ColorUtils.lerp(
               this.layout.subduedTextColor(alphaByte), ColorUtils.argb(255, 120, 120, alphaByte), closeHover
            )
         );
      boolean enabled = this.isEqualizerEnabled();
      String powerText = enabled ? POWER_OFF_TEXT : POWER_ON_TEXT;
      float powerHeight = POWER_HEIGHT * scale;
      float powerWidth = Fonts.SUS_MEDIUM.get(POWER_MEASURE_FONT_SIZE * scale).stringWidth(POWER_MEASURE_TEXT) + POWER_TEXT_WIDTH_PADDING * scale;
      float powerX = closeX - POWER_CLOSE_GAP * scale - powerWidth;
      float powerY = centerY - powerHeight / 2.0F;
      this.hitBoxes.put(POWER_HIT_KEY, new float[]{powerX, powerY, powerWidth, powerHeight});
      float powerProgress = this.animateControl(POWER_STATE_ANIMATION_KEY, enabled ? 1.0F : 0.0F, POWER_STATE_DURATION_MILLIS);
      float powerHover = this.animateControl(
         POWER_HOVER_ANIMATION_KEY,
         this.contains(
               mouseX,
               mouseY,
               powerX,
               powerY,
               powerWidth,
               powerHeight
            )
            ? 1.0F
            : 0.0F,
         POWER_HOVER_DURATION_MILLIS
      );
      float powerPress = this.animateControl(POWER_PRESS_ANIMATION_KEY, POWER_PRESS_BUTTON_KEY.equals(this.pressedButton) ? 1.0F : 0.0F, POWER_PRESS_DURATION_MILLIS);
      int powerFill = ColorUtils.lerp(
         this.layout.baseSurface(alphaByte),
         ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(POWER_TINT_BASE_ALPHA + POWER_TINT_HOVER_ALPHA * powerHover)),
         powerProgress
      );
      powerFill = ColorUtils.lerp(
         powerFill, ColorUtils.argb(0, 0, 0, alphaByte), POWER_PRESS_DARKEN * powerPress
      );
      float pressScale = 1.0F - POWER_PRESS_SCALE * powerPress;
      float pressedWidth = powerWidth * pressScale;
      float pressedHeight = powerHeight * pressScale;
      float pressedX = powerX + (powerWidth - pressedWidth) / 2.0F;
      float pressedY = powerY + (powerHeight - pressedHeight) / 2.0F;
      sg.ShaderGuiDrawing.Rounded.draw(
         pressedX,
         pressedY,
         pressedWidth,
         pressedHeight,
         pressedHeight / 2.0F,
         powerFill
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         pressedX,
         pressedY,
         pressedWidth,
         pressedHeight,
         pressedHeight / 2.0F,
         ColorUtils.lerp(
            this.layout.panelOutline(alphaByte),
            this.layout.getTheme().animatedPaletteColor(alphaByte),
            Math.max(powerProgress, powerHover * POWER_OUTLINE_HOVER_WEIGHT)
         ),
         POWER_OUTLINE_WIDTH * scale
      );
      Fonts.SUS_MEDIUM
         .get(POWER_TEXT_SIZE * scale)
         .drawStringCenteredBoth(
            powerText,
            powerX + powerWidth / 2.0F,
            centerY,
            ColorUtils.lerp(
               this.layout.subduedTextColor(alphaByte),
               this.layout.white(alphaByte),
               Math.max(powerProgress, powerHover)
            )
         );
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
      Vector2f mouse = this.transformMouse(mouseX, mouseY);
      if (this.isControlDown()) {
         float previousScale = this.scale;
         this.scale = clampScale(this.scale + (verticalScroll > 0.0 ? SCALE_INCREMENT : SCALE_DECREMENT));
         if (this.scale != previousScale) {
            this.saveScale();
         }

         return true;
      } else {
         for (EqualizerBand band : EqualizerBand.BANDS) {
            if (this.isHit("fader" + band.ordinal(), mouse)) {
               this.equalizerConfigManager
                  .getLiveProfile()
                  .setGain(
                     band,
                     this.equalizerConfigManager.getLiveProfile().getGain(band) + (float)Math.signum(verticalScroll) * GAIN_SCROLL_STEP
                  );
               this.equalizerConfigManager.applyLiveProfile();
               return true;
            }
         }

         if (this.isInsidePresetList(mouse) && this.maxScrollOffset > MIN_LIST_SCROLL_RANGE) {
            this.targetScrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, this.targetScrollOffset - (float)verticalScroll * LIST_SCROLL_PIXELS * this.scale));
            return true;
         } else {
            return true;
         }
      }
   }

   private boolean isHit(String key, Vector2f mouse) {
      float[] box = this.hitBoxes.get(key);
      return box != null
         && this.contains(
            mouse.x,
            mouse.y,
            box[0],
            box[1],
            box[2],
            box[3]
         );
   }

   private static float readSavedScale() {
      try {
         Path scalePath = getScalePath();
         return !Files.exists(scalePath)
            ? 1.0F
            : clampScale(Float.parseFloat(Files.readString(scalePath).trim().split(SCALE_WHITESPACE_REGEX)[0]));
      } catch (Exception ignoredReadFailure) {
         return 1.0F;
      }
   }

   private Equalizer getEqualizerModule() {
      return Modules.getInstance().get(Equalizer.class);
   }

   private void renderPresets(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float scale = this.scale;
      Fonts.SUS_MEDIUM
         .get(PRESETS_HEADING_SIZE * scale)
         .drawString(PRESETS_HEADING_TEXT, x, y, this.layout.subduedTextColor(alphaByte));
      float footerHeight = PRESETS_NAME_RESERVED_HEIGHT * scale + PRESETS_FOOTER_GAP * scale + PRESETS_SAVE_RESERVED_HEIGHT * scale;
      float listY = y + PRESETS_LIST_Y_OFFSET * scale;
      float listHeight = height
         - PRESETS_LIST_TOP_PADDING * scale
         - footerHeight
         - PRESETS_LIST_BOTTOM_PADDING * scale;
      this.hitBoxes.put(PRESETS_LIST_HIT_KEY, new float[]{x, listY, width, listHeight});
      float rowHeight = PRESET_ROW_HEIGHT * scale;
      float rowGap = PRESET_ROW_GAP * scale;
      float contentHeight = 0.0F;

      for (EqualizerGui.Row row : this.presetRows) {
         contentHeight += (rowHeight + rowGap) * row.visibilityAnimation.getValue();
      }

      if (contentHeight > 0.0F) {
         contentHeight -= rowGap;
      }

      this.maxScrollOffset = Math.max(0.0F, contentHeight - listHeight);
      this.targetScrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, this.targetScrollOffset));
      float scrollbarProgress = this.animateControl(SCROLLBAR_ANIMATION_KEY, this.maxScrollOffset > MIN_SCROLL_RANGE ? 1.0F : 0.0F, SCROLLBAR_DURATION_MILLIS);
      float scrollbarWidth = SCROLLBAR_WIDTH * scale;
      float rowWidth = width
         - (scrollbarWidth + SCROLLBAR_GAP * scale) * scrollbarProgress;
      this.layout.enableScissor(graphics, x, listY, width, listHeight);

      try {
         float rowY = listY - this.scrollOffset;

         for (EqualizerGui.Row presetRow : this.presetRows) {
            float rowVisibility = presetRow.visibilityAnimation.getValue();
            float visibleRowHeight = rowHeight * rowVisibility;
            if (visibleRowHeight > MIN_VISIBLE_ROW_HEIGHT
               && rowY + visibleRowHeight >= listY
               && rowY <= listY + listHeight) {
               this.renderPresetRow(
                  presetRow,
                  x,
                  rowY,
                  rowWidth,
                  rowHeight,
                  rowVisibility,
                  mouseX,
                  mouseY,
                  alphaByte
               );
            }

            if (!presetRow.removed) {
               this.hitBoxes
                  .put(
                     "preset:" + presetRow.name,
                     new float[]{x, rowY, rowWidth, visibleRowHeight}
                  );
            }

            rowY += (rowHeight + rowGap) * rowVisibility;
         }
      } finally {
         this.layout.disableScissor(graphics);
      }

      if (scrollbarProgress > MIN_SCROLLBAR_OPACITY) {
         float thumbHeight = Math.max(
            MIN_SCROLLBAR_THUMB_HEIGHT * scale,
            listHeight * listHeight / (listHeight + Math.max(1.0F, this.maxScrollOffset))
         );
         float thumbY = listY
            + (listHeight - thumbHeight) * (this.maxScrollOffset <= SCROLLBAR_ZERO_RANGE_THRESHOLD ? 0.0F : this.scrollOffset / this.maxScrollOffset);
         float scrollbarX = x + width - scrollbarWidth;
         this.hitBoxes
            .put(
               SCROLLBAR_HIT_KEY,
               new float[]{
                  scrollbarX - 2.0F * scale,
                  listY,
                  scrollbarWidth + SCROLLBAR_HIT_WIDTH_PADDING * scale,
                  listHeight
               }
            );
         sg.ShaderGuiDrawing.Rounded.draw(
            scrollbarX,
            listY,
            scrollbarWidth,
            listHeight,
            scrollbarWidth / 2.0F,
            ColorUtils.withAlpha(
               this.layout.secondarySurface(alphaByte),
               Math.round(ColorUtils.alpha(this.layout.secondarySurface(alphaByte)) * scrollbarProgress)
            )
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            scrollbarX,
            thumbY,
            scrollbarWidth,
            thumbHeight,
            scrollbarWidth / 2.0F,
            ColorUtils.withAlpha(
               this.layout.panelOutline(alphaByte),
               Math.round(ColorUtils.alpha(this.layout.panelOutline(alphaByte)) * scrollbarProgress)
            )
         );
      }

      float footerY = y + height - footerHeight;
      this.renderNameField(
         x,
         footerY,
         width,
         NAME_FIELD_HEIGHT * scale,
         mouseX,
         mouseY,
         alphaByte
      );
      this.renderButton(
         SAVE_HIT_KEY,
         SAVE_GLYPH,
         SAVE_TEXT,
         x,
         footerY + SAVE_Y_OFFSET * scale,
         width,
         SAVE_HEIGHT * scale,
         mouseX,
         mouseY,
         alphaByte,
         true
      );
   }

   @Override
   protected void init() {
      super.init();
      if (this.resizing) {
         this.openAnimation.snapTo(this.closing ? 0.0F : 1.0F);
      } else {
         this.closing = false;
         this.openAnimation.snapTo(0.0F);
      }
   }

   private boolean isEqualizerEnabled() {
      Equalizer module = this.getEqualizerModule();
      return module != null && module.isEnabled();
   }

   private void toggleEqualizer() {
      Equalizer module = this.getEqualizerModule();
      if (module != null) {
         module.toggle();
      }
   }

   private String getSelectedNameText() {
      return this.presetName.substring(this.getSelectionStart(), this.getSelectionEnd());
   }

   private void renderFaders(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float scale = this.scale;
      float gap = FADER_COLUMN_GAP * scale;
      float columnWidth = (width - gap * (EqualizerBand.COUNT - 1)) / EqualizerBand.COUNT;
      float trackY = y + FADER_TOP_PADDING * scale;
      float trackHeight = FADER_HEIGHT * scale;

      for (EqualizerBand band : EqualizerBand.BANDS) {
         float columnX = x
            + band.ordinal() * (columnWidth + gap);
         this.renderBandFader(
            band,
            columnX,
            y,
            columnWidth,
            trackY,
            trackHeight,
            mouseX,
            mouseY,
            alphaByte
         );
      }

      float trackBottom = trackY + trackHeight;
      String errorMessage = sg.OpenAlEqualizer.errorMessage();
      if (!errorMessage.isEmpty()) {
         Fonts.SUS_MEDIUM
            .get(ERROR_FONT_SIZE * scale)
            .drawString(
               "Не работает: " + errorMessage,
               x,
               trackBottom + ERROR_Y_OFFSET * scale,
               ColorUtils.argb(235, 90, 90, alphaByte)
            );
      }

      float preampY = trackBottom + PREAMP_Y_OFFSET * scale;
      this.renderPreamp(
         x, preampY, width, mouseX, mouseY, alphaByte
      );
      this.renderActions(
         x,
         preampY + ACTION_Y_OFFSET * scale,
         width,
         mouseX,
         mouseY,
         alphaByte
      );
   }

   @Override
   public void onClose() {
      if (!this.closing) {
         this.closing = true;
         this.nameFocused = false;
         this.dragMode = EqualizerGui.Drag.NONE;
         this.pressedButton = null;
         this.equalizerConfigManager.save();
         this.saveScale();
      }
   }

   private EqualizerGui(Screen previousScreen) {
      super(Component.literal(SCREEN_TITLE));
      this.openAnimation = new Animation(Easing.SINE_IN_OUT, OPEN_DURATION_MILLIS);
      this.controlAnimations = new HashMap<>();
      this.equalizerConfigManager = EqualizerConfigManager.getInstance();
      this.scale = 1.0F;
      this.hitBoxes = new HashMap<>();
      this.gainAnimations = new Animation[EqualizerBand.COUNT];
      this.preampAnimation = new Animation(Easing.CUBIC_OUT, PREAMP_DURATION_MILLIS);
      this.presetRows = new ArrayList<>();
      this.dragMode = EqualizerGui.Drag.NONE;
      this.presetName = "";
      this.caretAnimation = new Animation(Easing.CUBIC_OUT, CARET_DURATION_MILLIS);
      this.previousScreen = previousScreen;
      this.openAnimation.snapTo(0.0F);
      this.scale = readSavedScale();

      for (EqualizerBand band : EqualizerBand.BANDS) {
         Animation animation = new Animation(Easing.CUBIC_OUT, GAIN_DURATION_MILLIS);
         animation.snapTo(EqualizerProfile.gainToSlider(this.equalizerConfigManager.getLiveProfile().getGain(band)));
         this.gainAnimations[band.ordinal()] = animation;
      }

      this.preampAnimation.snapTo(this.equalizerConfigManager.getLiveProfile().preamp);
   }

   private static float clampScale(float scale) {
      return Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
   }

   private float getOpenScale(float openProgress) {
      return 1.0F + (1.0F - openProgress) * OPEN_SCALE_EXPANSION;
   }

   private void renderButton(
      String key,
      String glyph,
      String text,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      boolean accent
   ) {
      float scale = this.scale;
      this.hitBoxes.put(key, new float[]{x, y, width, height});
      boolean hovered = this.contains(
         mouseX, mouseY, x, y, width, height
      );
      float hoverProgress = this.animateControl("btn:" + key, hovered ? 1.0F : 0.0F, BUTTON_HOVER_DURATION_MILLIS);
      float pressProgress = this.animateControl(
         "press:" + key, key.equals(this.pressedButton) && hovered ? 1.0F : 0.0F, BUTTON_PRESS_DURATION_MILLIS
      );
      int fillColor = accent
         ? ColorUtils.lerp(
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), 40),
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), 95),
            hoverProgress
         )
         : ColorUtils.lerp(
            this.layout.baseSurface(alphaByte),
            ColorUtils.argb(255, 255, 255, Math.round(alphaByte * BUTTON_HOVER_ALPHA)),
            hoverProgress
         );
      if (pressProgress > MIN_BUTTON_PRESS) {
         fillColor = ColorUtils.lerp(
            fillColor, ColorUtils.argb(0, 0, 0, alphaByte), BUTTON_PRESS_DARKEN * pressProgress
         );
      }

      int outlineColor = accent
         ? ColorUtils.withAlpha(
            this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(alphaByte * (BUTTON_ACCENT_OUTLINE_BASE_ALPHA + BUTTON_ACCENT_OUTLINE_HOVER_ALPHA * hoverProgress))
         )
         : ColorUtils.lerp(
            this.layout.panelOutline(alphaByte), this.layout.getTheme().animatedPaletteColor(alphaByte), hoverProgress
         );
      float pressScale = 1.0F - BUTTON_PRESS_SCALE * pressProgress;
      float pressedWidth = width * pressScale;
      float pressedHeight = height * pressScale;
      float pressedX = x + (width - pressedWidth) / 2.0F;
      float pressedY = y + (height - pressedHeight) / 2.0F;
      sg.ShaderGuiDrawing.Rounded.draw(
         pressedX,
         pressedY,
         pressedWidth,
         pressedHeight,
         BUTTON_FILL_RADIUS * scale,
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         pressedX,
         pressedY,
         pressedWidth,
         pressedHeight,
         BUTTON_OUTLINE_RADIUS * scale,
         outlineColor,
         BUTTON_OUTLINE_WIDTH * scale
      );
      float fontSize = BUTTON_FONT_SIZE * scale;
      float iconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(glyph);
      float textWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text);
      float contentX = x
         + width / 2.0F
         - (iconWidth + BUTTON_ICON_TEXT_GAP * scale + textWidth) / 2.0F;
      int textColor = ColorUtils.lerp(
         this.layout.subduedTextColor(alphaByte),
         this.layout.white(alphaByte),
         Math.max(hoverProgress, accent ? BUTTON_ACCENT_MIN_TEXT_HIGHLIGHT : 0.0F)
      );
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawStringVerticallyCentered(
            glyph,
            contentX,
            y + height / 2.0F - BUTTON_ICON_Y_OFFSET * scale,
            textColor
         );
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            text,
            contentX + iconWidth + BUTTON_TEXT_X_GAP * scale,
            y + height / 2.0F,
            textColor
         );
   }

   private float measureTextWidth(String text, float fontSize) {
      return Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.closing) {
         return true;
      }

      Vector2f mouse = this.transformMouse(mouseX, mouseY);
      if (button == 0) {
         for (String buttonKey : new String[]{CLICK_CLOSE_KEY, CLICK_POWER_KEY, CLICK_RESET_KEY, CLICK_TEST_KEY, CLICK_SAVE_KEY}) {
            if (this.isHit(buttonKey, mouse)) {
               this.pressedButton = buttonKey;
               return true;
            }
         }
      }

      if (button == 0 && this.isHit(CLICK_NAME_KEY, mouse)) {
         long nowMillis = System.currentTimeMillis();
         this.nameFocused = true;
         if (nowMillis - this.lastNameClickMillis < NAME_DOUBLE_CLICK_MILLIS && !this.presetName.isEmpty()) {
            this.selectAllName();
         } else {
            this.cursorIndex = this.hitNameCharacter(mouse.x);
            this.selectionAnchor = this.cursorIndex;
            this.dragMode = EqualizerGui.Drag.FIELD;
         }

         this.lastNameClickMillis = nowMillis;
         return true;
      } else {
         this.nameFocused = false;

         for (EqualizerBand band : EqualizerBand.BANDS) {
            int bandIndex = band.ordinal();
            if (this.isHit("fader" + bandIndex, mouse)) {
               if (button == 2) {
                  this.equalizerConfigManager.getLiveProfile().setGain(band, 0.0F);
                  this.equalizerConfigManager.applyLiveProfile();
                  return true;
               }

               if (button != 0) {
                  return true;
               }

               this.dragMode = EqualizerGui.Drag.GAIN;
               this.draggedBandIndex = bandIndex;
               this.dragGain(mouse.y);
               return true;
            }
         }

         if (this.isHit(CLICK_PREAMP_KEY, mouse)) {
            if (button == 2) {
               this.equalizerConfigManager.getLiveProfile().preamp = 1.0F;
               this.equalizerConfigManager.applyLiveProfile();
               return true;
            }

            if (button != 0) {
               return true;
            }

            this.dragMode = EqualizerGui.Drag.PREAMP;
            this.dragPreamp(mouse.x);
            return true;
         } else {
            if (button == 0 && this.isHit(CLICK_SCROLLBAR_KEY, mouse)) {
               this.dragMode = EqualizerGui.Drag.SCROLL;
               this.dragScrollbar(mouse.y);
               return true;
            }

            for (EqualizerGui.Row row : this.presetRows) {
               if (!row.removed) {
                  EqualizerPreset preset = row.preset;
                  if (!preset.builtin()
                     && button == 0
                     && this.isHit("del:" + row.name, mouse)) {
                     this.equalizerConfigManager.removeUserPreset(preset.name());
                     return true;
                  }

                  if (this.isHit("preset:" + row.name, mouse)) {
                     if (!this.isInsidePresetList(mouse)) {
                        return true;
                     }

                     if (button == 1 && !preset.builtin()) {
                        this.equalizerConfigManager.removeUserPreset(preset.name());
                        return true;
                     }

                     if (button == 0) {
                        this.equalizerConfigManager.selectPreset(preset);
                        this.setPresetName(preset.builtin() ? "" : preset.name());
                     }

                     return true;
                  }
               }
            }

            return true;
         }
      }
   }

   private void setPresetName(String name) {
      this.presetName = name == null ? "" : name;
      this.cursorIndex = this.presetName.length();
      this.collapseNameSelection();
   }

   @Override
   public void removed() {
      this.opacityLayer.release();
      super.removed();
   }

   private void renderPreamp(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float scale = this.scale;
      String label = PREAMP_LABEL;
      float labelWidth = Fonts.SUS_MEDIUM.get(PREAMP_MEASURE_FONT_SIZE * scale).stringWidth(label);
      float trackX = x + labelWidth + PREAMP_LABEL_GAP * scale;
      float percentReservedWidth = PREAMP_PERCENT_RESERVED_WIDTH * scale;
      float trackWidth = width - labelWidth - PREAMP_PERCENT_GAP * scale - percentReservedWidth;
      float trackY = y + PREAMP_TRACK_Y_OFFSET * scale;
      this.hitBoxes
         .put(
            PREAMP_HIT_KEY,
            new float[]{
               trackX - 2.0F * scale,
               y,
               trackWidth + PREAMP_HIT_WIDTH_PADDING * scale,
               PREAMP_HIT_HEIGHT * scale
            }
         );
      boolean dragging = this.dragMode == EqualizerGui.Drag.PREAMP;
      boolean hovered = dragging
         || this.contains(
            mouseX,
            mouseY,
            trackX - 2.0F * scale,
            y,
            trackWidth + PREAMP_HOVER_WIDTH_PADDING * scale,
            PREAMP_HOVER_HEIGHT * scale
         );
      float hoverProgress = this.animateControl(PREAMP_ANIMATION_KEY, hovered ? 1.0F : 0.0F, PREAMP_HOVER_DURATION_MILLIS);
      float preamp = Math.max(0.0F, Math.min(1.0F, this.equalizerConfigManager.getLiveProfile().preamp));
      if (dragging) {
         this.preampAnimation.snapTo(preamp);
      } else {
         this.preampAnimation.animateTo(preamp);
      }

      float displayedPreamp = this.preampAnimation.getValue();
      Fonts.SUS_MEDIUM
         .get(PREAMP_LABEL_FONT_SIZE * scale)
         .drawStringVerticallyCentered(
            label,
            x,
            y + PREAMP_LABEL_Y_OFFSET * scale,
            ColorUtils.lerp(this.layout.subduedTextColor(alphaByte), this.layout.white(alphaByte), hoverProgress)
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         trackX,
         trackY,
         trackWidth,
         PREAMP_TRACK_HEIGHT * scale,
         PREAMP_TRACK_RADIUS * scale,
         this.layout.getTheme().controlSurface(alphaByte)
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         trackX,
         trackY,
         trackWidth * displayedPreamp,
         PREAMP_FILL_HEIGHT * scale,
         PREAMP_FILL_RADIUS * scale,
         ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), alphaByte)
      );
      float thumbHeight = (PREAMP_THUMB_BASE_HEIGHT + PREAMP_THUMB_HOVER_HEIGHT * hoverProgress) * scale;
      sg.ShaderGuiDrawing.Rounded.draw(
         trackX + trackWidth * displayedPreamp - PREAMP_THUMB_X_OFFSET * scale,
         trackY + PREAMP_THUMB_Y_OFFSET * scale - thumbHeight / 2.0F,
         PREAMP_THUMB_WIDTH * scale,
         thumbHeight,
         PREAMP_THUMB_RADIUS * scale,
         ColorUtils.lerp(
            ColorUtils.argb(225, 225, 225, alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), hoverProgress
         )
      );
      String percentText = Math.round(displayedPreamp * PREAMP_PERCENT_SCALE) + "%";
      Fonts.SUS_MEDIUM
         .get(PREAMP_PERCENT_FONT_SIZE * scale)
         .drawStringVerticallyCentered(
            percentText,
            x
               + width
               - Fonts.SUS_MEDIUM.get(PREAMP_PERCENT_MEASURE_SIZE * scale).stringWidth(percentText),
            y + PREAMP_PERCENT_Y_OFFSET * scale,
            this.layout.white(alphaByte)
         );
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private void dragPreamp(float mouseX) {
      float[] box = this.hitBoxes.get(PREAMP_DRAG_KEY);
      if (box != null) {
         float padding = 2.0F * this.scale;
         float progress = (mouseX - box[0] - padding)
            / Math.max(1.0F, box[2] - padding * 2.0F);
         this.equalizerConfigManager.getLiveProfile().preamp = Math.max(0.0F, Math.min(1.0F, Math.round(progress * PREAMP_ROUND_SCALE) / PREAMP_ROUND_DIVISOR));
         this.equalizerConfigManager.applyLiveProfile();
      }
   }

   private void renderActions(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float scale = this.scale;
      float height = ACTION_HEIGHT * scale;
      float gap = ACTION_GAP * scale;
      float buttonWidth = (width - gap) / 2.0F;
      this.renderButton(
         RESET_HIT_KEY,
         RESET_GLYPH,
         RESET_TEXT,
         x,
         y,
         buttonWidth,
         height,
         mouseX,
         mouseY,
         alphaByte,
         false
      );
      this.renderButton(
         TEST_HIT_KEY,
         TEST_GLYPH,
         TEST_TEXT,
         x + buttonWidth + gap,
         y,
         buttonWidth,
         height,
         mouseX,
         mouseY,
         alphaByte,
         false
      );
   }

   private void savePreset() {
      EqualizerPreset preset = this.equalizerConfigManager.saveUserPreset(this.presetName);
      if (preset == null) {
         this.lastInvalidNameMillis = System.currentTimeMillis();
         this.nameFocused = true;
         this.selectAllName();
      } else {
         this.setPresetName(preset.name());
         this.nameFocused = false;
      }
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      if (!this.nameFocused) {
         return super.charTyped(character, modifiers);
      }

      this.insertNameText(String.valueOf(character));
      return true;
   }

   private void saveScale() {
      try {
         Path scalePath = getScalePath();
         Files.createDirectories(scalePath.getParent());
         Files.writeString(scalePath, String.format(Locale.US, SCALE_FORMAT, this.scale));
      } catch (Exception ignoredSaveFailure) {
      }
   }

   @Override
   public void resize(@NotNull Minecraft minecraft, int width, int height) {
      if (minecraft == null) {
         reportNullArgument(0);
      }

      this.resizing = true;
      super.resize(minecraft, width, height);
      this.resizing = false;
      this.openAnimation.snapTo(this.closing ? 0.0F : 1.0F);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.nameFocused) {
         if (keyCode == 256) {
            this.onClose();
            return true;
         } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
         }
      } else {
         boolean control = (modifiers & 2) != 0;
         boolean shift = (modifiers & 1) != 0;
         if (control && keyCode == 65) {
            this.selectAllName();
            return true;
         }

         if (control && keyCode == 67) {
            if (this.hasNameSelection()) {
               mc.keyboardHandler.setClipboard(this.getSelectedNameText());
            }

            return true;
         } else if (control && keyCode == 88) {
            if (this.hasNameSelection()) {
               mc.keyboardHandler.setClipboard(this.getSelectedNameText());
               this.deleteNameSelection();
            }

            return true;
         } else if (control && keyCode == 86) {
            String clipboard = mc.keyboardHandler.getClipboard();
            if (clipboard != null && !clipboard.isEmpty()) {
               this.insertNameText(clipboard);
            }

            return true;
         } else {
            if (keyCode == 256) {
               this.nameFocused = false;
               this.collapseNameSelection();
               return true;
            }

            if (keyCode == 257 || keyCode == 335) {
               this.savePreset();
               return true;
            }

            if (keyCode == 259) {
               if (this.hasNameSelection()) {
                  this.deleteNameSelection();
               } else if (this.cursorIndex > 0) {
                  this.presetName = this.presetName.substring(0, this.cursorIndex - 1) + this.presetName.substring(this.cursorIndex);
                  this.cursorIndex--;
                  this.collapseNameSelection();
               }

               return true;
            } else if (keyCode == 261) {
               if (this.hasNameSelection()) {
                  this.deleteNameSelection();
               } else if (this.cursorIndex < this.presetName.length()) {
                  this.presetName = this.presetName.substring(0, this.cursorIndex) + this.presetName.substring(this.cursorIndex + 1);
               }

               return true;
            } else if (keyCode == 263 || keyCode == 262) {
               boolean movingRight = keyCode == 262;
               if (!shift && this.hasNameSelection()) {
                  this.cursorIndex = movingRight ? this.getSelectionEnd() : this.getSelectionStart();
               } else {
                  this.cursorIndex = Math.max(0, Math.min(this.presetName.length(), this.cursorIndex + (movingRight ? 1 : -1)));
               }

               if (!shift) {
                  this.collapseNameSelection();
               }

               return true;
            } else {
               if (keyCode != 268 && keyCode != 269) {
                  return true;
               }

               this.cursorIndex = keyCode == 269 ? this.presetName.length() : 0;
               if (!shift) {
                  this.collapseNameSelection();
               }

               return true;
            }
         }
      }
   }

   private void updatePresetRows() {
      List<EqualizerPreset> presets = this.equalizerConfigManager.getAllPresets();

      for (EqualizerPreset preset : presets) {
         EqualizerGui.Row existingRow = null;

         for (EqualizerGui.Row row : this.presetRows) {
            if (row.name.equalsIgnoreCase(preset.name())) {
               existingRow = row;
            }
         }

         if (existingRow == null) {
            this.presetRows.add(new EqualizerGui.Row(preset));
         } else {
            existingRow.preset = preset;
            existingRow.removed = false;
         }
      }

      for (EqualizerGui.Row cachedRow : this.presetRows) {
         boolean present = false;

         for (EqualizerPreset activePreset : presets) {
            if (activePreset.name().equalsIgnoreCase(cachedRow.name)) {
               present = true;
            }
         }

         cachedRow.removed = !present;
         cachedRow.visibilityAnimation.animateTo(cachedRow.removed ? 0.0F : 1.0F);
      }

      this.presetRows.removeIf(row -> row.removed && row.visibilityAnimation.getValue() <= MIN_DELETED_ROW_VISIBILITY);
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         reportNullArgument(2);
      }

      this.layout.setScale(this.scale);
      this.openAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      float openProgress = this.openAnimation.getValue();
      if (this.closing && openProgress <= CLOSE_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(this.previousScreen);
         }
      } else {
         this.releaseMouse();
         this.updatePresetRows();
         this.layout.getTheme().updateMaterialStyle(openProgress);
         float scale = this.scale;
         float width = PANEL_WIDTH * scale;
         float height = PANEL_HEIGHT * scale;
         float centerX = mc.getWindow().getScreenWidth() / CENTER_X_DIVISOR;
         float centerY = mc.getWindow().getScreenHeight() / CENTER_Y_DIVISOR;
         float x = Math.round(centerX - width / 2.0F);
         float y = Math.round(centerY - height / 2.0F);
         float openScale = this.getOpenScale(openProgress);
         Vector2f mouse = GuiTransform.scaleMouseAround(
            mouseX, mouseY, centerX, centerY, openScale
         );
         this.scrollOffset = this.scrollOffset + (this.targetScrollOffset - this.scrollOffset) * SCROLL_SMOOTHING;
         if (Math.abs(this.targetScrollOffset - this.scrollOffset) < SCROLL_SNAP_DISTANCE) {
            this.scrollOffset = this.targetScrollOffset;
         }

         this.hitBoxes.clear();
         if (this.opacityLayer.begin(openProgress)) {
            GuiTransform.pushScale(centerX, centerY, openScale);

            try {
               this.renderPanel(
                  graphics,
                  x,
                  y,
                  width,
                  height,
                  mouse.x,
                  mouse.y
               );
            } finally {
               GuiTransform.pop();
               this.opacityLayer.end();
            }
         }
      }
   }

   private void selectAllName() {
      this.selectionAnchor = 0;
      this.cursorIndex = this.presetName.length();
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      Vector2f mouse = this.transformMouse(mouseX, mouseY);
      boolean handled = false;
      if (button == 0 && this.pressedButton != null) {
         String buttonKey = this.pressedButton;
         this.pressedButton = null;
         handled = true;
         if (this.isHit(buttonKey, mouse)) {
            switch (buttonKey) {
               case RELEASE_CLOSE_KEY:
                  this.onClose();
                  break;
               case RELEASE_POWER_KEY:
                  this.toggleEqualizer();
                  break;
               case RELEASE_RESET_KEY:
                  this.equalizerConfigManager.reset();
                  break;
               case RELEASE_TEST_KEY:
                  this.playTestSound();
                  break;
               case RELEASE_SAVE_KEY:
                  this.savePreset();
            }
         }
      }

      if (this.dragMode != EqualizerGui.Drag.NONE) {
         this.dragMode = EqualizerGui.Drag.NONE;
         handled = true;
      }

      return handled;
   }

   private void deleteNameSelection() {
      int selectionStart = this.getSelectionStart();
      this.presetName = this.presetName.substring(0, selectionStart) + this.presetName.substring(this.getSelectionEnd());
      this.cursorIndex = selectionStart;
      this.collapseNameSelection();
   }

   private void dragGain(float mouseY) {
      float[] box = this.hitBoxes.get("fader" + this.draggedBandIndex);
      if (box != null) {
         float thumbHeight = GAIN_DRAG_THUMB_HEIGHT * this.scale;
         float trackTop = box[1] + thumbHeight / 2.0F;
         float trackHeight = box[3] - thumbHeight;
         float sliderProgress = 1.0F - (mouseY - trackTop) / Math.max(1.0F, trackHeight);
         EqualizerBand band = EqualizerBand.BANDS[this.draggedBandIndex];
         this.equalizerConfigManager.getLiveProfile().setGain(band, EqualizerProfile.sliderToGain(sliderProgress));
         this.equalizerConfigManager.applyLiveProfile();
      }
   }

   private void dragScrollbar(float mouseY) {
      float[] listBox = this.hitBoxes.get(SCROLL_DRAG_LIST_KEY);
      if (listBox != null && !(this.maxScrollOffset <= MIN_SCROLL_DRAG_RANGE)) {
         float progress = (mouseY - listBox[1]) / Math.max(1.0F, listBox[3]);
         this.targetScrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, progress * this.maxScrollOffset));
      }
   }

   private void renderPresetRow(
      EqualizerGui.Row row,
      float x,
      float y,
      float width,
      float height,
      float visibility,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float scale = this.scale;
      EqualizerPreset preset = row.preset;
      int rowAlpha = Math.round(alphaByte * Math.min(1.0F, visibility));
      boolean selected = !row.removed
         && preset.name().equalsIgnoreCase(this.equalizerConfigManager.getSelectedPresetName());
      boolean hovered = !row.removed
         && this.contains(
            mouseX,
            mouseY,
            x,
            y,
            width,
            height * visibility
         );
      float selectedProgress = this.animateControl("sel:" + row.name, selected ? 1.0F : 0.0F, PRESET_SELECTED_DURATION_MILLIS);
      float hoverProgress = this.animateControl("hov:" + row.name, hovered ? 1.0F : 0.0F, PRESET_HOVER_DURATION_MILLIS);
      float shift = (1.0F - visibility) * PRESET_EXIT_SHIFT * scale
         + hoverProgress * 2.0F * scale;
      float rowX = x + shift;
      float rowWidth = width - shift;
      float rowHeight = height * visibility;
      sg.ShaderGuiDrawing.Rounded.draw(
         rowX,
         y,
         rowWidth,
         rowHeight,
         PRESET_FILL_RADIUS * scale,
         ColorUtils.withAlpha(
            this.layout.baseSurface(alphaByte),
            Math.round(ColorUtils.alpha(this.layout.baseSurface(alphaByte)) * visibility)
         )
      );
      if (hoverProgress > MIN_PRESET_HOVER) {
         sg.ShaderGuiDrawing.Rounded.draw(
            rowX,
            y,
            rowWidth,
            rowHeight,
            PRESET_HOVER_RADIUS * scale,
            ColorUtils.argb(255, 255, 255, Math.round(PRESET_HOVER_ALPHA * hoverProgress * visibility))
         );
      }

      if (selectedProgress > MIN_PRESET_SELECTED_OUTLINE) {
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            rowX,
            y,
            rowWidth,
            rowHeight,
            PRESET_OUTLINE_RADIUS * scale,
            ColorUtils.withAlpha(
               this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(PRESET_OUTLINE_ALPHA * visibility * selectedProgress)
            ),
            PRESET_OUTLINE_WIDTH * scale
         );
      }

      if (selectedProgress > MIN_PRESET_SELECTED_BAR) {
         float selectedBarHeight = rowHeight * PRESET_SELECTED_BAR_HEIGHT_SCALE * selectedProgress;
         sg.ShaderGuiDrawing.Rounded.draw(
            rowX + 2.0F * scale,
            y + rowHeight / 2.0F - selectedBarHeight / 2.0F,
            2.0F * scale,
            selectedBarHeight,
            1.0F * scale,
            ColorUtils.withAlpha(
               this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(rowAlpha * selectedProgress)
            )
         );
      }

      float textX = rowX
         + PRESET_TEXT_LEFT_PADDING * scale
         + PRESET_SELECTED_TEXT_SHIFT * scale * selectedProgress;
      float textRight = rowX + rowWidth - PRESET_TEXT_RIGHT_PADDING * scale;
      if (!preset.builtin()) {
         float deleteSize = PRESET_DELETE_SIZE * scale;
         float deleteX = textRight - deleteSize;
         float deleteY = y + rowHeight / 2.0F - deleteSize / 2.0F;
         boolean deleteHovered = !row.removed
            && this.contains(
               mouseX,
               mouseY,
               deleteX,
               deleteY,
               deleteSize,
               deleteSize
            );
         if (!row.removed) {
            this.hitBoxes
               .put(
                  "del:" + row.name,
                  new float[]{deleteX, deleteY, deleteSize, deleteSize}
               );
         }

         float deleteHoverProgress = this.animateControl("del:" + row.name, deleteHovered ? 1.0F : 0.0F, PRESET_DELETE_DURATION_MILLIS);
         if (deleteHoverProgress > MIN_PRESET_DELETE_HOVER) {
            sg.ShaderGuiDrawing.Rounded.draw(
               deleteX,
               deleteY,
               deleteSize,
               deleteSize,
               PRESET_DELETE_RADIUS * scale,
               ColorUtils.argb(235, 90, 90, Math.round(rowAlpha * PRESET_DELETE_ALPHA * deleteHoverProgress))
            );
         }

         Fonts.ICONS_NEW
            .get(PRESET_DELETE_FONT_SIZE * scale)
            .drawStringCenteredBoth(
               PRESET_DELETE_GLYPH,
               deleteX + deleteSize / 2.0F,
               deleteY + deleteSize / 2.0F,
               ColorUtils.withAlpha(
                  ColorUtils.lerp(
                     ColorUtils.argb(120, 120, 120, alphaByte),
                     ColorUtils.argb(240, 100, 100, alphaByte),
                     Math.max(deleteHoverProgress, hoverProgress * PRESET_DELETE_ROW_HOVER_WEIGHT)
                  ),
                  rowAlpha
               )
            );
         textRight = deleteX - PRESET_DELETE_TEXT_GAP * scale;
      }

      String nameText = this.truncateText(
         preset.name(), textRight - textX, PRESET_NAME_TRUNCATE_SIZE * scale
      );
      Fonts.SUS_MEDIUM
         .get(PRESET_NAME_FONT_SIZE * scale)
         .drawStringVerticallyCentered(
            nameText,
            textX,
            y + rowHeight / 2.0F,
            ColorUtils.withAlpha(
               ColorUtils.lerp(
                  this.layout.subduedTextColor(alphaByte),
                  this.layout.white(alphaByte),
                  Math.max(selectedProgress, hoverProgress)
               ),
               rowAlpha
            )
         );
   }

   private void insertNameText(String text) {
      if (this.hasNameSelection()) {
         this.deleteNameSelection();
      }

      for (char character : text.toCharArray()) {
         if (character >= ' ' && character != 127) {
            if (this.presetName.length() >= 22) {
               break;
            }

            this.presetName = this.presetName.substring(0, this.cursorIndex) + character + this.presetName.substring(this.cursorIndex);
            this.cursorIndex++;
         }
      }

      this.collapseNameSelection();
   }

   @Override
   public void renderMenuBackground(@NotNull GuiGraphics graphics) {
      if (graphics == null) {
         reportNullArgument(1);
      }

      int alphaByte = Math.round(BACKGROUND_ALPHA_SCALE * this.openAnimation.getValue());
      sg.ShaderGuiDrawing.Rounded.draw(BACKGROUND_X, BACKGROUND_Y, this.width + 2, this.height + 2, 0.0F, ColorUtils.argb(0, 0, 0, alphaByte));
   }

   private String truncateText(String text, float width, float fontSize) {
      if (Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text) <= width) {
         return text;
      }

      String truncated = text;

      while (
         truncated.length() > 1
            && Fonts.SUS_MEDIUM.get(fontSize).stringWidth(truncated + "..") > width
      ) {
         truncated = truncated.substring(0, truncated.length() - 1);
      }

      return truncated + "..";
   }

   private float animateControl(String key, float target, long durationMillis) {
      Animation animation = this.controlAnimations
         .computeIfAbsent(key, animationMapKey -> new Animation(Easing.SINE_IN_OUT, durationMillis));
      animation.animateTo(target);
      return animation.getValue();
   }

   private void collapseNameSelection() {
      this.selectionAnchor = this.cursorIndex;
   }

   private void renderBandFader(
      EqualizerBand band,
      float x,
      float labelY,
      float width,
      float trackY,
      float trackHeight,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float scale = this.scale;
      int bandIndex = band.ordinal();
      float centerX = x + width / 2.0F;
      float trackX = centerX - TRACK_WIDTH * scale / 2.0F;
      float thumbWidth = THUMB_WIDTH * scale;
      float thumbHeight = THUMB_HEIGHT * scale;
      float hitWidth = Math.min(width, thumbWidth + FADER_HIT_PADDING * scale);
      float hitX = centerX - hitWidth / 2.0F;
      float hitY = trackY - thumbHeight / 2.0F;
      float hitHeight = trackHeight + thumbHeight;
      this.hitBoxes
         .put(
            "fader" + bandIndex,
            new float[]{hitX, hitY, hitWidth, hitHeight}
         );
      boolean dragging = this.dragMode == EqualizerGui.Drag.GAIN && this.draggedBandIndex == bandIndex;
      boolean hovered = dragging
         || this.contains(
            mouseX,
            mouseY,
            hitX,
            hitY,
            hitWidth,
            hitHeight
         );
      float hoverProgress = this.animateControl("fader" + bandIndex, hovered ? 1.0F : 0.0F, FADER_HOVER_DURATION_MILLIS);
      Animation gainAnimation = this.gainAnimations[bandIndex];
      float gainProgress = EqualizerProfile.gainToSlider(this.equalizerConfigManager.getLiveProfile().getGain(band));
      if (dragging) {
         gainAnimation.snapTo(gainProgress);
      } else {
         gainAnimation.animateTo(gainProgress);
      }

      float displayedProgress = gainAnimation.getValue();
      float thumbY = trackY
         + trackHeight * (1.0F - displayedProgress)
         - thumbHeight / 2.0F;
      if (hoverProgress > MIN_FADER_HOVER) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            labelY,
            width,
            trackHeight + FADER_HOVER_EXTRA_HEIGHT * scale,
            FADER_HOVER_RADIUS * scale,
            ColorUtils.argb(255, 255, 255, Math.round(FADER_HOVER_ALPHA * hoverProgress))
         );
      }

      float displayedGain = GAIN_DB_MIN + GAIN_DB_RANGE * displayedProgress;
      String gainText = this.formatGain(
         dragging ? this.equalizerConfigManager.getLiveProfile().getGain(band) : displayedGain
      );
      int gainColor = ColorUtils.lerp(
         this.layout.subduedTextColor(alphaByte),
         this.layout.white(alphaByte),
         Math.max(hoverProgress, Math.min(1.0F, Math.abs(displayedGain) / GAIN_COLOR_NORMALIZER))
      );
      Fonts.SUS_MEDIUM
         .get(GAIN_FONT_SIZE * scale)
         .drawStringCenteredBoth(gainText, centerX, labelY + GAIN_LABEL_Y_OFFSET * scale, gainColor);
      sg.ShaderGuiDrawing.Rounded.draw(
         trackX,
         trackY,
         FADER_TRACK_WIDTH * scale,
         trackHeight,
         FADER_TRACK_RADIUS_SCALE * scale / 2.0F,
         this.layout.getTheme().controlSurface(alphaByte)
      );
      float zeroY = trackY + trackHeight * (1.0F - EqualizerProfile.gainToSlider(0.0F));
      float fillY = Math.min(zeroY, thumbY + thumbHeight / 2.0F);
      float fillHeight = Math.abs(zeroY - (thumbY + thumbHeight / 2.0F));
      if (fillHeight > MIN_GAIN_FILL_HEIGHT * scale) {
         sg.ShaderGuiDrawing.Rounded.draw(
            trackX,
            fillY,
            GAIN_FILL_WIDTH * scale,
            fillHeight,
            GAIN_FILL_RADIUS_SCALE * scale / 2.0F,
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(alphaByte * GAIN_FILL_ALPHA))
         );
      }

      sg.ShaderGuiDrawing.Rounded.draw(
         centerX - ZERO_LINE_HALF_WIDTH * scale,
         zeroY - ZERO_LINE_Y_OFFSET * scale,
         ZERO_LINE_WIDTH * scale,
         1.0F * scale,
         ZERO_LINE_RADIUS * scale,
         ColorUtils.argb(255, 255, 255, Math.round(alphaByte * ZERO_LINE_ALPHA))
      );
      float thumbScale = 1.0F + THUMB_HOVER_SCALE * hoverProgress;
      float displayedThumbWidth = thumbWidth * thumbScale;
      float displayedThumbHeight = thumbHeight * thumbScale;
      sg.ShaderGuiDrawing.Rounded.draw(
         centerX - displayedThumbWidth / 2.0F,
         thumbY + thumbHeight / 2.0F - displayedThumbHeight / 2.0F,
         displayedThumbWidth,
         displayedThumbHeight,
         displayedThumbHeight / 2.0F,
         ColorUtils.lerp(
            ColorUtils.argb(225, 225, 225, alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), hoverProgress
         )
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         centerX - displayedThumbWidth / 2.0F,
         thumbY + thumbHeight / 2.0F - displayedThumbHeight / 2.0F,
         displayedThumbWidth,
         displayedThumbHeight,
         displayedThumbHeight / 2.0F,
         ColorUtils.withAlpha(
            this.layout.getTheme().animatedPaletteColor(alphaByte),
            Math.round(alphaByte * (THUMB_OUTLINE_BASE_ALPHA + THUMB_OUTLINE_HOVER_ALPHA * hoverProgress))
         ),
         THUMB_OUTLINE_WIDTH * scale
      );
      float frequencyY = trackY + trackHeight + FREQUENCY_Y_OFFSET * scale;
      Fonts.SUS_MEDIUM
         .get(FREQUENCY_FONT_SIZE * scale)
         .drawStringCenteredBoth(
            band.label,
            centerX,
            frequencyY,
            ColorUtils.lerp(
               this.layout.subduedTextColor(alphaByte), this.layout.white(alphaByte), Math.max(hoverProgress, FREQUENCY_MIN_HIGHLIGHT)
            )
         );
   }

   private int hitNameCharacter(float mouseX) {
      float fontSize = CURSOR_MEASURE_FONT_SIZE * this.scale;
      float measuredWidth = 0.0F;

      for (int index = 0; index < this.presetName.length(); index++) {
         float charWidth = this.measureTextWidth(String.valueOf(this.presetName.charAt(index)), fontSize);
         if (mouseX < this.nameTextX + measuredWidth + charWidth / 2.0F) {
            return index;
         }

         measuredWidth += charWidth;
      }

      return this.presetName.length();
   }

   private enum Drag {
      NONE,
      GAIN,
      PREAMP,
      SCROLL,
      FIELD;
   }

   private static final class Row {
      private final String name;
      private EqualizerPreset preset;
      private final Animation visibilityAnimation;
      private boolean removed;
      private static final long ROW_DURATION_MILLIS = 220L;

      private Row(EqualizerPreset preset) {
         this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, ROW_DURATION_MILLIS);
         this.name = preset.name();
         this.preset = preset;
      }
   }

   private static void reportNullArgument(int parameterIndex) {
      String messageFormat = NULL_ARGUMENT_MESSAGE;
      Object[] arguments = new Object[3];
      switch (parameterIndex) {
         case 0:
         default:
            arguments[0] = NULL_CLIENT_ARGUMENT;
            break;
         case 1:
         case 2:
            arguments[0] = NULL_GRAPHICS_ARGUMENT;
      }

      arguments[1] = NULL_OWNER_NAME;
      switch (parameterIndex) {
         case 0:
         default:
            arguments[2] = NULL_RESIZE_METHOD;
            break;
         case 1:
            arguments[2] = NULL_BACKGROUND_METHOD;
            break;
         case 2:
            arguments[2] = NULL_RENDER_METHOD;
      }

      throw new IllegalArgumentException(String.format(messageFormat, arguments));
   }
}
