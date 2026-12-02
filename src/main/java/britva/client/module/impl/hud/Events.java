package britva.client.module.impl.hud;

import britva.client.bot.BotSessionManager;
import britva.client.event.EventBus;
import britva.client.event.Subscribe;
import britva.client.event.impl.ChatScreenClickEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.SystemChatEvent;
import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.module.impl.render.HUD;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import sg.HudUpdate;
import sg.HudWidgetContextMenu;
import sg.EventMarkerPillRenderer;
import sg.ExpandablePanelRenderer;
import sg.UiRenderBackend;
import sg.HudRenderCoordinator;
import sg.RollingTextRenderer;
import sg.ShaderGuiDrawing;

public class Events extends HudElementModule {
   public static Events events;
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private final Map<String, Events.Event> eventMarkers = new LinkedHashMap<>();
   private final Map<String, Events.Scan> scans = new LinkedHashMap<>();
   private final Map<String, Animation> revealAnimations = new LinkedHashMap<>();
   private final Map<String, Animation> hoverAnimations = new LinkedHashMap<>();
   private final Map<String, Events.Box> markerBounds = new LinkedHashMap<>();
   private final Map<String, sg.RollingTextRenderer> countdownTextRenderers = new LinkedHashMap<>();
   private final Map<String, sg.RollingTextRenderer> distanceTextRenderers = new LinkedHashMap<>();
   private Events.Scan listScan;
   private Events.Scan announcementScan;
   private float projectionXScale;
   private float projectionYScale;
   private static final Pattern LIST_HEADER_PATTERN = Pattern.compile(Events.LIST_HEADER_REGEX);
   private static final Pattern LIST_EVENT_PATTERN = Pattern.compile(Events.LIST_EVENT_REGEX);
   private static final Pattern ANNOUNCEMENT_HEADER_PATTERN = Pattern.compile(Events.ANNOUNCEMENT_HEADER_REGEX);
   private static final Pattern SPAWN_DELAY_PATTERN = Pattern.compile(Events.SPAWN_DELAY_REGEX);
   private static final Pattern SPAWN_POSITION_PATTERN = Pattern.compile(Events.SPAWN_POSITION_REGEX);
   private static final Pattern LIST_POSITION_PATTERN = Pattern.compile(Events.LIST_POSITION_REGEX);
   private static final Pattern MINUTES_PATTERN = Pattern.compile(Events.MINUTES_REGEX);
   private static final Pattern SECONDS_PATTERN = Pattern.compile(Events.SECONDS_REGEX);
   private static final Pattern FORMATTING_PATTERN = Pattern.compile(Events.FORMATTING_REGEX);
   private static final long Йн = 900000000L;
   private static final int йс = 3;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private float cancelTextWidth;
   private float cancelIconWidth;
   private static final String string = "Отменить метку";
   private static final String string25 = "L";
   private float cachedCancelFontSize;
   private final Map<String, sg.EventMarkerPillRenderer> pillRenderers;
   private static final String MODULE_NAME = "Events";
   private static final float INITIAL_CANCEL_FONT_SIZE = -1.0F;
   private static final String GPS_KEY_PREFIX = "GPS";
   private static final String CONFIG_DIRECTORY = "britva";
   private static final String GPS_FILE_NAME = "gps.json";
   private static final String SAVE_SLOT_KEY = "slot";
   private static final String SAVE_NAME_KEY = "name";
   private static final String SAVE_X_KEY = "x";
   private static final String SAVE_Y_KEY = "y";
   private static final String SAVE_Z_KEY = "z";
   private static final String LOAD_SLOT_KEY = "slot";
   private static final String LOAD_NAME_KEY = "name";
   private static final String LOAD_X_KEY = "x";
   private static final String LOAD_Y_KEY = "y";
   private static final String LOAD_Z_KEY = "z";
   private static final long LOADED_GPS_LIFETIME_MILLIS = 900000000L;
   private static final long NEW_GPS_LIFETIME_MILLIS = 900000000L;
   private static final String ESCAPED_NEWLINE = "\\n";
   private static final String DECODED_NEWLINE = "\n";
   private static final String LINE_SEPARATOR = "\n";
   private static final String EVENTS_LIST_TITLE = "[Ивенты]";
   private static final String STATUS_LABEL = "Статус";
   private static final long DEFAULT_EVENT_LIFETIME_MILLIS = 600000L;
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final String GEYSER_DURATION_KEY = "Гейзер";
   private static final String VOLCANO_DURATION_KEY = "Вулкан";
   private static final String METEOR_DURATION_KEY = "Метеорит";
   private static final String BEACON_DURATION_KEY = "Маяк";
   private static final double AUTO_HIDE_DISTANCE = 10.0;
   private static final double MARKER_X_OFFSET = 0.5;
   private static final double MARKER_Y_OFFSET = 1.4;
   private static final double MARKER_Z_OFFSET = 0.5;
   private static final float NEAR_PLANE_Z = -0.05F;
   private static final float MIN_SCREEN_X = -100.0F;
   private static final float MIN_SCREEN_Y = -50.0F;
   private static final float MAX_SCREEN_X_MARGIN = 100.0F;
   private static final float MAX_SCREEN_Y_MARGIN = 50.0F;
   private static final float MIN_IMMEDIATE_VISIBILITY = 0.01F;
   private static final float FONT_SIZE = 6.0F;
   private static final float PANEL_RADIUS = 8.0F;
   private static final float INNER_RADIUS = 4.5F;
   private static final float OUTER_PADDING = 4.0F;
   private static final float TEXT_PADDING = 6.0F;
   private static final float PANEL_HEIGHT = 28.0F;
   private static final float COUNTDOWN_GAP = 6.0F;
   private static final float DISTANCE_GAP = 6.0F;
   private static final float WIDTH_PADDING_SCALE = 3.0F;
   private static final float CANCEL_CONTENT_GAP = 6.0F;
   private static final float CANCEL_WIDTH_PADDING_SCALE = 3.0F;
   private static final float INNER_WIDTH_PADDING_SCALE = 3.0F;
   private static final float IMMEDIATE_BASE_SCALE = 0.82F;
   private static final float IMMEDIATE_REVEAL_SCALE = 0.18F;
   private static final float ICON_FILL_ALPHA_SCALE = 255.0F;
   private static final float ICON_FONT_SIZE = 7.0F;
   private static final String MARKER_GLYPH = "9";
   private static final float ICON_ALPHA_SCALE = 255.0F;
   private static final float HOVER_SLIDE_DISTANCE = 7.0F;
   private static final float MIN_TEXT_VISIBILITY = 0.01F;
   private static final float TEXT_ALPHA_SCALE = 255.0F;
   private static final float MIN_CANCEL_VISIBILITY = 0.01F;
   private static final float CANCEL_GAP = 6.0F;
   private static final float CANCEL_ALPHA_SCALE = 255.0F;
   private static final String CANCEL_TEXT = "Отменить метку";
   private static final String CANCEL_ICON = "L";
   private static final String MEASURE_CANCEL_TEXT = "Отменить метку";
   private static final String MEASURE_CANCEL_ICON = "L";
   private static final long COUNTDOWN_ROUND_UP_MILLIS = 999L;
   private static final long COUNTDOWN_DIVISOR_MILLIS = 1000L;
   private static final String NO_PLAYER_DISTANCE = "0m";
   private static final String ANNOUNCEMENT_BEACON_NAME = "Маяк убийца";
   private static final String NORMALIZED_BEACON_NAME = "Маяк";
   private static final String ANNOUNCEMENT_METEOR_NAME = "Метеоритный дождь";
   private static final String NORMALIZED_METEOR_NAME = "Метеорит";
   private static final float MIN_BACKEND_VISIBILITY = 0.01F;
   private static final float BACKEND_HEIGHT = 28.0F;
   private static final float BACKEND_BASE_SCALE = 0.86F;
   private static final float BACKEND_REVEAL_SCALE = 0.14F;
   private static final long ENDING_WARNING_MILLIS = 10000L;
   private static final String VOLCANO_ICON_KEY = "Вулкан";
   private static final String BEACON_ICON_KEY = "Маяк";
   private static final String METEOR_ICON_KEY = "Метеорит";
   private static final String GEYSER_ICON_KEY = "Гейзер";
   private static final String AUTO_HIDE_OPTION_LABEL = "Скрывать в 10 метрах";
   private static final long ANIMATION_DURATION_MILLIS = 220L;
   private static final long TEXT_DURATION_MILLIS = 240L;
   private static final float TEXT_SLIDE_DISTANCE = 4.0F;
   private static final float REMOVE_HIDDEN_THRESHOLD = 0.01F;
   private static final String LIST_HEADER_REGEX = "\\[\\d+] (.+):";
   private static final String LIST_EVENT_REGEX = "\\[\\d+] (Вулкан|Маяк убийца|Метеоритный дождь|Гейзер):";
   private static final String ANNOUNCEMENT_HEADER_REGEX = "\\[(Вулкан|Маяк убийца|Метеоритный дождь|Гейзер)]";
   private static final String SPAWN_DELAY_REGEX = "Появится уже через (\\d+) минут";
   private static final String SPAWN_POSITION_REGEX = "Появился на координатах ?\\[?(-?\\d+) (-?\\d+) (-?\\d+)]?";
   private static final String LIST_POSITION_REGEX = "Координаты: \\[(-?\\d+) (-?\\d+) (-?\\d+)]";
   private static final String MINUTES_REGEX = "(\\d+) мин";
   private static final String SECONDS_REGEX = "(\\d+) сек";
   private static final String FORMATTING_REGEX = "§.";

