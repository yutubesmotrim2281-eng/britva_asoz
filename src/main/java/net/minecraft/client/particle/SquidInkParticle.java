package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SquidInkParticle extends SimpleAnimatedParticle {
   SquidInkParticle(
      ClientLevel arg0_m4c3c845d480f37d2,
      double arg1_m4c3c845d480f37d2,
      double arg2_m4c3c845d480f37d2,
      double arg3_m4c3c845d480f37d2,
      double arg4_m4c3c845d480f37d2,
      double arg5_m4c3c845d480f37d2,
      double arg6_m4c3c845d480f37d2,
      int arg7_m4c3c845d480f37d2,
      SpriteSet arg8_m4c3c845d480f37d2
   ) {
      super(arg0_m4c3c845d480f37d2, arg1_m4c3c845d480f37d2, arg2_m4c3c845d480f37d2, arg3_m4c3c845d480f37d2, arg8_m4c3c845d480f37d2, 0.0F);
      this.friction = 0.92F;
      this.quadSize = 0.5F;
      this.setAlpha(1.0F);
      this.setColor(ARGB.red(arg7_m4c3c845d480f37d2), ARGB.green(arg7_m4c3c845d480f37d2), ARGB.blue(arg7_m4c3c845d480f37d2));
      this.lifetime = (int)(this.quadSize * 12.0F / (Math.random() * 0.8F + 0.2F));
      this.setSpriteFromAge(arg8_m4c3c845d480f37d2);
      this.hasPhysics = false;
      this.xd = arg4_m4c3c845d480f37d2;
      this.yd = arg5_m4c3c845d480f37d2;
      this.zd = arg6_m4c3c845d480f37d2;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.removed) {
         this.setSpriteFromAge(this.sprites);
         if (this.age > this.lifetime / 2) {
            this.setAlpha(1.0F - ((float)this.age - this.lifetime / 2) / this.lifetime);
         }

         if (this.level.getBlockState(BlockPos.containing(this.x, this.y, this.z)).isAir()) {
            this.yd -= 0.0074F;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class GlowInkProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public GlowInkProvider(SpriteSet arg0_mf295ceddac0f1af9) {
         this.sprites = arg0_mf295ceddac0f1af9;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m15b7bebd9bda4ca1,
         ClientLevel arg1_m15b7bebd9bda4ca1,
         double arg2_m15b7bebd9bda4ca1,
         double arg3_m15b7bebd9bda4ca1,
         double arg4_m15b7bebd9bda4ca1,
         double arg5_m15b7bebd9bda4ca1,
         double arg6_m15b7bebd9bda4ca1,
         double arg7_m15b7bebd9bda4ca1
      ) {
         return new SquidInkParticle(
            arg1_m15b7bebd9bda4ca1,
            arg2_m15b7bebd9bda4ca1,
            arg3_m15b7bebd9bda4ca1,
            arg4_m15b7bebd9bda4ca1,
            arg5_m15b7bebd9bda4ca1,
            arg6_m15b7bebd9bda4ca1,
            arg7_m15b7bebd9bda4ca1,
            ARGB.color(255, 204, 31, 102),
            this.sprites
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_mae2abb3fa5fc9aec,
         ClientLevel arg1_mae2abb3fa5fc9aec,
         double arg2_mae2abb3fa5fc9aec,
         double arg3_mae2abb3fa5fc9aec,
         double arg4_mae2abb3fa5fc9aec,
         double arg5_mae2abb3fa5fc9aec,
         double arg6_mae2abb3fa5fc9aec,
         double arg7_mae2abb3fa5fc9aec
      ) {
         return new SquidInkParticle(
            arg1_mae2abb3fa5fc9aec,
            arg2_mae2abb3fa5fc9aec,
            arg3_mae2abb3fa5fc9aec,
            arg4_mae2abb3fa5fc9aec,
            arg5_mae2abb3fa5fc9aec,
            arg6_mae2abb3fa5fc9aec,
            arg7_mae2abb3fa5fc9aec,
            ARGB.color(255, 255, 255, 255),
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_mfa1ae0aa6a71aa70) {
         this.sprites = arg0_mfa1ae0aa6a71aa70;
      }
   }
}
