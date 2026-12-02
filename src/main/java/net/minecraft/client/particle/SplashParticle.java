package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SplashParticle extends WaterDropParticle {
   SplashParticle(
      ClientLevel arg0_ma25e667ab5b0df82,
      double arg1_ma25e667ab5b0df82,
      double arg2_ma25e667ab5b0df82,
      double arg3_ma25e667ab5b0df82,
      double arg4_ma25e667ab5b0df82,
      double arg5_ma25e667ab5b0df82,
      double arg6_ma25e667ab5b0df82
   ) {
      super(arg0_ma25e667ab5b0df82, arg1_ma25e667ab5b0df82, arg2_ma25e667ab5b0df82, arg3_ma25e667ab5b0df82);
      this.gravity = 0.04F;
      if (arg5_ma25e667ab5b0df82 == 0.0 && (arg4_ma25e667ab5b0df82 != 0.0 || arg6_ma25e667ab5b0df82 != 0.0)) {
         this.xd = arg4_ma25e667ab5b0df82;
         this.yd = 0.1;
         this.zd = arg6_ma25e667ab5b0df82;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_mbbc351672af48975) {
         this.sprite = arg0_mbbc351672af48975;
      }

      public Particle createParticle(
         SimpleParticleType arg0_md1786cafdd76fd24,
         ClientLevel arg1_md1786cafdd76fd24,
         double arg2_md1786cafdd76fd24,
         double arg3_md1786cafdd76fd24,
         double arg4_md1786cafdd76fd24,
         double arg5_md1786cafdd76fd24,
         double arg6_md1786cafdd76fd24,
         double arg7_md1786cafdd76fd24
      ) {
         SplashParticle local15_1_md1786cafdd76fd24 = new SplashParticle(
            arg1_md1786cafdd76fd24,
            arg2_md1786cafdd76fd24,
            arg3_md1786cafdd76fd24,
            arg4_md1786cafdd76fd24,
            arg5_md1786cafdd76fd24,
            arg6_md1786cafdd76fd24,
            arg7_md1786cafdd76fd24
         );
         local15_1_md1786cafdd76fd24.pickSprite(this.sprite);
         return local15_1_md1786cafdd76fd24;
      }
   }
}
