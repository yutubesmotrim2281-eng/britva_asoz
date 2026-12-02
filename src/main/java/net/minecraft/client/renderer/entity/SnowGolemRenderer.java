package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SnowGolemHeadLayer;
import net.minecraft.client.renderer.entity.state.SnowGolemRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SnowGolemRenderer extends MobRenderer<SnowGolem, SnowGolemRenderState, SnowGolemModel> {
   private static final ResourceLocation SNOW_GOLEM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/snow_golem.png");

   public SnowGolemRenderState createRenderState() {
      return new SnowGolemRenderState();
   }

   public void extractRenderState(SnowGolem arg0_m67efe646b0d6cab7, SnowGolemRenderState arg1_m67efe646b0d6cab7, float arg2_m67efe646b0d6cab7) {
      super.extractRenderState(arg0_m67efe646b0d6cab7, arg1_m67efe646b0d6cab7, arg2_m67efe646b0d6cab7);
      arg1_m67efe646b0d6cab7.hasPumpkin = arg0_m67efe646b0d6cab7.hasPumpkin();
   }

   public SnowGolemRenderer(EntityRendererProvider.Context arg0_m67ce58cb8c8a6610) {
      super(arg0_m67ce58cb8c8a6610, new SnowGolemModel(arg0_m67ce58cb8c8a6610.bakeLayer(ModelLayers.SNOW_GOLEM)), 0.5F);
      this.addLayer(new SnowGolemHeadLayer(this, arg0_m67ce58cb8c8a6610.getBlockRenderDispatcher()));
   }

   public ResourceLocation getTextureLocation(SnowGolemRenderState arg0_m6fb52439006db9f0) {
      return SNOW_GOLEM_LOCATION;
   }
}
