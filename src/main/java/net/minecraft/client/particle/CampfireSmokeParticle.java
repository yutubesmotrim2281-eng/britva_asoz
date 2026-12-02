package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CampfireSmokeParticle extends TextureSheetParticle {
   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ < this.lifetime && !(this.alpha <= 0.0F)) {
         this.xd = this.xd + this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
         this.zd = this.zd + this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
         this.yd = this.yd - this.gravity;
         this.move(this.xd, this.yd, this.zd);
         if (this.age >= this.lifetime - 60 && this.alpha > 0.01F) {
            this.alpha -= 0.015F;
         }
      } else {
         this.remove();
      }
   }

   CampfireSmokeParticle(
      ClientLevel arg0_m6136a318ae2f8525,
      double arg1_m6136a318ae2f8525,
      double arg2_m6136a318ae2f8525,
      double arg3_m6136a318ae2f8525,
      double arg4_m6136a318ae2f8525,
      double arg5_m6136a318ae2f8525,
      double arg6_m6136a318ae2f8525,
      boolean arg7_m6136a318ae2f8525
   ) {
      super(arg0_m6136a318ae2f8525, arg1_m6136a318ae2f8525, arg2_m6136a318ae2f8525, arg3_m6136a318ae2f8525);
      this.scale(3.0F);
      this.setSize(0.25F, 0.25F);
      if (arg7_m6136a318ae2f8525) {
         this.lifetime = this.random.nextInt(50) + 280;
      } else {
         this.lifetime = this.random.nextInt(50) + 80;
      }

      this.gravity = 3.0E-6F;
      this.xd = arg4_m6136a318ae2f8525;
      this.yd = arg5_m6136a318ae2f8525 + this.random.nextFloat() / 500.0F;
      this.zd = arg6_m6136a318ae2f8525;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @OnlyIn(Dist.CLIENT)
   public static class CosyProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m6c5492d48a286ca6,
         ClientLevel arg1_m6c5492d48a286ca6,
         double arg2_m6c5492d48a286ca6,
         double arg3_m6c5492d48a286ca6,
         double arg4_m6c5492d48a286ca6,
         double arg5_m6c5492d48a286ca6,
         double arg6_m6c5492d48a286ca6,
         double arg7_m6c5492d48a286ca6
      ) {
         CampfireSmokeParticle local15_1_m6c5492d48a286ca6 = new CampfireSmokeParticle(
            arg1_m6c5492d48a286ca6,
            arg2_m6c5492d48a286ca6,
            arg3_m6c5492d48a286ca6,
            arg4_m6c5492d48a286ca6,
            arg5_m6c5492d48a286ca6,
            arg6_m6c5492d48a286ca6,
            arg7_m6c5492d48a286ca6,
            false
         );
         local15_1_m6c5492d48a286ca6.setAlpha(0.9F);
         local15_1_m6c5492d48a286ca6.pickSprite(this.sprites);
         return local15_1_m6c5492d48a286ca6;
      }

      public CosyProvider(SpriteSet arg0_mebca50fca837fbc6) {
         this.sprites = arg0_mebca50fca837fbc6;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SignalProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m4547b54f1ac87473,
         ClientLevel arg1_m4547b54f1ac87473,
         double arg2_m4547b54f1ac87473,
         double arg3_m4547b54f1ac87473,
         double arg4_m4547b54f1ac87473,
         double arg5_m4547b54f1ac87473,
         double arg6_m4547b54f1ac87473,
         double arg7_m4547b54f1ac87473
      ) {
         CampfireSmokeParticle local15_1_m4547b54f1ac87473 = new CampfireSmokeParticle(
            arg1_m4547b54f1ac87473,
            arg2_m4547b54f1ac87473,
            arg3_m4547b54f1ac87473,
            arg4_m4547b54f1ac87473,
            arg5_m4547b54f1ac87473,
            arg6_m4547b54f1ac87473,
            arg7_m4547b54f1ac87473,
            true
         );
         local15_1_m4547b54f1ac87473.setAlpha(0.95F);
         local15_1_m4547b54f1ac87473.pickSprite(this.sprites);
         return local15_1_m4547b54f1ac87473;
      }

      public SignalProvider(SpriteSet arg0_maff3468127367c40) {
         this.sprites = arg0_maff3468127367c40;
      }
   }
}
