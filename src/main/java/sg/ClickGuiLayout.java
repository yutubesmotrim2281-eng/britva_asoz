package sg;

import britva.client.render.GuiTransform;
import britva.client.ui.theme.ThemeRenderer;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2f;

public final class ClickGuiLayout {
   private final float baseColumnWidth;
   private final float baseColumnHeight;
   private final float baseHeaderHeight;
   private final float baseRowHeight;
   private final float baseColumnGap;
   private final float baseRowGap;
   private final float baseSidePadding;
   private final ThemeRenderer theme;
   private float scale;
   private static final float к9 = 5.0F;
   private static final float BASE_COLUMN_WIDTH = 122.0F;
   private static final float BASE_COLUMN_HEIGHT = 352.0F;
   private static final float BASE_HEADER_HEIGHT = 25.0F;
   private static final float BASE_ROW_HEIGHT = 22.0F;
   private static final float BASE_COLUMN_GAP = 3.0F;
   private static final float BASE_ROW_GAP = 3.0F;
   private static final float BASE_SIDE_PADDING = 4.0F;
   private static final float COLUMN_WIDTH = 122.0F;
   private static final float COLUMN_HEIGHT = 352.0F;
   private static final float HEADER_HEIGHT = 25.0F;
   private static final float ROW_HEIGHT = 22.0F;
   private static final float COLUMN_GAP = 3.0F;
   private static final float ROW_GAP = 3.0F;
   private static final float SIDE_PADDING = 4.0F;
   private static final float NARROW_PANEL_WIDTH = 160.0F;
   private static final float WIDE_DIALOG_WIDTH = 366.0F;
   private static final float WIDE_DIALOG_HEIGHT = 347.0F;
   private static final float COMPACT_DIALOG_WIDTH = 220.0F;
   private static final float COMPACT_DIALOG_HEIGHT = 170.0F;
   private static final float BOTTOM_BAR_WIDTH = 87.0F;
   private static final float BOTTOM_BAR_HEIGHT = 24.0F;
   private static final float BOTTOM_BAR_GAP = 5.0F;
   private static final float BOTTOM_BAR_OFFSET_Y = 8.0F;
   private static final float ADJACENT_BUTTON_GAP = 5.0F;

   public sg.ClickGuiLayout.Box compactDialogBox(sg.ClickGuiLayout.Area area) {
      float dialogWidth = COMPACT_DIALOG_WIDTH * this.scale;
      float dialogHeight = COMPACT_DIALOG_HEIGHT * this.scale;
      return new sg.ClickGuiLayout.Box(
         Math.round(area.cx() - dialogWidth / 2.0F),
         Math.round(area.cy() - dialogHeight / 2.0F),
         dialogWidth,
         dialogHeight
      );
   }

   public void enableScissor(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height
   ) {
      graphics.flush();
      Matrix3x2f guiMatrix = GuiTransform.getMatrix();
      float transformedLeft = GuiTransform.isActive()
         ? x * guiMatrix.m00() + guiMatrix.m20()
         : x;
      float transformedTop = GuiTransform.isActive()
         ? y * guiMatrix.m11() + guiMatrix.m21()
         : y;
      float transformedRight = GuiTransform.isActive()
         ? (x + width) * guiMatrix.m00() + guiMatrix.m20()
         : x + width;
      float transformedBottom = GuiTransform.isActive()
         ? (y + height) * guiMatrix.m11() + guiMatrix.m21()
         : y + height;
      this.applyPixelScissor(
         Math.min(transformedLeft, transformedRight),
         Math.min(transformedTop, transformedBottom),
         Math.max(transformedLeft, transformedRight),
         Math.max(transformedTop, transformedBottom)
      );
   }

   public float getRowGap() {
      return ROW_GAP * this.scale;
   }

   public int baseSurface(int alpha) {
      return this.theme.baseSurface(alpha);
   }

   public sg.ClickGuiLayout.Box adjacentButtonBox(sg.ClickGuiLayout.Area area) {
      sg.ClickGuiLayout.Box bottomBar = this.bottomBarBox(area);
      return new sg.ClickGuiLayout.Box(
         bottomBar.x() + bottomBar.w() + ADJACENT_BUTTON_GAP * this.scale,
         bottomBar.y(),
         bottomBar.h(),
         bottomBar.h()
      );
   }

   public boolean contains(
      float mouseX,
      float mouseY,
      float x,
      float y,
      float width,
      float height
   ) {
      return mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + height;
   }

   public float getColumnHeight() {
      return COLUMN_HEIGHT * this.scale;
   }

   public int white(int alpha) {
      return this.theme.white(alpha);
   }

   public int secondarySurface(int alpha) {
      return this.theme.secondarySurface(alpha);
   }

   public ThemeRenderer getTheme() {
      return this.theme;
   }

   public int subduedTextColor(int alpha) {
      return this.theme.subduedTextColor(alpha);
   }

