package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SculkChargeParticleOptions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SculkChargeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   @Override
   public int getLightColor(float arg0_m5670dd10e1a8739c) {
      return 240;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   SculkChargeParticle(
      ClientLevel arg0_mbca93519ac303746,
      double arg1_mbca93519ac303746,
      double arg2_mbca93519ac303746,
      double arg3_mbca93519ac303746,
      double arg4_mbca93519ac303746,
      double arg5_mbca93519ac303746,
      double arg6_mbca93519ac303746,
      SpriteSet arg7_mbca93519ac303746
   ) {
      super(
         arg0_mbca93519ac303746,
         arg1_mbca93519ac303746,
         arg2_mbca93519ac303746,
         arg3_mbca93519ac303746,
         arg4_mbca93519ac303746,
         arg5_mbca93519ac303746,
         arg6_mbca93519ac303746
      );
      this.friction = 0.96F;
      this.sprites = arg7_mbca93519ac303746;
      this.scale(1.5F);
      this.hasPhysics = false;
      this.setSpriteFromAge(arg7_mbca93519ac303746);
   }

   @OnlyIn(Dist.CLIENT)
   public record Provider(SpriteSet sprite) implements ParticleProvider<SculkChargeParticleOptions> {
      public Particle createParticle(
         SculkChargeParticleOptions arg0_m111fbe0d13a796cd,
         ClientLevel arg1_m111fbe0d13a796cd,
         double arg2_m111fbe0d13a796cd,
         double arg3_m111fbe0d13a796cd,
         double arg4_m111fbe0d13a796cd,
         double arg5_m111fbe0d13a796cd,
         double arg6_m111fbe0d13a796cd,
         double arg7_m111fbe0d13a796cd
      ) {
         SculkChargeParticle local15_1_m111fbe0d13a796cd = new SculkChargeParticle(
            arg1_m111fbe0d13a796cd,
            arg2_m111fbe0d13a796cd,
            arg3_m111fbe0d13a796cd,
            arg4_m111fbe0d13a796cd,
            arg5_m111fbe0d13a796cd,
            arg6_m111fbe0d13a796cd,
            arg7_m111fbe0d13a796cd,
            this.sprite
         );
         local15_1_m111fbe0d13a796cd.setAlpha(1.0F);
         local15_1_m111fbe0d13a796cd.setParticleSpeed(arg5_m111fbe0d13a796cd, arg6_m111fbe0d13a796cd, arg7_m111fbe0d13a796cd);
         local15_1_m111fbe0d13a796cd.oRoll = arg0_m111fbe0d13a796cd.roll();
         local15_1_m111fbe0d13a796cd.roll = arg0_m111fbe0d13a796cd.roll();
         local15_1_m111fbe0d13a796cd.setLifetime(arg1_m111fbe0d13a796cd.random.nextInt(12) + 8);
         return local15_1_m111fbe0d13a796cd;
      }
   }
}
