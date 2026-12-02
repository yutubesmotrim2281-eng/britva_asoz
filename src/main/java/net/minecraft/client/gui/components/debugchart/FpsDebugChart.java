package net.minecraft.client.gui.components.debugchart;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.debugchart.SampleStorage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FpsDebugChart extends AbstractDebugChart {
   private static final int CHART_TOP_FPS = 30;
   private static final double CHART_TOP_VALUE = 33.333333333333336;

   @Override
   protected int getSampleColor(long arg0_mfa8a4e8268c88329) {
      return this.getSampleColor(toMilliseconds(arg0_mfa8a4e8268c88329), 0.0, -16711936, 28.0, -256, 56.0, -65536);
   }

   private static double toMilliseconds(double arg0_m76ec5dfaea53e6d4) {
      return arg0_m76ec5dfaea53e6d4 / 1000000.0;
   }

   @Override
   protected String toDisplayString(double arg0_m51b09f534edde41f) {
      return String.format(Locale.ROOT, "%d ms", (int)Math.round(toMilliseconds(arg0_m51b09f534edde41f)));
   }

   public FpsDebugChart(Font arg0_m259c02a638da23cc, SampleStorage arg1_m259c02a638da23cc) {
      super(arg0_m259c02a638da23cc, arg1_m259c02a638da23cc);
   }

   @Override
   protected void renderAdditionalLinesAndLabels(
      GuiGraphics arg0_m0e361c11ec73f852, int arg1_m0e361c11ec73f852, int arg2_m0e361c11ec73f852, int arg3_m0e361c11ec73f852
   ) {
      this.drawStringWithShade(arg0_m0e361c11ec73f852, "30 FPS", arg1_m0e361c11ec73f852 + 1, arg3_m0e361c11ec73f852 - 60 + 1);
      this.drawStringWithShade(arg0_m0e361c11ec73f852, "60 FPS", arg1_m0e361c11ec73f852 + 1, arg3_m0e361c11ec73f852 - 30 + 1);
      arg0_m0e361c11ec73f852.hLine(
         RenderType.guiOverlay(), arg1_m0e361c11ec73f852, arg1_m0e361c11ec73f852 + arg2_m0e361c11ec73f852 - 1, arg3_m0e361c11ec73f852 - 30, -1
      );
      int local5_1_m0e361c11ec73f852 = Minecraft.getInstance().options.framerateLimit().get();
      if (local5_1_m0e361c11ec73f852 > 0 && local5_1_m0e361c11ec73f852 <= 250) {
         arg0_m0e361c11ec73f852.hLine(
            RenderType.guiOverlay(),
            arg1_m0e361c11ec73f852,
            arg1_m0e361c11ec73f852 + arg2_m0e361c11ec73f852 - 1,
            arg3_m0e361c11ec73f852 - this.getSampleHeight(1.0E9 / local5_1_m0e361c11ec73f852) - 1,
            -16711681
         );
      }
   }

   @Override
   protected int getSampleHeight(double arg0_m85034fd2d43bc47f) {
      return (int)Math.round(toMilliseconds(arg0_m85034fd2d43bc47f) * 60.0 / 33.333333333333336);
   }
}
