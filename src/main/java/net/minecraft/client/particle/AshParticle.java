package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AshParticle extends BaseAshSmokeParticle {
   protected AshParticle(
      ClientLevel arg0_mfaaaba6ee8f131ff,
      double arg1_mfaaaba6ee8f131ff,
      double arg2_mfaaaba6ee8f131ff,
      double arg3_mfaaaba6ee8f131ff,
      double arg4_mfaaaba6ee8f131ff,
      double arg5_mfaaaba6ee8f131ff,
      double arg6_mfaaaba6ee8f131ff,
      float arg7_mfaaaba6ee8f131ff,
      SpriteSet arg8_mfaaaba6ee8f131ff
   ) {
      super(
         arg0_mfaaaba6ee8f131ff,
         arg1_mfaaaba6ee8f131ff,
         arg2_mfaaaba6ee8f131ff,
         arg3_mfaaaba6ee8f131ff,
         0.1F,
         -0.1F,
         0.1F,
         arg4_mfaaaba6ee8f131ff,
         arg5_mfaaaba6ee8f131ff,
         arg6_mfaaaba6ee8f131ff,
         arg7_mfaaaba6ee8f131ff,
         arg8_mfaaaba6ee8f131ff,
         0.5F,
         20,
         0.1F,
         false
      );
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m5043015118b396d3,
         ClientLevel arg1_m5043015118b396d3,
         double arg2_m5043015118b396d3,
         double arg3_m5043015118b396d3,
         double arg4_m5043015118b396d3,
         double arg5_m5043015118b396d3,
         double arg6_m5043015118b396d3,
         double arg7_m5043015118b396d3
      ) {
         return new AshParticle(
            arg1_m5043015118b396d3, arg2_m5043015118b396d3, arg3_m5043015118b396d3, arg4_m5043015118b396d3, 0.0, 0.0, 0.0, 1.0F, this.sprites
         );
      }

      public Provider(SpriteSet arg0_m4e05f4f765993cc2) {
         this.sprites = arg0_m4e05f4f765993cc2;
      }
   }
}
