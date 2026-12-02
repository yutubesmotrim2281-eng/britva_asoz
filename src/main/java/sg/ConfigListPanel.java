package sg;

import britva.client.config.ModuleConfigSerializer;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;

public final class ConfigListPanel extends sg.ClickGuiPanel {
   private final Map<String, Animation> currentAnimations = new HashMap<>();
   private final Map<String, Animation> hoverAnimations = new HashMap<>();
   private final sg.AnimatedScrollbar scrollbar = new sg.AnimatedScrollbar();
   private List<ModuleConfigSerializer.Info> configs = List.of();
   private sg.ClickGuiLayout.Box box;
   private static final float DRAG_BAR_WIDTH = 3.0F;
   private static final float ROW_RADIUS = 5.0F;
   private static final float HOVER_THRESHOLD = 0.01F;
   private static final float HOVER_RADIUS = 5.0F;
   private static final float HOVER_ALPHA = 7.0F;
   private static final float RENDER_BAR_WIDTH = 3.0F;
   private static final float CLICK_BAR_WIDTH = 3.0F;
   private static final float HEADER_FONT_SIZE = 6.0F;
   private static final String CONFIGS_ICON = "c";
   private static final float HEADER_PADDING = 8.0F;
   private static final String TITLE = "Configs";
   private static final float HEADER_ICON_GAP = 4.0F;
   private static final float CLOSE_ICON_SIZE = 6.0F;
   private static final float CLOSE_BUTTON_SIZE = 10.0F;
   private static final float CLOSE_RIGHT_PADDING = 8.0F;
   private static final String CLOSE_ICON = "L";
   private static final String CLOSE_ICON_MEASURE = "L";
   private static final float CLOSE_ICON_OFFSET_Y = 0.5F;
   private static final float ROW_FONT_SIZE = 6.0F;
   private static final float SUMMARY_HEIGHT = 20.0F;
   private static final String CURRENT_ICON_MEASURE = "f";
   private static final float ROW_OUTLINE_RADIUS = 5.0F;
   private static final float ROW_OUTLINE_THICKNESS = 0.5F;
   private static final float CURRENT_BACKGROUND_THRESHOLD = 0.01F;
   private static final float SUMMARY_RADIUS = 5.0F;
   private static final float SUMMARY_OUTLINE_RADIUS = 5.0F;
   private static final float SUMMARY_OUTLINE_THICKNESS = 0.5F;
   private static final float CURRENT_ICON_THRESHOLD = 0.001F;
   private static final String CURRENT_ICON = "f";
   private static final float CURRENT_ICON_PADDING = 7.0F;
   private static final float CURRENT_ICON_OFFSET_Y = 0.5F;
   private static final float NAME_PADDING = 7.0F;
   private static final float NAME_ICON_GAP = 3.0F;
   private static final float DETAIL_THRESHOLD = 0.01F;
   private static final String PLAYER_ICON = "i";
   private static final float PLAYER_ICON_PADDING = 7.0F;
   private static final float PLAYER_ICON_OFFSET_Y = 0.5F;
   private static final float PLAYER_NAME_PADDING = 16.0F;
   private static final float CREATED_DATE_PADDING = 7.0F;
   private static final float BAR_RESERVED_WIDTH = 3.0F;
   private static final float BAR_CONTENT_GAP = 3.0F;
   private static final float EXPANDED_HEIGHT = 40.0F;
   private static final long ANIMATION_DURATION = 220L;
   private static final long TARGET_ANIMATION_DURATION = 220L;

   private float getMaxScroll(sg.ConfigListPanel.Viewport viewport) {
      float contentHeight = (float)this.configs
         .stream()
         .mapToDouble(config -> this.getRowHeight(config) + this.layout.getColumnGap())
         .sum();
      if (contentHeight > 0.0F) {
         contentHeight -= this.layout.getColumnGap();
      }

      return Math.max(0.0F, contentHeight - viewport.h());
   }

   @Override
   public boolean mouseReleased() {
      return this.scrollbar.mouseReleased();
   }

