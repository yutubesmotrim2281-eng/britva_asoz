package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LavaParticle extends TextureSheetParticle {
   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public int getLightColor(float arg0_m5ebe98437bf880d1) {
      int local2_1_m5ebe98437bf880d1 = super.getLightColor(arg0_m5ebe98437bf880d1);
      int local3_2_m5ebe98437bf880d1 = 240;
      int local4_3_m5ebe98437bf880d1 = local2_1_m5ebe98437bf880d1 >> 16 & 0xFF;
      return 240 | local4_3_m5ebe98437bf880d1 << 16;
   }

   LavaParticle(ClientLevel arg0_mbe29eaf44372277e, double arg1_mbe29eaf44372277e, double arg2_mbe29eaf44372277e, double arg3_mbe29eaf44372277e) {
      super(arg0_mbe29eaf44372277e, arg1_mbe29eaf44372277e, arg2_mbe29eaf44372277e, arg3_mbe29eaf44372277e, 0.0, 0.0, 0.0);
      this.gravity = 0.75F;
      this.friction = 0.999F;
      this.xd *= 0.8F;
      this.yd *= 0.8F;
      this.zd *= 0.8F;
      this.yd = this.random.nextFloat() * 0.4F + 0.05F;
      this.quadSize = this.quadSize * (this.random.nextFloat() * 2.0F + 0.2F);
      this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
   }

   @Override
   public float getQuadSize(float arg0_md80d483cf371be0e) {
      float local2_1_md80d483cf371be0e = (this.age + arg0_md80d483cf371be0e) / this.lifetime;
      return this.quadSize * (1.0F - local2_1_md80d483cf371be0e * local2_1_md80d483cf371be0e);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.removed) {
         float local1_1_ma2513dd7742a5122 = (float)this.age / this.lifetime;
         if (this.random.nextFloat() > local1_1_ma2513dd7742a5122) {
            this.level.addParticle(ParticleTypes.SMOKE, this.x, this.y, this.z, this.xd, this.yd, this.zd);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_md99df0194fe6b8ab,
         ClientLevel arg1_md99df0194fe6b8ab,
         double arg2_md99df0194fe6b8ab,
         double arg3_md99df0194fe6b8ab,
         double arg4_md99df0194fe6b8ab,
         double arg5_md99df0194fe6b8ab,
         double arg6_md99df0194fe6b8ab,
         double arg7_md99df0194fe6b8ab
      ) {
         LavaParticle local15_1_md99df0194fe6b8ab = new LavaParticle(
            arg1_md99df0194fe6b8ab, arg2_md99df0194fe6b8ab, arg3_md99df0194fe6b8ab, arg4_md99df0194fe6b8ab
         );
         local15_1_md99df0194fe6b8ab.pickSprite(this.sprite);
         return local15_1_md99df0194fe6b8ab;
      }

      public Provider(SpriteSet arg0_m04453508a607d858) {
         this.sprite = arg0_m04453508a607d858;
      }
   }
}
