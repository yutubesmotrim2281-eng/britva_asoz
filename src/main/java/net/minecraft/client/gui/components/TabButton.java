package net.minecraft.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.UiStyleMath;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class TabButton extends AbstractWidget {
   private static final WidgetSprites SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("widget/tab_selected"),
      ResourceLocation.withDefaultNamespace("widget/tab"),
      ResourceLocation.withDefaultNamespace("widget/tab_selected_highlighted"),
      ResourceLocation.withDefaultNamespace("widget/tab_highlighted")
   );
   private static final int SELECTED_OFFSET = 3;
   private static final int TEXT_MARGIN = 1;
   private static final int UNDERLINE_HEIGHT = 1;
   private static final int UNDERLINE_MARGIN_X = 4;
   private static final int UNDERLINE_MARGIN_BOTTOM = 2;
   private final TabManager tabManager;
   private final Tab tab;

   public boolean isSelected() {
      return this.tabManager.getCurrentTab() == this.tab;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput arg0_m8229eee1127482e5) {
      arg0_m8229eee1127482e5.add(NarratedElementType.TITLE, Component.translatable("gui.narrate.tab", this.tab.getTabTitle()));
   }

   public void renderString(GuiGraphics arg0_md9af26503cb521a8, Font arg1_md9af26503cb521a8, int arg2_md9af26503cb521a8) {
      int local4_1_md9af26503cb521a8 = this.getX() + 1;
      int local5_4_md9af26503cb521a8 = this.getY() + (this.isSelected() ? 0 : 3);
      int local6_5_md9af26503cb521a8 = this.getX() + this.getWidth() - 1;
      int local7_6_md9af26503cb521a8 = this.getY() + this.getHeight();
      renderScrollingString(
         arg0_md9af26503cb521a8,
         arg1_md9af26503cb521a8,
         this.getMessage(),
         local4_1_md9af26503cb521a8,
         local5_4_md9af26503cb521a8,
         local6_5_md9af26503cb521a8,
         local7_6_md9af26503cb521a8,
         arg2_md9af26503cb521a8
      );
   }

   protected void renderMenuBackground(
      GuiGraphics arg0_mc305f6a4b96d7556, int arg1_mc305f6a4b96d7556, int arg2_mc305f6a4b96d7556, int arg3_mc305f6a4b96d7556, int arg4_mc305f6a4b96d7556
   ) {
      Screen.renderMenuBackgroundTexture(
         arg0_mc305f6a4b96d7556,
         Screen.MENU_BACKGROUND,
         arg1_mc305f6a4b96d7556,
         arg2_mc305f6a4b96d7556,
         0.0F,
         0.0F,
         arg3_mc305f6a4b96d7556 - arg1_mc305f6a4b96d7556,
         arg4_mc305f6a4b96d7556 - arg2_mc305f6a4b96d7556
      );
   }

   private void renderFocusUnderline(GuiGraphics arg0_m8fbd501156427d2d, Font arg1_m8fbd501156427d2d, int arg2_m8fbd501156427d2d) {
      int local4_1_m8fbd501156427d2d = Math.min(arg1_m8fbd501156427d2d.width(this.getMessage()), this.getWidth() - 4);
      int local5_2_m8fbd501156427d2d = this.getX() + (this.getWidth() - local4_1_m8fbd501156427d2d) / 2;
      int local6_3_m8fbd501156427d2d = this.getY() + this.getHeight() - 2;
      arg0_m8fbd501156427d2d.fill(
         local5_2_m8fbd501156427d2d,
         local6_3_m8fbd501156427d2d,
         local5_2_m8fbd501156427d2d + local4_1_m8fbd501156427d2d,
         local6_3_m8fbd501156427d2d + 1,
         arg2_m8fbd501156427d2d
      );
   }

   public TabButton(TabManager arg0_m7a56c45efbfc19ae, Tab arg1_m7a56c45efbfc19ae, int arg2_m7a56c45efbfc19ae, int arg3_m7a56c45efbfc19ae) {
      super(0, 0, arg2_m7a56c45efbfc19ae, arg3_m7a56c45efbfc19ae, arg1_m7a56c45efbfc19ae.getTabTitle());
      this.tabManager = arg0_m7a56c45efbfc19ae;
      this.tab = arg1_m7a56c45efbfc19ae;
   }

   public Tab tab() {
      return this.tab;
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m3e7e54078be617f0, int arg1_m3e7e54078be617f0, int arg2_m3e7e54078be617f0, float arg3_m3e7e54078be617f0) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         float local5_1_m3e7e54078be617f0 = sg.VanillaUiSkinRenderer.updateHover(this, sg.VanillaUiSkinRenderer.isHoverHighlighted(this));
         sg.VanillaUiSkinRenderer.drawSelectionBackground(this.getX(), this.getY(), this.width, this.height, this.isSelected(), local5_1_m3e7e54078be617f0);
         int local6_4_m3e7e54078be617f0 = this.isSelected() ? -788742 : sg.UiStyleMath.lerpColor(-3551014, -788742, local5_1_m3e7e54078be617f0);
         sg.VanillaUiSkinRenderer.drawComponentInBounds(
            this.getMessage(),
            this.getX() + 2.0F,
            this.getY() + 2.0F,
            this.width - 4.0F,
            this.height - 4.0F,
            this.active ? local6_4_m3e7e54078be617f0 : -6116424,
            0
         );
      } else {
         arg0_m3e7e54078be617f0.blitSprite(
            RenderType::guiTextured, SPRITES.get(this.isSelected(), this.isHoveredOrFocused()), this.getX(), this.getY(), this.width, this.height
         );
         Font local5_8_m3e7e54078be617f0 = Minecraft.getInstance().font;
         int local6_11_m3e7e54078be617f0 = this.active ? -1 : -6250336;
         this.renderString(arg0_m3e7e54078be617f0, local5_8_m3e7e54078be617f0, local6_11_m3e7e54078be617f0);
         if (this.isSelected()) {
            this.renderMenuBackground(arg0_m3e7e54078be617f0, this.getX() + 2, this.getY() + 2, this.getRight() - 2, this.getBottom());
            this.renderFocusUnderline(arg0_m3e7e54078be617f0, local5_8_m3e7e54078be617f0, local6_11_m3e7e54078be617f0);
         }
      }
   }

   @Override
   public void playDownSound(SoundManager arg0_m432a074c56a5cde3) {
   }
}
