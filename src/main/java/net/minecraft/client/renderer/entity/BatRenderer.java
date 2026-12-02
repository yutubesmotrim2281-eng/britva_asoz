package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.BatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BatRenderer extends MobRenderer<Bat, BatRenderState, BatModel> {
   private static final ResourceLocation BAT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/bat.png");

   public BatRenderState createRenderState() {
      return new BatRenderState();
   }

   public ResourceLocation getTextureLocation(BatRenderState arg0_m2dd440efbb307009) {
      return BAT_LOCATION;
   }

   public void extractRenderState(Bat arg0_m86324ef88fd04964, BatRenderState arg1_m86324ef88fd04964, float arg2_m86324ef88fd04964) {
      super.extractRenderState(arg0_m86324ef88fd04964, arg1_m86324ef88fd04964, arg2_m86324ef88fd04964);
      arg1_m86324ef88fd04964.isResting = arg0_m86324ef88fd04964.isResting();
      arg1_m86324ef88fd04964.flyAnimationState.copyFrom(arg0_m86324ef88fd04964.flyAnimationState);
      arg1_m86324ef88fd04964.restAnimationState.copyFrom(arg0_m86324ef88fd04964.restAnimationState);
   }

   public BatRenderer(EntityRendererProvider.Context arg0_m15b611db848a53cc) {
      super(arg0_m15b611db848a53cc, new BatModel(arg0_m15b611db848a53cc.bakeLayer(ModelLayers.BAT)), 0.25F);
   }
}
