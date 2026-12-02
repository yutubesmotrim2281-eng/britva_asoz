package sg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ResourcePackEntryWidget extends AbstractWidget {
   private final PackSelectionModel.Entry entry;
   private final Screen parentScreen;
   private final sg.UiMotion.Spring selectedSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE);
   private static final float REORDER_AREA_WIDTH = 56.0F;
   private static final float ICON_SIZE = 32.0F;
   private static final float ICON_RADIUS = 7.0F;
   private static final float TOGGLE_WIDTH = 40.0F;
   private static final float TOGGLE_HEIGHT = 24.0F;
   private static final float LOCKED_ALPHA_MULTIPLIER = 0.45F;
   private static final int TOGGLE_OFF_COLOR = 872415231;
   private static final int TOGGLE_ON_COLOR = -8210689;
   private static final float TOGGLE_KNOB_DIAMETER_PADDING = 4.0F;
   private static final float TOGGLE_KNOB_TRAVEL_PADDING = 4.0F;
   private static final float REORDER_FONT_SIZE = 13.0F;
   private static final float REORDER_TOGGLE_GAP = 10.0F;
   private static final String MOVE_UP_GLYPH = "↑";
   private static final String MOVE_DOWN_GLYPH = "↓";
   private static final float ICON_TEXT_GAP = 12.0F;
   private static final float TEXT_TOGGLE_GAP = 12.0F;
   private static final float TITLE_FONT_SIZE = 12.5F;
   private static final float DESCRIPTION_FONT_SIZE = 10.0F;
   private static final int COMPATIBLE_TITLE_COLOR = -788742;
   private static final int INCOMPATIBLE_TITLE_COLOR = -1673105;
   private static final float DESCRIPTION_Y_OFFSET = 2.5F;
   private static final int DESCRIPTION_COLOR = -6116424;
   private static final float REORDER_BUTTON_SIZE = 24.0F;
   private static final int REORDER_HOVER_BACKGROUND = 654311423;
   private static final int REORDER_HOVER_COLOR = -788742;
   private static final int REORDER_IDLE_COLOR = -3551014;
   private static final int REORDER_DISABLED_COLOR = 1090519039;
   private static final float CLICK_TOGGLE_WIDTH = 40.0F;
   private static final float CLICK_REORDER_GAP = 10.0F;
   private static final String INCOMPATIBLE_CONFIRM_TITLE = "pack.incompatible.confirm.title";

   @Override
   protected void updateWidgetNarration(NarrationElementOutput output) {
      this.defaultButtonNarrationText(output);
   }

   @Override
   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      sg.VanillaUiSkinRenderer.drawRowBackground(this);
      float scale = sg.UiRenderer.resolutionScale();
      float alpha = this.britvaAlpha();
      float padding = sg.VanillaUiSkinRenderer.rowPadding();
      float iconSize = ICON_SIZE * scale;
      float iconX = this.getX() + padding;
      float iconY = this.getY() + (this.height - iconSize) / 2.0F;
      int iconTexture = Minecraft.getInstance().getTextureManager().getTexture(this.entry.getIconTexture()).getId();
      sg.UiRenderer.drawImage(
         iconTexture,
         iconX,
         iconY,
         iconSize,
         iconSize,
         sg.CornerRadii.all(ICON_RADIUS * scale),
         alpha,
         1.0F
      );
      boolean compatible = this.entry.getCompatibility().isCompatible();
      float selectedProgress = Mth.clamp(this.selectedSpring.update(this.entry.isSelected() ? 1.0F : 0.0F), 0.0F, 1.0F);
      float toggleWidth = TOGGLE_WIDTH * scale;
      float toggleHeight = TOGGLE_HEIGHT * scale;
      float toggleX = this.getX() + this.width - padding - toggleWidth;
      float toggleY = this.getY() + (this.height - toggleHeight) / 2.0F;
      boolean locked = this.entry.isSelected() ? !this.entry.canUnselect() : !this.entry.canSelect();
      float toggleAlpha = alpha * (locked ? LOCKED_ALPHA_MULTIPLIER : 1.0F);
      sg.UiRenderer.drawRoundedRect(
         toggleX,
         toggleY,
         toggleWidth,
         toggleHeight,
         sg.CornerRadii.all(toggleHeight / 2.0F),
         sg.UiStyleMath.scaleAlpha(sg.UiStyleMath.lerpColor(TOGGLE_OFF_COLOR, TOGGLE_ON_COLOR, selectedProgress), toggleAlpha)
      );
      float knobSize = toggleHeight - TOGGLE_KNOB_DIAMETER_PADDING * scale;
      int knobColor = sg.UiStyleMath.scaleAlpha(-1, toggleAlpha);
      sg.UiRenderer.drawEllipse(
         toggleX
            + 2.0F * scale
            + (toggleWidth - knobSize - TOGGLE_KNOB_TRAVEL_PADDING * scale) * selectedProgress,
         toggleY + 2.0F * scale,
         knobSize,
         knobSize,
         knobColor,
         knobColor,
         0.0F
      );
      float reorderWidth = this.reorderAreaWidth();
      if (reorderWidth > 0.0F) {
         float reorderFontSize = REORDER_FONT_SIZE * scale;
         float reorderButtonWidth = reorderWidth / 2.0F;
         float reorderX = toggleX - REORDER_TOGGLE_GAP * scale - reorderWidth;
         boolean upHovered = this.isHovered()
            && mouseX >= reorderX
            && mouseX < reorderX + reorderButtonWidth;
         boolean downHovered = this.isHovered()
            && mouseX >= reorderX + reorderButtonWidth
            && mouseX < reorderX + reorderWidth;
         this.drawReorderButton(
            MOVE_UP_GLYPH,
            reorderX,
            reorderButtonWidth,
            reorderFontSize,
            this.entry.canMoveUp(),
            upHovered,
            alpha
         );
         this.drawReorderButton(
            MOVE_DOWN_GLYPH,
            reorderX + reorderButtonWidth,
            reorderButtonWidth,
            reorderFontSize,
            this.entry.canMoveDown(),
            downHovered,
            alpha
         );
      }

      float textX = iconX + iconSize + ICON_TEXT_GAP * scale;
      float textWidth = toggleX
         - TEXT_TOGGLE_GAP * scale
         - reorderWidth
         - textX;
      float titleFontSize = TITLE_FONT_SIZE * scale;
      float descriptionFontSize = DESCRIPTION_FONT_SIZE * scale;
      String title = this.entry.getTitle().getString();
      String description = compatible
         ? this.entry.getExtendedDescription().getString().replace('\n', ' ')
         : this.entry.getCompatibility().getDescription().getString();
      sg.UiRenderer.drawText(
         sg.VanillaUiSkinRenderer.ellipsizeText(title, titleFontSize, textWidth),
         textX,
         this.getY() + this.height / 2.0F - titleFontSize - 1.0F * scale,
         titleFontSize,
         sg.UiStyleMath.scaleAlpha(compatible ? COMPATIBLE_TITLE_COLOR : INCOMPATIBLE_TITLE_COLOR, alpha)
      );
      sg.UiRenderer.drawText(
         sg.VanillaUiSkinRenderer.ellipsizeText(description, descriptionFontSize, textWidth),
         textX,
         this.getY() + this.height / 2.0F + DESCRIPTION_Y_OFFSET * scale,
         descriptionFontSize,
         sg.UiStyleMath.scaleAlpha(DESCRIPTION_COLOR, alpha)
      );
   }

   public ResourcePackEntryWidget(PackSelectionModel.Entry entry, Screen parentScreen) {
      super(0, 0, 10, 10, entry.getTitle());
      this.entry = entry;
      this.parentScreen = parentScreen;
   }

   private void drawReorderButton(
      String glyph,
      float x,
      float width,
      float fontSize,
      boolean enabled,
      boolean hovered,
      float alpha
   ) {
      float resolutionScale = sg.UiRenderer.resolutionScale();
      float buttonSize = REORDER_BUTTON_SIZE * resolutionScale;
      float buttonX = x + (width - buttonSize) / 2.0F;
      float buttonY = this.getY() + (this.height - buttonSize) / 2.0F;
      if (enabled && hovered) {
         sg.UiRenderer.drawRoundedRect(
            buttonX,
            buttonY,
            buttonSize,
            buttonSize,
            sg.CornerRadii.all(buttonSize / 2.0F),
            sg.UiStyleMath.scaleAlpha(REORDER_HOVER_BACKGROUND, alpha)
         );
      }

      int glyphColor = enabled ? (hovered ? REORDER_HOVER_COLOR : REORDER_IDLE_COLOR) : REORDER_DISABLED_COLOR;
      sg.UiRenderer.drawCenteredText(
         glyph,
         x + width / 2.0F,
         buttonY + (buttonSize - fontSize) / 2.0F,
         fontSize,
         sg.UiStyleMath.scaleAlpha(glyphColor, alpha)
      );
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      float resolutionScale = sg.UiRenderer.resolutionScale();
      float rowPadding = sg.VanillaUiSkinRenderer.rowPadding();
      float reorderWidth = this.reorderAreaWidth();
      float toggleX = this.getX() + this.width - rowPadding - CLICK_TOGGLE_WIDTH * resolutionScale;
      float reorderX = toggleX - CLICK_REORDER_GAP * resolutionScale - reorderWidth;
      if (reorderWidth > 0.0F
         && mouseX >= reorderX
         && mouseX < reorderX + reorderWidth) {
         if (mouseX < reorderX + reorderWidth / 2.0F) {
            if (this.entry.canMoveUp()) {
               this.entry.moveUp();
            }
         } else if (this.entry.canMoveDown()) {
            this.entry.moveDown();
         }
      } else {
         if (this.entry.isSelected()) {
            if (this.entry.canUnselect()) {
               this.entry.unselect();
            }
         } else if (this.entry.canSelect()) {
            if (this.entry.getCompatibility().isCompatible()) {
               this.entry.select();
            } else {
               Minecraft minecraft = Minecraft.getInstance();
               minecraft.setScreen(new ConfirmScreen(accepted -> {
                  minecraft.setScreen(this.parentScreen);
                  if (accepted) {
                     this.entry.select();
                  }
               }, Component.translatable(INCOMPATIBLE_CONFIRM_TITLE), this.entry.getCompatibility().getConfirmation()));
            }
         }
      }
   }

   private float reorderAreaWidth() {
      return this.entry.isSelected() && !this.entry.isFixedPosition() ? REORDER_AREA_WIDTH * sg.UiRenderer.resolutionScale() : 0.0F;
   }
}
