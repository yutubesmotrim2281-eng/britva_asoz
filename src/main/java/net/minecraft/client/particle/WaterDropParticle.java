package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WaterDropParticle extends TextureSheetParticle {
   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   protected WaterDropParticle(ClientLevel arg0_m46b0926536ea8fa9, double arg1_m46b0926536ea8fa9, double arg2_m46b0926536ea8fa9, double arg3_m46b0926536ea8fa9) {
      super(arg0_m46b0926536ea8fa9, arg1_m46b0926536ea8fa9, arg2_m46b0926536ea8fa9, arg3_m46b0926536ea8fa9, 0.0, 0.0, 0.0);
      this.xd *= 0.3F;
      this.yd = Math.random() * 0.2F + 0.1F;
      this.zd *= 0.3F;
      this.setSize(0.01F, 0.01F);
      this.gravity = 0.06F;
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.lifetime-- <= 0) {
         this.remove();
      } else {
         this.yd = this.yd - this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.98F;
         this.yd *= 0.98F;
         this.zd *= 0.98F;
         if (this.onGround) {
            if (Math.random() < 0.5) {
               this.remove();
            }

            this.xd *= 0.7F;
            this.zd *= 0.7F;
         }

         BlockPos local1_4_mfa769b6ffd03025e = BlockPos.containing(this.x, this.y, this.z);
         double local2_5_mfa769b6ffd03025e = Math.max(
            this.level
               .getBlockState(local1_4_mfa769b6ffd03025e)
               .getCollisionShape(this.level, local1_4_mfa769b6ffd03025e)
               .max(Direction.Axis.Y, this.x - local1_4_mfa769b6ffd03025e.getX(), this.z - local1_4_mfa769b6ffd03025e.getZ()),
            this.level.getFluidState(local1_4_mfa769b6ffd03025e).getHeight(this.level, local1_4_mfa769b6ffd03025e)
         );
         if (local2_5_mfa769b6ffd03025e > 0.0 && this.y < local1_4_mfa769b6ffd03025e.getY() + local2_5_mfa769b6ffd03025e) {
            this.remove();
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_m63a4d3639a1661bf) {
         this.sprite = arg0_m63a4d3639a1661bf;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m4d29456306313fab,
         ClientLevel arg1_m4d29456306313fab,
         double arg2_m4d29456306313fab,
         double arg3_m4d29456306313fab,
         double arg4_m4d29456306313fab,
         double arg5_m4d29456306313fab,
         double arg6_m4d29456306313fab,
         double arg7_m4d29456306313fab
      ) {
         WaterDropParticle local15_1_m4d29456306313fab = new WaterDropParticle(
            arg1_m4d29456306313fab, arg2_m4d29456306313fab, arg3_m4d29456306313fab, arg4_m4d29456306313fab
         );
         local15_1_m4d29456306313fab.pickSprite(this.sprite);
         return local15_1_m4d29456306313fab;
      }
   }
}
