package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ScalableParticleOptionsBase;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DustParticleBase<T extends ScalableParticleOptionsBase> extends TextureSheetParticle {
   private final SpriteSet sprites;

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public float getQuadSize(float arg0_m97650b0bab2e8f6e) {
      return this.quadSize * Mth.clamp((this.age + arg0_m97650b0bab2e8f6e) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   protected float randomizeColor(float arg0_m3a5b0790811af552, float arg1_m3a5b0790811af552) {
      return (this.random.nextFloat() * 0.2F + 0.8F) * arg0_m3a5b0790811af552 * arg1_m3a5b0790811af552;
   }

   protected DustParticleBase(
      ClientLevel arg0_m3794687323afb0fc,
      double arg1_m3794687323afb0fc,
      double arg2_m3794687323afb0fc,
      double arg3_m3794687323afb0fc,
      double arg4_m3794687323afb0fc,
      double arg5_m3794687323afb0fc,
      double arg6_m3794687323afb0fc,
      T arg7_m3794687323afb0fc,
      SpriteSet arg8_m3794687323afb0fc
   ) {
      super(
         arg0_m3794687323afb0fc,
         arg1_m3794687323afb0fc,
         arg2_m3794687323afb0fc,
         arg3_m3794687323afb0fc,
         arg4_m3794687323afb0fc,
         arg5_m3794687323afb0fc,
         arg6_m3794687323afb0fc
      );
      this.friction = 0.96F;
      this.speedUpWhenYMotionIsBlocked = true;
      this.sprites = arg8_m3794687323afb0fc;
      this.xd *= 0.1F;
      this.yd *= 0.1F;
      this.zd *= 0.1F;
      this.quadSize = this.quadSize * 0.75F * arg7_m3794687323afb0fc.getScale();
      int local16_1_m3794687323afb0fc = (int)(8.0 / (this.random.nextDouble() * 0.8 + 0.2));
      this.lifetime = (int)Math.max(local16_1_m3794687323afb0fc * arg7_m3794687323afb0fc.getScale(), 1.0F);
      this.setSpriteFromAge(arg8_m3794687323afb0fc);
   }
}
