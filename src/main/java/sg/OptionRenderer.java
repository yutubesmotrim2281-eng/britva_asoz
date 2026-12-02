package sg;

import britva.client.ui.theme.ThemeRenderer;
import lombok.Generated;
import net.minecraft.client.gui.GuiGraphics;

public abstract class OptionRenderer<T extends sg.BindableOption<?>> {
   private int baseHeight = 20;
   private sg.SettingKeybindOverlay keybindOverlay;
   private ThemeRenderer themeRenderer;
   private float scale = 1.0F;

   public float getScaledHeight() {
      return this.baseHeight * this.scale;
   }

   public void setScale(float scale) {
      this.scale = scale;
   }

   @Generated
   public sg.SettingKeybindOverlay getKeybindOverlay() {
      return this.keybindOverlay;
   }

   protected ThemeRenderer getTheme() {
      return this.themeRenderer;
   }

   @Generated
   public int getBaseHeight() {
      return this.baseHeight;
   }

   public void setTheme(ThemeRenderer theme) {
      this.themeRenderer = theme;
   }

   public boolean charTyped(T option, char character, int modifiers) {
      return false;
   }

   @Generated
   public float getScale() {
      return this.scale;
   }

   protected sg.SettingKeybindOverlay getOverlay() {
      return this.keybindOverlay;
   }

   public sg.OptionRenderer<T> withHeight(int height) {
      this.baseHeight = height;
      return this;
   }

   public abstract boolean mouseClicked(T var1, float var2, float var3, float var4, float var5, float var6, int var7);

   public abstract void render(GuiGraphics var1, T var2, float var3, float var4, float var5, float var6, float var7, float var8);

   @Generated
   public ThemeRenderer getThemeRenderer() {
      return this.themeRenderer;
   }

   public boolean keyPressed(T option, int key, int scanCode, int modifiers) {
      return false;
   }

   public void setKeybindOverlay(sg.SettingKeybindOverlay overlay) {
      this.keybindOverlay = overlay;
   }

   protected float scaleValue(float value) {
      return value * this.scale;
   }

   protected boolean contains(
      float x, float y, float width, float mouseX, float mouseY
   ) {
      return mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + this.getScaledHeight();
   }
}
