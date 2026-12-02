package sg;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public final class ContainerOverlayEvents {
   public static final class Click extends CancellableEvent {
      private final ContainerScreen screen;
      private final double mouseX;
      private final double mouseY;
      private final int button;

      @Generated
      public ContainerScreen getScreen() {
         return this.screen;
      }

      @Generated
      public double getMouseX() {
         return this.mouseX;
      }

      public Click(ContainerScreen screen, double mouseX, double mouseY, int button) {
         this.screen = screen;
         this.mouseX = mouseX;
         this.mouseY = mouseY;
         this.button = button;
      }

      @Generated
      public double getMouseY() {
         return this.mouseY;
      }

      @Generated
      public int getButton() {
         return this.button;
      }
   }

   public static final class Render extends CancellableEvent {
      private final ContainerScreen screen;
      private final GuiGraphics graphics;
      private final int mouseX;
      private final int mouseY;

      public Render(ContainerScreen screen, GuiGraphics graphics, int mouseX, int mouseY) {
         this.screen = screen;
         this.graphics = graphics;
         this.mouseX = mouseX;
         this.mouseY = mouseY;
      }

      @Generated
      public int getMouseY() {
         return this.mouseY;
      }

      @Generated
      public ContainerScreen getScreen() {
         return this.screen;
      }

      @Generated
      public GuiGraphics getGraphics() {
         return this.graphics;
      }

      @Generated
      public int getMouseX() {
         return this.mouseX;
      }
   }

   public static final class Scroll extends CancellableEvent {
      private final ContainerScreen screen;
      private final double mouseX;
      private final double mouseY;
      private final double scrollAmount;

      public Scroll(ContainerScreen screen, double mouseX, double mouseY, double scrollAmount) {
         this.screen = screen;
         this.mouseX = mouseX;
         this.mouseY = mouseY;
         this.scrollAmount = scrollAmount;
      }

      @Generated
      public double getScrollAmount() {
         return this.scrollAmount;
      }

      @Generated
      public double getMouseX() {
         return this.mouseX;
      }

      @Generated
      public ContainerScreen getScreen() {
         return this.screen;
      }

      @Generated
      public double getMouseY() {
         return this.mouseY;
      }
   }
}
