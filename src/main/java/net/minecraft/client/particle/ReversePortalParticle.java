package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ReversePortalParticle extends PortalParticle {
   @Override
   public float getQuadSize(float arg0_mdc886ef2afb3bbd4) {
      float local2_1_mdc886ef2afb3bbd4 = 1.0F - (this.age + arg0_mdc886ef2afb3bbd4) / (this.lifetime * 1.5F);
      return this.quadSize * local2_1_mdc886ef2afb3bbd4;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float local1_2_m967a7300533dc0ea = (float)this.age / this.lifetime;
         this.x = this.x + this.xd * local1_2_m967a7300533dc0ea;
         this.y = this.y + this.yd * local1_2_m967a7300533dc0ea;
         this.z = this.z + this.zd * local1_2_m967a7300533dc0ea;
      }
   }

   ReversePortalParticle(
      ClientLevel arg0_m4f053200ae15f921,
      double arg1_m4f053200ae15f921,
      double arg2_m4f053200ae15f921,
      double arg3_m4f053200ae15f921,
      double arg4_m4f053200ae15f921,
      double arg5_m4f053200ae15f921,
      double arg6_m4f053200ae15f921
   ) {
      super(
         arg0_m4f053200ae15f921,
         arg1_m4f053200ae15f921,
         arg2_m4f053200ae15f921,
         arg3_m4f053200ae15f921,
         arg4_m4f053200ae15f921,
         arg5_m4f053200ae15f921,
         arg6_m4f053200ae15f921
      );
      this.quadSize *= 1.5F;
      this.lifetime = (int)(Math.random() * 2.0) + 60;
   }

   @OnlyIn(Dist.CLIENT)
   public static class ReversePortalProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_m7313dbaf91d86ac2,
         ClientLevel arg1_m7313dbaf91d86ac2,
         double arg2_m7313dbaf91d86ac2,
         double arg3_m7313dbaf91d86ac2,
         double arg4_m7313dbaf91d86ac2,
         double arg5_m7313dbaf91d86ac2,
         double arg6_m7313dbaf91d86ac2,
         double arg7_m7313dbaf91d86ac2
      ) {
         ReversePortalParticle local15_1_m7313dbaf91d86ac2 = new ReversePortalParticle(
            arg1_m7313dbaf91d86ac2,
            arg2_m7313dbaf91d86ac2,
            arg3_m7313dbaf91d86ac2,
            arg4_m7313dbaf91d86ac2,
            arg5_m7313dbaf91d86ac2,
            arg6_m7313dbaf91d86ac2,
            arg7_m7313dbaf91d86ac2
         );
         local15_1_m7313dbaf91d86ac2.pickSprite(this.sprite);
         return local15_1_m7313dbaf91d86ac2;
      }

      public ReversePortalProvider(SpriteSet arg0_m30eb4ba09e04b2e7) {
         this.sprite = arg0_m30eb4ba09e04b2e7;
      }
   }
}
