package sg;

import britva.client.ui.setting.ModuleSettingsPanel;

import britva.client.bot.BotSessionManager;
import britva.client.module.api.Module;
import britva.client.module.impl.render.ClientStyle;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;

public final class ModuleRow {
   private final Module module;
   private final ModuleSettingsPanel settingsPanel;
   private final sg.ClickGuiLayout layout;
   private final Animation enabledAnimation;
   private final Animation hoverAnimation;
   private final Animation dimmingAnimation;
   private final Animation settingsOpenAnimation;
   private final Animation searchAnimation;
   private static final long ENABLED_DURATION_MILLIS = 220L;
   private static final long HOVER_DURATION_MILLIS = 160L;
   private static final long DIMMING_DURATION_MILLIS = 200L;
   private static final long SETTINGS_OPEN_DURATION_MILLIS = 220L;
   private static final long SEARCH_DURATION_MILLIS = 180L;
   private static final float SEARCH_VISIBLE_THRESHOLD = 0.01F;
   private static final float HOVER_VISIBLE_THRESHOLD = 0.01F;
   private static final float HOVER_CORNER_RADIUS = 5.0F;
   private static final float HOVER_ALPHA = 6.0F;
   private static final float SETTINGS_VISIBLE_THRESHOLD = 0.01F;
   private static final float SETTINGS_CORNER_RADIUS = 5.0F;
   private static final float SETTINGS_ALPHA = 8.0F;
   private static final float DIMMING_VISIBLE_THRESHOLD = 0.01F;
   private static final float DIMMING_CORNER_RADIUS = 5.0F;
   private static final float DIMMING_ALPHA = 88.0F;
   private static final float CLICK_HEIGHT_THRESHOLD = 0.3F;
   private static final float SETTINGS_X_GAP = 5.0F;
   private static final float HOVER_HEIGHT_THRESHOLD = 0.3F;
   private static final float ROW_ALPHA_SCALE = 255.0F;
   private static final float FILL_CORNER_RADIUS = 5.0F;
   private static final float OUTLINE_CORNER_RADIUS = 5.0F;
   private static final float OUTLINE_WIDTH = 0.5F;
   private static final float LABEL_FONT_SIZE = 6.0F;
   private static final float LABEL_X_PADDING = 8.0F;
   private static final float ENABLED_ICON_Y_SHIFT = 0.5F;
   private static final String ENABLED_ICON_WIDTH_GLYPH = "f";
   private static final String ENABLED_ICON_GLYPH = "f";
   private static final float ENABLED_ICON_ALPHA_SCALE = 255.0F;
   private static final float ENABLED_ICON_DIMMING = 0.45F;
   private static final float ENABLED_ICON_LABEL_GAP = 4.0F;
   private static final float STATUS_ICON_SIZE = 6.0F;
   private static final float STATUS_ICON_GAP = 5.0F;
   private static final float STATUS_RIGHT_PADDING = 8.0F;
   private static final float STATUS_Y_SHIFT = 0.5F;
   private static final float STATUS_ALPHA_SCALE = 255.0F;
   private static final float STATUS_DIMMING = 0.35F;
   private static final String BETA_ICON_GLYPH = "j";
   private static final String SETTINGS_ICON_GLYPH = "m";

