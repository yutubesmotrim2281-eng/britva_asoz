package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.BoggedModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SkeletonClothingLayer;
import net.minecraft.client.renderer.entity.state.BoggedRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BoggedRenderer extends AbstractSkeletonRenderer<Bogged, BoggedRenderState> {
   private static final ResourceLocation BOGGED_SKELETON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/bogged.png");
   private static final ResourceLocation BOGGED_OUTER_LAYER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/bogged_overlay.png");

   public void extractRenderState(Bogged arg0_m4bf45acd7fdc2fe0, BoggedRenderState arg1_m4bf45acd7fdc2fe0, float arg2_m4bf45acd7fdc2fe0) {
      super.extractRenderState(arg0_m4bf45acd7fdc2fe0, arg1_m4bf45acd7fdc2fe0, arg2_m4bf45acd7fdc2fe0);
      arg1_m4bf45acd7fdc2fe0.isSheared = arg0_m4bf45acd7fdc2fe0.isSheared();
   }

   public BoggedRenderState createRenderState() {
      return new BoggedRenderState();
   }

   public ResourceLocation getTextureLocation(BoggedRenderState arg0_m805edd4a86c5f25d) {
      return BOGGED_SKELETON_LOCATION;
   }

   public BoggedRenderer(EntityRendererProvider.Context arg0_m52df2a08c8c9f5b1) {
      super(
         arg0_m52df2a08c8c9f5b1,
         ModelLayers.BOGGED_INNER_ARMOR,
         ModelLayers.BOGGED_OUTER_ARMOR,
         new BoggedModel(arg0_m52df2a08c8c9f5b1.bakeLayer(ModelLayers.BOGGED))
      );
      this.addLayer(new SkeletonClothingLayer<>(this, arg0_m52df2a08c8c9f5b1.getModelSet(), ModelLayers.BOGGED_OUTER_LAYER, BOGGED_OUTER_LAYER_LOCATION));
   }
}
