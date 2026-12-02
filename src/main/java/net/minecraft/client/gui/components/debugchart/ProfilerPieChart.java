package net.minecraft.client.gui.components.debugchart;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.ResultField;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ProfilerPieChart {
   private static final int RADIUS = 105;
   private static final int MARGIN = 5;
   private static final int CHART_Z_OFFSET = 10;
   private final Font font;
   @Nullable
   private ProfileResults profilerPieChartResults;
   private String profilerTreePath = "root";
   private int bottomOffset = 0;

   public void setBottomOffset(int arg0_mf82a306b466e0918) {
      this.bottomOffset = arg0_mf82a306b466e0918;
   }

   public ProfilerPieChart(Font arg0_mceefd9f6db2f2318) {
      this.font = arg0_mceefd9f6db2f2318;
   }

   public void render(GuiGraphics arg0_m3e19aa8ee73e0d9a) {
      if (this.profilerPieChartResults != null) {
         List<ResultField> local2_1_m3e19aa8ee73e0d9a = this.profilerPieChartResults.getTimes(this.profilerTreePath);
         ResultField local3_2_m3e19aa8ee73e0d9a = local2_1_m3e19aa8ee73e0d9a.removeFirst();
         int local4_3_m3e19aa8ee73e0d9a = arg0_m3e19aa8ee73e0d9a.guiWidth() - 105 - 10;
         int local5_4_m3e19aa8ee73e0d9a = local4_3_m3e19aa8ee73e0d9a - 105;
         int local6_5_m3e19aa8ee73e0d9a = local4_3_m3e19aa8ee73e0d9a + 105;
         int local7_6_m3e19aa8ee73e0d9a = local2_1_m3e19aa8ee73e0d9a.size() * 9;
         int local8_7_m3e19aa8ee73e0d9a = arg0_m3e19aa8ee73e0d9a.guiHeight() - this.bottomOffset - 5;
         int local9_8_m3e19aa8ee73e0d9a = local8_7_m3e19aa8ee73e0d9a - local7_6_m3e19aa8ee73e0d9a;
         int local10_9_m3e19aa8ee73e0d9a = 62;
         int local11_10_m3e19aa8ee73e0d9a = local9_8_m3e19aa8ee73e0d9a - 62 - 5;
         arg0_m3e19aa8ee73e0d9a.fill(
            local5_4_m3e19aa8ee73e0d9a - 5, local11_10_m3e19aa8ee73e0d9a - 62 - 5, local6_5_m3e19aa8ee73e0d9a + 5, local8_7_m3e19aa8ee73e0d9a + 5, -1873784752
         );
         arg0_m3e19aa8ee73e0d9a.drawSpecial(
            arg4_m574650b2f7acc0c2 -> {
               double local5_1_m574650b2f7acc0c2 = 0.0;

               for (ResultField local8_3_m574650b2f7acc0c2 : local2_1_m3e19aa8ee73e0d9a) {
                  int local9_4_m574650b2f7acc0c2 = Mth.floor(local8_3_m574650b2f7acc0c2.percentage / 4.0) + 1;
                  VertexConsumer local10_5_m574650b2f7acc0c2 = arg4_m574650b2f7acc0c2.getBuffer(RenderType.debugTriangleFan());
                  int local11_6_m574650b2f7acc0c2 = ARGB.opaque(local8_3_m574650b2f7acc0c2.getColor());
                  int local12_7_m574650b2f7acc0c2 = ARGB.multiply(local11_6_m574650b2f7acc0c2, -8355712);
                  PoseStack.Pose local13_8_m574650b2f7acc0c2 = arg0_m3e19aa8ee73e0d9a.pose().last();
                  local10_5_m574650b2f7acc0c2.addVertex(local13_8_m574650b2f7acc0c2, local4_3_m3e19aa8ee73e0d9a, local11_10_m3e19aa8ee73e0d9a, 10.0F)
                     .setColor(local11_6_m574650b2f7acc0c2);

                  for (int local14_9_m574650b2f7acc0c2 = local9_4_m574650b2f7acc0c2; local14_9_m574650b2f7acc0c2 >= 0; local14_9_m574650b2f7acc0c2--) {
                     float local15_10_m574650b2f7acc0c2 = (float)(
                        (local5_1_m574650b2f7acc0c2 + local8_3_m574650b2f7acc0c2.percentage * local14_9_m574650b2f7acc0c2 / local9_4_m574650b2f7acc0c2)
                           * (float) (Math.PI * 2)
                           / 100.0
                     );
                     float local16_11_m574650b2f7acc0c2 = Mth.sin(local15_10_m574650b2f7acc0c2) * 105.0F;
                     float local17_12_m574650b2f7acc0c2 = Mth.cos(local15_10_m574650b2f7acc0c2) * 105.0F * 0.5F;
                     local10_5_m574650b2f7acc0c2.addVertex(
                           local13_8_m574650b2f7acc0c2,
                           local4_3_m3e19aa8ee73e0d9a + local16_11_m574650b2f7acc0c2,
                           local11_10_m3e19aa8ee73e0d9a - local17_12_m574650b2f7acc0c2,
                           10.0F
                        )
                        .setColor(local11_6_m574650b2f7acc0c2);
                  }

                  local10_5_m574650b2f7acc0c2 = arg4_m574650b2f7acc0c2.getBuffer(RenderType.debugQuads());

                  for (int local14_15_m574650b2f7acc0c2 = local9_4_m574650b2f7acc0c2; local14_15_m574650b2f7acc0c2 > 0; local14_15_m574650b2f7acc0c2--) {
                     float local15_16_m574650b2f7acc0c2 = (float)(
                        (local5_1_m574650b2f7acc0c2 + local8_3_m574650b2f7acc0c2.percentage * local14_15_m574650b2f7acc0c2 / local9_4_m574650b2f7acc0c2)
                           * (float) (Math.PI * 2)
                           / 100.0
                     );
                     float local16_17_m574650b2f7acc0c2 = Mth.sin(local15_16_m574650b2f7acc0c2) * 105.0F;
                     float local17_18_m574650b2f7acc0c2 = Mth.cos(local15_16_m574650b2f7acc0c2) * 105.0F * 0.5F;
                     float local18_19_m574650b2f7acc0c2 = (float)(
                        (local5_1_m574650b2f7acc0c2 + local8_3_m574650b2f7acc0c2.percentage * (local14_15_m574650b2f7acc0c2 - 1) / local9_4_m574650b2f7acc0c2)
                           * (float) (Math.PI * 2)
                           / 100.0
                     );
                     float local19_20_m574650b2f7acc0c2 = Mth.sin(local18_19_m574650b2f7acc0c2) * 105.0F;
                     float local20_21_m574650b2f7acc0c2 = Mth.cos(local18_19_m574650b2f7acc0c2) * 105.0F * 0.5F;
                     if (!((local17_18_m574650b2f7acc0c2 + local20_21_m574650b2f7acc0c2) / 2.0F > 0.0F)) {
                        local10_5_m574650b2f7acc0c2.addVertex(
                              local13_8_m574650b2f7acc0c2,
                              local4_3_m3e19aa8ee73e0d9a + local16_17_m574650b2f7acc0c2,
                              local11_10_m3e19aa8ee73e0d9a - local17_18_m574650b2f7acc0c2,
                              10.0F
                           )
                           .setColor(local12_7_m574650b2f7acc0c2);
                        local10_5_m574650b2f7acc0c2.addVertex(
                              local13_8_m574650b2f7acc0c2,
                              local4_3_m3e19aa8ee73e0d9a + local16_17_m574650b2f7acc0c2,
                              local11_10_m3e19aa8ee73e0d9a - local17_18_m574650b2f7acc0c2 + 10.0F,
                              10.0F
                           )
                           .setColor(local12_7_m574650b2f7acc0c2);
                        local10_5_m574650b2f7acc0c2.addVertex(
                              local13_8_m574650b2f7acc0c2,
                              local4_3_m3e19aa8ee73e0d9a + local19_20_m574650b2f7acc0c2,
                              local11_10_m3e19aa8ee73e0d9a - local20_21_m574650b2f7acc0c2 + 10.0F,
                              10.0F
                           )
                           .setColor(local12_7_m574650b2f7acc0c2);
                        local10_5_m574650b2f7acc0c2.addVertex(
                              local13_8_m574650b2f7acc0c2,
                              local4_3_m3e19aa8ee73e0d9a + local19_20_m574650b2f7acc0c2,
                              local11_10_m3e19aa8ee73e0d9a - local20_21_m574650b2f7acc0c2,
                              10.0F
                           )
                           .setColor(local12_7_m574650b2f7acc0c2);
                     }
                  }

                  local5_1_m574650b2f7acc0c2 += local8_3_m574650b2f7acc0c2.percentage;
               }
            }
         );
         DecimalFormat local12_11_m3e19aa8ee73e0d9a = new DecimalFormat("##0.00");
         local12_11_m3e19aa8ee73e0d9a.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
         String local13_12_m3e19aa8ee73e0d9a = ProfileResults.demanglePath(local3_2_m3e19aa8ee73e0d9a.name);
         String local14_13_m3e19aa8ee73e0d9a = "";
         if (!"unspecified".equals(local13_12_m3e19aa8ee73e0d9a)) {
            local14_13_m3e19aa8ee73e0d9a = local14_13_m3e19aa8ee73e0d9a + "[0] ";
         }

         if (local13_12_m3e19aa8ee73e0d9a.isEmpty()) {
            local14_13_m3e19aa8ee73e0d9a = local14_13_m3e19aa8ee73e0d9a + "ROOT ";
         } else {
            local14_13_m3e19aa8ee73e0d9a = local14_13_m3e19aa8ee73e0d9a + local13_12_m3e19aa8ee73e0d9a + " ";
         }

         int local15_17_m3e19aa8ee73e0d9a = 16777215;
         int local16_18_m3e19aa8ee73e0d9a = local11_10_m3e19aa8ee73e0d9a - 62;
         arg0_m3e19aa8ee73e0d9a.drawString(this.font, local14_13_m3e19aa8ee73e0d9a, local5_4_m3e19aa8ee73e0d9a, local16_18_m3e19aa8ee73e0d9a, 16777215);
         local14_13_m3e19aa8ee73e0d9a = local12_11_m3e19aa8ee73e0d9a.format(local3_2_m3e19aa8ee73e0d9a.globalPercentage) + "%";
         arg0_m3e19aa8ee73e0d9a.drawString(
            this.font,
            local14_13_m3e19aa8ee73e0d9a,
            local6_5_m3e19aa8ee73e0d9a - this.font.width(local14_13_m3e19aa8ee73e0d9a),
            local16_18_m3e19aa8ee73e0d9a,
            16777215
         );

         for (int local17_19_m3e19aa8ee73e0d9a = 0; local17_19_m3e19aa8ee73e0d9a < local2_1_m3e19aa8ee73e0d9a.size(); local17_19_m3e19aa8ee73e0d9a++) {
            ResultField local18_20_m3e19aa8ee73e0d9a = local2_1_m3e19aa8ee73e0d9a.get(local17_19_m3e19aa8ee73e0d9a);
            StringBuilder local19_21_m3e19aa8ee73e0d9a = new StringBuilder();
            if ("unspecified".equals(local18_20_m3e19aa8ee73e0d9a.name)) {
               local19_21_m3e19aa8ee73e0d9a.append("[?] ");
            } else {
               local19_21_m3e19aa8ee73e0d9a.append("[").append(local17_19_m3e19aa8ee73e0d9a + 1).append("] ");
            }

            String local20_24_m3e19aa8ee73e0d9a = local19_21_m3e19aa8ee73e0d9a.append(local18_20_m3e19aa8ee73e0d9a.name).toString();
            int local21_25_m3e19aa8ee73e0d9a = local9_8_m3e19aa8ee73e0d9a + local17_19_m3e19aa8ee73e0d9a * 9;
            arg0_m3e19aa8ee73e0d9a.drawString(
               this.font, local20_24_m3e19aa8ee73e0d9a, local5_4_m3e19aa8ee73e0d9a, local21_25_m3e19aa8ee73e0d9a, local18_20_m3e19aa8ee73e0d9a.getColor()
            );
            local20_24_m3e19aa8ee73e0d9a = local12_11_m3e19aa8ee73e0d9a.format(local18_20_m3e19aa8ee73e0d9a.percentage) + "%";
            arg0_m3e19aa8ee73e0d9a.drawString(
               this.font,
               local20_24_m3e19aa8ee73e0d9a,
               local6_5_m3e19aa8ee73e0d9a - 50 - this.font.width(local20_24_m3e19aa8ee73e0d9a),
               local21_25_m3e19aa8ee73e0d9a,
               local18_20_m3e19aa8ee73e0d9a.getColor()
            );
            local20_24_m3e19aa8ee73e0d9a = local12_11_m3e19aa8ee73e0d9a.format(local18_20_m3e19aa8ee73e0d9a.globalPercentage) + "%";
            arg0_m3e19aa8ee73e0d9a.drawString(
               this.font,
               local20_24_m3e19aa8ee73e0d9a,
               local6_5_m3e19aa8ee73e0d9a - this.font.width(local20_24_m3e19aa8ee73e0d9a),
               local21_25_m3e19aa8ee73e0d9a,
               local18_20_m3e19aa8ee73e0d9a.getColor()
            );
         }
      }
   }

   public void profilerPieChartKeyPress(int arg0_maa9e3e914922642a) {
      if (this.profilerPieChartResults != null) {
         List<ResultField> local2_1_maa9e3e914922642a = this.profilerPieChartResults.getTimes(this.profilerTreePath);
         if (!local2_1_maa9e3e914922642a.isEmpty()) {
            ResultField local3_2_maa9e3e914922642a = local2_1_maa9e3e914922642a.remove(0);
            if (arg0_maa9e3e914922642a == 0) {
               if (!local3_2_maa9e3e914922642a.name.isEmpty()) {
                  int local4_3_maa9e3e914922642a = this.profilerTreePath.lastIndexOf(30);
                  if (local4_3_maa9e3e914922642a >= 0) {
                     this.profilerTreePath = this.profilerTreePath.substring(0, local4_3_maa9e3e914922642a);
                  }
               }
            } else {
               arg0_maa9e3e914922642a--;
               if (arg0_maa9e3e914922642a < local2_1_maa9e3e914922642a.size()
                  && !"unspecified".equals(local2_1_maa9e3e914922642a.get(arg0_maa9e3e914922642a).name)) {
                  if (!this.profilerTreePath.isEmpty()) {
                     this.profilerTreePath = this.profilerTreePath + "\u001e";
                  }

                  this.profilerTreePath = this.profilerTreePath + local2_1_maa9e3e914922642a.get(arg0_maa9e3e914922642a).name;
               }
            }
         }
      }
   }

   public void setPieChartResults(@Nullable ProfileResults arg0_m3a9ba7de68668383) {
      this.profilerPieChartResults = arg0_m3a9ba7de68668383;
   }
}
