package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ArrowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public abstract class ArrowRenderer<T extends AbstractArrow, S extends ArrowRenderState> extends EntityRenderer<T, S> {
   private final ArrowModel model;

   protected abstract ResourceLocation getTextureLocation(S var1);

   public void extractRenderState(T arg0_m8116b67e4184ef64, S arg1_m8116b67e4184ef64, float arg2_m8116b67e4184ef64) {
      super.extractRenderState(arg0_m8116b67e4184ef64, arg1_m8116b67e4184ef64, arg2_m8116b67e4184ef64);
      arg1_m8116b67e4184ef64.xRot = arg0_m8116b67e4184ef64.getXRot(arg2_m8116b67e4184ef64);
      arg1_m8116b67e4184ef64.yRot = arg0_m8116b67e4184ef64.getYRot(arg2_m8116b67e4184ef64);
      arg1_m8116b67e4184ef64.shake = arg0_m8116b67e4184ef64.shakeTime - arg2_m8116b67e4184ef64;
   }

   public void render(S arg0_mf2a2e57e0536d795, PoseStack arg1_mf2a2e57e0536d795, MultiBufferSource arg2_mf2a2e57e0536d795, int arg3_mf2a2e57e0536d795) {
      arg1_mf2a2e57e0536d795.pushPose();
      arg1_mf2a2e57e0536d795.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg0_mf2a2e57e0536d795.yRot - 90.0F));
      arg1_mf2a2e57e0536d795.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(arg0_mf2a2e57e0536d795.xRot));
      VertexConsumer local5_1_mf2a2e57e0536d795 = arg2_mf2a2e57e0536d795.getBuffer(RenderType.entityCutout(this.getTextureLocation(arg0_mf2a2e57e0536d795)));
      this.model.setupAnim(arg0_mf2a2e57e0536d795);
      this.model.renderToBuffer(arg1_mf2a2e57e0536d795, local5_1_mf2a2e57e0536d795, arg3_mf2a2e57e0536d795, OverlayTexture.NO_OVERLAY);
      arg1_mf2a2e57e0536d795.popPose();
      super.render(arg0_mf2a2e57e0536d795, arg1_mf2a2e57e0536d795, arg2_mf2a2e57e0536d795, arg3_mf2a2e57e0536d795);
   }

   public ArrowRenderer(EntityRendererProvider.Context arg0_m6b22193d8836f8a0) {
      super(arg0_m6b22193d8836f8a0);
      this.model = new ArrowModel(arg0_m6b22193d8836f8a0.bakeLayer(ModelLayers.ARROW));
   }
}
