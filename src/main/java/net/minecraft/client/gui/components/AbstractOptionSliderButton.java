package net.minecraft.client.gui.components;

import net.minecraft.client.Options;
import net.minecraft.network.chat.CommonComponents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractOptionSliderButton extends AbstractSliderButton {
   protected final Options options;

   protected AbstractOptionSliderButton(
      Options arg0_m8072cadd54585154,
      int arg1_m8072cadd54585154,
      int arg2_m8072cadd54585154,
      int arg3_m8072cadd54585154,
      int arg4_m8072cadd54585154,
      double arg5_m8072cadd54585154
   ) {
      super(arg1_m8072cadd54585154, arg2_m8072cadd54585154, arg3_m8072cadd54585154, arg4_m8072cadd54585154, CommonComponents.EMPTY, arg5_m8072cadd54585154);
      this.options = arg0_m8072cadd54585154;
   }
}
