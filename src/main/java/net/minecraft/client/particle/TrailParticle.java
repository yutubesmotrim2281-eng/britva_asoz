package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TrailParticle extends TextureSheetParticle {
   private final Vec3 target;

   TrailParticle(
      ClientLevel arg0_m0681b4c57d02f3a6,
      double arg1_m0681b4c57d02f3a6,
      double arg2_m0681b4c57d02f3a6,
      double arg3_m0681b4c57d02f3a6,
      double arg4_m0681b4c57d02f3a6,
      double arg5_m0681b4c57d02f3a6,
      double arg6_m0681b4c57d02f3a6,
      Vec3 arg7_m0681b4c57d02f3a6,
      int arg8_m0681b4c57d02f3a6
   ) {
      super(
         arg0_m0681b4c57d02f3a6,
         arg1_m0681b4c57d02f3a6,
         arg2_m0681b4c57d02f3a6,
         arg3_m0681b4c57d02f3a6,
         arg4_m0681b4c57d02f3a6,
         arg5_m0681b4c57d02f3a6,
         arg6_m0681b4c57d02f3a6
      );
      arg8_m0681b4c57d02f3a6 = ARGB.scaleRGB(
         arg8_m0681b4c57d02f3a6, 0.875F + this.random.nextFloat() * 0.25F, 0.875F + this.random.nextFloat() * 0.25F, 0.875F + this.random.nextFloat() * 0.25F
      );
      this.rCol = ARGB.red(arg8_m0681b4c57d02f3a6) / 255.0F;
      this.gCol = ARGB.green(arg8_m0681b4c57d02f3a6) / 255.0F;
      this.bCol = ARGB.blue(arg8_m0681b4c57d02f3a6) / 255.0F;
      this.quadSize = 0.26F;
      this.target = arg7_m0681b4c57d02f3a6;
   }

   @Override
   public int getLightColor(float arg0_m1194f996e15cc48a) {
      return 15728880;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         int local1_2_m75d08e4558e56323 = this.lifetime - this.age;
         double local2_3_m75d08e4558e56323 = 1.0 / local1_2_m75d08e4558e56323;
         this.x = Mth.lerp(local2_3_m75d08e4558e56323, this.x, this.target.x());
         this.y = Mth.lerp(local2_3_m75d08e4558e56323, this.y, this.target.y());
         this.z = Mth.lerp(local2_3_m75d08e4558e56323, this.z, this.target.z());
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<TrailParticleOption> {
      private final SpriteSet sprite;

      public Particle createParticle(
         TrailParticleOption arg0_mbed2615cd5c6ccfa,
         ClientLevel arg1_mbed2615cd5c6ccfa,
         double arg2_mbed2615cd5c6ccfa,
         double arg3_mbed2615cd5c6ccfa,
         double arg4_mbed2615cd5c6ccfa,
         double arg5_mbed2615cd5c6ccfa,
         double arg6_mbed2615cd5c6ccfa,
         double arg7_mbed2615cd5c6ccfa
      ) {
         TrailParticle local15_1_mbed2615cd5c6ccfa = new TrailParticle(
            arg1_mbed2615cd5c6ccfa,
            arg2_mbed2615cd5c6ccfa,
            arg3_mbed2615cd5c6ccfa,
            arg4_mbed2615cd5c6ccfa,
            arg5_mbed2615cd5c6ccfa,
            arg6_mbed2615cd5c6ccfa,
            arg7_mbed2615cd5c6ccfa,
            arg0_mbed2615cd5c6ccfa.target(),
            arg0_mbed2615cd5c6ccfa.color()
         );
         local15_1_mbed2615cd5c6ccfa.pickSprite(this.sprite);
         local15_1_mbed2615cd5c6ccfa.setLifetime(arg0_mbed2615cd5c6ccfa.duration());
         return local15_1_mbed2615cd5c6ccfa;
      }

      public Provider(SpriteSet arg0_m7519c6154ea45728) {
         this.sprite = arg0_m7519c6154ea45728;
      }
   }
}
