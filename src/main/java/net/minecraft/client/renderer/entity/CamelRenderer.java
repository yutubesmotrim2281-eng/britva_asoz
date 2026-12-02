package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.CamelModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.CamelRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CamelRenderer extends AgeableMobRenderer<Camel, CamelRenderState, CamelModel> {
   private static final ResourceLocation CAMEL_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/camel/camel.png");

   public CamelRenderState createRenderState() {
      return new CamelRenderState();
   }

   public ResourceLocation getTextureLocation(CamelRenderState arg0_mabe1c485e3a39873) {
      return CAMEL_LOCATION;
   }

   public void extractRenderState(Camel arg0_m4c60b8046b64f89d, CamelRenderState arg1_m4c60b8046b64f89d, float arg2_m4c60b8046b64f89d) {
      super.extractRenderState(arg0_m4c60b8046b64f89d, arg1_m4c60b8046b64f89d, arg2_m4c60b8046b64f89d);
      arg1_m4c60b8046b64f89d.isSaddled = arg0_m4c60b8046b64f89d.isSaddled();
      arg1_m4c60b8046b64f89d.isRidden = arg0_m4c60b8046b64f89d.isVehicle();
      arg1_m4c60b8046b64f89d.jumpCooldown = Math.max(arg0_m4c60b8046b64f89d.getJumpCooldown() - arg2_m4c60b8046b64f89d, 0.0F);
      arg1_m4c60b8046b64f89d.sitAnimationState.copyFrom(arg0_m4c60b8046b64f89d.sitAnimationState);
      arg1_m4c60b8046b64f89d.sitPoseAnimationState.copyFrom(arg0_m4c60b8046b64f89d.sitPoseAnimationState);
      arg1_m4c60b8046b64f89d.sitUpAnimationState.copyFrom(arg0_m4c60b8046b64f89d.sitUpAnimationState);
      arg1_m4c60b8046b64f89d.idleAnimationState.copyFrom(arg0_m4c60b8046b64f89d.idleAnimationState);
      arg1_m4c60b8046b64f89d.dashAnimationState.copyFrom(arg0_m4c60b8046b64f89d.dashAnimationState);
   }

   public CamelRenderer(EntityRendererProvider.Context arg0_mb9a21220dea63225) {
      super(
         arg0_mb9a21220dea63225,
         new CamelModel(arg0_mb9a21220dea63225.bakeLayer(ModelLayers.CAMEL)),
         new CamelModel(arg0_mb9a21220dea63225.bakeLayer(ModelLayers.CAMEL_BABY)),
         0.7F
      );
   }
}
