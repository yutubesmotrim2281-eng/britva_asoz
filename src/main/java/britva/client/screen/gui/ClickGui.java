package britva.client.screen.gui;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.config.ModuleConfigSerializer;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeManager;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumMap;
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
import sg.CategoryModulePanel;
import sg.SlidingTextRenderer;
import sg.SearchTextPanel;
import sg.UiOpacityLayer;
import sg.ConfigListPanel;
import sg.GameInputPassthroughScreen;
import sg.ServerEventsPanel;
import sg.ModuleKeybindPopup;
import britva.client.ui.setting.ModuleSettingsPanel;
import sg.DiscordRpcButtonPanel;
import sg.ThemeEditorPanel;
import sg.ShaderGuiDrawing;
import sg.ClickGuiLayout;

public final class ClickGui extends Screen implements MinecraftAccess, sg.GameInputPassthroughScreen {
   private final sg.ClickGuiLayout layout = new sg.ClickGuiLayout();
   private final ModuleSettingsPanel settingsPanel = new ModuleSettingsPanel(this.layout);
   public static sg.SearchTextPanel searchPanel;
   private final sg.DiscordRpcButtonPanel discordButton = new sg.DiscordRpcButtonPanel(this.layout);
   private final sg.ModuleKeybindPopup keybindPopup = new sg.ModuleKeybindPopup(this.layout);
   private final sg.ConfigListPanel configPanel = new sg.ConfigListPanel(this.layout);
   private final sg.ThemeEditorPanel themePanel = new sg.ThemeEditorPanel(this.layout);
   private final sg.ServerEventsPanel eventsPanel = new sg.ServerEventsPanel(this.layout);
   private final sg.UiOpacityLayer opacityLayer = new sg.UiOpacityLayer();
   private final Animation openAnimation;
   private final Animation pageAnimation;
   private final sg.SlidingTextRenderer descriptionRenderer;
   private final Map<ClickGui.Page, Animation> pageButtonAnimations;
   private final List<sg.CategoryModulePanel> categoryPanels;
   private ClickGui.Page currentPage;
   private ClickGui.Page pendingPage;
   private boolean closing;
   private boolean resizing;
   private boolean switchingPage;
   private float scale;
   private static final float INITIAL_SCALE = 1.0F;
   private static final float INITIAL_MIN_SCALE = 0.9F;
   private static final float INITIAL_MAX_SCALE = 1.3F;
   private static final float INITIAL_SCALE_STEP = 0.1F;
   private float offsetX;
   private float offsetY;
   private float targetOffsetX;
   private float targetOffsetY;
   private boolean dragging;
   private static final String SCREEN_TITLE = "Britva";
   private static final long OPEN_DURATION_MILLIS = 360L;
   private static final long PAGE_DURATION_MILLIS = 260L;
   private static final long DESCRIPTION_DURATION_MILLIS = 360L;
   private static final float DESCRIPTION_SLIDE_DISTANCE = 8.0F;
   private static final float MIN_HINT_OPACITY = 0.01F;
   private static final String SCALE_HINT_TEXT = "CTRL + колесо - масштаб | CTRL + СКМ - сбросить масштаб";
   private static final String MOVE_HINT_TEXT = "CTRL + ЛКМ по пустому месту - двигать GUI | CTRL + ПКМ - вернуть на место";
   private static final float HINT_FONT_SIZE = 6.0F;
   private static final float HINT_ALPHA_SCALE = 125.0F;
   private static final float HINT_CENTER_WIDTH_DIVISOR = 4.0F;
   private static final float HINT_Y_GUI_SCALE_1 = 20.0F;
   private static final float HINT_Y_GUI_SCALE_2 = 25.0F;
   private static final float HINT_Y_GUI_SCALE_3 = 30.0F;
   private static final float HINT_Y_GUI_SCALE_4 = 37.0F;
   private static final float HINT_Y_GUI_SCALE_5 = 45.0F;
   private static final float HINT_Y_GUI_SCALE_6 = 53.5F;
   private static final float HINT_Y_GUI_SCALE_7 = 62.0F;
   private static final float HINT_Y_GUI_SCALE_8 = 69.5F;
   private static final float HINT_Y_GUI_SCALE_AUTO = 79.0F;
   private static final float CLOSE_THRESHOLD = 0.01F;
   private static final float BACKGROUND_ALPHA_SCALE = 100.0F;
   private static final float BACKGROUND_X = -1.0F;
   private static final float BACKGROUND_Y = -1.0F;
   private static final float SCALE_INCREMENT = 0.1F;
   private static final float SCALE_DECREMENT = -0.1F;
   private static final float MIN_SCROLL_SCALE = 0.9F;
   private static final float MAX_SCROLL_SCALE = 1.3F;
   private static final float PAGE_BAR_ALPHA_SCALE = 255.0F;
   private static final float PAGE_BUTTON_SIZE = 24.0F;
   private static final float PAGE_BUTTON_GAP = 4.0F;
   private static final float PAGE_BAR_WIDTH = 108.0F;
   private static final String GUI_GLYPH = "e";
   private static final String CONFIGS_GLYPH = "c";
   private static final String THEMES_GLYPH = "n";
   private static final String EVENTS_GLYPH = "9";
   private static final float EVENTS_BUTTON_INDEX = 3.0F;
   private static final float DESCRIPTION_FONT_SIZE = 6.0F;
   private static final float DESCRIPTION_ALPHA_SCALE = 170.0F;
   private static final String MISSING_MODULE_DESCRIPTION = "У данного модуля еще нету описания.";
   private static final float PAGE_MATERIAL_RADIUS = 8.0F;
   private static final float PAGE_ALPHA_NORMALIZER = 255.0F;
   private static final float PAGE_FILL_RADIUS = 8.0F;
   private static final float PAGE_OUTLINE_RADIUS = 8.0F;
   private static final float PAGE_OUTLINE_WIDTH = 0.5F;
   private static final float PAGE_ICON_SIZE = 7.0F;
   private static final float PAGE_HIT_BUTTON_SIZE = 24.0F;
   private static final float PAGE_HIT_BUTTON_GAP = 4.0F;
   private static final float PAGE_HIT_BAR_WIDTH = 108.0F;
   private static final float EVENTS_HIT_BUTTON_INDEX = 3.0F;
   private static final float PAGE_BAR_RIGHT_PADDING = 8.0F;
   private static final float PAGE_BAR_TOP = 8.0F;
   private static final float ANIMATION_SCALE_EXPANSION = 0.11F;
   private static final float PAGE_SWITCH_THRESHOLD = 0.01F;
   private static final float OFFSET_X_SMOOTHING = 0.25F;
   private static final float OFFSET_Y_SMOOTHING = 0.25F;
   private static final float OFFSET_X_SNAP_DISTANCE = 0.05F;
   private static final float OFFSET_Y_SNAP_DISTANCE = 0.05F;
   private static final float OFFSET_X_LIMIT_DIVISOR = 4.0F;
   private static final float OFFSET_Y_LIMIT_DIVISOR = 4.0F;
   private static final String STATE_DIRECTORY = "britva";
   private static final String STATE_FILENAME = "clickgui.txt";
   private static final String STATE_WHITESPACE_REGEX = "\\s+";
   private static final float MIN_LOADED_SCALE = 0.9F;
   private static final float MAX_LOADED_SCALE = 1.3F;
   private static final String SAVED_STATE_DIRECTORY = "britva";
   private static final String SAVED_STATE_FILENAME = "clickgui.txt";
   private static final String SAVED_STATE_WHITESPACE_REGEX = "\\s+";
   private static final float MIN_SAVED_SCALE = 0.9F;
   private static final float MAX_SAVED_SCALE = 1.3F;
   private static final String STATE_FORMAT = "%.2f %.4f %.4f";
   private static final long PAGE_BUTTON_DURATION_MILLIS = 200L;
   private static final String NULL_ARGUMENT_MESSAGE = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String NULL_MINECRAFT_ARGUMENT = "minecraft";
   private static final String NULL_GRAPHICS_ARGUMENT = "g";
   private static final String NULL_OWNER_NAME = "britva/client/screen/gui/ClickGui";
   private static final String NULL_RESIZE_METHOD = "resize";
   private static final String NULL_RENDER_METHOD = "render";
   private static final String NULL_BACKGROUND_METHOD = "renderMenuBackground";

