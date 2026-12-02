package net.minecraft.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractButton extends AbstractWidget {
   protected static final int TEXT_MARGIN = 2;
   private static final WidgetSprites SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("widget/button"),
      ResourceLocation.withDefaultNamespace("widget/button_disabled"),
      ResourceLocation.withDefaultNamespace("widget/button_highlighted")
   );

   @Override
   public boolean keyPressed(int arg0_m087e7d769658dc3f, int arg1_m087e7d769658dc3f, int arg2_m087e7d769658dc3f) {
      if (!this.active || !this.visible) {
         return false;
      } else if (CommonInputs.selected(arg0_m087e7d769658dc3f)) {
         this.playDownSound(Minecraft.getInstance().getSoundManager());
         this.onPress();
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void renderWidget(GuiGraphics arg0_m887e0deb00f4e1de, int arg1_m887e0deb00f4e1de, int arg2_m887e0deb00f4e1de, float arg3_m887e0deb00f4e1de) {
      Minecraft local5_1_m887e0deb00f4e1de = Minecraft.getInstance();
      if (sg.VanillaUiSkinRenderer.isActive()) {
         if (this.britvaRow != 0) {
            sg.VanillaUiSkinRenderer.drawRowBackground(this);
            if (this instanceof CycleButton) {
               this.renderString(arg0_m887e0deb00f4e1de, local5_1_m887e0deb00f4e1de.font, sg.VanillaUiSkinRenderer.widgetTextColor(this, this.alpha));
            } else {
               sg.VanillaUiSkinRenderer.drawNavigationRow(this);
            }
         } else {
            sg.VanillaUiSkinRenderer.drawWidgetPanel(this, this.alpha);
            this.renderString(arg0_m887e0deb00f4e1de, local5_1_m887e0deb00f4e1de.font, sg.VanillaUiSkinRenderer.widgetTextColor(this, this.alpha));
         }
      } else {
         arg0_m887e0deb00f4e1de.blitSprite(
            RenderType::guiTextured,
            SPRITES.get(this.active, this.isHoveredOrFocused()),
            this.getX(),
            this.getY(),
            this.getWidth(),
            this.getHeight(),
            ARGB.white(this.alpha)
         );
         int local6_8_m887e0deb00f4e1de = this.active ? 16777215 : 10526880;
         this.renderString(arg0_m887e0deb00f4e1de, local5_1_m887e0deb00f4e1de.font, local6_8_m887e0deb00f4e1de | Mth.ceil(this.alpha * 255.0F) << 24);
      }
   }

   @Override
   public void onClick(double arg0_mb44814ec2cf52b9f, double arg1_mb44814ec2cf52b9f) {
      this.onPress();
   }

   public abstract void onPress();

   public void renderString(GuiGraphics arg0_m8cec40067e332f80, Font arg1_m8cec40067e332f80, int arg2_m8cec40067e332f80) {
      this.renderScrollingString(arg0_m8cec40067e332f80, arg1_m8cec40067e332f80, 2, arg2_m8cec40067e332f80);
   }

   public AbstractButton(
      int arg0_mfac3e7a376402ed0, int arg1_mfac3e7a376402ed0, int arg2_mfac3e7a376402ed0, int arg3_mfac3e7a376402ed0, Component arg4_mfac3e7a376402ed0
   ) {
      super(arg0_mfac3e7a376402ed0, arg1_mfac3e7a376402ed0, arg2_mfac3e7a376402ed0, arg3_mfac3e7a376402ed0, arg4_mfac3e7a376402ed0);
   }
}
