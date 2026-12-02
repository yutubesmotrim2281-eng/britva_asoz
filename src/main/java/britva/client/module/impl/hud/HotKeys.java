package britva.client.module.impl.hud;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import britva.client.util.input.KeyNames;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import sg.HudUpdate;
import sg.RoundedRectMeshBatch;
import sg.HudWidgetContextMenu;
import sg.SlidingTextRenderer;
import sg.HudLabelFormatter;
import sg.AnimatedHudListWidget;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;

public class HotKeys extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private final Map<Module, Animation> revealAnimations = new IdentityHashMap<>();
   private final Map<Module, sg.SlidingTextRenderer> keyTextRenderers = new IdentityHashMap<>();
   private static final sg.ExpandablePanelRenderer.Config config = new sg.ExpandablePanelRenderer.Config(
      HotKeys.PANEL_RADIUS,
      HotKeys.INNER_RADIUS,
      HotKeys.MIN_PANEL_WIDTH,
      HotKeys.COLLAPSED_HEADER_HEIGHT,
      HotKeys.EXPANDED_HEADER_HEIGHT,
      HotKeys.HEADER_PADDING,
      HotKeys.HEADER_CONTENT_GAP,
      HotKeys.INNER_GAP,
      HotKeys.INNER_SIDE_PADDING,
      HotKeys.INNER_PADDING,
      HotKeys.ROW_HEIGHT,
      1.0F,
      HotKeys.CONTENT_GAP,
      HotKeys.INFO_GAP,
      0.0F
   );
   private static final float жO = 1.5F;
   private final Map<Module, HotKeys.WidthCache> widthCache = new IdentityHashMap<>();
   private final sg.AnimatedHudListWidget listWidget = new sg.AnimatedHudListWidget();
   private final float[] renderedSize = new float[2];
   private static final String MODULE_NAME = "Hotkeys";
   private static final float INITIAL_X = 143.0F;
   private static final float INITIAL_Y = 164.0F;
   private static final float INITIAL_WIDTH = 78.0F;
   private static final float INITIAL_HEIGHT = 28.0F;
   private static final String UNKNOWN_KEY_LABEL = "KEY";
   private static final float FONT_SIZE = 6.0F;
   private static final float SEPARATOR_WIDTH = 1.5F;
   private static final String MEASURE_HEADER_TITLE = "HotKeys";
   private static final String MEASURE_HEADER_ICON = "C";
   private static final String RENDER_HEADER_TITLE = "HotKeys";
   private static final String RENDER_HEADER_ICON = "C";
   private static final float ALPHA_SCALE = 255.0F;
   private static final float BASE_FONT_SIZE = 6.0F;
   private static final float SEPARATOR_ALPHA = 20.0F;
   private static final long REVEAL_DURATION_MILLIS = 220L;
   private static final String ICONS_OPTION_KEY = "icons";
   private static final String BACKEND_HEADER_TITLE = "HotKeys";
   private static final String ICONS_OPTION_LABEL = "Значки категорий";
   private static final String ICONS_OPTION_ID = "icons";
   private static final long TEXT_DURATION_MILLIS = 240L;
   private static final float TEXT_SLIDE_DISTANCE = 4.0F;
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

   private String keyLabel(Module module) {
      String label = KeyNames.getInstance().getDisplayName(module.getKeybind());
      return label != null && !label.isEmpty() ? label : UNKNOWN_KEY_LABEL;
   }

   @Override
   protected boolean hasVisibleContent() {
      for (Module module : BritvaClient.getInstance().getModules().getModules()) {
         if (this.isModuleVisible(module)) {
            return true;
         }
      }

      return false;
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      float scale = this.getImmediateRenderScale();
      float fontSize = FONT_SIZE * scale;
      this.panelRenderer.setScale(scale);
      sg.HudDragState dragState = this.getDragState();
      sg.ExpandablePanelRenderer.Config panelConfig = config;
      float separatorWidth = SEPARATOR_WIDTH * scale;
      float separatorHeight = panelConfig.itemH() * scale / 2.0F;
      float gap = panelConfig.gap() * scale;
      float infoGap = panelConfig.infoGap() * scale;
      float panelWidth = this.panelRenderer.headerWidth(panelConfig, MEASURE_HEADER_TITLE, MEASURE_HEADER_ICON);
      float totalProgress = 0.0F;
      float totalGapProgress = 0.0F;
      float previousProgress = 0.0F;
      int rowCount = 0;

      for (Module module : BritvaClient.getInstance().getModules().getModules()) {
         Animation animation = this.revealAnimations.computeIfAbsent(module, measuredRevealModule -> this.createRevealAnimation());
         boolean visible = this.isModuleVisible(module);
         animation.animateTo(visible ? 1.0F : 0.0F);
         float revealProgress = this.panelRenderer.revealProgress(animation, visible, panelConfig);
         if (!(revealProgress <= panelConfig.showAt())) {
            String keyLabel = this.keyLabel(module);
            HotKeys.WidthCache cache = this.measureWidths(module, keyLabel, fontSize);
            panelWidth = Math.max(
               panelWidth,
               this.panelRenderer
                  .widthWithInnerPadding(
                     panelConfig,
                     cache.iconWidth
                        + gap
                        + separatorWidth
                        + gap
                        + cache.nameWidth
                        + infoGap
                        + cache.keyWidth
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
      if (rowCount != 0) {
         float rowY = frame.itemY();
         this.panelRenderer.clipInnerFrame(frame);
         sg.RoundedRectMeshBatch separatorBatch = sg.RoundedRectMeshBatch.create();

         for (Module module : BritvaClient.getInstance().getModules().getModules()) {
            Animation animation = this.revealAnimations.computeIfAbsent(module, renderedRevealModule -> this.createRevealAnimation());
            float revealProgress = this.panelRenderer.revealProgress(animation, this.isModuleVisible(module), panelConfig);
            if (!(revealProgress <= panelConfig.showAt())) {
               String keyLabel = this.keyLabel(module);
               this.renderRow(
                  frame.itemX(),
                  rowY,
                  frame.itemW(),
                  panelConfig.itemH() * scale,
                  separatorWidth,
                  separatorHeight,
                  gap,
                  infoGap,
                  fontSize,
                  module,
                  keyLabel,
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

   @Override
   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      return List.of(this.createBooleanOption(ICONS_OPTION_LABEL, ICONS_OPTION_ID, true));
   }

   private sg.SlidingTextRenderer keyTextRenderer(Module module) {
      return this.keyTextRenderers.computeIfAbsent(module, textModule -> new sg.SlidingTextRenderer(Easing.CUBIC_OUT, TEXT_DURATION_MILLIS, TEXT_SLIDE_DISTANCE));
   }

   private HotKeys.WidthCache measureWidths(Module module, String keyLabel, float fontSize) {
      HotKeys.WidthCache cache = this.widthCache.computeIfAbsent(module, widthModule -> new HotKeys.WidthCache());
      String categoryIcon = module.getCategory().getIconGlyph();
      String moduleName = module.getName();
      if (!categoryIcon.equals(cache.categoryIcon) || cache.fontSize != fontSize) {
         cache.categoryIcon = categoryIcon;
         cache.iconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(categoryIcon);
      }

      if (!moduleName.equals(cache.moduleName) || cache.fontSize != fontSize) {
         cache.moduleName = moduleName;
         cache.nameWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(moduleName);
      }

      if (!keyLabel.equals(cache.keyLabel) || cache.fontSize != fontSize) {
         cache.keyLabel = keyLabel;
         cache.keyWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(keyLabel);
      }

      cache.fontSize = fontSize;
      return cache;
   }

   public HotKeys() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
   }

   private void renderRow(
      float x,
      float y,
      float width,
      float height,
      float separatorWidth,
      float separatorHeight,
      float gap,
      float infoGap,
      float fontSize,
      Module module,
      String keyLabel,
      float revealProgress,
      sg.RoundedRectMeshBatch separatorBatch
   ) {
      float centerY = y + height * revealProgress / 2.0F;
      float textY = sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize);
      float iconY = sg.ExpandablePanelRenderer.iconBaseline(centerY, fontSize);
      float cursorX = x;
      int alphaByte = Math.round(ALPHA_SCALE * revealProgress);
      String categoryIcon = module.getCategory().getIconGlyph();
      String moduleName = module.getName();
      HotKeys.WidthCache cache = this.measureWidths(module, keyLabel, fontSize);
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawStringVerticallyCentered(
            categoryIcon,
            cursorX,
            iconY,
            this.themeRenderer.accentColor(alphaByte)
         );
      cursorX += cache.iconWidth + gap;
      separatorBatch.add(
         cursorX,
         centerY - separatorHeight * revealProgress / 2.0F + 1.0F * (fontSize / BASE_FONT_SIZE),
         separatorWidth,
         separatorHeight * revealProgress,
         0.0F,
         ColorUtils.argb(255, 255, 255, Math.round(SEPARATOR_ALPHA * revealProgress))
      );
      cursorX += separatorWidth + gap;
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            moduleName,
            cursorX,
            textY,
            this.themeRenderer.white(alphaByte)
         );
      this.keyTextRenderer(module)
         .renderRight(
            Fonts.SUS_MEDIUM,
            fontSize,
            keyLabel,
            Math.max(
               cursorX + cache.nameWidth + infoGap + cache.keyWidth,
               x + width
            ),
            textY,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
   }

   private boolean isModuleVisible(Module module) {
      return module != this && BotSessionManager.getInstance().isModuleActiveForControlledSession(module) && module.getKeybind() != -1;
   }

   @Override
   protected boolean canHideWhenInactive() {
      return true;
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      sg.HudDragState dragState = this.getDragState();
      this.listWidget.beginFrame();

      for (Module module : BritvaClient.getInstance().getModules().getModules()) {
         if (this.isModuleVisible(module)) {
            sg.AnimatedHudListWidget.Row row = this.listWidget
               .row(module.getName())
               .label(module.getName())
               .key(sg.HudLabelFormatter.formatKeyName(this.keyLabel(module)));
            if (this.getBooleanPreference(ICONS_OPTION_KEY, true)) {
               row.glyph(sg.HudLabelFormatter.getCategoryIconCode(module.getCategory()));
            }
         }
      }

      this.listWidget
         .render(
            backend, dragState.getRenderX(), dragState.getRenderY(), BACKEND_HEADER_TITLE, 72, this.renderedSize
         );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }

   private Animation createRevealAnimation() {
      return new Animation(Easing.CUBIC_OUT, REVEAL_DURATION_MILLIS);
   }

   @Override
   public int getIconCode() {
      return 72;
   }

   private static final class WidthCache {
      String categoryIcon;
      String moduleName;
      String keyLabel;
      float iconWidth;
      float nameWidth;
      float keyWidth;
      float fontSize;
      private static final float INITIAL_FONT_SIZE = -1.0F;

      private WidthCache() {
         this.fontSize = INITIAL_FONT_SIZE;
      }
   }
}
