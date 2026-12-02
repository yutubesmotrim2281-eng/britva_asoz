package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SnowflakeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
      this.xd *= 0.95F;
      this.yd *= 0.9F;
      this.zd *= 0.95F;
   }

   protected SnowflakeParticle(
      ClientLevel arg0_mac0d276b61339a80,
      double arg1_mac0d276b61339a80,
      double arg2_mac0d276b61339a80,
      double arg3_mac0d276b61339a80,
      double arg4_mac0d276b61339a80,
      double arg5_mac0d276b61339a80,
      double arg6_mac0d276b61339a80,
      SpriteSet arg7_mac0d276b61339a80
   ) {
      super(arg0_mac0d276b61339a80, arg1_mac0d276b61339a80, arg2_mac0d276b61339a80, arg3_mac0d276b61339a80);
      this.gravity = 0.225F;
      this.friction = 1.0F;
      this.sprites = arg7_mac0d276b61339a80;
      this.xd = arg4_mac0d276b61339a80 + (Math.random() * 2.0 - 1.0) * 0.05F;
      this.yd = arg5_mac0d276b61339a80 + (Math.random() * 2.0 - 1.0) * 0.05F;
      this.zd = arg6_mac0d276b61339a80 + (Math.random() * 2.0 - 1.0) * 0.05F;
      this.quadSize = 0.1F * (this.random.nextFloat() * this.random.nextFloat() * 1.0F + 1.0F);
      this.lifetime = (int)(16.0 / (this.random.nextFloat() * 0.8 + 0.2)) + 2;
      this.setSpriteFromAge(arg7_mac0d276b61339a80);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_m37a9bf0d7ca87b84) {
         this.sprites = arg0_m37a9bf0d7ca87b84;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m441b151ba8219f5b,
         ClientLevel arg1_m441b151ba8219f5b,
         double arg2_m441b151ba8219f5b,
         double arg3_m441b151ba8219f5b,
         double arg4_m441b151ba8219f5b,
         double arg5_m441b151ba8219f5b,
         double arg6_m441b151ba8219f5b,
         double arg7_m441b151ba8219f5b
      ) {
         net.minecraft.client.particle.SnowflakeParticle local15_1_m441b151ba8219f5b = new net.minecraft.client.particle.SnowflakeParticle(
            arg1_m441b151ba8219f5b,
            arg2_m441b151ba8219f5b,
            arg3_m441b151ba8219f5b,
            arg4_m441b151ba8219f5b,
            arg5_m441b151ba8219f5b,
            arg6_m441b151ba8219f5b,
            arg7_m441b151ba8219f5b,
            this.sprites
         );
         local15_1_m441b151ba8219f5b.setColor(0.923F, 0.964F, 0.999F);
         return local15_1_m441b151ba8219f5b;
      }
   }
}
