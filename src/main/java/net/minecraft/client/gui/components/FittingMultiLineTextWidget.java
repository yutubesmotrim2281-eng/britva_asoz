package net.minecraft.client.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FittingMultiLineTextWidget extends AbstractTextAreaWidget {
   private final Font font;
   private final MultiLineTextWidget multilineWidget;

   public FittingMultiLineTextWidget setColor(int arg0_mf1555da123fbc069) {
      this.multilineWidget.setColor(arg0_mf1555da123fbc069);
      return this;
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m4bdba34542daa0c0, int arg1_m4bdba34542daa0c0, int arg2_m4bdba34542daa0c0, float arg3_m4bdba34542daa0c0) {
      if (this.visible) {
         if (!this.scrollbarVisible()) {
            this.renderBackground(arg0_m4bdba34542daa0c0);
            arg0_m4bdba34542daa0c0.pose().pushPose();
            arg0_m4bdba34542daa0c0.pose().translate(this.getX(), this.getY(), 0.0F);
            this.multilineWidget.render(arg0_m4bdba34542daa0c0, arg1_m4bdba34542daa0c0, arg2_m4bdba34542daa0c0, arg3_m4bdba34542daa0c0);
            arg0_m4bdba34542daa0c0.pose().popPose();
         } else {
            super.renderWidget(arg0_m4bdba34542daa0c0, arg1_m4bdba34542daa0c0, arg2_m4bdba34542daa0c0, arg3_m4bdba34542daa0c0);
         }
      }
   }

   public boolean showingScrollBar() {
      return super.scrollbarVisible();
   }

   public FittingMultiLineTextWidget(
      int arg0_m3a19b888993f4480,
      int arg1_m3a19b888993f4480,
      int arg2_m3a19b888993f4480,
      int arg3_m3a19b888993f4480,
      Component arg4_m3a19b888993f4480,
      Font arg5_m3a19b888993f4480
   ) {
      super(arg0_m3a19b888993f4480, arg1_m3a19b888993f4480, arg2_m3a19b888993f4480, arg3_m3a19b888993f4480, arg4_m3a19b888993f4480);
      this.font = arg5_m3a19b888993f4480;
      this.multilineWidget = new MultiLineTextWidget(arg4_m3a19b888993f4480, arg5_m3a19b888993f4480).setMaxWidth(this.getWidth() - this.totalInnerPadding());
   }

   @Override
   protected double scrollRate() {
      return 9.0;
   }

   @Override
   protected void renderContents(GuiGraphics arg0_mebec9c61c796f9c5, int arg1_mebec9c61c796f9c5, int arg2_mebec9c61c796f9c5, float arg3_mebec9c61c796f9c5) {
      arg0_mebec9c61c796f9c5.pose().pushPose();
      arg0_mebec9c61c796f9c5.pose().translate(this.getInnerLeft(), this.getInnerTop(), 0.0F);
      this.multilineWidget.render(arg0_mebec9c61c796f9c5, arg1_mebec9c61c796f9c5, arg2_mebec9c61c796f9c5, arg3_mebec9c61c796f9c5);
      arg0_mebec9c61c796f9c5.pose().popPose();
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput arg0_m69995202375933bb) {
      arg0_m69995202375933bb.add(NarratedElementType.TITLE, this.getMessage());
   }

   @Override
   protected int getInnerHeight() {
      return this.multilineWidget.getHeight();
   }

   @Override
   protected void renderBackground(GuiGraphics arg0_m48cbb15518314e85) {
      if (this.scrollbarVisible()) {
         super.renderBackground(arg0_m48cbb15518314e85);
      } else if (this.isFocused()) {
         this.renderBorder(
            arg0_m48cbb15518314e85,
            this.getX() - this.innerPadding(),
            this.getY() - this.innerPadding(),
            this.getWidth() + this.totalInnerPadding(),
            this.getHeight() + this.totalInnerPadding()
         );
      }
   }

   @Override
   public void setWidth(int arg0_m298c40e4a4ea36cb) {
      super.setWidth(arg0_m298c40e4a4ea36cb);
      this.multilineWidget.setMaxWidth(this.getWidth() - this.totalInnerPadding());
   }
}
