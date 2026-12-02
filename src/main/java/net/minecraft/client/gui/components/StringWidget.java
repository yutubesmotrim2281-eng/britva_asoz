package net.minecraft.client.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StringWidget extends AbstractStringWidget {
   private float alignX = 0.5F;

   public StringWidget alignRight() {
      return this.horizontalAlignment(1.0F);
   }

   public StringWidget(Component arg0_md146d3494af6286a, Font arg1_md146d3494af6286a) {
      this(0, 0, arg1_md146d3494af6286a.width(arg0_md146d3494af6286a.getVisualOrderText()), 9, arg0_md146d3494af6286a, arg1_md146d3494af6286a);
   }

   public StringWidget alignCenter() {
      return this.horizontalAlignment(0.5F);
   }

   private StringWidget horizontalAlignment(float arg0_mddfcdb15f1f1ec1c) {
      this.alignX = arg0_mddfcdb15f1f1ec1c;
      return this;
   }

   private FormattedCharSequence clipText(Component arg0_mae9840c96c0a8285, int arg1_mae9840c96c0a8285) {
      Font local3_1_mae9840c96c0a8285 = this.getFont();
      FormattedText local4_2_mae9840c96c0a8285 = local3_1_mae9840c96c0a8285.substrByWidth(
         arg0_mae9840c96c0a8285, arg1_mae9840c96c0a8285 - local3_1_mae9840c96c0a8285.width(CommonComponents.ELLIPSIS)
      );
      return Language.getInstance().getVisualOrder(FormattedText.composite(local4_2_mae9840c96c0a8285, CommonComponents.ELLIPSIS));
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m25b292718b56f0d4, int arg1_m25b292718b56f0d4, int arg2_m25b292718b56f0d4, float arg3_m25b292718b56f0d4) {
      Component local5_1_m25b292718b56f0d4 = this.getMessage();
      Font local6_2_m25b292718b56f0d4 = this.getFont();
      int local7_3_m25b292718b56f0d4 = this.getWidth();
      int local8_4_m25b292718b56f0d4 = local6_2_m25b292718b56f0d4.width(local5_1_m25b292718b56f0d4);
      int local9_5_m25b292718b56f0d4 = this.getX() + Math.round(this.alignX * (local7_3_m25b292718b56f0d4 - local8_4_m25b292718b56f0d4));
      int local10_6_m25b292718b56f0d4 = this.getY() + (this.getHeight() - 9) / 2;
      FormattedCharSequence local11_9_m25b292718b56f0d4 = local8_4_m25b292718b56f0d4 > local7_3_m25b292718b56f0d4
         ? this.clipText(local5_1_m25b292718b56f0d4, local7_3_m25b292718b56f0d4)
         : local5_1_m25b292718b56f0d4.getVisualOrderText();
      arg0_m25b292718b56f0d4.drawString(
         local6_2_m25b292718b56f0d4, local11_9_m25b292718b56f0d4, local9_5_m25b292718b56f0d4, local10_6_m25b292718b56f0d4, this.getColor()
      );
   }

   public StringWidget(int arg0_mec211d51cd21d440, int arg1_mec211d51cd21d440, Component arg2_mec211d51cd21d440, Font arg3_mec211d51cd21d440) {
      this(0, 0, arg0_mec211d51cd21d440, arg1_mec211d51cd21d440, arg2_mec211d51cd21d440, arg3_mec211d51cd21d440);
   }

   public StringWidget(
      int arg0_md856f4df88e891e2,
      int arg1_md856f4df88e891e2,
      int arg2_md856f4df88e891e2,
      int arg3_md856f4df88e891e2,
      Component arg4_md856f4df88e891e2,
      Font arg5_md856f4df88e891e2
   ) {
      super(arg0_md856f4df88e891e2, arg1_md856f4df88e891e2, arg2_md856f4df88e891e2, arg3_md856f4df88e891e2, arg4_md856f4df88e891e2, arg5_md856f4df88e891e2);
      this.active = false;
   }

   public StringWidget setColor(int arg0_m6bda729b9057d19f) {
      super.setColor(arg0_m6bda729b9057d19f);
      return this;
   }

   public StringWidget alignLeft() {
      return this.horizontalAlignment(0.0F);
   }
}
