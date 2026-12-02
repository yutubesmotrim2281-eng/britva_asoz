package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class NoteParticle extends TextureSheetParticle {
   @Override
   public float getQuadSize(float arg0_mf2eabfcaca854cce) {
      return this.quadSize * Mth.clamp((this.age + arg0_mf2eabfcaca854cce) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   NoteParticle(
      ClientLevel arg0_m717f795b73d27b91,
      double arg1_m717f795b73d27b91,
      double arg2_m717f795b73d27b91,
      double arg3_m717f795b73d27b91,
      double arg4_m717f795b73d27b91
   ) {
      super(arg0_m717f795b73d27b91, arg1_m717f795b73d27b91, arg2_m717f795b73d27b91, arg3_m717f795b73d27b91, 0.0, 0.0, 0.0);
      this.friction = 0.66F;
      this.speedUpWhenYMotionIsBlocked = true;
      this.xd *= 0.01F;
      this.yd *= 0.01F;
      this.zd *= 0.01F;
      this.yd += 0.2;
      this.rCol = Math.max(0.0F, Mth.sin(((float)arg4_m717f795b73d27b91 + 0.0F) * (float) (Math.PI * 2)) * 0.65F + 0.35F);
      this.gCol = Math.max(0.0F, Mth.sin(((float)arg4_m717f795b73d27b91 + 0.33333334F) * (float) (Math.PI * 2)) * 0.65F + 0.35F);
      this.bCol = Math.max(0.0F, Mth.sin(((float)arg4_m717f795b73d27b91 + 0.6666667F) * (float) (Math.PI * 2)) * 0.65F + 0.35F);
      this.quadSize *= 1.5F;
      this.lifetime = 6;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_m9fc51ccba682224f) {
         this.sprite = arg0_m9fc51ccba682224f;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mcf0ea0bd774906f4,
         ClientLevel arg1_mcf0ea0bd774906f4,
         double arg2_mcf0ea0bd774906f4,
         double arg3_mcf0ea0bd774906f4,
         double arg4_mcf0ea0bd774906f4,
         double arg5_mcf0ea0bd774906f4,
         double arg6_mcf0ea0bd774906f4,
         double arg7_mcf0ea0bd774906f4
      ) {
         NoteParticle local15_1_mcf0ea0bd774906f4 = new NoteParticle(
            arg1_mcf0ea0bd774906f4, arg2_mcf0ea0bd774906f4, arg3_mcf0ea0bd774906f4, arg4_mcf0ea0bd774906f4, arg5_mcf0ea0bd774906f4
         );
         local15_1_mcf0ea0bd774906f4.pickSprite(this.sprite);
         return local15_1_mcf0ea0bd774906f4;
      }
   }
}
