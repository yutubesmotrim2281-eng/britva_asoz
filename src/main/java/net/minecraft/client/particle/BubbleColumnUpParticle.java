package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BubbleColumnUpParticle extends TextureSheetParticle {
   BubbleColumnUpParticle(
      ClientLevel arg0_m1988957c5be421e9,
      double arg1_m1988957c5be421e9,
      double arg2_m1988957c5be421e9,
      double arg3_m1988957c5be421e9,
      double arg4_m1988957c5be421e9,
      double arg5_m1988957c5be421e9,
      double arg6_m1988957c5be421e9
   ) {
      super(arg0_m1988957c5be421e9, arg1_m1988957c5be421e9, arg2_m1988957c5be421e9, arg3_m1988957c5be421e9);
      this.gravity = -0.125F;
      this.friction = 0.85F;
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.2F);
      this.xd = arg4_m1988957c5be421e9 * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.yd = arg5_m1988957c5be421e9 * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.zd = arg6_m1988957c5be421e9 * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.lifetime = (int)(40.0 / (Math.random() * 0.8 + 0.2));
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.removed && !this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is(FluidTags.WATER)) {
         this.remove();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_ma49f6f46eee7e500,
         ClientLevel arg1_ma49f6f46eee7e500,
         double arg2_ma49f6f46eee7e500,
         double arg3_ma49f6f46eee7e500,
         double arg4_ma49f6f46eee7e500,
         double arg5_ma49f6f46eee7e500,
         double arg6_ma49f6f46eee7e500,
         double arg7_ma49f6f46eee7e500
      ) {
         net.minecraft.client.particle.BubbleColumnUpParticle local15_1_ma49f6f46eee7e500 = new net.minecraft.client.particle.BubbleColumnUpParticle(
            arg1_ma49f6f46eee7e500,
            arg2_ma49f6f46eee7e500,
            arg3_ma49f6f46eee7e500,
            arg4_ma49f6f46eee7e500,
            arg5_ma49f6f46eee7e500,
            arg6_ma49f6f46eee7e500,
            arg7_ma49f6f46eee7e500
         );
         local15_1_ma49f6f46eee7e500.pickSprite(this.sprite);
         return local15_1_ma49f6f46eee7e500;
      }

      public Provider(SpriteSet arg0_m2f41be521821150a) {
         this.sprite = arg0_m2f41be521821150a;
      }
   }
}