   private void renderList(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      int alpha
   ) {
      float scale = this.layout.getScale();
      this.box = box;
      sg.ConfigListPanel.Viewport viewport = this.computeViewport(box);
      this.configs.forEach(configToAnimate -> this.animate(this.currentAnimations, configToAnimate.name(), configToAnimate.current() ? 1.0F : 0.0F));
      this.scrollbar.update(this.getMaxScroll(viewport));
      this.layout
         .enableScissor(
            graphics,
            viewport.x(),
            viewport.y(),
            viewport.w(),
            viewport.h()
         );
      float rowY = viewport.y() - this.scrollbar.getScroll();
      List<sg.ConfigListPanel.ConfigRow> visibleRows = new ArrayList<>();
      sg.RoundedRectMeshBatch backgroundBatch = sg.RoundedRectMeshBatch.create();

      for (ModuleConfigSerializer.Info config : this.configs) {
         float rowHeight = this.getRowHeight(config);
         if (rowY + rowHeight >= viewport.y()
            && rowY <= viewport.y() + viewport.h()) {
            boolean hovered = this.layout
               .contains(
                  mouseX,
                  mouseY,
                  viewport.x(),
                  rowY,
                  viewport.w(),
                  rowHeight
               );
            float hoverProgress = this.animate(this.hoverAnimations, config.name(), hovered ? 1.0F : 0.0F);
            backgroundBatch.add(
               viewport.x(),
               rowY,
               viewport.w(),
               rowHeight,
               ROW_RADIUS * scale,
               this.layout.baseSurface(alpha)
            );
            if (hoverProgress > HOVER_THRESHOLD) {
               backgroundBatch.add(
                  viewport.x(),
                  rowY,
                  viewport.w(),
                  rowHeight,
                  HOVER_RADIUS * scale,
                  ColorUtils.argb(255, 255, 255, Math.round(HOVER_ALPHA * hoverProgress))
               );
            }

            visibleRows.add(
               new sg.ConfigListPanel.ConfigRow(
                  config,
                  viewport.x(),
                  rowY,
                  viewport.w(),
                  rowHeight,
                  hoverProgress
               )
            );
         }

         rowY += rowHeight + this.layout.getColumnGap();
      }

      backgroundBatch.flush();

      for (sg.ConfigListPanel.ConfigRow row : visibleRows) {
         this.renderRow(
            row.info(),
            row.x(),
            row.y(),
            row.w(),
            row.h(),
            row.hoverProgress(),
            alpha
         );
      }

      this.layout.disableScissor(graphics);
      this.scrollbar
         .render(
            viewport.y(),
            viewport.h(),
            viewport.barX(),
            RENDER_BAR_WIDTH * this.layout.getScale(),
            this.getMaxScroll(viewport),
            this.layout.secondarySurface(alpha),
            this.layout.panelOutline(alpha)
         );
   }

   private float getAnimationValue(Map<String, Animation> animations, String name) {
      return animations.computeIfAbsent(name, animationKey -> new Animation(Easing.SINE_IN_OUT, ANIMATION_DURATION)).getValue();
   }

   @Override
   public boolean mouseScrolled(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, double scrollAmount) {
      this.configs = ModuleConfigSerializer.getInstance().listConfigs();
      sg.ConfigListPanel.Viewport viewport = this.computeViewport(box);
      return this.scrollbar
         .mouseScrolled(
            this.layout,
            mouseX,
            mouseY,
            scrollAmount,
            viewport.x(),
            viewport.y(),
            viewport.w(),
            viewport.h(),
            this.getMaxScroll(viewport)
         );
   }

   @Override
   public void render(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      this.configs = ModuleConfigSerializer.getInstance().listConfigs();
      int fullAlpha = 255;
      this.layout.getTheme().drawPanel(box.x(), box.y(), box.w(), box.h(), 1.0F);
      this.layout.getTheme().drawSecondaryPanel(box.x(), box.y(), box.w(), this.layout.getHeaderHeight(), 1.0F);
      this.renderHeader(box.x(), box.y(), this.layout.getHeaderHeight(), fullAlpha);
      this.renderCloseButton(box, fullAlpha);
      this.renderList(graphics, box, mouseX, mouseY, fullAlpha);
   }