   private sg.ModuleRow.RowState buildState(
      float x,
      float y,
      float width,
      float height,
      float enabledProgress,
      float hoverProgress,
      float dimmingProgress,
      float settingsOpenProgress,
      float searchProgress,
      sg.RoundedRectMeshBatch fillRenderer,
      sg.RoundedOutlineMeshBatch outlineRenderer
   ) {
      float scale = this.layout.getScale();
      int rowAlpha = Math.round(ROW_ALPHA_SCALE * searchProgress);
      float centerY = y + height / 2.0F;
      float animatedY = centerY - height * searchProgress / 2.0F;
      float animatedHeight = height * searchProgress;
      int textColor = ColorUtils.lerp(this.layout.subduedTextColor(rowAlpha), this.layout.white(rowAlpha), enabledProgress);
      sg.PanelColorPalette darkPalette = this.layout.getTheme().darkPalette();
      sg.PanelColorPalette translucentPalette = this.layout.getTheme().translucentPalette();
      int fillColor = this.layout
         .getTheme()
         .blendStyle(
            darkPalette.interactiveFill(enabledProgress, rowAlpha),
            translucentPalette.interactiveFill(enabledProgress, rowAlpha)
         );
      int outlineColor = this.layout
         .getTheme()
         .blendStyle(
            darkPalette.interactiveOutline(enabledProgress, rowAlpha),
            translucentPalette.interactiveOutline(enabledProgress, rowAlpha)
         );
      fillRenderer.add(
         x,
         animatedY,
         width,
         animatedHeight,
         FILL_CORNER_RADIUS * scale,
         fillColor
      );
      outlineRenderer.add(
         x,
         animatedY,
         width,
         animatedHeight,
         OUTLINE_CORNER_RADIUS * scale,
         outlineColor,
         OUTLINE_WIDTH * scale
      );
      return new sg.ModuleRow.RowState(
         x,
         animatedY,
         width,
         animatedHeight,
         enabledProgress,
         hoverProgress,
         dimmingProgress,
         settingsOpenProgress,
         searchProgress,
         textColor,
         height * searchProgress
      );
   }

   public ModuleRow(Module module, ModuleSettingsPanel settingsPanel, sg.ClickGuiLayout layout) {
      this.enabledAnimation = new Animation(Easing.SINE_IN_OUT, ENABLED_DURATION_MILLIS);
      this.hoverAnimation = new Animation(Easing.SINE_IN_OUT, HOVER_DURATION_MILLIS);
      this.dimmingAnimation = new Animation(Easing.SINE_IN_OUT, DIMMING_DURATION_MILLIS);
      this.settingsOpenAnimation = new Animation(Easing.SINE_IN_OUT, SETTINGS_OPEN_DURATION_MILLIS);
      this.searchAnimation = new Animation(Easing.SINE_IN_OUT, SEARCH_DURATION_MILLIS);
      this.module = module;
      this.settingsPanel = settingsPanel;
      this.layout = layout;
   }

   public sg.ModuleRow.RowState animateAndDrawBackground(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      String searchQuery,
      sg.RoundedRectMeshBatch fillRenderer,
      sg.RoundedOutlineMeshBatch outlineRenderer
   ) {
      this.searchAnimation.animateTo(this.matchesSearch(searchQuery) ? 1.0F : 0.0F);
      float searchProgress = this.searchAnimation.getValue();
      if (searchProgress <= SEARCH_VISIBLE_THRESHOLD) {
         return null;
      }

      boolean hovered = this.layout
         .contains(mouseX, mouseY, x, y, width, height);
      boolean settingsOpen = this.settingsPanel.isOpenFor(this.module);
      boolean dimmed = ClientStyle.shouldDimSettings() && this.settingsPanel.hasActiveOrPendingPanel() && !settingsOpen && !ClientStyle.isGuiBlurEnabled();
      this.hoverAnimation.animateTo(hovered ? 1.0F : 0.0F);
      this.enabledAnimation.animateTo(BotSessionManager.getInstance().isModuleActiveForControlledSession(this.module) ? 1.0F : 0.0F);
      this.dimmingAnimation.animateTo(dimmed ? 1.0F : 0.0F);
      this.settingsOpenAnimation.animateTo(settingsOpen ? 1.0F : 0.0F);
      return this.buildState(
         x,
         y,
         width,
         height,
         this.enabledAnimation.getValue(),
         this.hoverAnimation.getValue(),
         this.dimmingAnimation.getValue(),
         this.settingsOpenAnimation.getValue(),
         searchProgress,
         fillRenderer,
         outlineRenderer
      );
   }

