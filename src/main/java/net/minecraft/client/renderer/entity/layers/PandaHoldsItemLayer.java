package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PandaHoldsItemLayer extends RenderLayer<PandaRenderState, PandaModel> {
   public void render(
      PoseStack arg0_md395abb10361e482,
      MultiBufferSource arg1_md395abb10361e482,
      int arg2_md395abb10361e482,
      PandaRenderState arg3_md395abb10361e482,
      float arg4_md395abb10361e482,
      float arg5_md395abb10361e482
   ) {
      ItemStackRenderState local7_1_md395abb10361e482 = arg3_md395abb10361e482.heldItem;
      if (!local7_1_md395abb10361e482.isEmpty() && arg3_md395abb10361e482.isSitting && !arg3_md395abb10361e482.isScared) {
         float local8_2_md395abb10361e482 = -0.6F;
         float local9_3_md395abb10361e482 = 1.4F;
         if (arg3_md395abb10361e482.isEating) {
            local8_2_md395abb10361e482 -= 0.2F * Mth.sin(arg3_md395abb10361e482.ageInTicks * 0.6F) + 0.2F;
            local9_3_md395abb10361e482 -= 0.09F * Mth.sin(arg3_md395abb10361e482.ageInTicks * 0.6F);
         }

         arg0_md395abb10361e482.pushPose();
         arg0_md395abb10361e482.translate(0.1F, local9_3_md395abb10361e482, local8_2_md395abb10361e482);
         local7_1_md395abb10361e482.render(arg0_md395abb10361e482, arg1_md395abb10361e482, arg2_md395abb10361e482, OverlayTexture.NO_OVERLAY);
         arg0_md395abb10361e482.popPose();
      }
   }

   public PandaHoldsItemLayer(RenderLayerParent<PandaRenderState, PandaModel> arg0_m8d58d8e7df6b7080) {
      super(arg0_m8d58d8e7df6b7080);
   }
}
