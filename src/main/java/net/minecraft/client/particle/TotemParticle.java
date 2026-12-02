package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TotemParticle extends SimpleAnimatedParticle {
   TotemParticle(
      ClientLevel arg0_m595791fc9dd1276a,
      double arg1_m595791fc9dd1276a,
      double arg2_m595791fc9dd1276a,
      double arg3_m595791fc9dd1276a,
      double arg4_m595791fc9dd1276a,
      double arg5_m595791fc9dd1276a,
      double arg6_m595791fc9dd1276a,
      SpriteSet arg7_m595791fc9dd1276a
   ) {
      super(arg0_m595791fc9dd1276a, arg1_m595791fc9dd1276a, arg2_m595791fc9dd1276a, arg3_m595791fc9dd1276a, arg7_m595791fc9dd1276a, 1.25F);
      this.friction = 0.6F;
      this.xd = arg4_m595791fc9dd1276a;
      this.yd = arg5_m595791fc9dd1276a;
      this.zd = arg6_m595791fc9dd1276a;
      this.quadSize *= 0.75F;
      this.lifetime = 60 + this.random.nextInt(12);
      this.setSpriteFromAge(arg7_m595791fc9dd1276a);
      if (this.random.nextInt(4) == 0) {
         this.setColor(0.6F + this.random.nextFloat() * 0.2F, 0.6F + this.random.nextFloat() * 0.3F, this.random.nextFloat() * 0.2F);
      } else {
         this.setColor(0.1F + this.random.nextFloat() * 0.2F, 0.4F + this.random.nextFloat() * 0.3F, this.random.nextFloat() * 0.2F);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_m0a5e59dc5f6a2358) {
         this.sprites = arg0_m0a5e59dc5f6a2358;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m99912c4cf6276da4,
         ClientLevel arg1_m99912c4cf6276da4,
         double arg2_m99912c4cf6276da4,
         double arg3_m99912c4cf6276da4,
         double arg4_m99912c4cf6276da4,
         double arg5_m99912c4cf6276da4,
         double arg6_m99912c4cf6276da4,
         double arg7_m99912c4cf6276da4
      ) {
         return new TotemParticle(
            arg1_m99912c4cf6276da4,
            arg2_m99912c4cf6276da4,
            arg3_m99912c4cf6276da4,
            arg4_m99912c4cf6276da4,
            arg5_m99912c4cf6276da4,
            arg6_m99912c4cf6276da4,
            arg7_m99912c4cf6276da4,
            this.sprites
         );
      }
   }
}
