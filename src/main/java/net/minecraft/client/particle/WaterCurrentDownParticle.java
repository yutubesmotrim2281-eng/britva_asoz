package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WaterCurrentDownParticle extends TextureSheetParticle {
   private float angle;

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float local1_2_mc3ad043aedf76759 = 0.6F;
         this.xd = this.xd + 0.6F * Mth.cos(this.angle);
         this.zd = this.zd + 0.6F * Mth.sin(this.angle);
         this.xd *= 0.07;
         this.zd *= 0.07;
         this.move(this.xd, this.yd, this.zd);
         if (!this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is(FluidTags.WATER) || this.onGround) {
            this.remove();
         }

         this.angle += 0.08F;
      }
   }

   WaterCurrentDownParticle(ClientLevel arg0_md0b6d613d614271f, double arg1_md0b6d613d614271f, double arg2_md0b6d613d614271f, double arg3_md0b6d613d614271f) {
      super(arg0_md0b6d613d614271f, arg1_md0b6d613d614271f, arg2_md0b6d613d614271f, arg3_md0b6d613d614271f);
      this.lifetime = (int)(Math.random() * 60.0) + 30;
      this.hasPhysics = false;
      this.xd = 0.0;
      this.yd = -0.05;
      this.zd = 0.0;
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.2F);
      this.gravity = 0.002F;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_m793d586fed1d3ac3) {
         this.sprite = arg0_m793d586fed1d3ac3;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m0e43c8080d0587ca,
         ClientLevel arg1_m0e43c8080d0587ca,
         double arg2_m0e43c8080d0587ca,
         double arg3_m0e43c8080d0587ca,
         double arg4_m0e43c8080d0587ca,
         double arg5_m0e43c8080d0587ca,
         double arg6_m0e43c8080d0587ca,
         double arg7_m0e43c8080d0587ca
      ) {
         WaterCurrentDownParticle local15_1_m0e43c8080d0587ca = new WaterCurrentDownParticle(
            arg1_m0e43c8080d0587ca, arg2_m0e43c8080d0587ca, arg3_m0e43c8080d0587ca, arg4_m0e43c8080d0587ca
         );
         local15_1_m0e43c8080d0587ca.pickSprite(this.sprite);
         return local15_1_m0e43c8080d0587ca;
      }
   }
}
