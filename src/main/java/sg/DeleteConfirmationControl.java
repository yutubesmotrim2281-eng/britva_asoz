package sg;

import net.minecraft.Util;

public final class DeleteConfirmationControl {
   public static final int CLICK_IGNORED = 0;
   public static final int CLICK_ARMED = 1;
   public static final int CLICK_CONFIRMED = 2;
   private static final long шу = 3200L;
   private static final String к诶 = "Удалить";
   private final sg.UiMotion.Spring visibilitySpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private final sg.UiMotion.Spring confirmationSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE, 0.0F);
   private final sg.UiMotion.Spring hoverSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private final sg.UiMotion.Spring pressSpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
   private String displayedItemId = "";
   private String hoveredItemId = "";
   private String armedItemId = "";
   private long armedAtMillis;
   private float x;
   private float y;
   private float width;
   private float height;
   private boolean rendered;
   private static final long CONFIRMATION_TIMEOUT_MILLIS = 3200L;
   private static final float MAX_CONFIRMATION_OVERSHOOT = 1.08F;
   private static final float MIN_VISIBLE_PROGRESS = 0.01F;
   private static final float BUTTON_SIZE = 28.0F;
   private static final float LABEL_SIZE = 11.5F;
   private static final float ICON_SIZE = 13.0F;
   private static final String WIDTH_MEASURE_LABEL = "Удалить";
   private static final float EXPANDED_LABEL_PADDING = 12.0F;
   private static final float PRESS_INSET = 1.5F;
   private static final int BACKGROUND_COLOR = 452984831;
   private static final int HOVER_BACKGROUND_COLOR = 872367418;
   private static final int CONFIRM_BACKGROUND_COLOR = -1750980;
   private static final int CONFIRM_HOVER_BACKGROUND_COLOR = -47814;
   private static final int ICON_COLOR = -6116424;
   private static final int HOVER_ICON_COLOR = -38559;
   private static final float MIN_LABEL_PROGRESS = 0.01F;
   private static final String RENDER_LABEL = "Удалить";
   private static final float LABEL_FADE_START = 0.35F;
   private static final float LABEL_FADE_SPAN = 0.65F;
   private static final float MIN_CLICKABLE_PROGRESS = 0.5F;

   public String updateHoveredItem(String hoveredItemId) {
      if (!this.armedItemId.isEmpty() && Util.getMillis() - this.armedAtMillis > CONFIRMATION_TIMEOUT_MILLIS) {
         this.armedItemId = "";
      }

      this.hoveredItemId = hoveredItemId == null ? "" : hoveredItemId;
      if (!this.armedItemId.isEmpty()) {
         this.displayedItemId = this.armedItemId;
      } else if (!this.hoveredItemId.isEmpty() && !this.hoveredItemId.equals(this.displayedItemId)) {
         this.visibilitySpring.reset(0.0F);
         this.confirmationSpring.reset(0.0F);
         this.displayedItemId = this.hoveredItemId;
      }

      this.rendered = false;
      return this.displayedItemId;
   }

   private boolean contains(double mouseX, double mouseY) {
      return mouseX >= this.x
         && mouseX < this.x + this.width
         && mouseY >= this.y
         && mouseY < this.y + this.height;
   }

   public void render(
      float rightX,
      float rowY,
      float rowHeight,
      float alpha,
      int mouseX,
      int mouseY
   ) {
      float scale = sg.UiRenderer.resolutionScale();
      boolean armed = !this.armedItemId.isEmpty() && this.armedItemId.equals(this.displayedItemId);
      float visibility = Math.max(0.0F, Math.min(1.0F, this.visibilitySpring.update(!armed && !this.hoveredItemId.equals(this.displayedItemId) ? 0.0F : 1.0F)));
      float confirmationProgress = Math.max(0.0F, Math.min(MAX_CONFIRMATION_OVERSHOOT, this.confirmationSpring.update(armed ? 1.0F : 0.0F)));
      if (!(visibility <= MIN_VISIBLE_PROGRESS)) {
         float buttonSize = BUTTON_SIZE * scale;
         float labelFontSize = LABEL_SIZE * scale;
         float iconSize = ICON_SIZE * scale;
         float expandedWidth = buttonSize
            + sg.UiRenderer.textWidth(WIDTH_MEASURE_LABEL, labelFontSize)
            + EXPANDED_LABEL_PADDING * scale;
         float animatedWidth = buttonSize
            + (expandedWidth - buttonSize) * confirmationProgress;
         float pressInset = this.pressSpring
               .update(sg.UiMotion.isLeftMouseDown() && this.contains(mouseX, mouseY) ? 1.0F : 0.0F)
            * PRESS_INSET
            * scale;
         this.width = animatedWidth;
         this.height = buttonSize;
         this.x = rightX - animatedWidth;
         this.y = rowY + (rowHeight - buttonSize) / 2.0F;
         this.rendered = true;
         float hoverProgress = Math.max(
            0.0F, Math.min(1.0F, this.hoverSpring.update(this.contains(mouseX, mouseY) ? 1.0F : 0.0F))
         );
         float confirmationWeight = Math.min(1.0F, confirmationProgress);
         int hoverFillColor = sg.UiStyleMath.lerpColor(BACKGROUND_COLOR, HOVER_BACKGROUND_COLOR, hoverProgress);
         int fillColor = sg.UiStyleMath.lerpColor(
            hoverFillColor, sg.UiStyleMath.lerpColor(CONFIRM_BACKGROUND_COLOR, CONFIRM_HOVER_BACKGROUND_COLOR, hoverProgress), confirmationWeight
         );
         float visibleAlpha = alpha * visibility;
         sg.UiRenderer.drawRoundedRect(
            this.x + pressInset,
            this.y + pressInset,
            animatedWidth - pressInset * 2.0F,
            buttonSize - pressInset * 2.0F,
            sg.CornerRadii.all(buttonSize / 2.0F - pressInset),
            sg.UiStyleMath.scaleAlpha(fillColor, visibleAlpha)
         );
         int iconColor = sg.UiStyleMath.lerpColor(sg.UiStyleMath.lerpColor(ICON_COLOR, HOVER_ICON_COLOR, hoverProgress), -1, confirmationWeight);
         sg.UiIcon.TRASH
            .drawGlyph(
               this.x + (buttonSize - iconSize) / 2.0F,
               this.y + (buttonSize - iconSize) / 2.0F,
               iconSize,
               sg.UiStyleMath.scaleAlpha(iconColor, visibleAlpha)
            );
         if (confirmationWeight > MIN_LABEL_PROGRESS) {
            sg.UiRenderer.drawText(
               RENDER_LABEL,
               this.x + buttonSize - 2.0F * scale,
               this.y + (buttonSize - labelFontSize) / 2.0F,
               labelFontSize,
               sg.UiStyleMath.scaleAlpha(-1, visibleAlpha * Math.max(0.0F, (confirmationWeight - LABEL_FADE_START) / LABEL_FADE_SPAN))
            );
         }
      }
   }

   public String displayedItemId() {
      return this.displayedItemId;
   }

   public int click(double mouseX, double mouseY) {
      if (this.rendered && !(this.visibilitySpring.value() < MIN_CLICKABLE_PROGRESS) && this.contains(mouseX, mouseY)) {
         if (this.armedItemId.equals(this.displayedItemId)) {
            this.armedItemId = "";
            this.visibilitySpring.reset(0.0F);
            this.confirmationSpring.reset(0.0F);
            return 2;
         } else {
            this.armedItemId = this.displayedItemId;
            this.armedAtMillis = Util.getMillis();
            return 1;
         }
      } else {
         if (!this.armedItemId.isEmpty()) {
            this.armedItemId = "";
         }

         return 0;
      }
   }

   public float visibilityForItem(String itemId) {
      return itemId.equals(this.displayedItemId) ? Math.max(0.0F, Math.min(1.0F, this.visibilitySpring.value())) : 0.0F;
   }
}
