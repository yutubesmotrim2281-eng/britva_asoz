package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BaseAshSmokeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   @Override
   public float getQuadSize(float arg0_m45897feab9afd7e3) {
      return this.quadSize * Mth.clamp((this.age + arg0_m45897feab9afd7e3) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   protected BaseAshSmokeParticle(
      ClientLevel arg0_m6191fa234a56119b,
      double arg1_m6191fa234a56119b,
      double arg2_m6191fa234a56119b,
      double arg3_m6191fa234a56119b,
      float arg4_m6191fa234a56119b,
      float arg5_m6191fa234a56119b,
      float arg6_m6191fa234a56119b,
      double arg7_m6191fa234a56119b,
      double arg8_m6191fa234a56119b,
      double arg9_m6191fa234a56119b,
      float arg10_m6191fa234a56119b,
      SpriteSet arg11_m6191fa234a56119b,
      float arg12_m6191fa234a56119b,
      int arg13_m6191fa234a56119b,
      float arg14_m6191fa234a56119b,
      boolean arg15_m6191fa234a56119b
   ) {
      super(arg0_m6191fa234a56119b, arg1_m6191fa234a56119b, arg2_m6191fa234a56119b, arg3_m6191fa234a56119b, 0.0, 0.0, 0.0);
      this.friction = 0.96F;
      this.gravity = arg14_m6191fa234a56119b;
      this.speedUpWhenYMotionIsBlocked = true;
      this.sprites = arg11_m6191fa234a56119b;
      this.xd *= arg4_m6191fa234a56119b;
      this.yd *= arg5_m6191fa234a56119b;
      this.zd *= arg6_m6191fa234a56119b;
      this.xd += arg7_m6191fa234a56119b;
      this.yd += arg8_m6191fa234a56119b;
      this.zd += arg9_m6191fa234a56119b;
      float local23_1_m6191fa234a56119b = arg0_m6191fa234a56119b.random.nextFloat() * arg12_m6191fa234a56119b;
      this.rCol = local23_1_m6191fa234a56119b;
      this.gCol = local23_1_m6191fa234a56119b;
      this.bCol = local23_1_m6191fa234a56119b;
      this.quadSize *= 0.75F * arg10_m6191fa234a56119b;
      this.lifetime = (int)(arg13_m6191fa234a56119b / (arg0_m6191fa234a56119b.random.nextFloat() * 0.8 + 0.2) * arg10_m6191fa234a56119b);
      this.lifetime = Math.max(this.lifetime, 1);
      this.setSpriteFromAge(arg11_m6191fa234a56119b);
      this.hasPhysics = arg15_m6191fa234a56119b;
   }
}