   private void saveState() {
      try {
         Path statePath = this.getStatePath();
         Files.createDirectories(statePath.getParent());
         Files.writeString(statePath, String.format(Locale.US, STATE_FORMAT, this.scale, this.targetOffsetX / this.getOffsetXLimit(), this.targetOffsetY / this.getOffsetYLimit()));
      } catch (Exception ignoredSaveFailure) {
      }
   }

   private float getHintY() {
      int guiScale = mc.options.guiScale().get();
      if (guiScale == 1) {
         return HINT_Y_GUI_SCALE_1;
      } else if (guiScale == 2) {
         return HINT_Y_GUI_SCALE_2;
      } else if (guiScale == 3) {
         return HINT_Y_GUI_SCALE_3;
      } else if (guiScale == 4) {
         return HINT_Y_GUI_SCALE_4;
      } else if (guiScale == 5) {
         return HINT_Y_GUI_SCALE_5;
      } else if (guiScale == 6) {
         return HINT_Y_GUI_SCALE_6;
      } else if (guiScale == 7) {
         return HINT_Y_GUI_SCALE_7;
      } else {
         return guiScale == 8 ? HINT_Y_GUI_SCALE_8 : HINT_Y_GUI_SCALE_AUTO;
      }
   }

   private boolean startDragging(sg.ClickGuiLayout.Area area, float mouseX, float mouseY, int button) {
      if (button == 0 && this.isControlDown() && !this.containsInteractiveArea(area, mouseX, mouseY)) {
         this.dragging = true;
         this.settingsPanel.close();
         return true;
      } else {
         return false;
      }
   }

   private void renderHints(float opacity) {
      if (!(opacity <= MIN_HINT_OPACITY)) {
         String scaleHint = SCALE_HINT_TEXT;
         String moveHint = MOVE_HINT_TEXT;
         float centerX = this.getHintCenterX();
         float y = this.getHintY();
         GuiTransform.pushScale(centerX, y, 1.0F);

         try {
            float fontSize = HINT_FONT_SIZE * this.scale;
            int scaleHintColor = ColorUtils.argb(255, 255, 255, Math.round(HINT_ALPHA_SCALE * opacity));
            int moveHintColor = ColorUtils.argb(
               255, 255, 255, Math.round((!this.dragging && this.offsetX == 0.0F && this.offsetY == 0.0F ? 125 : 190) * opacity)
            );
            float scaleHintWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(scaleHint);
            Fonts.SUS_MEDIUM
               .get(fontSize)
               .drawString(
                  scaleHint,
                  centerX - scaleHintWidth / 2.0F,
                  y,
                  scaleHintColor
               );
            float lineOffset = Fonts.SUS_MEDIUM.get(fontSize).fontSize() + 2.0F * this.scale;
            float moveHintWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(moveHint);
            Fonts.SUS_MEDIUM
               .get(fontSize)
               .drawString(
                  moveHint,
                  centerX - moveHintWidth / 2.0F,
                  y + lineOffset,
                  moveHintColor
               );
         } finally {
            GuiTransform.pop();
         }
      }
   }

