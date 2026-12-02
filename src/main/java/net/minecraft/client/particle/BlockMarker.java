package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockMarker extends TextureSheetParticle {
   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.TERRAIN_SHEET;
   }

   @Override
   public float getQuadSize(float arg0_m9e9316ff2c3f1594) {
      return 0.5F;
   }

   BlockMarker(
      ClientLevel arg0_mabb3c3580792bd1b,
      double arg1_mabb3c3580792bd1b,
      double arg2_mabb3c3580792bd1b,
      double arg3_mabb3c3580792bd1b,
      BlockState arg4_mabb3c3580792bd1b
   ) {
      super(arg0_mabb3c3580792bd1b, arg1_mabb3c3580792bd1b, arg2_mabb3c3580792bd1b, arg3_mabb3c3580792bd1b);
      this.setSprite(Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(arg4_mabb3c3580792bd1b));
      this.gravity = 0.0F;
      this.lifetime = 80;
      this.hasPhysics = false;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<BlockParticleOption> {
      public Particle createParticle(
         BlockParticleOption arg0_m3e6c1c7cd750f623,
         ClientLevel arg1_m3e6c1c7cd750f623,
         double arg2_m3e6c1c7cd750f623,
         double arg3_m3e6c1c7cd750f623,
         double arg4_m3e6c1c7cd750f623,
         double arg5_m3e6c1c7cd750f623,
         double arg6_m3e6c1c7cd750f623,
         double arg7_m3e6c1c7cd750f623
      ) {
         return new BlockMarker(
            arg1_m3e6c1c7cd750f623, arg2_m3e6c1c7cd750f623, arg3_m3e6c1c7cd750f623, arg4_m3e6c1c7cd750f623, arg0_m3e6c1c7cd750f623.getState()
         );
      }
   }
}
