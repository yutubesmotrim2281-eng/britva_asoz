package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.LightningBoltRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class LightningBoltRenderer extends EntityRenderer<LightningBolt, LightningBoltRenderState> {
   public void render(
      LightningBoltRenderState arg0_mfdae27ff511dbd1b, PoseStack arg1_mfdae27ff511dbd1b, MultiBufferSource arg2_mfdae27ff511dbd1b, int arg3_mfdae27ff511dbd1b
   ) {
      float[] local5_1_mfdae27ff511dbd1b = new float[8];
      float[] local6_2_mfdae27ff511dbd1b = new float[8];
      float local7_3_mfdae27ff511dbd1b = 0.0F;
      float local8_4_mfdae27ff511dbd1b = 0.0F;
      RandomSource local9_5_mfdae27ff511dbd1b = RandomSource.create(arg0_mfdae27ff511dbd1b.seed);

      for (int local10_6_mfdae27ff511dbd1b = 7; local10_6_mfdae27ff511dbd1b >= 0; local10_6_mfdae27ff511dbd1b--) {
         local5_1_mfdae27ff511dbd1b[local10_6_mfdae27ff511dbd1b] = local7_3_mfdae27ff511dbd1b;
         local6_2_mfdae27ff511dbd1b[local10_6_mfdae27ff511dbd1b] = local8_4_mfdae27ff511dbd1b;
         local7_3_mfdae27ff511dbd1b += local9_5_mfdae27ff511dbd1b.nextInt(11) - 5;
         local8_4_mfdae27ff511dbd1b += local9_5_mfdae27ff511dbd1b.nextInt(11) - 5;
      }

      VertexConsumer local10_8_mfdae27ff511dbd1b = arg2_mfdae27ff511dbd1b.getBuffer(RenderType.lightning());
      Matrix4f local11_9_mfdae27ff511dbd1b = arg1_mfdae27ff511dbd1b.last().pose();

      for (int local12_10_mfdae27ff511dbd1b = 0; local12_10_mfdae27ff511dbd1b < 4; local12_10_mfdae27ff511dbd1b++) {
         RandomSource local13_11_mfdae27ff511dbd1b = RandomSource.create(arg0_mfdae27ff511dbd1b.seed);

         for (int local14_12_mfdae27ff511dbd1b = 0; local14_12_mfdae27ff511dbd1b < 3; local14_12_mfdae27ff511dbd1b++) {
            int local15_13_mfdae27ff511dbd1b = 7;
            int local16_14_mfdae27ff511dbd1b = 0;
            if (local14_12_mfdae27ff511dbd1b > 0) {
               local15_13_mfdae27ff511dbd1b = 7 - local14_12_mfdae27ff511dbd1b;
            }

            if (local14_12_mfdae27ff511dbd1b > 0) {
               local16_14_mfdae27ff511dbd1b = local15_13_mfdae27ff511dbd1b - 2;
            }

            float local17_17_mfdae27ff511dbd1b = local5_1_mfdae27ff511dbd1b[local15_13_mfdae27ff511dbd1b] - local7_3_mfdae27ff511dbd1b;
            float local18_18_mfdae27ff511dbd1b = local6_2_mfdae27ff511dbd1b[local15_13_mfdae27ff511dbd1b] - local8_4_mfdae27ff511dbd1b;

            for (int local19_19_mfdae27ff511dbd1b = local15_13_mfdae27ff511dbd1b;
               local19_19_mfdae27ff511dbd1b >= local16_14_mfdae27ff511dbd1b;
               local19_19_mfdae27ff511dbd1b--
            ) {
               float local20_20_mfdae27ff511dbd1b = local17_17_mfdae27ff511dbd1b;
               float local21_21_mfdae27ff511dbd1b = local18_18_mfdae27ff511dbd1b;
               if (local14_12_mfdae27ff511dbd1b == 0) {
                  local17_17_mfdae27ff511dbd1b += local13_11_mfdae27ff511dbd1b.nextInt(11) - 5;
                  local18_18_mfdae27ff511dbd1b += local13_11_mfdae27ff511dbd1b.nextInt(11) - 5;
               } else {
                  local17_17_mfdae27ff511dbd1b += local13_11_mfdae27ff511dbd1b.nextInt(31) - 15;
                  local18_18_mfdae27ff511dbd1b += local13_11_mfdae27ff511dbd1b.nextInt(31) - 15;
               }

               float local22_24_mfdae27ff511dbd1b = 0.5F;
               float local23_25_mfdae27ff511dbd1b = 0.45F;
               float local24_26_mfdae27ff511dbd1b = 0.45F;
               float local25_27_mfdae27ff511dbd1b = 0.5F;
               float local26_28_mfdae27ff511dbd1b = 0.1F + local12_10_mfdae27ff511dbd1b * 0.2F;
               if (local14_12_mfdae27ff511dbd1b == 0) {
                  local26_28_mfdae27ff511dbd1b *= local19_19_mfdae27ff511dbd1b * 0.1F + 1.0F;
               }

               float local27_30_mfdae27ff511dbd1b = 0.1F + local12_10_mfdae27ff511dbd1b * 0.2F;
               if (local14_12_mfdae27ff511dbd1b == 0) {
                  local27_30_mfdae27ff511dbd1b *= (local19_19_mfdae27ff511dbd1b - 1.0F) * 0.1F + 1.0F;
               }

               quad(
                  local11_9_mfdae27ff511dbd1b,
                  local10_8_mfdae27ff511dbd1b,
                  local17_17_mfdae27ff511dbd1b,
                  local18_18_mfdae27ff511dbd1b,
                  local19_19_mfdae27ff511dbd1b,
                  local20_20_mfdae27ff511dbd1b,
                  local21_21_mfdae27ff511dbd1b,
                  0.45F,
                  0.45F,
                  0.5F,
                  local26_28_mfdae27ff511dbd1b,
                  local27_30_mfdae27ff511dbd1b,
                  false,
                  false,
                  true,
                  false
               );
               quad(
                  local11_9_mfdae27ff511dbd1b,
                  local10_8_mfdae27ff511dbd1b,
                  local17_17_mfdae27ff511dbd1b,
                  local18_18_mfdae27ff511dbd1b,
                  local19_19_mfdae27ff511dbd1b,
                  local20_20_mfdae27ff511dbd1b,
                  local21_21_mfdae27ff511dbd1b,
                  0.45F,
                  0.45F,
                  0.5F,
                  local26_28_mfdae27ff511dbd1b,
                  local27_30_mfdae27ff511dbd1b,
                  true,
                  false,
                  true,
                  true
               );
               quad(
                  local11_9_mfdae27ff511dbd1b,
                  local10_8_mfdae27ff511dbd1b,
                  local17_17_mfdae27ff511dbd1b,
                  local18_18_mfdae27ff511dbd1b,
                  local19_19_mfdae27ff511dbd1b,
                  local20_20_mfdae27ff511dbd1b,
                  local21_21_mfdae27ff511dbd1b,
                  0.45F,
                  0.45F,
                  0.5F,
                  local26_28_mfdae27ff511dbd1b,
                  local27_30_mfdae27ff511dbd1b,
                  true,
                  true,
                  false,
                  true
               );
               quad(
                  local11_9_mfdae27ff511dbd1b,
                  local10_8_mfdae27ff511dbd1b,
                  local17_17_mfdae27ff511dbd1b,
                  local18_18_mfdae27ff511dbd1b,
                  local19_19_mfdae27ff511dbd1b,
                  local20_20_mfdae27ff511dbd1b,
                  local21_21_mfdae27ff511dbd1b,
                  0.45F,
                  0.45F,
                  0.5F,
                  local26_28_mfdae27ff511dbd1b,
                  local27_30_mfdae27ff511dbd1b,
                  false,
                  true,
                  false,
                  false
               );
            }
         }
      }
   }

   public void extractRenderState(LightningBolt arg0_m2871840ceca5f392, LightningBoltRenderState arg1_m2871840ceca5f392, float arg2_m2871840ceca5f392) {
      super.extractRenderState(arg0_m2871840ceca5f392, arg1_m2871840ceca5f392, arg2_m2871840ceca5f392);
      arg1_m2871840ceca5f392.seed = arg0_m2871840ceca5f392.seed;
   }

   public LightningBoltRenderState createRenderState() {
      return new LightningBoltRenderState();
   }

   private static void quad(
      Matrix4f arg0_m7c326b54707a81df,
      VertexConsumer arg1_m7c326b54707a81df,
      float arg2_m7c326b54707a81df,
      float arg3_m7c326b54707a81df,
      int arg4_m7c326b54707a81df,
      float arg5_m7c326b54707a81df,
      float arg6_m7c326b54707a81df,
      float arg7_m7c326b54707a81df,
      float arg8_m7c326b54707a81df,
      float arg9_m7c326b54707a81df,
      float arg10_m7c326b54707a81df,
      float arg11_m7c326b54707a81df,
      boolean arg12_m7c326b54707a81df,
      boolean arg13_m7c326b54707a81df,
      boolean arg14_m7c326b54707a81df,
      boolean arg15_m7c326b54707a81df
   ) {
      arg1_m7c326b54707a81df.addVertex(
            arg0_m7c326b54707a81df,
            arg2_m7c326b54707a81df + (arg12_m7c326b54707a81df ? arg11_m7c326b54707a81df : -arg11_m7c326b54707a81df),
            arg4_m7c326b54707a81df * 16,
            arg3_m7c326b54707a81df + (arg13_m7c326b54707a81df ? arg11_m7c326b54707a81df : -arg11_m7c326b54707a81df)
         )
         .setColor(arg7_m7c326b54707a81df, arg8_m7c326b54707a81df, arg9_m7c326b54707a81df, 0.3F);
      arg1_m7c326b54707a81df.addVertex(
            arg0_m7c326b54707a81df,
            arg5_m7c326b54707a81df + (arg12_m7c326b54707a81df ? arg10_m7c326b54707a81df : -arg10_m7c326b54707a81df),
            (arg4_m7c326b54707a81df + 1) * 16,
            arg6_m7c326b54707a81df + (arg13_m7c326b54707a81df ? arg10_m7c326b54707a81df : -arg10_m7c326b54707a81df)
         )
         .setColor(arg7_m7c326b54707a81df, arg8_m7c326b54707a81df, arg9_m7c326b54707a81df, 0.3F);
      arg1_m7c326b54707a81df.addVertex(
            arg0_m7c326b54707a81df,
            arg5_m7c326b54707a81df + (arg14_m7c326b54707a81df ? arg10_m7c326b54707a81df : -arg10_m7c326b54707a81df),
            (arg4_m7c326b54707a81df + 1) * 16,
            arg6_m7c326b54707a81df + (arg15_m7c326b54707a81df ? arg10_m7c326b54707a81df : -arg10_m7c326b54707a81df)
         )
         .setColor(arg7_m7c326b54707a81df, arg8_m7c326b54707a81df, arg9_m7c326b54707a81df, 0.3F);
      arg1_m7c326b54707a81df.addVertex(
            arg0_m7c326b54707a81df,
            arg2_m7c326b54707a81df + (arg14_m7c326b54707a81df ? arg11_m7c326b54707a81df : -arg11_m7c326b54707a81df),
            arg4_m7c326b54707a81df * 16,
            arg3_m7c326b54707a81df + (arg15_m7c326b54707a81df ? arg11_m7c326b54707a81df : -arg11_m7c326b54707a81df)
         )
         .setColor(arg7_m7c326b54707a81df, arg8_m7c326b54707a81df, arg9_m7c326b54707a81df, 0.3F);
   }

   public LightningBoltRenderer(EntityRendererProvider.Context arg0_mb0e6aeb369f7efcf) {
      super(arg0_mb0e6aeb369f7efcf);
   }

   protected boolean affectedByCulling(LightningBolt arg0_me7282dba8a62eccb) {
      return false;
   }
}
