package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AttackSweepParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   AttackSweepParticle(
      ClientLevel arg0_m12d7e8cc9296ab6c,
      double arg1_m12d7e8cc9296ab6c,
      double arg2_m12d7e8cc9296ab6c,
      double arg3_m12d7e8cc9296ab6c,
      double arg4_m12d7e8cc9296ab6c,
      SpriteSet arg5_m12d7e8cc9296ab6c
   ) {
      super(arg0_m12d7e8cc9296ab6c, arg1_m12d7e8cc9296ab6c, arg2_m12d7e8cc9296ab6c, arg3_m12d7e8cc9296ab6c, 0.0, 0.0, 0.0);
      this.sprites = arg5_m12d7e8cc9296ab6c;
      this.lifetime = 4;
      float local11_1_m12d7e8cc9296ab6c = this.random.nextFloat() * 0.6F + 0.4F;
      this.rCol = local11_1_m12d7e8cc9296ab6c;
      this.gCol = local11_1_m12d7e8cc9296ab6c;
      this.bCol = local11_1_m12d7e8cc9296ab6c;
      this.quadSize = 1.0F - (float)arg4_m12d7e8cc9296ab6c * 0.5F;
      this.setSpriteFromAge(arg5_m12d7e8cc9296ab6c);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public int getLightColor(float arg0_mc17bfe4643f03455) {
      return 15728880;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.sprites);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m480cfd8542f6844e,
         ClientLevel arg1_m480cfd8542f6844e,
         double arg2_m480cfd8542f6844e,
         double arg3_m480cfd8542f6844e,
         double arg4_m480cfd8542f6844e,
         double arg5_m480cfd8542f6844e,
         double arg6_m480cfd8542f6844e,
         double arg7_m480cfd8542f6844e
      ) {
         return new AttackSweepParticle(
            arg1_m480cfd8542f6844e, arg2_m480cfd8542f6844e, arg3_m480cfd8542f6844e, arg4_m480cfd8542f6844e, arg5_m480cfd8542f6844e, this.sprites
         );
      }

      public Provider(SpriteSet arg0_me03ad6ae2d5e4bff) {
         this.sprites = arg0_me03ad6ae2d5e4bff;
      }
   }
}
