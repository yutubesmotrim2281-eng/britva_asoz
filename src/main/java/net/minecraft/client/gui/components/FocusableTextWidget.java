package net.minecraft.client.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class FocusableTextWidget extends MultiLineTextWidget {
   private static final int DEFAULT_PADDING = 4;
   private final boolean alwaysShowBorder;
   private final int padding;

   public void containWithin(int arg0_m890b531fe3205715) {
      this.setMaxWidth(arg0_m890b531fe3205715 - this.padding * 4);
   }

   public FocusableTextWidget(int arg0_mc3eb1740ad4299d0, Component arg1_mc3eb1740ad4299d0, Font arg2_mc3eb1740ad4299d0) {
      this(arg0_mc3eb1740ad4299d0, arg1_mc3eb1740ad4299d0, arg2_mc3eb1740ad4299d0, 4);
   }

   public FocusableTextWidget(int arg0_mea41fd9121c27dfb, Component arg1_mea41fd9121c27dfb, Font arg2_mea41fd9121c27dfb, int arg3_mea41fd9121c27dfb) {
      this(arg0_mea41fd9121c27dfb, arg1_mea41fd9121c27dfb, arg2_mea41fd9121c27dfb, true, arg3_mea41fd9121c27dfb);
   }

   @Override
   public void playDownSound(SoundManager arg0_md677934251d68a42) {
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput arg0_mdac9889567bcf2ba) {
      arg0_mdac9889567bcf2ba.add(NarratedElementType.TITLE, this.getMessage());
   }

   @Override
   public void renderWidget(GuiGraphics arg0_mb84dab3d3a085ebc, int arg1_mb84dab3d3a085ebc, int arg2_mb84dab3d3a085ebc, float arg3_mb84dab3d3a085ebc) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         if (this.isFocused() || this.alwaysShowBorder) {
            sg.VanillaUiSkinRenderer.drawFixedPanel(this.getX() - this.padding, this.getY() - this.padding, this.getWidth() + this.padding * 2, this.getHeight() + this.padding * 2);
         }

         super.renderWidget(arg0_mb84dab3d3a085ebc, arg1_mb84dab3d3a085ebc, arg2_mb84dab3d3a085ebc, arg3_mb84dab3d3a085ebc);
      } else {
         if (this.isFocused() || this.alwaysShowBorder) {
            int local5_5_mb84dab3d3a085ebc = this.getX() - this.padding;
            int local6_6_mb84dab3d3a085ebc = this.getY() - this.padding;
            int local7_7_mb84dab3d3a085ebc = this.getWidth() + this.padding * 2;
            int local8_8_mb84dab3d3a085ebc = this.getHeight() + this.padding * 2;
            int local9_12_mb84dab3d3a085ebc = this.alwaysShowBorder ? (this.isFocused() ? -1 : -6250336) : -1;
            arg0_mb84dab3d3a085ebc.fill(
               local5_5_mb84dab3d3a085ebc + 1,
               local6_6_mb84dab3d3a085ebc,
               local5_5_mb84dab3d3a085ebc + local7_7_mb84dab3d3a085ebc,
               local6_6_mb84dab3d3a085ebc + local8_8_mb84dab3d3a085ebc,
               -16777216
            );
            arg0_mb84dab3d3a085ebc.renderOutline(
               local5_5_mb84dab3d3a085ebc, local6_6_mb84dab3d3a085ebc, local7_7_mb84dab3d3a085ebc, local8_8_mb84dab3d3a085ebc, local9_12_mb84dab3d3a085ebc
            );
         }

         super.renderWidget(arg0_mb84dab3d3a085ebc, arg1_mb84dab3d3a085ebc, arg2_mb84dab3d3a085ebc, arg3_mb84dab3d3a085ebc);
      }
   }

   public FocusableTextWidget(
      int arg0_m01bbb1c70e2331df, Component arg1_m01bbb1c70e2331df, Font arg2_m01bbb1c70e2331df, boolean arg3_m01bbb1c70e2331df, int arg4_m01bbb1c70e2331df
   ) {
      super(arg1_m01bbb1c70e2331df, arg2_m01bbb1c70e2331df);
      this.setMaxWidth(arg0_m01bbb1c70e2331df);
      this.setCentered(true);
      this.active = true;
      this.alwaysShowBorder = arg3_m01bbb1c70e2331df;
      this.padding = arg4_m01bbb1c70e2331df;
   }
}
