package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class NoRenderParticle extends Particle {
   @Override
   public final void render(VertexConsumer arg0_m478ada2f810b16d0, Camera arg1_m478ada2f810b16d0, float arg2_m478ada2f810b16d0) {
   }

   protected NoRenderParticle(ClientLevel arg0_m52164c1812fb7924, double arg1_m52164c1812fb7924, double arg2_m52164c1812fb7924, double arg3_m52164c1812fb7924) {
      super(arg0_m52164c1812fb7924, arg1_m52164c1812fb7924, arg2_m52164c1812fb7924, arg3_m52164c1812fb7924);
   }

   protected NoRenderParticle(
      ClientLevel arg0_m284de91a04f377bf,
      double arg1_m284de91a04f377bf,
      double arg2_m284de91a04f377bf,
      double arg3_m284de91a04f377bf,
      double arg4_m284de91a04f377bf,
      double arg5_m284de91a04f377bf,
      double arg6_m284de91a04f377bf
   ) {
      super(
         arg0_m284de91a04f377bf,
         arg1_m284de91a04f377bf,
         arg2_m284de91a04f377bf,
         arg3_m284de91a04f377bf,
         arg4_m284de91a04f377bf,
         arg5_m284de91a04f377bf,
         arg6_m284de91a04f377bf
      );
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.NO_RENDER;
   }
}
