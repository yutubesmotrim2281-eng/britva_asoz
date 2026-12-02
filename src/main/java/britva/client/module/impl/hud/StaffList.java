package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;
import sg.HudUpdate;
import sg.RoundedRectMeshBatch;
import sg.StaffConfigStore;
import sg.AnimatedHudListWidget;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.ShaderGuiDrawing;

public class StaffList extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private final Map<String, Animation> revealAnimations = new LinkedHashMap<>();
   private final Map<String, StaffList.Row> previousRows = new LinkedHashMap<>();
   private static final sg.ExpandablePanelRenderer.Config config = new sg.ExpandablePanelRenderer.Config(
      StaffList.PANEL_RADIUS,
      StaffList.INNER_RADIUS,
      StaffList.MIN_PANEL_WIDTH,
      StaffList.COLLAPSED_HEADER_HEIGHT,
      StaffList.EXPANDED_HEADER_HEIGHT,
      StaffList.HEADER_PADDING,
      StaffList.HEADER_CONTENT_GAP,
      StaffList.INNER_GAP,
      StaffList.INNER_SIDE_PADDING,
      StaffList.INNER_PADDING,
      StaffList.ROW_HEIGHT,
      1.0F,
      StaffList.CONTENT_GAP,
      StaffList.INFO_GAP,
      0.0F
   );
   private static final float Б弟 = 64.0F;
   private static final float Бт = 0.125F;
   private static final float Б7 = 0.25F;
   private static final float Бщ = 0.625F;
   private static final float БЖ = 0.75F;
   public static boolean hasOnlineStaff = false;
   private static final long ЬН = 100000000L;
   private final Map<String, StaffList.Row> cachedRows = new LinkedHashMap<>();
   private final Map<String, PlayerInfo> onlinePlayersByLowerName = new HashMap<>();
   private long lastRefreshNanos;
   private boolean cacheInitialized;
   private final sg.AnimatedHudListWidget listWidget = new sg.AnimatedHudListWidget();
   private final float[] renderedSize = new float[2];
   private static final String MODULE_NAME = "StaffList";
   private static final float INITIAL_X = 617.0F;
   private static final float INITIAL_Y = 164.0F;
   private static final float INITIAL_WIDTH = 78.0F;
   private static final float INITIAL_HEIGHT = 28.0F;
   private static final float FONT_SIZE = 6.0F;
   private static final float HEAD_SIZE = 8.0F;
   private static final float SEPARATOR_WIDTH = 1.5F;
   private static final String MEASURE_HEADER_TITLE = "StaffList";
   private static final String MEASURE_HEADER_ICON = "J";
   private static final String RENDER_HEADER_TITLE = "StaffList";
   private static final String RENDER_HEADER_ICON = "J";
   private static final long REFRESH_INTERVAL_NANOS = 100000000L;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float HEAD_RADIUS = 3.0F;
   private static final float BASE_FONT_SIZE = 6.0F;
   private static final float SEPARATOR_ALPHA = 20.0F;
   private static final float FACE_U0 = 0.125F;
   private static final float FACE_V0 = 0.125F;
   private static final float FACE_U1 = 0.25F;
   private static final float FACE_V1 = 0.25F;
   private static final float HAT_U0 = 0.625F;
   private static final float HAT_V0 = 0.125F;
   private static final float HAT_U1 = 0.75F;
   private static final float HAT_V1 = 0.25F;
   private static final long REVEAL_DURATION_MILLIS = 220L;
   private static final int BACKEND_STATUS_COLOR = -11740828;
   private static final String BACKEND_HEADER_TITLE = "StaffList";
   private static final float PANEL_RADIUS = 8.0F;
   private static final float INNER_RADIUS = 4.5F;
   private static final float MIN_PANEL_WIDTH = 100.0F;
   private static final float COLLAPSED_HEADER_HEIGHT = 18.0F;
   private static final float EXPANDED_HEADER_HEIGHT = 14.0F;
   private static final float HEADER_PADDING = 6.0F;
   private static final float HEADER_CONTENT_GAP = 4.0F;
   private static final float INNER_GAP = 4.0F;
   private static final float INNER_SIDE_PADDING = 6.0F;
   private static final float INNER_PADDING = 4.0F;
   private static final float ROW_HEIGHT = 10.0F;
   private static final float CONTENT_GAP = 4.0F;
   private static final float INFO_GAP = 10.0F;

   private float measureRowWidth(
      sg.ExpandablePanelRenderer.Config panelConfig,
      StaffList.Row row,
      float headSize,
      float separatorWidth,
      float gap,
      float fontSize
   ) {
      return this.panelRenderer
         .widthWithInnerPadding(
            panelConfig,
            headSize
               + gap
               + separatorWidth
               + gap
               + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(row.name())
         );
   }

   @Override
   protected boolean canHideWhenInactive() {
      return true;
   }

   private Map<String, StaffList.Row> onlineStaffRows() {
      long nowNanos = System.nanoTime();
      if (this.cacheInitialized && nowNanos - this.lastRefreshNanos < REFRESH_INTERVAL_NANOS) {
         return this.cachedRows;
      }

      this.lastRefreshNanos = nowNanos;
      this.cacheInitialized = true;
      this.cachedRows.clear();
      if (mc.getConnection() == null) {
         hasOnlineStaff = false;
         return this.cachedRows;
      }

      this.onlinePlayersByLowerName.clear();

      for (PlayerInfo playerInfo : mc.getConnection().getListedOnlinePlayers()) {
         String playerName = playerInfo.getProfile().getName();
         if (playerName != null) {
            this.onlinePlayersByLowerName.put(playerName.toLowerCase(Locale.ROOT), playerInfo);
         }
      }

      for (sg.StaffConfigStore.Entry staffEntry : sg.StaffConfigStore.getInstance().getEntries()) {
         this.appendOnlineStaff(this.cachedRows, staffEntry);
      }

      hasOnlineStaff = !this.cachedRows.isEmpty();
      return this.cachedRows;
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      float scale = this.getImmediateRenderScale();
      float fontSize = FONT_SIZE * scale;
      this.panelRenderer.setScale(scale);
      sg.HudDragState dragState = this.getDragState();
      sg.ExpandablePanelRenderer.Config panelConfig = config;
      float headSize = HEAD_SIZE * scale;
      float separatorWidth = SEPARATOR_WIDTH * scale;
      float separatorHeight = panelConfig.itemH() * scale / 2.0F;
      float gap = panelConfig.gap() * scale;
      Map<String, StaffList.Row> currentRows = this.onlineStaffRows();
      float panelWidth = this.panelRenderer.headerWidth(panelConfig, MEASURE_HEADER_TITLE, MEASURE_HEADER_ICON);
      float totalProgress = 0.0F;
      float totalGapProgress = 0.0F;
      float previousProgress = 0.0F;
      int rowCount = 0;

      for (String name : currentRows.keySet()) {
         this.revealAnimations.computeIfAbsent(name, staffRevealName -> this.createRevealAnimation());
      }

      for (Entry<String, Animation> animationEntry : this.revealAnimations.entrySet()) {
         String name = animationEntry.getKey();
         Animation animation = animationEntry.getValue();
         boolean online = currentRows.containsKey(name);
         animation.animateTo(online ? 1.0F : 0.0F);
         float revealProgress = this.panelRenderer.revealProgress(animation, online, panelConfig);
         if (!(revealProgress <= panelConfig.showAt())) {
            StaffList.Row row = online
               ? currentRows.get(name)
               : this.previousRows.get(name);
            if (row != null) {
               panelWidth = Math.max(
                  panelWidth,
                  this.measureRowWidth(
                     panelConfig,
                     row,
                     headSize,
                     separatorWidth,
                     gap,
                     fontSize
                  )
               );
               totalProgress += revealProgress;
               if (rowCount > 0) {
                  totalGapProgress += previousProgress;
               }

               previousProgress = revealProgress;
               rowCount++;
            }
         }
      }

      sg.ExpandablePanelRenderer.Frame frame = this.panelRenderer
         .animateFrame(
            dragState,
            panelConfig,
            panelWidth,
            rowCount,
            totalProgress,
            totalGapProgress
         );
      this.themeRenderer.updateMaterialStyle(1.0F);
      this.panelRenderer.drawFrame(frame, RENDER_HEADER_TITLE, RENDER_HEADER_ICON);
      if (mc.player != null && rowCount != 0) {
         float rowY = frame.itemY();
         this.panelRenderer.clipInnerFrame(frame);
         sg.RoundedRectMeshBatch separatorBatch = sg.RoundedRectMeshBatch.create();

         for (Entry<String, Animation> animationEntry : this.revealAnimations.entrySet()) {
            String name = animationEntry.getKey();
            Animation animation = animationEntry.getValue();
            float revealProgress = this.panelRenderer
               .revealProgress(animation, currentRows.containsKey(name), panelConfig);
            if (!(revealProgress <= panelConfig.showAt()) && this.previousRows.get(name) != null) {
               StaffList.Row row = currentRows.getOrDefault(
                  name, this.previousRows.get(name)
               );
               this.renderRow(
                  frame.itemX(),
                  rowY,
                  panelConfig.itemH() * scale,
                  headSize,
                  separatorWidth,
                  separatorHeight,
                  gap,
                  fontSize,
                  row,
                  revealProgress,
                  separatorBatch
               );
               rowY += panelConfig.itemH() * scale * revealProgress
                  + panelConfig.itemGap() * scale * revealProgress;
            }
         }

         separatorBatch.flush();
         this.panelRenderer.clearScissor();
      }
   }

   private void renderRow(
      float x,
      float y,
      float height,
      float headSize,
      float separatorWidth,
      float separatorHeight,
      float gap,
      float fontSize,
      StaffList.Row row,
      float revealProgress,
      sg.RoundedRectMeshBatch separatorBatch
   ) {
      float centerY = y + height * revealProgress / 2.0F;
      float textY = sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize);
      float cursorX = x;
      int alphaByte = Math.round(ALPHA_SCALE * revealProgress);
      int textureId = mc.getTextureManager().getTexture(row.skin()).getId();
      String name = row.name();
      this.renderPlayerHead(
         textureId,
         cursorX,
         centerY - headSize / 2.0F,
         headSize,
         HEAD_RADIUS * (fontSize / BASE_FONT_SIZE),
         alphaByte
      );
      cursorX += headSize + gap;
      separatorBatch.add(
         cursorX,
         centerY - separatorHeight * revealProgress / 2.0F,
         separatorWidth,
         separatorHeight * revealProgress,
         0.0F,
         ColorUtils.argb(255, 255, 255, Math.round(SEPARATOR_ALPHA * revealProgress))
      );
      cursorX += separatorWidth + gap;
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(name, cursorX, textY, this.themeRenderer.white(alphaByte));
   }

   private void renderPlayerHead(
      int textureId,
      float x,
      float y,
      float size,
      float radius,
      int alphaByte
   ) {
      int tint = ColorUtils.argb(255, 255, 255, alphaByte);
      sg.ShaderGuiDrawing.RoundedTexture.draw(
         textureId,
         x,
         y,
         size,
         size,
         radius,
         tint,
         FACE_U0,
         FACE_V0,
         FACE_U1,
         FACE_V1
      );
      sg.ShaderGuiDrawing.RoundedTexture.draw(
         textureId,
         x,
         y,
         size,
         size,
         radius,
         tint,
         HAT_U0,
         HAT_V0,
         HAT_U1,
         HAT_V1
      );
   }

   @Override
   public int getIconCode() {
      return 79;
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      sg.HudDragState dragState = this.getDragState();
      this.listWidget.beginFrame();
      if (mc.player != null) {
         for (Entry<String, StaffList.Row> entry : this.onlineStaffRows().entrySet()) {
            StaffList.Row row = entry.getValue();
            this.listWidget
               .row(entry.getKey())
               .face(row.skin())
               .label(row.name())
               .statusDot(BACKEND_STATUS_COLOR);
         }
      }

      this.listWidget
         .render(
            backend, dragState.getRenderX(), dragState.getRenderY(), BACKEND_HEADER_TITLE, 79, this.renderedSize
         );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }

   private Animation createRevealAnimation() {
      return new Animation(Easing.CUBIC_OUT, REVEAL_DURATION_MILLIS);
   }

   @Override
   protected boolean hasVisibleContent() {
      return !this.onlineStaffRows().isEmpty();
   }

   private void appendOnlineStaff(Map<String, StaffList.Row> rows, sg.StaffConfigStore.Entry staffEntry) {
      String configuredName = staffEntry.getName();
      if (configuredName != null) {
         PlayerInfo playerInfo = this.onlinePlayersByLowerName.get(configuredName.toLowerCase(Locale.ROOT));
         if (playerInfo != null) {
            String actualName = playerInfo.getProfile().getName();
            String lowerName = actualName.toLowerCase(Locale.ROOT);
            StaffList.Row row = new StaffList.Row(actualName, playerInfo.getSkin().texture());
            rows.put(lowerName, row);
            this.previousRows.put(lowerName, row);
         }
      }
   }

   public StaffList() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
   }

   private record Row(String name, ResourceLocation skin) {
   }
}
