package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.LlamaSpitModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.state.LlamaSpitRenderState;

@OnlyIn(Dist.CLIENT)
public class LlamaSpitRenderer extends EntityRenderer<LlamaSpit, net.minecraft.client.renderer.entity.state.LlamaSpitRenderState> {
   private static final ResourceLocation LLAMA_SPIT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/llama/spit.png");
   private final LlamaSpitModel model;

   public net.minecraft.client.renderer.entity.state.LlamaSpitRenderState createRenderState() {
      return new net.minecraft.client.renderer.entity.state.LlamaSpitRenderState();
   }

   public LlamaSpitRenderer(EntityRendererProvider.Context arg0_m4b91a2cc1cef8d36) {
      super(arg0_m4b91a2cc1cef8d36);
      this.model = new LlamaSpitModel(arg0_m4b91a2cc1cef8d36.bakeLayer(ModelLayers.LLAMA_SPIT));
   }

   public void render(
      net.minecraft.client.renderer.entity.state.LlamaSpitRenderState arg0_m2601a9e1eb090553, PoseStack arg1_m2601a9e1eb090553, MultiBufferSource arg2_m2601a9e1eb090553, int arg3_m2601a9e1eb090553
   ) {
      arg1_m2601a9e1eb090553.pushPose();
      arg1_m2601a9e1eb090553.translate(0.0F, 0.15F, 0.0F);
      arg1_m2601a9e1eb090553.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg0_m2601a9e1eb090553.yRot - 90.0F));
      arg1_m2601a9e1eb090553.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(arg0_m2601a9e1eb090553.xRot));
      this.model.setupAnim(arg0_m2601a9e1eb090553);
      VertexConsumer local5_1_m2601a9e1eb090553 = arg2_m2601a9e1eb090553.getBuffer(this.model.renderType(LLAMA_SPIT_LOCATION));
      this.model.renderToBuffer(arg1_m2601a9e1eb090553, local5_1_m2601a9e1eb090553, arg3_m2601a9e1eb090553, OverlayTexture.NO_OVERLAY);
      arg1_m2601a9e1eb090553.popPose();
      super.render(arg0_m2601a9e1eb090553, arg1_m2601a9e1eb090553, arg2_m2601a9e1eb090553, arg3_m2601a9e1eb090553);
   }

   public void extractRenderState(LlamaSpit arg0_m8233fd65ab88b715, net.minecraft.client.renderer.entity.state.LlamaSpitRenderState arg1_m8233fd65ab88b715, float arg2_m8233fd65ab88b715) {
      super.extractRenderState(arg0_m8233fd65ab88b715, arg1_m8233fd65ab88b715, arg2_m8233fd65ab88b715);
      arg1_m8233fd65ab88b715.xRot = arg0_m8233fd65ab88b715.getXRot(arg2_m8233fd65ab88b715);
      arg1_m8233fd65ab88b715.yRot = arg0_m8233fd65ab88b715.getYRot(arg2_m8233fd65ab88b715);
   }
}
