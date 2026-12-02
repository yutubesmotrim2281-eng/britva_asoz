package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.LoadingDotsText;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LoadingDotsWidget extends AbstractWidget {
   private final Font font;

   @Override
   protected void renderWidget(GuiGraphics arg0_m6290252052a4e54d, int arg1_m6290252052a4e54d, int arg2_m6290252052a4e54d, float arg3_m6290252052a4e54d) {
      int local5_1_m6290252052a4e54d = this.getX() + this.getWidth() / 2;
      int local6_2_m6290252052a4e54d = this.getY() + this.getHeight() / 2;
      Component local7_3_m6290252052a4e54d = this.getMessage();
      arg0_m6290252052a4e54d.drawString(
         this.font,
         local7_3_m6290252052a4e54d,
         local5_1_m6290252052a4e54d - this.font.width(local7_3_m6290252052a4e54d) / 2,
         local6_2_m6290252052a4e54d - 9,
         -1
      );
      String local8_4_m6290252052a4e54d = LoadingDotsText.get(Util.getMillis());
      arg0_m6290252052a4e54d.drawString(
         this.font,
         local8_4_m6290252052a4e54d,
         local5_1_m6290252052a4e54d - this.font.width(local8_4_m6290252052a4e54d) / 2,
         local6_2_m6290252052a4e54d + 9,
         -8355712
      );
   }

   @Override
   public boolean isActive() {
      return false;
   }

   public LoadingDotsWidget(Font arg0_m8b664b4ecc0cf921, Component arg1_m8b664b4ecc0cf921) {
      super(0, 0, arg0_m8b664b4ecc0cf921.width(arg1_m8b664b4ecc0cf921), 27, arg1_m8b664b4ecc0cf921);
      this.font = arg0_m8b664b4ecc0cf921;
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent arg0_me5bae9ff9f6908c8) {
      return null;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput arg0_m352cc7265e916a83) {
   }

   @Override
   public void playDownSound(SoundManager arg0_m76d8805d591a8da3) {
   }
}
