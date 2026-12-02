package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.OcelotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.FelineRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OcelotRenderer extends AgeableMobRenderer<Ocelot, FelineRenderState, OcelotModel> {
   private static final ResourceLocation CAT_OCELOT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/cat/ocelot.png");

   public ResourceLocation getTextureLocation(FelineRenderState arg0_m7cd0089bc47e0c0d) {
      return CAT_OCELOT_LOCATION;
   }

   public void extractRenderState(Ocelot arg0_m27a87f6b4aa72f4c, FelineRenderState arg1_m27a87f6b4aa72f4c, float arg2_m27a87f6b4aa72f4c) {
      super.extractRenderState(arg0_m27a87f6b4aa72f4c, arg1_m27a87f6b4aa72f4c, arg2_m27a87f6b4aa72f4c);
      arg1_m27a87f6b4aa72f4c.isCrouching = arg0_m27a87f6b4aa72f4c.isCrouching();
      arg1_m27a87f6b4aa72f4c.isSprinting = arg0_m27a87f6b4aa72f4c.isSprinting();
   }

   public FelineRenderState createRenderState() {
      return new FelineRenderState();
   }

   public OcelotRenderer(EntityRendererProvider.Context arg0_m0da609d9b708f26e) {
      super(
         arg0_m0da609d9b708f26e,
         new OcelotModel(arg0_m0da609d9b708f26e.bakeLayer(ModelLayers.OCELOT)),
         new OcelotModel(arg0_m0da609d9b708f26e.bakeLayer(ModelLayers.OCELOT_BABY)),
         0.4F
      );
   }
}
