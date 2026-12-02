package sg;

import britva.client.ui.theme.ThemeRenderer;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.gui.GuiGraphics;

public final class OptionPanel {
   private final List<sg.OptionBinding<?>> bindings = new ArrayList<>();
   private final sg.SettingKeybindOverlay keybindOverlay = new sg.SettingKeybindOverlay();
   private ThemeRenderer theme;
   private static final float RENDER_SIDE_PADDING = 8.0F;
   private static final float RENDER_ROW_GAP = 3.0F;
   private static final float RENDER_TOP_PADDING = 32.0F;
   private static final float INPUT_SIDE_PADDING = 8.0F;
   private static final float INPUT_ROW_GAP = 3.0F;
   private static final float INPUT_TOP_PADDING = 32.0F;
   private static final float HEIGHT_TOP_PADDING = 32.0F;
   private static final float HEIGHT_BOTTOM_PADDING = 8.0F;
   private static final float HEIGHT_ROW_GAP = 3.0F;

   public void resetOverlay() {
      this.keybindOverlay.reset();
   }

   public List<sg.BindableOption<?>> getOptions() {
      List<sg.BindableOption<?>> options = new ArrayList<>();

      for (sg.OptionBinding<?> binding : this.bindings) {
         options.add(binding.setting());
      }

      return options;
   }

   public sg.OptionPanel addAll(sg.BindableOption<?>... options) {
      for (sg.BindableOption<?> option : options) {
         this.addOption(option);
      }

      return this;
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if (this.keybindOverlay.keyPressed(key)) {
         return true;
      }

      if (this.keybindOverlay.isCapturingInput()) {
         return true;
      }

      for (sg.OptionBinding<?> binding : this.bindings) {
         if (binding.keyPressed(key, scanCode, modifiers)) {
            return true;
         }
      }

      return false;
   }

   private <T extends sg.BindableOption<?>> void addOption(T option) {
      sg.OptionRenderer<T> renderer = (sg.OptionRenderer<T>)option.createRenderer();
      renderer.setKeybindOverlay(this.keybindOverlay);
      renderer.setTheme(this.theme);
      this.bindings.add(new sg.OptionBinding<>(option, renderer));
   }

   @Generated
   public ThemeRenderer getTheme() {
      return this.theme;
   }

   public boolean triggerKeyboardBind(int key) {
      if (this.keybindOverlay.keyPressed(key)) {
         return true;
      }

      if (this.keybindOverlay.isCapturingInput()) {
         return true;
      }

      for (sg.OptionBinding<?> binding : this.bindings) {
         sg.BindableOption<?> option = binding.setting();
         if (option.hasBind() && option.getBind() == key) {
            option.onBindTriggered();
            return true;
         }
      }

      return false;
   }

   @Generated
   public List<sg.OptionBinding<?>> getBindings() {
      return this.bindings;
   }

   public float getHeight(float scale) {
      this.bindings.forEach(bindingToScale -> bindingToScale.renderer().setScale(scale));
      float topPadding = HEIGHT_TOP_PADDING * scale;
      float bottomPadding = HEIGHT_BOTTOM_PADDING * scale;
      float rowGap = HEIGHT_ROW_GAP * scale;
      float totalHeight = topPadding;

      for (int bindingIndex = 0; bindingIndex < this.bindings.size(); bindingIndex++) {
         totalHeight += this.bindings.get(bindingIndex).getHeight();
         if (bindingIndex < this.bindings.size() - 1) {
            totalHeight += rowGap;
         }
      }

      return totalHeight + bottomPadding;
   }

   public <T extends sg.BindableOption<?>> sg.OptionPanel add(T option) {
      this.addOption(option);
      return this;
   }

   public void renderBindingPrompt(
      float x, float y, float width, float height, float alpha
   ) {
      this.keybindOverlay.renderPrompt(x, y, width, height, alpha);
   }

   @Generated
   public sg.SettingKeybindOverlay getKeybindOverlay() {
      return this.keybindOverlay;
   }

   public boolean isAnyTextFocused() {
      for (sg.OptionBinding<?> binding : this.bindings) {
         if (binding.renderer() instanceof sg.TextOptionRenderer textRenderer && textRenderer.isFocused()) {
            return true;
         }
      }

      return false;
   }

   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button,
      float scale
   ) {
      this.bindings.forEach(bindingToScale -> bindingToScale.renderer().setScale(scale));
      float sidePadding = INPUT_SIDE_PADDING * scale;
      float rowGap = INPUT_ROW_GAP * scale;
      float topPadding = INPUT_TOP_PADDING * scale;
      if (this.keybindOverlay.mouseClicked(mouseX, mouseY, button)) {
         return true;
      }

      if (this.keybindOverlay.isCapturingInput()) {
         return true;
      }

      float rowWidth = width - sidePadding * 2.0F;
      float rowY = y + topPadding;

      for (sg.OptionBinding<?> binding : this.bindings) {
         if (binding.mouseClicked(
            x + sidePadding,
            rowY,
            rowWidth,
            mouseX,
            mouseY,
            button
         )) {
            return true;
         }

         rowY += binding.getHeight() + rowGap;
      }

      return false;
   }

   public int getUnscaledHeight() {
      return (int)this.getHeight(1.0F);
   }

   public boolean triggerMouseBind(int mouseBind) {
      if (this.keybindOverlay.keyPressed(mouseBind)) {
         return true;
      }

      if (this.keybindOverlay.isCapturingInput()) {
         return true;
      }

      for (sg.OptionBinding<?> binding : this.bindings) {
         sg.BindableOption<?> option = binding.setting();
         if (option.hasBind() && option.getBind() == mouseBind) {
            option.onBindTriggered();
            return true;
         }
      }

      return false;
   }

   public void render(
      GuiGraphics graphics,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      float alpha,
      float scale
   ) {
      this.bindings.forEach(bindingToScale -> bindingToScale.renderer().setScale(scale));
      float sidePadding = RENDER_SIDE_PADDING * scale;
      float rowGap = RENDER_ROW_GAP * scale;
      float topPadding = RENDER_TOP_PADDING * scale;
      float rowWidth = width - sidePadding * 2.0F;
      float rowY = y + topPadding;
      this.keybindOverlay.beginFrame();

      for (sg.OptionBinding<?> binding : this.bindings) {
         binding.render(
            graphics,
            x + sidePadding,
            rowY,
            rowWidth,
            mouseX,
            mouseY,
            alpha
         );
         rowY += binding.getHeight() + rowGap;
      }

      this.keybindOverlay.updateTooltip();
      this.keybindOverlay.renderTooltip(alpha);
   }

   public sg.OptionPanel withTheme(ThemeRenderer theme) {
      this.theme = theme;
      this.keybindOverlay.setTheme(theme);
      this.bindings.forEach(binding -> binding.renderer().setTheme(theme));
      return this;
   }

   public boolean charTyped(char character, int modifiers) {
      if (this.keybindOverlay.isCapturingInput()) {
         return true;
      }

      for (sg.OptionBinding<?> binding : this.bindings) {
         if (binding.charTyped(character, modifiers)) {
            return true;
         }
      }

      return false;
   }
}
