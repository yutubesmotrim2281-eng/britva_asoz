package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerLikeModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class CrossedArmsItemLayer<S extends HoldingEntityRenderState, M extends EntityModel<S> & VillagerLikeModel> extends RenderLayer<S, M> {
   public void render(
      PoseStack arg0_m65b5f0abb06fb53a,
      MultiBufferSource arg1_m65b5f0abb06fb53a,
      int arg2_m65b5f0abb06fb53a,
      S arg3_m65b5f0abb06fb53a,
      float arg4_m65b5f0abb06fb53a,
      float arg5_m65b5f0abb06fb53a
   ) {
      ItemStackRenderState local7_1_m65b5f0abb06fb53a = arg3_m65b5f0abb06fb53a.heldItem;
      if (!local7_1_m65b5f0abb06fb53a.isEmpty()) {
         arg0_m65b5f0abb06fb53a.pushPose();
         this.applyTranslation(arg3_m65b5f0abb06fb53a, arg0_m65b5f0abb06fb53a);
         local7_1_m65b5f0abb06fb53a.render(arg0_m65b5f0abb06fb53a, arg1_m65b5f0abb06fb53a, arg2_m65b5f0abb06fb53a, OverlayTexture.NO_OVERLAY);
         arg0_m65b5f0abb06fb53a.popPose();
      }
   }

   protected void applyTranslation(S arg0_mc66c78840f162596, PoseStack arg1_mc66c78840f162596) {
      this.getParentModel().translateToArms(arg1_mc66c78840f162596);
      arg1_mc66c78840f162596.mulPose(com.mojang.math.Axis.XP.rotation(0.75F));
      arg1_mc66c78840f162596.scale(1.07F, 1.07F, 1.07F);
      arg1_mc66c78840f162596.translate(0.0F, 0.13F, -0.34F);
      arg1_mc66c78840f162596.mulPose(com.mojang.math.Axis.XP.rotation((float) Math.PI));
   }

   public CrossedArmsItemLayer(RenderLayerParent<S, M> arg0_m9518dce2d3fa32b2) {
      super(arg0_m9518dce2d3fa32b2);
   }
}
