package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class IronGolemFlowerLayer extends RenderLayer<IronGolemRenderState, IronGolemModel> {
   private final BlockRenderDispatcher blockRenderer;

   public void render(
      PoseStack arg0_m00bc4747184ffe57,
      MultiBufferSource arg1_m00bc4747184ffe57,
      int arg2_m00bc4747184ffe57,
      IronGolemRenderState arg3_m00bc4747184ffe57,
      float arg4_m00bc4747184ffe57,
      float arg5_m00bc4747184ffe57
   ) {
      if (arg3_m00bc4747184ffe57.offerFlowerTick != 0) {
         arg0_m00bc4747184ffe57.pushPose();
         ModelPart local7_1_m00bc4747184ffe57 = this.getParentModel().getFlowerHoldingArm();
         local7_1_m00bc4747184ffe57.translateAndRotate(arg0_m00bc4747184ffe57);
         arg0_m00bc4747184ffe57.translate(-1.1875F, 1.0625F, -0.9375F);
         arg0_m00bc4747184ffe57.translate(0.5F, 0.5F, 0.5F);
         float local8_2_m00bc4747184ffe57 = 0.5F;
         arg0_m00bc4747184ffe57.scale(0.5F, 0.5F, 0.5F);
         arg0_m00bc4747184ffe57.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90.0F));
         arg0_m00bc4747184ffe57.translate(-0.5F, -0.5F, -0.5F);
         this.blockRenderer
            .renderSingleBlock(
               Blocks.POPPY.defaultBlockState(), arg0_m00bc4747184ffe57, arg1_m00bc4747184ffe57, arg2_m00bc4747184ffe57, OverlayTexture.NO_OVERLAY
            );
         arg0_m00bc4747184ffe57.popPose();
      }
   }

   public IronGolemFlowerLayer(RenderLayerParent<IronGolemRenderState, IronGolemModel> arg0_mf21185921950d5a8, BlockRenderDispatcher arg1_mf21185921950d5a8) {
      super(arg0_mf21185921950d5a8);
      this.blockRenderer = arg1_mf21185921950d5a8;
   }
}