   private void clearServerMarkers() {
      this.eventMarkers.entrySet().removeIf(entry -> !isGpsKey(entry.getKey()));
      this.scans.clear();
      this.revealAnimations.entrySet().removeIf(entry -> !isGpsKey(entry.getKey()));
      this.hoverAnimations.entrySet().removeIf(entry -> !isGpsKey(entry.getKey()));
      this.markerBounds.entrySet().removeIf(entry -> !isGpsKey(entry.getKey()));
      this.countdownTextRenderers.entrySet().removeIf(entry -> !isGpsKey(entry.getKey()));
      this.distanceTextRenderers.entrySet().removeIf(entry -> !isGpsKey(entry.getKey()));
      this.pillRenderers.entrySet().removeIf(entry -> !isGpsKey(entry.getKey()));
      this.listScan = null;
      this.announcementScan = null;
   }

   private void updateMarkers() {
      long nowMillis = System.currentTimeMillis();
      this.eventMarkers
         .replaceAll(
            (key, marker) -> (Events.Event)(!marker.hide()
                  && marker.endAt() > nowMillis
                  && !this.shouldHideNearPlayer(marker)
               ? marker
               : marker.hide(true))
         );
      this.eventMarkers
         .values()
         .forEach(
            marker -> this.revealAnimations
               .computeIfAbsent(marker.key(), key -> this.createAnimation())
               .animateTo(marker.hide() ? 0.0F : 1.0F)
         );
      this.eventMarkers
         .values()
         .removeIf(marker -> marker.hide() && this.revealAnimations.get(marker.key()).getValue() <= REMOVE_HIDDEN_THRESHOLD);
      this.revealAnimations.keySet().removeIf(key -> !this.eventMarkers.containsKey(key));
      this.hoverAnimations.keySet().removeIf(key -> !this.eventMarkers.containsKey(key));
      this.countdownTextRenderers.keySet().removeIf(key -> !this.eventMarkers.containsKey(key));
      this.distanceTextRenderers.keySet().removeIf(key -> !this.eventMarkers.containsKey(key));
      this.pillRenderers.keySet().removeIf(key -> !this.eventMarkers.containsKey(key));
   }