   public boolean isHovered(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      String searchQuery
   ) {
      return this.hitTest(
         x,
         y,
         width,
         height,
         mouseX,
         mouseY,
         searchQuery
      );
   }

   private void drawSettingsIcon(
      float rightX,
      float y,
      float hoverProgress,
      float settingsOpenProgress,
      int alpha,
      float fontSize
   ) {
      String settingsGlyph = SETTINGS_ICON_GLYPH;
      float glyphWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(settingsGlyph);
      float materialStyle = this.layout.getTheme().materialStyleProgress();
      int idleColor = ColorUtils.lerp(
         ColorUtils.argb(51, 51, 51, alpha), ColorUtils.argb(102, 110, 123, alpha), materialStyle
      );
      int hoverColor = ColorUtils.lerp(
         ColorUtils.argb(163, 163, 163, alpha), ColorUtils.argb(199, 202, 206, alpha), materialStyle
      );
      int openColor = ColorUtils.argb(255, 255, 255, alpha);
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawString(
            settingsGlyph,
            rightX - glyphWidth,
            y,
            ColorUtils.lerp(
               ColorUtils.lerp(idleColor, hoverColor, hoverProgress),
               openColor,
               settingsOpenProgress
            )
         );
   }

   private boolean matchesSearch(String searchQuery) {
      return this.module.matchesSearch(searchQuery);
   }

   public Module module() {
      return this.module;
   }

   public float animatedHeight(float height) {
      return height * this.searchAnimation.getValue();
   }

   public boolean hitTest(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      String searchQuery
   ) {
      return this.matchesSearch(searchQuery)
         && this.animatedHeight(height) > HOVER_HEIGHT_THRESHOLD
         && this.layout
            .contains(
               mouseX,
               mouseY,
               x,
               y,
               width,
               this.animatedHeight(height)
            );
   }

   private void drawStatusIcons(
      float x,
      float y,
      float width,
      float height,
      float enabledProgress,
      float dimmingProgress,
      float settingsOpenProgress,
      float searchProgress
   ) {
      float scale = this.layout.getScale();
      float iconSize = STATUS_ICON_SIZE * scale;
      float iconGap = STATUS_ICON_GAP * scale;
      float statusRightX = x + width - STATUS_RIGHT_PADDING * scale;
      float statusY = y
         + height / 2.0F
         - iconSize / 2.0F
         - STATUS_Y_SHIFT * scale;
      int statusAlpha = Math.round(STATUS_ALPHA_SCALE * searchProgress * (1.0F - dimmingProgress * STATUS_DIMMING));
      if (this.module.isBetaOnly()) {
         statusRightX = this.drawBetaIcon(
            statusRightX,
            statusY,
            iconGap,
            enabledProgress,
            statusAlpha,
            iconSize
         );
      }

      if (!this.module.getSettings().isEmpty()) {
         this.drawSettingsIcon(
            statusRightX,
            statusY,
            enabledProgress,
            settingsOpenProgress,
            statusAlpha,
            iconSize
         );
      }
   }

   private void drawLabelAndStatus(
      float x,
      float y,
      float width,
      float height,
      float enabledProgress,
      float dimmingProgress,
      float settingsOpenProgress,
      int textColor,
      float searchProgress
   ) {
      float scale = this.layout.getScale();
      float fontSize = LABEL_FONT_SIZE * scale;
      float labelX = x + LABEL_X_PADDING * scale;
      float enabledIconY = y
         + height / 2.0F
         - ENABLED_ICON_Y_SHIFT * scale
         - fontSize / 2.0F;
      float labelY = y
         + height / 2.0F
         - Fonts.SUS_MEDIUM.get(fontSize).fontSize() / 2.0F;
      float enabledIconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(ENABLED_ICON_WIDTH_GLYPH);
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawString(
            ENABLED_ICON_GLYPH,
            labelX,
            enabledIconY,
            ColorUtils.argb(255, 255, 255, Math.round(ENABLED_ICON_ALPHA_SCALE * enabledProgress * searchProgress * (1.0F - dimmingProgress * ENABLED_ICON_DIMMING)))
         );
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(
            this.module.getName(),
            labelX + (enabledIconWidth + ENABLED_ICON_LABEL_GAP * scale) * enabledProgress,
            labelY,
            textColor
         );
      this.drawStatusIcons(
         x,
         y,
         width,
         height,
         enabledProgress,
         dimmingProgress,
         settingsOpenProgress,
         searchProgress
      );
   }

