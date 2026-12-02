package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FallingLeavesParticle extends TextureSheetParticle {
   private static final float ACCELERATION_SCALE = 0.0025F;
   private static final int INITIAL_LIFETIME = 300;
   private static final int CURVE_ENDPOINT_TIME = 300;
   private float rotSpeed;
   private final float particleRandom;
   private final float spinAcceleration;
   private final float windBig;
   private boolean swirl;
   private boolean flowAway;
   private double xaFlowScale;
   private double zaFlowScale;
   private double swirlPeriod;

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   protected FallingLeavesParticle(
      ClientLevel arg0_me6d7ea6789bf57ea,
      double arg1_me6d7ea6789bf57ea,
      double arg2_me6d7ea6789bf57ea,
      double arg3_me6d7ea6789bf57ea,
      SpriteSet arg4_me6d7ea6789bf57ea,
      float arg5_me6d7ea6789bf57ea,
      float arg6_me6d7ea6789bf57ea,
      boolean arg7_me6d7ea6789bf57ea,
      boolean arg8_me6d7ea6789bf57ea,
      float arg9_me6d7ea6789bf57ea,
      float arg10_me6d7ea6789bf57ea
   ) {
      super(arg0_me6d7ea6789bf57ea, arg1_me6d7ea6789bf57ea, arg2_me6d7ea6789bf57ea, arg3_me6d7ea6789bf57ea);
      this.setSprite(arg4_me6d7ea6789bf57ea.get(this.random.nextInt(12), 12));
      this.rotSpeed = (float)Math.toRadians(this.random.nextBoolean() ? -30.0 : 30.0);
      this.particleRandom = this.random.nextFloat();
      this.spinAcceleration = (float)Math.toRadians(this.random.nextBoolean() ? -5.0 : 5.0);
      this.windBig = arg6_me6d7ea6789bf57ea;
      this.swirl = arg7_me6d7ea6789bf57ea;
      this.flowAway = arg8_me6d7ea6789bf57ea;
      this.lifetime = 300;
      this.gravity = arg5_me6d7ea6789bf57ea * 1.2F * 0.0025F;
      float local15_7_me6d7ea6789bf57ea = arg9_me6d7ea6789bf57ea * (this.random.nextBoolean() ? 0.05F : 0.075F);
      this.quadSize = local15_7_me6d7ea6789bf57ea;
      this.setSize(local15_7_me6d7ea6789bf57ea, local15_7_me6d7ea6789bf57ea);
      this.friction = 1.0F;
      this.yd = -arg10_me6d7ea6789bf57ea;
      this.xaFlowScale = Math.cos(Math.toRadians(this.particleRandom * 60.0F)) * this.windBig;
      this.zaFlowScale = Math.sin(Math.toRadians(this.particleRandom * 60.0F)) * this.windBig;
      this.swirlPeriod = Math.toRadians(1000.0F + this.particleRandom * 3000.0F);
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.lifetime-- <= 0) {
         this.remove();
      }

      if (!this.removed) {
         float local1_2_mca46a234ef62fc32 = 300 - this.lifetime;
         float local2_3_mca46a234ef62fc32 = Math.min(local1_2_mca46a234ef62fc32 / 300.0F, 1.0F);
         double local3_4_mca46a234ef62fc32 = 0.0;
         double local5_5_mca46a234ef62fc32 = 0.0;
         if (this.flowAway) {
            local3_4_mca46a234ef62fc32 += this.xaFlowScale * Math.pow(local2_3_mca46a234ef62fc32, 1.25);
            local5_5_mca46a234ef62fc32 += this.zaFlowScale * Math.pow(local2_3_mca46a234ef62fc32, 1.25);
         }

         if (this.swirl) {
            local3_4_mca46a234ef62fc32 += local2_3_mca46a234ef62fc32 * Math.cos(local2_3_mca46a234ef62fc32 * this.swirlPeriod) * this.windBig;
            local5_5_mca46a234ef62fc32 += local2_3_mca46a234ef62fc32 * Math.sin(local2_3_mca46a234ef62fc32 * this.swirlPeriod) * this.windBig;
         }

         this.xd += local3_4_mca46a234ef62fc32 * 0.0025F;
         this.zd += local5_5_mca46a234ef62fc32 * 0.0025F;
         this.yd = this.yd - this.gravity;
         this.rotSpeed = this.rotSpeed + this.spinAcceleration / 20.0F;
         this.oRoll = this.roll;
         this.roll = this.roll + this.rotSpeed / 20.0F;
         this.move(this.xd, this.yd, this.zd);
         if (this.onGround || this.lifetime < 299 && (this.xd == 0.0 || this.zd == 0.0)) {
            this.remove();
         }

         if (!this.removed) {
            this.xd = this.xd * this.friction;
            this.yd = this.yd * this.friction;
            this.zd = this.zd * this.friction;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class CherryProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public CherryProvider(SpriteSet arg0_m1027e9afe8ff42e4) {
         this.sprites = arg0_m1027e9afe8ff42e4;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mf265a3fa1bea9654,
         ClientLevel arg1_mf265a3fa1bea9654,
         double arg2_mf265a3fa1bea9654,
         double arg3_mf265a3fa1bea9654,
         double arg4_mf265a3fa1bea9654,
         double arg5_mf265a3fa1bea9654,
         double arg6_mf265a3fa1bea9654,
         double arg7_mf265a3fa1bea9654
      ) {
         return new FallingLeavesParticle(
            arg1_mf265a3fa1bea9654, arg2_mf265a3fa1bea9654, arg3_mf265a3fa1bea9654, arg4_mf265a3fa1bea9654, this.sprites, 0.25F, 2.0F, false, true, 1.0F, 0.0F
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class PaleOakProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m87c5dff3494d20c5,
         ClientLevel arg1_m87c5dff3494d20c5,
         double arg2_m87c5dff3494d20c5,
         double arg3_m87c5dff3494d20c5,
         double arg4_m87c5dff3494d20c5,
         double arg5_m87c5dff3494d20c5,
         double arg6_m87c5dff3494d20c5,
         double arg7_m87c5dff3494d20c5
      ) {
         return new FallingLeavesParticle(
            arg1_m87c5dff3494d20c5,
            arg2_m87c5dff3494d20c5,
            arg3_m87c5dff3494d20c5,
            arg4_m87c5dff3494d20c5,
            this.sprites,
            0.07F,
            10.0F,
            true,
            false,
            2.0F,
            0.021F
         );
      }

      public PaleOakProvider(SpriteSet arg0_md01135eb82f74f24) {
         this.sprites = arg0_md01135eb82f74f24;
      }
   }
}
