package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerCloudParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   PlayerCloudParticle(
      ClientLevel arg0_m03b417c7ae82bc88,
      double arg1_m03b417c7ae82bc88,
      double arg2_m03b417c7ae82bc88,
      double arg3_m03b417c7ae82bc88,
      double arg4_m03b417c7ae82bc88,
      double arg5_m03b417c7ae82bc88,
      double arg6_m03b417c7ae82bc88,
      SpriteSet arg7_m03b417c7ae82bc88
   ) {
      super(arg0_m03b417c7ae82bc88, arg1_m03b417c7ae82bc88, arg2_m03b417c7ae82bc88, arg3_m03b417c7ae82bc88, 0.0, 0.0, 0.0);
      this.friction = 0.96F;
      this.sprites = arg7_m03b417c7ae82bc88;
      float local15_1_m03b417c7ae82bc88 = 2.5F;
      this.xd *= 0.1F;
      this.yd *= 0.1F;
      this.zd *= 0.1F;
      this.xd += arg4_m03b417c7ae82bc88;
      this.yd += arg5_m03b417c7ae82bc88;
      this.zd += arg6_m03b417c7ae82bc88;
      float local16_2_m03b417c7ae82bc88 = 1.0F - (float)(Math.random() * 0.3F);
      this.rCol = local16_2_m03b417c7ae82bc88;
      this.gCol = local16_2_m03b417c7ae82bc88;
      this.bCol = local16_2_m03b417c7ae82bc88;
      this.quadSize *= 1.875F;
      int local17_3_m03b417c7ae82bc88 = (int)(8.0 / (Math.random() * 0.8 + 0.3));
      this.lifetime = (int)Math.max(local17_3_m03b417c7ae82bc88 * 2.5F, 1.0F);
      this.hasPhysics = false;
      this.setSpriteFromAge(arg7_m03b417c7ae82bc88);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.removed) {
         this.setSpriteFromAge(this.sprites);
         Player local1_1_m790fe401d806c942 = this.level.getNearestPlayer(this.x, this.y, this.z, 2.0, false);
         if (local1_1_m790fe401d806c942 != null) {
            double local2_2_m790fe401d806c942 = local1_1_m790fe401d806c942.getY();
            if (this.y > local2_2_m790fe401d806c942) {
               this.y = this.y + (local2_2_m790fe401d806c942 - this.y) * 0.2;
               this.yd = this.yd + (local1_1_m790fe401d806c942.getDeltaMovement().y - this.yd) * 0.2;
               this.setPos(this.x, this.y, this.z);
            }
         }
      }
   }

   @Override
   public float getQuadSize(float arg0_mc26391e6a73c7c6c) {
      return this.quadSize * Mth.clamp((this.age + arg0_mc26391e6a73c7c6c) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_ma5f78c68af12c0f8) {
         this.sprites = arg0_ma5f78c68af12c0f8;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mf60f280e4196650f,
         ClientLevel arg1_mf60f280e4196650f,
         double arg2_mf60f280e4196650f,
         double arg3_mf60f280e4196650f,
         double arg4_mf60f280e4196650f,
         double arg5_mf60f280e4196650f,
         double arg6_mf60f280e4196650f,
         double arg7_mf60f280e4196650f
      ) {
         return new PlayerCloudParticle(
            arg1_mf60f280e4196650f,
            arg2_mf60f280e4196650f,
            arg3_mf60f280e4196650f,
            arg4_mf60f280e4196650f,
            arg5_mf60f280e4196650f,
            arg6_mf60f280e4196650f,
            arg7_mf60f280e4196650f,
            this.sprites
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SneezeProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_mc6d7d1a2b2575c41,
         ClientLevel arg1_mc6d7d1a2b2575c41,
         double arg2_mc6d7d1a2b2575c41,
         double arg3_mc6d7d1a2b2575c41,
         double arg4_mc6d7d1a2b2575c41,
         double arg5_mc6d7d1a2b2575c41,
         double arg6_mc6d7d1a2b2575c41,
         double arg7_mc6d7d1a2b2575c41
      ) {
         Particle local15_1_mc6d7d1a2b2575c41 = new PlayerCloudParticle(
            arg1_mc6d7d1a2b2575c41,
            arg2_mc6d7d1a2b2575c41,
            arg3_mc6d7d1a2b2575c41,
            arg4_mc6d7d1a2b2575c41,
            arg5_mc6d7d1a2b2575c41,
            arg6_mc6d7d1a2b2575c41,
            arg7_mc6d7d1a2b2575c41,
            this.sprites
         );
         local15_1_mc6d7d1a2b2575c41.setColor(200.0F, 50.0F, 120.0F);
         local15_1_mc6d7d1a2b2575c41.setAlpha(0.4F);
         return local15_1_mc6d7d1a2b2575c41;
      }

      public SneezeProvider(SpriteSet arg0_m9ec6d399dcf43570) {
         this.sprites = arg0_m9ec6d399dcf43570;
      }
   }
}
