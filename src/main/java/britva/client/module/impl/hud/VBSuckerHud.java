package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.module.impl.player.VBSucker;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import java.util.ArrayList;
import java.util.List;
import sg.HudUpdate;
import sg.AnimatedHudListWidget;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;

public class VBSuckerHud extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private static final sg.ExpandablePanelRenderer.Config config = new sg.ExpandablePanelRenderer.Config(
      VBSuckerHud.PANEL_RADIUS,
      VBSuckerHud.INNER_RADIUS,
      VBSuckerHud.MIN_PANEL_WIDTH,
      VBSuckerHud.COLLAPSED_HEADER_HEIGHT,
      VBSuckerHud.EXPANDED_HEADER_HEIGHT,
      VBSuckerHud.HEADER_PADDING,
      VBSuckerHud.HEADER_GAP,
      VBSuckerHud.INNER_GAP,
      VBSuckerHud.INNER_SIDE_PADDING,
      VBSuckerHud.INNER_PADDING,
      VBSuckerHud.ROW_HEIGHT,
      1.0F,
      VBSuckerHud.PANEL_GAP,
      VBSuckerHud.INFO_GAP,
      0.0F
   );
   private static final String PANEL_TITLE = "VBSucker";
   private static final String PANEL_ICON = "V";
   private static final int VALUE_COLOR = ColorUtils.argb(255, 255, 255, 255);
   private static final int LABEL_COLOR = ColorUtils.argb(150, 150, 150, 255);
   private final sg.AnimatedHudListWidget listWidget = new sg.AnimatedHudListWidget();
   private final float[] renderedSize = new float[2];
   private static final String MODULE_NAME = "VBSuckerHud";
   private static final float DEFAULT_X = 6.0F;
   private static final float DEFAULT_Y = 190.0F;
   private static final float DEFAULT_WIDTH = 120.0F;
   private static final float DEFAULT_HEIGHT = 60.0F;
   private static final float ROW_FONT_SIZE = 6.0F;
   private static final String MEASURE_HEADER_TITLE = "VBSucker";
   private static final String MEASURE_HEADER_ICON = "V";
   private static final String DRAW_HEADER_TITLE = "VBSucker";
   private static final String DRAW_HEADER_ICON = "V";
   private static final float MIN_INNER_HEIGHT = 0.5F;
   private static final int LIST_LABEL_COLOR = -4210752;
   private static final String LIST_TITLE = "VBSucker";
   private static final float PANEL_RADIUS = 8.0F;
   private static final float INNER_RADIUS = 4.5F;
   private static final float MIN_PANEL_WIDTH = 100.0F;
   private static final float COLLAPSED_HEADER_HEIGHT = 18.0F;
   private static final float EXPANDED_HEADER_HEIGHT = 14.0F;
   private static final float HEADER_PADDING = 6.0F;
   private static final float HEADER_GAP = 4.0F;
   private static final float INNER_GAP = 4.0F;
   private static final float INNER_SIDE_PADDING = 6.0F;
   private static final float INNER_PADDING = 4.0F;
   private static final float ROW_HEIGHT = 10.0F;
   private static final float PANEL_GAP = 4.0F;
   private static final float INFO_GAP = 10.0F;

   @Override
   protected boolean hasVisibleContent() {
      return VBSucker.isHudEnabled();
   }

   @Override
   protected boolean bypassesElementSelection() {
      return true;
   }

   @Override
   public int getIconCode() {
      return 83;
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      float scale = this.getImmediateRenderScale();
      float fontSize = ROW_FONT_SIZE * scale;
      this.panelRenderer.setScale(scale);
      List<VBSuckerHud.Row> rows = this.collectRows();
      if (!rows.isEmpty()) {
         sg.HudDragState dragState = this.getDragState();
         sg.ExpandablePanelRenderer.Config panelConfig = config;
         float infoGap = panelConfig.infoGap() * scale;
         float panelWidth = this.panelRenderer.headerWidth(panelConfig, MEASURE_HEADER_TITLE, MEASURE_HEADER_ICON);

         for (VBSuckerHud.Row measuredRow : rows) {
            float rowWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(measuredRow.label())
               + infoGap
               + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(measuredRow.value());
            panelWidth = Math.max(panelWidth, this.panelRenderer.widthWithInnerPadding(panelConfig, rowWidth));
         }

         int rowCount = rows.size();
         float rowGapsHeight = (rowCount - 1) * panelConfig.itemGap() * scale;
         sg.ExpandablePanelRenderer.Frame frame = this.panelRenderer
            .animateFrame(
               dragState,
               panelConfig,
               panelWidth,
               rowCount,
               rowCount,
               rowGapsHeight
            );
         this.themeRenderer.updateMaterialStyle(1.0F);
         this.panelRenderer.drawFrame(frame, DRAW_HEADER_TITLE, DRAW_HEADER_ICON);
         if (!(frame.innerH() <= MIN_INNER_HEIGHT)) {
            this.panelRenderer.clipInnerFrame(frame);
            float rowHeight = panelConfig.itemH() * scale;
            float rowY = frame.itemY();

            for (VBSuckerHud.Row row : rows) {
               this.drawRow(
                  frame.itemX(),
                  rowY,
                  frame.itemW(),
                  rowHeight,
                  fontSize,
                  row
               );
               rowY += rowHeight + panelConfig.itemGap() * scale;
            }

            this.panelRenderer.clearScissor();
         }
      }
   }

   private List<VBSuckerHud.Row> collectRows() {
      List<String> lines = VBSucker.getHudLines();
      List<VBSuckerHud.Row> rows = new ArrayList<>(lines.size());

      for (String line : lines) {
         int colonIndex = line.indexOf(58);
         if (colonIndex > 0 && colonIndex + 1 < line.length()) {
            rows.add(
               new VBSuckerHud.Row(
                  line.substring(0, colonIndex).trim(),
                  line.substring(colonIndex + 1).trim()
               )
            );
         } else {
            rows.add(new VBSuckerHud.Row("", line.trim()));
         }
      }

      return rows;
   }

   private void drawRow(
      float x,
      float y,
      float width,
      float height,
      float fontSize,
      VBSuckerHud.Row row
   ) {
      float baselineY = sg.ExpandablePanelRenderer.textBaseline(y + height / 2.0F, fontSize);
      if (!row.label().isEmpty()) {
         Fonts.SUS_MEDIUM.get(fontSize).drawStringVerticallyCentered(row.label(), x, baselineY, LABEL_COLOR);
      }

      float valueWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(row.value());
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(row.value(), x + width - valueWidth, baselineY, VALUE_COLOR);
   }

   public VBSuckerHud() {
      super(MODULE_NAME, Category.Render, -1, DEFAULT_X, DEFAULT_Y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      sg.HudDragState dragState = this.getDragState();
      this.listWidget.beginFrame();
      int lineIndex = 0;

      for (VBSuckerHud.Row row : this.collectRows()) {
         if (row.label().isEmpty()) {
            this.listWidget.row("line" + lineIndex++).label(row.value());
         } else {
            this.listWidget
               .row(row.label())
               .label(row.label(), LIST_LABEL_COLOR)
               .value(row.value())
               .simpleValue();
         }
      }

      this.listWidget
         .render(
            backend, dragState.getRenderX(), dragState.getRenderY(), LIST_TITLE, 83, this.renderedSize
         );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }

   private record Row(String label, String value) {
   }
}
