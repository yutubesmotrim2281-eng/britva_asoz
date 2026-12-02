package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SoulParticle extends RisingParticle {
   private final SpriteSet sprites;
   protected boolean isGlowing;

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @Override
   public int getLightColor(float arg0_m9fac38d242e00da5) {
      return this.isGlowing ? 240 : super.getLightColor(arg0_m9fac38d242e00da5);
   }

   SoulParticle(
      ClientLevel arg0_m876c9f01436fff49,
      double arg1_m876c9f01436fff49,
      double arg2_m876c9f01436fff49,
      double arg3_m876c9f01436fff49,
      double arg4_m876c9f01436fff49,
      double arg5_m876c9f01436fff49,
      double arg6_m876c9f01436fff49,
      SpriteSet arg7_m876c9f01436fff49
   ) {
      super(
         arg0_m876c9f01436fff49,
         arg1_m876c9f01436fff49,
         arg2_m876c9f01436fff49,
         arg3_m876c9f01436fff49,
         arg4_m876c9f01436fff49,
         arg5_m876c9f01436fff49,
         arg6_m876c9f01436fff49
      );
      this.sprites = arg7_m876c9f01436fff49;
      this.scale(1.5F);
      this.setSpriteFromAge(arg7_m876c9f01436fff49);
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   @OnlyIn(Dist.CLIENT)
   public static class EmissiveProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public EmissiveProvider(SpriteSet arg0_m8e19a23f5e31888b) {
         this.sprite = arg0_m8e19a23f5e31888b;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m4999eaa9f9396605,
         ClientLevel arg1_m4999eaa9f9396605,
         double arg2_m4999eaa9f9396605,
         double arg3_m4999eaa9f9396605,
         double arg4_m4999eaa9f9396605,
         double arg5_m4999eaa9f9396605,
         double arg6_m4999eaa9f9396605,
         double arg7_m4999eaa9f9396605
      ) {
         SoulParticle local15_1_m4999eaa9f9396605 = new SoulParticle(
            arg1_m4999eaa9f9396605,
            arg2_m4999eaa9f9396605,
            arg3_m4999eaa9f9396605,
            arg4_m4999eaa9f9396605,
            arg5_m4999eaa9f9396605,
            arg6_m4999eaa9f9396605,
            arg7_m4999eaa9f9396605,
            this.sprite
         );
         local15_1_m4999eaa9f9396605.setAlpha(1.0F);
         local15_1_m4999eaa9f9396605.isGlowing = true;
         return local15_1_m4999eaa9f9396605;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_m394f0d9e6a24f79c) {
         this.sprite = arg0_m394f0d9e6a24f79c;
      }

      public Particle createParticle(
         SimpleParticleType arg0_md64473effbc42a14,
         ClientLevel arg1_md64473effbc42a14,
         double arg2_md64473effbc42a14,
         double arg3_md64473effbc42a14,
         double arg4_md64473effbc42a14,
         double arg5_md64473effbc42a14,
         double arg6_md64473effbc42a14,
         double arg7_md64473effbc42a14
      ) {
         SoulParticle local15_1_md64473effbc42a14 = new SoulParticle(
            arg1_md64473effbc42a14,
            arg2_md64473effbc42a14,
            arg3_md64473effbc42a14,
            arg4_md64473effbc42a14,
            arg5_md64473effbc42a14,
            arg6_md64473effbc42a14,
            arg7_md64473effbc42a14,
            this.sprite
         );
         local15_1_md64473effbc42a14.setAlpha(1.0F);
         return local15_1_md64473effbc42a14;
      }
   }
}
