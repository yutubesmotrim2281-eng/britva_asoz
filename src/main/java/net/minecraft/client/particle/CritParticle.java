package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CritParticle extends TextureSheetParticle {
   CritParticle(
      ClientLevel arg0_mb3e92268ad09529d,
      double arg1_mb3e92268ad09529d,
      double arg2_mb3e92268ad09529d,
      double arg3_mb3e92268ad09529d,
      double arg4_mb3e92268ad09529d,
      double arg5_mb3e92268ad09529d,
      double arg6_mb3e92268ad09529d
   ) {
      super(arg0_mb3e92268ad09529d, arg1_mb3e92268ad09529d, arg2_mb3e92268ad09529d, arg3_mb3e92268ad09529d, 0.0, 0.0, 0.0);
      this.friction = 0.7F;
      this.gravity = 0.5F;
      this.xd *= 0.1F;
      this.yd *= 0.1F;
      this.zd *= 0.1F;
      this.xd += arg4_mb3e92268ad09529d * 0.4;
      this.yd += arg5_mb3e92268ad09529d * 0.4;
      this.zd += arg6_mb3e92268ad09529d * 0.4;
      float local14_1_mb3e92268ad09529d = (float)(Math.random() * 0.3F + 0.6F);
      this.rCol = local14_1_mb3e92268ad09529d;
      this.gCol = local14_1_mb3e92268ad09529d;
      this.bCol = local14_1_mb3e92268ad09529d;
      this.quadSize *= 0.75F;
      this.lifetime = Math.max((int)(6.0 / (Math.random() * 0.8 + 0.6)), 1);
      this.hasPhysics = false;
      this.tick();
   }

   @Override
   public float getQuadSize(float arg0_m4c03c93615180148) {
      return this.quadSize * Mth.clamp((this.age + arg0_m4c03c93615180148) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void tick() {
      super.tick();
      this.gCol *= 0.96F;
      this.bCol *= 0.9F;
   }

   @OnlyIn(Dist.CLIENT)
   public static class DamageIndicatorProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public DamageIndicatorProvider(SpriteSet arg0_m208af3b9f2bf4b03) {
         this.sprite = arg0_m208af3b9f2bf4b03;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mae91e5e8093c3da0,
         ClientLevel arg1_mae91e5e8093c3da0,
         double arg2_mae91e5e8093c3da0,
         double arg3_mae91e5e8093c3da0,
         double arg4_mae91e5e8093c3da0,
         double arg5_mae91e5e8093c3da0,
         double arg6_mae91e5e8093c3da0,
         double arg7_mae91e5e8093c3da0
      ) {
         CritParticle local15_1_mae91e5e8093c3da0 = new CritParticle(
            arg1_mae91e5e8093c3da0,
            arg2_mae91e5e8093c3da0,
            arg3_mae91e5e8093c3da0,
            arg4_mae91e5e8093c3da0,
            arg5_mae91e5e8093c3da0,
            arg6_mae91e5e8093c3da0 + 1.0,
            arg7_mae91e5e8093c3da0
         );
         local15_1_mae91e5e8093c3da0.setLifetime(20);
         local15_1_mae91e5e8093c3da0.pickSprite(this.sprite);
         return local15_1_mae91e5e8093c3da0;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class MagicProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public MagicProvider(SpriteSet arg0_me41b6dadffc92615) {
         this.sprite = arg0_me41b6dadffc92615;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m2fe497b745ae4919,
         ClientLevel arg1_m2fe497b745ae4919,
         double arg2_m2fe497b745ae4919,
         double arg3_m2fe497b745ae4919,
         double arg4_m2fe497b745ae4919,
         double arg5_m2fe497b745ae4919,
         double arg6_m2fe497b745ae4919,
         double arg7_m2fe497b745ae4919
      ) {
         CritParticle local15_1_m2fe497b745ae4919 = new CritParticle(
            arg1_m2fe497b745ae4919,
            arg2_m2fe497b745ae4919,
            arg3_m2fe497b745ae4919,
            arg4_m2fe497b745ae4919,
            arg5_m2fe497b745ae4919,
            arg6_m2fe497b745ae4919,
            arg7_m2fe497b745ae4919
         );
         local15_1_m2fe497b745ae4919.rCol *= 0.3F;
         local15_1_m2fe497b745ae4919.gCol *= 0.8F;
         local15_1_m2fe497b745ae4919.pickSprite(this.sprite);
         return local15_1_m2fe497b745ae4919;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_m50f47983497425e0) {
         this.sprite = arg0_m50f47983497425e0;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m4b51cc5b76203074,
         ClientLevel arg1_m4b51cc5b76203074,
         double arg2_m4b51cc5b76203074,
         double arg3_m4b51cc5b76203074,
         double arg4_m4b51cc5b76203074,
         double arg5_m4b51cc5b76203074,
         double arg6_m4b51cc5b76203074,
         double arg7_m4b51cc5b76203074
      ) {
         CritParticle local15_1_m4b51cc5b76203074 = new CritParticle(
            arg1_m4b51cc5b76203074,
            arg2_m4b51cc5b76203074,
            arg3_m4b51cc5b76203074,
            arg4_m4b51cc5b76203074,
            arg5_m4b51cc5b76203074,
            arg6_m4b51cc5b76203074,
            arg7_m4b51cc5b76203074
         );
         local15_1_m4b51cc5b76203074.pickSprite(this.sprite);
         return local15_1_m4b51cc5b76203074;
      }
   }
}
