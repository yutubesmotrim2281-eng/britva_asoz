package net.minecraft.client.particle;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FallingDustParticle extends TextureSheetParticle {
   private final float rotSpeed;
   private final SpriteSet sprites;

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
         this.setSpriteFromAge(this.sprites);
         this.oRoll = this.roll;
         this.roll = this.roll + (float) Math.PI * this.rotSpeed * 2.0F;
         if (this.onGround) {
            this.oRoll = this.roll = 0.0F;
         }

         this.move(this.xd, this.yd, this.zd);
         this.yd -= 0.003F;
         this.yd = Math.max(this.yd, -0.14F);
      }
   }

   FallingDustParticle(
      ClientLevel arg0_m654d2fdb29d48955,
      double arg1_m654d2fdb29d48955,
      double arg2_m654d2fdb29d48955,
      double arg3_m654d2fdb29d48955,
      float arg4_m654d2fdb29d48955,
      float arg5_m654d2fdb29d48955,
      float arg6_m654d2fdb29d48955,
      SpriteSet arg7_m654d2fdb29d48955
   ) {
      super(arg0_m654d2fdb29d48955, arg1_m654d2fdb29d48955, arg2_m654d2fdb29d48955, arg3_m654d2fdb29d48955);
      this.sprites = arg7_m654d2fdb29d48955;
      this.rCol = arg4_m654d2fdb29d48955;
      this.gCol = arg5_m654d2fdb29d48955;
      this.bCol = arg6_m654d2fdb29d48955;
      float local12_1_m654d2fdb29d48955 = 0.9F;
      this.quadSize *= 0.67499995F;
      int local13_2_m654d2fdb29d48955 = (int)(32.0 / (Math.random() * 0.8 + 0.2));
      this.lifetime = (int)Math.max(local13_2_m654d2fdb29d48955 * 0.9F, 1.0F);
      this.setSpriteFromAge(arg7_m654d2fdb29d48955);
      this.rotSpeed = ((float)Math.random() - 0.5F) * 0.1F;
      this.roll = (float)Math.random() * (float) (Math.PI * 2);
   }

   @Override
   public float getQuadSize(float arg0_m922f58ff31b7babe) {
      return this.quadSize * Mth.clamp((this.age + arg0_m922f58ff31b7babe) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<BlockParticleOption> {
      private final SpriteSet sprite;

      @Nullable
      public Particle createParticle(
         BlockParticleOption arg0_m26401ad14ba6f43b,
         ClientLevel arg1_m26401ad14ba6f43b,
         double arg2_m26401ad14ba6f43b,
         double arg3_m26401ad14ba6f43b,
         double arg4_m26401ad14ba6f43b,
         double arg5_m26401ad14ba6f43b,
         double arg6_m26401ad14ba6f43b,
         double arg7_m26401ad14ba6f43b
      ) {
         BlockState local15_1_m26401ad14ba6f43b = arg0_m26401ad14ba6f43b.getState();
         if (!local15_1_m26401ad14ba6f43b.isAir() && local15_1_m26401ad14ba6f43b.getRenderShape() == RenderShape.INVISIBLE) {
            return null;
         }

         BlockPos local16_3_m26401ad14ba6f43b = BlockPos.containing(arg2_m26401ad14ba6f43b, arg3_m26401ad14ba6f43b, arg4_m26401ad14ba6f43b);
         int local17_4_m26401ad14ba6f43b = Minecraft.getInstance()
            .getBlockColors()
            .getColor(local15_1_m26401ad14ba6f43b, arg1_m26401ad14ba6f43b, local16_3_m26401ad14ba6f43b);
         if (local15_1_m26401ad14ba6f43b.getBlock() instanceof FallingBlock) {
            local17_4_m26401ad14ba6f43b = ((FallingBlock)local15_1_m26401ad14ba6f43b.getBlock())
               .getDustColor(local15_1_m26401ad14ba6f43b, arg1_m26401ad14ba6f43b, local16_3_m26401ad14ba6f43b);
         }

         float local18_6_m26401ad14ba6f43b = (local17_4_m26401ad14ba6f43b >> 16 & 0xFF) / 255.0F;
         float local19_7_m26401ad14ba6f43b = (local17_4_m26401ad14ba6f43b >> 8 & 0xFF) / 255.0F;
         float local20_8_m26401ad14ba6f43b = (local17_4_m26401ad14ba6f43b & 0xFF) / 255.0F;
         return new FallingDustParticle(
            arg1_m26401ad14ba6f43b,
            arg2_m26401ad14ba6f43b,
            arg3_m26401ad14ba6f43b,
            arg4_m26401ad14ba6f43b,
            local18_6_m26401ad14ba6f43b,
            local19_7_m26401ad14ba6f43b,
            local20_8_m26401ad14ba6f43b,
            this.sprite
         );
      }

      public Provider(SpriteSet arg0_m6c695d2d1b8724b7) {
         this.sprite = arg0_m6c695d2d1b8724b7;
      }
   }
}
