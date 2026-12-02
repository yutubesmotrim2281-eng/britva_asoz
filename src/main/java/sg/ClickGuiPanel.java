package sg;

import lombok.Generated;
import net.minecraft.client.gui.GuiGraphics;

public abstract class ClickGuiPanel {
   protected final sg.ClickGuiLayout layout;
   private static final float CLOSE_BUTTON_SIZE = 10.0F;
   private static final float CLOSE_BUTTON_RIGHT_PADDING = 8.0F;

   @Generated
   public sg.ClickGuiLayout getLayout() {
      return this.layout;
   }

   public boolean mouseClicked(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int button) {
      return false;
   }

   public boolean containsCloseButton(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      float closeButtonSize = CLOSE_BUTTON_SIZE;
      return this.layout
         .contains(
            mouseX,
            mouseY,
            box.x() + box.w() - CLOSE_BUTTON_RIGHT_PADDING - closeButtonSize,
            box.y() + this.layout.getHeaderHeight() / 2.0F - closeButtonSize / 2.0F,
            closeButtonSize,
            closeButtonSize
         );
   }

   protected ClickGuiPanel(sg.ClickGuiLayout layout) {
      this.layout = layout;
   }

   public boolean mouseReleased() {
      return false;
   }

   public boolean mouseScrolled(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, double scrollAmount) {
      return false;
   }

   public void render(GuiGraphics graphics, sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      this.render(graphics, box, mouseX, mouseY, 1.0F);
   }

   public boolean mouseDragged(float mouseX, float mouseY, int button) {
      return false;
   }

   public abstract void render(GuiGraphics graphics, sg.ClickGuiLayout.Box box, float mouseX, float mouseY, float alpha);
}
