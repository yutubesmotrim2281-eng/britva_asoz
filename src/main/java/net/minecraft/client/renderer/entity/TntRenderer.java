package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class TntRenderer extends EntityRenderer<PrimedTnt, TntRenderState> {
   private final BlockRenderDispatcher blockRenderer;

   public void extractRenderState(PrimedTnt arg0_m417221ae78df011a, TntRenderState arg1_m417221ae78df011a, float arg2_m417221ae78df011a) {
      super.extractRenderState(arg0_m417221ae78df011a, arg1_m417221ae78df011a, arg2_m417221ae78df011a);
      arg1_m417221ae78df011a.fuseRemainingInTicks = arg0_m417221ae78df011a.getFuse() - arg2_m417221ae78df011a + 1.0F;
      arg1_m417221ae78df011a.blockState = arg0_m417221ae78df011a.getBlockState();
   }

   public void render(
      TntRenderState arg0_m64c9a4f64ef09309, PoseStack arg1_m64c9a4f64ef09309, MultiBufferSource arg2_m64c9a4f64ef09309, int arg3_m64c9a4f64ef09309
   ) {
      arg1_m64c9a4f64ef09309.pushPose();
      arg1_m64c9a4f64ef09309.translate(0.0F, 0.5F, 0.0F);
      float local5_1_m64c9a4f64ef09309 = arg0_m64c9a4f64ef09309.fuseRemainingInTicks;
      if (arg0_m64c9a4f64ef09309.fuseRemainingInTicks < 10.0F) {
         float local6_2_m64c9a4f64ef09309 = 1.0F - arg0_m64c9a4f64ef09309.fuseRemainingInTicks / 10.0F;
         local6_2_m64c9a4f64ef09309 = Mth.clamp(local6_2_m64c9a4f64ef09309, 0.0F, 1.0F);
         local6_2_m64c9a4f64ef09309 *= local6_2_m64c9a4f64ef09309;
         local6_2_m64c9a4f64ef09309 *= local6_2_m64c9a4f64ef09309;
         float local7_3_m64c9a4f64ef09309 = 1.0F + local6_2_m64c9a4f64ef09309 * 0.3F;
         arg1_m64c9a4f64ef09309.scale(local7_3_m64c9a4f64ef09309, local7_3_m64c9a4f64ef09309, local7_3_m64c9a4f64ef09309);
      }

      arg1_m64c9a4f64ef09309.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-90.0F));
      arg1_m64c9a4f64ef09309.translate(-0.5F, -0.5F, 0.5F);
      arg1_m64c9a4f64ef09309.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
      if (arg0_m64c9a4f64ef09309.blockState != null) {
         TntMinecartRenderer.renderWhiteSolidBlock(
            this.blockRenderer,
            arg0_m64c9a4f64ef09309.blockState,
            arg1_m64c9a4f64ef09309,
            arg2_m64c9a4f64ef09309,
            arg3_m64c9a4f64ef09309,
            (int)local5_1_m64c9a4f64ef09309 / 5 % 2 == 0
         );
      }

      arg1_m64c9a4f64ef09309.popPose();
      super.render(arg0_m64c9a4f64ef09309, arg1_m64c9a4f64ef09309, arg2_m64c9a4f64ef09309, arg3_m64c9a4f64ef09309);
   }

   public TntRenderState createRenderState() {
      return new TntRenderState();
   }

   public TntRenderer(EntityRendererProvider.Context arg0_mb20d5ac33a1328a7) {
      super(arg0_mb20d5ac33a1328a7);
      this.shadowRadius = 0.5F;
      this.blockRenderer = arg0_mb20d5ac33a1328a7.getBlockRenderDispatcher();
   }
}
