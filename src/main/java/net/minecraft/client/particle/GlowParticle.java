package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GlowParticle extends TextureSheetParticle {
   static final RandomSource RANDOM = RandomSource.create();
   private final SpriteSet sprites;

   GlowParticle(
      ClientLevel arg0_m3c6baa9111e016fe,
      double arg1_m3c6baa9111e016fe,
      double arg2_m3c6baa9111e016fe,
      double arg3_m3c6baa9111e016fe,
      double arg4_m3c6baa9111e016fe,
      double arg5_m3c6baa9111e016fe,
      double arg6_m3c6baa9111e016fe,
      SpriteSet arg7_m3c6baa9111e016fe
   ) {
      super(
         arg0_m3c6baa9111e016fe,
         arg1_m3c6baa9111e016fe,
         arg2_m3c6baa9111e016fe,
         arg3_m3c6baa9111e016fe,
         arg4_m3c6baa9111e016fe,
         arg5_m3c6baa9111e016fe,
         arg6_m3c6baa9111e016fe
      );
      this.friction = 0.96F;
      this.speedUpWhenYMotionIsBlocked = true;
      this.sprites = arg7_m3c6baa9111e016fe;
      this.quadSize *= 0.75F;
      this.hasPhysics = false;
      this.setSpriteFromAge(arg7_m3c6baa9111e016fe);
   }

   @Override
   public int getLightColor(float arg0_md9c76e38f5921659) {
      float local2_1_md9c76e38f5921659 = (this.age + arg0_md9c76e38f5921659) / this.lifetime;
      local2_1_md9c76e38f5921659 = Mth.clamp(local2_1_md9c76e38f5921659, 0.0F, 1.0F);
      int local3_2_md9c76e38f5921659 = super.getLightColor(arg0_md9c76e38f5921659);
      int local4_3_md9c76e38f5921659 = local3_2_md9c76e38f5921659 & 0xFF;
      int local5_4_md9c76e38f5921659 = local3_2_md9c76e38f5921659 >> 16 & 0xFF;
      local4_3_md9c76e38f5921659 += (int)(local2_1_md9c76e38f5921659 * 15.0F * 16.0F);
      if (local4_3_md9c76e38f5921659 > 240) {
         local4_3_md9c76e38f5921659 = 240;
      }

      return local4_3_md9c76e38f5921659 | local5_4_md9c76e38f5921659 << 16;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   @OnlyIn(Dist.CLIENT)
   public static class ElectricSparkProvider implements ParticleProvider<SimpleParticleType> {
      private final double SPEED_FACTOR = 0.25;
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_m03562ae72b895f0f,
         ClientLevel arg1_m03562ae72b895f0f,
         double arg2_m03562ae72b895f0f,
         double arg3_m03562ae72b895f0f,
         double arg4_m03562ae72b895f0f,
         double arg5_m03562ae72b895f0f,
         double arg6_m03562ae72b895f0f,
         double arg7_m03562ae72b895f0f
      ) {
         GlowParticle local15_1_m03562ae72b895f0f = new GlowParticle(
            arg1_m03562ae72b895f0f, arg2_m03562ae72b895f0f, arg3_m03562ae72b895f0f, arg4_m03562ae72b895f0f, 0.0, 0.0, 0.0, this.sprite
         );
         local15_1_m03562ae72b895f0f.setColor(1.0F, 0.9F, 1.0F);
         local15_1_m03562ae72b895f0f.setParticleSpeed(arg5_m03562ae72b895f0f * 0.25, arg6_m03562ae72b895f0f * 0.25, arg7_m03562ae72b895f0f * 0.25);
         int local16_2_m03562ae72b895f0f = 2;
         int local17_3_m03562ae72b895f0f = 4;
         local15_1_m03562ae72b895f0f.setLifetime(arg1_m03562ae72b895f0f.random.nextInt(2) + 2);
         return local15_1_m03562ae72b895f0f;
      }

      public ElectricSparkProvider(SpriteSet arg0_md5930b3c390dd7c8) {
         this.sprite = arg0_md5930b3c390dd7c8;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class GlowSquidProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public GlowSquidProvider(SpriteSet arg0_ma5ffda54d60e039e) {
         this.sprite = arg0_ma5ffda54d60e039e;
      }

      public Particle createParticle(
         SimpleParticleType arg0_ma891cbae3faa5774,
         ClientLevel arg1_ma891cbae3faa5774,
         double arg2_ma891cbae3faa5774,
         double arg3_ma891cbae3faa5774,
         double arg4_ma891cbae3faa5774,
         double arg5_ma891cbae3faa5774,
         double arg6_ma891cbae3faa5774,
         double arg7_ma891cbae3faa5774
      ) {
         GlowParticle local15_1_ma891cbae3faa5774 = new GlowParticle(
            arg1_ma891cbae3faa5774,
            arg2_ma891cbae3faa5774,
            arg3_ma891cbae3faa5774,
            arg4_ma891cbae3faa5774,
            0.5 - GlowParticle.RANDOM.nextDouble(),
            arg6_ma891cbae3faa5774,
            0.5 - GlowParticle.RANDOM.nextDouble(),
            this.sprite
         );
         if (arg1_ma891cbae3faa5774.random.nextBoolean()) {
            local15_1_ma891cbae3faa5774.setColor(0.6F, 1.0F, 0.8F);
         } else {
            local15_1_ma891cbae3faa5774.setColor(0.08F, 0.4F, 0.4F);
         }

         local15_1_ma891cbae3faa5774.yd *= 0.2F;
         if (arg5_ma891cbae3faa5774 == 0.0 && arg7_ma891cbae3faa5774 == 0.0) {
            local15_1_ma891cbae3faa5774.xd *= 0.1F;
            local15_1_ma891cbae3faa5774.zd *= 0.1F;
         }

         local15_1_ma891cbae3faa5774.setLifetime((int)(8.0 / (arg1_ma891cbae3faa5774.random.nextDouble() * 0.8 + 0.2)));
         return local15_1_ma891cbae3faa5774;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class ScrapeProvider implements ParticleProvider<SimpleParticleType> {
      private final double SPEED_FACTOR = 0.01;
      private final SpriteSet sprite;

      public ScrapeProvider(SpriteSet arg0_m113e20670a865795) {
         this.sprite = arg0_m113e20670a865795;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m4def81bd4bd2f32a,
         ClientLevel arg1_m4def81bd4bd2f32a,
         double arg2_m4def81bd4bd2f32a,
         double arg3_m4def81bd4bd2f32a,
         double arg4_m4def81bd4bd2f32a,
         double arg5_m4def81bd4bd2f32a,
         double arg6_m4def81bd4bd2f32a,
         double arg7_m4def81bd4bd2f32a
      ) {
         GlowParticle local15_1_m4def81bd4bd2f32a = new GlowParticle(
            arg1_m4def81bd4bd2f32a, arg2_m4def81bd4bd2f32a, arg3_m4def81bd4bd2f32a, arg4_m4def81bd4bd2f32a, 0.0, 0.0, 0.0, this.sprite
         );
         if (arg1_m4def81bd4bd2f32a.random.nextBoolean()) {
            local15_1_m4def81bd4bd2f32a.setColor(0.29F, 0.58F, 0.51F);
         } else {
            local15_1_m4def81bd4bd2f32a.setColor(0.43F, 0.77F, 0.62F);
         }

         local15_1_m4def81bd4bd2f32a.setParticleSpeed(arg5_m4def81bd4bd2f32a * 0.01, arg6_m4def81bd4bd2f32a * 0.01, arg7_m4def81bd4bd2f32a * 0.01);
         int local16_4_m4def81bd4bd2f32a = 10;
         int local17_5_m4def81bd4bd2f32a = 40;
         local15_1_m4def81bd4bd2f32a.setLifetime(arg1_m4def81bd4bd2f32a.random.nextInt(30) + 10);
         return local15_1_m4def81bd4bd2f32a;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class WaxOffProvider implements ParticleProvider<SimpleParticleType> {
      private final double SPEED_FACTOR = 0.01;
      private final SpriteSet sprite;

      public WaxOffProvider(SpriteSet arg0_m54160e9f30d246e0) {
         this.sprite = arg0_m54160e9f30d246e0;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m3c2b488abc982a39,
         ClientLevel arg1_m3c2b488abc982a39,
         double arg2_m3c2b488abc982a39,
         double arg3_m3c2b488abc982a39,
         double arg4_m3c2b488abc982a39,
         double arg5_m3c2b488abc982a39,
         double arg6_m3c2b488abc982a39,
         double arg7_m3c2b488abc982a39
      ) {
         GlowParticle local15_1_m3c2b488abc982a39 = new GlowParticle(
            arg1_m3c2b488abc982a39, arg2_m3c2b488abc982a39, arg3_m3c2b488abc982a39, arg4_m3c2b488abc982a39, 0.0, 0.0, 0.0, this.sprite
         );
         local15_1_m3c2b488abc982a39.setColor(1.0F, 0.9F, 1.0F);
         local15_1_m3c2b488abc982a39.setParticleSpeed(arg5_m3c2b488abc982a39 * 0.01 / 2.0, arg6_m3c2b488abc982a39 * 0.01, arg7_m3c2b488abc982a39 * 0.01 / 2.0);
         int local16_2_m3c2b488abc982a39 = 10;
         int local17_3_m3c2b488abc982a39 = 40;
         local15_1_m3c2b488abc982a39.setLifetime(arg1_m3c2b488abc982a39.random.nextInt(30) + 10);
         return local15_1_m3c2b488abc982a39;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class WaxOnProvider implements ParticleProvider<SimpleParticleType> {
      private final double SPEED_FACTOR = 0.01;
      private final SpriteSet sprite;

      public WaxOnProvider(SpriteSet arg0_m8cdbfd7492a04ff1) {
         this.sprite = arg0_m8cdbfd7492a04ff1;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m5219fc67875fb44e,
         ClientLevel arg1_m5219fc67875fb44e,
         double arg2_m5219fc67875fb44e,
         double arg3_m5219fc67875fb44e,
         double arg4_m5219fc67875fb44e,
         double arg5_m5219fc67875fb44e,
         double arg6_m5219fc67875fb44e,
         double arg7_m5219fc67875fb44e
      ) {
         GlowParticle local15_1_m5219fc67875fb44e = new GlowParticle(
            arg1_m5219fc67875fb44e, arg2_m5219fc67875fb44e, arg3_m5219fc67875fb44e, arg4_m5219fc67875fb44e, 0.0, 0.0, 0.0, this.sprite
         );
         local15_1_m5219fc67875fb44e.setColor(0.91F, 0.55F, 0.08F);
         local15_1_m5219fc67875fb44e.setParticleSpeed(arg5_m5219fc67875fb44e * 0.01 / 2.0, arg6_m5219fc67875fb44e * 0.01, arg7_m5219fc67875fb44e * 0.01 / 2.0);
         int local16_2_m5219fc67875fb44e = 10;
         int local17_3_m5219fc67875fb44e = 40;
         local15_1_m5219fc67875fb44e.setLifetime(arg1_m5219fc67875fb44e.random.nextInt(30) + 10);
         return local15_1_m5219fc67875fb44e;
      }
   }
}
