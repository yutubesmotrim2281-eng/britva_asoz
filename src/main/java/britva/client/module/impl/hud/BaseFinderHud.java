package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.module.impl.player.BaseFinder;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import sg.HudUpdate;
import sg.AnimatedHudListWidget;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.ShaderGuiDrawing;

public class BaseFinderHud extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private static final sg.ExpandablePanelRenderer.Config config = new sg.ExpandablePanelRenderer.Config(
      BaseFinderHud.PANEL_RADIUS,
      BaseFinderHud.INNER_RADIUS,
      BaseFinderHud.MIN_PANEL_WIDTH,
      BaseFinderHud.COLLAPSED_HEADER_HEIGHT,
      BaseFinderHud.EXPANDED_HEADER_HEIGHT,
      BaseFinderHud.HEADER_PADDING,
      BaseFinderHud.HEADER_CONTENT_GAP,
      BaseFinderHud.INNER_GAP,
      BaseFinderHud.INNER_SIDE_PADDING,
      BaseFinderHud.INNER_PADDING,
      BaseFinderHud.ROW_HEIGHT,
      1.0F,
      BaseFinderHud.CONTENT_GAP,
      BaseFinderHud.INFO_GAP,
      0.0F
   );
   private static final String ЙЩ = "BaseFinder";
   private static final String Йl = "F";
   private static final int VALUE_TEXT_COLOR = ColorUtils.argb(255, 255, 255, 255);
   private static final int LABEL_TEXT_COLOR = ColorUtils.argb(150, 150, 150, 255);
   private static final int PROGRESS_TRACK_COLOR = ColorUtils.argb(255, 255, 255, 20);
   private static final DecimalFormat countFormatter;
   private final sg.AnimatedHudListWidget listWidget = new sg.AnimatedHudListWidget();
   private final float[] renderedSize = new float[2];
   private static final String MODULE_NAME = "BaseFinderHud";
   private static final float INITIAL_X = 6.0F;
   private static final float INITIAL_Y = 120.0F;
   private static final float INITIAL_WIDTH = 120.0F;
   private static final float INITIAL_HEIGHT = 60.0F;
   private static final float FONT_SIZE = 6.0F;
   private static final String MEASURE_HEADER_TITLE = "BaseFinder";
   private static final String MEASURE_HEADER_ICON = "F";
   private static final String RENDER_HEADER_TITLE = "BaseFinder";
   private static final String RENDER_HEADER_ICON = "F";
   private static final float MIN_INNER_HEIGHT = 0.5F;
   private static final String PROGRESS_LABEL = "прогресс";
   private static final float PROGRESS_PERCENT_SCALE = 100.0F;
   private static final String QUEUE_LABEL = "в очереди";
   private static final String ETA_LABEL = "осталось";
   private static final String CHUNKS_LABEL = "чанков";
   private static final String FOUND_LABEL = "найдено";
   private static final String SKIPPED_LABEL = "пропущено";
   private static final String STOPPED_ETA_TEXT = "—";
   private static final String UNKNOWN_ETA_TEXT = "—";
   private static final String COMPLETE_ETA_TEXT = "готово";
   private static final float PROGRESS_BAR_THICKNESS = 2.5F;
   private static final int BACKEND_LABEL_COLOR = -4210752;
   private static final String BACKEND_QUEUE_LABEL = "в очереди";
   private static final String BACKEND_CHUNKS_LABEL = "чанков";
   private static final String BACKEND_FOUND_LABEL = "найдено";
   private static final String PROGRESS_ROW_KEY = "bar";
   private static final String BACKEND_HEADER_TITLE = "BaseFinder";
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
   private static final String COUNT_PATTERN = "#,###";

   private void renderRow(
      float x,
      float y,
      float width,
      float height,
      float fontSize,
      BaseFinderHud.Row row
   ) {
      float textBaseline = sg.ExpandablePanelRenderer.textBaseline(y + height / 2.0F, fontSize);
      Fonts.SUS_MEDIUM.get(fontSize).drawStringVerticallyCentered(row.label(), x, textBaseline, LABEL_TEXT_COLOR);
      float valueWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(row.value());
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(row.value(), x + width - valueWidth, textBaseline, VALUE_TEXT_COLOR);
   }

   @Override
   protected boolean hasVisibleContent() {
      return BaseFinder.isHudEnabled();
   }

   public BaseFinderHud() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
   }

   private String formatEta(BaseFinder.Stats stats) {
      if (!stats.running()) {
         return STOPPED_ETA_TEXT;
      } else {
         int remainingSeconds = stats.etaSec();
         if (remainingSeconds < 0) {
            return UNKNOWN_ETA_TEXT;
         } else if (remainingSeconds == 0) {
            return COMPLETE_ETA_TEXT;
         } else {
            return remainingSeconds < 60
               ? remainingSeconds + " с"
               : remainingSeconds / 60 + " м " + remainingSeconds % 60 + " с";
         }
      }
   }

   private void renderProgressBar(
      float x,
      float y,
      float width,
      float height,
      float scale,
      float progress
   ) {
      float barHeight = PROGRESS_BAR_THICKNESS * scale;
      float barY = y + height / 2.0F - barHeight / 2.0F;
      float fillWidth = Math.max(barHeight, width * Math.max(0.0F, Math.min(1.0F, progress)));
      sg.ShaderGuiDrawing.Rounded.draw(
         x, barY, width, barHeight, barHeight / 2.0F, PROGRESS_TRACK_COLOR
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         barY,
         fillWidth,
         barHeight,
         barHeight / 2.0F,
         this.themeRenderer.accentColor(255)
      );
   }

   @Override
   public int getIconCode() {
      return 77;
   }

   @Override
   protected boolean bypassesElementSelection() {
      return true;
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      BaseFinder.Stats stats = BaseFinder.stats();
      sg.HudDragState dragState = this.getDragState();
      this.listWidget.beginFrame();

      for (BaseFinderHud.Row row : this.createRows(stats)) {
         sg.AnimatedHudListWidget.Row widgetRow = this.listWidget
            .row(row.label())
            .label(row.label(), BACKEND_LABEL_COLOR)
            .value(row.value());
         if (row.label().equals(BACKEND_QUEUE_LABEL) || row.label().equals(BACKEND_CHUNKS_LABEL)) {
            widgetRow.simpleValue();
         }

         if (row.label().equals(BACKEND_FOUND_LABEL)) {
            widgetRow.flashOnChange(-13312);
         }
      }

      this.listWidget.row(PROGRESS_ROW_KEY).bar(stats.progress());
      this.listWidget
         .render(
            backend, dragState.getRenderX(), dragState.getRenderY(), BACKEND_HEADER_TITLE, 77, this.renderedSize
         );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }

   static {
      DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
      symbols.setGroupingSeparator('.');
      countFormatter = new DecimalFormat(BaseFinderHud.COUNT_PATTERN, symbols);
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      float scale = this.getImmediateRenderScale();
      float fontSize = FONT_SIZE * scale;
      this.panelRenderer.setScale(scale);
      BaseFinder.Stats stats = BaseFinder.stats();
      List<BaseFinderHud.Row> rows = this.createRows(stats);
      sg.HudDragState dragState = this.getDragState();
      sg.ExpandablePanelRenderer.Config panelConfig = config;
      float infoGap = panelConfig.infoGap() * scale;
      float panelWidth = this.panelRenderer.headerWidth(panelConfig, MEASURE_HEADER_TITLE, MEASURE_HEADER_ICON);

      for (BaseFinderHud.Row row : rows) {
         float rowWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(row.label())
            + infoGap
            + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(row.value());
         panelWidth = Math.max(panelWidth, this.panelRenderer.widthWithInnerPadding(panelConfig, rowWidth));
      }

      int rowCount = rows.size() + 1;
      float totalRowGaps = (rowCount - 1) * panelConfig.itemGap() * scale;
      sg.ExpandablePanelRenderer.Frame frame = this.panelRenderer
         .animateFrame(
            dragState,
            panelConfig,
            panelWidth,
            rowCount,
            rowCount,
            totalRowGaps
         );
      this.themeRenderer.updateMaterialStyle(1.0F);
      this.panelRenderer.drawFrame(frame, RENDER_HEADER_TITLE, RENDER_HEADER_ICON);
      if (!(frame.innerH() <= MIN_INNER_HEIGHT)) {
         this.panelRenderer.clipInnerFrame(frame);
         float rowHeight = panelConfig.itemH() * scale;
         float rowY = frame.itemY();

         for (BaseFinderHud.Row row : rows) {
            this.renderRow(
               frame.itemX(),
               rowY,
               frame.itemW(),
               rowHeight,
               fontSize,
               row
            );
            rowY += rowHeight + panelConfig.itemGap() * scale;
         }

         this.renderProgressBar(
            frame.itemX(),
            rowY,
            frame.itemW(),
            rowHeight,
            scale,
            stats.progress()
         );
         this.panelRenderer.clearScissor();
      }
   }

   private List<BaseFinderHud.Row> createRows(BaseFinder.Stats stats) {
      List<BaseFinderHud.Row> rows = new ArrayList<>(5);
      rows.add(new BaseFinderHud.Row(PROGRESS_LABEL, Math.round(stats.progress() * PROGRESS_PERCENT_SCALE) + "%"));
      rows.add(new BaseFinderHud.Row(QUEUE_LABEL, countFormatter.format(stats.queued())));
      rows.add(new BaseFinderHud.Row(ETA_LABEL, this.formatEta(stats)));
      rows.add(new BaseFinderHud.Row(CHUNKS_LABEL, countFormatter.format(stats.chunks())));
      rows.add(new BaseFinderHud.Row(FOUND_LABEL, countFormatter.format(stats.bases())));
      if (stats.missed() > 0) {
         rows.add(new BaseFinderHud.Row(SKIPPED_LABEL, countFormatter.format(stats.missed())));
      }

      return rows;
   }

   private record Row(String label, String value) {
   }
}
