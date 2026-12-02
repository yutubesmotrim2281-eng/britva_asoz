package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HeartParticle extends TextureSheetParticle {
   @Override
   public float getQuadSize(float arg0_m8b65016bf6855ecc) {
      return this.quadSize * Mth.clamp((this.age + arg0_m8b65016bf6855ecc) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   HeartParticle(ClientLevel arg0_m7c7a5b22bfed8cc9, double arg1_m7c7a5b22bfed8cc9, double arg2_m7c7a5b22bfed8cc9, double arg3_m7c7a5b22bfed8cc9) {
      super(arg0_m7c7a5b22bfed8cc9, arg1_m7c7a5b22bfed8cc9, arg2_m7c7a5b22bfed8cc9, arg3_m7c7a5b22bfed8cc9, 0.0, 0.0, 0.0);
      this.speedUpWhenYMotionIsBlocked = true;
      this.friction = 0.86F;
      this.xd *= 0.01F;
      this.yd *= 0.01F;
      this.zd *= 0.01F;
      this.yd += 0.1;
      this.quadSize *= 1.5F;
      this.lifetime = 16;
      this.hasPhysics = false;
   }

   @OnlyIn(Dist.CLIENT)
   public static class AngryVillagerProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public AngryVillagerProvider(SpriteSet arg0_mad927bc84778db7a) {
         this.sprite = arg0_mad927bc84778db7a;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mfb237b9127d1fc5c,
         ClientLevel arg1_mfb237b9127d1fc5c,
         double arg2_mfb237b9127d1fc5c,
         double arg3_mfb237b9127d1fc5c,
         double arg4_mfb237b9127d1fc5c,
         double arg5_mfb237b9127d1fc5c,
         double arg6_mfb237b9127d1fc5c,
         double arg7_mfb237b9127d1fc5c
      ) {
         HeartParticle local15_1_mfb237b9127d1fc5c = new HeartParticle(
            arg1_mfb237b9127d1fc5c, arg2_mfb237b9127d1fc5c, arg3_mfb237b9127d1fc5c + 0.5, arg4_mfb237b9127d1fc5c
         );
         local15_1_mfb237b9127d1fc5c.pickSprite(this.sprite);
         local15_1_mfb237b9127d1fc5c.setColor(1.0F, 1.0F, 1.0F);
         return local15_1_mfb237b9127d1fc5c;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_mbd4b4262f8d2400d,
         ClientLevel arg1_mbd4b4262f8d2400d,
         double arg2_mbd4b4262f8d2400d,
         double arg3_mbd4b4262f8d2400d,
         double arg4_mbd4b4262f8d2400d,
         double arg5_mbd4b4262f8d2400d,
         double arg6_mbd4b4262f8d2400d,
         double arg7_mbd4b4262f8d2400d
      ) {
         HeartParticle local15_1_mbd4b4262f8d2400d = new HeartParticle(
            arg1_mbd4b4262f8d2400d, arg2_mbd4b4262f8d2400d, arg3_mbd4b4262f8d2400d, arg4_mbd4b4262f8d2400d
         );
         local15_1_mbd4b4262f8d2400d.pickSprite(this.sprite);
         return local15_1_mbd4b4262f8d2400d;
      }

      public Provider(SpriteSet arg0_m1061821eb8a77ba7) {
         this.sprite = arg0_m1061821eb8a77ba7;
      }
   }
}
