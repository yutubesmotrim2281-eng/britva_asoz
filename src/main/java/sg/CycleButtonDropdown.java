package sg;

import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.util.Mth;

public final class CycleButtonDropdown {
   private static final float аО = 40.0F;
   private static final int Хь = 8;
   private static CycleButton<?> pendingButton;
   private final sg.CycleButtonDropdown.Choices<?> choices;
   private final long createdAtMillis = Util.getMillis();
   private long closingAtMillis;
   private float x;
   private float y;
   private float width;
   private float height;
   private float rowHeight;
   private int scrollOffset;
   private int hoveredIndex = -1;
   private final sg.UiMotion.Spring hoverRowSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.UiMotion.Spring openSpring = new sg.UiMotion.Spring(sg.UiMotion.ELASTIC_CURVE, 0.0F);
   private boolean hoverInitialized;
   private final sg.UiMotion.Spring hoverFadeSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private static final float ROW_HEIGHT = 40.0F;
   private static final float MEASURE_FONT_SIZE = 12.0F;
   private static final float EXTRA_WIDTH = 72.0F;
   private static final float MIN_WIDTH = 200.0F;
   private static final float MAX_WIDTH = 320.0F;
   private static final float SCREEN_MARGIN = 12.0F;
   private static final float RIGHT_ANCHOR_GAP = 14.0F;
   private static final float BELOW_ANCHOR_GAP = 6.0F;
   private static final float ABOVE_ANCHOR_GAP = 6.0F;
   private static final long CLOSE_DURATION_MILLIS = 320L;
   private static final float CLOSE_ALPHA_THRESHOLD = 0.02F;
   private static final float OPEN_ALPHA_GAIN = 1.25F;
   private static final float OPEN_SCALE_BASE = 0.86F;
   private static final float OPEN_SCALE_GAIN = 0.14F;
   private static final float CORNER_RADIUS = 14.0F;
   private static final float HOVER_RESET_ALPHA = 0.05F;
   private static final float MIN_HOVER_ALPHA = 0.01F;
   private static final float TOP_CORNER_ROW_THRESHOLD = 0.5F;
   private static final float BOTTOM_CORNER_ROW_THRESHOLD = 1.5F;
   private static final int HOVER_COLOR = 352321535;
   private static final float FONT_SIZE = 12.5F;
   private static final float MIN_SEPARATOR_THICKNESS = 0.5F;
   private static final float SEPARATOR_SCALE = 0.5F;
   private static final float CHECKMARK_SIZE = 14.0F;
   private static final float TEXT_CHECKMARK_GAP = 12.0F;
   private static final int SELECTED_TEXT_COLOR = -8210689;
   private static final int TEXT_COLOR = -788742;
   private static final int CHECKMARK_COLOR = -8210689;
   private static final int SEPARATOR_COLOR = 536870911;
   private static final float SCROLLBAR_PADDING = 8.0F;
   private static final float MIN_SCROLLBAR_THUMB_HEIGHT = 18.0F;
   private static final float SCROLLBAR_WIDTH = 3.0F;
   private static final float SCROLLBAR_RIGHT_MARGIN = 5.0F;
   private static final int SCROLLBAR_COLOR = 1509949439;

   static sg.CycleButtonDropdown consumePending(int screenWidth, int screenHeight) {
      CycleButton<?> button = pendingButton;
      pendingButton = null;
      if (button == null) {
         return null;
      }

      sg.CycleButtonDropdown dropdown = new sg.CycleButtonDropdown(sg.CycleButtonDropdown.Choices.of(button));
      dropdown.layout(button, screenWidth, screenHeight);
      return dropdown;
   }

   boolean isClosed() {
      return this.closingAtMillis != 0L && (Util.getMillis() - this.closingAtMillis > CLOSE_DURATION_MILLIS || this.openSpring.value() < CLOSE_ALPHA_THRESHOLD);
   }

   boolean mouseScrolled(double scrollDelta) {
      int visibleRows = Math.min(8, this.choices.size());
      this.scrollOffset = Mth.clamp(this.scrollOffset - (int)Math.signum(scrollDelta), 0, Math.max(0, this.choices.size() - visibleRows));
      return true;
   }

   private int initialScrollOffset(int visibleRows) {
      return Mth.clamp(this.choices.selectedIndex() - visibleRows / 2, 0, Math.max(0, this.choices.size() - visibleRows));
   }

