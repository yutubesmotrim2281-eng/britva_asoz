package net.minecraft.client.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractStringWidget extends AbstractWidget {
   private final Font font;
   private int color = 16777215;

   public AbstractStringWidget(
      int arg0_m304bccb5b871c4ea,
      int arg1_m304bccb5b871c4ea,
      int arg2_m304bccb5b871c4ea,
      int arg3_m304bccb5b871c4ea,
      Component arg4_m304bccb5b871c4ea,
      Font arg5_m304bccb5b871c4ea
   ) {
      super(arg0_m304bccb5b871c4ea, arg1_m304bccb5b871c4ea, arg2_m304bccb5b871c4ea, arg3_m304bccb5b871c4ea, arg4_m304bccb5b871c4ea);
      this.font = arg5_m304bccb5b871c4ea;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput arg0_mabfea0c6dfae3572) {
   }

   public AbstractStringWidget setColor(int arg0_mbb6fb4d700cb9b54) {
      this.color = arg0_mbb6fb4d700cb9b54;
      return this;
   }

   protected final Font getFont() {
      return this.font;
   }

   protected final int getColor() {
      return this.color;
   }
}
