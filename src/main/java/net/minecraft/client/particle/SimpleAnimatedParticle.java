package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SimpleAnimatedParticle extends TextureSheetParticle {
   protected final SpriteSet sprites;
   private float fadeR;
   private float fadeG;
   private float fadeB;
   private boolean hasFade;

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
      if (this.age > this.lifetime / 2) {
         this.setAlpha(1.0F - ((float)this.age - this.lifetime / 2) / this.lifetime);
         if (this.hasFade) {
            this.rCol = this.rCol + (this.fadeR - this.rCol) * 0.2F;
            this.gCol = this.gCol + (this.fadeG - this.gCol) * 0.2F;
            this.bCol = this.bCol + (this.fadeB - this.bCol) * 0.2F;
         }
      }
   }

   public void setFadeColor(int arg0_mc7280d6dbc374e8d) {
      this.fadeR = ((arg0_mc7280d6dbc374e8d & 0xFF0000) >> 16) / 255.0F;
      this.fadeG = ((arg0_mc7280d6dbc374e8d & 0xFF00) >> 8) / 255.0F;
      this.fadeB = ((arg0_mc7280d6dbc374e8d & 0xFF) >> 0) / 255.0F;
      this.hasFade = true;
   }

   public void setColor(int arg0_md51aaa9fe9daf61b) {
      float local2_1_md51aaa9fe9daf61b = ((arg0_md51aaa9fe9daf61b & 0xFF0000) >> 16) / 255.0F;
      float local3_2_md51aaa9fe9daf61b = ((arg0_md51aaa9fe9daf61b & 0xFF00) >> 8) / 255.0F;
      float local4_3_md51aaa9fe9daf61b = ((arg0_md51aaa9fe9daf61b & 0xFF) >> 0) / 255.0F;
      float local5_4_md51aaa9fe9daf61b = 1.0F;
      this.setColor(local2_1_md51aaa9fe9daf61b * 1.0F, local3_2_md51aaa9fe9daf61b * 1.0F, local4_3_md51aaa9fe9daf61b * 1.0F);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   protected SimpleAnimatedParticle(
      ClientLevel arg0_m5b11ea015f73014f,
      double arg1_m5b11ea015f73014f,
      double arg2_m5b11ea015f73014f,
      double arg3_m5b11ea015f73014f,
      SpriteSet arg4_m5b11ea015f73014f,
      float arg5_m5b11ea015f73014f
   ) {
      super(arg0_m5b11ea015f73014f, arg1_m5b11ea015f73014f, arg2_m5b11ea015f73014f, arg3_m5b11ea015f73014f);
      this.friction = 0.91F;
      this.gravity = arg5_m5b11ea015f73014f;
      this.sprites = arg4_m5b11ea015f73014f;
   }

   @Override
   public int getLightColor(float arg0_m27a843f78be2ea9e) {
      return 15728880;
   }
}
