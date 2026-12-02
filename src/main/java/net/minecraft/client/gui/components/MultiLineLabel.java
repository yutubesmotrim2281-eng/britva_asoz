package net.minecraft.client.gui.components;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface MultiLineLabel {
   MultiLineLabel EMPTY = new MultiLineLabel() {
      @Override
      public void renderLeftAligned(
         GuiGraphics arg0_m8bb60305ff150841, int arg1_m8bb60305ff150841, int arg2_m8bb60305ff150841, int arg3_m8bb60305ff150841, int arg4_m8bb60305ff150841
      ) {
      }

      @Override
      public void renderCentered(GuiGraphics arg0_m9881d0dd0505a6ef, int arg1_m9881d0dd0505a6ef, int arg2_m9881d0dd0505a6ef) {
      }

      @Override
      public int renderLeftAlignedNoShadow(
         GuiGraphics arg0_mbc4e3a6eb87f3538, int arg1_mbc4e3a6eb87f3538, int arg2_mbc4e3a6eb87f3538, int arg3_mbc4e3a6eb87f3538, int arg4_mbc4e3a6eb87f3538
      ) {
         return arg2_mbc4e3a6eb87f3538;
      }

      @Override
      public void renderCentered(
         GuiGraphics arg0_m7bf38a4dac1108e4, int arg1_m7bf38a4dac1108e4, int arg2_m7bf38a4dac1108e4, int arg3_m7bf38a4dac1108e4, int arg4_m7bf38a4dac1108e4
      ) {
      }

      @Override
      public int getWidth() {
         return 0;
      }

      @Override
      public int getLineCount() {
         return 0;
      }
   };

   int getWidth();

   void renderLeftAligned(GuiGraphics var1, int var2, int var3, int var4, int var5);

   void renderCentered(GuiGraphics var1, int var2, int var3);

   int renderLeftAlignedNoShadow(GuiGraphics var1, int var2, int var3, int var4, int var5);

   static MultiLineLabel create(Font arg0_ma8c8e91335095e4c, Component... arg1_ma8c8e91335095e4c) {
      return create(arg0_ma8c8e91335095e4c, Integer.MAX_VALUE, Integer.MAX_VALUE, arg1_ma8c8e91335095e4c);
   }

   void renderCentered(GuiGraphics var1, int var2, int var3, int var4, int var5);

   static MultiLineLabel create(Font arg0_m05111f062cadec58, int arg1_m05111f062cadec58, Component... arg2_m05111f062cadec58) {
      return create(arg0_m05111f062cadec58, arg1_m05111f062cadec58, Integer.MAX_VALUE, arg2_m05111f062cadec58);
   }

   int getLineCount();

   static MultiLineLabel create(Font arg0_m0d8fbac9453fbec7, Component arg1_m0d8fbac9453fbec7, int arg2_m0d8fbac9453fbec7) {
      return create(arg0_m0d8fbac9453fbec7, arg2_m0d8fbac9453fbec7, Integer.MAX_VALUE, arg1_m0d8fbac9453fbec7);
   }

   static MultiLineLabel create(
      final Font arg0_mf04f8b4a68d828ab, final int arg1_mf04f8b4a68d828ab, final int arg2_mf04f8b4a68d828ab, final Component... arg3_mf04f8b4a68d828ab
   ) {
      return arg3_mf04f8b4a68d828ab.length == 0
         ? EMPTY
         : new MultiLineLabel() {
            @Nullable
            private List<MultiLineLabel.TextAndWidth> cachedTextAndWidth;
            @Nullable
            private Language splitWithLanguage;

            @Override
            public void renderCentered(GuiGraphics arg0_md817bbabfb6a2e27, int arg1_md817bbabfb6a2e27, int arg2_md817bbabfb6a2e27) {
               this.renderCentered(arg0_md817bbabfb6a2e27, arg1_md817bbabfb6a2e27, arg2_md817bbabfb6a2e27, 9, -1);
            }

            @Override
            public int renderLeftAlignedNoShadow(
               GuiGraphics arg0_md1a39c22df8393ff,
               int arg1_md1a39c22df8393ff,
               int arg2_md1a39c22df8393ff,
               int arg3_md1a39c22df8393ff,
               int arg4_md1a39c22df8393ff
            ) {
               int local6_1_md1a39c22df8393ff = arg2_md1a39c22df8393ff;

               for (MultiLineLabel.TextAndWidth local8_3_md1a39c22df8393ff : this.getSplitMessage()) {
                  arg0_md1a39c22df8393ff.drawString(
                     arg0_mf04f8b4a68d828ab, local8_3_md1a39c22df8393ff.text, arg1_md1a39c22df8393ff, local6_1_md1a39c22df8393ff, arg4_md1a39c22df8393ff, false
                  );
                  local6_1_md1a39c22df8393ff += arg3_md1a39c22df8393ff;
               }

               return local6_1_md1a39c22df8393ff;
            }

            @Override
            public int getLineCount() {
               return this.getSplitMessage().size();
            }

            @Override
            public int getWidth() {
               return Math.min(arg1_mf04f8b4a68d828ab, this.getSplitMessage().stream().mapToInt(MultiLineLabel.TextAndWidth::width).max().orElse(0));
            }

            @Override
            public void renderLeftAligned(
               GuiGraphics arg0_ma642cfd4493a61bc,
               int arg1_ma642cfd4493a61bc,
               int arg2_ma642cfd4493a61bc,
               int arg3_ma642cfd4493a61bc,
               int arg4_ma642cfd4493a61bc
            ) {
               int local6_1_ma642cfd4493a61bc = arg2_ma642cfd4493a61bc;

               for (MultiLineLabel.TextAndWidth local8_3_ma642cfd4493a61bc : this.getSplitMessage()) {
                  arg0_ma642cfd4493a61bc.drawString(
                     arg0_mf04f8b4a68d828ab, local8_3_ma642cfd4493a61bc.text, arg1_ma642cfd4493a61bc, local6_1_ma642cfd4493a61bc, arg4_ma642cfd4493a61bc
                  );
                  local6_1_ma642cfd4493a61bc += arg3_ma642cfd4493a61bc;
               }
            }

            private List<MultiLineLabel.TextAndWidth> getSplitMessage() {
               Language local1_1_m5b27b5802db350d6 = Language.getInstance();
               if (this.cachedTextAndWidth != null && local1_1_m5b27b5802db350d6 == this.splitWithLanguage) {
                  return this.cachedTextAndWidth;
               }

               this.splitWithLanguage = local1_1_m5b27b5802db350d6;
               List<FormattedCharSequence> local2_3_m5b27b5802db350d6 = new ArrayList<>();

               for (Component local6_5_m5b27b5802db350d6 : arg3_mf04f8b4a68d828ab) {
                  local2_3_m5b27b5802db350d6.addAll(arg0_mf04f8b4a68d828ab.split(local6_5_m5b27b5802db350d6, arg1_mf04f8b4a68d828ab));
               }

               this.cachedTextAndWidth = new ArrayList<>();

               for (FormattedCharSequence local4_9_m5b27b5802db350d6 : local2_3_m5b27b5802db350d6.subList(
                  0, Math.min(local2_3_m5b27b5802db350d6.size(), arg2_mf04f8b4a68d828ab)
               )) {
                  this.cachedTextAndWidth
                     .add(new MultiLineLabel.TextAndWidth(local4_9_m5b27b5802db350d6, arg0_mf04f8b4a68d828ab.width(local4_9_m5b27b5802db350d6)));
               }

               return this.cachedTextAndWidth;
            }

            @Override
            public void renderCentered(
               GuiGraphics arg0_m1bb481b9439b1b20,
               int arg1_m1bb481b9439b1b20,
               int arg2_m1bb481b9439b1b20,
               int arg3_m1bb481b9439b1b20,
               int arg4_m1bb481b9439b1b20
            ) {
               int local6_1_m1bb481b9439b1b20 = arg2_m1bb481b9439b1b20;

               for (MultiLineLabel.TextAndWidth local8_3_m1bb481b9439b1b20 : this.getSplitMessage()) {
                  arg0_m1bb481b9439b1b20.drawCenteredString(
                     arg0_mf04f8b4a68d828ab, local8_3_m1bb481b9439b1b20.text, arg1_m1bb481b9439b1b20, local6_1_m1bb481b9439b1b20, arg4_m1bb481b9439b1b20
                  );
                  local6_1_m1bb481b9439b1b20 += arg3_m1bb481b9439b1b20;
               }
            }
         };
   }

   @OnlyIn(Dist.CLIENT)
   record TextAndWidth(FormattedCharSequence text, int width) {
   }
}
