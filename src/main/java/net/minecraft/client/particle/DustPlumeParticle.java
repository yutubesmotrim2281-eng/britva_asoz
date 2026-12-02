package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DustPlumeParticle extends BaseAshSmokeParticle {
   private static final int COLOR_RGB24 = 12235202;

   @Override
   public void tick() {
      this.gravity = 0.88F * this.gravity;
      this.friction = 0.92F * this.friction;
      super.tick();
   }

   protected DustPlumeParticle(
      ClientLevel arg0_m8cabc1c3ca6e27c6,
      double arg1_m8cabc1c3ca6e27c6,
      double arg2_m8cabc1c3ca6e27c6,
      double arg3_m8cabc1c3ca6e27c6,
      double arg4_m8cabc1c3ca6e27c6,
      double arg5_m8cabc1c3ca6e27c6,
      double arg6_m8cabc1c3ca6e27c6,
      float arg7_m8cabc1c3ca6e27c6,
      SpriteSet arg8_m8cabc1c3ca6e27c6
   ) {
      super(
         arg0_m8cabc1c3ca6e27c6,
         arg1_m8cabc1c3ca6e27c6,
         arg2_m8cabc1c3ca6e27c6,
         arg3_m8cabc1c3ca6e27c6,
         0.7F,
         0.6F,
         0.7F,
         arg4_m8cabc1c3ca6e27c6,
         arg5_m8cabc1c3ca6e27c6 + 0.15F,
         arg6_m8cabc1c3ca6e27c6,
         arg7_m8cabc1c3ca6e27c6,
         arg8_m8cabc1c3ca6e27c6,
         0.5F,
         7,
         0.5F,
         false
      );
      float local16_1_m8cabc1c3ca6e27c6 = (float)Math.random() * 0.2F;
      this.rCol = ARGB.red(12235202) / 255.0F - local16_1_m8cabc1c3ca6e27c6;
      this.gCol = ARGB.green(12235202) / 255.0F - local16_1_m8cabc1c3ca6e27c6;
      this.bCol = ARGB.blue(12235202) / 255.0F - local16_1_m8cabc1c3ca6e27c6;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_mc1bbbeaaefe76353,
         ClientLevel arg1_mc1bbbeaaefe76353,
         double arg2_mc1bbbeaaefe76353,
         double arg3_mc1bbbeaaefe76353,
         double arg4_mc1bbbeaaefe76353,
         double arg5_mc1bbbeaaefe76353,
         double arg6_mc1bbbeaaefe76353,
         double arg7_mc1bbbeaaefe76353
      ) {
         return new DustPlumeParticle(
            arg1_mc1bbbeaaefe76353,
            arg2_mc1bbbeaaefe76353,
            arg3_mc1bbbeaaefe76353,
            arg4_mc1bbbeaaefe76353,
            arg5_mc1bbbeaaefe76353,
            arg6_mc1bbbeaaefe76353,
            arg7_mc1bbbeaaefe76353,
            1.0F,
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_m309b92506e0e2381) {
         this.sprites = arg0_m309b92506e0e2381;
      }
   }
}
