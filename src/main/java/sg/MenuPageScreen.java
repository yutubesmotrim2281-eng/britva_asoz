package sg;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public abstract class MenuPageScreen extends Screen {
   protected static final float вш = 58.0F;
   protected static final float вж = 304.0F;
   protected static final float вI = 206.0F;
   protected static final float вК = 48.0F;
   protected static final float в4 = 6.0F;
   protected final Screen parent;
   protected float scale = 1.0F;
   protected int contentX;
   protected int contentWidth;
   protected int scrollOffset;
   protected GuiGraphics graphics;
   private sg.AnimatedIconButton backButton;
   private long openedAtMillis;
   private long listOpenedAtMillis;
   private boolean preserveListAnimation;
   private final sg.TextWipeTransition sectionTextTransition = new sg.TextWipeTransition();
   private final sg.TextWipeTransition headingTextTransition = new sg.TextWipeTransition();
   private final sg.TextWipeTransition descriptionTextTransition = new sg.TextWipeTransition();
   private static final float INITIAL_CONTENT_X = 58.0F;
   private static final float INITIAL_CONTENT_WIDTH = 304.0F;
   private static final float BACK_BUTTON_Y = 56.0F;
   private static final float BACK_BUTTON_WIDTH = 112.0F;
   private static final float BACK_BUTTON_HEIGHT = 30.0F;
   private static final String BACK_LABEL = "‹  Назад";
   private static final float BACK_FONT_SIZE = 11.5F;
   private static final float SIDEBAR_WIDTH = 264.0F;
   private static final float SIDEBAR_RIGHT_INSET = 42.0F;
   private static final float SIDEBAR_Y = 46.0F;
   private static final float SIDEBAR_HEIGHT = 132.0F;
   private static final long LIST_REVEAL_DURATION_MILLIS = 360L;
   private static final long LIST_REVEAL_STAGGER_MILLIS = 35L;
   private static final float BACKDROP_HEADER_Y = 122.0F;
   private static final float COMPACT_HEADER_Y = 104.0F;
   private static final float BACKDROP_HEADING_FONT_SIZE = 26.0F;
   private static final float COMPACT_HEADING_FONT_SIZE = 22.0F;
   private static final float SECTION_FONT_SIZE = 9.5F;
   private static final int SECTION_COLOR = -8210689;
   private static final float HEADING_Y_OFFSET = 16.0F;
   private static final int HEADING_COLOR = -788742;
   private static final float DESCRIPTION_Y_GAP = 22.0F;
   private static final float BACKDROP_DESCRIPTION_FONT_SIZE = 11.0F;
   private static final float COMPACT_DESCRIPTION_FONT_SIZE = 10.5F;
   private static final int DESCRIPTION_COLOR = -3551014;
   private static final float SECTION_LABEL_FONT_SIZE = 11.5F;
   private static final int SECTION_LABEL_COLOR = -788742;
   private static final float RIGHT_LABEL_MEASURE_FONT_SIZE = 11.0F;
   private static final float RIGHT_LABEL_DRAW_FONT_SIZE = 11.0F;
   private static final int RIGHT_LABEL_COLOR = -6116424;
   private static final float CARD_HEIGHT = 48.0F;
   private static final float CARD_RADIUS = 9.0F;
   private static final float HOVER_CARD_ALPHA = 0.2F;
   private static final float CARD_ALPHA = 0.12F;
   private static final int SELECTED_CARD_COLOR = -8210689;
   private static final float SELECTED_CARD_ALPHA = 0.8F;
   private static final int HOVER_CARD_COLOR = 738197503;
   private static final int CARD_COLOR = 318767103;
   private static final int SELECTED_CARD_OUTLINE_COLOR = 646100735;
   private static final float CARD_TEXT_LEFT_PADDING = 14.0F;
   private static final float CARD_TEXT_WIDTH_REDUCTION = 60.0F;
   private static final float CARD_TITLE_MEASURE_FONT_SIZE = 12.0F;
   private static final float CARD_TITLE_Y_PADDING = 9.0F;
   private static final float CARD_TITLE_DRAW_FONT_SIZE = 12.0F;
   private static final int CARD_TITLE_COLOR = -788742;
   private static final float CARD_DESCRIPTION_MEASURE_FONT_SIZE = 10.0F;
   private static final float CARD_DESCRIPTION_Y_PADDING = 27.0F;
   private static final float CARD_DESCRIPTION_DRAW_FONT_SIZE = 10.0F;
   private static final int CARD_DESCRIPTION_COLOR = -3551014;
   private static final int PANEL_OUTLINE_COLOR = 738197503;
   private static final float DELETE_HIT_RIGHT_INSET = 34.0F;
   private static final float DELETE_HIT_Y_PADDING = 11.0F;
   private static final float DELETE_HIT_WIDTH = 26.0F;
   private static final float DELETE_HIT_HEIGHT = 26.0F;
   private static final float DELETE_DRAW_SIZE = 26.0F;
   private static final float DELETE_DRAW_RIGHT_INSET = 34.0F;
   private static final float DELETE_DRAW_Y_PADDING = 11.0F;
   private static final float DELETE_HOVER_RADIUS = 8.0F;
   private static final int DELETE_HOVER_FILL_COLOR = 1509949439;
   private static final float DELETE_HOVER_FILL_ALPHA = 0.8F;
   private static final float DELETE_FONT_SIZE = 12.0F;
   private static final int DELETE_HOVER_COLOR = -1673105;
   private static final int DELETE_HOVER_BLEND_COLOR = -788742;
   private static final float DELETE_HOVER_BLEND_FACTOR = 0.4F;
   private static final int DELETE_COLOR = -1673105;
   private static final String DELETE_GLYPH = "x";

   protected abstract String description();

   protected void drawOverlay(int mouseX, int mouseY) {
   }

   protected float contentXOffset(float progress) {
      return 0.0F;
   }

   protected int scaledPixels(float value) {
      return Math.round(value * this.scale);
   }

   protected void drawContent(int mouseX, int mouseY) {
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float tickDelta) {
      if (sg.MenuWorldManager.shouldCoverMenu()) {
         long nowMillis = Util.getMillis();
         this.openedAtMillis = nowMillis;
         this.listOpenedAtMillis = nowMillis;
         sg.TitleMenuLayout.restartScreenEntrance(this);
      } else {
         sg.UiRenderer.beginGuiFrame(graphics);
         sg.UiRenderer.setGlobalAlpha(sg.MenuSnapshotTransition.contentAlpha());
         this.graphics = graphics;
         boolean backdropVisible = this.drawsMenuBackdrop();
         float sectionReveal = this.revealProgress(1);
         float headingReveal = this.revealProgress(2) * this.headingRevealMultiplier();
         float descriptionReveal = this.revealProgress(3) * this.headingRevealMultiplier();
         if (backdropVisible) {
            sg.TitleMenuLayout.renderScenePanel(graphics, this.width, this.height);
         }

         float headerY = backdropVisible ? BACKDROP_HEADER_Y : COMPACT_HEADER_Y;
         float headingFontSize = backdropVisible ? BACKDROP_HEADING_FONT_SIZE : COMPACT_HEADING_FONT_SIZE;
         this.sectionTextTransition.render(this.section(), this.contentX, headerY * this.scale, SECTION_FONT_SIZE * this.scale, SECTION_COLOR, 0, sectionReveal);
         this.headingTextTransition
            .render(
               this.heading(),
               this.contentX,
               (headerY + HEADING_Y_OFFSET) * this.scale,
               headingFontSize * this.scale,
               HEADING_COLOR,
               0,
               headingReveal
            );
         this.descriptionTextTransition
            .render(
               this.description(),
               this.contentX,
               (headerY + DESCRIPTION_Y_GAP + headingFontSize) * this.scale,
               (backdropVisible ? BACKDROP_DESCRIPTION_FONT_SIZE : COMPACT_DESCRIPTION_FONT_SIZE) * this.scale,
               DESCRIPTION_COLOR,
               0,
               descriptionReveal
            );
         this.drawContent(mouseX, mouseY);
         sg.UiRenderer.setImageBlur(0.0F);
         super.render(graphics, mouseX, mouseY, tickDelta);
         sg.SeasonTransitionOverlay.render(this.width, this.height);
         this.drawOverlay(mouseX, mouseY);
         sg.UiRenderer.setImageBlur(0.0F);
         sg.UiRenderer.renderGuiBatches(graphics);
         sg.UiRenderer.setGlobalAlpha(1.0F);
         this.afterFrameFlush(graphics);
      }
   }

   protected float listRevealProgress(int index) {
      return sg.UiStyleMath.staggeredProgress(Util.getMillis() - this.listOpenedAtMillis, index, LIST_REVEAL_DURATION_MILLIS, LIST_REVEAL_STAGGER_MILLIS);
   }

   protected void rebuildPreservingListAnimation() {
      this.preserveListAnimation = true;
      this.rebuildWidgets();
      this.preserveListAnimation = false;
   }

   protected abstract String section();

   protected void drawListCard(
      int y,
      String title,
      String description,
      boolean selected,
      boolean hovered,
      float textIndent,
      int index
   ) {
      float reveal = this.revealProgress(index);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(reveal));
      float cardX = this.contentX + this.contentXOffset(reveal);
      int cardHeight = this.scaledPixels(CARD_HEIGHT);
      sg.CornerRadii cardRadii = sg.CornerRadii.all(CARD_RADIUS * this.scale);
      sg.UiRenderer.drawPanel(
         cardX,
         y,
         this.contentWidth,
         cardHeight,
         cardRadii,
         reveal,
         hovered ? HOVER_CARD_ALPHA : CARD_ALPHA,
         selected ? sg.UiStyleMath.scaleAlpha(SELECTED_CARD_COLOR, SELECTED_CARD_ALPHA) : (hovered ? HOVER_CARD_COLOR : CARD_COLOR)
      );
      if (selected) {
         sg.UiRenderer.drawRoundedRect(
            cardX,
            y,
            this.contentWidth,
            cardHeight,
            cardRadii,
            sg.UiStyleMath.scaleAlpha(SELECTED_CARD_OUTLINE_COLOR, reveal)
         );
      }

      float textX = cardX + (CARD_TEXT_LEFT_PADDING + textIndent) * this.scale;
      float textWidth = this.contentWidth - (CARD_TEXT_WIDTH_REDUCTION + textIndent) * this.scale;
      sg.UiRenderer.drawText(
         this.ellipsize(title, CARD_TITLE_MEASURE_FONT_SIZE, textWidth),
         textX,
         y + CARD_TITLE_Y_PADDING * this.scale,
         CARD_TITLE_DRAW_FONT_SIZE * this.scale,
         sg.UiStyleMath.scaleAlpha(CARD_TITLE_COLOR, reveal)
      );
      sg.UiRenderer.drawText(
         this.ellipsize(description, CARD_DESCRIPTION_MEASURE_FONT_SIZE, textWidth),
         textX,
         y + CARD_DESCRIPTION_Y_PADDING * this.scale,
         CARD_DESCRIPTION_DRAW_FONT_SIZE * this.scale,
         sg.UiStyleMath.scaleAlpha(CARD_DESCRIPTION_COLOR, reveal)
      );
   }

   protected abstract String heading();

   protected abstract void buildContent();

   protected void drawSectionLabel(String label, String rightLabel, float y, int index) {
      float reveal = this.revealProgress(index);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(reveal));
      sg.UiRenderer.drawText(
         label,
         this.contentX + this.contentXOffset(reveal),
         y,
         SECTION_LABEL_FONT_SIZE * this.scale,
         sg.UiStyleMath.scaleAlpha(SECTION_LABEL_COLOR, reveal)
      );
      if (!rightLabel.isEmpty()) {
         sg.UiRenderer.drawText(
            rightLabel,
            this.contentX + this.contentWidth - sg.UiRenderer.textWidth(rightLabel, RIGHT_LABEL_MEASURE_FONT_SIZE * this.scale),
            y + 1.0F * this.scale,
            RIGHT_LABEL_DRAW_FONT_SIZE * this.scale,
            sg.UiStyleMath.scaleAlpha(RIGHT_LABEL_COLOR, reveal)
         );
      }
   }

   protected float revealProgress(int index) {
      return sg.UiStyleMath.staggeredProgress(Util.getMillis() - this.openedAtMillis, index);
   }

   protected boolean hitTest(
      int mouseX,
      int mouseY,
      int x,
      int y,
      int width,
      int height
   ) {
      return mouseX >= x
         && mouseX < x + width
         && mouseY >= y
         && mouseY < y + height;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   @Override
   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float tickDelta) {
   }

   protected void afterFrameFlush(GuiGraphics graphics) {
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   protected void drawDeleteButton(int y, int mouseX, int mouseY, int index) {
      float reveal = this.revealProgress(index);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(reveal));
      int buttonSize = this.scaledPixels(DELETE_DRAW_SIZE);
      int buttonX = this.contentX + this.contentWidth - this.scaledPixels(DELETE_DRAW_RIGHT_INSET);
      int buttonY = y + this.scaledPixels(DELETE_DRAW_Y_PADDING);
      boolean hovered = this.hitTest(
         mouseX,
         mouseY,
         buttonX,
         buttonY,
         buttonSize,
         buttonSize
      );
      if (hovered) {
         sg.UiRenderer.drawRoundedRect(
            buttonX,
            buttonY,
            buttonSize,
            buttonSize,
            sg.CornerRadii.all(DELETE_HOVER_RADIUS * this.scale),
            sg.UiStyleMath.scaleAlpha(DELETE_HOVER_FILL_COLOR, DELETE_HOVER_FILL_ALPHA * reveal)
         );
      }

      float fontSize = DELETE_FONT_SIZE * this.scale;
      int glyphColor = hovered ? sg.UiStyleMath.lerpColor(DELETE_HOVER_COLOR, DELETE_HOVER_BLEND_COLOR, DELETE_HOVER_BLEND_FACTOR) : DELETE_COLOR;
      sg.UiRenderer.drawCenteredText(
         DELETE_GLYPH,
         buttonX + buttonSize / 2.0F,
         buttonY + (buttonSize - fontSize) / 2.0F,
         fontSize,
         sg.UiStyleMath.scaleAlpha(glyphColor, reveal)
      );
   }

   protected String ellipsize(String text, float fontSize, float maxWidth) {
      String displayText = text == null ? "" : text;
      if (sg.UiRenderer.textWidth(displayText, fontSize * this.scale) <= maxWidth) {
         return displayText;
      }

      while (
         displayText.length() > 1
            && sg.UiRenderer.textWidth(displayText + "…", fontSize * this.scale) > maxWidth
      ) {
         displayText = displayText.substring(0, displayText.length() - 1);
      }

      return displayText + "…";
   }

   protected void drawPanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha,
      float shadeAlpha
   ) {
      sg.UiRenderer.drawFixedShadePanel(
         x,
         y,
         width,
         height,
         sg.CornerRadii.all(radius),
         alpha,
         shadeAlpha,
         PANEL_OUTLINE_COLOR
      );
   }

   @Override
   protected final void init() {
      this.scale = sg.UiRenderer.resolutionScale();
      this.contentX = this.scaledPixels(INITIAL_CONTENT_X);
      this.contentWidth = this.scaledPixels(INITIAL_CONTENT_WIDTH);
      long nowMillis = Util.getMillis();
      if (this.openedAtMillis == 0L) {
         this.openedAtMillis = nowMillis;
      }

      if (!this.preserveListAnimation) {
         this.listOpenedAtMillis = nowMillis;
      }

      this.scrollOffset = 0;
      this.backButton = new sg.AnimatedIconButton(
            this.contentX,
            this.scaledPixels(BACK_BUTTON_Y),
            this.scaledPixels(BACK_BUTTON_WIDTH),
            this.scaledPixels(BACK_BUTTON_HEIGHT),
            Component.literal(BACK_LABEL),
            null,
            0,
            this::onClose
         )
         .fontSize(BACK_FONT_SIZE * this.scale)
         .entranceIndex(0)
         .openedAtMillis(this.openedAtMillis);
      this.addRenderableWidget(this.backButton);
      if (this.minecraft.level == null && this.showsSidebar()) {
         int sidebarWidth = this.scaledPixels(SIDEBAR_WIDTH);
         this.addRenderableWidget(
            new sg.MenuSceneControlsWidget(
               this.width - this.scaledPixels(SIDEBAR_RIGHT_INSET) - sidebarWidth,
               this.scaledPixels(SIDEBAR_Y),
               sidebarWidth,
               this.scaledPixels(SIDEBAR_HEIGHT),
               1
            )
         );
      }

      this.buildContent();
   }

   protected boolean isRowFullyVisible(int rowY, int viewportY, int viewportHeight, int rowHeight) {
      return rowY >= viewportY
         && rowY + rowHeight <= viewportY + viewportHeight;
   }

   protected MenuPageScreen(Screen parent, String title) {
      super(Component.literal(title));
      this.parent = parent;
   }

   protected float headingRevealMultiplier() {
      return 1.0F;
   }

   protected int scrollByRows(double verticalScroll, int contentHeight, int visibleHeight, int rowHeight) {
      int maxScrollRows = Math.max(0, (contentHeight - visibleHeight + rowHeight - 1) / rowHeight);
      int scrollRow = Mth.clamp(this.scrollOffset / rowHeight - (int)Math.signum(verticalScroll), 0, maxScrollRows);
      this.scrollOffset = scrollRow * rowHeight;
      return this.scrollOffset;
   }

   protected boolean isDeleteButtonHovered(int mouseX, int mouseY, int rowY) {
      return this.hitTest(
         mouseX,
         mouseY,
         this.contentX + this.contentWidth - this.scaledPixels(DELETE_HIT_RIGHT_INSET),
         rowY + this.scaledPixels(DELETE_HIT_Y_PADDING),
         this.scaledPixels(DELETE_HIT_WIDTH),
         this.scaledPixels(DELETE_HIT_HEIGHT)
      );
   }

   protected boolean drawsMenuBackdrop() {
      return true;
   }

   protected long openedAtMillis() {
      return this.openedAtMillis;
   }

   protected boolean showsSidebar() {
      return true;
   }
}
