package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.FrogRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FrogRenderer extends MobRenderer<Frog, FrogRenderState, FrogModel> {
   public FrogRenderer(EntityRendererProvider.Context arg0_m79a5b4bc6e0f2b34) {
      super(arg0_m79a5b4bc6e0f2b34, new FrogModel(arg0_m79a5b4bc6e0f2b34.bakeLayer(ModelLayers.FROG)), 0.3F);
   }

   public ResourceLocation getTextureLocation(FrogRenderState arg0_m9779ecec8356cc47) {
      return arg0_m9779ecec8356cc47.texture;
   }

   public void extractRenderState(Frog arg0_m16a17208c9319432, FrogRenderState arg1_m16a17208c9319432, float arg2_m16a17208c9319432) {
      super.extractRenderState(arg0_m16a17208c9319432, arg1_m16a17208c9319432, arg2_m16a17208c9319432);
      arg1_m16a17208c9319432.isSwimming = arg0_m16a17208c9319432.isInWaterOrBubble();
      arg1_m16a17208c9319432.jumpAnimationState.copyFrom(arg0_m16a17208c9319432.jumpAnimationState);
      arg1_m16a17208c9319432.croakAnimationState.copyFrom(arg0_m16a17208c9319432.croakAnimationState);
      arg1_m16a17208c9319432.tongueAnimationState.copyFrom(arg0_m16a17208c9319432.tongueAnimationState);
      arg1_m16a17208c9319432.swimIdleAnimationState.copyFrom(arg0_m16a17208c9319432.swimIdleAnimationState);
      arg1_m16a17208c9319432.texture = arg0_m16a17208c9319432.getVariant().value().texture();
   }

   public FrogRenderState createRenderState() {
      return new FrogRenderState();
   }
}
