package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GustSeedParticle extends NoRenderParticle {
   private final double scale;
   private final int tickDelayInBetween;

   @Override
   public void tick() {
      if (this.age % (this.tickDelayInBetween + 1) == 0) {
         for (int local1_1_maa6b941a1260504c = 0; local1_1_maa6b941a1260504c < 3; local1_1_maa6b941a1260504c++) {
            double local2_2_maa6b941a1260504c = this.x + (this.random.nextDouble() - this.random.nextDouble()) * this.scale;
            double local4_3_maa6b941a1260504c = this.y + (this.random.nextDouble() - this.random.nextDouble()) * this.scale;
            double local6_4_maa6b941a1260504c = this.z + (this.random.nextDouble() - this.random.nextDouble()) * this.scale;
            this.level
               .addParticle(
                  ParticleTypes.GUST,
                  local2_2_maa6b941a1260504c,
                  local4_3_maa6b941a1260504c,
                  local6_4_maa6b941a1260504c,
                  (float)this.age / this.lifetime,
                  0.0,
                  0.0
               );
         }
      }

      if (this.age++ == this.lifetime) {
         this.remove();
      }
   }

   GustSeedParticle(
      ClientLevel arg0_m0447be5e5e0e5c96,
      double arg1_m0447be5e5e0e5c96,
      double arg2_m0447be5e5e0e5c96,
      double arg3_m0447be5e5e0e5c96,
      double arg4_m0447be5e5e0e5c96,
      int arg5_m0447be5e5e0e5c96,
      int arg6_m0447be5e5e0e5c96
   ) {
      super(arg0_m0447be5e5e0e5c96, arg1_m0447be5e5e0e5c96, arg2_m0447be5e5e0e5c96, arg3_m0447be5e5e0e5c96, 0.0, 0.0, 0.0);
      this.scale = arg4_m0447be5e5e0e5c96;
      this.lifetime = arg5_m0447be5e5e0e5c96;
      this.tickDelayInBetween = arg6_m0447be5e5e0e5c96;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final double scale;
      private final int lifetime;
      private final int tickDelayInBetween;

      public Particle createParticle(
         SimpleParticleType arg0_m8530048f8af2493e,
         ClientLevel arg1_m8530048f8af2493e,
         double arg2_m8530048f8af2493e,
         double arg3_m8530048f8af2493e,
         double arg4_m8530048f8af2493e,
         double arg5_m8530048f8af2493e,
         double arg6_m8530048f8af2493e,
         double arg7_m8530048f8af2493e
      ) {
         return new GustSeedParticle(
            arg1_m8530048f8af2493e, arg2_m8530048f8af2493e, arg3_m8530048f8af2493e, arg4_m8530048f8af2493e, this.scale, this.lifetime, this.tickDelayInBetween
         );
      }

      public Provider(double arg0_mb8bafcca62472943, int arg1_mb8bafcca62472943, int arg2_mb8bafcca62472943) {
         this.scale = arg0_mb8bafcca62472943;
         this.lifetime = arg1_mb8bafcca62472943;
         this.tickDelayInBetween = arg2_mb8bafcca62472943;
      }
   }
}