   private void renderRow(
      ModuleConfigSerializer.Info config,
      float x,
      float y,
      float width,
      float height,
      float hover,
      int alpha
   ) {
      float scale = this.layout.getScale();
      float fontSize = ROW_FONT_SIZE * scale;
      float currentProgress = this.getAnimationValue(this.currentAnimations, config.name());
      float summaryHeight = SUMMARY_HEIGHT * scale;
      int textColor = ColorUtils.lerp(this.layout.subduedTextColor(alpha), this.layout.white(alpha), currentProgress);
      int currentAlpha = Math.round(alpha * currentProgress);
      float currentIconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(CURRENT_ICON_MEASURE);
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         ROW_OUTLINE_RADIUS * scale,
         ColorUtils.lerp(this.layout.secondarySurface(alpha), this.layout.panelOutline(alpha), currentProgress),
         ROW_OUTLINE_THICKNESS * scale
      );
      if (currentProgress > CURRENT_BACKGROUND_THRESHOLD) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            summaryHeight,
            SUMMARY_RADIUS * scale,
            this.layout.secondarySurface(currentAlpha)
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            x,
            y,
            width,
            summaryHeight,
            SUMMARY_OUTLINE_RADIUS * scale,
            this.layout.panelOutline(currentAlpha),
            SUMMARY_OUTLINE_THICKNESS * scale
         );
      }

      if (currentProgress > CURRENT_ICON_THRESHOLD) {
         Fonts.ICONS_NEW
            .get(fontSize)
            .drawStringVerticallyCentered(
               CURRENT_ICON,
               x + CURRENT_ICON_PADDING * scale,
               y + summaryHeight / 2.0F - CURRENT_ICON_OFFSET_Y * scale,
               ColorUtils.withAlpha(textColor, currentAlpha)
            );
      }

      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            config.name(),
            x
               + NAME_PADDING * scale
               + (currentIconWidth + NAME_ICON_GAP * scale) * currentProgress,
            y + summaryHeight / 2.0F,
            textColor
         );
      if (!(currentProgress <= DETAIL_THRESHOLD)) {
         float detailCenterY = y + height - summaryHeight / 2.0F;
         String createdDate = ModuleConfigSerializer.getInstance().formatDate(config.created());
         Fonts.ICONS_NEW
            .get(fontSize)
            .drawStringVerticallyCentered(
               PLAYER_ICON,
               x + PLAYER_ICON_PADDING * scale,
               detailCenterY - PLAYER_ICON_OFFSET_Y * scale,
               ColorUtils.withAlpha(textColor, currentAlpha)
            );
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               config.player(),
               x + PLAYER_NAME_PADDING * scale,
               detailCenterY,
               ColorUtils.withAlpha(textColor, currentAlpha)
            );
         Fonts.SUS_REGULAR
            .get(fontSize)
            .drawStringVerticallyCentered(
               createdDate,
               x
                  + width
                  - CREATED_DATE_PADDING * scale
                  - Fonts.SUS_REGULAR.get(fontSize).stringWidth(createdDate),
               detailCenterY - 1.0F * scale,
               ColorUtils.argb(92, 92, 92, currentAlpha)
            );
      }
   }

   @Override
   public boolean mouseClicked(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int button) {
      if (button != 0) {
         return false;
      }

      this.configs = ModuleConfigSerializer.getInstance().listConfigs();
      sg.ConfigListPanel.Viewport viewport = this.computeViewport(box);
      if (this.scrollbar
         .mouseClicked(
            this.layout,
            mouseX,
            mouseY,
            viewport.y(),
            viewport.h(),
            viewport.barX(),
            CLICK_BAR_WIDTH * this.layout.getScale(),
            viewport.gap(),
            this.getMaxScroll(viewport)
         )) {
         return true;
      }

      if (!this.layout
         .contains(
            mouseX,
            mouseY,
            viewport.x(),
            viewport.y(),
            viewport.w(),
            viewport.h()
         )) {
         return false;
      }

      float rowY = viewport.y() - this.scrollbar.getScroll();

      for (ModuleConfigSerializer.Info config : this.configs) {
         float rowHeight = this.getRowHeight(config);
         if (this.layout
            .contains(
               mouseX,
               mouseY,
               viewport.x(),
               rowY,
               viewport.w(),
               rowHeight
            )) {
            ModuleConfigSerializer.getInstance().load(config.name());
            return true;
         }

         rowY += rowHeight + this.layout.getColumnGap();
      }

      return false;
   }

   private void renderCloseButton(sg.ClickGuiLayout.Box box, int alpha) {
      float scale = this.layout.getScale();
      float iconSize = CLOSE_ICON_SIZE * scale;
      float buttonSize = CLOSE_BUTTON_SIZE * scale;
      float buttonX = box.x()
         + box.w()
         - CLOSE_RIGHT_PADDING * scale
         - buttonSize;
      float buttonY = box.y() + this.layout.getHeaderHeight() / 2.0F - buttonSize / 2.0F;
      Fonts.ICONS_NEW
         .get(iconSize)
         .drawStringVerticallyCentered(
            CLOSE_ICON,
            buttonX + buttonSize / 2.0F - Fonts.ICONS_NEW.get(iconSize).stringWidth(CLOSE_ICON_MEASURE) / 2.0F,
            buttonY + buttonSize / 2.0F - CLOSE_ICON_OFFSET_Y * scale,
            this.layout.subduedTextColor(alpha)
         );
   }

   private float getRowHeight(ModuleConfigSerializer.Info config) {
      float expandedHeight = EXPANDED_HEIGHT * this.layout.getScale();
      return this.layout.getRowHeight() + (expandedHeight - this.layout.getRowHeight()) * this.getAnimationValue(this.currentAnimations, config.name());
   }

   private void renderHeader(float x, float y, float height, int alpha) {
      float scale = this.layout.getScale();
      float fontSize = HEADER_FONT_SIZE * scale;
      String headerIcon = CONFIGS_ICON;
      float textX = x + HEADER_PADDING * scale;
      float textY = y + height / 2.0F - Fonts.SUS_MEDIUM.get(fontSize).fontSize() / 2.0F;
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawString(headerIcon, textX, textY, this.layout.white(alpha));
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(
            TITLE,
            textX
               + Fonts.ICONS_NEW.get(fontSize).stringWidth(headerIcon)
               + HEADER_ICON_GAP * scale,
            textY,
            this.layout.white(alpha)
         );
   }

   private sg.ConfigListPanel.Viewport computeViewport(sg.ClickGuiLayout.Box box) {
      float scale = this.layout.getScale();
      float columnGap = this.layout.getColumnGap();
      float viewportY = box.y() + this.layout.getHeaderHeight() + this.layout.getRowGap();
      float viewportHeight = box.y() + box.h() - this.layout.getRowGap() - viewportY;
      float scrollbarX = box.x() + box.w() - this.layout.getSidePadding() - BAR_RESERVED_WIDTH * scale;
      float viewportWidth = box.w() - this.layout.getSidePadding() * 2.0F - BAR_CONTENT_GAP * scale - columnGap;
      return new sg.ConfigListPanel.Viewport(
         box.x() + this.layout.getSidePadding(),
         viewportY,
         viewportWidth,
         viewportHeight,
         columnGap,
         scrollbarX
      );
   }

   public ConfigListPanel(sg.ClickGuiLayout layout) {
      super(layout);
   }

   @Override
   public boolean mouseDragged(float mouseX, float mouseY, int button) {
      if (button == 0 && this.box != null) {
         sg.ConfigListPanel.Viewport viewport = this.computeViewport(this.box);
         return this.scrollbar
            .mouseDragged(
               viewport.y(), viewport.h(), DRAG_BAR_WIDTH * this.layout.getScale(), mouseY, this.getMaxScroll(viewport)
            );
      } else {
         return false;
      }
   }

   private float animate(Map<String, Animation> animations, String name, float target) {
      Animation animation = animations.computeIfAbsent(
         name, animationKey -> new Animation(Easing.SINE_IN_OUT, TARGET_ANIMATION_DURATION)
      );
      animation.animateTo(target);
      return animation.getValue();
   }

   private record Viewport(float x, float y, float w, float h, float gap, float barX) {
   }

   private record ConfigRow(ModuleConfigSerializer.Info info, float x, float y, float w, float h, float hoverProgress) {
   }
}
