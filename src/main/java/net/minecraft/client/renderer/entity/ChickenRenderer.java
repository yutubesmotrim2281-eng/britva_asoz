package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChickenRenderer extends AgeableMobRenderer<Chicken, ChickenRenderState, ChickenModel> {
   private static final ResourceLocation CHICKEN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/chicken.png");

   public void extractRenderState(Chicken arg0_m16478d684d6c8ad0, ChickenRenderState arg1_m16478d684d6c8ad0, float arg2_m16478d684d6c8ad0) {
      super.extractRenderState(arg0_m16478d684d6c8ad0, arg1_m16478d684d6c8ad0, arg2_m16478d684d6c8ad0);
      arg1_m16478d684d6c8ad0.flap = Mth.lerp(arg2_m16478d684d6c8ad0, arg0_m16478d684d6c8ad0.oFlap, arg0_m16478d684d6c8ad0.flap);
      arg1_m16478d684d6c8ad0.flapSpeed = Mth.lerp(arg2_m16478d684d6c8ad0, arg0_m16478d684d6c8ad0.oFlapSpeed, arg0_m16478d684d6c8ad0.flapSpeed);
   }

   public ResourceLocation getTextureLocation(ChickenRenderState arg0_mea94c569f1db1f64) {
      return CHICKEN_LOCATION;
   }

   public ChickenRenderState createRenderState() {
      return new ChickenRenderState();
   }

   public ChickenRenderer(EntityRendererProvider.Context arg0_m0d5aa406b0dd396c) {
      super(
         arg0_m0d5aa406b0dd396c,
         new ChickenModel(arg0_m0d5aa406b0dd396c.bakeLayer(ModelLayers.CHICKEN)),
         new ChickenModel(arg0_m0d5aa406b0dd396c.bakeLayer(ModelLayers.CHICKEN_BABY)),
         0.3F
      );
   }
}
