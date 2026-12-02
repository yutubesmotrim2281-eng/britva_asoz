package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SculkChargePopParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   @Override
   public int getLightColor(float arg0_m383a2811bccdef89) {
      return 240;
   }

   SculkChargePopParticle(
      ClientLevel arg0_m0d998dfed3fb40d1,
      double arg1_m0d998dfed3fb40d1,
      double arg2_m0d998dfed3fb40d1,
      double arg3_m0d998dfed3fb40d1,
      double arg4_m0d998dfed3fb40d1,
      double arg5_m0d998dfed3fb40d1,
      double arg6_m0d998dfed3fb40d1,
      SpriteSet arg7_m0d998dfed3fb40d1
   ) {
      super(
         arg0_m0d998dfed3fb40d1,
         arg1_m0d998dfed3fb40d1,
         arg2_m0d998dfed3fb40d1,
         arg3_m0d998dfed3fb40d1,
         arg4_m0d998dfed3fb40d1,
         arg5_m0d998dfed3fb40d1,
         arg6_m0d998dfed3fb40d1
      );
      this.friction = 0.96F;
      this.sprites = arg7_m0d998dfed3fb40d1;
      this.scale(1.0F);
      this.hasPhysics = false;
      this.setSpriteFromAge(arg7_m0d998dfed3fb40d1);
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
   public record Provider(SpriteSet sprite) implements ParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType arg0_m7996de7ab7664f60,
         ClientLevel arg1_m7996de7ab7664f60,
         double arg2_m7996de7ab7664f60,
         double arg3_m7996de7ab7664f60,
         double arg4_m7996de7ab7664f60,
         double arg5_m7996de7ab7664f60,
         double arg6_m7996de7ab7664f60,
         double arg7_m7996de7ab7664f60
      ) {
         SculkChargePopParticle local15_1_m7996de7ab7664f60 = new SculkChargePopParticle(
            arg1_m7996de7ab7664f60,
            arg2_m7996de7ab7664f60,
            arg3_m7996de7ab7664f60,
            arg4_m7996de7ab7664f60,
            arg5_m7996de7ab7664f60,
            arg6_m7996de7ab7664f60,
            arg7_m7996de7ab7664f60,
            this.sprite
         );
         local15_1_m7996de7ab7664f60.setAlpha(1.0F);
         local15_1_m7996de7ab7664f60.setParticleSpeed(arg5_m7996de7ab7664f60, arg6_m7996de7ab7664f60, arg7_m7996de7ab7664f60);
         local15_1_m7996de7ab7664f60.setLifetime(arg1_m7996de7ab7664f60.random.nextInt(4) + 6);
         return local15_1_m7996de7ab7664f60;
      }
   }
}
