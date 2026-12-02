package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Easing;
import java.util.List;
import net.minecraft.client.multiplayer.PlayerInfo;
import sg.HudUpdate;
import sg.PlayerCombatStats;
import sg.UiContourGeometry;
import sg.HudWidgetContextMenu;
import sg.WatermarkHudRenderer;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.RollingTextRenderer;
import sg.ShaderGuiDrawing;

public class Watermark extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private final sg.RollingTextRenderer fpsText;
   private final sg.RollingTextRenderer pingText;
   private static final int LOGO_FILL_COLOR = ColorUtils.argb(255, 255, 255, 255);
   private static final int LOGO_ICON_COLOR = ColorUtils.argb(12, 12, 12, 255);
   private static final int SUFFIX_TEXT_COLOR = ColorUtils.argb(191, 191, 192, 255);
   private static final int SEPARATOR_COLOR = ColorUtils.argb(255, 255, 255, 20);
   private float cachedFontSize;
   private float titleWidth;
   private float versionWidth;
   private float fpsSuffixWidth;
   private float pingSuffixWidth;
   private float fpsIconWidth;
   private float pingIconWidth;
   private String cachedTitle;
   private String cachedVersion;
   private static final long ро = 250L;
   private long lastImmediateRefreshMillis;
   private String immediateFps;
   private String immediatePing;
   private final sg.WatermarkHudRenderer backendRenderer;
   private static final long ри = 500L;
   private long lastBackendRefreshMillis;
   private String backendFps;
   private int backendPing;
   private static final String MODULE_NAME = "Watermark";
   private static final float INITIAL_X = 6.0F;
   private static final float INITIAL_Y = 6.0F;
   private static final float INITIAL_WIDTH = 238.0F;
   private static final float INITIAL_HEIGHT = 29.0F;
   private static final long FPS_TEXT_DURATION_MILLIS = 240L;
   private static final float FPS_SLIDE_DISTANCE = 4.0F;
   private static final long PING_TEXT_DURATION_MILLIS = 240L;
   private static final float PING_SLIDE_DISTANCE = 4.0F;
   private static final float INITIAL_FONT_SIZE = -1.0F;
   private static final String INITIAL_FPS = "0";
   private static final String INITIAL_PING = "0";
   private static final float FONT_SIZE = 6.0F;
   private static final String IMMEDIATE_TITLE = "Britva Client";
   private static final long IMMEDIATE_REFRESH_MILLIS = 250L;
   private static final String MEASURE_FPS_SUFFIX = "fps";
   private static final String MEASURE_PING_SUFFIX = "ms";
   private static final String MEASURE_FPS_ICON = "A";
   private static final String MEASURE_PING_ICON = "E";
   private static final float PANEL_HEIGHT = 28.0F;
   private static final float OUTER_PADDING = 4.0F;
   private static final float LOGO_TITLE_GAP = 4.0F;
   private static final float TEXT_PADDING = 6.0F;
   private static final float TEXT_GAP = 3.0F;
   private static final float SECTION_GAP = 3.0F;
   private static final float PANEL_RADIUS = 8.0F;
   private static final float INNER_RADIUS = 4.5F;
   private static final float BRAND_OUTER_PADDING = 4.0F;
   private static final float BRAND_LOGO_GAP = 4.0F;
   private static final float BRAND_TEXT_PADDING = 6.0F;
   private static final float BRAND_TEXT_GAP = 3.0F;
   private static final float LOGO_RADIUS = 4.5F;
   private static final float LOGO_FONT_SIZE = 8.0F;
   private static final String LOGO_GLYPH = "1";
   private static final float STATS_OUTER_PADDING = 4.0F;
   private static final float STATS_TEXT_PADDING = 6.0F;
   private static final float STATS_ICON_GAP = 3.0F;
   private static final float STATS_SECTION_GAP = 3.0F;
   private static final float SEPARATOR_HEIGHT_PADDING_SCALE = 4.0F;
   private static final float BASE_FONT_SIZE = 6.0F;
   private static final float LEGACY_PANEL_RADIUS = 8.0F;
   private static final float LEGACY_INNER_RADIUS = 4.5F;
   private static final long BACKEND_REFRESH_MILLIS = 500L;
   private static final String BACKEND_TITLE = "Britva Client";
   private static final String PING_OPTION_KEY = "ping";
   private static final String PING_OPTION_LABEL = "Пинг";
   private static final String PING_OPTION_ID = "ping";
   private static final String FPS_SUFFIX = "fps";
   private static final String PING_SUFFIX = "ms";
   private static final String FPS_ICON = "A";
   private static final String PING_ICON = "E";

   private void renderText(
      float x, float y, String text, int color, float fontSize
   ) {
      Fonts.SUS_MEDIUM.get(fontSize).drawStringVerticallyCentered(text, x, y, color);
   }

   private void renderWhiteText(float x, float y, String text, float fontSize) {
      Fonts.SUS_MEDIUM.get(fontSize).drawStringVerticallyCentered(text, x, y, this.themeRenderer.white(255));
   }

   @Override
   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      return List.of(this.createBooleanOption(PING_OPTION_LABEL, PING_OPTION_ID, true));
   }

   private void renderInnerPanel(
      float x, float y, float width, float height, float scale
   ) {
      this.panelRenderer.drawInnerPanel(x, y, width, height, LEGACY_INNER_RADIUS * scale);
   }

   private int playerPing() {
      if (mc.getConnection() != null && mc.player != null) {
         PlayerInfo playerInfo = mc.getConnection().getPlayerInfo(mc.player.getUUID());
         return playerInfo == null ? 0 : playerInfo.getLatency();
      } else {
         return 0;
      }
   }

   private void renderAccentIcon(float x, float y, String icon, float fontSize) {
      Fonts.ICONS_NEW.get(fontSize).drawStringVerticallyCentered(icon, x, y, this.themeRenderer.accentColor(255));
   }

   @Override
   public void appendOutlineContour(
      sg.UiContourGeometry contour,
      float x,
      float y,
      float width,
      float height,
      float scale
   ) {
      this.backendRenderer.appendContour(contour, x, y, scale);
   }

   @Override
   public int getIconCode() {
      return 103;
   }

   public Watermark() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
      this.fpsText = new sg.RollingTextRenderer(Easing.CUBIC_OUT, FPS_TEXT_DURATION_MILLIS, FPS_SLIDE_DISTANCE);
      this.pingText = new sg.RollingTextRenderer(Easing.CUBIC_OUT, PING_TEXT_DURATION_MILLIS, PING_SLIDE_DISTANCE);
      this.cachedFontSize = INITIAL_FONT_SIZE;
      this.lastImmediateRefreshMillis = 0L;
      this.immediateFps = INITIAL_FPS;
      this.immediatePing = INITIAL_PING;
      this.backendRenderer = new sg.WatermarkHudRenderer();
      this.backendFps = "";
      this.backendPing = -1;
   }

   private void renderBrand(
      float x,
      float y,
      float width,
      float height,
      float scale,
      float fontSize,
      String title,
      String version
   ) {
      float padding = BRAND_OUTER_PADDING * scale;
      float logoGap = BRAND_LOGO_GAP * scale;
      float textPadding = BRAND_TEXT_PADDING * scale;
      float textGap = BRAND_TEXT_GAP * scale;
      float logoSize = height - padding * 2.0F;
      float titlePanelX = x + padding + logoSize + logoGap;
      float titlePanelWidth = width
         - logoSize
         - padding * 2.0F
         - logoGap;
      float centerY = y + height / 2.0F;
      float textY = sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize);
      sg.ShaderGuiDrawing.Rounded.draw(
         x + padding,
         y + padding,
         logoSize,
         logoSize,
         LOGO_RADIUS * scale,
         LOGO_FILL_COLOR
      );
      this.panelRenderer
         .clipTransformedRect(
            x + padding,
            y + padding,
            logoSize,
            logoSize
         );
      Fonts.ICONS_NEW
         .get(LOGO_FONT_SIZE * scale)
         .drawStringCenteredBoth(LOGO_GLYPH, x + padding + logoSize / 2.0F, centerY, LOGO_ICON_COLOR);
      this.panelRenderer.clearScissor();
      this.panelRenderer
         .clipTransformedRect(
            titlePanelX,
            y + padding,
            titlePanelWidth,
            height - padding * 2.0F
         );
      float titleX = titlePanelX + textPadding;
      float versionX = titlePanelX + textPadding + this.titleWidth + textGap;
      int textColor = this.themeRenderer.white(255);
      Fonts.SUS_MEDIUM.get(fontSize).drawBatch(textBatch -> {
         textBatch.drawStringVerticallyCentered(title, titleX, textY, textColor);
         textBatch.drawStringVerticallyCentered(version, versionX, textY, SUFFIX_TEXT_COLOR);
      });
      this.panelRenderer.clearScissor();
   }

   private void renderPanel(
      float x, float y, float width, float height, float scale
   ) {
      this.panelRenderer.drawPanel(x, y, width, height, LEGACY_PANEL_RADIUS * scale);
   }

   private void renderStats(
      float x,
      float y,
      float width,
      float height,
      float scale,
      float fontSize,
      String fps,
      String ping,
      float fpsWidth,
      float pingWidth
   ) {
      float padding = STATS_OUTER_PADDING * scale;
      float textPadding = STATS_TEXT_PADDING * scale;
      float iconGap = STATS_ICON_GAP * scale;
      float sectionGap = STATS_SECTION_GAP * scale;
      float separatorWidth = 2.0F * scale;
      float separatorHeight = (height - padding * SEPARATOR_HEIGHT_PADDING_SCALE) / 2.0F;
      float centerY = y + height / 2.0F;
      float iconY = sg.ExpandablePanelRenderer.iconBaseline(centerY, fontSize);
      float textY = sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize);
      float fpsIconX = x + padding + textPadding;
      float fpsX = fpsIconX + this.fpsIconWidth + iconGap;
      float fpsSuffixX = fpsX + fpsWidth + 1.0F * scale;
      float separatorX = fpsSuffixX + this.fpsSuffixWidth + sectionGap;
      float pingIconX = separatorX + separatorWidth + sectionGap;
      float pingX = pingIconX + this.pingIconWidth + iconGap;
      float pingSuffixX = pingX + pingWidth + 1.0F * scale;
      int iconColor = this.themeRenderer.accentColor(255);
      int textColor = this.themeRenderer.white(255);
      this.panelRenderer
         .clipTransformedRect(
            x + padding,
            y + padding,
            width - padding * 2.0F,
            height - padding * 2.0F
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         separatorX,
         centerY - separatorHeight / 2.0F + 1.0F * (fontSize / BASE_FONT_SIZE),
         separatorWidth,
         separatorHeight,
         0.0F,
         SEPARATOR_COLOR
      );
      Fonts.ICONS_NEW.get(fontSize).drawBatch(iconBatch -> {
         iconBatch.drawStringVerticallyCentered(FPS_ICON, fpsIconX, iconY, iconColor);
         iconBatch.drawStringVerticallyCentered(PING_ICON, pingIconX, iconY, iconColor);
      });
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawBatch(
            textBatch -> {
               this.fpsText
                  .render(
                     textBatch,
                     Fonts.SUS_MEDIUM,
                     fontSize,
                     fps,
                     fpsX,
                     textY,
                     textColor
                  );
               textBatch.drawStringVerticallyCentered(FPS_SUFFIX, fpsSuffixX, textY, SUFFIX_TEXT_COLOR);
               this.pingText
                  .render(
                     textBatch,
                     Fonts.SUS_MEDIUM,
                     fontSize,
                     ping,
                     pingX,
                     textY,
                     textColor
                  );
               textBatch.drawStringVerticallyCentered(PING_SUFFIX, pingSuffixX, textY, SUFFIX_TEXT_COLOR);
            }
         );
      this.panelRenderer.clearScissor();
   }

   private float textWidth(Fonts font, String text, float fontSize) {
      return font.get(fontSize).stringWidth(text);
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      float scale = this.getImmediateRenderScale();
      float fontSize = FONT_SIZE * scale;
      this.panelRenderer.setScale(scale);
      sg.HudDragState dragState = this.getDragState();
      String title = IMMEDIATE_TITLE;
      String version = "v" + this.getClientVersion();
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.lastImmediateRefreshMillis >= IMMEDIATE_REFRESH_MILLIS) {
         this.lastImmediateRefreshMillis = nowMillis;
         this.immediateFps = String.valueOf(mc.getFps());
         this.immediatePing = String.valueOf(this.playerPing());
      }

      String fps = this.immediateFps;
      String ping = this.immediatePing;
      if (this.cachedFontSize != fontSize || !title.equals(this.cachedTitle) || !version.equals(this.cachedVersion)) {
         this.cachedFontSize = fontSize;
         this.cachedTitle = title;
         this.cachedVersion = version;
         this.titleWidth = this.textWidth(Fonts.SUS_MEDIUM, title, fontSize);
         this.versionWidth = this.textWidth(Fonts.SUS_MEDIUM, version, fontSize);
         this.fpsSuffixWidth = this.textWidth(Fonts.SUS_MEDIUM, MEASURE_FPS_SUFFIX, fontSize);
         this.pingSuffixWidth = this.textWidth(Fonts.SUS_MEDIUM, MEASURE_PING_SUFFIX, fontSize);
         this.fpsIconWidth = this.textWidth(Fonts.ICONS_NEW, MEASURE_FPS_ICON, fontSize);
         this.pingIconWidth = this.textWidth(Fonts.ICONS_NEW, MEASURE_PING_ICON, fontSize);
      }

      float height = PANEL_HEIGHT * scale;
      float padding = OUTER_PADDING * scale;
      float logoGap = LOGO_TITLE_GAP * scale;
      float panelGap = 2.0F * scale;
      float textPadding = TEXT_PADDING * scale;
      float textGap = TEXT_GAP * scale;
      float sectionGap = SECTION_GAP * scale;
      float logoSize = height - padding * 2.0F;
      float fpsWidth = this.fpsText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, fps);
      float pingWidth = this.pingText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, ping);
      float brandWidth = padding * 2.0F
         + logoSize
         + logoGap
         + textPadding * 2.0F
         + this.titleWidth
         + textGap
         + this.versionWidth;
      float statsWidth = padding * 2.0F
         + textPadding * 2.0F
         + sectionGap * 2.0F
         + 2.0F * scale
         + this.fpsIconWidth
         + textGap
         + fpsWidth
         + 1.0F * scale
         + this.fpsSuffixWidth
         + this.pingIconWidth
         + textGap
         + pingWidth
         + 1.0F * scale
         + this.pingSuffixWidth;
      dragState.resize(brandWidth + panelGap + statsWidth, height);
      this.themeRenderer.updateMaterialStyle(1.0F);
      float x = dragState.getRenderX();
      float y = dragState.getRenderY();
      float statsX = x + brandWidth + panelGap;
      float brandLogoSize = height - padding * 2.0F;
      float titlePanelX = x
         + padding
         + brandLogoSize
         + logoGap;
      float titlePanelWidth = brandWidth
         - brandLogoSize
         - padding * 2.0F
         - logoGap;
      float innerY = y + padding;
      float innerHeight = height - padding * 2.0F;
      float statsPanelWidth = statsWidth;
      this.panelRenderer.drawPanelBoxes(PANEL_RADIUS * scale, boxes -> {
         boxes.addRectangle(x, y, brandWidth, height);
         boxes.addRectangle(statsX, y, statsPanelWidth, height);
      });
      this.panelRenderer
         .drawInnerPanelBoxes(
            INNER_RADIUS * scale,
            boxes -> {
               boxes.addRectangle(titlePanelX, innerY, titlePanelWidth, innerHeight);
               boxes.addRectangle(
                  statsX + padding,
                  innerY,
                  statsPanelWidth - padding * 2.0F,
                  innerHeight
               );
            }
         );
      this.renderBrand(
         x,
         y,
         brandWidth,
         height,
         scale,
         fontSize,
         title,
         version
      );
      this.renderStats(
         statsX,
         y,
         statsWidth,
         height,
         scale,
         fontSize,
         fps,
         ping,
         fpsWidth,
         pingWidth
      );
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      sg.HudDragState dragState = this.getDragState();
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.lastBackendRefreshMillis >= BACKEND_REFRESH_MILLIS || this.backendFps.isEmpty()) {
         this.lastBackendRefreshMillis = nowMillis;
         this.backendFps = String.valueOf(mc.getFps());
         this.backendPing = !mc.isLocalServer() && mc.getConnection() != null ? this.playerPing() : -1;
      }

      float width = this.backendRenderer
         .render(
            backend,
            dragState.getRenderX(),
            dragState.getRenderY(),
            new sg.WatermarkHudRenderer.Data(
               BACKEND_TITLE,
               "v" + this.getClientVersion(),
               this.backendFps,
               this.getBooleanPreference(PING_OPTION_KEY, true) ? this.backendPing : -1,
               sg.PlayerCombatStats.getTotalKills(),
               sg.PlayerCombatStats.getKillStreak()
            )
         );
      dragState.resize(width, this.backendRenderer.height());
   }
}
