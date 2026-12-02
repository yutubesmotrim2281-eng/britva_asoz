package britva.client.screen.loot;

import britva.client.api.MinecraftAccess;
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
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;
import sg.LootItemCatalog;
import sg.LootSelectionModel;
import sg.GameInputPassthroughScreen;
import sg.ShaderGuiDrawing;
import sg.ClickGuiLayout;

public final class LootGui extends Screen implements sg.GameInputPassthroughScreen, MinecraftAccess {
   private static final float Бб = 400.0F;
   private static final float БГ = 250.0F;
   private static final float БЕ = 25.0F;
   private static final float Бю = 10.0F;
   private static final float БТ = 8.0F;
   private static final float БН = 26.0F;
   private static final int 西Н = 2;
   private static final float БИ = 22.0F;
   private static final float БА = 4.0F;
   private static final float БЯ = 14.0F;
   private static final float БO = 6.0F;
   private static final float Бф = 5.0F;
   private static final float Бы = 6.5F;
   private static final int 西И = 24;
   private static final float Бь = 17.0F;
   private static final float Б必 = 7.0F;
   private static final String ч_ = "Сферы, талики, отмычки и топовые зелья";
   private static final String чм = " лутать будет по дефолту";
   private static final float Б0 = 0.05F;
   private static final float Бс = 0.45F;
   private final sg.ClickGuiLayout layout = new sg.ClickGuiLayout();
   private final Animation visibilityAnimation;
   private final Map<String, Animation> controlAnimations;
   private final sg.LootSelectionModel selectionModel;
   private final Screen parentScreen;
   private boolean closing;
   private boolean resizing;
   private float uiScale;
   private final Map<String, float[]> hitboxes;
   private String pressedControl;
   private float scrollOffset;
   private float targetScrollOffset;
   private float maxScrollOffset;
   private boolean draggingScrollbar;
   private String searchText;
   private boolean searchFocused;
   private int caretIndex;
   private int selectionAnchor;
   private boolean selectingText;
   private long lastSearchClickAt;
   private float searchTextX;
   private final List<sg.LootItemCatalog.Entry> visibleEntries;
   private static final float БО = 0.9F;
   private static final float Бз = 1.6F;
   private static final float БС = 0.1F;
   private static final String SCREEN_TITLE = "Loot";
   private static final long VISIBILITY_DURATION_MILLIS = 320L;
   private static final String SCALE_FILENAME = "loot_gui.txt";
   private static final String SCALE_TOKEN_SEPARATOR = "\\s+";
   private static final String SCALE_FORMAT = "%.2f";
   private static final float MIN_UI_SCALE = 0.9F;
   private static final float MAX_UI_SCALE = 1.6F;
   private static final float BACKDROP_ALPHA = 120.0F;
   private static final float BACKDROP_X = -1.0F;
   private static final float BACKDROP_Y = -1.0F;
   private static final float CLOSED_ALPHA_THRESHOLD = 0.01F;
   private static final float PANEL_WIDTH = 400.0F;
   private static final float PANEL_CENTER_X_DIVISOR = 4.0F;
   private static final float PANEL_CENTER_Y_DIVISOR = 4.0F;
   private static final float SCROLL_SMOOTHING = 0.25F;
   private static final float SCROLL_SNAP_EPSILON = 0.05F;
   private static final float VISIBILITY_SCALE_INCREMENT = 0.11F;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float PANEL_RADIUS = 8.0F;
   private static final float HEADER_HEIGHT = 25.0F;
   private static final float HEADER_RADIUS = 8.0F;
   private static final float HINT_HEADER_HEIGHT = 25.0F;
   private static final float HINT_TOP_GAP = 10.0F;
   private static final float HINT_SIDE_PADDING = 10.0F;
   private static final float HINT_HORIZONTAL_INSET = 10.0F;
   private static final float HINT_HEIGHT = 17.0F;
   private static final float HINT_BOTTOM_GAP = 7.0F;
   private static final float LIST_BOTTOM_PADDING = 10.0F;
   private static final float FOOTER_HEIGHT_RESERVE = 26.0F;
   private static final float LIST_SIDE_PADDING = 10.0F;
   private static final float LIST_HORIZONTAL_INSET = 10.0F;
   private static final float ACTIONS_SIDE_PADDING = 10.0F;
   private static final float ACTIONS_BOTTOM_PADDING = 10.0F;
   private static final float ACTIONS_HEIGHT_RESERVE = 26.0F;
   private static final float ACTIONS_Y_OFFSET = 4.0F;
   private static final float ACTIONS_HORIZONTAL_INSET = 10.0F;
   private static final float HEADER_FONT_SIZE = 6.5F;
   private static final float HEADER_CENTER_HEIGHT = 25.0F;
   private static final String HEADER_ICON = "i";
   private static final float HEADER_ICON_X_OFFSET = 10.0F;
   private static final float HEADER_ICON_Y_OFFSET = 0.5F;
   private static final float TITLE_X_PADDING = 10.0F;
   private static final String MEASURED_HEADER_ICON = "i";
   private static final float ICON_TITLE_GAP = 5.0F;
   private static final float CLOSE_BUTTON_SIZE = 14.0F;
   private static final float CLOSE_RIGHT_PADDING = 10.0F;
   private static final String CLOSE_HITBOX_KEY = "close";
   private static final String CLOSE_ANIMATION_KEY = "close";
   private static final long CLOSE_HOVER_MILLIS = 150L;
   private static final float MIN_CLOSE_HOVER = 0.01F;
   private static final float CLOSE_HOVER_RADIUS = 4.0F;
   private static final float CLOSE_HOVER_ALPHA = 0.16F;
   private static final float CLOSE_ICON_SIZE = 6.0F;
   private static final String CLOSE_ICON = "L";
   private static final float SEARCH_HEIGHT = 14.0F;
   private static final float SEARCH_WIDTH = 116.0F;
   private static final float SEARCH_CLOSE_GAP = 6.0F;
   private static final String SEARCH_HITBOX_KEY = "search";
   private static final String SEARCH_FOCUS_ANIMATION_KEY = "searchOn";
   private static final long SEARCH_FOCUS_MILLIS = 200L;
   private static final String SEARCH_HOVER_ANIMATION_KEY = "searchHover";
   private static final long SEARCH_HOVER_MILLIS = 150L;
   private static final float SEARCH_RADIUS = 4.0F;
   private static final float SEARCH_OUTLINE_RADIUS = 4.0F;
   private static final float SEARCH_HOVER_OUTLINE_WEIGHT = 0.5F;
   private static final float SEARCH_OUTLINE_THICKNESS = 0.5F;
   private static final float SEARCH_FONT_SIZE = 5.0F;
   private static final float SEARCH_TEXT_X_PADDING = 8.0F;
   private static final String SEARCH_PLACEHOLDER = "поиск";
   private static final float SEARCH_PLACEHOLDER_ALPHA = 0.7F;
   private static final String SEARCH_SELECTION_ANIMATION_KEY = "fieldSel";
   private static final long SEARCH_SELECTION_MILLIS = 120L;
   private static final float MIN_SELECTION_PROGRESS = 0.01F;
   private static final float SELECTION_Y_PADDING = 3.0F;
   private static final float SELECTION_HEIGHT_INSET = 6.0F;
   private static final float SELECTION_ALPHA = 90.0F;
   private static final long CARET_BLINK_MILLIS = 500L;
   private static final long CARET_BLINK_PHASES = 2L;
   private static final float DIM_CARET_ALPHA = 0.3F;
   private static final float CARET_X_OFFSET = 0.5F;
   private static final float CARET_Y_PADDING = 3.5F;
   private static final float CARET_WIDTH = 0.8F;
   private static final float CARET_HEIGHT_INSET = 7.0F;
   private static final float CARET_ALPHA_SCALE = 255.0F;
   private static final float HINT_RENDERED_HEIGHT = 17.0F;
   private static final float HINT_PULSE_BASE = 0.5F;
   private static final float HINT_PULSE_AMPLITUDE = 0.5F;
   private static final double HINT_PULSE_MILLIS = 1500.0;
   private static final double HINT_PULSE_PHASE = Math.PI;
   private static final float HINT_RADIUS = 4.0F;
   private static final float HINT_FILL_BASE_ALPHA = 0.07F;
   private static final float HINT_FILL_PULSE_ALPHA = 0.03F;
   private static final float HINT_OUTLINE_RADIUS = 4.0F;
   private static final float HINT_OUTLINE_BASE_ALPHA = 0.22F;
   private static final float HINT_OUTLINE_PULSE_ALPHA = 0.16F;
   private static final float HINT_OUTLINE_THICKNESS = 0.5F;
   private static final float HINT_FONT_SIZE = 5.0F;
   private static final String LIST_HITBOX_KEY = "list";
   private static final float COLUMN_GAP = 4.0F;
   private static final float ROW_HEIGHT = 22.0F;
   private static final float ROW_GAP = 4.0F;
   private static final String EMPTY_SELECTION_TEXT = "Список пуст: сейчас не забирается ничего";
   private static final String EMPTY_SEARCH_TEXT = "Ничего не нашлось";
   private static final float EMPTY_LIST_FONT_SIZE = 5.0F;
   private static final float EMPTY_LIST_TEXT_ALPHA = 0.7F;
   private static final float COLUMN_X_GAP = 4.0F;
   private static final float ROW_Y_HEIGHT = 22.0F;
   private static final float ROW_Y_GAP = 4.0F;
   private static final float ROW_CULL_HEIGHT = 22.0F;
   private static final float FIRST_VISIBLE_ROW_HEIGHT = 22.0F;
   private static final float FIRST_VISIBLE_ROW_GAP = 4.0F;
   private static final float MAX_ROW_ENTER_DELAY = 0.45F;
   private static final float ROW_ENTER_DELAY_STEP = 0.05F;
   private static final float MIN_LIST_VISIBILITY = 0.001F;
   private static final float MIN_ROW_ENTER_DENOMINATOR = 0.05F;
   private static final float ENTRY_HEIGHT = 22.0F;
   private static final float MIN_ENTRY_VISIBILITY = 0.01F;
   private static final float ENTRY_ENTER_OFFSET = 5.0F;
   private static final long ENTRY_HOVER_MILLIS = 150L;
   private static final long ENTRY_PRESS_MILLIS = 90L;
   private static final long ENTRY_ENABLED_MILLIS = 220L;
   private static final float ENABLED_ENTRY_BASE_ALPHA = 30.0F;
   private static final float ENABLED_ENTRY_HOVER_ALPHA = 22.0F;
   private static final float ENTRY_PRESS_TINT_WEIGHT = 0.14F;
   private static final float ENTRY_RADIUS = 5.0F;
   private static final float ENTRY_OUTLINE_RADIUS = 5.0F;
   private static final float ENTRY_ENABLED_OUTLINE_WEIGHT = 0.8F;
   private static final float ENTRY_HOVER_OUTLINE_WEIGHT = 0.5F;
   private static final float ENTRY_OUTLINE_THICKNESS = 0.5F;
   private static final float ENTRY_ICON_HOVER_OFFSET = 1.2F;
   private static final float ENTRY_ICON_X_PADDING = 6.0F;
   private static final float ENTRY_ICON_CENTER_SIZE = 14.0F;
   private static final float ENTRY_ICON_SIZE = 0.55F;
   private static final float ENTRY_ICON_BASE_ALPHA = 0.45F;
   private static final float ENTRY_ICON_STATE_ALPHA = 14.0F;
   private static final float TOGGLE_WIDTH = 18.0F;
   private static final float TOGGLE_HEIGHT = 9.0F;
   private static final float TOGGLE_RIGHT_PADDING = 6.0F;
   private static final float TOGGLE_ENABLED_ALPHA = 0.85F;
   private static final float TOGGLE_KNOB_SIZE_INSET = 2.4F;
   private static final float TOGGLE_KNOB_X_PADDING = 1.2F;
   private static final float TOGGLE_KNOB_TRAVEL_INSET = 2.4F;
   private static final float TOGGLE_KNOB_Y_PADDING = 1.2F;
   private static final float TOGGLE_KNOB_BASE_ALPHA = 0.6F;
   private static final float TOGGLE_KNOB_ENABLED_ALPHA = 0.4F;
   private static final float ENTRY_TEXT_ICON_SIZE = 14.0F;
   private static final float ENTRY_TEXT_ICON_GAP = 5.0F;
   private static final float ENTRY_TEXT_TOGGLE_GAP = 4.0F;
   private static final float ENTRY_FONT_SIZE = 5.0F;
   private static final float ENTRY_TRUNCATION_FONT_SIZE = 5.0F;
   private static final float MIN_SCROLLBAR_OVERFLOW = 0.5F;
   private static final float SCROLLBAR_WIDTH = 2.5F;
   private static final float SCROLLBAR_X_OFFSET = 4.0F;
   private static final float MIN_SCROLLBAR_THUMB_HEIGHT = 14.0F;
   private static final String SCROLLBAR_HITBOX_KEY = "bar";
   private static final float SCROLLBAR_HITBOX_LEFT_PADDING = 3.0F;
   private static final float SCROLLBAR_HITBOX_HORIZONTAL_INSET = 6.0F;
   private static final float SCROLLBAR_TRACK_ALPHA = 0.5F;
   private static final float SCROLLBAR_THUMB_ALPHA = 0.8F;
   private static final float ACTION_HEIGHT = 15.0F;
   private static final float ACTION_WIDTH = 54.0F;
   private static final float ACTION_GAP = 5.0F;
   private static final String DEFAULT_ACTION_KEY = "default";
   private static final String DEFAULT_ACTION_LABEL = "По умолчанию";
   private static final String NONE_ACTION_KEY = "none";
   private static final String NONE_ACTION_LABEL = "Ничего";
   private static final String ALL_ACTION_KEY = "all";
   private static final String ALL_ACTION_LABEL = "Всё";
   private static final long ACTION_HOVER_MILLIS = 150L;
   private static final long ACTION_PRESS_MILLIS = 90L;
   private static final float DISABLED_ACTION_ALPHA = 0.45F;
   private static final float ACTION_HOVER_ALPHA = 40.0F;
   private static final float ACTION_PRESS_TINT_WEIGHT = 0.18F;
   private static final float ACTION_RADIUS = 4.0F;
   private static final float ACTION_OUTLINE_RADIUS = 4.0F;
   private static final float ACTION_HOVER_OUTLINE_WEIGHT = 0.7F;
   private static final float ACTION_OUTLINE_THICKNESS = 0.5F;
   private static final float ACTION_FONT_SIZE = 5.0F;
   private static final String CLICK_CLOSE_KEY = "close";
   private static final String CLICK_ALL_KEY = "all";
   private static final String CLICK_NONE_KEY = "none";
   private static final String CLICK_DEFAULT_KEY = "default";
   private static final String CLICK_SEARCH_KEY = "search";
   private static final long SEARCH_DOUBLE_CLICK_MILLIS = 300L;
   private static final String CLICK_SCROLLBAR_KEY = "bar";
   private static final float MIN_SCROLLBAR_DRAG_OVERFLOW = 0.5F;
   private static final String RELEASE_CLOSE_KEY = "close";
   private static final String RELEASE_ALL_KEY = "all";
   private static final String RELEASE_NONE_KEY = "none";
   private static final String RELEASE_DEFAULT_KEY = "default";
   private static final String RELEASE_ENTRY_KEY_PREFIX = "cell";
   private static final float SCALE_SCROLL_INCREMENT = 0.1F;
   private static final float SCALE_SCROLL_DECREMENT = -0.1F;
   private static final float MIN_SCROLL_OVERFLOW = 0.5F;
   private static final float WHEEL_SCROLL_DISTANCE = 26.0F;
   private static final String DRAG_LIST_KEY = "list";
   private static final float CARET_HIT_FONT_SIZE = 5.0F;
   private static final float INPUT_CENTER_X_DIVISOR = 4.0F;
   private static final float INPUT_CENTER_Y_DIVISOR = 4.0F;
   private static final String CLIP_LIST_KEY = "list";
   private static final String NOT_NULL_MESSAGE_FORMAT = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String NOT_NULL_CLIENT_PARAMETER = "client";
   private static final String NOT_NULL_GRAPHICS_PARAMETER = "g";
   private static final String NOT_NULL_OWNER = "britva/client/screen/loot/LootGui";
   private static final String NOT_NULL_RESIZE_METHOD = "resize";
   private static final String NOT_NULL_BACKGROUND_METHOD = "renderMenuBackground";
   private static final String NOT_NULL_RENDER_METHOD = "render";

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.closing) {
         return true;
      }

      Vector2f mouse = this.toMenuMouse(mouseX, mouseY);
      if (button == 0) {
         for (String control : new String[]{CLICK_CLOSE_KEY, CLICK_ALL_KEY, CLICK_NONE_KEY, CLICK_DEFAULT_KEY}) {
            if (this.isControlHit(control, mouse)) {
               this.pressedControl = control;
               return true;
            }
         }

         if (this.isControlHit(CLICK_SEARCH_KEY, mouse)) {
            long nowMillis = System.currentTimeMillis();
            this.searchFocused = true;
            if (nowMillis - this.lastSearchClickAt < SEARCH_DOUBLE_CLICK_MILLIS && !this.searchText.isEmpty()) {
               this.selectAllText();
            } else {
               this.caretIndex = this.findCaretAt(mouse.x);
               this.selectionAnchor = this.caretIndex;
               this.selectingText = true;
            }

            this.lastSearchClickAt = nowMillis;
            return true;
         }

         if (this.isControlHit(CLICK_SCROLLBAR_KEY, mouse) && this.maxScrollOffset > MIN_SCROLLBAR_DRAG_OVERFLOW) {
            this.draggingScrollbar = true;
            this.updateScrollbarDrag(mouse.y);
            return true;
         }

         for (sg.LootItemCatalog.Entry entry : this.visibleEntries) {
            String control = "cell" + entry.id();
            if (this.isControlHit(control, mouse)
               && this.isInsideList(mouse.x, mouse.y)) {
               this.pressedControl = control;
               return true;
            }
         }
      }

      this.searchFocused = false;
      return true;
   }

   private void saveScale() {
      try {
         Path path = getScalePath();
         Files.createDirectories(path.getParent());
         Files.writeString(path, String.format(Locale.US, SCALE_FORMAT, this.uiScale));
      } catch (Exception saveFailure) {
      }
   }

   @Override
   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double deltaX, double deltaY
   ) {
      if (this.selectingText) {
         this.caretIndex = this.findCaretAt(this.toMenuMouse(mouseX, mouseY).x);
         return true;
      }

      if (!this.draggingScrollbar) {
         return false;
      }

      this.updateScrollbarDrag(this.toMenuMouse(mouseX, mouseY).y);
      return true;
   }

   private int getSelectionEnd() {
      return Math.max(this.caretIndex, this.selectionAnchor);
   }

   private boolean isControlHit(String control, Vector2f mouse) {
      float[] bounds = this.hitboxes.get(control);
      return bounds != null
         && this.isPointInside(
            mouse.x,
            mouse.y,
            bounds[0],
            bounds[1],
            bounds[2],
            bounds[3]
         );
   }

   private String getSelectedText() {
      return this.searchText.substring(this.getSelectionStart(), this.getSelectionEnd());
   }

   private void clearSelection() {
      this.selectionAnchor = this.caretIndex;
   }

   private void renderActionButton(
      String control,
      String label,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      boolean enabled
   ) {
      float uiScale = this.uiScale;
      this.hitboxes.put(control, new float[]{x, y, width, height});
      float hoverProgress = this.animateControl(
         control + "H",
         this.isPointInside(mouseX, mouseY, x, y, width, height)
               && enabled
            ? 1.0F
            : 0.0F,
         ACTION_HOVER_MILLIS
      );
      float pressProgress = this.animateControl(control + "P", control.equals(this.pressedControl) ? 1.0F : 0.0F, ACTION_PRESS_MILLIS);
      float enabledAlpha = enabled ? 1.0F : DISABLED_ACTION_ALPHA;
      float drawWidth = width;
      float drawHeight = height;
      float drawX = x;
      float drawY = y;
      int fillColor = ColorUtils.lerp(
         this.layout.baseSurface(Math.round(alphaByte * enabledAlpha)),
         ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(ACTION_HOVER_ALPHA * enabledAlpha)),
         hoverProgress
      );
      fillColor = ColorUtils.lerp(
         fillColor, ColorUtils.argb(0, 0, 0, alphaByte), ACTION_PRESS_TINT_WEIGHT * pressProgress
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         drawX,
         drawY,
         drawWidth,
         drawHeight,
         ACTION_RADIUS * uiScale,
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         drawX,
         drawY,
         drawWidth,
         drawHeight,
         ACTION_OUTLINE_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.panelOutline(Math.round(alphaByte * enabledAlpha)),
            this.layout.getTheme().animatedPaletteColor(alphaByte),
            hoverProgress * ACTION_HOVER_OUTLINE_WEIGHT
         ),
         ACTION_OUTLINE_THICKNESS * uiScale
      );
      Fonts.SUS_MEDIUM
         .get(ACTION_FONT_SIZE * uiScale)
         .drawStringCenteredBoth(
            label,
            x + width / 2.0F,
            y + height / 2.0F,
            ColorUtils.lerp(
               this.layout.subduedTextColor(Math.round(alphaByte * enabledAlpha)), this.layout.white(alphaByte), hoverProgress
            )
         );
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private boolean isPointInside(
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

   @Override
   public boolean passesGameInput() {
      return false;
   }

   private void updateScrollbarDrag(float mouseY) {
      float[] listBounds = this.hitboxes.get(DRAG_LIST_KEY);
      if (listBounds != null && !(this.maxScrollOffset <= 0.0F)) {
         float progress = (mouseY - listBounds[1]) / Math.max(1.0F, listBounds[3]);
         this.targetScrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, progress * this.maxScrollOffset));
         this.scrollOffset = this.targetScrollOffset;
      }
   }

   private static Path getScalePath() {
      return Path.of(clientDirectory.getPath(), SCALE_FILENAME);
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         failNotNullParameter(2);
      }

      this.layout.setScale(this.uiScale);
      this.visibilityAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      float visibility = this.visibilityAnimation.getValue();
      if (this.closing && visibility <= CLOSED_ALPHA_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(this.parentScreen);
         }
      } else {
         this.releaseMouse();
         this.layout.getTheme().updateMaterialStyle(visibility);
         float uiScale = this.uiScale;
         float panelWidth = PANEL_WIDTH * uiScale;
         float panelHeight = this.selectionModel.getPreferredWidth() * uiScale;
         float centerX = mc.getWindow().getScreenWidth() / PANEL_CENTER_X_DIVISOR;
         float centerY = mc.getWindow().getScreenHeight() / PANEL_CENTER_Y_DIVISOR;
         float panelX = Math.round(centerX - panelWidth / 2.0F);
         float panelY = Math.round(centerY - panelHeight / 2.0F);
         float visibilityScale = this.getVisibilityScale(visibility);
         Vector2f mouse = GuiTransform.scaleMouseAround(
            mouseX, mouseY, centerX, centerY, visibilityScale
         );
         this.scrollOffset = this.scrollOffset + (this.targetScrollOffset - this.scrollOffset) * SCROLL_SMOOTHING;
         if (Math.abs(this.targetScrollOffset - this.scrollOffset) < SCROLL_SNAP_EPSILON) {
            this.scrollOffset = this.targetScrollOffset;
         }

         this.hitboxes.clear();
         GuiTransform.pushScale(centerX, centerY, visibilityScale);

         try {
            this.renderPanel(
               graphics,
               panelX,
               panelY,
               panelWidth,
               panelHeight,
               mouse.x,
               mouse.y,
               visibility
            );
         } finally {
            GuiTransform.pop();
         }
      }
   }

   private Vector2f toMenuMouse(double mouseX, double mouseY) {
      float centerX = mc.getWindow().getScreenWidth() / INPUT_CENTER_X_DIVISOR;
      float centerY = mc.getWindow().getScreenHeight() / INPUT_CENTER_Y_DIVISOR;
      return GuiTransform.scaleMouseAround(
         (int)mouseX, (int)mouseY, centerX, centerY, this.getVisibilityScale(this.visibilityAnimation.getValue())
      );
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      if (!this.searchFocused) {
         return super.charTyped(character, modifiers);
      }

      this.insertSearchText(String.valueOf(character));
      return true;
   }

   private void insertSearchText(String text) {
      if (this.hasSelection()) {
         this.deleteSelectedText();
      }

      for (char character : text.toCharArray()) {
         if (character >= ' ' && character != 127) {
            if (this.searchText.length() >= 24) {
               break;
            }

            this.searchText = this.searchText.substring(0, this.caretIndex) + character + this.searchText.substring(this.caretIndex);
            this.caretIndex++;
         }
      }

      this.clearSelection();
      this.targetScrollOffset = 0.0F;
   }

   private void setSearchText(String text) {
      this.searchText = text == null ? "" : text;
      this.caretIndex = this.searchText.length();
      this.clearSelection();
      this.targetScrollOffset = 0.0F;
   }

   private int getSelectionStart() {
      return Math.min(this.caretIndex, this.selectionAnchor);
   }

   private float measureText(String text, float fontSize) {
      return Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text);
   }

   private void renderScrollbar(float x, float y, float height, int alphaByte) {
      float uiScale = this.uiScale;
      if (!(this.maxScrollOffset <= MIN_SCROLLBAR_OVERFLOW)) {
         float barWidth = SCROLLBAR_WIDTH * uiScale;
         float barX = x - barWidth + SCROLLBAR_X_OFFSET * uiScale;
         float visibleFraction = height / (height + this.maxScrollOffset);
         float thumbHeight = Math.max(MIN_SCROLLBAR_THUMB_HEIGHT * uiScale, height * visibleFraction);
         float scrollFraction = this.maxScrollOffset <= 0.0F ? 0.0F : this.scrollOffset / this.maxScrollOffset;
         float thumbY = y + (height - thumbHeight) * scrollFraction;
         this.hitboxes
            .put(
               SCROLLBAR_HITBOX_KEY,
               new float[]{
                  barX - SCROLLBAR_HITBOX_LEFT_PADDING * uiScale,
                  y,
                  barWidth + SCROLLBAR_HITBOX_HORIZONTAL_INSET * uiScale,
                  height
               }
            );
         sg.ShaderGuiDrawing.Rounded.draw(
            barX,
            y,
            barWidth,
            height,
            barWidth / 2.0F,
            this.layout.panelOutline(Math.round(alphaByte * SCROLLBAR_TRACK_ALPHA))
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            barX,
            thumbY,
            barWidth,
            thumbHeight,
            barWidth / 2.0F,
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(alphaByte * SCROLLBAR_THUMB_ALPHA))
         );
      }
   }

   private void renderEntryList(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      float visibility
   ) {
      float uiScale = this.uiScale;
      this.hitboxes.put(LIST_HITBOX_KEY, new float[]{x, y, width, height});
      this.visibleEntries.clear();
      String query = this.searchText.trim().toLowerCase(Locale.ROOT);

      for (sg.LootItemCatalog.Entry entry : this.selectionModel.getEntries()) {
         if (query.isEmpty() || entry.name().toLowerCase(Locale.ROOT).contains(query)) {
            this.visibleEntries.add(entry);
         }
      }

      float columnWidth = (width - COLUMN_GAP * uiScale * 1.0F) / 2.0F;
      int rowCount = (this.visibleEntries.size() + 2 - 1) / 2;
      float contentHeight = rowCount * (ROW_HEIGHT * uiScale + ROW_GAP * uiScale);
      this.maxScrollOffset = Math.max(0.0F, contentHeight - height);
      this.targetScrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, this.targetScrollOffset));
      if (this.visibleEntries.isEmpty()) {
         String emptyText = this.selectionModel.getEntries().isEmpty() ? EMPTY_SELECTION_TEXT : EMPTY_SEARCH_TEXT;
         Fonts.SUS_MEDIUM
            .get(EMPTY_LIST_FONT_SIZE * uiScale)
            .drawStringCenteredBoth(
               emptyText,
               x + width / 2.0F,
               y + height / 2.0F,
               this.layout.subduedTextColor(Math.round(alphaByte * EMPTY_LIST_TEXT_ALPHA))
            );
      } else {
         this.layout.enableScissor(graphics, x, y, width, height);

         for (int entryIndex = 0; entryIndex < this.visibleEntries.size(); entryIndex++) {
            sg.LootItemCatalog.Entry entry = this.visibleEntries.get(entryIndex);
            int column = entryIndex % 2;
            int row = entryIndex / 2;
            float entryX = x
               + column * (columnWidth + COLUMN_X_GAP * uiScale);
            float entryY = y
               + row * (ROW_Y_HEIGHT * uiScale + ROW_Y_GAP * uiScale)
               - this.scrollOffset;
            if (!(entryY + ROW_CULL_HEIGHT * uiScale < y - 2.0F)
               && !(entryY > y + height + 2.0F)) {
               int firstVisibleRow = (int)Math.max(
                  0.0, Math.floor(this.scrollOffset / (FIRST_VISIBLE_ROW_HEIGHT * uiScale + FIRST_VISIBLE_ROW_GAP * uiScale))
               );
               float enterDelay = Math.min(MAX_ROW_ENTER_DELAY, Math.max(0, row - firstVisibleRow) * ROW_ENTER_DELAY_STEP);
               float entryVisibility = visibility <= MIN_LIST_VISIBILITY
                  ? 0.0F
                  : Math.max(0.0F, Math.min(1.0F, (visibility - enterDelay) / Math.max(MIN_ROW_ENTER_DENOMINATOR, 1.0F - enterDelay)));
               this.renderEntry(
                  graphics,
                  entry,
                  entryX,
                  entryY,
                  columnWidth,
                  ENTRY_HEIGHT * uiScale,
                  mouseX,
                  mouseY,
                  alphaByte,
                  entryVisibility
               );
            }
         }

         this.layout.disableScissor(graphics);
         this.renderScrollbar(x + width, y, height, alphaByte);
      }
   }

   private void selectAllText() {
      this.selectionAnchor = 0;
      this.caretIndex = this.searchText.length();
   }

   private void renderEntry(
      GuiGraphics graphics,
      sg.LootItemCatalog.Entry entry,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int alphaByte,
      float visibility
   ) {
      float uiScale = this.uiScale;
      String control = "cell" + entry.id();
      this.hitboxes.put(control, new float[]{x, y, width, height});
      if (!(visibility <= MIN_ENTRY_VISIBILITY)) {
         int alpha = Math.round(alphaByte * visibility);
         y += (1.0F - visibility) * ENTRY_ENTER_OFFSET * uiScale;
         boolean enabled = this.selectionModel.isEnabled(entry.id());
         boolean hovered = this.isPointInside(
               mouseX, mouseY, x, y, width, height
            )
            && this.isInsideList(mouseX, mouseY);
         float hoverProgress = this.animateControl(control + "H", hovered ? 1.0F : 0.0F, ENTRY_HOVER_MILLIS);
         float pressProgress = this.animateControl(
            control + "P", control.equals(this.pressedControl) ? 1.0F : 0.0F, ENTRY_PRESS_MILLIS
         );
         float enabledProgress = this.animateControl(control + "O", enabled ? 1.0F : 0.0F, ENTRY_ENABLED_MILLIS);
         float drawWidth = width;
         float drawHeight = height;
         float drawX = x;
         float drawY = y;
         int fillColor = ColorUtils.lerp(
            this.layout.baseSurface(alpha),
            ColorUtils.withAlpha(
               this.layout.getTheme().animatedPaletteColor(alpha), Math.round((ENABLED_ENTRY_BASE_ALPHA + ENABLED_ENTRY_HOVER_ALPHA * hoverProgress) * visibility)
            ),
            enabledProgress
         );
         fillColor = ColorUtils.lerp(
            fillColor, ColorUtils.argb(0, 0, 0, alpha), ENTRY_PRESS_TINT_WEIGHT * pressProgress
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            drawX,
            drawY,
            drawWidth,
            drawHeight,
            ENTRY_RADIUS * uiScale,
            fillColor
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            drawX,
            drawY,
            drawWidth,
            drawHeight,
            ENTRY_OUTLINE_RADIUS * uiScale,
            ColorUtils.lerp(
               this.layout.panelOutline(alpha),
               this.layout.getTheme().animatedPaletteColor(alpha),
               Math.max(enabledProgress * ENTRY_ENABLED_OUTLINE_WEIGHT, hoverProgress * ENTRY_HOVER_OUTLINE_WEIGHT)
            ),
            ENTRY_OUTLINE_THICKNESS * uiScale
         );
         float iconHoverOffset = ENTRY_ICON_HOVER_OFFSET * uiScale * hoverProgress;
         float iconX = drawX + ENTRY_ICON_X_PADDING * uiScale;
         float iconY = drawY
            + (drawHeight - ENTRY_ICON_CENTER_SIZE * uiScale) / 2.0F
            - iconHoverOffset;
         int iconAlpha = Math.min(
            254,
            Math.round(alphaByte * visibility * (ENTRY_ICON_SIZE + ENTRY_ICON_BASE_ALPHA * Math.max(enabledProgress, hoverProgress)))
         );
         sg.ShaderGuiDrawing.ItemTexture.draw(
            graphics,
            entry.icon(),
            iconX,
            iconY,
            ENTRY_ICON_STATE_ALPHA * uiScale,
            ColorUtils.argb(255, 255, 255, iconAlpha)
         );
         float toggleWidth = TOGGLE_WIDTH * uiScale;
         float toggleHeight = TOGGLE_HEIGHT * uiScale;
         float toggleX = drawX
            + drawWidth
            - TOGGLE_RIGHT_PADDING * uiScale
            - toggleWidth;
         float toggleY = drawY + (drawHeight - toggleHeight) / 2.0F;
         sg.ShaderGuiDrawing.Rounded.draw(
            toggleX,
            toggleY,
            toggleWidth,
            toggleHeight,
            toggleHeight / 2.0F,
            ColorUtils.lerp(
               this.layout.panelOutline(alpha),
               ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alpha), Math.round(alpha * TOGGLE_ENABLED_ALPHA)),
               enabledProgress
            )
         );
         float knobSize = toggleHeight - TOGGLE_KNOB_SIZE_INSET * uiScale;
         float knobX = toggleX
            + TOGGLE_KNOB_X_PADDING * uiScale
            + (toggleWidth - knobSize - TOGGLE_KNOB_TRAVEL_INSET * uiScale) * enabledProgress;
         sg.ShaderGuiDrawing.Rounded.draw(
            knobX,
            toggleY + TOGGLE_KNOB_Y_PADDING * uiScale,
            knobSize,
            knobSize,
            knobSize / 2.0F,
            ColorUtils.argb(255, 255, 255, Math.round(alpha * (TOGGLE_KNOB_BASE_ALPHA + TOGGLE_KNOB_ENABLED_ALPHA * enabledProgress)))
         );
         float textX = iconX + ENTRY_TEXT_ICON_SIZE * uiScale + ENTRY_TEXT_ICON_GAP * uiScale;
         float textWidth = toggleX - ENTRY_TEXT_TOGGLE_GAP * uiScale - textX;
         Fonts.SUS_MEDIUM
            .get(ENTRY_FONT_SIZE * uiScale)
            .drawStringVerticallyCentered(
               this.truncateToWidth(entry.name(), textWidth, ENTRY_TRUNCATION_FONT_SIZE * uiScale),
               textX,
               drawY + drawHeight / 2.0F,
               ColorUtils.lerp(
                  this.layout.subduedTextColor(alpha),
                  this.layout.white(alpha),
                  Math.max(enabledProgress, hoverProgress)
               )
            );
      }
   }

   private boolean hasSelection() {
      return this.caretIndex != this.selectionAnchor;
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      Vector2f mouse = this.toMenuMouse(mouseX, mouseY);
      boolean handled = false;
      if (button == 0 && this.pressedControl != null) {
         String control = this.pressedControl;
         this.pressedControl = null;
         handled = true;
         if (this.isControlHit(control, mouse)) {
            switch (control) {
               case RELEASE_CLOSE_KEY:
                  this.onClose();
                  break;
               case RELEASE_ALL_KEY:
                  this.selectionModel.setAllEnabled(true);
                  break;
               case RELEASE_NONE_KEY:
                  this.selectionModel.setAllEnabled(false);
                  break;
               case RELEASE_DEFAULT_KEY:
                  this.selectionModel.reset();
                  break;
               default:
                  if (control.startsWith(RELEASE_ENTRY_KEY_PREFIX)) {
                     this.selectionModel.toggle(control.substring(4));
                  }
            }
         }
      }

      if (this.draggingScrollbar) {
         this.draggingScrollbar = false;
         handled = true;
      }

      if (this.selectingText) {
         this.selectingText = false;
         handled = true;
      }

      return handled;
   }

   private boolean isControlDown() {
      long windowHandle = mc.getWindow().getWindow();
      return GLFW.glfwGetKey(windowHandle, 341) == 1 || GLFW.glfwGetKey(windowHandle, 345) == 1;
   }

   private void renderHint(float x, float y, float width, int alphaByte) {
      float uiScale = this.uiScale;
      float height = HINT_RENDERED_HEIGHT * uiScale;
      int themeColor = this.layout.getTheme().animatedPaletteColor(alphaByte);
      float pulse = HINT_PULSE_BASE + HINT_PULSE_AMPLITUDE * (float)Math.sin(System.currentTimeMillis() / HINT_PULSE_MILLIS * HINT_PULSE_PHASE);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         HINT_RADIUS * uiScale,
         ColorUtils.withAlpha(themeColor, Math.round(alphaByte * (HINT_FILL_BASE_ALPHA + HINT_FILL_PULSE_ALPHA * pulse)))
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         HINT_OUTLINE_RADIUS * uiScale,
         ColorUtils.withAlpha(themeColor, Math.round(alphaByte * (HINT_OUTLINE_BASE_ALPHA + HINT_OUTLINE_PULSE_ALPHA * pulse))),
         HINT_OUTLINE_THICKNESS * uiScale
      );
      float fontSize = HINT_FONT_SIZE * uiScale;
      String hint = this.selectionModel.getHint();
      String suffix = this.selectionModel.getHintSuffix();
      float hintWidth = this.measureText(hint, fontSize);
      float suffixWidth = this.measureText(suffix, fontSize);
      float textX = x + (width - hintWidth - suffixWidth) / 2.0F;
      float textY = y + height / 2.0F;
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(hint, textX, textY, themeColor);
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            suffix,
            textX + hintWidth,
            textY,
            this.layout.subduedTextColor(alphaByte)
         );
   }

   private int findCaretAt(float mouseX) {
      float fontSize = CARET_HIT_FONT_SIZE * this.uiScale;
      float textWidth = 0.0F;

      for (int index = 0; index < this.searchText.length(); index++) {
         float characterWidth = this.measureText(String.valueOf(this.searchText.charAt(index)), fontSize);
         if (mouseX < this.searchTextX + textWidth + characterWidth / 2.0F) {
            return index;
         }

         textWidth += characterWidth;
      }

      return this.searchText.length();
   }

   public static boolean isSearchFocused() {
      return Minecraft.getInstance().screen instanceof LootGui screen && screen.searchFocused;
   }

   public static void toggle(sg.LootSelectionModel model) {
      Minecraft client = Minecraft.getInstance();
      if (client.screen instanceof LootGui screen) {
         screen.onClose();
      } else {
         client.setScreen(new LootGui(client.screen, model));
      }
   }

   private void deleteSelectedText() {
      int selectionStart = this.getSelectionStart();
      this.searchText = this.searchText.substring(0, selectionStart) + this.searchText.substring(this.getSelectionEnd());
      this.caretIndex = selectionStart;
      this.clearSelection();
      this.targetScrollOffset = 0.0F;
   }

   private float getVisibilityScale(float visibility) {
      return 1.0F + (1.0F - visibility) * VISIBILITY_SCALE_INCREMENT;
   }

   private String truncateToWidth(String text, float width, float fontSize) {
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

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      Vector2f mouse = this.toMenuMouse(mouseX, mouseY);
      if (this.isControlDown()) {
         float previousScale = this.uiScale;
         this.uiScale = clampScale(this.uiScale + (vertical > 0.0 ? SCALE_SCROLL_INCREMENT : SCALE_SCROLL_DECREMENT));
         if (this.uiScale != previousScale) {
            this.saveScale();
         }

         return true;
      } else {
         if (this.maxScrollOffset > MIN_SCROLL_OVERFLOW && this.isInsideList(mouse.x, mouse.y)) {
            this.targetScrollOffset = Math.max(0.0F, Math.min(this.maxScrollOffset, this.targetScrollOffset - (float)vertical * WHEEL_SCROLL_DISTANCE * this.uiScale));
         }

         return true;
      }
   }

   @Override
   public void renderMenuBackground(@NotNull GuiGraphics graphics) {
      if (graphics == null) {
         failNotNullParameter(1);
      }

      int alphaByte = Math.round(BACKDROP_ALPHA * this.visibilityAnimation.getValue());
      sg.ShaderGuiDrawing.Rounded.draw(BACKDROP_X, BACKDROP_Y, this.width + 2, this.height + 2, 0.0F, ColorUtils.argb(0, 0, 0, alphaByte));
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

   @Override
   public void onClose() {
      if (!this.closing) {
         this.closing = true;
         this.searchFocused = false;
         this.pressedControl = null;
         this.draggingScrollbar = false;
         this.saveScale();
      }
   }

   private boolean isInsideList(float mouseX, float mouseY) {
      float[] bounds = this.hitboxes.get(CLIP_LIST_KEY);
      return bounds != null
         && this.isPointInside(
            mouseX,
            mouseY,
            bounds[0],
            bounds[1],
            bounds[2],
            bounds[3]
         );
   }

   public static void toggleStandardLoot() {
      toggle(sg.LootSelectionModel.forStandardLoot());
   }

   private LootGui(Screen parentScreen, sg.LootSelectionModel model) {
      super(Component.literal(SCREEN_TITLE));
      this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, VISIBILITY_DURATION_MILLIS);
      this.controlAnimations = new HashMap<>();
      this.uiScale = 1.0F;
      this.hitboxes = new HashMap<>();
      this.searchText = "";
      this.visibleEntries = new ArrayList<>();
      this.parentScreen = parentScreen;
      this.selectionModel = model;
      this.visibilityAnimation.snapTo(0.0F);
      this.uiScale = loadScale();
   }

   private void releaseMouse() {
      if (this.minecraft != null) {
         if (this.minecraft.mouseHandler.isMouseGrabbed()) {
            this.minecraft.mouseHandler.releaseMouse();
            KeyMapping.releaseAll();
         }
      }
   }

   private void renderPanel(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      float visibility
   ) {
      float uiScale = this.uiScale;
      int alphaByte = Math.round(ALPHA_SCALE * visibility);
      this.layout
         .getTheme()
         .drawPanel(
            x,
            y,
            width,
            height,
            PANEL_RADIUS * uiScale,
            visibility
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         HEADER_HEIGHT * uiScale,
         HEADER_RADIUS * uiScale,
         this.layout.secondarySurface(alphaByte)
      );
      this.renderHeader(
         x, y, width, mouseX, mouseY, alphaByte
      );
      float hintY = y + HINT_HEADER_HEIGHT * uiScale + HINT_TOP_GAP * uiScale;
      this.renderHint(
         x + HINT_SIDE_PADDING * uiScale,
         hintY,
         width - HINT_HORIZONTAL_INSET * uiScale * 2.0F,
         alphaByte
      );
      float listY = hintY + HINT_HEIGHT * uiScale + HINT_BOTTOM_GAP * uiScale;
      float listHeight = height
         - (listY - y)
         - LIST_BOTTOM_PADDING * uiScale
         - FOOTER_HEIGHT_RESERVE * uiScale;
      this.renderEntryList(
         graphics,
         x + LIST_SIDE_PADDING * uiScale,
         listY,
         width - LIST_HORIZONTAL_INSET * uiScale * 2.0F,
         listHeight,
         mouseX,
         mouseY,
         alphaByte,
         visibility
      );
      this.renderActions(
         x + ACTIONS_SIDE_PADDING * uiScale,
         y
            + height
            - ACTIONS_BOTTOM_PADDING * uiScale
            - ACTIONS_HEIGHT_RESERVE * uiScale
            + ACTIONS_Y_OFFSET * uiScale,
         width - ACTIONS_HORIZONTAL_INSET * uiScale * 2.0F,
         mouseX,
         mouseY,
         alphaByte
      );
   }

   private static float clampScale(float scale) {
      return Math.max(MIN_UI_SCALE, Math.min(MAX_UI_SCALE, scale));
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

   private void renderHeader(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float uiScale = this.uiScale;
      float fontSize = HEADER_FONT_SIZE * uiScale;
      float centerY = y + HEADER_CENTER_HEIGHT * uiScale / 2.0F;
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawStringVerticallyCentered(
            HEADER_ICON,
            x + HEADER_ICON_X_OFFSET * uiScale,
            centerY - HEADER_ICON_Y_OFFSET * uiScale,
            this.layout.getTheme().animatedPaletteColor(alphaByte)
         );
      float titleX = x
         + TITLE_X_PADDING * uiScale
         + Fonts.ICONS_NEW.get(fontSize).stringWidth(MEASURED_HEADER_ICON)
         + ICON_TITLE_GAP * uiScale;
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(this.selectionModel.getTitle(), titleX, centerY, this.layout.white(alphaByte));
      float closeSize = CLOSE_BUTTON_SIZE * uiScale;
      float closeX = x + width - CLOSE_RIGHT_PADDING * uiScale - closeSize;
      float closeY = centerY - closeSize / 2.0F;
      this.hitboxes.put(CLOSE_HITBOX_KEY, new float[]{closeX, closeY, closeSize, closeSize});
      float closeHover = this.animateControl(
         CLOSE_ANIMATION_KEY,
         this.isPointInside(
               mouseX,
               mouseY,
               closeX,
               closeY,
               closeSize,
               closeSize
            )
            ? 1.0F
            : 0.0F,
         CLOSE_HOVER_MILLIS
      );
      if (closeHover > MIN_CLOSE_HOVER) {
         sg.ShaderGuiDrawing.Rounded.draw(
            closeX,
            closeY,
            closeSize,
            closeSize,
            CLOSE_HOVER_RADIUS * uiScale,
            ColorUtils.argb(235, 90, 90, Math.round(alphaByte * CLOSE_HOVER_ALPHA * closeHover))
         );
      }

      Fonts.ICONS_NEW
         .get(CLOSE_ICON_SIZE * uiScale)
         .drawStringCenteredBoth(
            CLOSE_ICON,
            closeX + closeSize / 2.0F,
            closeY + closeSize / 2.0F,
            ColorUtils.lerp(this.layout.subduedTextColor(alphaByte), ColorUtils.argb(255, 120, 120, alphaByte), closeHover)
         );
      float searchHeight = SEARCH_HEIGHT * uiScale;
      float searchWidth = SEARCH_WIDTH * uiScale;
      float searchX = closeX - SEARCH_CLOSE_GAP * uiScale - searchWidth;
      float searchY = centerY - searchHeight / 2.0F;
      this.hitboxes.put(SEARCH_HITBOX_KEY, new float[]{searchX, searchY, searchWidth, searchHeight});
      float searchFocus = this.animateControl(SEARCH_FOCUS_ANIMATION_KEY, this.searchFocused ? 1.0F : 0.0F, SEARCH_FOCUS_MILLIS);
      float searchHover = this.animateControl(
         SEARCH_HOVER_ANIMATION_KEY,
         this.isPointInside(
               mouseX,
               mouseY,
               searchX,
               searchY,
               searchWidth,
               searchHeight
            )
            ? 1.0F
            : 0.0F,
         SEARCH_HOVER_MILLIS
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         searchX,
         searchY,
         searchWidth,
         searchHeight,
         SEARCH_RADIUS * uiScale,
         this.layout.baseSurface(alphaByte)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         searchX,
         searchY,
         searchWidth,
         searchHeight,
         SEARCH_OUTLINE_RADIUS * uiScale,
         ColorUtils.lerp(
            this.layout.panelOutline(alphaByte),
            this.layout.getTheme().animatedPaletteColor(alphaByte),
            Math.max(searchFocus, searchHover * SEARCH_HOVER_OUTLINE_WEIGHT)
         ),
         SEARCH_OUTLINE_THICKNESS * uiScale
      );
      float searchFontSize = SEARCH_FONT_SIZE * uiScale;
      this.searchTextX = searchX + SEARCH_TEXT_X_PADDING * uiScale;
      boolean searchEmpty = this.searchText.isEmpty();
      String displayText = searchEmpty && !this.searchFocused ? SEARCH_PLACEHOLDER : this.searchText;
      int textColor = searchEmpty && !this.searchFocused
         ? this.layout.subduedTextColor(Math.round(alphaByte * SEARCH_PLACEHOLDER_ALPHA))
         : this.layout.white(alphaByte);
      float selectionProgress = this.animateControl(SEARCH_SELECTION_ANIMATION_KEY, this.hasSelection() ? 1.0F : 0.0F, SEARCH_SELECTION_MILLIS);
      if (selectionProgress > MIN_SELECTION_PROGRESS && !searchEmpty) {
         float selectionX = this.searchTextX + this.measureText(this.searchText.substring(0, this.getSelectionStart()), searchFontSize);
         float selectionWidth = this.measureText(this.searchText.substring(this.getSelectionStart(), this.getSelectionEnd()), searchFontSize);
         sg.ShaderGuiDrawing.Rounded.draw(
            selectionX - 1.0F * uiScale,
            searchY + SELECTION_Y_PADDING * uiScale,
            selectionWidth + 2.0F * uiScale,
            searchHeight - SELECTION_HEIGHT_INSET * uiScale,
            2.0F * uiScale,
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(SELECTION_ALPHA * selectionProgress))
         );
      }

      Fonts.SUS_MEDIUM.get(searchFontSize).drawStringVerticallyCentered(displayText, this.searchTextX, centerY, textColor);
      if (this.searchFocused && !this.hasSelection()) {
         float caretAlpha = System.currentTimeMillis() / CARET_BLINK_MILLIS % CARET_BLINK_PHASES == 0L ? 1.0F : DIM_CARET_ALPHA;
         float caretX = this.searchTextX
            + this.measureText(this.searchText.substring(0, Math.min(this.caretIndex, this.searchText.length())), searchFontSize);
         sg.ShaderGuiDrawing.Rounded.draw(
            caretX + CARET_X_OFFSET * uiScale,
            searchY + CARET_Y_PADDING * uiScale,
            CARET_WIDTH * uiScale,
            searchHeight - CARET_HEIGHT_INSET * uiScale,
            0.0F,
            ColorUtils.withAlpha(this.layout.getTheme().animatedPaletteColor(alphaByte), Math.round(CARET_ALPHA_SCALE * caretAlpha))
         );
      }
   }

   private float animateControl(String key, float target, long durationMillis) {
      Animation animation = this.controlAnimations
         .computeIfAbsent(key, animationCacheKey -> new Animation(Easing.SINE_IN_OUT, durationMillis));
      animation.animateTo(target);
      return animation.getValue();
   }

   private void renderActions(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int alphaByte
   ) {
      float uiScale = this.uiScale;
      float buttonHeight = ACTION_HEIGHT * uiScale;
      float buttonWidth = ACTION_WIDTH * uiScale;
      float gap = ACTION_GAP * uiScale;
      float buttonX = x + width - buttonWidth;
      this.renderActionButton(
         DEFAULT_ACTION_KEY,
         DEFAULT_ACTION_LABEL,
         buttonX,
         y,
         buttonWidth,
         buttonHeight,
         mouseX,
         mouseY,
         alphaByte,
         !this.selectionModel.isDefault()
      );
      buttonX -= buttonWidth + gap;
      this.renderActionButton(
         NONE_ACTION_KEY,
         NONE_ACTION_LABEL,
         buttonX,
         y,
         buttonWidth,
         buttonHeight,
         mouseX,
         mouseY,
         alphaByte,
         this.selectionModel.countEnabled() > 0
      );
      buttonX -= buttonWidth + gap;
      this.renderActionButton(
         ALL_ACTION_KEY,
         ALL_ACTION_LABEL,
         buttonX,
         y,
         buttonWidth,
         buttonHeight,
         mouseX,
         mouseY,
         alphaByte,
         this.selectionModel.countEnabled() < this.selectionModel.getEntries().size()
      );
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.searchFocused) {
         if (keyCode == 256) {
            this.onClose();
            return true;
         } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
         }
      } else {
         boolean controlDown = (modifiers & 2) != 0;
         boolean shiftDown = (modifiers & 1) != 0;
         if (controlDown && keyCode == 65) {
            this.selectAllText();
            return true;
         }

         if (controlDown && keyCode == 67) {
            if (this.hasSelection() && this.minecraft != null) {
               this.minecraft.keyboardHandler.setClipboard(this.getSelectedText());
            }

            return true;
         } else if (controlDown && keyCode == 88) {
            if (this.hasSelection() && this.minecraft != null) {
               this.minecraft.keyboardHandler.setClipboard(this.getSelectedText());
               this.deleteSelectedText();
            }

            return true;
         } else if (controlDown && keyCode == 86) {
            String clipboard = this.minecraft == null ? null : this.minecraft.keyboardHandler.getClipboard();
            if (clipboard != null && !clipboard.isEmpty()) {
               this.insertSearchText(clipboard);
            }

            return true;
         } else if (keyCode == 256) {
            if (this.searchText.isEmpty()) {
               this.searchFocused = false;
               this.onClose();
            } else {
               this.setSearchText("");
            }

            return true;
         } else {
            if (keyCode == 257 || keyCode == 335) {
               this.searchFocused = false;
               this.clearSelection();
               return true;
            }

            if (keyCode == 259) {
               if (this.hasSelection()) {
                  this.deleteSelectedText();
               } else if (this.caretIndex > 0) {
                  this.searchText = this.searchText.substring(0, this.caretIndex - 1) + this.searchText.substring(this.caretIndex);
                  this.caretIndex--;
                  this.clearSelection();
                  this.targetScrollOffset = 0.0F;
               }

               return true;
            } else if (keyCode == 261) {
               if (this.hasSelection()) {
                  this.deleteSelectedText();
               } else if (this.caretIndex < this.searchText.length()) {
                  this.searchText = this.searchText.substring(0, this.caretIndex) + this.searchText.substring(this.caretIndex + 1);
                  this.targetScrollOffset = 0.0F;
               }

               return true;
            } else if (keyCode == 263 || keyCode == 262) {
               boolean movingRight = keyCode == 262;
               if (!shiftDown && this.hasSelection()) {
                  this.caretIndex = movingRight ? this.getSelectionEnd() : this.getSelectionStart();
               } else {
                  this.caretIndex = Math.max(0, Math.min(this.searchText.length(), this.caretIndex + (movingRight ? 1 : -1)));
               }

               if (!shiftDown) {
                  this.clearSelection();
               }

               return true;
            } else {
               if (keyCode != 268 && keyCode != 269) {
                  return true;
               }

               this.caretIndex = keyCode == 269 ? this.searchText.length() : 0;
               if (!shiftDown) {
                  this.clearSelection();
               }

               return true;
            }
         }
      }
   }

   private static float loadScale() {
      try {
         Path path = getScalePath();
         return !Files.exists(path) ? 1.0F : clampScale(Float.parseFloat(Files.readString(path).trim().split(SCALE_TOKEN_SEPARATOR)[0]));
      } catch (Exception loadFailure) {
         return 1.0F;
      }
   }

   private static void failNotNullParameter(int parameterIndex) {
      String messageFormat = NOT_NULL_MESSAGE_FORMAT;
      Object[] arguments = new Object[3];
      switch (parameterIndex) {
         case 0:
         default:
            arguments[0] = NOT_NULL_CLIENT_PARAMETER;
            break;
         case 1:
         case 2:
            arguments[0] = NOT_NULL_GRAPHICS_PARAMETER;
      }

      arguments[1] = NOT_NULL_OWNER;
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
