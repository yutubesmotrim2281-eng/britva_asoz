package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class TextureSheetParticle extends SingleQuadParticle {
   protected TextureAtlasSprite sprite;

   protected TextureSheetParticle(
      ClientLevel arg0_mfe6c5a03912bf2c3, double arg1_mfe6c5a03912bf2c3, double arg2_mfe6c5a03912bf2c3, double arg3_mfe6c5a03912bf2c3
   ) {
      super(arg0_mfe6c5a03912bf2c3, arg1_mfe6c5a03912bf2c3, arg2_mfe6c5a03912bf2c3, arg3_mfe6c5a03912bf2c3);
   }

   @Override
   protected float getU1() {
      return this.sprite.getU1();
   }

   public void setSpriteFromAge(SpriteSet arg0_m786ab15106737b69) {
      if (!this.removed) {
         this.setSprite(arg0_m786ab15106737b69.get(this.age, this.lifetime));
      }
   }

   @Override
   protected float getU0() {
      return this.sprite.getU0();
   }

   protected TextureSheetParticle(
      ClientLevel arg0_m316a78052709209b,
      double arg1_m316a78052709209b,
      double arg2_m316a78052709209b,
      double arg3_m316a78052709209b,
      double arg4_m316a78052709209b,
      double arg5_m316a78052709209b,
      double arg6_m316a78052709209b
   ) {
      super(
         arg0_m316a78052709209b,
         arg1_m316a78052709209b,
         arg2_m316a78052709209b,
         arg3_m316a78052709209b,
         arg4_m316a78052709209b,
         arg5_m316a78052709209b,
         arg6_m316a78052709209b
      );
   }

   public void pickSprite(SpriteSet arg0_mf3bbc227fc1800f9) {
      this.setSprite(arg0_mf3bbc227fc1800f9.get(this.random));
   }

   @Override
   protected float getV0() {
      return this.sprite.getV0();
   }

   protected void setSprite(TextureAtlasSprite arg0_m0019b3fb31b524b7) {
      this.sprite = arg0_m0019b3fb31b524b7;
   }

   @Override
   protected float getV1() {
      return this.sprite.getV1();
   }
}