   private Vec3 projectMarker(Events.Event marker) {
      Camera camera = mc.gameRenderer.getMainCamera();
      Vec3 cameraPosition = camera.getPosition();
      Vector3f relativePosition = new Vector3f(
         (float)(marker.x() + MARKER_X_OFFSET - cameraPosition.x),
         (float)(marker.y() + MARKER_Y_OFFSET - cameraPosition.y),
         (float)(marker.z() + MARKER_Z_OFFSET - cameraPosition.z)
      );
      new Quaternionf(camera.rotation()).conjugate().transform(relativePosition);
      if (relativePosition.z >= NEAR_PLANE_Z) {
         return null;
      }

      float screenWidth = this.screenExtent(true);
      float screenHeight = this.screenExtent(false);
      float projectionScaleX = this.projectionXScale == 0.0F ? 1.0F : this.projectionXScale;
      float projectionScaleY = this.projectionYScale == 0.0F ? 1.0F : this.projectionYScale;
      float screenX = screenWidth / 2.0F
         + relativePosition.x / -relativePosition.z * projectionScaleX * screenWidth / 2.0F;
      float screenY = screenHeight / 2.0F
         - relativePosition.y / -relativePosition.z * projectionScaleY * screenHeight / 2.0F;
      return !(screenX < MIN_SCREEN_X)
            && !(screenY < MIN_SCREEN_Y)
            && !(screenX > screenWidth + MAX_SCREEN_X_MARGIN)
            && !(screenY > screenHeight + MAX_SCREEN_Y_MARGIN)
         ? new Vec3(screenX, screenY, -relativePosition.z)
         : null;
   }

   private String countdownText(Events.Event marker) {
      long seconds = Math.max(0L, (marker.endAt() - System.currentTimeMillis() + COUNTDOWN_ROUND_UP_MILLIS) / COUNTDOWN_DIVISOR_MILLIS);
      return seconds + "s";
   }