   public void drawContent(sg.ModuleRow.RowState state) {
      this.drawLabelAndStatus(
         state.x(),
         state.y(),
         state.w(),
         state.h(),
         state.enabledProgress(),
         state.dimmingProgress(),
         state.settingsOpenProgress(),
         state.text(),
         state.searchProgress()
      );
   }

   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      int button,
      String searchQuery
   ) {
      if (!(this.animatedHeight(height) <= CLICK_HEIGHT_THRESHOLD)
         && this.matchesSearch(searchQuery)
         && this.layout
            .contains(
               mouseX,
               mouseY,
               x,
               y,
               width,
               this.animatedHeight(height)
            )) {
         if (button == 0 && !this.settingsPanel.hasActiveOrPendingPanel()) {
            BotSessionManager.getInstance().toggleControlledSessionModule(this.module);
         }

         if (button == 1) {
            this.settingsPanel.open(this.module, x + width + SETTINGS_X_GAP * this.layout.getScale(), y);
         }

         return true;
      } else {
         return false;
      }
   }

   private float drawBetaIcon(
      float rightX,
      float y,
      float iconGap,
      float enabledProgress,
      int alpha,
      float fontSize
   ) {
      String betaGlyph = BETA_ICON_GLYPH;
      float glyphWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(betaGlyph);
      float materialStyle = this.layout.getTheme().materialStyleProgress();
      int idleColor = ColorUtils.lerp(
         ColorUtils.argb(92, 92, 92, alpha), ColorUtils.argb(150, 156, 165, alpha), materialStyle
      );
      int enabledColor = ColorUtils.lerp(
         ColorUtils.argb(252, 179, 153, alpha), ColorUtils.argb(252, 179, 153, alpha), materialStyle
      );
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawString(
            betaGlyph,
            rightX - glyphWidth,
            y,
            ColorUtils.lerp(idleColor, enabledColor, enabledProgress)
         );
      return rightX - glyphWidth - iconGap;
   }

   public void drawOverlays(sg.ModuleRow.RowState state, sg.RoundedRectMeshBatch fillRenderer) {
      if (state.hoverProgress() > HOVER_VISIBLE_THRESHOLD) {
         fillRenderer.add(
            state.x(),
            state.y(),
            state.w(),
            state.h(),
            HOVER_CORNER_RADIUS,
            ColorUtils.argb(255, 255, 255, Math.round(HOVER_ALPHA * state.hoverProgress() * state.searchProgress()))
         );
      }

      if (state.settingsOpenProgress() > SETTINGS_VISIBLE_THRESHOLD) {
         fillRenderer.add(
            state.x(),
            state.y(),
            state.w(),
            state.h(),
            SETTINGS_CORNER_RADIUS,
            ColorUtils.argb(255, 255, 255, Math.round(SETTINGS_ALPHA * state.settingsOpenProgress() * state.searchProgress()))
         );
      }

      if (state.dimmingProgress() > DIMMING_VISIBLE_THRESHOLD) {
         fillRenderer.add(
            state.x(),
            state.y(),
            state.w(),
            state.h(),
            DIMMING_CORNER_RADIUS,
            ColorUtils.argb(0, 0, 0, Math.round(DIMMING_ALPHA * state.dimmingProgress() * state.searchProgress()))
         );
      }
   }

   public record RowState(float x, float y, float w, float h, float enabledProgress, float hoverProgress, float dimmingProgress, float settingsOpenProgress, float searchProgress, int text, float rowHeight) {
   }
}
