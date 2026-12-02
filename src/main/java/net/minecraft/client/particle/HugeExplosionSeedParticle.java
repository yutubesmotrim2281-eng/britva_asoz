package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HugeExplosionSeedParticle extends NoRenderParticle {
   HugeExplosionSeedParticle(ClientLevel arg0_me453005d286fd880, double arg1_me453005d286fd880, double arg2_me453005d286fd880, double arg3_me453005d286fd880) {
      super(arg0_me453005d286fd880, arg1_me453005d286fd880, arg2_me453005d286fd880, arg3_me453005d286fd880, 0.0, 0.0, 0.0);
      this.lifetime = 8;
   }

   @Override
   public void tick() {
      for (int local1_1_m7239947a9dfbb405 = 0; local1_1_m7239947a9dfbb405 < 6; local1_1_m7239947a9dfbb405++) {
         double local2_2_m7239947a9dfbb405 = this.x + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
         double local4_3_m7239947a9dfbb405 = this.y + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
         double local6_4_m7239947a9dfbb405 = this.z + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
         this.level
            .addParticle(
               ParticleTypes.EXPLOSION,
               local2_2_m7239947a9dfbb405,
               local4_3_m7239947a9dfbb405,
               local6_4_m7239947a9dfbb405,
               (float)this.age / this.lifetime,
               0.0,
               0.0
            );
      }

      this.age++;
      if (this.age == this.lifetime) {
         this.remove();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType arg0_mec45777b66fb4925,
         ClientLevel arg1_mec45777b66fb4925,
         double arg2_mec45777b66fb4925,
         double arg3_mec45777b66fb4925,
         double arg4_mec45777b66fb4925,
         double arg5_mec45777b66fb4925,
         double arg6_mec45777b66fb4925,
         double arg7_mec45777b66fb4925
      ) {
         return new HugeExplosionSeedParticle(arg1_mec45777b66fb4925, arg2_mec45777b66fb4925, arg3_mec45777b66fb4925, arg4_mec45777b66fb4925);
      }
   }
}
