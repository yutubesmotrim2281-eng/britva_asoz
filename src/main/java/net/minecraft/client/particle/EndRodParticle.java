package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EndRodParticle extends SimpleAnimatedParticle {
   EndRodParticle(
      ClientLevel arg0_m4b7b3d8af1840e63,
      double arg1_m4b7b3d8af1840e63,
      double arg2_m4b7b3d8af1840e63,
      double arg3_m4b7b3d8af1840e63,
      double arg4_m4b7b3d8af1840e63,
      double arg5_m4b7b3d8af1840e63,
      double arg6_m4b7b3d8af1840e63,
      SpriteSet arg7_m4b7b3d8af1840e63
   ) {
      super(arg0_m4b7b3d8af1840e63, arg1_m4b7b3d8af1840e63, arg2_m4b7b3d8af1840e63, arg3_m4b7b3d8af1840e63, arg7_m4b7b3d8af1840e63, 0.0125F);
      this.xd = arg4_m4b7b3d8af1840e63;
      this.yd = arg5_m4b7b3d8af1840e63;
      this.zd = arg6_m4b7b3d8af1840e63;
      this.quadSize *= 0.75F;
      this.lifetime = 60 + this.random.nextInt(12);
      this.setFadeColor(15916745);
      this.setSpriteFromAge(arg7_m4b7b3d8af1840e63);
   }

   @Override
   public void move(double arg0_maceb0ea4c5420a60, double arg1_maceb0ea4c5420a60, double arg2_maceb0ea4c5420a60) {
      this.setBoundingBox(this.getBoundingBox().move(arg0_maceb0ea4c5420a60, arg1_maceb0ea4c5420a60, arg2_maceb0ea4c5420a60));
      this.setLocationFromBoundingbox();
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_m5225364daa2da733) {
         this.sprites = arg0_m5225364daa2da733;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m061315d8ee788276,
         ClientLevel arg1_m061315d8ee788276,
         double arg2_m061315d8ee788276,
         double arg3_m061315d8ee788276,
         double arg4_m061315d8ee788276,
         double arg5_m061315d8ee788276,
         double arg6_m061315d8ee788276,
         double arg7_m061315d8ee788276
      ) {
         return new EndRodParticle(
            arg1_m061315d8ee788276,
            arg2_m061315d8ee788276,
            arg3_m061315d8ee788276,
            arg4_m061315d8ee788276,
            arg5_m061315d8ee788276,
            arg6_m061315d8ee788276,
            arg7_m061315d8ee788276,
            this.sprites
         );
      }
   }
}
