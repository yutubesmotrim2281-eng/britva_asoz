package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class ItemInHandLayer<S extends ArmedEntityRenderState, M extends EntityModel<S> & ArmedModel> extends RenderLayer<S, M> {
   protected void renderArmWithItem(
      S arg0_m0bb8b741d2c63f0e,
      ItemStackRenderState arg1_m0bb8b741d2c63f0e,
      HumanoidArm arg2_m0bb8b741d2c63f0e,
      PoseStack arg3_m0bb8b741d2c63f0e,
      MultiBufferSource arg4_m0bb8b741d2c63f0e,
      int arg5_m0bb8b741d2c63f0e
   ) {
      if (!arg1_m0bb8b741d2c63f0e.isEmpty()) {
         arg3_m0bb8b741d2c63f0e.pushPose();
         this.getParentModel().translateToHand(arg2_m0bb8b741d2c63f0e, arg3_m0bb8b741d2c63f0e);
         arg3_m0bb8b741d2c63f0e.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90.0F));
         arg3_m0bb8b741d2c63f0e.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
         boolean local7_3_m0bb8b741d2c63f0e = arg2_m0bb8b741d2c63f0e == HumanoidArm.LEFT;
         arg3_m0bb8b741d2c63f0e.translate((local7_3_m0bb8b741d2c63f0e ? -1 : 1) / 16.0F, 0.125F, -0.625F);
         arg1_m0bb8b741d2c63f0e.render(arg3_m0bb8b741d2c63f0e, arg4_m0bb8b741d2c63f0e, arg5_m0bb8b741d2c63f0e, OverlayTexture.NO_OVERLAY);
         arg3_m0bb8b741d2c63f0e.popPose();
      }
   }

   public ItemInHandLayer(RenderLayerParent<S, M> arg0_me910f2fefa4cd6f3) {
      super(arg0_me910f2fefa4cd6f3);
   }

   public void render(
      PoseStack arg0_m9950a013654f6936,
      MultiBufferSource arg1_m9950a013654f6936,
      int arg2_m9950a013654f6936,
      S arg3_m9950a013654f6936,
      float arg4_m9950a013654f6936,
      float arg5_m9950a013654f6936
   ) {
      this.renderArmWithItem(
         arg3_m9950a013654f6936,
         arg3_m9950a013654f6936.rightHandItem,
         HumanoidArm.RIGHT,
         arg0_m9950a013654f6936,
         arg1_m9950a013654f6936,
         arg2_m9950a013654f6936
      );
      this.renderArmWithItem(
         arg3_m9950a013654f6936, arg3_m9950a013654f6936.leftHandItem, HumanoidArm.LEFT, arg0_m9950a013654f6936, arg1_m9950a013654f6936, arg2_m9950a013654f6936
      );
   }
}
