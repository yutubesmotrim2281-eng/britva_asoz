package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpriteCoordinateExpander implements VertexConsumer {
   private final VertexConsumer delegate;
   private final TextureAtlasSprite sprite;

   @Override
   public VertexConsumer setColor(int arg0_mc2250a8348e6a94c, int arg1_mc2250a8348e6a94c, int arg2_mc2250a8348e6a94c, int arg3_mc2250a8348e6a94c) {
      return this.delegate.setColor(arg0_mc2250a8348e6a94c, arg1_mc2250a8348e6a94c, arg2_mc2250a8348e6a94c, arg3_mc2250a8348e6a94c);
   }

   @Override
   public VertexConsumer setUv(float arg0_md10740a13790cb0b, float arg1_md10740a13790cb0b) {
      return this.delegate.setUv(this.sprite.getU(arg0_md10740a13790cb0b), this.sprite.getV(arg1_md10740a13790cb0b));
   }

   @Override
   public VertexConsumer setUv2(int arg0_mc872bf476574a6ff, int arg1_mc872bf476574a6ff) {
      return this.delegate.setUv2(arg0_mc872bf476574a6ff, arg1_mc872bf476574a6ff);
   }

   @Override
   public void addVertex(
      float arg0_m8b879af015a6c1c3,
      float arg1_m8b879af015a6c1c3,
      float arg2_m8b879af015a6c1c3,
      int arg3_m8b879af015a6c1c3,
      float arg4_m8b879af015a6c1c3,
      float arg5_m8b879af015a6c1c3,
      int arg6_m8b879af015a6c1c3,
      int arg7_m8b879af015a6c1c3,
      float arg8_m8b879af015a6c1c3,
      float arg9_m8b879af015a6c1c3,
      float arg10_m8b879af015a6c1c3
   ) {
      this.delegate
         .addVertex(
            arg0_m8b879af015a6c1c3,
            arg1_m8b879af015a6c1c3,
            arg2_m8b879af015a6c1c3,
            arg3_m8b879af015a6c1c3,
            this.sprite.getU(arg4_m8b879af015a6c1c3),
            this.sprite.getV(arg5_m8b879af015a6c1c3),
            arg6_m8b879af015a6c1c3,
            arg7_m8b879af015a6c1c3,
            arg8_m8b879af015a6c1c3,
            arg9_m8b879af015a6c1c3,
            arg10_m8b879af015a6c1c3
         );
   }

   @Override
   public VertexConsumer setUv1(int arg0_m883ba70fe4f6546e, int arg1_m883ba70fe4f6546e) {
      return this.delegate.setUv1(arg0_m883ba70fe4f6546e, arg1_m883ba70fe4f6546e);
   }

   @Override
   public VertexConsumer addVertex(float arg0_m5b68c16115c409bb, float arg1_m5b68c16115c409bb, float arg2_m5b68c16115c409bb) {
      return this.delegate.addVertex(arg0_m5b68c16115c409bb, arg1_m5b68c16115c409bb, arg2_m5b68c16115c409bb);
   }

   @Override
   public VertexConsumer setNormal(float arg0_mf2a63ed0374e2ce5, float arg1_mf2a63ed0374e2ce5, float arg2_mf2a63ed0374e2ce5) {
      return this.delegate.setNormal(arg0_mf2a63ed0374e2ce5, arg1_mf2a63ed0374e2ce5, arg2_mf2a63ed0374e2ce5);
   }

   public SpriteCoordinateExpander(VertexConsumer arg0_m4988b0424fb7a212, TextureAtlasSprite arg1_m4988b0424fb7a212) {
      this.delegate = arg0_m4988b0424fb7a212;
      this.sprite = arg1_m4988b0424fb7a212;
   }
}
