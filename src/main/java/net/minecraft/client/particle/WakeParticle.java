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
public class WakeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      int local1_1_ma82e536e508d832d = 60 - this.lifetime;
      if (this.lifetime-- <= 0) {
         this.remove();
      } else {
         this.yd = this.yd - this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.98F;
         this.yd *= 0.98F;
         this.zd *= 0.98F;
         float local2_3_ma82e536e508d832d = local1_1_ma82e536e508d832d * 0.001F;
         this.setSize(local2_3_ma82e536e508d832d, local2_3_ma82e536e508d832d);
         this.setSprite(this.sprites.get(local1_1_ma82e536e508d832d % 4, 4));
      }
   }

   WakeParticle(
      ClientLevel arg0_md37a10c771dbbfdf,
      double arg1_md37a10c771dbbfdf,
      double arg2_md37a10c771dbbfdf,
      double arg3_md37a10c771dbbfdf,
      double arg4_md37a10c771dbbfdf,
      double arg5_md37a10c771dbbfdf,
      double arg6_md37a10c771dbbfdf,
      SpriteSet arg7_md37a10c771dbbfdf
   ) {
      super(arg0_md37a10c771dbbfdf, arg1_md37a10c771dbbfdf, arg2_md37a10c771dbbfdf, arg3_md37a10c771dbbfdf, 0.0, 0.0, 0.0);
      this.sprites = arg7_md37a10c771dbbfdf;
      this.xd *= 0.3F;
      this.yd = Math.random() * 0.2F + 0.1F;
      this.zd *= 0.3F;
      this.setSize(0.01F, 0.01F);
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
      this.setSpriteFromAge(arg7_md37a10c771dbbfdf);
      this.gravity = 0.0F;
      this.xd = arg4_md37a10c771dbbfdf;
      this.yd = arg5_md37a10c771dbbfdf;
      this.zd = arg6_md37a10c771dbbfdf;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m2e417a97ddedf85a,
         ClientLevel arg1_m2e417a97ddedf85a,
         double arg2_m2e417a97ddedf85a,
         double arg3_m2e417a97ddedf85a,
         double arg4_m2e417a97ddedf85a,
         double arg5_m2e417a97ddedf85a,
         double arg6_m2e417a97ddedf85a,
         double arg7_m2e417a97ddedf85a
      ) {
         return new net.minecraft.client.particle.WakeParticle(
            arg1_m2e417a97ddedf85a,
            arg2_m2e417a97ddedf85a,
            arg3_m2e417a97ddedf85a,
            arg4_m2e417a97ddedf85a,
            arg5_m2e417a97ddedf85a,
            arg6_m2e417a97ddedf85a,
            arg7_m2e417a97ddedf85a,
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_m50913b33dd4afcfc) {
         this.sprites = arg0_m50913b33dd4afcfc;
      }
   }
}
