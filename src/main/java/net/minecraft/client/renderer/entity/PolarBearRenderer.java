package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.PolarBearModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PolarBearRenderer extends AgeableMobRenderer<PolarBear, PolarBearRenderState, PolarBearModel> {
   private static final ResourceLocation BEAR_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/bear/polarbear.png");

   public PolarBearRenderState createRenderState() {
      return new PolarBearRenderState();
   }

   public ResourceLocation getTextureLocation(PolarBearRenderState arg0_m0a2313922e43b72e) {
      return BEAR_LOCATION;
   }

   public void extractRenderState(PolarBear arg0_maa6a1108aa45182e, PolarBearRenderState arg1_maa6a1108aa45182e, float arg2_maa6a1108aa45182e) {
      super.extractRenderState(arg0_maa6a1108aa45182e, arg1_maa6a1108aa45182e, arg2_maa6a1108aa45182e);
      arg1_maa6a1108aa45182e.standScale = arg0_maa6a1108aa45182e.getStandingAnimationScale(arg2_maa6a1108aa45182e);
   }

   public PolarBearRenderer(EntityRendererProvider.Context arg0_m6a4e77c531ede883) {
      super(
         arg0_m6a4e77c531ede883,
         new PolarBearModel(arg0_m6a4e77c531ede883.bakeLayer(ModelLayers.POLAR_BEAR)),
         new PolarBearModel(arg0_m6a4e77c531ede883.bakeLayer(ModelLayers.POLAR_BEAR_BABY)),
         0.9F
      );
   }
}
