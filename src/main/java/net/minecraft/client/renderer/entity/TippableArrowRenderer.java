package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.entity.state.TippableArrowRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TippableArrowRenderer extends ArrowRenderer<Arrow, TippableArrowRenderState> {
   public static final ResourceLocation NORMAL_ARROW_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/arrow.png");
   public static final ResourceLocation TIPPED_ARROW_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/tipped_arrow.png");

   public TippableArrowRenderState createRenderState() {
      return new TippableArrowRenderState();
   }

   public void extractRenderState(Arrow arg0_mb4d3c6694d59cb3c, TippableArrowRenderState arg1_mb4d3c6694d59cb3c, float arg2_mb4d3c6694d59cb3c) {
      super.extractRenderState(arg0_mb4d3c6694d59cb3c, arg1_mb4d3c6694d59cb3c, arg2_mb4d3c6694d59cb3c);
      arg1_mb4d3c6694d59cb3c.isTipped = arg0_mb4d3c6694d59cb3c.getColor() > 0;
   }

   public TippableArrowRenderer(EntityRendererProvider.Context arg0_md65eea708c9c5ab3) {
      super(arg0_md65eea708c9c5ab3);
   }

   protected ResourceLocation getTextureLocation(TippableArrowRenderState arg0_m4be432be8fc33e2a) {
      return arg0_m4be432be8fc33e2a.isTipped ? TIPPED_ARROW_LOCATION : NORMAL_ARROW_LOCATION;
   }
}
