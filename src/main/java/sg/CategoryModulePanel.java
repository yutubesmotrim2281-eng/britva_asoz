package sg;

import britva.client.ui.setting.ModuleSettingsPanel;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.api.Modules;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class CategoryModulePanel extends sg.ClickGuiPanel {
   private final Category category;
   private final int columnIndex;
   private final List<sg.ModuleRow> moduleRows;
   private String search = "";
   private float targetScroll;
   private float animatedScroll;
   private static final float SCROLL_LERP_FACTOR = 0.22F;
   private static final float ROW_VISIBLE_THRESHOLD = 0.01F;
   private static final float UNUSED_ROW_THRESHOLD = 0.01F;
   private static final float HIT_ROW_THRESHOLD = 0.01F;
   private static final float SCROLL_STEP = 18.0F;
   private static final float HEADER_ICON_GAP = 4.0F;
   private static final float HEADER_FONT_SIZE = 6.01F;
   private static final float HEADER_OFFSET_X = 5.0F;
   private static final float MIN_ROW_HEIGHT = 0.01F;

   private void renderCategoryHeader(
      float x, float y, float width, float height, int alpha
   ) {
      float scale = this.layout.getScale();
      float iconGap = HEADER_ICON_GAP * scale;
      float fontSize = HEADER_FONT_SIZE * scale;
      String categoryLabel = this.category.name();
      float iconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(this.category.getIconGlyph());
      float labelWidth = Fonts.SIM.get(fontSize).stringWidth(categoryLabel);
      int textX = Math.round(
            x
               + width / 2.0F
               - (iconWidth + iconGap + labelWidth) / 2.0F
         )
         - Math.round(HEADER_OFFSET_X * scale);
      int textY = Math.round(y + height / 2.0F - fontSize / 2.0F)
         + Math.round(2.0F * scale);
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawString(this.category.getIconGlyph(), textX, textY, ColorUtils.argb(255, 255, 255, alpha));
      Fonts.SIM
         .get(fontSize)
         .drawString(
            categoryLabel,
            Math.round(textX + iconWidth + iconGap),
            textY,
            ColorUtils.argb(255, 255, 255, alpha)
         );
   }

   private boolean containsContentArea(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      float contentTop = box.y() + this.layout.getHeaderHeight() + this.layout.getRowGap();
      float contentBottom = box.y() + box.h() - this.layout.getRowGap();
      return this.layout
         .contains(
            mouseX,
            mouseY,
            box.x() + this.layout.getSidePadding(),
            contentTop,
            box.w() - this.layout.getSidePadding() * 2.0F,
            contentBottom - contentTop
         );
   }

   public sg.ClickGuiLayout.Box getColumnBox(sg.ClickGuiLayout.Area area) {
      return area.box(this.columnIndex);
   }

   public sg.CategoryModulePanel.Hit hitTest(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      if (!this.containsContentArea(box, mouseX, mouseY)) {
         return null;
      }

      float rowWidth = box.w() - this.layout.getSidePadding() * 2.0F;
      float contentBottom = box.y() + box.h() - this.layout.getRowGap();
      float rowY = box.y() + this.layout.getHeaderHeight() + this.layout.getRowGap() - this.animatedScroll;

      for (sg.ModuleRow row : this.moduleRows) {
         if (rowY > contentBottom) {
            return null;
         }

         if (row.hitTest(
            box.x() + this.layout.getSidePadding(),
            rowY,
            rowWidth,
            this.layout.getRowHeight(),
            mouseX,
            mouseY,
            this.search
         )) {
            return new sg.CategoryModulePanel.Hit(
               row.module(), box.x() + this.layout.getSidePadding(), rowY, rowWidth, this.layout.getRowHeight()
            );
         }

         float animatedRowHeight = row.animatedHeight(this.layout.getRowHeight());
         if (animatedRowHeight > HIT_ROW_THRESHOLD) {
            rowY += animatedRowHeight + this.layout.getColumnGap() * animatedRowHeight / this.layout.getRowHeight();
         }
      }

      return null;
   }

   public Module getHoveredModule(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      sg.CategoryModulePanel.Hit hit = this.hitTest(box, mouseX, mouseY);
      return hit == null ? null : hit.mod();
   }

   private float getMaxScroll(sg.ClickGuiLayout.Box box) {
      float contentHeight = 0.0F;

      for (sg.ModuleRow row : this.moduleRows) {
         float animatedRowHeight = row.animatedHeight(this.layout.getRowHeight());
         if (!(animatedRowHeight <= MIN_ROW_HEIGHT)) {
            contentHeight += animatedRowHeight + this.layout.getColumnGap() * animatedRowHeight / this.layout.getRowHeight();
         }
      }

      if (contentHeight > 0.0F) {
         contentHeight -= this.layout.getColumnGap();
      }

      return Math.max(0.0F, contentHeight - (box.h() - this.layout.getHeaderHeight() - this.layout.getRowGap() * 2.0F));
   }

   @Override
   public boolean mouseClicked(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int button) {
      if (button != 0 && button != 1) {
         return false;
      }

      if (!this.containsContentArea(box, mouseX, mouseY)) {
         return false;
      }

      float rowWidth = box.w() - this.layout.getSidePadding() * 2.0F;
      float contentTop = box.y() + this.layout.getHeaderHeight() + this.layout.getRowGap();
      float contentBottom = box.y() + box.h() - this.layout.getRowGap();
      float rowY = contentTop - this.animatedScroll;

      for (sg.ModuleRow row : this.moduleRows) {
         if (rowY > contentBottom) {
            return false;
         }

         if (row.mouseClicked(
            box.x() + this.layout.getSidePadding(),
            rowY,
            rowWidth,
            this.layout.getRowHeight(),
            mouseX,
            mouseY,
            button,
            this.search
         )) {
            return true;
         }

         float animatedRowHeight = row.animatedHeight(this.layout.getRowHeight());
         if (animatedRowHeight > UNUSED_ROW_THRESHOLD) {
            rowY += animatedRowHeight + this.layout.getColumnGap() * animatedRowHeight / this.layout.getRowHeight();
         }
      }

      return false;
   }

   public sg.CategoryModulePanel withSearch(String search) {
      this.search = search == null ? "" : search;
      return this;
   }

   public CategoryModulePanel(Category category, ModuleSettingsPanel settingsPanel, sg.ClickGuiLayout layout) {
      super(layout);
      this.category = category;
      this.columnIndex = category.ordinal();
      this.moduleRows = Modules.getInstance()
         .getByCategory(category)
         .stream()
         .map(module -> new sg.ModuleRow(module, settingsPanel, layout))
         .toList();
   }

   @Override
   public void render(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      int fullAlpha = 255;
      this.layout.getTheme().drawPanel(box.x(), box.y(), box.w(), box.h() + 2.0F, 1.0F);
      this.layout.getTheme().drawSecondaryPanel(box.x(), box.y(), box.w(), this.layout.getHeaderHeight(), 1.0F);
      this.renderCategoryHeader(box.x(), box.y(), box.w(), this.layout.getHeaderHeight(), fullAlpha);
      float contentTop = box.y() + this.layout.getHeaderHeight() + this.layout.getRowGap();
      float contentBottom = box.y() + box.h() - this.layout.getRowGap();
      this.animatedScroll = this.animatedScroll + (this.targetScroll - this.animatedScroll) * SCROLL_LERP_FACTOR;
      float rowWidth = box.w() - this.layout.getSidePadding() * 2.0F;
      this.layout
         .enableScissor(
            graphics,
            box.x() + this.layout.getSidePadding(),
            contentTop,
            rowWidth,
            contentBottom - contentTop
         );
      float rowY = contentTop - this.animatedScroll;
      sg.RoundedRectMeshBatch backgroundBatch = sg.RoundedRectMeshBatch.create();
      sg.RoundedOutlineMeshBatch outlineBatch = sg.RoundedOutlineMeshBatch.create();
      List<sg.CategoryModulePanel.Entry> entries = new ArrayList<>();

      for (sg.ModuleRow row : this.moduleRows) {
         if (rowY > contentBottom) {
            break;
         }

         sg.ModuleRow.RowState state = row.animateAndDrawBackground(
            box.x() + this.layout.getSidePadding(),
            rowY,
            rowWidth,
            this.layout.getRowHeight(),
            mouseX,
            mouseY,
            this.search,
            backgroundBatch,
            outlineBatch
         );
         if (state != null) {
            entries.add(new sg.CategoryModulePanel.Entry(row, state));
            if (state.rowHeight() > ROW_VISIBLE_THRESHOLD) {
               rowY += state.rowHeight() + this.layout.getColumnGap() * state.rowHeight() / this.layout.getRowHeight();
            }
         }
      }

      backgroundBatch.flush();
      outlineBatch.flush();
      sg.RoundedRectMeshBatch overlayBatch = sg.RoundedRectMeshBatch.create();

      for (sg.CategoryModulePanel.Entry overlayEntry : entries) {
         overlayEntry.mod().drawOverlays(overlayEntry.state(), overlayBatch);
      }

      overlayBatch.flush();

      for (sg.CategoryModulePanel.Entry contentEntry : entries) {
         contentEntry.mod().drawContent(contentEntry.state());
      }

      this.layout.disableScissor(graphics);
      float maxScroll = this.getMaxScroll(box);
      this.targetScroll = Mth.clamp(this.targetScroll, 0.0F, maxScroll);
      this.animatedScroll = Mth.clamp(this.animatedScroll, 0.0F, maxScroll);
   }

   @Override
   public boolean mouseScrolled(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, double scrollAmount) {
      if (!this.layout
         .contains(
            mouseX,
            mouseY,
            box.x(),
            box.y(),
            box.w(),
            box.h()
         )) {
         return false;
      }

      this.targetScroll = Mth.clamp(this.targetScroll - (float)scrollAmount * SCROLL_STEP, 0.0F, this.getMaxScroll(box));
      return true;
   }

   private record Entry(sg.ModuleRow mod, sg.ModuleRow.RowState state) {
   }

   public record Hit(Module mod, float x, float y, float w, float h) {
   }
}