   private sg.ClickGuiLayout.Area getColumnArea() {
      float halfWidth = mc.getWindow().getScreenWidth() / 2.0F;
      float halfHeight = mc.getWindow().getScreenHeight() / 2.0F;
      sg.ClickGuiLayout.Area area = this.layout.columnArea(halfWidth, halfHeight, this.categoryPanels.size());
      return this.offsetX == 0.0F && this.offsetY == 0.0F
         ? area
         : new sg.ClickGuiLayout.Area(
            area.x() + Math.round(this.offsetX),
            area.y() + Math.round(this.offsetY),
            area.w(),
            area.h(),
            area.gap(),
            area.total()
         );
   }

   private boolean clickThemePanel(
      sg.ClickGuiLayout.Area area, float mouseX, float mouseY, int button
   ) {
      sg.ClickGuiLayout.Box box = this.layout.compactDialogBox(area);
      if (button == 0 && this.themePanel.containsCloseButton(box, mouseX, mouseY)) {
         this.switchPage(ClickGui.Page.GUI);
         return true;
      } else {
         return this.themePanel.mouseClicked(box, mouseX, mouseY, button);
      }
   }

   private String getHoveredDescription(sg.ClickGuiLayout.Area area, float mouseX, float mouseY) {
      for (sg.CategoryModulePanel panel : this.categoryPanels) {
         Module module = panel.withSearch(searchPanel.getSearchQuery())
            .getHoveredModule(panel.getColumnBox(area), mouseX, mouseY);
         if (module != null) {
            if (module.getDescription() != null && !module.getDescription().isBlank()) {
               return module.getDescription();
            }

            return MISSING_MODULE_DESCRIPTION;
         }
      }

      return "";
   }

   @Override
   public void removed() {
      this.dragging = false;
      this.saveState();
      ModuleConfigSerializer.getInstance().saveCurrent();
      ThemeManager.getInstance().save();
      this.settingsPanel.release();
      searchPanel.reset();
      this.eventsPanel.clearSearch();
      this.keybindPopup.closeImmediately(true);
      this.opacityLayer.release();
      super.removed();
   }

