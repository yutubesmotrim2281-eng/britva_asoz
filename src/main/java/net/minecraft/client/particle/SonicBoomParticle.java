package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SonicBoomParticle extends HugeExplosionParticle {
   protected SonicBoomParticle(
      ClientLevel arg0_me57e6e16f770b47d,
      double arg1_me57e6e16f770b47d,
      double arg2_me57e6e16f770b47d,
      double arg3_me57e6e16f770b47d,
      double arg4_me57e6e16f770b47d,
      SpriteSet arg5_me57e6e16f770b47d
   ) {
      super(arg0_me57e6e16f770b47d, arg1_me57e6e16f770b47d, arg2_me57e6e16f770b47d, arg3_me57e6e16f770b47d, arg4_me57e6e16f770b47d, arg5_me57e6e16f770b47d);
      this.lifetime = 16;
      this.quadSize = 1.5F;
      this.setSpriteFromAge(arg5_me57e6e16f770b47d);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m99efdce6ae870419,
         ClientLevel arg1_m99efdce6ae870419,
         double arg2_m99efdce6ae870419,
         double arg3_m99efdce6ae870419,
         double arg4_m99efdce6ae870419,
         double arg5_m99efdce6ae870419,
         double arg6_m99efdce6ae870419,
         double arg7_m99efdce6ae870419
      ) {
         return new SonicBoomParticle(
            arg1_m99efdce6ae870419, arg2_m99efdce6ae870419, arg3_m99efdce6ae870419, arg4_m99efdce6ae870419, arg5_m99efdce6ae870419, this.sprites
         );
      }

      public Provider(SpriteSet arg0_mb2d929c4a7a3924f) {
         this.sprites = arg0_mb2d929c4a7a3924f;
      }
   }
}
