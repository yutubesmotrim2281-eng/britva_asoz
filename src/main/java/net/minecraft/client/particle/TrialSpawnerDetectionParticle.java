package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TrialSpawnerDetectionParticle extends TextureSheetParticle {
   private final SpriteSet sprites;
   private static final int BASE_LIFETIME = 8;

   protected TrialSpawnerDetectionParticle(
      ClientLevel arg0_m6e8d4eab588b32c0,
      double arg1_m6e8d4eab588b32c0,
      double arg2_m6e8d4eab588b32c0,
      double arg3_m6e8d4eab588b32c0,
      double arg4_m6e8d4eab588b32c0,
      double arg5_m6e8d4eab588b32c0,
      double arg6_m6e8d4eab588b32c0,
      float arg7_m6e8d4eab588b32c0,
      SpriteSet arg8_m6e8d4eab588b32c0
   ) {
      super(arg0_m6e8d4eab588b32c0, arg1_m6e8d4eab588b32c0, arg2_m6e8d4eab588b32c0, arg3_m6e8d4eab588b32c0, 0.0, 0.0, 0.0);
      this.sprites = arg8_m6e8d4eab588b32c0;
      this.friction = 0.96F;
      this.gravity = -0.1F;
      this.speedUpWhenYMotionIsBlocked = true;
      this.xd *= 0.0;
      this.yd *= 0.9;
      this.zd *= 0.0;
      this.xd += arg4_m6e8d4eab588b32c0;
      this.yd += arg5_m6e8d4eab588b32c0;
      this.zd += arg6_m6e8d4eab588b32c0;
      this.quadSize *= 0.75F * arg7_m6e8d4eab588b32c0;
      this.lifetime = (int)(8.0F / Mth.randomBetween(this.random, 0.5F, 1.0F) * arg7_m6e8d4eab588b32c0);
      this.lifetime = Math.max(this.lifetime, 1);
      this.setSpriteFromAge(arg8_m6e8d4eab588b32c0);
      this.hasPhysics = true;
   }

   @Override
   public int getLightColor(float arg0_m89013ab8d8830e76) {
      return 240;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   @Override
   public float getQuadSize(float arg0_m895a781502195c90) {
      return this.quadSize * Mth.clamp((this.age + arg0_m895a781502195c90) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public SingleQuadParticle.FacingCameraMode getFacingCameraMode() {
      return SingleQuadParticle.FacingCameraMode.LOOKAT_Y;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_mfc93ac76a616c975,
         ClientLevel arg1_mfc93ac76a616c975,
         double arg2_mfc93ac76a616c975,
         double arg3_mfc93ac76a616c975,
         double arg4_mfc93ac76a616c975,
         double arg5_mfc93ac76a616c975,
         double arg6_mfc93ac76a616c975,
         double arg7_mfc93ac76a616c975
      ) {
         return new TrialSpawnerDetectionParticle(
            arg1_mfc93ac76a616c975,
            arg2_mfc93ac76a616c975,
            arg3_mfc93ac76a616c975,
            arg4_mfc93ac76a616c975,
            arg5_mfc93ac76a616c975,
            arg6_mfc93ac76a616c975,
            arg7_mfc93ac76a616c975,
            1.5F,
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_m4eb201ba269e64ea) {
         this.sprites = arg0_m4eb201ba269e64ea;
      }
   }
}
