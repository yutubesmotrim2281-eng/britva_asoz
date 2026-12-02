package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.FireworkRocketRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class FireworkEntityRenderer extends EntityRenderer<FireworkRocketEntity, FireworkRocketRenderState> {
   private final ItemModelResolver itemModelResolver;

   public FireworkRocketRenderState createRenderState() {
      return new FireworkRocketRenderState();
   }

   public FireworkEntityRenderer(EntityRendererProvider.Context arg0_mdf3c85f1b71d72a7) {
      super(arg0_mdf3c85f1b71d72a7);
      this.itemModelResolver = arg0_mdf3c85f1b71d72a7.getItemModelResolver();
   }

   public void render(
      FireworkRocketRenderState arg0_m0120a68d9525bef1, PoseStack arg1_m0120a68d9525bef1, MultiBufferSource arg2_m0120a68d9525bef1, int arg3_m0120a68d9525bef1
   ) {
      arg1_m0120a68d9525bef1.pushPose();
      arg1_m0120a68d9525bef1.mulPose(this.entityRenderDispatcher.cameraOrientation());
      if (arg0_m0120a68d9525bef1.isShotAtAngle) {
         arg1_m0120a68d9525bef1.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));
         arg1_m0120a68d9525bef1.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
         arg1_m0120a68d9525bef1.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90.0F));
      }

      arg0_m0120a68d9525bef1.item.render(arg1_m0120a68d9525bef1, arg2_m0120a68d9525bef1, arg3_m0120a68d9525bef1, OverlayTexture.NO_OVERLAY);
      arg1_m0120a68d9525bef1.popPose();
      super.render(arg0_m0120a68d9525bef1, arg1_m0120a68d9525bef1, arg2_m0120a68d9525bef1, arg3_m0120a68d9525bef1);
   }

   public void extractRenderState(FireworkRocketEntity arg0_m2d3554e69ab7e833, FireworkRocketRenderState arg1_m2d3554e69ab7e833, float arg2_m2d3554e69ab7e833) {
      super.extractRenderState(arg0_m2d3554e69ab7e833, arg1_m2d3554e69ab7e833, arg2_m2d3554e69ab7e833);
      arg1_m2d3554e69ab7e833.isShotAtAngle = arg0_m2d3554e69ab7e833.isShotAtAngle();
      this.itemModelResolver
         .updateForNonLiving(arg1_m2d3554e69ab7e833.item, arg0_m2d3554e69ab7e833.getItem(), ItemDisplayContext.GROUND, arg0_m2d3554e69ab7e833);
   }
}
