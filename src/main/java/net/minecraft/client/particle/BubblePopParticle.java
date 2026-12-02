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
public class BubblePopParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   BubblePopParticle(
      ClientLevel arg0_md89afee880399a26,
      double arg1_md89afee880399a26,
      double arg2_md89afee880399a26,
      double arg3_md89afee880399a26,
      double arg4_md89afee880399a26,
      double arg5_md89afee880399a26,
      double arg6_md89afee880399a26,
      SpriteSet arg7_md89afee880399a26
   ) {
      super(arg0_md89afee880399a26, arg1_md89afee880399a26, arg2_md89afee880399a26, arg3_md89afee880399a26);
      this.sprites = arg7_md89afee880399a26;
      this.lifetime = 4;
      this.gravity = 0.008F;
      this.xd = arg4_md89afee880399a26;
      this.yd = arg5_md89afee880399a26;
      this.zd = arg6_md89afee880399a26;
      this.setSpriteFromAge(arg7_md89afee880399a26);
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.yd = this.yd - this.gravity;
         this.move(this.xd, this.yd, this.zd);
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
         SimpleParticleType arg0_mf402afe2c3e26faa,
         ClientLevel arg1_mf402afe2c3e26faa,
         double arg2_mf402afe2c3e26faa,
         double arg3_mf402afe2c3e26faa,
         double arg4_mf402afe2c3e26faa,
         double arg5_mf402afe2c3e26faa,
         double arg6_mf402afe2c3e26faa,
         double arg7_mf402afe2c3e26faa
      ) {
         return new net.minecraft.client.particle.BubblePopParticle(
            arg1_mf402afe2c3e26faa,
            arg2_mf402afe2c3e26faa,
            arg3_mf402afe2c3e26faa,
            arg4_mf402afe2c3e26faa,
            arg5_mf402afe2c3e26faa,
            arg6_mf402afe2c3e26faa,
            arg7_mf402afe2c3e26faa,
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_me3a448e1c5bf448e) {
         this.sprites = arg0_me3a448e1c5bf448e;
      }
   }
}
