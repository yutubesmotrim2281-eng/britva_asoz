package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class DustParticle extends DustParticleBase<DustParticleOptions> {
   protected DustParticle(
      ClientLevel arg0_m26cc28e944f08124,
      double arg1_m26cc28e944f08124,
      double arg2_m26cc28e944f08124,
      double arg3_m26cc28e944f08124,
      double arg4_m26cc28e944f08124,
      double arg5_m26cc28e944f08124,
      double arg6_m26cc28e944f08124,
      DustParticleOptions arg7_m26cc28e944f08124,
      SpriteSet arg8_m26cc28e944f08124
   ) {
      super(
         arg0_m26cc28e944f08124,
         arg1_m26cc28e944f08124,
         arg2_m26cc28e944f08124,
         arg3_m26cc28e944f08124,
         arg4_m26cc28e944f08124,
         arg5_m26cc28e944f08124,
         arg6_m26cc28e944f08124,
         arg7_m26cc28e944f08124,
         arg8_m26cc28e944f08124
      );
      float local16_1_m26cc28e944f08124 = this.random.nextFloat() * 0.4F + 0.6F;
      Vector3f local17_2_m26cc28e944f08124 = arg7_m26cc28e944f08124.getColor();
      this.rCol = this.randomizeColor(local17_2_m26cc28e944f08124.x(), local16_1_m26cc28e944f08124);
      this.gCol = this.randomizeColor(local17_2_m26cc28e944f08124.y(), local16_1_m26cc28e944f08124);
      this.bCol = this.randomizeColor(local17_2_m26cc28e944f08124.z(), local16_1_m26cc28e944f08124);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<DustParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_mcd3385722a08c7de) {
         this.sprites = arg0_mcd3385722a08c7de;
      }

      public Particle createParticle(
         DustParticleOptions arg0_m6b7263837491f17f,
         ClientLevel arg1_m6b7263837491f17f,
         double arg2_m6b7263837491f17f,
         double arg3_m6b7263837491f17f,
         double arg4_m6b7263837491f17f,
         double arg5_m6b7263837491f17f,
         double arg6_m6b7263837491f17f,
         double arg7_m6b7263837491f17f
      ) {
         return new DustParticle(
            arg1_m6b7263837491f17f,
            arg2_m6b7263837491f17f,
            arg3_m6b7263837491f17f,
            arg4_m6b7263837491f17f,
            arg5_m6b7263837491f17f,
            arg6_m6b7263837491f17f,
            arg7_m6b7263837491f17f,
            arg0_m6b7263837491f17f,
            this.sprites
         );
      }
   }
}
