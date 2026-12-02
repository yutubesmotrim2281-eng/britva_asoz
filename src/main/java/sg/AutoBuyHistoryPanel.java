package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class AutoBuyHistoryPanel {
   private final Animation scrollAnimation;
   private final Animation clearHoverAnimation;
   private final Animation clearPressAnimation;
   private final ThemeRenderer theme = new ThemeRenderer();
   private float targetScroll;
   private static final String HISTORY_ICON = "6";
   private static final String HISTORY_TITLE = "History";
   private static final float REMOVAL_ALPHA_THRESHOLD = 0.01F;
   private static final float VISIBLE_ALPHA_THRESHOLD = 0.01F;
   private static final float SCROLL_STEP = 26.0F;
   private static final float ROW_TEXT_ALPHA = 255.0F;
   private static final float ROW_BACKGROUND_ALPHA = 255.0F;
   private static final float ROW_LIGHT_ALPHA_REDUCTION = 66.0F;
   private static final float ROW_OUTLINE_ALPHA = 255.0F;
   private static final float ROW_RADIUS = 6.0F;
   private static final float HOVER_VISIBLE_THRESHOLD = 0.01F;
   private static final float HOVER_ALPHA = 6.0F;
   private static final float ITEM_PADDING = 10.0F;
   private static final float ITEM_ICON_SIZE = 16.0F;
   private static final float ITEM_ICON_ALPHA = 255.0F;
   private static final float ITEM_NAME_SIZE = 6.0F;
   private static final float ITEM_PRICE_SIZE = 6.0F;
   private static final float STATUS_RESERVED_WIDTH = 32.0F;
   private static final float STATUS_ICON_SIZE = 10.0F;
   private static final float STATUS_RIGHT_PADDING = 3.0F;
   private static final float CLEAR_TEXT_ALPHA = 255.0F;
   private static final float CLEAR_BACKGROUND_ALPHA = 255.0F;
   private static final float CLEAR_LIGHT_ALPHA_REDUCTION = 66.0F;
   private static final float CLEAR_OUTLINE_ALPHA = 255.0F;
   private static final float CLEAR_HOVER_OUTLINE_ALPHA = 255.0F;
   private static final float CLEAR_RADIUS = 4.0F;
   private static final float CLEAR_FONT_SIZE = 6.0F;
   private static final String CLEAR_LABEL = "Clear all";
   private static final float HEADER_HEIGHT = 25.0F;
   private static final float PANEL_PADDING = 6.0F;
   private static final float ROW_GAP = 3.0F;
   private static final float ROW_HEIGHT = 36.0F;
   private static final float CLEAR_BUTTON_HEIGHT = 18.0F;
   private static final float CLEAR_BUTTON_GAP = 6.0F;
   private static final float PANEL_BACKGROUND_ALPHA = 255.0F;
   private static final float PANEL_LIGHT_ALPHA_REDUCTION = 66.0F;
   private static final float HEADER_TEXT_ALPHA = 255.0F;
   private static final float PANEL_RADIUS = 10.0F;
   private static final float HEADER_BACKGROUND_ALPHA = 255.0F;
   private static final float HEADER_LIGHT_ALPHA_REDUCTION = 66.0F;
   private static final float HEADER_ICON_SIZE = 7.0F;
   private static final float HEADER_ICON_OFFSET_X = 8.0F;
   private static final float HEADER_ICON_OFFSET_Y = 9.0F;
   private static final float HEADER_TITLE_SIZE = 6.0F;
   private static final float HEADER_TITLE_OFFSET_X = 18.0F;
   private static final float HEADER_TITLE_OFFSET_Y = 10.0F;
   private static final String ELLIPSIS = "...";
   private static final String NO_PRICE_LABEL = "None";
   private static final String WAIT_ICON = "6";
   private static final String SUCCESS_ICON = "8";
   private static final String ERROR_ICON = "7";
   private static final String DEFAULT_STATUS_ICON = "6";
   private static final float FADED_ALPHA_THRESHOLD = 0.01F;

   private String getEntryLabel(sg.AutoBuyHistoryEntry entry) {
      return entry.getCount() <= 1
         ? entry.getDisplayName()
         : entry.getDisplayName() + " x" + entry.getCount();
   }

   public AutoBuyHistoryPanel() {
      int scrollDurationMillis = 180;
      int clearHoverDurationMillis = 180;
      int clearPressDurationMillis = 120;
      this.scrollAnimation = new Animation(Easing.SINE_IN_OUT, scrollDurationMillis);
      this.clearHoverAnimation = new Animation(Easing.SINE_IN_OUT, clearHoverDurationMillis);
      this.clearPressAnimation = new Animation(Easing.SINE_IN_OUT, clearPressDurationMillis);
      this.scrollAnimation.snapTo(0.0F);
      this.clearHoverAnimation.snapTo(0.0F);
      this.clearPressAnimation.snapTo(0.0F);
   }

   private String formatGroupedPrice(int price) {
      String priceDigits = Integer.toString(Math.max(0, price));
      int firstGroupLength = priceDigits.length() % 3;
      if (firstGroupLength == 0) {
         firstGroupLength = 3;
      }

      StringBuilder groupedPrice = new StringBuilder(priceDigits.length() + priceDigits.length() / 3);
      groupedPrice.append(priceDigits, 0, firstGroupLength);

      for (int groupStart = firstGroupLength;
         groupStart < priceDigits.length();
         groupStart += 3
      ) {
         groupedPrice.append(',').append(priceDigits, groupStart, groupStart + 3);
      }

      return groupedPrice.toString();
   }

   private void removeFadedEntries(List<sg.AutoBuyHistoryEntry> entries) {
      if (!entries.isEmpty()) {
         entries.removeIf(entry -> entry.isError() && entry.getVisibilityProgress() <= FADED_ALPHA_THRESHOLD);
      }
   }

   private int getStatusColor(sg.PurchaseStatus status) {
      if (status == sg.PurchaseStatus.Wait) {
         return ColorUtils.argb(220, 220, 220, 255);
      } else if (status == sg.PurchaseStatus.Success) {
         return ColorUtils.argb(90, 220, 120, 255);
      } else {
         return status == sg.PurchaseStatus.Error ? ColorUtils.argb(230, 80, 80, 255) : ColorUtils.argb(220, 220, 220, 255);
      }
   }

   public boolean mouseScrolled(
      double scrollAmount,
      float mouseX,
      float mouseY,
      float x,
      float y,
      float width,
      float height,
      float scale
   ) {
      sg.AutoBuyHistoryPanel.Layout layout = this.computeLayout(y, height, scale);
      if (mouseX >= x
         && mouseX <= x + width
         && mouseY >= y + layout.headH()
         && mouseY <= layout.viewBottom()) {
         float scrollStep = SCROLL_STEP * scale;
         this.targetScroll -= (float)scrollAmount * scrollStep;
         return true;
      } else {
         return false;
      }
   }

   private void renderEntry(
      GuiGraphics graphics,
      sg.AutoBuyHistoryEntry entry,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      float alpha,
      float viewTop,
      float viewBottom,
      float scale
   ) {
      float alphaSquared = alpha * alpha;
      float alphaCubed = alphaSquared * alpha;
      int textAlpha = Math.round(alphaSquared * ROW_TEXT_ALPHA);
      int backgroundAlpha = Math.round(alphaSquared * (ROW_BACKGROUND_ALPHA - ROW_LIGHT_ALPHA_REDUCTION * this.theme.materialStyleProgress()));
      int backgroundColor = ColorUtils.argb(15, 15, 15, backgroundAlpha);
      int outlineColor = ColorUtils.argb(22, 22, 22, Math.round(alphaCubed * ROW_OUTLINE_ALPHA));
      float visibleTop = Math.max(y, viewTop);
      float visibleBottom = Math.min(y + height, viewBottom);
      boolean hovered = visibleBottom > visibleTop
         && mouseX >= x
         && mouseX <= x + width
         && mouseY >= visibleTop
         && mouseY <= visibleBottom;
      entry.getHoverAnimation().animateTo(hovered ? 1.0F : 0.0F);
      float hoverProgress = entry.getHoverAnimation().getValue();
      float radius = ROW_RADIUS * scale;
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         backgroundColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         radius,
         outlineColor,
         1.0F
      );
      if (hoverProgress > HOVER_VISIBLE_THRESHOLD) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            radius,
            ColorUtils.argb(255, 255, 255, Math.round(hoverProgress * HOVER_ALPHA * alphaSquared))
         );
      }

      float itemPadding = ITEM_PADDING * scale;
      float iconSize = ITEM_ICON_SIZE * scale;
      float iconX = x + itemPadding;
      float iconY = y + height / 2.0F - iconSize / 2.0F;
      sg.ShaderGuiDrawing.ItemTexture.draw(
         graphics,
         entry.getDisplayStack(),
         iconX,
         iconY,
         iconSize,
         ColorUtils.argb(255, 255, 255, Math.round(ITEM_ICON_ALPHA * alphaSquared))
      );
      float textX = iconX + iconSize + itemPadding / 2.0F;
      float textWidth = width - (textX - x) - itemPadding;
      float nameFontSize = ITEM_NAME_SIZE * scale;
      float priceFontSize = ITEM_PRICE_SIZE * scale;
      float statusReservedWidth = STATUS_RESERVED_WIDTH * scale;
      String itemLabel = this.ellipsize(
         this.getEntryLabel(entry), textWidth - statusReservedWidth, nameFontSize
      );
      float nameFontHeight = Fonts.V8.get(nameFontSize).fontSize();
      float priceFontHeight = Fonts.JOST_REGULAR.get(priceFontSize).fontSize();
      float lineGap = 2.0F * scale;
      float textBlockHeight = nameFontHeight + lineGap + priceFontHeight;
      float textY = y + height / 2.0F - textBlockHeight / 2.0F;
      Fonts.V8
         .get(nameFontSize)
         .drawString(
            itemLabel,
            textX,
            textY,
            ColorUtils.argb(255, 255, 255, textAlpha)
         );
      Fonts.JOST_REGULAR
         .get(priceFontSize)
         .drawString(
            this.formatPriceLabel(entry.getPrice()),
            textX,
            textY + nameFontHeight + lineGap,
            ColorUtils.argb(163, 163, 163, textAlpha)
         );
      this.renderStatusTransition(
         entry,
         x,
         y,
         width,
         height,
         itemPadding,
         alpha,
         scale
      );
   }

   private String ellipsize(String text, float maxWidth, float fontSize) {
      if (text == null) {
         return "";
      }

      if (Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text) <= maxWidth) {
         return text;
      }

      String ellipsis = ELLIPSIS;
      float ellipsisWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(ellipsis);
      if (ellipsisWidth >= maxWidth) {
         return "";
      }

      String trimmedText = text;

      while (
         !trimmedText.isEmpty()
            && Fonts.SUS_MEDIUM.get(fontSize).stringWidth(trimmedText) + ellipsisWidth > maxWidth
      ) {
         trimmedText = trimmedText.substring(0, trimmedText.length() - 1);
      }

      return trimmedText + ellipsis;
   }

   private sg.AutoBuyHistoryPanel.Layout computeLayout(float y, float height, float scale) {
      float headerHeight = HEADER_HEIGHT * scale;
      float padding = PANEL_PADDING * scale;
      float rowGap = ROW_GAP * scale;
      float rowHeight = ROW_HEIGHT * scale;
      float clearButtonHeight = CLEAR_BUTTON_HEIGHT * scale;
      float clearButtonGap = CLEAR_BUTTON_GAP * scale;
      float viewTop = y + headerHeight + padding;
      float viewBottom = y
         + height
         - padding
         - clearButtonHeight
         - clearButtonGap;
      float viewHeight = Math.max(0.0F, viewBottom - viewTop);
      float rowStep = rowHeight + rowGap;
      return new sg.AutoBuyHistoryPanel.Layout(
         headerHeight,
         padding,
         rowGap,
         rowHeight,
         clearButtonHeight,
         clearButtonGap,
         viewTop,
         viewBottom,
         viewHeight,
         rowStep
      );
   }

   private void renderPanelBackground(
      float x,
      float y,
      float width,
      float height,
      String icon,
      String title,
      float alpha,
      float headerHeight,
      float scale
   ) {
      float alphaSquared = alpha * alpha;
      float alphaFourth = alphaSquared * alphaSquared;
      float materialProgress = this.theme.materialStyleProgress();
      int backgroundAlpha = Math.round(alpha * (PANEL_BACKGROUND_ALPHA - PANEL_LIGHT_ALPHA_REDUCTION * materialProgress));
      int headerTextAlpha = Math.round(alphaSquared * HEADER_TEXT_ALPHA);
      float radius = PANEL_RADIUS * scale;
      this.theme
         .drawMaterialPanel(x, y, width, height, radius, alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(12, 12, 12, backgroundAlpha)
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         headerHeight,
         radius,
         2.0F * scale,
         radius,
         2.0F * scale,
         ColorUtils.argb(15, 15, 15, Math.round(alphaFourth * (HEADER_BACKGROUND_ALPHA - HEADER_LIGHT_ALPHA_REDUCTION * materialProgress)))
      );
      Fonts.ICONS
         .get(HEADER_ICON_SIZE * scale)
         .drawString(
            icon,
            x + HEADER_ICON_OFFSET_X * scale,
            y + HEADER_ICON_OFFSET_Y * scale,
            ColorUtils.argb(255, 255, 255, headerTextAlpha)
         );
      Fonts.ICONS
         .get(HEADER_TITLE_SIZE * scale)
         .drawString(
            title,
            x + HEADER_TITLE_OFFSET_X * scale,
            y + HEADER_TITLE_OFFSET_Y * scale,
            ColorUtils.argb(255, 255, 255, headerTextAlpha)
         );
   }

   private sg.AutoBuyHistoryEntry hitTestEntry(
      float mouseX,
      float mouseY,
      float x,
      float y,
      float width,
      float height,
      float scale
   ) {
      List<sg.AutoBuyHistoryEntry> entries = sg.AuctionPurchaseTracker.currentTracker().history();
      sg.AutoBuyHistoryPanel.Layout layout = this.computeLayout(y, height, scale);
      float rowX = x + layout.pad();
      float rowWidth = width - layout.pad() * 2.0F;
      float contentY = layout.viewY() - this.scrollAnimation.getValue();

      for (int entryIndex = 0; entryIndex < entries.size(); entryIndex++) {
         sg.AutoBuyHistoryEntry entry = entries.get(entryIndex);
         float rowY = contentY
            + entry.initializeRowOffset(entryIndex * layout.step());
         float visibleTop = Math.max(rowY, y + layout.headH());
         float visibleBottom = Math.min(
            rowY + layout.itemH(), layout.viewBottom()
         );
         if (!(visibleBottom <= visibleTop)
            && !(mouseX < rowX)
            && !(mouseX > rowX + rowWidth)
            && !(mouseY < visibleTop)
            && !(mouseY > visibleBottom)) {
            return entry;
         }
      }

      return null;
   }

   private void clearHistory() {
      sg.AuctionPurchaseTracker.currentTracker().clearPendingPurchases();
      sg.AuctionPurchaseTracker.currentTracker().history().forEach(sg.AutoBuyHistoryEntry::requestRemoval);
   }

   private void renderClearButton(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      float alpha,
      float scale
   ) {
      boolean hovered = mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + height;
      this.clearHoverAnimation.animateTo(hovered ? 1.0F : 0.0F);
      this.clearPressAnimation.animateTo(0.0F);
      float hoverProgress = this.clearHoverAnimation.getValue();
      float pressedProgress = this.clearPressAnimation.getValue();
      float alphaSquared = alpha * alpha;
      float alphaCubed = alphaSquared * alpha;
      int textAlpha = Math.round(alphaCubed * CLEAR_TEXT_ALPHA);
      int backgroundAlpha = Math.round(alphaCubed * (CLEAR_BACKGROUND_ALPHA - CLEAR_LIGHT_ALPHA_REDUCTION * this.theme.materialStyleProgress()));
      int baseBackgroundColor = ColorUtils.argb(15, 15, 15, backgroundAlpha);
      int pressedBackgroundColor = ColorUtils.argb(17, 17, 17, backgroundAlpha);
      int baseOutlineColor = ColorUtils.argb(22, 22, 22, Math.round(alphaSquared * alpha * CLEAR_OUTLINE_ALPHA));
      int hoverOutlineColor = ColorUtils.argb(28, 28, 28, Math.round(alphaSquared * alpha * CLEAR_HOVER_OUTLINE_ALPHA));
      int subduedTextColor = ColorUtils.argb(163, 163, 163, textAlpha);
      int whiteTextColor = ColorUtils.argb(255, 255, 255, textAlpha);
      float radius = CLEAR_RADIUS * scale;
      float fontSize = CLEAR_FONT_SIZE * scale;
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.lerp(baseBackgroundColor, pressedBackgroundColor, pressedProgress)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.lerp(baseOutlineColor, hoverOutlineColor, hoverProgress),
         1.0F
      );
      String label = CLEAR_LABEL;
      float labelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(label);
      float fontHeight = Fonts.SUS_MEDIUM.get(fontSize).fontSize();
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(
            label,
            x + width / 2.0F - labelWidth / 2.0F,
            y + height / 2.0F - fontHeight / 2.0F,
            ColorUtils.lerp(subduedTextColor, whiteTextColor, hoverProgress)
         );
   }

   private String getStatusIcon(sg.PurchaseStatus status) {
      if (status == sg.PurchaseStatus.Wait) {
         return WAIT_ICON;
      } else if (status == sg.PurchaseStatus.Success) {
         return SUCCESS_ICON;
      } else {
         return status == sg.PurchaseStatus.Error ? ERROR_ICON : DEFAULT_STATUS_ICON;
      }
   }

   private void renderStatusTransition(
      sg.AutoBuyHistoryEntry entry,
      float x,
      float y,
      float width,
      float height,
      float padding,
      float alpha,
      float scale
   ) {
      float transitionProgress = entry.getStatusTransitionProgress();
      sg.PurchaseStatus previousStatus = entry.getPreviousPurchaseStatus();
      sg.PurchaseStatus currentStatus = entry.getStatus();
      String previousIcon = this.getStatusIcon(previousStatus);
      String currentIcon = this.getStatusIcon(currentStatus);
      int previousAlpha = Math.round(
         ColorUtils.alpha(this.getStatusColor(previousStatus)) * (1.0F - transitionProgress) * alpha
      );
      int currentAlpha = Math.round(ColorUtils.alpha(this.getStatusColor(currentStatus)) * transitionProgress * alpha);
      int previousColor = ColorUtils.withAlpha(this.getStatusColor(previousStatus), previousAlpha);
      int currentColor = ColorUtils.withAlpha(this.getStatusColor(currentStatus), currentAlpha);
      float iconFontSize = STATUS_ICON_SIZE * scale;
      float iconWidth = Math.max(
         Fonts.ICONS.get(iconFontSize).stringWidth(previousIcon),
         Fonts.ICONS.get(iconFontSize).stringWidth(currentIcon)
      );
      float iconHeight = Fonts.ICONS.get(iconFontSize).fontSize();
      float iconX = x
         + width
         - padding
         - iconWidth
         - STATUS_RIGHT_PADDING * scale;
      float iconY = y + height / 2.0F - iconHeight / 2.0F;
      if (previousAlpha > 0) {
         Fonts.ICONS
            .get(iconFontSize)
            .drawString(previousIcon, iconX, iconY, previousColor);
      }

      if (currentAlpha > 0) {
         Fonts.ICONS
            .get(iconFontSize)
            .drawString(currentIcon, iconX, iconY, currentColor);
      }
   }

   private String formatPriceLabel(int price) {
      return price <= 0 ? NO_PRICE_LABEL : "$" + this.formatGroupedPrice(price);
   }

   public void render(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY,
      float guiScaleFactor,
      float scale
   ) {
      List<sg.AutoBuyHistoryEntry> entries = sg.AuctionPurchaseTracker.currentTracker().history();
      float fullAlpha = 1.0F;
      sg.AutoBuyHistoryPanel.Layout layout = this.computeLayout(y, height, scale);
      this.theme.updateMaterialStyle(fullAlpha);
      this.renderPanelBackground(
         x,
         y,
         width,
         height,
         HISTORY_ICON,
         HISTORY_TITLE,
         fullAlpha,
         layout.headH(),
         scale
      );
      this.removeFadedEntries(entries);
      this.updateScroll(entries, layout.viewH(), layout.step(), layout.gap());
      float contentY = layout.viewY() - this.scrollAnimation.getValue();
      int scissorLeft = Math.round(x / guiScaleFactor);
      int scissorTop = Math.round((y + layout.headH()) / guiScaleFactor);
      int scissorRight = Math.round((x + width) / guiScaleFactor);
      int scissorBottom = Math.round(layout.viewBottom() / guiScaleFactor);
      graphics.enableScissor(scissorLeft, scissorTop, scissorRight, scissorBottom);
      List<sg.AutoBuyHistoryEntry> removedEntries = new ArrayList<>();

      for (int entryIndex = 0; entryIndex < entries.size(); entryIndex++) {
         sg.AutoBuyHistoryEntry entry = entries.get(entryIndex);
         float animatedRowOffset = entry.animateRowOffset(
            entryIndex * layout.step(), layout.step()
         );
         float rowY = contentY + animatedRowOffset;
         if (rowY > layout.viewBottom()) {
            break;
         }

         if (!(rowY + layout.itemH() < y + layout.headH())) {
            float entryAlpha = fullAlpha * entry.getVisibilityProgress();
            if (entryAlpha <= REMOVAL_ALPHA_THRESHOLD && entry.isRemovalRequested()) {
               removedEntries.add(entry);
            } else if (!(entryAlpha <= VISIBLE_ALPHA_THRESHOLD)) {
               if (entry.isError()) {
                  entry.requestRemoval();
               }

               this.renderEntry(
                  graphics,
                  entry,
                  x + layout.pad(),
                  rowY,
                  width - layout.pad() * 2.0F,
                  layout.itemH(),
                  mouseX,
                  mouseY,
                  entryAlpha,
                  y + layout.headH(),
                  layout.viewBottom(),
                  scale
               );
            }
         }
      }

      if (!removedEntries.isEmpty()) {
         entries.removeAll(removedEntries);
      }

      graphics.disableScissor();
      this.renderClearButton(
         x + layout.pad(),
         y + height - layout.pad() - layout.btnH(),
         width - layout.pad() * 2.0F,
         layout.btnH(),
         mouseX,
         mouseY,
         fullAlpha,
         scale
      );
   }

   public boolean mouseClicked(
      float mouseX,
      float mouseY,
      int button,
      float x,
      float y,
      float width,
      float height,
      float scale
   ) {
      sg.AutoBuyHistoryEntry clickedEntry = this.hitTestEntry(
         mouseX,
         mouseY,
         x,
         y,
         width,
         height,
         scale
      );
      if (clickedEntry != null && button == 1) {
         clickedEntry.requestRemoval();
         return true;
      } else if (button != 0) {
         return false;
      } else {
         sg.AutoBuyHistoryPanel.Layout layout = this.computeLayout(y, height, scale);
         float clearButtonX = x + layout.pad();
         float clearButtonY = y
            + height
            - layout.pad()
            - layout.btnH();
         float clearButtonWidth = width - layout.pad() * 2.0F;
         if (mouseX >= clearButtonX
            && mouseX <= clearButtonX + clearButtonWidth
            && mouseY >= clearButtonY
            && mouseY <= clearButtonY + layout.btnH()) {
            this.clearPressAnimation.snapTo(1.0F);
            this.clearHistory();
            return true;
         } else {
            return false;
         }
      }
   }

   private void updateScroll(List<sg.AutoBuyHistoryEntry> entries, float viewHeight, float rowStep, float rowGap) {
      float contentHeight = entries.isEmpty()
         ? 0.0F
         : entries.size() * rowStep - rowGap;
      float maximumScroll = Math.max(0.0F, contentHeight - viewHeight);
      this.targetScroll = Mth.clamp(this.targetScroll, 0.0F, maximumScroll);
      this.scrollAnimation.animateTo(this.targetScroll);
   }

   private record Layout(float headH, float pad, float gap, float itemH, float btnH, float btnGap, float viewY, float viewBottom, float viewH, float step) {
   }
}
