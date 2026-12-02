package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ExplodeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   protected ExplodeParticle(
      ClientLevel arg0_m4e5ad56daa62bd03,
      double arg1_m4e5ad56daa62bd03,
      double arg2_m4e5ad56daa62bd03,
      double arg3_m4e5ad56daa62bd03,
      double arg4_m4e5ad56daa62bd03,
      double arg5_m4e5ad56daa62bd03,
      double arg6_m4e5ad56daa62bd03,
      SpriteSet arg7_m4e5ad56daa62bd03
   ) {
      super(arg0_m4e5ad56daa62bd03, arg1_m4e5ad56daa62bd03, arg2_m4e5ad56daa62bd03, arg3_m4e5ad56daa62bd03);
      this.gravity = -0.1F;
      this.friction = 0.9F;
      this.sprites = arg7_m4e5ad56daa62bd03;
      this.xd = arg4_m4e5ad56daa62bd03 + (Math.random() * 2.0 - 1.0) * 0.05F;
      this.yd = arg5_m4e5ad56daa62bd03 + (Math.random() * 2.0 - 1.0) * 0.05F;
      this.zd = arg6_m4e5ad56daa62bd03 + (Math.random() * 2.0 - 1.0) * 0.05F;
      float local15_1_m4e5ad56daa62bd03 = this.random.nextFloat() * 0.3F + 0.7F;
      this.rCol = local15_1_m4e5ad56daa62bd03;
      this.gCol = local15_1_m4e5ad56daa62bd03;
      this.bCol = local15_1_m4e5ad56daa62bd03;
      this.quadSize = 0.1F * (this.random.nextFloat() * this.random.nextFloat() * 6.0F + 1.0F);
      this.lifetime = (int)(16.0 / (this.random.nextFloat() * 0.8 + 0.2)) + 2;
      this.setSpriteFromAge(arg7_m4e5ad56daa62bd03);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_m4004d40e6be3ce62) {
         this.sprites = arg0_m4004d40e6be3ce62;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m8cae1a4495608d4c,
         ClientLevel arg1_m8cae1a4495608d4c,
         double arg2_m8cae1a4495608d4c,
         double arg3_m8cae1a4495608d4c,
         double arg4_m8cae1a4495608d4c,
         double arg5_m8cae1a4495608d4c,
         double arg6_m8cae1a4495608d4c,
         double arg7_m8cae1a4495608d4c
      ) {
         return new net.minecraft.client.particle.ExplodeParticle(
            arg1_m8cae1a4495608d4c,
            arg2_m8cae1a4495608d4c,
            arg3_m8cae1a4495608d4c,
            arg4_m8cae1a4495608d4c,
            arg5_m8cae1a4495608d4c,
            arg6_m8cae1a4495608d4c,
            arg7_m8cae1a4495608d4c,
            this.sprites
         );
      }
   }
}
