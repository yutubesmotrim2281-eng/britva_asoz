package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.SnifferModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.SnifferRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SnifferRenderer extends AgeableMobRenderer<Sniffer, SnifferRenderState, SnifferModel> {
   private static final ResourceLocation SNIFFER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/sniffer/sniffer.png");

   public SnifferRenderer(EntityRendererProvider.Context arg0_m41e141bf833e9759) {
      super(
         arg0_m41e141bf833e9759,
         new SnifferModel(arg0_m41e141bf833e9759.bakeLayer(ModelLayers.SNIFFER)),
         new SnifferModel(arg0_m41e141bf833e9759.bakeLayer(ModelLayers.SNIFFER_BABY)),
         1.1F
      );
   }

   public void extractRenderState(Sniffer arg0_mcb38b637a7c2824b, SnifferRenderState arg1_mcb38b637a7c2824b, float arg2_mcb38b637a7c2824b) {
      super.extractRenderState(arg0_mcb38b637a7c2824b, arg1_mcb38b637a7c2824b, arg2_mcb38b637a7c2824b);
      arg1_mcb38b637a7c2824b.isSearching = arg0_mcb38b637a7c2824b.isSearching();
      arg1_mcb38b637a7c2824b.diggingAnimationState.copyFrom(arg0_mcb38b637a7c2824b.diggingAnimationState);
      arg1_mcb38b637a7c2824b.sniffingAnimationState.copyFrom(arg0_mcb38b637a7c2824b.sniffingAnimationState);
      arg1_mcb38b637a7c2824b.risingAnimationState.copyFrom(arg0_mcb38b637a7c2824b.risingAnimationState);
      arg1_mcb38b637a7c2824b.feelingHappyAnimationState.copyFrom(arg0_mcb38b637a7c2824b.feelingHappyAnimationState);
      arg1_mcb38b637a7c2824b.scentingAnimationState.copyFrom(arg0_mcb38b637a7c2824b.scentingAnimationState);
   }

   public SnifferRenderState createRenderState() {
      return new SnifferRenderState();
   }

   protected AABB getBoundingBoxForCulling(Sniffer arg0_mf65a02738c04f21f) {
      return super.getBoundingBoxForCulling(arg0_mf65a02738c04f21f).inflate(0.6F);
   }

   public ResourceLocation getTextureLocation(SnifferRenderState arg0_m41f719c84e7e3442) {
      return SNIFFER_LOCATION;
   }
}
