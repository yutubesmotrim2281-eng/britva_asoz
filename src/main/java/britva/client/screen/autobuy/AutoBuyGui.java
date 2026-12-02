package britva.client.screen.autobuy;

import britva.client.api.MinecraftAccess;
import britva.client.autobuy.AutoBuyItem;
import britva.client.chat.ClientChat;
import britva.client.module.impl.render.ClientStyle;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.Generated;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import sg.ActionOption;
import sg.AutoBuyItemTemplates;
import sg.AutoBuyConfig;
import sg.UiOpacityLayer;
import sg.GameInputPassthroughScreen;
import sg.OptionPanel;
import sg.SessionResourcePackState;
import britva.client.autobuy.AutoBuyItemRegistry;
import sg.ShaderGuiDrawing;
import sg.ClickGuiLayout;
import sg.BindableOption;
import sg.TextOption;

public final class AutoBuyGui extends Screen implements sg.GameInputPassthroughScreen, MinecraftAccess {
   private final sg.ClickGuiLayout layout = new sg.ClickGuiLayout();
   private final Vector2f mainPanelSize;
   private final Vector2f settingsPanelSize;
   private final Vector3f configActionMetrics;
   private Animation[] itemEnabledAnimations;
   private Animation[] itemHoverAnimations;
   private Animation[] tooltipAnimations;
   private final Animation visibilityAnimation;
   private final Animation backgroundAnimation;
   private final Animation configExpandAnimation;
   private final Animation configContentAnimation;
   private final Animation openFolderHoverAnimation;
   private final Animation saveConfigHoverAnimation;
   private final Animation loadConfigHoverAnimation;
   private final sg.UiOpacityLayer opacityLayer;
   private boolean closing;
   private boolean resizing;
   private boolean configExpanded;
   private float uiScale;
   private static final float 西I = 0.9F;
   private static final float 西К = 1.3F;
   private static final float 西4 = 0.1F;
   public static sg.TextOption refreshDelaySetting = new sg.TextOption(AutoBuyGui.REFRESH_DELAY_LABEL, AutoBuyGui.DEFAULT_REFRESH_DELAY, true);
   public static final sg.ActionOption openAuctionAction = new sg.ActionOption(AutoBuyGui.OPEN_AUCTION_LABEL, AutoBuyGui::openAuction);
   private static final List<sg.BindableOption<?>> globalBindings = List.of(refreshDelaySetting, openAuctionAction);
   private final sg.OptionPanel optionPanel;
   private List<AutoBuyItem> items;
   private final List<ItemStack> itemIcons;
   sg.AutoBuyItemTemplates itemTemplates;
   public static String selectedSearchItemName = null;
   public static long selectedSearchItemAtMillis = 0L;
   private static final String SCREEN_TITLE = "AutoBuyGui";
   private static final float MAIN_PANEL_WIDTH = 360.0F;
   private static final float MAIN_PANEL_HEIGHT = 286.0F;
   private static final float SETTINGS_PANEL_WIDTH = 130.0F;
   private static final float CONFIG_PADDING = 8.0F;
   private static final float CONFIG_ACTION_HEIGHT = 16.0F;
   private static final float CONFIG_ACTION_GAP = 4.0F;
   private static final long VISIBILITY_DURATION_MILLIS = 400L;
   private static final long BACKGROUND_DURATION_MILLIS = 400L;
   private static final long CONFIG_EXPAND_MILLIS = 240L;
   private static final long CONFIG_CONTENT_MILLIS = 200L;
   private static final long OPEN_FOLDER_HOVER_MILLIS = 160L;
   private static final long SAVE_CONFIG_HOVER_MILLIS = 160L;
   private static final long LOAD_CONFIG_HOVER_MILLIS = 160L;
   private static final long ITEM_ENABLED_MILLIS = 250L;
   private static final long TOOLTIP_MILLIS = 200L;
   private static final long ITEM_HOVER_MILLIS = 180L;
   private static final float MIN_HINT_VISIBILITY = 0.01F;
   private static final String LEFT_CLICK_HINT = "ЛКМ - Найти предмет на /ah";
   private static final String RIGHT_CLICK_HINT = "ПКМ - включить/выключить предмет";
   private static final String SCALE_HINT = "CTRL + колесо - масштаб | CTRL + СКМ - сбросить";
   private static final float GUI_SCALE_1_HINT_Y = 20.0F;
   private static final float GUI_SCALE_2_HINT_Y = 25.0F;
   private static final float GUI_SCALE_3_HINT_Y = 30.0F;
   private static final float GUI_SCALE_4_HINT_Y = 37.0F;
   private static final float GUI_SCALE_5_HINT_Y = 45.0F;
   private static final float GUI_SCALE_6_HINT_Y = 53.5F;
   private static final float GUI_SCALE_7_HINT_Y = 62.0F;
   private static final float GUI_SCALE_8_HINT_Y = 69.5F;
   private static final float GUI_SCALE_DEFAULT_HINT_Y = 79.0F;
   private static final float HINT_LINE_HEIGHT = 9.0F;
   private static final float HINT_ALPHA = 125.0F;
   private static final float HINT_FONT_SIZE = 6.0F;
   private static final float CLOSED_ALPHA_THRESHOLD = 0.01F;
   private static final float HINT_SCALE_CENTER_Y = 30.0F;
   private static final float CONFIG_SCALE_CENTER_X = 5.0F;
   private static final float CONFIG_SCALE_CENTER_Y = 5.0F;
   private static final String MAIN_PANEL_ICON = "1";
   private static final String MAIN_PANEL_TITLE = "Britva Autobuy";
   private static final float SETTINGS_PANEL_GAP = 10.0F;
   private static final float TOOLTIP_CELL_SIZE = 29.0F;
   private static final float TOOLTIP_CELL_GAP = 3.0F;
   private static final float TOOLTIP_GRID_PADDING = 4.0F;
   private static final float MIN_TOOLTIP_VISIBILITY = 0.01F;
   private static final float TOOLTIP_HEADER_HEIGHT = 24.0F;
   private static final float BACKDROP_ALPHA = 65.0F;
   private static final float SETTINGS_RENDER_GAP = 10.0F;
   private static final String SETTINGS_PANEL_ICON = "4";
   private static final String SETTINGS_PANEL_TITLE = "Settings";
   private static final String AUTO_SETUP_BIND_LABEL = "Auto Setup";
   private static final String AUTO_SELL_BIND_LABEL = "Auto Sell";
   private static final float CELL_SIZE = 29.0F;
   private static final float CELL_GAP = 3.0F;
   private static final float GRID_PADDING = 4.0F;
   private static final float DISABLED_BLUR_ALPHA = 3.0F;
   private static final float ENABLED_BLUR_ALPHA = 5.0F;
   private static final float HOVER_BATCH_RADIUS = 5.0F;
   private static final float CELL_X_OFFSET = 1.5F;
   private static final float GRID_HEADER_HEIGHT = 24.0F;
   private static final float MIN_HOVER_PROGRESS = 0.001F;
   private static final float HOVER_ALPHA = 5.0F;
   private static final float MIN_DISABLED_PROGRESS = 0.01F;
   private static final float MIN_DISABLED_BLUR_PROGRESS = 0.01F;
   private static final float DISABLED_CELL_RADIUS = 5.0F;
   private static final float MIN_ENABLED_PROGRESS = 0.01F;
   private static final float MIN_ENABLED_BLUR_PROGRESS = 0.01F;
   private static final float ENABLED_CELL_RADIUS = 5.0F;
   private static final float MIN_ICON_VISIBILITY = 0.01F;
   private static final float ICON_CELL_SIZE = 29.0F;
   private static final float ICON_CELL_GAP = 3.0F;
   private static final float ICON_GRID_PADDING = 4.0F;
   private static final float ITEM_ICON_SIZE = 16.0F;
   private static final float ITEM_ICON_PADDING = 6.5F;
   private static final float ITEM_ICON_CELL_X_OFFSET = 1.5F;
   private static final float ITEM_ICON_HEADER_HEIGHT = 24.0F;
   private static final float ITEM_ICON_ALPHA = 255.0F;
   private static final float VISIBLE_GRID_HEADER_HEIGHT = 24.0F;
   private static final float HIT_GRID_X_OFFSET = 1.5F;
   private static final float HIT_GRID_HEADER_HEIGHT = 24.0F;
   private static final float TOOLTIP_FONT_SIZE = 6.0F;
   private static final String MEASURED_TOOLTIP_ICON = "3";
   private static final float TOOLTIP_PADDING = 7.0F;
   private static final float TOOLTIP_HEIGHT = 20.0F;
   private static final float TOOLTIP_ICON_TEXT_GAP = 3.0F;
   private static final String SHORT_PRIVILEGE_KEY_NAME = "Ключ от кейса с Привилег";
   private static final String FULL_PRIVILEGE_KEY_NAME = "Ключ от кейса с Привилегиями";
   private static final String SHORT_ENCHANTED_APPLE_NAME = "Зачарованное золотое яб";
   private static final String FULL_ENCHANTED_APPLE_NAME = "Зачарованное золотое яблоко";
   private static final String NETHERITE_SWORD_NAME = "Незеритовый меч";
   private static final String SHARPNESS_SWORD_NAME = "Меч острота 7";
   private static final float TOOLTIP_ALPHA = 255.0F;
   private static final float TOOLTIP_BASE_FILL_ALPHA = 255.0F;
   private static final float MATERIAL_TOOLTIP_ALPHA_REDUCTION = 55.0F;
   private static final float TOOLTIP_MATERIAL_RADIUS = 5.0F;
   private static final float TOOLTIP_RADIUS = 5.0F;
   private static final float TOOLTIP_OUTLINE_RADIUS = 5.0F;
   private static final float TOOLTIP_ICON_Y_OFFSET = 0.5F;
   private static final String TOOLTIP_ICON = "3";
   private static final float PANEL_ALPHA = 255.0F;
   private static final float PANEL_HEADER_HEIGHT = 25.0F;
   private static final float PANEL_ICON_SIZE = 7.0F;
   private static final float PANEL_ICON_X_OFFSET = 8.0F;
   private static final float PANEL_ICON_Y_OFFSET = 9.0F;
   private static final float PANEL_TITLE_SIZE = 6.0F;
   private static final float PANEL_TITLE_X_OFFSET = 18.0F;
   private static final float PANEL_TITLE_Y_OFFSET = 10.0F;
   private static final long SELECTED_SEARCH_ITEM_MILLIS = 2000L;
   private static final float SCALE_SCROLL_INCREMENT = 0.1F;
   private static final float SCALE_SCROLL_DECREMENT = -0.1F;
   private static final float MIN_SCROLL_UI_SCALE = 0.9F;
   private static final float MAX_SCROLL_UI_SCALE = 1.3F;
   private static final float CONFIG_INPUT_CENTER_X = 5.0F;
   private static final float CONFIG_INPUT_CENTER_Y = 5.0F;
   private static final float SETTINGS_INPUT_GAP = 10.0F;
   private static final float HIT_CELL_SIZE = 29.0F;
   private static final float HIT_CELL_GAP = 3.0F;
   private static final float HIT_GRID_PADDING = 4.0F;
   private static final String SHULKER_ITEM_NAME = "Шалкер";
   private static final String BAG_ITEM_NAME = "Мешок";
   private static final String SHULKER_QUERY_NAME = "Шалкер";
   private static final String SHULKER_DESCRIPTION = "Шалкер уже настроен: если внутри будут предметы дороже стоимости самого шалкера, автобай его купит";
   private static final String BAG_DESCRIPTION = "Мешок уже настроен: если внутри будут предметы дороже стоимости самого мешка, автобай его купит";
   private static final String PROTECTION_4_BOOTS_NAME = "Ботинки защита 4,починка";
   private static final String PROTECTION_4_BOOTS_COMMAND = "ah search незеритовые ботинки";
   private static final String PROTECTION_4_CHESTPLATE_NAME = "Нагрудник защита 4,починка";
   private static final String PROTECTION_4_CHESTPLATE_COMMAND = "ah search незеритовый нагрудник";
   private static final String PROTECTION_4_HELMET_NAME = "Шлем защита 4,починка";
   private static final String PROTECTION_4_HELMET_COMMAND = "ah search незеритовый шлем";
   private static final String PROTECTION_4_LEGGINGS_NAME = "Поножи защита 4,починка";
   private static final String PROTECTION_4_LEGGINGS_COMMAND = "ah search незеритовые поножи";
   private static final String PROTECTION_5_BOOTS_NAME = "Ботинки защита 5,починка";
   private static final String PROTECTION_5_BOOTS_COMMAND = "ah search незеритовые ботинки";
   private static final String PROTECTION_5_CHESTPLATE_NAME = "Нагрудник защита 5,починка";
   private static final String PROTECTION_5_CHESTPLATE_COMMAND = "ah search незеритовый нагрудник";
   private static final String PROTECTION_5_HELMET_NAME = "Шлем защита 5,починка";
   private static final String PROTECTION_5_HELMET_COMMAND = "ah search незеритовый шлем";
   private static final String PROTECTION_5_LEGGINGS_NAME = "Поножи защита 5,починка";
   private static final String PROTECTION_5_LEGGINGS_COMMAND = "ah search незеритовые поножи";
   private static final float MIN_CONFIG_CONTENT_VISIBILITY = 0.01F;
   private static final float CONFIG_CONTENT_EXPAND_THRESHOLD = 0.75F;
   private static final float CONFIG_PANEL_X = 5.0F;
   private static final float CONFIG_PANEL_Y = 5.0F;
   private static final float CONFIG_ACTION_COUNT = 3.0F;
   private static final float CONFIG_PANEL_ALPHA = 255.0F;
   private static final float CONFIG_HEADER_HEIGHT = 25.0F;
   private static final float CONFIG_ICON_SIZE = 7.0F;
   private static final String CONFIG_ICON = "4";
   private static final float CONFIG_ICON_X_OFFSET = 8.0F;
   private static final float CONFIG_ICON_Y_OFFSET = 9.0F;
   private static final float CONFIG_TITLE_SIZE = 6.0F;
   private static final String CONFIG_TITLE = "Config Manager";
   private static final float CONFIG_TITLE_X_OFFSET = 18.0F;
   private static final float CONFIG_TITLE_Y_OFFSET = 10.0F;
   private static final float MIN_CONFIG_ACTION_VISIBILITY = 0.01F;
   private static final String OPEN_FOLDER_LABEL = "Open Folder";
   private static final String SAVE_CONFIG_LABEL = "Save Config";
   private static final String LOAD_CONFIG_LABEL = "Load Config";
   private static final float ACTION_FILL_ALPHA = 255.0F;
   private static final float ACTION_OUTLINE_ALPHA = 255.0F;
   private static final float ACTION_RADIUS = 4.0F;
   private static final float ACTION_OUTLINE_RADIUS = 4.0F;
   private static final float ACTION_FONT_SIZE = 6.0F;
   private static final float CONFIG_HIT_X = 5.0F;
   private static final float CONFIG_HIT_Y = 5.0F;
   private static final float CONFIG_HIT_ACTION_COUNT = 3.0F;
   private static final float CONFIG_ACTION_CLICK_THRESHOLD = 0.2F;
   private static final float CONFIG_WIDTH_RESERVE = 30.0F;
   private static final float CONFIG_MEASURE_FONT_SIZE = 6.0F;
   private static final String MEASURED_CONFIG_TITLE = "Config Manager";
   private static final String MEASURED_OPEN_FOLDER_LABEL = "Open Folder";
   private static final String MEASURED_SAVE_CONFIG_LABEL = "Save Config";
   private static final String MEASURED_LOAD_CONFIG_LABEL = "Load Config";
   private static final String MEASURED_CONFIG_ARROW = ">";
   private static final float CONFIG_TITLE_PADDING_MULTIPLIER = 3.0F;
   private static final float CONFIG_HEIGHT_FONT_SIZE = 6.0F;
   private static final float CONFIG_HEIGHT_EXTRA = 4.0F;
   private static final float PANEL_CENTER_X_DIVISOR = 4.0F;
   private static final float PANEL_CENTER_Y_DIVISOR = 4.0F;
   private static final float SCALE_CENTER_X_DIVISOR = 4.0F;
   private static final float SCALE_CENTER_Y_DIVISOR = 4.0F;
   private static final float PANEL_VISIBILITY_SCALE_INCREMENT = 0.11F;
   private static final float AUXILIARY_VISIBILITY_SCALE_INCREMENT = 0.11F;
   private static final String COMMAND_PREFIX = "/";
   private static final String OPEN_AUCTION_COMMAND = "ah";
   private static final String CONFIG_DIRECTORY = "britva";
   private static final String SCALE_FILENAME = "autobuy_scale.txt";
   private static final float MIN_LOADED_UI_SCALE = 0.9F;
   private static final float MAX_LOADED_UI_SCALE = 1.3F;
   private static final String SCALE_FORMAT = "%.2f";
   private static final String REFRESH_DELAY_LABEL = "Refresh Delay";
   private static final String DEFAULT_REFRESH_DELAY = "400";
   private static final String OPEN_AUCTION_LABEL = "Open Auction";
   private static final String NOT_NULL_MESSAGE_FORMAT = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String NOT_NULL_CLIENT_PARAMETER = "minecraft";
   private static final String NOT_NULL_GRAPHICS_PARAMETER = "g";
   private static final String NOT_NULL_OWNER = "britva/client/screen/autobuy/AutoBuyGui";
   private static final String NOT_NULL_RESIZE_METHOD = "resize";
   private static final String NOT_NULL_RENDER_METHOD = "render";
   private static final String NOT_NULL_BACKGROUND_METHOD = "renderMenuBackground";

