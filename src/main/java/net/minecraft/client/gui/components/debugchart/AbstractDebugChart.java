package net.minecraft.client.gui.components.debugchart;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.debugchart.SampleStorage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractDebugChart {
   protected static final int COLOR_GREY = 14737632;
   protected static final int CHART_HEIGHT = 60;
   protected static final int LINE_WIDTH = 1;
   protected final Font font;
   protected final SampleStorage sampleStorage;

   protected abstract String toDisplayString(double var1);

   protected void drawMainDimension(GuiGraphics arg0_m6299ec4b4d2958ab, int arg1_m6299ec4b4d2958ab, int arg2_m6299ec4b4d2958ab, int arg3_m6299ec4b4d2958ab) {
      long local5_1_m6299ec4b4d2958ab = this.sampleStorage.get(arg3_m6299ec4b4d2958ab);
      int local7_2_m6299ec4b4d2958ab = this.getSampleHeight(local5_1_m6299ec4b4d2958ab);
      int local8_3_m6299ec4b4d2958ab = this.getSampleColor(local5_1_m6299ec4b4d2958ab);
      arg0_m6299ec4b4d2958ab.fill(
         RenderType.guiOverlay(),
         arg2_m6299ec4b4d2958ab,
         arg1_m6299ec4b4d2958ab - local7_2_m6299ec4b4d2958ab,
         arg2_m6299ec4b4d2958ab + 1,
         arg1_m6299ec4b4d2958ab,
         local8_3_m6299ec4b4d2958ab
      );
   }

   protected void drawStringWithShade(GuiGraphics arg0_mf45e638ef312086a, String arg1_mf45e638ef312086a, int arg2_mf45e638ef312086a, int arg3_mf45e638ef312086a) {
      arg0_mf45e638ef312086a.fill(
         RenderType.guiOverlay(),
         arg2_mf45e638ef312086a,
         arg3_mf45e638ef312086a,
         arg2_mf45e638ef312086a + this.font.width(arg1_mf45e638ef312086a) + 1,
         arg3_mf45e638ef312086a + 9,
         -1873784752
      );
      arg0_mf45e638ef312086a.drawString(this.font, arg1_mf45e638ef312086a, arg2_mf45e638ef312086a + 1, arg3_mf45e638ef312086a + 1, 14737632, false);
   }

   protected abstract int getSampleColor(long var1);

   protected AbstractDebugChart(Font arg0_m6e4bdb0eafa5a548, SampleStorage arg1_m6e4bdb0eafa5a548) {
      this.font = arg0_m6e4bdb0eafa5a548;
      this.sampleStorage = arg1_m6e4bdb0eafa5a548;
   }

   protected void drawAdditionalDimensions(
      GuiGraphics arg0_m42e047d9ed1c9c44, int arg1_m42e047d9ed1c9c44, int arg2_m42e047d9ed1c9c44, int arg3_m42e047d9ed1c9c44
   ) {
   }

   protected void drawDimensions(GuiGraphics arg0_mb8543566fb56f0fe, int arg1_mb8543566fb56f0fe, int arg2_mb8543566fb56f0fe, int arg3_mb8543566fb56f0fe) {
      this.drawMainDimension(arg0_mb8543566fb56f0fe, arg1_mb8543566fb56f0fe, arg2_mb8543566fb56f0fe, arg3_mb8543566fb56f0fe);
      this.drawAdditionalDimensions(arg0_mb8543566fb56f0fe, arg1_mb8543566fb56f0fe, arg2_mb8543566fb56f0fe, arg3_mb8543566fb56f0fe);
   }

   protected int getSampleColor(
      double arg0_m15289628eb1ed5fa,
      double arg1_m15289628eb1ed5fa,
      int arg2_m15289628eb1ed5fa,
      double arg3_m15289628eb1ed5fa,
      int arg4_m15289628eb1ed5fa,
      double arg5_m15289628eb1ed5fa,
      int arg6_m15289628eb1ed5fa
   ) {
      arg0_m15289628eb1ed5fa = Mth.clamp(arg0_m15289628eb1ed5fa, arg1_m15289628eb1ed5fa, arg5_m15289628eb1ed5fa);
      return arg0_m15289628eb1ed5fa < arg3_m15289628eb1ed5fa
         ? ARGB.lerp(
            (float)((arg0_m15289628eb1ed5fa - arg1_m15289628eb1ed5fa) / (arg3_m15289628eb1ed5fa - arg1_m15289628eb1ed5fa)),
            arg2_m15289628eb1ed5fa,
            arg4_m15289628eb1ed5fa
         )
         : ARGB.lerp(
            (float)((arg0_m15289628eb1ed5fa - arg3_m15289628eb1ed5fa) / (arg5_m15289628eb1ed5fa - arg3_m15289628eb1ed5fa)),
            arg4_m15289628eb1ed5fa,
            arg6_m15289628eb1ed5fa
         );
   }

   public void drawChart(GuiGraphics arg0_m7d96010dbc01387b, int arg1_m7d96010dbc01387b, int arg2_m7d96010dbc01387b) {
      int local4_1_m7d96010dbc01387b = arg0_m7d96010dbc01387b.guiHeight();
      arg0_m7d96010dbc01387b.fill(
         RenderType.guiOverlay(),
         arg1_m7d96010dbc01387b,
         local4_1_m7d96010dbc01387b - 60,
         arg1_m7d96010dbc01387b + arg2_m7d96010dbc01387b,
         local4_1_m7d96010dbc01387b,
         -1873784752
      );
      long local5_2_m7d96010dbc01387b = 0L;
      long local7_3_m7d96010dbc01387b = 2147483647L;
      long local9_4_m7d96010dbc01387b = -2147483648L;
      int local11_5_m7d96010dbc01387b = Math.max(0, this.sampleStorage.capacity() - (arg2_m7d96010dbc01387b - 2));
      int local12_6_m7d96010dbc01387b = this.sampleStorage.size() - local11_5_m7d96010dbc01387b;

      for (int local13_7_m7d96010dbc01387b = 0; local13_7_m7d96010dbc01387b < local12_6_m7d96010dbc01387b; local13_7_m7d96010dbc01387b++) {
         int local14_8_m7d96010dbc01387b = arg1_m7d96010dbc01387b + local13_7_m7d96010dbc01387b + 1;
         int local15_9_m7d96010dbc01387b = local11_5_m7d96010dbc01387b + local13_7_m7d96010dbc01387b;
         long local16_10_m7d96010dbc01387b = this.getValueForAggregation(local15_9_m7d96010dbc01387b);
         local7_3_m7d96010dbc01387b = Math.min(local7_3_m7d96010dbc01387b, local16_10_m7d96010dbc01387b);
         local9_4_m7d96010dbc01387b = Math.max(local9_4_m7d96010dbc01387b, local16_10_m7d96010dbc01387b);
         local5_2_m7d96010dbc01387b += local16_10_m7d96010dbc01387b;
         this.drawDimensions(arg0_m7d96010dbc01387b, local4_1_m7d96010dbc01387b, local14_8_m7d96010dbc01387b, local15_9_m7d96010dbc01387b);
      }

      arg0_m7d96010dbc01387b.hLine(
         RenderType.guiOverlay(), arg1_m7d96010dbc01387b, arg1_m7d96010dbc01387b + arg2_m7d96010dbc01387b - 1, local4_1_m7d96010dbc01387b - 60, -1
      );
      arg0_m7d96010dbc01387b.hLine(
         RenderType.guiOverlay(), arg1_m7d96010dbc01387b, arg1_m7d96010dbc01387b + arg2_m7d96010dbc01387b - 1, local4_1_m7d96010dbc01387b - 1, -1
      );
      arg0_m7d96010dbc01387b.vLine(RenderType.guiOverlay(), arg1_m7d96010dbc01387b, local4_1_m7d96010dbc01387b - 60, local4_1_m7d96010dbc01387b, -1);
      arg0_m7d96010dbc01387b.vLine(
         RenderType.guiOverlay(), arg1_m7d96010dbc01387b + arg2_m7d96010dbc01387b - 1, local4_1_m7d96010dbc01387b - 60, local4_1_m7d96010dbc01387b, -1
      );
      if (local12_6_m7d96010dbc01387b > 0) {
         String local13_13_m7d96010dbc01387b = this.toDisplayString(local7_3_m7d96010dbc01387b) + " min";
         String local14_14_m7d96010dbc01387b = this.toDisplayString((double)local5_2_m7d96010dbc01387b / local12_6_m7d96010dbc01387b) + " avg";
         String local15_15_m7d96010dbc01387b = this.toDisplayString(local9_4_m7d96010dbc01387b) + " max";
         arg0_m7d96010dbc01387b.drawString(this.font, local13_13_m7d96010dbc01387b, arg1_m7d96010dbc01387b + 2, local4_1_m7d96010dbc01387b - 60 - 9, 14737632);
         arg0_m7d96010dbc01387b.drawCenteredString(
            this.font, local14_14_m7d96010dbc01387b, arg1_m7d96010dbc01387b + arg2_m7d96010dbc01387b / 2, local4_1_m7d96010dbc01387b - 60 - 9, 14737632
         );
         arg0_m7d96010dbc01387b.drawString(
            this.font,
            local15_15_m7d96010dbc01387b,
            arg1_m7d96010dbc01387b + arg2_m7d96010dbc01387b - this.font.width(local15_15_m7d96010dbc01387b) - 2,
            local4_1_m7d96010dbc01387b - 60 - 9,
            14737632
         );
      }

      this.renderAdditionalLinesAndLabels(arg0_m7d96010dbc01387b, arg1_m7d96010dbc01387b, arg2_m7d96010dbc01387b, local4_1_m7d96010dbc01387b);
   }

   protected abstract int getSampleHeight(double var1);

   public int getFullHeight() {
      return 69;
   }

   protected void renderAdditionalLinesAndLabels(
      GuiGraphics arg0_m9a08a7e11be93c82, int arg1_m9a08a7e11be93c82, int arg2_m9a08a7e11be93c82, int arg3_m9a08a7e11be93c82
   ) {
   }

   protected long getValueForAggregation(int arg0_m73cb59acd26f8110) {
      return this.sampleStorage.get(arg0_m73cb59acd26f8110);
   }

   public int getWidth(int arg0_m7f78afe1a6f1fb88) {
      return Math.min(this.sampleStorage.capacity() + 2, arg0_m7f78afe1a6f1fb88);
   }
}
