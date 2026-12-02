package sg;

import net.minecraft.client.gui.GuiGraphics;

public record OptionBinding<T extends sg.BindableOption<?>>(T setting, sg.OptionRenderer<T> renderer) {
   public boolean charTyped(char character, int modifiers) {
      return this.renderer.charTyped(this.setting, character, modifiers);
   }

   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      return this.renderer
         .mouseClicked(
            this.setting,
            x,
            y,
            width,
            mouseX,
            mouseY,
            button
         );
   }

   public void render(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      this.renderer
         .render(
            graphics,
            this.setting,
            x,
            y,
            width,
            mouseX,
            mouseY,
            alpha
         );
   }

   public float getHeight() {
      return this.renderer.getScaledHeight();
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      return this.renderer.keyPressed(this.setting, key, scanCode, modifiers);
   }
}
