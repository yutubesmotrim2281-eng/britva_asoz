package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FlameParticle extends RisingParticle {
   FlameParticle(
      ClientLevel arg0_md6a84640cc5c8886,
      double arg1_md6a84640cc5c8886,
      double arg2_md6a84640cc5c8886,
      double arg3_md6a84640cc5c8886,
      double arg4_md6a84640cc5c8886,
      double arg5_md6a84640cc5c8886,
      double arg6_md6a84640cc5c8886
   ) {
      super(
         arg0_md6a84640cc5c8886,
         arg1_md6a84640cc5c8886,
         arg2_md6a84640cc5c8886,
         arg3_md6a84640cc5c8886,
         arg4_md6a84640cc5c8886,
         arg5_md6a84640cc5c8886,
         arg6_md6a84640cc5c8886
      );
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void move(double arg0_ma740edf6e8868c5a, double arg1_ma740edf6e8868c5a, double arg2_ma740edf6e8868c5a) {
      this.setBoundingBox(this.getBoundingBox().move(arg0_ma740edf6e8868c5a, arg1_ma740edf6e8868c5a, arg2_ma740edf6e8868c5a));
      this.setLocationFromBoundingbox();
   }

   @Override
   public int getLightColor(float arg0_mea1110805611a15b) {
      float local2_1_mea1110805611a15b = (this.age + arg0_mea1110805611a15b) / this.lifetime;
      local2_1_mea1110805611a15b = Mth.clamp(local2_1_mea1110805611a15b, 0.0F, 1.0F);
      int local3_2_mea1110805611a15b = super.getLightColor(arg0_mea1110805611a15b);
      int local4_3_mea1110805611a15b = local3_2_mea1110805611a15b & 0xFF;
      int local5_4_mea1110805611a15b = local3_2_mea1110805611a15b >> 16 & 0xFF;
      local4_3_mea1110805611a15b += (int)(local2_1_mea1110805611a15b * 15.0F * 16.0F);
      if (local4_3_mea1110805611a15b > 240) {
         local4_3_mea1110805611a15b = 240;
      }

      return local4_3_mea1110805611a15b | local5_4_mea1110805611a15b << 16;
   }

   @Override
   public float getQuadSize(float arg0_m2e7fe66c244d6d2a) {
      float local2_1_m2e7fe66c244d6d2a = (this.age + arg0_m2e7fe66c244d6d2a) / this.lifetime;
      return this.quadSize * (1.0F - local2_1_m2e7fe66c244d6d2a * local2_1_m2e7fe66c244d6d2a * 0.5F);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_m7f40b47595909009) {
         this.sprite = arg0_m7f40b47595909009;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m8e654e87335dddd6,
         ClientLevel arg1_m8e654e87335dddd6,
         double arg2_m8e654e87335dddd6,
         double arg3_m8e654e87335dddd6,
         double arg4_m8e654e87335dddd6,
         double arg5_m8e654e87335dddd6,
         double arg6_m8e654e87335dddd6,
         double arg7_m8e654e87335dddd6
      ) {
         FlameParticle local15_1_m8e654e87335dddd6 = new FlameParticle(
            arg1_m8e654e87335dddd6,
            arg2_m8e654e87335dddd6,
            arg3_m8e654e87335dddd6,
            arg4_m8e654e87335dddd6,
            arg5_m8e654e87335dddd6,
            arg6_m8e654e87335dddd6,
            arg7_m8e654e87335dddd6
         );
         local15_1_m8e654e87335dddd6.pickSprite(this.sprite);
         return local15_1_m8e654e87335dddd6;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SmallFlameProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_m62e2e84076093457,
         ClientLevel arg1_m62e2e84076093457,
         double arg2_m62e2e84076093457,
         double arg3_m62e2e84076093457,
         double arg4_m62e2e84076093457,
         double arg5_m62e2e84076093457,
         double arg6_m62e2e84076093457,
         double arg7_m62e2e84076093457
      ) {
         FlameParticle local15_1_m62e2e84076093457 = new FlameParticle(
            arg1_m62e2e84076093457,
            arg2_m62e2e84076093457,
            arg3_m62e2e84076093457,
            arg4_m62e2e84076093457,
            arg5_m62e2e84076093457,
            arg6_m62e2e84076093457,
            arg7_m62e2e84076093457
         );
         local15_1_m62e2e84076093457.pickSprite(this.sprite);
         local15_1_m62e2e84076093457.scale(0.5F);
         return local15_1_m62e2e84076093457;
      }

      public SmallFlameProvider(SpriteSet arg0_m30b4ca2e4839c2d5) {
         this.sprite = arg0_m30b4ca2e4839c2d5;
      }
   }
}