   private void applyPixelScissor(float left, float top, float right, float bottom) {
      Window window = Minecraft.getInstance().getWindow();
      float guiScale = (float)window.getGuiScale();
      int pixelX = (int)Math.floor(left * guiScale);
      int pixelY = (int)Math.floor(window.getHeight() - bottom * guiScale);
      int pixelWidth = (int)Math.ceil(right * guiScale) - pixelX;
      int pixelHeight = (int)Math.ceil(bottom * guiScale)
         - (int)Math.floor(top * guiScale);
      RenderSystem.enableScissor(
         pixelX, pixelY, Math.max(0, pixelWidth), Math.max(0, pixelHeight)
      );
   }

   public float getColumnGap() {
      return COLUMN_GAP * this.scale;
   }

   public float scaled(float value) {
      return value * this.scale;
   }

   public float getColumnWidth() {
      return COLUMN_WIDTH * this.scale;
   }

   public sg.ClickGuiLayout.Box wideDialogBox(sg.ClickGuiLayout.Area area) {
      float dialogWidth = WIDE_DIALOG_WIDTH * this.scale;
      float dialogHeight = WIDE_DIALOG_HEIGHT * this.scale;
      return new sg.ClickGuiLayout.Box(
         Math.round(area.cx() - dialogWidth / 2.0F),
         Math.round(area.cy() - dialogHeight / 2.0F),
         dialogWidth,
         dialogHeight
      );
   }

   public void setScale(float scale) {
      this.scale = scale;
   }

   public int panelOutline(int alpha) {
      return this.theme.panelOutline(alpha);
   }

   public float getRowHeight() {
      return ROW_HEIGHT * this.scale;
   }

   public sg.ClickGuiLayout.Area columnArea(float screenWidth, float screenHeight, int columnCount) {
      float columnWidth = this.getColumnWidth();
      float columnHeight = this.getColumnHeight();
      float columnGap = this.getColumnGap();
      float totalWidth = columnWidth * columnCount + columnGap * (columnCount - 1);
      return new sg.ClickGuiLayout.Area(
         Math.round(screenWidth / 2.0F - totalWidth / 2.0F),
         Math.round(screenHeight / 2.0F - columnHeight / 2.0F),
         columnWidth,
         columnHeight,
         columnGap,
         totalWidth
      );
   }

   public float getScale() {
      return this.scale;
   }

   public float getSidePadding() {
      return SIDE_PADDING * this.scale;
   }

   public void disableScissor(GuiGraphics graphics) {
      graphics.flush();
      RenderSystem.disableScissor();
   }

   public ClickGuiLayout() {
      this.baseColumnWidth = BASE_COLUMN_WIDTH;
      this.baseColumnHeight = BASE_COLUMN_HEIGHT;
      this.baseHeaderHeight = BASE_HEADER_HEIGHT;
      this.baseRowHeight = BASE_ROW_HEIGHT;
      this.baseColumnGap = BASE_COLUMN_GAP;
      this.baseRowGap = BASE_ROW_GAP;
      this.baseSidePadding = BASE_SIDE_PADDING;
      this.theme = new ThemeRenderer();
      this.scale = 1.0F;
   }

   public sg.ClickGuiLayout.Box bottomBarBox(sg.ClickGuiLayout.Area area) {
      float barWidth = BOTTOM_BAR_WIDTH * this.scale;
      float barHeight = BOTTOM_BAR_HEIGHT * this.scale;
      float combinedWidth = barWidth + BOTTOM_BAR_GAP * this.scale + barHeight;
      return new sg.ClickGuiLayout.Box(
         area.cx() - combinedWidth / 2.0F,
         area.y() + area.h() + BOTTOM_BAR_OFFSET_Y * this.scale,
         barWidth,
         barHeight
      );
   }

   public float getHeaderHeight() {
      return HEADER_HEIGHT * this.scale;
   }

   public int panelFill(int alpha) {
      return this.theme.panelFill(alpha);
   }

   public sg.ClickGuiLayout.Box narrowPanelBox(sg.ClickGuiLayout.Area area) {
      float panelWidth = NARROW_PANEL_WIDTH * this.scale;
      return new sg.ClickGuiLayout.Box(
         Math.round(area.cx() - panelWidth / 2.0F),
         area.y(),
         panelWidth,
         area.h()
      );
   }

   public record Area(float x, float y, float w, float h, float gap, float total) {
      public float cx() {
         return this.x + this.total / 2.0F;
      }

      public float cy() {
         return this.y + this.h / 2.0F;
      }

      public sg.ClickGuiLayout.Box box(int columnIndex) {
         return new sg.ClickGuiLayout.Box(this.x + columnIndex * (this.w + this.gap), this.y, this.w, this.h);
      }
   }

   public record Box(float x, float y, float w, float h) {
      public float cx() {
         return this.x + this.w / 2.0F;
      }

      public float cy() {
         return this.y + this.h / 2.0F;
      }
   }
}
