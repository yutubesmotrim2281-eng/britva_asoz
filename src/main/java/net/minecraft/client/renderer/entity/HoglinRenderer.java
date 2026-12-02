package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HoglinRenderer extends AbstractHoglinRenderer<Hoglin> {
   private static final ResourceLocation HOGLIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/hoglin/hoglin.png");

   public HoglinRenderer(EntityRendererProvider.Context arg0_m76f6324f619c6f77) {
      super(arg0_m76f6324f619c6f77, ModelLayers.HOGLIN, ModelLayers.HOGLIN_BABY, 0.7F);
   }

   public ResourceLocation getTextureLocation(HoglinRenderState arg0_mab5f0ce3f7fe3369) {
      return HOGLIN_LOCATION;
   }

   protected boolean isShaking(HoglinRenderState arg0_md42b9667e868b223) {
      return super.isShaking(arg0_md42b9667e868b223) || arg0_md42b9667e868b223.isConverting;
   }

   public void extractRenderState(Hoglin arg0_m1471f21891dbb062, HoglinRenderState arg1_m1471f21891dbb062, float arg2_m1471f21891dbb062) {
      super.extractRenderState(arg0_m1471f21891dbb062, arg1_m1471f21891dbb062, arg2_m1471f21891dbb062);
      arg1_m1471f21891dbb062.isConverting = arg0_m1471f21891dbb062.isConverting();
   }
}
