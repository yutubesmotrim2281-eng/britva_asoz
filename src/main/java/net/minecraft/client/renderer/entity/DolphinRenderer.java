package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.DolphinModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.DolphinCarryingItemLayer;
import net.minecraft.client.renderer.entity.state.DolphinRenderState;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DolphinRenderer extends AgeableMobRenderer<Dolphin, DolphinRenderState, DolphinModel> {
   private static final ResourceLocation DOLPHIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/dolphin.png");

   public ResourceLocation getTextureLocation(DolphinRenderState arg0_m23e6e944bfa95214) {
      return DOLPHIN_LOCATION;
   }

   public DolphinRenderer(EntityRendererProvider.Context arg0_md15e0bf6b9e1200e) {
      super(
         arg0_md15e0bf6b9e1200e,
         new DolphinModel(arg0_md15e0bf6b9e1200e.bakeLayer(ModelLayers.DOLPHIN)),
         new DolphinModel(arg0_md15e0bf6b9e1200e.bakeLayer(ModelLayers.DOLPHIN_BABY)),
         0.7F
      );
      this.addLayer(new DolphinCarryingItemLayer(this));
   }

   public void extractRenderState(Dolphin arg0_m0b8c8d0ce603d431, DolphinRenderState arg1_m0b8c8d0ce603d431, float arg2_m0b8c8d0ce603d431) {
      super.extractRenderState(arg0_m0b8c8d0ce603d431, arg1_m0b8c8d0ce603d431, arg2_m0b8c8d0ce603d431);
      HoldingEntityRenderState.extractHoldingEntityRenderState(arg0_m0b8c8d0ce603d431, arg1_m0b8c8d0ce603d431, this.itemModelResolver);
      arg1_m0b8c8d0ce603d431.isMoving = arg0_m0b8c8d0ce603d431.getDeltaMovement().horizontalDistanceSqr() > 1.0E-7;
   }

   public DolphinRenderState createRenderState() {
      return new DolphinRenderState();
   }
}
