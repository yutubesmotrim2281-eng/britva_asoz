package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ErrorScreen extends Screen {
   private final Component message;

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m0b2fbd344a2d3324, int arg1_m0b2fbd344a2d3324, int arg2_m0b2fbd344a2d3324, float arg3_m0b2fbd344a2d3324) {
      arg0_m0b2fbd344a2d3324.fillGradient(0, 0, this.width, this.height, -12574688, -11530224);
   }

   @Override
   public void render(GuiGraphics arg0_ma78ee584ccd965d8, int arg1_ma78ee584ccd965d8, int arg2_ma78ee584ccd965d8, float arg3_ma78ee584ccd965d8) {
      super.render(arg0_ma78ee584ccd965d8, arg1_ma78ee584ccd965d8, arg2_ma78ee584ccd965d8, arg3_ma78ee584ccd965d8);
      arg0_ma78ee584ccd965d8.drawCenteredString(this.font, this.title, this.width / 2, 90, 16777215);
      arg0_ma78ee584ccd965d8.drawCenteredString(this.font, this.message, this.width / 2, 110, 16777215);
   }

   @Override
   protected void init() {
      super.init();
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m0209a5466ce4409a -> this.minecraft.setScreen(null))
            .bounds(this.width / 2 - 100, 140, 200, 20)
            .build()
      );
   }

   public ErrorScreen(Component arg0_m3de68514f158ee01, Component arg1_m3de68514f158ee01) {
      super(arg0_m3de68514f158ee01);
      this.message = arg1_m3de68514f158ee01;
   }
}
