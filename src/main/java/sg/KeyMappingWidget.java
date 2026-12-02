package sg;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class KeyMappingWidget extends AbstractWidget {
   private final KeyMapping keyMapping;
   private final Supplier<KeyMapping> editingKey;
   private final Consumer<KeyMapping> onSelect;
   private final sg.UiMotion.Spring widthSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.UiMotion.Spring editingSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private static final String CONFLICT_SEPARATOR = ", ";
   private static final String CAPTURE_LABEL = "Нажмите клавишу";
   private static final float KEY_TEXT_SIZE = 11.5F;
   private static final float KEY_LABEL_PADDING = 24.0F;
   private static final float KEY_BUTTON_HEIGHT = 26.0F;
   private static final int CONFLICT_BACKGROUND_COLOR = 870742127;
   private static final int BACKGROUND_COLOR = 536870911;
   private static final int EDITING_BACKGROUND_COLOR = 1082308351;
   private static final float MIN_OUTLINE_PROGRESS = 0.01F;
   private static final float OUTLINE_PULSE_CENTER = 0.55F;
   private static final float OUTLINE_PULSE_AMPLITUDE = 0.45F;
   private static final double OUTLINE_PULSE_PERIOD_MILLIS = 180.0;
   private static final float OUTLINE_THICKNESS = 1.5F;
   private static final int OUTLINE_COLOR = -8210689;
   private static final int CONFLICT_KEY_COLOR = -1673105;
   private static final int EDITING_KEY_COLOR = -8210689;
   private static final int KEY_COLOR = -788742;
   private static final float NAME_TEXT_SIZE = 12.5F;
   private static final float NAME_RIGHT_PADDING = 12.0F;
   private static final float CONFLICT_TEXT_SIZE = 10.0F;
   private static final int CONFLICT_NAME_COLOR = -788742;
   private static final int CONFLICT_TEXT_COLOR = -1673105;
   private static final int NAME_COLOR = -788742;
   private static final float RESET_HINT_TEXT_SIZE = 9.5F;
   private static final String RESET_HINT = "ПКМ — сброс";
   private static final float RESET_HINT_PADDING = 10.0F;
   private static final int RESET_HINT_COLOR = -6116424;

   @Override
   protected void updateWidgetNarration(NarrationElementOutput narration) {
      this.defaultButtonNarrationText(narration);
   }

   public KeyMappingWidget(KeyMapping keyMapping, Supplier<KeyMapping> editingKey, Consumer<KeyMapping> onSelect) {
      super(0, 0, 10, 10, Component.translatable(keyMapping.getName()));
      this.keyMapping = keyMapping;
      this.editingKey = editingKey;
      this.onSelect = onSelect;
   }

   @Override
   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      sg.VanillaUiSkinRenderer.drawRowBackground(this);
      float scale = sg.UiRenderer.resolutionScale();
      float alpha = this.britvaAlpha();
      float rowPadding = sg.VanillaUiSkinRenderer.rowPadding();
      boolean editing = this.editingKey.get() == this.keyMapping;
      String conflictNames = this.conflictingKeyNames();
      String keyLabel = editing ? CAPTURE_LABEL : this.keyMapping.getTranslatedKeyMessage().getString();
      float keyFontSize = KEY_TEXT_SIZE * scale;
      float targetKeyWidth = sg.UiRenderer.textWidth(keyLabel, keyFontSize) + KEY_LABEL_PADDING * scale;
      float keyWidth = this.widthSpring.update(targetKeyWidth);
      float editingProgress = Mth.clamp(this.editingSpring.update(editing ? 1.0F : 0.0F), 0.0F, 1.0F);
      float buttonHeight = KEY_BUTTON_HEIGHT * scale;
      float buttonX = this.getX() + this.width - rowPadding - keyWidth;
      float buttonY = this.getY() + (this.height - buttonHeight) / 2.0F;
      sg.CornerRadii buttonRadii = sg.CornerRadii.all(buttonHeight / 2.0F);
      boolean conflictVisible = !conflictNames.isEmpty() && !editing;
      int fillColor = conflictVisible ? CONFLICT_BACKGROUND_COLOR : sg.UiStyleMath.lerpColor(BACKGROUND_COLOR, EDITING_BACKGROUND_COLOR, editingProgress);
      sg.UiRenderer.drawRoundedRect(
         buttonX,
         buttonY,
         keyWidth,
         buttonHeight,
         buttonRadii,
         sg.UiStyleMath.scaleAlpha(fillColor, alpha)
      );
      if (editingProgress > MIN_OUTLINE_PROGRESS) {
         float outlinePulse = OUTLINE_PULSE_CENTER + OUTLINE_PULSE_AMPLITUDE * (float)Math.sin(Util.getMillis() / OUTLINE_PULSE_PERIOD_MILLIS);
         sg.UiRenderer.drawInsetStroke(
            buttonX,
            buttonY,
            keyWidth,
            buttonHeight,
            buttonRadii,
            OUTLINE_THICKNESS,
            sg.UiStyleMath.scaleAlpha(OUTLINE_COLOR, alpha * editingProgress * outlinePulse)
         );
      }

      int keyColor = conflictVisible ? CONFLICT_KEY_COLOR : (editing ? EDITING_KEY_COLOR : KEY_COLOR);
      sg.UiRenderer.drawCenteredText(
         keyLabel,
         buttonX + keyWidth / 2.0F,
         buttonY + (buttonHeight - keyFontSize) / 2.0F,
         keyFontSize,
         sg.UiStyleMath.scaleAlpha(keyColor, alpha)
      );
      float nameFontSize = NAME_TEXT_SIZE * scale;
      float nameWidth = buttonX - this.getX() - rowPadding - NAME_RIGHT_PADDING * scale;
      String nameLabel = this.getMessage().getString();
      if (conflictVisible) {
         float conflictFontSize = CONFLICT_TEXT_SIZE * scale;
         sg.UiRenderer.drawText(
            sg.VanillaUiSkinRenderer.ellipsizeText(nameLabel, nameFontSize, nameWidth),
            this.getX() + rowPadding,
            this.getY() + this.height / 2.0F - nameFontSize - 1.0F * scale,
            nameFontSize,
            sg.UiStyleMath.scaleAlpha(CONFLICT_NAME_COLOR, alpha)
         );
         sg.UiRenderer.drawText(
            sg.VanillaUiSkinRenderer.ellipsizeText("Совпадает: " + conflictNames, conflictFontSize, nameWidth),
            this.getX() + rowPadding,
            this.getY() + this.height / 2.0F + 2.0F * scale,
            conflictFontSize,
            sg.UiStyleMath.scaleAlpha(CONFLICT_TEXT_COLOR, alpha)
         );
      } else {
         sg.UiRenderer.drawText(
            sg.VanillaUiSkinRenderer.ellipsizeText(nameLabel, nameFontSize, nameWidth),
            this.getX() + rowPadding,
            this.getY() + (this.height - nameFontSize) / 2.0F,
            nameFontSize,
            sg.UiStyleMath.scaleAlpha(NAME_COLOR, alpha)
         );
      }

      if (!this.keyMapping.isDefault() && this.isHovered() && !editing) {
         float resetHintFontSize = RESET_HINT_TEXT_SIZE * scale;
         String resetHint = RESET_HINT;
         sg.UiRenderer.drawText(
            resetHint,
            buttonX - sg.UiRenderer.textWidth(resetHint, resetHintFontSize) - RESET_HINT_PADDING * scale,
            this.getY() + (this.height - resetHintFontSize) / 2.0F,
            resetHintFontSize,
            sg.UiStyleMath.scaleAlpha(RESET_HINT_COLOR, alpha)
         );
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 1 && this.active && this.visible && this.isMouseOver(mouseX, mouseY)) {
         this.keyMapping.setKey(this.keyMapping.getDefaultKey());
         KeyMapping.resetMapping();
         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   private String conflictingKeyNames() {
      if (this.keyMapping.isUnbound()) {
         return "";
      }

      StringBuilder conflictNames = new StringBuilder();

      for (KeyMapping otherKeyMapping : Minecraft.getInstance().options.keyMappings) {
         if (otherKeyMapping != this.keyMapping && this.keyMapping.same(otherKeyMapping)) {
            if (conflictNames.length() > 0) {
               conflictNames.append(CONFLICT_SEPARATOR);
            }

            conflictNames.append(Component.translatable(otherKeyMapping.getName()).getString());
         }
      }

      return conflictNames.toString();
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      this.onSelect.accept(this.keyMapping);
   }
}