   public static boolean removeGpsSlot(int slot) {
      Events instance = events;
      if (instance == null) {
         return false;
      }

      if (slot >= 1 && slot <= 3) {
         Events.Event marker = instance.eventMarkers.get(gpsSlotKey(slot - 1));
         if (marker != null && !marker.hide()) {
            instance.eventMarkers.put(gpsSlotKey(slot - 1), marker.hide(true));
            saveGpsMarkers();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static int addGpsMarker(int x, int y, int z, String name) {
      Events instance = events;
      if (instance == null) {
         return -1;
      }

      int freeSlot = -1;

      for (int slotIndex = 0; slotIndex < 3; slotIndex++) {
         Events.Event marker = instance.eventMarkers.get(gpsSlotKey(slotIndex));
         if (marker == null || marker.hide()) {
            freeSlot = slotIndex;
            break;
         }
      }

      if (freeSlot == -1) {
         return -1;
      }

      String key = gpsSlotKey(freeSlot);
      String displayName = name != null && !name.isBlank()
         ? name
         : "Метка " + (freeSlot + 1);
      long endAt = System.currentTimeMillis() + NEW_GPS_LIFETIME_MILLIS;
      instance.eventMarkers
         .put(
            key,
            new Events.Event(
               key,
               displayName,
               endAt,
               x,
               y,
               z,
               false
            )
         );
      instance.revealAnimations.computeIfAbsent(key, newGpsRevealKey -> instance.createAnimation());
      saveGpsMarkers();
      return freeSlot + 1;
   }

   private void renderImmediateMarker(Events.Event marker, float screenX, float screenY) {
      Animation animation = this.revealAnimations.computeIfAbsent(marker.key(), key -> this.createAnimation());
      float visibility = animation.getValue();
      if (!(visibility <= MIN_IMMEDIATE_VISIBILITY)) {
         float scale = this.getImmediateRenderScale();
         float fontSize = FONT_SIZE * scale;
         float panelRadius = PANEL_RADIUS * scale;
         float innerRadius = INNER_RADIUS * scale;
         float padding = OUTER_PADDING * scale;
         float textPadding = TEXT_PADDING * scale;
         float height = PANEL_HEIGHT * scale;
         float iconSize = height - padding * 2.0F;
         float countdownGap = COUNTDOWN_GAP * scale;
         float distanceGap = DISTANCE_GAP * scale;
         boolean gps = isGpsKey(marker.key());
         String countdown = gps ? "" : this.countdownText(marker);
         String name = marker.name();
         String distance = this.distanceText(marker);
         sg.RollingTextRenderer countdownRenderer = this.textRenderer(this.countdownTextRenderers, marker.key());
         sg.RollingTextRenderer distanceRenderer = this.textRenderer(this.distanceTextRenderers, marker.key());
         float countdownWidth = gps
            ? 0.0F
            : countdownGap + countdownRenderer.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, countdown);
         float normalWidth = Math.round(
            padding * WIDTH_PADDING_SCALE
               + iconSize
               + textPadding * 2.0F
               + this.textWidth(name, fontSize)
               + countdownWidth
               + distanceGap
               + distanceRenderer.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, distance)
         );
         this.updateCancelWidths(fontSize);
         float cancelGap = CANCEL_CONTENT_GAP * scale;
         float cancelWidth = Math.round(
            padding * CANCEL_WIDTH_PADDING_SCALE
               + iconSize
               + textPadding * 2.0F
               + this.cancelTextWidth
               + cancelGap
               + this.cancelIconWidth
         );
         float hoverProgress = this.hoverProgress(marker.key());
         float maxWidth = Math.max(normalWidth, cancelWidth);
         float width = normalWidth
            + (maxWidth - normalWidth) * hoverProgress;
         float x = screenX - width / 2.0F;
         float y = screenY - height;
         float innerX = x + padding * 2.0F + iconSize;
         float innerY = y + padding;
         float innerWidth = width - padding * INNER_WIDTH_PADDING_SCALE - iconSize;
         float innerHeight = height - padding * 2.0F;
         this.markerBounds
            .put(
               marker.key(),
               new Events.Box(x, y, width, height)
            );
         Events.Hover hover = this.updateHover(marker.key(), this.markerBounds.get(marker.key()));
         this.themeRenderer.updateMaterialStyle(visibility);
         GuiTransform.pushScale(
            screenX, screenY - height / 2.0F, IMMEDIATE_BASE_SCALE + IMMEDIATE_REVEAL_SCALE * visibility
         );
         this.panelRenderer
            .drawPanel(
               x,
               y,
               width,
               height,
               panelRadius
            );
         sg.ShaderGuiDrawing.Rounded.draw(
            x + padding,
            y + padding,
            iconSize,
            iconSize,
            innerRadius,
            ColorUtils.argb(255, 255, 255, Math.round(ICON_FILL_ALPHA_SCALE * visibility))
         );
         Fonts.ICONS_NEW
            .get(ICON_FONT_SIZE * scale)
            .drawStringCenteredBoth(
               MARKER_GLYPH,
               x + padding + iconSize / 2.0F,
               y + height / 2.0F,
               ColorUtils.argb(12, 12, 12, Math.round(ICON_ALPHA_SCALE * visibility))
            );
         this.panelRenderer
            .drawInnerPanel(
               innerX,
               innerY,
               innerWidth,
               innerHeight,
               innerRadius
            );
         this.renderHoverContent(
            innerX,
            innerY,
            innerWidth,
            innerHeight,
            textPadding,
            name,
            countdown,
            distance,
            countdownGap,
            distanceGap,
            hover,
            countdownRenderer,
            distanceRenderer,
            visibility,
            gps,
            scale,
            fontSize
         );
         GuiTransform.pop();
      }
   }

   public static List<String> gpsMarkerNames() {
      List<String> names = new ArrayList<>();
      Events instance = events;
      if (instance == null) {
         return names;
      }

      for (int slotIndex = 0; slotIndex < 3; slotIndex++) {
         Events.Event marker = instance.eventMarkers.get(gpsSlotKey(slotIndex));
         if (marker != null && !marker.hide()) {
            names.add(marker.name());
         }
      }

      return names;
   }

   @Subscribe
   public void onSystemChat(SystemChatEvent event) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         this.parseChatMessage(event.getMessage().getString());
      }
   }

   public static void clearGpsMarkers() {
      Events instance = events;
      if (instance != null) {
         for (int slotIndex = 0; slotIndex < 3; slotIndex++) {
            Events.Event marker = instance.eventMarkers.get(gpsSlotKey(slotIndex));
            if (marker != null && !marker.hide()) {
               instance.eventMarkers.put(gpsSlotKey(slotIndex), marker.hide(true));
            }
         }

         saveGpsMarkers();
      }
   }

   private int eventDurationSeconds(String eventKey, Events.Scan scan) {
      if (eventKey.equals(GEYSER_DURATION_KEY) || eventKey.equals(VOLCANO_DURATION_KEY) || eventKey.equals(METEOR_DURATION_KEY)) {
         return 300;
      } else if (eventKey.equals(BEACON_DURATION_KEY)) {
         return 360;
      } else {
         return scan == null ? 0 : scan.left();
      }
   }

   private float textWidth(String text, float fontSize) {
      return Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text);
   }

   private void parseChatMessage(String message) {
      Arrays.stream(message.replace(ESCAPED_NEWLINE, DECODED_NEWLINE).split(LINE_SEPARATOR))
         .map(this::stripFormatting)
         .filter(line -> !line.isBlank())
         .forEach(this::parseChatLine);
   }

   private void applyScan(Events.Scan scan) {
      this.putEventMarker(
         scan.key(),
         scan.name(),
         scan.left(),
         scan.x(),
         scan.y(),
         scan.z()
      );
   }

   private boolean parseAnnouncementHeader(String line) {
      Matcher matcher = ANNOUNCEMENT_HEADER_PATTERN.matcher(line);
      if (!matcher.find()) {
         return false;
      }

      String eventName = matcher.group(1);
      this.announcementScan = new Events.Scan(this.normalizeEventName(eventName), this.eventDisplayName(eventName), 0, 0, 0, 0);
      return true;
   }

   private boolean shouldHideNearPlayer(Events.Event marker) {
      if (mc.player == null) {
         return false;
      }

      if (isGpsKey(marker.key())) {
         return false;
      }

      if (!HUD.INSTANCE.get().hideNearbyEventHud.getValue()) {
         return false;
      }

      double deltaX = mc.player.getX() - marker.x();
      double deltaZ = mc.player.getZ() - marker.z();
      double hideDistance = AUTO_HIDE_DISTANCE;
      return deltaX * deltaX + deltaZ * deltaZ
         <= hideDistance * hideDistance;
   }

   @Subscribe
   public void onTopGuiRender(RenderEvent.HudRenderEvent.TopGuiRenderEvent event) {
      if (this.isChatOpen() == event.isChatOpen()) {
         this.renderMarkers(event.getGraphics());
      }
   }

   private String distanceText(Events.Event marker) {
      if (mc.player == null) {
         return NO_PLAYER_DISTANCE;
      }

      double deltaX = mc.player.getX() - marker.x();
      double deltaY = mc.player.getY() - marker.y();
      double deltaZ = mc.player.getZ() - marker.z();
      return Math.round(
            Math.sqrt(
               deltaX * deltaX
                  + deltaY * deltaY
                  + deltaZ * deltaZ
            )
         )
         + "m";
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
   }

   private boolean isChatOpen() {
      return mc.screen instanceof ChatScreen;
   }

   private boolean parseStatus(String line) {
      if (this.listScan != null && line.contains(STATUS_LABEL)) {
         this.listScan = new Events.Scan(this.listScan.key(), this.listScan.name(), this.parseDurationSeconds(line), this.listScan.x(), this.listScan.y(), this.listScan.z());
         this.scans.put(this.listScan.key(), this.listScan);
         if (this.listScan.hasPos()) {
            this.applyScan(this.listScan);
         }

         return true;
      } else {
         return false;
      }
   }

   private void renderMarkerLabels(
      float x,
      float centerY,
      String name,
      String countdown,
      String distance,
      float countdownGap,
      float distanceGap,
      sg.RollingTextRenderer countdownRenderer,
      sg.RollingTextRenderer distanceRenderer,
      float alpha,
      boolean gps,
      float fontSize
   ) {
      if (!(alpha <= MIN_TEXT_VISIBILITY)) {
         int alphaByte = Math.round(TEXT_ALPHA_SCALE * alpha);
         float textY = sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize);
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(name, x, textY, this.themeRenderer.white(alphaByte));
         if (gps) {
            float distanceX = x + this.textWidth(name, fontSize) + distanceGap;
            distanceRenderer.draw(
               Fonts.SUS_MEDIUM,
               fontSize,
               distance,
               distanceX,
               textY,
               ColorUtils.argb(200, 202, 206, alphaByte)
            );
         } else {
            float countdownX = x + this.textWidth(name, fontSize) + countdownGap;
            countdownRenderer.draw(
               Fonts.SUS_MEDIUM,
               fontSize,
               countdown,
               countdownX,
               textY,
               ColorUtils.argb(200, 202, 206, alphaByte)
            );
            distanceRenderer.draw(
               Fonts.SUS_MEDIUM,
               fontSize,
               distance,
               countdownX
                  + countdownRenderer.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, countdown)
                  + distanceGap,
               textY,
               ColorUtils.argb(200, 202, 206, alphaByte)
            );
         }
      }
   }

   public static int gpsMarkerCount() {
      Events instance = events;
      if (instance == null) {
         return 0;
      }

      int count = 0;

      for (int slotIndex = 0; slotIndex < 3; slotIndex++) {
         Events.Event marker = instance.eventMarkers.get(gpsSlotKey(slotIndex));
         if (marker != null && !marker.hide()) {
            count++;
         }
      }

      return count;
   }

   private static void saveGpsMarkers() {
      Events instance = events;
      if (instance != null) {
         try {
            JsonArray array = new JsonArray();

            for (int slotIndex = 0; slotIndex < 3; slotIndex++) {
               Events.Event marker = instance.eventMarkers.get(gpsSlotKey(slotIndex));
               if (marker != null && !marker.hide()) {
                  JsonObject entry = new JsonObject();
                  entry.addProperty(SAVE_SLOT_KEY, slotIndex);
                  entry.addProperty(SAVE_NAME_KEY, marker.name());
                  entry.addProperty(SAVE_X_KEY, marker.x());
                  entry.addProperty(SAVE_Y_KEY, marker.y());
                  entry.addProperty(SAVE_Z_KEY, marker.z());
                  array.add(entry);
               }
            }

            try (FileWriter writer = new FileWriter(gpsFile())) {
               GSON.toJson(array, writer);
            }
         } catch (Exception saveFailure) {
            System.out.println("[GPS] save error: " + saveFailure.getMessage());
         }
      }
   }

   private void renderCancelLabel(
      float x,
      float width,
      float centerY,
      float alpha,
      float scale,
      float fontSize
   ) {
      if (!(alpha <= MIN_CANCEL_VISIBILITY)) {
         this.updateCancelWidths(fontSize);
         float gap = CANCEL_GAP * scale;
         float labelX = x + width / 2.0F - (this.cancelTextWidth + gap + this.cancelIconWidth) / 2.0F;
         int alphaByte = Math.round(CANCEL_ALPHA_SCALE * alpha);
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               CANCEL_TEXT,
               labelX,
               sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize),
               this.themeRenderer.white(alphaByte)
            );
         Fonts.ICONS_NEW
            .get(fontSize)
            .drawStringVerticallyCentered(
               CANCEL_ICON,
               labelX + this.cancelTextWidth + gap,
               sg.ExpandablePanelRenderer.iconBaseline(centerY, fontSize),
               this.themeRenderer.white(alphaByte)
            );
      }
   }

   private Vec3 mousePosition() {
      double[] cursorX = new double[1];
      double[] cursorY = new double[1];
      GLFW.glfwGetCursorPos(mc.getWindow().getWindow(), cursorX, cursorY);
      float renderScale = 2.0F;
      return new Vec3(cursorX[0] / renderScale, cursorY[0] / renderScale, 0.0);
   }

   private float screenExtent(boolean horizontal) {
      float guiScale = (float)mc.getWindow().getGuiScale();
      float renderScale = 2.0F;
      float scaleRatio = guiScale / renderScale;
      return (horizontal ? mc.getWindow().getGuiScaledWidth() : mc.getWindow().getGuiScaledHeight()) * scaleRatio;
   }

   private void putEventMarker(
      String key,
      String name,
      int durationSeconds,
      int x,
      int y,
      int z
   ) {
      long nowMillis = System.currentTimeMillis();
      long defaultLifetimeMillis = DEFAULT_EVENT_LIFETIME_MILLIS;
      long endAt = nowMillis
         + (durationSeconds > 0 ? durationSeconds * MILLIS_PER_SECOND : defaultLifetimeMillis);
      this.eventMarkers
         .put(
            key,
            new Events.Event(
               key,
               name,
               endAt,
               x,
               y,
               z,
               false
            )
         );
      this.revealAnimations.computeIfAbsent(key, eventRevealKey -> this.createAnimation());
   }

   private static int markerIconCode(String key) {
      if (isGpsKey(key)) {
         return 65;
      }

      return switch (key) {
         case VOLCANO_ICON_KEY -> 98;
         case BEACON_ICON_KEY -> 101;
         case METEOR_ICON_KEY -> 89;
         case GEYSER_ICON_KEY -> 100;
         default -> 65;
      };
   }

   private float hoverProgress(String key) {
      Animation animation = this.hoverAnimations.get(key);
      return animation == null ? 0.0F : animation.getValue();
   }

   @Subscribe
   public void onChatClick(ChatScreenClickEvent event) {
      if (this.acceptsMarkerClick(event)) {
         Vector2f mouse = GuiTransform.scaleMouse(event.getMouseX(), event.getMouseY());
         String key = this.markerAtPoint(new Vec3(mouse.x, mouse.y, 0.0));
         if (key != null) {
            Events.Event marker = this.eventMarkers.get(key);
            if (marker != null) {
               this.eventMarkers.put(key, marker.hide(true));
               if (isGpsKey(key)) {
                  saveGpsMarkers();
               }

               event.cancel();
            }
         }
      }
   }

   @Override
   protected void onDisabled() {
      EventBus.getInstance().unregister(this);
      this.clearServerMarkers();
   }

   private Events.Hover updateHover(String key, Events.Box bounds) {
      boolean hovered = this.isChatOpen() && bounds.contains(this.mousePosition());
      Animation animation = this.hoverAnimations.computeIfAbsent(key, hoverMarkerKey -> this.createAnimation());
      animation.animateTo(hovered ? 1.0F : 0.0F);
      return new Events.Hover(hovered, animation.getValue());
   }

   private void renderHoverContent(
      float x,
      float y,
      float width,
      float height,
      float padding,
      String name,
      String countdown,
      String distance,
      float countdownGap,
      float distanceGap,
      Events.Hover hover,
      sg.RollingTextRenderer countdownRenderer,
      sg.RollingTextRenderer distanceRenderer,
      float alpha,
      boolean gps,
      float scale,
      float fontSize
   ) {
      float slideDistance = HOVER_SLIDE_DISTANCE * scale;
      float centerY = y + height / 2.0F;
      float transitionProgress = hover.over() ? hover.value() : 1.0F - hover.value();
      this.panelRenderer.clipTransformedRect(x, y, width, height);
      if (hover.over()) {
         this.renderMarkerLabels(
            x + padding,
            centerY + slideDistance * transitionProgress,
            name,
            countdown,
            distance,
            countdownGap,
            distanceGap,
            countdownRenderer,
            distanceRenderer,
            alpha * (1.0F - transitionProgress),
            gps,
            fontSize
         );
         this.renderCancelLabel(
            x,
            width,
            centerY - slideDistance * (1.0F - transitionProgress),
            alpha * transitionProgress,
            scale,
            fontSize
         );
      } else {
         this.renderCancelLabel(
            x,
            width,
            centerY + slideDistance * transitionProgress,
            alpha * (1.0F - transitionProgress),
            scale,
            fontSize
         );
         this.renderMarkerLabels(
            x + padding,
            centerY - slideDistance * (1.0F - transitionProgress),
            name,
            countdown,
            distance,
            countdownGap,
            distanceGap,
            countdownRenderer,
            distanceRenderer,
            alpha * transitionProgress,
            gps,
            fontSize
         );
      }

      this.panelRenderer.clearScissor();
   }

   private void renderBackendMarker(Events.Event marker) {
      Vec3 projected = this.projectMarker(marker);
      if (projected != null) {
         Animation animation = this.revealAnimations.computeIfAbsent(marker.key(), key -> this.createAnimation());
         float visibility = animation.getValue();
         if (!(visibility <= MIN_BACKEND_VISIBILITY)) {
            sg.EventMarkerPillRenderer pillRenderer = this.pillRenderers
               .computeIfAbsent(marker.key(), key -> new sg.EventMarkerPillRenderer());
            float screenX = (float)projected.x;
            float screenY = (float)projected.y;
            float scale = sg.HudRenderCoordinator.screenScale() * this.getConfiguredScale();
            float width = pillRenderer.width() * scale;
            float height = BACKEND_HEIGHT * scale;
            Events.Box bounds = new Events.Box(
               screenX - width / 2.0F,
               screenY - height / 2.0F,
               width,
               height
            );
            boolean hovered = width > 0.0F && this.isChatOpen() && bounds.contains(this.mousePosition());
            this.markerBounds.put(marker.key(), bounds);
            boolean gps = isGpsKey(marker.key());
            sg.UiRenderBackend backend = sg.HudRenderCoordinator.backend();
            backend.pushScale(
               screenX, screenY, (BACKEND_BASE_SCALE + BACKEND_REVEAL_SCALE * visibility) * scale
            );
            float previousAlpha = backend.alpha();
            backend.setAlpha(previousAlpha * visibility);

            try {
               boolean endingSoon = !gps
                  && marker.endAt() - System.currentTimeMillis() <= ENDING_WARNING_MILLIS;
               pillRenderer.render(
                  backend,
                  screenX,
                  screenY,
                  new sg.EventMarkerPillRenderer.Data(
                     marker.name(),
                     gps ? "" : this.countdownText(marker),
                     this.distanceText(marker),
                     markerIconCode(marker.key()),
                     endingSoon
                  ),
                  hovered
               );
            } finally {
               backend.setAlpha(previousAlpha);
               backend.popTransform();
            }
         }
      }
   }

   private boolean acceptsMarkerClick(ChatScreenClickEvent event) {
      return this.isChatOpen() && event.getButton() == 0;
   }

   private void renderProjectedImmediateMarker(Events.Event marker) {
      Vec3 projected = this.projectMarker(marker);
      if (projected != null) {
         this.renderImmediateMarker(marker, (float)projected.x, (float)projected.y);
      }
   }

   private static String gpsSlotKey(int slotIndex) {
      return "GPS" + (slotIndex + 1);
   }

   public static boolean removeGpsByName(String name) {
      Events instance = events;
      if (instance == null) {
         return false;
      }

      for (int slotIndex = 0; slotIndex < 3; slotIndex++) {
         Events.Event marker = instance.eventMarkers.get(gpsSlotKey(slotIndex));
         if (marker != null
            && !marker.hide()
            && marker.name().equalsIgnoreCase(name)) {
            instance.eventMarkers.put(gpsSlotKey(slotIndex), marker.hide(true));
            saveGpsMarkers();
            return true;
         }
      }

      return false;
   }

   private boolean parseSpawnPosition(String line) {
      if (this.announcementScan == null) {
         return false;
      }

      Matcher matcher = SPAWN_POSITION_PATTERN.matcher(line);
      if (!matcher.find()) {
         return false;
      }

      this.putEventMarker(
         this.announcementScan.key(),
         this.announcementScan.name(),
         this.eventDurationSeconds(this.announcementScan.key(), this.scans.get(this.announcementScan.key())),
         Integer.parseInt(matcher.group(1)),
         Integer.parseInt(matcher.group(2)),
         Integer.parseInt(matcher.group(3))
      );
      this.announcementScan = null;
      return true;
   }

   private String stripFormatting(String text) {
      return FORMATTING_PATTERN.matcher(text).replaceAll("").trim();
   }

   public Events() {
      super(MODULE_NAME, Category.Render, -1, 0.0F, 0.0F, 1.0F, 1.0F);
      this.cachedCancelFontSize = INITIAL_CANCEL_FONT_SIZE;
      this.pillRenderers = new LinkedHashMap<>();
      events = this;
      loadGpsMarkers();
   }

   private int parseDurationSeconds(String line) {
      int minutes = 0;
      int seconds = 0;
      Matcher minutesMatcher = MINUTES_PATTERN.matcher(line);
      Matcher secondsMatcher = SECONDS_PATTERN.matcher(line);
      if (minutesMatcher.find()) {
         minutes = Integer.parseInt(minutesMatcher.group(1));
      }

      if (secondsMatcher.find()) {
         seconds = Integer.parseInt(secondsMatcher.group(1));
      }

      return minutes * 60 + seconds;
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
   }

   @Override
   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      HUD hud = HUD.INSTANCE.get();
      return List.of(
         new sg.HudWidgetContextMenu.Option(
            AUTO_HIDE_OPTION_LABEL, () -> hud.hideNearbyEventHud.getValue(), enabled -> hud.hideNearbyEventHud.setValue(enabled)
         )
      );
   }

   @Override
   public int getIconCode() {
      return 65;
   }

   @Override
   protected boolean bypassesElementSelection() {
      return true;
   }

   private boolean parseSpawnDelay(String line) {
      if (this.announcementScan == null) {
         return false;
      }

      Matcher matcher = SPAWN_DELAY_PATTERN.matcher(line);
      if (!matcher.find()) {
         return false;
      }

      this.scans.put(this.announcementScan.key(), new Events.Scan(this.announcementScan.key(), this.announcementScan.name(), Integer.parseInt(matcher.group(1)) * 60, 0, 0, 0));
      return true;
   }

   private boolean parseListHeader(String line) {
      Matcher headerMatcher = LIST_HEADER_PATTERN.matcher(line);
      if (!headerMatcher.find()) {
         return false;
      } else {
         Matcher eventMatcher = LIST_EVENT_PATTERN.matcher(line);
         if (!eventMatcher.find()) {
            this.listScan = null;
            return true;
         } else {
            String eventName = eventMatcher.group(1);
            this.listScan = new Events.Scan(this.normalizeEventName(eventName), this.eventDisplayName(eventName), 0, 0, 0, 0);
            return true;
         }
      }
   }

   private void renderMarkers(GuiGraphics graphics) {
      if (mc.player != null) {
         this.markerBounds.clear();
         this.updateMarkers();
         if (!this.eventMarkers.isEmpty() && sg.HudRenderCoordinator.canRenderHud() && sg.HudRenderCoordinator.beginOverlayPass(graphics)) {
            try {
               this.withGuiTransform(() -> this.eventMarkers.values().forEach(this::renderBackendMarker));
            } finally {
               sg.HudRenderCoordinator.endPass();
            }
         } else {
            this.withGuiTransform(() -> this.eventMarkers.values().forEach(this::renderProjectedImmediateMarker));
         }
      }
   }

   private void updateCancelWidths(float fontSize) {
      if (this.cachedCancelFontSize != fontSize) {
         this.cancelTextWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(MEASURE_CANCEL_TEXT);
         this.cancelIconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(MEASURE_CANCEL_ICON);
         this.cachedCancelFontSize = fontSize;
      }
   }

   private String markerAtPoint(Vec3 point) {
      for (Entry<String, Events.Box> entry : this.markerBounds.entrySet()) {
         if (entry.getValue().contains(point)) {
            return entry.getKey();
         }
      }

      return null;
   }

   private void parseListPosition(String line) {
      if (this.listScan != null) {
         Matcher matcher = LIST_POSITION_PATTERN.matcher(line);
         if (matcher.find()) {
            this.listScan = new Events.Scan(
               this.listScan.key(),
               this.listScan.name(),
               this.listScan.left(),
               Integer.parseInt(matcher.group(1)),
               Integer.parseInt(matcher.group(2)),
               Integer.parseInt(matcher.group(3))
            );
            this.scans.put(this.listScan.key(), this.listScan);
            this.applyScan(this.listScan);
         }
      }
   }

   private Animation createAnimation() {
      return new Animation(Easing.CUBIC_OUT, ANIMATION_DURATION_MILLIS);
   }

   private void withGuiTransform(Runnable renderAction) {
      GuiTransform.push();

      try {
         renderAction.run();
      } finally {
         GuiTransform.pop();
      }
   }

   @Override
   protected void onEnabled() {
      EventBus.getInstance().register(this);
      loadGpsMarkers();
   }

   private void parseChatLine(String line) {
      if (line.equals(EVENTS_LIST_TITLE)) {
         this.listScan = null;
      } else if (!this.parseListHeader(line)) {
         if (!this.parseAnnouncementHeader(line)) {
            if (!this.parseSpawnDelay(line)) {
               if (!this.parseSpawnPosition(line)) {
                  if (!this.parseStatus(line)) {
                     this.parseListPosition(line);
                  }
               }
            }
         }
      }
   }

   private static File gpsFile() {
      File directory = new File(Minecraft.getInstance().gameDirectory, CONFIG_DIRECTORY);
      if (!directory.exists()) {
         directory.mkdirs();
      }

      return new File(directory, GPS_FILE_NAME);
   }

   private String normalizeEventName(String eventName) {
      if (eventName.equals(ANNOUNCEMENT_BEACON_NAME)) {
         return NORMALIZED_BEACON_NAME;
      } else {
         return eventName.equals(ANNOUNCEMENT_METEOR_NAME) ? NORMALIZED_METEOR_NAME : eventName;
      }
   }

   @Subscribe
   public void onPostWorldRender(RenderEvent.WorldRenderStageEvent.PostWorldRenderEvent event) {
      Matrix4f projection = RenderSystem.getProjectionMatrix();
      this.projectionXScale = projection.m00();
      this.projectionYScale = projection.m11();
   }

   public static void loadGpsMarkers() {
      Events instance = events;
      if (instance != null) {
         File file = gpsFile();
         if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
               JsonArray array = GSON.fromJson(reader, JsonArray.class);
               if (array != null) {
                  for (JsonElement element : array) {
                     JsonObject entry = element.getAsJsonObject();
                     int slotIndex = entry.get(LOAD_SLOT_KEY).getAsInt();
                     if (slotIndex >= 0 && slotIndex < 3) {
                        String name = entry.get(LOAD_NAME_KEY).getAsString();
                        int x = entry.get(LOAD_X_KEY).getAsInt();
                        int y = entry.get(LOAD_Y_KEY).getAsInt();
                        int z = entry.get(LOAD_Z_KEY).getAsInt();
                        String key = gpsSlotKey(slotIndex);
                        long endAt = System.currentTimeMillis() + LOADED_GPS_LIFETIME_MILLIS;
                        instance.eventMarkers
                           .put(
                              key,
                              new Events.Event(
                                 key,
                                 name,
                                 endAt,
                                 x,
                                 y,
                                 z,
                                 false
                              )
                           );
                        instance.revealAnimations.computeIfAbsent(key, loadedGpsRevealKey -> instance.createAnimation());
                     }
                  }
               }
            } catch (Exception loadFailure) {
               System.out.println("[GPS] load error: " + loadFailure.getMessage());
            }
         }
      }
   }

   private String eventDisplayName(String eventName) {
      return this.normalizeEventName(eventName);
   }

   private sg.RollingTextRenderer textRenderer(Map<String, sg.RollingTextRenderer> renderers, String key) {
      return renderers.computeIfAbsent(key, textMarkerKey -> new sg.RollingTextRenderer(Easing.CUBIC_OUT, TEXT_DURATION_MILLIS, TEXT_SLIDE_DISTANCE));
   }

   private static boolean isGpsKey(String key) {
      return key.startsWith(GPS_KEY_PREFIX);
   }

   private record Box(float x, float y, float w, float h) {
      private boolean contains(Vec3 point) {
         return point.x >= this.x
            && point.y >= this.y
            && point.x <= this.x + this.w
            && point.y <= this.y + this.h;
      }
   }

   private record Event(String key, String name, long endAt, int x, int y, int z, boolean hide) {
      private Events.Event hide(boolean hidden) {
         return new Events.Event(this.key, this.name, this.endAt, this.x, this.y, this.z, hidden);
      }
   }

   private record Hover(boolean over, float value) {
   }

   private record Scan(String key, String name, int left, int x, int y, int z) {
      private boolean hasPos() {
         return this.x != 0 || this.y != 0 || this.z != 0;
      }
   }
}
