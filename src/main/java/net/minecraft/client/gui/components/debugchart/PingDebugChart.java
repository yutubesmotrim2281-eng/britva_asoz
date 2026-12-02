package net.minecraft.client.gui.components.debugchart;

import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.debugchart.SampleStorage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PingDebugChart extends AbstractDebugChart {
   private static final int CHART_TOP_VALUE = 500;

   @Override
   protected String toDisplayString(double arg0_m328fe13b3595f93b) {
      return String.format(Locale.ROOT, "%d ms", (int)Math.round(arg0_m328fe13b3595f93b));
   }

   @Override
   protected void renderAdditionalLinesAndLabels(
      GuiGraphics arg0_m49264277cc914ed3, int arg1_m49264277cc914ed3, int arg2_m49264277cc914ed3, int arg3_m49264277cc914ed3
   ) {
      this.drawStringWithShade(arg0_m49264277cc914ed3, "500 ms", arg1_m49264277cc914ed3 + 1, arg3_m49264277cc914ed3 - 60 + 1);
   }

   public PingDebugChart(Font arg0_m3bfdbc9376e0fc4c, SampleStorage arg1_m3bfdbc9376e0fc4c) {
      super(arg0_m3bfdbc9376e0fc4c, arg1_m3bfdbc9376e0fc4c);
   }

   @Override
   protected int getSampleColor(long arg0_m947a5dca11a6348d) {
      return this.getSampleColor(arg0_m947a5dca11a6348d, 0.0, -16711936, 250.0, -256, 500.0, -65536);
   }

   @Override
   protected int getSampleHeight(double arg0_mdd7fe5e8983a4319) {
      return (int)Math.round(arg0_mdd7fe5e8983a4319 * 60.0 / 500.0);
   }
}