   private void renderMainPanels(
      GuiGraphics graphics,
      float x,
      float y,
      float mouseX,
      float mouseY,
      float visibility
   ) {
      float uiScale = this.uiScale;
      this.settingsPanelSize.y = this.optionPanel.getHeight(uiScale);
      this.renderTitledPanel(x, y, this.mainPanelSize.x * uiScale, this.mainPanelSize.y * uiScale, MAIN_PANEL_ICON, MAIN_PANEL_TITLE, 1.0F);
      this.renderItemCells(x, y, mouseX, mouseY, 1.0F);
      this.renderSettings(graphics, x, y, mouseX, mouseY, 1.0F);
      this.optionPanel
         .renderBindingPrompt(
            x + this.mainPanelSize.x * uiScale + SETTINGS_PANEL_GAP * uiScale,
            y,
            this.settingsPanelSize.x * uiScale,
            this.settingsPanelSize.y,
            visibility
         );
      this.renderTooltips(x, y, mouseX, mouseY, 1.0F);
   }

   private float getConfigHeaderHeight() {
      float uiScale = this.uiScale;
      return Fonts.ICONS.get(CONFIG_HEIGHT_FONT_SIZE * uiScale).fontSize() + this.configActionMetrics.x * uiScale * 2.0F + CONFIG_HEIGHT_EXTRA * uiScale;
   }

