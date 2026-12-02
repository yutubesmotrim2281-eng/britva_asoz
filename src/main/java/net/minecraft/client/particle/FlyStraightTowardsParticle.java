package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FlyStraightTowardsParticle extends TextureSheetParticle {
   private final double xStart;
   private final double yStart;
   private final double zStart;
   private final int startColor;
   private final int endColor;

   @Override
   public int getLightColor(float arg0_mf9f8374d49b2a2f0) {
      return 240;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float local1_2_m10bf17352bea927e = (float)this.age / this.lifetime;
         float local2_3_m10bf17352bea927e = 1.0F - local1_2_m10bf17352bea927e;
         this.x = this.xStart + this.xd * local2_3_m10bf17352bea927e;
         this.y = this.yStart + this.yd * local2_3_m10bf17352bea927e;
         this.z = this.zStart + this.zd * local2_3_m10bf17352bea927e;
         int local3_4_m10bf17352bea927e = ARGB.lerp(local1_2_m10bf17352bea927e, this.startColor, this.endColor);
         this.setColor(
            ARGB.red(local3_4_m10bf17352bea927e) / 255.0F, ARGB.green(local3_4_m10bf17352bea927e) / 255.0F, ARGB.blue(local3_4_m10bf17352bea927e) / 255.0F
         );
         this.setAlpha(ARGB.alpha(local3_4_m10bf17352bea927e) / 255.0F);
      }
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void move(double arg0_m3df341a958a74aa5, double arg1_m3df341a958a74aa5, double arg2_m3df341a958a74aa5) {
   }

   FlyStraightTowardsParticle(
      ClientLevel arg0_m3e2391ad958cfae3,
      double arg1_m3e2391ad958cfae3,
      double arg2_m3e2391ad958cfae3,
      double arg3_m3e2391ad958cfae3,
      double arg4_m3e2391ad958cfae3,
      double arg5_m3e2391ad958cfae3,
      double arg6_m3e2391ad958cfae3,
      int arg7_m3e2391ad958cfae3,
      int arg8_m3e2391ad958cfae3
   ) {
      super(arg0_m3e2391ad958cfae3, arg1_m3e2391ad958cfae3, arg2_m3e2391ad958cfae3, arg3_m3e2391ad958cfae3);
      this.xd = arg4_m3e2391ad958cfae3;
      this.yd = arg5_m3e2391ad958cfae3;
      this.zd = arg6_m3e2391ad958cfae3;
      this.xStart = arg1_m3e2391ad958cfae3;
      this.yStart = arg2_m3e2391ad958cfae3;
      this.zStart = arg3_m3e2391ad958cfae3;
      this.xo = arg1_m3e2391ad958cfae3 + arg4_m3e2391ad958cfae3;
      this.yo = arg2_m3e2391ad958cfae3 + arg5_m3e2391ad958cfae3;
      this.zo = arg3_m3e2391ad958cfae3 + arg6_m3e2391ad958cfae3;
      this.x = this.xo;
      this.y = this.yo;
      this.z = this.zo;
      this.quadSize = 0.1F * (this.random.nextFloat() * 0.5F + 0.2F);
      this.hasPhysics = false;
      this.lifetime = (int)(Math.random() * 5.0) + 25;
      this.startColor = arg7_m3e2391ad958cfae3;
      this.endColor = arg8_m3e2391ad958cfae3;
   }

   @OnlyIn(Dist.CLIENT)
   public static class OminousSpawnProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public OminousSpawnProvider(SpriteSet arg0_m90348497eae4b628) {
         this.sprite = arg0_m90348497eae4b628;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mbd84ccd91680e4ac,
         ClientLevel arg1_mbd84ccd91680e4ac,
         double arg2_mbd84ccd91680e4ac,
         double arg3_mbd84ccd91680e4ac,
         double arg4_mbd84ccd91680e4ac,
         double arg5_mbd84ccd91680e4ac,
         double arg6_mbd84ccd91680e4ac,
         double arg7_mbd84ccd91680e4ac
      ) {
         FlyStraightTowardsParticle local15_1_mbd84ccd91680e4ac = new FlyStraightTowardsParticle(
            arg1_mbd84ccd91680e4ac,
            arg2_mbd84ccd91680e4ac,
            arg3_mbd84ccd91680e4ac,
            arg4_mbd84ccd91680e4ac,
            arg5_mbd84ccd91680e4ac,
            arg6_mbd84ccd91680e4ac,
            arg7_mbd84ccd91680e4ac,
            -12210434,
            -1
         );
         local15_1_mbd84ccd91680e4ac.scale(Mth.randomBetween(arg1_mbd84ccd91680e4ac.getRandom(), 3.0F, 5.0F));
         local15_1_mbd84ccd91680e4ac.pickSprite(this.sprite);
         return local15_1_mbd84ccd91680e4ac;
      }
   }
}
