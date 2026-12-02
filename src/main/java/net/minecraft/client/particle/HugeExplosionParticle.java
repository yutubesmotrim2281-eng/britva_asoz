package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HugeExplosionParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   @Override
   public int getLightColor(float arg0_m867403daff3e027d) {
      return 15728880;
   }

   protected HugeExplosionParticle(
      ClientLevel arg0_m4e907757ed13e920,
      double arg1_m4e907757ed13e920,
      double arg2_m4e907757ed13e920,
      double arg3_m4e907757ed13e920,
      double arg4_m4e907757ed13e920,
      SpriteSet arg5_m4e907757ed13e920
   ) {
      super(arg0_m4e907757ed13e920, arg1_m4e907757ed13e920, arg2_m4e907757ed13e920, arg3_m4e907757ed13e920, 0.0, 0.0, 0.0);
      this.lifetime = 6 + this.random.nextInt(4);
      float local11_1_m4e907757ed13e920 = this.random.nextFloat() * 0.6F + 0.4F;
      this.rCol = local11_1_m4e907757ed13e920;
      this.gCol = local11_1_m4e907757ed13e920;
      this.bCol = local11_1_m4e907757ed13e920;
      this.quadSize = 2.0F * (1.0F - (float)arg4_m4e907757ed13e920 * 0.5F);
      this.sprites = arg5_m4e907757ed13e920;
      this.setSpriteFromAge(arg5_m4e907757ed13e920);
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

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m8af311a0dad37dd3,
         ClientLevel arg1_m8af311a0dad37dd3,
         double arg2_m8af311a0dad37dd3,
         double arg3_m8af311a0dad37dd3,
         double arg4_m8af311a0dad37dd3,
         double arg5_m8af311a0dad37dd3,
         double arg6_m8af311a0dad37dd3,
         double arg7_m8af311a0dad37dd3
      ) {
         return new HugeExplosionParticle(
            arg1_m8af311a0dad37dd3, arg2_m8af311a0dad37dd3, arg3_m8af311a0dad37dd3, arg4_m8af311a0dad37dd3, arg5_m8af311a0dad37dd3, this.sprites
         );
      }

      public Provider(SpriteSet arg0_m49e93cb8a2e87e96) {
         this.sprites = arg0_m49e93cb8a2e87e96;
      }
   }
}
