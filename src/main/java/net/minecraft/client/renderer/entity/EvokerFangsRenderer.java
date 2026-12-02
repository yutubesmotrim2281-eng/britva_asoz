package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EvokerFangsModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.EvokerFangsRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class EvokerFangsRenderer extends EntityRenderer<EvokerFangs, EvokerFangsRenderState> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/illager/evoker_fangs.png");
   private final EvokerFangsModel model;

   public EvokerFangsRenderer(EntityRendererProvider.Context arg0_m794ad7fbaa9cfeb0) {
      super(arg0_m794ad7fbaa9cfeb0);
      this.model = new EvokerFangsModel(arg0_m794ad7fbaa9cfeb0.bakeLayer(ModelLayers.EVOKER_FANGS));
   }

   public void render(
      EvokerFangsRenderState arg0_ma8f23c76d6fd4e70, PoseStack arg1_ma8f23c76d6fd4e70, MultiBufferSource arg2_ma8f23c76d6fd4e70, int arg3_ma8f23c76d6fd4e70
   ) {
      float local5_1_ma8f23c76d6fd4e70 = arg0_ma8f23c76d6fd4e70.biteProgress;
      if (local5_1_ma8f23c76d6fd4e70 != 0.0F) {
         arg1_ma8f23c76d6fd4e70.pushPose();
         arg1_ma8f23c76d6fd4e70.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F - arg0_ma8f23c76d6fd4e70.yRot));
         arg1_ma8f23c76d6fd4e70.scale(-1.0F, -1.0F, 1.0F);
         arg1_ma8f23c76d6fd4e70.translate(0.0F, -1.501F, 0.0F);
         this.model.setupAnim(arg0_ma8f23c76d6fd4e70);
         VertexConsumer local6_2_ma8f23c76d6fd4e70 = arg2_ma8f23c76d6fd4e70.getBuffer(this.model.renderType(TEXTURE_LOCATION));
         this.model.renderToBuffer(arg1_ma8f23c76d6fd4e70, local6_2_ma8f23c76d6fd4e70, arg3_ma8f23c76d6fd4e70, OverlayTexture.NO_OVERLAY);
         arg1_ma8f23c76d6fd4e70.popPose();
         super.render(arg0_ma8f23c76d6fd4e70, arg1_ma8f23c76d6fd4e70, arg2_ma8f23c76d6fd4e70, arg3_ma8f23c76d6fd4e70);
      }
   }

   public void extractRenderState(EvokerFangs arg0_m9d13f97c62425eca, EvokerFangsRenderState arg1_m9d13f97c62425eca, float arg2_m9d13f97c62425eca) {
      super.extractRenderState(arg0_m9d13f97c62425eca, arg1_m9d13f97c62425eca, arg2_m9d13f97c62425eca);
      arg1_m9d13f97c62425eca.yRot = arg0_m9d13f97c62425eca.getYRot();
      arg1_m9d13f97c62425eca.biteProgress = arg0_m9d13f97c62425eca.getAnimationProgress(arg2_m9d13f97c62425eca);
   }

   public EvokerFangsRenderState createRenderState() {
      return new EvokerFangsRenderState();
   }
}
