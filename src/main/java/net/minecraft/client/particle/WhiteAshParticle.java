package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BaseAshSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WhiteAshParticle extends BaseAshSmokeParticle {
   private static final int COLOR_RGB24 = 12235202;

   protected WhiteAshParticle(
      ClientLevel arg0_med9bb3f60425350f,
      double arg1_med9bb3f60425350f,
      double arg2_med9bb3f60425350f,
      double arg3_med9bb3f60425350f,
      double arg4_med9bb3f60425350f,
      double arg5_med9bb3f60425350f,
      double arg6_med9bb3f60425350f,
      float arg7_med9bb3f60425350f,
      SpriteSet arg8_med9bb3f60425350f
   ) {
      super(
         arg0_med9bb3f60425350f,
         arg1_med9bb3f60425350f,
         arg2_med9bb3f60425350f,
         arg3_med9bb3f60425350f,
         0.1F,
         -0.1F,
         0.1F,
         arg4_med9bb3f60425350f,
         arg5_med9bb3f60425350f,
         arg6_med9bb3f60425350f,
         arg7_med9bb3f60425350f,
         arg8_med9bb3f60425350f,
         0.0F,
         20,
         0.0125F,
         false
      );
      this.rCol = ARGB.red(12235202) / 255.0F;
      this.gCol = ARGB.green(12235202) / 255.0F;
      this.bCol = ARGB.blue(12235202) / 255.0F;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_mf129f50faaaa7896,
         ClientLevel arg1_mf129f50faaaa7896,
         double arg2_mf129f50faaaa7896,
         double arg3_mf129f50faaaa7896,
         double arg4_mf129f50faaaa7896,
         double arg5_mf129f50faaaa7896,
         double arg6_mf129f50faaaa7896,
         double arg7_mf129f50faaaa7896
      ) {
         RandomSource local15_1_mf129f50faaaa7896 = arg1_mf129f50faaaa7896.random;
         double local16_2_mf129f50faaaa7896 = local15_1_mf129f50faaaa7896.nextFloat() * -1.9 * local15_1_mf129f50faaaa7896.nextFloat() * 0.1;
         double local18_3_mf129f50faaaa7896 = local15_1_mf129f50faaaa7896.nextFloat() * -0.5 * local15_1_mf129f50faaaa7896.nextFloat() * 0.1 * 5.0;
         double local20_4_mf129f50faaaa7896 = local15_1_mf129f50faaaa7896.nextFloat() * -1.9 * local15_1_mf129f50faaaa7896.nextFloat() * 0.1;
         return new net.minecraft.client.particle.WhiteAshParticle(
            arg1_mf129f50faaaa7896,
            arg2_mf129f50faaaa7896,
            arg3_mf129f50faaaa7896,
            arg4_mf129f50faaaa7896,
            local16_2_mf129f50faaaa7896,
            local18_3_mf129f50faaaa7896,
            local20_4_mf129f50faaaa7896,
            1.0F,
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_m5bf1a38b789e317b) {
         this.sprites = arg0_m5bf1a38b789e317b;
      }
   }
}