   void render(int mouseX, int mouseY) {
      float openAmount = this.openSpring.update(this.closingAtMillis == 0L ? 1.0F : 0.0F);
      float alpha = Mth.clamp(openAmount * OPEN_ALPHA_GAIN, 0.0F, 1.0F);
      if (!(alpha <= 0.0F)) {
         float resolutionScale = sg.UiRenderer.resolutionScale();
         float animationScale = OPEN_SCALE_BASE + Math.max(0.0F, openAmount) * OPEN_SCALE_GAIN;
         float drawWidth = this.width * animationScale;
         float drawHeight = this.height * animationScale;
         float drawX = this.x;
         float drawY = this.y + (this.height - drawHeight) / 2.0F;
         float drawRowHeight = this.rowHeight * animationScale;
         float cornerRadius = CORNER_RADIUS * resolutionScale;
         sg.VanillaUiSkinRenderer.drawCard(
            drawX, drawY, drawWidth, drawHeight, alpha
         );
         int visibleRows = Math.min(8, this.choices.size());
         this.hoveredIndex = -1;
         if (this.closingAtMillis == 0L
            && mouseX >= drawX
            && mouseX < drawX + drawWidth
            && mouseY >= drawY
            && mouseY < drawY + drawHeight) {
            int mouseRow = (int)((mouseY - drawY) / drawRowHeight);
            if (mouseRow >= 0 && mouseRow < visibleRows) {
               this.hoveredIndex = this.scrollOffset + mouseRow;
            }
         }

         float hoverAlpha = Mth.clamp(this.hoverFadeSpring.update(this.hoveredIndex >= 0 ? 1.0F : 0.0F), 0.0F, 1.0F);
         if (this.hoveredIndex >= 0) {
            float hoverTargetRow = this.hoveredIndex - this.scrollOffset;
            if (!this.hoverInitialized || hoverAlpha < HOVER_RESET_ALPHA) {
               this.hoverRowSpring.reset(hoverTargetRow);
            }

            this.hoverInitialized = true;
            this.hoverRowSpring.update(hoverTargetRow);
         } else {
            this.hoverInitialized = false;
         }

         if (hoverAlpha > MIN_HOVER_ALPHA) {
            float hoverRow = this.hoverRowSpring.value();
            float hoverY = drawY + hoverRow * drawRowHeight;
            float topRadius = hoverRow < TOP_CORNER_ROW_THRESHOLD ? cornerRadius : 0.0F;
            float bottomRadius = hoverRow > visibleRows - BOTTOM_CORNER_ROW_THRESHOLD
               ? cornerRadius
               : 0.0F;
            sg.UiRenderer.drawRoundedRect(
               drawX,
               hoverY,
               drawWidth,
               drawRowHeight,
               sg.CornerRadii.of(
                  bottomRadius, topRadius, bottomRadius, topRadius
               ),
               sg.UiStyleMath.scaleAlpha(HOVER_COLOR, alpha * hoverAlpha)
            );
         }

         float textPadding = sg.VanillaUiSkinRenderer.rowPadding();
         float fontSize = FONT_SIZE * resolutionScale * animationScale;
         float separatorThickness = Math.max(MIN_SEPARATOR_THICKNESS, resolutionScale * SEPARATOR_SCALE);
         int selectedIndex = this.choices.selectedIndex();

         for (int row = 0; row < visibleRows; row++) {
            int choiceIndex = this.scrollOffset + row;
            float rowY = drawY + row * drawRowHeight;
            boolean selected = choiceIndex == selectedIndex;
            float checkmarkSize = CHECKMARK_SIZE * resolutionScale * animationScale;
            float checkmarkX = drawX
               + drawWidth
               - textPadding
               - checkmarkSize;
            String label = sg.VanillaUiSkinRenderer.ellipsizeText(
               this.choices.label(choiceIndex),
               fontSize,
               drawWidth - textPadding * 2.0F - checkmarkSize - TEXT_CHECKMARK_GAP * resolutionScale
            );
            sg.UiRenderer.drawText(
               label,
               drawX + textPadding,
               rowY + (drawRowHeight - fontSize) / 2.0F,
               fontSize,
               sg.UiStyleMath.scaleAlpha(selected ? SELECTED_TEXT_COLOR : TEXT_COLOR, alpha)
            );
            if (selected) {
               int checkmarkColor = sg.UiStyleMath.scaleAlpha(CHECKMARK_COLOR, alpha);
               sg.UiIcon.CHECK
                  .drawGlyph(
                     checkmarkX,
                     rowY + (drawRowHeight - checkmarkSize) / 2.0F,
                     checkmarkSize,
                     checkmarkColor
                  );
            }

            if (row < visibleRows - 1) {
               sg.UiRenderer.drawRoundedRect(
                  drawX + textPadding,
                  rowY + drawRowHeight - separatorThickness,
                  drawWidth - textPadding,
                  separatorThickness,
                  sg.CornerRadii.zero(),
                  sg.UiStyleMath.scaleAlpha(SEPARATOR_COLOR, alpha)
               );
            }
         }

         if (this.choices.size() > visibleRows) {
            float scrollbarPadding = SCROLLBAR_PADDING * resolutionScale;
            float scrollbarTrackHeight = drawHeight - scrollbarPadding * 2.0F;
            float scrollbarThumbHeight = Math.max(
               MIN_SCROLLBAR_THUMB_HEIGHT * resolutionScale, scrollbarTrackHeight * visibleRows / this.choices.size()
            );
            float scrollbarThumbOffset = (scrollbarTrackHeight - scrollbarThumbHeight)
               * this.scrollOffset
               / Math.max(1, this.choices.size() - visibleRows);
            float scrollbarWidth = SCROLLBAR_WIDTH * resolutionScale;
            sg.UiRenderer.drawRoundedRect(
               drawX + drawWidth - SCROLLBAR_RIGHT_MARGIN * resolutionScale - scrollbarWidth,
               drawY + scrollbarPadding + scrollbarThumbOffset,
               scrollbarWidth,
               scrollbarThumbHeight,
               sg.CornerRadii.all(scrollbarWidth / 2.0F),
               sg.UiStyleMath.scaleAlpha(SCROLLBAR_COLOR, alpha)
            );
         }
      }
   }

