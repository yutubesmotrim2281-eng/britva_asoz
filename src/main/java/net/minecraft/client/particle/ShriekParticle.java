package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;

@OnlyIn(Dist.CLIENT)
public class ShriekParticle extends TextureSheetParticle {
   private static final float MAGICAL_X_ROT = 1.0472F;
   private int delay;

   @Override
   public int getLightColor(float arg0_m633ff203d302f025) {
      return 240;
   }

   @Override
   public float getQuadSize(float arg0_m8990bbeb967f13a4) {
      return this.quadSize * Mth.clamp((this.age + arg0_m8990bbeb967f13a4) / this.lifetime * 0.75F, 0.0F, 1.0F);
   }

   @Override
   public void tick() {
      if (this.delay > 0) {
         this.delay--;
      } else {
         super.tick();
      }
   }

   ShriekParticle(
      ClientLevel arg0_ma4fcc6cd4abb3afd,
      double arg1_ma4fcc6cd4abb3afd,
      double arg2_ma4fcc6cd4abb3afd,
      double arg3_ma4fcc6cd4abb3afd,
      int arg4_ma4fcc6cd4abb3afd
   ) {
      super(arg0_ma4fcc6cd4abb3afd, arg1_ma4fcc6cd4abb3afd, arg2_ma4fcc6cd4abb3afd, arg3_ma4fcc6cd4abb3afd, 0.0, 0.0, 0.0);
      this.quadSize = 0.85F;
      this.delay = arg4_ma4fcc6cd4abb3afd;
      this.lifetime = 30;
      this.gravity = 0.0F;
      this.xd = 0.0;
      this.yd = 0.1;
      this.zd = 0.0;
   }

   @Override
   public void render(VertexConsumer arg0_m2b78d447fc7098cc, Camera arg1_m2b78d447fc7098cc, float arg2_m2b78d447fc7098cc) {
      if (this.delay <= 0) {
         this.alpha = 1.0F - Mth.clamp((this.age + arg2_m2b78d447fc7098cc) / this.lifetime, 0.0F, 1.0F);
         Quaternionf local4_1_m2b78d447fc7098cc = new Quaternionf();
         local4_1_m2b78d447fc7098cc.rotationX(-1.0472F);
         this.renderRotatedQuad(arg0_m2b78d447fc7098cc, arg1_m2b78d447fc7098cc, local4_1_m2b78d447fc7098cc, arg2_m2b78d447fc7098cc);
         local4_1_m2b78d447fc7098cc.rotationYXZ((float) -Math.PI, 1.0472F, 0.0F);
         this.renderRotatedQuad(arg0_m2b78d447fc7098cc, arg1_m2b78d447fc7098cc, local4_1_m2b78d447fc7098cc, arg2_m2b78d447fc7098cc);
      }
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<ShriekParticleOption> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_mef6dcbeff8803dba) {
         this.sprite = arg0_mef6dcbeff8803dba;
      }

      public Particle createParticle(
         ShriekParticleOption arg0_ma34090996cb769a6,
         ClientLevel arg1_ma34090996cb769a6,
         double arg2_ma34090996cb769a6,
         double arg3_ma34090996cb769a6,
         double arg4_ma34090996cb769a6,
         double arg5_ma34090996cb769a6,
         double arg6_ma34090996cb769a6,
         double arg7_ma34090996cb769a6
      ) {
         ShriekParticle local15_1_ma34090996cb769a6 = new ShriekParticle(
            arg1_ma34090996cb769a6, arg2_ma34090996cb769a6, arg3_ma34090996cb769a6, arg4_ma34090996cb769a6, arg0_ma34090996cb769a6.getDelay()
         );
         local15_1_ma34090996cb769a6.pickSprite(this.sprite);
         local15_1_ma34090996cb769a6.setAlpha(1.0F);
         return local15_1_ma34090996cb769a6;
      }
   }
}
