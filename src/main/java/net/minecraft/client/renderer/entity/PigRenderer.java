package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SaddleLayer;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Pig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PigRenderer extends AgeableMobRenderer<Pig, PigRenderState, PigModel> {
   private static final ResourceLocation PIG_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/pig/pig.png");

   public PigRenderer(EntityRendererProvider.Context arg0_m3dd8da86a2e5a0be) {
      super(
         arg0_m3dd8da86a2e5a0be,
         new PigModel(arg0_m3dd8da86a2e5a0be.bakeLayer(ModelLayers.PIG)),
         new PigModel(arg0_m3dd8da86a2e5a0be.bakeLayer(ModelLayers.PIG_BABY)),
         0.7F
      );
      this.addLayer(
         new SaddleLayer<>(
            this,
            new PigModel(arg0_m3dd8da86a2e5a0be.bakeLayer(ModelLayers.PIG_SADDLE)),
            new PigModel(arg0_m3dd8da86a2e5a0be.bakeLayer(ModelLayers.PIG_BABY_SADDLE)),
            ResourceLocation.withDefaultNamespace("textures/entity/pig/pig_saddle.png")
         )
      );
   }

   public ResourceLocation getTextureLocation(PigRenderState arg0_m19a6cb4b3b7a002c) {
      return PIG_LOCATION;
   }

   public PigRenderState createRenderState() {
      return new PigRenderState();
   }

   public void extractRenderState(Pig arg0_mbba27ba1c481f48c, PigRenderState arg1_mbba27ba1c481f48c, float arg2_mbba27ba1c481f48c) {
      super.extractRenderState(arg0_mbba27ba1c481f48c, arg1_mbba27ba1c481f48c, arg2_mbba27ba1c481f48c);
      arg1_mbba27ba1c481f48c.isSaddled = arg0_mbba27ba1c481f48c.isSaddled();
   }
}
