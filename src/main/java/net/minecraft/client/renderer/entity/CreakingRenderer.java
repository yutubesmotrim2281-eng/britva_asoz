package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.CreakingModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.CreakingRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreakingRenderer<T extends Creaking> extends MobRenderer<T, CreakingRenderState, CreakingModel> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creaking/creaking.png");
   private static final ResourceLocation EYES_TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creaking/creaking_eyes.png");

   public CreakingRenderer(EntityRendererProvider.Context arg0_meafd30869663039d) {
      super(arg0_meafd30869663039d, new CreakingModel(arg0_meafd30869663039d.bakeLayer(ModelLayers.CREAKING)), 0.6F);
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this, EYES_TEXTURE_LOCATION, (arg0_m21ef7a98f0c7b3c0, arg1_m21ef7a98f0c7b3c0) -> 1.0F, CreakingModel::getHeadModelParts, RenderType::eyes, true
         )
      );
   }

   public CreakingRenderState createRenderState() {
      return new CreakingRenderState();
   }

   public ResourceLocation getTextureLocation(CreakingRenderState arg0_mf751de533876f12b) {
      return TEXTURE_LOCATION;
   }

   public void extractRenderState(T arg0_m509ad6698b778f8f, CreakingRenderState arg1_m509ad6698b778f8f, float arg2_m509ad6698b778f8f) {
      super.extractRenderState(arg0_m509ad6698b778f8f, arg1_m509ad6698b778f8f, arg2_m509ad6698b778f8f);
      arg1_m509ad6698b778f8f.attackAnimationState.copyFrom(arg0_m509ad6698b778f8f.attackAnimationState);
      arg1_m509ad6698b778f8f.invulnerabilityAnimationState.copyFrom(arg0_m509ad6698b778f8f.invulnerabilityAnimationState);
      arg1_m509ad6698b778f8f.deathAnimationState.copyFrom(arg0_m509ad6698b778f8f.deathAnimationState);
      if (arg0_m509ad6698b778f8f.isTearingDown()) {
         arg1_m509ad6698b778f8f.deathTime = 0.0F;
         arg1_m509ad6698b778f8f.hasRedOverlay = false;
         arg1_m509ad6698b778f8f.eyesGlowing = arg0_m509ad6698b778f8f.hasGlowingEyes();
      } else {
         arg1_m509ad6698b778f8f.eyesGlowing = arg0_m509ad6698b778f8f.isActive();
      }

      arg1_m509ad6698b778f8f.canMove = arg0_m509ad6698b778f8f.canMove();
   }
}
