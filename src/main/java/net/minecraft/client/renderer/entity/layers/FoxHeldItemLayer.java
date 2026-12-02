package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.FoxModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class FoxHeldItemLayer extends RenderLayer<FoxRenderState, FoxModel> {
   public void render(
      PoseStack arg0_m7297e9f69275c8d7,
      MultiBufferSource arg1_m7297e9f69275c8d7,
      int arg2_m7297e9f69275c8d7,
      FoxRenderState arg3_m7297e9f69275c8d7,
      float arg4_m7297e9f69275c8d7,
      float arg5_m7297e9f69275c8d7
   ) {
      ItemStackRenderState local7_1_m7297e9f69275c8d7 = arg3_m7297e9f69275c8d7.heldItem;
      if (!local7_1_m7297e9f69275c8d7.isEmpty()) {
         boolean local8_2_m7297e9f69275c8d7 = arg3_m7297e9f69275c8d7.isSleeping;
         boolean local9_3_m7297e9f69275c8d7 = arg3_m7297e9f69275c8d7.isBaby;
         arg0_m7297e9f69275c8d7.pushPose();
         arg0_m7297e9f69275c8d7.translate(this.getParentModel().head.x / 16.0F, this.getParentModel().head.y / 16.0F, this.getParentModel().head.z / 16.0F);
         if (local9_3_m7297e9f69275c8d7) {
            float local10_4_m7297e9f69275c8d7 = 0.75F;
            arg0_m7297e9f69275c8d7.scale(0.75F, 0.75F, 0.75F);
         }

         arg0_m7297e9f69275c8d7.mulPose(com.mojang.math.Axis.ZP.rotation(arg3_m7297e9f69275c8d7.headRollAngle));
         arg0_m7297e9f69275c8d7.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg4_m7297e9f69275c8d7));
         arg0_m7297e9f69275c8d7.mulPose(com.mojang.math.Axis.XP.rotationDegrees(arg5_m7297e9f69275c8d7));
         if (arg3_m7297e9f69275c8d7.isBaby) {
            if (local8_2_m7297e9f69275c8d7) {
               arg0_m7297e9f69275c8d7.translate(0.4F, 0.26F, 0.15F);
            } else {
               arg0_m7297e9f69275c8d7.translate(0.06F, 0.26F, -0.5F);
            }
         } else if (local8_2_m7297e9f69275c8d7) {
            arg0_m7297e9f69275c8d7.translate(0.46F, 0.26F, 0.22F);
         } else {
            arg0_m7297e9f69275c8d7.translate(0.06F, 0.27F, -0.5F);
         }

         arg0_m7297e9f69275c8d7.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90.0F));
         if (local8_2_m7297e9f69275c8d7) {
            arg0_m7297e9f69275c8d7.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90.0F));
         }

         local7_1_m7297e9f69275c8d7.render(arg0_m7297e9f69275c8d7, arg1_m7297e9f69275c8d7, arg2_m7297e9f69275c8d7, OverlayTexture.NO_OVERLAY);
         arg0_m7297e9f69275c8d7.popPose();
      }
   }

   public FoxHeldItemLayer(RenderLayerParent<FoxRenderState, FoxModel> arg0_m923be20c68cb9c19) {
      super(arg0_m923be20c68cb9c19);
   }
}
