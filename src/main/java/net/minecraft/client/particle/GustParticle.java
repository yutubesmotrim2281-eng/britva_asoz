package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GustParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   @Override
   public void tick() {
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.sprites);
      }
   }

   @Override
   public int getLightColor(float arg0_m2c6403fe106c4be8) {
      return 15728880;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   protected GustParticle(
      ClientLevel arg0_mc1789d9a305e1ca5,
      double arg1_mc1789d9a305e1ca5,
      double arg2_mc1789d9a305e1ca5,
      double arg3_mc1789d9a305e1ca5,
      SpriteSet arg4_mc1789d9a305e1ca5
   ) {
      super(arg0_mc1789d9a305e1ca5, arg1_mc1789d9a305e1ca5, arg2_mc1789d9a305e1ca5, arg3_mc1789d9a305e1ca5);
      this.sprites = arg4_mc1789d9a305e1ca5;
      this.setSpriteFromAge(arg4_mc1789d9a305e1ca5);
      this.lifetime = 12 + this.random.nextInt(4);
      this.quadSize = 1.0F;
      this.setSize(1.0F, 1.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_mc1af815d7cc3cf06) {
         this.sprites = arg0_mc1af815d7cc3cf06;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m7c10fb328bad7fab,
         ClientLevel arg1_m7c10fb328bad7fab,
         double arg2_m7c10fb328bad7fab,
         double arg3_m7c10fb328bad7fab,
         double arg4_m7c10fb328bad7fab,
         double arg5_m7c10fb328bad7fab,
         double arg6_m7c10fb328bad7fab,
         double arg7_m7c10fb328bad7fab
      ) {
         return new GustParticle(arg1_m7c10fb328bad7fab, arg2_m7c10fb328bad7fab, arg3_m7c10fb328bad7fab, arg4_m7c10fb328bad7fab, this.sprites);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SmallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_mae0b4b1f7687604c,
         ClientLevel arg1_mae0b4b1f7687604c,
         double arg2_mae0b4b1f7687604c,
         double arg3_mae0b4b1f7687604c,
         double arg4_mae0b4b1f7687604c,
         double arg5_mae0b4b1f7687604c,
         double arg6_mae0b4b1f7687604c,
         double arg7_mae0b4b1f7687604c
      ) {
         Particle local15_1_mae0b4b1f7687604c = new GustParticle(
            arg1_mae0b4b1f7687604c, arg2_mae0b4b1f7687604c, arg3_mae0b4b1f7687604c, arg4_mae0b4b1f7687604c, this.sprites
         );
         local15_1_mae0b4b1f7687604c.scale(0.15F);
         return local15_1_mae0b4b1f7687604c;
      }

      public SmallProvider(SpriteSet arg0_mae8ab30c2749ed4d) {
         this.sprites = arg0_mae8ab30c2749ed4d;
      }
   }
}