   private void close() {
      if (this.closingAtMillis == 0L) {
         this.closingAtMillis = Util.getMillis();
      }
   }

   public static boolean queue(CycleButton<?> button) {
      if (!(Minecraft.getInstance().screen instanceof sg.ScrollableOptionsScreen)) {
         return false;
      }

      pendingButton = button;
      return true;
   }

   boolean mouseClicked(double mouseX, double mouseY) {
      if (this.closingAtMillis != 0L) {
         return true;
      }

      if (this.contains(mouseX, mouseY) && this.hoveredIndex >= 0) {
         this.choices.choose(this.hoveredIndex);
      }

      this.close();
      return true;
   }

   private CycleButtonDropdown(sg.CycleButtonDropdown.Choices<?> choices) {
      this.choices = choices;
   }

   boolean contains(double mouseX, double mouseY) {
      return mouseX >= this.x
         && mouseX < this.x + this.width
         && mouseY >= this.y
         && mouseY < this.y + this.height;
   }

   boolean keyPressed(int keyCode) {
      if (keyCode == 256) {
         this.close();
      } else if (keyCode == 264 || keyCode == 265) {
         int selectedIndex = Mth.clamp(this.choices.selectedIndex() + (keyCode == 264 ? 1 : -1), 0, this.choices.size() - 1);
         this.choices.choose(selectedIndex);
         int visibleRows = Math.min(8, this.choices.size());
         if (selectedIndex < this.scrollOffset) {
            this.scrollOffset = selectedIndex;
         } else if (selectedIndex >= this.scrollOffset + visibleRows) {
            this.scrollOffset = selectedIndex - visibleRows + 1;
         }
      } else if (keyCode == 257 || keyCode == 335) {
         this.close();
      }

      return true;
   }

   private void layout(CycleButton<?> button, int screenWidth, int screenHeight) {
      float scale = sg.UiRenderer.resolutionScale();
      this.rowHeight = ROW_HEIGHT * scale;
      float fontSize = MEASURE_FONT_SIZE * scale;
      float maxLabelWidth = 0.0F;

      for (int index = 0; index < this.choices.size(); index++) {
         maxLabelWidth = Math.max(maxLabelWidth, sg.UiRenderer.textWidth(this.choices.label(index), fontSize));
      }

      this.width = Mth.clamp(
         maxLabelWidth + EXTRA_WIDTH * scale,
         MIN_WIDTH * scale,
         MAX_WIDTH * scale
      );
      int visibleRows = Math.min(8, this.choices.size());
      this.height = visibleRows * this.rowHeight;
      float margin = SCREEN_MARGIN * scale;
      float rightAnchorX = button.getX() + button.getWidth() + RIGHT_ANCHOR_GAP * scale;
      if (rightAnchorX + this.width <= screenWidth - margin) {
         this.x = rightAnchorX;
         this.y = Mth.clamp(
            button.getY()
               + (button.getHeight() - this.rowHeight) / 2.0F
               - (this.choices.selectedIndex() - this.initialScrollOffset(visibleRows)) * this.rowHeight,
            margin,
            screenHeight - margin - this.height
         );
      } else {
         this.x = button.getX() + button.getWidth() - this.width;
         float belowAnchorY = button.getY() + button.getHeight() + BELOW_ANCHOR_GAP * scale;
         this.y = belowAnchorY + this.height > screenHeight - margin
            ? Math.max(margin, button.getY() - ABOVE_ANCHOR_GAP * scale - this.height)
            : belowAnchorY;
      }

      this.scrollOffset = this.initialScrollOffset(visibleRows);
   }

   private static final class Choices<T> {
      private final CycleButton<T> button;
      private final List<T> values;

      String label(int index) {
         return this.button.britvaLabel(this.values.get(index)).getString();
      }

      private Choices(CycleButton<T> button) {
         this.button = button;
         this.values = button.britvaValues();
      }

      int selectedIndex() {
         return this.values.indexOf(this.button.getValue());
      }

      int size() {
         return this.values.size();
      }

      void choose(int index) {
         this.button.britvaChoose(this.values.get(index));
      }

      static <T> sg.CycleButtonDropdown.Choices<T> of(CycleButton<T> button) {
         return new sg.CycleButtonDropdown.Choices<>(button);
      }
   }
}
