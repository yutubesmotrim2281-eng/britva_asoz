package net.minecraft.client.gui.components.debugchart;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.debugchart.SampleStorage;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TpsDebugChart extends AbstractDebugChart {
   private static final int TICK_METHOD_COLOR = -6745839;
   private static final int TASK_COLOR = -4548257;
   private static final int OTHER_COLOR = -10547572;
   private final Supplier<Float> msptSupplier;

   @Override
   protected void drawAdditionalDimensions(
      GuiGraphics arg0_mca6398a6016a4914, int arg1_mca6398a6016a4914, int arg2_mca6398a6016a4914, int arg3_mca6398a6016a4914
   ) {
      long local5_1_mca6398a6016a4914 = this.sampleStorage.get(arg3_mca6398a6016a4914, TpsDebugDimensions.TICK_SERVER_METHOD.ordinal());
      int local7_2_mca6398a6016a4914 = this.getSampleHeight(local5_1_mca6398a6016a4914);
      arg0_mca6398a6016a4914.fill(
         RenderType.guiOverlay(),
         arg2_mca6398a6016a4914,
         arg1_mca6398a6016a4914 - local7_2_mca6398a6016a4914,
         arg2_mca6398a6016a4914 + 1,
         arg1_mca6398a6016a4914,
         -6745839
      );
      long local8_3_mca6398a6016a4914 = this.sampleStorage.get(arg3_mca6398a6016a4914, TpsDebugDimensions.SCHEDULED_TASKS.ordinal());
      int local10_4_mca6398a6016a4914 = this.getSampleHeight(local8_3_mca6398a6016a4914);
      arg0_mca6398a6016a4914.fill(
         RenderType.guiOverlay(),
         arg2_mca6398a6016a4914,
         arg1_mca6398a6016a4914 - local7_2_mca6398a6016a4914 - local10_4_mca6398a6016a4914,
         arg2_mca6398a6016a4914 + 1,
         arg1_mca6398a6016a4914 - local7_2_mca6398a6016a4914,
         -4548257
      );
      long local11_5_mca6398a6016a4914 = this.sampleStorage.get(arg3_mca6398a6016a4914)
         - this.sampleStorage.get(arg3_mca6398a6016a4914, TpsDebugDimensions.IDLE.ordinal())
         - local5_1_mca6398a6016a4914
         - local8_3_mca6398a6016a4914;
      int local13_6_mca6398a6016a4914 = this.getSampleHeight(local11_5_mca6398a6016a4914);
      arg0_mca6398a6016a4914.fill(
         RenderType.guiOverlay(),
         arg2_mca6398a6016a4914,
         arg1_mca6398a6016a4914 - local13_6_mca6398a6016a4914 - local10_4_mca6398a6016a4914 - local7_2_mca6398a6016a4914,
         arg2_mca6398a6016a4914 + 1,
         arg1_mca6398a6016a4914 - local10_4_mca6398a6016a4914 - local7_2_mca6398a6016a4914,
         -10547572
      );
   }

   @Override
   protected int getSampleColor(long arg0_m85da8d0e2609b354) {
      float local3_1_m85da8d0e2609b354 = this.msptSupplier.get();
      return this.getSampleColor(
         toMilliseconds(arg0_m85da8d0e2609b354),
         local3_1_m85da8d0e2609b354,
         -16711936,
         local3_1_m85da8d0e2609b354 * 1.125,
         -256,
         local3_1_m85da8d0e2609b354 * 1.25,
         -65536
      );
   }

   private static double toMilliseconds(double arg0_mc03393e00310b4d5) {
      return arg0_mc03393e00310b4d5 / 1000000.0;
   }

   @Override
   protected String toDisplayString(double arg0_md9bfca4d3bd5674b) {
      return String.format(Locale.ROOT, "%d ms", (int)Math.round(toMilliseconds(arg0_md9bfca4d3bd5674b)));
   }

   @Override
   protected int getSampleHeight(double arg0_m1b228366f6155ee3) {
      return (int)Math.round(toMilliseconds(arg0_m1b228366f6155ee3) * 60.0 / this.msptSupplier.get().floatValue());
   }

   public TpsDebugChart(Font arg0_m3b0b46f513421235, SampleStorage arg1_m3b0b46f513421235, Supplier<Float> arg2_m3b0b46f513421235) {
      super(arg0_m3b0b46f513421235, arg1_m3b0b46f513421235);
      this.msptSupplier = arg2_m3b0b46f513421235;
   }

   @Override
   protected void renderAdditionalLinesAndLabels(
      GuiGraphics arg0_m41df67e28ae23c15, int arg1_m41df67e28ae23c15, int arg2_m41df67e28ae23c15, int arg3_m41df67e28ae23c15
   ) {
      float local5_1_m41df67e28ae23c15 = (float)TimeUtil.MILLISECONDS_PER_SECOND / this.msptSupplier.get();
      this.drawStringWithShade(
         arg0_m41df67e28ae23c15,
         String.format(Locale.ROOT, "%.1f TPS", local5_1_m41df67e28ae23c15),
         arg1_m41df67e28ae23c15 + 1,
         arg3_m41df67e28ae23c15 - 60 + 1
      );
   }

   @Override
   protected long getValueForAggregation(int arg0_ma877bdca05b55a37) {
      return this.sampleStorage.get(arg0_ma877bdca05b55a37) - this.sampleStorage.get(arg0_ma877bdca05b55a37, TpsDebugDimensions.IDLE.ordinal());
   }
}
