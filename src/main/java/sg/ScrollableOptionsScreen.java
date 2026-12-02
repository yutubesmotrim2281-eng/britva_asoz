package sg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public abstract class ScrollableOptionsScreen extends sg.MenuPageScreen {
   protected static final float рЗ = 44.0F;
   protected static final float рЮ = 58.0F;
   protected static final float рЛ = 30.0F;
   protected static final float р_ = 10.0F;
   protected static final float рм = 440.0F;
   private static final float рШ = 22.0F;
   private static final float рд = 64.0F;
   protected final List<sg.ScrollableOptionsScreen.Line> lines = new ArrayList<>();
   protected int listX;
   protected int listY;
   protected int listWidth;
   protected int viewportHeight;
   protected boolean rebuildPending;
   private float scrollPosition;
   private float scrollTarget;
   private float overscroll;
   private float fractionalYOffset;
   private boolean draggingScrollbar;
   private float dragStartMouseY;
   private float dragStartScroll;
   private Map<String, sg.UiMotion.Spring> rowPositionSprings = new HashMap<>();
   private boolean reuseRowSprings;
   private final sg.UiMotion.Spring scrollSpring = new sg.UiMotion.Spring(sg.UiMotion.RESPONSIVE_CURVE, 0.0F);
   private final sg.UiMotion.Spring overscrollSpring = new sg.UiMotion.Spring(sg.UiMotion.ELASTIC_CURVE, 0.0F);
   private float restoreScrollTarget;
   private int contentHeight;
   private long scrollbarLastShownMillis;
   private int mouseX;
   private int mouseY;
   private sg.CycleButtonDropdown modal;
   private static final float INITIAL_RESTORE_SCROLL_UNSET = -1.0F;
   private static final float LIST_START_Y = 206.0F;
   private static final float LIST_BOTTOM_INSET = 40.0F;
   private static final float PREFERRED_LIST_WIDTH = 440.0F;
   private static final float RIGHT_INSET = 42.0F;
   private static final float SECTION_GAP = 10.0F;
   private static final float RESET_RESTORE_SCROLL_UNSET = -1.0F;
   private static final float SECTION_HEIGHT = 30.0F;
   private static final float SLIDER_ROW_HEIGHT = 58.0F;
   private static final float WIDGET_ROW_HEIGHT = 44.0F;
   private static final float EDGE_FADE_DISTANCE = 22.0F;
   private static final float CLIP_LEFT_PADDING = 30.0F;
   private static final float CLIP_RIGHT_PADDING = 30.0F;
   private static final float SECTION_LABEL_X_PADDING = 14.0F;
   private static final float SECTION_LABEL_BASELINE_INSET = 16.0F;
   private static final float SECTION_FONT_SIZE = 9.5F;
   private static final int SECTION_COLOR = -6116424;
   private static final float SCROLLBAR_HOLD_CHECK_MILLIS = 900.0F;
   private static final float SCROLLBAR_HOLD_SUBTRACT_MILLIS = 900.0F;
   private static final float SCROLLBAR_FADE_DURATION_MILLIS = 400.0F;
   private static final float SCROLLBAR_COMPRESSED_MIN_HEIGHT = 12.0F;
   private static final float SCROLLBAR_HOVER_WIDTH = 7.0F;
   private static final float SCROLLBAR_WIDTH = 5.0F;
   private static final float SCROLLBAR_DRAW_THRESHOLD = 0.01F;
   private static final float SCROLLBAR_X_PADDING = 8.0F;
   private static final int SCROLLBAR_COLOR = 1509949439;
   private static final float SCROLL_INPUT_LEFT_MARGIN = 10.0F;
   private static final float SCROLL_STEP = 64.0F;
   private static final float OVERSCROLL_FACTOR = 0.35F;
   private static final float MIN_OVERSCROLL = -40.0F;
   private static final float MAX_OVERSCROLL = 40.0F;
   private static final float SCROLLBAR_MIN_THUMB_HEIGHT = 32.0F;
   private static final float SCROLLBAR_HIT_X_PADDING = 8.0F;
   private static final float SCROLLBAR_HIT_LEFT_PADDING = 6.0F;
   private static final float SCROLLBAR_HIT_RIGHT_PADDING = 14.0F;

   protected void applyPendingSliderValues() {
      for (sg.ScrollableOptionsScreen.Line row : this.lines) {
         if (row.widget instanceof OptionInstance.OptionInstanceSliderButton<?> slider) {
            slider.applyUnsavedValue();
         }
      }
   }

   @Override
   public boolean keyPressed(int key, int scanCode, int modifiers) {
      return this.modal != null ? this.modal.keyPressed(key) : super.keyPressed(key, scanCode, modifiers);
   }

   private boolean isYInsideViewport(double mouseX, double mouseY) {
      return mouseY >= this.listY && mouseY < this.listY + this.viewportHeight;
   }

   protected void addOptions(OptionInstance<?>... options) {
      for (OptionInstance<?> option : options) {
         this.addDefaultHeightWidgetRow(option.createButton(this.minecraft.options, 0, 0, 150), false);
      }
   }

   protected float maxScroll() {
      return Math.max(0.0F, this.contentHeight - this.viewportHeight);
   }

   protected void rememberScrollPosition() {
      this.restoreScrollTarget = this.scrollTarget;
   }

   private float scrollbarThumbHeight() {
      return Math.max(this.scaledPixels(SCROLLBAR_MIN_THUMB_HEIGHT), (float)this.viewportHeight * this.viewportHeight / Math.max(1.0F, this.contentHeight));
   }

   protected boolean hasModal() {
      return this.modal != null;
   }

   protected int listStartY() {
      return this.scaledPixels(LIST_START_Y);
   }

   protected Button addButton(String label, Runnable action) {
      return this.addDefaultHeightWidgetRow(
         Button.builder(Component.literal(label), pressedButton -> action.run()).build(), false
      );
   }

   protected <T extends AbstractWidget> T addWidgetRow(T widget, boolean highlighted, float height) {
      this.lines.add(new sg.ScrollableOptionsScreen.Line(this.scaledPixels(height), null, widget, highlighted));
      this.addWidget(widget);
      return widget;
   }

   private boolean isScrollbarHovered(double mouseX, double mouseY) {
      float scrollbarX = this.listX + this.listWidth + this.scaledPixels(SCROLLBAR_HIT_X_PADDING);
      return this.maxScroll() > 0.0F
         && mouseX >= scrollbarX - this.scaledPixels(SCROLLBAR_HIT_LEFT_PADDING)
         && mouseX <= scrollbarX + this.scaledPixels(SCROLLBAR_HIT_RIGHT_PADDING)
         && mouseY >= this.listY
         && mouseY < this.listY + this.viewportHeight;
   }

   private float rowEdgeAlpha(
      int rowY, int rowHeight, float fadeDistance, float topFade, float bottomFade
   ) {
      float topDistance = rowY - this.listY;
      float bottomDistance = this.listY + this.viewportHeight - (rowY + rowHeight);
      float topAlpha = topFade > 0.0F
         ? Mth.clamp(topDistance / fadeDistance, 0.0F, 1.0F) * topFade + (1.0F - topFade)
         : 1.0F;
      float bottomAlpha = bottomFade > 0.0F
         ? Mth.clamp(bottomDistance / fadeDistance, 0.0F, 1.0F) * bottomFade + (1.0F - bottomFade)
         : 1.0F;
      return topAlpha * bottomAlpha;
   }

   @Override
   protected void buildContent() {
      this.lines.clear();
      this.listX = this.listStartX();
      this.listY = this.listStartY();
      this.listWidth = Math.min(this.scaledPixels(this.preferredListWidth()), this.width - this.listX - this.scaledPixels(RIGHT_INSET));
      this.viewportHeight = this.listBottomY() - this.listY;
      this.buildOptionRows();
      this.contentHeight = 0;

      for (int rowIndex = 0; rowIndex < this.lines.size(); rowIndex++) {
         sg.ScrollableOptionsScreen.Line row = this.lines.get(rowIndex);
         if (row.header != null && rowIndex > 0) {
            this.contentHeight = this.contentHeight + this.scaledPixels(SECTION_GAP);
         }

         row.layoutY = this.contentHeight;
         this.contentHeight = this.contentHeight + row.height;
      }

      Map<String, sg.UiMotion.Spring> updatedRowSprings = new HashMap<>();
      Map<String, Integer> rowIdentityCounts = new HashMap<>();

      for (sg.ScrollableOptionsScreen.Line animatedRow : this.lines) {
         String baseAnimationKey = animatedRow.widget == null
            ? "#" + animatedRow.header
            : animatedRow.widget.getClass().getName() + ":" + animatedRow.widget.getMessage().getString();
         int occurrenceIndex = rowIdentityCounts.merge(baseAnimationKey, 1, Integer::sum);
         animatedRow.animationKey = baseAnimationKey + "@" + occurrenceIndex;
         sg.UiMotion.Spring rowSpring = this.reuseRowSprings ? this.rowPositionSprings.get(animatedRow.animationKey) : null;
         if (rowSpring == null) {
            rowSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE, animatedRow.layoutY);
         }

         updatedRowSprings.put(animatedRow.animationKey, rowSpring);
      }

      this.rowPositionSprings = updatedRowSprings;
      this.reuseRowSprings = false;
      float restoredScroll = this.restoreScrollTarget < 0.0F ? 0.0F : Mth.clamp(this.restoreScrollTarget, 0.0F, this.maxScroll());
      this.scrollPosition = restoredScroll;
      this.scrollTarget = restoredScroll;
      this.overscroll = 0.0F;
      this.scrollSpring.reset(restoredScroll);
      this.overscrollSpring.reset(0.0F);
      this.restoreScrollTarget = RESET_RESTORE_SCROLL_UNSET;
      this.layoutLines();
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
      if (this.modal != null) {
         return this.modal.mouseScrolled(verticalScroll);
      }

      if (mouseX >= this.listX - this.scaledPixels(SCROLL_INPUT_LEFT_MARGIN) && this.isYInsideViewport(mouseX, mouseY)) {
         if (this.maxScroll() <= 0.0F) {
            return true;
         }

         float unclampedScrollTarget = this.scrollTarget - (float)verticalScroll * SCROLL_STEP * this.scale;
         float clampedScrollTarget = Mth.clamp(unclampedScrollTarget, 0.0F, this.maxScroll());
         if (clampedScrollTarget != unclampedScrollTarget) {
            this.overscroll = Mth.clamp(
               this.overscroll + (clampedScrollTarget - unclampedScrollTarget) * OVERSCROLL_FACTOR, MIN_OVERSCROLL * this.scale, MAX_OVERSCROLL * this.scale
            );
            this.overscrollSpring.setPosition(this.overscroll);
         }

         this.scrollTarget = clampedScrollTarget;
         this.scrollbarLastShownMillis = Util.getMillis();
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
      }
   }

   @Override
   protected void drawOverlay(int mouseX, int mouseY) {
      if (this.modal != null) {
         sg.UiRenderer.clearClip(this.graphics);
         this.modal.render(mouseX, mouseY);
         if (this.modal.isClosed()) {
            this.modal = null;
         }
      }
   }

   protected void addSectionHeader(String label) {
      this.lines.add(new sg.ScrollableOptionsScreen.Line(this.scaledPixels(SECTION_HEIGHT), label, null, false));
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (this.draggingScrollbar) {
         this.draggingScrollbar = false;
         return true;
      } else {
         return super.mouseReleased(mouseX, mouseY, button);
      }
   }

   @Override
   protected void drawContent(int mouseX, int mouseY) {
      if (this.rebuildPending) {
         this.rebuildPending = false;
         this.rebuildPreservingRowsAndScroll();
      }

      long nowMillis = Util.getMillis();
      this.scrollPosition = this.scrollSpring.update(this.scrollTarget);
      this.overscroll = this.overscrollSpring.update(0.0F);
      this.layoutLines();
      this.drawBeforeList(mouseX, mouseY);
      float listReveal = this.listRevealProgress(0);
      float contentAlpha = listReveal * this.revealProgress(3);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(contentAlpha));
      int horizontalOffset = Math.round(this.contentXOffset(listReveal));
      float fadeDistance = EDGE_FADE_DISTANCE * this.scale;
      boolean scrollable = this.maxScroll() > 0.0F;
      float topFade = scrollable ? Mth.clamp(this.scrollPosition / fadeDistance, 0.0F, 1.0F) : 0.0F;
      float bottomFade = scrollable
         ? Mth.clamp((this.maxScroll() - this.scrollPosition) / fadeDistance, 0.0F, 1.0F)
         : 0.0F;
      sg.UiRenderer.setClip(
         this.graphics,
         this.listX - this.scaledPixels(CLIP_LEFT_PADDING),
         this.listY,
         this.listX + this.listWidth + this.scaledPixels(CLIP_RIGHT_PADDING),
         this.listY + this.viewportHeight,
         topFade * fadeDistance,
         bottomFade * fadeDistance
      );
      sg.UiRenderer.setYOffset(this.fractionalYOffset);
      this.graphics.pose().pushPose();
      this.graphics.pose().translate(0.0F, this.fractionalYOffset, 0.0F);
      int cardStartIndex = -1;

      for (int rowIndex = 0; rowIndex <= this.lines.size(); rowIndex++) {
         boolean widgetRow = this.isWidgetRow(rowIndex);
         if (widgetRow && cardStartIndex < 0) {
            cardStartIndex = rowIndex;
         } else if (!widgetRow && cardStartIndex >= 0) {
            sg.ScrollableOptionsScreen.Line firstCardRow = this.lines.get(cardStartIndex);
            sg.ScrollableOptionsScreen.Line lastCardRow = this.lines.get(rowIndex - 1);
            if (lastCardRow.renderY + lastCardRow.height > this.listY - fadeDistance
               && firstCardRow.renderY < this.listY + this.viewportHeight + fadeDistance) {
               sg.VanillaUiSkinRenderer.drawCard(
                  this.listX + horizontalOffset,
                  firstCardRow.renderY,
                  this.listWidth,
                  lastCardRow.renderY + lastCardRow.height - firstCardRow.renderY,
                  contentAlpha
               );
            }

            cardStartIndex = -1;
         }
      }

      sg.CycleButtonDropdown pendingDropdown = sg.CycleButtonDropdown.consumePending(this.width, this.height);
      if (pendingDropdown != null) {
         this.modal = pendingDropdown;
      }

      boolean allowWidgetHover = this.modal == null && this.isYInsideViewport(this.mouseX, this.mouseY);

      for (sg.ScrollableOptionsScreen.Line row : this.lines) {
         float rowAlpha = this.rowEdgeAlpha(
            row.renderY,
            row.height,
            fadeDistance,
            topFade,
            bottomFade
         );
         if (row.widget != null) {
            row.widget.setAlpha(contentAlpha * rowAlpha);
            row.widget.setX(this.listX + horizontalOffset);
            if (row.visible) {
               row.widget.render(this.graphics, allowWidgetHover ? this.mouseX : -1, allowWidgetHover ? this.mouseY : -1, 0.0F);
            }
         } else if (row.visible && row.header != null) {
            sg.UiRenderer.drawText(
               row.header.toUpperCase(Locale.ROOT),
               this.listX + this.scaledPixels(SECTION_LABEL_X_PADDING) + horizontalOffset,
               row.renderY + row.height - SECTION_LABEL_BASELINE_INSET * this.scale,
               SECTION_FONT_SIZE * this.scale,
               sg.UiStyleMath.scaleAlpha(SECTION_COLOR, contentAlpha * rowAlpha)
            );
         }
      }

      this.graphics.pose().popPose();
      sg.UiRenderer.setYOffset(0.0F);
      sg.UiRenderer.clearClip(this.graphics);
      if (scrollable) {
         float scrollbarIdleMillis = (float)(nowMillis - this.scrollbarLastShownMillis);
         boolean scrollbarInteracting = this.draggingScrollbar || this.isScrollbarHovered(this.mouseX, this.mouseY);
         if (scrollbarInteracting) {
            this.scrollbarLastShownMillis = nowMillis;
            scrollbarIdleMillis = 0.0F;
         }

         float scrollbarAlpha = scrollbarIdleMillis < SCROLLBAR_HOLD_CHECK_MILLIS
            ? 1.0F
            : 1.0F - Mth.clamp((scrollbarIdleMillis - SCROLLBAR_HOLD_SUBTRACT_MILLIS) / SCROLLBAR_FADE_DURATION_MILLIS, 0.0F, 1.0F);
         float trackHeight = this.viewportHeight;
         float thumbHeight = this.scrollbarThumbHeight();
         float scrollFraction = this.scrollPosition / this.maxScroll();
         float overscrollMagnitude = Math.abs(this.overscroll);
         float compressedThumbHeight = Math.max(this.scaledPixels(SCROLLBAR_COMPRESSED_MIN_HEIGHT), thumbHeight - overscrollMagnitude);
         float thumbY = this.listY
            + (trackHeight - compressedThumbHeight) * Mth.clamp(scrollFraction, 0.0F, 1.0F);
         float thumbWidth = (scrollbarInteracting ? SCROLLBAR_HOVER_WIDTH : SCROLLBAR_WIDTH) * this.scale;
         if (scrollbarAlpha > SCROLLBAR_DRAW_THRESHOLD) {
            sg.UiRenderer.drawRoundedRect(
               this.listX + this.listWidth + this.scaledPixels(SCROLLBAR_X_PADDING),
               thumbY,
               thumbWidth,
               compressedThumbHeight,
               sg.CornerRadii.all(thumbWidth / 2.0F),
               sg.UiStyleMath.scaleAlpha(SCROLLBAR_COLOR, contentAlpha * scrollbarAlpha)
            );
         }
      }
   }

   protected void resetRememberedScroll() {
      this.restoreScrollTarget = 0.0F;
   }

   private boolean isWidgetRow(int index) {
      return index >= 0 && index < this.lines.size() && this.lines.get(index).widget != null;
   }

   protected int listBottomY() {
      return this.height - this.scaledPixels(LIST_BOTTOM_INSET);
   }

   protected ScrollableOptionsScreen(Screen parent, String title) {
      super(parent, title);
      this.restoreScrollTarget = INITIAL_RESTORE_SCROLL_UNSET;
   }

   protected abstract void buildOptionRows();

   protected <T extends AbstractWidget> T addDefaultHeightWidgetRow(T widget, boolean highlighted) {
      return this.addWidgetRow(
         widget,
         highlighted,
         !(widget instanceof AbstractSliderButton) && !(widget instanceof sg.ResourcePackEntryWidget) ? WIDGET_ROW_HEIGHT : SLIDER_ROW_HEIGHT
      );
   }

   private void layoutLines() {
      float baseY = this.listY - this.scrollPosition + this.overscroll;
      int integerBaseY = Mth.floor(baseY);
      this.fractionalYOffset = baseY - integerBaseY;
      int viewportBottom = this.listY + this.viewportHeight;

      for (sg.ScrollableOptionsScreen.Line row : this.lines) {
         sg.UiMotion.Spring rowSpring = this.rowPositionSprings.get(row.animationKey);
         row.renderY = integerBaseY
            + (rowSpring == null ? row.layoutY : Math.round(rowSpring.update(row.layoutY)));
         row.visible = row.renderY + row.height > this.listY
            && row.renderY < viewportBottom;
         if (row.widget != null) {
            row.widget.setWidth(this.listWidth);
            row.widget.setHeight(row.height);
            row.widget.setY(row.renderY);
            row.widget.visible = row.visible;
         }
      }

      for (int rowIndex = 0; rowIndex < this.lines.size(); rowIndex++) {
         sg.ScrollableOptionsScreen.Line styledRow = this.lines.get(rowIndex);
         if (styledRow.widget != null) {
            boolean groupFirst = !this.isWidgetRow(rowIndex - 1);
            boolean groupLast = !this.isWidgetRow(rowIndex + 1);
            styledRow.widget.britvaRow = 1
               | (groupFirst ? 2 : 0)
               | (groupLast ? 4 : 0)
               | (styledRow.highlighted ? 8 : 0);
         }
      }
   }

   protected int listStartX() {
      return this.contentX;
   }

   @Override
   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double deltaX, double deltaY
   ) {
      if (this.draggingScrollbar) {
         float thumbTravelHeight = this.viewportHeight - this.scrollbarThumbHeight();
         float dragScrollDelta = ((float)mouseY - this.dragStartMouseY) / Math.max(1.0F, thumbTravelHeight) * this.maxScroll();
         this.scrollTarget = Mth.clamp(this.dragStartScroll + dragScrollDelta, 0.0F, this.maxScroll());
         this.scrollSpring.reset(this.scrollTarget);
         this.scrollbarLastShownMillis = Util.getMillis();
         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
      }
   }

   protected float preferredListWidth() {
      return PREFERRED_LIST_WIDTH;
   }

   protected void drawBeforeList(int mouseX, int mouseY) {
   }

   protected void rebuildPreservingRowsAndScroll() {
      this.reuseRowSprings = true;
      this.restoreScrollTarget = this.scrollTarget;
      this.rebuildPreservingListAnimation();
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float tickDelta) {
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      super.render(graphics, mouseX, mouseY, tickDelta);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.modal != null) {
         return this.modal.mouseClicked(mouseX, mouseY);
      }

      if (button == 0 && this.maxScroll() > 0.0F && this.isScrollbarHovered(mouseX, mouseY)) {
         float trackHeight = this.viewportHeight;
         float thumbHeight = this.scrollbarThumbHeight();
         float thumbY = this.listY
            + (trackHeight - thumbHeight) * Mth.clamp(this.scrollPosition / this.maxScroll(), 0.0F, 1.0F);
         if (mouseY < thumbY || mouseY > thumbY + thumbHeight) {
            float clickedScrollTarget = Mth.clamp(
                  ((float)mouseY - this.listY - thumbHeight / 2.0F)
                     / Math.max(1.0F, trackHeight - thumbHeight),
                  0.0F,
                  1.0F
               )
               * this.maxScroll();
            this.scrollTarget = clickedScrollTarget;
         }

         this.draggingScrollbar = true;
         this.dragStartMouseY = (float)mouseY;
         this.dragStartScroll = this.scrollTarget;
         this.scrollbarLastShownMillis = Util.getMillis();
         return true;
      } else {
         if (!this.isYInsideViewport(mouseX, mouseY)) {
            for (sg.ScrollableOptionsScreen.Line row : this.lines) {
               if (row.widget != null) {
                  row.widget.visible = false;
               }
            }
         }

         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   protected static final class Line {
      protected final int height;
      protected final String header;
      protected final AbstractWidget widget;
      protected final boolean highlighted;
      protected int layoutY;
      protected int renderY;
      protected String animationKey;
      protected boolean visible;

      private Line(int height, String header, AbstractWidget widget, boolean highlighted) {
         this.height = height;
         this.header = header;
         this.widget = widget;
         this.highlighted = highlighted;
      }
   }
}
