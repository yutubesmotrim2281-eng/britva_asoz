package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BaseAshSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WhiteSmokeParticle extends BaseAshSmokeParticle {
   private static final int COLOR_RGB24 = 12235202;

   protected WhiteSmokeParticle(
      ClientLevel arg0_m8b5241f4530496ad,
      double arg1_m8b5241f4530496ad,
      double arg2_m8b5241f4530496ad,
      double arg3_m8b5241f4530496ad,
      double arg4_m8b5241f4530496ad,
      double arg5_m8b5241f4530496ad,
      double arg6_m8b5241f4530496ad,
      float arg7_m8b5241f4530496ad,
      SpriteSet arg8_m8b5241f4530496ad
   ) {
      super(
         arg0_m8b5241f4530496ad,
         arg1_m8b5241f4530496ad,
         arg2_m8b5241f4530496ad,
         arg3_m8b5241f4530496ad,
         0.1F,
         0.1F,
         0.1F,
         arg4_m8b5241f4530496ad,
         arg5_m8b5241f4530496ad,
         arg6_m8b5241f4530496ad,
         arg7_m8b5241f4530496ad,
         arg8_m8b5241f4530496ad,
         0.3F,
         8,
         -0.1F,
         true
      );
      this.rCol = 0.7294118F;
      this.gCol = 0.69411767F;
      this.bCol = 0.7607843F;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_mf957dfa781563166) {
         this.sprites = arg0_mf957dfa781563166;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m926e125de8c21fd9,
         ClientLevel arg1_m926e125de8c21fd9,
         double arg2_m926e125de8c21fd9,
         double arg3_m926e125de8c21fd9,
         double arg4_m926e125de8c21fd9,
         double arg5_m926e125de8c21fd9,
         double arg6_m926e125de8c21fd9,
         double arg7_m926e125de8c21fd9
      ) {
         return new net.minecraft.client.particle.WhiteSmokeParticle(
            arg1_m926e125de8c21fd9,
            arg2_m926e125de8c21fd9,
            arg3_m926e125de8c21fd9,
            arg4_m926e125de8c21fd9,
            arg5_m926e125de8c21fd9,
            arg6_m926e125de8c21fd9,
            arg7_m926e125de8c21fd9,
            1.0F,
            this.sprites
         );
      }
   }
}
