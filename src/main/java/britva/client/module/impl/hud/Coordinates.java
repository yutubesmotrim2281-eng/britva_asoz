package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Easing;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.phys.Vec3;
import sg.HudUpdate;
import sg.HudWidgetContextMenu;
import sg.CoordinatesHudRenderer;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.RollingTextRenderer;
import sg.ShaderGuiDrawing;

public class Coordinates extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private final sg.RollingTextRenderer xText = this.createRollingText();
   private final sg.RollingTextRenderer yText = this.createRollingText();
   private final sg.RollingTextRenderer zText = this.createRollingText();
   private final sg.RollingTextRenderer speedText = this.createRollingText();
   private static final DecimalFormat coordinateFormatter;
   private static final int TEXT_COLOR = ColorUtils.argb(255, 255, 255, 255);
   private static final int SEPARATOR_COLOR = ColorUtils.argb(255, 255, 255, 20);
   private float cachedFontSize;
   private float coordinateIconWidth;
   private float speedIconWidth;
   private float xLabelWidth;
   private float yLabelWidth;
   private float zLabelWidth;
   private float speedSuffixWidth;
   private double cachedSpeed;
   private String cachedSpeedText;
   private final sg.CoordinatesHudRenderer backendRenderer;
   private static final String MODULE_NAME = "Coordinates";
   private static final float INITIAL_X = 834.0F;
   private static final float INITIAL_Y = 475.0F;
   private static final float INITIAL_WIDTH = 120.0F;
   private static final float INITIAL_HEIGHT = 18.0F;
   private static final float INITIAL_CACHED_FONT_SIZE = -1.0F;
   private static final String MEASURE_COORDINATE_ICON = "3";
   private static final String MEASURE_SPEED_ICON = "0";
   private static final String MEASURE_X_LABEL = "x";
   private static final String MEASURE_Y_LABEL = "y";
   private static final String MEASURE_Z_LABEL = "z";
   private static final String MEASURE_SPEED_SUFFIX = "bps";
   private static final float FONT_SIZE = 6.0F;
   private static final float OUTER_RADIUS = 8.0F;
   private static final float INNER_RADIUS = 4.5F;
   private static final float OUTER_PADDING = 4.0F;
   private static final float INNER_PADDING = 6.0F;
   private static final float PANEL_HEIGHT = 28.0F;
   private static final float LABEL_GAP = 3.0F;
   private static final float SEPARATOR_WIDTH = 1.5F;
   private static final float SECTION_GAP = 5.0F;
   private static final String COORDINATE_ICON = "3";
   private static final String X_LABEL = "x";
   private static final String Y_LABEL = "y";
   private static final String Z_LABEL = "z";
   private static final String SPEED_ICON = "0";
   private static final String SPEED_SUFFIX = "bps";
   private static final long TEXT_DURATION_MILLIS = 240L;
   private static final double TICKS_PER_SECOND = 20.0;
   private static final String SPEED_PATTERN = "%.1f";
   private static final String SPEED_OPTION_KEY = "speed";
   private static final String BACKEND_SPEED_SUFFIX = "bps";
   private static final float BACKEND_PANEL_HEIGHT = 28.0F;
   private static final String SPEED_OPTION_LABEL = "Скорость";
   private static final String SPEED_OPTION_ID = "speed";
   private static final String COORDINATE_PATTERN = "#,###";

   static {
      DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
      symbols.setGroupingSeparator('.');
      coordinateFormatter = new DecimalFormat(Coordinates.COORDINATE_PATTERN, symbols);
   }

   private void renderGrayscaleLabel(
      String label, float x, float y, int gray, float fontSize
   ) {
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            label,
            x,
            y,
            ColorUtils.argb(gray, gray, gray, 255)
         );
   }

   private String formattedSpeed() {
      Vec3 velocity = mc.player.getDeltaMovement();
      double blocksPerSecond = velocity.horizontalDistance() * TICKS_PER_SECOND;
      if (this.cachedSpeedText == null || Double.doubleToLongBits(blocksPerSecond) != Double.doubleToLongBits(this.cachedSpeed)) {
         this.cachedSpeed = blocksPerSecond;
         this.cachedSpeedText = String.format(Locale.US, SPEED_PATTERN, blocksPerSecond);
      }

      return this.cachedSpeedText;
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      if (mc.player != null) {
         sg.HudDragState dragState = this.getDragState();
         float width = this.backendRenderer
            .render(
               backend,
               dragState.getRenderX(),
               dragState.getRenderY(),
               new sg.CoordinatesHudRenderer.Data(
                  String.valueOf((int)Math.floor(mc.player.getX())),
                  String.valueOf((int)Math.floor(mc.player.getY())),
                  String.valueOf((int)Math.floor(mc.player.getZ())),
                  this.getBooleanPreference(SPEED_OPTION_KEY, true) ? this.formattedSpeed() : "",
                  BACKEND_SPEED_SUFFIX
               )
            );
         dragState.resize(width, BACKEND_PANEL_HEIGHT);
      }
   }

   private void renderIcon(
      String icon, float x, float centerY, float reservedBaseline, float fontSize
   ) {
      float iconY = sg.ExpandablePanelRenderer.iconBaseline(centerY, fontSize);
      Fonts.ICONS_NEW.get(fontSize).drawStringVerticallyCentered(icon, x, iconY, this.themeRenderer.accentColor(255));
   }

   @Override
   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      return List.of(this.createBooleanOption(SPEED_OPTION_LABEL, SPEED_OPTION_ID, true));
   }

   private sg.RollingTextRenderer createRollingText() {
      return new sg.RollingTextRenderer(Easing.CUBIC_OUT, TEXT_DURATION_MILLIS, 2.0F);
   }

   private void renderCoordinatesRow(
      float x,
      float centerY,
      float sectionGap,
      float labelGap,
      float separatorWidth,
      float fontSize,
      String xValue,
      String yValue,
      String zValue,
      String speedValue
   ) {
      float textY = sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize);
      float cursorX = x;
      this.renderIcon(COORDINATE_ICON, cursorX, centerY, textY, fontSize);
      cursorX += this.coordinateIconWidth + sectionGap;
      cursorX = this.renderCoordinateValue(
            X_LABEL,
            this.xLabelWidth,
            this.xText,
            xValue,
            cursorX,
            centerY,
            textY,
            fontSize
         )
         + sectionGap;
      cursorX = this.renderCoordinateValue(
            Y_LABEL,
            this.yLabelWidth,
            this.yText,
            yValue,
            cursorX,
            centerY,
            textY,
            fontSize
         )
         + sectionGap;
      cursorX = this.renderCoordinateValue(
            Z_LABEL,
            this.zLabelWidth,
            this.zText,
            zValue,
            cursorX,
            centerY,
            textY,
            fontSize
         )
         + sectionGap;
      sg.ShaderGuiDrawing.Rounded.draw(
         cursorX, centerY - separatorWidth / 2.0F, labelGap, separatorWidth, 0.0F, SEPARATOR_COLOR
      );
      cursorX += labelGap + sectionGap;
      this.renderIcon(SPEED_ICON, cursorX, centerY, textY, fontSize);
      cursorX += this.speedIconWidth + sectionGap;
      this.speedText.render(Fonts.SUS_MEDIUM, fontSize, speedValue, cursorX, textY, TEXT_COLOR);
      this.renderGrayscaleLabel(
         SPEED_SUFFIX,
         cursorX + this.speedText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, speedValue),
         textY,
         150,
         fontSize
      );
   }

   public Coordinates() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
      this.cachedFontSize = INITIAL_CACHED_FONT_SIZE;
      this.backendRenderer = new sg.CoordinatesHudRenderer();
   }

   private float renderCoordinateValue(
      String label,
      float labelWidth,
      sg.RollingTextRenderer textRenderer,
      String value,
      float x,
      float y,
      float labelGap,
      float fontSize
   ) {
      this.renderGrayscaleLabel(label, x, labelGap, 150, fontSize);
      textRenderer.render(
         Fonts.SUS_MEDIUM, fontSize, value, x + labelWidth, labelGap, TEXT_COLOR
      );
      return x + labelWidth + textRenderer.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, value);
   }

   private float roundPixel(float value) {
      return Math.round(value);
   }

   @Override
   public int getIconCode() {
      return 104;
   }

   private void updateLabelWidths(float fontSize) {
      if (this.cachedFontSize != fontSize) {
         this.cachedFontSize = fontSize;
         this.coordinateIconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(MEASURE_COORDINATE_ICON);
         this.speedIconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(MEASURE_SPEED_ICON);
         this.xLabelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(MEASURE_X_LABEL);
         this.yLabelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(MEASURE_Y_LABEL);
         this.zLabelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(MEASURE_Z_LABEL);
         this.speedSuffixWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(MEASURE_SPEED_SUFFIX);
      }
   }

   private String formatCoordinate(double coordinate) {
      return coordinateFormatter.format(Math.floor(coordinate));
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      if (mc.player != null) {
         float scale = this.getImmediateRenderScale();
         float fontSize = FONT_SIZE * scale;
         this.updateLabelWidths(fontSize);
         sg.HudDragState dragState = this.getDragState();
         float outerRadius = OUTER_RADIUS * scale;
         float innerRadius = INNER_RADIUS * scale;
         float outerPadding = OUTER_PADDING * scale;
         float innerPadding = INNER_PADDING * scale;
         float panelHeight = PANEL_HEIGHT * scale;
         float innerHeight = panelHeight - outerPadding * 2.0F;
         float labelGap = LABEL_GAP * scale;
         float separatorWidth = SEPARATOR_WIDTH * scale;
         float sectionGap = SECTION_GAP * scale;
         String xValue = this.formatCoordinate(mc.player.getX());
         String yValue = this.formatCoordinate(mc.player.getY());
         String zValue = this.formatCoordinate(mc.player.getZ());
         String speedValue = this.formattedSpeed();
         float contentWidth = this.coordinateIconWidth
            + labelGap
            + (this.xLabelWidth + this.xText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, xValue))
            + labelGap
            + (this.yLabelWidth + this.yText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, yValue))
            + labelGap
            + (this.zLabelWidth + this.zText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, zValue))
            + labelGap
            + separatorWidth
            + labelGap
            + this.speedIconWidth
            + labelGap
            + this.speedText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, speedValue)
            + this.speedSuffixWidth;
         float x = dragState.getRenderX();
         float y = dragState.getRenderY();
         float panelWidth = this.roundPixel(outerPadding * 2.0F + innerPadding * 2.0F + contentWidth);
         dragState.resize(panelWidth, panelHeight);
         this.themeRenderer.updateMaterialStyle(1.0F);
         this.panelRenderer
            .drawPanel(x, y, panelWidth, panelHeight, outerRadius);
         this.panelRenderer
            .drawInnerPanel(
               x + outerPadding,
               y + outerPadding,
               panelWidth - outerPadding * 2.0F,
               innerHeight,
               innerRadius
            );
         this.panelRenderer
            .clipTransformedRect(
               x + outerPadding,
               y + outerPadding,
               panelWidth - outerPadding * 2.0F,
               innerHeight
            );
         float centerY = y + panelHeight / 2.0F;
         this.renderCoordinatesRow(
            x + outerPadding + innerPadding,
            centerY,
            labelGap,
            separatorWidth,
            sectionGap,
            fontSize,
            xValue,
            yValue,
            zValue,
            speedValue
         );
         this.panelRenderer.clearScissor();
      }
   }
}
