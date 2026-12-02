package sg;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class SegmentedChoiceWidget extends AbstractWidget {
   private final String[] labels;
   private final IntSupplier selectedIndex;
   private final IntConsumer onSelectionChanged;
   private final BooleanSupplier enabled;
   private long revealStartedAtMillis = Util.getMillis();
   private int revealIndex;
   private final sg.UiMotion.Spring selectionSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.UiMotion.Spring pressSpring = new sg.UiMotion.Spring(sg.UiMotion.FAST_CURVE, 0.0F);
   private boolean pressed;
   private static final String NARRATION_SEPARATOR = ", ";
   private static final float DISABLED_OPACITY = 0.45F;
   private static final float BASE_INSET = 3.0F;
   private static final float PRESS_INSET = 1.5F;
   private static final float BACKGROUND_RADIUS = 10.0F;
   private static final float BACKGROUND_SOFTNESS = 0.12F;
   private static final int BACKGROUND_COLOR = 318767103;
   private static final float SELECTION_RADIUS = 7.5F;
   private static final int SELECTION_COLOR = 1308622847;
   private static final float TEXT_SIZE = 11.0F;
   private static final int HOVER_TEXT_COLOR = -788742;
   private static final int TEXT_COLOR = -3551014;
   private static final int SELECTED_TEXT_COLOR = -788742;
   private static final float SELECTED_OPACITY_THRESHOLD = 0.5F;

   public SegmentedChoiceWidget(
      int x,
      int y,
      int width,
      int height,
      String[] labels,
      IntSupplier selectedIndex,
      IntConsumer onSelectionChanged,
      BooleanSupplier enabled
   ) {
      super(
         x,
         y,
         width,
         height,
         Component.literal(String.join(NARRATION_SEPARATOR, labels))
      );
      this.labels = labels;
      this.selectedIndex = selectedIndex;
      this.onSelectionChanged = onSelectionChanged;
      this.enabled = enabled;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput narration) {
      this.defaultButtonNarrationText(narration);
   }

   public sg.SegmentedChoiceWidget revealStartedAt(long startedAtMillis) {
      this.revealStartedAtMillis = startedAtMillis;
      return this;
   }

   public sg.SegmentedChoiceWidget revealIndex(int index) {
      this.revealIndex = index;
      return this;
   }

   @Override
   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      long nowMillis = Util.getMillis();
      float reveal = sg.UiStyleMath.staggeredProgress(nowMillis - this.revealStartedAtMillis, this.revealIndex);
      if (!(reveal <= 0.0F)) {
         float scale = sg.UiRenderer.resolutionScale();
         float x = this.getX();
         float y = this.getY();
         float width = this.width;
         float height = this.height;
         boolean enabled = this.enabled.getAsBoolean();
         float enabledOpacity = enabled ? 1.0F : DISABLED_OPACITY;
         int selected = Mth.clamp(this.selectedIndex.getAsInt(), 0, this.labels.length - 1);
         float animatedSelectedIndex = this.selectionSpring.update(selected);
         this.pressed = this.pressed && sg.UiMotion.isLeftMouseDown();
         float pressProgress = Mth.clamp(this.pressSpring.update(this.pressed ? 1.0F : 0.0F), 0.0F, 1.0F);
         float segmentWidth = width / this.labels.length;
         float inset = (BASE_INSET + pressProgress * PRESS_INSET) * scale;
         sg.CornerRadii backgroundRadii = sg.CornerRadii.all(
            Math.min(BACKGROUND_RADIUS * scale, height / 2.0F)
         );
         sg.UiRenderer.drawPanel(
            x,
            y,
            width,
            height,
            backgroundRadii,
            reveal,
            BACKGROUND_SOFTNESS,
            BACKGROUND_COLOR
         );
         sg.UiRenderer.drawRoundedRect(
            x + animatedSelectedIndex * segmentWidth + inset,
            y + inset,
            segmentWidth - inset * 2.0F,
            height - inset * 2.0F,
            sg.CornerRadii.all(
               Math.min(SELECTION_RADIUS * scale, (height - inset * 2.0F) / 2.0F)
            ),
            sg.UiStyleMath.scaleAlpha(SELECTION_COLOR, reveal * enabledOpacity)
         );
         float fontSize = TEXT_SIZE * scale;

         for (int segmentIndex = 0; segmentIndex < this.labels.length; segmentIndex++) {
            float selectionWeight = Mth.clamp(1.0F - Math.abs(animatedSelectedIndex - segmentIndex), 0.0F, 1.0F);
            float segmentX = x + segmentWidth * segmentIndex;
            boolean hovered = enabled
               && mouseX >= segmentX
               && mouseX < segmentX + segmentWidth
               && mouseY >= y
               && mouseY < y + height;
            int textColor = sg.UiStyleMath.lerpColor(hovered ? HOVER_TEXT_COLOR : TEXT_COLOR, SELECTED_TEXT_COLOR, selectionWeight);
            sg.UiRenderer.drawCenteredText(
               this.labels[segmentIndex],
               segmentX + segmentWidth / 2.0F,
               y + (height - fontSize) / 2.0F,
               fontSize,
               sg.UiStyleMath.scaleAlpha(
                  textColor, reveal * (selectionWeight > SELECTED_OPACITY_THRESHOLD ? 1.0F : enabledOpacity)
               )
            );
         }
      }
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      if (this.enabled.getAsBoolean()) {
         this.pressed = true;
         int clickedIndex = Mth.clamp((int)((mouseX - this.getX()) / ((double)this.width / this.labels.length)), 0, this.labels.length - 1);
         this.onSelectionChanged.accept(clickedIndex);
      }
   }
}