   private boolean containsInteractiveArea(sg.ClickGuiLayout.Area area, float mouseX, float mouseY) {
      if (this.currentPage == ClickGui.Page.CONFIGS) {
         return this.containsBox(this.layout.narrowPanelBox(area), mouseX, mouseY);
      }

      if (this.currentPage == ClickGui.Page.THEMES) {
         return this.containsBox(this.layout.compactDialogBox(area), mouseX, mouseY);
      }

      if (this.currentPage == ClickGui.Page.EVENTS) {
         return this.containsBox(this.layout.wideDialogBox(area), mouseX, mouseY);
      }

      if (this.settingsPanel.hasActiveOrPendingPanel() && this.settingsPanel.contains(mouseX, mouseY)) {
         return true;
      }

      if (this.containsBox(this.layout.bottomBarBox(area), mouseX, mouseY)) {
         return true;
      }

      if (this.containsBox(this.layout.adjacentButtonBox(area), mouseX, mouseY)) {
         return true;
      }

      for (sg.CategoryModulePanel panel : this.categoryPanels) {
         if (this.containsBox(panel.getColumnBox(area), mouseX, mouseY)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      if (this.currentPage == ClickGui.Page.GUI && searchPanel.charTyped(character)) {
         return true;
      } else if (this.currentPage == ClickGui.Page.EVENTS && this.eventsPanel.charTyped(character)) {
         return true;
      } else {
         return this.settingsPanel.charTyped(character, modifiers)
            ? true
            : super.charTyped(character, modifiers);
      }
   }

   private ClickGui.Page hitPageButton(float mouseX, float mouseY, int button) {
      if (button != 0) {
         return null;
      } else {
         float scale = this.scale;
         float buttonSize = PAGE_HIT_BUTTON_SIZE * scale;
         float gap = PAGE_HIT_BUTTON_GAP * scale;
         float y = this.getPageBarY();
         float barWidth = PAGE_HIT_BAR_WIDTH;
         float x = this.getPageBarRight() - barWidth * scale;
         if (this.layout
            .contains(
               mouseX,
               mouseY,
               x,
               y,
               buttonSize,
               buttonSize
            )) {
            return ClickGui.Page.GUI;
         } else if (this.layout
            .contains(
               mouseX,
               mouseY,
               x + buttonSize + gap,
               y,
               buttonSize,
               buttonSize
            )) {
            return ClickGui.Page.CONFIGS;
         } else if (this.layout
            .contains(
               mouseX,
               mouseY,
               x + (buttonSize + gap) * 2.0F,
               y,
               buttonSize,
               buttonSize
            )) {
            return ClickGui.Page.THEMES;
         } else {
            return this.layout
                  .contains(
                     mouseX,
                     mouseY,
                     x + (buttonSize + gap) * EVENTS_HIT_BUTTON_INDEX,
                     y,
                     buttonSize,
                     buttonSize
                  )
               ? ClickGui.Page.EVENTS
               : null;
         }
      }
   }

   public static boolean isOverPageButton(float mouseX, float mouseY) {
      try {
         ClickGui screen = BritvaClient.getInstance().getClickGui();
         return screen != null && Minecraft.getInstance().screen == screen
            ? screen.hitPageButton(mouseX, mouseY, 0) != null
            : false;
      } catch (Throwable ignoredLookupFailure) {
         return false;
      }
   }

   private void loadState() {
      try {
         Path statePath = this.getStatePath();
         if (!Files.exists(statePath)) {
            return;
         }

         String[] components = Files.readString(statePath).trim().replace(',', '.').split(STATE_WHITESPACE_REGEX);
         this.scale = Math.max(MIN_LOADED_SCALE, Math.min(MAX_LOADED_SCALE, Float.parseFloat(components[0])));
         if (components.length < 3) {
            return;
         }

         float normalizedX = Float.parseFloat(components[1]);
         float normalizedY = Float.parseFloat(components[2]);
         if (!Float.isFinite(normalizedX) || !Float.isFinite(normalizedY)) {
            return;
         }

         this.setPosition(normalizedX * this.getOffsetXLimit(), normalizedY * this.getOffsetYLimit());
      } catch (Exception ignoredLoadFailure) {
      }
   }

   private float getPageBarY() {
      return PAGE_BAR_TOP;
   }

   private void renderPageButton(
      ClickGui.Page page,
      String glyph,
      float x,
      float y,
      float size,
      int alphaByte,
      float scale
   ) {
      float selectedProgress = this.getPageButtonProgress(page);
      int fillColor = ColorUtils.lerp(
         this.layout.panelFill(alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), selectedProgress
      );
      int outlineColor = ColorUtils.lerp(
         this.layout.panelOutline(alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), selectedProgress
      );
      int iconColor = ColorUtils.lerp(
         this.layout.subduedTextColor(alphaByte), this.layout.panelFill(alphaByte), selectedProgress
      );
      this.layout
         .getTheme()
         .drawMaterialPanel(
            x,
            y,
            size,
            size,
            PAGE_MATERIAL_RADIUS * scale,
            alphaByte / PAGE_ALPHA_NORMALIZER
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         size,
         size,
         PAGE_FILL_RADIUS * scale,
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         size,
         size,
         PAGE_OUTLINE_RADIUS * scale,
         outlineColor,
         PAGE_OUTLINE_WIDTH * scale
      );
      float fontSize = PAGE_ICON_SIZE * scale;
      float iconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(glyph);
      float iconHeight = Fonts.ICONS_NEW.get(fontSize).fontSize();
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawString(
            glyph,
            x + size / 2.0F - iconWidth / 2.0F,
            y + size / 2.0F - iconHeight / 2.0F,
            iconColor
         );
   }

   public ClickGui() {
      super(Component.literal(SCREEN_TITLE));
      this.openAnimation = new Animation(Easing.SINE_IN_OUT, OPEN_DURATION_MILLIS);
      this.pageAnimation = new Animation(Easing.SINE_IN_OUT, PAGE_DURATION_MILLIS);
      this.descriptionRenderer = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, DESCRIPTION_DURATION_MILLIS, DESCRIPTION_SLIDE_DISTANCE);
      this.pageButtonAnimations = new EnumMap<>(ClickGui.Page.class);
      this.categoryPanels = Arrays.stream(Category.values())
         .map(category -> new sg.CategoryModulePanel(category, this.settingsPanel, this.layout))
         .toList();
      this.currentPage = ClickGui.Page.GUI;
      this.pendingPage = ClickGui.Page.GUI;
      this.scale = 1.0F;
      this.openAnimation.snapTo(0.0F);
      this.pageAnimation.snapTo(1.0F);
   }

   @Override
   public void renderMenuBackground(@NotNull GuiGraphics graphics) {
      if (graphics == null) {
         reportNullArgument(2);
      }

      int alphaByte = Math.round(BACKGROUND_ALPHA_SCALE * this.openAnimation.getValue());
      sg.ShaderGuiDrawing.Rounded.draw(BACKGROUND_X, BACKGROUND_Y, this.width + 2, this.height + 2, 0.0F, ColorUtils.argb(0, 0, 0, alphaByte));
   }

   private float getOpenScale(float progress) {
      return this.getAnimationScale(progress);
   }

   @Override
   public boolean passesGameInput() {
      return false;
   }

   private void switchPage(ClickGui.Page page) {
      if (this.currentPage != page && !this.switchingPage) {
         this.pendingPage = page;
         this.switchingPage = true;
         this.settingsPanel.close();
      }
   }

   private boolean isControlDown() {
      long windowHandle = mc.getWindow().getWindow();
      return GLFW.glfwGetKey(windowHandle, 341) == 1 || GLFW.glfwGetKey(windowHandle, 345) == 1;
   }

   private float getHintCenterX() {
      return mc.getWindow().getScreenWidth() / HINT_CENTER_WIDTH_DIVISOR;
   }

   private float getAnimationScale(float progress) {
      float scaleExpansion = ANIMATION_SCALE_EXPANSION;
      return 1.0F + (1.0F - progress) * scaleExpansion;
   }

   private boolean openHoveredModuleKeybind(sg.ClickGuiLayout.Area area, float mouseX, float mouseY) {
      for (sg.CategoryModulePanel panel : this.categoryPanels) {
         sg.CategoryModulePanel.Hit hit = panel.withSearch(searchPanel.getSearchQuery())
            .hitTest(panel.getColumnBox(area), mouseX, mouseY);
         if (hit != null) {
            this.keybindPopup.closeImmediately(true);
            this.keybindPopup
               .openFor(
                  hit.mod(),
                  hit.x(),
                  hit.y(),
                  hit.w(),
                  hit.h()
               );
            this.settingsPanel.close();
            return true;
         }
      }

      return false;
   }

   public static sg.SearchTextPanel getSearchPanel() {
      return searchPanel;
   }

   private void renderDescription(sg.ClickGuiLayout.Area area, float mouseX, float mouseY, float opacity) {
      String description = this.getHoveredDescription(area, mouseX, mouseY);
      float y = area.y() / 2.0F;
      GuiTransform.pushScale(area.cx(), y, 1.0F);

      try {
         this.descriptionRenderer
            .renderCentered(
               Fonts.SIM,
               DESCRIPTION_FONT_SIZE * this.scale,
               description,
               area.cx(),
               y,
               ColorUtils.argb(255, 255, 255, Math.round(DESCRIPTION_ALPHA_SCALE * opacity))
            );
      } finally {
         GuiTransform.pop();
      }
   }

   private void renderPage(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Area area,
      float mouseX,
      float mouseY,
      float opacity
   ) {
      if (this.currentPage == ClickGui.Page.CONFIGS) {
         this.configPanel.render(graphics, this.layout.narrowPanelBox(area), mouseX, mouseY);
      } else if (this.currentPage == ClickGui.Page.THEMES) {
         this.themePanel.render(graphics, this.layout.compactDialogBox(area), mouseX, mouseY);
      } else if (this.currentPage == ClickGui.Page.EVENTS) {
         this.eventsPanel.render(graphics, this.layout.wideDialogBox(area), mouseX, mouseY);
      } else {
         this.categoryPanels
            .forEach(
               panel -> panel.withSearch(searchPanel.getSearchQuery())
                  .render(
                     graphics,
                     panel.getColumnBox(area),
                     mouseX,
                     mouseY,
                     opacity
                  )
            );
         searchPanel.render(
            graphics, this.layout.bottomBarBox(area), mouseX, mouseY, opacity
         );
         this.discordButton
            .render(graphics, this.layout.adjacentButtonBox(area), mouseX, mouseY, opacity);
      }
   }

   private float getPageBarRight() {
      float rightPadding = PAGE_BAR_RIGHT_PADDING;
      return mc.getWindow().getScreenWidth() / 2.0F - rightPadding;
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
      this.layout.setScale(this.scale);
      if (this.isControlDown()) {
         float previousScale = this.scale;
         this.scale = this.scale + (verticalScroll > 0.0 ? SCALE_INCREMENT : SCALE_DECREMENT);
         this.scale = Math.max(MIN_SCROLL_SCALE, Math.min(MAX_SCROLL_SCALE, this.scale));
         if (this.scale != previousScale) {
            this.saveState();
         }

         return true;
      } else {
         sg.ClickGuiLayout.Area area = this.getColumnArea();
         float openScale = this.getOpenScale(this.openAnimation.getValue());
         Vector2f scaledMouse = GuiTransform.scaleMouseAround(
            mouseX, mouseY, area.cx(), area.cy(), openScale
         );
         if (this.currentPage == ClickGui.Page.CONFIGS) {
            return this.configPanel
                  .mouseScrolled(this.layout.narrowPanelBox(area), scaledMouse.x, scaledMouse.y, verticalScroll)
               || super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
         }

         if (this.currentPage == ClickGui.Page.THEMES) {
            return this.themePanel
                  .mouseScrolled(this.layout.compactDialogBox(area), scaledMouse.x, scaledMouse.y, verticalScroll)
               || super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
         }

         if (this.currentPage == ClickGui.Page.EVENTS) {
            return this.eventsPanel
                  .mouseScrolled(this.layout.wideDialogBox(area), scaledMouse.x, scaledMouse.y, verticalScroll)
               || super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
         }

         if (this.currentPage == ClickGui.Page.GUI) {
            for (sg.CategoryModulePanel panel : this.categoryPanels) {
               if (panel.withSearch(searchPanel.getSearchQuery())
                  .mouseScrolled(
                     panel.getColumnBox(area),
                     scaledMouse.x,
                     scaledMouse.y,
                     verticalScroll
                  )) {
                  return true;
               }
            }
         }

         return super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
      }
   }

   private void updateMouseGrab() {
      if (this.minecraft != null) {
         if (this.passesGameInput()) {
            if (!this.minecraft.mouseHandler.isMouseGrabbed()) {
               this.minecraft.mouseHandler.grabMouseForScreen();
            }
         } else if (this.minecraft.mouseHandler.isMouseGrabbed()) {
            this.minecraft.mouseHandler.releaseMouse();
            KeyMapping.releaseAll();
         }
      }
   }

   private void renderPageBar(float opacity) {
      int alphaByte = Math.round(PAGE_BAR_ALPHA_SCALE * opacity);
      float scale = this.scale;
      float buttonSize = PAGE_BUTTON_SIZE * scale;
      float gap = PAGE_BUTTON_GAP * scale;
      float y = this.getPageBarY();
      float barWidth = PAGE_BAR_WIDTH;
      float x = this.getPageBarRight() - barWidth * scale;
      GuiTransform.pushScale(this.getPageBarRight(), this.getPageBarY(), 1.0F);

      try {
         this.renderPageButton(
            ClickGui.Page.GUI,
            GUI_GLYPH,
            x,
            y,
            buttonSize,
            alphaByte,
            scale
         );
         this.renderPageButton(
            ClickGui.Page.CONFIGS,
            CONFIGS_GLYPH,
            x + buttonSize + gap,
            y,
            buttonSize,
            alphaByte,
            scale
         );
         this.renderPageButton(
            ClickGui.Page.THEMES,
            THEMES_GLYPH,
            x + (buttonSize + gap) * 2.0F,
            y,
            buttonSize,
            alphaByte,
            scale
         );
         this.renderPageButton(
            ClickGui.Page.EVENTS,
            EVENTS_GLYPH,
            x + (buttonSize + gap) * EVENTS_BUTTON_INDEX,
            y,
            buttonSize,
            alphaByte,
            scale
         );
      } finally {
         GuiTransform.pop();
      }
   }

   public static float readSavedScale() {
      try {
         Path statePath = Minecraft.getInstance().gameDirectory.toPath().resolve(SAVED_STATE_DIRECTORY).resolve(SAVED_STATE_FILENAME);
         if (!Files.exists(statePath)) {
            return 1.0F;
         }

         String[] components = Files.readString(statePath).trim().replace(',', '.').split(SAVED_STATE_WHITESPACE_REGEX);
         return Math.max(MIN_SAVED_SCALE, Math.min(MAX_SAVED_SCALE, Float.parseFloat(components[0])));
      } catch (Exception ignoredLoadFailure) {
         return 1.0F;
      }
   }

   private void smoothOffsets() {
      if (!this.dragging) {
         this.offsetX = this.offsetX + (this.targetOffsetX - this.offsetX) * OFFSET_X_SMOOTHING;
         this.offsetY = this.offsetY + (this.targetOffsetY - this.offsetY) * OFFSET_Y_SMOOTHING;
         if (Math.abs(this.targetOffsetX - this.offsetX) < OFFSET_X_SNAP_DISTANCE) {
            this.offsetX = this.targetOffsetX;
         }

         if (Math.abs(this.targetOffsetY - this.offsetY) < OFFSET_Y_SNAP_DISTANCE) {
            this.offsetY = this.targetOffsetY;
         }
      }
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.layout.setScale(this.scale);
      if (this.dragging && button == 0) {
         this.dragging = false;
         this.saveState();
         return true;
      }

      if (this.currentPage == ClickGui.Page.CONFIGS && this.configPanel.mouseReleased()) {
         return true;
      }

      if (this.currentPage == ClickGui.Page.THEMES && this.themePanel.mouseReleased()) {
         return true;
      }

      if (this.currentPage == ClickGui.Page.EVENTS && this.eventsPanel.mouseReleased()) {
         return true;
      }

      if (this.currentPage != ClickGui.Page.GUI) {
         return super.mouseReleased(mouseX, mouseY, button);
      }

      sg.ClickGuiLayout.Area area = this.getColumnArea();
      float openScale = this.getOpenScale(this.openAnimation.getValue());
      Vector2f scaledMouse = GuiTransform.scaleMouseAround(
         mouseX, mouseY, area.cx(), area.cy(), openScale
      );
      return this.settingsPanel.mouseReleased(button)
         ? true
         : super.mouseReleased(mouseX, mouseY, button);
   }

   private void resetPosition() {
      this.dragging = false;
      if (this.offsetX != 0.0F || this.offsetY != 0.0F || this.targetOffsetX != 0.0F || this.targetOffsetY != 0.0F) {
         this.targetOffsetX = 0.0F;
         this.targetOffsetY = 0.0F;
         this.settingsPanel.close();
         this.keybindPopup.closeAnimated(true);
         this.saveState();
      }
   }

   private void setPosition(float offsetX, float offsetY) {
      float xLimit = this.getOffsetXLimit();
      float yLimit = this.getOffsetYLimit();
      this.targetOffsetX = this.offsetX = Math.max(-xLimit, Math.min(xLimit, offsetX));
      this.targetOffsetY = this.offsetY = Math.max(-yLimit, Math.min(yLimit, offsetY));
   }

   private void renderOpacityLayer(float opacity, sg.ClickGuiLayout.Area area, float scale, Runnable renderer) {
      if (this.opacityLayer.begin(opacity)) {
         GuiTransform.pushScale(area.cx(), area.cy(), scale);

         try {
            renderer.run();
         } finally {
            GuiTransform.pop();
            this.opacityLayer.end();
         }
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      this.layout.setScale(this.scale);
      if (this.closing) {
         return false;
      }

      if (button == 2 && this.isControlDown()) {
         this.scale = 1.0F;
         this.saveState();
         return true;
      }

      if (button == 1 && this.isControlDown()) {
         this.resetPosition();
         return true;
      }

      sg.ClickGuiLayout.Area area = this.getColumnArea();
      float openScale = this.getOpenScale(this.openAnimation.getValue());
      Vector2f scaledMouse = GuiTransform.scaleMouseAround(
         mouseX, mouseY, area.cx(), area.cy(), openScale
      );
      Vector2f pageMouse = GuiTransform.scaleMouseAround(mouseX, mouseY, this.getPageBarRight(), this.getPageBarY(), 1.0F);
      ClickGui.Page page = this.hitPageButton(pageMouse.x, pageMouse.y, button);
      if (page != null) {
         this.switchPage(page);
         return true;
      }

      if (this.currentPage == ClickGui.Page.CONFIGS) {
         return this.startDragging(area, scaledMouse.x, scaledMouse.y, button)
            ? true
            : this.clickConfigPanel(area, scaledMouse.x, scaledMouse.y, button)
               || super.mouseClicked(mouseX, mouseY, button);
      }

      if (this.currentPage == ClickGui.Page.THEMES) {
         return this.startDragging(area, scaledMouse.x, scaledMouse.y, button)
            ? true
            : this.clickThemePanel(area, scaledMouse.x, scaledMouse.y, button)
               || super.mouseClicked(mouseX, mouseY, button);
      }

      if (this.currentPage == ClickGui.Page.EVENTS) {
         return this.startDragging(area, scaledMouse.x, scaledMouse.y, button)
            ? true
            : this.clickEventsPanel(area, scaledMouse.x, scaledMouse.y, button)
               || super.mouseClicked(mouseX, mouseY, button);
      }

      if (this.settingsPanel.captureMouseClick(scaledMouse.x, scaledMouse.y, button)) {
         return true;
      }

      if (this.keybindPopup
         .mouseClicked(new sg.ClickGuiLayout.Box(0.0F, 0.0F, 0.0F, 0.0F), scaledMouse.x, scaledMouse.y, button)) {
         return true;
      }

      if (this.startDragging(area, scaledMouse.x, scaledMouse.y, button)) {
         return true;
      }

      boolean insideSettings = this.settingsPanel.hasActiveOrPendingPanel() && this.settingsPanel.contains(scaledMouse.x, scaledMouse.y);
      if (button == 2
         && !insideSettings
         && this.openHoveredModuleKeybind(area, scaledMouse.x, scaledMouse.y)) {
         return true;
      }

      if (this.discordButton
         .mouseClicked(this.layout.adjacentButtonBox(area), scaledMouse.x, scaledMouse.y, button)) {
         return true;
      }

      if (searchPanel.mouseClicked(
         this.layout.bottomBarBox(area), scaledMouse.x, scaledMouse.y, button
      )) {
         return true;
      }

      if (this.settingsPanel.hasActiveOrPendingPanel()) {
         return this.clickSettingsPanel(area, scaledMouse.x, scaledMouse.y, button);
      }

      for (sg.CategoryModulePanel panel : this.categoryPanels) {
         if (panel.withSearch(searchPanel.getSearchQuery())
            .mouseClicked(panel.getColumnBox(area), scaledMouse.x, scaledMouse.y, button)) {
            return true;
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double dragX, double dragY
   ) {
      this.layout.setScale(this.scale);
      if (this.dragging) {
         Vector2f scaledDrag = GuiTransform.scaleMouse(dragX, dragY);
         float dragOpenScale = this.getOpenScale(this.openAnimation.getValue());
         this.setPosition(this.offsetX + scaledDrag.x / dragOpenScale, this.offsetY + scaledDrag.y / dragOpenScale);
         return true;
      }

      sg.ClickGuiLayout.Area area = this.getColumnArea();
      float openScale = this.getOpenScale(this.openAnimation.getValue());
      Vector2f scaledMouse = GuiTransform.scaleMouseAround(
         mouseX, mouseY, area.cx(), area.cy(), openScale
      );
      if (this.currentPage == ClickGui.Page.CONFIGS) {
         return this.configPanel.mouseDragged(scaledMouse.x, scaledMouse.y, button);
      }

      if (this.currentPage == ClickGui.Page.THEMES) {
         return this.themePanel.mouseDragged(scaledMouse.x, scaledMouse.y, button);
      }

      if (this.currentPage == ClickGui.Page.EVENTS) {
         return this.eventsPanel.mouseDragged(scaledMouse.x, scaledMouse.y, button);
      }

      if (this.currentPage != ClickGui.Page.GUI) {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }

      Vector2f settingsDrag = GuiTransform.scaleMouse(dragX, dragY);
      return this.settingsPanel.hasActiveOrPendingPanel()
         ? this.settingsPanel
            .mouseDragged(
               scaledMouse.x,
               scaledMouse.y,
               button,
               settingsDrag.x,
               settingsDrag.y
            )
         : super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
   }

   private boolean clickSettingsPanel(sg.ClickGuiLayout.Area area, float mouseX, float mouseY, int button) {
      if (this.settingsPanel.mouseClicked(mouseX, mouseY, button)) {
         return true;
      }

      for (sg.CategoryModulePanel panel : this.categoryPanels) {
         if (button == 1
            && panel.withSearch(searchPanel.getSearchQuery())
               .mouseClicked(panel.getColumnBox(area), mouseX, mouseY, button)) {
            return true;
         }
      }

      if (button == 0 && !this.settingsPanel.contains(mouseX, mouseY)) {
         this.settingsPanel.close();
         return true;
      } else {
         return true;
      }
   }

   public static boolean isSearchFocused() {
      try {
         ClickGui screen = BritvaClient.getInstance().getClickGui();
         return screen != null && Minecraft.getInstance().screen == screen
            ? searchPanel != null && searchPanel.isFocused() || screen.eventsPanel.isSearchFocused()
            : false;
      } catch (Throwable ignoredLookupFailure) {
         return false;
      }
   }

   private boolean clickEventsPanel(sg.ClickGuiLayout.Area area, float mouseX, float mouseY, int button) {
      sg.ClickGuiLayout.Box box = this.layout.wideDialogBox(area);
      if (button == 0 && this.eventsPanel.containsCloseButton(box, mouseX, mouseY)) {
         this.switchPage(ClickGui.Page.GUI);
         return true;
      } else {
         return this.eventsPanel.mouseClicked(box, mouseX, mouseY, button);
      }
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         reportNullArgument(1);
      }

      this.layout.setScale(this.scale);
      this.openAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      this.updatePageTransition();
      this.smoothOffsets();
      float openProgress = this.openAnimation.getValue();
      if (this.closing && openProgress <= CLOSE_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(null);
         }
      } else {
         this.updateMouseGrab();
         sg.ClickGuiLayout.Area area = this.getColumnArea();
         float openScale = this.getOpenScale(openProgress);
         Vector2f scaledMouse = GuiTransform.scaleMouseAround(
            mouseX, mouseY, area.cx(), area.cy(), openScale
         );
         this.layout.getTheme().updateMaterialStyle(openProgress);
         this.renderPageBar(openProgress);
         float pageOpacity = openProgress * this.pageAnimation.getValue();
         this.renderOpacityLayer(
            pageOpacity,
            area,
            openScale * this.getAnimationScale(this.pageAnimation.getValue()),
            () -> this.renderPage(
               graphics, area, scaledMouse.x, scaledMouse.y, pageOpacity
            )
         );
         if (this.currentPage == ClickGui.Page.GUI) {
            this.settingsPanel
               .render(
                  graphics,
                  scaledMouse.x,
                  scaledMouse.y,
                  openProgress * this.pageAnimation.getValue(),
                  area.cx(),
                  area.cy(),
                  openScale
               );
         }

         if (this.currentPage == ClickGui.Page.GUI) {
            this.keybindPopup
               .withTransform(area.cx(), area.cy(), openScale)
               .render(
                  graphics,
                  new sg.ClickGuiLayout.Box(0.0F, 0.0F, 0.0F, 0.0F),
                  scaledMouse.x,
                  scaledMouse.y,
                  openProgress * this.pageAnimation.getValue()
               );
         }

         if (this.currentPage == ClickGui.Page.GUI) {
            this.renderDescription(area, scaledMouse.x, scaledMouse.y, openProgress * this.pageAnimation.getValue());
         }

         this.renderHints(openProgress);
      }
   }

   private boolean clickConfigPanel(sg.ClickGuiLayout.Area area, float mouseX, float mouseY, int button) {
      sg.ClickGuiLayout.Box box = this.layout.narrowPanelBox(area);
      if (button == 0 && this.configPanel.containsCloseButton(box, mouseX, mouseY)) {
         this.switchPage(ClickGui.Page.GUI);
         return true;
      } else {
         return this.configPanel.mouseClicked(box, mouseX, mouseY, button);
      }
   }

   private float getOffsetYLimit() {
      return Math.max(1.0F, mc.getWindow().getScreenHeight() / OFFSET_Y_LIMIT_DIVISOR);
   }

   private float getPageButtonProgress(ClickGui.Page page) {
      Animation animation = this.pageButtonAnimations.computeIfAbsent(page, animationPageKey -> new Animation(Easing.SINE_IN_OUT, PAGE_BUTTON_DURATION_MILLIS));
      animation.animateTo((this.switchingPage ? this.pendingPage : this.currentPage) == page ? 1.0F : 0.0F);
      return animation.getValue();
   }

   @Override
   public void onClose() {
      this.closing = true;
      this.dragging = false;
      this.settingsPanel.close();
      searchPanel.reset();
      this.eventsPanel.clearSearch();
      this.keybindPopup.closeImmediately(true);
      this.saveState();
      if (this.minecraft != null) {
         this.minecraft.mouseHandler.grabMouseForScreen();
      }
   }

   private Path getStatePath() {
      return mc.gameDirectory.toPath().resolve(STATE_DIRECTORY).resolve(STATE_FILENAME);
   }

   private void updatePageTransition() {
      this.pageAnimation.animateTo(this.switchingPage ? 0.0F : 1.0F);
      if (this.switchingPage && !(this.pageAnimation.getValue() > PAGE_SWITCH_THRESHOLD)) {
         this.currentPage = this.pendingPage;
         this.switchingPage = false;
         this.pageAnimation.snapTo(0.0F);
      }
   }

   private boolean containsBox(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      return this.layout
         .contains(
            mouseX,
            mouseY,
            box.x(),
            box.y(),
            box.w(),
            box.h()
         );
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.keybindPopup.keyPressed(keyCode)) {
         return true;
      } else if (this.currentPage == ClickGui.Page.GUI && searchPanel.keyPressed(keyCode, modifiers)) {
         return true;
      } else if (this.currentPage == ClickGui.Page.EVENTS && this.eventsPanel.keyPressed(keyCode, modifiers)) {
         return true;
      } else if (this.settingsPanel.keyPressed(keyCode, scanCode, modifiers)) {
         return true;
      } else if (keyCode == 256) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   private float getOffsetXLimit() {
      return Math.max(1.0F, mc.getWindow().getScreenWidth() / OFFSET_X_LIMIT_DIVISOR);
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
   protected void init() {
      super.init();
      this.loadState();
      searchPanel = new sg.SearchTextPanel(this.layout);
      if (this.resizing) {
         this.openAnimation.snapTo(this.closing ? 0.0F : 1.0F);
      } else {
         this.closing = false;
         this.openAnimation.snapTo(0.0F);
      }
   }

   private enum Page {
      GUI,
      CONFIGS,
      THEMES,
      EVENTS;
   }

   private static void reportNullArgument(int parameterIndex) {
      String messageFormat = NULL_ARGUMENT_MESSAGE;
      Object[] arguments = new Object[3];
      switch (parameterIndex) {
         case 0:
         default:
            arguments[0] = NULL_MINECRAFT_ARGUMENT;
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
            arguments[2] = NULL_RENDER_METHOD;
            break;
         case 2:
            arguments[2] = NULL_BACKGROUND_METHOD;
      }

      throw new IllegalArgumentException(String.format(messageFormat, arguments));
   }
}
