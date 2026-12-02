package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LargeSmokeParticle extends net.minecraft.client.particle.SmokeParticle {
   protected LargeSmokeParticle(
      ClientLevel arg0_m97a273f38fac63d6,
      double arg1_m97a273f38fac63d6,
      double arg2_m97a273f38fac63d6,
      double arg3_m97a273f38fac63d6,
      double arg4_m97a273f38fac63d6,
      double arg5_m97a273f38fac63d6,
      double arg6_m97a273f38fac63d6,
      SpriteSet arg7_m97a273f38fac63d6
   ) {
      super(
         arg0_m97a273f38fac63d6,
         arg1_m97a273f38fac63d6,
         arg2_m97a273f38fac63d6,
         arg3_m97a273f38fac63d6,
         arg4_m97a273f38fac63d6,
         arg5_m97a273f38fac63d6,
         arg6_m97a273f38fac63d6,
         2.5F,
         arg7_m97a273f38fac63d6
      );
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_m861bd1e32ea27c83) {
         this.sprites = arg0_m861bd1e32ea27c83;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mcc1e65f38d7c3c9f,
         ClientLevel arg1_mcc1e65f38d7c3c9f,
         double arg2_mcc1e65f38d7c3c9f,
         double arg3_mcc1e65f38d7c3c9f,
         double arg4_mcc1e65f38d7c3c9f,
         double arg5_mcc1e65f38d7c3c9f,
         double arg6_mcc1e65f38d7c3c9f,
         double arg7_mcc1e65f38d7c3c9f
      ) {
         return new net.minecraft.client.particle.LargeSmokeParticle(
            arg1_mcc1e65f38d7c3c9f,
            arg2_mcc1e65f38d7c3c9f,
            arg3_mcc1e65f38d7c3c9f,
            arg4_mcc1e65f38d7c3c9f,
            arg5_mcc1e65f38d7c3c9f,
            arg6_mcc1e65f38d7c3c9f,
            arg7_mcc1e65f38d7c3c9f,
            this.sprites
         );
      }
   }
}
