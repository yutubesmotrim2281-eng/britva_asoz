package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

public class SlotTooltipEvent extends CancellableEvent {
   private GuiGraphics graphics;
   private int mouseX;
   private int mouseY;
   private Slot slot;
   private AbstractContainerScreen<?> screen;

   @Generated
   public void setMouseY(int mouseY) {
      this.mouseY = mouseY;
   }

   @Generated
   public Slot getSlot() {
      return this.slot;
   }

   @Generated
   public AbstractContainerScreen<?> getScreen() {
      return this.screen;
   }

   @Generated
   public void setScreen(AbstractContainerScreen<?> screen) {
      this.screen = screen;
   }

   @Generated
   public void setSlot(Slot slot) {
      this.slot = slot;
   }

   @Generated
   public void setMouseX(int mouseX) {
      this.mouseX = mouseX;
   }

   @Generated
   public int getMouseY() {
      return this.mouseY;
   }

   @Generated
   public int getMouseX() {
      return this.mouseX;
   }

   @Generated
   public SlotTooltipEvent(
      GuiGraphics graphics,
      int mouseX,
      int mouseY,
      Slot slot,
      AbstractContainerScreen<?> screen
   ) {
      this.graphics = graphics;
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.slot = slot;
      this.screen = screen;
   }

   @Generated
   public GuiGraphics getGraphics() {
      return this.graphics;
   }

   @Generated
   public void setGraphics(GuiGraphics graphics) {
      this.graphics = graphics;
   }
}