   private float getPanelX() {
      float panelWidth = this.mainPanelSize.x * this.uiScale;
      return mc.getWindow().getScreenWidth() / PANEL_CENTER_X_DIVISOR - panelWidth / 2.0F;
   }

   private boolean isResourcePackAccepted() {
      return sg.SessionResourcePackState.isAccepted();
   }

   private boolean isControlDown() {
      long windowHandle = mc.getWindow().getWindow();
      return GLFW.glfwGetKey(windowHandle, 341) == 1 || GLFW.glfwGetKey(windowHandle, 345) == 1;
   }

   private void renderTooltips(
      float x, float y, float mouseX, float mouseY, float visibility
   ) {
      float uiScale = this.uiScale;
      float cellSize = TOOLTIP_CELL_SIZE * uiScale;
      float gap = TOOLTIP_CELL_GAP * uiScale;
      float padding = TOOLTIP_GRID_PADDING * uiScale;
      float stride = cellSize + gap;
      int columns = (int)((this.mainPanelSize.x * uiScale - padding * 2.0F) / stride);
      int visibleCount = this.getVisibleItemCount(
         y,
         cellSize,
         padding,
         stride,
         columns,
         uiScale
      );
      int hoveredIndex = this.findItemAt(
         x,
         y,
         mouseX,
         mouseY,
         cellSize,
         padding,
         stride,
         columns,
         visibleCount,
         uiScale
      );

      for (int itemIndex = 0; itemIndex < visibleCount; itemIndex++) {
         this.tooltipAnimations[itemIndex].animateTo(itemIndex == hoveredIndex ? 1.0F : 0.0F);
         float tooltipProgress = this.tooltipAnimations[itemIndex].getValue();
         if (tooltipProgress > MIN_TOOLTIP_VISIBILITY) {
            int column = itemIndex % columns;
            int row = itemIndex / columns;
            float itemX = x
               + padding
               + column * stride;
            float itemY = y
               + TOOLTIP_HEADER_HEIGHT * uiScale
               + padding
               + row * stride;
            this.renderTooltip(
               this.items.get(itemIndex),
               itemX,
               itemY,
               cellSize,
               tooltipProgress * visibility * visibility
            );
         }
      }
   }

   public boolean triggerKeyboardBind(int keyCode) {
      return this.optionPanel.triggerKeyboardBind(keyCode);
   }

   private void renderTitledPanel(
      float x,
      float y,
      float width,
      float height,
      String icon,
      String title,
      float visibility
   ) {
      float uiScale = this.uiScale;
      int alphaByte = Math.round(visibility * visibility * PANEL_ALPHA);
      this.layout.getTheme().drawPanel(x, y, width, height, visibility);
      this.layout
         .getTheme()
         .drawSecondaryPanel(x, y, width, PANEL_HEADER_HEIGHT * uiScale, visibility);
      Fonts.ICONS
         .get(PANEL_ICON_SIZE * uiScale)
         .drawString(
            icon,
            x + PANEL_ICON_X_OFFSET * uiScale,
            y + PANEL_ICON_Y_OFFSET * uiScale,
            this.layout.white(alphaByte)
         );
      Fonts.ICONS
         .get(PANEL_TITLE_SIZE * uiScale)
         .drawString(
            title,
            x + PANEL_TITLE_X_OFFSET * uiScale,
            y + PANEL_TITLE_Y_OFFSET * uiScale,
            this.layout.white(alphaByte)
         );
   }

   private void loadScale() {
      try {
         Path path = getScalePath();
         if (Files.exists(path)) {
            String text = Files.readString(path).trim().replace(',', '.');
            float scale = Float.parseFloat(text);
            this.uiScale = Math.max(MIN_LOADED_UI_SCALE, Math.min(MAX_LOADED_UI_SCALE, scale));
         }
      } catch (Exception loadFailure) {
      }
   }

   private void renderSettings(
      GuiGraphics graphics,
      float x,
      float y,
      float mouseX,
      float mouseY,
      float visibility
   ) {
      float uiScale = this.uiScale;
      float settingsX = x + this.mainPanelSize.x * uiScale + SETTINGS_RENDER_GAP * uiScale;
      float settingsWidth = this.settingsPanelSize.x * uiScale;
      this.renderTitledPanel(settingsX, y, settingsWidth, this.settingsPanelSize.y, SETTINGS_PANEL_ICON, SETTINGS_PANEL_TITLE, visibility);
      this.optionPanel
         .render(
            graphics,
            settingsX,
            y,
            settingsWidth,
            mouseX,
            mouseY,
            visibility,
            uiScale
         );
   }

