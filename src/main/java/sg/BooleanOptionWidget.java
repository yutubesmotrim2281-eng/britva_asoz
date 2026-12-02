package sg;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class BooleanOptionWidget extends AbstractWidget {
   private final String title;
   private final Supplier<String> descriptionSupplier;
   private final BooleanSupplier valueSupplier;
   private final Consumer<Boolean> valueSetter;
   private final BooleanSupplier availabilitySupplier;
   private final long revealStartMillis = Util.getMillis();
   private int revealIndex;
   private final sg.UiMotion.Spring selectionSpring = new sg.UiMotion.Spring(sg.UiMotion.ELASTIC_CURVE);
   private final sg.UiMotion.Spring hoverSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private final sg.UiMotion.Spring pressSpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
   private boolean pressed;
   private static final float UNAVAILABLE_ALPHA = 0.45F;
   private static final float CARD_CORNER_RADIUS = 12.0F;
   private static final float TOP_ROW_CORNER_RADIUS = 14.0F;
   private static final float BOTTOM_ROW_CORNER_RADIUS = 14.0F;
   private static final int ROW_HOVER_COLOR = 352321535;
   private static final float PRESS_HIGHLIGHT_STRENGTH = 0.6F;
   private static final float MIN_DIVIDER_THICKNESS = 0.5F;
   private static final float DIVIDER_SCALE_THICKNESS = 0.5F;
   private static final float DIVIDER_LEFT_INSET = 14.0F;
   private static final float DIVIDER_WIDTH_INSET = 14.0F;
   private static final int DIVIDER_COLOR = 536870911;
   private static final float CARD_IDLE_OPACITY = 0.12F;
   private static final float CARD_HOVER_OPACITY = 0.2F;
   private static final int CARD_COLOR = 318767103;
   private static final float TITLE_FONT_SIZE = 12.0F;
   private static final float SINGLE_TITLE_LEFT_INSET = 14.0F;
   private static final int SINGLE_TITLE_COLOR = -788742;
   private static final float DESCRIPTION_TITLE_LEFT_INSET = 14.0F;
   private static final int DESCRIPTION_TITLE_COLOR = -788742;
   private static final float DESCRIPTION_LEFT_INSET = 14.0F;
   private static final float DESCRIPTION_FONT_SIZE = 10.0F;
   private static final int DESCRIPTION_COLOR = -3551014;
   private static final float TOGGLE_WIDTH = 40.0F;
   private static final float TOGGLE_HEIGHT = 24.0F;
   private static final float TOGGLE_RIGHT_INSET = 14.0F;
   private static final int TOGGLE_OFF_COLOR = 872415231;
   private static final int TOGGLE_ON_COLOR = -8210689;
   private static final float THUMB_DIAMETER_INSET = 4.0F;
   private static final float THUMB_PRESS_STRETCH = 6.0F;
   private static final float THUMB_TRAVEL_INSET = 4.0F;
   private static final float THUMB_MIN_SPRING_PROGRESS = -0.08F;
   private static final float THUMB_MAX_SPRING_PROGRESS = 1.08F;
   private static final float UNAVAILABLE_THUMB_ALPHA = 0.7F;

   @Override
   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      long nowMillis = Util.getMillis();
      float revealProgress = sg.UiStyleMath.staggeredProgress(nowMillis - this.revealStartMillis, this.revealIndex);
      if (!(revealProgress <= 0.0F)) {
         float uiScale = sg.UiRenderer.resolutionScale();
         float x = this.getX();
         float y = this.getY();
         boolean checked = this.valueSupplier.getAsBoolean();
         boolean available = this.availabilitySupplier.getAsBoolean();
         float availabilityAlpha = available ? 1.0F : UNAVAILABLE_ALPHA;
         float selectionPosition = this.selectionSpring.update(checked ? 1.0F : 0.0F);
         float selectionProgress = Mth.clamp(selectionPosition, 0.0F, 1.0F);
         float hoverProgress = Mth.clamp(this.hoverSpring.update(available && this.isHovered() ? 1.0F : 0.0F), 0.0F, 1.0F);
         this.pressed = this.pressed && sg.UiMotion.isLeftMouseDown();
         float pressProgress = Mth.clamp(this.pressSpring.update(this.pressed && this.isHovered() ? 1.0F : 0.0F), 0.0F, 1.0F);
         sg.CornerRadii cornerRadii = sg.CornerRadii.all(
            Math.min(CARD_CORNER_RADIUS * uiScale, this.height / 2.0F)
         );
         if (this.britvaRow != 0) {
            float topCornerRadius = (this.britvaRow & 2) != 0 ? TOP_ROW_CORNER_RADIUS * uiScale : 0.0F;
            float bottomCornerRadius = (this.britvaRow & 4) != 0 ? BOTTOM_ROW_CORNER_RADIUS * uiScale : 0.0F;
            sg.UiRenderer.drawRoundedRect(
               x,
               y,
               this.width,
               this.height,
               sg.CornerRadii.of(
                  bottomCornerRadius, topCornerRadius, bottomCornerRadius, topCornerRadius
               ),
               sg.UiStyleMath.scaleAlpha(ROW_HOVER_COLOR, (hoverProgress + pressProgress * PRESS_HIGHLIGHT_STRENGTH) * revealProgress)
            );
            if ((this.britvaRow & 4) == 0) {
               float dividerThickness = Math.max(MIN_DIVIDER_THICKNESS, uiScale * DIVIDER_SCALE_THICKNESS);
               sg.UiRenderer.drawRoundedRect(
                  x + DIVIDER_LEFT_INSET * uiScale,
                  y + this.height - dividerThickness,
                  this.width - DIVIDER_WIDTH_INSET * uiScale,
                  dividerThickness,
                  sg.CornerRadii.zero(),
                  sg.UiStyleMath.scaleAlpha(DIVIDER_COLOR, revealProgress)
               );
            }
         } else {
            sg.UiRenderer.drawPanel(
               x,
               y,
               this.width,
               this.height,
               cornerRadii,
               revealProgress,
               Mth.lerp(hoverProgress, CARD_IDLE_OPACITY, CARD_HOVER_OPACITY),
               CARD_COLOR
            );
         }

         String description = this.descriptionSupplier == null ? "" : this.descriptionSupplier.get();
         float titleFontSize = TITLE_FONT_SIZE * uiScale;
         if (description.isEmpty()) {
            sg.UiRenderer.drawText(
               this.title,
               x + SINGLE_TITLE_LEFT_INSET * uiScale,
               y + (this.height - titleFontSize) / 2.0F,
               titleFontSize,
               sg.UiStyleMath.scaleAlpha(SINGLE_TITLE_COLOR, revealProgress * availabilityAlpha)
            );
         } else {
            sg.UiRenderer.drawText(
               this.title,
               x + DESCRIPTION_TITLE_LEFT_INSET * uiScale,
               y + this.height / 2.0F - titleFontSize - 1.0F * uiScale,
               titleFontSize,
               sg.UiStyleMath.scaleAlpha(DESCRIPTION_TITLE_COLOR, revealProgress * availabilityAlpha)
            );
            sg.UiRenderer.drawText(
               description,
               x + DESCRIPTION_LEFT_INSET * uiScale,
               y + this.height / 2.0F + 2.0F * uiScale,
               DESCRIPTION_FONT_SIZE * uiScale,
               sg.UiStyleMath.scaleAlpha(DESCRIPTION_COLOR, revealProgress * availabilityAlpha)
            );
         }

         float toggleWidth = TOGGLE_WIDTH * uiScale;
         float toggleHeight = TOGGLE_HEIGHT * uiScale;
         float toggleX = x + this.width - TOGGLE_RIGHT_INSET * uiScale - toggleWidth;
         float toggleY = y + (this.height - toggleHeight) / 2.0F;
         int trackColor = sg.UiStyleMath.lerpColor(TOGGLE_OFF_COLOR, TOGGLE_ON_COLOR, selectionProgress);
         sg.UiRenderer.drawRoundedRect(
            toggleX,
            toggleY,
            toggleWidth,
            toggleHeight,
            sg.CornerRadii.all(toggleHeight / 2.0F),
            sg.UiStyleMath.scaleAlpha(trackColor, revealProgress * availabilityAlpha)
         );
         float thumbDiameter = toggleHeight - THUMB_DIAMETER_INSET * uiScale;
         float thumbStretch = pressProgress * THUMB_PRESS_STRETCH * uiScale;
         float thumbTravel = toggleWidth
            - thumbDiameter
            - thumbStretch
            - THUMB_TRAVEL_INSET * uiScale;
         float thumbX = toggleX
            + 2.0F * uiScale
            + thumbTravel * Mth.clamp(selectionPosition, THUMB_MIN_SPRING_PROGRESS, THUMB_MAX_SPRING_PROGRESS);
         int thumbColor = sg.UiStyleMath.scaleAlpha(-1, revealProgress * (available ? 1.0F : UNAVAILABLE_THUMB_ALPHA));
         sg.UiRenderer.drawRoundedRect(
            thumbX,
            toggleY + 2.0F * uiScale,
            thumbDiameter + thumbStretch,
            thumbDiameter,
            sg.CornerRadii.all(thumbDiameter / 2.0F),
            thumbColor
         );
      }
   }

   public sg.BooleanOptionWidget withRowFlags(int rowFlags) {
      this.britvaRow = rowFlags;
      return this;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput narration) {
      this.defaultButtonNarrationText(narration);
   }

   public sg.BooleanOptionWidget withRevealIndex(int index) {
      this.revealIndex = index;
      return this;
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      if (this.availabilitySupplier.getAsBoolean()) {
         this.pressed = true;
         this.valueSetter.accept(!this.valueSupplier.getAsBoolean());
      }
   }

   public BooleanOptionWidget(
      int x,
      int y,
      int width,
      int height,
      String title,
      Supplier<String> descriptionSupplier,
      BooleanSupplier valueSupplier,
      Consumer<Boolean> valueSetter,
      BooleanSupplier availabilitySupplier
   ) {
      super(x, y, width, height, Component.literal(title));
      this.title = title;
      this.descriptionSupplier = descriptionSupplier;
      this.valueSupplier = valueSupplier;
      this.valueSetter = valueSetter;
      this.availabilitySupplier = availabilitySupplier;
   }
}
