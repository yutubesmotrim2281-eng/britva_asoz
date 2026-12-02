package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpitParticle extends net.minecraft.client.particle.ExplodeParticle {
   SpitParticle(
      ClientLevel arg0_m38f3d504e5099b84,
      double arg1_m38f3d504e5099b84,
      double arg2_m38f3d504e5099b84,
      double arg3_m38f3d504e5099b84,
      double arg4_m38f3d504e5099b84,
      double arg5_m38f3d504e5099b84,
      double arg6_m38f3d504e5099b84,
      SpriteSet arg7_m38f3d504e5099b84
   ) {
      super(
         arg0_m38f3d504e5099b84,
         arg1_m38f3d504e5099b84,
         arg2_m38f3d504e5099b84,
         arg3_m38f3d504e5099b84,
         arg4_m38f3d504e5099b84,
         arg5_m38f3d504e5099b84,
         arg6_m38f3d504e5099b84,
         arg7_m38f3d504e5099b84
      );
      this.gravity = 0.5F;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m5497ab3e92b4fc64,
         ClientLevel arg1_m5497ab3e92b4fc64,
         double arg2_m5497ab3e92b4fc64,
         double arg3_m5497ab3e92b4fc64,
         double arg4_m5497ab3e92b4fc64,
         double arg5_m5497ab3e92b4fc64,
         double arg6_m5497ab3e92b4fc64,
         double arg7_m5497ab3e92b4fc64
      ) {
         return new net.minecraft.client.particle.SpitParticle(
            arg1_m5497ab3e92b4fc64,
            arg2_m5497ab3e92b4fc64,
            arg3_m5497ab3e92b4fc64,
            arg4_m5497ab3e92b4fc64,
            arg5_m5497ab3e92b4fc64,
            arg6_m5497ab3e92b4fc64,
            arg7_m5497ab3e92b4fc64,
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_mf93aeb85cc74b0da) {
         this.sprites = arg0_mf93aeb85cc74b0da;
      }
   }
}