   @Override
   public boolean passesGameInput() {
      return false;
   }

   private float getBlurProgress() {
      return !ClientStyle.isGuiBlurEnabled() ? 0.0F : this.layout.getTheme().materialStyleProgress();
   }

   @Override
   public void removed() {
      this.opacityLayer.release();
      sg.AutoBuyConfig.getInstance().saveOptions(this.optionPanel);
      this.saveScale();
      this.optionPanel.resetOverlay();
      super.removed();
   }

   private static void openAuction() {
      if (Minecraft.getInstance().player != null) {
         Minecraft.getInstance().player.connection.sendCommand(OPEN_AUCTION_COMMAND);
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 2 && this.isControlDown()) {
         this.uiScale = 1.0F;
         this.saveScale();
         return true;
      }

      float panelX = this.getPanelX();
      float panelY = this.getPanelY();
      float visibilityScale = this.getPanelVisibilityScale(this.visibilityAnimation.getValue());
      float centerX = this.getScaleCenterX(panelX);
      float centerY = this.getScaleCenterY(panelY);
      Vector2f panelMouse = GuiTransform.scaleMouseAround(
         mouseX, mouseY, centerX, centerY, visibilityScale
      );
      float auxiliaryScale = this.getAuxiliaryVisibilityScale(this.visibilityAnimation.getValue());
      Vector2f configMouse = GuiTransform.scaleMouseAround(
         mouseX, mouseY, CONFIG_INPUT_CENTER_X, CONFIG_INPUT_CENTER_Y, auxiliaryScale
      );
      float uiScale = this.uiScale;
      float settingsX = panelX + this.mainPanelSize.x * uiScale + SETTINGS_INPUT_GAP * uiScale;
      if (!this.optionPanel.isAnyTextFocused()) {
         int bind = -100 + button;
         if (this.optionPanel.triggerMouseBind(bind)) {
            return true;
         }
      }

      if (this.handleConfigClick(configMouse.x, configMouse.y, button)) {
         return true;
      }

      if (this.optionPanel
         .mouseClicked(
            settingsX,
            panelY,
            this.settingsPanelSize.x * uiScale,
            panelMouse.x,
            panelMouse.y,
            button,
            uiScale
         )) {
         return true;
      }

      float cellSize = HIT_CELL_SIZE * uiScale;
      float gap = HIT_CELL_GAP * uiScale;
      float padding = HIT_GRID_PADDING * uiScale;
      float stride = cellSize + gap;
      int columns = (int)((this.mainPanelSize.x * uiScale - padding * 2.0F) / stride);
      int visibleCount = this.getVisibleItemCount(
         panelY,
         cellSize,
         padding,
         stride,
         columns,
         uiScale
      );
      int itemIndex = this.findItemAt(
         panelX,
         panelY,
         panelMouse.x,
         panelMouse.y,
         cellSize,
         padding,
         stride,
         columns,
         visibleCount,
         uiScale
      );
      if (itemIndex < 0) {
         return super.mouseClicked(mouseX, mouseY, button);
      }

      AutoBuyItem item = this.items.get(itemIndex);
      if (button == 1) {
         item.toggleEnabled();
         return true;
      }

      if (button == 0 && mc.player != null) {
         if (item.getName().equals(SHULKER_ITEM_NAME) || item.getName().equals(BAG_ITEM_NAME)) {
            boolean isShulker = item.getName().equals(SHULKER_QUERY_NAME);
            if (isShulker) {
               ClientChat.send(SHULKER_DESCRIPTION);
            } else {
               ClientChat.send(BAG_DESCRIPTION);
            }
         } else if (item.getName().equals(PROTECTION_4_BOOTS_NAME)) {
            selectSearchItem(item.getName());
            mc.player.connection.sendCommand(PROTECTION_4_BOOTS_COMMAND);
         } else if (item.getName().equals(PROTECTION_4_CHESTPLATE_NAME)) {
            selectSearchItem(item.getName());
            mc.player.connection.sendCommand(PROTECTION_4_CHESTPLATE_COMMAND);
         } else if (item.getName().equals(PROTECTION_4_HELMET_NAME)) {
            selectSearchItem(item.getName());
            mc.player.connection.sendCommand(PROTECTION_4_HELMET_COMMAND);
         } else if (item.getName().equals(PROTECTION_4_LEGGINGS_NAME)) {
            selectSearchItem(item.getName());
            mc.player.connection.sendCommand(PROTECTION_4_LEGGINGS_COMMAND);
         } else if (item.getName().equals(PROTECTION_5_BOOTS_NAME)) {
            selectSearchItem(item.getName());
            mc.player.connection.sendCommand(PROTECTION_5_BOOTS_COMMAND);
         } else if (item.getName().equals(PROTECTION_5_CHESTPLATE_NAME)) {
            selectSearchItem(item.getName());
            mc.player.connection.sendCommand(PROTECTION_5_CHESTPLATE_COMMAND);
         } else if (item.getName().equals(PROTECTION_5_HELMET_NAME)) {
            selectSearchItem(item.getName());
            mc.player.connection.sendCommand(PROTECTION_5_HELMET_COMMAND);
         } else if (item.getName().equals(PROTECTION_5_LEGGINGS_NAME)) {
            selectSearchItem(item.getName());
            mc.player.connection.sendCommand(PROTECTION_5_LEGGINGS_COMMAND);
         } else {
            mc.player.connection.sendCommand("ah search " + item.getName());
         }

         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private void renderHintText(String text, float centerX, float y, int alphaByte) {
      float fontSize = HINT_FONT_SIZE * this.uiScale;
      float textWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text);
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(
            text,
            centerX - textWidth / 2.0F,
            y,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
   }

   private float getPanelY() {
      return mc.getWindow().getScreenHeight() / PANEL_CENTER_Y_DIVISOR - this.mainPanelSize.y * this.uiScale / 2.0F;
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.optionPanel.keyPressed(keyCode, scanCode, modifiers)) {
         return true;
      } else if (!this.optionPanel.isAnyTextFocused() && this.openChatFromKey(keyCode, scanCode)) {
         return true;
      } else if (keyCode == 256) {
         this.onClose();
         return true;
      } else {
         return !this.optionPanel.isAnyTextFocused() && this.optionPanel.triggerKeyboardBind(keyCode)
            ? true
            : super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   private int getVisibleItemCount(
      float panelY,
      float cellSize,
      float padding,
      float stride,
      int columns,
      float uiScale
   ) {
      float firstRowY = panelY + VISIBLE_GRID_HEADER_HEIGHT * uiScale + padding;
      float bottomY = panelY + this.mainPanelSize.y * uiScale - padding;
      int rows = Math.max(
         0,
         (int)Math.floor((bottomY - firstRowY + (stride - cellSize)) / stride)
      );
      return Math.min(this.items.size(), rows * columns);
   }

   private float getPanelVisibilityScale(float visibility) {
      float increment = PANEL_VISIBILITY_SCALE_INCREMENT;
      return 1.0F + (1.0F - visibility) * increment;
   }

   public static String getSelectedSearchItem() {
      if (selectedSearchItemName == null) {
         return null;
      } else if (System.currentTimeMillis() - selectedSearchItemAtMillis > SELECTED_SEARCH_ITEM_MILLIS) {
         selectedSearchItemName = null;
         return null;
      } else {
         return selectedSearchItemName;
      }
   }

   private ItemStack getItemIcon(AutoBuyItem item) {
      return sg.AutoBuyItemTemplates.getDisplayStack(item);
   }

   private void renderConfigPanel(float mouseX, float mouseY, float visibility) {
      float uiScale = this.uiScale;
      float padding = this.configActionMetrics.x * uiScale;
      float actionHeight = this.configActionMetrics.y * uiScale;
      float gap = this.configActionMetrics.z * uiScale;
      this.configExpandAnimation.animateTo(this.configExpanded ? 1.0F : (this.configContentAnimation.getValue() > MIN_CONFIG_CONTENT_VISIBILITY ? 1.0F : 0.0F));
      float expandProgress = this.configExpandAnimation.getValue();
      this.configContentAnimation.animateTo(this.configExpanded && expandProgress >= CONFIG_CONTENT_EXPAND_THRESHOLD ? 1.0F : 0.0F);
      float contentProgress = this.configContentAnimation.getValue();
      float panelX = CONFIG_PANEL_X;
      float panelY = CONFIG_PANEL_Y;
      float panelWidth = this.getConfigPanelWidth();
      float headerHeight = this.getConfigHeaderHeight();
      float fullContentHeight = actionHeight * CONFIG_ACTION_COUNT + gap * 2.0F + padding;
      float panelHeight = headerHeight + fullContentHeight * expandProgress;
      int alphaByte = Math.round(visibility * visibility * CONFIG_PANEL_ALPHA);
      this.layout
         .getTheme()
         .drawPanel(panelX, panelY, panelWidth, panelHeight, visibility);
      this.layout
         .getTheme()
         .drawSecondaryPanel(panelX, panelY, panelWidth, CONFIG_HEADER_HEIGHT * uiScale, visibility);
      Fonts.ICONS
         .get(CONFIG_ICON_SIZE * uiScale)
         .drawString(
            CONFIG_ICON,
            panelX + CONFIG_ICON_X_OFFSET * uiScale,
            panelY + CONFIG_ICON_Y_OFFSET * uiScale,
            this.layout.white(alphaByte)
         );
      Fonts.ICONS
         .get(CONFIG_TITLE_SIZE * uiScale)
         .drawString(
            CONFIG_TITLE,
            panelX + CONFIG_TITLE_X_OFFSET * uiScale,
            panelY + CONFIG_TITLE_Y_OFFSET * uiScale,
            this.layout.white(alphaByte)
         );
      float actionVisibility = visibility * contentProgress;
      if (actionVisibility > MIN_CONFIG_ACTION_VISIBILITY) {
         String openLabel = OPEN_FOLDER_LABEL;
         String saveLabel = SAVE_CONFIG_LABEL;
         String loadLabel = LOAD_CONFIG_LABEL;
         float actionX = panelX + padding;
         float actionWidth = panelWidth - padding * 2.0F;
         float contentY = panelY + headerHeight;
         float openY = contentY;
         float saveY = contentY + actionHeight + gap;
         float loadY = saveY + actionHeight + gap;
         boolean openHovered = mouseX >= actionX
            && mouseX <= actionX + actionWidth
            && mouseY >= openY
            && mouseY <= openY + actionHeight;
         boolean saveHovered = mouseX >= actionX
            && mouseX <= actionX + actionWidth
            && mouseY >= saveY
            && mouseY <= saveY + actionHeight;
         boolean loadHovered = mouseX >= actionX
            && mouseX <= actionX + actionWidth
            && mouseY >= loadY
            && mouseY <= loadY + actionHeight;
         this.openFolderHoverAnimation.animateTo(openHovered ? 1.0F : 0.0F);
         this.saveConfigHoverAnimation.animateTo(saveHovered ? 1.0F : 0.0F);
         this.loadConfigHoverAnimation.animateTo(loadHovered ? 1.0F : 0.0F);
         this.renderConfigAction(
            openLabel,
            actionX,
            openY,
            actionWidth,
            actionVisibility,
            this.openFolderHoverAnimation.getValue()
         );
         this.renderConfigAction(
            saveLabel,
            actionX,
            saveY,
            actionWidth,
            actionVisibility,
            this.saveConfigHoverAnimation.getValue()
         );
         this.renderConfigAction(
            loadLabel,
            actionX,
            loadY,
            actionWidth,
            actionVisibility,
            this.loadConfigHoverAnimation.getValue()
         );
      } else {
         this.openFolderHoverAnimation.snapTo(0.0F);
         this.saveConfigHoverAnimation.snapTo(0.0F);
         this.loadConfigHoverAnimation.snapTo(0.0F);
      }
   }

   public AutoBuyGui() {
      super(Component.literal(SCREEN_TITLE));
      this.mainPanelSize = new Vector2f(MAIN_PANEL_WIDTH, MAIN_PANEL_HEIGHT);
      this.settingsPanelSize = new Vector2f(SETTINGS_PANEL_WIDTH, 0.0F);
      this.configActionMetrics = new Vector3f(CONFIG_PADDING, CONFIG_ACTION_HEIGHT, CONFIG_ACTION_GAP);
      this.itemEnabledAnimations = new Animation[0];
      this.itemHoverAnimations = new Animation[0];
      this.tooltipAnimations = new Animation[0];
      this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, VISIBILITY_DURATION_MILLIS);
      this.backgroundAnimation = new Animation(Easing.SINE_IN_OUT, BACKGROUND_DURATION_MILLIS);
      this.configExpandAnimation = new Animation(Easing.SINE_IN_OUT, CONFIG_EXPAND_MILLIS);
      this.configContentAnimation = new Animation(Easing.SINE_IN_OUT, CONFIG_CONTENT_MILLIS);
      this.openFolderHoverAnimation = new Animation(Easing.SINE_IN_OUT, OPEN_FOLDER_HOVER_MILLIS);
      this.saveConfigHoverAnimation = new Animation(Easing.SINE_IN_OUT, SAVE_CONFIG_HOVER_MILLIS);
      this.loadConfigHoverAnimation = new Animation(Easing.SINE_IN_OUT, LOAD_CONFIG_HOVER_MILLIS);
      this.opacityLayer = new sg.UiOpacityLayer();
      this.closing = false;
      this.resizing = false;
      this.configExpanded = false;
      this.uiScale = 1.0F;
      this.optionPanel = new sg.OptionPanel().addAll(refreshDelaySetting, openAuctionAction);
      this.items = new ArrayList<>();
      this.itemIcons = new ArrayList<>();
      this.itemTemplates = new sg.AutoBuyItemTemplates();
      this.optionPanel.withTheme(this.layout.getTheme());
      this.settingsPanelSize.y = this.optionPanel.getUnscaledHeight();
      this.visibilityAnimation.snapTo(0.0F);
      this.backgroundAnimation.snapTo(0.0F);
      this.configExpandAnimation.snapTo(0.0F);
      this.configContentAnimation.snapTo(0.0F);
   }

   private void renderItemCells(
      float x, float y, float mouseX, float mouseY, float visibility
   ) {
      float squaredVisibility = visibility * visibility;
      float uiScale = this.uiScale;
      float cellSize = CELL_SIZE * uiScale;
      float gap = CELL_GAP * uiScale;
      float padding = GRID_PADDING * uiScale;
      float disabledAlpha = DISABLED_BLUR_ALPHA;
      float enabledAlpha = ENABLED_BLUR_ALPHA;
      float stride = cellSize + gap;
      int columns = (int)((this.mainPanelSize.x * uiScale - padding * 2.0F) / stride);
      int visibleCount = this.getVisibleItemCount(
         y,
         cellSize,
         padding,
         stride,
         columns,
         uiScale
      );
      int hoveredIndex = this.findItemAt(
         x,
         y,
         mouseX,
         mouseY,
         cellSize,
         padding,
         stride,
         columns,
         visibleCount,
         uiScale
      );
      sg.ShaderGuiDrawing.Batch hoverBatch = sg.ShaderGuiDrawing.Rounded.beginBatch(
         cellSize, cellSize, HOVER_BATCH_RADIUS * uiScale
      );

      for (int itemIndex = 0; itemIndex < visibleCount; itemIndex++) {
         AutoBuyItem item = this.items.get(itemIndex);
         int column = itemIndex % columns;
         int row = itemIndex / columns;
         float itemX = x
            + padding
            + column * stride
            + CELL_X_OFFSET * uiScale;
         float itemY = y
            + GRID_HEADER_HEIGHT * uiScale
            + padding
            + row * stride;
         this.itemEnabledAnimations[itemIndex].animateTo(item.isEnabled() ? 1.0F : 0.0F);
         float enabledProgress = this.itemEnabledAnimations[itemIndex].getValue();
         this.layout
            .getTheme()
            .drawInteractivePanel(
               itemX,
               itemY,
               cellSize,
               cellSize,
               enabledProgress,
               visibility
            );
         float disabledProgress = 1.0F - enabledProgress;
         float blurEnabled = ClientStyle.isGuiBlurEnabled() ? 1.0F : 0.0F;
         this.itemHoverAnimations[itemIndex].animateTo(itemIndex == hoveredIndex ? 1.0F : 0.0F);
         float hoverProgress = this.itemHoverAnimations[itemIndex].getValue();
         if (hoverProgress > MIN_HOVER_PROGRESS) {
            hoverBatch.add(
               itemX,
               itemY,
               ColorUtils.argb(255, 255, 255, Math.round(hoverProgress * HOVER_ALPHA * squaredVisibility))
            );
         }

         if (disabledProgress > MIN_DISABLED_PROGRESS && blurEnabled > MIN_DISABLED_BLUR_PROGRESS) {
            sg.ShaderGuiDrawing.Rounded.draw(
               itemX,
               itemY,
               cellSize,
               cellSize,
               DISABLED_CELL_RADIUS * uiScale,
               ColorUtils.argb(
                  0, 0, 0, Math.round(disabledAlpha * disabledProgress * visibility * blurEnabled)
               )
            );
         }

         if (enabledProgress > MIN_ENABLED_PROGRESS && blurEnabled > MIN_ENABLED_BLUR_PROGRESS) {
            sg.ShaderGuiDrawing.Rounded.draw(
               itemX,
               itemY,
               cellSize,
               cellSize,
               ENABLED_CELL_RADIUS * uiScale,
               ColorUtils.argb(
                  255, 255, 255, Math.round(enabledAlpha * enabledProgress * visibility * blurEnabled)
               )
            );
         }
      }

      hoverBatch.flush();
   }

   private int findItemAt(
      float panelX,
      float panelY,
      float mouseX,
      float mouseY,
      float cellSize,
      float padding,
      float stride,
      int columns,
      int visibleCount,
      float uiScale
   ) {
      float firstCellX = panelX + padding + HIT_GRID_X_OFFSET * uiScale;
      float firstCellY = panelY + HIT_GRID_HEADER_HEIGHT * uiScale + padding;
      int column = (int)((mouseX - firstCellX) / stride);
      int row = (int)((mouseY - firstCellY) / stride);
      if (column >= 0 && row >= 0 && column < columns) {
         float cellX = firstCellX + column * stride;
         float cellY = firstCellY + row * stride;
         int itemIndex = row * columns + column;
         if (itemIndex >= visibleCount) {
            return -1;
         } else {
            return !(mouseX < cellX)
                  && !(mouseX > cellX + cellSize)
                  && !(mouseY < cellY)
                  && !(mouseY > cellY + cellSize)
               ? itemIndex
               : -1;
         }
      } else {
         return -1;
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      if (this.isControlDown() && !this.optionPanel.isAnyTextFocused()) {
         float previousScale = this.uiScale;
         this.uiScale = this.uiScale + (vertical > 0.0 ? SCALE_SCROLL_INCREMENT : SCALE_SCROLL_DECREMENT);
         this.uiScale = Math.max(MIN_SCROLL_UI_SCALE, Math.min(MAX_SCROLL_UI_SCALE, this.uiScale));
         if (this.uiScale != previousScale) {
            this.saveScale();
         }

         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
      }
   }

   private void renderConfigAction(
      String label,
      float x,
      float y,
      float width,
      float visibility,
      float hoverProgress
   ) {
      float uiScale = this.uiScale;
      float height = this.configActionMetrics.y * uiScale;
      float squaredVisibility = visibility * visibility;
      float cubedVisibility = squaredVisibility * visibility;
      int fillAlpha = Math.round(cubedVisibility * ACTION_FILL_ALPHA);
      int outlineAlpha = Math.round(squaredVisibility * ACTION_OUTLINE_ALPHA);
      int fillColor = this.layout
         .getTheme()
         .blendColorsPremultiplied(
            this.layout.baseSurface(fillAlpha),
            this.layout.getTheme().hoverSurface(fillAlpha),
            hoverProgress
         );
      int outlineColor = this.layout
         .getTheme()
         .blendColorsPremultiplied(
            this.layout.panelOutline(outlineAlpha),
            this.layout.getTheme().highlightSurface(outlineAlpha),
            hoverProgress
         );
      int textColor = ColorUtils.lerp(
         this.layout.subduedTextColor(fillAlpha), this.layout.white(fillAlpha), hoverProgress
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         ACTION_RADIUS * uiScale,
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         ACTION_OUTLINE_RADIUS * uiScale,
         outlineColor,
         1.0F * uiScale
      );
      float fontSize = ACTION_FONT_SIZE * uiScale;
      float textWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(label);
      float textHeight = Fonts.SUS_MEDIUM.get(fontSize).fontSize();
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(
            label,
            x + width / 2.0F - textWidth / 2.0F,
            y + height / 2.0F - textHeight / 2.0F,
            textColor
         );
   }

   private float getAuxiliaryVisibilityScale(float visibility) {
      float increment = AUXILIARY_VISIBILITY_SCALE_INCREMENT;
      return 1.0F + (1.0F - visibility) * increment;
   }

   private void renderTooltip(
      AutoBuyItem item,
      float x,
      float y,
      float cellSize,
      float visibility
   ) {
      float uiScale = this.uiScale;
      float fontSize = TOOLTIP_FONT_SIZE * uiScale;
      float iconWidth = Fonts.ICONS.get(fontSize).stringWidth(MEASURED_TOOLTIP_ICON);
      float padding = TOOLTIP_PADDING * uiScale;
      float height = TOOLTIP_HEIGHT * uiScale;
      float iconTextGap = TOOLTIP_ICON_TEXT_GAP * uiScale;
      String name = item.getName();
      if (name.equals(SHORT_PRIVILEGE_KEY_NAME)) {
         name = FULL_PRIVILEGE_KEY_NAME;
      }

      if (name.equals(SHORT_ENCHANTED_APPLE_NAME)) {
         name = FULL_ENCHANTED_APPLE_NAME;
      }

      if (name.equals(NETHERITE_SWORD_NAME)) {
         name = SHARPNESS_SWORD_NAME;
      }

      float textWidth = Fonts.ICONS.get(fontSize).stringWidth(name);
      float width = padding
         + iconWidth
         + iconTextGap
         + textWidth
         + padding;
      float panelX = Math.round(x + cellSize / 2.0F - width / 2.0F);
      float panelY = Math.round(y - height / 2.0F);
      int alphaByte = Math.round(visibility * TOOLTIP_ALPHA);
      int fillColor = ColorUtils.argb(
         25, 25, 25, Math.round((TOOLTIP_BASE_FILL_ALPHA - MATERIAL_TOOLTIP_ALPHA_REDUCTION * this.layout.getTheme().materialStyleTransition().getValue()) * visibility)
      );
      int outlineColor = this.layout.panelOutline(alphaByte);
      int textColor = this.layout.white(alphaByte);
      this.layout
         .getTheme()
         .drawMaterialPanel(
            panelX,
            panelY,
            width,
            height,
            TOOLTIP_MATERIAL_RADIUS * uiScale,
            visibility * visibility
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         panelX,
         panelY,
         width,
         height,
         TOOLTIP_RADIUS * uiScale,
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         panelX,
         panelY,
         width,
         height,
         TOOLTIP_OUTLINE_RADIUS * uiScale,
         outlineColor,
         1.0F * uiScale
      );
      float iconX = panelX + padding;
      float iconY = panelY
         + height / 2.0F
         - iconWidth / 2.0F
         - TOOLTIP_ICON_Y_OFFSET * uiScale;
      Fonts.ICONS.get(fontSize).drawString(TOOLTIP_ICON, iconX, iconY, textColor);
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(
            name,
            iconX + iconWidth + iconTextGap,
            panelY + height / 2.0F - Fonts.SUS_MEDIUM.get(fontSize).fontSize() / 2.0F,
            textColor
         );
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      return this.optionPanel.charTyped(character, modifiers)
         ? true
         : super.charTyped(character, modifiers);
   }

   @Override
   public void renderBlurredBackground() {
      this.backgroundAnimation.animateTo(this.closing ? 0.0F : 1.0F);
   }

   @Override
   public void onClose() {
      this.closing = true;
      if (this.minecraft != null) {
         this.minecraft.mouseHandler.grabMouseForScreen();
      }

      sg.AutoBuyConfig.getInstance().saveOptions(this.optionPanel);
      this.saveScale();
   }

   private void renderHints(float visibility, float centerX) {
      if (!(visibility <= MIN_HINT_VISIBILITY)) {
         String leftClickHint = LEFT_CLICK_HINT;
         String rightClickHint = RIGHT_CLICK_HINT;
         String scaleHint = SCALE_HINT;
         float baseY = 0.0F;
         if (mc.options.guiScale().get() == 1) {
            baseY = GUI_SCALE_1_HINT_Y;
         } else if (mc.options.guiScale().get() == 2) {
            baseY = GUI_SCALE_2_HINT_Y;
         } else if (mc.options.guiScale().get() == 3) {
            baseY = GUI_SCALE_3_HINT_Y;
         } else if (mc.options.guiScale().get() == 4) {
            baseY = GUI_SCALE_4_HINT_Y;
         } else if (mc.options.guiScale().get() == 5) {
            baseY = GUI_SCALE_5_HINT_Y;
         } else if (mc.options.guiScale().get() == 6) {
            baseY = GUI_SCALE_6_HINT_Y;
         } else if (mc.options.guiScale().get() == 7) {
            baseY = GUI_SCALE_7_HINT_Y;
         } else if (mc.options.guiScale().get() == 8) {
            baseY = GUI_SCALE_8_HINT_Y;
         } else {
            baseY = GUI_SCALE_DEFAULT_HINT_Y;
         }

         float lineHeight = HINT_LINE_HEIGHT * this.uiScale;
         int alphaByte = Math.round(HINT_ALPHA * visibility);
         this.renderHintText(leftClickHint, centerX, baseY, alphaByte);
         this.renderHintText(rightClickHint, centerX, baseY + lineHeight, alphaByte);
         this.renderHintText(
            scaleHint, centerX, baseY + lineHeight * 2.0F, alphaByte
         );
      }
   }

   public boolean triggerMouseBind(int bind) {
      return this.optionPanel.triggerMouseBind(bind);
   }

   private void updateMouseGrab() {
      if (this.minecraft != null) {
         if (this.passesGameInput()) {
            if (!this.minecraft.mouseHandler.isMouseGrabbed()) {
               this.minecraft.mouseHandler.grabMouseForScreen();
            }
         } else {
            if (this.minecraft.mouseHandler.isMouseGrabbed()) {
               this.minecraft.mouseHandler.releaseMouse();
               KeyMapping.releaseAll();
            }
         }
      }
   }

   private float getScaleCenterY(float panelY) {
      return mc.getWindow().getScreenHeight() / SCALE_CENTER_Y_DIVISOR;
   }

   private void saveScale() {
      try {
         Path path = getScalePath();
         Files.createDirectories(path.getParent());
         Files.writeString(path, String.format(Locale.US, SCALE_FORMAT, this.uiScale));
      } catch (Exception saveFailure) {
      }
   }

   private boolean openChatFromKey(int keyCode, int scanCode) {
      if (this.minecraft == null) {
         return false;
      } else if (this.minecraft.options.keyChat.matches(keyCode, scanCode)) {
         this.minecraft.setScreen(new ChatScreen(""));
         return true;
      } else if (this.minecraft.options.keyCommand.matches(keyCode, scanCode)) {
         this.minecraft.setScreen(new ChatScreen(COMMAND_PREFIX));
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void init() {
      super.init();
      sg.AutoBuyConfig.getInstance().loadOptions(this.optionPanel);
      this.loadScale();
      if (!this.resizing) {
         this.closing = false;
         this.visibilityAnimation.snapTo(0.0F);
         this.backgroundAnimation.snapTo(0.0F);
      }

      this.items = new ArrayList<>(AutoBuyItemRegistry.getItems());
      int itemCount = this.items.size();
      this.itemEnabledAnimations = new Animation[itemCount];
      this.itemHoverAnimations = new Animation[itemCount];
      this.tooltipAnimations = new Animation[itemCount];

      for (int itemIndex = 0; itemIndex < itemCount; itemIndex++) {
         this.itemEnabledAnimations[itemIndex] = new Animation(Easing.SINE_IN_OUT, ITEM_ENABLED_MILLIS);
         this.tooltipAnimations[itemIndex] = new Animation(Easing.SINE_IN_OUT, TOOLTIP_MILLIS);
         this.itemHoverAnimations[itemIndex] = new Animation(Easing.SINE_IN_OUT, ITEM_HOVER_MILLIS);
         this.itemEnabledAnimations[itemIndex].snapTo(this.items.get(itemIndex).isEnabled() ? 1.0F : 0.0F);
         this.itemHoverAnimations[itemIndex].snapTo(0.0F);
         this.tooltipAnimations[itemIndex].snapTo(0.0F);
      }

      this.itemIcons.clear();

      for (AutoBuyItem item : this.items) {
         this.itemIcons.add(this.getItemIcon(item));
      }
   }

   private static Path getScalePath() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve(CONFIG_DIRECTORY).resolve(SCALE_FILENAME);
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
      this.backgroundAnimation.snapTo(this.closing ? 0.0F : 1.0F);
   }

   public static boolean triggerGlobalBind(int bind) {
      for (sg.BindableOption<?> option : globalBindings) {
         if (option.hasBind() && option.getBind() == bind) {
            option.onBindTriggered();
            sg.AutoBuyConfig.getInstance().saveOptions(globalBindings);
            if (!option.getName().equals(AUTO_SETUP_BIND_LABEL) && option.getName().equals(AUTO_SELL_BIND_LABEL)) {
            }

            return true;
         }
      }

      return false;
   }

   private void renderItemIcons(GuiGraphics graphics, float x, float y, float visibility) {
      if (!(visibility <= MIN_ICON_VISIBILITY)) {
         float uiScale = this.uiScale;
         float cellSize = ICON_CELL_SIZE * uiScale;
         float gap = ICON_CELL_GAP * uiScale;
         float padding = ICON_GRID_PADDING * uiScale;
         float stride = cellSize + gap;
         int columns = (int)((this.mainPanelSize.x * uiScale - padding * 2.0F) / stride);
         float iconSize = ITEM_ICON_SIZE * uiScale;
         float iconPadding = ITEM_ICON_PADDING * uiScale;
         int visibleCount = this.getVisibleItemCount(
            y,
            cellSize,
            padding,
            stride,
            columns,
            uiScale
         );

         for (int itemIndex = 0; itemIndex < visibleCount; itemIndex++) {
            int column = itemIndex % columns;
            int row = itemIndex / columns;
            float itemX = x
               + padding
               + column * stride
               + ITEM_ICON_CELL_X_OFFSET * uiScale;
            float itemY = y
               + ITEM_ICON_HEADER_HEIGHT * uiScale
               + padding
               + row * stride;
            sg.ShaderGuiDrawing.ItemTexture.draw(
               graphics,
               this.itemIcons.get(itemIndex),
               itemX + iconPadding,
               itemY + iconPadding,
               iconSize,
               ColorUtils.argb(255, 255, 255, Math.round(ITEM_ICON_ALPHA * visibility))
            );
         }
      }
   }

   private float getScaleCenterX(float panelX) {
      return mc.getWindow().getScreenWidth() / SCALE_CENTER_X_DIVISOR;
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         failNotNullParameter(1);
      }

      this.visibilityAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      float visibility = this.visibilityAnimation.getValue();
      if (this.closing && visibility < CLOSED_ALPHA_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(null);
         }
      } else {
         this.updateMouseGrab();
         this.layout.getTheme().updateMaterialStyle(visibility);
         float panelX = this.getPanelX();
         float panelY = this.getPanelY();
         float panelVisibilityScale = this.getPanelVisibilityScale(visibility);
         float centerX = this.getScaleCenterX(panelX);
         float centerY = this.getScaleCenterY(panelY);
         Vector2f panelMouse = GuiTransform.scaleMouseAround(
            mouseX, mouseY, centerX, centerY, panelVisibilityScale
         );
         if (this.opacityLayer.begin(visibility)) {
            GuiTransform.pushScale(centerX, centerY, panelVisibilityScale);

            try {
               this.renderMainPanels(
                  graphics,
                  panelX,
                  panelY,
                  panelMouse.x,
                  panelMouse.y,
                  1.0F
               );
            } finally {
               GuiTransform.pop();
               this.opacityLayer.end();
            }
         }

         GuiTransform.pushScale(centerX, centerY, panelVisibilityScale);

         try {
            this.renderItemIcons(graphics, panelX, panelY, visibility);
         } finally {
            GuiTransform.pop();
         }

         float auxiliaryScale = this.getAuxiliaryVisibilityScale(visibility);
         float hintsCenterX = panelX + this.mainPanelSize.x / 2.0F;
         float hintsCenterY = HINT_SCALE_CENTER_Y;
         if (this.opacityLayer.begin(visibility)) {
            GuiTransform.pushScale(hintsCenterX, hintsCenterY, auxiliaryScale);

            try {
               this.renderHints(visibility, hintsCenterX);
            } finally {
               GuiTransform.pop();
               this.opacityLayer.end();
            }
         }

         float configCenterX = CONFIG_SCALE_CENTER_X;
         float configCenterY = CONFIG_SCALE_CENTER_Y;
         Vector2f configMouse = GuiTransform.scaleMouseAround(
            mouseX, mouseY, configCenterX, configCenterY, auxiliaryScale
         );
         if (this.opacityLayer.begin(visibility)) {
            GuiTransform.pushScale(configCenterX, configCenterY, auxiliaryScale);

            try {
               this.renderConfigPanel(configMouse.x, configMouse.y, visibility);
            } finally {
               GuiTransform.pop();
               this.opacityLayer.end();
            }
         }
      }
   }

   @Override
   public void renderMenuBackground(@NotNull GuiGraphics graphics) {
      if (graphics == null) {
         failNotNullParameter(2);
      }

      int alphaByte = (int)(BACKDROP_ALPHA * this.visibilityAnimation.getValue());
      graphics.fillGradient(
         0, 0, this.width, this.height, ColorUtils.argb(0, 0, 0, alphaByte), ColorUtils.argb(0, 0, 0, alphaByte)
      );
   }

   @Generated
   public static List<sg.BindableOption<?>> getGlobalBindings() {
      return globalBindings;
   }

   public static void selectSearchItem(String name) {
      selectedSearchItemName = name;
      selectedSearchItemAtMillis = System.currentTimeMillis();
   }

   private float getConfigPanelWidth() {
      float uiScale = this.uiScale;
      float widthReserve = CONFIG_WIDTH_RESERVE * uiScale;
      float fontSize = CONFIG_MEASURE_FONT_SIZE * uiScale;
      String title = MEASURED_CONFIG_TITLE;
      String openLabel = MEASURED_OPEN_FOLDER_LABEL;
      String saveLabel = MEASURED_SAVE_CONFIG_LABEL;
      String loadLabel = MEASURED_LOAD_CONFIG_LABEL;
      float titleWidth = Fonts.ICONS.get(fontSize).stringWidth(title);
      float arrowWidth = Fonts.ICONS.get(fontSize).stringWidth(MEASURED_CONFIG_ARROW);
      float maxActionWidth = Math.max(
         Fonts.SUS_MEDIUM.get(fontSize).stringWidth(openLabel),
         Math.max(
            Fonts.SUS_MEDIUM.get(fontSize).stringWidth(saveLabel),
            Fonts.SUS_MEDIUM.get(fontSize).stringWidth(loadLabel)
         )
      );
      return Math.max(
            titleWidth + arrowWidth + this.configActionMetrics.x * uiScale * CONFIG_TITLE_PADDING_MULTIPLIER,
            maxActionWidth + this.configActionMetrics.x * uiScale * 2.0F
         )
         + widthReserve;
   }

   private boolean handleConfigClick(float mouseX, float mouseY, int button) {
      float uiScale = this.uiScale;
      float padding = this.configActionMetrics.x * uiScale;
      float actionHeight = this.configActionMetrics.y * uiScale;
      float gap = this.configActionMetrics.z * uiScale;
      float panelX = CONFIG_HIT_X;
      float panelY = CONFIG_HIT_Y;
      float panelWidth = this.getConfigPanelWidth();
      float headerHeight = this.getConfigHeaderHeight();
      float expandProgress = this.configExpandAnimation.getValue();
      float contentProgress = this.configContentAnimation.getValue();
      float fullContentHeight = actionHeight * CONFIG_HIT_ACTION_COUNT + gap * 2.0F + padding;
      float panelHeight = headerHeight + fullContentHeight * expandProgress;
      boolean headerHit = mouseX >= panelX
         && mouseX <= panelX + panelWidth
         && mouseY >= panelY
         && mouseY <= panelY + headerHeight;
      if (button == 0 && headerHit) {
         this.configExpanded = !this.configExpanded;
         return true;
      }

      boolean panelHit = mouseX >= panelX
         && mouseX <= panelX + panelWidth
         && mouseY >= panelY
         && mouseY <= panelY + panelHeight;
      if (!(contentProgress < CONFIG_ACTION_CLICK_THRESHOLD) && button == 0) {
         float actionX = panelX + padding;
         float actionWidth = panelWidth - padding * 2.0F;
         float contentY = panelY + headerHeight + padding;
         float openY = contentY;
         float saveY = openY + actionHeight + gap;
         float loadY = saveY + actionHeight + gap;
         boolean openHit = mouseX >= actionX
            && mouseX <= actionX + actionWidth
            && mouseY >= openY
            && mouseY <= openY + actionHeight;
         boolean saveHit = mouseX >= actionX
            && mouseX <= actionX + actionWidth
            && mouseY >= saveY
            && mouseY <= saveY + actionHeight;
         boolean loadHit = mouseX >= actionX
            && mouseX <= actionX + actionWidth
            && mouseY >= loadY
            && mouseY <= loadY + actionHeight;
         if (openHit) {
            sg.AutoBuyConfig.getInstance().openConfigDirectory();
            return true;
         }

         if (saveHit) {
            for (AutoBuyItem item : this.items) {
               sg.AutoBuyConfig.getInstance().updatePrice(item, true);
            }

            return true;
         } else if (loadHit) {
            sg.AutoBuyConfig.getInstance().loadPreset(true);
            return true;
         } else {
            return panelHit;
         }
      } else {
         return panelHit;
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
            arguments[2] = NOT_NULL_RENDER_METHOD;
            break;
         case 2:
            arguments[2] = NOT_NULL_BACKGROUND_METHOD;
      }

      throw new IllegalArgumentException(String.format(messageFormat, arguments));
   }
}
