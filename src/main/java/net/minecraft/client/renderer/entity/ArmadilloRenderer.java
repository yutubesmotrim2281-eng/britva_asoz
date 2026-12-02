package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ArmadilloModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.ArmadilloRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ArmadilloRenderer extends AgeableMobRenderer<Armadillo, ArmadilloRenderState, ArmadilloModel> {
   private static final ResourceLocation ARMADILLO_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/armadillo.png");

   public ArmadilloRenderer(EntityRendererProvider.Context arg0_m5a2a80f7d6ebff01) {
      super(
         arg0_m5a2a80f7d6ebff01,
         new ArmadilloModel(arg0_m5a2a80f7d6ebff01.bakeLayer(ModelLayers.ARMADILLO)),
         new ArmadilloModel(arg0_m5a2a80f7d6ebff01.bakeLayer(ModelLayers.ARMADILLO_BABY)),
         0.4F
      );
   }

   public ArmadilloRenderState createRenderState() {
      return new ArmadilloRenderState();
   }

   public ResourceLocation getTextureLocation(ArmadilloRenderState arg0_m0afd90031b9049d9) {
      return ARMADILLO_LOCATION;
   }

   public void extractRenderState(Armadillo arg0_m4b573790942be2ff, ArmadilloRenderState arg1_m4b573790942be2ff, float arg2_m4b573790942be2ff) {
      super.extractRenderState(arg0_m4b573790942be2ff, arg1_m4b573790942be2ff, arg2_m4b573790942be2ff);
      arg1_m4b573790942be2ff.isHidingInShell = arg0_m4b573790942be2ff.shouldHideInShell();
      arg1_m4b573790942be2ff.peekAnimationState.copyFrom(arg0_m4b573790942be2ff.peekAnimationState);
      arg1_m4b573790942be2ff.rollOutAnimationState.copyFrom(arg0_m4b573790942be2ff.rollOutAnimationState);
      arg1_m4b573790942be2ff.rollUpAnimationState.copyFrom(arg0_m4b573790942be2ff.rollUpAnimationState);
   }
}
