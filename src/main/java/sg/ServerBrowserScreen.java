package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import java.io.ByteArrayInputStream;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class ServerBrowserScreen extends sg.MenuPageScreen {
   private static final long UNUSED_PING_REFRESH_INTERVAL_MILLIS = 45000L;
   private static final Map<ServerData, Long> pingStartedTimes = new WeakHashMap<>();
   private static final ExecutorService PING_EXECUTOR = Executors.newCachedThreadPool(pingTask -> {
      Thread pingThread = new Thread(pingTask, sg.ServerBrowserScreen.PING_THREAD_NAME);
      pingThread.setDaemon(true);
      return pingThread;
   });
   private static final float UNUSED_CONTENT_WIDTH = 360.0F;
   private static final float UNUSED_CONNECT_ROW_HEIGHT = 44.0F;
   private static final float UNUSED_SERVER_ROW_HEIGHT = 52.0F;
   private static final float UNUSED_CONNECT_START_Y = 226.0F;
   private static final float UNUSED_LIST_START_Y = 350.0F;
   private static final float UNUSED_SIDE_PADDING = 14.0F;
   private static final Map<ServerData, int[]> iconTexturesAndHashes = new WeakHashMap<>();
   private static ServerList sharedServerList;
   private final ServerStatusPinger statusPinger = new ServerStatusPinger();
   private final List<ServerData> filteredServers = new ArrayList<>();
   private ServerList serverList;
   private sg.UiEditBox addressInput;
   private int listY;
   private int rowHeight;
   private int visibleRowCapacity;
   private int selectedIndex = -1;
   private float animatedHighlightIndex;
   private float scrollbarOpacity;
   private long scrollbarLastShownMillis;
   private float scrollPosition;
   private long lastFrameMillis;
   private int connectRowHeight;
   private final sg.DeleteConfirmationControl rowDeleteOverlay;
   private float connectOpacity;
   private float saveHoverProgress;
   private final sg.UiMotion.Spring scrollSpring;
   private final sg.UiMotion.Spring highlightPositionSpring;
   private final sg.UiMotion.Spring highlightVisibilitySpring;
   private final sg.UiMotion.Spring scrollbarVisibilitySpring;
   private final sg.UiMotion.Spring connectOpacitySpring;
   private final sg.UiMotion.Spring saveHoverSpring;
   private final Map<String, sg.UiMotion.Spring> rowPositionSprings;
   private static final String SCREEN_TITLE = "Servers";
   private static final float INITIAL_HIGHLIGHT_ABSENT_INDEX = -1.0F;
   private static final String SECTION_LABEL = "МУЛЬТИПЛЕЕР";
   private static final String HEADING_LABEL = "Серверы";
   private static final float PROXY_CARD_WIDTH = 264.0F;
   private static final float PROXY_CARD_RIGHT_MARGIN = 42.0F;
   private static final float PROXY_CARD_TOP = 46.0F;
   private static final float PROXY_CARD_HEIGHT = 132.0F;
   private static final float SERVER_CONTENT_WIDTH = 360.0F;
   private static final float SERVER_ROW_HEIGHT = 52.0F;
   private static final float SERVER_LIST_Y = 350.0F;
   private static final float CONNECT_ROW_HEIGHT = 44.0F;
   private static final float SERVER_LIST_BOTTOM_MARGIN = 40.0F;
   private static final float ADDRESS_INPUT_LEFT_INSET = 14.0F;
   private static final float ADDRESS_INPUT_Y = 226.0F;
   private static final float ADDRESS_INPUT_RESERVED_PADDING = 14.0F;
   private static final String ADDRESS_INPUT_LABEL = "Address";
   private static final String ADDRESS_INPUT_HINT = "Адрес или поиск по списку";
   private static final float ADDRESS_INPUT_FONT_SIZE = 12.5F;
   private static final String INITIAL_CONNECT_BUTTON_LABEL = "Войти";
   private static final float CONNECT_BUTTON_WIDTH_FONT_SIZE = 12.5F;
   private static final float CONNECT_BUTTON_HORIZONTAL_PADDING = 28.0F;
   private static final float CONNECT_PANEL_Y = 226.0F;
   private static final String CONNECT_PANEL_LABEL = "ПОДКЛЮЧИТЬСЯ";
   private static final float CONNECT_HEADING_LEFT_INSET = 14.0F;
   private static final float CONNECT_HEADING_TOP_GAP = 18.0F;
   private static final float CONNECT_HEADING_FONT_SIZE = 9.5F;
   private static final int CONNECT_HEADING_COLOR = -6116424;
   private static final float CONNECT_PANEL_RADIUS = 14.0F;
   private static final float CONNECT_PANEL_FILL_OPACITY = 0.12F;
   private static final int CONNECT_PANEL_OUTLINE_COLOR = 318767103;
   private static final float CONNECT_SEPARATOR_LEFT_INSET = 14.0F;
   private static final float CONNECT_SEPARATOR_MIN_Y_OFFSET = 0.5F;
   private static final float CONNECT_SEPARATOR_SCALED_Y_OFFSET = 0.5F;
   private static final float CONNECT_SEPARATOR_WIDTH_INSET = 14.0F;
   private static final float CONNECT_SEPARATOR_MIN_THICKNESS = 0.5F;
   private static final float CONNECT_SEPARATOR_SCALED_THICKNESS = 0.5F;
   private static final int CONNECT_SEPARATOR_COLOR = 536870911;
   private static final float CONNECT_DISABLED_OPACITY = 0.3F;
   private static final float CONNECT_PRESSED_OPACITY = 0.45F;
   private static final float CONNECT_IDLE_OPACITY = 0.8F;
   private static final float CONNECT_SAVE_FONT_SIZE = 12.5F;
   private static final String CONNECT_BUTTON_LABEL = "Войти";
   private static final float CONNECT_TEXT_LEFT_INSET = 14.0F;
   private static final int CONNECT_BUTTON_TEXT_COLOR = -8210689;
   private static final float SAVE_HOVER_TARGET = 0.35F;
   private static final float SAVE_HOVER_VISIBILITY_EPSILON = 0.01F;
   private static final int SAVE_HOVER_COLOR = 536870911;
   private static final float SAVE_ICON_SIZE = 16.0F;
   private static final float SAVE_ICON_LEFT_INSET = 14.0F;
   private static final int SAVE_ICON_COLOR = -8210689;
   private static final float DISABLED_SAVE_ICON_OPACITY = 0.35F;
   private static final String SAVE_ADDRESS_LABEL = "Сохранить адрес";
   private static final float SAVE_TEXT_ICON_LEFT_INSET = 14.0F;
   private static final float SAVE_ICON_TEXT_GAP = 10.0F;
   private static final int SAVE_TEXT_COLOR = -8210689;
   private static final float DISABLED_SAVE_TEXT_OPACITY = 0.35F;
   private static final long SERVER_PING_REFRESH_MILLIS = 45000L;
   private static final long SERVER_PING_TIMEOUT_MILLIS = 12000L;
   private static final String CANNOT_CONNECT_TRANSLATION_KEY = "multiplayer.status.cannot_connect";
   private static final String DESCRIPTION_WHITESPACE_PATTERN = "\\s+";
   private static final String DESCRIPTION_WHITESPACE_REPLACEMENT = " ";
   private static final String ONLINE_LABEL = "В сети";
   private static final String UNREACHABLE_LABEL = "Не отвечает";
   private static final String INCOMPATIBLE_VERSION_LABEL = "Другая версия игры";
   private static final String PINGING_LABEL = "Проверяем…";
   private static final float FRAME_DELTA_MILLIS_SCALE = 1000.0F;
   private static final float MAX_FRAME_DELTA_SECONDS = 0.1F;
   private static final float SAVED_LIST_HEADING_LEFT_INSET = 14.0F;
   private static final float SAVED_LIST_HEADING_TOP_GAP = 18.0F;
   private static final float SAVED_LIST_HEADING_FONT_SIZE = 9.5F;
   private static final int SAVED_LIST_HEADING_COLOR = -6116424;
   private static final float SAVED_LIST_PANEL_RADIUS = 14.0F;
   private static final float SAVED_LIST_PANEL_FILL_OPACITY = 0.12F;
   private static final int SAVED_LIST_PANEL_OUTLINE_COLOR = 318767103;
   private static final String EMPTY_SAVED_LIST_LABEL = "Впиши адрес и нажми «Сохранить адрес»";
   private static final String EMPTY_SEARCH_RESULTS_LABEL = "Ничего не нашлось — нажми «Войти»";
   private static final float EMPTY_LIST_VERTICAL_FONT_EXTENT = 11.5F;
   private static final float EMPTY_LIST_FONT_SIZE = 11.5F;
   private static final int EMPTY_LIST_TEXT_COLOR = -3551014;
   private static final float SCROLL_SNAP_EPSILON = 0.05F;
   private static final float HIGHLIGHT_ABSENT_TARGET_INDEX = -1.0F;
   private static final float LIST_SCROLL_FADE_HEIGHT = 18.0F;
   private static final float LIST_CLIP_LEFT_EXTENSION = 20.0F;
   private static final float LIST_CLIP_RIGHT_EXTENSION = 20.0F;
   private static final float TOP_SCROLL_FADE_EPSILON = 0.5F;
   private static final float BOTTOM_SCROLL_FADE_EPSILON = 0.5F;
   private static final float HIGHLIGHT_SPRING_RESET_OPACITY = 0.05F;
   private static final float HIGHLIGHT_VISIBILITY_EPSILON = 0.01F;
   private static final float HIGHLIGHT_TOP_EDGE_EPSILON = 0.5F;
   private static final float HIGHLIGHT_TOP_CORNER_RADIUS = 14.0F;
   private static final float HIGHLIGHT_BOTTOM_EDGE_EPSILON = 0.5F;
   private static final float HIGHLIGHT_BOTTOM_CORNER_RADIUS = 14.0F;
   private static final int SELECTED_HIGHLIGHT_COLOR = 646100735;
   private static final int HOVERED_HIGHLIGHT_COLOR = 352321535;
   private static final float SERVER_ICON_SIZE = 34.0F;
   private static final float SERVER_ICON_LEFT_INSET = 14.0F;
   private static final float SERVER_ICON_RADIUS_RATIO = 0.26F;
   private static final int SUCCESSFUL_SERVER_ICON_FILL = -13668526;
   private static final int FAILED_SERVER_ICON_FILL = -11914184;
   private static final int PENDING_SERVER_ICON_FILL = -12959152;
   private static final String MISSING_ICON_GLYPH = "?";
   private static final float MISSING_ICON_FONT_SIZE = 14.0F;
   private static final int MISSING_ICON_TEXT_COLOR = -419430401;
   private static final float SERVER_ICON_TEXT_GAP = 12.0F;
   private static final float SERVER_STATUS_RESERVED_WIDTH = 84.0F;
   private static final float SERVER_NAME_FONT_SIZE = 12.5F;
   private static final float SERVER_DESCRIPTION_FONT_SIZE = 10.5F;
   private static final float SERVER_TEXT_BLOCK_LINE_GAP = 5.0F;
   private static final float SERVER_NAME_ELLIPSIS_FONT_SIZE = 12.5F;
   private static final int SERVER_NAME_COLOR = -788742;
   private static final int FAILED_SERVER_DESCRIPTION_COLOR = -38559;
   private static final int SERVER_DESCRIPTION_COLOR = -3551014;
   private static final float SERVER_DESCRIPTION_ELLIPSIS_FONT_SIZE = 10.5F;
   private static final float SERVER_DESCRIPTION_TOP_GAP = 5.0F;
   private static final float FAILED_DESCRIPTION_OPACITY = 0.85F;
   private static final float SERVER_STATUS_RIGHT_INSET = 16.0F;
   private static final float PING_STATUS_VISIBILITY_EPSILON = 0.01F;
   private static final float PING_FONT_SIZE = 11.0F;
   private static final long PING_LOW_THRESHOLD_MILLIS = 80L;
   private static final int LOW_PING_ICON_COLOR = -13577896;
   private static final long PING_MEDIUM_THRESHOLD_MILLIS = 200L;
   private static final int HIGH_PING_ICON_COLOR = -47814;
   private static final float ONLINE_COUNT_FONT_SIZE = 9.5F;
   private static final float PING_ICON_SIZE = 13.0F;
   private static final int PING_TEXT_COLOR = -3551014;
   private static final float PING_ICON_TEXT_GAP = 5.0F;
   private static final float ONLINE_COUNT_TOP_GAP = 5.0F;
   private static final int ONLINE_COUNT_COLOR = -6116424;
   private static final float PING_DOTS_VISIBILITY_EPSILON = 0.01F;
   private static final long PING_SPINNER_PERIOD_MILLIS = 1200L;
   private static final float PING_SPINNER_PERIOD_SCALE = 1200.0F;
   private static final float PING_DOT_SIZE = 5.0F;
   private static final float PING_DOT_MIN_OPACITY = 0.35F;
   private static final float PING_DOT_PULSE_RANGE = 0.65F;
   private static final float PING_DOT_SINE_MIDPOINT = 0.5F;
   private static final float PING_DOT_SINE_AMPLITUDE = 0.5F;
   private static final float PING_DOT_PHASE_STAGGER = 0.18F;
   private static final double PING_DOT_ANGLE_PI = Math.PI;
   private static final double PING_DOT_ANGLE_MULTIPLIER = 2.0;
   private static final float PING_DOT_GAP = 4.0F;
   private static final int PING_DOT_FIRST_COLOR = -6642768;
   private static final int PING_DOT_SECOND_COLOR = -6642768;
   private static final float SERVER_SEPARATOR_Y_OFFSET = 0.5F;
   private static final float SERVER_SEPARATOR_MIN_THICKNESS = 0.5F;
   private static final float SERVER_SEPARATOR_SCALED_THICKNESS = 0.5F;
   private static final int SERVER_SEPARATOR_COLOR = 536870911;
   private static final float DELETE_OVERLAY_RIGHT_INSET = 12.0F;
   private static final long SCROLLBAR_HIDE_DELAY_MILLIS = 700L;
   private static final float SCROLLBAR_VISIBILITY_EPSILON = 0.01F;
   private static final float SCROLLBAR_VERTICAL_INSETS = 20.0F;
   private static final float SCROLLBAR_MIN_THUMB_HEIGHT = 22.0F;
   private static final float SCROLLBAR_MAX_THUMB_TRACK_RATIO = 0.45F;
   private static final float SCROLLBAR_WIDTH = 3.0F;
   private static final float SCROLLBAR_RIGHT_GAP = 6.0F;
   private static final float SCROLLBAR_TOP_INSET = 10.0F;
   private static final int SCROLLBAR_COLOR = 1946157055;
   private static final float CONNECT_PANEL_CLICK_Y = 226.0F;
   private static final String PING_THREAD_NAME = "Britva Server Pinger";

   @Override
   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if (key == 264) {
         this.selectServerIndex(this.selectedIndex + 1);
         return true;
      } else if (key == 265) {
         this.selectServerIndex(this.selectedIndex - 1);
         return true;
      } else if (key == 257 || key == 335) {
         this.connectSelectedOrAddress();
         return true;
      } else if (key == 83 && (modifiers & 2) != 0) {
         this.saveAddress();
         return true;
      } else if (key == 261 && this.selectedIndex >= 0 && this.selectedIndex < this.filteredServers.size()) {
         this.serverList.remove(this.filteredServers.get(this.selectedIndex));
         this.serverList.save();
         return true;
      } else {
         return super.keyPressed(key, scanCode, modifiers);
      }
   }

   @Override
   protected void buildContent() {
      this.selectUserProxyConfig();
      int proxyCardWidth = this.scaledPixels(PROXY_CARD_WIDTH);
      this.addRenderableWidget(
         new sg.ProxyStatusCard(
            this,
            this.width - this.scaledPixels(PROXY_CARD_RIGHT_MARGIN) - proxyCardWidth,
            this.scaledPixels(PROXY_CARD_TOP),
            proxyCardWidth,
            this.scaledPixels(PROXY_CARD_HEIGHT),
            1
         )
      );
      if (sharedServerList == null) {
         sharedServerList = new ServerList(this.minecraft);
         sharedServerList.load();
      }

      this.serverList = sharedServerList;
      this.contentWidth = this.scaledPixels(SERVER_CONTENT_WIDTH);
      this.rowHeight = this.scaledPixels(SERVER_ROW_HEIGHT);
      this.listY = this.scaledPixels(SERVER_LIST_Y);
      this.connectRowHeight = this.scaledPixels(CONNECT_ROW_HEIGHT);
      int bottomInset = this.scaledPixels(SERVER_LIST_BOTTOM_MARGIN);
      this.visibleRowCapacity = Math.max(1, (this.height - this.listY - bottomInset) / this.rowHeight);
      this.addressInput = new sg.UiEditBox(
            this.contentX + this.scaledPixels(ADDRESS_INPUT_LEFT_INSET),
            this.scaledPixels(ADDRESS_INPUT_Y),
            (int)(this.contentWidth - this.scaledPixels(ADDRESS_INPUT_RESERVED_PADDING) - this.connectButtonWidth()),
            this.connectRowHeight,
            Component.literal(ADDRESS_INPUT_LABEL),
            sg.UiIcon.SEARCH
         )
         .placeholder(ADDRESS_INPUT_HINT)
         .backgroundless()
         .textSize(ADDRESS_INPUT_FONT_SIZE * this.scale);
      this.addressInput.setMaxLength(256);
      this.addressInput.setResponder(inputText -> {
         this.scrollOffset = 0;
         this.selectedIndex = -1;
      });
      this.addRenderableWidget(this.addressInput);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
      this.scrollByRows((double)verticalScroll, this.filteredServers.size() * this.rowHeight, this.visibleRowCapacity * this.rowHeight, this.rowHeight);
      this.scrollbarLastShownMillis = Util.getMillis();
      return true;
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         int deleteClickResult = this.rowDeleteOverlay.click(mouseX, mouseY);
         if (deleteClickResult == 2) {
            for (int savedServerIndex = 0; savedServerIndex < this.serverList.size(); savedServerIndex++) {
               if (serverKey(this.serverList.get(savedServerIndex)).equals(this.rowDeleteOverlay.displayedItemId())) {
                  this.serverList.remove(this.serverList.get(savedServerIndex));
                  this.serverList.save();
                  break;
               }
            }

            return true;
         }

         if (deleteClickResult == 1) {
            return true;
         }

         float connectPanelY = this.scaledPixels(CONNECT_PANEL_CLICK_Y);
         float connectWidth = this.connectButtonWidth();
         if (this.hitTest(
            mouseX,
            mouseY,
            this.contentX + this.contentWidth - connectWidth,
            connectPanelY,
            connectWidth,
            this.connectRowHeight
         )) {
            this.connectSelectedOrAddress();
            return true;
         }

         if (this.hitTest(mouseX, mouseY, this.contentX, connectPanelY + this.connectRowHeight, this.contentWidth, this.connectRowHeight)) {
            this.saveAddress();
            return true;
         }
      }

      if (super.mouseClicked(mouseX, mouseY, button)) {
         return true;
      }

      int integerMouseX = (int)mouseX;
      int integerMouseY = (int)mouseY;
      int clickedServerIndex = this.hoveredServerIndex(integerMouseX, integerMouseY);
      if (clickedServerIndex < 0) {
         return false;
      }

      this.connectToServer(this.filteredServers.get(clickedServerIndex));
      return true;
   }

   private void refreshFilteredServers() {
      this.filteredServers.clear();
      String normalizedQuery = this.addressInput == null ? "" : this.addressInput.getValue().trim().toLowerCase(Locale.ROOT);

      for (int serverIndex = 0; serverIndex < this.serverList.size(); serverIndex++) {
         ServerData server = this.serverList.get(serverIndex);
         this.updateServerPing(server);
         if (normalizedQuery.isEmpty()
            || server.name.toLowerCase(Locale.ROOT).contains(normalizedQuery)
            || server.ip.toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
            this.filteredServers.add(server);
         }
      }

      if (this.selectedIndex >= this.filteredServers.size()) {
         this.selectedIndex = this.filteredServers.size() - 1;
      }
   }

   private int hoveredServerIndex(int mouseX, int mouseY) {
      if (mouseX >= this.contentX && mouseX < this.contentX + this.contentWidth && mouseY >= this.listY) {
         int viewportRowIndex = (mouseY - this.listY) / this.rowHeight;
         if (viewportRowIndex >= this.visibleRowCount()) {
            return -1;
         }

         int serverIndex = (int)(((float)mouseY - this.listY + this.scrollPosition) / this.rowHeight);
         return serverIndex < this.filteredServers.size() ? serverIndex : -1;
      } else {
         return -1;
      }
   }

   private int visibleRowCount() {
      return Math.min(this.visibleRowCapacity, Math.max(1, this.filteredServers.size()));
   }

   private static int iconTexture(ServerData server) {
      byte[] iconBytes = server.getIconBytes();
      int[] cachedTextureAndHash = iconTexturesAndHashes.get(server);
      if (iconBytes == null) {
         if (cachedTextureAndHash != null) {
            if (cachedTextureAndHash[0] > 0) {
               TextureUtil.releaseTextureId(cachedTextureAndHash[0]);
            }

            iconTexturesAndHashes.remove(server);
         }

         return 0;
      } else {
         int iconHash = Arrays.hashCode(iconBytes);
         if (cachedTextureAndHash != null && cachedTextureAndHash[1] == iconHash) {
            return cachedTextureAndHash[0];
         }

         if (cachedTextureAndHash != null && cachedTextureAndHash[0] > 0) {
            TextureUtil.releaseTextureId(cachedTextureAndHash[0]);
         }

         try (NativeImage iconImage = NativeImage.read(new ByteArrayInputStream(iconBytes))) {
            int textureId = TextureUtil.generateTextureId();
            TextureUtil.prepareImage(textureId, 0, iconImage.getWidth(), iconImage.getHeight());
            iconImage.upload(0, 0, 0, false);
            GlStateManager._bindTexture(0);
            iconTexturesAndHashes.put(server, new int[]{textureId, iconHash});
            return textureId;
         } catch (Exception iconFailure) {
            iconTexturesAndHashes.put(server, new int[]{0, iconHash});
            return 0;
         }
      }
   }

   private void updateServerPing(ServerData server) {
      long nowMillis = Util.getMillis();
      Long pingStartedMillis = pingStartedTimes.get(server);
      if (server.state() != ServerData.State.INITIAL
         && server.state() != ServerData.State.PINGING
         && pingStartedMillis != null
         && nowMillis - pingStartedMillis > SERVER_PING_REFRESH_MILLIS) {
         server.setState(ServerData.State.INITIAL);
      }

      if (server.state() == ServerData.State.PINGING
         && pingStartedMillis != null
         && nowMillis - pingStartedMillis > SERVER_PING_TIMEOUT_MILLIS
         && !isUnreachable(server)) {
         server.setState(ServerData.State.UNREACHABLE);
      }

      if (server.state() == ServerData.State.INITIAL) {
         pingStartedTimes.put(server, nowMillis);
         server.setState(ServerData.State.PINGING);
         PING_EXECUTOR.submit(
            () -> {
               try {
                  this.statusPinger
                     .pingServer(
                        server,
                        () -> this.minecraft.execute(() -> this.serverList.save()),
                        () -> server.setState(
                           server.protocol == SharedConstants.getCurrentVersion().getProtocolVersion()
                              ? ServerData.State.SUCCESSFUL
                              : ServerData.State.INCOMPATIBLE
                        )
                     );
               } catch (UnknownHostException unknownHostFailure) {
                  server.setState(ServerData.State.UNREACHABLE);
               } catch (Exception pingFailure) {
                  server.setState(ServerData.State.UNREACHABLE);
               }
            }
         );
      }
   }

   @Override
   protected String section() {
      return SECTION_LABEL;
   }

   private static String serverKey(ServerData server) {
      return server.ip + "|" + server.name;
   }

   private void connectToServer(ServerData server) {
      ConnectScreen.startConnecting(this, this.minecraft, ServerAddress.parseString(server.ip), server, false, null);
   }

   private boolean canSaveAddress() {
      String address = this.addressInput == null ? "" : this.addressInput.getValue().trim();
      return ServerAddress.isValidAddress(address) && this.serverList.get(address) == null;
   }

   private void drawConnectPanel(int mouseX, int mouseY, float deltaSeconds, boolean leftButtonDown) {
      float reveal = this.revealProgress(3);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(reveal));
      float panelX = this.contentX + this.contentXOffset(reveal);
      float panelY = this.scaledPixels(CONNECT_PANEL_Y);
      float rowHeight = this.connectRowHeight;
      sg.UiRenderer.drawText(
         CONNECT_PANEL_LABEL,
         panelX + CONNECT_HEADING_LEFT_INSET * this.scale,
         panelY - CONNECT_HEADING_TOP_GAP * this.scale,
         CONNECT_HEADING_FONT_SIZE * this.scale,
         sg.UiStyleMath.scaleAlpha(CONNECT_HEADING_COLOR, reveal)
      );
      float cornerRadius = CONNECT_PANEL_RADIUS * this.scale;
      sg.UiRenderer.drawPanel(
         panelX,
         panelY,
         this.contentWidth,
         rowHeight * 2.0F,
         sg.CornerRadii.all(cornerRadius),
         reveal,
         CONNECT_PANEL_FILL_OPACITY,
         CONNECT_PANEL_OUTLINE_COLOR
      );
      sg.UiRenderer.drawRoundedRect(
         panelX + CONNECT_SEPARATOR_LEFT_INSET * this.scale,
         panelY + rowHeight - Math.max(CONNECT_SEPARATOR_MIN_Y_OFFSET, this.scale * CONNECT_SEPARATOR_SCALED_Y_OFFSET),
         this.contentWidth - CONNECT_SEPARATOR_WIDTH_INSET * this.scale,
         Math.max(CONNECT_SEPARATOR_MIN_THICKNESS, this.scale * CONNECT_SEPARATOR_SCALED_THICKNESS),
         sg.CornerRadii.zero(),
         sg.UiStyleMath.scaleAlpha(CONNECT_SEPARATOR_COLOR, reveal)
      );
      float connectWidth = this.connectButtonWidth();
      boolean connectAvailable = this.canConnect();
      boolean connectHovered = this.hitTest(
         mouseX,
         mouseY,
         this.contentX + this.contentWidth - connectWidth,
         panelY,
         connectWidth,
         rowHeight
      );
      this.connectOpacity = this.connectOpacitySpring.update(!connectAvailable ? CONNECT_DISABLED_OPACITY : (connectHovered ? (leftButtonDown ? CONNECT_PRESSED_OPACITY : 1.0F) : CONNECT_IDLE_OPACITY));
      float fontSize = CONNECT_SAVE_FONT_SIZE * this.scale;
      sg.UiRenderer.drawText(
         CONNECT_BUTTON_LABEL,
         panelX + this.contentWidth - connectWidth + CONNECT_TEXT_LEFT_INSET * this.scale,
         panelY + (rowHeight - fontSize) / 2.0F,
         fontSize,
         sg.UiStyleMath.scaleAlpha(CONNECT_BUTTON_TEXT_COLOR, reveal * this.connectOpacity)
      );
      float saveRowY = panelY + rowHeight;
      boolean saveAvailable = this.canSaveAddress();
      boolean saveHovered = saveAvailable
         && this.hitTest(mouseX, mouseY, this.contentX, saveRowY, this.contentWidth, rowHeight);
      this.saveHoverProgress = this.saveHoverSpring.update(saveHovered ? (leftButtonDown ? 1.0F : SAVE_HOVER_TARGET) : 0.0F);
      if (this.saveHoverProgress > SAVE_HOVER_VISIBILITY_EPSILON) {
         sg.UiRenderer.drawRoundedRect(
            panelX,
            saveRowY,
            this.contentWidth,
            rowHeight,
            sg.CornerRadii.of(cornerRadius, 0.0F, cornerRadius, 0.0F),
            sg.UiStyleMath.scaleAlpha(SAVE_HOVER_COLOR, reveal * this.saveHoverProgress)
         );
      }

      float saveIconSize = SAVE_ICON_SIZE * this.scale;
      sg.UiIcon.PIN
         .drawGlyph(
            panelX + SAVE_ICON_LEFT_INSET * this.scale,
            saveRowY + (rowHeight - saveIconSize) / 2.0F,
            saveIconSize,
            sg.UiStyleMath.scaleAlpha(SAVE_ICON_COLOR, reveal * (saveAvailable ? 1.0F : DISABLED_SAVE_ICON_OPACITY))
         );
      sg.UiRenderer.drawText(
         SAVE_ADDRESS_LABEL,
         panelX + SAVE_TEXT_ICON_LEFT_INSET * this.scale + saveIconSize + SAVE_ICON_TEXT_GAP * this.scale,
         saveRowY + (rowHeight - fontSize) / 2.0F,
         fontSize,
         sg.UiStyleMath.scaleAlpha(SAVE_TEXT_COLOR, reveal * (saveAvailable ? 1.0F : DISABLED_SAVE_TEXT_OPACITY))
      );
   }

   private void saveAddress() {
      String address = this.addressInput.getValue().trim();
      if (ServerAddress.isValidAddress(address) && this.serverList.get(address) == null) {
         this.serverList.add(new ServerData(address, address, ServerData.Type.OTHER), false);
         this.serverList.save();
         this.addressInput.setValue("");
      }
   }

   @Override
   public void removed() {
      this.statusPinger.removeAll();

      for (int serverIndex = 0; serverIndex < this.serverList.size(); serverIndex++) {
         ServerData server = this.serverList.get(serverIndex);
         if (server.state() == ServerData.State.PINGING && !isUnreachable(server)) {
            server.setState(ServerData.State.INITIAL);
         }
      }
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

   private float connectButtonWidth() {
      return sg.UiRenderer.textWidth(INITIAL_CONNECT_BUTTON_LABEL, CONNECT_BUTTON_WIDTH_FONT_SIZE * this.scale) + CONNECT_BUTTON_HORIZONTAL_PADDING * this.scale;
   }

   @Override
   protected void drawContent(int mouseX, int mouseY) {
      this.refreshFilteredServers();
      long nowMillis = Util.getMillis();
      float deltaSeconds = this.lastFrameMillis == 0L ? 0.0F : Mth.clamp((float)(nowMillis - this.lastFrameMillis) / FRAME_DELTA_MILLIS_SCALE, 0.0F, MAX_FRAME_DELTA_SECONDS);
      this.lastFrameMillis = nowMillis;
      boolean leftButtonDown = GLFW.glfwGetMouseButton(this.minecraft.getWindow().getWindow(), 0) == 1;
      this.drawConnectPanel(mouseX, mouseY, deltaSeconds, leftButtonDown);
      float listReveal = this.revealProgress(4);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(listReveal));
      float panelX = this.contentX + this.contentXOffset(listReveal);
      sg.UiRenderer.drawText(
         "СОХРАНЁННЫЕ  ·  " + this.serverList.size(),
         panelX + SAVED_LIST_HEADING_LEFT_INSET * this.scale,
         this.listY - SAVED_LIST_HEADING_TOP_GAP * this.scale,
         SAVED_LIST_HEADING_FONT_SIZE * this.scale,
         sg.UiStyleMath.scaleAlpha(SAVED_LIST_HEADING_COLOR, listReveal)
      );
      int visibleRows = this.visibleRowCount();
      float viewportHeight = visibleRows * this.rowHeight;
      sg.UiRenderer.drawPanel(
         panelX,
         this.listY,
         this.contentWidth,
         viewportHeight,
         sg.CornerRadii.all(SAVED_LIST_PANEL_RADIUS * this.scale),
         listReveal,
         SAVED_LIST_PANEL_FILL_OPACITY,
         SAVED_LIST_PANEL_OUTLINE_COLOR
      );
      if (this.filteredServers.isEmpty()) {
         String emptyLabel = this.serverList.size() == 0 ? EMPTY_SAVED_LIST_LABEL : EMPTY_SEARCH_RESULTS_LABEL;
         sg.UiRenderer.drawCenteredText(
            emptyLabel,
            panelX + this.contentWidth / 2.0F,
            this.listY + (this.rowHeight - EMPTY_LIST_VERTICAL_FONT_EXTENT * this.scale) / 2.0F,
            EMPTY_LIST_FONT_SIZE * this.scale,
            sg.UiStyleMath.scaleAlpha(EMPTY_LIST_TEXT_COLOR, listReveal)
         );
      } else {
         this.scrollPosition = this.scrollSpring.update(this.scrollOffset);
         if (Math.abs(this.scrollOffset - this.scrollPosition) < SCROLL_SNAP_EPSILON) {
            this.scrollPosition = this.scrollOffset;
         }

         int firstVisibleIndex = (int)(this.scrollPosition / this.rowHeight);
         int hoveredIndex = this.hoveredServerIndex(mouseX, mouseY);
         String deleteItemKey = this.rowDeleteOverlay
            .updateHoveredItem(hoveredIndex >= 0 ? serverKey(this.filteredServers.get(hoveredIndex)) : null);
         int highlightedIndex = hoveredIndex >= 0 ? hoveredIndex : this.selectedIndex;
         float highlightTargetIndex = highlightedIndex < 0 ? HIGHLIGHT_ABSENT_TARGET_INDEX : highlightedIndex;
         float edgeFadeDistance = LIST_SCROLL_FADE_HEIGHT * this.scale;
         sg.UiRenderer.setClip(
            this.graphics,
            panelX - this.scaledPixels(LIST_CLIP_LEFT_EXTENSION),
            this.listY,
            panelX + this.contentWidth + this.scaledPixels(LIST_CLIP_RIGHT_EXTENSION),
            this.listY + viewportHeight,
            this.scrollPosition > TOP_SCROLL_FADE_EPSILON ? edgeFadeDistance : 0.0F,
            this.scrollPosition < (this.filteredServers.size() - visibleRows) * this.rowHeight - BOTTOM_SCROLL_FADE_EPSILON ? edgeFadeDistance : 0.0F
         );
         boolean highlightVisible = !(highlightTargetIndex < 0.0F)
            && !(highlightTargetIndex * this.rowHeight + this.rowHeight < this.scrollPosition)
            && !(highlightTargetIndex * this.rowHeight > this.scrollPosition + viewportHeight);
         float highlightVisibility = Mth.clamp(this.highlightVisibilitySpring.update(highlightVisible ? 1.0F : 0.0F), 0.0F, 1.0F);
         if (highlightVisible) {
            this.animatedHighlightIndex = !(this.animatedHighlightIndex < 0.0F) && !(highlightVisibility < HIGHLIGHT_SPRING_RESET_OPACITY)
               ? this.highlightPositionSpring.update(highlightTargetIndex)
               : this.highlightPositionSpring.resetAndGet(highlightTargetIndex);
         }

         if (highlightVisibility > HIGHLIGHT_VISIBILITY_EPSILON && this.animatedHighlightIndex >= 0.0F) {
            float highlightY = this.listY + this.animatedHighlightIndex * this.rowHeight - this.scrollPosition;
            float topRadius = highlightY < this.listY + HIGHLIGHT_TOP_EDGE_EPSILON ? HIGHLIGHT_TOP_CORNER_RADIUS * this.scale : 0.0F;
            float bottomRadius = highlightY + this.rowHeight > this.listY + viewportHeight - HIGHLIGHT_BOTTOM_EDGE_EPSILON ? HIGHLIGHT_BOTTOM_CORNER_RADIUS * this.scale : 0.0F;
            int highlightColor = hoveredIndex < 0 ? SELECTED_HIGHLIGHT_COLOR : HOVERED_HIGHLIGHT_COLOR;
            sg.UiRenderer.drawRoundedRect(
               panelX,
               highlightY,
               this.contentWidth,
               this.rowHeight,
               sg.CornerRadii.of(
                  bottomRadius, topRadius, bottomRadius, topRadius
               ),
               sg.UiStyleMath.scaleAlpha(highlightColor, listReveal * highlightVisibility)
            );
         }

         for (int visibleRowOffset = 0; visibleRowOffset <= visibleRows; visibleRowOffset++) {
            int serverIndex = firstVisibleIndex + visibleRowOffset;
            if (serverIndex >= this.filteredServers.size()) {
               break;
            }

            ServerData server = this.filteredServers.get(serverIndex);
            float rowReveal = this.revealProgress(5 + Math.min(visibleRowOffset, 8)) * listReveal;
            sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(rowReveal));
            float rowX = this.contentX + this.contentXOffset(rowReveal);
            float animatedRowIndex = this.rowPositionSprings
               .computeIfAbsent(
                  serverKey(server),
                  serverIdentityKey -> new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE, serverIndex)
               )
               .update(serverIndex);
            float rowY = this.listY + animatedRowIndex * this.rowHeight - this.scrollPosition;
            boolean online = server.state() == ServerData.State.SUCCESSFUL;
            boolean failedOrIncompatible = isUnreachable(server)
               || server.state() == ServerData.State.INCOMPATIBLE;
            float iconSize = SERVER_ICON_SIZE * this.scale;
            float iconX = rowX + SERVER_ICON_LEFT_INSET * this.scale;
            float iconY = rowY + (this.rowHeight - iconSize) / 2.0F;
            float iconRadius = iconSize * SERVER_ICON_RADIUS_RATIO;
            int iconTextureId = iconTexture(server);
            if (iconTextureId > 0) {
               sg.UiRenderer.drawImage(
                  iconTextureId,
                  iconX,
                  iconY,
                  iconSize,
                  iconSize,
                  sg.CornerRadii.all(iconRadius),
                  rowReveal,
                  1.0F
               );
            } else {
               int fallbackIconColor = online ? SUCCESSFUL_SERVER_ICON_FILL : (failedOrIncompatible ? FAILED_SERVER_ICON_FILL : PENDING_SERVER_ICON_FILL);
               sg.UiRenderer.drawRoundedRect(
                  iconX,
                  iconY,
                  iconSize,
                  iconSize,
                  sg.CornerRadii.all(iconRadius),
                  sg.UiStyleMath.scaleAlpha(fallbackIconColor, rowReveal)
               );
               String fallbackGlyph = server.name.isEmpty()
                  ? MISSING_ICON_GLYPH
                  : server.name.substring(0, 1).toUpperCase(Locale.ROOT);
               float fallbackFontSize = MISSING_ICON_FONT_SIZE * this.scale;
               sg.UiRenderer.drawCenteredText(
                  fallbackGlyph,
                  iconX + iconSize / 2.0F,
                  iconY + (iconSize - fallbackFontSize) / 2.0F,
                  fallbackFontSize,
                  sg.UiStyleMath.scaleAlpha(MISSING_ICON_TEXT_COLOR, rowReveal)
               );
            }

            float textX = iconX + iconSize + SERVER_ICON_TEXT_GAP * this.scale;
            float textWidth = this.contentWidth - (textX - rowX) - SERVER_STATUS_RESERVED_WIDTH * this.scale;
            float nameFontSize = SERVER_NAME_FONT_SIZE * this.scale;
            float descriptionFontSize = SERVER_DESCRIPTION_FONT_SIZE * this.scale;
            float textY = rowY
               + (this.rowHeight - nameFontSize - descriptionFontSize - SERVER_TEXT_BLOCK_LINE_GAP * this.scale) / 2.0F;
            sg.UiRenderer.drawText(
               this.ellipsize(server.name, SERVER_NAME_ELLIPSIS_FONT_SIZE, textWidth),
               textX,
               textY,
               nameFontSize,
               sg.UiStyleMath.scaleAlpha(SERVER_NAME_COLOR, rowReveal)
            );
            int descriptionColor = failedOrIncompatible ? FAILED_SERVER_DESCRIPTION_COLOR : SERVER_DESCRIPTION_COLOR;
            sg.UiRenderer.drawText(
               this.ellipsize(serverDescription(server), SERVER_DESCRIPTION_ELLIPSIS_FONT_SIZE, textWidth),
               textX,
               textY + nameFontSize + SERVER_DESCRIPTION_TOP_GAP * this.scale,
               descriptionFontSize,
               sg.UiStyleMath.scaleAlpha(descriptionColor, rowReveal * (failedOrIncompatible ? FAILED_DESCRIPTION_OPACITY : 1.0F))
            );
            float statusRightX = rowX + this.contentWidth - SERVER_STATUS_RIGHT_INSET * this.scale;
            float statusVisibility = 1.0F - this.rowDeleteOverlay.visibilityForItem(serverKey(server));
            if (online && statusVisibility > PING_STATUS_VISIBILITY_EPSILON) {
               String pingLabel = server.ping + " мс";
               float pingFontSize = PING_FONT_SIZE * this.scale;
               int pingColor = server.ping < PING_LOW_THRESHOLD_MILLIS ? LOW_PING_ICON_COLOR : (server.ping < PING_MEDIUM_THRESHOLD_MILLIS ? -10742 : HIGH_PING_ICON_COLOR);
               String playersLabel = server.players == null
                  ? ""
                  : server.players.online() + " онлайн";
               float playersFontSize = ONLINE_COUNT_FONT_SIZE * this.scale;
               float pingY = playersLabel.isEmpty()
                  ? rowY + (this.rowHeight - pingFontSize) / 2.0F
                  : textY;
               float pingTextWidth = sg.UiRenderer.textWidth(pingLabel, pingFontSize);
               float wifiIconSize = PING_ICON_SIZE * this.scale;
               sg.UiRenderer.drawText(
                  pingLabel,
                  statusRightX - pingTextWidth,
                  pingY,
                  pingFontSize,
                  sg.UiStyleMath.scaleAlpha(PING_TEXT_COLOR, rowReveal * statusVisibility)
               );
               sg.UiIcon.WIFI
                  .drawGlyph(
                     statusRightX - pingTextWidth - wifiIconSize - PING_ICON_TEXT_GAP * this.scale,
                     pingY + (pingFontSize - wifiIconSize) / 2.0F,
                     wifiIconSize,
                     sg.UiStyleMath.scaleAlpha(pingColor, rowReveal * statusVisibility)
                  );
               if (!playersLabel.isEmpty()) {
                  sg.UiRenderer.drawText(
                     playersLabel,
                     statusRightX - sg.UiRenderer.textWidth(playersLabel, playersFontSize),
                     textY + nameFontSize + ONLINE_COUNT_TOP_GAP * this.scale,
                     playersFontSize,
                     sg.UiStyleMath.scaleAlpha(ONLINE_COUNT_COLOR, rowReveal * statusVisibility)
                  );
               }
            } else if (!online && !failedOrIncompatible && statusVisibility > PING_DOTS_VISIBILITY_EPSILON) {
               float pingAnimationPhase = (float)(Util.getMillis() % PING_SPINNER_PERIOD_MILLIS) / PING_SPINNER_PERIOD_SCALE;
               float dotSize = PING_DOT_SIZE * this.scale;

               for (int dotIndex = 0; dotIndex < 3; dotIndex++) {
                  float dotAlpha = PING_DOT_MIN_OPACITY
                     + PING_DOT_PULSE_RANGE * (PING_DOT_SINE_MIDPOINT + PING_DOT_SINE_AMPLITUDE * (float)Math.sin((pingAnimationPhase - dotIndex * PING_DOT_PHASE_STAGGER) * PING_DOT_ANGLE_PI * PING_DOT_ANGLE_MULTIPLIER));
                  float dotX = statusRightX
                     - dotSize
                     - dotIndex * (dotSize + PING_DOT_GAP * this.scale);
                  sg.UiRenderer.drawEllipse(
                     dotX,
                     rowY + (this.rowHeight - dotSize) / 2.0F,
                     dotSize,
                     dotSize,
                     sg.UiStyleMath.scaleAlpha(PING_DOT_FIRST_COLOR, rowReveal * statusVisibility * dotAlpha),
                     sg.UiStyleMath.scaleAlpha(PING_DOT_SECOND_COLOR, rowReveal * statusVisibility * dotAlpha),
                     0.0F
                  );
               }
            }

            sg.UiRenderer.setImageBlur(0.0F);
            if (serverIndex < this.filteredServers.size() - 1) {
               sg.UiRenderer.drawRoundedRect(
                  textX,
                  rowY + this.rowHeight - SERVER_SEPARATOR_Y_OFFSET,
                  rowX + this.contentWidth - textX,
                  Math.max(SERVER_SEPARATOR_MIN_THICKNESS, this.scale * SERVER_SEPARATOR_SCALED_THICKNESS),
                  sg.CornerRadii.zero(),
                  sg.UiStyleMath.scaleAlpha(SERVER_SEPARATOR_COLOR, rowReveal)
               );
            }
         }

         int deleteItemIndex = -1;

         for (int lookupIndex = 0; lookupIndex < this.filteredServers.size(); lookupIndex++) {
            if (serverKey(this.filteredServers.get(lookupIndex)).equals(deleteItemKey)) {
               deleteItemIndex = lookupIndex;
               break;
            }
         }

         if (deleteItemIndex >= 0) {
            this.rowDeleteOverlay
               .render(
                  panelX + this.contentWidth - DELETE_OVERLAY_RIGHT_INSET * this.scale,
                  this.listY + deleteItemIndex * this.rowHeight - this.scrollPosition,
                  this.rowHeight,
                  listReveal,
                  mouseX,
                  mouseY
               );
         }

         sg.UiRenderer.clearClip(this.graphics);
         int serverCount = this.filteredServers.size();
         if (serverCount > visibleRows) {
            boolean listHovered = mouseX >= this.contentX
               && mouseX < this.contentX + this.contentWidth
               && mouseY >= this.listY
               && mouseY < this.listY + viewportHeight;
            float scrollbarVisibilityTarget = !listHovered && Util.getMillis() - this.scrollbarLastShownMillis >= SCROLLBAR_HIDE_DELAY_MILLIS ? 0.0F : 1.0F;
            this.scrollbarOpacity = this.scrollbarVisibilitySpring.update(scrollbarVisibilityTarget);
            if (this.scrollbarOpacity > SCROLLBAR_VISIBILITY_EPSILON) {
               float trackHeight = viewportHeight - SCROLLBAR_VERTICAL_INSETS * this.scale;
               float thumbHeight = Math.max(
                  SCROLLBAR_MIN_THUMB_HEIGHT * this.scale,
                  Math.min(trackHeight * SCROLLBAR_MAX_THUMB_TRACK_RATIO, trackHeight * visibleRows / serverCount)
               );
               float thumbOffset = (trackHeight - thumbHeight)
                  * Mth.clamp(this.scrollPosition / Math.max(1, (serverCount - visibleRows) * this.rowHeight), 0.0F, 1.0F);
               float thumbWidth = SCROLLBAR_WIDTH * this.scale;
               sg.UiRenderer.drawRoundedRect(
                  panelX + this.contentWidth + SCROLLBAR_RIGHT_GAP * this.scale,
                  this.listY + SCROLLBAR_TOP_INSET * this.scale + thumbOffset,
                  thumbWidth,
                  thumbHeight,
                  sg.CornerRadii.all(thumbWidth / 2.0F),
                  sg.UiStyleMath.scaleAlpha(SCROLLBAR_COLOR, listReveal * this.scrollbarOpacity)
               );
            }
         }
      }
   }

   @Override
   protected boolean showsSidebar() {
      return false;
   }

   public ServerBrowserScreen(Screen parent) {
      super(parent, SCREEN_TITLE);
      this.animatedHighlightIndex = INITIAL_HIGHLIGHT_ABSENT_INDEX;
      this.rowDeleteOverlay = new sg.DeleteConfirmationControl();
      this.scrollSpring = new sg.UiMotion.Spring(sg.UiMotion.RESPONSIVE_CURVE, 0.0F);
      this.highlightPositionSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE, 0.0F);
      this.highlightVisibilitySpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
      this.scrollbarVisibilitySpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
      this.connectOpacitySpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
      this.saveHoverSpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
      this.rowPositionSprings = new HashMap<>();
   }

   private void connectSelectedOrAddress() {
      String address = this.addressInput.getValue().trim();
      if (this.selectedIndex >= 0 && this.selectedIndex < this.filteredServers.size()) {
         this.connectToServer(this.filteredServers.get(this.selectedIndex));
      } else if (ServerAddress.isValidAddress(address)) {
         ServerData savedServer = this.serverList.get(address);
         this.connectToServer(
            savedServer != null
               ? savedServer
               : new ServerData(address, address, ServerData.Type.OTHER)
         );
      } else if (this.filteredServers.size() == 1) {
         this.connectToServer(this.filteredServers.get(0));
      }
   }

   private static String serverDescription(ServerData server) {
      String displayAddress = server.name.equalsIgnoreCase(server.ip) ? "" : server.ip;
      if (server.state() == ServerData.State.SUCCESSFUL) {
         String normalizedMotd = server.motd == null
            ? ""
            : server.motd.getString().replace('\n', ' ').replaceAll(DESCRIPTION_WHITESPACE_PATTERN, DESCRIPTION_WHITESPACE_REPLACEMENT).trim();
         if (!normalizedMotd.isEmpty()) {
            return normalizedMotd;
         } else {
            return displayAddress.isEmpty() ? ONLINE_LABEL : displayAddress;
         }
      } else {
         String stateLabel = isUnreachable(server)
            ? UNREACHABLE_LABEL
            : (server.state() == ServerData.State.INCOMPATIBLE ? INCOMPATIBLE_VERSION_LABEL : PINGING_LABEL);
         return displayAddress.isEmpty() ? stateLabel : displayAddress + "  ·  " + stateLabel;
      }
   }

   private void selectUserProxyConfig() {
      if (this.minecraft.getUser() != null) {
         String accountName = this.minecraft.getUser().getName();
         if (accountName != null && !accountName.equals(sg.ProxyConfigStore.selectedAccount)) {
            sg.ProxyConfigStore.selectedAccount = accountName;
            sg.ProxyConfig proxyConfig = sg.ProxyConfigStore.proxiesByAccount.get(accountName);
            if (proxyConfig == null) {
               proxyConfig = sg.ProxyConfigStore.proxiesByAccount.get("");
            }

            if (proxyConfig != null) {
               sg.ProxyState.selectedProxy = proxyConfig;
            }
         }
      }
   }

   private static boolean isUnreachable(ServerData server) {
      return server.state() == ServerData.State.UNREACHABLE
         ? true
         : server.state() == ServerData.State.PINGING
            && server.motd != null
            && server.motd.getString().equals(Component.translatable(CANNOT_CONNECT_TRANSLATION_KEY).getString());
   }

   @Override
   protected String heading() {
      return HEADING_LABEL;
   }

   private void selectServerIndex(int index) {
      if (!this.filteredServers.isEmpty()) {
         this.selectedIndex = Mth.clamp(index, 0, this.filteredServers.size() - 1);
         int firstVisibleIndex = this.scrollOffset / this.rowHeight;
         if (this.selectedIndex < firstVisibleIndex) {
            this.scrollOffset = this.selectedIndex * this.rowHeight;
         } else if (this.selectedIndex >= firstVisibleIndex + this.visibleRowCapacity) {
            this.scrollOffset = (this.selectedIndex - this.visibleRowCapacity + 1) * this.rowHeight;
         }

         this.scrollbarLastShownMillis = Util.getMillis();
      }
   }

   @Override
   public void tick() {
      super.tick();
      this.statusPinger.tick();
   }

   @Override
   protected String description() {
      int onlineCount = 0;
      if (this.serverList != null) {
         for (int serverIndex = 0; serverIndex < this.serverList.size(); serverIndex++) {
            if (this.serverList.get(serverIndex).state() == ServerData.State.SUCCESSFUL) {
               onlineCount++;
            }
         }
      }

      return "В сети " + onlineCount + " из " + (this.serverList == null ? 0 : this.serverList.size());
   }

   private boolean canConnect() {
      String address = this.addressInput == null ? "" : this.addressInput.getValue().trim();
      return this.selectedIndex >= 0 && this.selectedIndex < this.filteredServers.size()
         || ServerAddress.isValidAddress(address)
         || this.filteredServers.size() == 1 && !address.isEmpty();
   }
}
