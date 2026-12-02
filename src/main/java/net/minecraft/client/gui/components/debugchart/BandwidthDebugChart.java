package net.minecraft.client.gui.components.debugchart;

import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.util.debugchart.SampleStorage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BandwidthDebugChart extends AbstractDebugChart {
   private static final int MIN_COLOR = -16711681;
   private static final int MID_COLOR = -6250241;
   private static final int MAX_COLOR = -65536;
   private static final int KILOBYTE = 1024;
   private static final int MEGABYTE = 1048576;
   private static final int CHART_TOP_VALUE = 1048576;

   public BandwidthDebugChart(Font arg0_m2b5f77341b486c15, SampleStorage arg1_m2b5f77341b486c15) {
      super(arg0_m2b5f77341b486c15, arg1_m2b5f77341b486c15);
   }

   private void drawLabeledLineAtValue(
      GuiGraphics arg0_mb65e958890cc7c18, int arg1_mb65e958890cc7c18, int arg2_mb65e958890cc7c18, int arg3_mb65e958890cc7c18, int arg4_mb65e958890cc7c18
   ) {
      this.drawLineWithLabel(
         arg0_mb65e958890cc7c18,
         arg1_mb65e958890cc7c18,
         arg2_mb65e958890cc7c18,
         arg3_mb65e958890cc7c18 - getSampleHeightInternal(arg4_mb65e958890cc7c18),
         toDisplayStringInternal(arg4_mb65e958890cc7c18)
      );
   }

   @Override
   protected void renderAdditionalLinesAndLabels(
      GuiGraphics arg0_md38ba946e36d4b2e, int arg1_md38ba946e36d4b2e, int arg2_md38ba946e36d4b2e, int arg3_md38ba946e36d4b2e
   ) {
      this.drawLabeledLineAtValue(arg0_md38ba946e36d4b2e, arg1_md38ba946e36d4b2e, arg2_md38ba946e36d4b2e, arg3_md38ba946e36d4b2e, 64);
      this.drawLabeledLineAtValue(arg0_md38ba946e36d4b2e, arg1_md38ba946e36d4b2e, arg2_md38ba946e36d4b2e, arg3_md38ba946e36d4b2e, 1024);
      this.drawLabeledLineAtValue(arg0_md38ba946e36d4b2e, arg1_md38ba946e36d4b2e, arg2_md38ba946e36d4b2e, arg3_md38ba946e36d4b2e, 16384);
      this.drawStringWithShade(
         arg0_md38ba946e36d4b2e,
         toDisplayStringInternal(1048576.0),
         arg1_md38ba946e36d4b2e + 1,
         arg3_md38ba946e36d4b2e - getSampleHeightInternal(1048576.0) + 1
      );
   }

   private static double toBytesPerSecond(double arg0_m3859206afef66cb4) {
      return arg0_m3859206afef66cb4 * 20.0;
   }

   @Override
   protected int getSampleColor(long arg0_m606773bb937791cd) {
      return this.getSampleColor(toBytesPerSecond(arg0_m606773bb937791cd), 0.0, -16711681, 8192.0, -6250241, 1.048576E7, -65536);
   }

   private static String toDisplayStringInternal(double arg0_mef0283d8b0881003) {
      if (arg0_mef0283d8b0881003 >= 1048576.0) {
         return String.format(Locale.ROOT, "%.1f MiB/s", arg0_mef0283d8b0881003 / 1048576.0);
      } else {
         return arg0_mef0283d8b0881003 >= 1024.0
            ? String.format(Locale.ROOT, "%.1f KiB/s", arg0_mef0283d8b0881003 / 1024.0)
            : String.format(Locale.ROOT, "%d B/s", Mth.floor(arg0_mef0283d8b0881003));
      }
   }

   private static int getSampleHeightInternal(double arg0_m064822e054d68cf0) {
      return (int)Math.round(Math.log(arg0_m064822e054d68cf0 + 1.0) * 60.0 / Math.log(1048576.0));
   }

   private void drawLineWithLabel(
      GuiGraphics arg0_m4f042e6a43a6f3be, int arg1_m4f042e6a43a6f3be, int arg2_m4f042e6a43a6f3be, int arg3_m4f042e6a43a6f3be, String arg4_m4f042e6a43a6f3be
   ) {
      this.drawStringWithShade(arg0_m4f042e6a43a6f3be, arg4_m4f042e6a43a6f3be, arg1_m4f042e6a43a6f3be + 1, arg3_m4f042e6a43a6f3be + 1);
      arg0_m4f042e6a43a6f3be.hLine(
         RenderType.guiOverlay(), arg1_m4f042e6a43a6f3be, arg1_m4f042e6a43a6f3be + arg2_m4f042e6a43a6f3be - 1, arg3_m4f042e6a43a6f3be, -1
      );
   }

   @Override
   protected int getSampleHeight(double arg0_m2257cb8de601be13) {
      return getSampleHeightInternal(toBytesPerSecond(arg0_m2257cb8de601be13));
   }

   @Override
   protected String toDisplayString(double arg0_m93c6be07535e48e6) {
      return toDisplayStringInternal(toBytesPerSecond(arg0_m93c6be07535e48e6));
   }
}
