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
public class SmokeParticle extends BaseAshSmokeParticle {
   protected SmokeParticle(
      ClientLevel arg0_m2481e6011e0201f9,
      double arg1_m2481e6011e0201f9,
      double arg2_m2481e6011e0201f9,
      double arg3_m2481e6011e0201f9,
      double arg4_m2481e6011e0201f9,
      double arg5_m2481e6011e0201f9,
      double arg6_m2481e6011e0201f9,
      float arg7_m2481e6011e0201f9,
      SpriteSet arg8_m2481e6011e0201f9
   ) {
      super(
         arg0_m2481e6011e0201f9,
         arg1_m2481e6011e0201f9,
         arg2_m2481e6011e0201f9,
         arg3_m2481e6011e0201f9,
         0.1F,
         0.1F,
         0.1F,
         arg4_m2481e6011e0201f9,
         arg5_m2481e6011e0201f9,
         arg6_m2481e6011e0201f9,
         arg7_m2481e6011e0201f9,
         arg8_m2481e6011e0201f9,
         0.3F,
         8,
         -0.1F,
         true
      );
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_me7bf2bdd49d71261,
         ClientLevel arg1_me7bf2bdd49d71261,
         double arg2_me7bf2bdd49d71261,
         double arg3_me7bf2bdd49d71261,
         double arg4_me7bf2bdd49d71261,
         double arg5_me7bf2bdd49d71261,
         double arg6_me7bf2bdd49d71261,
         double arg7_me7bf2bdd49d71261
      ) {
         return new net.minecraft.client.particle.SmokeParticle(
            arg1_me7bf2bdd49d71261,
            arg2_me7bf2bdd49d71261,
            arg3_me7bf2bdd49d71261,
            arg4_me7bf2bdd49d71261,
            arg5_me7bf2bdd49d71261,
            arg6_me7bf2bdd49d71261,
            arg7_me7bf2bdd49d71261,
            1.0F,
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_m538c32443346d5f6) {
         this.sprites = arg0_m538c32443346d5f6;
      }
   }
}
