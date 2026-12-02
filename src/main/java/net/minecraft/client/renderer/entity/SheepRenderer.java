package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SheepRenderer extends AgeableMobRenderer<Sheep, SheepRenderState, SheepModel> {
   private static final ResourceLocation SHEEP_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep.png");

   public void extractRenderState(Sheep arg0_maee1f7ab711ea21d, SheepRenderState arg1_maee1f7ab711ea21d, float arg2_maee1f7ab711ea21d) {
      super.extractRenderState(arg0_maee1f7ab711ea21d, arg1_maee1f7ab711ea21d, arg2_maee1f7ab711ea21d);
      arg1_maee1f7ab711ea21d.headEatAngleScale = arg0_maee1f7ab711ea21d.getHeadEatAngleScale(arg2_maee1f7ab711ea21d);
      arg1_maee1f7ab711ea21d.headEatPositionScale = arg0_maee1f7ab711ea21d.getHeadEatPositionScale(arg2_maee1f7ab711ea21d);
      arg1_maee1f7ab711ea21d.isSheared = arg0_maee1f7ab711ea21d.isSheared();
      arg1_maee1f7ab711ea21d.woolColor = arg0_maee1f7ab711ea21d.getColor();
      arg1_maee1f7ab711ea21d.id = arg0_maee1f7ab711ea21d.getId();
   }

   public SheepRenderState createRenderState() {
      return new SheepRenderState();
   }

   public SheepRenderer(EntityRendererProvider.Context arg0_m34a50a68fa9de884) {
      super(
         arg0_m34a50a68fa9de884,
         new SheepModel(arg0_m34a50a68fa9de884.bakeLayer(ModelLayers.SHEEP)),
         new SheepModel(arg0_m34a50a68fa9de884.bakeLayer(ModelLayers.SHEEP_BABY)),
         0.7F
      );
      this.addLayer(new SheepWoolLayer(this, arg0_m34a50a68fa9de884.getModelSet()));
   }

   public ResourceLocation getTextureLocation(SheepRenderState arg0_ma79598fe2c6a1176) {
      return SHEEP_LOCATION;
   }
}
