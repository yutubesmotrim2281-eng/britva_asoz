package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpectralArrowRenderer extends ArrowRenderer<SpectralArrow, ArrowRenderState> {
   public static final ResourceLocation SPECTRAL_ARROW_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/spectral_arrow.png");

   @Override
   protected ResourceLocation getTextureLocation(ArrowRenderState var1) {
      return SPECTRAL_ARROW_LOCATION;
   }

   public SpectralArrowRenderer(EntityRendererProvider.Context var1) {
      super(var1);
   }

   public ArrowRenderState createRenderState() {
      return new ArrowRenderState();
   }
}
