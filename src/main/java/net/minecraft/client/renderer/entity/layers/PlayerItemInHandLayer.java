package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerItemInHandLayer<S extends PlayerRenderState, M extends EntityModel<S> & ArmedModel & HeadedModel> extends ItemInHandLayer<S, M> {
   private static final float X_ROT_MIN = (float) (-Math.PI / 6);
   private static final float X_ROT_MAX = (float) (Math.PI / 2);

   public PlayerItemInHandLayer(RenderLayerParent<S, M> arg0_m6e17980432afe0a2) {
      super(arg0_m6e17980432afe0a2);
   }

   protected void renderArmWithItem(
      S arg0_mb79b6b25c84e2680,
      ItemStackRenderState arg1_mb79b6b25c84e2680,
      HumanoidArm arg2_mb79b6b25c84e2680,
      PoseStack arg3_mb79b6b25c84e2680,
      MultiBufferSource arg4_mb79b6b25c84e2680,
      int arg5_mb79b6b25c84e2680
   ) {
      if (!arg1_mb79b6b25c84e2680.isEmpty()) {
         InteractionHand local7_3_mb79b6b25c84e2680 = arg2_mb79b6b25c84e2680 == arg0_mb79b6b25c84e2680.mainArm
            ? InteractionHand.MAIN_HAND
            : InteractionHand.OFF_HAND;
         if (arg0_mb79b6b25c84e2680.isUsingItem
            && arg0_mb79b6b25c84e2680.useItemHand == local7_3_mb79b6b25c84e2680
            && arg0_mb79b6b25c84e2680.attackTime < 1.0E-5F
            && !arg0_mb79b6b25c84e2680.heldOnHead.isEmpty()) {
            this.renderItemHeldToEye(
               arg0_mb79b6b25c84e2680.heldOnHead, arg2_mb79b6b25c84e2680, arg3_mb79b6b25c84e2680, arg4_mb79b6b25c84e2680, arg5_mb79b6b25c84e2680
            );
         } else {
            super.renderArmWithItem(
               arg0_mb79b6b25c84e2680, arg1_mb79b6b25c84e2680, arg2_mb79b6b25c84e2680, arg3_mb79b6b25c84e2680, arg4_mb79b6b25c84e2680, arg5_mb79b6b25c84e2680
            );
         }
      }
   }

   private void renderItemHeldToEye(
      ItemStackRenderState arg0_m48ed170b862292e9,
      HumanoidArm arg1_m48ed170b862292e9,
      PoseStack arg2_m48ed170b862292e9,
      MultiBufferSource arg3_m48ed170b862292e9,
      int arg4_m48ed170b862292e9
   ) {
      arg2_m48ed170b862292e9.pushPose();
      this.getParentModel().root().translateAndRotate(arg2_m48ed170b862292e9);
      ModelPart local6_1_m48ed170b862292e9 = this.getParentModel().getHead();
      float local7_2_m48ed170b862292e9 = local6_1_m48ed170b862292e9.xRot;
      local6_1_m48ed170b862292e9.xRot = Mth.clamp(local6_1_m48ed170b862292e9.xRot, (float) (-Math.PI / 6), (float) (Math.PI / 2));
      local6_1_m48ed170b862292e9.translateAndRotate(arg2_m48ed170b862292e9);
      local6_1_m48ed170b862292e9.xRot = local7_2_m48ed170b862292e9;
      CustomHeadLayer.translateToHead(arg2_m48ed170b862292e9, CustomHeadLayer.Transforms.DEFAULT);
      boolean local8_5_m48ed170b862292e9 = arg1_m48ed170b862292e9 == HumanoidArm.LEFT;
      arg2_m48ed170b862292e9.translate((local8_5_m48ed170b862292e9 ? -2.5F : 2.5F) / 16.0F, -0.0625F, 0.0F);
      arg0_m48ed170b862292e9.render(arg2_m48ed170b862292e9, arg3_m48ed170b862292e9, arg4_m48ed170b862292e9, OverlayTexture.NO_OVERLAY);
      arg2_m48ed170b862292e9.popPose();
   }
}
