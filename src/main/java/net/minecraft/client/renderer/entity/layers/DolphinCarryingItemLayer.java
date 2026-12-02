package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.DolphinModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.DolphinRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DolphinCarryingItemLayer extends RenderLayer<DolphinRenderState, DolphinModel> {
   public DolphinCarryingItemLayer(RenderLayerParent<DolphinRenderState, DolphinModel> arg0_m5b4fd2f44aea7fe7) {
      super(arg0_m5b4fd2f44aea7fe7);
   }

   public void render(
      PoseStack arg0_ma4462d50e74d7210,
      MultiBufferSource arg1_ma4462d50e74d7210,
      int arg2_ma4462d50e74d7210,
      DolphinRenderState arg3_ma4462d50e74d7210,
      float arg4_ma4462d50e74d7210,
      float arg5_ma4462d50e74d7210
   ) {
      ItemStackRenderState local7_1_ma4462d50e74d7210 = arg3_ma4462d50e74d7210.heldItem;
      if (!local7_1_ma4462d50e74d7210.isEmpty()) {
         arg0_ma4462d50e74d7210.pushPose();
         float local8_2_ma4462d50e74d7210 = 1.0F;
         float local9_3_ma4462d50e74d7210 = -1.0F;
         float local10_4_ma4462d50e74d7210 = Mth.abs(arg3_ma4462d50e74d7210.xRot) / 60.0F;
         if (arg3_ma4462d50e74d7210.xRot < 0.0F) {
            arg0_ma4462d50e74d7210.translate(0.0F, 1.0F - local10_4_ma4462d50e74d7210 * 0.5F, -1.0F + local10_4_ma4462d50e74d7210 * 0.5F);
         } else {
            arg0_ma4462d50e74d7210.translate(0.0F, 1.0F + local10_4_ma4462d50e74d7210 * 0.8F, -1.0F + local10_4_ma4462d50e74d7210 * 0.2F);
         }

         local7_1_ma4462d50e74d7210.render(arg0_ma4462d50e74d7210, arg1_ma4462d50e74d7210, arg2_ma4462d50e74d7210, OverlayTexture.NO_OVERLAY);
         arg0_ma4462d50e74d7210.popPose();
      }
   }
}
