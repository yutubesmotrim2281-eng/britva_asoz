package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FlyTowardsPositionParticle extends TextureSheetParticle {
   private final double xStart;
   private final double yStart;
   private final double zStart;
   private final boolean isGlowing;
   private final Particle.LifetimeAlpha lifetimeAlpha;

   @Override
   public void move(double arg0_m0ff06c5ca02c36ce, double arg1_m0ff06c5ca02c36ce, double arg2_m0ff06c5ca02c36ce) {
      this.setBoundingBox(this.getBoundingBox().move(arg0_m0ff06c5ca02c36ce, arg1_m0ff06c5ca02c36ce, arg2_m0ff06c5ca02c36ce));
      this.setLocationFromBoundingbox();
   }

   FlyTowardsPositionParticle(
      ClientLevel arg0_m97aa685b74831997,
      double arg1_m97aa685b74831997,
      double arg2_m97aa685b74831997,
      double arg3_m97aa685b74831997,
      double arg4_m97aa685b74831997,
      double arg5_m97aa685b74831997,
      double arg6_m97aa685b74831997
   ) {
      this(
         arg0_m97aa685b74831997,
         arg1_m97aa685b74831997,
         arg2_m97aa685b74831997,
         arg3_m97aa685b74831997,
         arg4_m97aa685b74831997,
         arg5_m97aa685b74831997,
         arg6_m97aa685b74831997,
         false,
         Particle.LifetimeAlpha.ALWAYS_OPAQUE
      );
   }

   @Override
   public void render(VertexConsumer arg0_ma4cbac9c90ca76c3, Camera arg1_ma4cbac9c90ca76c3, float arg2_ma4cbac9c90ca76c3) {
      this.setAlpha(this.lifetimeAlpha.currentAlphaForAge(this.age, this.lifetime, arg2_ma4cbac9c90ca76c3));
      super.render(arg0_ma4cbac9c90ca76c3, arg1_ma4cbac9c90ca76c3, arg2_ma4cbac9c90ca76c3);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return this.lifetimeAlpha.isOpaque() ? ParticleRenderType.PARTICLE_SHEET_OPAQUE : ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   FlyTowardsPositionParticle(
      ClientLevel arg0_m83de7661a040546c,
      double arg1_m83de7661a040546c,
      double arg2_m83de7661a040546c,
      double arg3_m83de7661a040546c,
      double arg4_m83de7661a040546c,
      double arg5_m83de7661a040546c,
      double arg6_m83de7661a040546c,
      boolean arg7_m83de7661a040546c,
      Particle.LifetimeAlpha arg8_m83de7661a040546c
   ) {
      super(arg0_m83de7661a040546c, arg1_m83de7661a040546c, arg2_m83de7661a040546c, arg3_m83de7661a040546c);
      this.isGlowing = arg7_m83de7661a040546c;
      this.lifetimeAlpha = arg8_m83de7661a040546c;
      this.setAlpha(arg8_m83de7661a040546c.startAlpha());
      this.xd = arg4_m83de7661a040546c;
      this.yd = arg5_m83de7661a040546c;
      this.zd = arg6_m83de7661a040546c;
      this.xStart = arg1_m83de7661a040546c;
      this.yStart = arg2_m83de7661a040546c;
      this.zStart = arg3_m83de7661a040546c;
      this.xo = arg1_m83de7661a040546c + arg4_m83de7661a040546c;
      this.yo = arg2_m83de7661a040546c + arg5_m83de7661a040546c;
      this.zo = arg3_m83de7661a040546c + arg6_m83de7661a040546c;
      this.x = this.xo;
      this.y = this.yo;
      this.z = this.zo;
      this.quadSize = 0.1F * (this.random.nextFloat() * 0.5F + 0.2F);
      float local16_1_m83de7661a040546c = this.random.nextFloat() * 0.6F + 0.4F;
      this.rCol = 0.9F * local16_1_m83de7661a040546c;
      this.gCol = 0.9F * local16_1_m83de7661a040546c;
      this.bCol = local16_1_m83de7661a040546c;
      this.hasPhysics = false;
      this.lifetime = (int)(Math.random() * 10.0) + 30;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float local1_2_m83988826d8a170a0 = (float)this.age / this.lifetime;
         local1_2_m83988826d8a170a0 = 1.0F - local1_2_m83988826d8a170a0;
         float local2_3_m83988826d8a170a0 = 1.0F - local1_2_m83988826d8a170a0;
         local2_3_m83988826d8a170a0 *= local2_3_m83988826d8a170a0;
         local2_3_m83988826d8a170a0 *= local2_3_m83988826d8a170a0;
         this.x = this.xStart + this.xd * local1_2_m83988826d8a170a0;
         this.y = this.yStart + this.yd * local1_2_m83988826d8a170a0 - local2_3_m83988826d8a170a0 * 1.2F;
         this.z = this.zStart + this.zd * local1_2_m83988826d8a170a0;
      }
   }

   @Override
   public int getLightColor(float arg0_m9796e60793f91469) {
      if (this.isGlowing) {
         return 240;
      }

      int local2_2_m9796e60793f91469 = super.getLightColor(arg0_m9796e60793f91469);
      float local3_3_m9796e60793f91469 = (float)this.age / this.lifetime;
      local3_3_m9796e60793f91469 *= local3_3_m9796e60793f91469;
      local3_3_m9796e60793f91469 *= local3_3_m9796e60793f91469;
      int local4_4_m9796e60793f91469 = local2_2_m9796e60793f91469 & 0xFF;
      int local5_5_m9796e60793f91469 = local2_2_m9796e60793f91469 >> 16 & 0xFF;
      local5_5_m9796e60793f91469 += (int)(local3_3_m9796e60793f91469 * 15.0F * 16.0F);
      if (local5_5_m9796e60793f91469 > 240) {
         local5_5_m9796e60793f91469 = 240;
      }

      return local4_4_m9796e60793f91469 | local5_5_m9796e60793f91469 << 16;
   }

   @OnlyIn(Dist.CLIENT)
   public static class EnchantProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public EnchantProvider(SpriteSet arg0_mdb8f39d75ec5a115) {
         this.sprite = arg0_mdb8f39d75ec5a115;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m8389380f8e5956b6,
         ClientLevel arg1_m8389380f8e5956b6,
         double arg2_m8389380f8e5956b6,
         double arg3_m8389380f8e5956b6,
         double arg4_m8389380f8e5956b6,
         double arg5_m8389380f8e5956b6,
         double arg6_m8389380f8e5956b6,
         double arg7_m8389380f8e5956b6
      ) {
         FlyTowardsPositionParticle local15_1_m8389380f8e5956b6 = new FlyTowardsPositionParticle(
            arg1_m8389380f8e5956b6,
            arg2_m8389380f8e5956b6,
            arg3_m8389380f8e5956b6,
            arg4_m8389380f8e5956b6,
            arg5_m8389380f8e5956b6,
            arg6_m8389380f8e5956b6,
            arg7_m8389380f8e5956b6
         );
         local15_1_m8389380f8e5956b6.pickSprite(this.sprite);
         return local15_1_m8389380f8e5956b6;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class NautilusProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_md52228508b261526,
         ClientLevel arg1_md52228508b261526,
         double arg2_md52228508b261526,
         double arg3_md52228508b261526,
         double arg4_md52228508b261526,
         double arg5_md52228508b261526,
         double arg6_md52228508b261526,
         double arg7_md52228508b261526
      ) {
         FlyTowardsPositionParticle local15_1_md52228508b261526 = new FlyTowardsPositionParticle(
            arg1_md52228508b261526,
            arg2_md52228508b261526,
            arg3_md52228508b261526,
            arg4_md52228508b261526,
            arg5_md52228508b261526,
            arg6_md52228508b261526,
            arg7_md52228508b261526
         );
         local15_1_md52228508b261526.pickSprite(this.sprite);
         return local15_1_md52228508b261526;
      }

      public NautilusProvider(SpriteSet arg0_mdf7bb3ec66b86112) {
         this.sprite = arg0_mdf7bb3ec66b86112;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class VaultConnectionProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public VaultConnectionProvider(SpriteSet arg0_m11b0e25f6dc6448b) {
         this.sprite = arg0_m11b0e25f6dc6448b;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mf7b6c8a463b74b0e,
         ClientLevel arg1_mf7b6c8a463b74b0e,
         double arg2_mf7b6c8a463b74b0e,
         double arg3_mf7b6c8a463b74b0e,
         double arg4_mf7b6c8a463b74b0e,
         double arg5_mf7b6c8a463b74b0e,
         double arg6_mf7b6c8a463b74b0e,
         double arg7_mf7b6c8a463b74b0e
      ) {
         FlyTowardsPositionParticle local15_1_mf7b6c8a463b74b0e = new FlyTowardsPositionParticle(
            arg1_mf7b6c8a463b74b0e,
            arg2_mf7b6c8a463b74b0e,
            arg3_mf7b6c8a463b74b0e,
            arg4_mf7b6c8a463b74b0e,
            arg5_mf7b6c8a463b74b0e,
            arg6_mf7b6c8a463b74b0e,
            arg7_mf7b6c8a463b74b0e,
            true,
            new Particle.LifetimeAlpha(0.0F, 0.6F, 0.25F, 1.0F)
         );
         local15_1_mf7b6c8a463b74b0e.scale(1.5F);
         local15_1_mf7b6c8a463b74b0e.pickSprite(this.sprite);
         return local15_1_mf7b6c8a463b74b0e;
      }
   }
}
