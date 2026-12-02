package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DragonBreathParticle extends TextureSheetParticle {
   private static final int COLOR_MIN = 11993298;
   private static final int COLOR_MAX = 14614777;
   private static final float COLOR_MIN_RED = 0.7176471F;
   private static final float COLOR_MIN_GREEN = 0.0F;
   private static final float COLOR_MIN_BLUE = 0.8235294F;
   private static final float COLOR_MAX_RED = 0.8745098F;
   private static final float COLOR_MAX_GREEN = 0.0F;
   private static final float COLOR_MAX_BLUE = 0.9764706F;
   private boolean hasHitGround;
   private final SpriteSet sprites;

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.sprites);
         if (this.onGround) {
            this.yd = 0.0;
            this.hasHitGround = true;
         }

         if (this.hasHitGround) {
            this.yd += 0.002;
         }

         this.move(this.xd, this.yd, this.zd);
         if (this.y == this.yo) {
            this.xd *= 1.1;
            this.zd *= 1.1;
         }

         this.xd = this.xd * this.friction;
         this.zd = this.zd * this.friction;
         if (this.hasHitGround) {
            this.yd = this.yd * this.friction;
         }
      }
   }

   @Override
   public float getQuadSize(float arg0_ma847b19ea7912855) {
      return this.quadSize * Mth.clamp((this.age + arg0_ma847b19ea7912855) / this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   DragonBreathParticle(
      ClientLevel arg0_me0dff5733f5eed18,
      double arg1_me0dff5733f5eed18,
      double arg2_me0dff5733f5eed18,
      double arg3_me0dff5733f5eed18,
      double arg4_me0dff5733f5eed18,
      double arg5_me0dff5733f5eed18,
      double arg6_me0dff5733f5eed18,
      SpriteSet arg7_me0dff5733f5eed18
   ) {
      super(arg0_me0dff5733f5eed18, arg1_me0dff5733f5eed18, arg2_me0dff5733f5eed18, arg3_me0dff5733f5eed18);
      this.friction = 0.96F;
      this.xd = arg4_me0dff5733f5eed18;
      this.yd = arg5_me0dff5733f5eed18;
      this.zd = arg6_me0dff5733f5eed18;
      this.rCol = Mth.nextFloat(this.random, 0.7176471F, 0.8745098F);
      this.gCol = Mth.nextFloat(this.random, 0.0F, 0.0F);
      this.bCol = Mth.nextFloat(this.random, 0.8235294F, 0.9764706F);
      this.quadSize *= 0.75F;
      this.lifetime = (int)(20.0 / (this.random.nextFloat() * 0.8 + 0.2));
      this.hasHitGround = false;
      this.hasPhysics = false;
      this.sprites = arg7_me0dff5733f5eed18;
      this.setSpriteFromAge(arg7_me0dff5733f5eed18);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m1440935f1628b7ed,
         ClientLevel arg1_m1440935f1628b7ed,
         double arg2_m1440935f1628b7ed,
         double arg3_m1440935f1628b7ed,
         double arg4_m1440935f1628b7ed,
         double arg5_m1440935f1628b7ed,
         double arg6_m1440935f1628b7ed,
         double arg7_m1440935f1628b7ed
      ) {
         return new DragonBreathParticle(
            arg1_m1440935f1628b7ed,
            arg2_m1440935f1628b7ed,
            arg3_m1440935f1628b7ed,
            arg4_m1440935f1628b7ed,
            arg5_m1440935f1628b7ed,
            arg6_m1440935f1628b7ed,
            arg7_m1440935f1628b7ed,
            this.sprites
         );
      }

      public Provider(SpriteSet arg0_m27edebd097e310c6) {
         this.sprites = arg0_m27edebd097e310c6;
      }
   }
}
