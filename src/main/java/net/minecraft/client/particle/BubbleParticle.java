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
public class BubbleParticle extends TextureSheetParticle {
   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.lifetime-- <= 0) {
         this.remove();
      } else {
         this.yd += 0.002;
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.85F;
         this.yd *= 0.85F;
         this.zd *= 0.85F;
         if (!this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is(FluidTags.WATER)) {
            this.remove();
         }
      }
   }

   BubbleParticle(
      ClientLevel arg0_mff3b0bb721ba30df,
      double arg1_mff3b0bb721ba30df,
      double arg2_mff3b0bb721ba30df,
      double arg3_mff3b0bb721ba30df,
      double arg4_mff3b0bb721ba30df,
      double arg5_mff3b0bb721ba30df,
      double arg6_mff3b0bb721ba30df
   ) {
      super(arg0_mff3b0bb721ba30df, arg1_mff3b0bb721ba30df, arg2_mff3b0bb721ba30df, arg3_mff3b0bb721ba30df);
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.2F);
      this.xd = arg4_mff3b0bb721ba30df * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.yd = arg5_mff3b0bb721ba30df * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.zd = arg6_mff3b0bb721ba30df * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_mfc1446cfa57c4cdd,
         ClientLevel arg1_mfc1446cfa57c4cdd,
         double arg2_mfc1446cfa57c4cdd,
         double arg3_mfc1446cfa57c4cdd,
         double arg4_mfc1446cfa57c4cdd,
         double arg5_mfc1446cfa57c4cdd,
         double arg6_mfc1446cfa57c4cdd,
         double arg7_mfc1446cfa57c4cdd
      ) {
         net.minecraft.client.particle.BubbleParticle local15_1_mfc1446cfa57c4cdd = new net.minecraft.client.particle.BubbleParticle(
            arg1_mfc1446cfa57c4cdd,
            arg2_mfc1446cfa57c4cdd,
            arg3_mfc1446cfa57c4cdd,
            arg4_mfc1446cfa57c4cdd,
            arg5_mfc1446cfa57c4cdd,
            arg6_mfc1446cfa57c4cdd,
            arg7_mfc1446cfa57c4cdd
         );
         local15_1_mfc1446cfa57c4cdd.pickSprite(this.sprite);
         return local15_1_mfc1446cfa57c4cdd;
      }

      public Provider(SpriteSet arg0_mcab955fefbbcb4c4) {
         this.sprite = arg0_mcab955fefbbcb4c4;
      }
   }
}
